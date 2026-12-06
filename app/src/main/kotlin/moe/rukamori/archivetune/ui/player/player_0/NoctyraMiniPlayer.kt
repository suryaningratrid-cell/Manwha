/*
 * Noctyra Music — Mochy Mini Player & MiniLyricsTicker
 * Faithfully ported from realidkroo/Mochy-Music:
 *   - `MorphingCover.kt` (Frosted pill chrome, RoundedHighlight, pressBounce, MiniIconSwap)
 *   - `MiniLyricsTicker.kt` (LineChangeSpring, LeavingScale, SweepKeepFraction 0.62f, 18dp edge fade)
 *   - `FrostedGlass.kt` & `CoverThemeColor.kt` & `LookTheme.kt` (Cover wash + 2px hairline + Pure Outline)
 * Licensed under GPL-3.0
 */

package moe.rukamori.archivetune.ui.player.player_0

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyle
import moe.rukamori.archivetune.constants.MiniPlayerHeight
import moe.rukamori.archivetune.lyrics.model.LyricsEntry
import moe.rukamori.archivetune.ui.component.MarqueeText
import moe.rukamori.archivetune.ui.haptics.rememberYumaHaptics
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.SoftTextShadow

// Mochy FrostedGlass 64x64 anti-banding grain brush (`FrostGrainAlpha = 0.035f`)
private const val MochyFrostGrainAlpha = 0.035f
private val MochyFrostGrainBrush: ShaderBrush by lazy {
    val random = java.util.Random(0x6A55)
    val tileSize = 64
    val pixels = IntArray(tileSize * tileSize) {
        val alpha = random.nextInt(256) shl 24
        if (random.nextBoolean()) alpha or 0xFFFFFF else alpha
    }
    val tile = Bitmap.createBitmap(pixels, tileSize, tileSize, Bitmap.Config.ARGB_8888)
    ShaderBrush(ImageShader(tile.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
}

// Mochy CoverThemeColor.darken: keeps cover hue while capping lightness (`0.09f..0.28f`) so white ink always pops
private fun darkenMochyCoverColor(argb: Int): Color {
    if (argb == 0) return Color(0xFF1A1A1E)
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(argb, hsl)
    hsl[1] = (hsl[1] * 0.90f).coerceAtMost(0.62f)
    hsl[2] = (hsl[2] * 0.50f).coerceIn(0.09f, 0.28f)
    return Color(ColorUtils.HSLToColor(hsl))
}

@Composable
internal fun NoctyraMiniPlayer(
    state: PlayerUiState,
    designStyle: MiniPlayerDesignStyle,
    syncedLyricsEnabled: Boolean,
    expansionFractionProvider: () -> Float,
    playbackProgress: StateFlow<Long>,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    isVisible: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = rememberYumaHaptics()
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    var progressMs by remember { mutableLongStateOf(playbackProgress.value) }

    LaunchedEffect(isVisible, playbackProgress) {
        if (!isVisible) return@LaunchedEffect
        playbackProgress.collect { progressMs = it }
    }

    val coverMorphState = LocalCoverMorphState.current
    val isAudible = state.isPlaying && state.isReady
    val vibrantAccent = remember(state.vibrantColor) { Color(state.vibrantColor) }
    val darkenedCoverWash = remember(state.gradientColor, state.vibrantColor) {
        darkenMochyCoverColor(if (state.gradientColor != 0) state.gradientColor else state.vibrantColor)
    }

    // Mochy horizontal swipe-to-skip track physics
    val dragOffsetX = remember { Animatable(0f) }
    var rawAccumulatedDrag by remember { mutableFloatStateOf(0f) }
    val swipeThresholdPx = with(density) { 68.dp.toPx() }
    val maxVisualDragPx = with(density) { 46.dp.toPx() }

    val cornerRadiusDp = when (designStyle) {
        MiniPlayerDesignStyle.NOCTYRA_CAPSULE,
        MiniPlayerDesignStyle.MOCHY_OUTLINE -> 28.dp
        MiniPlayerDesignStyle.COMPACT_GLASS -> 22.dp
        MiniPlayerDesignStyle.CLASSIC -> 18.dp
    }
    val capsuleShape = remember(cornerRadiusDp) { RoundedCornerShape(cornerRadiusDp) }
    val isPureOutline = designStyle == MiniPlayerDesignStyle.MOCHY_OUTLINE

    val progressFraction by remember(state.durationMs) {
        derivedStateOf {
            if (state.durationMs <= 0L) 0f
            else (progressMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
        }
    }

    val activeLyricState by remember(state.lyrics, syncedLyricsEnabled) {
        derivedStateOf {
            if (!syncedLyricsEnabled || state.lyrics.isEmpty()) null
            else resolveMochyMiniLyricState(state.lyrics, progressMs)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(capsuleShape)
            .drawBehind {
                val radiusPx = cornerRadiusDp.toPx()
                if (isPureOutline) {
                    // Mochy LookTheme.pureOutline: pure obsidian fill + crisp 1dp white hairline
                    drawRoundRect(
                        color = Color(0xFF060608),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.24f),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        style = Stroke(width = 1.1.dp.toPx()),
                    )
                } else {
                    // Mochy FrostedChromeGlass:cover-derived radial left wash + 64x64 anti-banding grain + 2px hairline
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            0.0f to darkenedCoverWash.copy(alpha = 0.56f),
                            0.55f to Color(0xFF131313).copy(alpha = 0.28f),
                            1.0f to vibrantAccent.copy(alpha = 0.14f),
                        ),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                    )
                    drawRoundRect(
                        brush = MochyFrostGrainBrush,
                        alpha = MochyFrostGrainAlpha,
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                    )
                    // Mochy 2px inner hairline (`ChromeOutlineWidthPx = 2f`, top specular gleam)
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = 0.14f),
                            0.5f to Color.White.copy(alpha = 0.05f),
                            1.0f to Color.White.copy(alpha = 0.03f),
                        ),
                        topLeft = Offset(1f, 1f),
                        size = Size((size.width - 2f).coerceAtLeast(0f), (size.height - 2f).coerceAtLeast(0f)),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        style = Stroke(width = 2f),
                    )
                }
            }
            .pointerInput(state.trackUrl) {
                detectHorizontalDragGestures(
                    onDragStart = { rawAccumulatedDrag = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        rawAccumulatedDrag += dragAmount
                        val damped = (rawAccumulatedDrag * 0.52f).coerceIn(-maxVisualDragPx, maxVisualDragPx)
                        coroutineScope.launch { dragOffsetX.snapTo(damped) }
                    },
                    onDragEnd = {
                        when {
                            rawAccumulatedDrag <= -swipeThresholdPx -> {
                                haptics.tick()
                                onAction(PlayerAction.Next)
                            }
                            rawAccumulatedDrag >= swipeThresholdPx -> {
                                haptics.tick()
                                onAction(PlayerAction.SkipPrevious)
                            }
                        }
                        rawAccumulatedDrag = 0f
                        coroutineScope.launch {
                            dragOffsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            )
                        }
                    },
                    onDragCancel = {
                        rawAccumulatedDrag = 0f
                        coroutineScope.launch { dragOffsetX.animateTo(0f) }
                    },
                )
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 8.dp),
        ) {
            // Media area (Cover + Title / Mochy MiniLyricsTicker)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .offset { IntOffset(dragOffsetX.value.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                val thumbCorner = if (designStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE) 14.dp else 12.dp
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            val hideForMorph = !state.isImmersiveEnabled && (coverMorphState?.isMorphActive() == true)
                            alpha = if (hideForMorph) 0f else 1f
                        }
                        .clip(RoundedCornerShape(thumbCorner))
                        .background(Color.White.copy(alpha = 0.06f)),
                ) {
                    val coverImageRequest = remember(context, state.coverUrl, state.placeholderResId) {
                        state.coverUrl?.takeIf { it.isNotEmpty() }?.let { url ->
                            ImageRequest.Builder(context)
                                .data(url)
                                .allowHardware(false)
                                .apply {
                                    if (state.placeholderResId != 0) {
                                        placeholder(state.placeholderResId)
                                        error(state.placeholderResId)
                                    }
                                }
                                .build()
                        }
                    }

                    if (coverImageRequest != null) {
                        AsyncImage(
                            model = coverImageRequest,
                            contentDescription = stringResource(R.string.cd_album_cover),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else if (state.placeholderResId != 0) {
                        Image(
                            painter = painterResource(id = state.placeholderResId),
                            contentDescription = stringResource(R.string.cd_album_cover),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    // Subtle Mochy 1px inner cover rim
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.10f),
                                    cornerRadius = CornerRadius(thumbCorner.toPx(), thumbCorner.toPx()),
                                    style = Stroke(width = 1.dp.toPx()),
                                )
                            },
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.weight(1f),
                ) {
                    MarqueeText(
                        text = state.title.ifEmpty { stringResource(R.string.app_name) },
                        color = Color(0xFFF5F5F7),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.2).sp,
                            shadow = SoftTextShadow,
                        ),
                    )

                    Spacer(modifier = Modifier.height(1.dp))

                    val lyricSnapshot = activeLyricState
                    if (lyricSnapshot != null) {
                        MochyMiniLyricsTicker(
                            lyricState = lyricSnapshot,
                            accentColor = vibrantAccent,
                            fallbackArtist = state.artist,
                        )
                    } else {
                        Text(
                            text = state.artist,
                            color = Color.White.copy(alpha = 0.60f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                shadow = SoftTextShadow,
                            ),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Mochy Flagship Mini Controls (`RoundedHighlight` + `pressBounce` + `MiniIconSwap`)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                // Like toggle button (compact Mochy style)
                MochyMiniBounceButton(
                    onClick = {
                        haptics.tick()
                        onAction(PlayerAction.Like)
                    },
                    pureOutline = isPureOutline,
                    size = 38.dp,
                ) {
                    Icon(
                        painter = painterResource(
                            if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border,
                        ),
                        contentDescription = null,
                        tint = if (state.isLiked) lerp(vibrantAccent, Color(0xFFFF6B8B), 0.45f) else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(19.dp),
                    )
                }

                // Play / Pause with Mochy `MiniIconSwap` scale+fade morph
                MochyMiniBounceButton(
                    onClick = {
                        haptics.tick()
                        onAction(PlayerAction.PlayPause)
                    },
                    pureOutline = isPureOutline,
                    filledPill = !isPureOutline,
                    accentColor = vibrantAccent,
                    size = 42.dp,
                ) {
                    AnimatedContent(
                        targetState = isAudible,
                        transitionSpec = {
                            (scaleIn(
                                initialScale = 0.58f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                            ) + fadeIn(tween(140))) togetherWith
                                (scaleOut(targetScale = 0.58f, animationSpec = tween(110)) + fadeOut(tween(100)))
                        },
                        label = "MochyMiniIconSwap",
                    ) { playing ->
                        Icon(
                            painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                            contentDescription = stringResource(if (playing) R.string.cd_pause else R.string.cd_play),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                // Skip Next button with Mochy tap nudge
                MochyMiniBounceButton(
                    onClick = {
                        haptics.tick()
                        onAction(PlayerAction.Next)
                    },
                    pureOutline = isPureOutline,
                    size = 38.dp,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.skip_next),
                        contentDescription = stringResource(R.string.next),
                        tint = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }

        // Mochy hairline progress bar hugging bottom edge of capsule
        if (state.durationMs > 0L) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .height(2.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    vibrantAccent.copy(alpha = 0.55f),
                                    lerp(vibrantAccent, Color.White, 0.35f),
                                ),
                            ),
                        ),
                )
            }
        }
    }
}

/**
 * Mochy `pressBounce` + `RoundedHighlight` (`cornerRadius = 22.dp`) mini control button.
 */
@Composable
private fun MochyMiniBounceButton(
    onClick: () -> Unit,
    pureOutline: Boolean,
    size: androidx.compose.ui.unit.Dp,
    filledPill: Boolean = false,
    accentColor: Color = Color.White,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.84f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "MochyPressBounce",
    )
    val haloAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.18f else if (filledPill) 0.12f else 0f,
        animationSpec = tween(durationMillis = 140),
        label = "MochyRoundedHighlight",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                if (haloAlpha > 0.005f && !pureOutline) {
                    drawRoundRect(
                        color = lerp(Color.White, accentColor, if (filledPill) 0.35f else 0f)
                            .copy(alpha = haloAlpha),
                        cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                    )
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        content()
    }
}

private data class MochyMiniLyricSnapshot(
    val lineIndex: Int,
    val lineText: String,
    val sungCharCount: Int,
    val sweepFraction: Float,
    val isInterlude: Boolean,
)

private fun resolveMochyMiniLyricState(
    entries: List<LyricsEntry>,
    positionMs: Long,
): MochyMiniLyricSnapshot? {
    val valid = entries.filter { it.time >= 0L }
    if (valid.isEmpty()) return null
    if (positionMs < valid.first().time) {
        return if (valid.first().time - positionMs in 1L..6_000L) {
            MochyMiniLyricSnapshot(-1, "", 0, 0f, isInterlude = true)
        } else {
            null
        }
    }

    var idx = valid.indexOfLast { it.time <= positionMs }
    if (idx < 0) return null
    val entry = valid[idx]
    val nextTime = valid.getOrNull(idx + 1)?.time ?: (entry.time + 5_000L)
    val text = entry.text.trim()

    if (text.isEmpty()) {
        return MochyMiniLyricSnapshot(idx, "", 0, 0f, isInterlude = true)
    }

    val spanMs = (nextTime - entry.time).coerceAtLeast(400L)
    val lineFrac = ((positionMs - entry.time).toFloat() / spanMs.toFloat()).coerceIn(0f, 1f)

    // Word-level timing if available, otherwise smooth proportional character sweep
    val words = entry.words
    val sungChars = if (!words.isNullOrEmpty()) {
        val posSec = positionMs / 1000.0
        var chars = 0
        for (w in words) {
            when {
                posSec >= w.endTime -> chars += w.text.length + 1
                posSec > w.startTime -> {
                    val wf = ((posSec - w.startTime) / (w.endTime - w.startTime).coerceAtLeast(0.05)).toFloat().coerceIn(0f, 1f)
                    chars += (w.text.length * wf).roundToInt()
                    break
                }
                else -> break
            }
        }
        chars.coerceIn(0, text.length)
    } else {
        (text.length * lineFrac).roundToInt().coerceIn(0, text.length)
    }

    return MochyMiniLyricSnapshot(
        lineIndex = idx,
        lineText = text,
        sungCharCount = sungChars,
        sweepFraction = lineFrac,
        isInterlude = false,
    )
}

/**
 * Direct port of Mochy's `MiniLyricsTicker.kt`:
 * - `LineChangeSpring = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessLow)`
 * - `LeavingScale = 0.92f` around `TransformOrigin(0f, 0.5f)`
 * - `UnsungAlpha = 0.45f` -> crisp lit words
 * - `SweepKeepFraction = 0.62f` horizontal auto-follow + `18.dp` soft edge fade mask
 * - 3-dot breathing interlude indicator during instrumental breaks
 */
@Composable
private fun MochyMiniLyricsTicker(
    lyricState: MochyMiniLyricSnapshot,
    accentColor: Color,
    fallbackArtist: String,
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val tickerStyle = remember {
        TextStyle(
            fontSize = 13.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.1).sp,
        )
    }

    AnimatedContent(
        targetState = lyricState.lineIndex to lyricState.isInterlude,
        transitionSpec = {
            (slideInVertically(
                animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessLow),
            ) { h -> (h * 0.85f).roundToInt() } + fadeIn(tween(180))) togetherWith
                (slideOutVertically(
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessLow),
                ) { h -> -(h * 0.75f).roundToInt() } +
                    scaleOut(
                        targetScale = 0.92f,
                        transformOrigin = TransformOrigin(0f, 0.5f),
                        animationSpec = tween(160),
                    ) + fadeOut(tween(140)))
        },
        label = "MochyMiniLyricsTicker",
    ) { (_, isInterlude) ->
        if (isInterlude) {
            val inf = rememberInfiniteTransition(label = "MochyMiniDots")
            val pulse by inf.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1100, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "DotPhase",
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.height(17.dp),
            ) {
                repeat(3) { dotIdx ->
                    val dist = abs(((pulse * 3f) - dotIdx + 3f) % 3f - 1f)
                    val a = (0.35f + (1f - dist.coerceIn(0f, 1f)) * 0.55f).coerceIn(0.3f, 0.95f)
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(lerp(Color.White, accentColor, 0.35f).copy(alpha = a)),
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = fallbackArtist,
                    color = Color.White.copy(alpha = 0.45f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                )
            }
        } else {
            val lineText = lyricState.lineText
            val litCount = lyricState.sungCharCount.coerceIn(0, lineText.length)
            val litColor = lerp(Color.White, accentColor, 0.18f)
            val unsungColor = Color.White.copy(alpha = 0.45f)

            val annotated = buildAnnotatedString {
                if (litCount > 0) {
                    withStyle(SpanStyle(color = litColor)) {
                        append(lineText.substring(0, litCount))
                    }
                }
                if (litCount < lineText.length) {
                    withStyle(SpanStyle(color = unsungColor)) {
                        append(lineText.substring(litCount))
                    }
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp),
            ) {
                val viewportPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val fadeWidthPx = with(density) { 18.dp.toPx() }
                val totalTextWidthPx = remember(lineText) {
                    runCatching { textMeasurer.measure(lineText, style = tickerStyle, maxLines = 1).size.width.toFloat() }
                        .getOrDefault(viewportPx)
                }
                val overflowPx = (totalTextWidthPx - viewportPx + fadeWidthPx).coerceAtLeast(0f)
                // Mochy SweepKeepFraction = 0.62f: keep active sweep point near 62% of ticker width
                val sweepPx = totalTextWidthPx * lyricState.sweepFraction
                val targetScroll = if (overflowPx <= 1f) {
                    0f
                } else {
                    (sweepPx - viewportPx * 0.62f).coerceIn(0f, overflowPx)
                }
                val animatedScroll by animateFloatAsState(
                    targetValue = targetScroll,
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessLow),
                    label = "MochySweepFollow",
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            if (overflowPx > 1f) {
                                // Right 18dp soft fade
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color.Black, Color.Transparent),
                                        startX = (size.width - fadeWidthPx).coerceAtLeast(0f),
                                        endX = size.width,
                                    ),
                                    blendMode = BlendMode.DstIn,
                                )
                                if (animatedScroll > 4f) {
                                    // Left 14dp soft fade once scrolled
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(Color.Transparent, Color.Black),
                                            startX = 0f,
                                            endX = fadeWidthPx * 0.8f,
                                        ),
                                        blendMode = BlendMode.DstIn,
                                    )
                                }
                            }
                        },
                ) {
                    Text(
                        text = annotated,
                        style = tickerStyle,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.graphicsLayer {
                            translationX = -animatedScroll
                        },
                    )
                }
            }
        }
    }
}
