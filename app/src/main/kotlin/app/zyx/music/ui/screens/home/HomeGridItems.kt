/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.screens.home

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import app.zyx.music.constants.GridThumbnailHeight
import app.zyx.music.db.entities.Album
import app.zyx.music.db.entities.Artist
import app.zyx.music.db.entities.LocalItem
import app.zyx.music.db.entities.Playlist
import app.zyx.music.db.entities.Song
import app.zyx.music.extensions.togglePlayPause
import app.zyx.music.innertube.models.AlbumItem
import app.zyx.music.innertube.models.ArtistItem
import app.zyx.music.innertube.models.PlaylistItem
import app.zyx.music.innertube.models.SongItem
import app.zyx.music.innertube.models.WatchEndpoint
import app.zyx.music.innertube.models.YTItem
import app.zyx.music.models.MediaMetadata
import app.zyx.music.models.toMediaMetadata
import app.zyx.music.playback.PlayerConnection
import app.zyx.music.playback.queues.YouTubeQueue
import app.zyx.music.ui.component.AlbumGridItem
import app.zyx.music.ui.component.ArtistGridItem
import app.zyx.music.ui.component.MenuState
import app.zyx.music.ui.component.SongGridItem
import app.zyx.music.ui.component.YouTubeGridItem
import app.zyx.music.ui.haptics.rememberYumaHaptics
import app.zyx.music.ui.menu.AlbumMenu
import app.zyx.music.ui.menu.ArtistMenu
import app.zyx.music.ui.menu.SongMenu
import app.zyx.music.ui.menu.YouTubeAlbumMenu
import app.zyx.music.ui.menu.YouTubeArtistMenu
import app.zyx.music.ui.menu.YouTubePlaylistMenu
import app.zyx.music.ui.menu.YouTubeSongMenu
import app.zyx.music.ui.navigation.containerTransformSource
import app.zyx.music.ui.theme.yumaClickable

@Composable
internal fun YouTubeGridItemWrapper(
    item: YTItem,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    scope: CoroutineScope,
    modifier: Modifier = Modifier,
    visibleItems: List<YTItem>? = null,
    clickedIndex: Int = -1,
    sectionTitle: String? = null,
    cardWidth: Dp = GridThumbnailHeight,
    artistSize: Dp = GridThumbnailHeight,
) {
    val haptics = rememberYumaHaptics()
    val thumbnailHeight =
        when (item) {
            is ArtistItem -> artistSize
            else -> cardWidth
        }

    val currentMetadata = mediaMetadata()
    YouTubeGridItem(
        item = item,
        isActive = item.id in listOf(currentMetadata?.album?.id, currentMetadata?.id),
        isPlaying = isPlaying(),
        coroutineScope = scope,
        thumbnailRatio = 1f,
        thumbnailHeight = thumbnailHeight,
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
                .focusable()
                .yumaClickable(
                    pressedScale = 0.96f,
                    onLongClick = {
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
                                        coroutineScope = scope,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            }
                        }
                    },
                    onClick = {
                        when (item) {
                            is SongItem -> {
                                playerConnection.playQueue(
                                    YouTubeQueue(
                                        item.endpoint ?: WatchEndpoint(videoId = item.id),
                                        item.toMediaMetadata(),
                                    ),
                                )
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
                ),
    )
}

@Composable
internal fun LocalGridItem(
    item: LocalItem,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    scope: CoroutineScope,
    modifier: Modifier = Modifier,
    cardWidth: Dp = GridThumbnailHeight,
    artistSize: Dp = GridThumbnailHeight,
) {
    val haptics = rememberYumaHaptics()
    when (item) {
        is Song -> {
            SongGridItem(
                song = item,
                thumbnailHeight = cardWidth,
                modifier =
                    modifier
                        .fillMaxWidth()
                        .focusable()
                        .yumaClickable(
                            pressedScale = 0.96f,
                            onLongClick = {
                                haptics.longPress()
                                menuState.show {
                                    SongMenu(
                                        originalSong = item,
                                        navController = navController,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            },
                            onClick = {
                                if (item.id == mediaMetadata()?.id) {
                                    playerConnection.player.togglePlayPause()
                                } else {
                                    playerConnection.playQueue(YouTubeQueue.radio(item.toMediaMetadata()))
                                }
                            },
                        ),
                isActive = item.id == mediaMetadata()?.id,
                isPlaying = isPlaying(),
            )
        }

        is Album -> {
            AlbumGridItem(
                album = item,
                isActive = item.id == mediaMetadata()?.album?.id,
                isPlaying = isPlaying(),
                coroutineScope = scope,
                thumbnailHeight = cardWidth,
                modifier =
                    modifier
                        .fillMaxWidth()
                        .containerTransformSource(
                            key = "album-${item.id}",
                            coverUrl = item.album.thumbnailUrl,
                        )
                        .focusable()
                        .yumaClickable(
                            pressedScale = 0.96f,
                            onLongClick = {
                                haptics.longPress()
                                menuState.show {
                                    AlbumMenu(
                                        originalAlbum = item,
                                        navController = navController,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            },
                            onClick = { navController.navigate("album/${item.id}") },
                        ),
            )
        }

        is Artist -> {
            ArtistGridItem(
                artist = item,
                thumbnailHeight = artistSize,
                modifier =
                    modifier
                        .fillMaxWidth()
                        .containerTransformSource(
                            key = "artist-${item.id}",
                            coverUrl = item.artist.thumbnailUrl,
                        )
                        .focusable()
                        .yumaClickable(
                            pressedScale = 0.96f,
                            onLongClick = {
                                haptics.longPress()
                                menuState.show {
                                    ArtistMenu(
                                        originalArtist = item,
                                        coroutineScope = scope,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            },
                            onClick = { navController.navigate("artist/${item.id}") },
                        ),
            )
        }

        is Playlist -> { /* Not displayed */ }
    }
}
