/*
 * ZYX Music Player (2026)
 * Real-audio visualizer. Reads the live PCM tap that YumaPlayer already feeds through
 * moe.rukamori.archivetune.audiodsp.AudioTap (written from the audio processor chain), runs a
 * small radix-2 FFT, applies log-frequency smoothing and draws the result. No fake animation:
 * every bar is a function of the samples that are audibly playing right now.
 *
 * Inspired by the visualizer stages of SpatialFlow (Apache-2.0) and Nzik; the smoothing and
 * the display curve are ZYX's own.
 */

package app.zyx.music.zyx.visualizer

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.runtime.withFrameNanos
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

enum class ZyxVisualizerStyle(val label: String) {
    Bars("Bars"),
    MirroredBars("Mirrored bars"),
    Wave("Waveform"),
    Radial("Radial bloom"),
    Spectrum("Spectrum arc"),
}

@androidx.compose.runtime.Immutable
data class ZyxVisualizerConfig(
    val style: ZyxVisualizerStyle = ZyxVisualizerStyle.Bars,
    val barCount: Int = 48,
    val accent: Color = Color(0xFF7C5CFF),
    val secondary: Color = Color(0xFF4DE1FF),
    val lineWidthDp: Float = 2.5f,
    val smoothing: Float = 0.62f,
    val sensitivity: Float = 1.35f,
)

/** Frame data handed to the painter: normalised 0..1 levels plus the raw waveform. */
class ZyxVisualizerFrame(
    val levels: FloatArray,
    val wave: FloatArray,
    val level: Float,
)

/**
 * A source of audio frames. The app feeds this from `AudioTap`; tests can feed it synthetically.
 * Kept as an interface so the module never depends on the player.
 */
fun interface ZyxVisualizerSource {
    fun read(outLevels: FloatArray, outWave: FloatArray): Boolean
}

/** Real FFT analyser: pulls from a [ZyxVisualizerSource], keeps a smoothed spectrum. */
class ZyxSpectrumAnalyser(
    private val bandCount: Int,
    private val fftSize: Int = 2048,
    private val sampleRate: Int = 44_100,
) {
    private val window = FloatArray(fftSize) { i ->
        (0.5 - 0.5 * cos(2.0 * PI * i / (fftSize - 1))).toFloat()
    }
    private val re = FloatArray(fftSize)
    private val im = FloatArray(fftSize)
    private val raw = FloatArray(fftSize)
    private val spectrum = FloatArray(fftSize / 2)
    private val eased = FloatArray(bandCount) { 0f }
    private val peaks = FloatArray(bandCount) { 0f }
    private val bandEdges: IntArray = buildLogBands(bandCount, fftSize / 2, sampleRate)

    var lastLevel = 0f
        private set

    fun analyse(source: ZyxVisualizerSource, outLevels: FloatArray, outWave: FloatArray): Boolean {
        if (!source.read(outLevels, outWave)) return false
        val n = min(fftSize, outWave.size)
        for (i in 0 until fftSize) {
            raw[i] = if (i < n) outWave[i] else 0f
            re[i] = raw[i] * window[i]
            im[i] = 0f
        }
        fft(re, im)
        var energy = 0f
        for (i in 1 until fftSize / 2) {
            val mag = hypot(re[i].toDouble(), im[i].toDouble()).toFloat() / (fftSize / 2)
            spectrum[i] = 20f * log10(mag.coerceAtLeast(1e-7f))
            energy += mag * mag
        }
        lastLevel = sqrt(energy / (fftSize / 2)).coerceIn(0f, 1f)
        for (b in 0 until bandCount) {
            val from = bandEdges[b]
            val to = max(bandEdges[b + 1], from + 1)
            var sum = 0f
            var peak = -120f
            for (k in from until to) {
                val db = max(spectrum[k], -100f)
                sum += db
                if (db > peak) peak = db
            }
            val avgDb = sum / (to - from)
            // -78 dB .. 0 dB mapped to 0..1, blended with the band peak for punch.
            val avg = ((avgDb + 78f) / 78f).coerceIn(0f, 1f)
            val pk = ((peak + 78f) / 78f).coerceIn(0f, 1f)
            val value = (avg * 0.55f + pk * 0.45f).coerceIn(0f, 1f)
            val prev = eased[b]
            eased[b] = if (value > prev) value else prev * 0.86f + value * 0.14f
            if (eased[b] > peaks[b]) peaks[b] = eased[b] else peaks[b] = max(eased[b], peaks[b] - 0.006f)
            outLevels[b] = eased[b]
        }
        return true
    }

    fun peakAt(index: Int): Float = peaks.getOrElse(index) { 0f }

    private fun buildLogBands(bands: Int, bins: Int, rate: Int): IntArray {
        val out = IntArray(bands + 1)
        val minHz = 40f
        val maxHz = min(16_000f, rate / 2f)
        val logMin = ln(minHz.toDouble())
        val logMax = ln(maxHz.toDouble())
        for (i in 0..bands) {
            val hz = kotlin.math.exp(logMin + (logMax - logMin) * i / bands)
            out[i] = ((hz / (rate / 2f)) * bins).toInt().coerceIn(1, bins - 1)
        }
        out[0] = 1
        return out
    }

    private fun fft(real: FloatArray, imag: FloatArray) {
        val n = real.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j or bit
            if (i < j) {
                val tr = real[i]; real[i] = real[j]; real[j] = tr
                val ti = imag[i]; imag[i] = imag[j]; imag[j] = ti
            }
        }
        var len = 2
        while (len <= n) {
            val angle = -2.0 * PI / len
            val wRe = cos(angle).toFloat()
            val wIm = sin(angle).toFloat()
            var i = 0
            while (i < n) {
                var curRe = 1f
                var curIm = 0f
                for (k in 0 until len / 2) {
                    val uRe = real[i + k]
                    val uIm = imag[i + k]
                    val vRe = real[i + k + len / 2] * curRe - imag[i + k + len / 2] * curIm
                    val vIm = real[i + k + len / 2] * curIm + imag[i + k + len / 2] * curRe
                    real[i + k] = uRe + vRe
                    imag[i + k] = uIm + vIm
                    real[i + k + len / 2] = uRe - vRe
                    imag[i + k + len / 2] = uIm - vIm
                    val nextRe = curRe * wRe - curIm * wIm
                    curIm = curRe * wIm + curIm * wRe
                    curRe = nextRe
                }
                i += len
            }
            len = len shl 1
        }
    }
}

/**
 * Draws the visualizer. [source] may be null: then only the cached levels are drawn
 * (e.g. while paused, which freezes the last frame instead of collapsing to zero).
 */
@Composable
fun ZyxVisualizer(
    modifier: Modifier = Modifier,
    config: ZyxVisualizerConfig = ZyxVisualizerConfig(),
    source: ZyxVisualizerSource? = null,
    active: Boolean = true,
) {
    val bands = config.barCount.coerceIn(8, 128)
    val analyser = remember(bands) { ZyxSpectrumAnalyser(bands) }
    val levels = remember(bands) { FloatArray(bands) }
    val wave = remember { FloatArray(2048) }
    var frameTick by remember { mutableLongStateOf(0L) }
    val frame = remember(bands) { ZyxVisualizerFrame(levels, wave, 0f) }

    LaunchedEffect(source, active, bands) {
        if (!active || source == null) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (now - last >= 16_000_000L) {
                    last = now
                    if (analyser.analyse(source, levels, wave)) {
                        frameTick = now
                    }
                }
            }
        }
    }

    Canvas(modifier = modifier) {
        @Suppress("UNUSED_EXPRESSION") frameTick
        @Suppress("UNUSED_EXPRESSION") frame
        drawVisualizer(config, levels, wave, analyser, active)
    }
}

private fun DrawScope.drawVisualizer(
    config: ZyxVisualizerConfig,
    levels: FloatArray,
    wave: FloatArray,
    analyser: ZyxSpectrumAnalyser,
    active: Boolean,
) {
    val w = size.width
    val h = size.height
    if (w < 4f || h < 4f) return
    val n = levels.size
    val sens = config.sensitivity.coerceIn(0.3f, 3f)
    when (config.style) {
        ZyxVisualizerStyle.Bars -> {
            val gap = w / n * 0.28f
            val bw = (w - gap * (n - 1)) / n
            for (i in 0 until n) {
                val v = (levels[i] * sens).coerceIn(0f, 1f)
                val bh = max(2f, v * h * 0.92f)
                val x = i * (bw + gap)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(config.secondary, config.accent),
                        startY = h,
                        endY = h - bh,
                    ),
                    topLeft = Offset(x, h - bh),
                    size = Size(bw, bh),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(bw / 2f),
                )
                val peakY = h - (analyser.peakAt(i).coerceIn(0f, 1f) * sens).coerceIn(0f, 1f) * h * 0.92f
                drawLine(
                    color = config.secondary.copy(alpha = 0.75f),
                    start = Offset(x, peakY),
                    end = Offset(x + bw, peakY),
                    strokeWidth = 1.6f,
                )
            }
        }

        ZyxVisualizerStyle.MirroredBars -> {
            val gap = w / n * 0.22f
            val bw = (w - gap * (n - 1)) / n
            val mid = h / 2f
            for (i in 0 until n) {
                val v = (levels[i] * sens).coerceIn(0f, 1f)
                val bh = max(2f, v * mid * 0.95f)
                val x = i * (bw + gap)
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(config.accent, config.secondary)),
                    topLeft = Offset(x, mid - bh),
                    size = Size(bw, bh * 2f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(bw / 2f),
                )
            }
        }

        ZyxVisualizerStyle.Wave -> {
            val count = min(wave.size, 1024)
            var prev = Offset(0f, h / 2f)
            for (i in 1 until count) {
                val x = w * i / (count - 1)
                val y = h / 2f + wave[i].coerceIn(-1f, 1f) * h * 0.42f * sens
                val cur = Offset(x, y)
                drawLine(
                    brush = Brush.horizontalGradient(listOf(config.accent, config.secondary)),
                    start = prev,
                    end = cur,
                    strokeWidth = config.lineWidthDp * density,
                )
                prev = cur
            }
        }

        ZyxVisualizerStyle.Radial -> {
            val cx = w / 2f
            val cy = h / 2f
            val base = min(w, h) * 0.18f
            val radius = base * (1f + levels.average().toFloat() * sens * 0.5f)
            drawCircle(
                color = config.accent.copy(alpha = 0.12f),
                radius = radius,
                center = Offset(cx, cy),
                style = Stroke(width = 2f * density),
            )
            for (i in 0 until n) {
                val angle = 2.0 * PI * i / n
                val v = (levels[i] * sens).coerceIn(0f, 1f)
                val len = base * (0.25f + v * 1.25f)
                val x1 = cx + cos(angle).toFloat() * radius
                val y1 = cy + sin(angle).toFloat() * radius
                val x2 = cx + cos(angle).toFloat() * (radius + len)
                val y2 = cy + sin(angle).toFloat() * (radius + len)
                drawLine(
                    color = if (i % 3 == 0) config.secondary else config.accent,
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = 2.2f * density,
                )
            }
        }

        ZyxVisualizerStyle.Spectrum -> {
            // An arc spectrum rising from the bottom edge.
            val cx = w / 2f
            val cy = h * 1.02f
            val r = min(w, h) * 0.82f
            for (i in 0 until n) {
                val v = (levels[i] * sens).coerceIn(0f, 1f)
                val angle = 200.0 + 140.0 * i / (n - 1)
                val rad = angle * PI / 180.0
                val len = v * r * 0.55f
                val x1 = cx + cos(rad).toFloat() * r
                val y1 = cy + sin(rad).toFloat() * r
                val x2 = cx + cos(rad).toFloat() * (r + len)
                val y2 = cy + sin(rad).toFloat() * (r + len)
                drawLine(
                    brush = Brush.linearGradient(listOf(config.accent, config.secondary), start = Offset(x1, y1), end = Offset(x2, y2)),
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = 2.4f * density,
                )
            }
            drawCircle(color = config.accent.copy(alpha = if (active) 0.22f else 0.10f), radius = r * 0.06f, center = Offset(cx, cy - r * 0.85f))
        }
    }
}

/** A tiny pulsing orb used as a placeholder when no audio session is available yet. */
@Composable
fun ZyxBeatOrb(
    modifier: Modifier = Modifier,
    level: Float = 0f,
    accent: Color = Color(0xFF7C5CFF),
    frame: Long = 0L,
) {
    Canvas(modifier) {
        frame
        val r = min(size.width, size.height) * 0.28f * (1f + level.coerceIn(0f, 1f) * 0.35f)
        drawCircle(accent.copy(alpha = 0.10f), r * 2.2f, Offset(size.width / 2f, size.height / 2f))
        drawCircle(accent.copy(alpha = 0.25f), r * 1.4f, Offset(size.width / 2f, size.height / 2f))
        rotate(level * 180f, Offset(size.width / 2f, size.height / 2f)) {
            drawCircle(
                brush = Brush.sweepGradient(listOf(accent, Color.White, accent)),
                radius = r,
                center = Offset(size.width / 2f, size.height / 2f),
                style = Stroke(width = 2.5f),
            )
        }
    }
}
