package org.koitharu.kotatsu.reader.ui.scan

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.os.Parcel
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import androidx.core.net.toUri
import androidx.core.os.BundleCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.ui.BaseActivity
import org.koitharu.kotatsu.databinding.ActivityScanPageBinding
import org.koitharu.kotatsu.reader.domain.PageLoader
import org.koitharu.kotatsu.reader.ui.pager.ReaderPage
import java.io.IOException
import javax.inject.Inject

@AndroidEntryPoint
class ScanPageActivity : BaseActivity<ActivityScanPageBinding>() {
	@Inject lateinit var pageLoader: PageLoader

	private var chapter = emptyList<ReaderPage>()
	private var pageIndex = 0
	private var initialIndex = 0
	private lateinit var initialUri: Uri
	private var imageReady = CompletableDeferred<ScanPageImage>()
	private val languages = ScanLanguage.entries
	private val chapterResults = mutableMapOf<Int, List<ScanTranslation>>()
	private var cacheLanguage: ScanLanguage? = null
	private var translations = emptyList<ScanTranslation>()
	private var loadJob: Job? = null
	private var scanJob: Job? = null
	private var loading = false
	private var scanning = false
	private var exportRegion: Rect? = null
	private val preferences by lazy { getSharedPreferences("page_scan", Context.MODE_PRIVATE) }

	private val createPng = registerForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
		val region = exportRegion
		exportRegion = null
		if (uri != null && region != null) export(uri, region, imageReady)
	}

	private val createCleanPng = registerForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
		if (uri != null) saveCleanPage(uri)
	}

	private val createChapterJson = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
		if (uri != null) exportChapter(uri)
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		initialUri = intent.getStringExtra(EXTRA_IMAGE)?.toUri() ?: return finish()
		chapter = IntentCompat.getParcelableArrayListExtra(intent, EXTRA_CHAPTER, ReaderPage::class.java).orEmpty()
		initialIndex = intent.getIntExtra(EXTRA_INDEX, 0).coerceIn(0, chapter.lastIndex.coerceAtLeast(0))
		exportRegion = savedInstanceState?.let { BundleCompat.getParcelable(it, STATE_EXPORT, Rect::class.java) }
		val binding = ActivityScanPageBinding.inflate(layoutInflater)
		setContentView(binding)
		binding.closeScan.setOnClickListener { finish() }
		binding.sourceLanguage.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
			languages.map { getString(it.label) })
		val selected = preferences.getString(LAST_LANGUAGE, ScanLanguage.AUTO.code)
		binding.sourceLanguage.setSelection(languages.indexOfFirst { it.code == selected }.coerceAtLeast(0))
		binding.sourceLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
			override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
				if (!scanning && !loading && !binding.scanImage.cropMode && binding.scanImage.page != null) showCached()
			}
			override fun onNothingSelected(parent: AdapterView<*>?) = Unit
		}
		binding.startScan.setOnClickListener { startScan() }
		binding.startChapterScan.setOnClickListener {
			MaterialAlertDialogBuilder(this).setTitle(R.string.scan_chapter)
				.setMessage(getString(R.string.scan_chapter_confirm, chapter.size))
				.setPositiveButton(R.string.scan_chapter) { _, _ -> startChapter() }
				.setNegativeButton(android.R.string.cancel, null).show()
		}
		binding.exportScanChapter.setOnClickListener { createChapterJson.launch("manwha-terjemahan-${System.currentTimeMillis()}.json") }
		binding.cancelScanWork.setOnClickListener { scanJob?.cancel() }
		binding.scanPrev.setOnClickListener { openPage(pageIndex - 1) }
		binding.scanNext.setOnClickListener { openPage(pageIndex + 1) }
		binding.scanRetry.setOnClickListener { openPage(pageIndex) }
		binding.cleanScanText.setOnClickListener { toggleCleanup() }
		binding.saveCleanScan.setOnClickListener { createCleanPng.launch("Manwha-bersih-${System.currentTimeMillis()}.png") }
		binding.toggleScan.setOnClickListener {
			binding.scanImage.showTranslation = !binding.scanImage.showTranslation
			binding.toggleScan.setText(if (binding.scanImage.showTranslation) R.string.scan_original else R.string.scan_overlay)
		}
		binding.showScanText.setOnClickListener { showTranscript() }
		binding.startCrop.setOnClickListener { setCropMode(!binding.scanImage.cropMode) }
		binding.scanImage.onSelectionChanged = { updateControls() }
		binding.scanRegion.setOnClickListener {
			val region = binding.scanImage.selection ?: return@setOnClickListener
			startScan(Rect(region))
		}
		binding.saveScanCrop.setOnClickListener {
			val region = binding.scanImage.selection ?: return@setOnClickListener
			if (exportRegion == null) {
				exportRegion = Rect(region)
				createPng.launch("Manwha-panel-${System.currentTimeMillis()}.png")
			}
		}
		openPage(savedInstanceState?.getInt(STATE_PAGE, initialIndex) ?: initialIndex)
	}

	private fun openPage(index: Int) {
		if (scanning || index !in 0..chapter.lastIndex.coerceAtLeast(0)) return
		loadJob?.cancel()
		imageReady.cancel()
		val result = CompletableDeferred<ScanPageImage>()
		imageReady = result
		pageIndex = index
		loading = true
		viewBinding.scanImage.page = null
		setCropMode(false)
		applyResults(null)
		viewBinding.scanStatus.setText(R.string.scan_loading_page)
		viewBinding.scanPageLabel.text = getString(R.string.scan_page_number, index + 1, chapter.size)
		updateControls()
		loadJob = lifecycleScope.launch {
			try {
				val image = loadImage(index)
				result.complete(image)
				viewBinding.scanImage.page = image
				viewBinding.scanScroll.scrollTo(0, 0)
				showCached()
			} catch (e: CancellationException) {
				result.cancel(e)
				throw e
			} catch (e: Exception) {
				result.completeExceptionally(e)
				viewBinding.scanStatus.setText(R.string.scan_image_failed)
			} finally {
				if (imageReady === result) {
					loading = false
					updateControls()
				}
			}
		}
	}

	private suspend fun loadImage(index: Int): ScanPageImage {
		val imageUri = if (index == initialIndex) initialUri else pageLoader.loadPageImage(chapter[index].toMangaPage())
		return withContext(Dispatchers.IO) { ScanPageImage.decode(this@ScanPageActivity, imageUri) }
	}

	private fun language() = languages[viewBinding.sourceLanguage.selectedItemPosition.coerceIn(languages.indices)]

	private fun prepareLanguage(): ScanLanguage = language().also { selected ->
		preferences.edit().putString(LAST_LANGUAGE, selected.code).apply()
		if (cacheLanguage != selected) {
			chapterResults.clear()
			cacheLanguage = selected
		}
	}

	private fun showCached() {
		applyResults(chapterResults[pageIndex].takeIf { language() == cacheLanguage })
	}

	private fun applyResults(result: List<ScanTranslation>?) {
		translations = result.orEmpty()
		viewBinding.scanImage.showBlocks(translations)
		viewBinding.scanImage.cleanupPatches = emptyList()
		viewBinding.scanImage.showTranslation = true
		viewBinding.toggleScan.setText(R.string.scan_original)
		viewBinding.scanStatus.text = when {
			result == null -> getString(R.string.scan_hint)
			result.isEmpty() -> getString(if (language() == ScanLanguage.AUTO) R.string.scan_auto_no_text else R.string.scan_no_text)
			language() == ScanLanguage.AUTO -> getString(R.string.scan_detected, getString(result.first().sourceLanguage.label), result.size)
			else -> resources.getQuantityString(R.plurals.scan_result_count, result.size, result.size)
		}
		updateControls()
	}

	private fun startScan(region: Rect? = null) {
		val image = viewBinding.scanImage.page ?: return
		val language = prepareLanguage()
		runScan {
			val result = OnDevicePageTranslation(language).use { session ->
				session.scan(image, region) { status -> withContext(Dispatchers.Main) { viewBinding.scanStatus.setText(status) } }
			}
			if (region == null) chapterResults[pageIndex] = result
			applyResults(result)
		}
	}

	private fun startChapter() {
		if (chapter.size < 2) return
		val language = prepareLanguage()
		runScan {
			var position = 0
			val summary = OnDevicePageTranslation(language).use { session ->
				translateChapterPages(
					pageCount = chapter.size,
					cached = chapterResults::containsKey,
					onPageStarted = { done, total ->
						position = done
						viewBinding.scanStatus.text = getString(R.string.scan_chapter_progress, done, total)
					},
					translate = { index ->
						val visible = viewBinding.scanImage.page.takeIf { index == pageIndex }
						val image = visible ?: loadImage(index)
						try {
							session.scan(image) { status ->
								withContext(Dispatchers.Main) {
									viewBinding.scanStatus.text = getString(R.string.scan_chapter_stage, position, chapter.size, getString(status))
								}
							}
						} finally {
							if (visible == null) image.recycle()
						}
					},
					onResult = { index, blocks -> chapterResults[index] = blocks },
				)
			}
			showCached()
			viewBinding.scanStatus.text = getString(R.string.scan_chapter_done, summary.succeeded, summary.failed)
		}
	}

	private fun runScan(block: suspend () -> Unit) {
		if (scanning || loading) return
		scanning = true
		setCropMode(false)
		updateControls()
		scanJob = lifecycleScope.launch {
			try {
				block()
			} catch (e: CancellationException) {
				showCached()
				viewBinding.scanStatus.setText(R.string.scan_cancelled)
				throw e
			} catch (_: Exception) {
				showCached()
				viewBinding.scanStatus.setText(R.string.scan_failed)
			} finally {
				scanning = false
				updateControls()
			}
		}
	}

	private fun toggleCleanup() {
		val view = viewBinding.scanImage
		val image = view.page ?: return
		if (view.cleanupPatches.isNotEmpty()) {
			view.cleanupPatches = emptyList()
			viewBinding.scanStatus.setText(R.string.scan_cleanup_closed)
			updateControls()
			return
		}
		val result = translations
		if (result.isEmpty()) return
		runScan {
			viewBinding.scanStatus.setText(R.string.scan_cleaning)
			val patches = withContext(Dispatchers.Default) { makeTextPatches(image, result) }
			view.cleanupPatches = patches
			viewBinding.scanStatus.text = if (patches.isEmpty()) getString(R.string.scan_cleanup_no_flat)
			else getString(R.string.scan_cleanup_count, patches.size, result.size)
		}
	}

	private fun saveCleanPage(uri: Uri) {
		val view = viewBinding.scanImage
		val image = view.page
		val patches = view.cleanupPatches
		if (image == null || patches.isEmpty()) {
			Toast.makeText(this, R.string.scan_cleanup_save_failed, Toast.LENGTH_LONG).show()
			return
		}
		lifecycleScope.launch {
			try {
				withContext(Dispatchers.IO) {
					val bitmap = image.crop(Rect(0, 0, image.width, image.height))
					try {
						val canvas = Canvas(bitmap)
						for ((box, patch) in patches) canvas.drawBitmap(patch, null, box, null)
						val output = contentResolver.openOutputStream(uri) ?: throw IOException("Cannot open destination")
						output.use { if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) throw IOException("PNG export failed") }
					} finally { bitmap.recycle() }
				}
				Toast.makeText(this@ScanPageActivity, R.string.scan_cleanup_saved, Toast.LENGTH_SHORT).show()
			} catch (e: CancellationException) {
				throw e
			} catch (_: Exception) {
				Toast.makeText(this@ScanPageActivity, R.string.scan_cleanup_save_failed, Toast.LENGTH_LONG).show()
			}
		}
	}

	private fun showTranscript() {
		val message = translations.joinToString("\n\n") { "${it.translated}\n${it.original}" }
		MaterialAlertDialogBuilder(this).setTitle(R.string.scan_transcript).setMessage(message)
			.setPositiveButton(android.R.string.ok, null).show()
	}

	private fun setCropMode(enabled: Boolean) {
		viewBinding.scanImage.cropMode = enabled
		viewBinding.startCrop.setText(if (enabled) R.string.scan_exit_crop else R.string.scan_crop)
		if (enabled) viewBinding.scanStatus.setText(R.string.scan_crop_hint)
		else if (translations.isEmpty()) viewBinding.scanStatus.setText(R.string.scan_hint)
		updateControls()
	}

	private fun updateControls() = with(viewBinding) {
		val hasImage = scanImage.page != null
		val busy = loading || scanning
		val crop = scanImage.cropMode
		val hasSelection = scanImage.selection != null
		scanProgress.isVisible = busy
		scanNavigation.isVisible = chapter.size > 1
		scanPrev.isEnabled = !busy && pageIndex > 0
		scanNext.isEnabled = !busy && pageIndex < chapter.lastIndex
		scanRetry.isVisible = !busy && !hasImage
		cancelScanWork.isVisible = scanning
		startChapterScan.isVisible = chapter.size > 1
		startChapterScan.isEnabled = !busy && !crop
		exportScanChapter.isVisible = !busy && !crop && chapter.size > 1 && chapterResults.isNotEmpty() && cacheLanguage == language()
		sourceLanguage.isEnabled = !busy
		startScan.isEnabled = !busy && hasImage && !crop
		startCrop.isEnabled = !busy && hasImage
		saveScanCrop.isVisible = crop
		saveScanCrop.isEnabled = !busy && hasSelection
		scanRegion.isVisible = crop
		scanRegion.isEnabled = !busy && hasSelection
		val cleaned = scanImage.cleanupPatches.isNotEmpty()
		cleanScanText.isVisible = !busy && !crop && translations.isNotEmpty()
		cleanScanText.setText(if (cleaned) R.string.scan_end_cleanup else R.string.scan_clean_text)
		saveCleanScan.isVisible = !busy && !crop && cleaned
		toggleScan.isVisible = cleanScanText.isVisible && !cleaned
		showScanText.isVisible = cleanScanText.isVisible
	}

	override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
		val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
		v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
		return insets
	}

	override fun onSaveInstanceState(outState: Bundle) {
		super.onSaveInstanceState(outState)
		outState.putParcelable(STATE_EXPORT, exportRegion)
		outState.putInt(STATE_PAGE, pageIndex)
	}

	private fun exportChapter(uri: Uri) {
		val results = chapterResults.toSortedMap()
		val source = cacheLanguage?.code
		val pageCount = chapter.size
		if (source == null || results.isEmpty()) {
			Toast.makeText(this, R.string.scan_chapter_export_failed, Toast.LENGTH_LONG).show()
			return
		}
		lifecycleScope.launch {
			try {
				withContext(Dispatchers.IO) {
					val pages = JSONArray()
					for ((index, blocks) in results) {
						val text = JSONArray()
						for (block in blocks) {
							text.put(JSONObject().put("original", block.original).put("translated", block.translated))
						}
						val jsonPage = JSONObject().put("page", index + 1).put("text", text)
						blocks.firstOrNull()?.let { jsonPage.put("detectedLanguage", it.sourceLanguage.code) }
						pages.put(jsonPage)
					}
					val document = JSONObject().put("formatVersion", 1).put("sourceLanguage", source)
						.put("targetLanguage", "id").put("chapterPageCount", pageCount).put("pages", pages)
					val stream = contentResolver.openOutputStream(uri) ?: throw IOException("Cannot open destination")
					stream.bufferedWriter().use { it.write(document.toString(2)) }
				}
				Toast.makeText(this@ScanPageActivity, R.string.scan_chapter_export_saved, Toast.LENGTH_SHORT).show()
			} catch (e: CancellationException) {
				throw e
			} catch (_: Exception) {
				Toast.makeText(this@ScanPageActivity, R.string.scan_chapter_export_failed, Toast.LENGTH_LONG).show()
			}
		}
	}

	private fun export(uri: Uri, region: Rect, source: CompletableDeferred<ScanPageImage>) {
		lifecycleScope.launch {
			try {
				val page = source.await()
				withContext(Dispatchers.IO) {
					val bitmap = page.crop(region)
					try {
						val output = contentResolver.openOutputStream(uri) ?: throw IOException("Cannot open destination")
						output.use { if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) throw IOException("PNG export failed") }
					} finally { bitmap.recycle() }
				}
				Toast.makeText(this@ScanPageActivity, R.string.scan_crop_saved, Toast.LENGTH_SHORT).show()
			} catch (e: CancellationException) {
				throw e
			} catch (_: Exception) {
				Toast.makeText(this@ScanPageActivity, R.string.scan_crop_failed, Toast.LENGTH_LONG).show()
			}
		}
	}

	override fun isNsfwContent() = flowOf(intent.getBooleanExtra(EXTRA_NSFW, false))

	internal companion object {
		private const val EXTRA_IMAGE = "scan_image"
		private const val EXTRA_NSFW = "scan_nsfw"
		private const val EXTRA_CHAPTER = "scan_chapter"
		private const val EXTRA_INDEX = "scan_index"
		private const val LAST_LANGUAGE = "source_language"
		private const val STATE_EXPORT = "export_region"
		private const val STATE_PAGE = "current_page"

		fun intent(context: Context, image: Uri, isNsfw: Boolean, chapter: List<ReaderPage>, index: Int): Intent {
			val intent = Intent(context, ScanPageActivity::class.java).putExtra(EXTRA_IMAGE, image.toString())
				.putExtra(EXTRA_NSFW, isNsfw)
			if (chapter.size in 2..500 && index in chapter.indices) {
				// Keep chapter navigation below Binder's transaction limit; the single page remains usable.
				val parcel = Parcel.obtain()
				try {
					parcel.writeTypedList(chapter)
					if (parcel.dataSize() < 350_000) {
						intent.putParcelableArrayListExtra(EXTRA_CHAPTER, ArrayList(chapter)).putExtra(EXTRA_INDEX, index)
					}
				} finally { parcel.recycle() }
			}
			return intent
		}
	}
}
