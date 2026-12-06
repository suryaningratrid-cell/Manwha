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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import moe.rukamori.archivetune.constants.NetherFlowSubEffect
import moe.rukamori.archivetune.constants.NetherFlowSubEffectKey
import moe.rukamori.archivetune.utils.rememberEnumPreference

private val PosterStageStyles = listOf(
    NetherFlowSubEffect.WALL,
    NetherFlowSubEffect.TOWER,
    NetherFlowSubEffect.LENS,
    NetherFlowSubEffect.POP,
)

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
    val lines = document.lines
    val posMs = positionMsProvider()
    val (storedSubEffect, onSubEffectChange) = rememberEnumPreference(
        NetherFlowSubEffectKey,
        defaultValue = NetherFlowSubEffect.WALL,
    )
    // Normalize legacy enum values to NetherFlow's real upstream poster modes
    val activeStyle = when (storedSubEffect) {
        NetherFlowSubEffect.WALL,
        NetherFlowSubEffect.NEON_SWEEP -> NetherFlowSubEffect.WALL
        NetherFlowSubEffect.TOWER -> NetherFlowSubEffect.TOWER
        NetherFlowSubEffect.LENS,
        NetherFlowSubEffect.WAVE_BOB -> NetherFlowSubEffect.LENS
        NetherFlowSubEffect.POP,
        NetherFlowSubEffect.SHATTER_SHARDS -> NetherFlowSubEffect.POP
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

    val moodAccent = remember(accentColor) {
        // Ensure vibrant poster contrast so dark letters pop cleanly on the mood block
        lerp(accentColor, Color.White, 0.16f)
    }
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
    val prevLine = lines.getOrNull(activeIndex - 1)
    val nextLine = lines.getOrNull(activeIndex + 1)

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = bottomOverlayPadding),
    ) {
        // Subtle radial mood glow behind the poster stage
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to moodAccent.copy(alpha = 0.18f),
                    0.55f to moodAccent.copy(alpha = 0.05f),
                    1.0f to Color.Transparent,
                    center = Offset(size.width * 0.5f, size.height * 0.46f),
                    radius = size.minDimension * 0.72f,
                ),
                radius = size.minDimension * 0.72f,
                center = Offset(size.width * 0.5f, size.height * 0.46f),
            )
        }

        // Top-Start NetherFlow Poster Stage Mode Selector (`Wall` · `Tower` · `Lens` · `Pop`)
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 10.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.44f))
                .border(0.8.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                .padding(horizontal = 6.dp, vertical = 4.dp),
        ) {
            PosterStageStyles.forEach { style ->
                val selected = style == activeStyle
                val name = when (style) {
                    NetherFlowSubEffect.WALL -> "Wall"
                    NetherFlowSubEffect.TOWER -> "Tower"
                    NetherFlowSubEffect.LENS -> "Lens"
                    else -> "Pop"
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) moodAccent else Color.Transparent)
                        .clickable { onSubEffectChange(style) }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = name.uppercase(Locale.ROOT),
                        style = TextStyle(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp,
                            color = if (selected) darkBlockInk else Color.White.copy(alpha = 0.68f),
                        ),
                    )
                }
            }
        }

        // Right-edge NetherFlow Song Map Section Dots (tap any dot to jump through song!)
        if (lines.size > 1) {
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
                    .padding(end = 10.dp, top = 56.dp, bottom = 56.dp),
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
                            .clickable { onSeek(lines[sampleIdx].timeMs) },
                    )
                }
            }
        }

        // Main Poster Stage
        if (currentLine != null) {
            BoxWithConstraints(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 20.dp, end = 28.dp, top = 52.dp, bottom = 16.dp)
                    .combinedClickable(
                        onClick = { onSeek(currentLine.timeMs) },
                        onLongClick = { onLineLongPress?.invoke(currentLine) },
                    ),
            ) {
                val stageWidthDp = maxWidth
                AnimatedContent(
                    targetState = activeIndex to activeStyle,
                    transitionSpec = {
                        (slideInVertically(
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 260f),
                        ) { h -> (h * 0.28f).roundToInt() } +
                            scaleIn(initialScale = 0.90f, animationSpec = tween(240)) +
                            fadeIn(tween(200))) togetherWith
                            (slideOutVertically(tween(180)) { h -> -(h * 0.22f).roundToInt() } +
                                scaleOut(targetScale = 0.92f, animationSpec = tween(180)) +
                                fadeOut(tween(150)))
                    },
                    label = "NetherFlowPosterLine",
                ) { (lineIdx, style) ->
                    val line = lines.getOrNull(lineIdx) ?: return@AnimatedContent
                    if (line.isInstrumental || line.text.isBlank()) {
                        NetherFlowInstrumentalPulse(moodAccent = moodAccent, phase = swingPhase * 3f)
                    } else {
                        val words = remember(line) { buildEffectiveWords(line) }
                        val longestLen = remember(words) { words.maxOfOrNull { it.text.length } ?: 1 }
                        // Auto-fit uppercase poster font size so even long words never wrap mid-word!
                        val baseFontSp = remember(words.size, longestLen, stageWidthDp, style) {
                            val widthFit = (stageWidthDp.value / (longestLen.coerceAtLeast(5) * 0.66f))
                            val countCap = when {
                                words.size <= 3 -> 46f
                                words.size <= 6 -> 38f
                                words.size <= 10 -> 31f
                                else -> 25f
                            }
                            val raw = minOf(widthFit, countCap)
                            when (style) {
                                NetherFlowSubEffect.TOWER -> raw.coerceIn(22f, 40f)
                                NetherFlowSubEffect.LENS -> raw.coerceIn(24f, 42f)
                                else -> raw.coerceIn(21f, 44f)
                            }.sp
                        }

                        when (style) {
                            NetherFlowSubEffect.WALL -> NetherFlowWallStage(
                                line = line,
                                words = words,
                                posMs = posMs,
                                baseFontSp = baseFontSp,
                                moodAccent = moodAccent,
                                darkBlockInk = darkBlockInk,
                                textColor = textColor,
                                swingPhase = swingPhase,
                                tiltPhase = tiltPhase,
                            )
                            NetherFlowSubEffect.TOWER -> NetherFlowTowerStage(
                                line = line,
                                words = words,
                                posMs = posMs,
                                baseFontSp = baseFontSp,
                                moodAccent = moodAccent,
                                darkBlockInk = darkBlockInk,
                                textColor = textColor,
                            )
                            NetherFlowSubEffect.LENS -> NetherFlowLensStage(
                                line = line,
                                words = words,
                                posMs = posMs,
                                baseFontSp = baseFontSp,
                                moodAccent = moodAccent,
                                darkBlockInk = darkBlockInk,
                                textColor = textColor,
                            )
                            else -> NetherFlowPopStage(
                                prevLine = prevLine,
                                line = line,
                                nextLine = nextLine,
                                words = words,
                                posMs = posMs,
                                baseFontSp = baseFontSp,
                                moodAccent = moodAccent,
                                darkBlockInk = darkBlockInk,
                                textColor = textColor,
                                onSeek = onSeek,
                            )
                        }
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
@Composable
private fun NetherFlowWallStage(
    line: YumaLyricsLine,
    words: List<YumaLyricsWord>,
    posMs: Long,
    baseFontSp: TextUnit,
    moodAccent: Color,
    darkBlockInk: Color,
    textColor: Color,
    swingPhase: Float,
    tiltPhase: Float,
) {
    val density = LocalDensity.current.density
    val rows = remember(words) {
        val result = mutableListOf<List<YumaLyricsWord>>()
        var i = 0
        while (i < words.size) {
            if (i + 1 < words.size && words[i].text.length + words[i + 1].text.length <= 10) {
                result.add(listOf(words[i], words[i + 1]))
                i += 2
            } else {
                result.add(listOf(words[i]))
                i += 1
            }
        }
        result
    }

    val rotY = sin(swingPhase) * 9.5f
    val rotX = cos(tiltPhase) * 5.5f

    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .graphicsLayer {
                rotationY = rotY
                rotationX = rotX
                cameraDistance = 14f * density
            },
    ) {
        rows.forEachIndexed { rowIdx, rowWords ->
            // NetherFlow `.wrow:nth-child(3n+2)` / `(3n)` stagger
            val staggerDp = when (rowIdx % 3) {
                1 -> 18.dp
                2 -> 8.dp
                else -> 0.dp
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.offset(x = staggerDp),
            ) {
                rowWords.forEach { w ->
                    NetherFlowPosterWord(
                        word = w,
                        posMs = posMs,
                        fontSize = baseFontSp,
                        moodAccent = moodAccent,
                        darkBlockInk = darkBlockInk,
                        textColor = textColor,
                    )
                }
            }
        }

        NetherFlowTranslationCaption(line = line, textColor = textColor)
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
    moodAccent: Color,
    darkBlockInk: Color,
    textColor: Color,
) {
    val visibleWords = if (words.size <= 7) {
        words
    } else {
        val activeWordIdx = words.indexOfLast { posMs >= it.startMs }.coerceAtLeast(0)
        val from = (activeWordIdx - 3).coerceIn(0, (words.size - 7).coerceAtLeast(0))
        words.subList(from, (from + 7).coerceAtMost(words.size))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        modifier = Modifier.fillMaxWidth(),
    ) {
        visibleWords.forEachIndexed { idx, w ->
            val rhythmScale = if (idx % 4 == 0) 1.15f else 1.0f
            NetherFlowPosterWord(
                word = w,
                posMs = posMs,
                fontSize = (baseFontSp.value * rhythmScale).sp,
                moodAccent = moodAccent,
                darkBlockInk = darkBlockInk,
                textColor = textColor,
            )
        }
        NetherFlowTranslationCaption(line = line, textColor = textColor, centered = true)
    }
}

/**
 * NetherFlow `LENS` (`.la-lens` / `.la-fisheye`):
 * Optical circular glass ring in the middle of the stage magnifying the currently sung word!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NetherFlowLensStage(
    line: YumaLyricsLine,
    words: List<YumaLyricsWord>,
    posMs: Long,
    baseFontSp: TextUnit,
    moodAccent: Color,
    darkBlockInk: Color,
    textColor: Color,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxWidth(),
    ) {
        // Optical glass lens ring & specular rim from NetherFlow `.la-fisheye .lyr .cur::before`
        Canvas(modifier = Modifier.size(270.dp)) {
            val r = size.minDimension * 0.48f
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to moodAccent.copy(alpha = 0.11f),
                    0.68f to Color.Transparent,
                    0.94f to moodAccent.copy(alpha = 0.22f),
                    1.0f to Color.Transparent,
                ),
                radius = r,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.20f),
                radius = r,
                style = Stroke(width = 1.2.dp.toPx()),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                words.forEach { w ->
                    NetherFlowPosterWord(
                        word = w,
                        posMs = posMs,
                        fontSize = baseFontSp,
                        moodAccent = moodAccent,
                        darkBlockInk = darkBlockInk,
                        textColor = textColor,
                        lensMagnify = true,
                    )
                }
            }
            NetherFlowTranslationCaption(line = line, textColor = textColor, centered = true)
        }
    }
}

/**
 * NetherFlow `POP` (`.la-pop`):
 * Full stage with dim `prev` above, bouncy `.cur` poster words in center, and dim `next` below!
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
    moodAccent: Color,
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
            Text(
                text = prevLine.text.uppercase(Locale.ROOT),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    letterSpacing = (-0.3).sp,
                    color = textColor.copy(alpha = 0.28f),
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
                words.forEach { w ->
                    NetherFlowPosterWord(
                        word = w,
                        posMs = posMs,
                        fontSize = baseFontSp,
                        moodAccent = moodAccent,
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
                text = nextLine.text.uppercase(Locale.ROOT),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    letterSpacing = (-0.3).sp,
                    color = textColor.copy(alpha = 0.34f),
                ),
                modifier = Modifier.clickable { onSeek(nextLine.timeMs) },
            )
        }
    }
}

/**
 * Core NetherFlow `.w` poster word:
 * - Unsung: `44%` ink, `scale = 0.90f`
 * - Now singing (`.w.now`): Sweeping `-7°` skewed mood-accent block (`.es-blk`) growing left-to-right
 *   with contrasting dark background-colored letters (`#0A0B10`) & forward pop (`1.07f` / `1.16f`)!
 * - Already sung (`.w.on`): Full crisp white poster ink!
 */
@Composable
private fun NetherFlowPosterWord(
    word: YumaLyricsWord,
    posMs: Long,
    fontSize: TextUnit,
    moodAccent: Color,
    darkBlockInk: Color,
    textColor: Color,
    lensMagnify: Boolean = false,
    popTilt: Boolean = false,
) {
    val dur = (word.endMs - word.startMs).coerceAtLeast(90L)
    val wordFrac = ((posMs - word.startMs).toFloat() / dur.toFloat()).coerceIn(0f, 1f)
    val isNow = posMs >= word.startMs && posMs <= (word.endMs + 90L)
    val isSung = posMs > word.endMs + 90L

    val targetScale = when {
        isNow && lensMagnify -> 1.18f
        isNow -> 1.07f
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

    val blockSweep = if (isNow) (0.28f + 0.72f * wordFrac).coerceIn(0f, 1f) else 0f
    val displayColor = when {
        isNow -> darkBlockInk
        isSung -> textColor
        else -> textColor.copy(alpha = 0.42f)
    }

    val skewPath = remember { Path() }

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = animScale
                scaleY = animScale
                rotationZ = animTilt
            }
            .drawBehind {
                if (blockSweep > 0.01f) {
                    val padX = 6.dp.toPx()
                    val padY = 2.dp.toPx()
                    val skewX = 5.dp.toPx()
                    val left = -padX
                    val right = left + (size.width + padX * 2f) * blockSweep
                    val top = -padY
                    val bottom = size.height + padY

                    // Subtle mood glow behind the sweeping block
                    drawRoundRect(
                        color = moodAccent.copy(alpha = 0.36f),
                        topLeft = Offset(left - 3.dp.toPx(), top - 2.dp.toPx()),
                        size = Size((right - left) + 6.dp.toPx(), (bottom - top) + 4.dp.toPx()),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    )

                    // Skewed `-7°` NetherFlow `.es-blk` poster highlight block
                    skewPath.reset()
                    skewPath.moveTo(left + skewX, top)
                    skewPath.lineTo(right + skewX, top)
                    skewPath.lineTo(right - skewX * 0.5f, bottom)
                    skewPath.lineTo(left - skewX * 0.5f, bottom)
                    skewPath.close()
                    drawPath(path = skewPath, color = moodAccent)
                }
            }
            .padding(horizontal = 3.dp, vertical = 1.dp),
    ) {
        Text(
            text = word.text.uppercase(Locale.ROOT),
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Black,
                fontSize = fontSize,
                lineHeight = (fontSize.value * 1.04f).sp,
                letterSpacing = (-0.8).sp,
                color = displayColor,
            ),
        )
    }
}

@Composable
private fun NetherFlowTranslationCaption(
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
