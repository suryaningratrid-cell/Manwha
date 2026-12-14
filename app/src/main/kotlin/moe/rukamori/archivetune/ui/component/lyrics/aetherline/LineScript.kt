/*
 * Ported from GHOSTxASR/AETHER (`ui/lyrics/line/LineScript.kt` & `WordTiming.kt`, GPL-3.0).
 */
package moe.rukamori.archivetune.ui.component.lyrics.aetherline

import moe.rukamori.archivetune.ui.component.lyrics.YumaLyricsDocument

internal class LinePhrase(
    val line: Int,
    val text: String,
    val startMs: Long,
    val wordStarts: LongArray,
    val endMs: Long,
    val estimated: Boolean,
)

internal class LineScript(
    val phrases: List<LinePhrase>,
    val songEndMs: Long?,
    val timed: Boolean,
) {
    fun phraseOf(line: Int): Int = phrases.indexOfFirst { it.line == line }

    companion object {
        const val MIN_CONNECTOR_MS = 240L
        const val OPEN_OUTRO_MS = 12_000L
        const val PLAIN_STEP_MS = 6_000L
        private const val VOWELS = "aeiouyàáâãäåæèéêëìíîïòóôõöøùúûüýÿœ"

        fun fromYuma(document: YumaLyricsDocument): LineScript {
            val rawLines = document.lines
            if (rawLines.isEmpty()) return LineScript(emptyList(), null, timed = true)
            val phrases = ArrayList<LinePhrase>(rawLines.size)
            val allZeroOrFlat = rawLines.count { it.timeMs > 0L } <= 1 && rawLines.size > 1
            var syntheticCursorMs = 600L

            for (i in rawLines.indices) {
                val line = rawLines[i]
                if (line.isInstrumental) continue
                val trimmed = line.text.trim()
                val splitWords = LinePhraseSetter.words(trimmed)
                if (splitWords.isEmpty()) continue

                val prevEndMs = phrases.lastOrNull()?.endMs ?: 0L
                val effectiveStartMs = when {
                    allZeroOrFlat -> syntheticCursorMs
                    line.timeMs <= prevEndMs && phrases.isNotEmpty() -> prevEndMs + MIN_CONNECTOR_MS
                    else -> line.timeMs
                }
                if (allZeroOrFlat) {
                    syntheticCursorMs = effectiveStartMs + 4_200L
                }

                val nextStart = if (allZeroOrFlat) {
                    syntheticCursorMs
                } else {
                    rawLines.getOrNull(i + 1)?.timeMs?.takeIf { it > effectiveStartMs }
                }
                val rawEnd = line.endTimeMs.takeIf { it > effectiveStartMs }
                    ?: nextStart
                    ?: (effectiveStartMs + 4_200L)
                val endBound = if (nextStart != null) minOf(rawEnd, nextStart) else rawEnd
                val safeEnd = maxOf(endBound, effectiveStartMs + 360L)

                val providerWords = line.words.filter { it.text.isNotBlank() }
                val hasExactWordTiming = !allZeroOrFlat && providerWords.size == splitWords.size
                val wordStarts = if (hasExactWordTiming) {
                    var prev = effectiveStartMs
                    LongArray(splitWords.size) { idx ->
                        val wStart = providerWords[idx].startMs.coerceIn(prev, safeEnd)
                        prev = wStart
                        wStart
                    }
                } else {
                    val weights = IntArray(splitWords.size) { idx -> syllables(splitWords[idx]) }
                    val totalWeight = weights.sum().coerceAtLeast(1)
                    val span = (safeEnd - effectiveStartMs).coerceAtLeast(splitWords.size.toLong())
                    var acc = 0
                    LongArray(splitWords.size) { idx ->
                        val t = effectiveStartMs + (span * acc) / totalWeight
                        acc += weights[idx]
                        t
                    }
                }

                phrases += LinePhrase(
                    line = i,
                    text = trimmed,
                    startMs = effectiveStartMs,
                    wordStarts = wordStarts,
                    endMs = maxOf(safeEnd, wordStarts.last()),
                    estimated = !hasExactWordTiming,
                )
            }

            for (k in 0 until phrases.size - 1) {
                val a = phrases[k]
                val b = phrases[k + 1]
                if (b.startMs - a.endMs < MIN_CONNECTOR_MS) {
                    val last = a.wordStarts.last()
                    val end = maxOf(last + (a.endMs - last) / 2, b.startMs - MIN_CONNECTOR_MS).coerceAtMost(b.startMs)
                    phrases[k] = LinePhrase(a.line, a.text, a.startMs, a.wordStarts, maxOf(end, last), a.estimated)
                }
            }

            val lastEnd = phrases.lastOrNull()?.endMs?.plus(OPEN_OUTRO_MS / 2)
            return LineScript(
                phrases = phrases,
                songEndMs = lastEnd,
                timed = true,
            )
        }

        private fun syllables(word: String): Int {
            val letters = word.lowercase().filter { it.isLetter() }
            if (letters.isEmpty()) return 1
            var groups = 0
            var inVowel = false
            for (c in letters) {
                val vowel = c in VOWELS
                if (vowel && !inVowel) groups++
                inVowel = vowel
            }
            if (groups > 1 && letters.endsWith("e") && !letters.endsWith("le") && letters.length > 3) groups--
            return groups.coerceAtLeast(1)
        }
    }
}
