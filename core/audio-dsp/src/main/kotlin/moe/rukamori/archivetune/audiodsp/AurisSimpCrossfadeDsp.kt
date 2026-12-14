/*
 * Noctyra Music — Combined Crossfade & Automix DSP
 * Ported & unified from:
 *   - OreoMuncher45/Auris (fork of kushagrasinghx/BitChord) — TransitionFilter (24 dB/oct SVF),
 *     CrossfadeController (1/sqrt(in+out) anti-clipping trim & midpoint handoff), AutomixEngineV2
 *   - maxrave-dev/SimpMusic — CrossfadeFilterAudioProcessor & DJ LP/HP logarithmic filter sweep
 * Licensed under GPL-3.0
 */

package moe.rukamori.archivetune.audiodsp

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sqrt
import kotlin.math.tan
import org.json.JSONArray
import org.json.JSONObject

/**
 * 2-stage cascaded 2nd-order Butterworth State-Variable Filter (24 dB/octave)
 * ported directly from Auris / BitChord `TransitionFilter.kt`.
 *
 * Logarithmic per-sample cutoff glide eliminates zipper noise across fast DJ sweeps,
 * and parked state (`OPEN_HZ = 20_000f` for LP, `OFF_HZ = 20f` for HP) bypasses all math
 * for zero CPU cost outside active transitions.
 */
class AurisTransitionFilter(val mode: Mode) {
    enum class Mode { LOW_PASS, HIGH_PASS }

    companion object {
        const val OPEN_HZ = 20_000f
        const val OFF_HZ = 20f
        private const val MIN_CUTOFF_HZ = 20f
        private const val MAX_CUTOFF_RATIO = 0.45f
        private const val BUTTERWORTH_Q = 0.70710677f
        private const val SMOOTH_TIME_S = 0.015f
    }

    @Volatile
    var targetCutoffHz: Float = if (mode == Mode.LOW_PASS) OPEN_HZ else OFF_HZ
        set(value) {
            field = value.coerceIn(MIN_CUTOFF_HZ, OPEN_HZ)
        }

    private var currentLogCutoff = ln(targetCutoffHz)
    private var sampleRate = 48_000
    private var channelCount = 2

    // 2 cascaded stages x max 8 channels x 2 integrators (ic1eq, ic2eq)
    private var s1Ic1 = FloatArray(2)
    private var s1Ic2 = FloatArray(2)
    private var s2Ic1 = FloatArray(2)
    private var s2Ic2 = FloatArray(2)

    val isParked: Boolean
        get() = when (mode) {
            Mode.LOW_PASS -> targetCutoffHz >= OPEN_HZ - 25f && exp(currentLogCutoff) >= OPEN_HZ - 40f
            Mode.HIGH_PASS -> targetCutoffHz <= OFF_HZ + 2f && exp(currentLogCutoff) <= OFF_HZ + 4f
        }

    fun configure(sampleRateHz: Int, channels: Int) {
        sampleRate = sampleRateHz.coerceAtLeast(8_000)
        channelCount = channels.coerceIn(1, 8)
        s1Ic1 = FloatArray(channelCount)
        s1Ic2 = FloatArray(channelCount)
        s2Ic1 = FloatArray(channelCount)
        s2Ic2 = FloatArray(channelCount)
        currentLogCutoff = ln(targetCutoffHz.coerceIn(MIN_CUTOFF_HZ, sampleRate * MAX_CUTOFF_RATIO))
    }

    fun reset() {
        s1Ic1.fill(0f)
        s1Ic2.fill(0f)
        s2Ic1.fill(0f)
        s2Ic2.fill(0f)
        targetCutoffHz = if (mode == Mode.LOW_PASS) OPEN_HZ else OFF_HZ
        currentLogCutoff = ln(targetCutoffHz)
    }

    fun processInterleavedFloat(samples: FloatArray, frameCount: Int) {
        if (isParked || frameCount <= 0) return
        val maxHz = sampleRate * MAX_CUTOFF_RATIO
        val targetLog = ln(targetCutoffHz.coerceIn(MIN_CUTOFF_HZ, maxHz))
        val alpha = 1f - exp(-1f / (SMOOTH_TIME_S * sampleRate))
        val k = 1f / BUTTERWORTH_Q

        var idx = 0
        for (frame in 0 until frameCount) {
            currentLogCutoff += alpha * (targetLog - currentLogCutoff)
            val cutoff = exp(currentLogCutoff).coerceIn(MIN_CUTOFF_HZ, maxHz)
            val g = tan((PI * cutoff / sampleRate)).toFloat()
            val a1 = 1f / (1f + g * (g + k))
            val a2 = g * a1
            val a3 = g * a2

            for (ch in 0 until channelCount) {
                val v0 = samples[idx]
                // Stage 1 SVF
                val v3a = v0 - s1Ic2[ch]
                val v1a = a1 * s1Ic1[ch] + a2 * v3a
                val v2a = s1Ic2[ch] + a2 * s1Ic1[ch] + a3 * v3a
                s1Ic1[ch] = 2f * v1a - s1Ic1[ch]
                s1Ic2[ch] = 2f * v2a - s1Ic2[ch]
                val stage1Out = if (mode == Mode.LOW_PASS) {
                    v2a
                } else {
                    v0 - k * v1a - v2a
                }

                // Stage 2 SVF (cascaded for 24 dB/octave Butterworth slope)
                val v3b = stage1Out - s2Ic2[ch]
                val v1b = a1 * s2Ic1[ch] + a2 * v3b
                val v2b = s2Ic2[ch] + a2 * s2Ic1[ch] + a3 * v3b
                s2Ic1[ch] = 2f * v1b - s2Ic1[ch]
                s2Ic2[ch] = 2f * v2b - s2Ic2[ch]
                val stage2Out = if (mode == Mode.LOW_PASS) {
                    v2b
                } else {
                    stage1Out - k * v1b - v2b
                }

                samples[idx] = stage2Out.coerceIn(-1f, 1f)
                idx++
            }
        }
    }
}

/**
 * Pure-Kotlin Media3 AudioProcessor combining SimpMusic's `CrossfadeFilterAudioProcessor`
 * zero-copy parked fast-path with Auris's 24 dB/octave cascaded SVF filter.
 */
@UnstableApi
class SimpAurisFilterAudioProcessor(mode: AurisTransitionFilter.Mode) : BaseAudioProcessor() {
    val filter = AurisTransitionFilter(mode)
    private var scratch = FloatArray(0)

    var cutoffHz: Float
        get() = filter.targetCutoffHz
        set(value) {
            filter.targetCutoffHz = value
        }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        return if (
            inputAudioFormat.encoding == C.ENCODING_PCM_16BIT ||
            inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT
        ) {
            filter.configure(inputAudioFormat.sampleRate, inputAudioFormat.channelCount)
            inputAudioFormat
        } else {
            AudioProcessor.AudioFormat.NOT_SET
        }
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        // SimpMusic zero-CPU pass-through when parked outside crossfade overlap
        if (filter.isParked) {
            val out = replaceOutputBuffer(remaining)
            out.put(inputBuffer)
            out.flip()
            return
        }

        val ch = inputAudioFormat.channelCount.coerceAtLeast(1)
        if (inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT) {
            val sampleCount = remaining / 4
            val frames = sampleCount / ch
            if (scratch.size < sampleCount) scratch = FloatArray(sampleCount)
            val fb = inputBuffer.order(ByteOrder.nativeOrder()).asFloatBuffer()
            fb.get(scratch, 0, sampleCount)
            inputBuffer.position(inputBuffer.limit())

            filter.processInterleavedFloat(scratch, frames)

            val out = replaceOutputBuffer(sampleCount * 4).order(ByteOrder.nativeOrder())
            out.asFloatBuffer().put(scratch, 0, sampleCount)
            out.limit(sampleCount * 4)
        } else {
            val sampleCount = remaining / 2
            val frames = sampleCount / ch
            if (scratch.size < sampleCount) scratch = FloatArray(sampleCount)
            val sb = inputBuffer.order(ByteOrder.nativeOrder()).asShortBuffer()
            for (i in 0 until sampleCount) {
                scratch[i] = sb.get(i) / 32768f
            }
            inputBuffer.position(inputBuffer.limit())

            filter.processInterleavedFloat(scratch, frames)

            val out = replaceOutputBuffer(sampleCount * 2).order(ByteOrder.nativeOrder())
            val outSb = out.asShortBuffer()
            for (i in 0 until sampleCount) {
                val pcm = (scratch[i] * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                outSb.put(i, pcm)
            }
            out.limit(sampleCount * 2)
        }
    }

    override fun onFlush() {
        // Preserve targetCutoffHz across seeks during prime, clear integrator delay lines only
    }

    override fun onReset() {
        filter.reset()
        scratch = FloatArray(0)
    }
}

/**
 * Auris `CrossfadeController.kt` anti-clipping constant-headroom trim:
 * When two loud mastered decks overlap (`inGain + outGain > 1`), `1 / sqrt(inGain + outGain)`
 * prevents inter-sample clipping at the `p = 0.50` midpoint while keeping perceived loudness flat.
 */
fun aurisHeadroomTrim(inGain: Float, outGain: Float): Float {
    val sum = (inGain + outGain).coerceAtLeast(1f)
    return 1f / sqrt(sum)
}

/**
 * SimpMusic + Auris outgoing DJ Low-Pass sweep (`20 kHz -> 900 Hz` logarithmically across overlap).
 */
fun simpMusicOutgoingLowPassHz(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0.02f) return AurisTransitionFilter.OPEN_HZ
    // Logarithmic sweep from 20,000 Hz down to ~900 Hz (`20000 * 0.045^p`)
    return (20_000f * 0.045f.pow(p)).coerceIn(850f, AurisTransitionFilter.OPEN_HZ)
}

/**
 * Auris + SimpMusic incoming DJ High-Pass bass-handoff sweep (`420 Hz -> 20 Hz` across first 58% of overlap).
 * Keeps incoming sub-bass out of the outgoing kick until the midpoint bass swap!
 */
fun aurisIncomingHighPassHz(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    if (p >= 0.58f) return AurisTransitionFilter.OFF_HZ
    val norm = (p / 0.58f).coerceIn(0f, 1f)
    // Logarithmic sweep from 420 Hz down to 20 Hz (`420 * (20/420)^norm`)
    return (420f * (20f / 420f).pow(norm)).coerceIn(AurisTransitionFilter.OFF_HZ, 420f)
}

/**
 * Auris `AutomixEngineV2.kt` vocal-gate & low-band onset entrance rescoring.
 * Inspects `TrackAnalysisResult.rawJson` when optional vocal/low-band metadata is present,
 * delaying fade trigger up to `MAX_VOCAL_DELAY_MS` to avoid cutting active lead vocals,
 * and snapping incoming cue to clean low-band drum entrances.
 */
object AurisAutomixV2 {
    const val HANDOFF_AT_FRACTION = 0.50f
    private const val MAX_VOCAL_DELAY_MS = 6_000L

    fun refineTriggerWithVocalGate(
        plannedTriggerMs: Long,
        contentEndMs: Long,
        minFadeMs: Long,
        outgoingAnalysis: TrackAnalysisResult?,
    ): Long {
        val raw = outgoingAnalysis?.rawJson?.takeIf { it.isNotBlank() } ?: return plannedTriggerMs
        val vocalEndSec = runCatching {
            val json = JSONObject(raw)
            when {
                json.has("vocalEndTime") -> json.optDouble("vocalEndTime", 0.0)
                json.has("lastVocalSec") -> json.optDouble("lastVocalSec", 0.0)
                else -> 0.0
            }
        }.getOrDefault(0.0)
        if (!vocalEndSec.isFinite() || vocalEndSec <= 0.0) return plannedTriggerMs

        val vocalEndMs = (vocalEndSec * 1000.0).roundToLong()
        if (vocalEndMs <= plannedTriggerMs) return plannedTriggerMs

        val maxAllowedStart = (contentEndMs - minFadeMs).coerceAtLeast(plannedTriggerMs)
        val delayed = vocalEndMs.coerceAtMost(plannedTriggerMs + MAX_VOCAL_DELAY_MS)
        return delayed.coerceIn(plannedTriggerMs, maxAllowedStart)
    }

    fun rescoreIncomingCueMs(
        baseIncomingCueMs: Long,
        incomingAnalysis: TrackAnalysisResult?,
    ): Long {
        val raw = incomingAnalysis?.rawJson?.takeIf { it.isNotBlank() } ?: return baseIncomingCueMs
        return runCatching {
            val json = JSONObject(raw)
            val downbeats: JSONArray = json.optJSONArray("downbeats") ?: return@runCatching baseIncomingCueMs
            val lowBandDb: JSONArray? = json.optJSONArray("lowBandOnsetDb")
            var bestMs = baseIncomingCueMs
            var bestScore = Double.NEGATIVE_INFINITY
            for (i in 0 until minOf(downbeats.length(), 16)) {
                val sec = downbeats.optDouble(i, -1.0)
                if (sec < 0.0 || sec > 25.0) continue
                val ms = (sec * 1000.0).roundToLong()
                val proximity = 1.0 - (kotlin.math.abs(ms - baseIncomingCueMs).coerceAtMost(8_000L) / 8_000.0) * 0.35
                val punchBonus = if (lowBandDb != null && i < lowBandDb.length() && lowBandDb.optDouble(i, 0.0) >= 3.0) {
                    0.25
                } else {
                    0.0
                }
                val score = proximity + punchBonus
                if (score > bestScore) {
                    bestScore = score
                    bestMs = ms
                }
            }
            bestMs
        }.getOrDefault(baseIncomingCueMs)
    }
}
