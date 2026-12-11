package org.koitharu.kotatsu.stats.data

import android.content.Context
import androidx.room.withTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koitharu.kotatsu.core.db.MangaDatabase
import org.koitharu.kotatsu.list.domain.ReadingProgress
import org.koitharu.kotatsu.parsers.model.MangaState
import org.koitharu.kotatsu.stats.domain.PassportSession
import org.koitharu.kotatsu.stats.domain.StampState
import org.koitharu.kotatsu.stats.domain.computePassportStats
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PassportStore @Inject constructor(
	@ApplicationContext context: Context,
	private val db: MangaDatabase,
) {
	private val preferences = context.getSharedPreferences("reading_passport", Context.MODE_PRIVATE)
	private val mutex = Mutex()

	suspend fun update(): List<StampState> = mutex.withLock {
		val (sessions, finished) = db.withTransaction {
			val dao = db.getStatsDao()
			val sessions = dao.getSessions(0L, emptySet())
			val finished = dao.getFinishedSeriesProgress(MangaState.FINISHED.name).count { ReadingProgress.isCompleted(it) }
			sessions to finished
		}
		val result = computePassportStats(
			sessions = sessions.filter { it.duration > 0L || it.pages > 0 || it.chapters > 0 }
				.map { PassportSession(it.startedAt, it.chapters) },
			finishedSeriesCount = finished,
			observedActiveDates = preferences.getStringSet(KEY_DAYS, emptySet()).orEmpty()
				.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet(),
			previouslyUnlockedAt = preferences.all.mapNotNull { (key, value) ->
				(value as? Long)?.let { key to it }
			}.toMap(),
		)
		val edit = preferences.edit().putStringSet(KEY_DAYS, result.activeDates.map(LocalDate::toString).toSet())
		for (stamp in result.stamps) stamp.unlockedAt?.let { edit.putLong(stamp.stamp.id, it) }
		edit.apply()
		result.stamps
	}

	private companion object {
		const val KEY_DAYS = "observed_dates"
	}
}
