package org.koitharu.kotatsu.stats.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class ComputePassportStatsTest {
	private val utc = ZoneId.of("UTC")

	@Test fun ensuresStampsPersistWhenSessionsAreCleared() {
		val first = computePassportStats(listOf(session("2026-01-01T01:00:00Z", 30)), 0, zoneId = utc, nowEpochMs = 45)
		val previous = first.stamps.mapNotNull { stamp -> stamp.unlockedAt?.let { stamp.stamp.id to it } }.toMap()
		val cleared = computePassportStats(emptyList(), 0, first.activeDates, previous, utc, 50)
		assertEquals(45L, cleared.stamps.single { it.stamp == PassportStamp.MARATHON }.unlockedAt ?: -1L)
		assertTrue(cleared.stamps.single { it.stamp == PassportStamp.NIGHT_OWL }.isUnlocked)
		assertFalse(cleared.stamps.single { it.stamp == PassportStamp.FINISHER }.isUnlocked)
	}

	@Test fun reregistersPriorActiveDatesAndDoesNotCountDisjointDaysAsAStreak() {
		val days = (1L..6).map { LocalDate.of(2026, 1, 1).plusDays(it - 1) }.toSet()
		val disjoint = computePassportStats(listOf(session("2026-01-08T12:00:00Z", 1)), 0, days, zoneId = utc)
		assertEquals(6, disjoint.stamps.single { it.stamp == PassportStamp.STREAK_7 }.progress)
		val contiguous = computePassportStats(listOf(session("2026-01-07T12:00:00Z", 0)), 1, disjoint.activeDates, zoneId = utc)
		assertTrue(contiguous.stamps.single { it.stamp == PassportStamp.STREAK_7 }.isUnlocked)
		assertTrue(contiguous.stamps.single { it.stamp == PassportStamp.FINISHER }.isUnlocked)
	}

	@Test fun chapterCountsAndNightWindowUseLocalTime() {
		val result = computePassportStats(
			listOf(session("2026-01-01T17:30:00Z", 20), session("2026-01-01T23:00:00Z", 80)),
			0, zoneId = ZoneId.of("Asia/Jakarta"),
		)
		assertEquals(setOf(LocalDate.of(2026, 1, 2)), result.activeDates)
		assertTrue(result.stamps.single { it.stamp == PassportStamp.NIGHT_OWL }.isUnlocked)
		assertTrue(result.stamps.single { it.stamp == PassportStamp.BOOKWORM_100 }.isUnlocked)
	}

	private fun session(time: String, chapters: Int) = PassportSession(Instant.parse(time).toEpochMilli(), chapters)
}
