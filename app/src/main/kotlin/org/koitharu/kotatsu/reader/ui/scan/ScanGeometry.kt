package org.koitharu.kotatsu.reader.ui.scan

internal object ScanGeometry {
	const val MAX_PIXELS = 6_000_000L
	private const val MAX_WIDTH = 1280
	private const val MAX_HEIGHT = 24_000
	private const val BAND = 1280
	private const val MARGIN = 192

	fun sampleSize(width: Int, height: Int): Int {
		require(width > 0 && height > 0)
		var sample = 1
		while (true) {
			val w = (width.toLong() + sample - 1) / sample
			val h = (height.toLong() + sample - 1) / sample
			if (w <= MAX_WIDTH && h <= MAX_HEIGHT && w * h <= MAX_PIXELS) return sample
			sample *= 2
		}
	}

	fun bands(height: Int): List<Band> = (0 until height step BAND).map { top ->
		val bottom = (top + BAND).coerceAtMost(height)
		Band(top, bottom, (top - MARGIN).coerceAtLeast(0), (bottom + MARGIN).coerceAtMost(height))
	}

	data class Band(val top: Int, val bottom: Int, val scanTop: Int, val scanBottom: Int) {
		fun owns(center: Int) = center in top until bottom
	}
}
