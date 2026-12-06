/*
 * Noctyra Music (2026) | Complete SimpMusic × Auris × BitChord Crossfade & Automix Math
 * Faithfully ported from:
 *  - maxrave-dev/SimpMusic (`CrossfadeExoPlayerAdapter.kt`: sigmoid S-curve, exponential 20k->200Hz LPF &
 *    8k->20Hz HPF, front-loaded `BPM_RAMP_PORTION = 0.35f` quantized `0.005f` BPM/pitch ramp)
 *  - OreoMuncher45/Auris (`CrossfadeController.kt`: `aurisHeadroomTrim`, `FILTER_SWEEP_SHAPE` front-loaded
 *    300Hz bed sweep, `rideBassSwap`, `rideVocalSeparation`, `rideEchoOut` at `FILTER_ECHO_AT = 0.45f`)
 *  - kushagrasinghx/BitChord (`outgoingStageGain` / `incomingStageGain`)
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.audiodsp

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

@Deprecated("Use CrossfadeConstants.DEFAULT_MS directly", ReplaceWith("CrossfadeConstants.DEFAULT_MS", "moe.rukamori.archivetune.audiodsp.CrossfadeConstants"))
const val FADE_DEFAULT_MS = CrossfadeConstants.DEFAULT_MS

@Deprecated("Use CrossfadeConstants.MIN_FADE_MS directly", ReplaceWith("CrossfadeConstants.MIN_FADE_MS", "moe.rukamori.archivetune.audiodsp.CrossfadeConstants"))
const val MIN_FADE_MS = CrossfadeConstants.MIN_FADE_MS

@Deprecated("Use CrossfadeConstants.END_GUARD_MS directly", ReplaceWith("CrossfadeConstants.END_GUARD_MS", "moe.rukamori.archivetune.audiodsp.CrossfadeConstants"))
const val GUARD_WINDOW_MS = CrossfadeConstants.END_GUARD_MS

@Deprecated("Use CrossfadeConstants.CLAMP_MIN_S directly", ReplaceWith("CrossfadeConstants.CLAMP_MIN_S", "moe.rukamori.archivetune.audiodsp.CrossfadeConstants"))
const val FADE_CLAMP_MIN_S = CrossfadeConstants.CLAMP_MIN_S

@Deprecated("Use CrossfadeConstants.CLAMP_MAX_S directly", ReplaceWith("CrossfadeConstants.CLAMP_MAX_S", "moe.rukamori.archivetune.audiodsp.CrossfadeConstants"))
const val FADE_CLAMP_MAX_S = CrossfadeConstants.CLAMP_MAX_S

const val DIVE_START_P = 0.05f
const val DIVE_SUBMERGED_P = 0.35f
const val DIVE_HOLD_UNTIL_P = 0.45f

const val FILTER_OPEN_HZ = 20000.0
const val FILTER_UNDERWATER_HZ = 2200.0
const val FILTER_FLOOR_HZ = 1000.0
const val INCOMING_START_P = 0.30f

// SimpMusic `CrossfadeExoPlayerAdapter.kt` constants
const val SIMP_LPF_START_HZ = 20_000f
const val SIMP_LPF_END_HZ = 200f
const val SIMP_HPF_START_HZ = 8_000f
const val SIMP_HPF_END_HZ = 20f
const val SIMP_BPM_RAMP_PORTION = 0.35f
const val SIMP_SPEED_PITCH_STEP = 0.005f

// Auris `CrossfadeController.kt` constants
const val AURIS_FILTER_SWEEP_SHAPE = 0.55f
const val AURIS_FILTER_SWEEP_FLOOR_HZ = 300.0
const val AURIS_FILTER_ENTRY_HP_HZ = 380.0
const val AURIS_FILTER_ECHO_AT = 0.45f

enum class CrossfadeCurveShape {
    EQUAL_POWER,
    SIMPMUSIC_DJ_FILTER,
    AURIS_FRONT_SWEEP,
    AURIS_BASS_HANDOFF,
    AURIS_ECHO_RIDE,
    AURIS_VOCAL_SEPARATION,
    BITCHORD_STAGED,
    S_CURVE,
    EXPONENTIAL,
    LINEAR,
}

data class CrossfadeDeckTelemetry(
    val active: Boolean = false,
    val progress: Float = 0f,
    val shape: CrossfadeCurveShape = CrossfadeCurveShape.EQUAL_POWER,
    val outgoingGain: Float = 1f,
    val incomingGain: Float = 0f,
    val outgoingLpfHz: Double = 20_000.0,
    val incomingHpfHz: Double = 20.0,
    val outgoingBassDb: Double = 0.0,
    val incomingBassDb: Double = 0.0,
    val echoWetMix: Float = 0f,
    val outgoingSpeedRatio: Float = 1f,
)

object CrossfadeCurveState {
    @Volatile
    var currentShape: CrossfadeCurveShape = CrossfadeCurveShape.EQUAL_POWER

    @Volatile
    var djFilterSweepEnabled: Boolean = false

    @Volatile
    var bpmMatchEnabled: Boolean = true

    @Volatile
    var echoOutEnabled: Boolean = false

    @Volatile
    var vocalSeparationEnabled: Boolean = false

    @Volatile
    var skipSameAlbumEnabled: Boolean = true

    @Volatile
    var automixEngineV2Enabled: Boolean = true

    @Volatile
    var currentOutgoingBpm: Float = 0f

    @Volatile
    var currentIncomingBpm: Float = 0f

    private val _telemetry = MutableStateFlow(CrossfadeDeckTelemetry())
    val telemetry: StateFlow<CrossfadeDeckTelemetry> = _telemetry.asStateFlow()

    fun updateTelemetry(snapshot: CrossfadeDeckTelemetry) {
        _telemetry.value = snapshot
    }

    fun resetTelemetry() {
        _telemetry.value = CrossfadeDeckTelemetry(shape = currentShape)
    }
}

/**
 * SimpMusic `CrossfadeExoPlayerAdapter.sigmoid(t)` normalized `[0, 1] -> [0, 1]` with `steepness = 8f`.
 */
fun simpMusicSigmoid(progress: Float, steepness: Float = 8f): Float {
    val p = progress.coerceIn(0f, 1f)
    val raw = { x: Float -> 1f / (1f + exp(-steepness * (x - 0.5f))) }
    val s0 = raw(0f)
    val s1 = raw(1f)
    return ((raw(p) - s0) / (s1 - s0)).coerceIn(0f, 1f)
}

/**
 * SimpMusic `exponentialInterpolate(startHz, endHz, t)`.
 */
fun simpMusicExponentialHz(startHz: Float, endHz: Float, t: Float): Double {
    val clamped = t.coerceIn(0f, 1f)
    return (startHz * exp(ln(endHz / startHz) * clamped)).toDouble().coerceIn(20.0, 20_000.0)
}

/**
 * SimpMusic `CrossfadeExoPlayerAdapter` front-loaded outgoing BPM/pitch ramp (`BPM_RAMP_PORTION = 0.35f`),
 * quantized to `SPEED_PITCH_STEP = 0.005f` to prevent AudioTrack resampling jitter.
 */
fun simpMusicQuantizedSpeed(
    progress: Float,
    outgoingBpm: Float,
    incomingBpm: Float,
    baseSpeed: Float = 1f,
): Float {
    if (outgoingBpm <= 30f || incomingBpm <= 30f) return baseSpeed
    var ratio = incomingBpm / outgoingBpm
    // Octave-fold half/double-time tracks (`70 BPM <-> 140 BPM`)
    if (ratio > 1.6f) ratio *= 0.5f
    if (ratio < 0.625f) ratio *= 2.0f
    val clampedTargetRatio = ratio.coerceIn(0.88f, 1.12f)
    if (kotlin.math.abs(clampedTargetRatio - 1f) < 0.008f) return baseSpeed

    val rampT = (progress.coerceIn(0f, 1f) / SIMP_BPM_RAMP_PORTION).coerceIn(0f, 1f)
    val smoothT = rampT * rampT * (3f - 2f * rampT)
    val rawSpeed = baseSpeed * (1f + (clampedTargetRatio - 1f) * smoothT)
    val steps = (rawSpeed / SIMP_SPEED_PITCH_STEP).roundToInt()
    return (steps * SIMP_SPEED_PITCH_STEP).coerceIn(0.5f, 2.0f)
}

/**
 * Auris `DJ_FILTER` front-loaded sweep (`FILTER_SWEEP_SHAPE = 0.55f`, `20kHz -> 300Hz` bed).
 */
fun aurisFrontSweepOutgoingLowPassHz(progress: Float): Double {
    val p = progress.coerceIn(0f, 1f)
    val shaped = p.pow(AURIS_FILTER_SWEEP_SHAPE)
    return simpMusicExponentialHz(20_000f, AURIS_FILTER_SWEEP_FLOOR_HZ.toFloat(), shaped)
}

fun aurisFrontSweepIncomingHighPassHz(progress: Float): Double {
    val p = progress.coerceIn(0f, 1f)
    val entryT = (p / 0.65f).coerceIn(0f, 1f)
    return simpMusicExponentialHz(AURIS_FILTER_ENTRY_HP_HZ.toFloat(), 20f, entryT)
}

/**
 * Auris `rideVocalSeparation` (`CrossfadeController.kt`):
 * Carves overlapping midrange/presence across the center of the blend (`sin(p * π)` bell).
 */
fun aurisVocalSeparationOutgoingLowPassHz(progress: Float): Double {
    val bell = sin(progress.coerceIn(0f, 1f) * PI.toFloat())
    return simpMusicExponentialHz(20_000f, 1_350f, bell * 0.85f)
}

fun aurisVocalSeparationIncomingHighPassHz(progress: Float): Double {
    val bell = sin((1f - progress.coerceIn(0f, 1f)) * 0.5f * PI.toFloat())
    return simpMusicExponentialHz(20f, 340f, bell * 0.80f)
}

data class EchoRideEnvelope(
    val wetMix: Float,
    val dryGain: Float,
    val delayMs: Float,
)

/**
 * Auris `rideEchoOut` + SimpMusic `af_aecho` tempo-synced beat delay:
 * Builds rhythmic echo up to `AURIS_FILTER_ECHO_AT` (`0.45`), then cuts dry signal on the beat
 * so only decaying echo repeats float over the incoming track!
 */
fun aurisEchoRideParams(progress: Float, bpm: Float): EchoRideEnvelope {
    val p = progress.coerceIn(0f, 1f)
    val validBpm = if (bpm in 55f..195f) bpm else 120f
    // Dotted-8th / half-beat musical DJ delay (`(60_000 / bpm) * 0.75f`)
    val beatDelayMs = ((60_000f / validBpm) * 0.75f).coerceIn(190f, 540f)
    return if (p < AURIS_FILTER_ECHO_AT) {
        val build = (p / AURIS_FILTER_ECHO_AT).coerceIn(0f, 1f)
        EchoRideEnvelope(
            wetMix = (build * 0.68f).coerceIn(0f, 0.75f),
            dryGain = (1f - build * 0.18f).coerceIn(0f, 1f),
            delayMs = beatDelayMs,
        )
    } else {
        val tail = ((p - AURIS_FILTER_ECHO_AT) / (1f - AURIS_FILTER_ECHO_AT)).coerceIn(0f, 1f)
        EchoRideEnvelope(
            wetMix = (0.68f * (1f - tail * 0.85f)).coerceIn(0f, 0.75f),
            dryGain = (0.82f * (1f - (tail * 4.5f).coerceAtMost(1f))).coerceIn(0f, 1f),
            delayMs = beatDelayMs,
        )
    }
}

fun crossfadeRise(progress: Float, shape: CrossfadeCurveShape = CrossfadeCurveState.currentShape): Float {
    val p = progress.coerceIn(0f, 1f)
    return when (shape) {
        CrossfadeCurveShape.EQUAL_POWER,
        CrossfadeCurveShape.AURIS_FRONT_SWEEP,
        CrossfadeCurveShape.AURIS_BASS_HANDOFF,
        CrossfadeCurveShape.AURIS_VOCAL_SEPARATION,
        -> {
            val inRaw = sin(p * PI.toFloat() / 2f)
            val outRaw = cos(p * PI.toFloat() / 2f)
            inRaw * aurisHeadroomTrim(inRaw, outRaw)
        }
        CrossfadeCurveShape.SIMPMUSIC_DJ_FILTER -> {
            val s = simpMusicSigmoid(p)
            val inRaw = sin(s * PI.toFloat() / 2f)
            val outRaw = cos(s * PI.toFloat() / 2f)
            inRaw * aurisHeadroomTrim(inRaw, outRaw)
        }
        CrossfadeCurveShape.AURIS_ECHO_RIDE -> {
            // Incoming enters briskly right as echo-out takes over at p=0.45
            val shifted = ((p - 0.12f) / 0.72f).coerceIn(0f, 1f)
            sin(shifted * PI.toFloat() / 2f)
        }
        CrossfadeCurveShape.BITCHORD_STAGED -> incomingStageGain(p)
        CrossfadeCurveShape.S_CURVE -> p * p * (3f - 2f * p)
        CrossfadeCurveShape.EXPONENTIAL -> p.toDouble().pow(2.2).toFloat()
        CrossfadeCurveShape.LINEAR -> p
    }.coerceIn(0f, 1f)
}

fun crossfadeFall(progress: Float, shape: CrossfadeCurveShape = CrossfadeCurveState.currentShape): Float {
    val p = progress.coerceIn(0f, 1f)
    return when (shape) {
        CrossfadeCurveShape.EQUAL_POWER,
        CrossfadeCurveShape.AURIS_FRONT_SWEEP,
        CrossfadeCurveShape.AURIS_BASS_HANDOFF,
        CrossfadeCurveShape.AURIS_VOCAL_SEPARATION,
        -> {
            val inRaw = sin(p * PI.toFloat() / 2f)
            val outRaw = cos(p * PI.toFloat() / 2f)
            outRaw * aurisHeadroomTrim(inRaw, outRaw)
        }
        CrossfadeCurveShape.SIMPMUSIC_DJ_FILTER -> {
            val s = simpMusicSigmoid(p)
            val inRaw = sin(s * PI.toFloat() / 2f)
            val outRaw = cos(s * PI.toFloat() / 2f)
            outRaw * aurisHeadroomTrim(inRaw, outRaw)
        }
        CrossfadeCurveShape.AURIS_ECHO_RIDE -> {
            // Keep player volume open longer so echo ring buffer tail remains audible after dry cut
            val tailFade = ((p - 0.55f) / 0.45f).coerceIn(0f, 1f)
            cos(tailFade * PI.toFloat() / 2f)
        }
        CrossfadeCurveShape.BITCHORD_STAGED -> outgoingStageGain(p)
        CrossfadeCurveShape.S_CURVE -> {
            val inv = 1f - p
            inv * inv * (3f - 2f * inv)
        }
        CrossfadeCurveShape.EXPONENTIAL -> (1f - p).toDouble().pow(2.2).toFloat()
        CrossfadeCurveShape.LINEAR -> 1f - p
    }.coerceIn(0f, 1f)
}

val RISE: (Float) -> Float = { p -> crossfadeRise(p, CrossfadeCurveState.currentShape) }
val FALL: (Float) -> Float = { p -> crossfadeFall(p, CrossfadeCurveState.currentShape) }

const val BASS_SWAP_WINDOW_START = 0.45f
const val BASS_SWAP_WINDOW_END = 0.55f
private const val BASS_SWAP_DOMINANCE = 0.55

const val MID_DUCK_MAX_DB = 6.0
const val SOLO_OUTGOING_PROGRESS = 0.55f

fun outgoingLowPassHz(progress: Float): Double {
    val p = progress.coerceIn(0f, 1f)
    return when {
        p <= DIVE_START_P -> FILTER_OPEN_HZ
        p <= DIVE_SUBMERGED_P -> {
            val t = (p - DIVE_START_P) / (DIVE_SUBMERGED_P - DIVE_START_P)
            FILTER_OPEN_HZ + (FILTER_UNDERWATER_HZ - FILTER_OPEN_HZ) * smoothStep(t)
        }
        p <= DIVE_HOLD_UNTIL_P -> FILTER_UNDERWATER_HZ
        else -> {
            val t = (p - DIVE_HOLD_UNTIL_P) / (1f - DIVE_HOLD_UNTIL_P)
            FILTER_UNDERWATER_HZ + (FILTER_FLOOR_HZ - FILTER_UNDERWATER_HZ) * smoothStep(t)
        }
    }
}

private val bassFloorLinear = 10.0.pow(DjFilterAudioProcessor.FULL_CUT_DB / 20.0)

private fun bassSwapIncomingLinear(progress: Float): Double {
    val phase = ((progress.coerceIn(0f, 1f) - BASS_SWAP_WINDOW_START) /
        (BASS_SWAP_WINDOW_END - BASS_SWAP_WINDOW_START)).coerceIn(0f, 1f)
    return if (phase <= 0.5f) {
        phase / 0.5f * BASS_SWAP_DOMINANCE
    } else {
        BASS_SWAP_DOMINANCE + (phase - 0.5f) / 0.5f * (1.0 - BASS_SWAP_DOMINANCE)
    }.toDouble()
}

private fun linearToBassDb(linear: Double): Double =
    (20.0 * log10(linear.coerceAtLeast(bassFloorLinear))).coerceAtLeast(DjFilterAudioProcessor.FULL_CUT_DB)

fun incomingBassGainDb(progress: Float): Double = linearToBassDb(bassSwapIncomingLinear(progress))

fun outgoingBassGainDb(progress: Float): Double = linearToBassDb(1.0 - bassSwapIncomingLinear(progress))

fun outgoingMidDuckDb(progress: Float): Double {
    val clamped = progress.coerceIn(0f, 1f)
    val s = sin((clamped * PI / 2.0).toDouble())
    return -MID_DUCK_MAX_DB * s * s
}

fun outgoingMidDuckGain(progress: Float): Double = 10.0.pow(outgoingMidDuckDb(progress) / 20.0)

fun outgoingStageGain(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    if (p <= DIVE_HOLD_UNTIL_P) return 1.0f
    val t = (p - DIVE_HOLD_UNTIL_P) / (1f - DIVE_HOLD_UNTIL_P)
    return 1.0f - smoothStep(t)
}

fun incomingStageGain(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    if (p < INCOMING_START_P) return 0f
    val t = (p - INCOMING_START_P) / (1f - INCOMING_START_P)
    return smoothStep(t)
}

private fun smoothStep(t: Float): Float {
    val clamped = t.coerceIn(0f, 1f)
    return clamped * clamped * (3f - 2f * clamped)
}

fun boundedFoldMs(latenessMs: Long, durationMs: Long): Long {
    if (latenessMs <= 0L || durationMs <= 0L) return 0L
    val maxFold = (durationMs / 2).coerceAtMost(durationMs - CrossfadeConstants.MIN_FADE_MS)
    return latenessMs.coerceIn(0L, maxFold.coerceAtLeast(0L))
}

fun fadeProgress(elapsedMs: Long, foldMs: Long, durationMs: Long): Float {
    val span = durationMs - foldMs
    if (span <= 0L) return 1f
    return ((elapsedMs - foldMs).toFloat() / span.toFloat()).coerceIn(0f, 1f)
}

fun advanceCueForElapsed(cueInMs: Long, elapsedMs: Long, maxPositionMs: Long?): Long {
    if (cueInMs <= 0L || elapsedMs <= 0L) return cueInMs
    val advanced = cueInMs + elapsedMs
    val ceiling = maxPositionMs ?: return advanced
    return advanced.coerceAtMost(ceiling.coerceAtLeast(0L))
}

fun effectiveCrossfadeDuration(durationMs: Long, configuredMs: Long): Long? {
    if (durationMs == androidx.media3.common.C.TIME_UNSET || durationMs <= 0L) return null
    val maxDuration = durationMs - CrossfadeConstants.END_GUARD_MS
    if (maxDuration < CrossfadeConstants.MIN_FADE_MS) return null
    return configuredMs
        .coerceAtLeast(CrossfadeConstants.MIN_FADE_MS)
        .coerceAtMost(maxDuration)
}

fun requiredStartBufferMs(configuredMs: Long): Long =
    minOf(configuredMs, CrossfadeConstants.DEFAULT_MS)

fun isGaplessAlbumTransition(
    currentAlbum: String?,
    targetAlbum: String?,
): Boolean {
    if (!CrossfadeCurveState.skipSameAlbumEnabled) return false
    return currentAlbum != null && currentAlbum == targetAlbum
}
