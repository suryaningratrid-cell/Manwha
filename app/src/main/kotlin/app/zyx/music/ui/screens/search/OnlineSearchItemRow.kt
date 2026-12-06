/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.screens.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import app.zyx.music.R
import app.zyx.music.extensions.togglePlayPause
import app.zyx.music.innertube.models.AlbumItem
import app.zyx.music.innertube.models.ArtistItem
import app.zyx.music.innertube.models.PlaylistItem
import app.zyx.music.innertube.models.SongItem
import app.zyx.music.innertube.models.YTItem
import app.zyx.music.models.MediaMetadata
import app.zyx.music.models.toMediaMetadata
import app.zyx.music.playback.PlayerConnection
import app.zyx.music.playback.queues.YouTubeQueue
import app.zyx.music.ui.component.LocalMenuState
import app.zyx.music.ui.component.MenuState
import app.zyx.music.ui.component.YouTubeListItem
import app.zyx.music.ui.haptics.YumaHaptics
import app.zyx.music.ui.haptics.rememberYumaHaptics
import app.zyx.music.ui.menu.YouTubeAlbumMenu
import app.zyx.music.ui.menu.YouTubeArtistMenu
import app.zyx.music.ui.menu.YouTubePlaylistMenu
import app.zyx.music.ui.menu.YouTubeSongMenu
import app.zyx.music.ui.navigation.containerTransformSource

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LazyItemScope.OnlineSearchItemRow(
    item: YTItem,
    navController: NavController,
    playerConnection: PlayerConnection,
    isPlaying: Boolean,
    mediaMetadata: MediaMetadata?,
    coroutineScope: CoroutineScope,
    modifier: Modifier = Modifier,
    menuState: MenuState = LocalMenuState.current,
    haptics: YumaHaptics = rememberYumaHaptics(),
) {
    val longClick = {
        haptics.longPress()
        menuState.show {
            when (item) {
                is SongItem -> {
                    YouTubeSongMenu(
                        song = item,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
                }

                is AlbumItem -> {
                    YouTubeAlbumMenu(
                        albumItem = item,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
                }

                is ArtistItem -> {
                    YouTubeArtistMenu(
                        artist = item,
                        onDismiss = menuState::dismiss,
                    )
                }

                is PlaylistItem -> {
                    YouTubePlaylistMenu(
                        playlist = item,
                        coroutineScope = coroutineScope,
                        onDismiss = menuState::dismiss,
                    )
                }
            }
        }
    }
    YouTubeListItem(
        item = item,
        viewCountText = (item as? SongItem)?.viewCountText,
        isActive =
            when (item) {
                is SongItem -> mediaMetadata?.id == item.id
                is AlbumItem -> mediaMetadata?.album?.id == item.id
                else -> false
            },
        isPlaying = isPlaying,
        trailingContent = {
            IconButton(
                onClick = longClick,
            ) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = null,
                )
            }
        },
        modifier =
            modifier
                .containerTransformSource(
                    key =
                        when (item) {
                            is AlbumItem -> "album-${item.id}"
                            is ArtistItem -> "artist-${item.id}"
                            is PlaylistItem -> "playlist-${item.id}"
                            else -> null
                        },
                    coverUrl = item.thumbnail,
                )
                .combinedClickable(
                    onClick = {
                        when (item) {
                            is SongItem -> {
                                if (item.id == mediaMetadata?.id) {
                                    playerConnection.player.togglePlayPause()
                                } else {
                                    playerConnection.playQueue(YouTubeQueue.radio(item.toMediaMetadata()))
                                }
                            }

                            is AlbumItem -> {
                                navController.navigate("album/${item.id}")
                            }

                            is ArtistItem -> {
                                navController.navigate("artist/${item.id}")
                            }

                            is PlaylistItem -> {
                                navController.navigate("online_playlist/${item.id}")
                            }
                        }
                    },
                    onLongClick = longClick,
                ).animateItem(),
    )
}
