package org.koitharu.kotatsu.reader.ui.scan

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import androidx.core.os.BundleCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.ui.BaseActivity
import org.koitharu.kotatsu.databinding.ActivityScanPageBinding
import java.io.IOException

class ScanPageActivity : BaseActivity<ActivityScanPageBinding>() {
	private val decodedPage = CompletableDeferred<ScanPageImage>()
	private val languages = ScanLanguage.entries
	private var translations = emptyList<ScanTranslation>()
	private var scanJob: Job? = null
	private var exportRegion: Rect? = null
	private val preferences by lazy { getSharedPreferences("page_scan", Context.MODE_PRIVATE) }

	private val createPng = registerForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
		val region = exportRegion
		exportRegion = null
		if (uri != null && region != null) export(uri, region)
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		val uri = intent.getStringExtra(EXTRA_IMAGE)?.toUri() ?: return finish()
		exportRegion = savedInstanceState?.let { BundleCompat.getParcelable(it, STATE_EXPORT, Rect::class.java) }
		val binding = ActivityScanPageBinding.inflate(layoutInflater)
		setContentView(binding)
		binding.closeScan.setOnClickListener { finish() }
		binding.sourceLanguage.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
			languages.map { getString(it.label) })
		val selected = preferences.getString(LAST_LANGUAGE, ScanLanguage.KOREAN.code)
		binding.sourceLanguage.setSelection(languages.indexOfFirst { it.code == selected }.coerceAtLeast(0))
		binding.startScan.setOnClickListener { startScan() }
		binding.toggleScan.setOnClickListener {
			binding.scanImage.showTranslation = !binding.scanImage.showTranslation
			binding.toggleScan.setText(if (binding.scanImage.showTranslation) R.string.scan_original else R.string.scan_overlay)
		}
		binding.showScanText.setOnClickListener { showTranscript() }
		binding.startCrop.setOnClickListener { setCropMode(!binding.scanImage.cropMode) }
		binding.scanImage.onSelectionChanged = { binding.saveScanCrop.isEnabled = it != null }
		binding.saveScanCrop.setOnClickListener {
			val region = binding.scanImage.selection ?: return@setOnClickListener
			if (exportRegion == null) {
				exportRegion = Rect(region)
				createPng.launch("Manwha-panel-${System.currentTimeMillis()}.png")
			}
		}
		lifecycleScope.launch {
			try {
				val page = withContext(Dispatchers.IO) { ScanPageImage.decode(this@ScanPageActivity, uri) }
				decodedPage.complete(page)
				binding.scanImage.page = page
				binding.startScan.isEnabled = true
				binding.startCrop.isEnabled = true
				binding.scanStatus.setText(R.string.scan_hint)
			} catch (e: CancellationException) {
				throw e
			} catch (e: Exception) {
				decodedPage.completeExceptionally(e)
				binding.scanStatus.setText(R.string.scan_image_failed)
			} finally {
				binding.scanProgress.isVisible = false
			}
		}
	}

	override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
		val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
		v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
		return insets
	}

	override fun onSaveInstanceState(outState: Bundle) {
		super.onSaveInstanceState(outState)
		outState.putParcelable(STATE_EXPORT, exportRegion)
	}

	private fun startScan() {
		if (scanJob?.isActive == true) return
		val binding = viewBinding
		val image = binding.scanImage.page ?: return
		val language = languages[binding.sourceLanguage.selectedItemPosition.coerceAtLeast(0)]
		preferences.edit().putString(LAST_LANGUAGE, language.code).apply()
		setCropMode(false)
		translations = emptyList()
		binding.scanImage.showBlocks(emptyList())
		binding.toggleScan.isVisible = false
		binding.showScanText.isVisible = false
		binding.startScan.isEnabled = false
		binding.startCrop.isEnabled = false
		binding.sourceLanguage.isEnabled = false
		binding.scanProgress.isVisible = true
		scanJob = lifecycleScope.launch {
			try {
				translations = OnDevicePageTranslation().scan(image, language) { status ->
					withContext(Dispatchers.Main) { binding.scanStatus.setText(status) }
				}
				binding.scanImage.showBlocks(translations)
				binding.scanImage.showTranslation = true
				binding.toggleScan.setText(R.string.scan_original)
				binding.scanStatus.text = if (translations.isEmpty()) getString(R.string.scan_no_text)
				else resources.getQuantityString(R.plurals.scan_result_count, translations.size, translations.size)
			} catch (e: CancellationException) {
				throw e
			} catch (e: Exception) {
				binding.scanStatus.setText(R.string.scan_failed)
			} finally {
				binding.toggleScan.isVisible = translations.isNotEmpty()
				binding.showScanText.isVisible = translations.isNotEmpty()
				binding.startScan.isEnabled = true
				binding.startCrop.isEnabled = true
				binding.sourceLanguage.isEnabled = true
				binding.scanProgress.isVisible = false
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
		viewBinding.saveScanCrop.isVisible = enabled
		viewBinding.saveScanCrop.isEnabled = false
		viewBinding.toggleScan.isVisible = !enabled && translations.isNotEmpty()
		viewBinding.showScanText.isVisible = !enabled && translations.isNotEmpty()
		if (enabled) viewBinding.scanStatus.setText(R.string.scan_crop_hint)
		else if (translations.isEmpty()) viewBinding.scanStatus.setText(R.string.scan_hint)
		else viewBinding.scanStatus.text = resources.getQuantityString(R.plurals.scan_result_count, translations.size, translations.size)
	}

	private fun export(uri: Uri, region: Rect) {
		lifecycleScope.launch {
			try {
				val page = decodedPage.await()
				withContext(Dispatchers.IO) {
					val bitmap = page.crop(region)
					try {
						val output = contentResolver.openOutputStream(uri) ?: throw IOException("Cannot open destination")
						output.use { if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) throw IOException("PNG export failed") }
					} finally {
						bitmap.recycle()
					}
				}
				Toast.makeText(this@ScanPageActivity, R.string.scan_crop_saved, Toast.LENGTH_SHORT).show()
			} catch (e: CancellationException) {
				throw e
			} catch (e: Exception) {
				Toast.makeText(this@ScanPageActivity, R.string.scan_crop_failed, Toast.LENGTH_LONG).show()
			}
		}
	}

	override fun isNsfwContent() = flowOf(intent.getBooleanExtra(EXTRA_NSFW, false))

	internal companion object {
		private const val EXTRA_IMAGE = "scan_image"
		private const val EXTRA_NSFW = "scan_nsfw"

		fun intent(context: Context, image: Uri, isNsfw: Boolean): Intent = Intent(context, ScanPageActivity::class.java)
			.putExtra(EXTRA_IMAGE, image.toString())
			.putExtra(EXTRA_NSFW, isNsfw)

		private const val LAST_LANGUAGE = "source_language"
		private const val STATE_EXPORT = "export_region"
	}
}
