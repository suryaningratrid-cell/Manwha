/*
 * Noctyra Music — NetherFlow 3D Uppercase Poster Stage Lyrics Engine
 * Faithfully ported from volodya-rua/NetherFlow (`index.html` `#stage .deck.lyr` & `LA_HOOKS`):
 *   - `WALL`: Staggered 1–2 word rows floating in 3D perspective (`wall-swing` / `wall-tilt`)
 *   - `TOWER`: Vertical stacked editorial poster (`4n+1` `1.16x` rhythm)
 *   - `LENS`: Optical glass magnifier ring focusing the active sung word
 *   - `POP`: Centered poster stage with `prev`/`cur`/`next`, bouncy word pop & Song Map dots
 *   - Mood-colored sweeping slanted block (`.es-blk`) behind the currently sung word with dark ink!
 * Licensed under GPL-3.0
 */

package moe.rukamori.archivetune.ui.component.lyrics

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import moe.rukamori.archivetune.constants.NetherFlowBackdropKey
import moe.rukamori.archivetune.constants.NetherFlowEdgeStyleKey
import moe.rukamori.archivetune.constants.NetherFlowFontPairKey
import moe.rukamori.archivetune.constants.NetherFlowMoodKey
import moe.rukamori.archivetune.constants.NetherFlowSubEffect
import moe.rukamori.archivetune.constants.NetherFlowSubEffectKey
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

private val AllNetherFlowModes = listOf(
    NetherFlowSubEffect.WALL,
    NetherFlowSubEffect.TOWER,
    NetherFlowSubEffect.LENS,
    NetherFlowSubEffect.POP,
    NetherFlowSubEffect.CLASSIC,
    NetherFlowSubEffect.DRIFT,
    NetherFlowSubEffect.FISHEYE,
    NetherFlowSubEffect.FISHEYE_EMOJI,
    NetherFlowSubEffect.EMOJI_STACK,
    NetherFlowSubEffect.WAVE,
    NetherFlowSubEffect.SHATTER,
    NetherFlowSubEffect.TUNNEL,
    NetherFlowSubEffect.CUBE,
    NetherFlowSubEffect.SPIRAL,
    NetherFlowSubEffect.FIREWORKS,
    NetherFlowSubEffect.SWARM,
    NetherFlowSubEffect.BLACK_HOLE,
    NetherFlowSubEffect.CYLINDER,
    NetherFlowSubEffect.GLOBE,
    NetherFlowSubEffect.HELIX,
    NetherFlowSubEffect.DNA,
    NetherFlowSubEffect.TORNADO,
    NetherFlowSubEffect.KNOT,
    NetherFlowSubEffect.MOBIUS,
    NetherFlowSubEffect.RIBBON,
    NetherFlowSubEffect.ORBIT,
    NetherFlowSubEffect.ATOM,
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
internal fun NetherFlowLyricsView(
    document: YumaLyricsDocument,
    positionMsProvider: () -> Long,
    accentColor: Color,
    textColor: Color,
    topOverlayPadding: Dp = 132.dp,
    bottomOverlayPadding: Dp,
    onSeek: (Long) -> Unit,
    onLineLongPress: ((YumaLyricsLine) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val lines = document.lines
    val currentPosProvider by androidx.compose.runtime.rememberUpdatedState(positionMsProvider)
    var posMs by remember { androidx.compose.runtime.mutableLongStateOf(positionMsProvider()) }
    LaunchedEffect(lines) {
        while (kotlinx.coroutines.currentCoroutineContext()[kotlinx.coroutines.Job]?.isActive != false) {
            androidx.compose.runtime.withFrameNanos {
                posMs = currentPosProvider()
            }
        }
    }
    val (storedSubEffect) = rememberEnumPreference(
        NetherFlowSubEffectKey,
        defaultValue = NetherFlowSubEffect.FLOW,
    )
    val (moodName) = rememberPreference(NetherFlowMoodKey, "Auto")
    val (edgeName) = rememberPreference(NetherFlowEdgeStyleKey, "Rim")
    val (fontName) = rememberPreference(NetherFlowFontPairKey, "Clean")
    val (backdropName) = rememberPreference(NetherFlowBackdropKey, "Aurora")

    // Normalize legacy enum values cleanly
    val activeStyle = when (storedSubEffect) {
        NetherFlowSubEffect.NEON_SWEEP -> NetherFlowSubEffect.FLOW
        NetherFlowSubEffect.WAVE_BOB -> NetherFlowSubEffect.WAVE
        NetherFlowSubEffect.SHATTER_SHARDS -> NetherFlowSubEffect.SHATTER
        else -> storedSubEffect
    }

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

    val palette = remember(moodName, accentColor) { resolveNetherFlowMood(moodName, accentColor) }
    val fontSpec = remember(fontName) { resolveNetherFlowFont(fontName) }
    val moodAccent = palette.a
    val effectiveInk = if (moodName == "Auto") textColor else palette.ink
    val darkBlockInk = Color(0xFF0A0B10)

    // Continuous 3D poster stage swing (`wall-swing` 17s & `wall-tilt` 11s from NetherFlow CSS)
    val infinite = rememberInfiniteTransition(label = "NetherFlowPosterStage")
    val swingPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "swingPhase",
    )
    val tiltPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9_600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "tiltPhase",
    )

    val currentLine = lines.getOrNull(activeIndex)
    val prev2Line = lines.getOrNull(activeIndex - 2)
    val prevLine = lines.getOrNull(activeIndex - 1)
    val nextLine = lines.getOrNull(activeIndex + 1)
    val next2Line = lines.getOrNull(activeIndex + 2)
    val hudController = LocalLyricsHudController.current
    val hudAlpha by animateFloatAsState(
        targetValue = if (hudController?.hudVisible != false) 1f else 0f,
        animationSpec = tween(260),
        label = "NetherFlowHudAlpha",
    )

    val beatPulse = remember(currentLine, posMs, tiltPhase) {
        val wordHit = currentLine?.words?.any { w -> (posMs - w.startMs) in 0L..180L } == true
        val base = 0.35f + 0.30f * kotlin.math.abs(sin(tiltPhase * 3f))
        if (wordHit) (base + 0.35f).coerceAtMost(1f) else base
    }

    // 100% Edge-to-Edge Full-Viewport Stage (`100vw × 100vh`, zero outer inset or box clip!)
    val (customNetherBg) = rememberEnumPreference(
        moe.rukamori.archivetune.constants.LyricsBackgroundAnimationKey,
        defaultValue = moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.NZIK_M3E_SPECTRUM,
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (customNetherBg != moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.AUTO_ENGINE) {
                    Color.Transparent
                } else {
                    Color(0xFF050507)
                }
            ),
    ) {
        // 1. Live NetherFlow Shader Backdrop (`Aurora`, `Lava`, `Plasma`, `Starfield`, `Tunnel`)
        NetherFlowBackdropCanvas(
            backdropName = backdropName,
            palette = palette,
            phase = swingPhase,
            beatPulse = beatPulse,
        )

        // 2. Live NetherFlow Edge Reactive Frame hugging all 4 physical screen edges!
        NetherFlowEdgeFrameCanvas(
            edgeStyle = edgeName,
            palette = palette,
            phase = tiltPhase,
            beatPulse = beatPulse,
        )

        // Right-edge NetherFlow Song Map Section Dots (tap any dot to jump through song!)
        if (lines.size > 1 && hudAlpha > 0.05f) {
            val dotStep = (lines.size / 18).coerceAtLeast(1)
            val sampledIndices = remember(lines.size, dotStep) {
                (0 until lines.size step dotStep).toList()
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .graphicsLayer { alpha = hudAlpha }
                    .padding(end = 10.dp, top = topOverlayPadding + 16.dp, bottom = bottomOverlayPadding + 24.dp),
            ) {
                sampledIndices.forEach { sampleIdx ->
                    val isCurrentRegion = activeIndex in sampleIdx until (sampleIdx + dotStep)
                    val isPastRegion = activeIndex >= sampleIdx + dotStep
                    Box(
                        modifier = Modifier
                            .size(if (isCurrentRegion) 8.dp else 5.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrentRegion -> moodAccent
                                    isPastRegion -> Color.White.copy(alpha = 0.45f)
                                    else -> Color.White.copy(alpha = 0.16f)
                                },
                            )
                            .clickable {
                                hudController?.showHudAndBump()
                                onSeek(lines[sampleIdx].timeMs)
                            },
                    )
                }
            }
        }

        // Main Full-Viewport Stage (13 Poster/Deck modes + 14 3D Parametric `PLACE` modes)
        if (currentLine != null) {
            BoxWithConstraints(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 20.dp,
                        end = 26.dp,
                        top = topOverlayPadding + 12.dp,
                        bottom = (bottomOverlayPadding + 20.dp).coerceAtLeast(32.dp),
                    )
                    .combinedClickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (hudController != null) {
                                hudController.toggleHud()
                            } else {
                                onSeek(currentLine.timeMs)
                            }
                        },
                        onLongClick = { onLineLongPress?.invoke(currentLine) },
                    ),
            ) {
                val stageWidthDp = maxWidth
                if (activeStyle.is3DShape) {
                    val words = remember(currentLine) { buildEffectiveWords(currentLine) }
                    if (currentLine.isInstrumental || currentLine.text.isBlank()) {
                        NetherFlowInstrumentalPulse(moodAccent = moodAccent, phase = swingPhase * 3f)
                    } else {
                        NetherFlowParametricStage(
                            style = activeStyle,
                            line = currentLine,
                            nextLine = nextLine,
                            words = words,
                            posMsProvider = positionMsProvider,
                            palette = palette,
                            fontSpec = fontSpec,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                } else {
                    AnimatedContent(
                        targetState = activeIndex to activeStyle,
                        transitionSpec = {
                            (slideInVertically(
                                animationSpec = spring(dampingRatio = 0.82f, stiffness = 260f),
                            ) { h -> (h * 0.24f).roundToInt() } +
                                scaleIn(initialScale = 0.92f, animationSpec = tween(220)) +
                                fadeIn(tween(190))) togetherWith
                                (slideOutVertically(tween(170)) { h -> -(h * 0.20f).roundToInt() } +
                                    scaleOut(targetScale = 0.94f, animationSpec = tween(170)) +
                                    fadeOut(tween(140)))
                        },
                        label = "NetherFlowPosterLine",
                    ) { (lineIdx, style) ->
                        val line = lines.getOrNull(lineIdx) ?: return@AnimatedContent
                        if (line.isInstrumental || line.text.isBlank()) {
                            NetherFlowInstrumentalPulse(moodAccent = moodAccent, phase = swingPhase * 3f)
                        } else {
                            val words = remember(line) { buildEffectiveWords(line) }
                            val longestLen = remember(words) { words.maxOfOrNull { it.text.length } ?: 1 }
                            val fontWidthScale = fontSpec.widthScale
                            val baseFontSp = remember(words.size, longestLen, stageWidthDp, style, fontWidthScale) {
                                val widthFit = ((stageWidthDp.value - 20f).coerceAtLeast(180f) / (longestLen.coerceAtLeast(5) * 0.58f))
                                val countCap = when {
                                    words.size <= 2 -> 48f
                                    words.size <= 4 -> 42f
                                    words.size <= 7 -> 35f
                                    words.size <= 11 -> 28f
                                    else -> 23f
                                }
                                val raw = minOf(widthFit, countCap) * fontWidthScale
                                when (style) {
                                    NetherFlowSubEffect.FLOW -> raw.coerceIn(22f, 34f)
                                    NetherFlowSubEffect.TOWER -> raw.coerceIn(19f, 34f)
                                    NetherFlowSubEffect.LENS -> raw.coerceIn(20f, 34f)
                                    else -> raw.coerceIn(20f, 38f)
                                }.sp
                            }

                            when (style) {
                                NetherFlowSubEffect.FLOW -> NetherFlowFluidStage(
                                    prev2Line = prev2Line,
                                    prevLine = prevLine,
                                    line = line,
                                    nextLine = nextLine,
                                    next2Line = next2Line,
                                    words = words,
                                    posMs = posMs,
                                    baseFontSp = baseFontSp,
                                    fontSpec = fontSpec,
                                    moodAccent = moodAccent,
                                    moodSecondary = palette.b,
                                    textColor = effectiveInk,
                                    onSeek = onSeek,
                                )
                                NetherFlowSubEffect.WALL -> NetherFlowWallStage(
                                    prevLine = prevLine,
                                    line = line,
                                    nextLine = nextLine,
                                    words = words,
                                    posMs = posMs,
                                    baseFontSp = baseFontSp,
                                    fontSpec = fontSpec,
                                    moodAccent = moodAccent,
                                    moodSecondary = palette.b,
                                    darkBlockInk = darkBlockInk,
                                    textColor = effectiveInk,
                                    swingPhase = swingPhase,
                                    tiltPhase = tiltPhase,
                                    onSeek = onSeek,
                                )
                                NetherFlowSubEffect.TOWER -> NetherFlowTowerStage(
                                    line = line,
                                    words = words,
                                    posMs = posMs,
                                    baseFontSp = baseFontSp,
                                    fontSpec = fontSpec,
                                    moodAccent = moodAccent,
                                    moodSecondary = palette.b,
                                    darkBlockInk = darkBlockInk,
                                    textColor = effectiveInk,
                                )
                                NetherFlowSubEffect.LENS -> NetherFlowLensStage(
                                    line = line,
                                    words = words,
                                    posMs = posMs,
                                    baseFontSp = baseFontSp,
                                    fontSpec = fontSpec,
                                    moodAccent = moodAccent,
                                    moodSecondary = palette.b,
                                    darkBlockInk = darkBlockInk,
                                    textColor = effectiveInk,
                                )
                                NetherFlowSubEffect.POP -> NetherFlowPopStage(
                                    prevLine = prevLine,
                                    line = line,
                                    nextLine = nextLine,
                                    words = words,
                                    posMs = posMs,
                                    baseFontSp = baseFontSp,
                                    fontSpec = fontSpec,
                                    moodAccent = moodAccent,
                                    moodSecondary = palette.b,
                                    darkBlockInk = darkBlockInk,
                                    textColor = effectiveInk,
                                    onSeek = onSeek,
                                )
                                else -> NetherFlowExtendedDeckStage(
                                    style = style,
                                    prevLine = prevLine,
                                    line = line,
                                    nextLine = nextLine,
                                    words = words,
                                    posMs = posMs,
                                    baseFontSp = baseFontSp,
                                    palette = palette.copy(ink = effectiveInk),
                                    fontSpec = fontSpec,
                                    darkBlockInk = darkBlockInk,
                                    phase = swingPhase,
                                    onSeek = onSeek,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * NetherFlow `FLOW` (`NetherFlowFluidStage`):
 * Balanced 5-line flowing lyric stage (prev2, prev1, hero word-synced active line with aurora
 * capsule + smooth gradient sweep, next1, next2) — legible, musical, and never cramped.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NetherFlowFluidStage(
    prev2Line: YumaLyricsLine?,
    prevLine: YumaLyricsLine?,
    line: YumaLyricsLine,
    nextLine: YumaLyricsLine?,
    next2Line: YumaLyricsLine?,
    words: List<YumaLyricsWord>,
    posMs: Long,
    baseFontSp: TextUnit,
    fontSpec: NetherFlowFontSpec,
    moodAccent: Color,
    moodSecondary: Color,
    textColor: Color,
    onSeek: (Long) -> Unit,
) {
    val density = LocalDensity.current
    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
    ) {
        prev2Line?.takeIf { !it.isInstrumental && it.text.isNotBlank() }?.let { p2 ->
            Text(
                text = if (fontSpec.uppercase) p2.text.uppercase(Locale.ROOT) else p2.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = fontSpec.family,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp,
                    lineHeight = 20.sp,
                    color = textColor.copy(alpha = 0.22f),
                ),
                modifier = Modifier.clickable { onSeek(p2.timeMs) },
            )
        }

        prevLine?.takeIf { !it.isInstrumental && it.text.isNotBlank() }?.let { p1 ->
            Text(
                text = if (fontSpec.uppercase) p1.text.uppercase(Locale.ROOT) else p1.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = fontSpec.family,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    color = textColor.copy(alpha = 0.42f),
                ),
                modifier = Modifier.clickable { onSeek(p1.timeMs) },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.08f),
                            moodAccent.copy(alpha = 0.07f),
                        ),
                    ),
                )
                .border(
                    width = 0.9.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            moodAccent.copy(alpha = 0.55f),
                            moodSecondary.copy(alpha = 0.35f),
                        ),
                    ),
                    shape = RoundedCornerShape(22.dp),
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Column {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    words.forEachIndexed { wIdx, w ->
                        val dur = (w.endMs - w.startMs).coerceAtLeast(80L)
                        val frac = ((posMs - w.startMs).toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                        val isNow = posMs in w.startMs..(w.endMs + 90L)
                        val isSung = posMs > w.endMs + 90L
                        val em = remember(w.text, wIdx, words.size) {
                            isNetherFlowEmphasizedWord(w.text, wIdx, words.size)
                        }
                        val liftDp by animateFloatAsState(
                            targetValue = if (isNow) -2.4f else 0f,
                            animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                            label = "NfFluidWordLift",
                        )
                        val dispText = if (!em && fontSpec.uppercase) w.text.uppercase(Locale.ROOT) else w.text
                        val wColor = when {
                            isNow -> lerp(Color.White, moodAccent, 0.28f)
                            isSung && em -> lerp(Color.White, moodAccent, 0.38f)
                            isSung -> Color.White
                            else -> textColor.copy(alpha = 0.42f + 0.25f * frac)
                        }
                        Text(
                            text = dispText,
                            style = TextStyle(
                                fontFamily = if (em) fontSpec.accentFamily else fontSpec.family,
                                fontWeight = if (em) fontSpec.accentWeight else fontSpec.weight,
                                fontStyle = if (em && fontSpec.accentItalic) FontStyle.Italic else FontStyle.Normal,
                                fontSize = if (em) (baseFontSp.value * fontSpec.accentScale).sp else baseFontSp,
                                lineHeight = (baseFontSp.value * 1.24f).sp,
                                letterSpacing = if (em) 0.sp else fontSpec.letterSpacingSp.sp,
                                color = wColor,
                                shadow = if (isNow || isSung) {
                                    Shadow(
                                        color = moodAccent.copy(alpha = if (isNow) 0.68f else 0.28f),
                                        offset = Offset.Zero,
                                        blurRadius = if (isNow) 22f else 10f,
                                    )
                                } else null,
                            ),
                            modifier = Modifier.graphicsLayer {
                                translationY = liftDp * density.density
                            },
                        )
                    }
                }
                NetherFlowTranslationCaption(line = line, textColor = textColor)
            }
        }

        nextLine?.takeIf { !it.isInstrumental && it.text.isNotBlank() }?.let { n1 ->
            Text(
                text = if (fontSpec.uppercase) n1.text.uppercase(Locale.ROOT) else n1.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = fontSpec.family,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.5.sp,
                    lineHeight = 23.sp,
                    color = textColor.copy(alpha = 0.50f),
                ),
                modifier = Modifier.clickable { onSeek(n1.timeMs) },
            )
        }

        next2Line?.takeIf { !it.isInstrumental && it.text.isNotBlank() }?.let { n2 ->
            Text(
                text = if (fontSpec.uppercase) n2.text.uppercase(Locale.ROOT) else n2.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = fontSpec.family,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.5.sp,
                    lineHeight = 20.sp,
                    color = textColor.copy(alpha = 0.25f),
                ),
                modifier = Modifier.clickable { onSeek(n2.timeMs) },
            )
        }
    }
}

@Composable
private fun NetherFlowFxStrip(
    label: String,
    options: List<String>,
    selected: String,
    accent: Color,
    darkInk: Color,
    onSelect: (String) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                color = Color.White.copy(alpha = 0.52f),
            ),
            modifier = Modifier.widthIn(min = 34.dp),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            options.forEach { opt ->
                val active = opt.equals(selected, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) accent else Color.White.copy(alpha = 0.08f))
                        .clickable { onSelect(opt) }
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = opt,
                        maxLines = 1,
                        softWrap = false,
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                            color = if (active) darkInk else Color.White.copy(alpha = 0.78f),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun NetherFlowFontPairStrip(
    options: List<String>,
    selected: String,
    accent: Color,
    darkInk: Color,
    onSelect: (String) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "FONT",
            style = TextStyle(
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                color = Color.White.copy(alpha = 0.52f),
            ),
            modifier = Modifier.widthIn(min = 34.dp),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            options.forEach { opt ->
                val active = opt.equals(selected, ignoreCase = true)
                val pairSpec = remember(opt) { resolveNetherFlowFont(opt) }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) accent else Color.White.copy(alpha = 0.08f))
                        .clickable { onSelect(opt) }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (pairSpec.uppercase) opt.uppercase(Locale.ROOT) else opt,
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontFamily = pairSpec.family,
                                fontWeight = pairSpec.weight,
                                fontSize = 10.sp,
                                color = if (active) darkInk else Color.White.copy(alpha = 0.90f),
                            ),
                        )
                        Text(
                            text = "Aa",
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontFamily = pairSpec.accentFamily,
                                fontWeight = pairSpec.accentWeight,
                                fontStyle = if (pairSpec.accentItalic) FontStyle.Italic else FontStyle.Normal,
                                fontSize = 10.5.sp,
                                color = if (active) darkInk.copy(alpha = 0.78f) else accent,
                            ),
                        )
                    }
                }
            }
        }
    }
}

/**
 * NetherFlow `WALL` (`LA_HOOKS.Wall`):
 * Stacks words into 1–2 word staggered rows floating in 3D space (`wall-swing` + `wall-tilt`),
 * with the active word lifting forward on a slanted mood-color block!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NetherFlowWallStage(
    prevLine: YumaLyricsLine?,
    line: YumaLyricsLine,
    nextLine: YumaLyricsLine?,
    words: List<YumaLyricsWord>,
    posMs: Long,
    baseFontSp: TextUnit,
    fontSpec: NetherFlowFontSpec,
    moodAccent: Color,
    moodSecondary: Color,
    darkBlockInk: Color,
    textColor: Color,
    swingPhase: Float,
    tiltPhase: Float,
    onSeek: (Long) -> Unit,
) {
    val density = LocalDensity.current.density
    val rotY = sin(swingPhase) * 3.8f
    val rotX = cos(tiltPhase) * 2.2f

    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .graphicsLayer {
                rotationY = rotY
                rotationX = rotX
                cameraDistance = 16f * density
            },
    ) {
        prevLine?.takeIf { !it.isInstrumental && it.text.isNotBlank() }?.let { prev ->
            Text(
                text = if (fontSpec.uppercase) prev.text.uppercase(Locale.ROOT) else prev.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = fontSpec.family,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.5.sp,
                    lineHeight = 21.sp,
                    color = textColor.copy(alpha = 0.36f),
                ),
                modifier = Modifier.clickable { onSeek(prev.timeMs) },
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            words.forEachIndexed { wIdx, w ->
                NetherFlowPosterWord(
                    word = w,
                    wordIndex = wIdx,
                    totalWords = words.size,
                    posMs = posMs,
                    fontSize = baseFontSp,
                    fontSpec = fontSpec,
                    moodAccent = moodAccent,
                    moodSecondary = moodSecondary,
                    darkBlockInk = darkBlockInk,
                    textColor = textColor,
                )
            }
        }

        NetherFlowTranslationCaption(line = line, textColor = textColor)

        nextLine?.takeIf { !it.isInstrumental && it.text.isNotBlank() }?.let { next ->
            Text(
                text = if (fontSpec.uppercase) next.text.uppercase(Locale.ROOT) else next.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = fontSpec.family,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.5.sp,
                    lineHeight = 21.sp,
                    color = textColor.copy(alpha = 0.42f),
                ),
                modifier = Modifier.clickable { onSeek(next.timeMs) },
            )
        }
    }
}

/**
 * NetherFlow `TOWER` (`.la-tower`):
 * Stacked vertical poster column where every `4n + 1` word prints at `1.16x` scale!
 */
@Composable
private fun NetherFlowTowerStage(
    line: YumaLyricsLine,
    words: List<YumaLyricsWord>,
    posMs: Long,
    baseFontSp: TextUnit,
    fontSpec: NetherFlowFontSpec,
    moodAccent: Color,
    moodSecondary: Color,
    darkBlockInk: Color,
    textColor: Color,
) {
    val activeWordIdx = words.indexOfLast { posMs >= it.startMs }.coerceAtLeast(0)
    val from = if (words.size <= 7) 0 else (activeWordIdx - 3).coerceIn(0, (words.size - 7).coerceAtLeast(0))
    val visibleWords = if (words.size <= 7) {
        words
    } else {
        words.subList(from, (from + 7).coerceAtMost(words.size))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        modifier = Modifier.fillMaxWidth(),
    ) {
        visibleWords.forEachIndexed { localIdx, w ->
            val globalIdx = from + localIdx
            val rhythmScale = if (globalIdx % 4 == 0) 1.15f else 1.0f
            NetherFlowPosterWord(
                word = w,
                wordIndex = globalIdx,
                totalWords = words.size,
                posMs = posMs,
                fontSize = (baseFontSp.value * rhythmScale).sp,
                fontSpec = fontSpec,
                moodAccent = moodAccent,
                moodSecondary = moodSecondary,
                darkBlockInk = darkBlockInk,
                textColor = textColor,
            )
        }
        NetherFlowTranslationCaption(line = line, textColor = textColor, centered = true)
    }
}

/**
 * NetherFlow `LENS` (`.la-lens` horizontal single-row `white-space: nowrap` optical band):
 * Words glide horizontally on a single unwrapped strip through a centered optical glass magnifier
 * ring, with Gaussian lens magnification at the optical axis and soft horizontal edge alpha fade.
 */
@Composable
private fun NetherFlowLensStage(
    line: YumaLyricsLine,
    words: List<YumaLyricsWord>,
    posMs: Long,
    baseFontSp: TextUnit,
    fontSpec: NetherFlowFontSpec,
    moodAccent: Color,
    moodSecondary: Color,
    darkBlockInk: Color,
    textColor: Color,
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val lensFontSp = (baseFontSp.value * 0.92f).coerceIn(18f, 36f).sp
    val wordGapPx = with(density) { 18.dp.toPx() }
    val wordChipPadPx = with(density) { 10.dp.toPx() }

    val wordCentersAndTotal = remember(words, fontSpec, lensFontSp, wordGapPx, wordChipPadPx) {
        var cursor = 0f
        val centers = FloatArray(words.size)
        words.forEachIndexed { idx, w ->
            val em = isNetherFlowEmphasizedWord(w.text, idx, words.size)
            val displayStr = if (em && fontSpec.accentItalic) {
                w.text
            } else if (fontSpec.uppercase) {
                w.text.uppercase(Locale.ROOT)
            } else {
                w.text
            }
            val mStyle = TextStyle(
                fontFamily = if (em) fontSpec.accentFamily else fontSpec.family,
                fontWeight = if (em) fontSpec.accentWeight else fontSpec.weight,
                fontStyle = if (em && fontSpec.accentItalic) FontStyle.Italic else FontStyle.Normal,
                fontSize = if (em) (lensFontSp.value * fontSpec.accentScale).sp else lensFontSp,
            )
            val wPx = measurer.measure(displayStr, mStyle).size.width.toFloat() + wordChipPadPx
            centers[idx] = cursor + wPx * 0.5f
            cursor += wPx + if (idx < words.lastIndex) wordGapPx else 0f
        }
        centers to cursor.coerceAtLeast(1f)
    }

    val centers = wordCentersAndTotal.first
    val totalTrackWidth = wordCentersAndTotal.second
    val activeIdx = words.indexOfLast { posMs >= it.startMs }.coerceAtLeast(0)
    val activeWord = words.getOrNull(activeIdx)
    val intraFrac = if (activeWord != null) {
        val dur = (activeWord.endMs - activeWord.startMs).coerceAtLeast(100L)
        ((posMs - activeWord.startMs).toFloat() / dur.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val targetFocalX = if (centers.isEmpty()) 0f else {
        val curC = centers[activeIdx]
        val nextC = centers.getOrElse(activeIdx + 1) { curC }
        curC + (nextC - curC) * (intraFrac * 0.35f)
    }

    val smoothFocalX by animateFloatAsState(
        targetValue = targetFocalX,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow),
        label = "LensTrackFocusX",
    )

    val lensRadiusPx = with(density) { 122.dp.toPx() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    // Smooth horizontal edge fade (`mask-image: linear-gradient(90deg, transparent, #000 14%, #000 86%, transparent)`)
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0.00f to Color.Transparent,
                            0.14f to Color.Black,
                            0.86f to Color.Black,
                            1.00f to Color.Transparent,
                        ),
                        blendMode = BlendMode.DstIn,
                    )
                },
        ) {
            // Optical circular glass lens ring & specular rim
            Canvas(modifier = Modifier.size(236.dp)) {
                val r = size.minDimension * 0.48f
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to moodAccent.copy(alpha = 0.14f),
                        0.68f to Color.Transparent,
                        0.94f to moodAccent.copy(alpha = 0.28f),
                        1.0f to Color.Transparent,
                    ),
                    radius = r,
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.26f),
                    radius = r,
                    style = Stroke(width = 1.4.dp.toPx()),
                )
            }

            // Single unwrapped horizontal strip (`white-space: nowrap`) translated so focal word sits under lens center
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .wrapContentWidth(align = Alignment.CenterHorizontally, unbounded = true)
                    .graphicsLayer {
                        val stripMid = totalTrackWidth * 0.5f
                        translationX = stripMid - smoothFocalX
                    },
            ) {
                words.forEachIndexed { idx, w ->
                    val dxNorm = if (lensRadiusPx > 1f && idx < centers.size) {
                        (centers[idx] - smoothFocalX) / lensRadiusPx
                    } else 0f
                    val opticalBoost = 1f + 0.32f * exp(-dxNorm * dxNorm * 1.35f)
                    Box(
                        modifier = Modifier.graphicsLayer {
                            scaleX = opticalBoost
                            scaleY = opticalBoost
                        },
                    ) {
                        NetherFlowPosterWord(
                            word = w,
                            wordIndex = idx,
                            totalWords = words.size,
                            posMs = posMs,
                            fontSize = lensFontSp,
                            fontSpec = fontSpec,
                            moodAccent = moodAccent,
                            moodSecondary = moodSecondary,
                            darkBlockInk = darkBlockInk,
                            textColor = textColor,
                            lensMagnify = false,
                        )
                    }
                }
            }
        }

        NetherFlowTranslationCaption(line = line, textColor = textColor, centered = true)
    }
}

/**
 * NetherFlow `POP` (`.la-pop`):
 * Full stage with italic accent `prev` above, bouncy `.cur` poster words in center, and dim `next` below!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NetherFlowPopStage(
    prevLine: YumaLyricsLine?,
    line: YumaLyricsLine,
    nextLine: YumaLyricsLine?,
    words: List<YumaLyricsWord>,
    posMs: Long,
    baseFontSp: TextUnit,
    fontSpec: NetherFlowFontSpec,
    moodAccent: Color,
    moodSecondary: Color,
    darkBlockInk: Color,
    textColor: Color,
    onSeek: (Long) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (prevLine != null && !prevLine.isInstrumental && prevLine.text.isNotBlank()) {
            // NetherFlow `.prev`: paired editorial italic font (`var(--font-accent)`)
            Text(
                text = if (fontSpec.accentItalic) prevLine.text else prevLine.text.uppercase(Locale.ROOT),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = fontSpec.accentFamily,
                    fontWeight = fontSpec.accentWeight,
                    fontStyle = if (fontSpec.accentItalic) FontStyle.Italic else FontStyle.Normal,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    color = textColor.copy(alpha = 0.42f),
                ),
                modifier = Modifier.clickable { onSeek(prevLine.timeMs) },
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                words.forEachIndexed { idx, w ->
                    NetherFlowPosterWord(
                        word = w,
                        wordIndex = idx,
                        totalWords = words.size,
                        posMs = posMs,
                        fontSize = baseFontSp,
                        fontSpec = fontSpec,
                        moodAccent = moodAccent,
                        moodSecondary = moodSecondary,
                        darkBlockInk = darkBlockInk,
                        textColor = textColor,
                        popTilt = true,
                    )
                }
            }
            NetherFlowTranslationCaption(line = line, textColor = textColor)
        }

        if (nextLine != null && !nextLine.isInstrumental && nextLine.text.isNotBlank()) {
            Text(
                text = if (fontSpec.uppercase) nextLine.text.uppercase(Locale.ROOT) else nextLine.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = fontSpec.family,
                    fontWeight = fontSpec.weight,
                    fontSize = 17.sp,
                    lineHeight = 21.sp,
                    letterSpacing = fontSpec.letterSpacingSp.sp,
                    color = textColor.copy(alpha = 0.36f),
                ),
                modifier = Modifier.clickable { onSeek(nextLine.timeMs) },
            )
        }
    }
}

/**
 * Core NetherFlow `.w` / `.w.em` dual-font poster word:
 * - `.w`: bold display font (`fontSpec.family`, e.g., Anton, Abril Fatface, Orbitron, Monoton, Press Start 2P)
 * - `.w.em`: contrasting italic editorial serif/script (`fontSpec.accentFamily`, e.g., Instrument Serif Italic, Playfair Italic, Kaushan Script)
 * - `.w.now`: Sweeping `-7°` skewed mood-accent block (`.es-blk`) with dark `#0A0B10` ink!
 */
@Composable
private fun NetherFlowPosterWord(
    word: YumaLyricsWord,
    wordIndex: Int = 0,
    totalWords: Int = 1,
    posMs: Long,
    fontSize: TextUnit,
    fontSpec: NetherFlowFontSpec,
    moodAccent: Color,
    moodSecondary: Color = moodAccent,
    darkBlockInk: Color,
    textColor: Color,
    lensMagnify: Boolean = false,
    popTilt: Boolean = false,
) {
    val dur = (word.endMs - word.startMs).coerceAtLeast(90L)
    val wordFrac = ((posMs - word.startMs).toFloat() / dur.toFloat()).coerceIn(0f, 1f)
    val isNow = posMs >= word.startMs && posMs <= (word.endMs + 90L)
    val isSung = posMs > word.endMs + 90L
    val isEmphasized = remember(word.text, wordIndex, totalWords) {
        isNetherFlowEmphasizedWord(word.text, wordIndex, totalWords)
    }

    val targetScale = when {
        isNow && lensMagnify -> 1.18f
        isNow -> 1.08f
        isSung -> 1.0f
        else -> 0.90f
    }
    val animScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
        label = "PosterWordScale",
    )
    val animTilt by animateFloatAsState(
        targetValue = if (isNow && popTilt) -2.2f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "PosterWordTilt",
    )

    val blockSweep = if (isNow) (0.35f + 0.65f * wordFrac).coerceIn(0f, 1f) else 0f
    val displayColor = when {
        isNow -> Color.White
        isSung && isEmphasized -> lerp(textColor, moodAccent, 0.36f)
        isSung -> textColor
        else -> textColor.copy(alpha = 0.44f)
    }

    val renderedText = when {
        isEmphasized && fontSpec.accentItalic -> word.text
        fontSpec.uppercase -> word.text.uppercase(Locale.ROOT)
        else -> word.text
    }
    val effectiveFontSize = if (isEmphasized) (fontSize.value * fontSpec.accentScale).sp else fontSize

    val colrBrush = when {
        isNow -> Brush.linearGradient(listOf(Color.White, lerp(Color.White, moodAccent, 0.40f)))
        !isEmphasized && fontSpec.colrPalette != null && isSung -> Brush.linearGradient(fontSpec.colrPalette)
        !isEmphasized && fontSpec.colrMoodGradient && isSung -> Brush.linearGradient(listOf(moodAccent, moodSecondary))
        else -> null
    }
    val wordShadow = when {
        isNow -> Shadow(
            color = moodAccent.copy(alpha = 0.78f),
            offset = Offset.Zero,
            blurRadius = 24f,
        )
        fontSpec.glow && isSung -> Shadow(
            color = moodAccent.copy(alpha = 0.60f),
            offset = Offset.Zero,
            blurRadius = 16f,
        )
        fontSpec.glow -> Shadow(
            color = moodAccent.copy(alpha = 0.24f),
            offset = Offset.Zero,
            blurRadius = 8f,
        )
        else -> null
    }

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = animScale
                scaleY = animScale
                rotationZ = animTilt
            }
            .drawBehind {
                if (blockSweep > 0.01f) {
                    val padX = 7.dp.toPx()
                    val padY = 3.dp.toPx()
                    val left = -padX
                    val right = left + (size.width + padX * 2f) * blockSweep
                    val top = -padY
                    val bottom = size.height + padY
                    val radius = 10.dp.toPx()

                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                moodAccent.copy(alpha = 0.32f),
                                moodSecondary.copy(alpha = 0.24f),
                            ),
                            startX = left,
                            endX = right.coerceAtLeast(left + 1f),
                        ),
                        topLeft = Offset(left, top),
                        size = Size((right - left).coerceAtLeast(1f), (bottom - top).coerceAtLeast(1f)),
                        cornerRadius = CornerRadius(radius, radius),
                    )
                    drawRoundRect(
                        color = moodAccent.copy(alpha = 0.62f),
                        topLeft = Offset(left, top),
                        size = Size((right - left).coerceAtLeast(1f), (bottom - top).coerceAtLeast(1f)),
                        cornerRadius = CornerRadius(radius, radius),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                    )
                }
            }
            .padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
        val baseStyle = TextStyle(
            fontFamily = if (isEmphasized) fontSpec.accentFamily else fontSpec.family,
            fontWeight = if (isEmphasized) fontSpec.accentWeight else fontSpec.weight,
            fontStyle = if (isEmphasized && fontSpec.accentItalic) FontStyle.Italic else FontStyle.Normal,
            fontSize = effectiveFontSize,
            lineHeight = (effectiveFontSize.value * fontSpec.lineHeightRatio).sp,
            letterSpacing = if (isEmphasized) 0.sp else fontSpec.letterSpacingSp.sp,
            shadow = wordShadow,
        )
        Text(
            text = renderedText,
            maxLines = 1,
            softWrap = false,
            style = if (colrBrush != null) {
                baseStyle.copy(brush = colrBrush)
            } else {
                baseStyle.copy(color = displayColor)
            },
        )
    }
}

@Composable
internal fun NetherFlowTranslationCaption(
    line: YumaLyricsLine,
    textColor: Color,
    centered: Boolean = false,
) {
    val sub = line.translationText?.takeIf { it.isNotBlank() }
        ?: line.romanizedText?.takeIf { it.isNotBlank() }
        ?: return
    Spacer(Modifier.height(10.dp))
    Text(
        text = sub,
        textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        style = TextStyle(
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Medium,
            fontSize = 14.5.sp,
            color = textColor.copy(alpha = 0.65f),
        ),
        modifier = if (centered) Modifier.fillMaxWidth() else Modifier,
    )
}

@Composable
private fun NetherFlowInstrumentalPulse(
    moodAccent: Color,
    phase: Float,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 18.dp),
    ) {
        repeat(3) { i ->
            val pulse = 0.55f + 0.45f * sin(phase + i * 0.9f)
            Canvas(modifier = Modifier.size(14.dp)) {
                drawCircle(
                    color = moodAccent.copy(alpha = (0.42f + 0.55f * pulse).coerceIn(0f, 1f)),
                    radius = size.minDimension * 0.5f * (0.68f + 0.32f * pulse),
                )
            }
        }
    }
}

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
