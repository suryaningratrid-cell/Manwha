package org.koitharu.kotatsu.reader.ui.scan

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChapterTranslationTest {
	@Test fun chapterResumesCachedPagesAndIsolatesBrokenImages() = runTest {
		val attempted = mutableListOf<Int>()
		val results = mutableMapOf(0 to "existing")
		val count = translateChapterPages(4, results::containsKey, { _, _ -> }, { page ->
			attempted += page
			check(page != 2) { "broken image" }
			"page $page"
		}, { page, translated -> results[page] = translated })
		assertEquals(listOf(1, 2, 3), attempted)
		assertEquals(setOf(0, 1, 3), results.keys)
		assertEquals(ChapterScanSummary(3, 1), count)
	}

	@Test fun cancellationKeepsCompletedResultsAndStopsBeforeNextPage() = runTest {
		val results = mutableListOf<Int>()
		val failure = runCatching {
			translateChapterPages(4, { false }, { _, _ -> }, { page ->
				if (page == 1) throw CancellationException("stop")
				page
			}, { _, result -> results.add(result) })
		}.exceptionOrNull()
		assertTrue(failure is CancellationException)
		assertEquals(listOf(0), results)
	}

	@Test fun transcribedLinesMergeWithoutMergingTheNeighboringColumn() {
		val blocks = listOf(
			TranslationBlock("Hello", 8f, 10f, 45f, 10f, 4f, 5f, 0f),
			TranslationBlock("there", 10f, 22f, 42f, 10f, 4f, 5f, 0f),
			TranslationBlock("other", 80f, 24f, 45f, 10f, 4f, 5f, 0f),
		)
		val result = PageTranslationHelper.smartMergeBlocks(blocks)
		assertEquals(listOf("Hello\nthere", "other"), result.map { it.text })
		assertEquals(22f, result.first().height, 0.001f)
	}
}
