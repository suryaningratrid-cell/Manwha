/*
 * Noctyra Music (2026)
 * Ported & adapted from NetherFlow by volodya-rua (https://github.com/volodya-rua/NetherFlow)
 * Licensed under GPL-3.0
 */

package moe.rukamori.archivetune.ui.component.lyrics

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.NetherFlowSubEffect
import moe.rukamori.archivetune.constants.NetherFlowSubEffectKey
import moe.rukamori.archivetune.utils.rememberEnumPreference
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
internal fun NetherFlowLyricsView(
    document: YumaLyricsDocument,
    positionMsProvider: () -> Long,
    accentColor: Color,
    textColor: Color,
    bottomOverlayPadding: Dp,
    onSeek: (Long) -> Unit,
    onLineLongPress: ((YumaLyricsLine) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val (subEffect, onSubEffectChange) = rememberEnumPreference(
        NetherFlowSubEffectKey,
        defaultValue = NetherFlowSubEffect.NEON_SWEEP,
    )

    val lines = document.lines
    val posMs = positionMsProvider()

    val activeIndex by remember(lines, posMs) {
        derivedStateOf {
            if (lines.isEmpty()) -1
            else {
                var idx = -1
                for (i in lines.indices) {
                    if (posMs >= lines[i].timeMs) idx = i else break
                }
                idx
            }
        }
    }

    val prevLine = lines.getOrNull(activeIndex - 1)
    val curLine = lines.getOrNull(activeIndex) ?: lines.firstOrNull()
    val nextLine = lines.getOrNull(if (activeIndex < 0) 1 else activeIndex + 1)

    val infinite = rememberInfiniteTransition(label = "netherflow_wave")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_phase",
    )

    val neonAccent = remember(accentColor) {
        val r = (accentColor.red * 0.78f + 0.22f).coerceIn(0f, 1f)
        val g = (accentColor.green * 0.78f + 0.22f).coerceIn(0f, 1f)
        val b = (accentColor.blue * 0.78f + 0.22f).coerceIn(0f, 1f)
        Color(r, g, b, 1f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = bottomOverlayPadding + 16.dp),
    ) {
        // Ambient NetherFlow neon stage glow behind active poster lyric
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.46f)
            val radius = size.minDimension * 0.62f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        neonAccent.copy(alpha = 0.20f),
                        neonAccent.copy(alpha = 0.06f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = radius,
                ),
                radius = radius,
                center = center,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Previous line (.prev: italic serif, 0.45 opacity, upward lift)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                AnimatedContent(
                    targetState = prevLine,
                    transitionSpec = {
                        (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 3 }) togetherWith
                            (fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 2 })
                    },
                    label = "nether_prev",
                ) { line ->
                    if (line != null && line.text.isNotBlank() && !line.isInstrumental) {
                        Text(
                            text = line.text,
                            style = TextStyle(
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Medium,
                                fontSize = 18.sp,
                                lineHeight = 24.sp,
                                color = textColor.copy(alpha = 0.45f),
                                textAlign = TextAlign.Center,
                            ),
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSeek(line.timeMs) }
                                .padding(bottom = 8.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Current poster stage (.cur: bold uppercase poster face + word sweep/wave/shatter)
            if (curLine != null) {
                val words = remember(curLine) { buildEffectiveWords(curLine) }
                val lineElapsedMs = (posMs - curLine.timeMs).coerceAtLeast(0L)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = { onSeek(curLine.timeMs) },
                            onLongClick = { onLineLongPress?.invoke(curLine) },
                        )
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (curLine.isInstrumental || curLine.text.isBlank()) {
                        NetherFlowInstrumentalPulse(
                            neonAccent = neonAccent,
                            wavePhase = wavePhase,
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            words.forEachIndexed { index, word ->
                                NetherFlowWordToken(
                                    word = word,
                                    index = index,
                                    posMs = posMs,
                                    lineElapsedMs = lineElapsedMs,
                                    subEffect = subEffect,
                                    wavePhase = wavePhase,
                                    neonAccent = neonAccent,
                                    textColor = textColor,
                                )
                            }
                        }

                        curLine.romanizedText?.takeIf { it.isNotBlank() }?.let { rom ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = rom,
                                color = textColor.copy(alpha = 0.62f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                            )
                        }

                        curLine.translationText?.takeIf { it.isNotBlank() }?.let { tr ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tr,
                                color = neonAccent.copy(alpha = 0.82f),
                                fontSize = 15.sp,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Next upcoming line preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                if (nextLine != null && nextLine.text.isNotBlank() && !nextLine.isInstrumental) {
                    Text(
                        text = nextLine.text,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            color = textColor.copy(alpha = 0.28f),
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSeek(nextLine.timeMs) }
                            .padding(top = 6.dp),
                    )
                }
            }
        }

        // Subtle Sub-Effect Pill Switcher at bottom-center (Neon Sweep | Wave Bob | Shatter)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.34f))
                .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                .padding(horizontal = 4.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NetherFlowSubEffect.entries.forEach { mode ->
                val selected = mode == subEffect
                val labelRes = when (mode) {
                    NetherFlowSubEffect.NEON_SWEEP -> R.string.netherflow_sub_neon_sweep
                    NetherFlowSubEffect.WAVE_BOB -> R.string.netherflow_sub_wave_bob
                    NetherFlowSubEffect.SHATTER_SHARDS -> R.string.netherflow_sub_shatter
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (selected) neonAccent.copy(alpha = 0.32f) else Color.Transparent,
                        )
                        .clickable { onSubEffectChange(mode) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = stringResource(labelRes),
                        color = if (selected) Color.White else Color.White.copy(alpha = 0.58f),
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun NetherFlowWordToken(
    word: YumaLyricsWord,
    index: Int,
    posMs: Long,
    lineElapsedMs: Long,
    subEffect: NetherFlowSubEffect,
    wavePhase: Float,
    neonAccent: Color,
    textColor: Color,
) {
    val staggerDelayMs = index * 18L
    val entryRaw = ((lineElapsedMs - staggerDelayMs).toFloat() / 240f).coerceIn(0f, 1f)
    val entryEase = FastOutSlowInEasing.transform(entryRaw)

    val duration = (word.endMs - word.startMs).coerceAtLeast(80L)
    val sweepProgress = ((posMs - word.startMs).toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    val isNow = posMs in word.startMs..word.endMs
    val isSpoken = posMs > word.endMs

    // Compute sub-effect transforms
    val (txDp, tyDp, rotDeg, scaleFactor) = when (subEffect) {
        NetherFlowSubEffect.NEON_SWEEP -> {
            val lift = if (isNow) -3.5f else if (isSpoken) -1f else (1f - entryEase) * 10f
            val sc = (0.90f + 0.10f * entryEase) * (if (isNow) 1.055f else 1f)
            Quad(0f, lift, 0f, sc)
        }
        NetherFlowSubEffect.WAVE_BOB -> {
            val bob = sin(wavePhase + index * 0.68f) * (if (isNow) 6.5f else 3.2f)
            val sc = if (isNow) 1.06f else 1f
            Quad(0f, bob, 0f, sc)
        }
        NetherFlowSubEffect.SHATTER_SHARDS -> {
            val shardDecay = (1f - FastOutSlowInEasing.transform((lineElapsedMs.toFloat() / 420f).coerceIn(0f, 1f)))
            val angle = (index * 137.5f) * (PI.toFloat() / 180f)
            val radius = 34f * shardDecay
            val dx = cos(angle) * radius
            val dy = sin(angle) * radius + (if (isNow) -3f else 0f)
            val rot = ((index % 5) - 2) * 14f * shardDecay
            val sc = (0.78f + 0.22f * (1f - shardDecay)) * (if (isNow) 1.05f else 1f)
            Quad(dx, dy, rot, sc)
        }
    }

    val upperWord = remember(word.text) { word.text.trim().uppercase(Locale.getDefault()) }

    Text(
        text = upperWord,
        style = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Black,
            fontSize = 27.sp,
            letterSpacing = 0.8.sp,
            color = Color.White,
            shadow = if (isNow) {
                Shadow(
                    color = neonAccent.copy(alpha = 0.88f),
                    offset = Offset.Zero,
                    blurRadius = 22f,
                )
            } else null,
        ),
        modifier = Modifier
            .graphicsLayer {
                translationX = txDp.dp.toPx()
                translationY = tyDp.dp.toPx()
                rotationZ = rotDeg
                scaleX = scaleFactor
                scaleY = scaleFactor
                alpha = (0.25f + 0.75f * entryEase).coerceIn(0f, 1f)
                compositingStrategy = CompositingStrategy.Offscreen
            }
            .drawWithContent {
                drawContent()
                val litColor = if (isNow) neonAccent else textColor
                val dimColor = textColor.copy(alpha = 0.34f)
                val p = sweepProgress
                val brush = when {
                    p <= 0.001f -> Brush.horizontalGradient(listOf(dimColor, dimColor))
                    p >= 0.999f -> Brush.horizontalGradient(listOf(litColor, litColor))
                    else -> {
                        val edge = (p + 0.16f).coerceAtMost(1f)
                        Brush.horizontalGradient(
                            0f to litColor,
                            p to litColor,
                            edge to dimColor,
                            1f to dimColor,
                        )
                    }
                }
                drawRect(brush = brush, blendMode = BlendMode.SrcIn)
            },
    )
}

@Composable
private fun NetherFlowInstrumentalPulse(
    neonAccent: Color,
    wavePhase: Float,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 18.dp),
    ) {
        repeat(3) { i ->
            val pulse = 0.55f + 0.45f * sin(wavePhase + i * 0.9f)
            Canvas(modifier = Modifier.height(16.dp).padding(horizontal = 2.dp)) {
                drawCircle(
                    color = neonAccent.copy(alpha = (0.4f + 0.55f * pulse).coerceIn(0f, 1f)),
                    radius = 5.dp.toPx() * (0.75f + 0.45f * pulse),
                )
            }
        }
    }
}

private data class Quad(
    val x: Float,
    val y: Float,
    val rot: Float,
    val scale: Float,
)

internal fun buildEffectiveWords(line: YumaLyricsLine): List<YumaLyricsWord> {
    if (line.words.isNotEmpty()) return line.words
    val tokens = line.text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (tokens.isEmpty()) return emptyList()
    val start = line.timeMs
    val totalDur = (line.endTimeMs - line.timeMs).coerceIn(600L, 8_000L)
    val totalChars = tokens.sumOf { it.length }.coerceAtLeast(1)
    var cursor = start
    return tokens.mapIndexed { idx, token ->
        val share = (totalDur * token.length) / totalChars
        val end = if (idx == tokens.lastIndex) start + totalDur else (cursor + share.coerceAtLeast(80L))
        val w = YumaLyricsWord(text = token, startMs = cursor, endMs = end)
        cursor = end
        w
    }
}
