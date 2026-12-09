/*
 * Noctyra Music (2026)
 * Dedicated iOS 26 Apple Music-inspired "Liquid Glass Music" Full Now Playing Deck
 * (`Convx` / `MeloX` / `BeatWave` optical liquid glass aesthetic).
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.player.player_0.decks

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.flow.StateFlow
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.ui.haptics.rememberYumaHaptics
import moe.rukamori.archivetune.ui.player.player_0.PlayerInlineLyricsStrip
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.MeloSansFontFamily
import moe.rukamori.archivetune.ui.theme.MeloScrubberVisualStyle

@Composable
internal fun LiquidGlassMusicFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()

    val coverAccent by animateColorAsState(
        targetValue = run {
            val c = Color(state.vibrantColor)
            if (c.red + c.green + c.blue < 0.22f) Color(0xFF7CE8FF) else lerp(c, Color(0xFF7CE8FF), 0.28f)
        },
        animationSpec = tween(550),
        label = "LiquidGlassCoverAccent",
    )
    val deepMuted by animateColorAsState(
        targetValue = run {
            val c = Color(state.darkMutedColor)
            if (c.red + c.green + c.blue < 0.08f) Color(0xFF10203A) else c
        },
        animationSpec = tween(550),
        label = "LiquidGlassDeepMuted",
    )

    val infinite = rememberInfiniteTransition(label = "LiquidGlassDeckAura")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10_500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "LiquidGlassDeckPhase",
    )

    val codecLabel = remember(state.codecInfo) {
        state.codecInfo.takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT) ?: "LIQUID HI-RES"
    }

    val coverScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1f else 0.90f,
        animationSpec = spring(dampingRatio = 0.74f, stiffness = 320f),
        label = "LiquidGlassCoverScale",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050912)),
    ) {
        // 1. Deep Blurred Album Cover Wash + Refractive Prism Caustic Mesh
        if (state.coverUrl.isNotBlank()) {
            AsyncImage(
                model = state.coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.44f }
                    .blur(62.dp),
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .blur(48.dp),
        ) {
            val w = size.width
            val h = size.height
            val dx = cos(phase) * w * 0.09f
            val dy = sin(phase) * h * 0.06f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(coverAccent.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(w * 0.25f + dx, h * 0.22f + dy),
                    radius = w * 0.78f,
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.25f + dx, h * 0.22f + dy),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF7CE8FF).copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(w * 0.80f - dx, h * 0.34f - dy * 0.5f),
                    radius = w * 0.70f,
                ),
                radius = w * 0.70f,
                center = Offset(w * 0.80f - dx, h * 0.34f - dy * 0.5f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(deepMuted.copy(alpha = 0.52f), Color.Transparent),
                    center = Offset(w * 0.50f, h * 0.76f),
                    radius = w * 0.88f,
                ),
                radius = w * 0.88f,
                center = Offset(w * 0.50f, h * 0.76f),
            )
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF040812).copy(alpha = 0.28f),
                        Color(0xFF040812).copy(alpha = 0.56f),
                    ),
                ),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = 14.dp),
        ) {
            // Specular Glass Grabber Pill
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .width(40.dp)
                    .height(4.5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.42f)),
            )

            DeckQuickUtilityTopBar(
                eyebrow = "LIQUID GLASS MUSIC",
                subtitle = state.album ?: state.queueTitle,
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = Color.White,
                accentColor = coverAccent,
                fontFamily = MeloSansFontFamily,
            )

            Spacer(modifier = Modifier.weight(0.42f))

            // 2. Floating 3D Refractive Liquid Glass Cover Frame
            val artShape = RoundedCornerShape(28.dp)
            DeckArtworkOrVideoStage(
                videoModeEnabled = videoModeEnabled,
                coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                cornerRadius = 28.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .aspectRatio(1f)
                        .graphicsLayer {
                            scaleX = coverScale
                            scaleY = coverScale
                        }
                        .shadow(
                            elevation = 28.dp,
                            shape = artShape,
                            ambientColor = coverAccent.copy(alpha = 0.45f),
                            spotColor = coverAccent.copy(alpha = 0.55f),
                        )
                        .clip(artShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(
                            width = 1.2.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.68f),
                                    coverAccent.copy(alpha = 0.32f),
                                    Color.White.copy(alpha = 0.16f),
                                ),
                            ),
                            shape = artShape,
                        ),
                ) {
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    // Subtle top-edge optical glass reflection sheen
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.White.copy(alpha = 0.16f),
                                    0.22f to Color.Transparent,
                                    1.0f to Color.Black.copy(alpha = 0.14f),
                                ),
                            ),
                    )
                }
            }

            if (showInlineLyrics && !videoModeEnabled) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .padding(horizontal = 22.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(
                            width = 0.75.dp,
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.36f),
                                    coverAccent.copy(alpha = 0.24f),
                                ),
                            ),
                            shape = RoundedCornerShape(18.dp),
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    PlayerInlineLyricsStrip(
                        trackId = state.trackUrl,
                        playbackProgress = playbackProgress,
                        isPlaying = state.isPlaying,
                        lyricsSyncOffset = state.lyricsSyncOffset,
                        visible = showInlineLyrics,
                        onOpenLyrics = { onAction(PlayerAction.Lyrics) },
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.58f))

            // 3. Refractive Frosted Liquid Glass Control Dock (iOS 26 Apple Music Capsule)
            val dockShape = RoundedCornerShape(30.dp)
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clip(dockShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.15f),
                                Color(0xFF0D172B).copy(alpha = 0.58f),
                            ),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.58f),
                                coverAccent.copy(alpha = 0.26f),
                                Color.White.copy(alpha = 0.14f),
                            ),
                        ),
                        shape = dockShape,
                    )
                    .padding(horizontal = 18.dp, vertical = 18.dp),
            ) {
                // Title + Artist + Hi-Res Glass Badge + Like Crystal Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = state.title,
                            style = TextStyle(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.4).sp,
                                color = Color.White,
                                fontFamily = MeloSansFontFamily,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = state.artist,
                                style = TextStyle(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.74f),
                                    fontFamily = MeloSansFontFamily,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(coverAccent.copy(alpha = 0.20f))
                                    .border(0.7.dp, coverAccent.copy(alpha = 0.48f), CircleShape)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = codecLabel.take(14),
                                    style = TextStyle(
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp,
                                        color = Color.White,
                                        fontFamily = MeloSansFontFamily,
                                    ),
                                )
                            }
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.isLiked) Color(0xFFFF375F).copy(alpha = 0.28f)
                                else Color.White.copy(alpha = 0.12f),
                            )
                            .border(
                                width = 0.85.dp,
                                color = if (state.isLiked) Color(0xFFFF6482) else Color.White.copy(alpha = 0.32f),
                                shape = CircleShape,
                            )
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.ToggleLike)
                            },
                    ) {
                        Icon(
                            painter = painterResource(
                                if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border,
                            ),
                            contentDescription = "Like",
                            tint = if (state.isLiked) Color(0xFFFF4D73) else Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Fluid Glowing Crystal Scrubber
                MeloAuthenticScrubber(
                    progressMs = progressMs,
                    durationMs = state.durationMs,
                    isPlaying = state.isPlaying,
                    style = MeloScrubberVisualStyle.COVER_GLOW,
                    glowColor = coverAccent,
                    onSeek = onSeek,
                    onSeekStarted = onSeekStarted,
                )

                // Crystal Lens Transport Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    LiquidGlassCircleButton(
                        iconRes = R.drawable.skip_previous,
                        sizeDp = 52.dp,
                        iconSizeDp = 28.dp,
                        accent = coverAccent,
                        onClick = {
                            haptics.click()
                            onAction(PlayerAction.SkipPrevious)
                        },
                    )

                    // Center 74dp Refractive Crystal Play/Pause Lens
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(74.dp)
                            .shadow(16.dp, CircleShape, spotColor = coverAccent.copy(alpha = 0.55f))
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.92f),
                                        lerp(Color.White, coverAccent, 0.22f).copy(alpha = 0.84f),
                                    ),
                                ),
                            )
                            .border(1.2.dp, Color.White, CircleShape)
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.PlayPause)
                            },
                    ) {
                        Icon(
                            painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                            contentDescription = "Play/Pause",
                            tint = Color(0xFF060B16),
                            modifier = Modifier.size(32.dp),
                        )
                    }

                    LiquidGlassCircleButton(
                        iconRes = R.drawable.skip_next,
                        sizeDp = 52.dp,
                        iconSizeDp = 28.dp,
                        accent = coverAccent,
                        onClick = {
                            haptics.click()
                            onAction(PlayerAction.SkipNext)
                        },
                    )
                }

                // Bottom 4-Action Liquid Glass Capsule Row (Shuffle · Lyrics · Repeat · Queue)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val shuffleOn = state.shuffleState != "off"
                    val repeatOn = state.repeatState != "off"
                    LiquidGlassBottomPill(
                        iconRes = R.drawable.shuffle,
                        label = "Shuffle",
                        active = shuffleOn,
                        accent = coverAccent,
                        onClick = {
                            haptics.click()
                            onAction(PlayerAction.Shuffle)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    LiquidGlassBottomPill(
                        iconRes = R.drawable.lyrics,
                        label = "Lyrics",
                        active = false,
                        accent = coverAccent,
                        onClick = {
                            haptics.click()
                            onAction(PlayerAction.Lyrics)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    LiquidGlassBottomPill(
                        iconRes = if (state.repeatState == "one") R.drawable.ic_repeat_one else R.drawable.ic_repeat,
                        label = if (state.repeatState == "one") "One" else "Repeat",
                        active = repeatOn,
                        accent = coverAccent,
                        onClick = {
                            haptics.click()
                            onAction(PlayerAction.Repeat)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    LiquidGlassBottomPill(
                        iconRes = R.drawable.queue_music,
                        label = "Queue",
                        active = false,
                        accent = coverAccent,
                        onClick = {
                            haptics.click()
                            onOpenQueue()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassCircleButton(
    iconRes: Int,
    sizeDp: androidx.compose.ui.unit.Dp,
    iconSizeDp: androidx.compose.ui.unit.Dp,
    accent: Color,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.13f))
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.52f), accent.copy(alpha = 0.22f)),
                ),
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(iconSizeDp),
        )
    }
}

@Composable
private fun LiquidGlassBottomPill(
    iconRes: Int,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(
                if (active) accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.09f),
            )
            .border(
                width = 0.8.dp,
                color = if (active) lerp(accent, Color.White, 0.45f) else Color.White.copy(alpha = 0.22f),
                shape = CircleShape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = MeloSansFontFamily,
                    fontSize = 11.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                    color = Color.White.copy(alpha = if (active) 1f else 0.85f),
                ),
            )
        }
    }
}
