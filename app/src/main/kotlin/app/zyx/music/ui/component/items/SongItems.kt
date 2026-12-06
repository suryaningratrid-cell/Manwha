/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.offline.Download
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import app.zyx.music.ui.main.LocalDatabase
import app.zyx.music.ui.main.LocalPlayerConnection
import app.zyx.music.R
import app.zyx.music.constants.GridThumbnailHeight
import app.zyx.music.constants.ListThumbnailSize
import app.zyx.music.constants.SwipeToSongKey
import app.zyx.music.constants.YumaThumbnailCornerRadius
import app.zyx.music.db.entities.Song
import app.zyx.music.extensions.toMediaItem
import app.zyx.music.innertube.YouTube
import app.zyx.music.innertube.models.AlbumItem
import app.zyx.music.innertube.models.ArtistItem
import app.zyx.music.innertube.models.PlaylistItem
import app.zyx.music.innertube.models.SongItem
import app.zyx.music.innertube.models.YTItem
import app.zyx.music.models.MediaMetadata
import app.zyx.music.playback.queues.LocalAlbumRadio
import app.zyx.music.ui.theme.coverBorder
import app.zyx.music.ui.utils.resize
import app.zyx.music.utils.joinByBullet
import app.zyx.music.utils.makeTimeString
import app.zyx.music.utils.rememberPreference
import app.zyx.music.utils.reportException

@Composable
fun SongGridItem(
    song: Song,
    modifier: Modifier = Modifier,
    showLikedIcon: Boolean = true,
    showInLibraryIcon: Boolean = false,
    showDownloadIcon: Boolean = true,
    isDownloaded: Boolean = false,
    downloadState: Int? = if (isDownloaded) Download.STATE_COMPLETED else null,
    downloadProgress: Float = -1f,
    isFavorite: Boolean = song.song.liked,
    inLibrary: Boolean = song.song.inLibrary != null,
    badges: @Composable RowScope.() -> Unit = {
        if (showLikedIcon && isFavorite) {
            ItemFavoriteBadge()
        }
        if (showInLibraryIcon && inLibrary) {
            ItemLibraryBadge()
        }
        if (showDownloadIcon && (downloadState != null || isDownloaded)) {
            ItemDownloadBadge(downloadState ?: Download.STATE_COMPLETED, percent = downloadProgress)
        }
    },
    isActive: Boolean = false,
    isPlaying: Boolean = false,
    fillMaxWidth: Boolean = false,
    thumbnailHeight: Dp = GridThumbnailHeight,
) = GridItem(
    title = {
        MarqueeText(
            text = song.song.title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            modifier = Modifier,
        )
    },
    subtitle = {
        val context = LocalContext.current
        MarqueeText(
            text =
                joinByBullet(
                    song.artists.joinToString { it.name },
                    makeTimeString(song.song.duration * 1000L, context),
                ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 2,
        )
    },
    badges = badges,
    thumbnailContent = {
        val shape = RoundedCornerShape(YumaThumbnailCornerRadius)
        ItemThumbnail(
            thumbnailUrl = song.song.thumbnailUrl,
            isActive = isActive,
            isPlaying = isPlaying,
            shape = shape,
            modifier =
                Modifier
                    .size(thumbnailHeight)
                    .coverBorder(shape = shape),
        )
        if (!isActive) {
            OverlayPlayButton(
                visible = true,
            )
        }
    },
    fillMaxWidth = fillMaxWidth,
    thumbnailHeight = thumbnailHeight,
    modifier = modifier,
)

@Composable
fun MediaMetadataListItem(
    mediaMetadata: MediaMetadata,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
    shouldLoadImage: Boolean = true,
    isSheetActive: Boolean = true,
    cropToSquare: Boolean? = null,
    trailingContent: @Composable RowScope.() -> Unit = {},
) {
    val context = LocalContext.current
    ListItem(
        title = mediaMetadata.title,
        subtitle =
            joinByBullet(
                mediaMetadata.artists.joinToString { it.name },
                makeTimeString(mediaMetadata.duration * 1000L, context),
            ),
        thumbnailContent = {
            ItemThumbnail(
                thumbnailUrl = mediaMetadata.thumbnailUrl,
                albumIndex = null,
                isSelected = isSelected,
                isActive = isActive,
                isPlaying = isPlaying,
                shouldLoadImage = shouldLoadImage,
                shape = RoundedCornerShape(YumaThumbnailCornerRadius),
                cropToSquare = cropToSquare,
                modifier = Modifier.size(ListThumbnailSize),
            )
        },
        trailingContent = trailingContent,
        modifier = modifier,
        isActive = isActive,
        isSheetActive = isSheetActive,
    )
}

@Composable
fun YouTubeListItem(
    item: YTItem,
    modifier: Modifier = Modifier,
    albumIndex: Int? = null,
    viewCountText: String? = null,
    isSelected: Boolean = false,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
    isSwipeable: Boolean = true,
    isFavorite: Boolean = false,
    inLibrary: Boolean = false,
    isDownloaded: Boolean = false,
    downloadState: Int? = if (isDownloaded) Download.STATE_COMPLETED else null,
    downloadProgress: Float = -1f,
    onToggleLike: (() -> Unit)? = null,
    trailingContent: @Composable RowScope.() -> Unit = {},
    badges: @Composable RowScope.() -> Unit = {
        if (isFavorite && onToggleLike == null) {
            ItemFavoriteBadge()
        }
        if (item.explicit) ItemExplicitBadge()
        if (item is SongItem && inLibrary) {
            ItemLibraryBadge()
        }
        if (item is SongItem && (downloadState != null || isDownloaded)) {
            ItemDownloadBadge(downloadState ?: Download.STATE_COMPLETED, percent = downloadProgress)
        }
    },
) {
    val swipeEnabled by rememberPreference(SwipeToSongKey, defaultValue = false)
    val context = LocalContext.current

    val content: @Composable () -> Unit = {
        ListItem(
            title = item.title,
            subtitle =
                when (item) {
                    is SongItem -> {
                        joinByBullet(
                            item.artists.joinToString { it.name },
                            makeTimeString(item.duration?.times(1000L), context),
                            viewCountText,
                        )
                    }

                    is AlbumItem -> {
                        joinByBullet(item.artists?.joinToString { it.name }, item.year?.toString())
                    }

                    is ArtistItem -> {
                        null
                    }

                    is PlaylistItem -> {
                        joinByBullet(item.author?.name, item.songCountText)
                    }
                },
            badges = badges,
            thumbnailContent = {
                ItemThumbnail(
                    thumbnailUrl = item.thumbnail,
                    albumIndex = albumIndex,
                    isSelected = isSelected,
                    isActive = isActive,
                    isPlaying = isPlaying,
                    shape = if (item is ArtistItem) CircleShape else RoundedCornerShape(YumaThumbnailCornerRadius),
                    modifier = Modifier.size(ListThumbnailSize),
                )
            },
            trailingContent = {
                if (onToggleLike != null) {
                    IconButton(
                        onClick = onToggleLike,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            painter = painterResource(if (isFavorite) R.drawable.favorite else R.drawable.favorite_border),
                            contentDescription = null,
                            tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                trailingContent()
            },
            modifier = modifier,
            isActive = isActive,
        )
    }

    if (item is SongItem && isSwipeable && swipeEnabled) {
        SwipeToSongBox(
            mediaItem = item.copy(thumbnail = item.thumbnail.resize(1080, 1080)).toMediaItem(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            content()
        }
    } else {
        content()
    }
}

@Composable
fun YouTubeGridItem(
    item: YTItem,
    modifier: Modifier = Modifier,
    coroutineScope: CoroutineScope? = null,
    isFavorite: Boolean = false,
    inLibrary: Boolean = false,
    isDownloaded: Boolean = false,
    downloadState: Int? = if (isDownloaded) Download.STATE_COMPLETED else null,
    downloadProgress: Float = -1f,
    badges: @Composable RowScope.() -> Unit = {
        if (isFavorite) {
            ItemFavoriteBadge()
        }
        if (item.explicit) ItemExplicitBadge()
        if (item is SongItem && inLibrary) ItemLibraryBadge()
        if (item is SongItem && (downloadState != null || isDownloaded)) {
            ItemDownloadBadge(downloadState ?: Download.STATE_COMPLETED, percent = downloadProgress)
        }
    },
    thumbnailRatio: Float = if (item is SongItem) 16f / 9 else 1f,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
    fillMaxWidth: Boolean = false,
    thumbnailHeight: Dp = GridThumbnailHeight,
    onPlayClick: (() -> Unit)? = null,
) = GridItem(
    title = {
        MarqueeText(
            text = item.title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            modifier = Modifier,
        )
    },
    subtitle = {
        val context = LocalContext.current
        val subtitle =
            when (item) {
                is SongItem -> joinByBullet(item.artists.joinToString { it.name }, makeTimeString(item.duration?.times(1000L), context))
                is AlbumItem -> joinByBullet(item.artists?.joinToString { it.name }, item.year?.toString())
                is ArtistItem -> null
                is PlaylistItem -> joinByBullet(item.author?.name, item.songCountText)
            }
        if (subtitle != null) {
            MarqueeText(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 2,
            )
        }
    },
    badges = badges,
    thumbnailContent = {
        val database = LocalDatabase.current
        val playerConnection = LocalPlayerConnection.current
        val shape = if (item is ArtistItem) CircleShape else RoundedCornerShape(YumaThumbnailCornerRadius)

        ItemThumbnail(
            thumbnailUrl = item.thumbnail,
            isActive = isActive,
            isPlaying = isPlaying,
            shape = shape,
            thumbnailRatio = thumbnailRatio,
            modifier =
                if (thumbnailRatio == 1f) {
                    Modifier.coverBorder(shape = shape)
                } else {
                    Modifier
                },
        )

        if (item is SongItem && !isActive) {
            OverlayPlayButton(
                visible = true,
            )
        }

        AlbumPlayButton(
            visible =
                if (onPlayClick != null) {
                    (item is AlbumItem || item is PlaylistItem) && !isActive
                } else {
                    playerConnection != null && item is AlbumItem && !isActive
                },
            onClick = {
                if (onPlayClick != null) {
                    onPlayClick()
                } else {
                    coroutineScope?.launch(Dispatchers.IO) {
                        var albumWithSongs = database.albumWithSongs(item.id).first()
                        if (albumWithSongs?.songs.isNullOrEmpty()) {
                            YouTube
                                .album(item.id)
                                .onSuccess { albumPage ->
                                    database.transaction { insert(albumPage) }
                                    albumWithSongs = database.albumWithSongs(item.id).first()
                                }.onFailure { reportException(it) }
                        }
                        albumWithSongs?.let {
                            withContext(Dispatchers.Main) {
                                playerConnection?.playQueue(LocalAlbumRadio(it))
                            }
                        }
                    }
                }
            },
        )
    },
    thumbnailRatio = thumbnailRatio,
    fillMaxWidth = fillMaxWidth,
    thumbnailHeight = thumbnailHeight,
    modifier = modifier,
)
