/*
 * Noctyra Music (2026)
 * N-Zik Multi-Style Audio Visualizer Canvas Painters
 * Ported & enhanced from N-Zik (https://github.com/N-Zik-Group/N-Zik, GPL-3.0)
 */

package moe.rukamori.archivetune.ui.player.visualizer

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import moe.rukamori.archivetune.constants.NoctyraVisualizerType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun NoctyraVisualizerOverlay(
    type: NoctyraVisualizerType,
    visualizerState: AudioVisualizerState,
    accentColor: Color,
    secondaryColor: Color = Color.White,
    modifier: Modifier = Modifier,
    alphaMultiplier: Float = 1f,
) {
    if (type == NoctyraVisualizerType.DISABLED ||
        type == NoctyraVisualizerType.M3E_GEOMETRY ||
        alphaMultiplier <= 0.01f
    ) return

    val reusablePath = remember { Path() }
    val reusableMirrorPath = remember { Path() }

    Canvas(modifier = modifier) {
        // Observe frameTick inside draw phase only — zero recomposition!
        @Suppress("UNUSED_VARIABLE")
        val tick = visualizerState.frameTick
        val primary = accentColor.copy(alpha = (0.85f * alphaMultiplier).coerceIn(0f, 1f))
        val secondary = lerp(accentColor, secondaryColor, 0.45f)
            .copy(alpha = (0.68f * alphaMultiplier).coerceIn(0f, 1f))

        when (type) {
            NoctyraVisualizerType.DISABLED,
            NoctyraVisualizerType.M3E_GEOMETRY -> Unit
            NoctyraVisualizerType.M3E_AND_FANCY,
            NoctyraVisualizerType.FANCY -> drawFancySpectrum(visualizerState, primary, secondary, reusablePath)
            NoctyraVisualizerType.CIRCULAR -> drawCircularHalo(visualizerState, primary, secondary, dualSide = false)
            NoctyraVisualizerType.DOUBLESIDE_CIRCULAR -> drawCircularHalo(visualizerState, primary, secondary, dualSide = true)
            NoctyraVisualizerType.STACKED -> drawStackedLedBars(visualizerState, primary, secondary)
            NoctyraVisualizerType.FULL -> drawFullHorizonBars(visualizerState, primary, secondary)
            NoctyraVisualizerType.ONESIDE -> drawEdgeBars(visualizerState, primary, secondary, mirrored = false)
            NoctyraVisualizerType.DOUBLESIDE -> drawEdgeBars(visualizerState, primary, secondary, mirrored = true)
            NoctyraVisualizerType.ANALOG_WAVE -> drawAnalogOscilloscope(visualizerState, primary, secondary, reusablePath, reusableMirrorPath)
        }
    }
}

private fun DrawScope.drawFancySpectrum(
    state: AudioVisualizerState,
    primary: Color,
    secondary: Color,
    path: Path,
) {
    val count = state.bandCount
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f || count < 4) return

    val maxRise = h * 0.44f
    val baseY = h
    val stepX = w / (count - 1).toFloat()

    path.reset()
    path.moveTo(0f, baseY)
    var prevX = 0f
    var prevY = baseY - state.bands[0] * maxRise
    path.lineTo(prevX, prevY)

    for (i in 1 until count) {
        val x = i * stepX
        val y = baseY - state.bands[i] * maxRise
        val midX = (prevX + x) * 0.5f
        path.quadraticTo(prevX, prevY, midX, (prevY + y) * 0.5f)
        prevX = x
        prevY = y
    }
    path.lineTo(w, prevY)
    path.lineTo(w, baseY)
    path.close()

    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            0f to primary.copy(alpha = primary.alpha * 0.55f),
            0.65f to secondary.copy(alpha = secondary.alpha * 0.25f),
            1f to Color.Transparent,
            startY = baseY - maxRise,
            endY = baseY,
        ),
    )

    val barSlot = w / count
    val barWidth = (barSlot * 0.46f).coerceAtLeast(2f)
    for (i in 0 until count) {
        val mag = state.bands[i]
        val barH = (mag * maxRise * 0.92f).coerceAtLeast(2f)
        val x = i * barSlot + (barSlot - barWidth) * 0.5f
        val top = baseY - barH
        val c = lerp(primary, secondary, i.toFloat() / count)
        drawRoundRect(
            color = c,
            topLeft = Offset(x, top),
            size = Size(barWidth, barH),
            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
        )
        val capY = baseY - (state.peakCaps[i] * maxRise * 0.96f) - barWidth
        if (capY < top - 2f) {
            drawCircle(
                color = secondary,
                radius = barWidth * 0.45f,
                center = Offset(x + barWidth * 0.5f, capY),
            )
        }
    }
}

private fun DrawScope.drawCircularHalo(
    state: AudioVisualizerState,
    primary: Color,
    secondary: Color,
    dualSide: Boolean,
) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val minDim = min(size.width, size.height)
    if (minDim <= 0f) return

    val baseRadius = minDim * (0.37f + state.bassEnergy * 0.025f)
    val maxSpike = minDim * 0.125f
    val totalSpokes = state.bandCount * 2
    val strokeW = ((2f * PI.toFloat() * baseRadius) / (totalSpokes * 2.1f)).coerceIn(2f, 6f)

    drawCircle(
        color = primary.copy(alpha = primary.alpha * (0.18f + state.bassEnergy * 0.28f)),
        radius = baseRadius,
        center = Offset(cx, cy),
        style = Stroke(width = strokeW * 0.8f),
    )

    for (s in 0 until totalSpokes) {
        val bandIdx = if (s < state.bandCount) s else (totalSpokes - 1 - s)
        val amp = state.bands[bandIdx]
        val angleRad = (s.toFloat() / totalSpokes) * (2f * PI.toFloat()) - (PI.toFloat() / 2f)
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)

        val outerLen = (amp * maxSpike).coerceAtLeast(strokeW)
        val innerLen = if (dualSide) (amp * maxSpike * 0.55f).coerceAtLeast(strokeW * 0.5f) else 0f
        val rStart = (baseRadius - innerLen).coerceAtLeast(minDim * 0.12f)
        val rEnd = baseRadius + outerLen

        val spokeColor = lerp(primary, secondary, bandIdx.toFloat() / state.bandCount)
        drawLine(
            color = spokeColor,
            start = Offset(cx + cosA * rStart, cy + sinA * rStart),
            end = Offset(cx + cosA * rEnd, cy + sinA * rEnd),
            strokeWidth = strokeW,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawStackedLedBars(
    state: AudioVisualizerState,
    primary: Color,
    secondary: Color,
) {
    val cols = 28
    val rows = 12
    val w = size.width
    val h = size.height * 0.42f
    val baseY = size.height
    if (w <= 0f || h <= 0f) return

    val colSlot = w / cols
    val cellW = (colSlot * 0.68f).coerceAtLeast(3f)
    val rowSlot = h / rows
    val cellH = (rowSlot * 0.64f).coerceAtLeast(2f)

    for (c in 0 until cols) {
        val bandIdx = ((c.toFloat() / cols) * (state.bandCount - 1)).toInt()
        val mag = state.bands[bandIdx]
        val litRows = (mag * rows).toInt().coerceIn(0, rows)
        val x = c * colSlot + (colSlot - cellW) * 0.5f

        for (r in 0 until litRows) {
            val y = baseY - (r + 1) * rowSlot + (rowSlot - cellH) * 0.5f
            val rowFraction = r.toFloat() / rows
            val cellColor = lerp(primary, secondary, rowFraction)
            drawRoundRect(
                color = cellColor,
                topLeft = Offset(x, y),
                size = Size(cellW, cellH),
                cornerRadius = CornerRadius(cellH * 0.4f, cellH * 0.4f),
            )
        }
    }
}

private fun DrawScope.drawFullHorizonBars(
    state: AudioVisualizerState,
    primary: Color,
    secondary: Color,
) {
    val count = state.bandCount
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val slot = w / count
    val barW = (slot * 0.56f).coerceAtLeast(2f)
    for (i in 0 until count) {
        val mag = state.bands[i]
        val barH = (mag * h * 0.78f).coerceAtLeast(3f)
        val x = i * slot + (slot - barW) * 0.5f
        val y = h - barH
        drawRoundRect(
            brush = Brush.verticalGradient(
                0f to secondary,
                1f to primary.copy(alpha = primary.alpha * 0.35f),
                startY = y,
                endY = h,
            ),
            topLeft = Offset(x, y),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(barW / 2f, barW / 2f),
        )
    }
}

private fun DrawScope.drawEdgeBars(
    state: AudioVisualizerState,
    primary: Color,
    secondary: Color,
    mirrored: Boolean,
) {
    val count = state.bandCount
    val w = size.width
    val cy = if (mirrored) size.height * 0.5f else size.height
    val maxSpan = if (mirrored) size.height * 0.34f else size.height * 0.40f
    if (w <= 0f || maxSpan <= 0f) return

    val slot = w / count
    val barW = (slot * 0.54f).coerceAtLeast(2f)
    for (i in 0 until count) {
        val amp = (state.bands[i] * maxSpan).coerceAtLeast(2f)
        val x = i * slot + (slot - barW) * 0.5f
        val color = lerp(primary, secondary, i.toFloat() / count)
        if (mirrored) {
            drawRoundRect(
                color = color,
                topLeft = Offset(x, cy - amp),
                size = Size(barW, amp * 2f),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f),
            )
        } else {
            drawRoundRect(
                color = color,
                topLeft = Offset(x, cy - amp),
                size = Size(barW, amp),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f),
            )
        }
    }
}

private fun DrawScope.drawAnalogOscilloscope(
    state: AudioVisualizerState,
    primary: Color,
    secondary: Color,
    path: Path,
    glowPath: Path,
) {
    val pts = state.waveform
    val w = size.width
    val cy = size.height * 0.5f
    val ampScale = size.height * 0.34f
    if (w <= 0f || pts.size < 4) return

    path.reset()
    val stepX = w / (pts.size - 1).toFloat()
    var prevX = 0f
    var prevY = cy + pts[0] * ampScale
    path.moveTo(prevX, prevY)

    for (i in 1 until pts.size) {
        val x = i * stepX
        val y = cy + pts[i] * ampScale
        val midX = (prevX + x) * 0.5f
        path.quadraticTo(prevX, prevY, midX, (prevY + y) * 0.5f)
        prevX = x
        prevY = y
    }
    path.lineTo(w, prevY)

    glowPath.reset()
    glowPath.addPath(path)

    drawPath(
        path = glowPath,
        color = primary.copy(alpha = primary.alpha * 0.28f),
        style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawPath(
        path = path,
        brush = Brush.horizontalGradient(listOf(primary, secondary, primary)),
        style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
