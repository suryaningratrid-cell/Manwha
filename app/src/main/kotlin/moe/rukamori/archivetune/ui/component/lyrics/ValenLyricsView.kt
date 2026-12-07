/*
 * Noctyra Music — Valen Lyrics Stage & 17 Procedural Marker-Pen Scribbles
 * Faithfully ported from dodo986/valen (`ui/lyrics/{LyricsPane,Stage,SungText,Depth,Glow,Marks,Scribbles}.kt`)
 * SPDX-License-Identifier: GPL-3.0-only
 */

package moe.rukamori.archivetune.ui.component.lyrics

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.constants.LyricsTextSizeKey
import moe.rukamori.archivetune.constants.ValenDepthBlurKey
import moe.rukamori.archivetune.constants.ValenScribbleIntensity
import moe.rukamori.archivetune.constants.ValenScribbleIntensityKey
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

/**
 * All 17 procedural marker-pen scribbles ported from `dodo986/valen` (`Scribbles.kt` + `Marks.kt`).
 */
internal enum class ValenScribbleKind {
    UNDERLINE,
    DOUBLE_UNDERLINE,
    STRIKE,
    DOUBLE_STRIKE,
    CROSS,
    SCRATCH,
    HATCH,
    ZIGZAG,
    BOX,
    LOOP,
    ECHO_LOOP,
    SWIPE,
    BURST,
    BRACKETS,
    DOT_TRAIL,
    CARET,
    SCALLOP,
}

private object ValenDepthMath {
    private const val DepthFloor = 0.24f
    private const val PastStep = 0.28f
    private const val NearStep = 0.18f
    private const val BlurLines = 3

    fun focus(distance: Int): Float = when {
        distance == 0 -> 1f
        distance < 0 -> max(DepthFloor, 1f + distance * PastStep)
        else -> max(DepthFloor, 1f - distance * NearStep)
    }

    fun alpha(focus: Float, blurEnabled: Boolean): Float {
        val floorAlpha = if (blurEnabled) 0.30f else 0.22f
        return (floorAlpha + (1f - floorAlpha) * focus).coerceIn(0f, 1f)
    }

    fun blurPx(focus: Float, density: Density): Float {
        if (focus >= 0.99f) return 0f
        val maxBlurPx = with(density) { 4.2.dp.toPx() }
        return ((1f - focus) * maxBlurPx * 4f).roundToInt() / 4f
    }

    fun shouldBlur(distance: Int, enabled: Boolean): Boolean =
        enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && distance in -BlurLines..BlurLines && distance != 0
}

/**
 * Valen `Glow.kt`: A soft feathered pool of colour squeezed into an ellipse with zero hard edges.
 */
private fun DrawScope.drawValenLightPool(
    center: Offset,
    width: Float,
    height: Float,
    color: Color,
    strength: Float,
) {
    if (strength <= 0.004f || width <= 1f || height <= 1f) return
    val a = (color.alpha * strength).coerceIn(0f, 1f)
    if (a <= 0.004f) return
    val radius = height / 2f
    val brush = Brush.radialGradient(
        colors = listOf(
            color.copy(alpha = a),
            color.copy(alpha = a * 0.62f),
            color.copy(alpha = a * 0.22f),
            color.copy(alpha = 0f),
        ),
        center = center,
        radius = radius,
    )
    scale(width / height, 1f, center) {
        drawCircle(brush = brush, radius = radius, center = center)
    }
}

private data class LineScribbleAssignment(
    val wordIndex: Int,
    val kind: ValenScribbleKind,
    val markerColor: Color,
    val seed: Int,
)

private fun assignValenScribble(
    lineIndex: Int,
    words: List<YumaLyricsWord>,
    intensity: ValenScribbleIntensity,
    accentColor: Color,
): LineScribbleAssignment? {
    if (intensity == ValenScribbleIntensity.OFF || words.isEmpty()) return null
    val hash = (lineIndex * 73856093) xor (words.sumOf { it.text.hashCode() } * 19349663)
    val positiveHash = abs(hash)

    val triggerModulo = when (intensity) {
        ValenScribbleIntensity.OFF -> return null
        ValenScribbleIntensity.SUBTLE -> 4
        ValenScribbleIntensity.EXPRESSIVE -> 2
        ValenScribbleIntensity.WILD -> 1
    }
    if (positiveHash % triggerModulo != 0) return null

    // Prefer emotionally prominent / longer words near the end or peak of the phrase
    val candidateIndices = words.indices.filter { words[it].text.trim().length >= 3 }
    val targetWordIdx = if (candidateIndices.isNotEmpty()) {
        candidateIndices[positiveHash % candidateIndices.size]
    } else {
        words.lastIndex
    }

    val kinds = ValenScribbleKind.entries
    val chosenKind = kinds[(positiveHash / 7) % kinds.size]

    val markerPalette = listOf(
        lerp(accentColor, Color(0xFFFFE066), 0.42f),
        lerp(accentColor, Color(0xFFFF5E8E), 0.45f),
        lerp(accentColor, Color(0xFF5CE1E6), 0.40f),
        lerp(accentColor, Color(0xFFA8FF60), 0.36f),
    )
    val markerColor = markerPalette[(positiveHash / 13) % markerPalette.size]

    return LineScribbleAssignment(
        wordIndex = targetWordIdx,
        kind = chosenKind,
        markerColor = markerColor,
        seed = positiveHash,
    )
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun ValenLyricsView(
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
    val currentPosProvider by androidx.compose.runtime.rememberUpdatedState(positionMsProvider)
    var posMs by remember { androidx.compose.runtime.mutableLongStateOf(positionMsProvider()) }
    LaunchedEffect(lines) {
        while (kotlinx.coroutines.currentCoroutineContext()[kotlinx.coroutines.Job]?.isActive != false) {
            androidx.compose.runtime.withFrameNanos {
                posMs = currentPosProvider()
            }
        }
    }
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val hudController = LocalLyricsHudController.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val (scribbleIntensity, onScribbleIntensityChange) = rememberEnumPreference(
        ValenScribbleIntensityKey,
        defaultValue = ValenScribbleIntensity.EXPRESSIVE,
    )
    val (depthBlurEnabled, onDepthBlurChange) = rememberPreference(
        ValenDepthBlurKey,
        defaultValue = true,
    )
    val (baseTextSizeSp) = rememberPreference(LyricsTextSizeKey, 26f)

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

    // Detect user manual scroll so we pause auto-follow for 3s and offer a 1-tap Resume chip
    var manualScrollActive by remember { mutableStateOf(false) }
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            manualScrollActive = true
            hudController?.showHudAndBump()
        } else if (manualScrollActive) {
            delay(3_200L)
            manualScrollActive = false
        }
    }

    // Valen Stage Spring Follow: center active line around ~34% of viewport height
    LaunchedEffect(activeIndex, autoScrollEnabled, manualScrollActive, lines.size) {
        if (!autoScrollEnabled || manualScrollActive || lines.isEmpty()) return@LaunchedEffect
        val viewportHeight = listState.layoutInfo.viewportSize.height
        val targetOffset = if (viewportHeight > 0) -(viewportHeight * 0.30f).roundToInt() else -220
        runCatching {
            listState.animateScrollToItem(
                index = activeIndex.coerceIn(0, lines.lastIndex),
                scrollOffset = targetOffset,
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "ValenStageField")
    val fieldPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(9_200, easing = LinearEasing), RepeatMode.Restart),
        label = "ValenFieldPhase",
    )
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1_400, easing = LinearEasing), RepeatMode.Restart),
        label = "ValenHeldNoteWave",
    )

    val currentLine = lines.getOrNull(activeIndex)
    val isVocalActive = currentLine != null && !currentLine.isInstrumental && currentLine.text.isNotBlank() &&
        posMs in currentLine.timeMs..(currentLine.endTimeMs + 400L)
    val lightStrength by animateFloatAsState(
        targetValue = if (isVocalActive) 0.34f else 0.16f,
        animationSpec = tween(620, easing = FastOutSlowInEasing),
        label = "ValenLightStrength",
    )
    val hudAlpha by animateFloatAsState(
        targetValue = if (hudController?.hudVisible != false) 1f else 0f,
        animationSpec = tween(260),
        label = "ValenHudAlpha",
    )

    // Pre-vocal 4.5s breath gap check (`BreathGapMs = 4500L` in Valen `Stage.kt`)
    val showIntroBreath = lines.isNotEmpty() && posMs < lines.first().timeMs && (lines.first().timeMs - posMs) <= 6_000L

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090A0E))
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { hudController?.toggleHud() },
                )
            },
    ) {
        // 1. Valen Feathered Primary `lightField` (`Glow.kt` soft pools with zero visible edges)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val driftX = size.width * (0.44f + 0.10f * sin(fieldPhase))
            val driftY = size.height * (0.37f + 0.05f * cos(fieldPhase * 0.8f))
            drawValenLightPool(
                center = Offset(driftX, driftY),
                width = size.width * 1.18f,
                height = size.height * 0.56f,
                color = accentColor,
                strength = lightStrength,
            )
            drawValenLightPool(
                center = Offset(
                    size.width * (0.64f - 0.08f * cos(fieldPhase)),
                    size.height * (0.62f + 0.06f * sin(fieldPhase * 1.2f)),
                ),
                width = size.width * 0.92f,
                height = size.height * 0.44f,
                color = lerp(accentColor, Color(0xFF6366F1), 0.42f),
                strength = lightStrength * 0.58f,
            )
        }

        // 2. Valen Cascade Lyric Stage
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                top = statusBarTop + 118.dp,
                bottom = bottomOverlayPadding + 180.dp,
                start = 24.dp,
                end = 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (showIntroBreath) {
                item(key = "valen_intro_breath") {
                    ValenBreathDots(
                        accentColor = accentColor,
                        phase = wavePhase,
                    )
                }
            }

            itemsIndexed(
                items = lines,
                key = { idx, line -> "${idx}_${line.timeMs}" },
            ) { index, line ->
                val distance = index - activeIndex
                val focus = ValenDepthMath.focus(distance)
                val animatedFocus by animateFloatAsState(
                    targetValue = focus,
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessLow),
                    label = "ValenLineFocus",
                )
                val targetScale = 0.92f + 0.08f * animatedFocus
                val cascadeY by animateFloatAsState(
                    targetValue = when {
                        distance == 0 -> 0f
                        distance < 0 -> -4f
                        else -> (distance.coerceAtMost(4) * 3.5f)
                    },
                    animationSpec = spring(dampingRatio = 0.76f, stiffness = 220f),
                    label = "ValenCascadeY",
                )
                val useBlur = ValenDepthMath.shouldBlur(distance, depthBlurEnabled)
                val blurRadiusPx = if (useBlur) ValenDepthMath.blurPx(animatedFocus, density) else 0f
                val lineAlpha = ValenDepthMath.alpha(animatedFocus, depthBlurEnabled)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = lineAlpha
                            scaleX = targetScale
                            scaleY = targetScale
                            translationY = cascadeY * density.density
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadiusPx > 0.35f) {
                                renderEffect = BlurEffect(blurRadiusPx, blurRadiusPx, TileMode.Decal)
                            }
                        }
                        .combinedClickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                manualScrollActive = false
                                onSeek(line.timeMs)
                            },
                            onLongClick = { onLineLongPress?.invoke(line) },
                        )
                        .padding(vertical = 4.dp),
                ) {
                    if (line.isInstrumental || line.text.isBlank()) {
                        if (distance in -1..1) {
                            ValenBreathDots(
                                accentColor = accentColor,
                                phase = wavePhase,
                            )
                        } else {
                            Spacer(Modifier.height(14.dp))
                        }
                    } else {
                        val effectiveWords = remember(line) { buildEffectiveWords(line) }
                        val scribble = remember(index, effectiveWords, scribbleIntensity, accentColor) {
                            assignValenScribble(index, effectiveWords, scribbleIntensity, accentColor)
                        }

                        ValenSungLineItem(
                            line = line,
                            words = effectiveWords,
                            isCurrentLine = distance == 0,
                            isPastLine = distance < 0,
                            posMs = posMs,
                            wavePhase = wavePhase,
                            baseFontSizeSp = baseTextSizeSp.coerceIn(20f, 36f),
                            textColor = textColor,
                            accentColor = accentColor,
                            scribble = scribble,
                        )
                    }
                }
            }

            if (document.songwriters.isNotEmpty()) {
                item(key = "valen_songwriters") {
                    Text(
                        text = "Written by ${document.songwriters.joinToString(", ")}",
                        color = textColor.copy(alpha = 0.36f),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 18.dp),
                    )
                }
            }
        }

        // 3. Top-Start Valen Marker-Ink & Depth Controls Pill (fades cleanly with HUD)
        if (hudAlpha > 0.02f) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 14.dp, top = statusBarTop + 68.dp)
                    .graphicsLayer { alpha = hudAlpha }
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.48f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                val inkLabel = when (scribbleIntensity) {
                    ValenScribbleIntensity.EXPRESSIVE -> "✒ Ink: Expressive"
                    ValenScribbleIntensity.WILD -> "✒ Ink: Wild"
                    ValenScribbleIntensity.SUBTLE -> "✒ Ink: Subtle"
                    ValenScribbleIntensity.OFF -> "✒ Ink: Off"
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.28f))
                        .clickable {
                            hudController?.showHudAndBump()
                            val entries = ValenScribbleIntensity.entries
                            val next = entries[(entries.indexOf(scribbleIntensity) + 1) % entries.size]
                            onScribbleIntensityChange(next)
                        }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = inkLabel,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (depthBlurEnabled) Color.White.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable {
                                hudController?.showHudAndBump()
                                onDepthBlurChange(!depthBlurEnabled)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = if (depthBlurEnabled) "DOF Blur" else "Sharp",
                            color = Color.White.copy(alpha = if (depthBlurEnabled) 0.95f else 0.6f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // 4. Resume Auto-Follow Pill when manually scrolled
        AnimatedVisibility(
            visible = manualScrollActive,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = bottomOverlayPadding + 18.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.88f))
                    .clickable {
                        manualScrollActive = false
                        coroutineScope.launch {
                            val viewportH = listState.layoutInfo.viewportSize.height
                            val offset = if (viewportH > 0) -(viewportH * 0.30f).roundToInt() else -220
                            runCatching {
                                listState.animateScrollToItem(activeIndex.coerceIn(0, lines.lastIndex), offset)
                            }
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            ) {
                Text(
                    text = "Resume Stage",
                    color = Color(0xFF0A0B10),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalTextApi::class)
@Composable
private fun ValenSungLineItem(
    line: YumaLyricsLine,
    words: List<YumaLyricsWord>,
    isCurrentLine: Boolean,
    isPastLine: Boolean,
    posMs: Long,
    wavePhase: Float,
    baseFontSizeSp: Float,
    textColor: Color,
    accentColor: Color,
    scribble: LineScribbleAssignment?,
) {
    val density = LocalDensity.current
    val litTint = remember(textColor, accentColor) { lerp(textColor, accentColor, 0.14f) }
    val unsungTint = textColor.copy(alpha = 0.38f)

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            words.forEachIndexed { wIdx, word ->
                val wordDuration = (word.endMs - word.startMs).coerceAtLeast(60L)
                val rawProgress = when {
                    isPastLine -> 1f
                    !isCurrentLine -> 0f
                    posMs >= word.endMs -> 1f
                    posMs <= word.startMs -> 0f
                    else -> ((posMs - word.startMs).toFloat() / wordDuration.toFloat()).coerceIn(0f, 1f)
                }

                val isWordSingingNow = isCurrentLine && posMs in word.startMs..(word.endMs + 90L)
                val isHeldWord = wordDuration >= 900L && isWordSingingNow

                val liftDp by animateFloatAsState(
                    targetValue = if (isWordSingingNow) -2.6f else if (rawProgress >= 1f && isCurrentLine) -0.8f else 0f,
                    animationSpec = spring(dampingRatio = 0.64f, stiffness = 380f),
                    label = "ValenWordLift",
                )
                val heldWavePx = if (isHeldWord) {
                    with(density) { (1.8.dp.toPx()) * sin(wavePhase + wIdx * 0.7f) }
                } else {
                    0f
                }

                val wordHasScribble = scribble != null && scribble.wordIndex == wIdx
                val scribbleProgress = if (wordHasScribble) {
                    when {
                        isPastLine -> 1f
                        !isCurrentLine -> 0f
                        posMs < word.startMs -> 0f
                        else -> ((posMs - word.startMs).toFloat() / (wordDuration.coerceAtLeast(320L)).toFloat()).coerceIn(0f, 1f)
                    }
                } else {
                    0f
                }
                val dripProgress = if (wordHasScribble && scribble?.kind == ValenScribbleKind.UNDERLINE && isCurrentLine && posMs > word.startMs + 220L) {
                    (((posMs - (word.startMs + 220L)).toFloat()) / 900f).coerceIn(0f, 1f)
                } else if (wordHasScribble && scribble?.kind == ValenScribbleKind.UNDERLINE && isPastLine) {
                    1f
                } else {
                    0f
                }

                // Soft-edge sweep gradient (`SungText.kt` — no offscreen compositing layer needed!)
                val wordStyle = when {
                    rawProgress <= 0.001f -> TextStyle(
                        color = unsungTint,
                        fontSize = baseFontSizeSp.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.4).sp,
                    )
                    rawProgress >= 0.999f -> TextStyle(
                        color = litTint,
                        fontSize = baseFontSizeSp.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.4).sp,
                    )
                    else -> {
                        val feather = 0.18f
                        val lo = (rawProgress - feather).coerceIn(0f, 1f)
                        val hi = (rawProgress + feather).coerceIn(0.01f, 1f)
                        TextStyle(
                            brush = Brush.horizontalGradient(
                                0.0f to litTint,
                                lo to litTint,
                                hi to unsungTint,
                                1.0f to unsungTint,
                            ),
                            fontSize = baseFontSizeSp.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.4).sp,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationY = liftDp * density.density + heldWavePx
                            if (isWordSingingNow) {
                                scaleX = 1.035f
                                scaleY = 1.035f
                            }
                        }
                        .then(
                            if (wordHasScribble && scribble != null && scribbleProgress > 0.01f) {
                                Modifier
                                    .drawBehind {
                                        // Background-layer scribbles (`SWIPE` highlighter) draw behind the glyphs
                                        if (scribble.kind == ValenScribbleKind.SWIPE) {
                                            drawValenScribbleStroke(
                                                kind = scribble.kind,
                                                progress = scribbleProgress,
                                                dripProgress = 0f,
                                                color = scribble.markerColor,
                                                seed = scribble.seed,
                                            )
                                        }
                                    }
                                    .drawWithContent {
                                        // Subtle active word glint (`Glow.kt`)
                                        if (isWordSingingNow) {
                                            drawValenLightPool(
                                                center = Offset(size.width * rawProgress, size.height * 0.55f),
                                                width = size.width * 1.2f,
                                                height = size.height * 1.3f,
                                                color = accentColor,
                                                strength = 0.22f,
                                            )
                                        }
                                        drawContent()
                                        if (scribble.kind != ValenScribbleKind.SWIPE) {
                                            drawValenScribbleStroke(
                                                kind = scribble.kind,
                                                progress = scribbleProgress,
                                                dripProgress = dripProgress,
                                                color = scribble.markerColor,
                                                seed = scribble.seed,
                                            )
                                        }
                                    }
                            } else if (isWordSingingNow) {
                                Modifier.drawBehind {
                                    drawValenLightPool(
                                        center = Offset(size.width * rawProgress, size.height * 0.55f),
                                        width = size.width * 1.15f,
                                        height = size.height * 1.25f,
                                        color = accentColor,
                                        strength = 0.20f,
                                    )
                                }
                            } else {
                                Modifier
                            },
                        )
                        .padding(horizontal = 1.dp),
                ) {
                    Text(
                        text = word.text,
                        style = wordStyle,
                    )
                }
            }
        }

        val rom = line.romanizedText?.takeIf { it.isNotBlank() }
        if (rom != null) {
            Text(
                text = rom,
                color = textColor.copy(alpha = if (isCurrentLine) 0.66f else 0.36f),
                fontSize = (baseFontSizeSp * 0.52f).coerceIn(12f, 17f).sp,
                fontWeight = FontWeight.Medium,
            )
        }
        val trans = line.translationText?.takeIf { it.isNotBlank() }
        if (trans != null) {
            Text(
                text = trans,
                color = lerp(textColor, accentColor, 0.22f).copy(alpha = if (isCurrentLine) 0.76f else 0.40f),
                fontSize = (baseFontSizeSp * 0.54f).coerceIn(12.5f, 18f).sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun ValenBreathDots(
    accentColor: Color,
    phase: Float,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 10.dp),
    ) {
        repeat(3) { i ->
            val wave = 0.5f + 0.5f * sin(phase + i * 0.95f)
            Box(
                modifier = Modifier
                    .size((7f + 3.5f * wave).dp)
                    .clip(CircleShape)
                    .background(lerp(Color.White, accentColor, 0.45f).copy(alpha = (0.32f + 0.58f * wave).coerceIn(0f, 1f))),
            )
        }
    }
}

/**
 * Procedural `PathMeasure` marker-pen renderer covering all 17 Valen `Scribbles.kt` annotations + ink mist specks.
 */
private fun DrawScope.drawValenScribbleStroke(
    kind: ValenScribbleKind,
    progress: Float,
    dripProgress: Float,
    color: Color,
    seed: Int,
) {
    val w = size.width
    val h = size.height
    if (w <= 2f || h <= 2f || progress <= 0.01f) return

    val fullPath = Path()
    val strokePx = when (kind) {
        ValenScribbleKind.SWIPE -> h * 0.52f
        ValenScribbleKind.DOT_TRAIL -> 3.2.dp.toPx()
        else -> 2.6.dp.toPx()
    }
    val strokeAlpha = if (kind == ValenScribbleKind.SWIPE) 0.30f else 0.88f

    when (kind) {
        ValenScribbleKind.UNDERLINE -> {
            val y = h * 0.95f
            fullPath.moveTo(-2f, y + 1.5f)
            fullPath.quadraticTo(w * 0.48f, y - 3.5f, w + 3f, y + 1f)
        }
        ValenScribbleKind.DOUBLE_UNDERLINE -> {
            val y1 = h * 0.92f
            val y2 = h * 1.03f
            fullPath.moveTo(-2f, y1)
            fullPath.quadraticTo(w * 0.5f, y1 - 2.5f, w + 2f, y1 + 0.5f)
            fullPath.moveTo(2f, y2)
            fullPath.quadraticTo(w * 0.52f, y2 + 2f, w - 1f, y2 - 1f)
        }
        ValenScribbleKind.STRIKE -> {
            val y = h * 0.54f
            fullPath.moveTo(-4f, y + 2f)
            fullPath.quadraticTo(w * 0.5f, y - 3f, w + 4f, y - 1f)
        }
        ValenScribbleKind.DOUBLE_STRIKE -> {
            fullPath.moveTo(-3f, h * 0.46f)
            fullPath.lineTo(w + 3f, h * 0.42f)
            fullPath.moveTo(-2f, h * 0.60f)
            fullPath.lineTo(w + 4f, h * 0.57f)
        }
        ValenScribbleKind.CROSS -> {
            fullPath.moveTo(w * 0.15f, h * 0.18f)
            fullPath.lineTo(w * 0.85f, h * 0.86f)
            fullPath.moveTo(w * 0.85f, h * 0.18f)
            fullPath.lineTo(w * 0.15f, h * 0.86f)
        }
        ValenScribbleKind.SCRATCH -> {
            val steps = 5
            fullPath.moveTo(0f, h * 0.65f)
            for (i in 1..steps) {
                val x = w * (i.toFloat() / steps)
                val y = if (i % 2 == 0) h * 0.35f else h * 0.72f
                fullPath.lineTo(x, y)
            }
        }
        ValenScribbleKind.HATCH -> {
            for (i in 0..2) {
                val x0 = w * (0.22f + i * 0.24f)
                fullPath.moveTo(x0 - 5f, h * 0.88f)
                fullPath.lineTo(x0 + 7f, h * 0.20f)
            }
        }
        ValenScribbleKind.ZIGZAG -> {
            val teeth = 6
            val yBase = h * 0.96f
            fullPath.moveTo(0f, yBase)
            for (i in 1..teeth) {
                val x = w * (i.toFloat() / teeth)
                val dy = if (i % 2 == 0) 3.5f else -3.5f
                fullPath.lineTo(x, yBase + dy)
            }
        }
        ValenScribbleKind.BOX -> {
            val padX = 4.dp.toPx()
            val padY = 2.dp.toPx()
            fullPath.moveTo(-padX, -padY)
            fullPath.lineTo(w + padX, -padY + 1.5f)
            fullPath.lineTo(w + padX - 1f, h + padY)
            fullPath.lineTo(-padX + 1.5f, h + padY - 1f)
            fullPath.lineTo(-padX, -padY + 3f)
        }
        ValenScribbleKind.LOOP -> {
            val cx = w * 0.5f
            val cy = h * 0.52f
            val rx = w * 0.56f + 5.dp.toPx()
            val ry = h * 0.56f + 3.dp.toPx()
            val pts = 26
            for (i in 0..pts) {
                val a = -0.35f + (i.toFloat() / pts) * (2.18f * PI.toFloat())
                val wobble = 1f + 0.03f * sin(a * 3f)
                val px = cx + cos(a) * rx * wobble
                val py = cy + sin(a) * ry * wobble
                if (i == 0) fullPath.moveTo(px, py) else fullPath.lineTo(px, py)
            }
        }
        ValenScribbleKind.ECHO_LOOP -> {
            val cx = w * 0.5f
            val cy = h * 0.52f
            val rx = w * 0.55f + 4.dp.toPx()
            val ry = h * 0.54f + 2.dp.toPx()
            val pts = 38
            for (i in 0..pts) {
                val a = (i.toFloat() / pts) * (3.65f * PI.toFloat())
                val grow = 1f + (i.toFloat() / pts) * 0.12f
                val px = cx + cos(a) * rx * grow
                val py = cy + sin(a) * ry * grow
                if (i == 0) fullPath.moveTo(px, py) else fullPath.lineTo(px, py)
            }
        }
        ValenScribbleKind.SWIPE -> {
            val y = h * 0.56f
            fullPath.moveTo(-3f, y + 1f)
            fullPath.quadraticTo(w * 0.5f, y - 2f, w + 4f, y)
        }
        ValenScribbleKind.BURST -> {
            val rays = listOf(
                Offset(w * 0.22f, -3f) to Offset(w * 0.14f, -12f),
                Offset(w * 0.50f, -5f) to Offset(w * 0.50f, -15f),
                Offset(w * 0.78f, -3f) to Offset(w * 0.86f, -12f),
            )
            rays.forEach { (s, e) ->
                fullPath.moveTo(s.x, s.y)
                fullPath.lineTo(e.x, e.y)
            }
        }
        ValenScribbleKind.BRACKETS -> {
            val px = 5.dp.toPx()
            fullPath.moveTo(3f, 0f)
            fullPath.lineTo(-px, 1f)
            fullPath.lineTo(-px, h - 1f)
            fullPath.lineTo(3f, h)
            fullPath.moveTo(w - 3f, 0f)
            fullPath.lineTo(w + px, 1f)
            fullPath.lineTo(w + px, h - 1f)
            fullPath.lineTo(w - 3f, h)
        }
        ValenScribbleKind.DOT_TRAIL -> {
            val dots = 5
            val y = h * 1.02f
            for (i in 0 until dots) {
                val x = w * ((i + 0.5f) / dots)
                fullPath.moveTo(x - 1f, y)
                fullPath.lineTo(x + 1f, y)
            }
        }
        ValenScribbleKind.CARET -> {
            val y = h * 1.04f
            fullPath.moveTo(w * 0.34f, y + 6f)
            fullPath.lineTo(w * 0.50f, y - 2f)
            fullPath.lineTo(w * 0.66f, y + 6f)
        }
        ValenScribbleKind.SCALLOP -> {
            val waves = 5
            val y = h * 0.96f
            val step = w / waves
            fullPath.moveTo(0f, y)
            for (i in 0 until waves) {
                val xMid = (i + 0.5f) * step
                val xEnd = (i + 1f) * step
                fullPath.quadraticTo(xMid, y + 6f, xEnd, y)
            }
        }
    }

    // Progressive android.graphics.PathMeasure reveal across all contours
    val measure = android.graphics.PathMeasure(fullPath.asAndroidPath(), false)
    val contourLengths = mutableListOf<Float>()
    do {
        val len = measure.length
        if (len > 0.5f) contourLengths.add(len)
    } while (measure.nextContour())

    val totalLength = contourLengths.sumOf { it.toDouble() }.toFloat().coerceAtLeast(1f)
    var remaining = totalLength * progress.coerceIn(0f, 1f)
    val revealMeasure = android.graphics.PathMeasure(fullPath.asAndroidPath(), false)

    do {
        if (remaining <= 0.2f) break
        val contourLen = revealMeasure.length
        if (contourLen > 0.5f) {
            val take = remaining.coerceAtMost(contourLen)
            val androidSeg = android.graphics.Path()
            revealMeasure.getSegment(0f, take, androidSeg, true)
            remaining -= take
            drawPath(
                path = androidSeg.asComposePath(),
                color = color.copy(alpha = strokeAlpha),
                style = Stroke(
                    width = strokePx,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
    } while (revealMeasure.nextContour())

    // Valen wet paint drip (`Motion.DripMs = 900`) on marker underlines
    if (kind == ValenScribbleKind.UNDERLINE && dripProgress > 0.02f) {
        val dripX = w * (0.28f + ((seed % 45) / 100f))
        val dripStartY = h * 0.95f
        val dripLen = (13.dp.toPx()) * FastOutSlowInEasing.transform(dripProgress)
        drawLine(
            color = color.copy(alpha = 0.82f),
            start = Offset(dripX, dripStartY),
            end = Offset(dripX, dripStartY + dripLen),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = color.copy(alpha = 0.90f),
            radius = 2.4.dp.toPx(),
            center = Offset(dripX, dripStartY + dripLen),
        )
    }

    // Valen marker ink mist specks near the flick end once >65% drawn
    if (progress > 0.65f && kind != ValenScribbleKind.SWIPE) {
        val mistAlpha = ((progress - 0.65f) / 0.35f).coerceIn(0f, 1f) * 0.65f
        val specks = listOf(
            Offset(w + 3f, h * 0.82f - (seed % 5)),
            Offset(w + 7f, h * 0.92f + (seed % 4)),
            Offset(-4f, h * 0.88f),
        )
        drawPoints(
            points = specks,
            pointMode = PointMode.Points,
            color = color.copy(alpha = mistAlpha),
            strokeWidth = 2.1.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
