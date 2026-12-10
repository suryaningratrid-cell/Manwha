/*
 * Noctyra Music (2026) | SimpMusic × Auris × YumaPlayer Dual-Deck DSP Processor
 * Combines:
 *  - Native 24 dB/oct DJ LPF + HPF + 200 Hz Bass-Swap Shelf (`libyuma_analysis.so`)
 *  - SimpMusic `EchoKernel.kt` (`af_aecho` multi-tap tempo-synced stereo ring buffer)
 *  - Auris `CrossfadeController.rideEchoOut` dry-cut tail & `SleepFadeAudioProcessor` gain
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.audiodsp

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import timber.log.Timber
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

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
            echoTailFramesLeft <= 0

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

        val bytesPerSample = if (encoding == C.ENCODING_PCM_FLOAT) 4 else 2
        val frames = inputBuffer.remaining() / (bytesPerSample * channelCount)
        if (frames == 0) return

        val totalBytes = frames * bytesPerSample * channelCount
        val output = replaceOutputBuffer(totalBytes)
        output.order(ByteOrder.nativeOrder())
        val outStartPos = output.position()

        val effectiveGain = gain * sleepFadeGain.toDouble()

        processDirectBufferNative(
            inputBuffer,
            inputBuffer.position(),
            output,
            outStartPos,
            frames,
            channelCount,
            encoding,
            sampleRate,
            lowPassCutoffHz,
            highPassHz,
            bassGainDb,
            effectiveGain,
            nativeFilterState,
        )

        inputBuffer.position(inputBuffer.limit())

        // SimpMusic `af_aecho` + Auris `rideEchoOut` post-stage when active
        val wet = echoWetMix.coerceIn(0f, 1f)
        val dry = echoDryGain.coerceIn(0f, 1f)
        if ((wet > 0.001f || dry < 0.999f || echoTailFramesLeft > 0) && echoCapacityFrames > 0) {
            applyEchoBufferInPlace(output, outStartPos, frames, wet, dry)
        }

        output.position(outStartPos + totalBytes)
        output.flip()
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
