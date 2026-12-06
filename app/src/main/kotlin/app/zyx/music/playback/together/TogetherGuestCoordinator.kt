/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.playback.together

import app.zyx.music.playback.MusicService

import androidx.annotation.OptIn
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import app.zyx.music.R
import app.zyx.music.constants.HideExplicitKey
import app.zyx.music.constants.HideVideoKey
import app.zyx.music.extensions.SilentHandler
import app.zyx.music.extensions.toMediaItem
import app.zyx.music.playback.queue.GuestAddTracksGateDecision
import app.zyx.music.playback.queue.GuestPlayQueuePlan
import app.zyx.music.playback.queue.PlayQueueGateDecision
import app.zyx.music.playback.queue.gateAddTracks
import app.zyx.music.playback.queue.gatePlayQueue
import app.zyx.music.playback.queue.planGuestPlayQueue
import app.zyx.music.playback.queues.Queue
import app.zyx.music.together.AddTrackMode
import app.zyx.music.together.ControlAction
import app.zyx.music.together.TogetherGuestOp
import app.zyx.music.together.TogetherSessionState
import app.zyx.music.together.TogetherTrack
import app.zyx.music.utils.get

@OptIn(UnstableApi::class)
internal class TogetherGuestCoordinator(
    private val scope: CoroutineScope,
    private val dataStore: DataStore<Preferences>,
    private val delegate: Delegate,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    interface Delegate {
        fun getTogetherSessionState(): Any?
        fun isTogetherApplyingRemote(): Boolean
        fun showTogetherNotice(message: String, key: String)
        fun requestTogetherControl(action: ControlAction)
        fun requestTogetherAddTrack(track: TogetherTrack, mode: AddTrackMode)
        fun getString(resId: Int): String
        fun ensureScopesActive()
    }

    fun gatePlayQueue(queue: Queue, playWhenReady: Boolean): Boolean {
        val joined = delegate.getTogetherSessionState() as? TogetherSessionState.Joined
        val decision = gatePlayQueue(
            role = joined?.role,
            allowGuestsToControlPlayback = joined?.roomState?.settings?.allowGuestsToControlPlayback ?: false,
            isApplyingRemote = delegate.isTogetherApplyingRemote(),
        )
        when (decision) {
            is PlayQueueGateDecision.Denied -> {
                delegate.showTogetherNotice(delegate.getString(R.string.not_allowed), key = decision.noticeKey)
                return true
            }
            PlayQueueGateDecision.HandleAsGuest -> {
                if (joined == null) return true
                delegate.ensureScopesActive()
                scope.launch(SilentHandler) {
                    val initialStatus = withContext(ioDispatcher) {
                        queue
                            .getInitialStatus()
                            .filterExplicit(dataStore.get(HideExplicitKey, false))
                            .filterVideo(dataStore.get(HideVideoKey, false))
                    }

                    val targetItem = initialStatus.items.getOrNull(initialStatus.mediaItemIndex)
                        ?: queue.preloadItem?.toMediaItem()

                    val plan = planGuestPlayQueue(
                        roomState = joined.roomState,
                        targetItem = targetItem,
                        positionMs = initialStatus.position,
                        playWhenReady = playWhenReady,
                    )
                    when (plan) {
                        is GuestPlayQueuePlan.Blocked -> {
                            delegate.showTogetherNotice(delegate.getString(R.string.not_allowed), key = plan.noticeKey)
                        }
                        is GuestPlayQueuePlan.Execute -> {
                            delegate.showTogetherNotice(
                                delegate.getString(R.string.together_requesting_song_change),
                                key = plan.noticeKey,
                            )
                            plan.ops.forEach { op ->
                                when (op) {
                                    is TogetherGuestOp.Control -> delegate.requestTogetherControl(op.action)
                                    is TogetherGuestOp.AddTrack -> delegate.requestTogetherAddTrack(op.track, op.mode)
                                }
                            }
                        }
                    }
                }
                return true
            }
            PlayQueueGateDecision.PassThrough -> return false
        }
    }

    fun gatePlayNext(items: List<MediaItem>): Boolean =
        gateAddTracksInternal(items, AddTrackMode.PLAY_NEXT)

    fun gateAddToQueue(items: List<MediaItem>): Boolean =
        gateAddTracksInternal(items, AddTrackMode.ADD_TO_QUEUE)

    private fun gateAddTracksInternal(items: List<MediaItem>, mode: AddTrackMode): Boolean {
        val joined = delegate.getTogetherSessionState() as? TogetherSessionState.Joined
        val decision = gateAddTracks(
            role = joined?.role,
            allowGuestAdd = joined?.roomState?.settings?.allowGuestsToAddTracks ?: false,
            items = items,
        )
        when (decision) {
            is GuestAddTracksGateDecision.Allowed -> {
                val ordered = if (mode == AddTrackMode.PLAY_NEXT) decision.tracks.asReversed() else decision.tracks
                ordered.forEach { track ->
                    delegate.requestTogetherAddTrack(track, mode)
                }
                return true
            }
            GuestAddTracksGateDecision.Denied -> return true
            GuestAddTracksGateDecision.PassThrough -> return false
        }
    }
}
