package app.zyx.music.playback.host

import app.zyx.music.playback.discord.*
import app.zyx.music.playback.history.*

import app.zyx.music.playback.MusicService

import android.os.SystemClock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import app.zyx.music.constants.DiscordTokenKey
import app.zyx.music.constants.EnableDiscordRPCKey
import app.zyx.music.constants.ListenBrainzEnabledKey
import app.zyx.music.constants.ListenBrainzTokenKey
import app.zyx.music.extensions.currentMetadata
import app.zyx.music.models.MediaMetadata
import app.zyx.music.playback.discord.DiscordHoldController
import app.zyx.music.playback.discord.DiscordPresenceApplier
import app.zyx.music.playback.discord.DiscordSyncOrchestrator
import app.zyx.music.playback.discord.DiscordSyncRequest
import app.zyx.music.playback.history.PlaybackHistoryStore
import app.zyx.music.playback.history.PlaybackHistoryTracker
import app.zyx.music.playback.history.remotePlaybackTrackingUrl as storeRemotePlaybackTrackingUrl
import app.zyx.music.ui.screens.settings.DiscordPresenceManager
import app.zyx.music.ui.screens.settings.ListenBrainzManager
import app.zyx.music.utils.get
import timber.log.Timber

internal fun MusicService.startDiscordSyncWorker() = discordSyncOrchestrator.startDiscordSyncWorker()
internal fun MusicService.requestDiscordSync(reason: String, force: Boolean = false) =
    discordSyncOrchestrator.requestDiscordSync(reason, force)
internal fun MusicService.forceDiscordSync(reason: String) = discordSyncOrchestrator.forceDiscordSync(reason)
internal fun MusicService.ensureDiscordSyncFresh(epoch: Long) = discordSyncOrchestrator.ensureDiscordSyncFresh(epoch)

internal fun MusicService.updateActiveDiscordHoldState(nextHoldState: ActiveHoldState?) =
    discordHoldController.updateActiveDiscordHoldState(nextHoldState)
internal fun MusicService.reconcileDiscordHoldTimeoutJob(previousHoldState: ActiveHoldState?, nextHoldState: ActiveHoldState?) =
    discordHoldController.reconcileDiscordHoldTimeoutJob(previousHoldState, nextHoldState)
internal fun MusicService.clearDiscordHoldState() = discordHoldController.clearDiscordHoldState()
internal fun MusicService.markLastAppliedVisiblePresence(visibleDecision: DiscordPresenceDecision.Visible) =
    discordHoldController.markLastAppliedVisiblePresence(visibleDecision)

internal suspend fun MusicService.addPendingDiscordRefreshWaiter(waiter: CompletableDeferred<Boolean>) =
    discordSyncOrchestrator.addPendingDiscordRefreshWaiter(waiter)
internal suspend fun MusicService.takePendingDiscordRefreshWaiters(): List<CompletableDeferred<Boolean>> =
    discordSyncOrchestrator.takePendingDiscordRefreshWaiters()
internal suspend fun MusicService.requeueDiscordRefreshWaiters(waiters: List<CompletableDeferred<Boolean>>) =
    discordSyncOrchestrator.requeueDiscordRefreshWaiters(waiters)
internal fun MusicService.completeDiscordRefreshWaiters(waiters: List<CompletableDeferred<Boolean>>, result: Boolean) =
    discordSyncOrchestrator.completeDiscordRefreshWaiters(waiters, result)
internal suspend fun MusicService.refreshDiscordNow(): Boolean = discordSyncOrchestrator.refreshDiscordNow()
internal suspend fun MusicService.syncDiscordStateInternal(request: DiscordSyncRequest) =
    discordSyncOrchestrator.syncDiscordStateInternal(request)

internal suspend fun MusicService.applyDiscordPresenceDecision(
    request: DiscordSyncRequest,
    resolution: DiscordPresenceResolution,
    token: String,
    song: app.zyx.music.db.entities.Song?,
): Boolean = DiscordPresenceApplier(this).applyDiscordPresenceDecision(request, resolution, token, song)

internal suspend fun MusicService.buildDiscordPresenceSnapshot(
    song: app.zyx.music.db.entities.Song?,
    isPaused: Boolean,
): DiscordPresenceSnapshot? = DiscordPresenceApplier(this).buildDiscordPresenceSnapshot(song, isPaused)

internal fun MusicService.historyThresholdMs(): Long = PlaybackHistoryTracker(this).historyThresholdMs()
internal fun MusicService.currentHistoryPlayedMs(nowElapsedMs: Long = SystemClock.elapsedRealtime()): Long =
    PlaybackHistoryTracker(this).currentHistoryPlayedMs(nowElapsedMs)
internal fun MusicService.flushCurrentHistoryPlayedTime(nowElapsedMs: Long = SystemClock.elapsedRealtime()) =
    PlaybackHistoryTracker(this).flushCurrentHistoryPlayedTime(nowElapsedMs)

internal fun MusicService.updatePendingHistoryFinalization(
    mediaId: String,
    sessionToken: Long,
    result: ImmediateHistoryResult,
) = PlaybackHistoryStore(this).updatePendingHistoryFinalization(mediaId, sessionToken, result)
internal fun MusicService.enqueueCurrentHistorySessionForFinalization() =
    PlaybackHistoryStore(this).enqueueCurrentHistorySessionForFinalization()
internal fun MusicService.popPendingHistoryFinalization(mediaId: String): PendingHistoryFinalization? =
    PlaybackHistoryStore(this).popPendingHistoryFinalization(mediaId)

internal fun MusicService.beginHistorySession(mediaId: String?, forceNew: Boolean = false) =
    PlaybackHistoryTracker(this).beginHistorySession(mediaId, forceNew)
internal fun MusicService.updateHistoryTrackingPlaybackState() = PlaybackHistoryTracker(this).updateHistoryTrackingPlaybackState()
internal fun MusicService.syncHistoryThresholdJob() = PlaybackHistoryTracker(this).syncHistoryThresholdJob()
internal fun MusicService.maybeRecordCurrentPlaybackHistory() =
    PlaybackHistoryStore(this, PlaybackHistoryTracker(this)).maybeRecordCurrentPlaybackHistory()

internal suspend fun MusicService.insertPlaybackHistoryEvent(
    mediaId: String,
    playTimeMs: Long,
    mediaMetadata: MediaMetadata?,
): Long? = PlaybackHistoryStore(this).insertPlaybackHistoryEvent(mediaId, playTimeMs, mediaMetadata)

internal suspend fun MusicService.registerRemotePlaybackHistory(mediaId: String): Boolean =
    PlaybackHistoryStore(this).registerRemotePlaybackHistory(mediaId)

internal fun app.zyx.music.innertube.models.response.PlayerResponse.PlaybackTracking.remotePlaybackTrackingUrl(): String? =
    storeRemotePlaybackTrackingUrl()

internal fun MusicService.notifyScrobbleManagerOnStart() =
    scrobbleManager?.onSongStart(player.currentMetadata, duration = player.duration)
internal fun MusicService.notifyScrobbleManagerOnStop() = scrobbleManager?.onSongStop()
internal fun MusicService.updateScrobbleManagerState(isPlaying: Boolean) =
    scrobbleManager?.onPlayerStateChanged(isPlaying, player.currentMetadata, duration = player.duration)

internal fun MusicService.ensurePresenceManagerInternal() {
    if (DiscordPresenceManager.isRunning() && lastPresenceToken != null) return

    scope.launch {
        if (!dataStore.get(EnableDiscordRPCKey, true)) {
            if (DiscordPresenceManager.isRunning()) {
                Timber.tag("MusicService").d("Discord RPC disabled → stopping presence manager")
                try {
                    DiscordPresenceManager.stop()
                } catch (_: Exception) {
                }
                lastPresenceToken = null
            }
            return@launch
        }

        val key: String = dataStore.get(DiscordTokenKey, "")
        if (key.isNullOrBlank()) {
            if (DiscordPresenceManager.isRunning()) {
                Timber.tag("MusicService").d("No Discord OAuth session -> stopping presence manager")
                try {
                    DiscordPresenceManager.stop()
                } catch (_: Exception) {
                }
                lastPresenceToken = null
            }
            return@launch
        }

        if (DiscordPresenceManager.isRunning() && lastPresenceToken == key) {
            return@launch
        }

        try {
            DiscordPresenceManager.stop()
            DiscordPresenceManager.start(
                context = this@ensurePresenceManagerInternal,
                token = key,
            )
            DiscordPresenceManager.setOnTransportInvalidated { reason ->
                Timber.tag(app.zyx.music.playback.discord.DiscordConstants.DISCORD_SYNC_TAG).w(
                    "transport invalidated reason=%s; requesting forced sync",
                    reason,
                )
                requestDiscordSync(
                    reason = "transport_invalidated:$reason",
                    force = true,
                )
            }
            Timber.tag("MusicService").d("Presence manager started")
            lastPresenceToken = key
            requestDiscordSync(
                reason = "presence_manager_started",
                force = true,
            )
        } catch (ex: Exception) {
            Timber.tag("MusicService").e(ex, "Failed to start presence manager")
        }
    }
}

internal suspend fun MusicService.handlePresenceAndListenBrainzInternal(
    mediaId: String?,
    mediaMetadata: MediaMetadata?,
    durationMs: Long,
    positionMs: Long,
    reason: String,
) {
    listenBrainzJob?.cancel()
    listenBrainzJob = scope.launch(Dispatchers.IO) {
        try {
            delay(500L)
            val song = if (mediaId != null) database.song(mediaId).first() else null
            val finalSong =
                resolvePresenceSong(
                    dbSong = song,
                    mediaMetadata = mediaMetadata,
                    durationMs = durationMs,
                ) ?: return@launch

            val lbEnabled = dataStore.get(ListenBrainzEnabledKey, false)
            val lbToken = dataStore.get(ListenBrainzTokenKey, "")
            if (lbEnabled && !lbToken.isNullOrBlank()) {
                ListenBrainzManager.submitPlayingNow(this@handlePresenceAndListenBrainzInternal, lbToken, finalSong, positionMs)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.tag("MusicService").v(e, "ListenBrainz playing_now submit failed for $reason")
        }
    }
}
