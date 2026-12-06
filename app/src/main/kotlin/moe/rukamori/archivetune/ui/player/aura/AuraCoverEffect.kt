/*
 * Noctyra Music (2026)
 * Aura Cover Lighting & Audio-Reactive Waveform Ring
 * Adapted from ChordPlay (https://github.com/code4nigel/ChordPlay, GPL-3.0)
 * and Auris (https://github.com/OreoMuncher45/Auris, GPL-3.0).
 */

package moe.rukamori.archivetune.ui.player.aura

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import moe.rukamori.archivetune.ui.player.visualizer.AudioVisualizerState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun AuraCoverEffect(
    enabled: Boolean,
    waveformRingEnabled: Boolean,
    intensity: Float,
    vibrantColor: Color,
    secondaryColor: Color,
    visualizerState: AudioVisualizerState,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!enabled || intensity <= 0.01f) return

    val infiniteTransition = rememberInfiniteTransition(label = "NoctyraAuraOrbit")
    val orbitDeg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "AuraOrbitAngle",
    )

    val ringPath = remember { Path() }

    Canvas(modifier = modifier) {
        @Suppress("UNUSED_VARIABLE")
        val tick = visualizerState.frameTick
        val bass = if (isPlaying) visualizerState.bassEnergy else 0f
        val mid = if (isPlaying) visualizerState.midEnergy else 0f
        val rms = if (isPlaying) visualizerState.rmsLevel else 0f

        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val minDim = min(size.width, size.height)
        if (minDim <= 0f) return@Canvas

        val clampedIntensity = intensity.coerceIn(0.1f, 1.5f)
        val pulseScale = 1f + bass * 0.18f + rms * 0.08f
        val outerRadius = minDim * 0.66f * pulseScale

        val c1 = vibrantColor.copy(alpha = (0.42f * clampedIntensity * (0.7f + bass * 0.55f)).coerceIn(0f, 0.85f))
        val c2 = lerp(vibrantColor, secondaryColor, 0.55f)
            .copy(alpha = (0.32f * clampedIntensity * (0.65f + mid * 0.55f)).coerceIn(0f, 0.75f))

        rotate(degrees = orbitDeg, pivot = Offset(cx, cy)) {
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to c1,
                    0.52f to c2,
                    1.0f to Color.Transparent,
                    center = Offset(cx - minDim * 0.08f, cy - minDim * 0.06f),
                    radius = outerRadius,
                ),
                radius = outerRadius,
                center = Offset(cx - minDim * 0.08f, cy - minDim * 0.06f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to c2,
                    0.55f to c1.copy(alpha = c1.alpha * 0.55f),
                    1.0f to Color.Transparent,
                    center = Offset(cx + minDim * 0.09f, cy + minDim * 0.07f),
                    radius = outerRadius * 0.94f,
                ),
                radius = outerRadius * 0.94f,
                center = Offset(cx + minDim * 0.09f, cy + minDim * 0.07f),
            )
        }

        if (waveformRingEnabled) {
            val baseRingR = minDim * (0.515f + bass * 0.025f)
            val points = visualizerState.waveform
            if (points.size >= 8) {
                ringPath.reset()
                val n = points.size
                for (i in 0..n) {
                    val idx = i % n
                    val angle = (i.toFloat() / n) * (2f * PI.toFloat()) + (orbitDeg * PI.toFloat() / 360f)
                    val waveDisp = points[idx] * (minDim * 0.042f * clampedIntensity)
                    val r = baseRingR + waveDisp
                    val px = cx + cos(angle) * r
                    val py = cy + sin(angle) * r
                    if (i == 0) ringPath.moveTo(px, py) else ringPath.lineTo(px, py)
                }
                ringPath.close()

                drawPath(
                    path = ringPath,
                    color = vibrantColor.copy(alpha = (0.34f * clampedIntensity + bass * 0.28f).coerceIn(0f, 0.8f)),
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawPath(
                    path = ringPath,
                    color = Color.White.copy(alpha = (0.22f * clampedIntensity + rms * 0.25f).coerceIn(0f, 0.65f)),
                    style = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}
