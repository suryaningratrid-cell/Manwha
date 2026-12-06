/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.utils

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import app.zyx.music.constants.InnerTubeCookieKey
import app.zyx.music.constants.YtmSyncKey
import app.zyx.music.db.MusicDatabase
import app.zyx.music.innertube.utils.hasYouTubeLoginCookie
import app.zyx.music.spotify.SpotifyLibraryRepository
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncState
    @Inject
    constructor(
        @ApplicationContext val context: Context,
        val database: MusicDatabase,
        val spotifyRepository: SpotifyLibraryRepository,
    ) {
        val syncScope = CoroutineScope(Dispatchers.IO)
        val syncEnabled = MutableStateFlow(true)
        val syncGeneration = AtomicLong(0L)

        val syncMutex = Mutex()
        val ytmPlaylistSyncMutex = Mutex()
        val spotifyPlaylistSyncMutex = Mutex()
        val dbWriteSemaphore = Semaphore(2)
        val recentYtmLikeMutations = ConcurrentHashMap<String, Long>()

        fun markYtmLikeMutated(songId: String) {
            recentYtmLikeMutations[songId] = System.currentTimeMillis()
        }

        fun hasRecentYtmLikeMutation(songId: String, cooldownMs: Long = 120_000L): Boolean {
            val mutatedAt = recentYtmLikeMutations[songId] ?: return false
            if (System.currentTimeMillis() - mutatedAt < cooldownMs) return true
            recentYtmLikeMutations.remove(songId, mutatedAt)
            return false
        }

        init {
            syncScope.launch {
                context.dataStore.data
                    .map { it[YtmSyncKey] ?: true }
                    .distinctUntilChanged()
                    .collect { enabled ->
                        syncEnabled.value = enabled
                        if (!enabled) {
                            syncGeneration.incrementAndGet()
                        }
                    }
            }
        }

        suspend fun isLoggedIn(): Boolean {
            val cookie =
                context.dataStore.data
                    .map { it[InnerTubeCookieKey] }
                    .first()
            return hasYouTubeLoginCookie(cookie)
        }

        suspend fun isYtmSyncEnabled(): Boolean {
            val enabled =
                context.dataStore.data
                    .map { it[YtmSyncKey] ?: true }
                    .first()
            syncEnabled.value = enabled
            if (!enabled) {
                syncGeneration.incrementAndGet()
            }
            return enabled
        }

        fun isSyncStillEnabled(gen: Long): Boolean = syncEnabled.value && syncGeneration.get() == gen
    }

internal fun likedSongTimestamp(
    baseTimestamp: LocalDateTime,
    index: Int,
): LocalDateTime = baseTimestamp.minusSeconds(index.toLong())
