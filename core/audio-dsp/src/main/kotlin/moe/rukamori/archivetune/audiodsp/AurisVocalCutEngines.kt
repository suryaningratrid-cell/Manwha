/*
 * Ported 1:1 from OreoMuncher45/Auris:
 * - app/src/main/java/com/music/bitchord/playback/SingMethod.kt
 * - app/src/main/java/com/music/bitchord/playback/VocalCutOriginal.kt
 * - app/src/main/java/com/music/bitchord/playback/VocalCutBandLimited.kt
 * - app/src/main/java/com/music/bitchord/playback/VocalCutDsp.kt
 *
 * Licensed under GPL-3.0-or-later.
 */

package moe.rukamori.archivetune.audiodsp

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Exact `SingMethod` from `OreoMuncher45/Auris`:
 * All three vocal removers Sing has shipped, kept side by side.
 */
enum class AurisSingMethod {
    /** Full-spectrum centre cut with makeup gain (`v2.1.2`). Zero phase shift, zero latency. */
    ORIGINAL,

    /** 4th-order Linkwitz-Riley 24 dB/oct (150 Hz – 10 kHz) with drum transient bypass (`v2.1.11`). */
    BAND_LIMITED,

    /** True bandpass mid + proportional transient rescue + +1.5 dB side makeup + autocorrelation Voice Gate (`v2.1.12+`). */
    VOICE_GATE,
    ;

    companion object {
        fun fromName(value: String?): AurisSingMethod =
            entries.firstOrNull { it.name == value } ?: VOICE_GATE
    }
}

interface AurisSingEngine {
    fun configure(sampleRate: Int)
    fun processSpan(samples: FloatArray, sampleCount: Int, cut: Float)
    fun processFrame(left: Float, right: Float, cut: Float): FloatArray
    fun reset()
}

internal fun createAurisSingEngine(method: AurisSingMethod): AurisSingEngine = when (method) {
    AurisSingMethod.ORIGINAL -> AurisVocalCutOriginal()
    AurisSingMethod.BAND_LIMITED -> AurisVocalCutBandLimited()
    AurisSingMethod.VOICE_GATE -> AurisVocalCutDsp()
}

/**
 * Verbatim port of `com.music.bitchord.playback.VocalCutOriginal` (`OreoMuncher45/Auris`).
 */
class AurisVocalCutOriginal : AurisSingEngine {
    companion object {
        const val DEFAULT_SAMPLE_RATE = 48_000
    }

    var sampleRateHz: Int = DEFAULT_SAMPLE_RATE
        private set

    private val frameOut = FloatArray(2)

    override fun configure(sampleRate: Int) {
        sampleRateHz = sampleRate.coerceAtLeast(8_000)
    }

    override fun reset() = Unit

    override fun processSpan(samples: FloatArray, sampleCount: Int, cut: Float) {
        val active = cut > 0.001f
        val c = cut.coerceIn(0f, 1f)
        val gain = makeupGain(c)
        var idx = 0
        while (idx < sampleCount) {
            val left = samples[idx]
            val right = samples[idx + 1]
            val mid = (left + right) * 0.5f
            val l = (left - c * mid) * gain
            val r = (right - c * mid) * gain
            if (active) {
                samples[idx] = l
                samples[idx + 1] = r
            }
            idx += 2
        }
    }

    override fun processFrame(left: Float, right: Float, cut: Float): FloatArray {
        val c = cut.coerceIn(0f, 1f)
        val mid = (left + right) * 0.5f
        val gain = makeupGain(c)
        frameOut[0] = (left - c * mid) * gain
        frameOut[1] = (right - c * mid) * gain
        return frameOut
    }

    private fun makeupGain(cut: Float): Float = 1f / (1f - 0.5f * cut)
}

/**
 * Verbatim port of `com.music.bitchord.playback.VocalCutBandLimited` (`OreoMuncher45/Auris`).
 */
class AurisVocalCutBandLimited : AurisSingEngine {
    companion object {
        const val LOW_CUTOFF_HZ = 150.0
        const val HIGH_CUTOFF_HZ = 10_000.0
        const val FILTER_Q = 0.70710678
        const val ENV_FAST_MS = 1.0
        const val ENV_SLOW_MS = 60.0
        const val BYPASS_ATTACK_MS = 0.5
        const val BYPASS_RELEASE_MS = 25.0
        const val TRANSIENT_RATIO = 3.0f
        const val NOISE_FLOOR = 0.004f
        const val DEFAULT_SAMPLE_RATE = 48_000
    }

    var sampleRateHz: Int = DEFAULT_SAMPLE_RATE
        private set

    private var b0 = 0f; private var b1 = 0f; private var b2 = 0f; private var a1 = 0f; private var a2 = 0f
    private var c0 = 0f; private var c1 = 0f; private var c2 = 0f; private var d1 = 0f; private var d2 = 0f

    private val low1Ls = FloatArray(4)
    private val low2Ls = FloatArray(4)
    private val low1Rs = FloatArray(4)
    private val low2Rs = FloatArray(4)
    private val high1Ls = FloatArray(4)
    private val high2Ls = FloatArray(4)
    private val high1Rs = FloatArray(4)
    private val high2Rs = FloatArray(4)

    private var envFast = 0f
    private var envSlow = 0f
    private var bypass = 0f

    private var envFastA = 0f
    private var envSlowA = 0f
    private var bypassAttackA = 0f
    private var bypassReleaseA = 0f

    private val frameOut = FloatArray(2)

    override fun configure(sampleRate: Int) {
        sampleRateHz = sampleRate.coerceAtLeast(8_000)
        val sr = sampleRateHz.toDouble()
        computeLowpass(LOW_CUTOFF_HZ / sr).let { coeff ->
            b0 = coeff[0].toFloat(); b1 = coeff[1].toFloat(); b2 = coeff[2].toFloat()
            a1 = coeff[3].toFloat(); a2 = coeff[4].toFloat()
        }
        computeLowpass(HIGH_CUTOFF_HZ / sr).let { coeff ->
            c0 = coeff[0].toFloat(); c1 = coeff[1].toFloat(); c2 = coeff[2].toFloat()
            d1 = coeff[3].toFloat(); d2 = coeff[4].toFloat()
        }
        envFastA = timeConst(ENV_FAST_MS, sr).toFloat()
        envSlowA = timeConst(ENV_SLOW_MS, sr).toFloat()
        bypassAttackA = timeConst(BYPASS_ATTACK_MS, sr).toFloat()
        bypassReleaseA = timeConst(BYPASS_RELEASE_MS, sr).toFloat()
        reset()
    }

    private fun computeLowpass(normalized: Double): DoubleArray {
        val w0 = 2.0 * PI * normalized.coerceIn(0.0001, 0.4999)
        val alpha = sin(w0) / (2.0 * FILTER_Q)
        val a0inv = 1.0 / (1.0 + alpha)
        return doubleArrayOf(
            ((1.0 - cos(w0)) / 2.0) * a0inv,
            (1.0 - cos(w0)) * a0inv,
            ((1.0 - cos(w0)) / 2.0) * a0inv,
            (-2.0 * cos(w0)) * a0inv,
            (1.0 - alpha) * a0inv,
        )
    }

    private fun timeConst(ms: Double, sr: Double): Double = 1.0 - exp(-1.0 / (ms / 1000.0 * sr))

    override fun reset() {
        low1Ls.fill(0f); low2Ls.fill(0f); low1Rs.fill(0f); low2Rs.fill(0f)
        high1Ls.fill(0f); high2Ls.fill(0f); high1Rs.fill(0f); high2Rs.fill(0f)
        envFast = 0f; envSlow = 0f; bypass = 0f
    }

    override fun processSpan(samples: FloatArray, sampleCount: Int, cut: Float) {
        val active = cut > 0.001f
        val c = cut.coerceIn(0f, 1f)
        var idx = 0
        while (idx < sampleCount) {
            val left = samples[idx]
            val right = samples[idx + 1]
            step(left, right, if (active) c else 0f, active)
            if (active) {
                samples[idx] = frameOut[0]
                samples[idx + 1] = frameOut[1]
            }
            idx += 2
        }
    }

    override fun processFrame(left: Float, right: Float, cut: Float): FloatArray {
        step(left, right, cut.coerceIn(0f, 1f), cut > 0.001f)
        return frameOut
    }

    private fun lowpass(
        x: Float,
        b0: Float, b1: Float, b2: Float, a1: Float, a2: Float,
        st: FloatArray,
    ): Float {
        val y = b0 * x + b1 * st[0] + b2 * st[1] - a1 * st[2] - a2 * st[3]
        st[1] = st[0]; st[0] = x; st[3] = st[2]; st[2] = y
        return y
    }

    private fun step(l: Float, r: Float, cut: Float, active: Boolean) {
        val lowL = lowpass(lowpass(l, b0, b1, b2, a1, a2, low1Ls), b0, b1, b2, a1, a2, low2Ls)
        val lowR = lowpass(lowpass(r, b0, b1, b2, a1, a2, low1Rs), b0, b1, b2, a1, a2, low2Rs)
        val highL = l - lowpass(lowpass(l, c0, c1, c2, d1, d2, high1Ls), c0, c1, c2, d1, d2, high2Ls)
        val highR = r - lowpass(lowpass(r, c0, c1, c2, d1, d2, high1Rs), c0, c1, c2, d1, d2, high2Rs)
        val midL = l - lowL - highL
        val midR = r - lowR - highR
        val midMid = (midL + midR) * 0.5f

        val mag = abs(midMid)
        envFast += envFastA * (mag - envFast)
        envSlow += envSlowA * (mag - envSlow)
        val hit = if (envFast > maxOf(envSlow * TRANSIENT_RATIO, NOISE_FLOOR)) 1f else 0f
        val smooth = if (hit > bypass) bypassAttackA else bypassReleaseA
        bypass += smooth * (hit - bypass)

        if (!active) {
            frameOut[0] = l
            frameOut[1] = r
            return
        }
        val effCut = cut * (1f - bypass)
        frameOut[0] = lowL + (midL - effCut * midMid) + highL
        frameOut[1] = lowR + (midR - effCut * midMid) + highR
    }

    init {
        configure(DEFAULT_SAMPLE_RATE)
    }
}

/**
 * Verbatim port of `com.music.bitchord.playback.VocalCutDsp` (`OreoMuncher45/Auris`):
 * Linkwitz-Riley 24 dB/oct split + true bandpass mid + proportional drum transient bypass +
 * +1.5 dB mid-side makeup + 4x-decimated autocorrelation Voice-Activity Gate (68–666 Hz).
 */
class AurisVocalCutDsp : AurisSingEngine {
    companion object {
        const val LOW_CUTOFF_HZ = 150.0
        const val HIGH_CUTOFF_HZ = 10_000.0
        const val FILTER_Q = 0.70710678
        const val ENV_FAST_MS = 1.0
        const val ENV_SLOW_MS = 60.0
        const val BYPASS_ATTACK_MS = 0.5
        const val BYPASS_RELEASE_MS = 25.0
        const val TRANSIENT_RATIO = 3.0f
        const val TRANSIENT_SLOPE = 0.5f
        const val NOISE_FLOOR = 0.004f
        const val SIDE_MAKEUP_DB = 1.5
        const val LIMIT_KNEE = 0.9f
        const val VAD_DECIM = 4
        const val VAD_WIN = 256
        const val VAD_MIN_LAG = 18
        const val VAD_MAX_LAG = 176
        const val VAD_HOP = 256
        const val VAD_ATTACK_MS = 50.0
        const val VAD_RELEASE_MS = 400.0
        const val VAD_VOICED_FLOOR = 0.35
        const val DEFAULT_SAMPLE_RATE = 48_000
    }

    var sampleRateHz: Int = DEFAULT_SAMPLE_RATE
        private set

    private var b0 = 0f; private var b1 = 0f; private var b2 = 0f; private var a1 = 0f; private var a2 = 0f
    private var c0 = 0f; private var c1 = 0f; private var c2 = 0f; private var d1 = 0f; private var d2 = 0f
    private var e0 = 0f; private var e1 = 0f; private var e2 = 0f; private var f1 = 0f; private var f2 = 0f

    private val low1Ls = FloatArray(4)
    private val low2Ls = FloatArray(4)
    private val low1Rs = FloatArray(4)
    private val low2Rs = FloatArray(4)
    private val high1Ls = FloatArray(4)
    private val high2Ls = FloatArray(4)
    private val high1Rs = FloatArray(4)
    private val high2Rs = FloatArray(4)
    private val mid1Ls = FloatArray(4)
    private val mid2Ls = FloatArray(4)
    private val mid1Rs = FloatArray(4)
    private val mid2Rs = FloatArray(4)

    private var envFast = 0f
    private var envSlow = 0f
    private var bypass = 0f
    private var voiceGate = 1f

    private var envFastA = 0f
    private var envSlowA = 0f
    private var bypassAttackA = 0f
    private var bypassReleaseA = 0f
    private var vadAttackA = 0f
    private var vadReleaseA = 0f
    private var makeup = 1f

    private val vadRing = FloatArray(VAD_WIN + VAD_MAX_LAG)
    private var vadPos = 0
    private var vadDecimCount = 0
    private var vadHopCount = 0
    private var vadFilled = 0

    private val frameOut = FloatArray(2)

    override fun configure(sampleRate: Int) {
        sampleRateHz = sampleRate.coerceAtLeast(8_000)
        val sr = sampleRateHz.toDouble()
        computeLowpass(LOW_CUTOFF_HZ / sr).let { coeff ->
            b0 = coeff[0].toFloat(); b1 = coeff[1].toFloat(); b2 = coeff[2].toFloat()
            a1 = coeff[3].toFloat(); a2 = coeff[4].toFloat()
        }
        computeLowpass(HIGH_CUTOFF_HZ / sr).let { coeff ->
            c0 = coeff[0].toFloat(); c1 = coeff[1].toFloat(); c2 = coeff[2].toFloat()
            d1 = coeff[3].toFloat(); d2 = coeff[4].toFloat()
        }
        computeHighpass(LOW_CUTOFF_HZ / sr).let { coeff ->
            e0 = coeff[0].toFloat(); e1 = coeff[1].toFloat(); e2 = coeff[2].toFloat()
            f1 = coeff[3].toFloat(); f2 = coeff[4].toFloat()
        }
        envFastA = timeConst(ENV_FAST_MS, sr).toFloat()
        envSlowA = timeConst(ENV_SLOW_MS, sr).toFloat()
        bypassAttackA = timeConst(BYPASS_ATTACK_MS, sr).toFloat()
        bypassReleaseA = timeConst(BYPASS_RELEASE_MS, sr).toFloat()
        val hopSec = VAD_HOP / sr
        vadAttackA = (1.0 - exp(-hopSec / (VAD_ATTACK_MS / 1000.0))).toFloat()
        vadReleaseA = (1.0 - exp(-hopSec / (VAD_RELEASE_MS / 1000.0))).toFloat()
        makeup = 10.0.pow(SIDE_MAKEUP_DB / 20.0).toFloat()
        reset()
    }

    private fun computeLowpass(normalized: Double): DoubleArray {
        val w0 = 2.0 * PI * normalized.coerceIn(0.0001, 0.4999)
        val alpha = sin(w0) / (2.0 * FILTER_Q)
        val a0inv = 1.0 / (1.0 + alpha)
        return doubleArrayOf(
            ((1.0 - cos(w0)) / 2.0) * a0inv,
            (1.0 - cos(w0)) * a0inv,
            ((1.0 - cos(w0)) / 2.0) * a0inv,
            (-2.0 * cos(w0)) * a0inv,
            (1.0 - alpha) * a0inv,
        )
    }

    private fun computeHighpass(normalized: Double): DoubleArray {
        val w0 = 2.0 * PI * normalized.coerceIn(0.0001, 0.4999)
        val alpha = sin(w0) / (2.0 * FILTER_Q)
        val a0inv = 1.0 / (1.0 + alpha)
        return doubleArrayOf(
            ((1.0 + cos(w0)) / 2.0) * a0inv,
            (-(1.0 + cos(w0))) * a0inv,
            ((1.0 + cos(w0)) / 2.0) * a0inv,
            (-2.0 * cos(w0)) * a0inv,
            (1.0 - alpha) * a0inv,
        )
    }

    private fun timeConst(ms: Double, sr: Double): Double = 1.0 - exp(-1.0 / (ms / 1000.0 * sr))

    override fun reset() {
        low1Ls.fill(0f); low2Ls.fill(0f); low1Rs.fill(0f); low2Rs.fill(0f)
        high1Ls.fill(0f); high2Ls.fill(0f); high1Rs.fill(0f); high2Rs.fill(0f)
        mid1Ls.fill(0f); mid2Ls.fill(0f); mid1Rs.fill(0f); mid2Rs.fill(0f)
        envFast = 0f; envSlow = 0f; bypass = 0f
        voiceGate = 1f
        vadRing.fill(0f); vadPos = 0; vadDecimCount = 0; vadHopCount = 0; vadFilled = 0
    }

    override fun processSpan(samples: FloatArray, sampleCount: Int, cut: Float) {
        val active = cut > 0.001f
        val c = cut.coerceIn(0f, 1f)
        var idx = 0
        while (idx < sampleCount) {
            step(samples[idx], samples[idx + 1], if (active) c else 0f, active)
            if (active) {
                samples[idx] = frameOut[0]
                samples[idx + 1] = frameOut[1]
            }
            idx += 2
        }
    }

    override fun processFrame(left: Float, right: Float, cut: Float): FloatArray {
        step(left, right, cut.coerceIn(0f, 1f), cut > 0.001f)
        return frameOut
    }

    private fun lowpass(
        x: Float,
        b0: Float, b1: Float, b2: Float, a1: Float, a2: Float,
        st: FloatArray,
    ): Float {
        val y = b0 * x + b1 * st[0] + b2 * st[1] - a1 * st[2] - a2 * st[3]
        st[1] = st[0]; st[0] = x; st[3] = st[2]; st[2] = y
        return y
    }

    private fun softLimit(x: Float): Float {
        val a = abs(x)
        if (a <= LIMIT_KNEE) return x
        val over = (a - LIMIT_KNEE) / (1f - LIMIT_KNEE)
        return (if (x < 0f) -1f else 1f) * (LIMIT_KNEE + (1f - LIMIT_KNEE) * tanh(over))
    }

    private fun step(l: Float, r: Float, cut: Float, active: Boolean) {
        val lowL = lowpass(lowpass(l, b0, b1, b2, a1, a2, low1Ls), b0, b1, b2, a1, a2, low2Ls)
        val lowR = lowpass(lowpass(r, b0, b1, b2, a1, a2, low1Rs), b0, b1, b2, a1, a2, low2Rs)
        val topL = lowpass(lowpass(l, c0, c1, c2, d1, d2, high1Ls), c0, c1, c2, d1, d2, high2Ls)
        val topR = lowpass(lowpass(r, c0, c1, c2, d1, d2, high1Rs), c0, c1, c2, d1, d2, high2Rs)
        val highL = l - topL
        val highR = r - topR
        val midL = lowpass(lowpass(topL, e0, e1, e2, f1, f2, mid1Ls), e0, e1, e2, f1, f2, mid2Ls)
        val midR = lowpass(lowpass(topR, e0, e1, e2, f1, f2, mid1Rs), e0, e1, e2, f1, f2, mid2Rs)
        val midMid = (midL + midR) * 0.5f

        val mag = abs(midMid)
        envFast += envFastA * (mag - envFast)
        envSlow += envSlowA * (mag - envSlow)
        val ratio = if (envSlow > NOISE_FLOOR) envFast / envSlow else 0f
        val target = ((ratio - TRANSIENT_RATIO) * TRANSIENT_SLOPE).coerceIn(0f, 1f)
        val smooth = if (target > bypass) bypassAttackA else bypassReleaseA
        bypass += smooth * (target - bypass)

        updateVoiceGate(midMid)

        if (!active || voiceGate < 0.05f) {
            frameOut[0] = l
            frameOut[1] = r
            return
        }
        val effCut = cut * (1f - bypass) * voiceGate
        val comp = makeup - 1f
        frameOut[0] = softLimit(lowL + highL + (midL - effCut * midMid) + comp * (midL - midMid))
        frameOut[1] = softLimit(lowR + highR + (midR - effCut * midMid) + comp * (midR - midMid))
    }

    private fun updateVoiceGate(midMid: Float) {
        vadDecimCount++
        if (vadDecimCount >= VAD_DECIM) {
            vadDecimCount = 0
            vadRing[vadPos] = midMid
            vadPos = (vadPos + 1) % vadRing.size
            if (vadFilled < vadRing.size) vadFilled++
        } else {
            return
        }
        vadHopCount++
        if (vadHopCount < VAD_HOP / VAD_DECIM || vadFilled < vadRing.size) return
        vadHopCount = 0
        var r0 = 0.0
        for (i in 0 until VAD_WIN) {
            val x = vadRing[(vadPos - 1 - i + vadRing.size * 2) % vadRing.size].toDouble()
            r0 += x * x
        }
        if (r0 < 1e-9) return
        var peak = 0.0
        for (lag in VAD_MIN_LAG..VAD_MAX_LAG) {
            var r = 0.0
            for (i in 0 until VAD_WIN) {
                val a = vadRing[(vadPos - 1 - i + vadRing.size * 2) % vadRing.size].toDouble()
                val b = vadRing[(vadPos - 1 - i - lag + vadRing.size * 3) % vadRing.size].toDouble()
                r += a * b
            }
            val norm = r / r0
            if (norm > peak) peak = norm
        }
        val target = ((peak - VAD_VOICED_FLOOR) / (1.0 - VAD_VOICED_FLOOR)).coerceIn(0.0, 1.0).toFloat()
        val smooth = if (target > voiceGate) vadAttackA else vadReleaseA
        voiceGate += smooth * (target - voiceGate)
    }

    init {
        configure(DEFAULT_SAMPLE_RATE)
    }
}
