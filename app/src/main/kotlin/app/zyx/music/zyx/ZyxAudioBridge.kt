/*
 * ZYX Music Player (2026)
 * Connects ZYX's visual features to the *real* audio path.
 *
 * The playback chain already runs every decoded frame through
 * app.zyx.music.audiodsp.CustomEqualizerAudioProcessor, which mirrors samples into
 * app.zyx.music.audiodsp.AudioTap while at least one listener is registered. ZYX registers a
 * listener only while a visual feature that needs audio is on screen, so listening costs
 * nothing when the visualizer is closed.
 */

package app.zyx.music.zyx

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import app.zyx.music.audiodsp.AudioTap
import app.zyx.music.zyx.visualizer.ZyxVisualizerSource
import kotlin.math.max

/** Live audio state published to all ZYX visuals on the Now Playing screen. */
data class ZyxAudioState(
    val energy: Float = 0f,
    val levels: FloatArray = FloatArray(0),
    val live: Boolean = false,
)

/**
 * Registers a [AudioTap] listener while [enabled] is true and publishes a smoothed energy value
 * plus the raw visualizer source. Call once, high in the player composition.
 */
@Composable
fun rememberZyxAudioBridge(enabled: Boolean, isPlaying: Boolean): ZyxAudioBridge {
    val bridge = remember { ZyxAudioBridge() }
    DisposableEffect(enabled) {
        if (enabled) AudioTap.listen()
        onDispose { if (enabled) AudioTap.stopListening() }
    }
    LaunchedEffect(enabled, isPlaying) {
        if (!enabled) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (now - last >= 33_000_000L) {
                    last = now
                    bridge.sample(isPlaying)
                }
            }
        }
    }
    return bridge
}

class ZyxAudioBridge internal constructor() {
    var energy by mutableFloatStateOf(0f)
        private set
    var live by mutableStateOf(false)
        private set
    var levels: FloatArray = FloatArray(24)
        private set

    private val readBuffer = FloatArray(2048)
    private val analyser = SimpleEnergyAnalyser(24)
    private var smoothed = 0f

    /** A source the ZYX visualizer can pull from; returns false when the tap is silent. */
    val source: ZyxVisualizerSource = ZyxVisualizerSource { outLevels, outWave ->
        if (outLevels.isEmpty()) {
            for (i in outWave.indices) outWave[i] = 0f
            false
        } else {
            val ok = readFrame(readBuffer, outWave)
            if (ok) {
                analyser.analyse(outWave, outWave.size, outLevels)
                ok
            } else false
        }
    }

    internal fun sample(isPlaying: Boolean) {
        if (!AudioTap.isLive) {
            // Decay gracefully when nothing is playing.
            smoothed *= 0.88f
            energy = smoothed
            live = false
            return
        }
        live = true
        val count = minOf(readBuffer.size, 1024)
        val ok = AudioTap.read(readBuffer, count)
        if (!ok) {
            smoothed *= 0.9f
            energy = smoothed
            return
        }
        var sum = 0.0
        var peak = 0.0
        for (i in 0 until count) {
            val v = readBuffer[i].toDouble()
            sum += v * v
            if (kotlin.math.abs(v) > peak) peak = kotlin.math.abs(v)
        }
        val rms = kotlin.math.sqrt(sum / count)
        val raw = (rms * 5.2).coerceIn(0.0, 1.0).toFloat() * 0.7f + (peak * 1.6).coerceIn(0.0, 1.0).toFloat() * 0.3f
        val target = if (isPlaying) raw else raw * 0.35f
        smoothed = if (target > smoothed) target else smoothed * 0.82f + target * 0.18f
        energy = smoothed.coerceIn(0f, 1f)
        analyser.analyse(readBuffer, count, levels)
    }
}

/** Cheap band split for hosts that only need a handful of levels (aura pulse, visualizer fallback). */
internal class SimpleEnergyAnalyser(private val bands: Int) {
    private val bandLevels = FloatArray(bands)
    private var carry = FloatArray(bands)

    fun analyse(samples: FloatArray, count: Int, out: FloatArray) {
        if (count <= 0) return
        // Average |sample| per band, then smooth. Bands are linear in sample index, which is
        // fine for a level display (the FFT analyser is used for real spectra).
        val per = max(1, count / bands)
        for (b in 0 until bands) {
            var acc = 0f
            val from = (b * per).coerceAtMost(count - 1)
            val to = ((b + 1) * per).coerceAtMost(count)
            if (to <= from) {
                bandLevels[b] = carry[b] * 0.9f
                continue
            }
            for (i in from until to) acc += kotlin.math.abs(samples[i])
            val v = (acc / (to - from) * 6f).coerceIn(0f, 1f)
            bandLevels[b] = if (v > bandLevels[b]) v else bandLevels[b] * 0.84f + v * 0.16f
            carry[b] = bandLevels[b]
        }
        for (b in 0 until bands) out[b] = bandLevels[b]
    }
}

/** Reads a whole chunk for the FFT analyser (AudioTap -> FloatArray). */
private fun readFrame(into: FloatArray, outBuffer: FloatArray): Boolean {
    val count = minOf(into.size, outBuffer.size)
    val ok = AudioTap.read(into, count)
    if (ok) {
        for (i in 0 until count) outBuffer[i] = into[i] * 2.4f
    }
    return ok
}
