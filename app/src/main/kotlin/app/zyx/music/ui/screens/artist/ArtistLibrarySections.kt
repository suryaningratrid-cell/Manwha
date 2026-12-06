/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.screens.artist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.zyx.music.models.MediaMetadata
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import app.zyx.music.R
import app.zyx.music.constants.CONTENT_TYPE_ALBUM
import app.zyx.music.constants.CONTENT_TYPE_SONG
import app.zyx.music.db.entities.Album
import app.zyx.music.db.entities.Artist
import app.zyx.music.db.entities.Song
import app.zyx.music.extensions.toMediaItem
import app.zyx.music.extensions.togglePlayPause
import app.zyx.music.playback.PlayerConnection
import app.zyx.music.playback.queues.ListQueue
import app.zyx.music.ui.component.LibraryAlbumGridItem
import app.zyx.music.ui.component.MenuState
import app.zyx.music.ui.component.NavigationTitle
import app.zyx.music.ui.component.YumaTrackRow
import app.zyx.music.ui.haptics.YumaHaptics
import app.zyx.music.ui.menu.SongMenu

@OptIn(ExperimentalFoundationApi::class)
fun LazyListScope.artistLibrarySections(
    artistId: String,
    libraryArtist: Artist?,
    librarySongs: List<Song>,
    libraryAlbums: List<Album>,
    hideExplicit: Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    menuState: MenuState,
    haptics: YumaHaptics,
    coroutineScope: CoroutineScope,
) {
    if (librarySongs.isNotEmpty()) {
        item {
            NavigationTitle(
                title = stringResource(R.string.songs),
                onClick = {
                    navController.navigate("artist/$artistId/songs")
                },
            )
        }

        val filteredLibrarySongs =
            if (hideExplicit) {
                librarySongs.filter { !it.song.explicit }
            } else {
                librarySongs
            }

        itemsIndexed(
            items = filteredLibrarySongs.take(5),
            key = { index, item -> "local_song_${item.id}_$index" },
            contentType = { _, _ -> CONTENT_TYPE_SONG },
        ) { index, song ->
            val unknownArtistLabel = stringResource(R.string.unknown_artist)
            YumaTrackRow(
                song = song,
                onClick = {
                    if (song.id == mediaMetadata?.id) {
                        playerConnection.player.togglePlayPause()
                    } else {
                        playerConnection.playQueue(
                            ListQueue(
                                title = libraryArtist?.artist?.name ?: unknownArtistLabel,
                                items = librarySongs.map { it.toMediaItem() },
                                startIndex = index,
                            ),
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
                isActive = song.id == mediaMetadata?.id,
                isPlaying = isPlaying,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .animateItem(),
            )
        }

        // Show "View All" if more songs available
        if (filteredLibrarySongs.size > 5) {
            item {
                Surface(
                    onClick = {
                        navController.navigate("artist/$artistId/songs")
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.view_all),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }

    if (libraryAlbums.isNotEmpty()) {
        item {
            NavigationTitle(
                title = stringResource(R.string.albums),
                onClick = {
                    navController.navigate("artist/$artistId/albums")
                },
            )
        }

        item {
            val filteredLibraryAlbums =
                if (hideExplicit) {
                    libraryAlbums.filter { !it.album.explicit }
                } else {
                    libraryAlbums
                }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                itemsIndexed(
                    items = filteredLibraryAlbums,
                    key = { index, album -> "local_album_${album.id}_$index" },
                    contentType = { _, _ -> CONTENT_TYPE_ALBUM },
                ) { index, album ->
                    LibraryAlbumGridItem(
                        navController = navController,
                        menuState = menuState,
                        coroutineScope = coroutineScope,
                        album = album,
                        isActive = mediaMetadata?.album?.id == album.id,
                        isPlaying = isPlaying,
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}
