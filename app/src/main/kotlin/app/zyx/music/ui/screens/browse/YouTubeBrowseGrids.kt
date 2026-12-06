/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:Suppress("UNUSED_EXPRESSION")

package app.zyx.music.ui.screens.browse

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import app.zyx.music.R
import app.zyx.music.constants.ListItemHeight
import app.zyx.music.extensions.togglePlayPause
import app.zyx.music.innertube.models.SongItem
import app.zyx.music.innertube.models.YTItem
import app.zyx.music.models.MediaMetadata
import app.zyx.music.models.toMediaMetadata
import app.zyx.music.playback.PlayerConnection
import app.zyx.music.playback.queues.YouTubeQueue
import app.zyx.music.ui.component.MenuState
import app.zyx.music.ui.component.YouTubeListItem
import app.zyx.music.ui.menu.YouTubeSongMenu

internal fun LazyListScope.youtubeBrowseSongGridItem(
    sectionItems: List<YTItem>,
    lazyGridState: LazyGridState,
    snapLayoutInfoProvider: SnapLayoutInfoProvider,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    menuState: MenuState,
    navController: NavController,
    playerConnection: PlayerConnection,
    sectionKey: String = "song_grid",
) {
    item(
        key = sectionKey,
        contentType = "song_grid_section",
    ) {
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
            items(
                items = sectionItems,
                key = { it.id },
                contentType = { "song_item" },
            ) { song ->
                Box(Modifier.width(350.dp)) {
                    YouTubeListItem(
                        item = song as SongItem,
                        isActive = mediaMetadata?.id == song.id,
                        isPlaying = isPlaying,
                        isSwipeable = false,
                        trailingContent = {
                            IconButton(
                                onClick = {
                                    menuState.show {
                                        YouTubeSongMenu(
                                            song = song,
                                            navController = navController,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.more_vert),
                                    contentDescription = null,
                                )
                            }
                        },
                        modifier =
                            Modifier
                                .clickable {
                                    if (song.id == mediaMetadata?.id) {
                                        playerConnection.player.togglePlayPause()
                                    } else {
                                        playerConnection.playQueue(
                                            YouTubeQueue.radio(
                                                song.toMediaMetadata(),
                                            ),
                                        )
                                    }
                                }
                                .animateItem(),
                    )
                }
            }
        }
    }
}