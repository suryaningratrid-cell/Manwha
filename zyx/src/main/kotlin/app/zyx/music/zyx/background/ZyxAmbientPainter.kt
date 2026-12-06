/*
 * ZYX Music Player (2026)
 * Ambient background painters — native Compose port of henrywizzrd/zyx effects (MIT).
 * See ZyxAmbientModel.kt for the full source/attribution note.
 */

package app.zyx.music.zyx.background

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.min

/**
 * Immutable per-style scene description, cached across frames. Built once per
 * (style, palette, size, seed) and then only *animated* by [ZyxAmbientPainter].
 */
@Immutable
internal class ZyxAmbientPlan(
    val stars: List<Star>,
    val particles: List<Particle>,
    val seed: Long,
)

internal fun planFor(style: ZyxAmbientStyle, seed: Long = 424242L): ZyxAmbientPlan = when (style) {
    ZyxAmbientStyle.Starry, ZyxAmbientStyle.Nebula -> ZyxAmbientPlan(
        stars = buildStarField(if (style == ZyxAmbientStyle.Starry) 240 else 160, seed),
        particles = emptyList(),
        seed = seed,
    )

    ZyxAmbientStyle.Sakura -> ZyxAmbientPlan(buildStarField(70, seed + 1), buildParticles(34, seed + 2, 0.028f, 0.075f), seed)
    ZyxAmbientStyle.Snow -> ZyxAmbientPlan(buildStarField(50, seed + 3), buildParticles(64, seed + 4, 0.035f, 0.11f), seed)
    ZyxAmbientStyle.Ocean -> ZyxAmbientPlan(emptyList(), buildParticles(30, seed + 5, 0.02f, 0.07f), seed)
    ZyxAmbientStyle.Latte -> ZyxAmbientPlan(emptyList(), buildParticles(18, seed + 6, 0.01f, 0.035f), seed)
    ZyxAmbientStyle.Meteor -> ZyxAmbientPlan(buildStarField(180, seed + 7), buildParticles(9, seed + 8, 0.10f, 0.22f), seed)
    ZyxAmbientStyle.Aurora, ZyxAmbientStyle.Smoke, ZyxAmbientStyle.Neon -> ZyxAmbientPlan(emptyList(), emptyList(), seed)
}

@Composable
fun ZyxAmbientBackground(
    style: ZyxAmbientStyle,
    palette: ZyxAmbientPalette,
    timeSeconds: Float,
    modifier: Modifier = Modifier,
    intensity: Float = 0.65f,
    energy: Float = 0f,
    reducedMotion: Boolean = false,
    seed: Long = 424242L,
) {
    val plan = remember(style, seed) { planFor(style, seed) }
    val clock = if (reducedMotion) 0f else timeSeconds
    Canvas(modifier = modifier) {
        drawScene(style, palette, clock, plan, intensity.coerceIn(0f, 1f), energy)
    }
}

internal fun DrawScope.drawScene(
    style: ZyxAmbientStyle,
    palette: ZyxAmbientPalette,
    t: Float,
    plan: ZyxAmbientPlan,
    intensity: Float,
    energy: Float,
) {
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return

    // The base wash is shared by every style: a deep vertical gradient that keeps text readable.
    drawRect(
        Brush.verticalGradient(
            0f to lerp(palette.deep, palette.mid, 0.35f + intensity * 0.25f),
            0.55f to palette.deep,
            1f to lerp(palette.deep, Color.Black, 0.55f),
        )
    )

    when (style) {
        ZyxAmbientStyle.Aurora -> drawAurora(palette, t, w, h, intensity, energy)
        ZyxAmbientStyle.Starry -> drawStarry(palette, plan, t, w, h, intensity, energy)
        ZyxAmbientStyle.Meteor -> drawMeteor(palette, plan, t, w, h, intensity, energy)
        ZyxAmbientStyle.Sakura -> drawPetals(palette, plan, t, w, h, intensity, PetalKind.Sakura)
        ZyxAmbientStyle.Snow -> drawPetals(palette, plan, t, w, h, intensity, PetalKind.Snow)
        ZyxAmbientStyle.Ocean -> drawBubbles(palette, plan, t, w, h, intensity)
        ZyxAmbientStyle.Latte -> drawBeans(palette, plan, t, w, h, intensity)
        ZyxAmbientStyle.Smoke -> drawSmoke(palette, t, w, h, intensity, energy)
        ZyxAmbientStyle.Neon -> drawNeon(palette, t, w, h, intensity, energy)
        ZyxAmbientStyle.Nebula -> drawNebula(palette, plan, t, w, h, intensity, energy)
    }
}

/* ------------------------------------------------------------------ Aurora */

private fun DrawScope.drawAurora(
    palette: ZyxAmbientPalette,
    t: Float,
    w: Float,
    h: Float,
    intensity: Float,
    energy: Float,
) {
    val colors = listOf(palette.accent, palette.highlight, palette.mid, palette.accent)
    for (ribbon in 0 until 4) {
        val amplitude = h * (0.10f + ribbon * 0.022f) * (0.8f + intensity * 0.5f)
        val baseY = h * (0.10f + ribbon * 0.11f)
        val path = Path()
        val step = 18f
        var first = true
        var x = -step
        while (x <= w + step) {
            val y = auroraY(x / w, ribbon, t * (0.7f + energy * 0.4f), 1f, 0f) * amplitude + baseY
            if (first) {
                path.moveTo(x, y)
                first = false
            } else {
                path.lineTo(x, y)
            }
            x += step
        }
        // Close the ribbon down to the screen so it reads as a curtain, not a line.
        path.lineTo(w + step, h)
        path.lineTo(-step, h)
        path.close()

        val c = colors[ribbon % colors.size]
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                0f to c.copy(alpha = 0.20f * intensity + 0.05f),
                0.55f to c.copy(alpha = 0.07f * intensity),
                1f to Color.Transparent,
                startY = baseY - amplitude,
                endY = baseY + h * 0.55f,
            ),
        )
    }
    // A soft glow behind the top of the stage.
    drawRect(
        Brush.radialGradient(
            colors = listOf(palette.highlight.copy(alpha = 0.18f * intensity), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.08f),
            radius = w * 0.85f,
        )
    )
}

/* ------------------------------------------------------------------ Starry */

private fun DrawScope.drawStarry(
    palette: ZyxAmbientPalette,
    plan: ZyxAmbientPlan,
    t: Float,
    w: Float,
    h: Float,
    intensity: Float,
    energy: Float,
) {
    // A faint nebula band across the sky.
    drawRect(
        Brush.linearGradient(
            0f to Color.Transparent,
            0.35f to palette.accent.copy(alpha = 0.10f * intensity),
            0.6f to palette.highlight.copy(alpha = 0.07f * intensity),
            1f to Color.Transparent,
            start = Offset(0f, h * 0.05f),
            end = Offset(w, h * 0.55f),
        )
    )
    val boost = 1f + (energy * 0.5f)
    for (s in plan.stars) {
        val depthAlpha = when (s.depth) {
            0 -> 0.45f
            1 -> 0.7f
            else -> 1f
        }
        val twinkle = 0.6f + 0.4f * sin(t * (0.8f + s.depth * 0.35f) + s.twinklePhase)
        val x = ((s.x + t * s.drift * 0.02f) % 1f) * w
        val y = ((s.y - t * s.drift * 0.004f + 1f) % 1f) * h
        val r = s.radius * (1f + s.depth * 0.35f) * (if (s.depth == 2) boost else 1f)
        val c = if (s.depth == 2) palette.highlight else Color.White
        drawCircle(
            color = c.copy(alpha = (twinkle * depthAlpha * (0.55f + intensity * 0.45f)).coerceIn(0f, 1f)),
            radius = r,
            center = Offset(x, y),
        )
        if (s.depth == 2) {
            drawCircle(
                color = c.copy(alpha = 0.10f * twinkle),
                radius = r * 3.2f,
                center = Offset(x, y),
            )
        }
    }
}

/* ------------------------------------------------------------------ Meteor */

private fun DrawScope.drawMeteor(
    palette: ZyxAmbientPalette,
    plan: ZyxAmbientPlan,
    t: Float,
    w: Float,
    h: Float,
    intensity: Float,
    energy: Float,
) {
    // Starry backdrop, dimmer than the Starry style.
    drawStarry(palette, plan, t, w, h, intensity * 0.7f, energy)
    // A distant horizon glow for the "sky" reading.
    drawRect(
        Brush.verticalGradient(
            0.62f to Color.Transparent,
            1f to palette.mid.copy(alpha = 0.55f * intensity),
        )
    )
    for (p in plan.particles) {
        val cycle = 6.5f + p.speed * 18f
        val progress = ((t * p.speed + p.phase) % 1f)
        if (progress > 0.35f) continue
        val k = progress / 0.35f
        val startX = p.x * w * 1.15f - w * 0.1f
        val startY = -h * 0.08f + p.phase * h * 0.25f
        val len = h * (0.22f + p.size * 0.10f)
        val x = startX + k * w * 0.55f
        val y = startY + k * len * 1.6f
        val alpha = (1f - k) * p.opacity
        val tailX = x - len * 0.55f
        val tailY = y - len * 0.9f
        drawLine(
            brush = Brush.linearGradient(
                listOf(Color.Transparent, palette.highlight.copy(alpha = alpha)),
                start = Offset(tailX, tailY),
                end = Offset(x, y),
            ),
            start = Offset(tailX, tailY),
            end = Offset(x, y),
            strokeWidth = 1.6f + p.size,
        )
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = 1.4f + p.size * 0.8f,
            center = Offset(x, y),
        )
        @Suppress("UNUSED_EXPRESSION") cycle
    }
}

/* ------------------------------------------------------------------ Petals / Snow */

private enum class PetalKind { Sakura, Snow }

private fun DrawScope.drawPetals(
    palette: ZyxAmbientPalette,
    plan: ZyxAmbientPlan,
    t: Float,
    w: Float,
    h: Float,
    intensity: Float,
    kind: PetalKind,
) {
    if (kind == PetalKind.Sakura) {
        // Soft pink-to-violet wash behind the petals.
        drawRect(
            Brush.radialGradient(
                colors = listOf(LERP_PINK.copy(alpha = 0.16f * intensity), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.1f),
                radius = w * 0.9f,
            )
        )
    }
    for (p in plan.particles) {
        val travel = if (kind == PetalKind.Snow) 1f else 0.75f
        val cycle = (t * p.speed * travel + p.phase) % 1f
        val y = cycle * (h + 120f) - 60f
        val sway = sin((t * p.swayFreq + p.phase * 7f) * 2f * PI.toFloat()) * p.swayAmp * w
        val x = (p.x * w + sway).mod(w)
        val baseAlpha = p.opacity * (0.5f + intensity * 0.5f)
        when (kind) {
            PetalKind.Snow -> {
                val r = (1.4f + p.size * 1.5f)
                drawCircle(Color.White.copy(alpha = baseAlpha * 0.85f), r, Offset(x, y))
                drawCircle(Color.White.copy(alpha = baseAlpha * 0.20f), r * 2.6f, Offset(x, y))
            }

            PetalKind.Sakura -> {
                val spin = p.spin * t * 1.4f + p.phase * 6f
                withTransform({
                    rotate(spin * 57.29578f, Offset(x, y))
                    scale(1f - 0.35f * kotlin.math.abs(cos(spin)), 1f, Offset(x, y))
                }) {
                    val s = 5f + p.size * 5f
                    val petal = Path().apply {
                        moveTo(x, y - s * 0.6f)
                        cubicTo(x + s, y - s * 0.6f, x + s * 0.7f, y + s * 0.6f, x, y + s * 0.45f)
                        cubicTo(x - s * 0.7f, y + s * 0.6f, x - s, y - s * 0.6f, x, y - s * 0.6f)
                        close()
                    }
                    val tint = if (p.tone > 0.5f) LERP_PINK else palette.highlight
                    drawPath(petal, tint.copy(alpha = baseAlpha * 0.75f))
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ Ocean */

private fun DrawScope.drawBubbles(
    palette: ZyxAmbientPalette,
    plan: ZyxAmbientPlan,
    t: Float,
    w: Float,
    h: Float,
    intensity: Float,
) {
    // Caustic light from the surface.
    drawRect(
        Brush.verticalGradient(
            0f to palette.highlight.copy(alpha = 0.16f * intensity),
            0.35f to Color.Transparent,
            1f to palette.mid.copy(alpha = 0.45f),
        )
    )
    for (p in plan.particles) {
        val cycle = (t * p.speed + p.phase) % 1f
        val y = h + 40f - cycle * (h + 80f)
        val sway = sin((t * p.swayFreq + p.phase * 5f) * 2f * PI.toFloat()) * p.swayAmp * w
        val x = (p.x * w + sway).mod(w)
        val r = 3.5f + p.size * 7f
        drawCircle(
            color = palette.highlight.copy(alpha = 0.05f * p.opacity),
            radius = r,
            center = Offset(x, y),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.22f * p.opacity * intensity),
            radius = r,
            center = Offset(x, y),
            style = Stroke(width = 1.1f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.30f * p.opacity),
            radius = r * 0.22f,
            center = Offset(x - r * 0.35f, y - r * 0.35f),
        )
    }
}

/* ------------------------------------------------------------------ Latte */

private fun DrawScope.drawBeans(
    palette: ZyxAmbientPalette,
    plan: ZyxAmbientPlan,
    t: Float,
    w: Float,
    h: Float,
    intensity: Float,
) {
    drawRect(
        Brush.radialGradient(
            listOf(Color(0xFF3A2A1E).copy(alpha = 0.55f * intensity), Color.Transparent),
            center = Offset(w * 0.2f, h * 0.85f),
            radius = w * 1.1f,
        )
    )
    for (p in plan.particles) {
        val cycle = (t * p.speed + p.phase) % 1f
        val y = h + 60f - cycle * (h + 140f)
        val sway = sin((t * p.swayFreq + p.phase * 4f) * 2f * PI.toFloat()) * w * 0.04f
        val x = (p.x * w + sway).mod(w)
        val s = 7f + p.size * 6f
        val rot = (p.spin * 40f + p.phase * 360f) % 360f
        withTransform({ rotate(rot, Offset(x, y)) }) {
            val bean = Path().apply {
                moveTo(x, y - s * 0.55f)
                cubicTo(x + s * 0.75f, y - s * 0.5f, x + s * 0.75f, y + s * 0.5f, x, y + s * 0.55f)
                cubicTo(x - s * 0.75f, y + s * 0.5f, x - s * 0.75f, y - s * 0.5f, x, y - s * 0.55f)
                close()
            }
            drawPath(bean, Color(0xFF6B4630).copy(alpha = 0.55f * p.opacity))
            val crease = Path().apply {
                moveTo(x, y - s * 0.5f)
                cubicTo(x + s * 0.2f, y - s * 0.15f, x - s * 0.2f, y + s * 0.15f, x, y + s * 0.5f)
            }
            drawPath(crease, Color(0xFF2B1B12).copy(alpha = 0.7f * p.opacity), style = Stroke(1.4f))
        }
    }
}

/* ------------------------------------------------------------------ Smoke */

private fun DrawScope.drawSmoke(
    palette: ZyxAmbientPalette,
    t: Float,
    w: Float,
    h: Float,
    intensity: Float,
    energy: Float,
) {
    val step = 26f
    var y = -step
    while (y < h + step) {
        var x = -step
        while (x < w + step) {
            val n = valueNoise(x / (w * 0.35f), y / (h * 0.35f), t * 0.12f)
            val n2 = valueNoise(x / (w * 0.12f) + 5.3f, y / (h * 0.12f), t * 0.21f)
            val a = smooth01((n * 0.7f + n2 * 0.3f - 0.42f) * 2.1f)
            if (a > 0.02f) {
                val c = lerp(palette.mid, palette.accent, n2)
                drawCircle(
                    color = c.copy(alpha = a * 0.20f * intensity * (1f + energy * 0.4f)),
                    radius = step * (0.9f + n * 0.8f),
                    center = Offset(x, y),
                )
            }
            x += step
        }
        y += step
    }
}

/* ------------------------------------------------------------------ Neon */

private fun DrawScope.drawNeon(
    palette: ZyxAmbientPalette,
    t: Float,
    w: Float,
    h: Float,
    intensity: Float,
    energy: Float,
) {
    val pulse = 0.75f + energy * 0.8f
    // Two crossing blooms.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.accent.copy(alpha = 0.30f * intensity * pulse), Color.Transparent),
            center = Offset(w * (0.28f + 0.05f * sin(t * 0.20f)), h * (0.32f + 0.04f * cos(t * 0.17f))),
            radius = min(w, h) * 0.55f,
        ),
        radius = min(w, h) * 0.55f,
        center = Offset(w * (0.28f + 0.05f * sin(t * 0.20f)), h * (0.32f + 0.04f * cos(t * 0.17f))),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.highlight.copy(alpha = 0.24f * intensity * pulse), Color.Transparent),
            center = Offset(w * (0.72f + 0.04f * cos(t * 0.23f)), h * (0.68f + 0.05f * sin(t * 0.19f))),
            radius = min(w, h) * 0.6f,
        ),
        radius = min(w, h) * 0.6f,
        center = Offset(w * (0.72f + 0.04f * cos(t * 0.23f)), h * (0.68f + 0.05f * sin(t * 0.19f))),
    )
    // A sound-reactive ring at the stage's anchor.
    val ringR = min(w, h) * (0.30f + energy * 0.16f + 0.01f * sin(t))
    drawCircle(
        color = palette.highlight.copy(alpha = (0.10f + energy * 0.18f) * intensity),
        radius = ringR,
        center = Offset(w * 0.5f, h * 0.38f),
        style = Stroke(width = 1.2f + energy * 2.2f),
    )
}

/* ------------------------------------------------------------------ Nebula */

private fun DrawScope.drawNebula(
    palette: ZyxAmbientPalette,
    plan: ZyxAmbientPlan,
    t: Float,
    w: Float,
    h: Float,
    intensity: Float,
    energy: Float,
) {
    // Layered, slowly turning colour fields (the "liquid" look of zyx's glass backdrops).
    val centers = floatArrayOf(0.25f, 0.55f, 0.42f, 0.75f, 0.62f, 0.30f)
    val colors = listOf(palette.accent, palette.highlight, palette.mid)
    for (i in 0 until 3) {
        val cx = w * (centers[i * 2] + 0.06f * sin(t * 0.13f + i))
        val cy = h * (centers[i * 2 + 1] + 0.05f * cos(t * 0.11f + i * 1.3f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors[i].copy(alpha = 0.22f * intensity), Color.Transparent),
                center = Offset(cx, cy),
                radius = min(w, h) * (0.55f + energy * 0.10f),
            ),
            radius = min(w, h) * 0.55f,
            center = Offset(cx, cy),
        )
    }
    drawStarry(palette, plan, t * 0.6f, w, h, intensity * 0.8f, energy)
}

private val LERP_PINK = Color(0xFFFFB7C5)

/** Convenience for previews and tests. */
internal fun pathFromSvg(definition: String): Path = PathParser().parsePathString(definition).toPath()

@Suppress("unused")
private fun DrawScope.probeSize(): Size = size
