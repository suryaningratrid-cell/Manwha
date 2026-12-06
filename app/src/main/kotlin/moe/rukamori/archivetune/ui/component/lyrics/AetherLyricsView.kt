/*
 * Noctyra Music (2026)
 * Ported & adapted from AETHER by GHOSTxASR (https://github.com/GHOSTxASR/AETHER)
 * Verse.kt & ContinuousLine.kt | Licensed under GPL-3.0
 */

package moe.rukamori.archivetune.ui.component.lyrics

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Aether Verse.kt exact distance falloff & blur constants
private val AetherFalloff = floatArrayOf(1.00f, 0.74f, 0.60f, 0.48f, 0.40f, 0.34f)
private val AetherFalloffBlur = floatArrayOf(0.0f, 1.0f, 1.0f, 1.7f, 2.4f)
private const val AetherGlowAlpha = 0.62f

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
internal fun AetherLyricsView(
    document: YumaLyricsDocument,
    positionMsProvider: () -> Long,
    listState: LazyListState,
    autoScrollEnabled: Boolean,
    accentColor: Color,
    textColor: Color,
    bottomOverlayPadding: Dp,
    onSeek: (Long) -> Unit,
    onLineLongPress: ((YumaLyricsLine) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val lines = document.lines
    val posMs = positionMsProvider()

    val activeIndex by remember(lines, posMs) {
        derivedStateOf {
            if (lines.isEmpty()) 0
            else {
                var idx = 0
                for (i in lines.indices) {
                    if (posMs >= lines[i].timeMs) idx = i else break
                }
                idx
            }
        }
    }

    LaunchedEffect(activeIndex, autoScrollEnabled) {
        if (autoScrollEnabled && lines.isNotEmpty() && !listState.isScrollInProgress) {
            runCatching {
                listState.animateScrollToItem(
                    index = activeIndex.coerceIn(0, lines.lastIndex),
                    scrollOffset = -180,
                )
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "aether_ink")
    val inkBreath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ink_breath",
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Aether ContinuousLine.kt: Single-stroke continuous calligraphic ink ribbon
        AetherContinuousInkLine(
            positionMs = posMs,
            breathPhase = inkBreath,
            inkColor = accentColor,
            secondaryColor = textColor,
            modifier = Modifier.fillMaxSize(),
        )

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                top = 88.dp,
                bottom = bottomOverlayPadding + 140.dp,
                start = 20.dp,
                end = 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(
                items = lines,
                key = { idx, line -> "${idx}_${line.timeMs}" },
            ) { idx, line ->
                val distance = abs(idx - activeIndex)
                val targetAlpha = AetherFalloff[distance.coerceAtMost(AetherFalloff.lastIndex)]
                val blurDp = AetherFalloffBlur[distance.coerceAtMost(AetherFalloffBlur.lastIndex)]
                val isActive = idx == activeIndex

                val animatedAlpha by animateFloatAsState(
                    targetValue = targetAlpha,
                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                    label = "aether_alpha",
                )
                val animatedScale by animateFloatAsState(
                    targetValue = if (isActive) 1.0f else 0.955f,
                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                    label = "aether_scale",
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = animatedAlpha
                            scaleX = animatedScale
                            scaleY = animatedScale
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurDp > 0.05f) {
                                val px = blurDp.dp.toPx()
                                renderEffect = BlurEffect(px, px, TileMode.Decal)
                            }
                        }
                        .combinedClickable(
                            onClick = { onSeek(line.timeMs) },
                            onLongClick = { onLineLongPress?.invoke(line) },
                        )
                        .padding(vertical = 4.dp),
                ) {
                    if (line.isInstrumental || line.text.isBlank()) {
                        AetherGapDots(
                            isActive = isActive,
                            phase = inkBreath,
                            color = textColor,
                        )
                    } else if (isActive) {
                        val words = remember(line) { buildEffectiveWords(line) }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            words.forEach { word ->
                                AetherWipeWord(
                                    word = word,
                                    posMs = posMs,
                                    textColor = textColor,
                                    accentColor = accentColor,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = line.text,
                            style = TextStyle(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 31.sp,
                                lineHeight = 38.sp,
                                letterSpacing = (-0.4).sp,
                                color = textColor,
                            ),
                        )
                    }

                    line.romanizedText?.takeIf { it.isNotBlank() }?.let { rom ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = rom,
                            style = TextStyle(
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                color = textColor.copy(alpha = 0.62f),
                            ),
                        )
                    }

                    line.translationText?.takeIf { it.isNotBlank() }?.let { tr ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tr,
                            style = TextStyle(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Normal,
                                fontSize = 16.sp,
                                color = textColor.copy(alpha = 0.72f),
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AetherWipeWord(
    word: YumaLyricsWord,
    posMs: Long,
    textColor: Color,
    accentColor: Color,
) {
    val dur = (word.endMs - word.startMs).coerceAtLeast(80L)
    val raw = ((posMs - word.startMs).toFloat() / dur.toFloat()).coerceIn(0f, 1f)
    val isSpeaking = posMs in word.startMs..word.endMs
    val riseProgress = if (posMs >= word.startMs) {
        FastOutSlowInEasing.transform(raw.coerceIn(0f, 1f))
    } else 0f

    Text(
        text = word.text,
        style = TextStyle(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 32.sp,
            lineHeight = 39.sp,
            letterSpacing = (-0.4).sp,
            color = Color.White,
            shadow = if (isSpeaking || raw > 0.05f) {
                Shadow(
                    color = accentColor.copy(alpha = AetherGlowAlpha * (if (isSpeaking) 1f else 0.45f)),
                    offset = Offset.Zero,
                    blurRadius = 16f,
                )
            } else null,
        ),
        modifier = Modifier
            .graphicsLayer {
                // Aether WordRise = 2.dp
                translationY = (-2f * riseProgress).dp.toPx()
                compositingStrategy = CompositingStrategy.Offscreen
            }
            .drawWithContent {
                drawContent()
                val lit = textColor
                val unlit = textColor.copy(alpha = 0.36f)
                val featherFrac = (30.dp.toPx() / size.width.coerceAtLeast(1f)).coerceIn(0.12f, 0.45f)
                val brush = when {
                    raw <= 0.001f -> Brush.horizontalGradient(listOf(unlit, unlit))
                    raw >= 0.999f -> Brush.horizontalGradient(listOf(lit, lit))
                    else -> {
                        val lead = (raw * (1f + featherFrac) - featherFrac * 0.5f).coerceIn(0f, 1f)
                        val tail = (lead + featherFrac).coerceIn(0f, 1f)
                        Brush.horizontalGradient(
                            0f to lit,
                            lead to lit,
                            tail to unlit,
                            1f to unlit,
                        )
                    }
                }
                drawRect(brush = brush, blendMode = BlendMode.SrcIn)
            },
    )
}

@Composable
private fun AetherGapDots(
    isActive: Boolean,
    phase: Float,
    color: Color,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 10.dp),
    ) {
        repeat(3) { i ->
            val wave = if (isActive) 0.5f + 0.5f * sin(phase * 3f + i * 0.85f) else 0.3f
            Canvas(modifier = Modifier.size(9.dp)) {
                drawCircle(
                    color = color.copy(alpha = (0.28f + 0.62f * wave).coerceIn(0f, 1f)),
                    radius = size.minDimension * 0.5f * (0.75f + 0.25f * wave),
                )
            }
        }
    }
}

@Composable
private fun AetherContinuousInkLine(
    positionMs: Long,
    breathPhase: Float,
    inkColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Continuous calligraphic single-stroke ribbon driven by LyricClock (positionMs)
        val clockSec = (positionMs % 60_000L).toFloat() / 1000f
        val t = clockSec * 0.42f + breathPhase * 0.35f

        val path = Path()
        val segments = 64
        var prevX = 0f
        var prevY = 0f

        for (i in 0..segments) {
            val u = i.toFloat() / segments
            val y = h * (0.06f + u * 0.88f)
            // Organic calligraphic flourish loops along right-center margin
            val primarySway = sin(u * 4.4f + t) * w * 0.22f
            val flourishLoop = cos(u * 9.2f - t * 1.35f) * w * 0.08f
            val x = w * 0.68f + primarySway + flourishLoop

            if (i == 0) {
                path.moveTo(x, y)
            } else {
                val midX = (prevX + x) * 0.5f
                val midY = (prevY + y) * 0.5f
                path.quadraticTo(prevX, prevY, midX, midY)
            }
            prevX = x
            prevY = y
        }

        // Soft outer ink halo
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    inkColor.copy(alpha = 0.14f),
                    secondaryColor.copy(alpha = 0.10f),
                    Color.Transparent,
                ),
            ),
            style = Stroke(
                width = 14.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        // Crisp continuous fountain-ink core stroke
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    inkColor.copy(alpha = 0.36f),
                    secondaryColor.copy(alpha = 0.28f),
                    inkColor.copy(alpha = 0.22f),
                    Color.Transparent,
                ),
            ),
            style = Stroke(
                width = 2.2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        // Constellation nodes along the ink curve
        for (n in 1..4) {
            val u = n / 5f
            val y = h * (0.06f + u * 0.88f)
            val x = w * 0.68f + sin(u * 4.4f + t) * w * 0.22f + cos(u * 9.2f - t * 1.35f) * w * 0.08f
            drawCircle(
                color = inkColor.copy(alpha = 0.42f),
                radius = 3.2.dp.toPx(),
                center = Offset(x, y),
            )
        }
    }
}
