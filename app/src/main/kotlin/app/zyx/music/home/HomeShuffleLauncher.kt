package app.zyx.music.home

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import app.zyx.music.db.MusicDatabase
import app.zyx.music.db.entities.Album
import app.zyx.music.db.entities.Artist
import app.zyx.music.db.entities.Playlist
import app.zyx.music.db.entities.Song
import app.zyx.music.extensions.toMediaItem
import app.zyx.music.innertube.models.AlbumItem
import app.zyx.music.innertube.models.ArtistItem
import app.zyx.music.innertube.models.PlaylistItem
import app.zyx.music.innertube.models.SongItem
import app.zyx.music.models.toMediaMetadata
import app.zyx.music.playback.PlayerConnection
import app.zyx.music.playback.queues.ListQueue
import app.zyx.music.playback.queues.LocalAlbumRadio
import app.zyx.music.playback.queues.YouTubeAlbumRadio
import app.zyx.music.playback.queues.YouTubeQueue
import kotlin.random.Random

internal fun launchHomeShuffle(
    coroutineScope: CoroutineScope,
    homeViewModel: HomeViewModel,
    playerConnection: PlayerConnection?,
    database: MusicDatabase?,
) {
    val localItems = homeViewModel.allLocalItems.value
    val ytItems = homeViewModel.allYtItems.value
    val useLocalSource =
        when {
            localItems.isNotEmpty() && ytItems.isNotEmpty() -> {
                Random.nextFloat() < 0.5f
            }

            localItems.isNotEmpty() -> {
                true
            }

            else -> {
                false
            }
        }

    coroutineScope.launch(Dispatchers.Main) {
        if (useLocalSource) {
            when (val luckyItem = localItems.random()) {
                is Song -> {
                    playerConnection?.playQueue(
                        if (luckyItem.song.isLocal) {
                            ListQueue(items = listOf(luckyItem.toMediaItem()))
                        } else {
                            YouTubeQueue.radio(luckyItem.toMediaMetadata())
                        },
                    )
                }

                is Album -> {
                    val albumWithSongs =
                        if (database != null) {
                            withContext(Dispatchers.IO) {
                                database.albumWithSongs(luckyItem.id).first()
                            }
                        } else {
                            null
                        }

                    albumWithSongs?.let {
                        playerConnection?.playQueue(LocalAlbumRadio(it))
                    }
                }

                is Artist, is Playlist -> {}
            }
        } else {
            when (val luckyItem = ytItems.random()) {
                is SongItem -> {
                    playerConnection?.playQueue(
                        YouTubeQueue.radio(luckyItem.toMediaMetadata()),
                    )
                }

                is AlbumItem -> {
                    playerConnection?.playQueue(
                        YouTubeAlbumRadio(luckyItem.playlistId),
                    )
                }

                is ArtistItem -> {
                    luckyItem.radioEndpoint?.let {
                        playerConnection?.playQueue(YouTubeQueue(it))
                    }
                }

                is PlaylistItem -> {
                    luckyItem.playEndpoint?.let {
                        playerConnection?.playQueue(YouTubeQueue.playlist(it))
                    }
                }
            }
        }
    }
}
