/*
 * ZYX Aura (2026)
 * The "aura" layer from the BitChord aura fork, reimagined for ZYX: concentric, slowly rotating
 * gradient rings behind the cover art, plus an album-colour aura that blooms with the music.
 * Drawn natively with Compose Canvas; it reacts to real playback energy supplied by the host.
 */

package app.zyx.music.zyx.aura

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Immutable
data class ZyxAuraConfig(
    val enabled: Boolean = true,
    val intensity: Float = 0.85f,
    val ringCount: Int = 3,
    val rotateSpeed: Float = 0.22f,
    val pulseWithMusic: Boolean = true,
    val accent: Color = Color(0xFF8B5CF6),
    val secondary: Color = Color(0xFF22D3EE),
)

/**
 * Places an aura behind [content]. The aura's radius follows the smallest dimension so it works
 * on a compact player and on the full Now Playing stage.
 */
@Composable
fun ZyxAuraContainer(
    config: ZyxAuraConfig,
    modifier: Modifier = Modifier,
    energy: Float = 0f,
    isPlaying: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (!config.enabled) {
        Box(modifier) { content() }
        return
    }
    var clock by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var start = -1L
        while (true) {
            withFrameNanos { nanos ->
                if (start < 0L) start = nanos
                clock = (nanos - start) / 1_000_000_000f
            }
        }
    }
    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            drawAura(config, clock, energy)
        }
        content()
    }
}

private fun DrawScope.drawAura(config: ZyxAuraConfig, t: Float, energy: Float) {
    val w = size.width
    val h = size.height
    if (w < 4f || h < 4f) return
    val cx = w / 2f
    val cy = h / 2f
    val base = min(w, h) * 0.30f
    val boost = if (config.pulseWithMusic) 1f + energy.coerceIn(0f, 1f) * 0.22f else 1f
    val intensity = config.intensity.coerceIn(0f, 1f)

    // Central bloom.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                config.accent.copy(alpha = 0.26f * intensity * boost),
                config.secondary.copy(alpha = 0.12f * intensity),
                Color.Transparent,
            ),
            center = Offset(cx, cy),
            radius = base * 2.4f * boost,
        ),
        radius = base * 2.4f * boost,
        center = Offset(cx, cy),
    )

    // Rotating gradient rings.
    for (ring in 0 until config.ringCount) {
        val r = base * (0.9f + ring * 0.42f) * boost
        val spin = (t * config.rotateSpeed * (if (ring % 2 == 0) 1f else -0.7f) + ring * 31f) * 57.29578f
        val alpha = (0.30f - ring * 0.07f) * intensity
        rotate(spin, Offset(cx, cy)) {
            // A ring drawn as a sweep of short arcs: no shader allocation, cheap on GPU.
            drawCircle(
                color = config.accent.copy(alpha = alpha),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 2.2f + ring * 0.8f),
            )
            drawArc(
                color = config.secondary.copy(alpha = alpha * 1.4f),
                startAngle = spin % 360f,
                sweepAngle = 96f + ring * 18f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                style = Stroke(width = 3.2f + ring * 0.9f),
            )
        }
    }

    // Orbiting sparks (aura motes).
    val motes = 9
    for (i in 0 until motes) {
        val angle = 2.0 * PI * i / motes + t * 0.18
        val rr = base * (1.55f + 0.18f * sin(t * 0.5f + i))
        val x = cx + cos(angle).toFloat() * rr
        val y = cy + sin(angle).toFloat() * rr * 0.72f
        drawCircle(
            color = if (i % 2 == 0) config.accent else config.secondary,
            radius = 1.8f + (i % 3),
            center = Offset(x, y),
            alpha = 0.5f * intensity,
        )
    }
}
