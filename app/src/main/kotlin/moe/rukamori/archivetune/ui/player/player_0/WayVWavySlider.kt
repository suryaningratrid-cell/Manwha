/*
 * Noctyra Music (2026)
 * WayV / SpatialFlow Wavy Music Slider + Optional Seekbar Spectrum Overlay
 * Ported from MythicalSHUB/SpatialFlow WavyMusicSlider.kt (Apache-2.0)
 * and N-Zik SeekBarVisualizer (GPL-3.0).
 */

package moe.rukamori.archivetune.ui.player.player_0

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import moe.rukamori.archivetune.constants.SliderStyle
import moe.rukamori.archivetune.ui.player.visualizer.AudioVisualizerState
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun WayVWavySlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeStarted: () -> Unit,
    onValueChangeFinished: () -> Unit,
    accentColor: Color,
    progressFractionProvider: () -> Float,
    trackKey: String,
    markerMs: Long?,
    durationMs: Long,
    maxRange: Float,
    isPlaying: Boolean,
    sliderStyle: SliderStyle = SliderStyle.Wavy,
    seekBarVisualizerState: AudioVisualizerState? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var isPressed by remember { mutableStateOf(false) }
    var isDragged by remember { mutableStateOf(false) }
    val isInteracting = isPressed || isDragged

    val isWavyMode = sliderStyle == SliderStyle.Wavy || sliderStyle == SliderStyle.Circular
    val targetWaveAmpFraction = if (isWavyMode && isPlaying && !isInteracting) 1f else 0f
    val waveAmplitudeFactor by animateFloatAsState(
        targetValue = targetWaveAmpFraction,
        animationSpec = tween(durationMillis = 320),
        label = "WayVAmplitudeFactor",
    )

    val phaseTransition = rememberInfiniteTransition(label = "WayVPhaseTransition")
    val wavePhaseRad by phaseTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "WayVPhaseRad",
    )

    val targetMarkerStart = if (markerMs != null && durationMs > 0L && maxRange > 0f) {
        (markerMs / maxRange).coerceIn(0f, 1f)
    } else {
        1f
    }
    val markerStartAnimatable = remember(trackKey, durationMs) { Animatable(targetMarkerStart) }
    LaunchedEffect(trackKey, durationMs, targetMarkerStart) {
        markerStartAnimatable.animateTo(
            targetValue = targetMarkerStart,
            animationSpec = tween(durationMillis = 220, easing = LinearEasing),
        )
    }

    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnValueChangeStarted by rememberUpdatedState(onValueChangeStarted)
    val currentOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)
    val currentValueRange by rememberUpdatedState(valueRange)

    val rangeSpan = valueRange.endInclusive - valueRange.start
    val currentFraction = if (rangeSpan > 0f) {
        ((value - valueRange.start) / rangeSpan).coerceIn(0f, 1f)
    } else {
        0f
    }

    val wavePath = remember { Path() }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(currentFraction, 0f..1f)
            }
            .then(
                if (enabled) {
                    Modifier
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isPressed = true
                                    val released = tryAwaitRelease()
                                    isPressed = false
                                    if (released) {
                                        currentOnValueChangeFinished()
                                    }
                                },
                                onTap = { offset ->
                                    currentOnValueChangeStarted()
                                    val range = currentValueRange
                                    val span = range.endInclusive - range.start
                                    val fraction = if (size.width > 0) (offset.x / size.width.toFloat()).coerceIn(0f, 1f) else 0f
                                    val newValue = if (span > 0f) (range.start + fraction * span).coerceIn(range) else range.start
                                    currentOnValueChange(newValue)
                                    currentOnValueChangeFinished()
                                },
                            )
                        }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    isPressed = false
                                    isDragged = true
                                    currentOnValueChangeStarted()
                                    val range = currentValueRange
                                    val span = range.endInclusive - range.start
                                    val fraction = if (size.width > 0) (offset.x / size.width.toFloat()).coerceIn(0f, 1f) else 0f
                                    val newValue = if (span > 0f) (range.start + fraction * span).coerceIn(range) else range.start
                                    currentOnValueChange(newValue)
                                },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    val range = currentValueRange
                                    val span = range.endInclusive - range.start
                                    val fraction = if (size.width > 0) (change.position.x / size.width.toFloat()).coerceIn(0f, 1f) else 0f
                                    val newValue = if (span > 0f) (range.start + fraction * span).coerceIn(range) else range.start
                                    currentOnValueChange(newValue)
                                },
                                onDragEnd = {
                                    isDragged = false
                                    currentOnValueChangeFinished()
                                },
                                onDragCancel = {
                                    isDragged = false
                                    currentOnValueChangeFinished()
                                },
                            )
                        }
                } else {
                    Modifier
                }
            ),
    ) {
        val cy = size.height * 0.5f
        val widthPx = size.width
        if (widthPx <= 0f) return@Canvas

        val progressFraction = progressFractionProvider().coerceIn(0f, 1f)
        val activeX = widthPx * progressFraction

        // Optional N-Zik SeekBar Spectrum Bars behind the slider
        if (seekBarVisualizerState != null) {
            @Suppress("UNUSED_VARIABLE")
            val tick = seekBarVisualizerState.frameTick
            val n = seekBarVisualizerState.bandCount
            val slotW = widthPx / n
            val barW = (slotW * 0.55f).coerceAtLeast(1.5f)
            val maxBarHalf = size.height * 0.42f
            for (i in 0 until n) {
                val bx = i * slotW + (slotW - barW) * 0.5f
                val bh = (seekBarVisualizerState.bands[i] * maxBarHalf).coerceAtLeast(1f)
                val barColor = if (bx <= activeX) {
                    accentColor.copy(alpha = 0.42f)
                } else {
                    Color.White.copy(alpha = 0.16f)
                }
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(bx, cy - bh),
                    size = Size(barW, bh * 2f),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                )
            }
        }

        val strokePx = when (sliderStyle) {
            SliderStyle.Thick -> if (isInteracting) 10.dp.toPx() else 7.dp.toPx()
            SliderStyle.Simple -> 2.5.dp.toPx()
            else -> if (isInteracting) 5.5.dp.toPx() else 3.6.dp.toPx()
        }

        // Inactive remainder track
        val inactiveStart = (activeX + 6.dp.toPx()).coerceAtMost(widthPx)
        if (inactiveStart < widthPx) {
            drawLine(
                color = Color.White.copy(alpha = 0.22f),
                start = Offset(inactiveStart, cy),
                end = Offset(widthPx, cy),
                strokeWidth = strokePx,
                cap = StrokeCap.Round,
            )
        }

        // Crossfade / Transition marker
        val animatedMarkerStart = markerStartAnimatable.value
        if (animatedMarkerStart < 0.999f) {
            val mx = (widthPx * animatedMarkerStart).coerceIn(0f, widthPx)
            drawRoundRect(
                color = accentColor.copy(alpha = 0.42f),
                topLeft = Offset(mx, cy - strokePx * 0.65f),
                size = Size((widthPx - mx).coerceAtLeast(0f), strokePx * 1.3f),
                cornerRadius = CornerRadius(strokePx, strokePx),
            )
        }

        // Active WayV wavy segment (or straight line when flattened)
        val maxAmpPx = 2.8.dp.toPx() * waveAmplitudeFactor
        val wavelengthPx = 46.dp.toPx().coerceAtLeast(12f)

        if (activeX > 1f) {
            if (maxAmpPx <= 0.15f) {
                drawLine(
                    color = accentColor,
                    start = Offset(0f, cy),
                    end = Offset(activeX, cy),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round,
                )
            } else {
                wavePath.reset()
                val stepPx = 3.dp.toPx().coerceAtLeast(2f)
                var x = 0f
                var first = true
                while (x <= activeX) {
                    // Taper wave amplitude near both ends so it meets thumb & start smoothly
                    val edgeFade = (minOf(x, activeX - x) / 14.dp.toPx()).coerceIn(0f, 1f)
                    val angle = ((x / wavelengthPx) * 2f * PI.toFloat()) - wavePhaseRad
                    val y = cy + sin(angle) * maxAmpPx * edgeFade
                    if (first) {
                        wavePath.moveTo(x, y)
                        first = false
                    } else {
                        wavePath.lineTo(x, y)
                    }
                    x += stepPx
                }
                wavePath.lineTo(activeX, cy)
                drawPath(
                    path = wavePath,
                    color = accentColor,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }

        // Playhead thumb pill / glow dot
        if (sliderStyle != SliderStyle.Simple || isInteracting) {
            val thumbRadius = if (isInteracting) 7.5.dp.toPx() else 5.2.dp.toPx()
            if (isInteracting || isWavyMode) {
                drawCircle(
                    color = accentColor.copy(alpha = 0.28f),
                    radius = thumbRadius * 1.75f,
                    center = Offset(activeX.coerceIn(thumbRadius, widthPx - thumbRadius), cy),
                )
            }
            drawCircle(
                color = accentColor,
                radius = thumbRadius,
                center = Offset(activeX.coerceIn(thumbRadius, widthPx - thumbRadius), cy),
            )
        }
    }
}
