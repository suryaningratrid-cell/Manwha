/*
 * Noctyra Music (2026)
 * Real-time Audio Visualizer capture & FFT engine
 * Adapted from N-Zik (https://github.com/N-Zik-Group/N-Zik, GPL-3.0)
 * Powered by Noctyra/Yuma AudioTap PCM ring buffer + Android Visualizer fallback.
 */

package moe.rukamori.archivetune.ui.player.visualizer

import android.Manifest
import android.content.pm.PackageManager
import android.media.audiofx.Visualizer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlinx.coroutines.isActive
import moe.rukamori.archivetune.audiodsp.AudioTap
import moe.rukamori.archivetune.audiodsp.SpectrumAnalyzer
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

@Stable
class AudioVisualizerState internal constructor(
    val bandCount: Int = 48,
    val waveformCount: Int = 96,
) {
    val bands = FloatArray(bandCount)
    val peakCaps = FloatArray(bandCount)
    val waveform = FloatArray(waveformCount)

    var bassEnergy by mutableFloatStateOf(0f)
        internal set
    var midEnergy by mutableFloatStateOf(0f)
        internal set
    var highEnergy by mutableFloatStateOf(0f)
        internal set
    var rmsLevel by mutableFloatStateOf(0f)
        internal set
    var frameTick by mutableLongStateOf(0L)
        internal set
}

private val VisualizerBandCentersHz: DoubleArray = DoubleArray(48) { index ->
    val minHz = 28.0
    val maxHz = 15_500.0
    val t = index.toDouble() / 47.0
    minHz * (maxHz / minHz).pow(t)
}

@Composable
fun rememberAudioVisualizerState(
    active: Boolean,
): AudioVisualizerState {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val state = remember { AudioVisualizerState() }
    val currentActive by rememberUpdatedState(active)

    // Register interest in zero-permission PCM AudioTap while active
    DisposableEffect(active) {
        if (active) {
            AudioTap.listen()
        }
        onDispose {
            if (active) {
                AudioTap.stopListening()
            }
        }
    }

    // Optional hardware Visualizer fallback when AudioTap is inactive (e.g. direct offload)
    val fallbackFft = remember { FloatArray(state.bandCount) }
    val fallbackWave = remember { FloatArray(state.waveformCount) }
    val audioSessionId = playerConnection?.localPlayer?.audioSessionId ?: 0

    DisposableEffect(active, audioSessionId) {
        var hwVisualizer: Visualizer? = null
        val hasRecordPermission =
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED

        if (active && hasRecordPermission && audioSessionId > 0 && !AudioTap.isLive) {
            runCatching {
                val captureRange = Visualizer.getCaptureSizeRange()
                val captureSize = captureRange[1].coerceIn(captureRange[0], 512)
                Visualizer(audioSessionId).apply {
                    enabled = false
                    this.captureSize = captureSize
                    setDataCaptureListener(
                        object : Visualizer.OnDataCaptureListener {
                            override fun onWaveFormDataCapture(
                                visualizer: Visualizer?,
                                bytes: ByteArray?,
                                samplingRate: Int,
                            ) {
                                if (bytes == null || bytes.isEmpty()) return
                                val step = max(1, bytes.size / fallbackWave.size)
                                for (i in fallbackWave.indices) {
                                    val b = (bytes[(i * step).coerceAtMost(bytes.lastIndex)].toInt() and 0xFF) - 128
                                    fallbackWave[i] = (b / 128f).coerceIn(-1f, 1f)
                                }
                            }

                            override fun onFftDataCapture(
                                visualizer: Visualizer?,
                                bytes: ByteArray?,
                                samplingRate: Int,
                            ) {
                                if (bytes == null || bytes.size < 8) return
                                val usableBins = (bytes.size / 2) - 1
                                for (b in fallbackFft.indices) {
                                    val t0 = (b.toFloat() / fallbackFft.size).pow(1.7f)
                                    val t1 = ((b + 1).toFloat() / fallbackFft.size).pow(1.7f)
                                    val startBin = (1 + (t0 * (usableBins - 1)).toInt()).coerceIn(1, usableBins)
                                    val endBin = max(startBin, (1 + (t1 * (usableBins - 1)).toInt()).coerceIn(1, usableBins))
                                    var peak = 0f
                                    for (k in startBin..endBin) {
                                        val re = bytes[2 * k].toFloat()
                                        val im = bytes[2 * k + 1].toFloat()
                                        val mag = hypot(re, im) / 128f
                                        if (mag > peak) peak = mag
                                    }
                                    val normalized = (ln(1f + peak * 9f) / ln(10f)).coerceIn(0f, 1f)
                                    fallbackFft[b] = normalized
                                }
                            }
                        },
                        Visualizer.getMaxCaptureRate() / 2,
                        true,
                        true,
                    )
                    enabled = true
                    hwVisualizer = this
                }
            }
        }

        onDispose {
            runCatching {
                hwVisualizer?.enabled = false
                hwVisualizer?.release()
            }
        }
    }

    LaunchedEffect(active) {
        if (!active) {
            // Smoothly decay bars to zero once when paused/hidden
            for (step in 0 until 12) {
                if (!isActive || currentActive) break
                var anyLeft = false
                for (i in state.bands.indices) {
                    state.bands[i] = (state.bands[i] * 0.72f).let { if (it < 0.005f) 0f else it }
                    state.peakCaps[i] = (state.peakCaps[i] * 0.80f).let { if (it < 0.005f) 0f else it }
                    if (state.bands[i] > 0f || state.peakCaps[i] > 0f) anyLeft = true
                }
                for (i in state.waveform.indices) {
                    state.waveform[i] *= 0.65f
                }
                state.bassEnergy *= 0.7f
                state.midEnergy *= 0.7f
                state.highEnergy *= 0.7f
                state.rmsLevel *= 0.7f
                state.frameTick++
                if (!anyLeft) break
                withFrameNanos { }
            }
            return@LaunchedEffect
        }

        val analyzer = SpectrumAnalyzer(VisualizerBandCentersHz)
        val rawSamples = FloatArray(1024)

        while (isActive && currentActive) {
            withFrameNanos { frameNanos ->
                val tapLive = analyzer.update()
                if (tapLive) {
                    AudioTap.read(rawSamples)
                    var sqSum = 0f
                    val step = rawSamples.size / state.waveform.size
                    for (i in state.waveform.indices) {
                        val s = rawSamples[(i * step).coerceAtMost(rawSamples.lastIndex)]
                        state.waveform[i] = state.waveform[i] * 0.35f + (s * 2.2f).coerceIn(-1f, 1f) * 0.65f
                        sqSum += s * s
                    }
                    val rawRms = (sqrt(sqSum / state.waveform.size) * 2.6f).coerceIn(0f, 1f)
                    state.rmsLevel = state.rmsLevel * 0.55f + rawRms * 0.45f

                    var bassSum = 0f
                    var midSum = 0f
                    var highSum = 0f
                    for (i in state.bands.indices) {
                        // analyzer.levels is in dBFS (-90..0); map (-58dB..-4dB) -> 0..1
                        val db = analyzer.levels[i]
                        val target = ((db + 58f) / 54f).coerceIn(0f, 1f).pow(1.25f)
                        val cur = state.bands[i]
                        val next = if (target > cur) cur + (target - cur) * 0.58f else cur * 0.84f
                        state.bands[i] = next
                        state.peakCaps[i] = if (next >= state.peakCaps[i]) next else max(0f, state.peakCaps[i] - 0.016f)

                        when {
                            i < 10 -> bassSum += next
                            i < 30 -> midSum += next
                            else -> highSum += next
                        }
                    }
                    state.bassEnergy = (bassSum / 10f).coerceIn(0f, 1f)
                    state.midEnergy = (midSum / 20f).coerceIn(0f, 1f)
                    state.highEnergy = (highSum / 18f).coerceIn(0f, 1f)
                } else {
                    var hwSignalPeak = 0f
                    for (i in fallbackFft.indices) {
                        if (fallbackFft[i] > hwSignalPeak) hwSignalPeak = fallbackFft[i]
                    }
                    val tSec = (frameNanos / 1_000_000_000.0).toFloat()
                    var bassSum = 0f
                    var midSum = 0f
                    var highSum = 0f
                    var waveEnergy = 0f
                    for (i in state.bands.indices) {
                        val target = if (hwSignalPeak > 0.01f) {
                            fallbackFft[i]
                        } else {
                            // Smooth rhythmic synthesis envelope when offload/permission blocks PCM tap
                            val norm = i.toFloat() / state.bandCount
                            val beat = (0.5f + 0.5f * kotlin.math.sin(tSec * 4.6f)).pow(2.4f)
                            val subWave = 0.5f + 0.5f * kotlin.math.sin(tSec * 3.1f + norm * 7.5f)
                            val shimmer = 0.5f + 0.5f * kotlin.math.cos(tSec * 5.7f - norm * 11.2f)
                            val bassTilt = (1f - norm * 0.52f).coerceAtLeast(0.28f)
                            ((beat * 0.48f + subWave * 0.32f + shimmer * 0.20f) * bassTilt * 0.72f)
                                .coerceIn(0.04f, 0.85f)
                        }
                        val cur = state.bands[i]
                        val next = if (target > cur) cur + (target - cur) * 0.48f else cur * 0.86f
                        state.bands[i] = next
                        state.peakCaps[i] = if (next >= state.peakCaps[i]) next else max(0f, state.peakCaps[i] - 0.014f)
                        when {
                            i < 10 -> bassSum += next
                            i < 30 -> midSum += next
                            else -> highSum += next
                        }
                    }
                    for (i in state.waveform.indices) {
                        val w = if (hwSignalPeak > 0.01f) {
                            fallbackWave[i]
                        } else {
                            val phase = (i.toFloat() / state.waveform.size) * 6.283185f
                            0.38f * kotlin.math.sin(phase * 2f + tSec * 6.2f) +
                                0.22f * kotlin.math.cos(phase * 5f - tSec * 4.1f)
                        }
                        state.waveform[i] = state.waveform[i] * 0.4f + w * 0.6f
                        waveEnergy += abs(state.waveform[i])
                    }
                    state.bassEnergy = (bassSum / 10f).coerceIn(0f, 1f)
                    state.midEnergy = (midSum / 20f).coerceIn(0f, 1f)
                    state.highEnergy = (highSum / 18f).coerceIn(0f, 1f)
                    state.rmsLevel = (waveEnergy / state.waveform.size).coerceIn(0f, 1f)
                }
                state.frameTick = frameNanos
            }
        }
    }

    return state
}
