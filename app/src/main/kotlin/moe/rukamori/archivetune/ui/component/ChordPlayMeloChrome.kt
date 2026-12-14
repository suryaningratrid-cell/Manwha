/*
 * Noctyra Music v1.16.0 (2026) — Full-App ChordPlay × Melo Fused UI Chrome
 * Shared across Home, TopBar, Library, Search, MiniPlayer, Lyrics & Queue so the
 * ChordPlay + Melo UI fusion spans 100% of the application (NOT just MiniPlayer!).
 * Licensed under GPL-3.0
 */

package moe.rukamori.archivetune.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.audiodsp.NoctyraLiveAudioDspBus
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.AppThemePresetKey
import moe.rukamori.archivetune.constants.FullPlayerDeckStyle
import moe.rukamori.archivetune.constants.FullPlayerDeckStyleKey
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyle
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyleKey
import moe.rukamori.archivetune.constants.MiniPlayerHeight
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.screens.noctyra.ChordPlayAurisHubController
import moe.rukamori.archivetune.ui.screens.noctyra.ConvxSeasonalFestivalStrip
import moe.rukamori.archivetune.ui.screens.noctyra.NoctyraFeatureSheetType
import moe.rukamori.archivetune.ui.screens.noctyra.PlayAlongChordLibrary
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.ui.theme.MeloDotMatrixFontFamily
import moe.rukamori.archivetune.utils.dataStore
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Shared ChordPlay Frosted Haze × Melo Neo-Brutal card surface modifier.
 */
@Composable
fun Modifier.chordPlayMeloSurface(
    cornerDp: Int = 20,
): Modifier {
    val preset = LocalAppThemePreset.current
    val shape = RoundedCornerShape(cornerDp.dp)
    return if (preset.isMeloBrutalLook) {
        val ink = MaterialTheme.colorScheme.onSurface
        this
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(2.dp, ink, RoundedCornerShape(12.dp))
    } else {
        this
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.78f))
            .border(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f), shape)
    }
}

// ============================================================================
// 1. HOME SCREEN: CHORDPLAY × MELO BENTO COMMAND DOCK & QUICK THEME RIBBON
// ============================================================================

@Composable
fun ChordPlayMeloHomeCommandDock(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preset = LocalAppThemePreset.current
    val dsp by NoctyraLiveAudioDspBus.state.collectAsState()
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    fun switchThemeInstant(next: AppThemePreset) {
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs[AppThemePresetKey] = next.name
                prefs[FullPlayerDeckStyleKey] = FullPlayerDeckStyle.AUTO_THEME.name
                prefs[MiniPlayerDesignStyleKey] = MiniPlayerDesignStyle.AUTO_THEME.name
            }
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        // Seasonal ConvX Celebration Banner (Halloween 🎃, Noel 🎄, Diwali 🪔, etc.)
        ConvxSeasonalFestivalStrip(
            preset = preset,
            onQuickSwitchTheme = { switchThemeInstant(it) },
        )

        // ChordPlay × Melo Studio Bento Card
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .chordPlayMeloSurface(22)
                .padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = preset.seasonalEmojiBadge ?: "✦",
                        fontSize = 15.sp,
                        color = primary,
                    )
                    Text(
                        text = "CHORDPLAY × MELO STUDIO",
                        fontFamily = MeloDotMatrixFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 0.8.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(primary.copy(alpha = 0.16f))
                        .clickable { ChordPlayAurisHubController.open(NoctyraFeatureSheetType.CHORDPLAY_IDENTITY_PASS) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text("🪪 Pass", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = primary)
                }
            }

            // Primary 2x2 Bento Tiles: Auris Flow ∞, Quad DJ Studio, Play-Along Chords, Auris Sing
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FusedActionTile(
                    emoji = "🌊",
                    title = "Auris Flow ∞",
                    subtitle = "Personal Mix",
                    accent = primary,
                    modifier = Modifier.weight(1f),
                ) {
                    ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_FLOW_MIX)
                }
                FusedActionTile(
                    emoji = "🎧",
                    title = "DJ Studio",
                    subtitle = "Simp×Auris×Chord",
                    accent = secondary,
                    modifier = Modifier.weight(1f),
                ) {
                    navController.navigate("dj_mix")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FusedActionTile(
                    emoji = "🎸",
                    title = "Play-Along",
                    subtitle = "Gitar & Piano",
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                ) {
                    ChordPlayAurisHubController.open(NoctyraFeatureSheetType.PLAY_ALONG_CHORDS)
                }
                FusedActionTile(
                    emoji = "🎤",
                    title = if (dsp.vocalSuppression > 0.2f) "Sing ON (${(dsp.vocalSuppression * 100).toInt()}%)" else "Auris Sing",
                    subtitle = "Karaoke DSP",
                    accent = if (dsp.vocalSuppression > 0.2f) Color(0xFFFA2D48) else primary,
                    modifier = Modifier.weight(1f),
                ) {
                    ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_SING_KARAOKE)
                }
            }

            // 1-Tap Quick Theme & Vinyl Showcase Ribbon
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                val featuredPresets = listOf(
                    AppThemePreset.CHORDPLAY_MELO_FUSION to "✦ ChordPlay×Melo",
                    AppThemePreset.MELO_NEO_BRUTAL_PAPER to "📄 Melo Brutal",
                    AppThemePreset.VINYL_SL1200_CLUB to "💿 Vinyl SL-1200",
                    AppThemePreset.VINYL_WALNUT_TUBE to "🪵 Vinyl Walnut",
                    AppThemePreset.VINYL_JACKET_SLEEVE to "💿 Vinyl Sleeve",
                    AppThemePreset.VINYL_GOLD_MASTER to "🏆 Vinyl 24K",
                    AppThemePreset.CONVX_HALLOWEEN to "🎃 ConvX Halloween",
                    AppThemePreset.CONVX_CHRISTMAS to "🎄 ConvX Noel",
                    AppThemePreset.CONVX_DIWALI to "🪔 ConvX Diwali",
                    AppThemePreset.AUDIOMIX_STUDIO_DARK to "🎚 AudioMix Pro",
                    AppThemePreset.AUDIOMIX_CLUB_NEON to "🎚 AudioMix Club",
                    AppThemePreset.AUDIOMIX_SYNTHWAVE_84 to "🎚 AudioMix 808",
                )
                featuredPresets.forEach { (targetPreset, label) ->
                    val active = preset == targetPreset
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (active) primary
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                            )
                            .border(
                                1.dp,
                                if (active) primary else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(50),
                            )
                            .clickable { switchThemeInstant(targetPreset) }
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FusedActionTile(
    emoji: String,
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val isBrutal = LocalAppThemePreset.current.isMeloBrutalLook
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .clip(RoundedCornerShape(if (isBrutal) 10.dp else 16.dp))
            .background(accent.copy(alpha = if (isBrutal) 0.22f else 0.14f))
            .border(
                if (isBrutal) 1.8.dp else 0.8.dp,
                if (isBrutal) MaterialTheme.colorScheme.onSurface else accent.copy(alpha = 0.36f),
                RoundedCornerShape(if (isBrutal) 10.dp else 16.dp),
            )
            .clickable { onClick() }
            .padding(horizontal = 11.dp, vertical = 9.dp),
    ) {
        Text(emoji, fontSize = 18.sp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// ============================================================================
// 2. LIBRARY & SEARCH: CHORDPLAY × MELO STUDIO STRIPS
// ============================================================================

@Composable
fun ChordPlayMeloLibraryHeaderStrip(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        CompactStudioChip("🌊 Auris Flow ∞", primary) {
            ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_FLOW_MIX)
        }
        CompactStudioChip("🎧 DJ Studio", MaterialTheme.colorScheme.secondary) {
            navController.navigate("dj_mix")
        }
        CompactStudioChip("🎸 Play-Along", MaterialTheme.colorScheme.tertiary) {
            ChordPlayAurisHubController.open(NoctyraFeatureSheetType.PLAY_ALONG_CHORDS)
        }
        CompactStudioChip("🔬 Lossless DAC", primary) {
            ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_FIDELITY_DAC)
        }
        CompactStudioChip("🪪 Listener Pass", MaterialTheme.colorScheme.secondary) {
            ChordPlayAurisHubController.open(NoctyraFeatureSheetType.CHORDPLAY_IDENTITY_PASS)
        }
    }
}

@Composable
private fun CompactStudioChip(
    label: String,
    accent: Color,
    onClick: () -> Unit,
) {
    val isBrutal = LocalAppThemePreset.current.isMeloBrutalLook
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(if (isBrutal) 8.dp else 50.dp))
            .background(accent.copy(alpha = 0.15f))
            .border(
                if (isBrutal) 1.5.dp else 0.8.dp,
                if (isBrutal) MaterialTheme.colorScheme.onSurface else accent.copy(alpha = 0.38f),
                RoundedCornerShape(if (isBrutal) 8.dp else 50.dp),
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

// ============================================================================
// 3. MINIPLAYER: CHORDPLAY × MELO FUSED DOCK & VINYL TURNTABLE PLATTER DOCK
// ============================================================================

@Composable
fun ChordPlayMeloFusionMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    progressMs: Long,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val preset = LocalAppThemePreset.current
    val isBrutal = preset.isMeloBrutalLook
    val accent = if (isBrutal) MaterialTheme.colorScheme.primary else Color(state.vibrantColor)
    val ink = MaterialTheme.colorScheme.onSurface
    val shape = RoundedCornerShape(if (isBrutal) 14.dp else 24.dp)

    val inf = rememberInfiniteTransition(label = "MiniFusionSpin")
    val spinDeg by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7200, easing = LinearEasing), RepeatMode.Restart),
        label = "Spin",
    )

    val activeChord = remember(state.title, state.artist, progressMs) {
        val prog = PlayAlongChordLibrary.progressionForSong(state.title, state.artist)
        val idx = PlayAlongChordLibrary.activeChordIndex(progressMs, state.title)
        prog[idx % prog.size]
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
            .then(swipeGestureModifier)
            .clip(shape)
            .background(
                if (isBrutal) MaterialTheme.colorScheme.surface
                else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
            )
            .border(
                if (isBrutal) 2.2.dp else 1.dp,
                if (isBrutal) ink else accent.copy(alpha = 0.35f),
                shape,
            )
            .clickable { onMediaAreaClick() },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            // Spinning Mini-Vinyl + Cover Center
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(46.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(Color(0xFF0E1016))
                    drawCircle(accent.copy(alpha = 0.45f), radius = size.minDimension * 0.47f, style = Stroke(1.2.dp.toPx()))
                }
                AsyncImage(
                    model = coverImageRequest ?: state.coverUrl,
                    contentDescription = state.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .rotate(if (isAudible) spinDeg else 0f)
                        .clip(CircleShape)
                        .border(1.2.dp, accent, CircleShape),
                )
            }

            Spacer(Modifier.width(10.dp))

            // Title + Live Chord Pill + Synced Lyric / Artist
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = state.title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accent.copy(alpha = 0.22f))
                            .clickable {
                                ChordPlayAurisHubController.open(NoctyraFeatureSheetType.PLAY_ALONG_CHORDS)
                            }
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = activeChord,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isBrutal) ink else accent,
                        )
                    }
                }
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    fontSize = 11.5.sp,
                    color = ink.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // ChordPlay × Melo Tactile Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(accent)
                        .clickable { onAction(PlayerAction.PlayPause) },
                ) {
                    Icon(
                        painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                        contentDescription = "Play/Pause",
                        tint = Color(0xFF0A0D14),
                        modifier = Modifier.size(18.dp),
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onAction(PlayerAction.SkipNext) },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.skip_next),
                        contentDescription = "Next",
                        tint = ink,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }

        // Melo Wavy / Glowing Bottom Progress Bar
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(4.dp),
        ) {
            val activeW = size.width * progressFraction.coerceIn(0f, 1f)
            drawLine(
                color = ink.copy(alpha = 0.12f),
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 2.5.dp.toPx(),
            )
            if (activeW > 1f) {
                val wavePath = Path().apply {
                    moveTo(0f, size.height / 2f)
                    var x = 0f
                    while (x <= activeW) {
                        val y = (size.height / 2f) + sin(x * 0.16f) * (if (isAudible) 1.4.dp.toPx() else 0f)
                        lineTo(x, y)
                        x += 4.dp.toPx()
                    }
                }
                drawPath(wavePath, color = accent, style = Stroke(width = 2.8.dp.toPx()))
            }
        }
    }
}

@Composable
fun VinylTurntableDockMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = MaterialTheme.colorScheme.primary
    val inf = rememberInfiniteTransition(label = "VinylDockSpin")
    val spinDeg by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5400, easing = LinearEasing), RepeatMode.Restart),
        label = "VinylSpin",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
            .then(swipeGestureModifier)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF14161D), Color(0xFF1E1916), Color(0xFF12141B)),
                ),
            )
            .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(22.dp))
            .clickable { onMediaAreaClick() },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
        ) {
            // Miniature SL-1200 grooved LP platter with strobe dots
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(50.dp)) {
                Canvas(modifier = Modifier.fillMaxSize().rotate(if (isAudible) spinDeg else 0f)) {
                    val r = size.minDimension / 2f
                    drawCircle(Color(0xFF0A0B0F), radius = r)
                    for (d in 0 until 24) {
                        val a = (d / 24f) * 2f * PI.toFloat()
                        drawCircle(
                            color = if (d % 2 == 0) accent else Color.White.copy(alpha = 0.35f),
                            radius = 1.1.dp.toPx(),
                            center = Offset(center.x + cos(a) * (r * 0.92f), center.y + sin(a) * (r * 0.92f)),
                        )
                    }
                    drawCircle(Color.White.copy(alpha = 0.12f), radius = r * 0.72f, style = Stroke(1.dp.toPx()))
                    drawCircle(accent, radius = r * 0.38f)
                }
                AsyncImage(
                    model = coverImageRequest ?: state.coverUrl,
                    contentDescription = state.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(if (isAudible) spinDeg else 0f)
                        .clip(CircleShape),
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: "33⅓ RPM · ${state.artist}",
                    fontSize = 11.sp,
                    color = accent.copy(alpha = 0.90f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent)
                    .clickable { onAction(PlayerAction.PlayPause) },
            ) {
                Icon(
                    painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                    contentDescription = "Play/Pause",
                    tint = Color(0xFF090B10),
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(4.dp))
            Icon(
                painter = painterResource(R.drawable.skip_next),
                contentDescription = "Next",
                tint = Color.White,
                modifier = Modifier
                    .size(22.dp)
                    .clickable { onAction(PlayerAction.SkipNext) },
            )
        }

        // Groove progress bar along bottom edge
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                .height(3.dp)
                .background(accent),
        )
    }
}
