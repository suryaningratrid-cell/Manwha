/*
 * ZYX Music Player (2026)
 * Hosts the animated-lyrics renderer on top of Yuma's already-parsed lyrics, with the accent
 * colour coming from the current theme and the position coming from the live player.
 */

package app.zyx.music.zyx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import app.zyx.music.ui.state.PlayerUiState
import app.zyx.music.zyx.lyrics.ZyxAnimatedLyrics

/**
 * @param positionMsProvider live position (already offset by the user's lyric sync)
 * @param onSeek line tap seek
 */
@Composable
fun ZyxAnimatedLyricsScreen(
    state: PlayerUiState,
    accent: Color,
    positionMsProvider: () -> Long,
    modifier: Modifier = Modifier,
    onSeek: (Long) -> Unit = {},
) {
    val document = remember(state.lyricsList, state.durationMs) {
        state.lyricsList.toZyxLyricsDocument(durationMs = state.durationMs)
    }
    val style = rememberZyxLyricsStyle(accent)
    val enabled = rememberZyxAnimatedLyricsEnabled()
    if (!enabled || document.isEmpty) return
    Box(modifier.fillMaxSize()) {
        ZyxAnimatedLyrics(
            lines = document.lines,
            positionMsProvider = positionMsProvider,
            style = style,
            isPlaying = state.isPlaying,
            onSeek = onSeek,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
