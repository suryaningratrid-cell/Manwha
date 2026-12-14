/*
 * Noctyra Music v1.8.0 — SimpMusic DJ Mix & Automix Console
 * Integrates SimpMusic's `MixForYou` / DJ Automix workflow with Noctyra's Dual-Deck Crossfade,
 * SimpMusic DJ Low/High-Pass Filter Sweep, Live Tempo/Pitch/Nightcore Pads, & Mochy Crossmix Lab.
 * Licensed under GPL-3.0
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package moe.rukamori.archivetune.ui.screens.noctyra

import android.widget.Toast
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.PlaybackParameters
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.LocalPlayerAwareWindowInsets
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.CrossfadeBpmMatchKey
import moe.rukamori.archivetune.constants.CrossfadeCurveType
import moe.rukamori.archivetune.constants.CrossfadeCurveTypeKey
import moe.rukamori.archivetune.constants.CrossfadeDjFilterSweepKey
import moe.rukamori.archivetune.constants.CrossfadeDurationKey
import moe.rukamori.archivetune.constants.CrossfadeEnabledKey
import moe.rukamori.archivetune.constants.DjMixPitchFactorKey
import moe.rukamori.archivetune.constants.DjMixTempoSpeedKey
import moe.rukamori.archivetune.innertube.SearchFilter
import moe.rukamori.archivetune.innertube.YouTube
import moe.rukamori.archivetune.innertube.models.SongItem
import moe.rukamori.archivetune.models.toMediaMetadata
import moe.rukamori.archivetune.playback.queues.YouTubeQueue
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

private data class SimpDjVibePreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val query: String,
    val accent: Color,
    val recommendedFadeSec: Float,
    val recommendedSpeed: Float = 1.0f,
)

private val SimpDjPresets = listOf(
    SimpDjVibePreset(
        id = "current_seed",
        title = "Mix For You ∞ (Lagu Aktif)",
        subtitle = "Bangun set DJ nonstop otomatis dari lagu yang sedang diputar",
        query = "popular hits electronic pop mix",
        accent = Color(0xFF9B8AFB),
        recommendedFadeSec = 8f,
    ),
    SimpDjVibePreset(
        id = "indo_viral",
        title = "Indo Pop & Viral DJ Mix",
        subtitle = "Transisi mulus lagu hits Indonesia & Asia Tenggara",
        query = "lagu indonesia hits populer terbaru",
        accent = Color(0xFF38BDF8),
        recommendedFadeSec = 7f,
    ),
    SimpDjVibePreset(
        id = "club_edm",
        title = "Club Festival House & EDM",
        subtitle = "Filter sweep DJ 9 detik + dorongan tempo klub +3%",
        query = "festival house club edm hits",
        accent = Color(0xFFF43F5E),
        recommendedFadeSec = 9f,
        recommendedSpeed = 1.03f,
    ),
    SimpDjVibePreset(
        id = "phonk_bass",
        title = "Drift Phonk & Bass Boost",
        subtitle = "Bass handoff agresif dengan beat punch padat",
        query = "brazilian drift phonk bass",
        accent = Color(0xFFA855F7),
        recommendedFadeSec = 6f,
        recommendedSpeed = 1.04f,
    ),
    SimpDjVibePreset(
        id = "midnight_rnb",
        title = "Midnight R&B & Lo-Fi Chill",
        subtitle = "Crossfade panjang 10 detik untuk suasana malam santai",
        query = "late night rnb chill lofi vibes",
        accent = Color(0xFF34D399),
        recommendedFadeSec = 10f,
    ),
    SimpDjVibePreset(
        id = "nightcore_jpop",
        title = "Anime & J-Pop Nightcore",
        subtitle = "Energi tinggi dengan preset tempo & pitch cerah",
        query = "jpop anime opening hits",
        accent = Color(0xFFFF7AD9),
        recommendedFadeSec = 6f,
        recommendedSpeed = 1.14f,
    ),
)

@Composable
fun SimpMusicDjMixScreen(navController: NavController) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val scope = rememberCoroutineScope()

    val currentMeta = playerConnection?.mediaMetadata?.collectAsState()?.value
    val isPlaying = playerConnection?.isPlaying?.collectAsState()?.value ?: false
    val queueWindows = playerConnection?.queueWindows?.collectAsState()?.value.orEmpty()
    val currentWinIdx = playerConnection?.currentWindowIndex?.collectAsState()?.value ?: -1
    val nextWindow = queueWindows.getOrNull(currentWinIdx + 1)

    val (crossfadeEnabled, onCrossfadeEnabled) = rememberPreference(CrossfadeEnabledKey, defaultValue = true)
    val (crossfadeSec, onCrossfadeSec) = rememberPreference(CrossfadeDurationKey, defaultValue = 6f)
    val (curveType, onCurveType) = rememberEnumPreference(
        CrossfadeCurveTypeKey,
        defaultValue = CrossfadeCurveType.SIMPMUSIC_DJ_FILTER,
    )
    val (djFilter, onDjFilter) = rememberPreference(CrossfadeDjFilterSweepKey, defaultValue = true)
    val (bpmMatch, onBpmMatch) = rememberPreference(CrossfadeBpmMatchKey, defaultValue = true)
    val (tempoSpeed, onTempoSpeed) = rememberPreference(DjMixTempoSpeedKey, defaultValue = 1.0f)
    val (pitchFactor, onPitchFactor) = rememberPreference(DjMixPitchFactorKey, defaultValue = 1.0f)

    var launchingId by remember { mutableStateOf<String?>(null) }

    val inf = rememberInfiniteTransition(label = "DjPlatterSpin")
    val spinDeg by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "DjSpin",
    )

    fun applyPlaybackParams(speed: Float, pitch: Float) {
        val s = speed.coerceIn(0.65f, 1.45f)
        val p = pitch.coerceIn(0.65f, 1.45f)
        onTempoSpeed(s)
        onPitchFactor(p)
        playerConnection?.player?.playbackParameters = PlaybackParameters(s, p)
    }

    fun launchSimpDjMix(preset: SimpDjVibePreset) {
        if (launchingId != null || playerConnection == null) return
        launchingId = preset.id
        // Activate SimpMusic DJ Automix DSP immediately
        onCrossfadeEnabled(true)
        onCrossfadeSec(preset.recommendedFadeSec)
        onCurveType(CrossfadeCurveType.SIMPMUSIC_DJ_FILTER)
        onDjFilter(true)
        onBpmMatch(true)
        applyPlaybackParams(preset.recommendedSpeed, preset.recommendedSpeed)

        scope.launch {
            if (preset.id == "current_seed" && currentMeta != null) {
                launchingId = null
                playerConnection.playQueue(YouTubeQueue.radio(currentMeta))
                Toast.makeText(
                    context,
                    "SimpMusic DJ Mix ∞ dimulai dari '${currentMeta.title}'!",
                    Toast.LENGTH_SHORT,
                ).show()
                return@launch
            }
            val seed = withContext(Dispatchers.IO) {
                runCatching {
                    YouTube.search(preset.query, SearchFilter.FILTER_SONG)
                        .getOrNull()
                        ?.items
                        ?.filterIsInstance<SongItem>()
                        ?.shuffled()
                        ?.firstOrNull()
                }.getOrNull()
            }
            launchingId = null
            if (seed != null) {
                playerConnection.playQueue(YouTubeQueue.radio(seed.toMediaMetadata()))
                Toast.makeText(
                    context,
                    "DJ Mix '${preset.title}' aktif: ${seed.title}",
                    Toast.LENGTH_SHORT,
                ).show()
            } else {
                Toast.makeText(context, "Gagal memuat antrean DJ Mix, periksa koneksi.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "DJ Studio · SimpMusic × Auris × ChordPlay",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = "Dual-Deck · Auris Automix V2 & Sing · ChordPlay Cue · ConvX FX",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(painterResource(R.drawable.arrow_back), contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        val bottomInset = LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Bottom)

        LazyColumn(
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = 120.dp,
                start = 16.dp,
                end = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(bottomInset),
        ) {
            // 1. Live Dual-Deck Turntable Stage (Deck A × Deck B + Instant DJ Drop)
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF140D26), Color(0xFF0E1628), Color(0xFF190B1E)),
                            ),
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                        .padding(16.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "SIMPMUSIC × AURIS × CHORDPLAY DECK",
                            color = Color(0xFFB39DFF),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (crossfadeEnabled) "AUTOMIX ON · ${crossfadeSec.roundToInt()}s" else "AUTOMIX OFF",
                            color = if (crossfadeEnabled) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.5f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        DjTurntableDeckCard(
                            deckLabel = "DECK A · NOW",
                            title = currentMeta?.title ?: "Pilih Lagu / Mix",
                            artist = currentMeta?.artists?.joinToString(", ") { it.name } ?: "Deck Siaga",
                            coverUrl = currentMeta?.thumbnailUrl,
                            spinning = isPlaying,
                            spinDeg = spinDeg,
                            accent = Color(0xFF9B8AFB),
                            modifier = Modifier.weight(1f),
                        )
                        DjTurntableDeckCard(
                            deckLabel = "DECK B · NEXT",
                            title = nextWindow?.mediaItem?.mediaMetadata?.title?.toString() ?: "Auto Radio Queue",
                            artist = nextWindow?.mediaItem?.mediaMetadata?.artist?.toString() ?: "Siap Handoff",
                            coverUrl = nextWindow?.mediaItem?.mediaMetadata?.artworkUri?.toString(),
                            spinning = isPlaying && crossfadeEnabled,
                            spinDeg = -spinDeg * 0.65f,
                            accent = Color(0xFF38BDF8),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Instant Live DJ Handoff / Drop Next Track Button!
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF8B5CF6), Color(0xFFEC4899)),
                                    ),
                                )
                                .clickable {
                                    val p = playerConnection?.player
                                    if (p != null && p.mediaItemCount > 0) {
                                        onCrossfadeEnabled(true)
                                        val dur = p.duration
                                        val windowMs = (crossfadeSec.coerceAtLeast(4f) * 1000f).toLong()
                                        if (dur > windowMs + 3_000L && p.currentPosition < dur - windowMs - 800L) {
                                            p.seekTo(dur - windowMs)
                                            if (!p.isPlaying) p.play()
                                            Toast.makeText(context, "⚡ Transisi DJ dimulai sekarang!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            p.seekToNext()
                                            Toast.makeText(context, "⚡ Drop ke lagu berikutnya!", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        launchSimpDjMix(SimpDjPresets.first())
                                    }
                                }
                                .padding(vertical = 12.dp),
                        ) {
                            Text(
                                text = "⚡ DROP / TRANSISI KE LAGU BERIKUTNYA",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }

            // 1B. ChordPlay Automix Studio Dual-Waveform Planner
            item {
                ChordPlayAutomixWaveformCard(
                    outgoingTitle = currentMeta?.title ?: "Deck A",
                    incomingTitle = nextWindow?.mediaItem?.mediaMetadata?.title?.toString() ?: "Next Track",
                    overlapSec = crossfadeSec,
                    onOverlapChange = {
                        onCrossfadeEnabled(true)
                        onCrossfadeSec(it)
                    },
                    playerConnection = playerConnection,
                )
            }

            // 1C. Auris Automix V2 + Flow ∞ + Sing Karaoke Vocal Reducer
            item {
                AurisAutomixV2AndFlowCard(
                    playerConnection = playerConnection,
                )
            }

            // 1D. ConvX Live Performance FX Rack (Real-Time Filter, Sub-Bass, Echo, Vinyl Crackle)
            item {
                ConvxLiveDjPerformanceFxCard()
            }

            // 2. SimpMusic Mix For You & Vibe DJ Sets
            item {
                Text(
                    text = "SimpMusic Auto DJ Sets (1-Ketuk Putar)",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimpDjPresets.forEach { preset ->
                        val busy = launchingId == preset.id
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .border(1.dp, preset.accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                .clickable(enabled = !busy) { launchSimpDjMix(preset) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(preset.accent.copy(alpha = 0.20f)),
                            ) {
                                if (busy) {
                                    CircularProgressIndicator(
                                        color = preset.accent,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp),
                                    )
                                } else {
                                    Icon(
                                        painter = painterResource(R.drawable.play),
                                        contentDescription = null,
                                        tint = preset.accent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.title,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                )
                                Text(
                                    text = preset.subtitle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                }
            }

            // 3. DJ Crossfader, Filter Curve & BPM Controls
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(16.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SimpMusic Automix & Crossfade",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                            )
                            Text(
                                text = "Durasi overlap: ${crossfadeSec.roundToInt()} detik",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = crossfadeEnabled, onCheckedChange = onCrossfadeEnabled)
                    }

                    Slider(
                        value = crossfadeSec.coerceIn(1f, 14f),
                        onValueChange = {
                            onCrossfadeEnabled(true)
                            onCrossfadeSec(it)
                        },
                        valueRange = 1f..14f,
                    )

                    Text(
                        text = "Kurva Transisi DJ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            CrossfadeCurveType.SIMPMUSIC_DJ_FILTER to "SimpMusic DJ Filter",
                            CrossfadeCurveType.AURIS_BASS_HANDOFF to "Bass Swap",
                            CrossfadeCurveType.AURIS_ECHO_RIDE to "Echo Ride",
                            CrossfadeCurveType.AURIS_VOCAL_SEPARATION to "Vocal Duck",
                            CrossfadeCurveType.EQUAL_POWER to "Equal Power",
                        ).forEach { (curve, label) ->
                            val sel = curveType == curve
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (sel) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    )
                                    .clickable { onCurveType(curve) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = label,
                                    color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("EQ Low/High-Pass Filter Sweep", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Switch(checked = djFilter, onCheckedChange = onDjFilter)
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Auto BPM Beat Sync", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Switch(checked = bpmMatch, onCheckedChange = onBpmMatch)
                    }

                    // Bridge to Mochy Waveform Crossmix Lab
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .clickable { navController.navigate("settings/audio_lab/transitions") }
                            .padding(vertical = 10.dp),
                    ) {
                        Text(
                            text = "Buka Waveform Crossmix Studio Lanjutan (7 Gaya) →",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            // 4. Live Tempo, Pitch, Nightcore & Slowed+Tape FX Deck
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(16.dp),
                ) {
                    Text(
                        text = "Live Tempo · Pitch · Nightcore · Slowed Deck",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            Triple("Reset 1.00x", 1.00f, 1.00f),
                            Triple("Club +4%", 1.04f, 1.00f),
                            Triple("Nightcore 1.22x", 1.22f, 1.22f),
                            Triple("Slowed Tape 0.86x", 0.86f, 0.88f),
                            Triple("Deep Chopped 0.78x", 0.78f, 0.80f),
                        ).forEach { (label, spd, pit) ->
                            val active = kotlin.math.abs(tempoSpeed - spd) < 0.02f && kotlin.math.abs(pitchFactor - pit) < 0.02f
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (active) MaterialTheme.colorScheme.secondary
                                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    )
                                    .clickable { applyPlaybackParams(spd, pit) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    Text(
                        text = "Tempo Speed: ${"%.2f".format(tempoSpeed)}x",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Slider(
                        value = tempoSpeed.coerceIn(0.65f, 1.45f),
                        onValueChange = { applyPlaybackParams(it, pitchFactor) },
                        valueRange = 0.65f..1.45f,
                    )

                    Text(
                        text = "Pitch Shift: ${"%.2f".format(pitchFactor)}x",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Slider(
                        value = pitchFactor.coerceIn(0.65f, 1.45f),
                        onValueChange = { applyPlaybackParams(tempoSpeed, it) },
                        valueRange = 0.65f..1.45f,
                    )
                }
            }
        }
    }
}

@Composable
private fun DjTurntableDeckCard(
    deckLabel: String,
    title: String,
    artist: String,
    coverUrl: String?,
    spinning: Boolean,
    spinDeg: Float,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .padding(10.dp),
    ) {
        Text(
            text = deckLabel,
            color = accent,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(84.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                rotate(if (spinning) spinDeg else 0f) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(accent, Color.White.copy(alpha = 0.2f), accent.copy(alpha = 0.1f), accent),
                        ),
                        style = Stroke(width = 3.dp.toPx()),
                    )
                }
                drawCircle(
                    color = Color(0xFF101015),
                    radius = size.minDimension * 0.44f,
                )
            }
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .graphicsLayer { rotationZ = if (spinning) spinDeg else 0f }
                    .background(Color(0xFF1E1E28)),
            ) {
                if (!coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = coverUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0A0A0E))
                    .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape),
            )
        }
        Text(
            text = title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = artist,
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
