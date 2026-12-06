/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package app.zyx.music.ui.menu.youtube.playlist

import android.content.Context
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.offline.Download
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import app.zyx.music.R
import app.zyx.music.innertube.YouTube
import app.zyx.music.innertube.models.PlaylistItem
import app.zyx.music.innertube.models.SongItem
import app.zyx.music.innertube.utils.completed
import app.zyx.music.ui.component.MenuSurfaceSection
import app.zyx.music.ui.component.NewMenuItem
import app.zyx.music.ui.utils.HeaderDownloadItem
import app.zyx.music.ui.utils.sendAddMissingDownloads

@Composable
internal fun YouTubePlaylistDownloadSection(
    downloadState: Int,
    songs: List<SongItem>,
    playlist: PlaylistItem,
    downloads: Map<String, Download>,
    coroutineScope: CoroutineScope,
    context: Context,
    onShowRemoveDownloadDialog: () -> Unit,
) {
    MenuSurfaceSection {
        when (downloadState) {
            Download.STATE_COMPLETED -> {
                NewMenuItem(
                    headlineContent = {
                        Text(
                            text = stringResource(R.string.remove_download),
                            color = MaterialTheme.colorScheme.error,
                        )
                    },
                    leadingContent = {
                        Icon(
                            painter = painterResource(R.drawable.offline),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    },
                    onClick = onShowRemoveDownloadDialog,
                    index = 0,
                    count = 1,
                )
            }

            Download.STATE_QUEUED, Download.STATE_DOWNLOADING -> {
                NewMenuItem(
                    headlineContent = { Text(text = stringResource(R.string.downloading)) },
                    leadingContent = {
                        CircularWavyProgressIndicator(
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    onClick = onShowRemoveDownloadDialog,
                    index = 0,
                    count = 1,
                )
            }

            else -> {
                NewMenuItem(
                    headlineContent = { Text(text = stringResource(R.string.action_download)) },
                    leadingContent = {
                        Icon(
                            painter = painterResource(R.drawable.download),
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        coroutineScope.launch {
                            songs
                                .ifEmpty {
                                    withContext(Dispatchers.IO) {
                                        YouTube
                                            .playlist(playlist.id)
                                            .completed()
                                            .getOrNull()
                                            ?.songs
                                            .orEmpty()
                                    }
                                }.let { playlistSongs ->
                                    sendAddMissingDownloads(
                                        context = context,
                                        songs =
                                            playlistSongs.map { song ->
                                                HeaderDownloadItem(
                                                    id = song.id,
                                                    title = song.title,
                                                )
                                            },
                                        downloads = downloads,
                                    )
                                }
                        }
                    },
                    index = 0,
                    count = 1,
                )
            }
        }
    }
}
