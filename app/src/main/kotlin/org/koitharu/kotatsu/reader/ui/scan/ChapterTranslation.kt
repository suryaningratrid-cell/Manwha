// Sequential, cancellation-aware page loop adapted from Tachiyomi AT's ChapterTranslator (Apache-2.0).
package org.koitharu.kotatsu.reader.ui.scan

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal data class ChapterScanSummary(val succeeded: Int, val failed: Int)

internal suspend fun <T> translateChapterPages(
	pageCount: Int,
	cached: (Int) -> Boolean,
	onPageStarted: (Int, Int) -> Unit,
	translate: suspend (Int) -> T,
	onResult: (Int, T) -> Unit,
): ChapterScanSummary {
	var succeeded = 0
	var failed = 0
	for (page in 0 until pageCount) {
		currentCoroutineContext().ensureActive()
		if (cached(page)) {
			succeeded++
			continue
		}
		onPageStarted(page + 1, pageCount)
		val result = try {
			translate(page)
		} catch (e: CancellationException) {
			throw e
		} catch (e: ModelPreparationException) {
			throw e
		} catch (_: Exception) {
			failed++
			continue
		}
		onResult(page, result)
		succeeded++
	}
	return ChapterScanSummary(succeeded, failed)
}
