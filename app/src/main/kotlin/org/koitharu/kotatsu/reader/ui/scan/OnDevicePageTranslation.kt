package org.koitharu.kotatsu.reader.ui.scan

import android.graphics.Rect
import androidx.annotation.StringRes
import com.google.mlkit.nl.translate.TranslateLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koitharu.kotatsu.R
import kotlin.math.roundToInt

internal enum class ScanLanguage(val code: String, @param:StringRes val label: Int) {
	AUTO("auto", R.string.scan_language_auto),
	KOREAN(TranslateLanguage.KOREAN, R.string.scan_korean),
	ENGLISH(TranslateLanguage.ENGLISH, R.string.scan_english),
	JAPANESE(TranslateLanguage.JAPANESE, R.string.scan_japanese),
	CHINESE(TranslateLanguage.CHINESE, R.string.scan_chinese),
}

internal data class ScanTranslation(val box: Rect, val original: String, val translated: String, val background: Int, val sourceLanguage: ScanLanguage)

/** Reuses both ML Kit clients while processing one or more pages sequentially. */
internal class OnDevicePageTranslation(private val language: ScanLanguage) : AutoCloseable {
	private val recognizers = mutableMapOf<ScanLanguage, MlKitReaderOcrEngine>()
	private val translators = mutableMapOf<ScanLanguage, MLKitTranslator>()

	suspend fun scan(page: ScanPageImage, region: Rect? = null, onStatus: suspend (Int) -> Unit): List<ScanTranslation> =
		withContext(Dispatchers.Default) {
			val (source, raw) = if (language == ScanLanguage.AUTO) {
				onStatus(R.string.scan_detecting)
				detect(page, region) ?: return@withContext emptyList()
			} else {
				onStatus(R.string.scan_recognizing)
				language to recognize(language, page, region)
			}
			val blocks = PageTranslationHelper.smartMergeBlocks(raw)
			if (blocks.isEmpty()) return@withContext emptyList()
			val translator = translators.getOrPut(source) { MLKitTranslator(source) }
			onStatus(R.string.scan_downloading)
			translator.prepare()
			onStatus(R.string.scan_translating)
			blocks.sortedWith(compareBy({ it.y }, { it.x })).map { block ->
				val box = Rect(block.x.roundToInt(), block.y.roundToInt(), (block.x + block.width).roundToInt(),
					(block.y + block.height).roundToInt())
				ScanTranslation(box, block.text, translator.translate(block), page.maskColor(box), source)
			}
		}

	private suspend fun recognize(source: ScanLanguage, page: ScanPageImage, region: Rect?) =
		recognizers.getOrPut(source) { MlKitReaderOcrEngine(source.code) }.recognize(page, region)

	private suspend fun detect(page: ScanPageImage, region: Rect?): Pair<ScanLanguage, List<TranslationBlock>>? {
		var best: Pair<ScanLanguage, List<TranslationBlock>>? = null
		var bestScore = 0
		var successfulModels = 0
		var error: Exception? = null
		for (candidate in ScanLanguage.entries) {
			if (candidate == ScanLanguage.AUTO) continue
			val blocks = try {
				recognize(candidate, page, region)
			} catch (e: CancellationException) {
				throw e
			} catch (e: Exception) {
				error = e
				continue
			}
			successfulModels++
			val score = scriptEvidence(candidate.code, blocks.map { it.text })
			if (score > bestScore) {
				bestScore = score
				best = candidate to blocks
			}
		}
		if (successfulModels == 0) error?.let { throw it }
		return best
	}

	override fun close() {
		try { recognizers.values.forEach { it.close() } } finally { translators.values.forEach { it.close() } }
	}
}
