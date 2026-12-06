/*
 * Noctyra Music (2026)
 * Noctyra Capsule Mini Player & Synced Mini Lyrics Ticker
 * Adapted & rebranded from Mochy-Music (https://github.com/realidkroo/Mochy-Music, GPL-3.0).
 */

package moe.rukamori.archivetune.ui.player.player_0

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.WavyProgressIndicatorDefaults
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyle
import moe.rukamori.archivetune.constants.MiniPlayerHeight
import moe.rukamori.archivetune.lyrics.model.LyricsEntry
import moe.rukamori.archivetune.ui.component.MarqueeText
import moe.rukamori.archivetune.ui.haptics.rememberYumaHaptics
import moe.rukamori.archivetune.ui.player.player_0.buttons.MiniPlayerButtons
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.SoftTextShadow
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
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

    // Mochy horizontal swipe-to-skip track physics
    val dragOffsetX = remember { Animatable(0f) }
    var rawAccumulatedDrag by remember { mutableFloatStateOf(0f) }
    val swipeThresholdPx = with(density) { 68.dp.toPx() }
    val maxVisualDragPx = with(density) { 46.dp.toPx() }

    val capsuleShape = remember(designStyle) {
        when (designStyle) {
            MiniPlayerDesignStyle.NOCTYRA_CAPSULE -> RoundedCornerShape(50)
            MiniPlayerDesignStyle.COMPACT_GLASS -> RoundedCornerShape(22.dp)
            MiniPlayerDesignStyle.CLASSIC -> RoundedCornerShape(0.dp)
        }
    }

    val activeLyricLine by remember(state.lyricsList, state.isSynced, state.lyricsSyncOffset, syncedLyricsEnabled) {
        derivedStateOf {
            if (!syncedLyricsEnabled || !state.isSynced || state.lyricsList.isEmpty()) {
                null
            } else {
                findCurrentMiniLyric(
                    entries = state.lyricsList,
                    positionMs = progressMs + state.lyricsSyncOffset.toLong(),
                )
            }
        }
    }

    val outerModifier = if (designStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE) {
        modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .padding(horizontal = 4.dp, vertical = 3.dp)
            .clip(capsuleShape)
            .background(
                Brush.horizontalGradient(
                    0.0f to vibrantAccent.copy(alpha = 0.20f),
                    0.55f to Color(0xFF141518).copy(alpha = 0.72f),
                    1.0f to vibrantAccent.copy(alpha = 0.12f),
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        vibrantAccent.copy(alpha = 0.36f),
                        Color.White.copy(alpha = 0.12f),
                        vibrantAccent.copy(alpha = 0.24f),
                    )
                ),
                shape = capsuleShape,
            )
    } else if (designStyle == MiniPlayerDesignStyle.COMPACT_GLASS) {
        modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .clip(capsuleShape)
            .border(1.dp, Color.White.copy(alpha = 0.14f), capsuleShape)
    } else {
        modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
    }

    Box(
        modifier = outerModifier
            .graphicsLayer {
                val expand = expansionFractionProvider().coerceIn(0f, 1f)
                // Smooth Mochy fade-out over the first half of expansion
                alpha = (1f - (expand * 2f)).coerceIn(0f, 1f)
            }
            .pointerInput(onAction) {
                detectHorizontalDragGestures(
                    onDragStart = { rawAccumulatedDrag = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        rawAccumulatedDrag += dragAmount
                        val damped = (rawAccumulatedDrag * 0.55f).coerceIn(-maxVisualDragPx, maxVisualDragPx)
                        coroutineScope.launch {
                            dragOffsetX.snapTo(damped)
                        }
                    },
                    onDragEnd = {
                        val committed = rawAccumulatedDrag
                        rawAccumulatedDrag = 0f
                        when {
                            committed <= -swipeThresholdPx -> {
                                haptics.gestureThresholdActivate()
                                onAction(PlayerAction.Next)
                            }
                            committed >= swipeThresholdPx -> {
                                haptics.gestureThresholdActivate()
                                onAction(PlayerAction.SkipPrevious)
                            }
                        }
                        coroutineScope.launch {
                            dragOffsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium,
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
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.click()
                    onMediaAreaClick()
                },
            ),
    ) {
        // Subtle bottom progress hairline for Capsule & Glass modes
        if (designStyle != MiniPlayerDesignStyle.CLASSIC && state.durationMs > 0L) {
            val fraction = (progressMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(fraction)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                vibrantAccent.copy(alpha = 0.35f),
                                vibrantAccent.copy(alpha = 0.90f),
                            )
                        )
                    ),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(dragOffsetX.value.roundToInt(), 0) }
                .padding(start = 10.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(46.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularWavyProgressIndicator(
                    progress = {
                        val duration = state.durationMs
                        if (duration > 0L) {
                            (progressMs.toFloat() / duration).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    color = vibrantAccent,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                    waveSpeed = if (isAudible && isVisible) WavyProgressIndicatorDefaults.CircularWavelength else 0.dp,
                )

                val artShape = if (designStyle == MiniPlayerDesignStyle.COMPACT_GLASS) {
                    RoundedCornerShape(12.dp)
                } else {
                    CircleShape
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .aspectRatio(1f)
                        .graphicsLayer {
                            rotationZ = if (designStyle == MiniPlayerDesignStyle.COMPACT_GLASS) {
                                0f
                            } else {
                                coverMorphState?.vinylRotationDeg?.invoke() ?: 0f
                            }
                            alpha = if (coverMorphState?.isMorphActive() == true) 0f else 1f
                        }
                        .clip(artShape),
                ) {
                    val targetUrl = state.coverUrl.takeIf { it.isNotBlank() }
                    Crossfade(
                        targetState = targetUrl,
                        animationSpec = tween(320),
                        label = "NoctyraMiniCoverCrossfade",
                    ) { url ->
                        if (url == null) {
                            Image(
                                painter = painterResource(id = state.placeholderResId),
                                contentDescription = stringResource(R.string.mini_album_art),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            val request = remember(url) {
                                ImageRequest.Builder(context)
                                    .data(url)
                                    .size(96)
                                    .allowHardware(true)
                                    .memoryCacheKey("mini:$url")
                                    .diskCacheKey("mini:$url")
                                    .build()
                            }
                            AsyncImage(
                                model = request,
                                contentDescription = stringResource(R.string.mini_album_art),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                error = painterResource(id = state.placeholderResId),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                MarqueeText(
                    text = state.title,
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        shadow = SoftTextShadow,
                    ),
                    maxLines = 1,
                    isVisible = isVisible,
                )

                NoctyraMiniLyricsTicker(
                    activeLyricLine = activeLyricLine,
                    fallbackArtist = state.artist,
                    accentColor = vibrantAccent,
                    isVisible = isVisible,
                )
            }

            MiniPlayerButtons(
                state = state,
                onAction = onAction,
            )
        }
    }
}

/**
 * Mochy-inspired live synced lyrics ticker for the Noctyra Mini Player.
 * Smoothly cross-slides synced lyric lines with soft 18.dp edge feathering;
 * falls back to artist marquee when no synced lyric line is active.
 */
@Composable
internal fun NoctyraMiniLyricsTicker(
    activeLyricLine: String?,
    fallbackArtist: String,
    accentColor: Color,
    isVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    val edgeFadeWidthPx = with(LocalDensity.current) { 18.dp.toPx() }
    val displayLine = activeLyricLine?.takeIf { it.isNotBlank() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                if (size.width > edgeFadeWidthPx * 2.5f && displayLine != null) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0f to Color.Black,
                            1f to Color.Transparent,
                            startX = size.width - edgeFadeWidthPx,
                            endX = size.width,
                        ),
                        topLeft = Offset(size.width - edgeFadeWidthPx, 0f),
                        size = Size(edgeFadeWidthPx, size.height),
                        blendMode = BlendMode.DstIn,
                    )
                }
            },
    ) {
        if (displayLine != null) {
            AnimatedContent(
                targetState = displayLine,
                transitionSpec = {
                    (slideInVertically(
                        animationSpec = spring(
                            dampingRatio = 0.82f,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                        initialOffsetY = { it / 2 },
                    ) + fadeIn(tween(220))) togetherWith
                        (slideOutVertically(
                            animationSpec = tween(180),
                            targetOffsetY = { -it / 2 },
                        ) + fadeOut(tween(150)))
                },
                label = "NoctyraMiniLyricsTicker",
            ) { lyric ->
                Text(
                    text = "♪ $lyric",
                    style = TextStyle(
                        color = accentColor.copy(alpha = 0.95f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        shadow = SoftTextShadow,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            MarqueeText(
                text = fallbackArtist,
                style = TextStyle(
                    color = Color(0xE0FFFFFF),
                    fontSize = 12.sp,
                    shadow = SoftTextShadow,
                ),
                maxLines = 1,
                isVisible = isVisible,
            )
        }
    }
}

private fun findCurrentMiniLyric(
    entries: List<LyricsEntry>,
    positionMs: Long,
): String? {
    if (entries.isEmpty()) return null
    var lo = 0
    var hi = entries.lastIndex
    var best = -1
    while (lo <= hi) {
        val mid = (lo + hi) ushr 1
        if (entries[mid].time <= positionMs) {
            best = mid
            lo = mid + 1
        } else {
            hi = mid - 1
        }
    }
    if (best < 0) return null
    val entry = entries[best]
    if (entry.isInstrumental) return null
    val cleaned = entry.text.trim()
    return cleaned.takeIf { it.isNotEmpty() }
}
