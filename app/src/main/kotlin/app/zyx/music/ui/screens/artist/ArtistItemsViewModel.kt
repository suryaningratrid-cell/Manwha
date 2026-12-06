/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.screens.artist

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import app.zyx.music.artist.ArtistItemsPrefetcher
import app.zyx.music.constants.HideExplicitKey
import app.zyx.music.db.MusicDatabase
import app.zyx.music.extensions.filterBlockedArtists
import app.zyx.music.innertube.YouTube
import app.zyx.music.innertube.models.BrowseEndpoint
import app.zyx.music.innertube.models.filterExplicit
import app.zyx.music.innertube.pages.ArtistItemsPageLayout
import app.zyx.music.models.ItemsPage
import app.zyx.music.utils.dataStore
import app.zyx.music.utils.get
import app.zyx.music.utils.reportException
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ArtistItemsViewModel
    @Inject
    constructor(
        @ApplicationContext val context: Context,
        private val database: MusicDatabase,
        private val prefetcher: ArtistItemsPrefetcher,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        private val browseId = savedStateHandle.get<String>("browseId")!!
        private val params =
            savedStateHandle
                .get<String>("params")
                ?.takeUnless { it.isBlank() || it == "null" }

        val title = MutableStateFlow("")
        val itemsPage = MutableStateFlow<ItemsPage?>(null)
        val itemsLayout = MutableStateFlow(ArtistItemsPageLayout.LIST)

        val loadFailed = MutableStateFlow(false)

        init {
            retry()
        }

        fun retry() {
            Timber.tag("ArtistItemsTrace").d(
                "ViewModelLoadStart: browseId=$browseId, paramsPresent=${params != null}, paramsLength=${params?.length ?: 0}"
            )
            loadFailed.value = false
            viewModelScope.launch {
                val endpoint = BrowseEndpoint(browseId = browseId, params = params)
                (prefetcher.prefetched(endpoint)?.let { Result.success(it) } ?: YouTube.artistItems(endpoint))
                    .recoverCatching { error ->
                        if (error is CancellationException) throw error
                        delay(RETRY_DELAY_MS)
                        YouTube.artistItems(endpoint).getOrThrow()
                    }.onSuccess { artistItemsPage ->
                        title.value = artistItemsPage.title
                        itemsLayout.value = artistItemsPage.layout
                        val hideExplicit = context.dataStore.get(HideExplicitKey, false)
                        val blockedArtistIds = database.getBlockedArtistIds().toSet()

                        val rawCount = artistItemsPage.items.size
                        val distinctItems = artistItemsPage.items.distinctBy { it.id }
                        val distinctCount = distinctItems.size
                        val explicitFilteredItems = distinctItems.filterExplicit(hideExplicit)
                        val explicitFilteredCount = explicitFilteredItems.size
                        val blockedFilteredItems = explicitFilteredItems.filterBlockedArtists(blockedArtistIds)
                        val blockedFilteredCount = blockedFilteredItems.size
                        val publishedCount = blockedFilteredItems.size

                        Timber.tag("ArtistItemsTrace").d(
                            "ViewModelLoadSuccess: browseId=$browseId, title=\"${artistItemsPage.title}\", " +
                                "layout=${artistItemsPage.layout}, rawCount=$rawCount, distinctCount=$distinctCount, " +
                                "explicitFilteredCount=$explicitFilteredCount, blockedFilteredCount=$blockedFilteredCount, " +
                                "publishedCount=$publishedCount, continuationPresent=${artistItemsPage.continuation != null}"
                        )

                        itemsPage.value =
                            ItemsPage(
                                items = blockedFilteredItems,
                                continuation = artistItemsPage.continuation,
                            )
                    }.onFailure {
                        Timber.tag("ArtistItemsTrace").e(
                            it,
                            "ViewModelLoadError: browseId=$browseId, message=${it.message}"
                        )
                        reportException(it)
                        loadFailed.value = true
                    }
            }
        }

        fun loadMore() {
            viewModelScope.launch {
                val oldItemsPage = itemsPage.value ?: return@launch
                val continuation = oldItemsPage.continuation ?: return@launch
                Timber.tag("ArtistItemsTrace").d(
                    "ViewModelLoadMoreStart: browseId=$browseId, continuationLen=${continuation.length}"
                )
                YouTube
                    .artistItemsContinuation(continuation)
                    .onSuccess { artistItemsContinuationPage ->
                        val hideExplicit = context.dataStore.get(HideExplicitKey, false)
                        val blockedArtistIds = database.getBlockedArtistIds().toSet()

                        val prevPublishedCount = oldItemsPage.items.size
                        val rawContinuationCount = artistItemsContinuationPage.items.size
                        val combined = oldItemsPage.items + artistItemsContinuationPage.items
                        val distinctItems = combined.distinctBy { it.id }
                        val explicitFilteredItems = distinctItems.filterExplicit(hideExplicit)
                        val blockedFilteredItems = explicitFilteredItems.filterBlockedArtists(blockedArtistIds)
                        val publishedCount = blockedFilteredItems.size

                        Timber.tag("ArtistItemsTrace").d(
                            "ViewModelLoadMoreSuccess: browseId=$browseId, prevCount=$prevPublishedCount, " +
                                "rawContinuationCount=$rawContinuationCount, publishedCount=$publishedCount, " +
                                "continuationPresent=${artistItemsContinuationPage.continuation != null}"
                        )

                        itemsPage.update {
                            ItemsPage(
                                items = blockedFilteredItems,
                                continuation = artistItemsContinuationPage.continuation,
                            )
                        }
                    }.onFailure {
                        Timber.tag("ArtistItemsTrace").e(
                            it,
                            "ViewModelLoadMoreError: browseId=$browseId, message=${it.message}"
                        )
                        reportException(it)
                    }
            }
        }

        private companion object {
            const val RETRY_DELAY_MS = 1_000L
        }
    }
