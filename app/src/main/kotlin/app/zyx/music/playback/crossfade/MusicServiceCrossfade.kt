/*
 * Copyright (C) 2026 MuwMix <https://github.com/MuwMix> (YumaPlayer)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package app.zyx.music.playback

import androidx.media3.common.PlaybackException
import androidx.media3.exoplayer.ExoPlayer
import java.util.concurrent.atomic.AtomicLong
import app.zyx.music.audiodsp.AutomixPlan
import app.zyx.music.audiodsp.CrossfadeTarget
import app.zyx.music.audiodsp.TrackAnalysisResult
import app.zyx.music.playback.crossfade.analyzeCachedTrack as analyzeCachedTrackImpl
import app.zyx.music.playback.crossfade.awaitCrossfadePlayerReady as awaitCrossfadePlayerReadyImpl
import app.zyx.music.playback.crossfade.awaitPrimaryCrossfadeHandoffReady as awaitPrimaryCrossfadeHandoffReadyImpl
import app.zyx.music.playback.crossfade.canHandoffWithoutRebuffer as canHandoffWithoutRebufferImpl
import app.zyx.music.playback.crossfade.cancelCrossfade as cancelCrossfadeImpl
import app.zyx.music.playback.crossfade.cancelSecondaryCrossfadePreparation as cancelSecondaryCrossfadePreparationImpl
import app.zyx.music.playback.crossfade.createSecondaryCrossfadePlayer as createSecondaryCrossfadePlayerImpl
import app.zyx.music.playback.crossfade.finishCrossfade as finishCrossfadeImpl
import app.zyx.music.playback.crossfade.hasBufferedForSmoothStart as hasBufferedForSmoothStartImpl
import app.zyx.music.playback.crossfade.isSourceOrEofError as isSourceOrEofErrorImpl
import app.zyx.music.playback.crossfade.prepareSecondaryCrossfadePlayer as prepareSecondaryCrossfadePlayerImpl
import app.zyx.music.playback.crossfade.releaseSecondaryCrossfadePlayer as releaseSecondaryCrossfadePlayerImpl
import app.zyx.music.playback.crossfade.scheduleCrossfade as scheduleCrossfadeImpl
import app.zyx.music.playback.crossfade.startCrossfade as startCrossfadeImpl

internal val crossfadePlanGeneration = AtomicLong(0L)
internal fun bumpCrossfadePlanGeneration(): Long = crossfadePlanGeneration.incrementAndGet()

internal fun MusicService.scheduleCrossfade() = scheduleCrossfadeImpl()
internal fun MusicService.prepareSecondaryCrossfadePlayer(target: CrossfadeTarget, startPositionMs: Long = 0L): ExoPlayer? =
    prepareSecondaryCrossfadePlayerImpl(target, startPositionMs)
internal fun MusicService.createSecondaryCrossfadePlayer(): ExoPlayer = createSecondaryCrossfadePlayerImpl()
internal fun MusicService.startCrossfade(
    target: CrossfadeTarget,
    durationMs: Long,
    incomingStartMs: Long = 0L,
    plan: AutomixPlan? = activeAutomixPlan,
    triggerAtMs: Long? = null,
) = startCrossfadeImpl(target, durationMs, incomingStartMs, plan, triggerAtMs)
internal suspend fun MusicService.awaitCrossfadePlayerReady(
    crossfadePlayer: ExoPlayer,
    timeoutMs: Long,
    minimumBufferedMs: Long,
): Boolean = awaitCrossfadePlayerReadyImpl(crossfadePlayer, timeoutMs, minimumBufferedMs)
internal suspend fun MusicService.finishCrossfade(
    target: CrossfadeTarget,
    incomingPlayer: ExoPlayer,
    plan: AutomixPlan? = activeAutomixPlan,
) = finishCrossfadeImpl(target, incomingPlayer, plan)
internal suspend fun MusicService.awaitPrimaryCrossfadeHandoffReady(incomingPlayer: ExoPlayer): Boolean =
    awaitPrimaryCrossfadeHandoffReadyImpl(incomingPlayer)
internal fun MusicService.canHandoffWithoutRebuffer(incomingPlayer: ExoPlayer): Boolean =
    canHandoffWithoutRebufferImpl(incomingPlayer)
internal fun MusicService.hasBufferedForSmoothStart(targetPlayer: ExoPlayer, minimumBufferedMs: Long): Boolean =
    hasBufferedForSmoothStartImpl(targetPlayer, minimumBufferedMs)
internal fun MusicService.cancelCrossfade(resetVolume: Boolean, resetPauseAtEnd: Boolean) =
    cancelCrossfadeImpl(resetVolume, resetPauseAtEnd)
internal fun isSourceOrEofError(error: PlaybackException): Boolean = isSourceOrEofErrorImpl(error)
internal fun MusicService.cancelSecondaryCrossfadePreparation() = cancelSecondaryCrossfadePreparationImpl()
internal fun MusicService.releaseSecondaryCrossfadePlayer() = releaseSecondaryCrossfadePlayerImpl()
internal suspend fun MusicService.analyzeCachedTrack(mediaId: String, durationSeconds: Double? = null): TrackAnalysisResult? =
    analyzeCachedTrackImpl(mediaId, durationSeconds)
