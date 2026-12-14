/*
 * Noctyra Music | Authentic Multi-Engine Live Audio DSP Processor
 * Ports verbatim algorithms from:
 *  - OreoMuncher45/Auris: `SingMethod` (`ORIGINAL`, `BAND_LIMITED`, `VOICE_GATE` via `AurisVocalCutEngines.kt`)
 *  - cosmictaserdev-creator/Convx: `DjAmbiencePrograms` (`DelayType`: STEREO, PING_PONG, TAPE, FILTERED, SLAPBACK)
 *  - SimpMusic `EchoKernel.kt` + Native 24 dB/oct DJ LPF/HPF/Bass-Swap (`libyuma_analysis.so`)
 * GPL-3.0-or-later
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
import kotlin.math.abs
import kotlin.math.pow

/**
 * Ported from `cosmictaserdev-creator/Convx` (`com.convx.music.playback.dj.DjAmbiencePrograms.kt`).
 */
enum class ConvxDelayType(val label: String, val defaultFeedback: Float, val defaultDelayMs: Float) {
    STEREO("Stereo", 0.52f, 320f),
    PING_PONG("Ping-Pong", 0.58f, 280f),
    TAPE("Tape", 0.62f, 360f),
    FILTERED("Filtered", 0.56f, 300f),
    SLAPBACK("Slapback", 0.24f, 115f),
}

object NoctyraLiveAudioDspBus {
    data class Snapshot(
        val vocalSuppression: Float = 0f,
        val singMethod: AurisSingMethod = AurisSingMethod.VOICE_GATE,
        val manualFilterKnob: Float = 0f,
        val manualBassBoostDb: Float = 0f,
        val manualEchoSend: Float = 0f,
        val convxDelayType: ConvxDelayType = ConvxDelayType.PING_PONG,
        val stereoWidth: Float = 1f,
        val vinylCrackleLevel: Float = 0f,
        val aurisVocalGateOnMix: Boolean = true,
    )

    @Volatile
    var vocalSuppression: Float = 0f
        private set

    @Volatile
    var singMethod: AurisSingMethod = AurisSingMethod.VOICE_GATE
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
    var convxDelayType: ConvxDelayType = ConvxDelayType.PING_PONG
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

    fun setSingMethod(method: AurisSingMethod) {
        singMethod = method
        _state.value = _state.value.copy(singMethod = method)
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

    fun setConvxDelayType(type: ConvxDelayType) {
        convxDelayType = type
        _state.value = _state.value.copy(convxDelayType = type)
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
        _state.value = Snapshot(
            singMethod = singMethod,
            convxDelayType = convxDelayType,
            aurisVocalGateOnMix = aurisVocalGateOnMix,
        )
    }

    fun manualLowPassHz(): Double {
        val k = manualFilterKnob
        if (k >= -0.02f) return 20_000.0
        val t = ((-k - 0.02f) / 0.98f).coerceIn(0f, 1f).toDouble()
        return 18_000.0 * (220.0 / 18_000.0).pow(t)
    }

    fun manualHighPassHz(): Double {
        val k = manualFilterKnob
        if (k <= 0.02f) return 20.0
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

    @Volatile
    var echoWetMix: Float = 0f

    @Volatile
    var echoDryGain: Float = 1f

    @Volatile
    var echoDelayMs: Float = 320f

    @Volatile
    var echoDecay: Float = 0.56f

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
        if (echoRing.isNotEmpty()) echoRing.fill(0f)
        echoWriteFrame = 0
    }

    private var channelCount = 0
    private var sampleRate = 0
    private var encoding = C.ENCODING_INVALID
    private var nativeFilterState = DoubleArray(0)
    private var bypassLogged = false

    private var echoRing = FloatArray(0)
    private var echoCapacityFrames = 0
    private var echoWriteFrame = 0
    private var echoTailFramesLeft = 0
    private var tapeDampL = 0f
    private var tapeDampR = 0f

    // Exact 3 Auris `SingEngine` instances ported 1:1 from OreoMuncher45/Auris
    private val singOriginal = AurisVocalCutOriginal()
    private val singBandLimited = AurisVocalCutBandLimited()
    private val singVoiceGate = AurisVocalCutDsp()
    private var lastSingMethod: AurisSingMethod = AurisSingMethod.VOICE_GATE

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
        tapeDampL = 0f
        tapeDampR = 0f
        singOriginal.configure(sampleRate)
        singBandLimited.configure(sampleRate)
        singVoiceGate.configure(sampleRate)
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

        val crossfadeDucking = if (NoctyraLiveAudioDspBus.aurisVocalGateOnMix && gain < 0.92 && lowPassCutoffHz < 16_000.0) {
            ((0.92f - gain.toFloat()) * 0.65f).coerceIn(0f, 0.55f)
        } else {
            0f
        }
        val vocalCut = maxOf(NoctyraLiveAudioDspBus.vocalSuppression, crossfadeDucking).coerceIn(0f, 1f)
        val width = NoctyraLiveAudioDspBus.stereoWidth
        val vinyl = NoctyraLiveAudioDspBus.vinylCrackleLevel
        if ((vocalCut > 0.005f || abs(width - 1f) > 0.01f || vinyl > 0.005f) && sampleRate > 0) {
            applyAurisSingWidthAndVinylInPlace(output, outStartPos, frames, vocalCut, width, vinyl)
        }

        val manualWet = NoctyraLiveAudioDspBus.manualEchoSend
        val wet = maxOf(echoWetMix, manualWet).coerceIn(0f, 1f)
        val dry = echoDryGain.coerceIn(0f, 1f)
        if ((wet > 0.001f || dry < 0.999f || echoTailFramesLeft > 0) && echoCapacityFrames > 0) {
            applyEchoBufferInPlace(output, outStartPos, frames, wet, dry, manualWet > echoWetMix)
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

    private fun activeSingEngine(): AurisSingEngine {
        val method = NoctyraLiveAudioDspBus.singMethod
        if (method != lastSingMethod) {
            singOriginal.reset()
            singBandLimited.reset()
            singVoiceGate.reset()
            lastSingMethod = method
        }
        return when (method) {
            AurisSingMethod.ORIGINAL -> singOriginal
            AurisSingMethod.BAND_LIMITED -> singBandLimited
            AurisSingMethod.VOICE_GATE -> singVoiceGate
        }
    }

    private fun applyAurisSingWidthAndVinylInPlace(
        buf: ByteBuffer,
        baseBytePos: Int,
        frames: Int,
        vocalCut: Float,
        stereoWidth: Float,
        vinylLevel: Float,
    ) {
        val singEngine = activeSingEngine()
        var vlp = vinylWarmLpState
        var vpop = vinylPopEnv

        if (channelCount >= 2) {
            if (encoding == C.ENCODING_PCM_FLOAT) {
                var pos = baseBytePos
                val stride = channelCount * 4
                for (f in 0 until frames) {
                    var l = buf.getFloat(pos)
                    var r = buf.getFloat(pos + 4)
                    if (vocalCut > 0.005f) {
                        val processed = singEngine.processFrame(l, r, vocalCut)
                        l = processed[0]
                        r = processed[1]
                    }
                    if (abs(stereoWidth - 1f) > 0.01f) {
                        val mid = 0.5f * (l + r)
                        val side = 0.5f * (l - r) * stereoWidth
                        l = mid + side
                        r = mid - side
                    }
                    if (vinylLevel > 0.005f) {
                        val n = nextNoiseFloat()
                        vlp += 0.08f * (n - vlp)
                        if (abs(n) > 0.99935f) vpop = (0.045f + 0.065f * abs(n)) * vinylLevel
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
                    if (vocalCut > 0.005f) {
                        val processed = singEngine.processFrame(l, r, vocalCut)
                        l = processed[0]
                        r = processed[1]
                    }
                    if (abs(stereoWidth - 1f) > 0.01f) {
                        val mid = 0.5f * (l + r)
                        val side = 0.5f * (l - r) * stereoWidth
                        l = mid + side
                        r = mid - side
                    }
                    if (vinylLevel > 0.005f) {
                        val n = nextNoiseFloat()
                        vlp += 0.08f * (n - vlp)
                        if (abs(n) > 0.99935f) vpop = (0.045f + 0.065f * abs(n)) * vinylLevel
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

        vinylWarmLpState = vlp
        vinylPopEnv = vpop
    }

    private fun applyEchoBufferInPlace(
        buf: ByteBuffer,
        baseBytePos: Int,
        frames: Int,
        wet: Float,
        dry: Float,
        useConvxDelayMode: Boolean,
    ) {
        val delayMode = NoctyraLiveAudioDspBus.convxDelayType
        val targetDelayMs = if (useConvxDelayMode) delayMode.defaultDelayMs else echoDelayMs
        val feedback = (if (useConvxDelayMode) delayMode.defaultFeedback else echoDecay).coerceIn(0.1f, 0.84f)
        val delayFrames = ((sampleRate * targetDelayMs.coerceIn(60f, 950f)) / 1000f)
            .toInt()
            .coerceIn(1, echoCapacityFrames - 1)
        val tap2Frames = ((delayFrames * 3) / 2).coerceIn(1, echoCapacityFrames - 1)

        if (wet > 0.001f) {
            echoTailFramesLeft = echoCapacityFrames * 2
        } else if (echoTailFramesLeft > 0) {
            echoTailFramesLeft = (echoTailFramesLeft - frames).coerceAtLeast(0)
        }

        val cap = echoCapacityFrames
        val chCount = channelCount
        var writeIdx = echoWriteFrame
        val pingPong = useConvxDelayMode && delayMode == ConvxDelayType.PING_PONG && chCount >= 2
        val tapeLp = useConvxDelayMode && (delayMode == ConvxDelayType.TAPE || delayMode == ConvxDelayType.FILTERED)

        if (encoding == C.ENCODING_PCM_FLOAT) {
            var byteOffset = baseBytePos
            for (f in 0 until frames) {
                var readIdx1 = writeIdx - delayFrames
                if (readIdx1 < 0) readIdx1 += cap
                var readIdx2 = writeIdx - tap2Frames
                if (readIdx2 < 0) readIdx2 += cap

                if (pingPong) {
                    val xL = buf.getFloat(byteOffset)
                    val xR = buf.getFloat(byteOffset + 4)
                    val dL = echoRing[readIdx1 * chCount]
                    val dR = echoRing[readIdx1 * chCount + 1]
                    echoRing[writeIdx * chCount] = (xL * 0.7f + dR * feedback).coerceIn(-1f, 1f)
                    echoRing[writeIdx * chCount + 1] = (xR * 0.35f + dL * feedback).coerceIn(-1f, 1f)
                    buf.putFloat(byteOffset, (xL * dry + dL * wet).coerceIn(-1f, 1f))
                    buf.putFloat(byteOffset + 4, (xR * dry + dR * wet).coerceIn(-1f, 1f))
                    byteOffset += chCount * 4
                } else {
                    for (ch in 0 until chCount) {
                        val x = buf.getFloat(byteOffset)
                        var d1 = echoRing[readIdx1 * chCount + ch]
                        val d2 = echoRing[readIdx2 * chCount + ch]
                        if (tapeLp) {
                            if (ch == 0) {
                                tapeDampL += 0.28f * (d1 - tapeDampL)
                                d1 = tapeDampL
                            } else {
                                tapeDampR += 0.28f * (d1 - tapeDampR)
                                d1 = tapeDampR
                            }
                        }
                        echoRing[writeIdx * chCount + ch] = (x * dry + d1 * feedback).coerceIn(-1f, 1f)
                        val mixed = (x * dry + (d1 * 0.72f + d2 * 0.34f) * wet).coerceIn(-1f, 1f)
                        buf.putFloat(byteOffset, mixed)
                        byteOffset += 4
                    }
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

                if (pingPong) {
                    val xL = buf.getShort(byteOffset).toFloat() * invShort
                    val xR = buf.getShort(byteOffset + 2).toFloat() * invShort
                    val dL = echoRing[readIdx1 * chCount]
                    val dR = echoRing[readIdx1 * chCount + 1]
                    echoRing[writeIdx * chCount] = (xL * 0.7f + dR * feedback).coerceIn(-1f, 1f)
                    echoRing[writeIdx * chCount + 1] = (xR * 0.35f + dL * feedback).coerceIn(-1f, 1f)
                    buf.putShort(byteOffset, ((xL * dry + dL * wet).coerceIn(-1f, 1f) * 32767f).toInt().toShort())
                    buf.putShort(byteOffset + 2, ((xR * dry + dR * wet).coerceIn(-1f, 1f) * 32767f).toInt().toShort())
                    byteOffset += chCount * 2
                } else {
                    for (ch in 0 until chCount) {
                        val x = buf.getShort(byteOffset).toFloat() * invShort
                        var d1 = echoRing[readIdx1 * chCount + ch]
                        val d2 = echoRing[readIdx2 * chCount + ch]
                        if (tapeLp) {
                            if (ch == 0) {
                                tapeDampL += 0.28f * (d1 - tapeDampL)
                                d1 = tapeDampL
                            } else {
                                tapeDampR += 0.28f * (d1 - tapeDampR)
                                d1 = tapeDampR
                            }
                        }
                        echoRing[writeIdx * chCount + ch] = (x * dry + d1 * feedback).coerceIn(-1f, 1f)
                        val mixed = (x * dry + (d1 * 0.72f + d2 * 0.34f) * wet).coerceIn(-1f, 1f)
                        buf.putShort(byteOffset, (mixed * 32767f).toInt().coerceIn(-32768, 32767).toShort())
                        byteOffset += 2
                    }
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
        tapeDampL = 0f
        tapeDampR = 0f
        singOriginal.reset()
        singBandLimited.reset()
        singVoiceGate.reset()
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
        singOriginal.reset()
        singBandLimited.reset()
        singVoiceGate.reset()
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
