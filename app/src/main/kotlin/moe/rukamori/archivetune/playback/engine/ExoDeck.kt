/*
 * Noctyra Music (2026) | SimpMusic × Auris × YumaPlayer Dual-Deck Automation Driver
 * Drives both active & standby ExoPlayer decks across:
 *  - SimpMusic S-Curve DJ Filter (`20k->200Hz` LPF, `8k->20Hz` HPF) + Front-Loaded BPM/Pitch Ramp
 *  - Auris `DJ_FILTER` Front-Loaded Sweep (`300Hz` bed), `BASS_HANDOFF`, `ECHO_RIDE` (`af_aecho`),
 *    and `DJ_BLEND` Vocal Separation (`rideVocalSeparation`)
 *  - BitChord Underwater Staged Dive & Equal-Power Headroom-Trimmed Blend
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.playback.engine

import androidx.media3.common.PlaybackParameters
import androidx.media3.exoplayer.ExoPlayer
import moe.rukamori.archivetune.audiodsp.AudioDeck
import moe.rukamori.archivetune.audiodsp.AutomixPlan
import moe.rukamori.archivetune.audiodsp.CrossfadeCurveShape
import moe.rukamori.archivetune.audiodsp.CrossfadeCurveState
import moe.rukamori.archivetune.audiodsp.CrossfadeDeckTelemetry
import moe.rukamori.archivetune.audiodsp.DjFilterAudioProcessor
import moe.rukamori.archivetune.audiodsp.FALL
import moe.rukamori.archivetune.audiodsp.RISE
import moe.rukamori.archivetune.audiodsp.SIMP_HPF_END_HZ
import moe.rukamori.archivetune.audiodsp.SIMP_HPF_START_HZ
import moe.rukamori.archivetune.audiodsp.SIMP_LPF_END_HZ
import moe.rukamori.archivetune.audiodsp.SIMP_LPF_START_HZ
import moe.rukamori.archivetune.audiodsp.TransitionTier
import moe.rukamori.archivetune.audiodsp.aurisEchoRideParams
import moe.rukamori.archivetune.audiodsp.aurisFrontSweepIncomingHighPassHz
import moe.rukamori.archivetune.audiodsp.aurisFrontSweepOutgoingLowPassHz
import moe.rukamori.archivetune.audiodsp.aurisVocalSeparationIncomingHighPassHz
import moe.rukamori.archivetune.audiodsp.aurisVocalSeparationOutgoingLowPassHz
import moe.rukamori.archivetune.audiodsp.incomingBassGainDb
import moe.rukamori.archivetune.audiodsp.incomingStageGain
import moe.rukamori.archivetune.audiodsp.outgoingBassGainDb
import moe.rukamori.archivetune.audiodsp.outgoingLowPassHz
import moe.rukamori.archivetune.audiodsp.outgoingStageGain
import moe.rukamori.archivetune.audiodsp.simpMusicExponentialHz
import moe.rukamori.archivetune.audiodsp.simpMusicQuantizedSpeed
import moe.rukamori.archivetune.audiodsp.simpMusicSigmoid
import timber.log.Timber
import kotlin.math.abs

class ExoDeck(
    override val player: ExoPlayer,
    override val djFilter: DjFilterAudioProcessor,
    var partner: ExoDeck? = null,
    var isIncoming: Boolean = false,
    var baseVolume: Float = 1f,
    var maxGainFactor: Float = 1f,
) : AudioDeck {
    private var lastLoggedQuarter = -1
    private var savedBaseSpeed: Float? = null

    override fun applyAutomation(progress: Float, plan: AutomixPlan) {
        val clamped = progress.coerceIn(0f, 1f)
        val shape = CrossfadeCurveState.currentShape
        val djSweepToggle = CrossfadeCurveState.djFilterSweepEnabled
        val echoOutToggle = CrossfadeCurveState.echoOutEnabled || shape == CrossfadeCurveShape.AURIS_ECHO_RIDE
        val vocalSepToggle = CrossfadeCurveState.vocalSeparationEnabled || shape == CrossfadeCurveShape.AURIS_VOCAL_SEPARATION
        val bpmMatchToggle = CrossfadeCurveState.bpmMatchEnabled

        val isStaged = shape == CrossfadeCurveShape.BITCHORD_STAGED

        if (isIncoming) {
            val inGain = if (isStaged) incomingStageGain(clamped) else RISE(clamped)
            player.volume = (baseVolume * inGain).coerceIn(0f, maxGainFactor)
            djFilter.echoWetMix = 0f
            djFilter.echoDryGain = 1f

            when {
                shape == CrossfadeCurveShape.SIMPMUSIC_DJ_FILTER || (djSweepToggle && shape == CrossfadeCurveShape.EQUAL_POWER) -> {
                    val s = simpMusicSigmoid(clamped)
                    djFilter.highPassHz = simpMusicExponentialHz(SIMP_HPF_START_HZ, SIMP_HPF_END_HZ, s)
                    djFilter.lowPassCutoffHz = DjFilterAudioProcessor.BYPASS_CUTOFF_HZ
                    djFilter.bassGainDb = incomingBassGainDb(clamped)
                }
                shape == CrossfadeCurveShape.AURIS_FRONT_SWEEP -> {
                    djFilter.highPassHz = aurisFrontSweepIncomingHighPassHz(clamped)
                    djFilter.lowPassCutoffHz = DjFilterAudioProcessor.BYPASS_CUTOFF_HZ
                    djFilter.bassGainDb = incomingBassGainDb(clamped)
                }
                shape == CrossfadeCurveShape.AURIS_BASS_HANDOFF || plan.enableBassSwap || isStaged -> {
                    djFilter.highPassHz = DjFilterAudioProcessor.BYPASS_HIGH_PASS_HZ
                    djFilter.lowPassCutoffHz = DjFilterAudioProcessor.BYPASS_CUTOFF_HZ
                    djFilter.bassGainDb = incomingBassGainDb(clamped)
                }
                vocalSepToggle -> {
                    djFilter.highPassHz = aurisVocalSeparationIncomingHighPassHz(clamped)
                    djFilter.lowPassCutoffHz = DjFilterAudioProcessor.BYPASS_CUTOFF_HZ
                    djFilter.bassGainDb = incomingBassGainDb(clamped) * 0.6
                }
                else -> djFilter.clearAutomation()
            }
        } else {
            val outGain = if (isStaged) {
                val partnerGain = (partner?.baseVolume ?: 0f) * incomingStageGain(clamped)
                val sumCap = (1f - partnerGain).coerceIn(0f, 1f)
                outgoingStageGain(clamped).coerceAtMost(sumCap)
            } else {
                FALL(clamped)
            }
            player.volume = (baseVolume * outGain).coerceIn(0f, maxGainFactor)

            // SimpMusic Front-Loaded AutoMix Outgoing BPM/Pitch Ramp (`BPM_RAMP_PORTION = 0.35f`, `0.005f` step)
            var currentSpeedRatio = 1f
            if (bpmMatchToggle && (plan.tier != TransitionTier.PLAIN_CROSSFADE || shape == CrossfadeCurveShape.SIMPMUSIC_DJ_FILTER)) {
                val baseSpd = savedBaseSpeed ?: player.playbackParameters.speed.also { savedBaseSpeed = it }
                val targetSpeed = simpMusicQuantizedSpeed(
                    progress = clamped,
                    outgoingBpm = CrossfadeCurveState.currentOutgoingBpm,
                    incomingBpm = CrossfadeCurveState.currentIncomingBpm,
                    baseSpeed = baseSpd,
                )
                currentSpeedRatio = if (baseSpd > 0f) targetSpeed / baseSpd else 1f
                if (abs(player.playbackParameters.speed - targetSpeed) >= 0.004f) {
                    player.playbackParameters = PlaybackParameters(targetSpeed, targetSpeed)
                }
            }

            when {
                echoOutToggle -> {
                    val env = aurisEchoRideParams(clamped, CrossfadeCurveState.currentOutgoingBpm)
                    djFilter.echoWetMix = env.wetMix
                    djFilter.echoDryGain = env.dryGain
                    djFilter.echoDelayMs = env.delayMs
                    djFilter.lowPassCutoffHz = aurisFrontSweepOutgoingLowPassHz(clamped * 0.7f)
                    djFilter.highPassHz = DjFilterAudioProcessor.BYPASS_HIGH_PASS_HZ
                    djFilter.bassGainDb = outgoingBassGainDb(clamped)
                }
                shape == CrossfadeCurveShape.SIMPMUSIC_DJ_FILTER || (djSweepToggle && shape == CrossfadeCurveShape.EQUAL_POWER) -> {
                    val s = simpMusicSigmoid(clamped)
                    djFilter.lowPassCutoffHz = simpMusicExponentialHz(SIMP_LPF_START_HZ, SIMP_LPF_END_HZ, s)
                    djFilter.highPassHz = DjFilterAudioProcessor.BYPASS_HIGH_PASS_HZ
                    djFilter.bassGainDb = outgoingBassGainDb(clamped)
                    djFilter.echoWetMix = 0f
                    djFilter.echoDryGain = 1f
                }
                shape == CrossfadeCurveShape.AURIS_FRONT_SWEEP -> {
                    djFilter.lowPassCutoffHz = aurisFrontSweepOutgoingLowPassHz(clamped)
                    djFilter.highPassHz = DjFilterAudioProcessor.BYPASS_HIGH_PASS_HZ
                    djFilter.bassGainDb = outgoingBassGainDb(clamped)
                    djFilter.echoWetMix = 0f
                    djFilter.echoDryGain = 1f
                }
                vocalSepToggle -> {
                    djFilter.lowPassCutoffHz = aurisVocalSeparationOutgoingLowPassHz(clamped)
                    djFilter.highPassHz = DjFilterAudioProcessor.BYPASS_HIGH_PASS_HZ
                    djFilter.bassGainDb = outgoingBassGainDb(clamped) * 0.6
                    djFilter.echoWetMix = 0f
                    djFilter.echoDryGain = 1f
                }
                shape == CrossfadeCurveShape.AURIS_BASS_HANDOFF || plan.enableBassSwap || isStaged -> {
                    djFilter.lowPassCutoffHz = if (isStaged) outgoingLowPassHz(clamped) else DjFilterAudioProcessor.BYPASS_CUTOFF_HZ
                    djFilter.highPassHz = DjFilterAudioProcessor.BYPASS_HIGH_PASS_HZ
                    djFilter.bassGainDb = outgoingBassGainDb(clamped)
                    djFilter.echoWetMix = 0f
                    djFilter.echoDryGain = 1f
                }
                else -> djFilter.clearAutomation()
            }

            CrossfadeCurveState.updateTelemetry(
                CrossfadeDeckTelemetry(
                    active = true,
                    progress = clamped,
                    shape = shape,
                    outgoingGain = outGain,
                    incomingGain = partner?.let { RISE(clamped) } ?: RISE(clamped),
                    outgoingLpfHz = djFilter.lowPassCutoffHz,
                    incomingHpfHz = partner?.djFilter?.highPassHz ?: DjFilterAudioProcessor.BYPASS_HIGH_PASS_HZ,
                    outgoingBassDb = djFilter.bassGainDb,
                    incomingBassDb = partner?.djFilter?.bassGainDb ?: 0.0,
                    echoWetMix = djFilter.echoWetMix,
                    outgoingSpeedRatio = currentSpeedRatio,
                ),
            )
        }

        val quarter = (clamped * 4f).toInt().coerceIn(0, 4)
        if (quarter != lastLoggedQuarter) {
            lastLoggedQuarter = quarter
            Timber.tag("DjFilter").d(
                "automation incoming=%b shape=%s p=%.2f lp=%.0f hp=%.0f bass=%.1f echo=%.2f",
                isIncoming,
                shape.name,
                clamped,
                djFilter.lowPassCutoffHz,
                djFilter.highPassHz,
                djFilter.bassGainDb,
                djFilter.echoWetMix,
            )
        }
    }

    override fun clearAutomation() {
        savedBaseSpeed?.let { base ->
            if (abs(player.playbackParameters.speed - base) > 0.001f) {
                player.playbackParameters = PlaybackParameters(base, 1f)
            }
        }
        savedBaseSpeed = null
        djFilter.clearAutomation()
        if (!isIncoming) {
            CrossfadeCurveState.resetTelemetry()
        }
        lastLoggedQuarter = -1
    }
}
