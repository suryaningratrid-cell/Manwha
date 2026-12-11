package org.koitharu.kotatsu.reader.ui.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanGeometryTest {
	@Test fun typicalPageKeepsOriginalResolution() {
		assertEquals(1, ScanGeometry.sampleSize(800, 1280))
	}

	@Test fun tallPageIsBoundedBeforeDecode() {
		val width = 1200
		val height = 22_000
		val sample = ScanGeometry.sampleSize(width, height)
		assertEquals(4, sample)
		assertTrue((width / sample).toLong() * (height / sample) <= ScanGeometry.MAX_PIXELS)
	}

	@Test fun finalPartialBandAndScanOverlapStayInBounds() {
		val bands = ScanGeometry.bands(3300)
		assertEquals(3, bands.size)
		assertEquals(0, bands.first().scanTop)
		assertEquals(3300, bands.last().scanBottom)
		assertTrue(bands[0].scanBottom > bands[1].top)
		assertTrue(bands[1].scanTop < bands[0].bottom)
		assertFalse(bands[0].owns(1280))
		assertTrue(bands[1].owns(1280))
		for (y in 0 until 3300) assertEquals(1, bands.count { it.owns(y) })
	}
}
