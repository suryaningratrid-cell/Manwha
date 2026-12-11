package org.koitharu.kotatsu.reader.ui.scan

import kotlin.math.abs

/** Estimates flat paper color from the border and removes contrasting marks only inside the OCR box. */
internal fun cleanTextPixels(pixels: IntArray, width: Int, height: Int, margin: Int): Int {
	if (width <= margin * 2 || height <= margin * 2 || margin < 1) return 0
	val border = buildList {
		for (x in 0 until width) {
			add(pixels[x]); add(pixels[(height - 1) * width + x])
		}
		for (y in 1 until height - 1) {
			add(pixels[y * width]); add(pixels[y * width + width - 1])
		}
	}
	val opaque = border.filter { (it ushr 24) >= 240 }
	if (opaque.size < border.size * 0.9) return 0
	fun median(shift: Int) = opaque.map { (it ushr shift) and 255 }.sorted()[opaque.size / 2]
	val r = median(16)
	val g = median(8)
	val b = median(0)
	fun difference(value: Int) = maxOf(abs(((value ushr 16) and 255) - r), abs(((value ushr 8) and 255) - g), abs((value and 255) - b))
	if (opaque.count { difference(it) <= 24 } < opaque.size * 0.86) return 0
	val background = (0xff shl 24) or (r shl 16) or (g shl 8) or b
	var cleaned = 0
	for (y in margin until height - margin) {
		for (x in margin until width - margin) {
			val index = y * width + x
			if ((pixels[index] ushr 24) >= 240 && difference(pixels[index]) > 12) {
				pixels[index] = background
				cleaned++
			}
		}
	}
	return cleaned
}
