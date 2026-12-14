/*
 * Noctyra Music (2026) | SimpMusic × Auris × ChordPlay × ConvX Live DSP Processor
 * Combines:
 *  - Native 24 dB/oct DJ LPF + HPF + 200 Hz Bass-Swap Shelf (`libyuma_analysis.so`)
 *  - SimpMusic `EchoKernel.kt` (`af_aecho` multi-tap tempo-synced stereo ring buffer)
 *  - Auris `Sing` Real-Time Lead Vocal Reducer (Mid/Side Vocal-Band Cancellation preserving sub-bass & air)
 *  - ConvX / Vinyl Turntable Analog Dust Crackle & Live Manual DJ Filter / Stereo Width Bus
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.audiodsp

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow

/**
 * Global zero-latency live DSP bus shared between Noctyra's ExoPlayer audio pipeline and:
 * - Auris `Sing` Vocal Reducer (Karaoke lead-vocal attenuation)
 * - SimpMusic × Auris × ChordPlay × ConvX DJ Studio (Manual Filter Sweep, Bass Punch, Echo Tail, Stereo Width)
 * - Vinyl / Turntable Decks (33⅓ RPM warm analog vinyl crackle ambience)
 */
object NoctyraLiveAudioDspBus {
    data class Snapshot(
        val vocalSuppression: Float = 0f,       // 0f = Normal, 0.85f = Auris Sing Karaoke, 1f = Full Vocal Cut
        val manualFilterKnob: Float = 0f,       // -1f = 240Hz LPF, 0f = Bypass, +1f = 2400Hz HPF
        val manualBassBoostDb: Float = 0f,      // -12f .. +10f dB sub-bass shelf
        val manualEchoSend: Float = 0f,         // 0f .. 0.85f live DJ echo tail
        val stereoWidth: Float = 1f,            // 0f mono .. 1f normal .. 1.6f wide club stage
        val vinylCrackleLevel: Float = 0f,      // 0f off .. 1f warm 33⅓ RPM vinyl dust crackle
        val aurisVocalGateOnMix: Boolean = true // Auto-duck outgoing mid vocals during crossfade
    )

    @Volatile
    var vocalSuppression: Float = 0f
        private set

    @Volatile
    var manualFilterKnob: Float = 0f
        private set

    @Volatile
    var manualBassBoostDb: Float = 0f
        private set

    @Volatile
    var manualEchoSend: Float = 0f
        private set

    @Volatile
    var stereoWidth: Float = 1f
        private set

    @Volatile
    var vinylCrackleLevel: Float = 0f
        private set

    @Volatile
    var aurisVocalGateOnMix: Boolean = true
        private set

    private val _state = MutableStateFlow(Snapshot())
    val state: StateFlow<Snapshot> = _state.asStateFlow()

    fun setVocalSuppression(amount: Float) {
        val v = amount.coerceIn(0f, 1f)
        vocalSuppression = v
        _state.value = _state.value.copy(vocalSuppression = v)
    }

    fun setManualFilterKnob(knob: Float) {
        val v = knob.coerceIn(-1f, 1f)
        manualFilterKnob = v
        _state.value = _state.value.copy(manualFilterKnob = v)
    }

    fun setManualBassBoostDb(db: Float) {
        val v = db.coerceIn(-12f, 10f)
        manualBassBoostDb = v
        _state.value = _state.value.copy(manualBassBoostDb = v)
    }

    fun setManualEchoSend(wet: Float) {
        val v = wet.coerceIn(0f, 0.85f)
        manualEchoSend = v
        _state.value = _state.value.copy(manualEchoSend = v)
    }

    fun setStereoWidth(width: Float) {
        val v = width.coerceIn(0f, 1.6f)
        stereoWidth = v
        _state.value = _state.value.copy(stereoWidth = v)
    }

    fun setVinylCrackleLevel(level: Float) {
        val v = level.coerceIn(0f, 1f)
        vinylCrackleLevel = v
        _state.value = _state.value.copy(vinylCrackleLevel = v)
    }

    fun setAurisVocalGateOnMix(enabled: Boolean) {
        aurisVocalGateOnMix = enabled
        _state.value = _state.value.copy(aurisVocalGateOnMix = enabled)
    }

    fun resetAll() {
        vocalSuppression = 0f
        manualFilterKnob = 0f
        manualBassBoostDb = 0f
        manualEchoSend = 0f
        stereoWidth = 1f
        vinylCrackleLevel = 0f
        _state.value = Snapshot(aurisVocalGateOnMix = aurisVocalGateOnMix)
    }

    internal fun manualLowPassHz(): Double {
        val k = manualFilterKnob
        if (k >= -0.02f) return DjFilterAudioProcessor.BYPASS_CUTOFF_HZ
        // Map -0.02 .. -1.0 exponentially from 18,000 Hz down to 220 Hz
        val t = ((-k - 0.02f) / 0.98f).coerceIn(0f, 1f).toDouble()
        return 18_000.0 * (220.0 / 18_000.0).pow(t)
    }

    internal fun manualHighPassHz(): Double {
        val k = manualFilterKnob
        if (k <= 0.02f) return DjFilterAudioProcessor.BYPASS_HIGH_PASS_HZ
        // Map +0.02 .. +1.0 exponentially from 30 Hz up to 2,800 Hz
        val t = ((k - 0.02f) / 0.98f).coerceIn(0f, 1f).toDouble()
        return 30.0 * (2_800.0 / 30.0).pow(t)
    }
}

@UnstableApi
class DjFilterAudioProcessor : BaseAudioProcessor() {
    companion object {
        init {
            System.loadLibrary("yuma_analysis")
        }

        const val BYPASS_CUTOFF_HZ = 20_000.0
        const val BYPASS_HIGH_PASS_HZ = 20.0
        const val MIN_ACTIVE_HIGH_PASS_HZ = 30.0
        const val SWEEP_TARGET_HZ = 1200.0
        const val FULL_CUT_DB = -24.0
        const val BASS_CROSSOVER_HZ = 200.0
        private const val MAX_ECHO_DELAY_MS = 1000
    }

    @Volatile
    var lowPassCutoffHz: Double = BYPASS_CUTOFF_HZ

    @Volatile
    var highPassHz: Double = BYPASS_HIGH_PASS_HZ

    @Volatile
    var bassGainDb: Double = 0.0

    @Volatile
    var gain: Double = 1.0

    // SimpMusic EchoKernel + Auris rideEchoOut parameters
    @Volatile
    var echoWetMix: Float = 0f

    @Volatile
    var echoDryGain: Float = 1f

    @Volatile
    var echoDelayMs: Float = 320f

    @Volatile
    var echoDecay: Float = 0.56f

    // SimpMusic SleepFadeAudioProcessor smooth sleep-timer multiplier
    @Volatile
    var sleepFadeGain: Float = 1f

    val isBypassed: Boolean
        get() = lowPassCutoffHz >= BYPASS_CUTOFF_HZ &&
            highPassHz <= BYPASS_HIGH_PASS_HZ &&
            abs(bassGainDb) < 0.01 &&
            abs(gain - 1.0) < 1e-4 &&
            echoWetMix <= 0.001f &&
            abs(echoDryGain - 1f) < 1e-3f &&
            abs(sleepFadeGain - 1f) < 1e-3f &&
            echoTailFramesLeft <= 0 &&
            NoctyraLiveAudioDspBus.vocalSuppression <= 0.005f &&
            abs(NoctyraLiveAudioDspBus.manualFilterKnob) <= 0.02f &&
            abs(NoctyraLiveAudioDspBus.manualBassBoostDb) <= 0.05f &&
            NoctyraLiveAudioDspBus.manualEchoSend <= 0.005f &&
            abs(NoctyraLiveAudioDspBus.stereoWidth - 1f) <= 0.01f &&
            NoctyraLiveAudioDspBus.vinylCrackleLevel <= 0.005f

    fun clearAutomation() {
        lowPassCutoffHz = BYPASS_CUTOFF_HZ
        highPassHz = BYPASS_HIGH_PASS_HZ
        bassGainDb = 0.0
        gain = 1.0
        echoWetMix = 0f
        echoDryGain = 1f
        echoTailFramesLeft = 0
        if (echoRing.isNotEmpty()) {
            echoRing.fill(0f)
        }
        echoWriteFrame = 0
    }

    private var channelCount = 0
    private var sampleRate = 0
    private var encoding = C.ENCODING_INVALID
    private var nativeFilterState = DoubleArray(0)
    private var bypassLogged = false

    // Stereo/multichannel circular delay buffer (`af_aecho` style)
    private var echoRing = FloatArray(0)
    private var echoCapacityFrames = 0
    private var echoWriteFrame = 0
    private var echoTailFramesLeft = 0

    // Auris `Sing` Mid-band vocal isolation state + Vinyl crackle synthesis state
    private var midBassState = 0f
    private var midAirState = 0f
    private var vinylWarmLpState = 0f
    private var vinylPopEnv = 0f
    private var prngSeed = 0x5A17C3E9

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT &&
            inputAudioFormat.encoding != C.ENCODING_PCM_FLOAT
        ) {
            Timber.tag("DjFilter").d("bypass: unsupported encoding=${inputAudioFormat.encoding}")
            channelCount = 0
            sampleRate = 0
            encoding = C.ENCODING_INVALID
            return AudioProcessor.AudioFormat.NOT_SET
        }
        if (inputAudioFormat.channelCount < 1) {
            Timber.tag("DjFilter").d("bypass: unsupported channels=${inputAudioFormat.channelCount}")
            channelCount = 0
            sampleRate = 0
            encoding = C.ENCODING_INVALID
            return AudioProcessor.AudioFormat.NOT_SET
        }
        channelCount = inputAudioFormat.channelCount
        sampleRate = inputAudioFormat.sampleRate
        encoding = inputAudioFormat.encoding
        nativeFilterState = DoubleArray(channelCount * 3 * 4)
        echoCapacityFrames = ((sampleRate * MAX_ECHO_DELAY_MS) / 1000).coerceAtLeast(1024)
        echoRing = FloatArray(echoCapacityFrames * channelCount)
        echoWriteFrame = 0
        echoTailFramesLeft = 0
        midBassState = 0f
        midAirState = 0f
        vinylWarmLpState = 0f
        vinylPopEnv = 0f
        bypassLogged = false
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        if (!isActive) {
            if (!bypassLogged) {
                bypassLogged = true
                Timber.tag("DjFilter").w(
                    "bypass: processor never received a supported format, copying audio unfiltered",
                )
            }
            if (inputBuffer.hasRemaining()) {
                val output = replaceOutputBuffer(inputBuffer.remaining())
                output.order(ByteOrder.nativeOrder())
                output.put(inputBuffer)
                output.flip()
            }
            return
        }

        if (isBypassed) {
            if (inputBuffer.hasRemaining()) {
                val output = replaceOutputBuffer(inputBuffer.remaining())
                output.order(ByteOrder.nativeOrder())
                output.put(inputBuffer)
                output.flip()
            }
            return
        }

        val bytesPerSample = if (encoding == C.ENCODING_PCM_FLOAT) 4 else 2
        val frames = inputBuffer.remaining() / (bytesPerSample * channelCount)
        if (frames == 0) return

        val totalBytes = frames * bytesPerSample * channelCount
        val output = replaceOutputBuffer(totalBytes)
        output.order(ByteOrder.nativeOrder())
        val outStartPos = output.position()

        val effectiveGain = gain * sleepFadeGain.toDouble()
        val effectiveLowPass = minOf(lowPassCutoffHz, NoctyraLiveAudioDspBus.manualLowPassHz())
        val effectiveHighPass = maxOf(highPassHz, NoctyraLiveAudioDspBus.manualHighPassHz())
        val effectiveBassDb = (bassGainDb + NoctyraLiveAudioDspBus.manualBassBoostDb.toDouble()).coerceIn(-24.0, 14.0)

        processDirectBufferNative(
            inputBuffer,
            inputBuffer.position(),
            output,
            outStartPos,
            frames,
            channelCount,
            encoding,
            sampleRate,
            effectiveLowPass,
            effectiveHighPass,
            effectiveBassDb,
            effectiveGain,
            nativeFilterState,
        )

        inputBuffer.position(inputBuffer.limit())

        // Auris `Sing` Vocal Reducer + Auris Vocal-Gate during Crossfade + Stereo Width + Vinyl Crackle
        val crossfadeDucking = if (NoctyraLiveAudioDspBus.aurisVocalGateOnMix && gain < 0.92 && lowPassCutoffHz < 16_000.0) {
            ((0.92f - gain.toFloat()) * 0.65f).coerceIn(0f, 0.55f)
        } else {
            0f
        }
        val vocalCut = maxOf(NoctyraLiveAudioDspBus.vocalSuppression, crossfadeDucking).coerceIn(0f, 1f)
        val width = NoctyraLiveAudioDspBus.stereoWidth
        val vinyl = NoctyraLiveAudioDspBus.vinylCrackleLevel
        if ((vocalCut > 0.005f || abs(width - 1f) > 0.01f || vinyl > 0.005f) && sampleRate > 0) {
            applySingWidthAndVinylInPlace(output, outStartPos, frames, vocalCut, width, vinyl)
        }

        // SimpMusic `af_aecho` + Auris `rideEchoOut` + Live DJ Echo Send post-stage
        val wet = maxOf(echoWetMix, NoctyraLiveAudioDspBus.manualEchoSend).coerceIn(0f, 1f)
        val dry = echoDryGain.coerceIn(0f, 1f)
        if ((wet > 0.001f || dry < 0.999f || echoTailFramesLeft > 0) && echoCapacityFrames > 0) {
            applyEchoBufferInPlace(output, outStartPos, frames, wet, dry)
        }

        output.position(outStartPos + totalBytes)
        output.flip()
    }

    private fun nextNoiseFloat(): Float {
        var x = prngSeed
        x = x xor (x shl 13)
        x = x xor (x ushr 17)
        x = x xor (x shl 5)
        prngSeed = if (x == 0) 0x6D2B79F5 else x
        return (x.toFloat() / Int.MAX_VALUE.toFloat())
    }

    private fun applySingWidthAndVinylInPlace(
        buf: ByteBuffer,
        baseBytePos: Int,
        frames: Int,
        vocalCut: Float,
        stereoWidth: Float,
        vinylLevel: Float,
    ) {
        val sr = sampleRate.coerceAtLeast(8000).toFloat()
        val bassAlpha = (1.0 - exp(-2.0 * PI * 195.0 / sr)).toFloat().coerceIn(0.002f, 0.45f)
        val airAlpha = (1.0 - exp(-2.0 * PI * 5200.0 / sr)).toFloat().coerceIn(0.02f, 0.85f)
        val effectiveSideBoost = stereoWidth * (1f + vocalCut * 0.18f)
        val midVocalKeep = (1f - vocalCut * 0.94f).coerceIn(0.04f, 1f)

        var mb = midBassState
        var ma = midAirState
        var vlp = vinylWarmLpState
        var vpop = vinylPopEnv

        if (channelCount >= 2) {
            if (encoding == C.ENCODING_PCM_FLOAT) {
                var pos = baseBytePos
                val stride = channelCount * 4
                for (f in 0 until frames) {
                    var l = buf.getFloat(pos)
                    var r = buf.getFloat(pos + 4)
                    if (vocalCut > 0.005f || abs(effectiveSideBoost - 1f) > 0.01f) {
                        val mid = 0.5f * (l + r)
                        val side = 0.5f * (l - r) * effectiveSideBoost
                        mb += bassAlpha * (mid - mb)
                        ma += airAlpha * (mid - ma)
                        val midAir = mid - ma
                        val midVocalBand = mid - mb - midAir
                        val newMid = mb + midAir * (1f - vocalCut * 0.35f) + midVocalBand * midVocalKeep
                        l = newMid + side
                        r = newMid - side
                    }
                    if (vinylLevel > 0.005f) {
                        val n = nextNoiseFloat()
                        vlp += 0.08f * (n - vlp)
                        if (abs(n) > 0.99935f) {
                            vpop = (0.045f + 0.065f * abs(n)) * vinylLevel
                        }
                        val crackle = (vlp * 0.0038f * vinylLevel) + vpop
                        vpop *= 0.92f
                        l += crackle
                        r += crackle * 0.88f
                    }
                    buf.putFloat(pos, l.coerceIn(-1f, 1f))
                    buf.putFloat(pos + 4, r.coerceIn(-1f, 1f))
                    pos += stride
                }
            } else {
                var pos = baseBytePos
                val stride = channelCount * 2
                val invShort = 1f / 32768f
                for (f in 0 until frames) {
                    var l = buf.getShort(pos).toFloat() * invShort
                    var r = buf.getShort(pos + 2).toFloat() * invShort
                    if (vocalCut > 0.005f || abs(effectiveSideBoost - 1f) > 0.01f) {
                        val mid = 0.5f * (l + r)
                        val side = 0.5f * (l - r) * effectiveSideBoost
                        mb += bassAlpha * (mid - mb)
                        ma += airAlpha * (mid - ma)
                        val midAir = mid - ma
                        val midVocalBand = mid - mb - midAir
                        val newMid = mb + midAir * (1f - vocalCut * 0.35f) + midVocalBand * midVocalKeep
                        l = newMid + side
                        r = newMid - side
                    }
                    if (vinylLevel > 0.005f) {
                        val n = nextNoiseFloat()
                        vlp += 0.08f * (n - vlp)
                        if (abs(n) > 0.99935f) {
                            vpop = (0.045f + 0.065f * abs(n)) * vinylLevel
                        }
                        val crackle = (vlp * 0.0038f * vinylLevel) + vpop
                        vpop *= 0.92f
                        l += crackle
                        r += crackle * 0.88f
                    }
                    buf.putShort(pos, (l * 32767f).toInt().coerceIn(-32768, 32767).toShort())
                    buf.putShort(pos + 2, (r * 32767f).toInt().coerceIn(-32768, 32767).toShort())
                    pos += stride
                }
            }
        } else if (vinylLevel > 0.005f && channelCount == 1) {
            // Mono vinyl warmth fallback
            if (encoding == C.ENCODING_PCM_FLOAT) {
                var pos = baseBytePos
                for (f in 0 until frames) {
                    val n = nextNoiseFloat()
                    vlp += 0.08f * (n - vlp)
                    if (abs(n) > 0.99935f) vpop = 0.06f * vinylLevel
                    val s = (buf.getFloat(pos) + vlp * 0.0035f * vinylLevel + vpop).coerceIn(-1f, 1f)
                    vpop *= 0.92f
                    buf.putFloat(pos, s)
                    pos += 4
                }
            } else {
                var pos = baseBytePos
                val invShort = 1f / 32768f
                for (f in 0 until frames) {
                    val n = nextNoiseFloat()
                    vlp += 0.08f * (n - vlp)
                    if (abs(n) > 0.99935f) vpop = 0.06f * vinylLevel
                    val x = buf.getShort(pos).toFloat() * invShort + vlp * 0.0035f * vinylLevel + vpop
                    vpop *= 0.92f
                    buf.putShort(pos, (x * 32767f).toInt().coerceIn(-32768, 32767).toShort())
                    pos += 2
                }
            }
        }

        midBassState = mb
        midAirState = ma
        vinylWarmLpState = vlp
        vinylPopEnv = vpop
    }

    private fun applyEchoBufferInPlace(
        buf: ByteBuffer,
        baseBytePos: Int,
        frames: Int,
        wet: Float,
        dry: Float,
    ) {
        val delayFrames = ((sampleRate * echoDelayMs.coerceIn(60f, 950f)) / 1000f)
            .toInt()
            .coerceIn(1, echoCapacityFrames - 1)
        val tap2Frames = ((delayFrames * 3) / 2).coerceIn(1, echoCapacityFrames - 1)
        val feedback = echoDecay.coerceIn(0.1f, 0.84f)

        if (wet > 0.001f) {
            echoTailFramesLeft = echoCapacityFrames * 2
        } else if (echoTailFramesLeft > 0) {
            echoTailFramesLeft = (echoTailFramesLeft - frames).coerceAtLeast(0)
        }

        val cap = echoCapacityFrames
        val chCount = channelCount
        var writeIdx = echoWriteFrame

        if (encoding == C.ENCODING_PCM_FLOAT) {
            var byteOffset = baseBytePos
            for (f in 0 until frames) {
                var readIdx1 = writeIdx - delayFrames
                if (readIdx1 < 0) readIdx1 += cap
                var readIdx2 = writeIdx - tap2Frames
                if (readIdx2 < 0) readIdx2 += cap

                for (ch in 0 until chCount) {
                    val x = buf.getFloat(byteOffset)
                    val d1 = echoRing[readIdx1 * chCount + ch]
                    val d2 = echoRing[readIdx2 * chCount + ch]
                    echoRing[writeIdx * chCount + ch] = (x * dry + d1 * feedback).coerceIn(-1f, 1f)
                    val mixed = (x * dry + (d1 * 0.72f + d2 * 0.34f) * wet).coerceIn(-1f, 1f)
                    buf.putFloat(byteOffset, mixed)
                    byteOffset += 4
                }
                writeIdx++
                if (writeIdx >= cap) writeIdx = 0
            }
        } else {
            var byteOffset = baseBytePos
            val invShort = 1f / 32768f
            for (f in 0 until frames) {
                var readIdx1 = writeIdx - delayFrames
                if (readIdx1 < 0) readIdx1 += cap
                var readIdx2 = writeIdx - tap2Frames
                if (readIdx2 < 0) readIdx2 += cap

                for (ch in 0 until chCount) {
                    val x = buf.getShort(byteOffset).toFloat() * invShort
                    val d1 = echoRing[readIdx1 * chCount + ch]
                    val d2 = echoRing[readIdx2 * chCount + ch]
                    echoRing[writeIdx * chCount + ch] = (x * dry + d1 * feedback).coerceIn(-1f, 1f)
                    val mixed = (x * dry + (d1 * 0.72f + d2 * 0.34f) * wet).coerceIn(-1f, 1f)
                    val s = (mixed * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                    buf.putShort(byteOffset, s)
                    byteOffset += 2
                }
                writeIdx++
                if (writeIdx >= cap) writeIdx = 0
            }
        }
        echoWriteFrame = writeIdx
    }

    override fun onFlush() {
        nativeFilterState.fill(0.0)
        if (echoRing.isNotEmpty()) echoRing.fill(0f)
        echoWriteFrame = 0
        echoTailFramesLeft = 0
        midBassState = 0f
        midAirState = 0f
        vinylWarmLpState = 0f
        vinylPopEnv = 0f
    }

    override fun onReset() {
        clearAutomation()
        nativeFilterState = DoubleArray(0)
        echoRing = FloatArray(0)
        echoCapacityFrames = 0
        channelCount = 0
        sampleRate = 0
        encoding = C.ENCODING_INVALID
    }

    private external fun processDirectBufferNative(
        inputBuf: ByteBuffer,
        inputPos: Int,
        outputBuf: ByteBuffer,
        outputPos: Int,
        frames: Int,
        channels: Int,
        encoding: Int,
        sampleRate: Int,
        cutoffHz: Double,
        highPassHz: Double,
        bassDb: Double,
        gain: Double,
        filterState: DoubleArray,
    )
}
