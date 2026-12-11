package org.koitharu.kotatsu.reader.ui.scan

import android.graphics.Bitmap
import android.graphics.Rect
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal data class CleanedTextPatch(val box: Rect, val bitmap: Bitmap)

internal suspend fun makeTextPatches(page: ScanPageImage, results: List<ScanTranslation>): List<CleanedTextPatch> {
	val result = ArrayList<CleanedTextPatch>()
	var budget = 1_400_000L
	val margin = 3
	try {
		for (item in results) {
			currentCoroutineContext().ensureActive()
			val bounds = Rect(item.box).apply { inset(-margin, -margin) }
			// If the area touches an image edge, there is no reliable surrounding background sample.
			if (!Rect(0, 0, page.width, page.height).contains(bounds)) continue
			val width = bounds.width()
			val height = bounds.height()
			val area = width.toLong() * height
			if (area !in 1..minOf(budget, 250_000L)) continue
			val source = page.crop(bounds)
			val pixels = IntArray(area.toInt())
			try { source.getPixels(pixels, 0, width, 0, 0, width, height) } finally { source.recycle() }
			if (cleanTextPixels(pixels, width, height, margin) == 0) continue
			result += CleanedTextPatch(bounds, Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888))
			budget -= area
		}
		return result
	} catch (error: Throwable) {
		result.forEach { it.bitmap.recycle() }
		throw error
	}
}
