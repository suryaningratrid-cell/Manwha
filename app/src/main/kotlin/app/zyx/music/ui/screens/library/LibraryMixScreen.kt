/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.screens.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import app.zyx.music.ui.main.LocalDatabase
import app.zyx.music.LocalPlayerAwareWindowInsets
import app.zyx.music.ui.main.LocalPlayerConnection
import app.zyx.music.R
import app.zyx.music.constants.EnableSpotifyKey
import app.zyx.music.constants.LibraryFilter
import app.zyx.music.constants.LikeSource
import app.zyx.music.constants.SpotifySpDcKey
import app.zyx.music.extensions.toMediaItem
import app.zyx.music.playback.queues.ListQueue
import app.zyx.music.spotify.Spotify
import app.zyx.music.spotify.SpotifyAccountViewModel
import app.zyx.music.spotify.SpotifyLikedSongsQueue
import app.zyx.music.spotify.SpotifyLibraryViewModel
import app.zyx.music.spotify.SpotifyPlaybackResolver
import app.zyx.music.ui.component.ExpressivePullToRefreshBox
import app.zyx.music.ui.settings.SettingsDimensions
import app.zyx.music.utils.rememberPreference

@Composable
fun LibraryMixScreen(
    navController: NavController,
    filterContent: (@Composable () -> Unit)?,
    selectedTagIds: Set<String>,
    onTabSelected: (LibraryFilter) -> Unit,
    viewModel: LibraryMixViewModel = hiltViewModel(),
    spotifyLibraryViewModel: SpotifyLibraryViewModel = hiltViewModel(),
    spotifyAccountViewModel: SpotifyAccountViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val coroutineScope = rememberCoroutineScope()
    val database = LocalDatabase.current

    val likedSongsCount by database.likedSongsCount(LikeSource.YTM).collectAsState(initial = 0)

    val artists by viewModel.artists.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val spotifyPlaylists by spotifyLibraryViewModel.playlists.collectAsStateWithLifecycle()
    val spotifyAccountState by spotifyAccountViewModel.uiState.collectAsStateWithLifecycle()
    val likedSongsTotal by spotifyLibraryViewModel.likedSongsTotal.collectAsStateWithLifecycle()
    val (enableSpotify) = rememberPreference(EnableSpotifyKey, true)
    val spDc by rememberPreference(SpotifySpDcKey, defaultValue = "")
    val isSpotifyActive = enableSpotify && (spotifyAccountState.isAuthenticated || spDc.isNotBlank())

    val filteredPlaylistIds by database
        .playlistIdsByTags(
            if (selectedTagIds.isEmpty()) emptyList() else selectedTagIds.toList(),
        ).collectAsState(initial = emptyList())

    val visiblePlaylists =
        remember(playlists, selectedTagIds, filteredPlaylistIds) {
            playlists.filter { playlist ->
                val name = playlist.playlist.name
                val matchesName = !name.contains("episode", ignoreCase = true)
                val matchesTags = selectedTagIds.isEmpty() || playlist.id in filteredPlaylistIds
                matchesName && matchesTags
            }
        }
    val visibleSpotifyPlaylists =
        remember(isSpotifyActive, spotifyPlaylists) {
            if (isSpotifyActive) {
                spotifyPlaylists
            } else {
                emptyList()
            }
        }

    ExpressivePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.syncAllLibrary() },
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = rememberLazyListState(),
            verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SectionSpacing),
            contentPadding = LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Bottom).asPaddingValues(),
            modifier = Modifier.fillMaxSize(),
        ) {
            shortcutsSection(
                likedSongsCount = likedSongsCount,
                onOpenLiked = { navController.navigate("auto_playlist/liked") },
                onOpenDownloads = { navController.navigate("auto_playlist/downloaded") },
                onOpenCache = { navController.navigate("cache_playlist/cached") },
                onOpenLocal = { navController.navigate("local_songs") },
            )

            // Playlists Row
            playlistsRowSection(
                visiblePlaylists = visiblePlaylists,
                visibleSpotifyPlaylists = visibleSpotifyPlaylists,
                isSpotifyActive = isSpotifyActive,
                likedSongsTotal = likedSongsTotal,
                onOpenPlaylist = { playlist ->
                    if (!playlist.playlist.isEditable && playlist.playlist.browseId?.startsWith("VL") == true &&
                        (playlist.songCount == 0 || playlist.playlist.remoteSongCount == 0)
                    ) {
                        navController.navigate("online_playlist/${playlist.playlist.browseId}")
                    } else {
                        navController.navigate("local_playlist/${playlist.id}")
                    }
                },
                onPlayPlaylist = { playlist ->
                    playerConnection.let { conn ->
                        coroutineScope.launch {
                            database.playlistSongs(playlist.id).firstOrNull()?.let { songs ->
                                if (songs.isNotEmpty()) {
                                    conn.playQueue(
                                        ListQueue(items = songs.map { it.song.toMediaItem() }),
                                    )
                                }
                            }
                        }
                    }
                },
                onPlaySpotifyLiked = {
                    playerConnection.let { conn ->
                        coroutineScope.launch {
                            val preloadTrack = Spotify.likedSongs(limit = 1, offset = 0).getOrNull()?.items?.firstOrNull()?.track
                            val preloadItem = preloadTrack?.let { SpotifyPlaybackResolver.resolveToMetadata(it) }
                            conn.playQueue(
                                SpotifyLikedSongsQueue(
                                    title = context.getString(R.string.spotify_liked_songs),
                                    preloadItem = preloadItem,
                                ),
                            )
                        }
                    }
                },
                onOpenSpotifyPlaylist = { playlist ->
                    navController.navigate("spotify_playlist/${playlist.id}")
                },
                onSeeAll = { onTabSelected(LibraryFilter.PLAYLISTS) },
                onOpenSpotifyLiked = { navController.navigate("spotify_liked_songs") },
            )

            artistsRowSection(
                artists = artists,
                onOpenArtist = { artist ->
                    navController.navigate("artist/${artist.id}")
                },
                onSeeAllArtists = {
                    onTabSelected(LibraryFilter.ARTISTS)
                },
            )
        }
    }
}
