/*
 * Noctyra Music v1.16.0 (2026)
 * 1. ChordPlay × Melo Full-App Fused Now Playing Studio (`ChordPlayMeloFusionFullDeck`)
 * 2. Complete Multi-Variant Vinyl / Piringan Hitam Turntable Physics Suite (`VinylMasterTurntableFullDeck`)
 *    - ChordPlay Jacket Slide-Out LP (`ChordPlayVinylRecord.kt`)
 *    - Technics SL-1200 MK2 Direct-Drive DJ Platter (Red Strobe Ring, J-Arm Gimbal Physics, 33/45/78 RPM, Finger Scratch)
 *    - Vintage Walnut Wood Plinth & Glowing 300B Vacuum Tube Hi-Fi
 *    - Crystal Clear / Colored Acrylic Wax LP
 *    - 24K Gold Audiophile Master Pressing LP
 *    - Cyberpunk Neon Optical Laser Turntable
 * Licensed under GPL-3.0
 */

package moe.rukamori.archivetune.ui.player.player_0.decks

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import coil3.compose.AsyncImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.audiodsp.NoctyraLiveAudioDspBus
import moe.rukamori.archivetune.constants.ArtistSignatureWatermarkKey
import moe.rukamori.archivetune.constants.FullPlayerDeckStyle
import moe.rukamori.archivetune.constants.FullPlayerDeckStyleKey
import moe.rukamori.archivetune.constants.PlayAlongInlineEnabledKey
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.screens.noctyra.ArtistSignatureWatermark
import moe.rukamori.archivetune.ui.screens.noctyra.ChordPlayAurisHubController
import moe.rukamori.archivetune.ui.screens.noctyra.HideAiMusicDetector
import moe.rukamori.archivetune.ui.screens.noctyra.NoctyraFeatureSheetType
import moe.rukamori.archivetune.ui.screens.noctyra.PlayAlongInlineChordStrip
import moe.rukamori.archivetune.ui.screens.noctyra.inspectHardwareAudioRoute
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.ui.theme.MeloDotMatrixFontFamily
import moe.rukamori.archivetune.utils.dataStore
import moe.rukamori.archivetune.utils.rememberPreference
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private fun formatVinylTime(ms: Long): String {
    val sec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    return "%d:%02d".format(sec / 60, sec % 60)
}

// ============================================================================
// 1. CHORDPLAY × MELO FULL-APP FUSED NOW PLAYING STUDIO DECK
// ============================================================================

@Composable
internal fun ChordPlayMeloFusionFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val preset = LocalAppThemePreset.current
    val isBrutal = preset.isMeloBrutalLook
    val accent = if (isBrutal) MaterialTheme.colorScheme.primary else Color(state.vibrantColor)
    val bgTop = if (isBrutal) MaterialTheme.colorScheme.background else Color(state.gradientColor)
    val bgBottom = if (isBrutal) MaterialTheme.colorScheme.surface else Color(0xFF06080E)
    val inkColor = if (isBrutal) MaterialTheme.colorScheme.onSurface else Color.White

    var showJacketVinyl by remember { mutableStateOf(true) }
    val (showSignature) = rememberPreference(ArtistSignatureWatermarkKey, true)
    val (showChordsInline) = rememberPreference(PlayAlongInlineEnabledKey, true)
    val dsp by NoctyraLiveAudioDspBus.state.collectAsState()
    val dacInfo = remember(context) { inspectHardwareAudioRoute(context) }

    // Continuous 33⅓ RPM spin angle when Jacket Vinyl mode is active
    var spinDeg by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(state.isPlaying, showJacketVinyl) {
        if (!state.isPlaying || !showJacketVinyl) return@LaunchedEffect
        var lastNs = withFrameNanos { it }
        while (true) {
            val nowNs = withFrameNanos { it }
            val dtSec = ((nowNs - lastNs).coerceAtLeast(0L)) / 1_000_000_000f
            lastNs = nowNs
            spinDeg = (spinDeg + dtSec * 55.4f) % 360f
        }
    }

    val duration = state.durationMs.coerceAtLeast(1L)
    val progressFraction = (progressMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    val activeLyric = remember(state.lyricsList, state.currentLineIndex) {
        state.lyricsList.getOrNull(state.currentLineIndex)?.text?.takeIf { it.isNotBlank() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isBrutal) Brush.verticalGradient(listOf(bgTop, bgTop))
                else Brush.verticalGradient(listOf(bgTop.copy(alpha = 0.92f), Color(0xFF0B0F1A), bgBottom)),
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize(),
        ) {
            // --- TOP FROSTED / BRUTAL LIVING HEADER ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                FusionPillButton(
                    text = "⌄",
                    isBrutal = isBrutal,
                    inkColor = inkColor,
                    onClick = onCollapseClick,
                )
                Spacer(Modifier.width(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (isBrutal) MaterialTheme.colorScheme.surface else Color.White.copy(alpha = 0.08f))
                        .border(
                            if (isBrutal) 2.dp else 0.8.dp,
                            if (isBrutal) inkColor else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(50),
                        )
                        .padding(4.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(if (!showJacketVinyl) accent else Color.Transparent)
                            .clickable { showJacketVinyl = false }
                            .padding(vertical = 5.dp),
                    ) {
                        Text(
                            text = "Sampul",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!showJacketVinyl) Color(0xFF0A0D14) else inkColor,
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(if (showJacketVinyl) accent else Color.Transparent)
                            .clickable { showJacketVinyl = true }
                            .padding(vertical = 5.dp),
                    ) {
                        Text(
                            text = "💿 Vinyl LP",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (showJacketVinyl) Color(0xFF0A0D14) else inkColor,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                FusionPillButton(
                    text = "🎛 Dek",
                    isBrutal = isBrutal,
                    inkColor = inkColor,
                    onClick = onOpenDeckPicker,
                )
                Spacer(Modifier.width(6.dp))
                FusionPillButton(
                    text = "⋯",
                    isBrutal = isBrutal,
                    inkColor = inkColor,
                    onClick = onOpenMore,
                )
            }

            // --- ARTWORK / CHORDPLAY SLEEVE SLIDE-OUT VINYL STAGE ---
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp),
            ) {
                if (showJacketVinyl) {
                    ChordPlaySleeveSlideVinylArtwork(
                        coverUrl = state.coverUrl,
                        spinDeg = spinDeg,
                        accent = accent,
                        isBrutal = isBrutal,
                        inkColor = inkColor,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(258.dp)
                            .shadow(if (isBrutal) 0.dp else 24.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(if (isBrutal) 14.dp else 24.dp))
                            .border(
                                if (isBrutal) 2.5.dp else 1.dp,
                                if (isBrutal) inkColor else Color.White.copy(alpha = 0.18f),
                                RoundedCornerShape(if (isBrutal) 14.dp else 24.dp),
                            ),
                    ) {
                        AsyncImage(
                            model = state.coverUrl,
                            contentDescription = state.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                if (showSignature) {
                    ArtistSignatureWatermark(
                        artistName = state.artist,
                        accentColor = accent,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 12.dp, bottom = 6.dp),
                    )
                }

                if (HideAiMusicDetector.isLikelyAiTrack(state.title, state.artist)) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFEF4444))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text("⚠ AI Track", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
            }

            // --- TITLE, ARTIST, LIKE & AURIS HONEST PCM BADGE ---
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = if (preset == moe.rukamori.archivetune.constants.AppThemePreset.MELO) MeloDotMatrixFontFamily else FontFamily.Default,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = inkColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = state.artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = inkColor.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    FusionPillButton(
                        text = if (state.isLiked) "♥" else "♡",
                        isBrutal = isBrutal,
                        inkColor = if (state.isLiked) Color(0xFFFA2D48) else inkColor,
                        onClick = { onAction(PlayerAction.ToggleLike) },
                    )
                }

                // Auris Honest PCM Fidelity + Live Synced Lyric Line
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(accent.copy(alpha = 0.18f))
                            .border(0.8.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .clickable { ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_FIDELITY_DAC) }
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "✦ ${dacInfo.honestPcmKbps} kbps PCM · ${dacInfo.bitDepthLabel}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isBrutal) inkColor else accent,
                        )
                    }
                    if (showInlineLyrics && activeLyric != null) {
                        Text(
                            text = "♪ $activeLyric",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = inkColor.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onAction(PlayerAction.ToggleLyrics) },
                        )
                    }
                }

                // Live ChordPlay Play-Along Guitar Chord + Auris Sing Strip!
                if (showChordsInline) {
                    PlayAlongInlineChordStrip(
                        title = state.title,
                        artist = state.artist,
                        progressMs = progressMs,
                        accentColor = accent,
                        onExpandSheet = {
                            ChordPlayAurisHubController.open(NoctyraFeatureSheetType.PLAY_ALONG_CHORDS)
                        },
                    )
                }
            }

            // --- MELO GLOWING SWELL SCRUBBER ---
            Column {
                Slider(
                    value = progressFraction,
                    onValueChange = { frac ->
                        onSeekStarted()
                        onSeek(frac)
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = inkColor.copy(alpha = 0.18f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().offset(y = (-6).dp),
                ) {
                    Text(formatVinylTime(progressMs), fontSize = 11.sp, color = inkColor.copy(alpha = 0.65f))
                    if (abs(dsp.manualFilterKnob) > 0.04f || dsp.vocalSuppression > 0.1f) {
                        Text(
                            text = buildString {
                                if (dsp.vocalSuppression > 0.1f) append("🎤 Sing ${(dsp.vocalSuppression * 100).toInt()}% ")
                                if (abs(dsp.manualFilterKnob) > 0.04f) append("🎛 Filter ")
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                        )
                    }
                    Text(formatVinylTime(duration), fontSize = 11.sp, color = inkColor.copy(alpha = 0.65f))
                }
            }

            // --- CHORDPLAY SPRING TRANSPORT DECK ---
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    painter = painterResource(R.drawable.shuffle),
                    contentDescription = "Shuffle",
                    tint = if (state.shuffleState != "off") accent else inkColor.copy(alpha = 0.65f),
                    modifier = Modifier
                        .size(22.dp)
                        .clickable { onAction(PlayerAction.Shuffle) },
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(inkColor.copy(alpha = 0.10f))
                        .clickable { onAction(PlayerAction.SkipPrevious) },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.skip_previous),
                        contentDescription = "Previous",
                        tint = inkColor,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(if (isBrutal) 18.dp else 36.dp))
                        .background(accent)
                        .border(
                            if (isBrutal) 2.5.dp else 0.dp,
                            if (isBrutal) inkColor else Color.Transparent,
                            RoundedCornerShape(if (isBrutal) 18.dp else 36.dp),
                        )
                        .clickable { onAction(PlayerAction.PlayPause) },
                ) {
                    Icon(
                        painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                        contentDescription = "Play/Pause",
                        tint = Color(0xFF0A0D14),
                        modifier = Modifier.size(32.dp),
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(inkColor.copy(alpha = 0.10f))
                        .clickable { onAction(PlayerAction.SkipNext) },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.skip_next),
                        contentDescription = "Next",
                        tint = inkColor,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_repeat),
                    contentDescription = "Repeat",
                    tint = if (state.repeatState != "off") accent else inkColor.copy(alpha = 0.65f),
                    modifier = Modifier
                        .size(22.dp)
                        .clickable { onAction(PlayerAction.Repeat) },
                )
            }

            // --- MELO `PlayerInternalNavigationBar` 5-PILL STUDIO DOCK ---
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (isBrutal) MaterialTheme.colorScheme.surface else Color.White.copy(alpha = 0.08f))
                    .border(
                        if (isBrutal) 2.dp else 0.8.dp,
                        if (isBrutal) inkColor else Color.White.copy(alpha = 0.14f),
                        RoundedCornerShape(22.dp),
                    )
                    .padding(horizontal = 8.dp, vertical = 7.dp),
            ) {
                BottomStudioActionPill("Lirik", Modifier.weight(1f), inkColor) {
                    onAction(PlayerAction.ToggleLyrics)
                }
                BottomStudioActionPill("🎸 Chords", Modifier.weight(1f), inkColor) {
                    ChordPlayAurisHubController.open(NoctyraFeatureSheetType.PLAY_ALONG_CHORDS)
                }
                BottomStudioActionPill("🎤 Sing", Modifier.weight(1f), if (dsp.vocalSuppression > 0.2f) accent else inkColor) {
                    ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_SING_KARAOKE)
                }
                BottomStudioActionPill("🌊 Flow", Modifier.weight(1f), inkColor) {
                    ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_FLOW_MIX)
                }
                BottomStudioActionPill("Antrean", Modifier.weight(1f), inkColor) {
                    onOpenQueue()
                }
            }
        }
    }
}

@Composable
private fun FusionPillButton(
    text: String,
    isBrutal: Boolean,
    inkColor: Color,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (isBrutal) MaterialTheme.colorScheme.surface else Color.White.copy(alpha = 0.10f))
            .border(
                if (isBrutal) 2.dp else 0.8.dp,
                if (isBrutal) inkColor else Color.White.copy(alpha = 0.16f),
                RoundedCornerShape(50),
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = inkColor)
    }
}

@Composable
private fun BottomStudioActionPill(
    label: String,
    modifier: Modifier,
    color: Color,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 5.dp),
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Authentic `code4nigel/ChordPlay` `ChordPlayVinylRecord.kt`:
 * Album jacket sleeve on the left with realistic grooved 33⅓ LP protruding out on the right!
 */
@Composable
private fun ChordPlaySleeveSlideVinylArtwork(
    coverUrl: String,
    spinDeg: Float,
    accent: Color,
    isBrutal: Boolean,
    inkColor: Color,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
    ) {
        // Protruding 33⅓ LP disc on the right
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .offset(x = 58.dp)
                .size(226.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxSize().rotate(spinDeg)) {
                val r = size.minDimension / 2f
                val c = center
                drawCircle(Color(0xFF0E0F13), radius = r, center = c)
                // Concentric micro-grooves
                for (i in 1..16) {
                    val gr = r * (0.40f + i * 0.035f)
                    drawCircle(
                        color = Color.White.copy(alpha = if (i % 3 == 0) 0.11f else 0.05f),
                        radius = gr,
                        center = c,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
                // Anisotropic specular sheen wedge
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.16f),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                    ),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = true,
                )
                drawCircle(accent, radius = r * 0.34f, center = c)
            }
            AsyncImage(
                model = coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(76.dp)
                    .rotate(spinDeg)
                    .clip(CircleShape)
                    .border(2.dp, accent, CircleShape),
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0B0D12))
                    .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape),
            )
        }

        // Matte Album Sleeve Jacket on the left overlapping the vinyl
        Box(
            modifier = Modifier
                .offset(x = (-44).dp)
                .size(232.dp)
                .shadow(if (isBrutal) 0.dp else 22.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF161922))
                .border(
                    if (isBrutal) 2.5.dp else 1.dp,
                    if (isBrutal) inkColor else Color.White.copy(alpha = 0.22f),
                    RoundedCornerShape(14.dp),
                ),
        ) {
            AsyncImage(
                model = coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Subtle jacket spine highlight on left edge
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(232.dp)
                    .background(Color.White.copy(alpha = 0.18f)),
            )
        }
    }
}

// ============================================================================
// 2. COMPLETE 6-VARIANT VINYL / PIRINGAN HITAM TURNTABLE PHYSICS SUITE
// ============================================================================

@Composable
internal fun VinylMasterTurntableFullDeck(
    deckVariant: FullPlayerDeckStyle,
    state: PlayerUiState,
    progressMs: Long,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val dsp by NoctyraLiveAudioDspBus.state.collectAsState()
    var selectedRpm by remember {
        mutableIntStateOf(if (deckVariant == FullPlayerDeckStyle.LEVYRA_NOCTURNE_78) 78 else 33)
    }

    val duration = state.durationMs.coerceAtLeast(1L)
    val progress = (progressMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    // Real RPM angular speed: 33⅓ RPM = 200 deg/s, 45 RPM = 270 deg/s, 78 RPM = 468 deg/s (scaled pleasantly for 60/120Hz optical comfort)
    val degPerSec = when (selectedRpm) {
        45 -> 92f
        78 -> 148f
        else -> 64f
    }

    var platterAngle by remember { mutableFloatStateOf(0f) }
    var isScratching by remember { mutableStateOf(false) }

    LaunchedEffect(state.isPlaying, selectedRpm, isScratching) {
        if (!state.isPlaying || isScratching) return@LaunchedEffect
        var lastNs = withFrameNanos { it }
        while (true) {
            val nowNs = withFrameNanos { it }
            val dt = ((nowNs - lastNs).coerceAtLeast(0L)) / 1_000_000_000f
            lastNs = nowNs
            platterAngle = (platterAngle + dt * degPerSec) % 360f
        }
    }

    // Tonearm physics (`Blazify/Convx VinylTurntable.kt`):
    // Parked at 0° when paused; swings onto outer groove (19°) when playing and tracks inward to 34° as progress -> 1f!
    val targetArmDeg = if (state.isPlaying || isScratching) (19f + progress * 15f) else 2f
    val tonearmDeg by animateFloatAsState(
        targetValue = targetArmDeg,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "TonearmAngle",
    )

    // Visual tokens per Vinyl Variant
    val vibrant = Color(state.vibrantColor)
    val (plinthTop, plinthBottom, waxColor, grooveTint, armMetal, accent) = when (deckVariant) {
        FullPlayerDeckStyle.TECHNICS_SL1200_CLUB -> VinylPaletteSpec(
            Color(0xFF171B22), Color(0xFF0A0C10), Color(0xFF0E1014), Color(0xFFE2E8F0), Color(0xFFD8E0EA), Color(0xFFFF3333)
        )
        FullPlayerDeckStyle.WALNUT_TUBE_VINYL -> VinylPaletteSpec(
            Color(0xFF331F14), Color(0xFF160D08), Color(0xFF110E0C), Color(0xFFFDE68A), Color(0xFFEAB308), Color(0xFFF59E0B)
        )
        FullPlayerDeckStyle.CRYSTAL_ACRYLIC_VINYL -> VinylPaletteSpec(
            Color(0xFF0D2136), Color(0xFF06101B), vibrant.copy(alpha = 0.52f), Color(0xFFE0F2FE), Color(0xFFE2E8F0), Color(0xFF22D3EE)
        )
        FullPlayerDeckStyle.GOLD_MASTER_VINYL -> VinylPaletteSpec(
            Color(0xFF1C160B), Color(0xFF090704), Color(0xFF3B2D0C), Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFEAB308)
        )
        FullPlayerDeckStyle.CYBER_LASER_VINYL -> VinylPaletteSpec(
            Color(0xFF1A0B2E), Color(0xFF070310), Color(0xFF120724), Color(0xFF00F0FF), Color(0xFFFF007F), Color(0xFFFF007F)
        )
        else -> VinylPaletteSpec(
            Color(0xFF151924), Color(0xFF090B11), Color(0xFF0D0F14), Color(0xFFCBD5E1), Color(0xFFE2E8F0), vibrant
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(plinthTop, plinthBottom)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize(),
        ) {
            // --- HEADER + 1-TAP VINYL VARIANT SWITCHER ---
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SmallTurntableChip("⌄", false, accent) { onCollapseClick() }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = deckVariant.label,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    SmallTurntableChip("Semua Dek", false, accent) { onOpenDeckPicker() }
                    Spacer(Modifier.width(6.dp))
                    SmallTurntableChip("⋯", false, accent) { onOpenMore() }
                }

                // Instant 6-Variant Vinyl Switcher Bar!
                val vinylVariants = listOf(
                    FullPlayerDeckStyle.CHORDPLAY_JACKET_VINYL to "💿 Sleeve",
                    FullPlayerDeckStyle.TECHNICS_SL1200_CLUB to "🎛 SL-1200",
                    FullPlayerDeckStyle.WALNUT_TUBE_VINYL to "🪵 Walnut Tube",
                    FullPlayerDeckStyle.CRYSTAL_ACRYLIC_VINYL to "💎 Crystal Wax",
                    FullPlayerDeckStyle.GOLD_MASTER_VINYL to "🏆 24K Gold",
                    FullPlayerDeckStyle.CYBER_LASER_VINYL to "⚡ Cyber Laser",
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    vinylVariants.forEach { (style, shortName) ->
                        SmallTurntableChip(
                            label = shortName,
                            selected = style == deckVariant,
                            accent = accent,
                        ) {
                            CoroutineScope(Dispatchers.IO).launch {
                                context.dataStore.edit { it[FullPlayerDeckStyleKey] = style.name }
                            }
                        }
                    }
                }
            }

            // --- MAIN TURNTABLE STAGE (SLEEVE OR DIRECT-DRIVE TONEARM PHYSICS) ---
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
            ) {
                if (deckVariant == FullPlayerDeckStyle.CHORDPLAY_JACKET_VINYL) {
                    ChordPlaySleeveSlideVinylArtwork(
                        coverUrl = state.coverUrl,
                        spinDeg = platterAngle,
                        accent = accent,
                        isBrutal = false,
                        inkColor = Color.White,
                    )
                } else {
                    // Plinth surface card with interactive finger-scratch platter + J-shaped chrome tonearm!
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(292.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        plinthTop.copy(alpha = 0.95f),
                                        plinthBottom.copy(alpha = 0.98f),
                                    ),
                                ),
                            )
                            .border(1.2.dp, accent.copy(alpha = 0.32f), RoundedCornerShape(28.dp))
                            .padding(14.dp),
                    ) {
                        // Walnut 300B Glowing Vacuum Tubes indicator in top-left corner
                        if (deckVariant == FullPlayerDeckStyle.WALNUT_TUBE_VINYL) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.align(Alignment.TopStart),
                            ) {
                                repeat(2) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 14.dp, height = 26.dp)
                                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFF451A03)),
                                                ),
                                            )
                                            .border(1.dp, Color(0xFFFDE68A).copy(alpha = 0.6f), RoundedCornerShape(8.dp)),
                                    )
                                }
                            }
                        }

                        // Spinning Platter + Strobe Ring + Interactive Drag-to-Scratch!
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset(x = (-18).dp)
                                .size(242.dp)
                                .pointerInput(duration) {
                                    var prevAngle: Float? = null
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            isScratching = true
                                            onSeekStarted()
                                            val cx = size.width / 2f
                                            val cy = size.height / 2f
                                            prevAngle = atan2(offset.y - cy, offset.x - cx)
                                        },
                                        onDragEnd = {
                                            isScratching = false
                                            prevAngle = null
                                        },
                                        onDragCancel = {
                                            isScratching = false
                                            prevAngle = null
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val cx = size.width / 2f
                                            val cy = size.height / 2f
                                            val cur = atan2(change.position.y - cy, change.position.x - cx)
                                            val p = prevAngle
                                            if (p != null) {
                                                var dRad = cur - p
                                                if (dRad > PI.toFloat()) dRad -= (2f * PI).toFloat()
                                                if (dRad < -PI.toFloat()) dRad += (2f * PI).toFloat()
                                                val dDeg = (dRad * 180f / PI.toFloat())
                                                platterAngle = (platterAngle + dDeg) % 360f
                                                val newFrac = (progress + dDeg / 1800f).coerceIn(0f, 1f)
                                                onSeek(newFrac)
                                            }
                                            prevAngle = cur
                                        },
                                    )
                                },
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().rotate(platterAngle)) {
                                val r = size.minDimension / 2f
                                val c = center

                                // Outer direct-drive metal rim + SL-1200 strobe dots
                                drawCircle(Color(0xFF222732), radius = r, center = c)
                                val dotCount = 72
                                for (d in 0 until dotCount) {
                                    val ang = (d.toFloat() / dotCount) * 2f * PI.toFloat()
                                    val dx = c.x + cos(ang) * (r * 0.955f)
                                    val dy = c.y + sin(ang) * (r * 0.955f)
                                    drawCircle(
                                        color = if (d % 2 == 0) accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.35f),
                                        radius = 1.6.dp.toPx(),
                                        center = Offset(dx, dy),
                                    )
                                }

                                // Vinyl Wax Disc
                                drawCircle(waxColor, radius = r * 0.91f, center = c)

                                // Concentric micro-grooves + played groove highlight
                                for (g in 1..18) {
                                    val frac = g / 18f
                                    val gr = r * (0.88f - frac * 0.48f)
                                    val played = frac <= progress
                                    drawCircle(
                                        color = if (played) accent.copy(alpha = 0.22f)
                                        else grooveTint.copy(alpha = if (g % 3 == 0) 0.14f else 0.06f),
                                        radius = gr,
                                        center = c,
                                        style = Stroke(width = 1.dp.toPx()),
                                    )
                                }

                                // Specular light reflection sweep
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.18f),
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.15f),
                                            Color.Transparent,
                                        ),
                                    ),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = true,
                                    topLeft = Offset(c.x - r * 0.90f, c.y - r * 0.90f),
                                    size = Size(r * 1.80f, r * 1.80f),
                                )

                                // Center Record Label Ring
                                drawCircle(accent, radius = r * 0.36f, center = c)
                            }

                            AsyncImage(
                                model = state.coverUrl,
                                contentDescription = state.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(82.dp)
                                    .rotate(platterAngle)
                                    .clip(CircleShape)
                                    .border(2.dp, accent, CircleShape),
                            )

                            // Chrome Center Spindle
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .clip(CircleShape)
                                    .background(armMetal)
                                    .border(2.dp, Color(0xFF0A0C10), CircleShape),
                            )
                        }

                        // J-Shaped Chrome / Brass / Laser Tonearm with Gimbal Bearing & Counterweight!
                        Canvas(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(width = 110.dp, height = 250.dp),
                        ) {
                            val pivot = Offset(size.width * 0.68f, size.height * 0.18f)

                            // Gimbal base ring
                            drawCircle(Color(0xFF1F2430), radius = 22.dp.toPx(), center = pivot)
                            drawCircle(armMetal.copy(alpha = 0.7f), radius = 16.dp.toPx(), center = pivot, style = Stroke(2.dp.toPx()))

                            rotate(degrees = tonearmDeg, pivot = pivot) {
                                // Counterweight behind pivot
                                drawRoundRect(
                                    color = armMetal,
                                    topLeft = Offset(pivot.x - 9.dp.toPx(), pivot.y - 34.dp.toPx()),
                                    size = Size(18.dp.toPx(), 20.dp.toPx()),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                )
                                // J-arm shaft
                                val armPath = Path().apply {
                                    moveTo(pivot.x, pivot.y - 14.dp.toPx())
                                    lineTo(pivot.x, pivot.y + 132.dp.toPx())
                                    quadraticBezierTo(
                                        pivot.x,
                                        pivot.y + 162.dp.toPx(),
                                        pivot.x - 24.dp.toPx(),
                                        pivot.y + 178.dp.toPx(),
                                    )
                                }
                                drawPath(
                                    path = armPath,
                                    color = armMetal,
                                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
                                )
                                // Headshell & stylus glow
                                val headPos = Offset(pivot.x - 28.dp.toPx(), pivot.y + 182.dp.toPx())
                                drawCircle(accent, radius = 6.dp.toPx(), center = headPos)
                            }
                            drawCircle(armMetal, radius = 7.dp.toPx(), center = pivot)
                        }

                        // RPM Speed Selector + Vinyl Dust Crackle Toggle at bottom-right of plinth
                        Column(
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.align(Alignment.BottomEnd),
                        ) {
                            listOf(33, 45, 78).forEach { rpm ->
                                SmallTurntableChip(
                                    label = if (rpm == 33) "33⅓" else "$rpm",
                                    selected = selectedRpm == rpm,
                                    accent = accent,
                                ) { selectedRpm = rpm }
                            }
                            val crackleOn = dsp.vinylCrackleLevel > 0.05f
                            SmallTurntableChip(
                                label = if (crackleOn) "✨ Crackle ON" else "Crackle",
                                selected = crackleOn,
                                accent = accent,
                            ) {
                                NoctyraLiveAudioDspBus.setVinylCrackleLevel(if (crackleOn) 0f else 0.55f)
                            }
                        }
                    }
                }
            }

            // --- METADATA + CHORDPLAY PLAY-ALONG STRIP ---
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${state.artist} · ${if (selectedRpm == 33) "33⅓" else selectedRpm} RPM Direct-Drive",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    SmallTurntableChip(
                        label = if (state.isLiked) "♥ Liked" else "♡ Like",
                        selected = state.isLiked,
                        accent = accent,
                    ) { onAction(PlayerAction.ToggleLike) }
                }

                PlayAlongInlineChordStrip(
                    title = state.title,
                    artist = state.artist,
                    progressMs = progressMs,
                    accentColor = accent,
                    onExpandSheet = {
                        ChordPlayAurisHubController.open(NoctyraFeatureSheetType.PLAY_ALONG_CHORDS)
                    },
                )
            }

            // --- PROGRESS SCRUBBER ---
            Column {
                Slider(
                    value = progress,
                    onValueChange = {
                        onSeekStarted()
                        onSeek(it)
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.18f),
                    ),
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().offset(y = (-6).dp),
                ) {
                    Text(formatVinylTime(progressMs), fontSize = 11.sp, color = Color.White.copy(alpha = 0.65f))
                    Text("Geser piringan untuk scratch", fontSize = 10.sp, color = accent.copy(alpha = 0.85f))
                    Text(formatVinylTime(duration), fontSize = 11.sp, color = Color.White.copy(alpha = 0.65f))
                }
            }

            // --- TACTILE TURNTABLE TRANSPORT & QUICK DOCK ---
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                SmallTurntableChip("Lirik", false, accent) { onAction(PlayerAction.ToggleLyrics) }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .clickable { onAction(PlayerAction.SkipPrevious) },
                ) {
                    Icon(painterResource(R.drawable.skip_previous), null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(accent)
                        .clickable { onAction(PlayerAction.PlayPause) },
                ) {
                    Icon(
                        painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                        contentDescription = "Play/Pause",
                        tint = Color(0xFF0A0D14),
                        modifier = Modifier.size(30.dp),
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .clickable { onAction(PlayerAction.SkipNext) },
                ) {
                    Icon(painterResource(R.drawable.skip_next), null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                SmallTurntableChip("Antrean", false, accent) { onOpenQueue() }
            }
        }
    }
}

private data class VinylPaletteSpec(
    val plinthTop: Color,
    val plinthBottom: Color,
    val waxColor: Color,
    val grooveTint: Color,
    val armMetal: Color,
    val accent: Color,
)

@Composable
private fun SmallTurntableChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) accent else Color.White.copy(alpha = 0.10f))
            .border(0.8.dp, if (selected) accent else Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color(0xFF090B10) else Color.White,
        )
    }
}
