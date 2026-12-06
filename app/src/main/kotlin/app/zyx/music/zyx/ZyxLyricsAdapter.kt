/*
 * ZYX Music Player (2026)
 * Bridges Yuma's parsed lyrics (LyricsEntry + per-word WordTimestamp, from LRC/eLRC/YRC/QRC/TTML)
 * into the ZYX animated-lyrics model, and supplies the accent/length data the renderer needs.
 */

package app.zyx.music.zyx

import androidx.compose.runtime.Immutable
import app.zyx.music.lyrics.model.LyricsEntry
import app.zyx.music.lyrics.model.WordTimestamp
import app.zyx.music.zyx.lyrics.ZyxLyricLine
import app.zyx.music.zyx.lyrics.ZyxLyricWord
import app.zyx.music.zyx.lyrics.accentWordIndex
import app.zyx.music.zyx.lyrics.zyxSyllables

@Immutable
data class ZyxLyricsDocument(
    val lines: List<ZyxLyricLine> = emptyList(),
    val isWordSynced: Boolean = false,
    val songwriters: List<String> = emptyList(),
) {
    val isEmpty: Boolean get() = lines.isEmpty()
}

/**
 * Converts parsed entries into renderable lines. End times come from the next line (with the
 * track duration as the last line's end), and each word carries its own file timing when the
 * provider gave one (TTML / QRC / YRC / eLRC).
 */
fun List<LyricsEntry>.toZyxLyricsDocument(
    durationMs: Long,
    songwriters: List<String> = emptyList(),
): ZyxLyricsDocument {
    if (isEmpty()) return ZyxLyricsDocument()
    val sorted = sortedBy { it.time }
    var anyWords = false
    val lines = ArrayList<ZyxLyricLine>(sorted.size)
    for (i in sorted.indices) {
        val entry = sorted[i]
        val startMs = entry.time.coerceAtLeast(0L)
        val nextStart = sorted.getOrNull(i + 1)?.time ?: (durationMs.takeIf { it > startMs } ?: (startMs + 6000L))
        val endMs = if (nextStart > startMs) nextStart else startMs + 4000L
        val words = entry.words
            ?.filter { it.text.isNotBlank() }
            ?.map { it.toZyxWord(startMs, endMs) }
            ?.takeIf { it.isNotEmpty() }
        if (words != null) anyWords = true
        val text = entry.text.ifBlank {
            words?.joinToString(" ") { it.text }.orEmpty()
        }
        lines += ZyxLyricLine(
            index = i,
            startSec = startMs / 1000.0,
            endSec = endMs / 1000.0,
            text = text,
            words = words ?: emptyList(),
            isInstrumental = entry.isInstrumental || text.isBlank(),
        )
    }
    return ZyxLyricsDocument(
        lines = lines,
        isWordSynced = anyWords,
        songwriters = songwriters,
    )
}

private fun WordTimestamp.toZyxWord(lineStartMs: Long, lineEndMs: Long): ZyxLyricWord {
    val start = (startTime * 1000.0).toLong().coerceIn(lineStartMs, lineEndMs)
    val end = (endTime * 1000.0).toLong().coerceIn(start + 60, lineEndMs)
    return ZyxLyricWord(
        text = text.trim(),
        startSec = start / 1000.0,
        endSec = end / 1000.0,
        isHighlight = text.trim().length >= 6,
    )
}

/** The "emphasis" word of a line: the longest one, as NetherFlow styles it in italic accent. */
fun ZyxLyricLine.accentIndex(): Int = accentWordIndex(text.split(Regex("\\s+")))

/** Rough reading pace for a line, in syllables per second (used for karaoke fallback timing). */
fun ZyxLyricLine.syllablePace(positionSec: Double): Double {
    val span = (endSec - startSec).coerceAtLeast(0.25)
    val syllables = zyxSyllables(text)
    return syllables / span
}

/** Highlight/energy of the currently sung word, for background reactivity. */
fun ZyxLyricsDocument.energyAt(positionSec: Double): Float {
    if (lines.isEmpty()) return 0f
    val idx = lines.indexOfLast { it.startSec <= positionSec }.coerceAtLeast(0)
    val line = lines[idx]
    if (line.words.isEmpty()) return if (positionSec in line.startSec..line.endSec) 0.35f else 0f
    val w = line.words.indexOfLast { it.startSec <= positionSec }
    if (w < 0) return 0f
    val word = line.words[w]
    val span = (word.endSec - word.startSec).coerceAtLeast(0.001)
    return ((positionSec - word.startSec) / span).toFloat().coerceIn(0f, 1f)
}
