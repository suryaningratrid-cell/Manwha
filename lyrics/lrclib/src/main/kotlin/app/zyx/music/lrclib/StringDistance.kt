/*
 * ZYX Music Player (2026)
 * Local Levenshtein distance for lrclib result matching. Kept in the module so lrclib has no
 * build dependency on :core.
 */

package app.zyx.music.lrclib

internal fun levenshteinDistance(
    s1: CharSequence,
    s2: CharSequence,
): Int {
    val len1 = s1.length
    val len2 = s2.length
    if (len1 == 0) return len2
    if (len2 == 0) return len1
    var prev = IntArray(len2 + 1) { it }
    var cur = IntArray(len2 + 1)
    for (i in 1..len1) {
        cur[0] = i
        for (j in 1..len2) {
            val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
            cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
        }
        val t = prev
        prev = cur
        cur = t
    }
    return prev[len2]
}
