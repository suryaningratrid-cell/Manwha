/*
 * ZYX Music Player (2026)
 * Animated lyrics model — native Kotlin port of the word/letter animation model used by
 * NetherFlow (GPL-3.0, https://github.com/volodya-rua/NetherFlow):
 *   index.html: buildStage(), sylOf(), cleanWordTimes(), LA_HOOKS.{Wall,Lens},
 *               the ".la-*" lyric animation styles (Sweep/Letters/Wave/Shatter/Pop/Drift/Tower/Wall/Lens)
 * Ported to Compose by ZYX contributors, keeping the behaviour (word timing estimation by
 * syllables when the lyric file has no per-word times, and the per-style motion vocabulary).
 */

package app.zyx.music.zyx.lyrics

import androidx.compose.runtime.Immutable
import kotlin.math.max
import kotlin.math.min

/** The animation vocabularies offered on the Now Playing lyrics stage. */
enum class ZyxLyricsAnimation(val label: String) {
    Sweep("Sweep (classic)"),
    Wave("Wave"),
    Letters("Letters"),
    Shatter("Shatter"),
    Pop("Pop"),
    Drift("Drift"),
    Tower("Tower"),
    Wall("Wall"),
    Lens("Lens"),
    Glow("Glow"),

    /** Aether stage: cinematic perspective lines with a drifting nebula behind the sung line. */
    Aether("Aether (cinematic)"),

    /** NetherFlow "Extreme": the line is exploded into a 3D wall that collapses into place. */
    Extreme("Extreme (NetherFlow)"),

    /** NetherFlow "Hush": quiet, minimal fade with a soft underline. */
    Hush("Hush (NetherFlow)"),
}

/** How the sung line is presented when the lyric file has no word timings. */
enum class ZyxLyricsTimingMode {
    /** Use word times from the file when present, otherwise estimate by syllables. */
    Auto,

    /** Always estimate by syllables (even if the file has word timings). */
    Syllables,

    /** No word fill: light the whole line while it is sung. */
    LineOnly,
}

@Immutable
data class ZyxLyricWord(
    val text: String,
    val startSec: Double,
    val endSec: Double,
    val isHighlight: Boolean = false,
)

@Immutable
data class ZyxLyricLine(
    val index: Int,
    val startSec: Double,
    val endSec: Double,
    val text: String,
    val words: List<ZyxLyricWord> = emptyList(),
    val isInstrumental: Boolean = false,
)

/**
 * Port of NetherFlow's `sylOf`: the number of sung syllables in a word, in its own script.
 *  - Latin / Cyrillic / Greek: count vowel groups,
 *  - Devanagari and the other Indic blocks: count aksharas (consonants not joined by a virama),
 *  - Hangul: one per block, kana: one per mora, CJK: one per character.
 */
fun zyxSyllables(word: String): Int {
    if (word.isEmpty()) return 0
    val indic = word.any { it.code in 0x0900..0x0DFF }
    if (indic) {
        var n = 0
        var i = 0
        while (i < word.length) {
            val c = word[i].code
            val isConsonant = c in 0x0915..0x0939 || c in 0x0958..0x095F || c in 0x0978..0x097F ||
                c in 0x0B95..0x0BB9 || c in 0x0C95..0x0CB9
            if (isConsonant) {
                n++
                // skip a virama joining this consonant to the next one
                val next = word.getOrNull(i + 1)?.code ?: 0
                if (next == 0x094D || next == 0x0BCD) {
                    i += 2
                    continue
                }
            }
            i++
        }
        return max(1, n)
    }
    val hangul = word.any { it.code in 0xAC00..0xD7A3 }
    if (hangul) return word.count { it.code in 0xAC00..0xD7A3 || it.code in 0x1100..0x11FF }.coerceAtLeast(1)
    val kana = word.any { it.code in 0x3041..0x30FF }
    if (kana) {
        var n = 0
        for (ch in word) {
            val c = ch.code
            val small = c in 0x3041..0x3096 && (ch in "ぁぃぅぇぉっゃゅょゎ" || ch in "ァィゥェォッャュョヮ")
            if (c in 0x3041..0x30FF && !small) n++
        }
        return max(1, n)
    }
    val cjk = word.any { it.code in 0x4E00..0x9FFF || it.code in 0x3400..0x4DBF }
    if (cjk) return word.count { it.code in 0x4E00..0x9FFF || it.code in 0x3400..0x4DBF }.coerceAtLeast(1)

    var syllables = 0
    var inVowelGroup = false
    for (ch in word.lowercase()) {
        val vowel = ch in "aeiouyàáâãäåèéêëìíîïòóôõöùúûüýÿæœøāēīōū" ||
            ch in "аеёиоуыэюяіїє" || ch in "αεηιουωάέήίόύώϊϋ"
        if (vowel) {
            if (!inVowelGroup) syllables++
            inVowelGroup = true
        } else if (ch.isLetterOrDigit()) {
            inVowelGroup = false
        }
    }
    return max(1, syllables)
}

/** Fast path: the total syllables of a line's words (used for pace estimation). */
fun zyxSyllablesOf(words: List<String>): Int = words.sumOf { zyxSyllables(it) }.coerceAtLeast(1)

/**
 * Port of NetherFlow's word timing fallback: when a lyric file has no per-word times, the
 * line's duration is spread over its words by syllable count, starting 12 % into the line
 * (the singer rarely lands on the first beat) and ending with a small tail before the next line.
 */
object ZyxWordTiming {
    const val LeadInFraction = 0.12
    const val TailFraction = 0.04
    const val MaxSpanFraction = 0.92
    const val MinWordSec = 0.09

    fun estimate(
        lineStartSec: Double,
        lineEndSec: Double,
        wordTexts: List<String>,
    ): List<ZyxLyricWord> {
        if (wordTexts.isEmpty()) return emptyList()
        val dur = (lineEndSec - lineStartSec).coerceAtLeast(0.25)
        val span = min(dur * MaxSpanFraction, dur * 0.85 + 0.2)
        val syllables = wordTexts.map { zyxSyllables(it) }
        val total = syllables.sum().coerceAtLeast(1)
        val start = lineStartSec + dur * LeadInFraction
        var acc = 0
        return wordTexts.mapIndexed { index, text ->
            val from = start + span * acc / total
            acc += syllables[index]
            val to = start + span * acc / total
            ZyxLyricWord(
                text = text,
                startSec = from.coerceAtLeast(lineStartSec),
                endSec = max(to, from + MinWordSec).coerceAtMost(lineEndSec),
            )
        }
    }

    /**
     * Cleans file-provided word times: monotonic starts, no overlap, every word at least
     * [MinWordSec] long and never past the line's end (NetherFlow's `cleanWordTimes`).
     */
    fun clean(
        lineStartSec: Double,
        lineEndSec: Double,
        words: List<ZyxLyricWord>,
    ): List<ZyxLyricWord> {
        if (words.isEmpty()) return emptyList()
        var cursor = lineStartSec
        val out = ArrayList<ZyxLyricWord>(words.size)
        for (i in words.indices) {
            val w = words[i]
            val start = w.startSec.coerceIn(cursor, lineEndSec)
            val nextStart = words.getOrNull(i + 1)?.startSec ?: lineEndSec
            val end = max(w.endSec, start + MinWordSec).coerceAtMost(max(lineEndSec, nextStart))
            out += w.copy(startSec = start, endSec = max(start, end))
            cursor = end
        }
        return out
    }

    /** Builds the word list for a line following [mode]. */
    fun forLine(
        lineStartSec: Double,
        lineEndSec: Double,
        text: String,
        fileWords: List<ZyxLyricWord>,
        mode: ZyxLyricsTimingMode,
    ): List<ZyxLyricWord> {
        val texts = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        return when (mode) {
            ZyxLyricsTimingMode.LineOnly -> texts.map {
                ZyxLyricWord(it, lineStartSec, lineEndSec)
            }

            ZyxLyricsTimingMode.Syllables ->
                estimate(lineStartSec, lineEndSec, texts)

            ZyxLyricsTimingMode.Auto ->
                if (fileWords.isNotEmpty()) clean(lineStartSec, lineEndSec, fileWords)
                else estimate(lineStartSec, lineEndSec, texts)
        }
    }
}

/** Progress of one word at a given song position, clamped to 0..1. */
fun ZyxLyricWord.progressAt(positionSec: Double): Float {
    if (positionSec <= startSec) return 0f
    if (positionSec >= endSec) return 1f
    val span = (endSec - startSec)
    if (span <= 1e-6) return 1f
    return ((positionSec - startSec) / span).toFloat().coerceIn(0f, 1f)
}

/** The word being sung at [positionSec], if any. */
fun List<ZyxLyricWord>.activeIndexAt(positionSec: Double): Int =
    indexOfLast { positionSec >= it.startSec }

/** Which end of the line the accent word sits on (NetherFlow's "longest word" emphasis). */
fun accentWordIndex(words: List<String>): Int {
    if (words.size <= 2) return -1
    var best = 0
    for (i in words.indices) if (words[i].length > words[best].length) best = i
    return best
}

/** Scatter offsets for the Shatter style, deterministic per index. */
fun shatterOffset(index: Int): FloatArray {
    val h = (index * 2654435761L) and 0x7FFFFFFFL
    val a = ((h % 1000) / 1000f - 0.5f) * 2.4f
    val b = (((h / 1000) % 1000) / 1000f - 0.5f) * 2.0f
    val c = (((h / 1000000) % 1000) / 1000f) * 360f
    return floatArrayOf(a, b, c)
}

/** Easing helpers shared with the renderer. */
internal fun easeOutCubic(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return 1f - (1 - x) * (1 - x) * (1 - x)
}

internal fun easeInOutCubic(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return if (x < 0.5f) 4 * x * x * x else 1 - (-2 * x + 2).let { it * it * it } / 2
}

internal fun springyPop(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    val c = 1.70158f
    return 1f + (c + 1) * (x - 1).let { it * it * it } + c * (x - 1).let { it * it }
}
