package moe.rukamori.archivetune.ui.player.player_0.decks

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.FullPlayerDeckStyle
import moe.rukamori.archivetune.constants.FullPlayerDeckStyleKey
import moe.rukamori.archivetune.constants.MusicVideoModeEnabledKey
import moe.rukamori.archivetune.constants.ShowInlineLyricsKey
import moe.rukamori.archivetune.ui.haptics.rememberYumaHaptics
import moe.rukamori.archivetune.ui.player.player_0.PlayerInlineLyricsStrip
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.player.player_0.sett.PlayerMenuScreen
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.ui.theme.LocalArchiveTuneFontFamily
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

/**
 * Resolves the active Full Now Playing Deck (`AUTO_THEME` maps automatically to the upstream
 * app's authentic Now Playing screen: FlaCore Turntable, Levyra Expressive, Mochy Flagship,
 * or Mochy iPod Classic!).
 */
fun resolveEffectiveFullPlayerDeck(
    selected: FullPlayerDeckStyle,
    themePreset: AppThemePreset,
): FullPlayerDeckStyle {
    if (selected != FullPlayerDeckStyle.AUTO_THEME) return selected
    return when {
        themePreset.isChordPlayMeloFusion -> FullPlayerDeckStyle.CHORDPLAY_MELO_FUSION
        themePreset == AppThemePreset.VINYL_CLASSIC_33 -> FullPlayerDeckStyle.FLACORE_TURNTABLE
        themePreset == AppThemePreset.VINYL_SL1200_CLUB -> FullPlayerDeckStyle.TECHNICS_SL1200_CLUB
        themePreset == AppThemePreset.VINYL_WALNUT_TUBE -> FullPlayerDeckStyle.WALNUT_TUBE_VINYL
        themePreset == AppThemePreset.VINYL_JACKET_SLEEVE -> FullPlayerDeckStyle.CHORDPLAY_JACKET_VINYL
        themePreset == AppThemePreset.VINYL_CRYSTAL_ACRYLIC -> FullPlayerDeckStyle.CRYSTAL_ACRYLIC_VINYL
        themePreset == AppThemePreset.VINYL_GOLD_MASTER -> FullPlayerDeckStyle.GOLD_MASTER_VINYL
        themePreset == AppThemePreset.VINYL_CYBER_SYNTH -> FullPlayerDeckStyle.CYBER_LASER_VINYL
        themePreset.isConvxFamily -> FullPlayerDeckStyle.CHORDPLAY_MELO_FUSION
        themePreset == AppThemePreset.AUDIOMIX_STUDIO_DARK ||
            themePreset == AppThemePreset.AUDIOMIX_STUDIO_LIGHT ||
            themePreset == AppThemePreset.AUDIOMIX_ANALOG_VU -> FullPlayerDeckStyle.BITCHORD_STUDIO
        themePreset == AppThemePreset.AUDIOMIX_CLUB_NEON ||
            themePreset == AppThemePreset.AUDIOMIX_ACID_RAVE -> FullPlayerDeckStyle.TECHNICS_SL1200_CLUB
        themePreset == AppThemePreset.AUDIOMIX_CINEMATIC_GOLD -> FullPlayerDeckStyle.WALNUT_TUBE_VINYL
        themePreset == AppThemePreset.AUDIOMIX_SYNTHWAVE_84 -> FullPlayerDeckStyle.CYBER_LASER_VINYL
        themePreset == AppThemePreset.AUDIOMIX_IN_FRAME_GLASS -> FullPlayerDeckStyle.LIQUID_GLASS_MUSIC
        themePreset.isLiquidGlassLook -> FullPlayerDeckStyle.LIQUID_GLASS_MUSIC
        themePreset.isMeloLook -> FullPlayerDeckStyle.MELO_STUDIO
        themePreset == AppThemePreset.BITCHORD -> FullPlayerDeckStyle.BITCHORD_STUDIO
        themePreset.isFlaCoreLook -> FullPlayerDeckStyle.FLACORE_TURNTABLE
        themePreset == AppThemePreset.LEVYRA_NOCTURNE -> FullPlayerDeckStyle.LEVYRA_NOCTURNE_78
        themePreset.isMochyIpodFamily -> FullPlayerDeckStyle.MOCHY_IPOD
        themePreset == AppThemePreset.MOCHY_BEDSIDE -> FullPlayerDeckStyle.MOCHY_BEDSIDE
        themePreset == AppThemePreset.MOCHY_TERMINAL -> FullPlayerDeckStyle.MOCHY_TERMINAL
        themePreset == AppThemePreset.MOCHY_PAPER -> FullPlayerDeckStyle.MOCHY_PAPER
        themePreset == AppThemePreset.MOCHY_OUTLINE -> FullPlayerDeckStyle.MOCHY_OUTLINE
        themePreset == AppThemePreset.MOCHY_MIXIT -> FullPlayerDeckStyle.MOCHY_MIXIT
        themePreset.isMochyFamily -> FullPlayerDeckStyle.MOCHY_FLAGSHIP
        themePreset.isLevyraFamily -> FullPlayerDeckStyle.LEVYRA_EXPRESSIVE
        themePreset == AppThemePreset.ZYX_POP -> FullPlayerDeckStyle.ZYX_NEO_POP
        themePreset.isZyxFamily -> FullPlayerDeckStyle.ZYX_LIQUID_GLASS
        else -> FullPlayerDeckStyle.NOCTYRA_DEFAULT
    }
}

private fun formatDeckDuration(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val m = totalSec / 60
    val s = totalSec % 60
    return "%02d:%02d".format(m, s)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullPlayerDeckPickerSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    val themePreset = LocalAppThemePreset.current
    val (selectedDeck, onSelectDeck) = rememberEnumPreference(
        FullPlayerDeckStyleKey,
        defaultValue = FullPlayerDeckStyle.AUTO_THEME,
    )
    val effective = resolveEffectiveFullPlayerDeck(selectedDeck, themePreset)
    val haptics = rememberYumaHaptics()
    val categories = remember {
        listOf("All") + FullPlayerDeckStyle.entries.map { it.family }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("All") }
    val filteredDecks = remember(selectedCategory) {
        if (selectedCategory == "All") FullPlayerDeckStyle.entries
        else FullPlayerDeckStyle.entries.filter { it.family == selectedCategory }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF12141C),
        contentColor = Color.White,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = "Now Playing Deck Gallery (${FullPlayerDeckStyle.entries.size} Decks)",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    fontFamily = LocalArchiveTuneFontFamily.current,
                ),
            )
            Text(
                text = "Switch full-screen Now Playing architecture live across ChordPlay×Melo, Vinyl LP, AudioMix, Mochy & Liquid Glass",
                style = TextStyle(
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.64f),
                ),
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            ) {
                items(categories, key = { it }) { cat ->
                    val active = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) Color.White else Color.White.copy(alpha = 0.08f))
                            .clickable {
                                haptics.click()
                                selectedCategory = cat
                            }
                            .padding(horizontal = 13.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (cat == "All") "All (${FullPlayerDeckStyle.entries.size})" else cat,
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.Black else Color.White.copy(alpha = 0.82f),
                            ),
                        )
                    }
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
            ) {
                items(filteredDecks, key = { it.name }) { option ->
                    val isSelected = option == selectedDeck
                    val badgeText = if (option == FullPlayerDeckStyle.AUTO_THEME) {
                        "Active: ${effective.label.substringBefore(" ·")}"
                    } else option.family
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                else Color.White.copy(alpha = 0.06f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.10f),
                                shape = RoundedCornerShape(16.dp),
                            )
                            .clickable {
                                haptics.click()
                                onSelectDeck(option)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = option.label,
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    ),
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.12f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = badgeText,
                                        style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.85f)),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = option.subtitle,
                                style = TextStyle(
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.62f),
                                ),
                            )
                        }
                        if (isSelected) {
                            Icon(
                                painter = painterResource(R.drawable.check),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun UpstreamFullPlayerDeckHost(
    deckStyle: FullPlayerDeckStyle,
    state: PlayerUiState,
    playbackProgress: StateFlow<Long>,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenSettingsMenu: (PlayerMenuScreen) -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progressMs by playbackProgress.collectAsState()
    val (showInlineLyrics) = rememberPreference(ShowInlineLyricsKey, defaultValue = true)
    val (videoModeEnabled, onVideoModeChange) = rememberPreference(MusicVideoModeEnabledKey, defaultValue = false)

    when (deckStyle) {
        FullPlayerDeckStyle.CHORDPLAY_MELO_FUSION -> ChordPlayMeloFusionFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.CHORDPLAY_JACKET_VINYL,
        FullPlayerDeckStyle.TECHNICS_SL1200_CLUB,
        FullPlayerDeckStyle.WALNUT_TUBE_VINYL,
        FullPlayerDeckStyle.CRYSTAL_ACRYLIC_VINYL,
        FullPlayerDeckStyle.GOLD_MASTER_VINYL,
        FullPlayerDeckStyle.CYBER_LASER_VINYL,
        -> VinylMasterTurntableFullDeck(
            deckVariant = deckStyle,
            state = state,
            progressMs = progressMs,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.FLACORE_TURNTABLE -> FlaCoreTurntableFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.LEVYRA_EXPRESSIVE -> LevyraExpressiveFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.MOCHY_FLAGSHIP -> MochyFlagshipFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.MOCHY_IPOD -> MochyIpodClassicFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.LIQUID_GLASS_MUSIC -> LiquidGlassMusicFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.MELO_STUDIO -> MeloStudioFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.BITCHORD_STUDIO -> BitChordStudioFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.LEVYRA_NOCTURNE_78 -> LevyraNocturne78FullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.MOCHY_POSTER -> MochyPosterFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.MOCHY_TIMELINE -> MochyTimelineFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.MOCHY_LYRICS_STAGE -> MochyLyricsStageFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.MOCHY_BEDSIDE -> MochyBedsideFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.MOCHY_BEDSIDE_TILES -> MochyBedsideTilesFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.MOCHY_TERMINAL -> MochyTerminalFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.MOCHY_PAPER -> MochyPaperFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.MOCHY_OUTLINE -> MochyOutlineFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.MOCHY_MIXIT -> MochyMixItFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.ZYX_LIQUID_GLASS -> ZyxLiquidGlassFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.ZYX_NEO_POP -> ZyxNeoPopFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.VALEN_ORBIT -> ValenOrbitFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        FullPlayerDeckStyle.RETRO_CASSETTE -> RetroCassetteFullDeck(
            state = state,
            progressMs = progressMs,
            playbackProgress = playbackProgress,
            showInlineLyrics = showInlineLyrics,
            videoModeEnabled = videoModeEnabled,
            onVideoModeChange = onVideoModeChange,
            onCollapseClick = onCollapseClick,
            onAction = onAction,
            onSeek = onSeek,
            onSeekStarted = onSeekStarted,
            onOpenMore = { onOpenSettingsMenu(PlayerMenuScreen.SETTINGS) },
            onOpenQueue = onOpenQueue,
            onOpenDeckPicker = onOpenDeckPicker,
            modifier = modifier,
        )

        else -> Unit
    }

    // For the 4 original decks (`FLACORE_TURNTABLE`, `LEVYRA_EXPRESSIVE`, `MOCHY_FLAGSHIP`, `MOCHY_IPOD`),
    // mount a docked inline Music Video stage + 1-tap `Layar Penuh` button whenever Video Mode is enabled!
    val isOriginalFourDeck = deckStyle == FullPlayerDeckStyle.FLACORE_TURNTABLE ||
        deckStyle == FullPlayerDeckStyle.LEVYRA_EXPRESSIVE ||
        deckStyle == FullPlayerDeckStyle.MOCHY_FLAGSHIP ||
        deckStyle == FullPlayerDeckStyle.MOCHY_IPOD
    if (isOriginalFourDeck && videoModeEnabled && state.trackUrl.isNotBlank()) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 66.dp, start = 18.dp, end = 18.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                DeckArtworkOrVideoStage(
                    videoModeEnabled = true,
                    coverUrl = state.coverUrl,
                    trackId = state.trackUrl,
                    title = state.title,
                    artist = state.artist,
                    cornerRadius = 18.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {}
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.72f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable { moe.rukamori.archivetune.ui.player.video.MusicVideoEngine.openFullscreen() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "Layar Penuh",
                            style = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.72f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .clickable { onVideoModeChange(false) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "Tutup Video",
                            style = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.85f)),
                        )
                    }
                }
            }
        }
    }

    // Live N-Zik Geometry & Audio Spectrum Visualizer across ALL 23 Now Playing Decks!
    val (visualizerType) = rememberEnumPreference(
        moe.rukamori.archivetune.constants.PlayerVisualizerTypeKey,
        defaultValue = moe.rukamori.archivetune.constants.NoctyraVisualizerType.M3E_AND_FANCY,
    )
    val hasM3eGeometry = visualizerType == moe.rukamori.archivetune.constants.NoctyraVisualizerType.M3E_GEOMETRY ||
        visualizerType == moe.rukamori.archivetune.constants.NoctyraVisualizerType.M3E_AND_FANCY
    val isStageVis = visualizerType != moe.rukamori.archivetune.constants.NoctyraVisualizerType.DISABLED &&
        visualizerType != moe.rukamori.archivetune.constants.NoctyraVisualizerType.CIRCULAR &&
        visualizerType != moe.rukamori.archivetune.constants.NoctyraVisualizerType.DOUBLESIDE_CIRCULAR
    val deckVisState = moe.rukamori.archivetune.ui.player.visualizer.rememberAudioVisualizerState(
        active = (hasM3eGeometry || isStageVis) && state.isPlaying,
    )
    val visVibrant = remember(state.vibrantColor) {
        val c = Color(state.vibrantColor)
        if (c.red + c.green + c.blue < 0.2f) Color(0xFF7CE8FF) else c
    }
    if (hasM3eGeometry) {
        moe.rukamori.archivetune.ui.player.visualizer.NzikAnimatedM3EBackground(
            vibrantColor = visVibrant,
            darkMutedColor = Color(state.darkMutedColor),
            gradientColor = Color(state.gradientColor),
            trackKey = state.trackUrl.ifEmpty { state.title },
            isPlaying = state.isPlaying,
            isVisible = true,
            visualizerState = deckVisState,
            alphaMultiplier = 0.34f,
            modifier = Modifier.fillMaxSize(),
        )
    }
    if (isStageVis && visualizerType != moe.rukamori.archivetune.constants.NoctyraVisualizerType.M3E_GEOMETRY) {
        moe.rukamori.archivetune.ui.player.visualizer.NoctyraVisualizerOverlay(
            type = visualizerType,
            visualizerState = deckVisState,
            accentColor = visVibrant,
            secondaryColor = Color(state.darkMutedColor),
            alphaMultiplier = 0.56f,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/* ============================================================================
 * 1. FLACORE 1:1 VINYL TURNTABLE NOW PLAYING DECK (`TycamiTech/FlaCore`)
 * ============================================================================ */

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FlaCoreTurntableFullDeck(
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
    val porcelainBgTop = Color(0xFFF6F7FB)
    val porcelainBgBottom = Color(0xFFE9ECF4)
    val inkPrimary = Color(0xFF171A24)
    val inkMuted = Color(0xFF727A8F)
    val flaOrange = Color(0xFFFF5722)
    val subtitle = state.album?.takeIf { it.isNotBlank() } ?: state.queueTitle?.takeIf { it.isNotBlank() } ?: "Audiophile Vinyl"

    // Continuous 14s vinyl rotation that freezes smoothly in place when paused
    var vinylAngleDeg by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(state.isPlaying) {
        if (!state.isPlaying) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (isActive) {
            val now = withFrameNanos { it }
            val dtSec = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.1f)
            lastNanos = now
            vinylAngleDeg = (vinylAngleDeg + dtSec * (360f / 14f)) % 360f
        }
    }

    val tonearmDeg by animateFloatAsState(
        targetValue = if (state.isPlaying) 16f else -22f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "FlaCoreTonearm",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(porcelainBgTop, porcelainBgBottom)))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            // Top Bar (`NOW PLAYING` + Album + Song|Video + Deck + More)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 18.dp, vertical = 6.dp),
            ) {
                FlaCoreNeumorphicIconButton(
                    iconRes = R.drawable.ic_collapse,
                    tint = inkPrimary,
                    onClick = {
                        haptics.click()
                        onCollapseClick()
                    },
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                ) {
                    Text(
                        text = "NOW PLAYING",
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.2.sp,
                            color = inkMuted,
                        ),
                    )
                    Text(
                        text = subtitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = inkPrimary.copy(alpha = 0.82f),
                        ),
                    )
                }

                FlaCoreNeumorphicIconButton(
                    iconRes = R.drawable.album,
                    tint = flaOrange,
                    onClick = onOpenDeckPicker,
                )
                Spacer(modifier = Modifier.width(8.dp))
                FlaCoreNeumorphicIconButton(
                    iconRes = R.drawable.ic_more,
                    tint = inkPrimary,
                    onClick = {
                        haptics.click()
                        onOpenMore()
                    },
                )
            }

            // Center Turntable Platter (`_VinylTurntableDeck`)
            BoxWithConstraints(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp, vertical = 4.dp),
            ) {
                val deckSize = minOf(maxWidth, maxHeight).coerceIn(210.dp, 336.dp)
                var swipeAccum by remember { mutableFloatStateOf(0f) }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(deckSize)
                        .shadow(22.dp, RoundedCornerShape(30.dp), spotColor = Color(0x331B2234))
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color.White, Color(0xFFF1F3F8)),
                                start = Offset.Zero,
                                end = Offset(900f, 900f),
                            )
                        )
                        .border(1.2.dp, Color.White, RoundedCornerShape(30.dp))
                        .pointerInput(state.trackUrl) {
                            detectHorizontalDragGestures(
                                onDragStart = { swipeAccum = 0f },
                                onDragEnd = {
                                    if (swipeAccum > 90f) onAction(PlayerAction.SkipPrevious)
                                    else if (swipeAccum < -90f) onAction(PlayerAction.SkipNext)
                                    swipeAccum = 0f
                                },
                                onHorizontalDrag = { _, dragAmount -> swipeAccum += dragAmount },
                            )
                        },
                ) {
                    // 4 subtle machined corner screws + recessed platter well
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val screwPad = 16.dp.toPx()
                        val screwR = 3.2.dp.toPx()
                        listOf(
                            Offset(screwPad, screwPad),
                            Offset(size.width - screwPad, screwPad),
                            Offset(screwPad, size.height - screwPad),
                            Offset(size.width - screwPad, size.height - screwPad),
                        ).forEach { pt ->
                            drawCircle(Color(0xFFD5D9E4), radius = screwR, center = pt)
                            drawCircle(Color(0xFF9EA5B8), radius = screwR, center = pt, style = Stroke(width = 0.8.dp.toPx()))
                        }
                        // Recessed platter well
                        val wellR = size.minDimension * 0.435f
                        drawCircle(Color(0xFFEAECEF), radius = wellR)
                        drawCircle(
                            Color(0xFFD4D8E3),
                            radius = wellR,
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                        // Strobe dots around rim
                        for (i in 0 until 36) {
                            val a = (i * 10f) * (PI.toFloat() / 180f)
                            val dotCenter = Offset(
                                center.x + cos(a) * (wellR - 4.dp.toPx()),
                                center.y + sin(a) * (wellR - 4.dp.toPx()),
                            )
                            drawCircle(Color(0xFFB7BECE), radius = 1.1.dp.toPx(), center = dotCenter)
                        }
                    }

                    // Rotating Grooved Vinyl Record + Circular Artwork Label
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize(0.82f)
                            .graphicsLayer { rotationZ = vinylAngleDeg },
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF232834), Color(0xFF13161E), Color(0xFF0B0D12)),
                                ),
                                radius = r,
                            )
                            // Anisotropic vinyl sheen wedges
                            drawArc(
                                brush = Brush.sweepGradient(
                                    0.0f to Color.Transparent,
                                    0.10f to Color.White.copy(alpha = 0.11f),
                                    0.20f to Color.Transparent,
                                    0.50f to Color.Transparent,
                                    0.60f to Color.White.copy(alpha = 0.09f),
                                    0.70f to Color.Transparent,
                                    1.0f to Color.Transparent,
                                ),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = true,
                            )
                            // Concentric vinyl micro-grooves
                            for (g in 1..8) {
                                val gr = r * (0.48f + g * 0.058f)
                                drawCircle(
                                    color = Color.White.copy(alpha = if (g % 2 == 0) 0.07f else 0.035f),
                                    radius = gr,
                                    style = Stroke(width = 0.9.dp.toPx()),
                                )
                            }
                        }

                        // Center Circular Artwork Label (`0.43f`)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize(0.43f)
                                .clip(CircleShape)
                                .background(Color(0xFF1F232E))
                                .border(2.dp, Color(0xFF2E3342), CircleShape),
                        ) {
                            AsyncImage(
                                model = state.coverUrl,
                                contentDescription = state.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            // Center silver spindle ring & hole
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE5E8F0))
                                    .border(1.dp, Color(0xFF9BA2B4), CircleShape),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF161922)),
                                )
                            }
                        }
                    }

                    // Top-Right Pivoting Tonearm (`_TonearmWidget`)
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0.84f, 0.17f)
                                rotationZ = tonearmDeg
                            },
                    ) {
                        val px = size.width * 0.84f
                        val py = size.height * 0.17f
                        // Pivot base
                        drawCircle(Color(0xFFDADEE8), radius = 17.dp.toPx(), center = Offset(px, py))
                        drawCircle(Color(0xFF2B303D), radius = 10.dp.toPx(), center = Offset(px, py))
                        // Counterweight above pivot
                        drawLine(
                            color = Color(0xFF8C94A8),
                            start = Offset(px, py - 18.dp.toPx()),
                            end = Offset(px, py),
                            strokeWidth = 5.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        // Main brushed-aluminum arm shaft
                        val elbow = Offset(px - 6.dp.toPx(), py + size.height * 0.46f)
                        drawLine(
                            color = Color(0xFF9EA6BA),
                            start = Offset(px, py),
                            end = elbow,
                            strokeWidth = 3.8.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        // Angled headshell + orange audiophile stylus tip
                        val headTip = Offset(elbow.x - 18.dp.toPx(), elbow.y + 22.dp.toPx())
                        drawLine(
                            color = Color(0xFF232834),
                            start = elbow,
                            end = headTip,
                            strokeWidth = 6.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(flaOrange, radius = 2.8.dp.toPx(), center = headTip)
                    }
                }
            }

            // Metadata + Heart Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.title,
                        maxLines = 1,
                        style = TextStyle(
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = inkPrimary,
                            fontFamily = LocalArchiveTuneFontFamily.current,
                        ),
                        modifier = Modifier.basicMarquee(),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.artist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = inkMuted,
                        ),
                        modifier = Modifier.clickable { onAction(PlayerAction.OpenArtist) },
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                FlaCoreNeumorphicIconButton(
                    iconRes = if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border,
                    tint = if (state.isLiked) Color(0xFFFF2D55) else inkMuted,
                    onClick = {
                        haptics.click()
                        onAction(PlayerAction.ToggleLike)
                    },
                )
            }

            // FlaCore 48-Bar `_WaveformSeekbar`
            FlaCoreWaveformSeekbar(
                trackKey = state.trackUrl.ifBlank { state.title },
                progressMs = progressMs,
                durationMs = state.durationMs,
                activeColor = flaOrange,
                inactiveColor = Color(0xFFD2D7E3),
                inkMuted = inkMuted,
                onSeekStarted = onSeekStarted,
                onSeek = onSeek,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 6.dp),
            )

            // Hi-Res Pill + Song/Video + Lyrics + Queue Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(flaOrange.copy(alpha = 0.12f))
                        .border(1.dp, flaOrange.copy(alpha = 0.35f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = state.codecInfo.takeIf { it.isNotBlank() } ?: "HI-RES · LOSSLESS",
                        maxLines = 1,
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = flaOrange,
                        ),
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, Color(0xFFDADEE8), CircleShape)
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.Lyrics)
                        }
                        .padding(horizontal = 12.dp, vertical = 4.5.dp),
                ) {
                    Text(
                        text = "Lyrics",
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = inkPrimary),
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, Color(0xFFDADEE8), CircleShape)
                        .clickable {
                            haptics.click()
                            onOpenQueue()
                        }
                        .padding(horizontal = 12.dp, vertical = 4.5.dp),
                ) {
                    Text(
                        text = "Queue",
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = inkPrimary),
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (videoModeEnabled) flaOrange else Color.White)
                        .border(1.dp, Color(0xFFDADEE8), CircleShape)
                        .clickable {
                            haptics.click()
                            onVideoModeChange(!videoModeEnabled)
                        }
                        .padding(horizontal = 11.dp, vertical = 4.5.dp),
                ) {
                    Text(
                        text = if (videoModeEnabled) "Song" else "Video",
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (videoModeEnabled) Color.White else inkPrimary,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Curved Convex White Neumorphic Playback Dock
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                ) {
                    val shuffleOn = state.shuffleState.equals("on", ignoreCase = true)
                    val repeatOn = !state.repeatState.equals("off", ignoreCase = true)

                    Icon(
                        painter = painterResource(R.drawable.shuffle),
                        contentDescription = "Shuffle",
                        tint = if (shuffleOn) flaOrange else inkMuted,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.Shuffle)
                            },
                    )

                    FlaCoreNeumorphicIconButton(
                        iconRes = R.drawable.skip_previous,
                        tint = inkPrimary,
                        size = 48.dp,
                        onClick = {
                            haptics.click()
                            onAction(PlayerAction.SkipPrevious)
                        },
                    )

                    // Center 66dp Obsidian Tactile Play/Pause
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(66.dp)
                            .shadow(12.dp, CircleShape, spotColor = Color(0x55171A24))
                            .clip(CircleShape)
                            .background(inkPrimary)
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.PlayPause)
                            },
                    ) {
                        Icon(
                            painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                            contentDescription = "Play/Pause",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                    }

                    FlaCoreNeumorphicIconButton(
                        iconRes = R.drawable.skip_next,
                        tint = inkPrimary,
                        size = 48.dp,
                        onClick = {
                            haptics.click()
                            onAction(PlayerAction.SkipNext)
                        },
                    )

                    Icon(
                        painter = painterResource(
                            if (state.repeatState.equals("one", ignoreCase = true)) R.drawable.ic_repeat_one
                            else R.drawable.ic_repeat
                        ),
                        contentDescription = "Repeat",
                        tint = if (repeatOn) flaOrange else inkMuted,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.Repeat)
                            },
                    )
                }
            }
        }
    }
}

@Composable
private fun FlaCoreNeumorphicIconButton(
    iconRes: Int,
    tint: Color,
    size: Dp = 40.dp,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .shadow(6.dp, CircleShape, spotColor = Color(0x24181E2E))
            .clip(CircleShape)
            .background(Color.White)
            .border(1.dp, Color(0xFFECEFF6), CircleShape)
            .clickable(onClick = onClick),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.48f),
        )
    }
}

@Composable
private fun FlaCoreWaveformSeekbar(
    trackKey: String,
    progressMs: Long,
    durationMs: Long,
    activeColor: Color,
    inactiveColor: Color,
    inkMuted: Color,
    onSeekStarted: () -> Unit,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val barCount = 48
    val amplitudes = remember(trackKey) {
        val seed = trackKey.hashCode()
        FloatArray(barCount) { i ->
            val h1 = abs(sin(i * 0.37f + (seed and 0xFF) * 0.05f))
            val h2 = abs(cos(i * 0.19f + ((seed shr 8) and 0xFF) * 0.04f))
            val arch = sin((i.toFloat() / (barCount - 1)) * PI.toFloat()).coerceAtLeast(0.28f)
            (0.22f + 0.78f * (h1 * 0.6f + h2 * 0.4f) * arch).coerceIn(0.20f, 1.0f)
        }
    }
    var dragFrac by remember { mutableStateOf<Float?>(null) }
    val safeDur = durationMs.coerceAtLeast(1L)
    val liveFrac = (progressMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f)
    val displayFrac = dragFrac ?: liveFrac

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .pointerInput(safeDur) {
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onSeekStarted()
                        onSeek(f * safeDur.toFloat())
                    }
                }
                .pointerInput(safeDur) {
                    detectDragGestures(
                        onDragStart = { start ->
                            onSeekStarted()
                            dragFrac = (start.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            dragFrac?.let { f -> onSeek(f * safeDur.toFloat()) }
                            dragFrac = null
                        },
                        onDragCancel = { dragFrac = null },
                        onDrag = { change, _ ->
                            change.consume()
                            dragFrac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        },
                    )
                },
        ) {
            val step = size.width / barCount
            val barW = (step * 0.56f).coerceAtLeast(2.dp.toPx())
            for (i in 0 until barCount) {
                val barFrac = i.toFloat() / (barCount - 1).coerceAtLeast(1)
                val h = size.height * amplitudes[i]
                val x = i * step + (step - barW) * 0.5f
                val y = (size.height - h) * 0.5f
                drawRoundRect(
                    color = if (barFrac <= displayFrac) activeColor else inactiveColor,
                    topLeft = Offset(x, y),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 3.dp),
        ) {
            Text(
                text = formatDeckDuration((displayFrac * safeDur).toLong()),
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = inkMuted,
                ),
            )
            Text(
                text = formatDeckDuration(durationMs),
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = inkMuted,
                ),
            )
        }
    }
}

/* ============================================================================
 * 2. LEVYRA 1:1 MATERIAL 3 EXPRESSIVE DECK (`LUC4N3X/Levyra-deepsound`)
 * ============================================================================ */

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LevyraExpressiveFullDeck(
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
    val rawVibrant = Color(state.vibrantColor)
    val accent by animateColorAsState(
        targetValue = lerp(rawVibrant, Color.White, 0.16f),
        animationSpec = tween(500),
        label = "LevyraAccent",
    )
    val deepTone by animateColorAsState(
        targetValue = lerp(Color(0xFF0A0C12), Color(state.gradientColor), 0.42f),
        animationSpec = tween(600),
        label = "LevyraDeepBg",
    )
    val coverScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1.0f else 0.94f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "LevyraCoverScale",
    )
    val playCornerDp by animateDpAsState(
        targetValue = if (state.isPlaying) 20.dp else 34.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "LevyraPlayCorner",
    )

    val waveInfinite = rememberInfiniteTransition(label = "LevyraWave")
    val wavePhase by waveInfinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "LevyraWavePhase",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        lerp(deepTone, accent, 0.22f),
                        deepTone,
                        Color(0xFF080A0F),
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
        ) {
            // Levyra Top Bar
            DeckSharedGlassTopBar(
                subtitle = state.queueTitle?.takeIf { it.isNotBlank() } ?: state.album ?: "Levyra Expressive",
                accent = accent,
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
            )

            // Breathing Squircle Cover Hero + Radial Aura
            BoxWithConstraints(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 6.dp),
            ) {
                val artSize = minOf(maxWidth, maxHeight).coerceIn(200.dp, 330.dp)
                var swipeX by remember { mutableFloatStateOf(0f) }

                Canvas(modifier = Modifier.size(artSize * 1.14f)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = if (state.isPlaying) 0.34f else 0.16f), Color.Transparent),
                        ),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(artSize)
                        .graphicsLayer {
                            scaleX = coverScale
                            scaleY = coverScale
                        }
                        .shadow(24.dp, RoundedCornerShape(32.dp), spotColor = accent.copy(alpha = 0.45f))
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color(0xFF171A24))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(32.dp))
                        .pointerInput(state.trackUrl) {
                            detectHorizontalDragGestures(
                                onDragStart = { swipeX = 0f },
                                onDragEnd = {
                                    if (swipeX > 90f) onAction(PlayerAction.SkipPrevious)
                                    else if (swipeX < -90f) onAction(PlayerAction.SkipNext)
                                    swipeX = 0f
                                },
                                onHorizontalDrag = { _, d -> swipeX += d },
                            )
                        },
                ) {
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Inline Synced Lyrics Strip
            PlayerInlineLyricsStrip(
                trackId = state.trackUrl,
                playbackProgress = playbackProgress,
                isPlaying = state.isPlaying,
                lyricsSyncOffset = state.lyricsSyncOffset,
                visible = showInlineLyrics,
                enabled = true,
                onOpenLyrics = { onAction(PlayerAction.Lyrics) },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Levyra Expressive Title + Artist + Squircle Like Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.title,
                        maxLines = 1,
                        style = TextStyle(
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontFamily = LocalArchiveTuneFontFamily.current,
                        ),
                        modifier = Modifier.basicMarquee(),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.artist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.72f),
                        ),
                        modifier = Modifier.clickable { onAction(PlayerAction.OpenArtist) },
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(if (state.isLiked) accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.10f))
                        .border(1.dp, if (state.isLiked) accent else Color.White.copy(alpha = 0.14f), RoundedCornerShape(15.dp))
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.ToggleLike)
                        },
                ) {
                    Icon(
                        painter = painterResource(if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border),
                        contentDescription = "Like",
                        tint = if (state.isLiked) accent else Color.White,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Levyra M3E Wavy Progress Bar
            LevyraWavyProgressBar(
                progressMs = progressMs,
                durationMs = state.durationMs,
                isPlaying = state.isPlaying,
                wavePhase = wavePhase,
                accent = accent,
                onSeekStarted = onSeekStarted,
                onSeek = onSeek,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Levyra Connected M3 Expressive Pill Transport
            val shuffleOn = state.shuffleState.equals("on", ignoreCase = true)
            val repeatOn = !state.repeatState.equals("off", ignoreCase = true)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (shuffleOn) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f))
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.Shuffle)
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.shuffle),
                        contentDescription = "Shuffle",
                        tint = if (shuffleOn) accent else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp),
                    )
                }

                // Connected Previous (`28dp` outer, `10dp` inner)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 62.dp, height = 58.dp)
                        .clip(RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp, topEnd = 10.dp, bottomEnd = 10.dp))
                        .background(Color.White.copy(alpha = 0.13f))
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.SkipPrevious)
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.skip_previous),
                        contentDescription = "Previous",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }

                // Center Expressive Morphing Squircle Play/Pause
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 88.dp, height = 66.dp)
                        .shadow(14.dp, RoundedCornerShape(playCornerDp), spotColor = accent.copy(alpha = 0.5f))
                        .clip(RoundedCornerShape(playCornerDp))
                        .background(accent)
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.PlayPause)
                        },
                ) {
                    Icon(
                        painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                        contentDescription = "Play/Pause",
                        tint = Color(0xFF090B10),
                        modifier = Modifier.size(32.dp),
                    )
                }

                // Connected Next (`10dp` inner, `28dp` outer)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 62.dp, height = 58.dp)
                        .clip(RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp, topEnd = 28.dp, bottomEnd = 28.dp))
                        .background(Color.White.copy(alpha = 0.13f))
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.SkipNext)
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.skip_next),
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (repeatOn) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f))
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.Repeat)
                        },
                ) {
                    Icon(
                        painter = painterResource(
                            if (state.repeatState.equals("one", ignoreCase = true)) R.drawable.ic_repeat_one
                            else R.drawable.ic_repeat
                        ),
                        contentDescription = "Repeat",
                        tint = if (repeatOn) accent else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Levyra Bottom Tonal Action Pills (`Lyrics` · `Audio` · `Queue`)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            ) {
                LevyraBottomTonalChip(
                    iconRes = R.drawable.lyrics,
                    label = "Lyrics",
                    accent = accent,
                    onClick = { onAction(PlayerAction.Lyrics) },
                    modifier = Modifier.weight(1f),
                )
                LevyraBottomTonalChip(
                    iconRes = R.drawable.equalizer,
                    label = "Audio",
                    accent = accent,
                    onClick = { onAction(PlayerAction.OpenEqualizer) },
                    modifier = Modifier.weight(1f),
                )
                LevyraBottomTonalChip(
                    iconRes = R.drawable.queue_music,
                    label = "Queue",
                    accent = accent,
                    onClick = onOpenQueue,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LevyraBottomTonalChip(
    iconRes: Int,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, Color.White.copy(alpha = 0.11f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White),
        )
    }
}

@Composable
private fun LevyraWavyProgressBar(
    progressMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    wavePhase: Float,
    accent: Color,
    onSeekStarted: () -> Unit,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeDur = durationMs.coerceAtLeast(1L)
    var dragFrac by remember { mutableStateOf<Float?>(null) }
    val liveFrac = (progressMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f)
    val frac = dragFrac ?: liveFrac
    val ampFactor by animateFloatAsState(
        targetValue = if (isPlaying && dragFrac == null) 1f else 0f,
        animationSpec = tween(320),
        label = "LevyraWaveAmp",
    )
    val wavePath = remember { Path() }

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .pointerInput(safeDur) {
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onSeekStarted()
                        onSeek(f * safeDur.toFloat())
                    }
                }
                .pointerInput(safeDur) {
                    detectDragGestures(
                        onDragStart = { start ->
                            onSeekStarted()
                            dragFrac = (start.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            dragFrac?.let { f -> onSeek(f * safeDur.toFloat()) }
                            dragFrac = null
                        },
                        onDragCancel = { dragFrac = null },
                        onDrag = { change, _ ->
                            change.consume()
                            dragFrac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        },
                    )
                },
        ) {
            val midY = size.height / 2f
            val activeEndX = size.width * frac
            val amp = 3.4.dp.toPx() * ampFactor
            val waveLen = 28.dp.toPx()

            // Inactive track
            if (activeEndX < size.width) {
                drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = Offset((activeEndX + 8.dp.toPx()).coerceAtMost(size.width), midY),
                    end = Offset(size.width, midY),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Active wavy track
            if (activeEndX > 2f) {
                wavePath.reset()
                var x = 0f
                val step = 3.dp.toPx()
                var first = true
                while (x <= activeEndX) {
                    val y = midY + sin((x / waveLen) * (2f * PI.toFloat()) - wavePhase) * amp
                    if (first) {
                        wavePath.moveTo(x, y)
                        first = false
                    } else {
                        wavePath.lineTo(x, y)
                    }
                    x += step
                }
                drawPath(
                    path = wavePath,
                    color = accent,
                    style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Vertical M3E Pill Thumb
            val thumbW = 5.5.dp.toPx()
            val thumbH = 20.dp.toPx()
            drawRoundRect(
                color = Color.White,
                topLeft = Offset((activeEndX - thumbW / 2f).coerceIn(0f, size.width - thumbW), midY - thumbH / 2f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbW / 2f, thumbW / 2f),
            )
        }

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = formatDeckDuration((frac * safeDur).toLong()),
                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.65f)),
            )
            Text(
                text = formatDeckDuration(durationMs),
                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.65f)),
            )
        }
    }
}

/* ============================================================================
 * 3. MOCHY 1:1 FLAGSHIP DECK (`realidkroo/Mochy-Music` `BottomSheetPlayer.kt`)
 * ============================================================================ */

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MochyFlagshipFullDeck(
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
    val vibrant = Color(state.vibrantColor)
    val grad = Color(state.gradientColor)
    val muted = Color(state.darkMutedColor)

    val artScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1.0f else 0.87f,
        animationSpec = spring(dampingRatio = 0.64f, stiffness = Spring.StiffnessMediumLow),
        label = "MochyFlagshipArtScale",
    )

    val safeDur = state.durationMs.coerceAtLeast(1L)
    var dragFrac by remember { mutableStateOf<Float?>(null) }
    val liveFrac = (progressMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f)
    val scrubFrac = dragFrac ?: liveFrac
    val scrubHeight by animateDpAsState(
        targetValue = if (dragFrac != null) 12.dp else 7.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "MochyScrubHeight",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        lerp(Color(0xFF141620), vibrant, 0.36f),
                        lerp(Color(0xFF0E1018), grad, 0.52f),
                        lerp(Color(0xFF08090E), muted, 0.38f),
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
        ) {
            // Subtle Apple-Music / Mochy frosted sheet grabber pill
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .size(width = 38.dp, height = 4.5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.32f)),
            )

            DeckSharedGlassTopBar(
                subtitle = state.album?.takeIf { it.isNotBlank() } ?: state.queueTitle ?: "Mochy Flagship",
                accent = lerp(vibrant, Color.White, 0.25f),
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
            )

            // Floating Mochy Artwork Card (`1.0f` playing <-> `0.87f` paused)
            BoxWithConstraints(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp),
            ) {
                val cardSize = minOf(maxWidth, maxHeight).coerceIn(200.dp, 332.dp)
                var swipeX by remember { mutableFloatStateOf(0f) }

                Box(
                    modifier = Modifier
                        .size(cardSize)
                        .graphicsLayer {
                            scaleX = artScale
                            scaleY = artScale
                        }
                        .shadow(
                            elevation = if (state.isPlaying) 30.dp else 10.dp,
                            shape = RoundedCornerShape(22.dp),
                            spotColor = vibrant.copy(alpha = 0.65f),
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF181A22))
                        .border(0.8.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(22.dp))
                        .pointerInput(state.trackUrl) {
                            detectHorizontalDragGestures(
                                onDragStart = { swipeX = 0f },
                                onDragEnd = {
                                    if (swipeX > 90f) onAction(PlayerAction.SkipPrevious)
                                    else if (swipeX < -90f) onAction(PlayerAction.SkipNext)
                                    swipeX = 0f
                                },
                                onHorizontalDrag = { _, d -> swipeX += d },
                            )
                        },
                ) {
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Inline Lyrics Strip
            PlayerInlineLyricsStrip(
                trackId = state.trackUrl,
                playbackProgress = playbackProgress,
                isPlaying = state.isPlaying,
                lyricsSyncOffset = state.lyricsSyncOffset,
                visible = showInlineLyrics,
                enabled = true,
                onOpenLyrics = { onAction(PlayerAction.Lyrics) },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Mochy Metadata + Frosted Circle Actions (`♥` + `⋯`)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.title,
                        maxLines = 1,
                        style = TextStyle(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = LocalArchiveTuneFontFamily.current,
                        ),
                        modifier = Modifier.basicMarquee(),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.artist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.68f),
                        ),
                        modifier = Modifier.clickable { onAction(PlayerAction.OpenArtist) },
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.ToggleLike)
                        },
                ) {
                    Icon(
                        painter = painterResource(if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border),
                        contentDescription = "Favorite",
                        tint = if (state.isLiked) Color(0xFFFF3B5C) else Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable {
                            haptics.click()
                            onOpenMore()
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more),
                        contentDescription = "More",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Mochy Expanding Luminous Capsule Scrubber
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .pointerInput(safeDur) {
                            detectTapGestures { offset ->
                                val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                onSeekStarted()
                                onSeek(f * safeDur.toFloat())
                            }
                        }
                        .pointerInput(safeDur) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    onSeekStarted()
                                    dragFrac = (start.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                },
                                onDragEnd = {
                                    dragFrac?.let { f -> onSeek(f * safeDur.toFloat()) }
                                    dragFrac = null
                                },
                                onDragCancel = { dragFrac = null },
                                onDrag = { change, _ ->
                                    change.consume()
                                    dragFrac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                },
                            )
                        },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(scrubHeight)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(scrubFrac.coerceIn(0.01f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = if (dragFrac != null) 1f else 0.90f)),
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = formatDeckDuration((scrubFrac * safeDur).toLong()),
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.58f)),
                    )
                    if (state.codecInfo.isNotBlank()) {
                        Text(
                            text = state.codecInfo,
                            maxLines = 1,
                            style = TextStyle(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.50f)),
                        )
                    }
                    Text(
                        text = "-${formatDeckDuration((safeDur - (scrubFrac * safeDur).toLong()).coerceAtLeast(0L))}",
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.58f)),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Mochy Optical-Scale Flagship Transport (`FlagshipTransport.kt`)
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_previous),
                    contentDescription = "Previous",
                    tint = Color.White,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.SkipPrevious)
                        }
                        .padding(3.dp),
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.PlayPause)
                        },
                ) {
                    Icon(
                        painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                        contentDescription = "Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp),
                    )
                }

                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = "Next",
                    tint = Color.White,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.SkipNext)
                        }
                        .padding(3.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Frosted Utility Row (`Lyrics`, `Shuffle`, `Repeat`, `Queue`)
            val shuffleOn = state.shuffleState.equals("on", ignoreCase = true)
            val repeatOn = !state.repeatState.equals("off", ignoreCase = true)
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.lyrics),
                    contentDescription = "Lyrics",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.Lyrics)
                        }
                        .padding(7.dp),
                )
                Icon(
                    painter = painterResource(R.drawable.shuffle),
                    contentDescription = "Shuffle",
                    tint = if (shuffleOn) Color.White else Color.White.copy(alpha = 0.45f),
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (shuffleOn) Color.White.copy(alpha = 0.16f) else Color.Transparent)
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.Shuffle)
                        }
                        .padding(8.dp),
                )
                Icon(
                    painter = painterResource(
                        if (state.repeatState.equals("one", ignoreCase = true)) R.drawable.ic_repeat_one
                        else R.drawable.ic_repeat
                    ),
                    contentDescription = "Repeat",
                    tint = if (repeatOn) Color.White else Color.White.copy(alpha = 0.45f),
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (repeatOn) Color.White.copy(alpha = 0.16f) else Color.Transparent)
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.Repeat)
                        }
                        .padding(8.dp),
                )
                Icon(
                    painter = painterResource(R.drawable.queue_music),
                    contentDescription = "Queue",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptics.click()
                            onOpenQueue()
                        }
                        .padding(7.dp),
                )
            }
        }
    }
}

/* ============================================================================
 * 4. MOCHY 1:1 IPOD CLASSIC 6TH-GEN CLICK-WHEEL DECK (`IpodNowPlaying.kt`)
 * ============================================================================ */

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MochyIpodClassicFullDeck(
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
    val themePreset = LocalAppThemePreset.current
    val isU2 = themePreset == AppThemePreset.MOCHY_IPOD_U2
    val isDarkBody = isU2 ||
        themePreset == AppThemePreset.MOCHY_IPOD_BLACK ||
        themePreset == AppThemePreset.MOCHY_IPOD_DARK
    val isDarkLcd = themePreset == AppThemePreset.MOCHY_IPOD_DARK

    val shellGradient = when {
        isU2 -> listOf(Color(0xFF26282E), Color(0xFF14161B), Color(0xFF0D0E12))
        isDarkBody -> listOf(Color(0xFF343840), Color(0xFF1E2127), Color(0xFF13151A))
        else -> listOf(Color(0xFFECEEF3), Color(0xFFD5DAE3), Color(0xFFBEC5D2))
    }
    val wheelColor = when {
        isU2 -> Color(0xFFD6222E)
        isDarkBody -> Color(0xFF15171C)
        else -> Color(0xFFF9FAFC)
    }
    val wheelLabelColor = when {
        isU2 || isDarkBody -> Color.White.copy(alpha = 0.88f)
        else -> Color(0xFF8C93A3)
    }
    val centerBtnGradient = when {
        isU2 || isDarkBody -> listOf(Color(0xFF2C3038), Color(0xFF1B1D23))
        else -> listOf(Color(0xFFE3E7EE), Color(0xFFC7CDD9))
    }
    val topChromeFg = if (isDarkBody) Color.White else Color(0xFF262A34)

    val safeDur = state.durationMs.coerceAtLeast(1L)
    var wheelPreviewMs by remember { mutableStateOf<Long?>(null) }
    val effectiveMs = wheelPreviewMs ?: progressMs
    val frac = (effectiveMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(shellGradient))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
        ) {
            // Subtle Top Anodized Edge Utility Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(top = 4.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_collapse),
                    contentDescription = "Collapse",
                    tint = topChromeFg,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(topChromeFg.copy(alpha = 0.10f))
                        .clickable {
                            haptics.click()
                            onCollapseClick()
                        }
                        .padding(8.dp),
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isU2) "iPod Special Edition" else "iPod Classic",
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = topChromeFg.copy(alpha = 0.72f),
                        ),
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(topChromeFg.copy(alpha = 0.12f))
                            .clickable { onVideoModeChange(!videoModeEnabled) }
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = if (videoModeEnabled) "Song" else "Video",
                            style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = topChromeFg),
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.album),
                        contentDescription = "Switch Deck",
                        tint = topChromeFg,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(topChromeFg.copy(alpha = 0.10f))
                            .clickable(onClick = onOpenDeckPicker)
                            .padding(8.dp),
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_more),
                        contentDescription = "More",
                        tint = topChromeFg,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(topChromeFg.copy(alpha = 0.10f))
                            .clickable {
                                haptics.click()
                                onOpenMore()
                            }
                            .padding(8.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Glossy Beveled iPod 2.5" Color LCD Screen
            val lcdBg = if (isDarkLcd) {
                listOf(Color(0xFF141820), Color(0xFF0D1016))
            } else {
                listOf(Color(0xFFFBFDFF), Color(0xFFE9EFF8))
            }
            val lcdInk = if (isDarkLcd) Color.White else Color(0xFF141923)
            val lcdMuted = if (isDarkLcd) Color.White.copy(alpha = 0.64f) else Color(0xFF596377)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.46f)
                    .shadow(10.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0A0C10))
                    .border(2.5.dp, Color(0xFF2B303A), RoundedCornerShape(16.dp))
                    .padding(5.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(11.dp))
                        .background(Brush.verticalGradient(lcdBg)),
                ) {
                    // Classic Apple Aqua Status Bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    if (isDarkLcd) listOf(Color(0xFF283040), Color(0xFF1A202B))
                                    else listOf(Color(0xFFE7EDF6), Color(0xFFC8D4E6))
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "Now Playing",
                            style = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = lcdInk),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (state.shuffleState.equals("on", ignoreCase = true)) {
                                Icon(
                                    painter = painterResource(R.drawable.shuffle),
                                    contentDescription = null,
                                    tint = Color(0xFF1E78EA),
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                            Text(
                                text = if (state.isPlaying) "▶" else "❚❚",
                                style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E78EA)),
                            )
                            // Classic green 3D iPod battery glyph
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 20.dp, height = 10.dp)
                                        .border(1.dp, lcdMuted, RoundedCornerShape(2.dp))
                                        .padding(1.5.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.82f)
                                            .fillMaxHeight()
                                            .background(Color(0xFF35C759)),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(width = 2.dp, height = 5.dp)
                                        .background(lcdMuted),
                                )
                            }
                        }
                    }

                    // Split Now Playing LCD Body: Square Cover + Track Info
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight(0.88f)
                                .aspectRatio(1f)
                                .shadow(6.dp, RoundedCornerShape(6.dp))
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF20242E))
                                .border(1.dp, Color.Black.copy(alpha = 0.18f), RoundedCornerShape(6.dp)),
                        ) {
                            AsyncImage(
                                model = state.coverUrl,
                                contentDescription = state.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        Column(
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = state.title,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = lcdInk,
                                ),
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = state.artist,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = lcdMuted,
                                ),
                                modifier = Modifier.clickable { onAction(PlayerAction.OpenArtist) },
                            )
                            state.album?.takeIf { it.isNotBlank() }?.let { alb ->
                                Text(
                                    text = alb,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(fontSize = 11.sp, color = lcdMuted.copy(alpha = 0.8f)),
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF1E78EA).copy(alpha = 0.14f))
                                        .clickable { onAction(PlayerAction.Lyrics) }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = "LYRICS",
                                        style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E78EA)),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF1E78EA).copy(alpha = 0.14f))
                                        .clickable(onClick = onOpenQueue)
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = "UP NEXT",
                                        style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E78EA)),
                                    )
                                }
                                Icon(
                                    painter = painterResource(if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border),
                                    contentDescription = "Like",
                                    tint = if (state.isLiked) Color(0xFFFF2D55) else lcdMuted,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onAction(PlayerAction.ToggleLike) },
                                )
                            }
                        }
                    }

                    // Glossy Aqua Blue 3D Progress Bar inside LCD
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    if (isDarkLcd) Color.White.copy(alpha = 0.14f) else Color(0xFFCFD8E6)
                                )
                                .border(0.8.dp, Color.Black.copy(alpha = 0.16f), RoundedCornerShape(5.dp))
                                .pointerInput(safeDur) {
                                    detectTapGestures { off ->
                                        val f = (off.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        onSeekStarted()
                                        onSeek(f * safeDur.toFloat())
                                    }
                                },
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(frac.coerceIn(0.01f, 1f))
                                    .fillMaxHeight()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF7CC2FF), Color(0xFF2982F2), Color(0xFF1565D8))
                                        )
                                    ),
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = formatDeckDuration(effectiveMs),
                                style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = lcdInk),
                            )
                            Text(
                                text = "-${formatDeckDuration((safeDur - effectiveMs).coerceAtLeast(0L))}",
                                style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = lcdInk),
                            )
                        }
                    }
                }
            }

            // Interactive Rotary Click-Wheel (`0.54f` lower chassis)
            BoxWithConstraints(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.54f),
            ) {
                val wheelDiameter = minOf(maxWidth, maxHeight).coerceIn(206.dp, 268.dp)
                val centerDiameter = wheelDiameter * 0.35f

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(wheelDiameter)
                        .shadow(12.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.28f))
                        .clip(CircleShape)
                        .background(wheelColor)
                        .border(1.5.dp, Color.Black.copy(alpha = 0.14f), CircleShape)
                        .pointerInput(safeDur, progressMs) {
                            awaitPointerEventScope {
                                while (true) {
                                    val down = awaitPointerEvent().changes.firstOrNull { it.pressed } ?: continue
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val outerR = minOf(size.width, size.height) / 2f
                                    val innerR = outerR * 0.36f
                                    val dist0 = hypot(down.position.x - cx, down.position.y - cy)
                                    if (dist0 < innerR || dist0 > outerR) continue

                                    var prevAngle = atan2(down.position.y - cy, down.position.x - cx)
                                    var accumRad = 0f
                                    var hasRotated = false
                                    var workingMs = progressMs
                                    val stepRad = (18.0 * PI / 180.0).toFloat()

                                    while (true) {
                                        val ev = awaitPointerEvent()
                                        val ch = ev.changes.firstOrNull() ?: break
                                        if (!ch.pressed) {
                                            if (hasRotated) {
                                                onSeek(workingMs.toFloat())
                                                wheelPreviewMs = null
                                            }
                                            break
                                        }
                                        val curAngle = atan2(ch.position.y - cy, ch.position.x - cx)
                                        var delta = curAngle - prevAngle
                                        if (delta > PI) delta -= (2.0 * PI).toFloat()
                                        if (delta < -PI) delta += (2.0 * PI).toFloat()
                                        prevAngle = curAngle
                                        accumRad += delta

                                        while (abs(accumRad) >= stepRad) {
                                            if (!hasRotated) {
                                                hasRotated = true
                                                onSeekStarted()
                                            }
                                            val dir = if (accumRad > 0f) 1 else -1
                                            accumRad -= dir * stepRad
                                            workingMs = (workingMs + dir * 4500L).coerceIn(0L, safeDur)
                                            wheelPreviewMs = workingMs
                                            haptics.click()
                                        }
                                        if (hasRotated) {
                                            ch.consume()
                                        }
                                    }
                                }
                            }
                        },
                ) {
                    // Top MENU -> Opens Full Lyrics
                    Text(
                        text = "MENU",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp,
                            color = wheelLabelColor,
                        ),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 18.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.Lyrics)
                            }
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    )

                    // Left Skip Previous
                    Icon(
                        painter = painterResource(R.drawable.skip_previous),
                        contentDescription = "Previous",
                        tint = wheelLabelColor,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 16.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.SkipPrevious)
                            }
                            .padding(4.dp),
                    )

                    // Right Skip Next
                    Icon(
                        painter = painterResource(R.drawable.skip_next),
                        contentDescription = "Next",
                        tint = wheelLabelColor,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 16.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.SkipNext)
                            }
                            .padding(4.dp),
                    )

                    // Bottom Play / Pause
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.PlayPause)
                            }
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.play),
                            contentDescription = null,
                            tint = wheelLabelColor,
                            modifier = Modifier.size(16.dp),
                        )
                        Icon(
                            painter = painterResource(R.drawable.pause),
                            contentDescription = "Play/Pause",
                            tint = wheelLabelColor,
                            modifier = Modifier.size(15.dp),
                        )
                    }

                    // Concave Metallic Center Select Button (Tap = Play/Pause, Long-Press = Queue)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(centerDiameter)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(centerBtnGradient))
                            .border(1.2.dp, Color.Black.copy(alpha = 0.20f), CircleShape)
                            .combinedClickable(
                                onClick = {
                                    haptics.click()
                                    onAction(PlayerAction.PlayPause)
                                },
                                onLongClick = {
                                    haptics.click()
                                    onOpenQueue()
                                },
                            ),
                    ) {}
                }
            }
        }
    }
}

/* ============================================================================
 * SHARED GLASS TOP BAR FOR DARK UPSTREAM DECKS (Levyra & Mochy Flagship)
 * ============================================================================ */

@Composable
private fun DeckSharedGlassTopBar(
    subtitle: String,
    accent: Color,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    onOpenMore: () -> Unit,
) {
    val haptics = rememberYumaHaptics()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(vertical = 4.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
                .clickable {
                    haptics.click()
                    onCollapseClick()
                },
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_collapse),
                contentDescription = stringResource(R.string.collapse_player),
                tint = Color.White,
                modifier = Modifier.size(19.dp),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                    .padding(2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (!videoModeEnabled) accent.copy(alpha = 0.36f) else Color.Transparent)
                        .clickable {
                            haptics.click()
                            onVideoModeChange(false)
                        }
                        .padding(horizontal = 11.dp, vertical = 3.5.dp),
                ) {
                    Text(
                        text = stringResource(R.string.music_video_mode_song),
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White),
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (videoModeEnabled) accent.copy(alpha = 0.36f) else Color.Transparent)
                        .clickable {
                            haptics.click()
                            onVideoModeChange(true)
                        }
                        .padding(horizontal = 11.dp, vertical = 3.5.dp),
                ) {
                    Text(
                        text = stringResource(R.string.music_video_mode_video),
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = if (videoModeEnabled) 1f else 0.72f)),
                    )
                }
            }

            Text(
                text = subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.78f),
                ),
                modifier = Modifier.padding(top = 2.dp),
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.22f))
                .border(0.8.dp, accent.copy(alpha = 0.45f), CircleShape)
                .clickable(onClick = onOpenDeckPicker),
        ) {
            Icon(
                painter = painterResource(R.drawable.album),
                contentDescription = "Deck Style",
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
                .clickable {
                    haptics.click()
                    onOpenMore()
                },
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_more),
                contentDescription = stringResource(R.string.more_options),
                tint = Color.White,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}
