/*
 * YumaPlayer (2026) | Original work by MuwMix / GPL-3.0 License
 */

/*
 * Copyright (C) 2026 MuwMix <https://github.com/MuwMx> (YumaPlayer)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package moe.rukamori.archivetune.playback.engine

import androidx.media3.exoplayer.ExoPlayer
import moe.rukamori.archivetune.audiodsp.AudioDeck
import moe.rukamori.archivetune.audiodsp.AutomixPlan
import moe.rukamori.archivetune.audiodsp.DjFilterAudioProcessor
import moe.rukamori.archivetune.audiodsp.FALL
import moe.rukamori.archivetune.audiodsp.RISE
import moe.rukamori.archivetune.audiodsp.TransitionTier
import moe.rukamori.archivetune.audiodsp.incomingBassGainDb
import moe.rukamori.archivetune.audiodsp.incomingStageGain
import moe.rukamori.archivetune.audiodsp.outgoingBassGainDb
import moe.rukamori.archivetune.audiodsp.outgoingLowPassHz
import moe.rukamori.archivetune.audiodsp.outgoingStageGain
import timber.log.Timber

class ExoDeck(
    override val player: ExoPlayer,
    override val djFilter: DjFilterAudioProcessor,
    var partner: ExoDeck? = null,
    var isIncoming: Boolean = false,
    var baseVolume: Float = 1f,
    var maxGainFactor: Float = 1f,
) : AudioDeck {
    private var lastLoggedQuarter = -1

    override fun applyAutomation(progress: Float, plan: AutomixPlan) {
        val clamped = progress.coerceIn(0f, 1f)
        val curveShape = moe.rukamori.archivetune.audiodsp.CrossfadeCurveState.currentShape
        val djSweep = moe.rukamori.archivetune.audiodsp.CrossfadeCurveState.djFilterSweepEnabled ||
            curveShape == moe.rukamori.archivetune.audiodsp.CrossfadeCurveShape.SIMPMUSIC_DJ_FILTER
        val isStagedOrAutomix = plan.tier != TransitionTier.PLAIN_CROSSFADE ||
            plan.enableBassSwap ||
            curveShape == moe.rukamori.archivetune.audiodsp.CrossfadeCurveShape.BITCHORD_STAGED

        if (isIncoming) {
            val gain = if (isStagedOrAutomix && !djSweep) incomingStageGain(clamped) else RISE(clamped)
            player.volume = (baseVolume * gain).coerceIn(0f, maxGainFactor)
            when {
                djSweep -> {
                    // SimpMusic × Auris incoming High-Pass sweep (420 Hz -> 20 Hz) + midpoint bass handoff
                    djFilter.highPassHz = moe.rukamori.archivetune.audiodsp.aurisIncomingHighPassHz(clamped).toDouble()
                    djFilter.lowPassCutoffHz = DjFilterAudioProcessor.BYPASS_CUTOFF_HZ
                    djFilter.bassGainDb = incomingBassGainDb(clamped)
                }
                plan.enableBassSwap || curveShape == moe.rukamori.archivetune.audiodsp.CrossfadeCurveShape.BITCHORD_STAGED -> {
                    djFilter.highPassHz = DjFilterAudioProcessor.BYPASS_HIGH_PASS_HZ
                    djFilter.bassGainDb = incomingBassGainDb(clamped)
                }
                else -> djFilter.clearAutomation()
            }
        } else {
            if (isStagedOrAutomix && !djSweep) {
                val partnerGain = (partner?.baseVolume ?: 0f) * incomingStageGain(clamped)
                val sumCap = (1f - partnerGain).coerceIn(0f, 1f)
                player.volume = (baseVolume * outgoingStageGain(clamped))
                    .coerceIn(0f, maxGainFactor)
                    .coerceAtMost(sumCap)
            } else {
                player.volume = (baseVolume * FALL(clamped)).coerceIn(0f, maxGainFactor)
            }

            when {
                djSweep -> {
                    // SimpMusic × Auris outgoing Low-Pass sweep (20 kHz -> 900 Hz) + bass cut
                    djFilter.lowPassCutoffHz = moe.rukamori.archivetune.audiodsp.simpMusicOutgoingLowPassHz(clamped).toDouble()
                    djFilter.highPassHz = DjFilterAudioProcessor.BYPASS_HIGH_PASS_HZ
                    djFilter.bassGainDb = outgoingBassGainDb(clamped)
                }
                plan.enableBassSwap || curveShape == moe.rukamori.archivetune.audiodsp.CrossfadeCurveShape.BITCHORD_STAGED -> {
                    djFilter.lowPassCutoffHz = outgoingLowPassHz(clamped)
                    djFilter.bassGainDb = outgoingBassGainDb(clamped)
                }
                else -> djFilter.clearAutomation()
            }
        }

        val quarter = (clamped * 4f).toInt().coerceIn(0, 4)
        if ((plan.enableBassSwap || djSweep) && quarter != lastLoggedQuarter) {
            lastLoggedQuarter = quarter
            Timber.tag("DjFilter").d(
                "automation incoming=%b p=%.2f lp=%.0f hp=%.0f bass=%.1f",
                isIncoming,
                clamped,
                djFilter.lowPassCutoffHz,
                djFilter.highPassHz,
                djFilter.bassGainDb
            )
        }
    }
    override fun clearAutomation() {
        djFilter.clearAutomation()
        lastLoggedQuarter = -1
    }
}
