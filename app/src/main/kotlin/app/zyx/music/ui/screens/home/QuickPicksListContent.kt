/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import app.zyx.music.R
import app.zyx.music.constants.ListItemHeight
import app.zyx.music.db.entities.Song
import app.zyx.music.extensions.toMediaItem
import app.zyx.music.extensions.togglePlayPause
import app.zyx.music.models.MediaMetadata
import app.zyx.music.models.toMediaMetadata
import app.zyx.music.playback.PlayerConnection
import app.zyx.music.playback.queues.ListQueue
import app.zyx.music.playback.queues.YouTubeQueue
import app.zyx.music.ui.component.MenuState
import app.zyx.music.ui.component.YumaTrackRow
import app.zyx.music.ui.haptics.rememberYumaHaptics
import app.zyx.music.ui.menu.SongMenu
import app.zyx.music.ui.utils.SnapLayoutInfoProvider as buildSnapLayoutInfoProvider

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun QuickPicksListContent(
    distinctQuickPicks: List<Song>,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
) {
    val haptics = rememberYumaHaptics()

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
    ) {
        val widthFactor = if (maxWidth * 0.475f >= 320.dp) 0.475f else 0.9f
        val itemWidth = maxWidth * widthFactor
        val lazyGridState = rememberLazyGridState()
        val snapLayoutInfoProvider =
            remember(lazyGridState, widthFactor) {
                buildSnapLayoutInfoProvider(
                    lazyGridState = lazyGridState,
                    positionInLayout = { layoutSize, itemSize ->
                        layoutSize * widthFactor / 2f - itemSize / 2f
                    },
                )
            }
        LazyHorizontalGrid(
            state = lazyGridState,
            rows = GridCells.Fixed(4),
            flingBehavior = rememberSnapFlingBehavior(snapLayoutInfoProvider),
            contentPadding =
                WindowInsets.systemBars
                    .only(WindowInsetsSides.Horizontal)
                    .asPaddingValues(),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(ListItemHeight * 4),
        ) {
            itemsIndexed(
                items = distinctQuickPicks,
                key = { index, song -> "${song.id}_$index" },
                contentType = { _, _ -> "quick_pick_song" },
            ) { index, song ->
                val currentMetadata = mediaMetadata()
                YumaTrackRow(
                    song = song,
                    onClick = {
                        if (song.id == mediaMetadata()?.id) {
                            playerConnection.player.togglePlayPause()
                        } else {
                            playerConnection.playQueue(
                                if (song.song.isLocal) {
                                    ListQueue(items = listOf(song.toMediaItem()))
                                } else {
                                    YouTubeQueue.radio(song.toMediaMetadata())
                                },
                            )
                        }
                    },
                    onLongClick = {
                        haptics.longPress()
                        menuState.show {
                            SongMenu(
                                originalSong = song,
                                navController = navController,
                                onDismiss = menuState::dismiss,
                            )
                        }
                    },
                    onMenuClick = {
                        menuState.show {
                            SongMenu(
                                originalSong = song,
                                navController = navController,
                                onDismiss = menuState::dismiss,
                            )
                        }
                    },
                    showInLibraryIcon = true,
                    isActive = song.id == currentMetadata?.id,
                    isPlaying = isPlaying(),
                    isSwipeable = false,
                    modifier = Modifier.width(itemWidth),
                )
            }
        }
    }
}
