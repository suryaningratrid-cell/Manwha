package org.koitharu.kotatsu.reader.ui.scan

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoLanguageCleanupTest {
	@Test fun scriptEvidencePrefersMatchingRecognizers() {
		assertTrue(scriptEvidence("ko", listOf("안녕하세요")) > scriptEvidence("en", listOf("faux text")))
		assertTrue(scriptEvidence("ja", listOf("こんにちは世界")) > scriptEvidence("zh", listOf("你好世界")))
		assertEquals(0, scriptEvidence("ja", listOf("你好世界")))
		assertEquals(0, scriptEvidence("en", listOf("!?123")))
	}

	@Test fun removesContrastingMarksOnFlatPaperWithoutTouchingBorder() {
		val white = 0xfffafafa.toInt()
		val black = 0xff121212.toInt()
		val pixels = IntArray(100) { white }
		pixels[44] = black
		pixels[45] = black
		assertEquals(2, cleanTextPixels(pixels, 10, 10, 2))
		assertArrayEquals(IntArray(100) { white }, pixels)
	}

	@Test fun complexOrTransparentBackgroundIsNotChanged() {
		val pixels = IntArray(100) { if (it % 2 == 0) 0xffabcdef.toInt() else 0xff171923.toInt() }
		val before = pixels.copyOf()
		assertEquals(0, cleanTextPixels(pixels, 10, 10, 2))
		assertArrayEquals(before, pixels)
		assertEquals(0, cleanTextPixels(IntArray(100), 10, 10, 2))
	}
}
