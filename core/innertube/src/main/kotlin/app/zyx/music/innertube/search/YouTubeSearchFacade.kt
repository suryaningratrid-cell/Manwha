/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.innertube.search

import app.zyx.music.innertube.SearchFilter
import app.zyx.music.innertube.models.SearchSuggestions
import app.zyx.music.innertube.pages.SearchResult
import app.zyx.music.innertube.pages.SearchSummaryPage

interface YouTubeSearchFacade {
    suspend fun searchSuggestions(query: String): Result<SearchSuggestions>

    suspend fun searchSummary(
        query: String,
        useAccountContext: Boolean = true,
    ): Result<SearchSummaryPage>

    suspend fun search(
        query: String,
        filter: SearchFilter? = null,
        useAccountContext: Boolean = true,
    ): Result<SearchResult>

    suspend fun searchContinuation(
        continuation: String,
        useAccountContext: Boolean = true,
    ): Result<SearchResult>
}
