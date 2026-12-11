package org.koitharu.kotatsu.reader.ui.scan

import android.graphics.Rect
import androidx.annotation.StringRes
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.japanese.JapaneseTextRecognizerOptions
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.koitharu.kotatsu.R

internal enum class ScanLanguage(val code: String, @param:StringRes val label: Int) {
	KOREAN(TranslateLanguage.KOREAN, R.string.scan_korean),
	ENGLISH(TranslateLanguage.ENGLISH, R.string.scan_english),
	JAPANESE(TranslateLanguage.JAPANESE, R.string.scan_japanese),
	CHINESE(TranslateLanguage.CHINESE, R.string.scan_chinese),
}

internal data class ScanTranslation(val box: Rect, val original: String, val translated: String)

internal class OnDevicePageTranslation {
	suspend fun scan(
		page: ScanPageImage,
		language: ScanLanguage,
		onStatus: suspend (Int) -> Unit,
	): List<ScanTranslation> = withContext(Dispatchers.Default) {
		onStatus(R.string.scan_recognizing)
		val recognizer = when (language) {
			ScanLanguage.KOREAN -> TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())
			ScanLanguage.JAPANESE -> TextRecognition.getClient(JapaneseTextRecognizerOptions.Builder().build())
			ScanLanguage.CHINESE -> TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
			ScanLanguage.ENGLISH -> TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
		}
		val blocks = try {
			ScanGeometry.bands(page.height).flatMap { band ->
				val bitmap = page.crop(Rect(0, band.scanTop, page.width, band.scanBottom))
				val task = recognizer.process(InputImage.fromBitmap(bitmap, 0))
				// ML Kit's Task can outlive a cancelled coroutine; only recycle after it finishes.
				task.addOnCompleteListener({ it.run() }) { bitmap.recycle() }
				task.await().textBlocks.mapNotNull { block ->
					val box = block.boundingBox?.let(::Rect) ?: return@mapNotNull null
					box.offset(0, band.scanTop)
					val text = block.text.replace(Regex("\\s+"), " ").trim()
					if (band.owns(box.centerY()) && text.isNotEmpty() && box.intersect(0, 0, page.width, page.height)) {
						box to text
					} else null
				}
			}
		} finally {
			recognizer.close()
		}
		if (blocks.isEmpty()) return@withContext emptyList()
		val client = Translation.getClient(TranslatorOptions.Builder()
			.setSourceLanguage(language.code)
			.setTargetLanguage(TranslateLanguage.INDONESIAN)
			.build())
		try {
			onStatus(R.string.scan_downloading)
			client.downloadModelIfNeeded(DownloadConditions.Builder().build()).await()
			onStatus(R.string.scan_translating)
			val cache = mutableMapOf<String, String>()
			blocks.sortedWith(compareBy({ it.first.top }, { it.first.left })).map { (box, text) ->
				ScanTranslation(box, text, cache[text] ?: client.translate(text).await().also { cache[text] = it })
			}
		} finally {
			client.close()
		}
	}
}
