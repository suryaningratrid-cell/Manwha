/*
 * Noctyra Music — SpatialFlow WavyMusicSlider
 * Faithfully ported from MythicalSHUB/SpatialFlow (`WavyMusicSlider.kt`, Apache-2.0)
 * with Crossfade transition marker & optional N-Zik Seekbar Spectrum bars.
 */

package moe.rukamori.archivetune.ui.player.player_0

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.sin
import moe.rukamori.archivetune.constants.SliderStyle
import moe.rukamori.archivetune.ui.player.visualizer.AudioVisualizerState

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
    enabled: Boolean = true,
    trackHeight: Dp = 4.dp,
    thumbRadius: Dp = 7.dp,
    waveAmplitudeWhenPlaying: Dp = 2.6.dp,
    waveLength: Dp = 48.dp,
    waveAnimationDuration: Int = 2200,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val hapticFeedback = LocalHapticFeedback.current

    val rangeSpan = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val normalizedValue = ((value - valueRange.start) / rangeSpan).coerceIn(0f, 1f)

    var isDragging by remember { mutableStateOf(false) }
    var dragNormalized by remember { mutableFloatStateOf(normalizedValue) }
    var lastHapticStep by remember { mutableIntStateOf(-1) }

    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnStarted by rememberUpdatedState(onValueChangeStarted)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val currentRange by rememberUpdatedState(valueRange)

    // SpatialFlow M3 Expressive spring interpolation + track-reset spring
    val springProgress = remember { Animatable(normalizedValue) }
    LaunchedEffect(normalizedValue, isDragging, trackKey) {
        if (isDragging) {
            springProgress.snapTo(dragNormalized)
        } else {
            val current = springProgress.value
            val isResetJump = current > 0.25f && normalizedValue < 0.04f
            if (isResetJump) {
                springProgress.animateTo(
                    targetValue = normalizedValue,
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 200f),
                )
            } else {
                springProgress.animateTo(
                    targetValue = normalizedValue,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = 380f,
                    ),
                )
            }
        }
    }

    val effectiveFraction = if (isDragging) dragNormalized else springProgress.value.coerceIn(0f, 1f)

    // SpatialFlow wave flatten on pause OR drag (`tween(300, FastOutSlowInEasing)`)
    val isWaveActive = enabled && isPlaying && !isDragging && sliderStyle != SliderStyle.Standard
    val targetAmplitude = when {
        !isWaveActive -> 0.dp
        sliderStyle == SliderStyle.Simple -> 1.6.dp
        sliderStyle == SliderStyle.Thick -> 3.2.dp
        else -> waveAmplitudeWhenPlaying
    }
    val animatedAmplitude by animateDpAsState(
        targetValue = targetAmplitude,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "SpatialFlowWaveAmplitude",
    )

    // Continuous 2π phase sweep (`waveAnimationDuration = 2200ms`)
    val infiniteTransition = rememberInfiniteTransition(label = "SpatialFlowWavePhase")
    val phaseShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = waveAnimationDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "SpatialFlowPhaseShift",
    )

    // SpatialFlow thumb morph: circular dot at rest -> vertical pill with 4dp track gap when dragged!
    val thumbInteractionFraction by animateFloatAsState(
        targetValue = if (isDragging) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "SpatialFlowThumbMorph",
    )

    val effectiveThumbRadius = when (sliderStyle) {
        SliderStyle.Simple -> 5.dp
        SliderStyle.Thick -> 8.5.dp
        else -> thumbRadius
    }
    val effectiveTrackHeight = when (sliderStyle) {
        SliderStyle.Simple -> 3.dp
        SliderStyle.Thick -> 6.dp
        else -> trackHeight
    }
    val thumbLineHeight = (effectiveThumbRadius * 2) + 8.dp
    val containerHeight = maxOf(
        PlayerSeekBarDefaults.TouchTargetHeight,
        thumbLineHeight + 6.dp,
        if (seekBarVisualizerState != null) 34.dp else 28.dp,
    )

    val trackHeightPx = with(density) { effectiveTrackHeight.toPx() }
    val thumbRadiusPx = with(density) { effectiveThumbRadius.toPx() }
    val thumbLineHeightPx = with(density) { thumbLineHeight.toPx() }
    val thumbGapPx = with(density) { 4.dp.toPx() }
    val amplitudePx = with(density) { animatedAmplitude.toPx() }
    val waveLengthPx = with(density) { waveLength.toPx() }

    val wavePath = remember { Path() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(containerHeight)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = value.coerceIn(valueRange.start, valueRange.endInclusive),
                    range = valueRange,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val horizontalInset = max(thumbRadiusPx, trackHeightPx)
        val usableWidth = (widthPx - horizontalInset * 2f).coerceAtLeast(1f)

        fun xToNormalized(x: Float): Float =
            ((x - horizontalInset) / usableWidth).coerceIn(0f, 1f)

        fun normalizedToValue(norm: Float): Float =
            currentRange.start + norm * (currentRange.endInclusive - currentRange.start)

        val gestureModifier = if (enabled) {
            Modifier
                .pointerInput(usableWidth) {
                    detectTapGestures { offset ->
                        val norm = xToNormalized(offset.x)
                        dragNormalized = norm
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        currentOnStarted()
                        currentOnValueChange(normalizedToValue(norm))
                        currentOnFinished()
                    }
                }
                .pointerInput(usableWidth) {
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            isDragging = true
                            val norm = xToNormalized(startOffset.x)
                            dragNormalized = norm
                            lastHapticStep = (norm * 50).toInt()
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentOnStarted()
                            currentOnValueChange(normalizedToValue(norm))
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val norm = xToNormalized(change.position.x)
                            dragNormalized = norm
                            val step = (norm * 50).toInt()
                            if (step != lastHapticStep) {
                                lastHapticStep = step
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            currentOnValueChange(normalizedToValue(norm))
                        },
                        onDragEnd = {
                            isDragging = false
                            lastHapticStep = -1
                            currentOnFinished()
                        },
                        onDragCancel = {
                            isDragging = false
                            lastHapticStep = -1
                            currentOnFinished()
                        },
                    )
                }
        } else {
            Modifier
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(gestureModifier),
        ) {
            // Optional N-Zik Seekbar Spectrum overlay behind track
            if (seekBarVisualizerState != null) {
                @Suppress("UNUSED_VARIABLE")
                val tick = seekBarVisualizerState.frameTick
                drawSeekBarSpectrum(
                    vis = seekBarVisualizerState,
                    accentColor = accentColor,
                    progressFraction = effectiveFraction,
                    leftInset = horizontalInset,
                    rightInset = size.width - horizontalInset,
                )
            }

            val centerY = size.height / 2f
            val trackLeft = horizontalInset
            val trackRight = size.width - horizontalInset
            val activeEnd = trackLeft + usableWidth * effectiveFraction

            // SpatialFlow thumb dimensions & 4dp interaction gap
            val currentThumbWidth = lerpFloat(
                start = thumbRadiusPx * 2f,
                stop = trackHeightPx * 1.45f,
                fraction = thumbInteractionFraction,
            )
            val currentThumbHeight = lerpFloat(
                start = thumbRadiusPx * 2f,
                stop = thumbLineHeightPx,
                fraction = thumbInteractionFraction,
            )
            val currentGap = thumbGapPx * thumbInteractionFraction
            val thumbHalfWidthWithGap = (currentThumbWidth / 2f) + currentGap

            val activeWaveRight = (activeEnd - thumbHalfWidthWithGap).coerceAtLeast(trackLeft)
            val inactiveLeft = (activeEnd + thumbHalfWidthWithGap).coerceAtMost(trackRight)

            // 1. Inactive Track
            if (inactiveLeft < trackRight) {
                drawLine(
                    color = Color.White.copy(alpha = 0.24f),
                    start = Offset(inactiveLeft, centerY),
                    end = Offset(trackRight, centerY),
                    strokeWidth = trackHeightPx,
                    cap = StrokeCap.Round,
                )
            }

            // 2. Active Track — SpatialFlow quadratic-Bezier wave with 64dp start taper & spatial gradient
            if (activeWaveRight > trackLeft) {
                val activeBrush = Brush.linearGradient(
                    colors = listOf(accentColor.copy(alpha = 0.42f), accentColor),
                    start = Offset(trackLeft, centerY),
                    end = Offset(activeWaveRight.coerceAtLeast(trackLeft + 1f), centerY),
                )

                if (amplitudePx > 0.08f && waveLengthPx > 1f) {
                    drawSpatialFlowWave(
                        path = wavePath,
                        startX = trackLeft,
                        endX = activeWaveRight,
                        centerY = centerY,
                        amplitude = amplitudePx,
                        waveLength = waveLengthPx,
                        phaseShift = phaseShift,
                        brush = activeBrush,
                        strokeWidth = trackHeightPx,
                    )
                } else {
                    drawLine(
                        brush = activeBrush,
                        start = Offset(trackLeft, centerY),
                        end = Offset(activeWaveRight, centerY),
                        strokeWidth = trackHeightPx,
                        cap = StrokeCap.Round,
                    )
                }
            }

            // 3. Crossfade / Automix Scheduled Transition Marker
            if (markerMs != null && durationMs > 0L) {
                val markerFraction = (markerMs.toFloat() / maxRange).coerceIn(0f, 1f)
                val markerX = trackLeft + usableWidth * markerFraction
                drawRoundRect(
                    color = lerp(accentColor, Color.White, 0.55f).copy(alpha = 0.90f),
                    topLeft = Offset(markerX - 1.5.dp.toPx(), centerY - 6.dp.toPx()),
                    size = Size(3.dp.toPx(), 12.dp.toPx()),
                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                )
            }

            // 4. SpatialFlow Morphing Thumb (Circle -> Vertical Pill)
            if (sliderStyle != SliderStyle.Simple || thumbInteractionFraction > 0.02f) {
                val cornerRadius = CornerRadius(currentThumbWidth / 2f, currentThumbWidth / 2f)
                // Subtle luminous halo when dragging
                if (thumbInteractionFraction > 0.02f) {
                    drawCircle(
                        color = accentColor.copy(alpha = 0.24f * thumbInteractionFraction),
                        radius = thumbRadiusPx * (1.8f + 0.5f * thumbInteractionFraction),
                        center = Offset(activeEnd, centerY),
                    )
                }
                drawRoundRect(
                    color = Color.White.let { lerp(accentColor, it, 0.22f + 0.45f * thumbInteractionFraction) },
                    topLeft = Offset(
                        x = activeEnd - currentThumbWidth / 2f,
                        y = centerY - currentThumbHeight / 2f,
                    ),
                    size = Size(currentThumbWidth, currentThumbHeight),
                    cornerRadius = cornerRadius,
                )
            }
        }
    }
}

/**
 * Exact quadratic-Bezier wave path builder from `MythicalSHUB/SpatialFlow` (`WavyMusicSlider.kt`):
 * Smooth `64.dp` start taper + `20` samples per cycle + `quadraticTo` midpoint interpolation.
 */
private fun DrawScope.drawSpatialFlowWave(
    path: Path,
    startX: Float,
    endX: Float,
    centerY: Float,
    amplitude: Float,
    waveLength: Float,
    phaseShift: Float,
    brush: Brush,
    strokeWidth: Float,
) {
    path.reset()
    val twoPi = (2.0 * PI).toFloat()
    val k = twoPi / waveLength
    val taperDistancePx = 64.dp.toPx()

    fun waveY(x: Float): Float {
        val distFromStart = (x - startX).coerceAtLeast(0f)
        val startTaper = (distFromStart / taperDistancePx).coerceIn(0f, 1f)
        // Also taper gently in last 8dp before thumb so endpoint meets centerY cleanly when dragging
        val distToEnd = (endX - x).coerceAtLeast(0f)
        val endTaper = (distToEnd / 10.dp.toPx()).coerceIn(0.35f, 1f)
        val s = sin(k * (x - startX) - phaseShift)
        return centerY + amplitude * startTaper * endTaper * s
    }

    val totalLength = endX - startX
    val samplesPerCycle = 20f
    val step = (waveLength / samplesPerCycle).coerceAtLeast(1.5f)
    val steps = ceil(totalLength / step).toInt().coerceAtLeast(2)
    val dx = totalLength / steps

    var prevX = startX
    var prevY = waveY(startX)
    path.moveTo(prevX, prevY)

    for (i in 1..steps) {
        val x = if (i == steps) endX else startX + i * dx
        val y = waveY(x)
        val midX = (prevX + x) * 0.5f
        val midY = (prevY + y) * 0.5f
        if (i == 1) {
            path.lineTo(midX, midY)
        } else {
            path.quadraticTo(prevX, prevY, midX, midY)
        }
        prevX = x
        prevY = y
    }
    path.lineTo(endX, prevY)

    drawPath(
        path = path,
        brush = brush,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}

private fun DrawScope.drawSeekBarSpectrum(
    vis: AudioVisualizerState,
    accentColor: Color,
    progressFraction: Float,
    leftInset: Float,
    rightInset: Float,
) {
    val span = (rightInset - leftInset).coerceAtLeast(1f)
    val count = vis.bandCount
    val barSlot = span / count
    val barWidth = (barSlot * 0.58f).coerceAtLeast(1.5f)
    val maxBarH = size.height * 0.82f
    val cy = size.height * 0.5f

    for (i in 0 until count) {
        val bandNorm = (i + 0.5f) / count
        val amp = vis.bands[i].coerceIn(0.04f, 1f)
        val h = (amp * maxBarH).coerceAtLeast(2.dp.toPx())
        val x = leftInset + i * barSlot + (barSlot - barWidth) * 0.5f
        val played = bandNorm <= progressFraction
        val col = if (played) {
            accentColor.copy(alpha = 0.44f)
        } else {
            Color.White.copy(alpha = 0.14f)
        }
        drawRoundRect(
            color = col,
            topLeft = Offset(x, cy - h * 0.5f),
            size = Size(barWidth, h),
            cornerRadius = CornerRadius(barWidth * 0.5f, barWidth * 0.5f),
        )
    }
}

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction
