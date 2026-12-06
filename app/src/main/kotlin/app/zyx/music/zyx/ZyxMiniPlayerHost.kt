/*
 * ZYX Music Player (2026)
 * Host glue for the ZYX capsule mini player: adapts PlayerUiState + the live progress flow to
 * ZyxMiniPlayerState and forwards the same PlayerAction intents Yuma's own mini player uses.
 */

package app.zyx.music.zyx

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import app.zyx.music.ui.player.player_0.buttons.PlayerAction
import app.zyx.music.ui.state.PlayerUiState
import app.zyx.music.zyx.miniplayer.ZyxMiniPlayer
import app.zyx.music.zyx.miniplayer.ZyxMiniPlayerState
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.flow.StateFlow

/**
 * Renders the ZYX mini player for the current track.
 *
 * @param onExpand tap on the capsule (opens the full player)
 * @param onAction same intent channel as Yuma's mini player
 */
@Composable
fun ZyxMiniPlayerHost(
    state: PlayerUiState,
    audio: ZyxAudioBridge,
    playbackProgress: StateFlow<Long>,
    onExpand: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val progressMs by playbackProgress.collectAsState()
    val palette = rememberZyxStagePalette(state)
    val fraction = remember(state.trackUrl, progressMs, state.durationMs) {
        val duration = state.durationMs.coerceAtLeast(1L)
        (progressMs.toFloat() / duration).coerceIn(0f, 1f)
    }
    val context = LocalContext.current
    val art = state.coverUrl.ifBlank { state.trackUrl }
    val accent = if (state.vibrantColor == android.graphics.Color.WHITE) palette.accent else Color(state.vibrantColor)
    val secondary = palette.highlight

    ZyxMiniPlayer(
        state = ZyxMiniPlayerState(
            title = state.title,
            artist = state.artist,
            isPlaying = state.isPlaying,
            progressFraction = fraction,
            accent = accent,
            secondary = secondary,
            isLiked = state.isLiked,
            artwork = if (art.isBlank()) {
                null
            } else {
                {
                    val request = remember(art) {
                        ImageRequest.Builder(context)
                            .data(art)
                            .size(96)
                            .allowHardware(true)
                            .memoryCacheKey("mini:$art")
                            .diskCacheKey("mini:$art")
                            .build()
                    }
                    AsyncImage(
                        model = request,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            },
        ),
        onExpand = onExpand,
        onTogglePlay = { onAction(PlayerAction.PlayPause) },
        onNext = { onAction(PlayerAction.Next) },
        onPrevious = { onAction(PlayerAction.Previous()) },
        modifier = modifier,
    )
}
