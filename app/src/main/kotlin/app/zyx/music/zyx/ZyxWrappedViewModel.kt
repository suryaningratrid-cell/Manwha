/*
 * ZYX Music Player (2026)
 * Supplies the Wrapped recap with real listening data from Yuma's stats tables
 * (event history, listening-by-hour/day), so Wrapped is never a mockup.
 */

package app.zyx.music.zyx

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.zyx.music.db.MusicDatabase
import app.zyx.music.zyx.wrapped.ZyxWrappedData
import app.zyx.music.zyx.wrapped.ZyxWrappedTrack
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import javax.inject.Inject

@HiltViewModel
class ZyxWrappedViewModel
    @Inject
    constructor(
        database: MusicDatabase,
    ) : ViewModel() {
        private val yearStart = LocalDate.now().withDayOfMonth(1).withMonth(1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        private val now = LocalDateTime.now().toInstant(ZoneOffset.UTC).toEpochMilli()

        val wrapped =
            kotlinx.coroutines.flow.combine(
                database.listeningTotals(yearStart, now),
                database.mostPlayedSongsStats(yearStart, limit = -1, toTimeStamp = now),
                database.mostPlayedArtists(yearStart, limit = -1, toTimeStamp = now),
                database.listeningByHour(yearStart, now),
                database.listeningByDayOfWeek(yearStart, now),
            ) { totals, songs, artists, byHour, byDay ->
                val topSongs = songs.take(5).map { s ->
                    ZyxWrappedTrack(
                        title = s.title,
                        artist = "",
                        plays = s.songCountListened.toLong(),
                        minutes = (s.timeListened ?: 0L) / 60_000L,
                    )
                }
                val topArtists = artists.take(5).map { a ->
                    ZyxWrappedTrack(
                        title = a.artist.name,
                        artist = a.artist.name,
                        plays = a.songCount.toLong(),
                        minutes = ((a.timeListened ?: 0).toLong()) / 60_000L,
                    )
                }
                val busiest = byHour.maxByOrNull { it.timeListened }
                val bestDay = byDay.maxByOrNull { it.timeListened }
                ZyxWrappedData(
                    userName = "",
                    year = LocalDate.now().year,
                    totalMinutes = totals.totalTimeListened / 60_000L,
                    totalPlays = totals.totalPlayCount.toLong(),
                    uniqueArtists = artists.size,
                    uniqueTracks = songs.size,
                    topTracks = topSongs,
                    topArtists = topArtists,
                    busiestHour = busiest?.slot ?: -1,
                    topDayOfWeek = bestDay?.let { dayName(it.slot) } ?: "",
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ZyxWrappedData(userName = "", year = LocalDate.now().year, totalMinutes = 0, totalPlays = 0, uniqueArtists = 0, uniqueTracks = 0))

        private fun dayName(slot: Int): String = when (slot) {
            1 -> "Monday"
            2 -> "Tuesday"
            3 -> "Wednesday"
            4 -> "Thursday"
            5 -> "Friday"
            6 -> "Saturday"
            7 -> "Sunday"
            else -> ""
        }
    }
