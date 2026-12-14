/*
 * Ported 1:1 from rajendra7169/blazify:
 * - app/src/main/kotlin/com/blazify/music/festival/Festival.kt
 * - app/src/main/kotlin/com/blazify/music/festival/FestivalLogoArt.kt
 *
 * Licensed under GPL-3.0-or-later.
 */

package moe.rukamori.archivetune.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import moe.rukamori.archivetune.constants.AppThemePreset
import java.time.LocalDate
import java.time.Month
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BlazifyFestival(val title: String) {
    HALLOWEEN("Halloween"),
    DIWALI("Diwali"),
    CHRISTMAS("Christmas"),
    NEW_YEAR("New Year"),
    WORLD_MUSIC_DAY("World Music Day"),
    HOLI("Holi"),
    LUNAR_NEW_YEAR("Lunar New Year"),
    EID("Eid"),
    ;

    companion object {
        fun forPresetOrDate(preset: AppThemePreset, today: LocalDate = LocalDate.now()): BlazifyFestival? =
            when (preset) {
                AppThemePreset.CONVX_HALLOWEEN -> HALLOWEEN
                AppThemePreset.CONVX_CHRISTMAS -> CHRISTMAS
                AppThemePreset.CONVX_NEW_YEAR -> NEW_YEAR
                AppThemePreset.CONVX_DIWALI -> DIWALI
                AppThemePreset.CONVX_HOLI -> HOLI
                AppThemePreset.CONVX_LUNAR_LANTERN -> LUNAR_NEW_YEAR
                AppThemePreset.CONVX_EID_CRESCENT -> EID
                else -> onDate(today)
            }

        /** Ported from `com.blazify.music.festival.Festival.on(date)`. */
        fun onDate(date: LocalDate): BlazifyFestival? =
            when {
                date.month == Month.OCTOBER && date.dayOfMonth in 30..31 -> HALLOWEEN
                date.month == Month.DECEMBER && date.dayOfMonth in 24..26 -> CHRISTMAS
                (date.month == Month.DECEMBER && date.dayOfMonth == 31) ||
                    (date.month == Month.JANUARY && date.dayOfMonth in 1..2) -> NEW_YEAR
                date.month == Month.JUNE && date.dayOfMonth == 21 -> WORLD_MUSIC_DAY
                else -> null
            }
    }
}

private const val LOOP_SECONDS = 12f
private val Gold = Color(0xFFFFC107)
private val PaleGold = Color(0xFFFFE082)
private val BatPurple = Color(0xFFAB47BC)

private fun wave(t: Float, period: Float, phase: Float = 0f): Float =
    sin(((t / period) + phase) * 2f * PI.toFloat())

private fun cycle(t: Float, period: Float, delay: Float = 0f): Float {
    val raw = (t + delay) % period
    return if (raw < 0f) (raw + period) / period else raw / period
}

/**
 * Verbatim 256×256 vector Canvas overlay ported from `com.blazify.music.festival.FestivalLogoArt` (`rajendra7169/blazify`).
 */
@Composable
fun BlazifyFestivalLogoBadge(
    festival: BlazifyFestival,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
    baseLogo: @Composable () -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "blazifyFestivalLoop")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = LOOP_SECONDS,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (LOOP_SECONDS * 1000).toInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "festivalSeconds",
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        if (festival == BlazifyFestival.DIWALI) {
            Canvas(Modifier.fillMaxSize()) {
                scale(this.size.width / 256f, this.size.height / 256f, Offset.Zero) {
                    rangoli(t)
                }
            }
        }
        baseLogo()
        Canvas(Modifier.fillMaxSize()) {
            scale(this.size.width / 256f, this.size.height / 256f, Offset.Zero) {
                when (festival) {
                    BlazifyFestival.HALLOWEEN -> halloween(t)
                    BlazifyFestival.DIWALI -> {
                        garland(t)
                        diya(t)
                    }
                    BlazifyFestival.CHRISTMAS -> santaHat(t)
                    BlazifyFestival.NEW_YEAR -> fireworks(t)
                    BlazifyFestival.WORLD_MUSIC_DAY -> musicNotes(t)
                    BlazifyFestival.HOLI -> holiOverlay(t)
                    BlazifyFestival.LUNAR_NEW_YEAR -> lantern(t)
                    BlazifyFestival.EID -> eid(t, green = true)
                }
            }
        }
    }
}

/**
 * Interactive celebration overlay triggered when tapping the festive logo (`FestivalCelebration.kt`).
 */
@Composable
fun BlazifyFestivalCelebrationOverlay(
    festival: BlazifyFestival,
    onDismiss: () -> Unit,
) {
    LaunchedEffect(festival) {
        delay(5_200L)
        onDismiss()
    }
    val infinite = rememberInfiniteTransition(label = "festivalCelebration")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = LOOP_SECONDS,
        animationSpec = infiniteRepeatable(
            animation = tween((LOOP_SECONDS * 1000).toInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "celebrationTime",
    )
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
    ) {
        drawRect(Color.Black.copy(alpha = 0.38f))
        val cx = size.width / 2f
        val cy = size.height * 0.34f
        val unit = size.minDimension / 256f
        translate(cx - 128f * unit, cy - 128f * unit) {
            scale(unit, unit, Offset.Zero) {
                when (festival) {
                    BlazifyFestival.HALLOWEEN -> halloween(t)
                    BlazifyFestival.DIWALI -> {
                        rangoli(t)
                        garland(t)
                        diya(t)
                    }
                    BlazifyFestival.CHRISTMAS -> santaHat(t)
                    BlazifyFestival.NEW_YEAR -> fireworks(t)
                    BlazifyFestival.WORLD_MUSIC_DAY -> musicNotes(t)
                    BlazifyFestival.HOLI -> holiOverlay(t)
                    BlazifyFestival.LUNAR_NEW_YEAR -> lantern(t)
                    BlazifyFestival.EID -> eid(t, green = true)
                }
            }
        }
    }
}

// ── Verbatim DrawScope functions from `rajendra7169/blazify` (`FestivalLogoArt.kt`) ──

private fun DrawScope.rangoli(t: Float) {
    drawCircle(
        Brush.radialGradient(
            listOf(Gold.copy(alpha = 0.55f), Color(0xFFFF6F00).copy(alpha = 0.25f), Color.Transparent),
            center = Offset(128f, 128f),
            radius = 128f,
        ),
        radius = 128f,
        center = Offset(128f, 128f),
    )
    val petal = Path().apply {
        moveTo(128f, 4f)
        quadraticTo(142f, 22f, 128f, 38f)
        quadraticTo(114f, 22f, 128f, 4f)
        close()
    }
    rotate((t / LOOP_SECONDS) * 360f, pivot = Offset(128f, 128f)) {
        for (i in 0 until 8) {
            rotate(i * 45f, pivot = Offset(128f, 128f)) {
                val color = if (i % 2 == 0) Color(0xFFFF8F00) else Color(0xFFEC407A)
                drawPath(petal, color.copy(alpha = 0.5f))
                drawCircle(PaleGold.copy(alpha = 0.7f), 3.2f, Offset(128f, 46f))
            }
        }
    }
}

private fun DrawScope.garland(t: Float) {
    rotate(1.8f * wave(t, 4f), pivot = Offset(128f, 42f)) {
        val beads = listOf(
            Offset(56f, 80f) to 8f,
            Offset(70f, 62f) to 8.5f,
            Offset(88f, 49f) to 9f,
            Offset(108f, 42f) to 9.5f,
            Offset(128f, 39f) to 10f,
            Offset(148f, 42f) to 9.5f,
            Offset(168f, 49f) to 9f,
            Offset(186f, 62f) to 8.5f,
            Offset(200f, 80f) to 8f,
        )
        beads.forEachIndexed { i, (at, r) ->
            val purple = i % 3 == 1
            drawCircle(if (purple) Color(0xFFAD1457) else Color(0xFFFF9800), r, at)
            drawCircle(if (purple) Color(0xFFF06292) else Gold, r * 0.6f, at)
        }
    }
}

private fun DrawScope.diya(t: Float) {
    drawCircle(
        Brush.radialGradient(listOf(Gold.copy(alpha = 0.65f), Color.Transparent), Offset(128f, 194f), 42f),
        42f,
        Offset(128f, 194f),
    )
    val bowl = Path().apply {
        moveTo(86f, 214f)
        quadraticTo(86f, 240f, 128f, 242f)
        quadraticTo(170f, 240f, 170f, 214f)
        quadraticTo(149f, 222f, 128f, 222f)
        quadraticTo(107f, 222f, 86f, 214f)
        close()
    }
    drawPath(bowl, Brush.linearGradient(listOf(Color(0xFFD84315), Color(0xFF6D1B07)), Offset(128f, 210f), Offset(128f, 244f)))
    drawOval(Color(0xFFFFB300), Offset(92f, 211f), Size(72f, 9f))
    lampFlame(t, Offset(128f, 212f))
    sparkle(36f, 48f, 7f, PaleGold, t, 0f)
    sparkle(220f, 54f, 6f, PaleGold, t, 1.3f)
}

private fun DrawScope.lampFlame(t: Float, wick: Offset) {
    val sway = 3f * wave(t, 2.4f)
    val stretch = 1f + 0.08f * wave(t, 0.8f)
    rotate(sway, pivot = wick) {
        scale(1f, stretch, pivot = wick) {
            val outer = Path().apply {
                moveTo(wick.x, wick.y - 40f)
                cubicTo(wick.x + 15f, wick.y - 24f, wick.x + 14f, wick.y - 6f, wick.x, wick.y)
                cubicTo(wick.x - 14f, wick.y - 6f, wick.x - 15f, wick.y - 24f, wick.x, wick.y - 40f)
                close()
            }
            drawPath(
                outer,
                Brush.linearGradient(
                    listOf(Color(0xFFFFFDE7), Color(0xFFFFEE58), Color(0xFFFF9800), Color(0xFFE65100)),
                    Offset(wick.x, wick.y - 40f),
                    wick,
                ),
            )
            val core = Path().apply {
                moveTo(wick.x, wick.y - 24f)
                quadraticTo(wick.x + 6f, wick.y - 11f, wick.x, wick.y - 2f)
                quadraticTo(wick.x - 6f, wick.y - 11f, wick.x, wick.y - 24f)
                close()
            }
            drawPath(core, Color(0xFFFFFDE7))
        }
    }
}

private fun DrawScope.sparkle(x: Float, y: Float, r: Float, color: Color, t: Float, phase: Float) {
    val on = 0.5f + 0.5f * wave(t, 3f, phase)
    val s = r * (0.6f + 0.5f * on)
    val star = Path().apply {
        moveTo(x, y - s)
        quadraticTo(x + s * 0.18f, y - s * 0.18f, x + s, y)
        quadraticTo(x + s * 0.18f, y + s * 0.18f, x, y + s)
        quadraticTo(x - s * 0.18f, y + s * 0.18f, x - s, y)
        quadraticTo(x - s * 0.18f, y - s * 0.18f, x, y - s)
        close()
    }
    drawPath(star, color.copy(alpha = 0.25f + 0.75f * on))
}

private fun DrawScope.santaHat(t: Float) {
    val hat = Path().apply {
        moveTo(94f, 52f)
        cubicTo(96f, 20f, 128f, 2f, 160f, 6f)
        cubicTo(184f, 9f, 202f, 24f, 210f, 48f)
        cubicTo(214f, 58f, 214f, 66f, 212f, 72f)
        cubicTo(204f, 60f, 194f, 50f, 182f, 44f)
        cubicTo(176f, 46f, 170f, 48f, 162f, 50f)
        close()
    }
    drawPath(hat, Brush.linearGradient(listOf(Color(0xFFEF5350), Color(0xFFB71C1C)), Offset(94f, 2f), Offset(214f, 72f)))
    val band = Rect(Offset(50f, 43f), Size(156f, 156f))
    drawArc(Color(0xFFF5F5F5), -120f, 60f, false, band.topLeft, band.size, style = Stroke(17f, cap = StrokeCap.Round))
    drawArc(Color.White, -116f, 52f, false, band.topLeft, band.size, style = Stroke(9f, cap = StrokeCap.Round))
    rotate(0.5f + 4.5f * wave(t, 3f), pivot = Offset(201.5f, 66.5f)) {
        drawCircle(Color(0xFFFAFAFA), 11.5f, Offset(213f, 78f))
        drawCircle(Color.White, 4.5f, Offset(209f, 74f))
    }
    falling(t, 0f) { snowflake(36f, 40f, 9f) }
    falling(t, 1f) { snowflake(232f, 150f, 7f) }
    falling(t, 2f) { snowflake(24f, 160f, 6f) }
}

private fun DrawScope.snowflake(x: Float, y: Float, r: Float) {
    for (i in 0 until 3) {
        val a = i * PI.toFloat() / 3f
        drawLine(
            Color(0xFF90CAF9),
            Offset(x - cos(a) * r, y - sin(a) * r),
            Offset(x + cos(a) * r, y + sin(a) * r),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.falling(t: Float, delay: Float, content: DrawScope.() -> Unit) {
    val p = cycle(t, 3f, delay)
    val alpha = when {
        p < 0.15f -> p / 0.15f
        p > 0.85f -> (1f - p) / 0.15f
        else -> 1f
    }
    drawIntoCanvas { canvas ->
        canvas.saveLayer(Rect(-40f, -60f, 300f, 320f), Paint().apply { this.alpha = alpha })
        translate(0f, -30f + 70f * p) { content() }
        canvas.restore()
    }
}

private fun DrawScope.fireworks(t: Float) {
    burst(t, 70f, 34f, 24f, Gold, Color(0xFFFF7043), 0f)
    burst(t, 140f, 18f, 22f, Color(0xFFEC407A), Color(0xFFFFD54F), 0.8f)
    burst(t, 204f, 40f, 22f, Color(0xFF26C6DA), Color(0xFFB388FF), 1.6f)
    val confetti = listOf(
        Triple(Offset(30f, 92f), Color(0xFFEC407A), 20f),
        Triple(Offset(226f, 96f), Gold, -30f),
        Triple(Offset(22f, 140f), Color(0xFF26C6DA), 45f),
        Triple(Offset(232f, 150f), Color(0xFF7E57C2), -15f),
    )
    confetti.forEachIndexed { i, (at, color, angle) ->
        falling(t, if (i % 2 == 0) 0f else 1.5f) {
            rotate(angle, pivot = at) {
                drawRoundRect(color, at, Size(9f, 4.5f), CornerRadius(1.5f))
            }
        }
    }
}

private fun DrawScope.burst(t: Float, x: Float, y: Float, r: Float, c1: Color, c2: Color, delay: Float) {
    val p = cycle(t, 2.4f, delay)
    val grow = if (p < 0.6f) 0.15f + 0.85f * (p / 0.6f) else 1f + 0.15f * ((p - 0.6f) / 0.4f)
    val alpha = when {
        p < 0.15f -> p / 0.15f
        p < 0.6f -> 1f
        else -> 1f - (p - 0.6f) / 0.4f
    }
    scale(grow, grow, pivot = Offset(x, y)) {
        for (i in 0 until 12) {
            val a = i * PI.toFloat() / 6f
            val color = (if (i % 2 == 1) c2 else c1).copy(alpha = alpha)
            drawLine(
                color,
                Offset(x + cos(a) * r * 0.35f, y + sin(a) * r * 0.35f),
                Offset(x + cos(a) * r, y + sin(a) * r),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
            drawCircle(color, 2.2f, Offset(x + cos(a) * (r + 4f), y + sin(a) * (r + 4f)))
        }
        drawCircle(Color(0xFFFFF8E1).copy(alpha = alpha), 3f, Offset(x, y))
    }
}

private fun DrawScope.musicNotes(t: Float) {
    fun lift(phase: Float) = 3f - 8f * (0.5f + 0.5f * wave(t, 4f, phase))
    translate(0f, lift(0f)) { note(214f, 64f, 1f, Color(0xFFEC407A), double = false) }
    translate(0f, lift(1.2f)) { note(30f, 82f, 0.85f, Color(0xFF26C6DA), double = true) }
    sparkle(196f, 30f, 7f, Gold, t, 0f)
    sparkle(48f, 40f, 5f, Gold, t, 1.4f)
}

private fun DrawScope.note(x: Float, y: Float, s: Float, color: Color, double: Boolean) {
    fun head(cx: Float, cy: Float) {
        rotate(-22f, pivot = Offset(cx, cy)) {
            drawOval(color, Offset(cx - 7f * s, cy - 5.2f * s), Size(14f * s, 10.4f * s))
        }
        drawRect(color, Offset(cx + 5.2f * s, cy - 30f * s), Size(2.6f * s, 30f * s))
    }
    head(x, y)
    if (!double) {
        val flag = Path().apply {
            moveTo(x + 7.8f * s, y - 30f * s)
            relativeQuadraticTo(10f * s, 4f * s, 8f * s, 16f * s)
            relativeQuadraticTo(-2f * s, -7f * s, -8f * s, -9f * s)
            close()
        }
        drawPath(flag, color)
    } else {
        val x2 = x + 22f * s
        val y2 = y - 5f * s
        head(x2, y2)
        val beam = Path().apply {
            moveTo(x + 5.2f * s, y - 30f * s)
            lineTo(x2 + 7.8f * s, y2 - 30f * s)
            lineTo(x2 + 7.8f * s, y2 - 23f * s)
            lineTo(x + 5.2f * s, y - 23f * s)
            close()
        }
        drawPath(beam, color)
    }
}

private fun DrawScope.holiOverlay(t: Float) {
    val colors = listOf(Color(0xFFEC407A), Color(0xFF43A047), Color(0xFF1E88E5), Color(0xFFFDD835), Color(0xFF8E24AA))
    val drift = 0.5f + 0.5f * wave(t, 6f)
    val dust = listOf(
        Triple(30f, 120f, 0), Triple(24f, 96f, 0), Triple(226f, 120f, 2), Triple(232f, 96f, 2),
        Triple(100f, 26f, 1), Triple(150f, 24f, 1), Triple(196f, 40f, 3), Triple(60f, 40f, 4),
    )
    translate(-2f + 5f * drift, 2f - 6f * drift) {
        dust.forEach { (x, y, c) ->
            for (j in 0 until 5) {
                drawCircle(
                    colors[c].copy(alpha = (0.35f + j * 0.1f) * (0.6f + 0.4f * drift)),
                    3.2f + j % 3,
                    Offset(x + ((j * 7) % 11 - 5) * 2.2f, y + ((j * 5) % 9 - 4) * 2.2f),
                )
            }
        }
    }
}

private fun DrawScope.halloween(t: Float) {
    val moon = Offset(50f, 50f)
    drawCircle(Brush.radialGradient(listOf(PaleGold.copy(alpha = 0.45f), Color.Transparent), moon, 40f), 40f, moon)
    drawCircle(Brush.linearGradient(listOf(Color(0xFFFFFDE7), PaleGold), moon - Offset(22f, 22f), moon + Offset(22f, 22f)), 22f, moon)
    drawCircle(Color(0xFFFFD54F).copy(alpha = 0.35f), 4f, moon + Offset(-7f, 5f))
    drawCircle(Color(0xFFFFD54F).copy(alpha = 0.3f), 2.6f, moon + Offset(8f, -6f))
    bat(Offset(54f + 6f * wave(t, 6f), 54f + 3f * wave(t, 3f)), 30f, wave(t, 0.5f), Color(0xFF1A1020))
    bat(Offset(102f + 8f * wave(t, 4f, 1f), 24f + 4f * wave(t, 2f)), 32f, wave(t, 0.4f, 0.1f), BatPurple)
    bat(Offset(212f + 6f * wave(t, 6f, 2f), 38f + 3f * wave(t, 3f, 1f)), 36f, wave(t, 0.5f, 0.2f), BatPurple)
    val glow = 0.8f + 0.12f * wave(t, 2f) + 0.08f * wave(t, 0.75f)
    jackOLantern(Offset(128f, 156f), 34f, glow)
}

internal fun DrawScope.bat(at: Offset, span: Float, flap: Float, color: Color, alpha: Float = 1f) {
    val f = flap * span * 0.14f
    val wing = Path().apply {
        moveTo(span * 0.04f, -span * 0.03f)
        quadraticTo(span * 0.24f, -span * 0.2f - f, span * 0.5f, -span * 0.1f - f)
        quadraticTo(span * 0.44f, -span * 0.02f - f * 0.6f, span * 0.38f, span * 0.05f - f * 0.5f)
        quadraticTo(span * 0.32f, -span * 0.01f - f * 0.4f, span * 0.24f, span * 0.07f - f * 0.3f)
        quadraticTo(span * 0.17f, span * 0.01f - f * 0.2f, span * 0.04f, span * 0.08f)
        close()
    }
    translate(at.x, at.y) {
        drawPath(wing, color, alpha = alpha)
        scale(-1f, 1f, pivot = Offset.Zero) { drawPath(wing, color, alpha = alpha) }
        drawOval(color, Offset(-span * 0.065f, -span * 0.09f), Size(span * 0.13f, span * 0.2f), alpha = alpha)
    }
}

internal fun DrawScope.jackOLantern(centre: Offset, r: Float, glow: Float, alpha: Float = 1f) {
    val g = glow.coerceIn(0f, 1f)
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFFFF9800).copy(alpha = 0.5f * g * alpha), Color.Transparent), centre, r * 1.9f),
        r * 1.9f,
        centre,
    )
    val h = r * 1.7f
    val top = centre.y - h / 2
    fun lobe(width: Float, light: Color, dark: Color) =
        drawOval(
            Brush.verticalGradient(listOf(light, Color(0xFFF57C00), dark), top, top + h),
            Offset(centre.x - width / 2, top),
            Size(width, h),
            alpha = alpha,
        )
    lobe(r * 2f, Color(0xFFFFA726), Color(0xFFBF360C))
    lobe(r * 1.3f, Color(0xFFFFB74D), Color(0xFFD84315))
    lobe(r * 0.62f, Color(0xFFFFCC80), Color(0xFFE65100))
    drawRoundRect(
        Color(0xFF5D4037),
        Offset(centre.x - r * 0.1f, top - r * 0.26f),
        Size(r * 0.2f, r * 0.34f),
        CornerRadius(r * 0.06f),
        alpha = alpha,
    )
    fun at(x: Float, y: Float) = Offset(centre.x + x * r, centre.y + y * r)
    val face = Path().apply {
        moveTo(at(-0.56f, -0.06f).x, at(-0.56f, -0.06f).y)
        lineTo(at(-0.18f, -0.06f).x, at(-0.18f, -0.06f).y)
        lineTo(at(-0.34f, -0.4f).x, at(-0.34f, -0.4f).y)
        close()
        moveTo(at(0.56f, -0.06f).x, at(0.56f, -0.06f).y)
        lineTo(at(0.18f, -0.06f).x, at(0.18f, -0.06f).y)
        lineTo(at(0.34f, -0.4f).x, at(0.34f, -0.4f).y)
        close()
        moveTo(at(-0.09f, 0.1f).x, at(-0.09f, 0.1f).y)
        lineTo(at(0.09f, 0.1f).x, at(0.09f, 0.1f).y)
        lineTo(at(0f, -0.04f).x, at(0f, -0.04f).y)
        close()
        moveTo(at(-0.6f, 0.2f).x, at(-0.6f, 0.2f).y)
        lineTo(at(-0.36f, 0.3f).x, at(-0.36f, 0.3f).y)
        lineTo(at(-0.26f, 0.2f).x, at(-0.26f, 0.2f).y)
        lineTo(at(-0.12f, 0.32f).x, at(-0.12f, 0.32f).y)
        lineTo(at(0f, 0.22f).x, at(0f, 0.22f).y)
        lineTo(at(0.12f, 0.32f).x, at(0.12f, 0.32f).y)
        lineTo(at(0.26f, 0.2f).x, at(0.26f, 0.2f).y)
        lineTo(at(0.36f, 0.3f).x, at(0.36f, 0.3f).y)
        lineTo(at(0.6f, 0.2f).x, at(0.6f, 0.2f).y)
        quadraticTo(at(0f, 0.78f).x, at(0f, 0.78f).y, at(-0.6f, 0.2f).x, at(-0.6f, 0.2f).y)
        close()
    }
    drawPath(face, Color(0xFF3E1600), alpha = alpha)
    drawPath(
        face,
        Brush.radialGradient(listOf(Color(0xFFFFFDE7), Color(0xFFFFEB3B), Color(0xFFFFB300)), centre, r * 0.9f),
        alpha = alpha * (0.35f + 0.65f * g),
    )
}

private fun DrawScope.lantern(t: Float) {
    rotate(5f * wave(t, 4f), pivot = Offset(68f, 74f)) {
        drawLine(Color(0xFFC62828), Offset(68f, 74f), Offset(44f, 96f), 1.8f)
        drawRoundRect(goldBrush(34f, 92f, 56f, 98f), Offset(34f, 92f), Size(22f, 6f), CornerRadius(2f))
        drawOval(redBrush(22f, 100f, 62f, 136f), Offset(22f, 100f), Size(40f, 36f))
        drawRoundRect(goldBrush(32f, 134f, 52f, 140f), Offset(32f, 134f), Size(20f, 6f), CornerRadius(2f))
        drawLine(Gold, Offset(38f, 140f), Offset(36f, 160f), 2f, cap = StrokeCap.Round)
        drawLine(Gold, Offset(42f, 140f), Offset(42f, 162f), 2f, cap = StrokeCap.Round)
        drawLine(Gold, Offset(46f, 140f), Offset(48f, 160f), 2f, cap = StrokeCap.Round)
    }
    listOf(Offset(166f, 26f), Offset(192f, 18f), Offset(212f, 26f)).forEach { c ->
        for (i in 0 until 5) {
            val a = i * 2f * PI.toFloat() / 5f - PI.toFloat() / 2f
            drawCircle(Color(0xFFF48FB1), 4f, Offset(c.x + cos(a) * 5f, c.y + sin(a) * 5f))
        }
        drawCircle(Color(0xFFFFD54F), 2.6f, c)
    }
}

private fun goldBrush(x0: Float, y0: Float, x1: Float, y1: Float) =
    Brush.linearGradient(listOf(PaleGold, Gold, Color(0xFFF57F17)), Offset(x0, y0), Offset(x1, y1))

private fun redBrush(x0: Float, y0: Float, x1: Float, y1: Float) =
    Brush.linearGradient(listOf(Color(0xFFEF5350), Color(0xFFB71C1C)), Offset(x0, y0), Offset(x1, y1))

private fun diamond(x0: Float, y0: Float, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) =
    Path().apply {
        moveTo(x0, y0); lineTo(x1, y1); lineTo(x2, y2); lineTo(x3, y3); close()
    }

private fun triangle(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) =
    Path().apply {
        moveTo(x1, y1); lineTo(x2, y2); lineTo(x3, y3); close()
    }

private fun DrawScope.eid(t: Float, green: Boolean) {
    val moon = Path.combine(
        PathOperation.Difference,
        Path().apply { addOval(Rect(Offset(30f, 24f), Size(52f, 52f))) },
        Path().apply { addOval(Rect(Offset(47f, 23f), Size(42f, 42f))) },
    )
    drawPath(
        moon,
        if (green) Brush.linearGradient(listOf(Color(0xFF81C784), Color(0xFF1B5E20)), Offset(30f, 24f), Offset(82f, 76f))
        else goldBrush(30f, 24f, 82f, 76f),
    )
    sparkle(80f, 36f, 8f, Gold, t, 0f)
    sparkle(30f, 24f, 5f, PaleGold, t, 1.1f)
    sparkle(206f, 40f, 6f, PaleGold, t, 2f)

    rotate(5f * wave(t, 4f), pivot = Offset(190f, 66f)) {
        drawLine(Color(0xFFB8860B), Offset(190f, 66f), Offset(222f, 84f), 1.6f)
        drawPath(diamond(216f, 84f, 228f, 84f, 232f, 92f, 212f, 92f), goldBrush(212f, 84f, 232f, 92f))
        val glass = Path().apply {
            moveTo(212f, 92f); lineTo(232f, 92f); lineTo(236f, 118f); lineTo(222f, 132f); lineTo(208f, 118f); close()
        }
        val glow = 0.75f + 0.25f * wave(t, 3f)
        drawPath(
            glass,
            Brush.radialGradient(
                listOf(
                    (if (green) Color(0xFFE8F5E9) else Color(0xFFFFF8E1)).copy(alpha = glow),
                    if (green) Color(0xFF43A047) else Color(0xFFFFB300),
                ),
                center = Offset(222f, 110f),
                radius = 20f,
            ),
        )
        drawPath(glass, Color(0xFFB8860B), style = Stroke(2f))
        drawPath(triangle(216f, 132f, 228f, 132f, 222f, 142f), goldBrush(216f, 132f, 228f, 142f))
    }
}
