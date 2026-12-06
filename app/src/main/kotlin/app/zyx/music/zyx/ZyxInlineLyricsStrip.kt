/*
 * ZYX Music Player (2026)
 * Compact animated lyrics for the player header strip: the active line is drawn word by word with
 * the same renderer as the full stage, sized down to a single row.
 */

package app.zyx.music.zyx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.zyx.music.lyrics.model.LyricsEntry
import app.zyx.music.zyx.lyrics.ZyxAnimatedLyrics
import app.zyx.music.zyx.lyrics.ZyxLyricLine
import app.zyx.music.zyx.lyrics.ZyxLyricWord
import app.zyx.music.zyx.lyrics.ZyxLyricsAnimation
import app.zyx.music.zyx.lyrics.ZyxWordTiming

/**
 * Shows the current (and, faintly, the next) line in the header. Word timing comes from the
 * parsed lyric file; lines without word times are estimated by syllables exactly like the stage.
 */
@Composable
fun ZyxInlineLyricsStrip(
    lyrics: List<LyricsEntry>,
    durationMs: Long,
    isPlaying: Boolean,
    accent: Color,
    positionMsProvider: () -> Long,
    modifier: Modifier = Modifier,
) {
    val document = remember(lyrics, durationMs) {
        lyrics.toZyxLyricsDocument(durationMs = durationMs)
    }
    if (document.isEmpty) return
    val style = rememberZyxLyricsStyle(accent)
    val compact = remember(style) {
        style.copy(
            animation = ZyxLyricsAnimation.Sweep,
            baseFontSizeSp = 16f,
            showPreviousLine = false,
            autoScroll = false,
            lineGapRatio = 1f,
        )
    }

    // Pick the active line plus the following one so the strip can keep a stable height.
    val lines = remember(document) { document.lines }
    val picked = remember(lines, positionMsProvider()) { pickTwoLineWindow(lines, positionMsProvider()) }

    Box(modifier.fillMaxWidth().height(26.dp)) {
        ZyxAnimatedLyrics(
            lines = picked.lines,
            positionMsProvider = positionMsProvider,
            style = compact,
            isPlaying = isPlaying,
            onSeek = {},
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private data class TwoLineWindow(val lines: List<ZyxLyricLine>)

/**
 * Returns a two-line slice starting at the active line. Kept as a helper so the strip never
 * allocates a whole new document on each frame.
 */
private fun pickTwoLineWindow(lines: List<ZyxLyricLine>, positionMs: Long): TwoLineWindow {
    if (lines.isEmpty()) return TwoLineWindow(emptyList())
    val sec = positionMs / 1000.0
    val idx = lines.indexOfLast { it.startSec <= sec }.coerceAtLeast(0)
    val from = (idx - 0).coerceAtMost((lines.size - 1).coerceAtLeast(0))
    val slice = lines.subList(from, (from + 2).coerceAtMost(lines.size)).toList()
    return TwoLineWindow(slice.mapIndexed { i, line ->
        if (line.words.isEmpty()) {
            line.copy(
                words = ZyxWordTiming.estimate(
                    line.startSec,
                    line.endSec,
                    line.text.split(Regex("\\s+")).filter(String::isNotBlank),
                ),
                index = i,
            )
        } else {
            line.copy(index = i)
        }
    })
}

@Suppress("unused")
private fun ZyxLyricWord.midSec(): Double = (startSec + endSec) / 2.0
