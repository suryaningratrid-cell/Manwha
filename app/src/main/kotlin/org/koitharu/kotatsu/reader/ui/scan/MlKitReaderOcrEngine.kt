// Adapted from Kototoro's MlKitReaderOcrEngine (Apache-2.0). See docs/sumber-kode.md.
package org.koitharu.kotatsu.reader.ui.scan

import android.graphics.Rect
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.japanese.JapaneseTextRecognizerOptions
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

internal class MlKitReaderOcrEngine(sourceLang: String) : AutoCloseable {
    private val recognizer = recognizerFor(sourceLang)

    suspend fun recognize(page: ScanPageImage, region: Rect? = null): List<TranslationBlock> {
        val area = region ?: Rect(0, 0, page.width, page.height)
        return buildList {
            for (band in ScanGeometry.bands(area.height())) {
                val crop = Rect(area.left, area.top + band.scanTop, area.right, area.top + band.scanBottom)
                val bitmap = page.crop(crop)
                val task = recognizer.process(InputImage.fromBitmap(bitmap, 0))
                task.addOnCompleteListener({ it.run() }) { bitmap.recycle() }
                for (block in task.await().textBlocks) {
                    val bounds = block.boundingBox?.let(::Rect) ?: continue
                    bounds.offset(crop.left, crop.top)
                    if (!band.owns(bounds.centerY() - area.top) || !bounds.intersect(area) || block.text.isBlank()) continue
                    // Preserve the first recognized symbol's dimensions, as in the upstream OCR and translation block.
                    val symbol = block.lines.firstOrNull()?.elements?.firstOrNull()?.symbols?.firstOrNull()?.boundingBox
                    add(TranslationBlock(block.text.trim(), bounds.left.toFloat(), bounds.top.toFloat(),
                        bounds.width().toFloat(), bounds.height().toFloat(),
                        symbol?.width()?.toFloat() ?: 0f, symbol?.height()?.toFloat() ?: 0f,
                        block.lines.firstOrNull()?.angle ?: 0f))
                }
            }
        }
    }

    // The Latin recognizer reads Hangul as Latin garbage (#688), so every CJK source needs its own script model.
    private fun recognizerFor(sourceLang: String): TextRecognizer = when (sourceLang) {
        "ja" -> TextRecognition.getClient(JapaneseTextRecognizerOptions.Builder().build())
        "ko" -> TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())
        "zh", "zh-cn", "zh-hans", "zh-tw", "zh-hant" -> {
            TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
        }

        else -> TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    override fun close() = recognizer.close()
}
