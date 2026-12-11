package org.koitharu.kotatsu.reader.ui.scan

import android.graphics.Rect
import androidx.annotation.StringRes
import com.google.mlkit.nl.translate.TranslateLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koitharu.kotatsu.R
import kotlin.math.roundToInt

internal enum class ScanLanguage(val code: String, @param:StringRes val label: Int) {
	KOREAN(TranslateLanguage.KOREAN, R.string.scan_korean),
	ENGLISH(TranslateLanguage.ENGLISH, R.string.scan_english),
	JAPANESE(TranslateLanguage.JAPANESE, R.string.scan_japanese),
	CHINESE(TranslateLanguage.CHINESE, R.string.scan_chinese),
}

internal data class ScanTranslation(val box: Rect, val original: String, val translated: String, val background: Int)

/** Reuses both ML Kit clients while processing one or more pages sequentially. */
internal class OnDevicePageTranslation(language: ScanLanguage) : AutoCloseable {
	private val ocr = MlKitReaderOcrEngine(language.code)
	private val translator = MLKitTranslator(language)

	suspend fun scan(page: ScanPageImage, region: Rect? = null, onStatus: suspend (Int) -> Unit): List<ScanTranslation> =
		withContext(Dispatchers.Default) {
			onStatus(R.string.scan_recognizing)
			val blocks = PageTranslationHelper.smartMergeBlocks(ocr.recognize(page, region))
			if (blocks.isEmpty()) return@withContext emptyList()
			onStatus(R.string.scan_downloading)
			translator.prepare()
			onStatus(R.string.scan_translating)
			blocks.sortedWith(compareBy({ it.y }, { it.x })).map { block ->
				val box = Rect(block.x.roundToInt(), block.y.roundToInt(), (block.x + block.width).roundToInt(),
					(block.y + block.height).roundToInt())
				ScanTranslation(box, block.text, translator.translate(block), page.maskColor(box))
			}
		}

	override fun close() {
		try { ocr.close() } finally { translator.close() }
	}
}
