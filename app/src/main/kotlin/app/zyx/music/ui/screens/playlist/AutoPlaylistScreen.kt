/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.screens.playlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastSumBy
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.zyx.music.LocalPlayerAwareWindowInsets
import app.zyx.music.ui.main.LocalPlayerConnection
import app.zyx.music.R
import app.zyx.music.constants.AutoPlaylistSongSortDescendingKey
import app.zyx.music.constants.AutoPlaylistSongSortType
import app.zyx.music.constants.AutoPlaylistSongSortTypeKey
import app.zyx.music.constants.DisableBlurKey
import app.zyx.music.constants.YtmSyncKey
import app.zyx.music.extensions.toMediaItem
import app.zyx.music.playback.queues.ListQueue
import app.zyx.music.ui.component.ExpressivePullToRefreshBox
import app.zyx.music.ui.component.ImmersiveArtworkTokens
import app.zyx.music.ui.component.LocalMenuState
import app.zyx.music.ui.component.ProvideArtworkSurface
import app.zyx.music.ui.component.artworkBackground
import app.zyx.music.ui.component.rememberArtworkBackground
import app.zyx.music.ui.haptics.rememberYumaHaptics
import app.zyx.music.ui.menu.SelectionSongMenu
import app.zyx.music.ui.navigation.containerTransformCover
import app.zyx.music.ui.scaffold.HeaderHazeBackdrop
import app.zyx.music.ui.scaffold.rememberHeaderScrollProgress
import app.zyx.music.ui.screens.playlist.auto.AutoPlaylistHeader
import app.zyx.music.ui.screens.playlist.auto.AutoPlaylistRemoveDownloadDialog
import app.zyx.music.ui.screens.playlist.auto.autoPlaylistEmptyState
import app.zyx.music.ui.screens.playlist.auto.autoPlaylistRuleCards
import app.zyx.music.ui.screens.playlist.auto.autoPlaylistTrackRows
import app.zyx.music.ui.screens.playlist.auto.playlistScrollbar
import app.zyx.music.ui.screens.playlist.auto.rememberAutoPlaylistDownloadState
import app.zyx.music.ui.screens.playlist.auto.rememberAutoPlaylistSearchState
import app.zyx.music.ui.utils.HeaderDownloadItem
import app.zyx.music.ui.utils.HeaderDownloadState
import app.zyx.music.ui.utils.activeDownloadIds
import app.zyx.music.ui.utils.backToMain
import app.zyx.music.ui.utils.sendAddMissingDownloads
import app.zyx.music.ui.utils.sendRemoveDownloads
import app.zyx.music.utils.rememberEnumPreference
import app.zyx.music.utils.rememberPreference
import app.zyx.music.ui.screens.downloads.DownloadLibraryScreen
import app.zyx.music.ui.screens.playlist.AutoPlaylistViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoPlaylistScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: AutoPlaylistViewModel = hiltViewModel(),
) {
    if (viewModel.playlist == "downloaded") {
        DownloadLibraryScreen(navController = navController)
        return
    }

    val context = LocalContext.current
    val menuState = LocalMenuState.current
    val haptics = rememberYumaHaptics()
    val focusManager = LocalFocusManager.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()
    val playlist =
        if (viewModel.playlist == "liked") stringResource(R.string.liked) else stringResource(R.string.offline)

    val songsState by viewModel.likedSongs.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val isLoading = songsState == null
    val songs = songsState.orEmpty()

    val (ytmSync) = rememberPreference(YtmSyncKey, true)
    val (disableBlur) = rememberPreference(DisableBlurKey, false)

    val likeLength = remember(songs) { songs.fastSumBy { it.song.duration } }

    val playlistId = viewModel.playlist
    val playlistType =
        when (playlistId) {
            "liked" -> PlaylistType.LIKE
            "downloaded" -> PlaylistType.DOWNLOAD
            else -> PlaylistType.OTHER
        }

    val (sortType, onSortTypeChange) =
        rememberEnumPreference(
            AutoPlaylistSongSortTypeKey,
            AutoPlaylistSongSortType.CREATE_DATE,
        )
    val (sortDescending, onSortDescendingChange) = rememberPreference(AutoPlaylistSongSortDescendingKey, true)

    val searchState = rememberAutoPlaylistSearchState(songs)
    val downloadUiState = rememberAutoPlaylistDownloadState(songs)

    LaunchedEffect(ytmSync, playlistType) {
        if (ytmSync && playlistType == PlaylistType.LIKE) {
            viewModel.syncLikedSongs()
        }
    }

    if (downloadUiState.showRemoveDownloadDialog) {
        AutoPlaylistRemoveDownloadDialog(
            playlist = playlist,
            songs = songs,
            onDismiss = { downloadUiState.showRemoveDownloadDialog = false },
            context = context,
        )
    }

    val mediaItems =
        remember(searchState.filteredSongs) {
            searchState.filteredSongs.map { it.item.toMediaItem() }
        }

    val onSongClick =
        remember(mediaItems, searchState.filteredSongs, playlist, playerConnection) {
            { songId: String ->
                val index = searchState.filteredSongs.indexOfFirst { it.item.id == songId }
                if (index != -1) {
                    playerConnection.playQueue(
                        ListQueue(
                            title = playlist,
                            items = mediaItems,
                            startIndex = index,
                        ),
                    )
                }
            }
        }

    val lazyListState = rememberLazyListState()
    val hazeState = remember { HazeState() }
    val systemBarsTopPadding = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()

    val showTopBarTitle by remember {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex > 0
        }
    }

    val headerItems = if (songs.isNotEmpty() && !searchState.isSearching) 2 else 0
    val hasHeader = headerItems > 0
    val firstSongThumbnail = songs.firstOrNull()?.song?.thumbnailUrl
    val hasArtworkBackdrop = (isLoading && !searchState.isSearching) || (hasHeader && !firstSongThumbnail.isNullOrBlank())
    val headerProgress = rememberHeaderScrollProgress(
        lazyListState = lazyListState,
        hasCollapsibleHeader = hasArtworkBackdrop,
        collapseDistance = ImmersiveArtworkTokens.BackdropHeight,
        standardThreshold = 48.dp,
    )
    val playerAwareInsets = LocalPlayerAwareWindowInsets.current
    val imeInsets = WindowInsets.ime
    val contentInsets = if (hasArtworkBackdrop) {
        playerAwareInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
    } else {
        playerAwareInsets
    }
    val contentPadding = contentInsets.union(imeInsets).asPaddingValues()

    val fallbackCover = remember(viewModel.playlist) { containerTransformCover("playlist-${viewModel.playlist}") }
    val artworkBackground = rememberArtworkBackground(firstSongThumbnail ?: fallbackCover)

    ExpressivePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = viewModel::refresh,
        modifier =
            Modifier
                .fillMaxSize()
                .artworkBackground(artworkBackground),
    ) {
        ProvideArtworkSurface(artworkBackground) {
            LazyColumn(
            state = lazyListState,
            contentPadding = contentPadding,
            modifier = Modifier.fillMaxSize().hazeSource(hazeState),
        ) {
            if (!searchState.isSearching) {
                item(
                    key = "header",
                    contentType = CONTENT_TYPE_HEADER,
                ) {
                    AutoPlaylistHeader(
                        playlist = playlist,
                        songs = songs,
                        downloadState = downloadUiState.downloadState,
                        globalProgress = (downloadUiState.globalDownloadState as? HeaderDownloadState.Partial)?.progress,
                        globalPaused = downloadUiState.globalPaused,
                        onDownloadToggle = {
                            val activeIds =
                                activeDownloadIds(
                                    songs.map { it.song.id },
                                    downloadUiState.downloads,
                                )
                            if (activeIds.isNotEmpty()) {
                                sendRemoveDownloads(
                                    context = context,
                                    songIds = activeIds,
                                )
                            } else {
                                sendAddMissingDownloads(
                                    context = context,
                                    songs =
                                        songs.map {
                                            HeaderDownloadItem(
                                                id = it.song.id,
                                                title = it.song.title,
                                            )
                                        },
                                    downloads = downloadUiState.downloads,
                                )
                            }
                        },
                        onRemoveConfirm = {
                            downloadUiState.showRemoveDownloadDialog = true
                        },
                        onProgressNavigate = {
                            navController.navigate("auto_playlist/downloaded?tab=progress")
                        },
                        playerConnection = playerConnection,
                        headerProgress = headerProgress,
                        disableBlur = disableBlur,
                        systemBarsTopPadding = systemBarsTopPadding,
                        likeLength = likeLength,
                    )
                }
            }

            if (songs.isEmpty()) {
                if (!isLoading) {
                    autoPlaylistEmptyState()
                }
            } else {
                autoPlaylistRuleCards(
                    sortType = sortType,
                    sortDescending = sortDescending,
                    onSortTypeChange = onSortTypeChange,
                    onSortDescendingChange = onSortDescendingChange,
                )

                autoPlaylistTrackRows(
                    filteredSongs = searchState.filteredSongs,
                    wrappedSongs = searchState.wrappedSongs,
                    mediaMetadata = mediaMetadata,
                    isPlaying = isPlaying,
                    selection = searchState.selection,
                    selectedCount = searchState.selectedCount,
                    onSelectionChange = { searchState.selection = it },
                    playerConnection = playerConnection,
                    navController = navController,
                    menuState = menuState,
                    haptics = haptics,
                    downloads = downloadUiState.downloads,
                    onSongClick = onSongClick,
                    onToggleLike = viewModel::toggleLike,
                )
            }
        }

        playlistScrollbar(
            scrollState = lazyListState,
            headerItems = headerItems,
        )

        HeaderHazeBackdrop(
            progress = headerProgress,
            hasCollapsibleHeader = hasArtworkBackdrop,
            hazeState = hazeState,
            alwaysShowFallback = true,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        AutoPlaylistSelectionTopBar(
            state =
                SelectionTopBarUiState(
                    selection = searchState.selection,
                    selectedCount = searchState.selectedCount,
                    totalCount = searchState.wrappedSongs.size,
                    isSearching = searchState.isSearching,
                    query = searchState.query,
                    showTopBarTitle = showTopBarTitle,
                    title = playlist,
                    hasSongs = songs.isNotEmpty(),
                ),
            callbacks =
                SelectionTopBarCallbacks(
                    onQueryChange = { searchState.query = it },
                    onSearchOpen = searchState::openSearch,
                    onSearchClose = { searchState.closeSearch(focusManager) },
                    onSelectionClear = searchState::clearSelection,
                    onSelectAll = searchState::toggleSelectAll,
                    onShowSelectionMenu = {
                        menuState.show {
                            SelectionSongMenu(
                                songSelection =
                                    searchState.wrappedSongs
                                        .filter { it.isSelected }
                                        .map { it.item },
                                onDismiss = menuState::dismiss,
                                clearAction = searchState::clearSelection,
                            )
                        }
                    },
                    onShowMoreMenu = {
                        menuState.show {
                            SelectionSongMenu(
                                songSelection = songs,
                                onDismiss = menuState::dismiss,
                                clearAction = {},
                            )
                        }
                    },
                    onNavigateUp = { navController.navigateUp() },
                    onBackToMain = { navController.backToMain() },
                ),
            focusRequester = searchState.focusRequester,
            scrollBehavior = scrollBehavior,
        )
        }
    }
}
