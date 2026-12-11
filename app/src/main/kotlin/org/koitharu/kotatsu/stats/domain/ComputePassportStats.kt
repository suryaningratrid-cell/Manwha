// Adapted from Mochiku (Apache-2.0); see docs/mochiku-port.md for attribution.
package org.koitharu.kotatsu.stats.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal data class PassportSession(val startedAt: Long, val chapters: Int)

/** Mochiku's milestones, evaluated against DropSauce reading sessions instead of Tachiyomi history rows. */
internal fun computePassportStats(
    sessions: List<PassportSession>,
    finishedSeriesCount: Int,
    observedActiveDates: Set<LocalDate> = emptySet(),
    previouslyUnlockedAt: Map<String, Long> = emptyMap(),
    zoneId: ZoneId = ZoneId.systemDefault(),
    nowEpochMs: Long = System.currentTimeMillis(),
): PassportComputationResult {
    val byDay = mutableMapOf<LocalDate, Int>()
    var chaptersRead = 0
    var nightOwlChapters = 0
    for ((startedAt, chapters) in sessions) {
        val time = Instant.ofEpochMilli(startedAt).atZone(zoneId)
        byDay.merge(time.toLocalDate(), chapters, Int::plus)
        chaptersRead += chapters
        if (time.hour in 0..4) nightOwlChapters += chapters
    }
    val maxChaptersInDay = byDay.values.maxOrNull() ?: 0
    val allActiveDates = (observedActiveDates + byDay.keys).toSortedSet()
    val longestStreak = computeLongestStreak(allActiveDates)

    val stamps = PassportStamp.entries.map { stamp ->
        val rawProgress = when (stamp) {
            PassportStamp.BOOKWORM_100,
            PassportStamp.BOOKWORM_1000,
            -> chaptersRead

            PassportStamp.FIRST_PAGE -> if (sessions.isNotEmpty() || allActiveDates.isNotEmpty()) 1 else 0

            PassportStamp.STREAK_7,
            PassportStamp.STREAK_30,
            -> longestStreak

            PassportStamp.NIGHT_OWL -> nightOwlChapters
            PassportStamp.MARATHON -> maxChaptersInDay
            PassportStamp.FINISHER -> finishedSeriesCount
        }

        val existingUnlock = previouslyUnlockedAt[stamp.id]
        val unlockedAt = existingUnlock ?: if (rawProgress >= stamp.goal) nowEpochMs else null
        val displayProgress = if (unlockedAt != null) {
            stamp.goal
        } else {
            rawProgress.coerceIn(0, stamp.goal)
        }

        StampState(
            stamp = stamp,
            progress = displayProgress,
            goal = stamp.goal,
            unlockedAt = unlockedAt,
        )
    }

    return PassportComputationResult(
        stamps = stamps,
        activeDates = allActiveDates,
    )
}

private fun computeLongestStreak(sortedUniqueDates: Set<LocalDate>): Int {
    var best = 0
    var current = 0
    var previous: LocalDate? = null
    for (date in sortedUniqueDates) {
        current = if (previous != null && previous.plusDays(1) == date) {
            current + 1
        } else {
            1
        }
        if (current > best) {
            best = current
        }
        previous = date
    }
    return best
}
