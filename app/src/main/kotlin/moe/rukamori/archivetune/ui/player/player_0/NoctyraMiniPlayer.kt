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
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontFamily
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
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyle
import moe.rukamori.archivetune.constants.MiniPlayerHeight
import moe.rukamori.archivetune.constants.SwipeToSongKey
import moe.rukamori.archivetune.lyrics.model.LyricsEntry
import moe.rukamori.archivetune.ui.component.MarqueeText
import moe.rukamori.archivetune.ui.haptics.rememberYumaHaptics
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.ui.theme.SoftTextShadow
import moe.rukamori.archivetune.utils.rememberPreference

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

// Mochy PillLook WCAG 4.5:1 contrast solver (`floating/PillLook.kt`)
private fun resolvePillLookColors(vibrantArgb: Int): Pair<Color, Color> {
    if (vibrantArgb == 0) return Color(0xFFE8E4F0) to Color(0xFF0D0D0E)
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(vibrantArgb, hsl)
    hsl[1] = hsl[1].coerceIn(0.32f, 0.78f)
    hsl[2] = hsl[2].coerceIn(0.24f, 0.78f)
    val pillBgInt = ColorUtils.HSLToColor(hsl)
    val darkContrast = ColorUtils.calculateContrast(0xFF0D0D0E.toInt(), pillBgInt)
    val lightContrast = ColorUtils.calculateContrast(0xFFFFFFFF.toInt(), pillBgInt)
    val ink = if (darkContrast >= 4.5 || darkContrast >= lightContrast) Color(0xFF0D0D0E) else Color.White
    return Color(pillBgInt) to ink
}

private fun formatMiniClock(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%02d:%02d".format(min, sec)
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
    val vibrantAccent = remember(state.vibrantColor) {
        if (state.vibrantColor != 0) Color(state.vibrantColor) else Color(0xFF9B8AFB)
    }
    val darkenedCoverWash = remember(state.gradientColor, state.vibrantColor) {
        darkenMochyCoverColor(if (state.gradientColor != 0) state.gradientColor else state.vibrantColor)
    }

    val dragOffsetX = remember { Animatable(0f) }
    var rawAccumulatedDrag by remember { mutableFloatStateOf(0f) }
    val swipeThresholdPx = with(density) { 50.dp.toPx() }
    val maxVisualDragPx = with(density) { 56.dp.toPx() }
    val (swipeToSongEnabled) = rememberPreference(SwipeToSongKey, defaultValue = true)
    val carousel = LocalSongCarousel.current

    val appThemePreset = LocalAppThemePreset.current
    val (followTheme) = rememberPreference(
        moe.rukamori.archivetune.constants.MiniPlayerFollowThemeKey,
        defaultValue = true,
    )
    val (mochy3DTilt) = rememberPreference(
        moe.rukamori.archivetune.constants.Mochy3DTiltEnabledKey,
        defaultValue = true,
    )
    val (mochyCoverWash) = rememberPreference(
        moe.rukamori.archivetune.constants.MochyCoverWashIntensityKey,
        defaultValue = 0.65f,
    )
    val effectiveDesignStyle = remember(designStyle, appThemePreset, followTheme) {
        resolveEffectiveMiniPlayerStyle(designStyle, appThemePreset, followTheme)
    }

    val cornerRadiusDp = remember(effectiveDesignStyle, appThemePreset) {
        resolveMiniPlayerCornerDp(effectiveDesignStyle, appThemePreset)
    }
    val capsuleShape = remember(cornerRadiusDp) { RoundedCornerShape(cornerRadiusDp) }

    val progressFraction by remember(state.durationMs) {
        derivedStateOf {
            if (state.durationMs <= 0L) 0f
            else (progressMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
        }
    }

    val activeLyricState by remember(state.lyricsList, state.isSynced, state.lyricsSyncOffset, syncedLyricsEnabled) {
        derivedStateOf {
            if (!syncedLyricsEnabled || !state.isSynced || state.lyricsList.isEmpty()) null
            else resolveMochyMiniLyricState(state.lyricsList, progressMs + state.lyricsSyncOffset.toLong())
        }
    }

    val coverImageRequest = remember(context, state.coverUrl) {
        state.coverUrl.takeIf { it.isNotEmpty() }?.let { url ->
            ImageRequest.Builder(context)
                .data(url)
                .allowHardware(false)
                .build()
        }
    }

    val infiniteSpin = rememberInfiniteTransition(label = "MiniVinyl")
    val vinylDeg by infiniteSpin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "VinylAngle",
    )
    // Valen continuous 6400ms rim orbit light (`Motion.OrbitMs = 6400`)
    val valenOrbitPhase by infiniteSpin.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6400, easing = LinearEasing), RepeatMode.Restart),
        label = "ValenOrbitPhase",
    )

    // Valen track-change `gulp` jelly pulse + 1200ms diagonal glass light `sweep`
    val valenGulp = remember { Animatable(0f) }
    val valenSweep = remember { Animatable(1f) }
    LaunchedEffect(state.trackUrl) {
        if (state.trackUrl.isEmpty()) return@LaunchedEffect
        launch {
            valenGulp.snapTo(0f)
            valenGulp.animateTo(1f, tween(130, easing = FastOutSlowInEasing))
            valenGulp.animateTo(0f, spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow))
        }
        launch {
            valenSweep.snapTo(0f)
            valenSweep.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
        }
    }

    // Mochy BottomSheet `PillPress` 3D perspective press tilt (`PillPressedScale = 0.97f`, `PillMaxTilt = 6f`)
    val pillPressAmount = remember { Animatable(0f) }
    var pillPressNormX by remember { mutableFloatStateOf(0f) }
    var pillPressNormY by remember { mutableFloatStateOf(0f) }
    val mochyPressTiltModifier = Modifier.pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val down = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                    .changes.firstOrNull { it.pressed }
                if (down != null) {
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val h = size.height.toFloat().coerceAtLeast(1f)
                    pillPressNormX = ((down.position.x / w) * 2f - 1f).coerceIn(-1f, 1f)
                    pillPressNormY = ((down.position.y / h) * 2f - 1f).coerceIn(-1f, 1f)
                    coroutineScope.launch {
                        pillPressAmount.animateTo(1f, spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 420f))
                    }
                    do {
                        val ev = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                    } while (ev.changes.any { it.pressed })
                    coroutineScope.launch {
                        pillPressAmount.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 360f))
                    }
                }
            }
        }
    }

    val swipeGestureModifier = if (swipeToSongEnabled) {
        Modifier.pointerInput(state.trackUrl) {
            detectHorizontalDragGestures(
                onDragStart = { rawAccumulatedDrag = 0f },
                onHorizontalDrag = { change, dragAmount ->
                    change.consume()
                    rawAccumulatedDrag += dragAmount
                    val damped = (rawAccumulatedDrag * 0.58f).coerceIn(-maxVisualDragPx, maxVisualDragPx)
                    coroutineScope.launch { dragOffsetX.snapTo(damped) }
                },
                onDragEnd = {
                    when {
                        rawAccumulatedDrag <= -swipeThresholdPx -> {
                            haptics.gestureThresholdActivate()
                            onAction(PlayerAction.Next)
                        }
                        rawAccumulatedDrag >= swipeThresholdPx -> {
                            haptics.gestureThresholdActivate()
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
        }
    } else {
        Modifier
    }

    when (effectiveDesignStyle) {
        MiniPlayerDesignStyle.CHORDPLAY_MELO_FUSION -> {
            moe.rukamori.archivetune.ui.component.ChordPlayMeloFusionMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                progressFraction = progressFraction,
                progressMs = progressMs,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        MiniPlayerDesignStyle.VINYL_TURNTABLE_DOCK -> {
            moe.rukamori.archivetune.ui.component.VinylTurntableDockMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                progressFraction = progressFraction,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        MiniPlayerDesignStyle.LIQUID_GLASS -> {
            LiquidGlassMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                vibrantAccent = vibrantAccent,
                progressFraction = progressFraction,
                progressMs = progressMs,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        MiniPlayerDesignStyle.MELO_BAR -> {
            MeloAuthenticMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                progressFraction = progressFraction,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        MiniPlayerDesignStyle.MOCHY_IPOD -> {
            MochyIpodMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                progressFraction = progressFraction,
                progressMs = progressMs,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        MiniPlayerDesignStyle.MOCHY_FLAGSHIP -> {
            MochyFlagshipMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                darkenedCoverWash = darkenedCoverWash,
                progressFraction = progressFraction,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        MiniPlayerDesignStyle.FLACORE_NEUMORPHIC -> {
            FlaCoreNeumorphicMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                progressFraction = progressFraction,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        MiniPlayerDesignStyle.LEVYRA_EXPRESSIVE -> {
            LevyraExpressiveMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                accentColor = vibrantAccent,
                progressFraction = progressFraction,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        MiniPlayerDesignStyle.LEVYRA_CONNECTED -> {
            LevyraConnectedMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                accentColor = vibrantAccent,
                progressFraction = progressFraction,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        MiniPlayerDesignStyle.MOCHY_BEDSIDE -> {
            MochyBedsideMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                progressFraction = progressFraction,
                progressMs = progressMs,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        MiniPlayerDesignStyle.MOCHY_PAPER -> {
            MochyPaperMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                progressFraction = progressFraction,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        MiniPlayerDesignStyle.MOCHY_AMBER -> {
            MochyAmberNixieMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                progressFraction = progressFraction,
                progressMs = progressMs,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        MiniPlayerDesignStyle.MOCHY_MIXIT -> {
            MochyMixItClubMiniPlayerCard(
                state = state,
                coverImageRequest = coverImageRequest,
                isAudible = isAudible,
                spinDeg = vinylDeg,
                progressFraction = progressFraction,
                activeLyricLine = activeLyricState?.lineText,
                dragOffsetPx = dragOffsetX.value,
                swipeGestureModifier = swipeGestureModifier,
                onAction = onAction,
                onMediaAreaClick = onMediaAreaClick,
                modifier = modifier,
            )
            return
        }

        // ─────────────────────────────────────────────────────────────────────
        // 1. MOCHY TERMINAL TTY0 BAR (`SkinTheme.kt` Terminal + `SquareShapes`)
        // ─────────────────────────────────────────────────────────────────────
        MiniPlayerDesignStyle.MOCHY_TERMINAL -> {
            val phosphor = Color(0xFF5CFF8A)
            val cathode = Color(0xFF030805)
            val totalBlocks = 14
            val filledBlocks = (progressFraction * totalBlocks).roundToInt().coerceIn(0, totalBlocks)
            val asciiBar = buildString {
                append('[')
                repeat(filledBlocks) { append('█') }
                repeat(totalBlocks - filledBlocks) { append('░') }
                append(']')
            }
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(MiniPlayerHeight)
                    .background(cathode)
                    .border(1.2.dp, phosphor.copy(alpha = 0.72f))
                    .drawBehind {
                        // Subtle CRT scanlines every 4px
                        var y = 0f
                        while (y < size.height) {
                            drawLine(
                                color = phosphor.copy(alpha = 0.045f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1f,
                            )
                            y += 4f
                        }
                    },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .border(1.dp, phosphor.copy(alpha = 0.65f))
                            .clickable(onClick = onMediaAreaClick),
                    ) {
                        MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = !state.isImmersiveEnabled && (coverMorphState?.isMorphActive() == true))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .then(swipeGestureModifier)
                            .offset { IntOffset(dragOffsetX.value.roundToInt(), 0) }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onMediaAreaClick,
                            ),
                    ) {
                        Text(
                            text = "> ${state.title.ifEmpty { "NOCTYRA_TTY0" }}",
                            color = phosphor,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val lyricLine = activeLyricState?.lineText
                        Text(
                            text = if (!lyricLine.isNullOrBlank()) "$ $lyricLine" else "$asciiBar ${formatMiniClock(progressMs)}",
                            color = phosphor.copy(alpha = 0.78f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(32.dp)
                                .background(if (isAudible) phosphor else Color.Transparent)
                                .border(1.dp, phosphor)
                                .clickable {
                                    haptics.click()
                                    onAction(PlayerAction.PlayPause)
                                }
                                .padding(horizontal = 9.dp),
                        ) {
                            Text(
                                text = if (isAudible) "PAUS" else "PLAY",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (isAudible) Color(0xFF021A09) else phosphor,
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(32.dp)
                                .border(1.dp, phosphor.copy(alpha = 0.75f))
                                .clickable {
                                    haptics.click()
                                    onAction(PlayerAction.Next)
                                }
                                .padding(horizontal = 8.dp),
                        ) {
                            Text(
                                text = ">>",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = phosphor,
                            )
                        }
                    }
                }
            }
        }

        // ─────────────────────────────────────────────────────────────────────
        // 2. MOCHY PILLLOOK ACCENT BUBBLE (`floating/PillLook.kt` WCAG 4.5:1)
        // ─────────────────────────────────────────────────────────────────────
        MiniPlayerDesignStyle.MOCHY_BUBBLE -> {
            val (pillBg, pillInk) = remember(state.vibrantColor, state.gradientColor) {
                resolvePillLookColors(if (state.vibrantColor != 0) state.vibrantColor else state.gradientColor)
            }
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(MiniPlayerHeight)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                pillBg,
                                lerp(pillBg, pillInk, 0.08f),
                            ),
                        ),
                    )
                    .border(1.dp, pillInk.copy(alpha = 0.16f), CircleShape),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .then(swipeGestureModifier)
                            .offset { IntOffset(dragOffsetX.value.roundToInt(), 0) }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onMediaAreaClick,
                            ),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(1.2.dp, pillInk.copy(alpha = 0.22f), CircleShape),
                        ) {
                            MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = !state.isImmersiveEnabled && (coverMorphState?.isMorphActive() == true))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            MarqueeText(
                                text = state.title.ifEmpty { stringResource(R.string.app_name) },
                                color = pillInk,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.2).sp,
                                ),
                            )
                            val lyricSnapshot = activeLyricState
                            Text(
                                text = lyricSnapshot?.lineText?.takeIf { it.isNotBlank() } ?: state.artist,
                                color = pillInk.copy(alpha = if (lyricSnapshot != null) 0.82f else 0.64f),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(pillInk)
                                .clickable {
                                    haptics.click()
                                    onAction(PlayerAction.PlayPause)
                                },
                        ) {
                            Icon(
                                painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                                contentDescription = null,
                                tint = pillBg,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(pillInk.copy(alpha = 0.14f))
                                .clickable {
                                    haptics.click()
                                    onAction(PlayerAction.Next)
                                },
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.skip_next),
                                contentDescription = stringResource(R.string.next),
                                tint = pillInk,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        // ─────────────────────────────────────────────────────────────────────
        // 3. AETHER LIQUID CAPSULE (`GHOSTxASR/AETHER` `ui/player/MiniPlayer.kt`)
        // ─────────────────────────────────────────────────────────────────────
        MiniPlayerDesignStyle.AETHER_LIQUID -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(MiniPlayerHeight)
                    .clip(CircleShape)
                    .drawBehind {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                0f to Color.White.copy(alpha = 0.14f),
                                0.5f to Color(0xFF14151A).copy(alpha = 0.80f),
                                1f to Color(0xFF0B0C10).copy(alpha = 0.90f),
                            ),
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                0f to Color.White.copy(alpha = 0.28f),
                                1f to Color.White.copy(alpha = 0.06f),
                            ),
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }
                    .then(swipeGestureModifier),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 12.dp),
                ) {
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
                        // Aether circular rotating vinyl artwork
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .graphicsLayer {
                                    rotationZ = if (isAudible) vinylDeg else 0f
                                }
                                .clip(CircleShape)
                                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                        ) {
                            MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = !state.isImmersiveEnabled && (coverMorphState?.isMorphActive() == true))
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0E0F14))
                                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            MarqueeText(
                                text = state.title.ifEmpty { stringResource(R.string.app_name) },
                                color = Color(0xFFFAFAFC),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                            val lyricSnapshot = activeLyricState
                            if (lyricSnapshot != null) {
                                MochyMiniLyricsTicker(
                                    lyricState = lyricSnapshot,
                                    accentColor = Color(0xFFE5E7EB),
                                    fallbackArtist = state.artist,
                                )
                            } else {
                                Text(
                                    text = state.artist,
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable {
                                    haptics.click()
                                    onAction(PlayerAction.PlayPause)
                                },
                        ) {
                            Icon(
                                painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable {
                                    haptics.click()
                                    onAction(PlayerAction.Next)
                                },
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.skip_next),
                                contentDescription = stringResource(R.string.next),
                                tint = Color.White.copy(alpha = 0.82f),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                if (state.durationMs > 0L) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 28.dp)
                            .height(2.dp)
                            .background(Color.White.copy(alpha = 0.10f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .height(2.dp)
                                .background(Color.White.copy(alpha = 0.85f)),
                        )
                    }
                }
            }
        }

        // ─────────────────────────────────────────────────────────────────────
        // 4. N-ZIK EXPRESSIVE 4-BUTTON DOCK (`N-Zik-Group/N-Zik` `MiniPlayer.kt`)
        // ─────────────────────────────────────────────────────────────────────
        MiniPlayerDesignStyle.NZIK_DOCK -> {
            val playPillCorner by animateFloatAsState(
                targetValue = if (isAudible) 12f else 20f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "NzikPlayMorph",
            )
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(MiniPlayerHeight)
                    .clip(capsuleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                darkenedCoverWash.copy(alpha = 0.72f),
                                Color(0xFF171820).copy(alpha = 0.85f),
                            ),
                        ),
                    )
                    .then(swipeGestureModifier),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 8.dp),
                ) {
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
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        ) {
                            MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = !state.isImmersiveEnabled && (coverMorphState?.isMorphActive() == true))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            MarqueeText(
                                text = state.title.ifEmpty { stringResource(R.string.app_name) },
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Text(
                                text = activeLyricState?.lineText?.takeIf { it.isNotBlank() } ?: state.artist,
                                color = Color.White.copy(alpha = 0.68f),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    // N-Zik 4-slot expressive transport dock: Like | Prev | Morphing Tonal Pill | Next
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        MochyMiniBounceButton(
                            onClick = { haptics.click(); onAction(PlayerAction.Like) },
                            pureOutline = false,
                            size = 32.dp,
                        ) {
                            Icon(
                                painter = painterResource(if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border),
                                contentDescription = null,
                                tint = if (state.isLiked) vibrantAccent else Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        MochyMiniBounceButton(
                            onClick = { haptics.click(); onAction(PlayerAction.SkipPrevious) },
                            pureOutline = false,
                            size = 32.dp,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.skip_previous),
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(48.dp)
                                .height(36.dp)
                                .clip(RoundedCornerShape(playPillCorner.dp))
                                .background(vibrantAccent)
                                .clickable {
                                    haptics.click()
                                    onAction(PlayerAction.PlayPause)
                                },
                        ) {
                            Icon(
                                painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                                contentDescription = null,
                                tint = if (ColorUtils.calculateLuminance(state.vibrantColor) > 0.45) Color(0xFF101014) else Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        MochyMiniBounceButton(
                            onClick = { haptics.click(); onAction(PlayerAction.Next) },
                            pureOutline = false,
                            size = 32.dp,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.skip_next),
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
                if (state.durationMs > 0L) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .height(2.5.dp)
                            .background(Color.White.copy(alpha = 0.08f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .height(2.5.dp)
                                .background(vibrantAccent),
                        )
                    }
                }
            }
        }

        // ─────────────────────────────────────────────────────────────────────
        // 5. AURIS / BITCHORD CIRCULAR RING BAR (`OreoMuncher45/Auris` `MiniPlayer.kt`)
        // ─────────────────────────────────────────────────────────────────────
        MiniPlayerDesignStyle.AURIS_SLIM -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(MiniPlayerHeight)
                    .clip(capsuleShape)
                    .background(Color(0xFF141417).copy(alpha = 0.88f))
                    .then(swipeGestureModifier),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                ) {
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
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                        ) {
                            MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = !state.isImmersiveEnabled && (coverMorphState?.isMorphActive() == true))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            MarqueeText(
                                text = state.title.ifEmpty { stringResource(R.string.app_name) },
                                color = Color(0xFFFAFAFA),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                            Text(
                                text = activeLyricState?.lineText?.takeIf { it.isNotBlank() } ?: state.artist,
                                color = Color(0xFF8E8E93),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MochyMiniBounceButton(
                            onClick = { haptics.click(); onAction(PlayerAction.Like) },
                            pureOutline = false,
                            size = 36.dp,
                        ) {
                            Icon(
                                painter = painterResource(if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border),
                                contentDescription = null,
                                tint = if (state.isLiked) Color(0xFFFA2D48) else Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        // Auris signature Circular Progress Ring around Play/Pause!
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .drawBehind {
                                    val stroke = 2.4.dp.toPx()
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.14f),
                                        style = Stroke(width = stroke),
                                    )
                                    drawArc(
                                        color = vibrantAccent,
                                        startAngle = -90f,
                                        sweepAngle = 360f * progressFraction,
                                        useCenter = false,
                                        style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
                                    )
                                }
                                .clip(CircleShape)
                                .clickable {
                                    haptics.click()
                                    onAction(PlayerAction.PlayPause)
                                },
                        ) {
                            Icon(
                                painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            }
        }

        // ─────────────────────────────────────────────────────────────────────
        // 6. NOMATUNE TONAL PALETTE CARD (`Shahdullah/NomaTune` `MiniPlayer.kt`)
        // ─────────────────────────────────────────────────────────────────────
        MiniPlayerDesignStyle.NOMATUNE_PALETTE -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(MiniPlayerHeight)
                    .clip(capsuleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                lerp(darkenedCoverWash, vibrantAccent, 0.28f),
                                darkenedCoverWash,
                            ),
                        ),
                    )
                    .then(swipeGestureModifier),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                ) {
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
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        ) {
                            MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = !state.isImmersiveEnabled && (coverMorphState?.isMorphActive() == true))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            MarqueeText(
                                text = state.title.ifEmpty { stringResource(R.string.app_name) },
                                color = Color.White,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            val lyricSnapshot = activeLyricState
                            if (lyricSnapshot != null) {
                                MochyMiniLyricsTicker(
                                    lyricState = lyricSnapshot,
                                    accentColor = lerp(vibrantAccent, Color.White, 0.35f),
                                    fallbackArtist = state.artist,
                                )
                            } else {
                                Text(
                                    text = state.artist,
                                    color = Color.White.copy(alpha = 0.76f),
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Color.White.copy(alpha = 0.18f))
                                .clickable {
                                    haptics.click()
                                    onAction(PlayerAction.PlayPause)
                                },
                        ) {
                            Icon(
                                painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        MochyMiniBounceButton(
                            onClick = { haptics.click(); onAction(PlayerAction.Next) },
                            pureOutline = false,
                            size = 36.dp,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.skip_next),
                                contentDescription = stringResource(R.string.next),
                                tint = Color.White,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
                if (state.durationMs > 0L) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .height(3.dp)
                            .background(Color.White.copy(alpha = 0.14f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .height(3.dp)
                                .background(Color.White.copy(alpha = 0.90f)),
                        )
                    }
                }
            }
        }

        // ─────────────────────────────────────────────────────────────────────
        // 7. CLASSIC / SIMPMUSIC DOCKED EDGE BAR (`CLASSIC`)
        // ─────────────────────────────────────────────────────────────────────
        MiniPlayerDesignStyle.CLASSIC -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(MiniPlayerHeight)
                    .clip(capsuleShape)
                    .background(Color(0xFF101115))
                    .then(swipeGestureModifier),
            ) {
                if (state.durationMs > 0L) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(Color.White.copy(alpha = 0.10f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .height(2.5.dp)
                                .background(vibrantAccent),
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                ) {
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
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        ) {
                            MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = !state.isImmersiveEnabled && (coverMorphState?.isMorphActive() == true))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            MarqueeText(
                                text = state.title.ifEmpty { stringResource(R.string.app_name) },
                                color = Color.White,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                            Text(
                                text = activeLyricState?.lineText?.takeIf { it.isNotBlank() } ?: state.artist,
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MochyMiniBounceButton(
                            onClick = { haptics.click(); onAction(PlayerAction.SkipPrevious) },
                            pureOutline = false,
                            size = 36.dp,
                        ) {
                            Icon(painterResource(R.drawable.skip_previous), null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        MochyMiniBounceButton(
                            onClick = { haptics.click(); onAction(PlayerAction.PlayPause) },
                            pureOutline = false,
                            size = 40.dp,
                        ) {
                            Icon(
                                painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(23.dp),
                            )
                        }
                        MochyMiniBounceButton(
                            onClick = { haptics.click(); onAction(PlayerAction.Next) },
                            pureOutline = false,
                            size = 36.dp,
                        ) {
                            Icon(painterResource(R.drawable.skip_next), null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // ─────────────────────────────────────────────────────────────────────
        // 8, 9, 10. MOCHY FROSTED PILL / MOCHY PURE INK OUTLINE / PRISM GLASS
        // ─────────────────────────────────────────────────────────────────────
        // VALEN GLASS MINI-PLAYER (`dodo986/valen` `MiniPlayer.kt` + `Glass.kt`)
        // ArtworkTones (`chrome` + `bright`), `gulp` jelly pulse, 1200ms diagonal `sweep`,
        // 6400ms continuous `orbit` rim light, rubber-band `MiniSwipe`, & glint rail!
        // ─────────────────────────────────────────────────────────────────────
        MiniPlayerDesignStyle.VALEN_GLASS -> {
            val valenChrome = remember(darkenedCoverWash, vibrantAccent) {
                lerp(Color(0xFF0E1017), darkenedCoverWash, 0.58f)
            }
            val valenBright = remember(vibrantAccent) {
                lerp(vibrantAccent, Color.White, 0.26f)
            }
            val stretchFraction = (abs(dragOffsetX.value) / maxVisualDragPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
            val stretchAnchorX = if (dragOffsetX.value >= 0f) 0f else 1f

            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(MiniPlayerHeight)
                    .then(mochyPressTiltModifier)
                    .graphicsLayer {
                        val g = valenGulp.value
                        val press = pillPressAmount.value
                        val pressScale = 1f - 0.024f * press
                        scaleX = (1f + 0.030f * g + 0.042f * stretchFraction) * pressScale
                        scaleY = (1f - 0.095f * g - 0.015f * stretchFraction) * pressScale
                        transformOrigin = TransformOrigin(stretchAnchorX, 0.5f)
                    }
                    .clip(capsuleShape)
                    .drawBehind {
                        val r = cornerRadiusDp.toPx()
                        // 1. Base Valen GlassSurface + left-anchored `chrome` artwork tone pool
                        drawRoundRect(
                            color = Color(0xFF0B0C12).copy(alpha = 0.84f),
                            cornerRadius = CornerRadius(r, r),
                        )
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    valenChrome.copy(alpha = 0.72f),
                                    valenBright.copy(alpha = 0.16f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.18f, size.height * 0.5f),
                                radius = size.width * 0.72f,
                            ),
                            cornerRadius = CornerRadius(r, r),
                        )
                        // 2. Fine 64x64 anti-banding dither grain (`Glass.kt`)
                        drawRoundRect(
                            brush = MochyFrostGrainBrush,
                            alpha = 0.032f,
                            cornerRadius = CornerRadius(r, r),
                        )
                        // 3. Track-change 1200ms diagonal specular light `sweep` (`Motion.SweepMs`)
                        val sw = valenSweep.value
                        if (sw < 0.995f) {
                            val bandX = -size.width * 0.35f + size.width * 1.7f * sw
                            drawRoundRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.22f * (1f - sw * 0.5f)),
                                        valenBright.copy(alpha = 0.18f * (1f - sw * 0.5f)),
                                        Color.Transparent,
                                    ),
                                    start = Offset(bandX - 70f, 0f),
                                    end = Offset(bandX + 70f, size.height),
                                ),
                                cornerRadius = CornerRadius(r, r),
                            )
                        }
                        // 4. 6400ms continuous `orbit` specular rim light while playing
                        val orbitAngle = valenOrbitPhase * 2f * kotlin.math.PI.toFloat()
                        val rimSpotX = size.width * (0.5f + 0.48f * kotlin.math.cos(orbitAngle))
                        val rimSpotY = size.height * (0.5f + 0.48f * kotlin.math.sin(orbitAngle))
                        drawRoundRect(
                            brush = if (isAudible) {
                                Brush.radialGradient(
                                    colors = listOf(
                                        valenBright.copy(alpha = 0.62f),
                                        Color.White.copy(alpha = 0.20f),
                                        Color.White.copy(alpha = 0.06f),
                                    ),
                                    center = Offset(rimSpotX, rimSpotY),
                                    radius = size.width * 0.56f,
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.05f)),
                                )
                            },
                            topLeft = Offset(0.75f, 0.75f),
                            size = Size((size.width - 1.5f).coerceAtLeast(0f), (size.height - 1.5f).coerceAtLeast(0f)),
                            cornerRadius = CornerRadius(r, r),
                            style = Stroke(width = 1.2.dp.toPx()),
                        )
                    },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .then(swipeGestureModifier)
                            .offset { IntOffset((dragOffsetX.value * 0.65f).roundToInt(), 0) }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onMediaAreaClick,
                            ),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(9.dp)),
                        ) {
                            MiniArtworkSlot(
                                coverImageRequest = coverImageRequest,
                                placeholderResId = state.placeholderResId,
                                hideForMorph = !state.isImmersiveEnabled && (coverMorphState?.isMorphActive() == true),
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.weight(1f),
                        ) {
                            MarqueeText(
                                text = state.title.ifEmpty { stringResource(R.string.app_name) },
                                color = Color(0xFFF7F8FA),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.2).sp,
                                ),
                            )
                            Spacer(modifier = Modifier.height(1.dp))
                            val lyricSnapshot = activeLyricState
                            if (lyricSnapshot != null) {
                                MochyMiniLyricsTicker(
                                    lyricState = lyricSnapshot,
                                    accentColor = valenBright,
                                    fallbackArtist = state.artist,
                                )
                            } else {
                                Text(
                                    text = state.artist,
                                    color = Color.White.copy(alpha = 0.62f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(valenBright.copy(alpha = if (isAudible) 0.22f else 0.12f))
                                .border(0.8.dp, valenBright.copy(alpha = 0.34f), RoundedCornerShape(13.dp))
                                .clickable {
                                    haptics.click()
                                    onAction(PlayerAction.PlayPause)
                                },
                        ) {
                            Icon(
                                painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        MochyMiniBounceButton(
                            onClick = {
                                haptics.click()
                                onAction(PlayerAction.Next)
                            },
                            pureOutline = false,
                            size = 36.dp,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.skip_next),
                                contentDescription = stringResource(R.string.next),
                                tint = Color.White.copy(alpha = 0.86f),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Valen inset hairline bottom progress rail + luminous playhead glint
                if (state.durationMs > 0L) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 1.dp)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .height(2.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(valenBright.copy(alpha = 0.55f), valenBright, Color.White),
                                    ),
                                ),
                        )
                    }
                }
            }
        }

        // ─────────────────────────────────────────────────────────────────────
        // MOCHY FROSTED PILL (`BottomSheet.kt` PillPress 3D Tilt + `MorphingCover` + `MiniLyricsTicker`)
        // & MOCHY PURE INK OUTLINE & PRISM GLASS
        // ─────────────────────────────────────────────────────────────────────
        MiniPlayerDesignStyle.AUTO_THEME,
        MiniPlayerDesignStyle.NOCTYRA_CAPSULE,
        MiniPlayerDesignStyle.MOCHY_OUTLINE,
        MiniPlayerDesignStyle.COMPACT_GLASS,
        -> {
            val isPureOutline = effectiveDesignStyle == MiniPlayerDesignStyle.MOCHY_OUTLINE
            val isZyxPop = effectiveDesignStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE && appThemePreset.isZyxPopLook
            val isMelo = effectiveDesignStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE && appThemePreset.isMeloLook
            val isLightMochy = effectiveDesignStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE &&
                (appThemePreset == AppThemePreset.MOCHY_BLUSH || appThemePreset == AppThemePreset.MOCHY_PAPER)
            val mochyLightBg = if (appThemePreset == AppThemePreset.MOCHY_BLUSH) Color(0xFFFDF2F6) else Color(0xFFF6F3EB)
            val primaryInk = if (isLightMochy) Color(0xFF161518) else Color(0xFFF5F5F7)
            val secondaryInk = if (isLightMochy) Color(0xFF525058) else Color.White.copy(alpha = if (isPureOutline) 0.75f else 0.62f)
            val effectiveAccent = when {
                appThemePreset == AppThemePreset.MOCHY_AMBER -> Color(0xFFFFB020)
                appThemePreset == AppThemePreset.MOCHY_IPOD -> Color(0xFF60A5FA)
                appThemePreset == AppThemePreset.MOCHY_MIXIT -> Color(0xFFE879F9)
                appThemePreset == AppThemePreset.MOCHY_BLUSH -> Color(0xFFEC4899)
                appThemePreset == AppThemePreset.MOCHY_PAPER -> Color(0xFFB45309)
                else -> vibrantAccent
            }

            // Mochy SongCarousel horizontal swipe peek: preview next/prev song when dragged
            val peekSlot = remember(carousel?.slots, carousel?.step, dragOffsetX.value) {
                val c = carousel ?: return@remember null
                when {
                    dragOffsetX.value < -20f -> c.slots.firstOrNull { it.step == c.step + 1 }
                    dragOffsetX.value > 20f -> c.slots.firstOrNull { it.step == c.step - 1 }
                    else -> null
                }
            }

            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(MiniPlayerHeight)
                    .then(if (mochy3DTilt) mochyPressTiltModifier else Modifier)
                    .graphicsLayer {
                        val t = if (mochy3DTilt) pillPressAmount.value else 0f
                        if (t > 0.001f) {
                            val s = 1f - 0.03f * t
                            scaleX = s
                            scaleY = s
                            rotationX = -pillPressNormY * 5.5f * t
                            rotationY = pillPressNormX * 5.5f * t
                            cameraDistance = 14f * density.density
                        }
                    }
                    .then(
                        if (isZyxPop) {
                            Modifier.drawBehind {
                                val off = 3.5.dp.toPx()
                                val r = cornerRadiusDp.toPx()
                                drawRoundRect(
                                    color = Color(0xFF111111),
                                    topLeft = Offset(off, off),
                                    size = size,
                                    cornerRadius = CornerRadius(r, r),
                                )
                            }
                        } else {
                            Modifier
                        }
                    )
                    .clip(capsuleShape)
                    .drawBehind {
                        val radiusPx = cornerRadiusDp.toPx()
                        when {
                            isPureOutline -> {
                                drawRoundRect(
                                    color = Color.Black,
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                )
                                drawRoundRect(
                                    color = Color(0xFFF4F4F6).copy(alpha = 0.76f),
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                    style = Stroke(width = 1.35.dp.toPx()),
                                )
                            }
                            isLightMochy -> {
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(
                                        listOf(
                                            lerp(mochyLightBg, effectiveAccent, 0.10f),
                                            mochyLightBg,
                                        ),
                                    ),
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                )
                                drawRoundRect(
                                    color = primaryInk.copy(alpha = 0.14f),
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                    style = Stroke(width = 1.dp.toPx()),
                                )
                            }
                            isZyxPop -> {
                                drawRoundRect(
                                    color = Color(0xFF181920),
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                )
                                drawRoundRect(
                                    color = Color(0xFFF4F4F0),
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                    style = Stroke(width = 2.2.dp.toPx()),
                                )
                            }
                            isMelo -> {
                                drawRoundRect(
                                    color = Color(0xFF1C1C1E).copy(alpha = 0.92f),
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                )
                                drawRoundRect(
                                    color = Color(0xFF38383A),
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                    style = Stroke(width = 0.7.dp.toPx()),
                                )
                            }
                            else -> {
                                // Authentic Mochy FrostedChromeGlass (`#131313` + darkened cover wash + 64x64 grain + 2px RoundedHighlight)
                                drawRoundRect(
                                    color = Color(0xFF131315).copy(alpha = if (effectiveDesignStyle == MiniPlayerDesignStyle.COMPACT_GLASS) 0.56f else 0.80f),
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                )
                                val washA = mochyCoverWash.coerceIn(0f, 1f)
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(
                                        0.0f to darkenedCoverWash.copy(alpha = washA),
                                        0.58f to Color(0xFF131315).copy(alpha = 0.30f),
                                        1.0f to effectiveAccent.copy(alpha = washA * 0.28f),
                                    ),
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                )
                                drawRoundRect(
                                    brush = MochyFrostGrainBrush,
                                    alpha = MochyFrostGrainAlpha,
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                )
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        0.0f to Color.White.copy(alpha = if (appThemePreset.isZyxLiquidGlass) 0.28f else 0.18f),
                                        0.5f to Color.White.copy(alpha = 0.07f),
                                        1.0f to Color.White.copy(alpha = 0.03f),
                                    ),
                                    topLeft = Offset(1f, 1f),
                                    size = Size((size.width - 2f).coerceAtLeast(0f), (size.height - 2f).coerceAtLeast(0f)),
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                    style = Stroke(width = 2f),
                                )
                            }
                        }
                    },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .then(swipeGestureModifier)
                            .offset { IntOffset(dragOffsetX.value.roundToInt(), 0) }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onMediaAreaClick,
                            ),
                    ) {
                        val thumbCorner = when {
                            isPureOutline -> 6.dp
                            designStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE -> 12.dp
                            else -> 10.dp
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(thumbCorner))
                                .then(
                                    if (isPureOutline) {
                                        Modifier.border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(thumbCorner))
                                    } else {
                                        Modifier.background(primaryInk.copy(alpha = 0.06f))
                                    },
                                ),
                        ) {
                            MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = !state.isImmersiveEnabled && (coverMorphState?.isMorphActive() == true))
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.weight(1f),
                        ) {
                            val shownTitle = peekSlot?.title?.takeIf { it.isNotBlank() }
                                ?: state.title.ifEmpty { stringResource(R.string.app_name) }
                            MarqueeText(
                                text = shownTitle,
                                color = primaryInk,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.2).sp,
                                    shadow = if (isLightMochy) null else SoftTextShadow,
                                ),
                            )

                            Spacer(modifier = Modifier.height(1.dp))

                            val lyricSnapshot = activeLyricState
                            if (peekSlot != null) {
                                Text(
                                    text = if (dragOffsetX.value < 0f) "Next · ${peekSlot.artist}" else "Prev · ${peekSlot.artist}",
                                    color = effectiveAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                                )
                            } else if (lyricSnapshot != null && !isLightMochy) {
                                MochyMiniLyricsTicker(
                                    lyricState = lyricSnapshot,
                                    accentColor = if (isPureOutline) Color.White else effectiveAccent,
                                    fallbackArtist = state.artist,
                                )
                            } else {
                                Text(
                                    text = lyricSnapshot?.lineText?.takeIf { it.isNotBlank() } ?: state.artist,
                                    color = secondaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        shadow = if (isLightMochy) null else SoftTextShadow,
                                    ),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        MochyMiniBounceButton(
                            onClick = {
                                haptics.click()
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
                                tint = if (state.isLiked) lerp(effectiveAccent, Color(0xFFFF6B8B), 0.45f) else primaryInk.copy(alpha = 0.72f),
                                modifier = Modifier.size(19.dp),
                            )
                        }

                        MochyMiniBounceButton(
                            onClick = {
                                haptics.click()
                                onAction(PlayerAction.PlayPause)
                            },
                            pureOutline = isPureOutline,
                            filledPill = !isPureOutline,
                            accentColor = effectiveAccent,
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
                                    contentDescription = null,
                                    tint = primaryInk,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }

                        MochyMiniBounceButton(
                            onClick = {
                                haptics.click()
                                onAction(PlayerAction.Next)
                            },
                            pureOutline = isPureOutline,
                            size = 38.dp,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.skip_next),
                                contentDescription = stringResource(R.string.next),
                                tint = primaryInk.copy(alpha = 0.88f),
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }

                if (state.durationMs > 0L) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = if (isPureOutline) 8.dp else 18.dp)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(primaryInk.copy(alpha = if (isPureOutline) 0.16f else 0.09f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .height(2.dp)
                                .background(
                                    if (isPureOutline) {
                                        Brush.horizontalGradient(listOf(Color.White, Color.White))
                                    } else {
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                effectiveAccent.copy(alpha = 0.58f),
                                                lerp(effectiveAccent, primaryInk, 0.35f),
                                            ),
                                        )
                                    },
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun MiniArtworkSlot(
    coverImageRequest: ImageRequest?,
    placeholderResId: Int,
    hideForMorph: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = if (hideForMorph) 0f else 1f },
    ) {
        if (coverImageRequest != null) {
            AsyncImage(
                model = coverImageRequest,
                contentDescription = stringResource(R.string.mini_album_art),
                contentScale = ContentScale.Crop,
                error = if (placeholderResId != 0) painterResource(id = placeholderResId) else null,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (placeholderResId != 0) {
            Image(
                painter = painterResource(id = placeholderResId),
                contentDescription = stringResource(R.string.mini_album_art),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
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
