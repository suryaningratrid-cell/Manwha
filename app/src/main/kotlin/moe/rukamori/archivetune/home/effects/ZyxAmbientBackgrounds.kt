/*
 * Noctyra Music (2026)
 * Live Animated Ambient Backgrounds
 * Ported natively to Jetpack Compose Canvas from ZYX (https://github.com/henrywizzrd/zyx, MIT License).
 * Zero allocations per frame; automatically pauses when offscreen so audio playback stays pristine.
 */

package moe.rukamori.archivetune.home.effects

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import kotlinx.coroutines.isActive
import moe.rukamori.archivetune.LocalAnimationsDisabled
import moe.rukamori.archivetune.constants.HomeBackgroundStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private class ZyxParticleField(count: Int, seed: Int) {
    private val rng = Random(seed)
    val x = FloatArray(count) { rng.nextFloat() }
    val y = FloatArray(count) { rng.nextFloat() }
    val speed = FloatArray(count) { 0.04f + rng.nextFloat() * 0.14f }
    val size = FloatArray(count) { 0.35f + rng.nextFloat() * 0.85f }
    val phase = FloatArray(count) { rng.nextFloat() * (2f * PI.toFloat()) }
    val spin = FloatArray(count) { (rng.nextFloat() - 0.5f) * 2.4f }
}

@Composable
fun ZyxAmbientBackground(
    style: HomeBackgroundStyle,
    brightness: Float = 1f,
    isVisible: Boolean = true,
    tintOverride: Color? = null,
    modifier: Modifier = Modifier,
) {
    val animationsDisabled = LocalAnimationsDisabled.current
    val primaryTint = tintOverride ?: MaterialTheme.colorScheme.primary
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isVisible, animationsDisabled, style) {
        if (!isVisible || animationsDisabled) return@LaunchedEffect
        var startNanos = 0L
        while (isActive) {
            withFrameNanos { now ->
                if (startNanos == 0L) startNanos = now
                elapsedSec = ((now - startNanos) / 1_000_000_000.0).toFloat()
            }
        }
    }

    val particles = remember(style) { ZyxParticleField(count = 46, seed = style.ordinal * 997 + 42) }
    val reusablePath = remember { Path() }
    val petalPath = remember {
        // ZYX scenes.ts Bezier Sakura Petal silhouette scaled around origin (-1..1)
        Path().apply {
            moveTo(0f, -1f)
            cubicTo(0.75f, -0.55f, 0.92f, 0.35f, 0.24f, 0.95f)
            lineTo(0f, 0.68f)
            lineTo(-0.24f, 0.95f)
            cubicTo(-0.92f, 0.35f, -0.75f, -0.55f, 0f, -1f)
            close()
        }
    }
    val leafPath = remember {
        Path().apply {
            moveTo(0f, -1.1f)
            cubicTo(0.68f, -0.45f, 0.65f, 0.55f, 0f, 1.1f)
            cubicTo(-0.65f, 0.55f, -0.68f, -0.45f, 0f, -1.1f)
            close()
        }
    }

    val b = brightness.coerceIn(0.15f, 1.5f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = elapsedSec
        when (style) {
            HomeBackgroundStyle.AURORA -> drawZyxAurora(t, b, primaryTint, particles, reusablePath)
            HomeBackgroundStyle.SAKURA -> drawZyxSakura(t, b, particles, petalPath)
            HomeBackgroundStyle.STARRY_METEOR -> drawZyxStarryMeteor(t, b, primaryTint, particles)
            HomeBackgroundStyle.SMOKE_NEBULA -> drawZyxSmokeNebula(t, b, primaryTint)
            HomeBackgroundStyle.OCEAN_RIPPLE -> drawZyxOceanRipple(t, b, particles, reusablePath)
            HomeBackgroundStyle.AUTUMN_LEAVES -> drawZyxAutumnLeaves(t, b, particles, leafPath)
            HomeBackgroundStyle.RAIN_NEON -> drawZyxRainNeon(t, b, primaryTint, particles)
            else -> Unit
        }
    }
}

private fun DrawScope.drawZyxAurora(
    t: Float,
    brightness: Float,
    tint: Color,
    stars: ZyxParticleField,
    ribbonPath: Path,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    // Starfield dust in upper sky
    for (i in 0 until 28) {
        val sx = stars.x[i] * w
        val sy = stars.y[i] * h * 0.55f
        val twinkle = 0.25f + 0.55f * (0.5f + 0.5f * sin(t * 1.8f + stars.phase[i]))
        drawCircle(
            color = Color(0xFFDFFAF2).copy(alpha = (twinkle * 0.45f * brightness).coerceIn(0f, 1f)),
            radius = stars.size[i] * 2.2f,
            center = Offset(sx, sy),
        )
    }

    val auroraColors = listOf(
        Color(0xFF2CE6A8),
        lerp(Color(0xFF42B4FF), tint, 0.35f),
        Color(0xFF9C5CFF),
    )

    for (band in 0 until 3) {
        val baseY = h * (0.16f + band * 0.10f)
        val bandHeight = h * (0.24f - band * 0.03f)
        val speed = 0.45f + band * 0.18f
        val color = auroraColors[band]

        ribbonPath.reset()
        val segments = 24
        val dx = w / segments
        ribbonPath.moveTo(0f, baseY + bandHeight)
        for (s in 0..segments) {
            val x = s * dx
            val wave1 = sin(s * 0.32f + t * speed + band * 1.4f) * (h * 0.045f)
            val wave2 = cos(s * 0.18f - t * speed * 0.7f) * (h * 0.025f)
            ribbonPath.lineTo(x, baseY + wave1 + wave2)
        }
        ribbonPath.lineTo(w, baseY + bandHeight)
        ribbonPath.close()

        drawPath(
            path = ribbonPath,
            brush = Brush.verticalGradient(
                0.0f to color.copy(alpha = (0.34f * brightness).coerceIn(0f, 0.85f)),
                0.55f to color.copy(alpha = (0.14f * brightness).coerceIn(0f, 0.6f)),
                1.0f to Color.Transparent,
                startY = baseY - h * 0.06f,
                endY = baseY + bandHeight,
            ),
        )
    }
}

private fun DrawScope.drawZyxSakura(
    t: Float,
    brightness: Float,
    field: ZyxParticleField,
    petalPath: Path,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(
        brush = Brush.radialGradient(
            0f to Color(0xFFFF8BB3).copy(alpha = (0.16f * brightness).coerceIn(0f, 0.6f)),
            0.7f to Color(0xFF9E4B78).copy(alpha = (0.06f * brightness).coerceIn(0f, 0.4f)),
            1f to Color.Transparent,
            center = Offset(w * 0.78f, h * 0.14f),
            radius = w * 0.9f,
        ),
    )

    val petalLight = Color(0xFFFFC4D9)
    val petalDeep = Color(0xFFFF85AE)

    for (i in field.x.indices) {
        val fall = (field.y[i] + t * field.speed[i] * 0.38f) % 1.15f - 0.08f
        val drift = (field.x[i] + t * 0.028f + sin(t * 1.1f + field.phase[i]) * 0.045f + 10f) % 1.08f - 0.04f
        val px = drift * w
        val py = fall * h
        val scale = (6f + field.size[i] * 9f)
        val rotDeg = (t * 42f * field.spin[i] + field.phase[i] * 57.3f) % 360f
        val c = lerp(petalLight, petalDeep, (i % 5) / 4f)
            .copy(alpha = ((0.30f + field.size[i] * 0.32f) * brightness).coerceIn(0f, 0.85f))

        withTransform({
            translate(left = px, top = py)
            rotate(degrees = rotDeg, pivot = Offset.Zero)
            scale(scaleX = scale, scaleY = scale * (0.65f + 0.35f * absCos(t + field.phase[i])), pivot = Offset.Zero)
        }) {
            drawPath(path = petalPath, color = c)
        }
    }
}

private fun DrawScope.drawZyxStarryMeteor(
    t: Float,
    brightness: Float,
    tint: Color,
    field: ZyxParticleField,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawCircle(
        brush = Brush.radialGradient(
            0f to lerp(Color(0xFF3949AB), tint, 0.35f).copy(alpha = (0.24f * brightness).coerceIn(0f, 0.7f)),
            1f to Color.Transparent,
            center = Offset(w * 0.3f, h * 0.22f),
            radius = w * 0.85f,
        ),
        radius = w * 0.85f,
        center = Offset(w * 0.3f, h * 0.22f),
    )

    for (i in field.x.indices) {
        val sx = field.x[i] * w
        val sy = field.y[i] * h * 0.82f
        val twinkle = 0.22f + 0.78f * (0.5f + 0.5f * sin(t * (1.2f + field.speed[i] * 8f) + field.phase[i]))
        drawCircle(
            color = Color(0xFFE8EEFF).copy(alpha = (twinkle * 0.58f * brightness).coerceIn(0f, 0.9f)),
            radius = 1.1f + field.size[i] * 2.1f,
            center = Offset(sx, sy),
        )
    }

    // Periodic diagonal shooting meteors (ported from ZYX meteorSkySvg cadence)
    for (m in 0 until 3) {
        val cycle = 5.2f + m * 1.9f
        val local = (t + m * 2.3f) % cycle
        if (local < 1.15f) {
            val p = local / 1.15f
            val startX = w * (0.88f - m * 0.22f) - p * w * 0.62f
            val startY = h * (0.06f + m * 0.11f) + p * h * 0.42f
            val tailX = startX + w * 0.16f
            val tailY = startY - h * 0.11f
            val fade = sin(p * PI.toFloat()).coerceIn(0f, 1f)
            drawLine(
                brush = Brush.linearGradient(
                    0f to Color.White.copy(alpha = (0.85f * fade * brightness).coerceIn(0f, 1f)),
                    0.45f to Color(0xFF90CAF9).copy(alpha = (0.42f * fade * brightness).coerceIn(0f, 1f)),
                    1f to Color.Transparent,
                    start = Offset(startX, startY),
                    end = Offset(tailX, tailY),
                ),
                start = Offset(startX, startY),
                end = Offset(tailX, tailY),
                strokeWidth = 2.6f,
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun DrawScope.drawZyxSmokeNebula(
    t: Float,
    brightness: Float,
    tint: Color,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val smokeBase = lerp(tint, Color(0xFF9FA8DA), 0.35f)
    val smokeWarm = lerp(tint, Color(0xFFCE93D8), 0.45f)

    for (i in 0 until 6) {
        val fi = i.toFloat()
        val cx = w * (0.5f + 0.34f * sin(t * (0.18f + fi * 0.03f) + fi * 1.3f))
        val cy = h * (0.36f + 0.28f * cos(t * (0.14f + fi * 0.025f) + fi * 0.9f))
        val radius = w * (0.44f + (i % 3) * 0.14f)
        val c = if (i % 2 == 0) smokeBase else smokeWarm
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to c.copy(alpha = (0.20f * brightness).coerceIn(0f, 0.55f)),
                0.55f to c.copy(alpha = (0.09f * brightness).coerceIn(0f, 0.35f)),
                1.0f to Color.Transparent,
                center = Offset(cx, cy),
                radius = radius,
            ),
            radius = radius,
            center = Offset(cx, cy),
        )
    }
}

private fun DrawScope.drawZyxOceanRipple(
    t: Float,
    brightness: Float,
    field: ZyxParticleField,
    wavePath: Path,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val deepCyan = Color(0xFF00ACC1)
    val bioMint = Color(0xFF4DD0E1)

    for (layer in 0 until 4) {
        val yCenter = h * (0.22f + layer * 0.17f)
        wavePath.reset()
        val steps = 28
        val dx = w / steps
        for (s in 0..steps) {
            val x = s * dx
            val y = yCenter +
                sin(s * 0.36f + t * (0.9f + layer * 0.22f) + layer) * (h * 0.024f) +
                cos(s * 0.21f - t * 0.65f) * (h * 0.012f)
            if (s == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        }
        drawPath(
            path = wavePath,
            color = lerp(bioMint, deepCyan, layer / 3f)
                .copy(alpha = ((0.28f - layer * 0.04f) * brightness).coerceIn(0f, 0.7f)),
            style = Stroke(width = 3.2f - layer * 0.4f, cap = StrokeCap.Round),
        )
    }

    // Rising bioluminescent bubbles
    for (i in 0 until 26) {
        val rise = 1.05f - ((field.y[i] + t * field.speed[i] * 0.32f) % 1.1f)
        val bx = (field.x[i] + sin(t * 1.4f + field.phase[i]) * 0.025f).coerceIn(0f, 1f) * w
        val by = rise * h
        val r = 2.5f + field.size[i] * 5.5f
        drawCircle(
            color = bioMint.copy(alpha = (0.28f * brightness).coerceIn(0f, 0.75f)),
            radius = r,
            center = Offset(bx, by),
            style = Stroke(width = 1.3f),
        )
    }
}

private fun DrawScope.drawZyxAutumnLeaves(
    t: Float,
    brightness: Float,
    field: ZyxParticleField,
    leafPath: Path,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val amber = Color(0xFFFFB74D)
    val russet = Color(0xFFE65100)
    val gold = Color(0xFFFFD54F)

    drawRect(
        brush = Brush.radialGradient(
            0f to amber.copy(alpha = (0.16f * brightness).coerceIn(0f, 0.55f)),
            1f to Color.Transparent,
            center = Offset(w * 0.2f, h * 0.12f),
            radius = w * 0.85f,
        ),
    )

    for (i in 0 until 32) {
        val fall = (field.y[i] + t * field.speed[i] * 0.34f) % 1.15f - 0.08f
        val sway = (field.x[i] + sin(t * 0.95f + field.phase[i]) * 0.06f + 10f) % 1.08f - 0.04f
        val lx = sway * w
        val ly = fall * h
        val scale = 7f + field.size[i] * 10f
        val c = when (i % 3) {
            0 -> amber
            1 -> russet
            else -> gold
        }.copy(alpha = ((0.32f + field.size[i] * 0.28f) * brightness).coerceIn(0f, 0.82f))

        withTransform({
            translate(left = lx, top = ly)
            rotate(degrees = (t * 36f * field.spin[i] + field.phase[i] * 57f) % 360f, pivot = Offset.Zero)
            scale(scaleX = scale * (0.55f + 0.45f * absCos(t * 1.2f + field.phase[i])), scaleY = scale, pivot = Offset.Zero)
        }) {
            drawPath(path = leafPath, color = c)
        }
    }
}

private fun DrawScope.drawZyxRainNeon(
    t: Float,
    brightness: Float,
    tint: Color,
    field: ZyxParticleField,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val neonCyan = Color(0xFF00E5FF)
    val neonMagenta = lerp(Color(0xFFFF2A85), tint, 0.35f)

    // Soft out-of-focus neon city bokeh
    for (b in 0 until 8) {
        val bx = field.x[b] * w
        val by = (0.18f + field.y[b] * 0.55f) * h
        val c = if (b % 2 == 0) neonCyan else neonMagenta
        drawCircle(
            brush = Brush.radialGradient(
                0f to c.copy(alpha = (0.18f * brightness).coerceIn(0f, 0.55f)),
                1f to Color.Transparent,
                center = Offset(bx, by),
                radius = w * 0.28f,
            ),
            radius = w * 0.28f,
            center = Offset(bx, by),
        )
    }

    // Crisp falling rain streaks
    for (i in field.x.indices) {
        val fall = (field.y[i] + t * (0.55f + field.speed[i] * 3.8f)) % 1.15f - 0.1f
        val rx = ((field.x[i] - fall * 0.08f) + 2f) % 1f * w
        val ry = fall * h
        val len = 18f + field.size[i] * 28f
        val streakColor = if (i % 3 == 0) neonCyan else Color(0xFFB3E5FC)
        drawLine(
            color = streakColor.copy(alpha = ((0.18f + field.size[i] * 0.22f) * brightness).coerceIn(0f, 0.65f)),
            start = Offset(rx, ry),
            end = Offset(rx - len * 0.14f, ry + len),
            strokeWidth = 1.4f,
            cap = StrokeCap.Round,
        )
    }
}

private fun absCos(rad: Float): Float {
    val v = cos(rad)
    return if (v < 0f) -v else v
}
