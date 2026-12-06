/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.menu.youtube.song

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.zyx.music.LocalMarqueeEnabled
import coil3.compose.AsyncImage
import app.zyx.music.R
import app.zyx.music.constants.LikeSource
import app.zyx.music.constants.ListThumbnailSize
import app.zyx.music.constants.ThumbnailCornerRadius
import app.zyx.music.db.MusicDatabase
import app.zyx.music.db.entities.Song
import app.zyx.music.db.entities.SongEntity
import app.zyx.music.innertube.models.SongItem
import app.zyx.music.models.toMediaMetadata
import app.zyx.music.utils.SyncUtils
import app.zyx.music.utils.joinByBullet
import app.zyx.music.utils.makeTimeString

@Composable
internal fun YouTubeSongMenuHeader(
    song: SongItem,
    librarySong: Song?,
    database: MusicDatabase,
    syncUtils: SyncUtils,
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        ListItem(
            headlineContent = {
                Text(
                    text = song.title,
                    modifier = if (LocalMarqueeEnabled.current) Modifier.basicMarquee() else Modifier,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            supportingContent = {
                Text(
                    text =
                        joinByBullet(
                            song.artists.joinToString { it.name },
                            song.duration?.let { makeTimeString(it * 1000L, context) },
                        ),
                )
            },
            leadingContent = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .size(ListThumbnailSize)
                            .clip(RoundedCornerShape(ThumbnailCornerRadius)),
                ) {
                    AsyncImage(
                        model = song.thumbnail,
                        contentDescription = null,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(ThumbnailCornerRadius)),
                    )
                }
            },
            trailingContent = {
                IconButton(
                    onClick = {
                        database.transaction {
                            val updatedSong: SongEntity
                            if (librarySong == null) {
                                insert(song.toMediaMetadata()) { it.localToggleLike(LikeSource.YTM) }
                                updatedSong = song.toMediaMetadata().toSongEntity().let { it.localToggleLike(LikeSource.YTM) }
                            } else {
                                updatedSong = librarySong.song.localToggleLike(LikeSource.YTM)
                                update(updatedSong)
                            }
                            syncUtils.likeSong(updatedSong, LikeSource.YTM)
                        }
                    },
                ) {
                    Icon(
                        painter =
                            painterResource(
                                if (librarySong?.song?.liked ==
                                    true
                                ) {
                                    R.drawable.favorite
                                } else {
                                    R.drawable.favorite_border
                                },
                            ),
                        tint = if (librarySong?.song?.liked == true) MaterialTheme.colorScheme.error else LocalContentColor.current,
                        contentDescription = null,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
    }
}
