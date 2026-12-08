/*
 * Noctyra Music — AETHER Lyrics Engine (`Constellations` + `Verse`)
 * Faithfully ported from GHOSTxASR/AETHER:
 *   - `Constellations.kt` (Night-sky star chart, FluidSpring camera & zoom, Canticum LightCross, hairlines)
 *   - `Verse.kt` (34sp ExtraBold Serif, 30dp WipeFeather, 2dp WordRise, shallow falloff & blur)
 *   - `Fluid.kt` & `Wordmark.kt` (`FluidSpring`, `FluidValue`, `drawLightCross`)
 * Licensed under GPL-3.0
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import kotlinx.coroutines.isActive
import moe.rukamori.archivetune.constants.AetherSubMode
import moe.rukamori.archivetune.constants.AetherSubModeKey
import moe.rukamori.archivetune.utils.rememberEnumPreference

/**
 * Exact closed-form damped harmonic oscillator from `GHOSTxASR/AETHER` (`Fluid.kt`).
 */
private class AetherFluidSpring(val response: Float, val damping: Float) {
    val omega: Float = (2.0 * PI / response).toFloat()

    fun solve(x0: Float, v0: Float, t: Float): Pair<Float, Float> {
        val w = omega
        val z = damping
        return when {
            abs(z - 1f) < 1e-5f -> {
                val a = x0
                val b = v0 + w * x0
                val e = exp(-w * t)
                (a + b * t) * e to (b - w * (a + b * t)) * e
            }
            z < 1f -> {
                val wd = w * sqrt(1f - z * z)
                val a = x0
                val b = (v0 + z * w * x0) / wd
                val e = exp(-z * w * t)
                val c = cos(wd * t)
                val s = sin(wd * t)
                e * (a * c + b * s) to e * ((b * wd - a * z * w) * c - (a * wd + b * z * w) * s)
            }
            else -> {
                val g = sqrt(z * z - 1f)
                val r1 = -w * (z - g)
                val r2 = -w * (z + g)
                val c2 = (v0 - r1 * x0) / (r2 - r1)
                val c1 = x0 - c2
                val e1 = exp(r1 * t)
                val e2 = exp(r2 * t)
                c1 * e1 + c2 * e2 to c1 * r1 * e1 + c2 * r2 * e2
            }
        }
    }

    companion object {
        fun atRest(offset: Float, velocity: Float): Boolean =
            abs(offset) < 0.5f && abs(velocity) < 5f
    }
}

private class AetherFluidValue(
    initial: Float,
    private val spring: AetherFluidSpring,
    private val unit: Float = 1f,
) {
    var value = initial
        private set
    var velocity = 0f
        private set
    var target = initial
        private set
    private var from = initial
    private var startVelocity = 0f
    private var elapsed = 0f

    fun retarget(to: Float) {
        if (abs(to - target) < 1e-5f) return
        from = value
        startVelocity = velocity
        target = to
        elapsed = 0f
    }

    fun snap(to: Float) {
        value = to; target = to; from = to; velocity = 0f; startVelocity = 0f; elapsed = 0f
    }

    fun step(dt: Float): Float {
        elapsed += dt
        val (offset, v) = spring.solve(from - target, startVelocity, elapsed)
        if (AetherFluidSpring.atRest(offset / unit, v / unit)) {
            value = target
            velocity = 0f
        } else {
            value = target + offset
            velocity = v
        }
        return value
    }
}

/**
 * Exact Canticum Cross of Light from `GHOSTxASR/AETHER` (`Wordmark.kt` `drawLightCross`).
 */
private fun DrawScope.drawAetherLightCross(
    intensity: Float = 1f,
    centre: Offset = center,
    extent: Float = size.minDimension,
    tint: Color = Color.White,
) {
    val i = intensity.coerceIn(0f, 1.5f)
    val s = extent
    drawCircle(
        brush = Brush.radialGradient(
            listOf(tint.copy(alpha = 0.42f * i), tint.copy(alpha = 0.08f * i), Color.Transparent),
            centre,
            s * 0.30f,
        ),
        radius = s * 0.30f,
        center = centre,
        blendMode = BlendMode.Plus,
    )
    fun beam(halfLength: Float, thickness: Float, alpha: Float, vertical: Boolean) {
        val brush = if (vertical) {
            Brush.verticalGradient(
                listOf(Color.Transparent, tint.copy(alpha = alpha), Color.Transparent),
                centre.y - halfLength,
                centre.y + halfLength,
            )
        } else {
            Brush.horizontalGradient(
                listOf(Color.Transparent, tint.copy(alpha = alpha), Color.Transparent),
                centre.x - halfLength,
                centre.x + halfLength,
            )
        }
        val topLeft = if (vertical) {
            Offset(centre.x - thickness / 2f, centre.y - halfLength)
        } else {
            Offset(centre.x - halfLength, centre.y - thickness / 2f)
        }
        val sz = if (vertical) Size(thickness, halfLength * 2f) else Size(halfLength * 2f, thickness)
        drawRect(brush, topLeft, sz, blendMode = BlendMode.Plus)
    }
    beam(s * 0.50f, s * 0.014f, 0.95f * i, vertical = true)
    beam(s * 0.50f, s * 0.052f, 0.18f * i, vertical = true)
    beam(s * 0.30f, s * 0.013f, 0.90f * i, vertical = false)
    beam(s * 0.30f, s * 0.046f, 0.15f * i, vertical = false)
    rotate(45f, centre) {
        beam(s * 0.11f, s * 0.009f, 0.50f * i, vertical = true)
        beam(s * 0.11f, s * 0.009f, 0.50f * i, vertical = false)
    }
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.White.copy(alpha = i), Color.White.copy(alpha = 0f)),
            centre,
            s * 0.045f,
        ),
        radius = s * 0.045f,
        center = centre,
        blendMode = BlendMode.Plus,
    )
}

private class AetherSkySprites(density: Density, layoutDirection: LayoutDirection, tint: Color) {
    val crossSize = 160
    val glowSize = 120
    val cross: ImageBitmap = ImageBitmap(crossSize, crossSize).also { bmp ->
        CanvasDrawScope().draw(density, layoutDirection, ComposeCanvas(bmp), Size(crossSize.toFloat(), crossSize.toFloat())) {
            drawAetherLightCross(intensity = 1f, tint = lerp(Color.White, tint, 0.22f))
        }
    }
    val glow: ImageBitmap = ImageBitmap(glowSize, glowSize).also { bmp ->
        CanvasDrawScope().draw(density, layoutDirection, ComposeCanvas(bmp), Size(glowSize.toFloat(), glowSize.toFloat())) {
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color.White.copy(alpha = 0.85f),
                    0.28f to tint.copy(alpha = 0.35f),
                    0.65f to tint.copy(alpha = 0.08f),
                    1.0f to Color.Transparent,
                ),
            )
        }
    }
}

private class AetherStar(
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val pos: Offset,
    val pop: AetherFluidValue = AetherFluidValue(0f, AetherFluidSpring(0.32f, 0.62f), unit = 0.01f),
    val bloom: AetherFluidValue = AetherFluidValue(0f, AetherFluidSpring(0.45f, 0.85f), unit = 0.005f),
    val lineIn: AetherFluidValue = AetherFluidValue(0f, AetherFluidSpring(0.55f, 0.88f), unit = 0.004f),
)

private class AetherFigure(
    val lineIndex: Int,
    val line: YumaLyricsLine,
    val centre: Offset,
    val stars: List<AetherStar>,
)

private data class AetherDust(
    val x: Float,
    val y: Float,
    val radius: Float,
    val baseAlpha: Float,
    val twinkleSpeed: Float,
    val phase: Float,
)

@Composable
private fun rememberLiveAetherPositionMs(positionMsProvider: () -> Long): Long {
    val currentProvider by rememberUpdatedState(positionMsProvider)
    var livePosMs by remember { mutableLongStateOf(positionMsProvider()) }
    LaunchedEffect(Unit) {
        while (isActive) {
            withFrameNanos {
                livePosMs = currentProvider()
            }
        }
    }
    return livePosMs
}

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
    val (storedSubMode, onSubModeChange) = rememberEnumPreference(
        AetherSubModeKey,
        defaultValue = AetherSubMode.CONSTELLATIONS,
    )
    val aetherModes = remember {
        listOf(
            AetherSubMode.CONSTELLATIONS,
            AetherSubMode.VERSE,
            AetherSubMode.CONTINUOUS_LINE,
        )
    }
    val initialPage = aetherModes.indexOf(storedSubMode).coerceAtLeast(0)
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { aetherModes.size },
    )
    val scope = rememberCoroutineScope()
    val playerConnection = moe.rukamori.archivetune.ui.main.LocalPlayerConnection.current
    val isPlaying = playerConnection?.isPlaying?.collectAsState()?.value ?: true

    LaunchedEffect(pagerState.settledPage) {
        val settled = aetherModes.getOrElse(pagerState.settledPage) { AetherSubMode.CONSTELLATIONS }
        if (settled != storedSubMode) {
            onSubModeChange(settled)
        }
    }
    LaunchedEffect(storedSubMode) {
        val targetIdx = aetherModes.indexOf(storedSubMode)
        if (targetIdx >= 0 && targetIdx != pagerState.currentPage && !pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage(targetIdx)
        }
    }

    val activeSubMode = aetherModes.getOrElse(pagerState.currentPage) { AetherSubMode.CONSTELLATIONS }

    Box(modifier = modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize(),
        ) { pageIdx ->
            when (aetherModes[pageIdx]) {
                AetherSubMode.CONSTELLATIONS -> AetherConstellationsStage(
                    document = document,
                    positionMsProvider = positionMsProvider,
                    accentColor = accentColor,
                    textColor = textColor,
                    bottomOverlayPadding = bottomOverlayPadding,
                    onSeek = onSeek,
                    modifier = Modifier.fillMaxSize(),
                )
                AetherSubMode.VERSE -> AetherVersePage(
                    document = document,
                    positionMsProvider = positionMsProvider,
                    listState = listState,
                    autoScrollEnabled = autoScrollEnabled,
                    accentColor = accentColor,
                    textColor = textColor,
                    bottomOverlayPadding = bottomOverlayPadding,
                    onSeek = onSeek,
                    onLineLongPress = onLineLongPress,
                    modifier = Modifier.fillMaxSize(),
                )
                AetherSubMode.CONTINUOUS_LINE,
                AetherSubMode.VINYL -> {
                    val lineScript = remember(document) {
                        moe.rukamori.archivetune.ui.component.lyrics.aetherline.LineScript.fromYuma(document)
                    }
                    val trackKey = remember(document) {
                        val first = document.lines.firstOrNull()?.text.orEmpty()
                        "${document.lines.size}:$first"
                    }
                    moe.rukamori.archivetune.ui.component.lyrics.aetherline.AetherContinuousLine(
                        positionNow = positionMsProvider,
                        script = lineScript,
                        trackKey = trackKey,
                        advancing = isPlaying,
                        description = "Aether Continuous Line Lyrics",
                        onSeek = onSeek,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = bottomOverlayPadding),
                    )
                }
            }
        }

        // Swipeable Aether Sub-Mode Switcher (`✦ Sky` / `¶ Verse` / `✒ Line`) at top-start
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 10.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.46f))
                .border(0.8.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                .padding(horizontal = 4.dp, vertical = 3.dp),
        ) {
            aetherModes.forEachIndexed { idx, entry ->
                val selected = entry == activeSubMode
                val label = when (entry) {
                    AetherSubMode.CONSTELLATIONS -> "✦ Sky"
                    AetherSubMode.VERSE -> "¶ Verse"
                    AetherSubMode.CONTINUOUS_LINE -> "✒ Line"
                    AetherSubMode.VINYL -> "✦ Sky"
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) accentColor.copy(alpha = 0.32f) else Color.Transparent)
                        .clickable {
                            onSubModeChange(entry)
                            scope.launch { pagerState.animateScrollToPage(idx) }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = label,
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Direct port of `GHOSTxASR/AETHER` `Constellations.kt`:
 * Charts each verse as a constellation of word-stars on a drifting night sky,
 * panning a `FluidSpring` camera from star to star as the song is sung.
 */
@Composable
private fun AetherConstellationsStage(
    document: YumaLyricsDocument,
    positionMsProvider: () -> Long,
    accentColor: Color,
    textColor: Color,
    bottomOverlayPadding: Dp,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val textMeasurer = rememberTextMeasurer()
    val lines = document.lines

    val sprites = remember(density, layoutDirection, accentColor) {
        AetherSkySprites(density, layoutDirection, accentColor)
    }

    val dustStars = remember {
        val rng = Random(0xAE74E2)
        List(140) {
            AetherDust(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radius = 0.7f + rng.nextFloat() * 1.5f,
                baseAlpha = 0.14f + rng.nextFloat() * 0.38f,
                twinkleSpeed = 0.8f + rng.nextFloat() * 2.2f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
            )
        }
    }

    // Deterministic sky chart (`Constellations.kt` `chartFigures`)
    val figures = remember(lines, density) {
        val stepPx = with(density) { 290.dp.toPx() }
        val wordStepPx = with(density) { 74.dp.toPx() }
        var figX = 0f
        var figY = 0f
        var heading = -0.35f

        lines.mapIndexed { i, line ->
            val rng = Random(i * 7919 + 17)
            if (i > 0) {
                heading += (rng.nextFloat() - 0.5f) * 1.35f
                heading = heading.coerceIn(-1.25f, 1.25f)
                val dist = stepPx * (0.88f + rng.nextFloat() * 0.36f)
                figX += cos(heading) * dist
                figY += sin(heading) * dist
            }
            val centre = Offset(figX, figY)
            val words = if (line.isInstrumental || line.text.isBlank()) {
                emptyList()
            } else {
                buildEffectiveWords(line)
            }
            var sx = centre.x - (words.size.coerceAtMost(6) * wordStepPx * 0.32f)
            var sy = centre.y
            var starAngle = (rng.nextFloat() - 0.5f) * 0.7f
            val stars = words.mapIndexed { wIdx, w ->
                if (wIdx > 0) {
                    starAngle += (rng.nextFloat() - 0.5f) * 1.15f
                    starAngle = starAngle.coerceIn(-1.1f, 1.1f)
                    val hop = wordStepPx * (0.78f + rng.nextFloat() * 0.48f)
                    sx += cos(starAngle) * hop
                    sy += sin(starAngle) * hop
                }
                AetherStar(
                    text = w.text,
                    startMs = w.startMs,
                    endMs = w.endMs,
                    pos = Offset(sx, sy),
                )
            }
            AetherFigure(
                lineIndex = i,
                line = line,
                centre = if (stars.isEmpty()) centre else Offset(
                    stars.map { it.pos.x }.average().toFloat(),
                    stars.map { it.pos.y }.average().toFloat(),
                ),
                stars = stars,
            )
        }
    }

    val camX = remember(figures) { AetherFluidValue(figures.firstOrNull()?.centre?.x ?: 0f, AetherFluidSpring(1.15f, 0.78f), 1f) }
    val camY = remember(figures) { AetherFluidValue(figures.firstOrNull()?.centre?.y ?: 0f, AetherFluidSpring(1.15f, 0.78f), 1f) }
    val camZoom = remember { AetherFluidValue(1f, AetherFluidSpring(0.70f, 0.82f), 0.002f) }

    var frameTick by remember { mutableLongStateOf(0L) }
    val currentPosProvider by rememberUpdatedState(positionMsProvider)

    val bigWordStyle = remember {
        TextStyle(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 30.sp,
            letterSpacing = (-0.4).sp,
        )
    }
    val starLabelStyle = remember {
        TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 0.2.sp,
        )
    }

    LaunchedEffect(figures) {
        if (figures.isEmpty()) return@LaunchedEffect
        var lastNanos = -1L
        while (isActive) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos < 0L) 0.016f else ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.04f)
                lastNanos = nanos
                val posMs = currentPosProvider()

                var activeFigIdx = 0
                for (i in figures.indices) {
                    if (posMs >= figures[i].line.timeMs) activeFigIdx = i else break
                }
                val activeFig = figures[activeFigIdx]

                // Camera tracks active word star, or figure centre during gap
                val activeStar = activeFig.stars.lastOrNull { posMs >= it.startMs } ?: activeFig.stars.firstOrNull()
                val targetFocus = if (activeStar != null) {
                    Offset(
                        activeStar.pos.x * 0.68f + activeFig.centre.x * 0.32f,
                        activeStar.pos.y * 0.68f + activeFig.centre.y * 0.32f,
                    )
                } else {
                    activeFig.centre
                }
                camX.retarget(targetFocus.x)
                camY.retarget(targetFocus.y)
                camX.step(dt)
                camY.step(dt)

                // Pull zoom back gently during fast camera sweeps across the sky
                val speed = hypot(camX.velocity, camY.velocity)
                val targetZoom = (1.04f - (speed / 2400f).coerceIn(0f, 0.24f)).coerceIn(0.78f, 1.04f)
                camZoom.retarget(targetZoom)
                camZoom.step(dt)

                // Step star springs within nearby figures
                val minFig = (activeFigIdx - 3).coerceAtLeast(0)
                val maxFig = (activeFigIdx + 3).coerceAtMost(figures.lastIndex)
                for (fIdx in minFig..maxFig) {
                    val fig = figures[fIdx]
                    val isCurrentFig = fIdx == activeFigIdx
                    val isPastFig = fIdx < activeFigIdx
                    for (sIdx in fig.stars.indices) {
                        val s = fig.stars[sIdx]
                        val isSung = isPastFig || (isCurrentFig && posMs >= s.startMs)
                        val isNow = isCurrentFig && posMs >= s.startMs && posMs <= (s.endMs + 180L)
                        s.pop.retarget(if (isSung) 1f else 0.32f)
                        s.bloom.retarget(if (isNow) 1f else 0f)
                        s.lineIn.retarget(if (isSung) 1f else 0f)
                        s.pop.step(dt)
                        s.bloom.step(dt)
                        s.lineIn.step(dt)
                    }
                }

                frameTick = nanos
            }
        }
    }

    val posNow = rememberLiveAetherPositionMs(positionMsProvider)
    val activeFigure by remember(figures, posNow) {
        derivedStateOf {
            if (figures.isEmpty()) null
            else {
                var idx = 0
                for (i in figures.indices) {
                    if (posNow >= figures[i].line.timeMs) idx = i else break
                }
                figures[idx]
            }
        }
    }

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(figures) {
                    detectTapGestures { tapOffset ->
                        if (figures.isEmpty()) return@detectTapGestures
                        val z = camZoom.value.coerceAtLeast(0.5f)
                        val worldX = camX.value + (tapOffset.x - size.width * 0.5f) / z
                        val worldY = camY.value + (tapOffset.y - size.height * 0.44f) / z
                        val nearest = figures.minByOrNull { fig ->
                            hypot(fig.centre.x - worldX, fig.centre.y - worldY)
                        }
                        if (nearest != null) {
                            onSeek(nearest.line.timeMs)
                        }
                    }
                },
        ) {
            @Suppress("UNUSED_VARIABLE")
            val tick = frameTick
            val tSec = (tick / 1_000_000_000.0).toFloat()
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // Deep sanctuary night sky wash
            drawRect(
                brush = Brush.radialGradient(
                    0.0f to lerp(Color(0xFF0A0D1C), accentColor, 0.12f).copy(alpha = 0.72f),
                    0.75f to Color(0xFF04060E).copy(alpha = 0.86f),
                    1.0f to Color(0xFF020308).copy(alpha = 0.92f),
                    center = Offset(w * 0.5f, h * 0.42f),
                    radius = maxOf(w, h) * 0.75f,
                ),
            )

            // 140 twinkling parallax dust stars
            val parallaxX = -camX.value * 0.08f
            val parallaxY = -camY.value * 0.08f
            for (d in dustStars) {
                val sx = ((d.x * w + parallaxX) % w + w) % w
                val sy = ((d.y * h + parallaxY) % h + h) % h
                val tw = 0.55f + 0.45f * sin(tSec * d.twinkleSpeed + d.phase)
                drawCircle(
                    color = Color.White.copy(alpha = (d.baseAlpha * tw).coerceIn(0.03f, 0.55f)),
                    radius = d.radius.dp.toPx() * 0.55f,
                    center = Offset(sx, sy),
                )
            }

            if (figures.isEmpty()) return@Canvas
            val curIdx = activeFigure?.lineIndex ?: 0
            val zoom = camZoom.value
            val cx = w * 0.5f
            val cy = h * 0.44f

            withTransform({
                translate(left = cx, top = cy)
                scale(scaleX = zoom, scaleY = zoom, pivot = Offset.Zero)
                translate(left = -camX.value, top = -camY.value)
            }) {
                val firstVis = (curIdx - 3).coerceAtLeast(0)
                val lastVis = (curIdx + 3).coerceAtMost(figures.lastIndex)

                // Faint dashed guide thread between consecutive constellations
                for (fIdx in firstVis until lastVis) {
                    val a = figures[fIdx].stars.lastOrNull()?.pos ?: figures[fIdx].centre
                    val b = figures[fIdx + 1].stars.firstOrNull()?.pos ?: figures[fIdx + 1].centre
                    val distFade = (1f - abs(fIdx - curIdx) * 0.30f).coerceIn(0.06f, 0.25f)
                    drawLine(
                        color = Color.White.copy(alpha = distFade * 0.14f),
                        start = a,
                        end = b,
                        strokeWidth = 1.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }

                for (fIdx in firstVis..lastVis) {
                    val fig = figures[fIdx]
                    val dist = abs(fIdx - curIdx)
                    val figFade = when (dist) {
                        0 -> 1f
                        1 -> 0.52f
                        2 -> 0.26f
                        else -> 0.12f
                    }

                    // Constellation hairlines joining stars in order
                    for (sIdx in 1 until fig.stars.size) {
                        val prev = fig.stars[sIdx - 1]
                        val curr = fig.stars[sIdx]
                        // Faint uncharted hairline
                        drawLine(
                            color = Color.White.copy(alpha = 0.09f * figFade),
                            start = prev.pos,
                            end = curr.pos,
                            strokeWidth = 1.dp.toPx(),
                        )
                        // Lit hairline growing as word is sung
                        val reach = curr.lineIn.value.coerceIn(0f, 1f)
                        if (reach > 0.01f) {
                            val endPt = Offset(
                                prev.pos.x + (curr.pos.x - prev.pos.x) * reach,
                                prev.pos.y + (curr.pos.y - prev.pos.y) * reach,
                            )
                            drawLine(
                                color = lerp(Color.White, accentColor, 0.35f).copy(alpha = (0.52f * figFade).coerceIn(0f, 0.85f)),
                                start = prev.pos,
                                end = endPt,
                                strokeWidth = 1.4.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                    }

                    // Stars, LightCrosses, settled star labels, & blooming active word
                    for (s in fig.stars) {
                        val pop = s.pop.value.coerceIn(0.15f, 1.35f)
                        val bloom = s.bloom.value.coerceIn(0f, 1.25f)

                        // Soft radial star glow sprite
                        val glowPx = (24.dp.toPx() * (0.6f + pop * 0.6f + bloom * 1.1f)).roundToInt().coerceAtLeast(8)
                        drawImage(
                            image = sprites.glow,
                            dstOffset = IntOffset(
                                (s.pos.x - glowPx * 0.5f).roundToInt(),
                                (s.pos.y - glowPx * 0.5f).roundToInt(),
                            ),
                            dstSize = IntSize(glowPx, glowPx),
                            alpha = ((0.28f + bloom * 0.65f) * figFade).coerceIn(0f, 1f),
                            blendMode = BlendMode.Plus,
                        )

                        // Canticum 4-point Cross of Light on sung / blooming stars
                        if (pop > 0.45f || bloom > 0.04f) {
                            val crossPx = (44.dp.toPx() * (0.48f + bloom * 0.92f)).roundToInt().coerceAtLeast(14)
                            drawImage(
                                image = sprites.cross,
                                dstOffset = IntOffset(
                                    (s.pos.x - crossPx * 0.5f).roundToInt(),
                                    (s.pos.y - crossPx * 0.5f).roundToInt(),
                                ),
                                dstSize = IntSize(crossPx, crossPx),
                                alpha = ((0.38f + bloom * 0.62f) * figFade).coerceIn(0f, 1f),
                                blendMode = BlendMode.Plus,
                            )
                        } else {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.28f * figFade),
                                radius = 2.4.dp.toPx(),
                                center = s.pos,
                            )
                        }

                        // Settled 11sp label beside star once sung (fades down when BigWord blooms)
                        val labelAlpha = ((pop - 0.35f) * 1.4f * (1f - bloom * 0.85f) * figFade).coerceIn(0f, 0.82f)
                        if (labelAlpha > 0.03f && dist <= 1) {
                            val layout = runCatching {
                                textMeasurer.measure(
                                    text = s.text,
                                    style = starLabelStyle.copy(color = textColor.copy(alpha = labelAlpha)),
                                    maxLines = 1,
                                )
                            }.getOrNull()
                            if (layout != null) {
                                drawText(
                                    textLayoutResult = layout,
                                    topLeft = Offset(s.pos.x + 8.dp.toPx(), s.pos.y - layout.size.height * 0.5f),
                                )
                            }
                        }

                        // Blooming 30sp ExtraBold Serif word hovering above its star as it is sung!
                        if (bloom > 0.04f && dist == 0) {
                            val wordAlpha = bloom.coerceIn(0f, 1f)
                            val liftPx = (14.dp.toPx() + 10.dp.toPx() * wordAlpha)
                            val bigLayout = runCatching {
                                textMeasurer.measure(
                                    text = s.text,
                                    style = bigWordStyle.copy(color = Color.White.copy(alpha = wordAlpha)),
                                    maxLines = 1,
                                )
                            }.getOrNull()
                            if (bigLayout != null) {
                                drawText(
                                    textLayoutResult = bigLayout,
                                    topLeft = Offset(
                                        s.pos.x - bigLayout.size.width * 0.5f,
                                        s.pos.y - liftPx - bigLayout.size.height,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom active verse inscription & translation caption so full lyric context is crystal clear
        val fig = activeFigure
        if (fig != null && !fig.line.isInstrumental && fig.line.text.isNotBlank()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(
                        start = 24.dp,
                        end = 24.dp,
                        bottom = bottomOverlayPadding + 22.dp,
                    ),
            ) {
                Text(
                    text = fig.line.text,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = Color.White.copy(alpha = 0.86f),
                    ),
                )
                fig.line.translationText?.takeIf { it.isNotBlank() }?.let { tr ->
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = tr,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.56f),
                        ),
                    )
                }
            }
        }
    }
}

// Aether Verse.kt exact distance falloff & blur constants
private val AetherFalloff = floatArrayOf(1.00f, 0.74f, 0.60f, 0.48f, 0.40f, 0.34f)
private val AetherFalloffBlur = floatArrayOf(0.0f, 1.0f, 1.0f, 1.7f, 2.4f)

/**
 * Direct port of `GHOSTxASR/AETHER` `Verse.kt`:
 * 34sp ExtraBold Serif page, 30dp wipe feather, 2dp word rise, held-vowel bloom, shallow distance blur.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun AetherVersePage(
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
    val posMs = rememberLiveAetherPositionMs(positionMsProvider)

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
                    scrollOffset = -170,
                )
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "aether_verse_breath")
    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "breath",
    )

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            top = 72.dp,
            bottom = bottomOverlayPadding + 140.dp,
            start = 22.dp,
            end = 22.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = modifier,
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
                targetValue = if (isActive) 1.0f else 0.96f,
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
                        transformOrigin = TransformOrigin(0f, 0.5f)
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
                    AetherVerseGapDots(isActive = isActive, phase = breath, color = textColor)
                } else if (isActive) {
                    val words = remember(line) { buildEffectiveWords(line) }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        words.forEach { word ->
                            AetherVerseWipeWord(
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
                            fontSize = 32.sp,
                            lineHeight = 40.sp,
                            letterSpacing = (-0.5).sp,
                            color = textColor,
                        ),
                    )
                }

                line.romanizedText?.takeIf { it.isNotBlank() }?.let { rom ->
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = rom,
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontSize = 15.sp,
                            color = textColor.copy(alpha = 0.60f),
                        ),
                    )
                }

                line.translationText?.takeIf { it.isNotBlank() }?.let { tr ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tr,
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontSize = 16.sp,
                            color = textColor.copy(alpha = 0.72f),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun AetherVerseWipeWord(
    word: YumaLyricsWord,
    posMs: Long,
    textColor: Color,
    accentColor: Color,
) {
    val dur = (word.endMs - word.startMs).coerceAtLeast(80L)
    val raw = ((posMs - word.startMs).toFloat() / dur.toFloat()).coerceIn(0f, 1f)
    val isHeld = dur >= 650L && raw in 0.05f..0.95f
    val riseProgress by animateFloatAsState(
        targetValue = if (raw > 0.01f) 1f else 0f,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "WordRise",
    )

    Text(
        text = word.text,
        style = TextStyle(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 33.sp,
            lineHeight = 40.sp,
            letterSpacing = (-0.5).sp,
            color = Color.White,
        ),
        modifier = Modifier
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
                translationY = -2.dp.toPx() * riseProgress
                val scaleBoost = if (isHeld) 1.03f else 1f
                scaleX = scaleBoost
                scaleY = scaleBoost
            }
            .drawWithContent {
                drawContent()
                val lit = if (isHeld) lerp(textColor, accentColor, 0.25f) else textColor
                val unlit = textColor.copy(alpha = 0.45f)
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
private fun AetherVerseGapDots(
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

/**
 * Aether `◎ Vinyl` Turntable Lyrics Stage:
 * Interactive grooved 33⅓ RPM vinyl LP disc with realistic platter inertia, touch-scratch rotation
 * to scrub/seek across verses, pivoting S-curve chrome tonearm, and live word-by-word serif lyrics.
 */
@Composable
private fun AetherVinylTurntableStage(
    document: YumaLyricsDocument,
    positionMsProvider: () -> Long,
    isPlaying: Boolean,
    accentColor: Color,
    textColor: Color,
    bottomOverlayPadding: Dp,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lines = document.lines
    val posMs = rememberLiveAetherPositionMs(positionMsProvider)
    val isPlayingNow by rememberUpdatedState(isPlaying)
    var spinDeg by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var angularSpeed by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var isScratching by remember { androidx.compose.runtime.mutableStateOf(false) }

    // 33 1/3 RPM = 200 degrees per second, with smooth motor spin-up & platter brake inertia
    LaunchedEffect(Unit) {
        var lastNs = -1L
        while (isActive) {
            withFrameNanos { ns ->
                val dt = if (lastNs < 0L) 0.016f else ((ns - lastNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNs = ns
                if (!isScratching) {
                    val targetSpeed = if (isPlayingNow) 120f else 0f
                    angularSpeed += (targetSpeed - angularSpeed) * (dt * 4.5f).coerceIn(0f, 1f)
                    spinDeg = (spinDeg + angularSpeed * dt) % 360f
                }
            }
        }
    }

    val activeIdx = remember(lines, posMs) {
        if (lines.isEmpty()) 0
        else {
            var idx = 0
            for (i in lines.indices) {
                if (posMs >= lines[i].timeMs) idx = i else break
            }
            idx
        }
    }

    val prevLine = lines.getOrNull(activeIdx - 1)
    val currentLine = lines.getOrNull(activeIdx)
    val nextLine = lines.getOrNull(activeIdx + 1)

    val totalSpanMs = remember(lines) {
        (lines.lastOrNull()?.endTimeMs ?: lines.lastOrNull()?.timeMs?.plus(4_000L) ?: 180_000L).coerceAtLeast(1_000L)
    }
    val songFraction = (posMs.toFloat() / totalSpanMs.toFloat()).coerceIn(0f, 1f)
    val armAngle by animateFloatAsState(
        targetValue = if (isPlaying || posMs > 0L) (16f + songFraction * 18f) else 4f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "AetherTonearmAngle",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxSize()
            .padding(
                top = 52.dp,
                bottom = bottomOverlayPadding + 18.dp,
                start = 20.dp,
                end = 20.dp,
            ),
    ) {
        // Spinning Vinyl Platter + Tonearm
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.54f),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize(0.86f)
                    .pointerInput(lines) {
                        awaitPointerEventScope {
                            while (true) {
                                val down = awaitPointerEvent().changes.firstOrNull { it.pressed } ?: continue
                                isScratching = true
                                val cx = size.width * 0.5f
                                val cy = size.height * 0.5f
                                var prevAngle = kotlin.math.atan2(down.position.y - cy, down.position.x - cx)
                                var accumRad = 0f
                                do {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull() ?: break
                                    if (!ch.pressed) break
                                    val curAngle = kotlin.math.atan2(ch.position.y - cy, ch.position.x - cx)
                                    var delta = curAngle - prevAngle
                                    if (delta > PI.toFloat()) delta -= 2f * PI.toFloat()
                                    if (delta < -PI.toFloat()) delta += 2f * PI.toFloat()
                                    prevAngle = curAngle
                                    ch.consume()
                                    spinDeg = (spinDeg + Math.toDegrees(delta.toDouble()).toFloat() + 360f) % 360f
                                    accumRad += delta
                                    if (abs(accumRad) >= 0.42f && lines.isNotEmpty()) {
                                        val step = if (accumRad > 0f) 1 else -1
                                        accumRad = 0f
                                        val cur = lines.indexOfLast { positionMsProvider() >= it.timeMs }.coerceAtLeast(0)
                                        val targetIdx = (cur + step).coerceIn(0, lines.lastIndex)
                                        onSeek(lines[targetIdx].timeMs.coerceAtLeast(0L))
                                    }
                                } while (true)
                                isScratching = false
                            }
                        }
                    },
            ) {
                val r = size.minDimension * 0.44f
                val c = Offset(size.width * 0.5f, size.height * 0.5f)

                // Ambient halo beneath record
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(accentColor.copy(alpha = 0.30f), Color.Transparent),
                        center = c,
                        radius = r * 1.24f,
                    ),
                    radius = r * 1.24f,
                    center = c,
                )

                // Outer anodized platter ring
                drawCircle(
                    color = Color(0xFF1F2026),
                    radius = r * 1.04f,
                    center = c,
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = r * 1.04f,
                    center = c,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4.dp.toPx()),
                )

                // Vinyl disc body
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFF19191E),
                        0.72f to Color(0xFF0B0B0E),
                        1.0f to Color(0xFF17171C),
                        center = c,
                        radius = r,
                    ),
                    radius = r,
                    center = c,
                )

                // Rotating grooves + anisotropic sheen + center label
                rotate(spinDeg, pivot = c) {
                    // Anisotropic vinyl specular reflection cones
                    drawCircle(
                        brush = Brush.sweepGradient(
                            0.00f to Color.Transparent,
                            0.10f to Color.White.copy(alpha = 0.12f),
                            0.16f to accentColor.copy(alpha = 0.16f),
                            0.24f to Color.Transparent,
                            0.50f to Color.Transparent,
                            0.60f to Color.White.copy(alpha = 0.12f),
                            0.66f to accentColor.copy(alpha = 0.16f),
                            0.74f to Color.Transparent,
                            1.00f to Color.Transparent,
                            center = c,
                        ),
                        radius = r * 0.98f,
                        center = c,
                    )

                    // Concentric micro-grooves
                    for (g in 1..14) {
                        val gr = r * (0.38f + g * 0.041f)
                        val isActiveBand = abs((1f - songFraction) - ((g - 1) / 13f)) < 0.09f
                        drawCircle(
                            color = if (isActiveBand) {
                                lerp(Color.White, accentColor, 0.5f).copy(alpha = 0.28f)
                            } else {
                                Color.White.copy(alpha = if (g % 3 == 0) 0.09f else 0.045f)
                            },
                            radius = gr,
                            center = c,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = if (isActiveBand) 1.6.dp.toPx() else 0.8.dp.toPx(),
                            ),
                        )
                    }

                    // Center pressed paper label
                    val labelR = r * 0.33f
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                lerp(accentColor, Color.White, 0.22f),
                                lerp(accentColor, Color(0xFF12101A), 0.55f),
                            ),
                            start = Offset(c.x - labelR, c.y - labelR),
                            end = Offset(c.x + labelR, c.y + labelR),
                        ),
                        radius = labelR,
                        center = c,
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.32f),
                        radius = labelR * 0.82f,
                        center = c,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                    )
                    // 4-point Aether LightCross mark on the record label so rotation is unmistakably visible!
                    drawAetherLightCross(
                        intensity = 0.85f,
                        centre = Offset(c.x, c.y - labelR * 0.46f),
                        extent = labelR * 0.72f,
                        tint = Color.White,
                    )
                    // Spindle hole
                    drawCircle(color = Color(0xFF09090B), radius = r * 0.048f, center = c)
                    drawCircle(
                        color = Color.White.copy(alpha = 0.45f),
                        radius = r * 0.048f,
                        center = c,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                    )
                }

                // Pivoting Chrome Tonearm at top-right
                val pivot = Offset(c.x + r * 0.92f, c.y - r * 0.78f)
                drawCircle(color = Color(0xFF2B2C34), radius = 12.dp.toPx(), center = pivot)
                drawCircle(color = Color(0xFFD8DADF), radius = 6.dp.toPx(), center = pivot)
                rotate(armAngle, pivot = pivot) {
                    val stylus = Offset(pivot.x - r * 0.56f, pivot.y + r * 1.05f)
                    drawLine(
                        color = Color(0xFFDCE0E8),
                        start = pivot,
                        end = stylus,
                        strokeWidth = 3.2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = lerp(Color.White, accentColor, 0.55f),
                        radius = 4.5.dp.toPx(),
                        center = stylus,
                    )
                }
            }
        }

        // Live Word-by-Word Illuminated Lyrics Stage beneath the Vinyl
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.46f),
        ) {
            Text(
                text = prevLine?.text?.takeIf { it.isNotBlank() } ?: " ",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontSize = 15.sp,
                    color = textColor.copy(alpha = 0.34f),
                ),
                modifier = Modifier.clickable(enabled = prevLine != null) {
                    prevLine?.let { onSeek(it.timeMs.coerceAtLeast(0L)) }
                },
            )

            if (currentLine != null && !currentLine.isInstrumental && currentLine.text.isNotBlank()) {
                val words = remember(currentLine) { buildEffectiveWords(currentLine) }
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    words.forEach { w ->
                        AetherVerseWipeWord(
                            word = w,
                            posMs = posMs,
                            textColor = textColor,
                            accentColor = accentColor,
                        )
                    }
                }
                currentLine.translationText?.takeIf { it.isNotBlank() }?.let { tr ->
                    Text(
                        text = tr,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontSize = 14.sp,
                            color = lerp(Color.White, accentColor, 0.25f).copy(alpha = 0.72f),
                        ),
                    )
                }
            } else {
                Text(
                    text = "♪  33⅓ RPM  ·  Putar piringan untuk geser lirik  ♪",
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontSize = 15.sp,
                        color = textColor.copy(alpha = 0.58f),
                    ),
                )
            }

            Text(
                text = nextLine?.text?.takeIf { it.isNotBlank() } ?: " ",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontSize = 15.5.sp,
                    color = textColor.copy(alpha = 0.46f),
                ),
                modifier = Modifier.clickable(enabled = nextLine != null) {
                    nextLine?.let { onSeek(it.timeMs.coerceAtLeast(0L)) }
                },
            )
        }
    }
}
