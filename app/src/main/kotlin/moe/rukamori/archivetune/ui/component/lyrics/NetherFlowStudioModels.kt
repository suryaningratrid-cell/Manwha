/*
 * Noctyra Music — NetherFlow Moods, Font Pairs, Backdrop Shaders & Edge Reactive Frames
 * Ported from volodya-rua/NetherFlow (`index.html`: `MOODS`, `FONT_PAIRS`, `EDGE_STYLES`, `RIM_GLOWS`, WebGL backdrops).
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.component.lyrics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import moe.rukamori.archivetune.designsystem.R as DesignSystemR
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Immutable
internal data class NetherFlowMoodPalette(
    val name: String,
    val bg: Color,
    val a: Color,
    val b: Color,
    val ink: Color,
)

internal val NetherFlowMoods: List<NetherFlowMoodPalette> = listOf(
    NetherFlowMoodPalette("Auto", Color(0xFF06070B), Color(0xFF7DF9FF), Color(0xFFA066FF), Color(0xFFF5F6FA)),
    NetherFlowMoodPalette("Ember", Color(0xFF0B0503), Color(0xFFFF4A1C), Color(0xFFFFB21E), Color(0xFFF6EDE4)),
    NetherFlowMoodPalette("Acid", Color(0xFF040603), Color(0xFFD4FF1A), Color(0xFF18FF9C), Color(0xFFEEF4E2)),
    NetherFlowMoodPalette("Ultra", Color(0xFF07040F), Color(0xFFA066FF), Color(0xFFFF3FB4), Color(0xFFF1EBFF)),
    NetherFlowMoodPalette("Glacier", Color(0xFF02060B), Color(0xFF5CE9FF), Color(0xFF3557FF), Color(0xFFE8F5FF)),
    NetherFlowMoodPalette("Venom", Color(0xFF090306), Color(0xFFFF2357), Color(0xFF7A1FFF), Color(0xFFFBE9EF)),
    NetherFlowMoodPalette("Midnight Drive", Color(0xFF03040C), Color(0xFFFF5EA8), Color(0xFF2B7BFF), Color(0xFFEEF0FF)),
    NetherFlowMoodPalette("Jade", Color(0xFF020806), Color(0xFF00E6A0), Color(0xFF0B6E4F), Color(0xFFE6FFF6)),
    NetherFlowMoodPalette("Solar", Color(0xFF0A0700), Color(0xFFFFD23F), Color(0xFFFF7B00), Color(0xFFFFF7E0)),
    NetherFlowMoodPalette("Rose Quartz", Color(0xFF0B0507), Color(0xFFFFA3C4), Color(0xFFB56CFF), Color(0xFFFFF0F5)),
    NetherFlowMoodPalette("Blood Moon", Color(0xFF070101), Color(0xFFFF1A1A), Color(0xFF5A0000), Color(0xFFF7E6E6)),
    NetherFlowMoodPalette("Deep Sea", Color(0xFF010509), Color(0xFF19C3FF), Color(0xFF00FFD0), Color(0xFFE3F8FF)),
    NetherFlowMoodPalette("Vapor", Color(0xFF06040A), Color(0xFF7DF9FF), Color(0xFFFF71CE), Color(0xFFF5EDFF)),
    NetherFlowMoodPalette("Lime Noir", Color(0xFF050505), Color(0xFFB6FF00), Color(0xFFFFFFFF), Color(0xFFF4F4F4)),
    NetherFlowMoodPalette("Aurora", Color(0xFF020610), Color(0xFF4DFF9A), Color(0xFF9B5CFF), Color(0xFFEAF6FF)),
    NetherFlowMoodPalette("Neon Tokyo", Color(0xFF05030C), Color(0xFFFF2FD6), Color(0xFF00E5FF), Color(0xFFF6ECFF)),
    NetherFlowMoodPalette("Sakura", Color(0xFF0C0608), Color(0xFFFFB7D5), Color(0xFFFF6F91), Color(0xFFFFF2F7)),
    NetherFlowMoodPalette("Inferno", Color(0xFF0B0200), Color(0xFFFF3D00), Color(0xFFFFCC00), Color(0xFFFFF1E6)),
    NetherFlowMoodPalette("Mono", Color(0xFF070707), Color(0xFFFFFFFF), Color(0xFF6E6E6E), Color(0xFFF2F2F2)),
)

// Authentic 8 dual-font pairs from `volodya-rua/NetherFlow` (`FONT_PAIRS`) + Clean
internal val NetherFlowFontPairNames = listOf(
    "Poster",
    "Vogue",
    "Vinyl",
    "Cyber",
    "Arcade",
    "Disco",
    "Deco",
    "Dot",
    "Clean",
)
internal val NetherFlowEdgeStyleNames = listOf("Rim", "Wave", "Bars", "Neon", "Aurora", "Spikes", "Dots", "Frame", "Ripple", "Off")
internal val NetherFlowBackdropNames = listOf("Aurora", "Lava", "Plasma", "Starfield", "Tunnel", "Off")

private val NfAntonFamily = FontFamily(Font(DesignSystemR.font.nf_anton, FontWeight.Normal))
private val NfInstrumentSerifItalicFamily = FontFamily(
    Font(DesignSystemR.font.nf_instrument_serif, FontWeight.Normal, FontStyle.Normal),
    Font(DesignSystemR.font.nf_instrument_serif_italic, FontWeight.Normal, FontStyle.Italic),
)
private val NfAbrilFatfaceFamily = FontFamily(Font(DesignSystemR.font.nf_abril_fatface, FontWeight.Normal))
private val NfPlayfairItalicFamily = FontFamily(Font(DesignSystemR.font.nf_playfair_italic, FontWeight.Bold, FontStyle.Italic))
private val NfUnboundedFamily = FontFamily(Font(DesignSystemR.font.nf_unbounded, FontWeight.Bold))
private val NfDmSerifItalicFamily = FontFamily(Font(DesignSystemR.font.nf_dm_serif_italic, FontWeight.Normal, FontStyle.Italic))
private val NfOrbitronFamily = FontFamily(Font(DesignSystemR.font.nf_orbitron, FontWeight.Bold))
private val NfChakraBoldItalicFamily = FontFamily(Font(DesignSystemR.font.nf_chakra_petch_bold_italic, FontWeight.Bold, FontStyle.Italic))
private val NfPressStartFamily = FontFamily(Font(DesignSystemR.font.nf_press_start_2p, FontWeight.Normal))
private val NfVt323Family = FontFamily(Font(DesignSystemR.font.nf_vt323, FontWeight.Normal))
private val NfMonotonFamily = FontFamily(Font(DesignSystemR.font.nf_monoton, FontWeight.Normal))
private val NfKaushanScriptFamily = FontFamily(Font(DesignSystemR.font.nf_kaushan_script, FontWeight.Normal, FontStyle.Italic))
private val NfLimelightFamily = FontFamily(Font(DesignSystemR.font.nf_limelight, FontWeight.Normal))
private val NfDotoFamily = FontFamily(Font(DesignSystemR.font.melo_doto, FontWeight.Bold))
private val NfSpaceMonoBoldFamily = FontFamily(Font(DesignSystemR.font.nf_space_mono_bold, FontWeight.Bold))
private val NfJakartaCleanFamily = FontFamily(Font(DesignSystemR.font.melo_jakarta_sans, FontWeight.ExtraBold))

@Immutable
internal data class NetherFlowFontSpec(
    val name: String,
    val family: FontFamily,
    val weight: FontWeight,
    val accentFamily: FontFamily,
    val accentWeight: FontWeight = FontWeight.Normal,
    val accentItalic: Boolean = true,
    val accentScale: Float = 1.08f,
    val uppercase: Boolean = true,
    val letterSpacingSp: Float = -0.3f,
)

internal fun resolveNetherFlowFont(name: String): NetherFlowFontSpec = when (name.trim().lowercase(Locale.ROOT)) {
    "vogue", "serif" -> NetherFlowFontSpec(
        name = "Vogue",
        family = NfAbrilFatfaceFamily,
        weight = FontWeight.Normal,
        accentFamily = NfPlayfairItalicFamily,
        accentWeight = FontWeight.Bold,
        accentItalic = true,
        accentScale = 1.08f,
        uppercase = false,
        letterSpacingSp = -0.2f,
    )
    "vinyl", "heavy" -> NetherFlowFontSpec(
        name = "Vinyl",
        family = NfUnboundedFamily,
        weight = FontWeight.Bold,
        accentFamily = NfDmSerifItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.12f,
        uppercase = true,
        letterSpacingSp = -0.5f,
    )
    "cyber" -> NetherFlowFontSpec(
        name = "Cyber",
        family = NfOrbitronFamily,
        weight = FontWeight.Bold,
        accentFamily = NfChakraBoldItalicFamily,
        accentWeight = FontWeight.Bold,
        accentItalic = true,
        accentScale = 1.06f,
        uppercase = true,
        letterSpacingSp = 0.6f,
    )
    "arcade" -> NetherFlowFontSpec(
        name = "Arcade",
        family = NfPressStartFamily,
        weight = FontWeight.Normal,
        accentFamily = NfVt323Family,
        accentWeight = FontWeight.Normal,
        accentItalic = false,
        accentScale = 1.48f,
        uppercase = true,
        letterSpacingSp = 0.4f,
    )
    "disco" -> NetherFlowFontSpec(
        name = "Disco",
        family = NfMonotonFamily,
        weight = FontWeight.Normal,
        accentFamily = NfKaushanScriptFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.16f,
        uppercase = true,
        letterSpacingSp = 0.5f,
    )
    "deco" -> NetherFlowFontSpec(
        name = "Deco",
        family = NfLimelightFamily,
        weight = FontWeight.Normal,
        accentFamily = NfPlayfairItalicFamily,
        accentWeight = FontWeight.Bold,
        accentItalic = true,
        accentScale = 1.08f,
        uppercase = true,
        letterSpacingSp = 0.3f,
    )
    "dot", "mono" -> NetherFlowFontSpec(
        name = "Dot",
        family = NfDotoFamily,
        weight = FontWeight.Bold,
        accentFamily = NfSpaceMonoBoldFamily,
        accentWeight = FontWeight.Bold,
        accentItalic = false,
        accentScale = 0.94f,
        uppercase = true,
        letterSpacingSp = 0.8f,
    )
    "clean" -> NetherFlowFontSpec(
        name = "Clean",
        family = NfJakartaCleanFamily,
        weight = FontWeight.ExtraBold,
        accentFamily = NfJakartaCleanFamily,
        accentWeight = FontWeight.ExtraBold,
        accentItalic = false,
        accentScale = 1.0f,
        uppercase = false,
        letterSpacingSp = -0.3f,
    )
    else -> NetherFlowFontSpec(
        // NetherFlow's "Poster" (`Anton` + `Instrument Serif Italic`)
        name = "Poster",
        family = NfAntonFamily,
        weight = FontWeight.Normal,
        accentFamily = NfInstrumentSerifItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.04f,
        uppercase = true,
        letterSpacingSp = 0.2f,
    )
}

private val NetherStopWords = setOf(
    "the", "and", "for", "that", "with", "you", "your", "are", "was", "but", "not",
    "this", "from", "its", "it's", "i'm", "can", "will", "just", "into", "out", "all",
    "yang", "dan", "aku", "kau", "ini", "itu", "tak", "ada", "dari", "untuk",
)

/**
 * Deterministic NetherFlow `.w.em` editorial contrast picker:
 * Highlights at most 1 focal content word on longer lines when a dual-font Poster/Vogue pair is selected,
 * and stays 100% uniform when `Clean` or `Dot` is active!
 */
internal fun isNetherFlowEmphasizedWord(
    rawText: String,
    wordIndex: Int,
    totalWords: Int,
): Boolean {
    if (totalWords < 4) return false
    val cleaned = rawText.trim { !it.isLetterOrDigit() && it != '\'' }.lowercase(Locale.ROOT)
    if (cleaned.length < 5 || cleaned in NetherStopWords) return false
    return wordIndex == totalWords - 1 || (totalWords >= 7 && wordIndex == totalWords / 2)
}

internal fun resolveNetherFlowMood(name: String, autoAccent: Color): NetherFlowMoodPalette {
    val found = NetherFlowMoods.firstOrNull { it.name.equals(name, ignoreCase = true) }
    if (found != null && found.name != "Auto") return found
    val vibrantA = lerp(autoAccent, Color.White, 0.16f)
    val vibrantB = lerp(autoAccent, Color(0xFF7C4DFF), 0.44f)
    return NetherFlowMoodPalette(
        name = "Auto",
        bg = lerp(Color(0xFF05060A), autoAccent, 0.10f),
        a = vibrantA,
        b = vibrantB,
        ink = Color(0xFFF6F7FB),
    )
}

@Composable
internal fun NetherFlowBackdropCanvas(
    backdropName: String,
    palette: NetherFlowMoodPalette,
    phase: Float,
    beatPulse: Float,
    modifier: Modifier = Modifier,
) {
    if (backdropName.equals("Off", ignoreCase = true)) return
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val minDim = size.minDimension
        // Tinted atmospheric veil so mood colors saturate without crushing album backdrop
        drawRect(color = palette.bg.copy(alpha = 0.56f))

        when (backdropName) {
            "Lava" -> {
                for (i in 0 until 4) {
                    val f = i.toFloat()
                    val cx = w * (0.5f + 0.34f * sin(phase * (0.7f + f * 0.18f) + f * 1.7f))
                    val cy = h * (0.5f + 0.32f * cos(phase * (0.55f + f * 0.21f) + f * 2.1f))
                    val r = minDim * (0.38f + 0.10f * sin(phase * 1.3f + f) + beatPulse * 0.08f)
                    val col = if (i % 2 == 0) palette.a else palette.b
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to col.copy(alpha = 0.30f),
                            0.55f to col.copy(alpha = 0.10f),
                            1f to Color.Transparent,
                            center = Offset(cx, cy),
                            radius = r,
                        ),
                        radius = r,
                        center = Offset(cx, cy),
                    )
                }
            }

            "Plasma" -> {
                val bands = 5
                for (b in 0 until bands) {
                    val t = b / bands.toFloat()
                    val col = lerp(palette.a, palette.b, 0.5f + 0.5f * sin(phase + b * 1.1f))
                    val path = Path()
                    val baseY = h * (0.18f + 0.64f * t)
                    path.moveTo(0f, baseY)
                    val steps = 20
                    for (s in 1..steps) {
                        val x = w * s / steps.toFloat()
                        val y = baseY + sin(s * 0.45f + phase * 2.1f + b) * (28f + beatPulse * 24f)
                        path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = col.copy(alpha = 0.22f),
                        style = Stroke(width = minDim * 0.08f, cap = StrokeCap.Round),
                    )
                }
            }

            "Starfield" -> {
                val cx = w * 0.5f
                val cy = h * 0.48f
                for (i in 0 until 64) {
                    val seed = i * 97.13f
                    val ang = (seed % 6.28318f)
                    val travel = ((phase * 0.42f + (i % 17) / 17f) % 1f)
                    val dist = travel * travel * minDim * 0.78f
                    val sx = cx + cos(ang) * dist
                    val sy = cy + sin(ang) * dist
                    val col = if (i % 3 == 0) palette.a else if (i % 3 == 1) palette.b else palette.ink
                    drawCircle(
                        color = col.copy(alpha = (0.15f + 0.75f * travel).coerceIn(0f, 0.85f)),
                        radius = (1.2f + 3.4f * travel),
                        center = Offset(sx, sy),
                    )
                }
            }

            "Tunnel" -> {
                val cx = w * 0.5f
                val cy = h * 0.48f
                for (rIdx in 0 until 8) {
                    val prog = ((phase * 0.35f + rIdx / 8f) % 1f)
                    val rad = (prog * prog * minDim * 0.78f).coerceAtLeast(8f)
                    val col = if (rIdx % 2 == 0) palette.a else palette.b
                    drawCircle(
                        color = col.copy(alpha = (1f - prog) * 0.28f),
                        radius = rad,
                        center = Offset(cx, cy),
                        style = Stroke(width = (1.5f + prog * 5f)),
                    )
                }
            }

            else -> {
                // "Aurora" default ribbons
                val c1 = Offset(w * (0.32f + 0.22f * sin(phase * 0.8f)), h * (0.30f + 0.12f * cos(phase * 0.6f)))
                val c2 = Offset(w * (0.70f + 0.20f * cos(phase * 0.7f)), h * (0.64f + 0.14f * sin(phase * 0.9f)))
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to palette.a.copy(alpha = 0.26f + beatPulse * 0.08f),
                        0.6f to palette.a.copy(alpha = 0.06f),
                        1f to Color.Transparent,
                        center = c1,
                        radius = minDim * 0.68f,
                    ),
                    radius = minDim * 0.68f,
                    center = c1,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to palette.b.copy(alpha = 0.24f + beatPulse * 0.08f),
                        0.6f to palette.b.copy(alpha = 0.06f),
                        1f to Color.Transparent,
                        center = c2,
                        radius = minDim * 0.65f,
                    ),
                    radius = minDim * 0.65f,
                    center = c2,
                )
            }
        }
    }
}

@Composable
internal fun NetherFlowEdgeFrameCanvas(
    edgeStyle: String,
    palette: NetherFlowMoodPalette,
    phase: Float,
    beatPulse: Float,
    modifier: Modifier = Modifier,
) {
    if (edgeStyle.equals("Off", ignoreCase = true)) return
    Canvas(modifier = modifier.fillMaxSize()) {
        drawNetherFlowEdges(edgeStyle, palette, phase, beatPulse)
    }
}

private fun DrawScope.drawNetherFlowEdges(
    edgeStyle: String,
    palette: NetherFlowMoodPalette,
    phase: Float,
    beatPulse: Float,
) {
    val w = size.width
    val h = size.height
    val corner = 28.dp.toPx()

    when (edgeStyle) {
        "Rim", "Aurora" -> {
            val depth = (22.dp.toPx() * (1f + beatPulse * 0.45f))
            val mix = 0.5f + 0.5f * sin(phase * 1.4f)
            val topCol = lerp(palette.a, palette.b, mix)
            val botCol = lerp(palette.b, palette.a, mix)
            val alpha = if (edgeStyle == "Aurora") 0.36f else 0.28f
            drawRect(
                brush = Brush.verticalGradient(listOf(topCol.copy(alpha = alpha), Color.Transparent), 0f, depth * 2.2f),
                size = Size(w, depth * 2.2f),
            )
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, botCol.copy(alpha = alpha)), h - depth * 2.2f, h),
                topLeft = Offset(0f, h - depth * 2.2f),
                size = Size(w, depth * 2.2f),
            )
            drawRect(
                brush = Brush.horizontalGradient(listOf(topCol.copy(alpha = alpha * 0.85f), Color.Transparent), 0f, depth * 1.6f),
                size = Size(depth * 1.6f, h),
            )
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, botCol.copy(alpha = alpha * 0.85f)), w - depth * 1.6f, w),
                topLeft = Offset(w - depth * 1.6f, 0f),
                size = Size(depth * 1.6f, h),
            )
        }

        "Neon", "Frame" -> {
            val pad = 6.dp.toPx()
            val strokeW = if (edgeStyle == "Neon") (2.6.dp.toPx() + beatPulse * 2.dp.toPx()) else 1.6.dp.toPx()
            val brush = Brush.sweepGradient(
                0.0f to palette.a,
                0.5f to palette.b,
                1.0f to palette.a,
                center = Offset(w * 0.5f, h * 0.5f),
            )
            if (edgeStyle == "Neon") {
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2f, h - pad * 2f),
                    cornerRadius = CornerRadius(corner, corner),
                    alpha = 0.24f + beatPulse * 0.18f,
                    style = Stroke(width = strokeW * 3.5f),
                )
            }
            drawRoundRect(
                brush = brush,
                topLeft = Offset(pad, pad),
                size = Size(w - pad * 2f, h - pad * 2f),
                cornerRadius = CornerRadius(corner, corner),
                alpha = 0.72f,
                style = Stroke(width = strokeW),
            )
        }

        "Wave", "Ripple" -> {
            val amp = (6.dp.toPx() + beatPulse * 10.dp.toPx())
            val steps = 42
            for (side in 0..1) {
                val p = Path()
                val baseY = if (side == 0) 10.dp.toPx() else h - 10.dp.toPx()
                val dir = if (side == 0) 1f else -1f
                for (i in 0..steps) {
                    val x = w * i / steps.toFloat()
                    val env = sin((i / steps.toFloat()) * PI).toFloat()
                    val y = baseY + dir * amp * env * (0.5f + 0.5f * sin(i * 0.55f + phase * 4.2f + side * 1.8f))
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                val col = if (side == 0) palette.a else palette.b
                drawPath(p, col.copy(alpha = 0.68f), style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
            }
        }

        "Bars", "Spikes" -> {
            val count = 28
            val barW = if (edgeStyle == "Spikes") 2.dp.toPx() else 4.dp.toPx()
            val maxLen = (14.dp.toPx() + beatPulse * 18.dp.toPx())
            for (i in 0 until count) {
                val t = (i + 0.5f) / count.toFloat()
                val y = h * (0.10f + 0.80f * t)
                val energy = abs(sin(i * 0.75f + phase * 4.8f)) * (0.35f + 0.65f * beatPulse)
                val len = 3.dp.toPx() + maxLen * energy
                val col = lerp(palette.a, palette.b, t)
                drawLine(col.copy(alpha = 0.72f), Offset(4.dp.toPx(), y), Offset(4.dp.toPx() + len, y), strokeWidth = barW, cap = StrokeCap.Round)
                drawLine(col.copy(alpha = 0.72f), Offset(w - 4.dp.toPx(), y), Offset(w - 4.dp.toPx() - len, y), strokeWidth = barW, cap = StrokeCap.Round)
            }
        }

        "Dots" -> {
            val count = 22
            for (i in 0 until count) {
                val t = (i + 0.5f) / count.toFloat()
                val pulse = 0.45f + 0.55f * abs(sin(i * 0.65f + phase * 3.6f))
                val r = (2.dp.toPx() + 3.dp.toPx() * pulse * (0.6f + 0.4f * beatPulse))
                val col = lerp(palette.a, palette.b, t).copy(alpha = 0.68f)
                drawCircle(col, r, Offset(8.dp.toPx(), h * (0.10f + 0.80f * t)))
                drawCircle(col, r, Offset(w - 8.dp.toPx(), h * (0.10f + 0.80f * t)))
            }
        }
    }
}
