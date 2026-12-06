/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.innertube

import app.zyx.music.innertube.browse.BrowseAlbumOps
import app.zyx.music.innertube.browse.BrowseArtistOps
import app.zyx.music.innertube.browse.BrowseChartItemConverter
import app.zyx.music.innertube.browse.BrowseChartsOps
import app.zyx.music.innertube.browse.BrowseFeedOps
import app.zyx.music.innertube.browse.BrowseGenericOps
import app.zyx.music.innertube.browse.BrowseLibraryOps
import app.zyx.music.innertube.browse.BrowsePlaylistOps
import app.zyx.music.innertube.browse.BrowseTwoRowItemConverter
import app.zyx.music.innertube.models.AlbumItem
import app.zyx.music.innertube.models.BrowseEndpoint
import app.zyx.music.innertube.models.MusicResponsiveListItemRenderer
import app.zyx.music.innertube.models.MusicTwoRowItemRenderer
import app.zyx.music.innertube.models.SongItem
import app.zyx.music.innertube.models.YTItem
import app.zyx.music.innertube.pages.AlbumPage
import app.zyx.music.innertube.pages.ArtistItemsContinuationPage
import app.zyx.music.innertube.pages.ArtistItemsPage
import app.zyx.music.innertube.pages.ArtistPage
import app.zyx.music.innertube.pages.BrowseResult
import app.zyx.music.innertube.pages.ChartsPage
import app.zyx.music.innertube.pages.ExplorePage
import app.zyx.music.innertube.pages.HistoryPage
import app.zyx.music.innertube.pages.HomePage
import app.zyx.music.innertube.pages.LibraryContinuationPage
import app.zyx.music.innertube.pages.LibraryPage
import app.zyx.music.innertube.pages.MoodAndGenres
import app.zyx.music.innertube.pages.PlaylistContinuationPage
import app.zyx.music.innertube.pages.PlaylistPage

object BrowseClient {
    var traceLogger: ((String) -> Unit)? = null

    suspend fun album(browseId: String, withSongs: Boolean = true): Result<AlbumPage> =
        BrowseAlbumOps.album(browseId, withSongs)

    suspend fun albumSongs(playlistId: String, album: AlbumItem? = null): Result<List<SongItem>> =
        BrowseAlbumOps.albumSongs(playlistId, album)

    suspend fun artist(browseId: String): Result<ArtistPage> =
        BrowseArtistOps.artist(browseId)

    suspend fun artistItems(endpoint: BrowseEndpoint): Result<ArtistItemsPage> =
        BrowseArtistOps.artistItems(endpoint)

    suspend fun artistItemsContinuation(continuation: String): Result<ArtistItemsContinuationPage> =
        BrowseArtistOps.artistItemsContinuation(continuation)

    suspend fun playlist(playlistId: String): Result<PlaylistPage> =
        BrowsePlaylistOps.playlist(playlistId)

    suspend fun playlistContinuation(continuation: String, playlistId: String? = null): Result<PlaylistContinuationPage> =
        BrowsePlaylistOps.playlistContinuation(continuation, playlistId)

    suspend fun home(continuation: String? = null, params: String? = null): Result<HomePage> =
        BrowseFeedOps.home(continuation, params)

    suspend fun explore(): Result<ExplorePage> = BrowseFeedOps.explore()

    suspend fun newReleaseAlbums(): Result<List<AlbumItem>> = BrowseFeedOps.newReleaseAlbums()

    suspend fun moodAndGenres(): Result<List<MoodAndGenres>> = BrowseFeedOps.moodAndGenres()

    suspend fun browse(browseId: String, params: String? = null): Result<BrowseResult> =
        BrowseGenericOps.browse(browseId, params)

    suspend fun library(browseId: String, tabIndex: Int = 0): Result<LibraryPage> =
        BrowseLibraryOps.library(browseId, tabIndex)

    suspend fun libraryContinuation(continuation: String): Result<LibraryContinuationPage> =
        BrowseLibraryOps.libraryContinuation(continuation)

    suspend fun libraryRecentActivity(): Result<LibraryPage> =
        BrowseLibraryOps.libraryRecentActivity()

    suspend fun getChartsPage(continuation: String? = null): Result<ChartsPage> =
        BrowseChartsOps.getChartsPage(continuation)

    suspend fun musicHistory(): Result<HistoryPage> = BrowseLibraryOps.musicHistory()

    internal fun convertToChartItem(renderer: MusicResponsiveListItemRenderer): YTItem? =
        BrowseChartItemConverter.convertToChartItem(renderer)

    internal fun convertMusicTwoRowItem(renderer: MusicTwoRowItemRenderer): YTItem? =
        BrowseTwoRowItemConverter.convertMusicTwoRowItem(renderer)
}
