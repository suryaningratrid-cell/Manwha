/*
 * NomaTune (2026) — Ported for Noctyra Music
 * © Shahdullah — github.com/shahdullah (GPL-3.0)
 * Based on ArchiveTune (2026) © Rukamori — github.com/rukamori (GPL-3.0)
 */

package moe.rukamori.archivetune.nomarecap

import androidx.media3.common.Player
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.hilt.android.scopes.ViewModelScoped
import java.time.LocalDateTime
import java.time.ZoneOffset
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.db.MusicDatabase
import moe.rukamori.archivetune.db.entities.Album
import moe.rukamori.archivetune.db.entities.Artist
import moe.rukamori.archivetune.db.entities.Song
import moe.rukamori.archivetune.extensions.toMediaItem
import moe.rukamori.archivetune.extensions.togglePlayPause
import moe.rukamori.archivetune.playback.PlayerConnection
import moe.rukamori.archivetune.playback.queues.ListQueue

@OptIn(ExperimentalCoroutinesApi::class)
@ViewModelScoped
class NomaRecapRepository @Inject constructor(
    private val database: MusicDatabase,
) {
    private val connection = MutableStateFlow<PlayerConnection?>(null)
    private val recapAudioMuted = MutableStateFlow(false)
    private val recapQueueActive = MutableStateFlow(false)
    private var savedUnmutedVolume: Float = 1f

    internal fun attach(player: PlayerConnection) {
        connection.value = player
    }

    internal fun detach(player: PlayerConnection) {
        releaseMute()
        connection.compareAndSet(player, null)
    }

    internal fun releaseMute() {
        if (recapAudioMuted.value) {
            recapAudioMuted.value = false
            connection.value?.player?.volume = savedUnmutedVolume.coerceIn(0.05f, 1f)
        }
    }

    internal fun toggleMute() {
        val conn = connection.value ?: return
        val nextMuted = !recapAudioMuted.value
        recapAudioMuted.value = nextMuted
        if (nextMuted) {
            val cur = conn.player.volume
            if (cur > 0.01f) savedUnmutedVolume = cur
            conn.player.volume = 0f
        } else {
            conn.player.volume = savedUnmutedVolume.coerceIn(0.05f, 1f)
        }
    }

    internal fun playback() = connection.flatMapLatest { player ->
        if (player == null) {
            flowOf(RecapPlayback())
        } else {
            val transport = combine(player.mediaMetadata, player.isPlaying, player.playbackState) { metadata, playing, state ->
                RecapPlayback(
                    available = true,
                    currentId = metadata?.id,
                    playing = playing,
                    buffering = state == Player.STATE_BUFFERING,
                )
            }
            combine(transport, recapAudioMuted, player.error, recapQueueActive) { playback, muted, error, recapQueue ->
                playback.copy(muted = muted, failed = error != null, recapQueue = recapQueue)
            }
        }
    }

    internal suspend fun play(songs: List<Song>, startIndex: Int, title: String, toggleCurrent: Boolean) {
        val items = songs.map { it.toMediaItem() }
        withContext(Dispatchers.Main.immediate) {
            val player = checkNotNull(connection.value)
            releaseMute()
            if (toggleCurrent && player.mediaMetadata.value?.id == songs[startIndex].id) {
                player.player.togglePlayPause()
            } else {
                recapQueueActive.value = true
                player.playQueue(ListQueue(title, items, startIndex))
            }
        }
    }

    internal suspend fun startSoundtrack(songs: List<Song>, title: String) = withContext(Dispatchers.Main.immediate) {
        val conn = checkNotNull(connection.value)
        releaseMute()
        recapQueueActive.value = true
        conn.playQueue(ListQueue(title, songs.map { it.toMediaItem() }))
    }

    internal fun changes() = database.nomaRecapChanges().onStart { emit(Unit) }

    internal suspend fun load(start: LocalDateTime, end: LocalDateTime): RecapSnapshot =
        withContext(Dispatchers.IO) {
            val from = start.toInstant(ZoneOffset.UTC).toEpochMilli()
            val until = end.toInstant(ZoneOffset.UTC).toEpochMilli() + if (end.nano % 1_000_000 == 0) 0L else 1L
            val db = database.openHelper.readableDatabase
            RecapSnapshot(
                firstTimestamp = queryFirstTimestamp(db),
                totals = queryTotals(db, from, until),
                songs = queryRankedSongs(db, from, until),
                artists = queryRankedArtists(db, from, until),
                albums = queryRankedAlbums(db, from, until),
                dayHours = queryDayHours(db, from, until),
                monthlyArtists = queryMonthlyArtists(db, from, until),
            )
        }

    internal suspend fun songs(ids: List<String>): List<Song> = withContext(Dispatchers.IO) {
        ids.mapNotNull { database.song(it).first() }
    }

    internal suspend fun song(id: String): Song? = withContext(Dispatchers.IO) { database.song(id).first() }
    internal suspend fun artist(id: String): Artist? = withContext(Dispatchers.IO) { database.artist(id).first() }
    internal suspend fun album(id: String): Album? = withContext(Dispatchers.IO) { database.album(id).first() }

    private fun queryFirstTimestamp(db: SupportSQLiteDatabase): Long? {
        db.query("SELECT MIN(e.timestamp) FROM event e JOIN song s ON s.id = e.songId WHERE e.playTime > 0").use { c ->
            if (c.moveToFirst() && !c.isNull(0)) return c.getLong(0)
        }
        return null
    }

    private fun queryTotals(db: SupportSQLiteDatabase, start: Long, end: Long): RecapTotalsRow {
        val sql = """
            SELECT COALESCE(SUM(e.playTime), 0), COUNT(*), COUNT(DISTINCT s.id)
            FROM event e JOIN song s ON s.id = e.songId
            WHERE e.timestamp >= ? AND e.timestamp < ? AND e.playTime > 0
        """.trimIndent()
        db.query(SimpleSQLiteQuery(sql, arrayOf<Any>(start, end))).use { c ->
            if (c.moveToFirst()) {
                return RecapTotalsRow(
                    milliseconds = c.getLong(0),
                    plays = c.getLong(1),
                    tracks = c.getLong(2),
                )
            }
        }
        return RecapTotalsRow(0L, 0L, 0L)
    }

    private fun queryRankedSongs(db: SupportSQLiteDatabase, start: Long, end: Long): List<RecapRankedRow> {
        val sql = """
            SELECT s.id, s.title, s.thumbnailUrl,
                   COALESCE((SELECT GROUP_CONCAT(artist.name, ', ')
                             FROM song_artist_map names JOIN artist ON artist.id = names.artistId
                             WHERE names.songId = s.id), ''),
                   SUM(e.playTime) AS milliseconds, COUNT(*) AS plays
            FROM event e JOIN song s ON s.id = e.songId
            WHERE e.timestamp >= ? AND e.timestamp < ? AND e.playTime > 0
            GROUP BY s.id ORDER BY milliseconds DESC, plays DESC, s.id ASC LIMIT 5
        """.trimIndent()
        return buildList {
            db.query(SimpleSQLiteQuery(sql, arrayOf<Any>(start, end))).use { c ->
                while (c.moveToNext()) {
                    add(
                        RecapRankedRow(
                            id = c.getString(0) ?: "",
                            title = c.getString(1) ?: "",
                            artwork = if (c.isNull(2)) null else c.getString(2),
                            subtitle = c.getString(3) ?: "",
                            milliseconds = c.getLong(4),
                            plays = c.getLong(5),
                        ),
                    )
                }
            }
        }
    }

    private fun queryRankedArtists(db: SupportSQLiteDatabase, start: Long, end: Long): List<RecapRankedRow> {
        val sql = """
            SELECT a.id, a.name, a.thumbnailUrl,
                   SUM(e.playTime) AS milliseconds, COUNT(*) AS plays
            FROM event e JOIN song s ON s.id = e.songId
            JOIN song_artist_map map ON map.songId = s.id JOIN artist a ON a.id = map.artistId
            WHERE e.timestamp >= ? AND e.timestamp < ? AND e.playTime > 0
            GROUP BY a.id ORDER BY milliseconds DESC, plays DESC, a.id ASC LIMIT 5
        """.trimIndent()
        return buildList {
            db.query(SimpleSQLiteQuery(sql, arrayOf<Any>(start, end))).use { c ->
                while (c.moveToNext()) {
                    add(
                        RecapRankedRow(
                            id = c.getString(0) ?: "",
                            title = c.getString(1) ?: "",
                            subtitle = "",
                            artwork = if (c.isNull(2)) null else c.getString(2),
                            milliseconds = c.getLong(3),
                            plays = c.getLong(4),
                        ),
                    )
                }
            }
        }
    }

    private fun queryRankedAlbums(db: SupportSQLiteDatabase, start: Long, end: Long): List<RecapRankedRow> {
        val sql = """
            SELECT a.id, a.title, a.thumbnailUrl,
                   COALESCE((SELECT GROUP_CONCAT(artist.name, ', ')
                             FROM album_artist_map names JOIN artist ON artist.id = names.artistId
                             WHERE names.albumId = a.id), ''),
                   SUM(e.playTime) AS milliseconds, COUNT(*) AS plays
            FROM event e JOIN song s ON s.id = e.songId
            JOIN song_album_map map ON map.songId = s.id JOIN album a ON a.id = map.albumId
            WHERE e.timestamp >= ? AND e.timestamp < ? AND e.playTime > 0
            GROUP BY a.id ORDER BY milliseconds DESC, plays DESC, a.id ASC LIMIT 5
        """.trimIndent()
        return buildList {
            db.query(SimpleSQLiteQuery(sql, arrayOf<Any>(start, end))).use { c ->
                while (c.moveToNext()) {
                    add(
                        RecapRankedRow(
                            id = c.getString(0) ?: "",
                            title = c.getString(1) ?: "",
                            artwork = if (c.isNull(2)) null else c.getString(2),
                            subtitle = c.getString(3) ?: "",
                            milliseconds = c.getLong(4),
                            plays = c.getLong(5),
                        ),
                    )
                }
            }
        }
    }

    private fun queryMonthlyArtists(db: SupportSQLiteDatabase, start: Long, end: Long): List<RecapMonthlyArtistRow> {
        val sql = """
            SELECT CAST(strftime('%m', e.timestamp / 1000, 'unixepoch') AS INTEGER) AS month,
                   a.id, a.name, a.thumbnailUrl,
                   SUM(e.playTime) AS milliseconds, COUNT(*) AS plays
            FROM event e JOIN song s ON s.id = e.songId
            JOIN song_artist_map map ON map.songId = s.id JOIN artist a ON a.id = map.artistId
            WHERE e.timestamp >= ? AND e.timestamp < ? AND e.playTime > 0
            GROUP BY month, a.id ORDER BY month, milliseconds DESC, plays DESC, a.id ASC
        """.trimIndent()
        return buildList {
            db.query(SimpleSQLiteQuery(sql, arrayOf<Any>(start, end))).use { c ->
                while (c.moveToNext()) {
                    add(
                        RecapMonthlyArtistRow(
                            month = c.getInt(0),
                            id = c.getString(1) ?: "",
                            title = c.getString(2) ?: "",
                            artwork = if (c.isNull(3)) null else c.getString(3),
                            milliseconds = c.getLong(4),
                            plays = c.getLong(5),
                        ),
                    )
                }
            }
        }
    }

    private fun queryDayHours(db: SupportSQLiteDatabase, start: Long, end: Long): List<RecapDayHourRow> {
        val sql = """
            SELECT strftime('%Y-%m-%d', e.timestamp / 1000, 'unixepoch') AS day,
                   CAST(strftime('%H', e.timestamp / 1000, 'unixepoch') AS INTEGER) AS hour,
                   SUM(e.playTime) AS milliseconds
            FROM event e JOIN song s ON s.id = e.songId
            WHERE e.timestamp >= ? AND e.timestamp < ? AND e.playTime > 0
            GROUP BY day, hour ORDER BY day, hour
        """.trimIndent()
        return buildList {
            db.query(SimpleSQLiteQuery(sql, arrayOf<Any>(start, end))).use { c ->
                while (c.moveToNext()) {
                    val d = c.getString(0) ?: continue
                    add(
                        RecapDayHourRow(
                            day = d,
                            hour = c.getInt(1).coerceIn(0, 23),
                            milliseconds = c.getLong(2),
                        ),
                    )
                }
            }
        }
    }
}
