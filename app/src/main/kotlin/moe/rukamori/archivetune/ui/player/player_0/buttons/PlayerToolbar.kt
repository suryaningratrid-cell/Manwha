/*
 * YumaPlayer (2026) | Original work by MuwMix / GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.player.player_0.buttons

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.MusicVideoMaxHeightKey
import moe.rukamori.archivetune.constants.MusicVideoModeEnabledKey
import moe.rukamori.archivetune.constants.NoctyraVisualizerType
import moe.rukamori.archivetune.constants.PlayerVisualizerTypeKey
import moe.rukamori.archivetune.ui.haptics.rememberYumaHaptics
import moe.rukamori.archivetune.ui.player.video.FullscreenCornersGlyph
import moe.rukamori.archivetune.ui.player.video.MusicVideoEngine
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.LocalArchiveTuneFontFamily
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

@Composable
fun PlayerToolbar(
    onCollapseClick: () -> Unit,
    onMoreClick: () -> Unit,
    onTimerBadgeClick: () -> Unit,
    modifier: Modifier = Modifier,
    state: PlayerUiState,
    onBackgroundStyleChanged: (Boolean) -> Unit,
    hasUpdate: Boolean = false,
    enabled: Boolean = true,
    colorScheme: ColorScheme = MaterialTheme.colorScheme,
    onAction: (PlayerAction) -> Unit = {},
) {
    val haptics = rememberYumaHaptics()

    val isImmersiveOrBlur = (state.isImmersiveEnabled || state.isBlurBackgroundEnabled) && !state.isLyricsVisible
    val buttonBackground = if (isImmersiveOrBlur) Color.Black.copy(alpha = 0.2f) else Color.Transparent
    val buttonBorderColor = if (isImmersiveOrBlur) Color.White.copy(alpha = 0.08f) else Color.Transparent

    val collapseInteractionSource = remember { MutableInteractionSource() }
    val collapsePressed by collapseInteractionSource.collectIsPressedAsState()
    val collapseScale by animateFloatAsState(
        targetValue = if (collapsePressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "CollapseButtonBounce"
    )

    val moreInteractionSource = remember { MutableInteractionSource() }
    val morePressed by moreInteractionSource.collectIsPressedAsState()
    val moreScale by animateFloatAsState(
        targetValue = if (morePressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "MoreButtonBounce"
    )

    val (videoModeEnabled, onVideoModeChange) = rememberPreference(MusicVideoModeEnabledKey, defaultValue = false)
    val (videoMaxHeight) = rememberPreference(MusicVideoMaxHeightKey, defaultValue = 720)
    val activeVideoRes by MusicVideoEngine.activeResolution.collectAsState()
    val (visualizerType, onVisualizerTypeChange) = rememberEnumPreference(
        PlayerVisualizerTypeKey,
        defaultValue = NoctyraVisualizerType.M3E_AND_FANCY,
    )
    var showDeckPicker by remember { mutableStateOf(false) }
    val toolbarContext = androidx.compose.ui.platform.LocalContext.current
    val floatingSnap by moe.rukamori.archivetune.floating.FloatingLyricsController.snapshot.collectAsState()
    moe.rukamori.archivetune.ui.player.player_0.decks.FullPlayerDeckPickerSheet(
        visible = showDeckPicker,
        onDismiss = { showDeckPicker = false },
    )
    val subtitle = state.queueTitle?.takeIf { it.isNotBlank() } ?: state.album?.takeIf { it.isNotBlank() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .padding(vertical = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = if (state.isImmersiveEnabled) 52.dp else 108.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Song | Video pill switcher (BitChord seamless audio <-> video toggle in ALL modes)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (state.isImmersiveEnabled) {
                                Color.Black.copy(alpha = 0.44f)
                            } else {
                                Color.White.copy(alpha = 0.10f)
                            }
                        )
                        .border(0.9.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val accentPill = Color(state.vibrantColor).copy(alpha = 0.44f)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (!videoModeEnabled) accentPill else Color.Transparent)
                            .clickable(enabled = enabled) {
                                haptics.click()
                                onVideoModeChange(false)
                            }
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.music_video_mode_song),
                            color = if (!videoModeEnabled) Color.White else Color.White.copy(alpha = 0.68f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = LocalArchiveTuneFontFamily.current,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (videoModeEnabled) accentPill else Color.Transparent)
                            .clickable(enabled = enabled) {
                                haptics.click()
                                onVideoModeChange(true)
                            }
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.music_video_mode_video),
                            color = if (videoModeEnabled) Color.White else Color.White.copy(alpha = 0.68f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = LocalArchiveTuneFontFamily.current,
                        )
                    }
                }

                // When Video Mode is active: Quality chip + Fullscreen button right in the top bar!
                if (videoModeEnabled) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.48f))
                            .border(0.9.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                            .clickable(enabled = enabled) {
                                haptics.click()
                                MusicVideoEngine.openQualitySheet()
                            }
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${activeVideoRes ?: videoMaxHeight}p",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = LocalArchiveTuneFontFamily.current,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(27.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.48f))
                            .border(0.9.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .clickable(enabled = enabled) {
                                haptics.click()
                                MusicVideoEngine.openFullscreen()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        FullscreenCornersGlyph(isExit = false, tint = Color.White, iconSize = 12.dp)
                    }
                }
            }

            if (!state.isImmersiveEnabled && subtitle != null) {
                val originRoute = state.queueOriginRoute?.takeIf { it.isNotBlank() }
                Text(
                    text = subtitle,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = LocalArchiveTuneFontFamily.current,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .graphicsLayer { alpha = 0.82f }
                        .then(
                            if (enabled && originRoute != null) {
                                Modifier.clickable {
                                    haptics.click()
                                    onAction(PlayerAction.OpenQueueOrigin(originRoute))
                                }
                            } else {
                                Modifier
                            }
                        )
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 0.dp, top = 0.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            if (!state.isImmersiveEnabled) {
                SleepTimerTopBadge(
                    state = state,
                    onClick = onTimerBadgeClick,
                    enabled = enabled,
                    colorScheme = colorScheme
                )
                Spacer(modifier = Modifier.width(4.dp))
            }

            // 1-Tap Mochy Floating Lyrics Pill Toggle
            val floatingActive = floatingSnap.userEnabled || floatingSnap.enabled
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (floatingActive) Color(state.vibrantColor).copy(alpha = 0.42f)
                        else if (state.isImmersiveEnabled) Color.Black.copy(alpha = 0.36f)
                        else buttonBackground,
                    )
                    .border(1.dp, if (floatingActive) Color.White.copy(alpha = 0.44f) else if (state.isImmersiveEnabled) Color.White.copy(alpha = 0.16f) else buttonBorderColor, CircleShape)
                    .then(
                        if (enabled) {
                            Modifier.clickable {
                                haptics.click()
                                moe.rukamori.archivetune.floating.FloatingLyricsController.toggleFloatingLyrics(toolbarContext)
                            }
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.lyrics),
                    contentDescription = "Floating Lyrics",
                    tint = if (floatingActive) Color.White else Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(16.dp),
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // 1-Tap Mochy "Sambungkan" (Connect Audio Output & Devices)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (state.isImmersiveEnabled) Color.Black.copy(alpha = 0.36f) else buttonBackground)
                    .border(1.dp, if (state.isImmersiveEnabled) Color.White.copy(alpha = 0.16f) else buttonBorderColor, CircleShape)
                    .then(
                        if (enabled) {
                            Modifier.clickable {
                                haptics.click()
                                moe.rukamori.archivetune.ui.screens.noctyra.MochyConnectController.openSheet(0)
                            }
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.link),
                    contentDescription = "Mochy Sambungkan",
                    tint = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(16.dp),
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Quick Now Playing Deck Style Switcher (22 Decks!)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (state.isImmersiveEnabled) Color.Black.copy(alpha = 0.36f) else buttonBackground)
                    .border(1.dp, if (state.isImmersiveEnabled) Color.White.copy(alpha = 0.16f) else buttonBorderColor, CircleShape)
                    .then(
                        if (enabled) {
                            Modifier.clickable {
                                haptics.click()
                                showDeckPicker = true
                            }
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.album),
                    contentDescription = "Now Playing Deck Style",
                    tint = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(16.dp),
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Quick Visualizer Cycle Button (N-Zik Visualizer styles)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (visualizerType != NoctyraVisualizerType.DISABLED) {
                            Color(state.vibrantColor).copy(alpha = 0.28f)
                        } else if (state.isImmersiveEnabled) {
                            Color.Black.copy(alpha = 0.36f)
                        } else {
                            buttonBackground
                        }
                    )
                    .border(1.dp, if (state.isImmersiveEnabled) Color.White.copy(alpha = 0.16f) else buttonBorderColor, CircleShape)
                    .then(
                        if (enabled) {
                            Modifier.clickable {
                                haptics.click()
                                val entries = NoctyraVisualizerType.entries
                                val nextIdx = (entries.indexOf(visualizerType) + 1) % entries.size
                                onVisualizerTypeChange(entries[nextIdx])
                            }
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.graphic_eq),
                    contentDescription = stringResource(R.string.noctyra_visualizer_title),
                    tint = if (visualizerType != NoctyraVisualizerType.DISABLED) {
                        Color.White
                    } else {
                        Color.White.copy(alpha = 0.60f)
                    },
                    modifier = Modifier.size(18.dp),
                )
            }

            if (!state.isImmersiveEnabled) {
                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = if (enabled) moreScale else 1f
                            scaleY = if (enabled) moreScale else 1f
                        }
                        .size(40.dp)
                        .clip(RoundedCornerShape(50))
                        .background(buttonBackground)
                        .border(1.dp, buttonBorderColor, RoundedCornerShape(50))
                        .then(
                            if (enabled) {
                                Modifier.clickable(
                                    interactionSource = moreInteractionSource,
                                    indication = null
                                ) {
                                    haptics.click()
                                    onMoreClick()
                                }
                            } else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(24.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_more),
                            contentDescription = stringResource(R.string.more_options),
                            modifier = Modifier
                                .size(20.dp)
                                .align(Alignment.Center)
                        )
                        if (hasUpdate) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .align(Alignment.TopEnd)
                                    .background(colorScheme.error, RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
        }

        if (!state.isImmersiveEnabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 0.dp, top = 0.dp)
                    .graphicsLayer {
                        scaleX = if (enabled) collapseScale else 1f
                        scaleY = if (enabled) collapseScale else 1f
                    }
                    .size(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(buttonBackground)
                    .border(1.dp, buttonBorderColor, RoundedCornerShape(50))
                    .then(
                        if (enabled) {
                            Modifier.clickable(
                                interactionSource = collapseInteractionSource,
                                indication = null
                            ) {
                                haptics.click()
                                onCollapseClick()
                            }
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_collapse),
                    contentDescription = stringResource(R.string.collapse_player),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SleepTimerTopBadge(
    state: PlayerUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colorScheme: ColorScheme = MaterialTheme.colorScheme
) {
    val totalSecs = state.sleepTimerRemainingSeconds
    if (totalSecs == null || totalSecs <= 0) return

    val text = remember(totalSecs) {
        val m = totalSecs / 60
        val s = totalSecs % 60
        "%02d:%02d".format(m, s)
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "BadgeBounce"
    )

    val badgeColor = Color(state.vibrantColor)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(
                if (enabled) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .background(badgeColor.copy(alpha = 0.15f))
                .border(1.dp, badgeColor.copy(alpha = 0.3f), CircleShape)
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_sleep_timer),
                contentDescription = null,
                tint = badgeColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                color = colorScheme.onSurface.copy(alpha = 0.9f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = LocalArchiveTuneFontFamily.current
            )
        }
    }
}