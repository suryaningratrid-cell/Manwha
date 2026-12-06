/*
 * ZYX Music Player (2026)
 * Nzik visualizer stage — the "living ink" look: a liquid ribbon that folds around the beat,
 * a mirrored spectrum bloom and a starfield of spectrum dots. Everything is driven by the real
 * PCM tap + FFT from ZyxSpectrumAnalyser; nothing here is a canned animation.
 *
 * Design credit: Nzik visualizer (referenced by the ZYX brief) and the spatial stage of
 * SpatialFlow (Apache-2.0, https://github.com/MythicalSHUB/SpatialFlow) for the orbit maths.
 * Implementation is ZYX's own; no upstream code copied.
 */

package app.zyx.music.zyx.visualizer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.draw.drawBehind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** The Nzik flavour of the visualizer stage. */
enum class ZyxNzikStyle(val label: String) {
    InkFlow("Nzik ink flow"),
    LiquidRibbon("Liquid ribbon"),
    Bloom("Spectral bloom"),
    Orbit("Orbital dots"),
}

/**
 * Nzik renderer: pulls frames from the same analyser used by [ZyxVisualizer] and paints them as
 * flowing bands instead of discrete bars.
 */
@Composable
fun ZyxNzikVisualizer(
    modifier: Modifier = Modifier,
    style: ZyxNzikStyle = ZyxNzikStyle.InkFlow,
    accent: Color = Color(0xFF7C5CFF),
    secondary: Color = Color(0xFF4DE1FF),
    source: ZyxVisualizerSource? = null,
    active: Boolean = true,
    bandCount: Int = 64,
    sensitivity: Float = 1.25f,
) {
    val bands = bandCount.coerceIn(16, 128)
    val analyser = remember(bands) { ZyxSpectrumAnalyser(bands) }
    val levels = remember(bands) { FloatArray(bands) }
    val wave = remember { FloatArray(2048) }
    var tick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(source, active, bands) {
        if (!active || source == null) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (now - last >= 16_000_000L) {
                    last = now
                    if (analyser.analyse(source, levels, wave)) tick = now
                }
            }
        }
    }

    Canvas(modifier) {
        @Suppress("UNUSED_EXPRESSION") tick
        val sens = sensitivity.coerceIn(0.3f, 3f)
        when (style) {
            ZyxNzikStyle.InkFlow -> drawInkFlow(levels, wave, accent, secondary, sens, tick)
            ZyxNzikStyle.LiquidRibbon -> drawLiquidRibbon(levels, accent, secondary, sens, tick)
            ZyxNzikStyle.Bloom -> drawBloom(levels, analyser, accent, secondary, sens, tick)
            ZyxNzikStyle.Orbit -> drawOrbit(levels, accent, secondary, sens, tick)
        }
    }
}

/** Two counter-flowing ribbons: the low half of the spectrum goes up, the high half down. */
private fun DrawScope.drawInkFlow(
    levels: FloatArray,
    wave: FloatArray,
    accent: Color,
    secondary: Color,
    sens: Float,
    tick: Long,
) {
    val w = size.width
    val h = size.height
    val n = levels.size
    if (w < 8f || h < 8f) return
    val time = (tick % 1_000_000_000L) / 1_000_000_000.0
    val ribbons = 3
    for (r in 0 until ribbons) {
        val path = Path()
        val dir = if (r % 2 == 0) 1f else -1f
        val phase = time * (0.35 + r * 0.12) * dir
        val baseY = h * (0.36f + r * 0.14f)
        var first = true
        val steps = 96
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val bandIdx = ((t * (n - 1)) + (sin((t * 6f + phase.toFloat()) * PI.toFloat()) * 2f)).toInt().coerceIn(0, n - 1)
            val level = (levels[bandIdx] * sens).coerceIn(0f, 1f)
            val amp = h * 0.13f * level * (0.55f + 0.45f * sin((t * 9f - phase.toFloat() * 2f) * PI.toFloat()))
            val y = baseY + amp * dir - r * h * 0.012f
            val x = t * w
            if (first) {
                path.moveTo(x, y)
                first = false
            } else {
                path.lineTo(x, y)
            }
        }
        val brush = Brush.horizontalGradient(
            listOf(
                accent.copy(alpha = 0.05f + 0.06f * r),
                (if (r % 2 == 0) accent else secondary).copy(alpha = 0.42f - 0.08f * r),
                accent.copy(alpha = 0.05f + 0.06f * r),
            ),
        )
        drawPath(path, brush = brush, style = Stroke(width = (2.4f - r * 0.4f) * density))
    }
    // Sparse ink droplets riding the waveform.
    val step = max(1, wave.size / 220)
    var i = 0
    while (i < wave.size) {
        val v = wave[i]
        if (v > 0.14f) {
            val x = w * (i.toFloat() / wave.size)
            val y = h * 0.68f + v * h * 0.16f
            drawCircle(
                color = secondary.copy(alpha = min(0.55f, v * 1.4f)),
                radius = 1.2f + v * 2.6f,
                center = Offset(x, y),
            )
        }
        i += step
    }
}

/** One thick ribbon whose thickness is the spectrum and whose colour sweeps with the beat. */
private fun DrawScope.drawLiquidRibbon(
    levels: FloatArray,
    accent: Color,
    secondary: Color,
    sens: Float,
    tick: Long,
) {
    val w = size.width
    val h = size.height
    val n = levels.size
    if (w < 8f || h < 8f) return
    val time = (tick % 1_000_000_000L) / 1_000_000_000.0
    for (layer in 0 until 2) {
        val path = Path()
        val steps = 110
        val midY = h * (0.5f - layer * 0.06f)
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val bandIdx = (t * (n - 1)).toInt().coerceIn(0, n - 1)
            val level = (levels[bandIdx] * sens).coerceIn(0f, 1f)
            val sway = sin(t * 3.1f + time.toFloat() * 0.4f + layer * 0.7f).toFloat() * PI.toFloat() * h * 0.05f
            val y = midY + sway + (level - 0.4f) * h * 0.22f
            if (i == 0) path.moveTo(0f, y) else path.lineTo(t * w, y)
        }
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                listOf(accent.copy(alpha = 0.55f), secondary.copy(alpha = 0.75f), accent.copy(alpha = 0.55f)),
            ),
            style = Stroke(width = (6f - layer * 2f) * density),
        )
    }
    val avg = levels.average().toFloat().coerceIn(0f, 1f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(accent.copy(alpha = 0.18f + avg * 0.2f), Color.Transparent),
            center = Offset(w / 2f, h / 2f),
            radius = min(w, h) * (0.34f + avg * 0.16f),
        ),
        radius = min(w, h) * (0.34f + avg * 0.16f),
        center = Offset(w / 2f, h / 2f),
    )
}

/** Mirror bloom: a symmetric petal fan that opens with the low band and sparkles with the highs. */
private fun DrawScope.drawBloom(
    levels: FloatArray,
    analyser: ZyxSpectrumAnalyser,
    accent: Color,
    secondary: Color,
    sens: Float,
    tick: Long,
) {
    val w = size.width
    val h = size.height
    val n = levels.size
    if (w < 8f || h < 8f) return
    val cx = w / 2f
    val cy = h * 0.52f
    val base = min(w, h) * 0.14f
    val time = (tick % 1_000_000_000L) / 1_000_000_000.0
    val petals = n
    for (i in 0 until petals) {
        val v = (levels[i] * sens).coerceIn(0f, 1f)
        for (mirror in 0..1) {
            val angleDeg = 90.0 + (if (mirror == 0) 1 else -1) * (i * 180.0 / petals)
            val rad = angleDeg * PI / 180.0
            val len = base * 0.6f + v * base * 2.1f
            val x1 = cx + cos(rad).toFloat() * base * 0.35f
            val y1 = cy + sin(rad).toFloat() * base * 0.35f
            val x2 = cx + cos(rad).toFloat() * (base * 0.35f + len)
            val y2 = cy + sin(rad).toFloat() * (base * 0.35f + len)
            drawLine(
                brush = Brush.linearGradient(
                    listOf(secondary.copy(alpha = 0.75f), accent.copy(alpha = 0.25f)),
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                ),
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = (1.6f + v * 2.4f) * density,
            )
            val peak = analyser.peakAt(i)
            if (peak > 0.42f) {
                drawCircle(
                    color = Color.White.copy(alpha = (peak - 0.42f) * 0.9f),
                    radius = 1.6f * density,
                    center = Offset(x2, y2),
                )
            }
        }
    }
    rotate((time * 14f).toFloat(), Offset(cx, cy)) {
        drawCircle(
            color = accent.copy(alpha = 0.16f),
            radius = base * (0.9f + levels.average().toFloat() * sens * 0.5f),
            center = Offset(cx, cy),
            style = Stroke(width = 1.4f * density),
        )
    }
}

/** Orbital dots: bands orbit the centre at radii set by frequency, the loudest ones trail light. */
private fun DrawScope.drawOrbit(
    levels: FloatArray,
    accent: Color,
    secondary: Color,
    sens: Float,
    tick: Long,
) {
    val w = size.width
    val h = size.height
    val n = levels.size
    if (w < 8f || h < 8f) return
    val cx = w / 2f
    val cy = h / 2f
    val time = (tick % 1_000_000_000L) / 1_000_000_000.0
    val maxR = min(w, h) * 0.46f
    for (i in 0 until n) {
        val v = (levels[i] * sens).coerceIn(0f, 1f)
        val radius = maxR * (0.18f + 0.82f * i / n)
        val speed = 0.25f + i * 0.006f
        val angle = (time * speed + i * 0.19) * 2 * PI
        val x = cx + cos(angle).toFloat() * radius
        val y = cy + sin(angle).toFloat() * radius
        val dot = 1.2f + v * 4.6f
        drawCircle(
            color = if (i % 4 == 0) secondary.copy(alpha = 0.85f) else accent.copy(alpha = 0.7f),
            radius = dot * density,
            center = Offset(x, y),
        )
        if (v > 0.35f) {
            drawCircle(
                color = accent.copy(alpha = v * 0.18f),
                radius = dot * 3.2f * density,
                center = Offset(x, y),
            )
        }
    }
    drawCircle(
        color = secondary.copy(alpha = 0.10f + levels.average().toFloat() * 0.2f),
        radius = maxR * 0.16f,
        center = Offset(cx, cy),
    )
}

/**
 * Spatial ring stage (SpatialFlow-inspired, Apache-2.0): concentric rings that rotate at
 * different speeds, with frequency spokes pinned to the surround field.
 */
@Composable
fun ZyxSpatialVisualizer(
    modifier: Modifier = Modifier,
    accent: Color = Color(0xFF8B5CF6),
    secondary: Color = Color(0xFF22D3EE),
    source: ZyxVisualizerSource? = null,
    active: Boolean = true,
    ringCount: Int = 4,
    sensitivity: Float = 1.3f,
) {
    val bands = 48
    val analyser = remember(bands) { ZyxSpectrumAnalyser(bands) }
    val levels = remember(bands) { FloatArray(bands) }
    val wave = remember { FloatArray(2048) }
    var tick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(source, active) {
        if (!active || source == null) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (now - last >= 16_000_000L) {
                    last = now
                    if (analyser.analyse(source, levels, wave)) tick = now
                }
            }
        }
    }

    Canvas(modifier) {
        @Suppress("UNUSED_EXPRESSION") tick
        val w = size.width
        val h = size.height
        if (w < 8f || h < 8f) return@Canvas
        val cx = w / 2f
        val cy = h / 2f
        val time = (tick % 1_000_000_000L) / 1_000_000_000.0
        val sens = sensitivity.coerceIn(0.3f, 3f)
        val maxR = min(w, h) * 0.48f
        val energy = levels.average().toFloat().coerceIn(0f, 1f)
        for (ring in 0 until ringCount) {
            val frac = (ring + 1f) / ringCount
            val radius = maxR * frac * (0.86f + energy * sens * 0.22f)
            val speed = (0.1f + ring * 0.07f) * (if (ring % 2 == 0) 1f else -1f)
            rotate((time * speed * 360.0).toFloat(), Offset(cx, cy)) {
                drawCircle(
                    color = (if (ring % 2 == 0) accent else secondary).copy(alpha = 0.35f - ring * 0.05f),
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = (2.2f - ring * 0.35f) * density),
                )
                // Spokes: the 8 surround directions, length follows the matching band.
                for (s in 0 until 8) {
                    val idx = (s * bands / 8).coerceIn(0, bands - 1)
                    val v = (levels[idx] * sens).coerceIn(0f, 1f)
                    val a = s * PI / 4
                    val x1 = cx + cos(a).toFloat() * radius
                    val y1 = cy + sin(a).toFloat() * radius
                    val x2 = cx + cos(a).toFloat() * (radius + v * maxR * 0.18f)
                    val y2 = cy + sin(a).toFloat() * (radius + v * maxR * 0.18f)
                    drawLine(
                        color = secondary.copy(alpha = 0.45f + v * 0.4f),
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = 1.6f * density,
                    )
                }
            }
        }
        drawCircle(
            brush = Brush.radialGradient(
                listOf(accent.copy(alpha = 0.20f + energy * 0.25f), Color.Transparent),
                center = Offset(cx, cy),
                radius = maxR * 0.5f,
            ),
            radius = maxR * 0.5f,
            center = Offset(cx, cy),
        )
    }
}

/** Small card used by the ZYX Studio previews: the stage plus a rounded glass frame. */
@Composable
fun ZyxVisualizerPreviewCard(
    style: ZyxNzikStyle,
    accent: Color,
    secondary: Color,
    modifier: Modifier = Modifier,
    active: Boolean = true,
) {
    Box(
        modifier = modifier.drawBehind {
            drawRoundRect(color = accent.copy(alpha = 0.06f), cornerRadius = CornerRadius(16f * density))
            drawRoundRect(
                color = accent.copy(alpha = 0.22f),
                cornerRadius = CornerRadius(16f * density),
                style = Stroke(width = 1.2f * density),
            )
        },
    ) {
        ZyxNzikVisualizer(
            modifier = Modifier.matchParentSize(),
            style = style,
            accent = accent,
            secondary = secondary,
            active = active,
        )
    }
}
