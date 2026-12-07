/*
 * Noctyra Music v1.8.0 — SimpMusic × Namida Wrapped Edition
 * Fuses `maxrave-dev/SimpMusic` Wrapped Story Reel (`Opening`, `Minutes`, `24h Clock`, `Archetype`,
 * `Anthem`, `Top 5 Tracks`, `Top Artists`, `Poster`) with `Namida-wrapped` Deep Sonic DNA Analytics
 * (Artist Loyalty Share %, Replay Intensity Ratio, Discovery Index, Weekday Pulse, & 4-Theme PNG Poster).
 * Licensed under GPL-3.0
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package moe.rukamori.archivetune.ui.screens.noctyra

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.LocalPlayerAwareWindowInsets
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.db.entities.Artist
import moe.rukamori.archivetune.db.entities.ListeningBySlot
import moe.rukamori.archivetune.db.entities.ListeningSummary
import moe.rukamori.archivetune.db.entities.SongWithStats
import moe.rukamori.archivetune.extensions.toMediaItem
import moe.rukamori.archivetune.models.toMediaMetadata
import moe.rukamori.archivetune.playback.queues.ListQueue
import moe.rukamori.archivetune.ui.screens.stats.StatsPeriodSelector
import moe.rukamori.archivetune.ui.screens.stats.StatsViewModel

enum class WrappedPosterSkin(val label: String) {
    SIMPMUSIC_MESH("SimpMusic Mesh"),
    NAMIDA_TOKYO("Namida Holo"),
    MELO_RECEIPT("Melo Dot Receipt"),
    MOCHY_TICKET("Mochy Stub"),
}

private data class NamidaSonicDna(
    val totalMinutes: Long,
    val totalHours: Double,
    val nonStopDays: Double,
    val replayRatio: Double,
    val loyaltyPercent: Int,
    val discoveryScore: Int,
    val peakHour: Int,
    val peakDayIdx: Int,
    val archetypeTitle: String,
    val archetypeBadge: String,
    val archetypeDesc: String,
    val byHour: LongArray,
    val byWeekday: LongArray,
)

private val WrappedDaysId = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

private fun buildNamidaSonicDna(
    summary: ListeningSummary,
    artists: List<Artist>,
    topSongs: List<SongWithStats>,
    hourSlots: List<ListeningBySlot>,
    daySlots: List<ListeningBySlot>,
): NamidaSonicDna {
    val byHour = LongArray(24)
    hourSlots.forEach { if (it.slot in 0..23) byHour[it.slot] = it.timeListened }
    val byWeekday = LongArray(7)
    daySlots.forEach { if (it.slot in 0..6) byWeekday[it.slot] = it.timeListened }

    val totalMs = summary.totalTimeListened.coerceAtLeast(0L)
    val totalMinutes = totalMs / 60_000L
    val totalHours = totalMs / 3_600_000.0
    val nonStopDays = totalHours / 24.0

    val plays = summary.totalPlayCount.coerceAtLeast(1)
    val uniqueSongs = summary.uniqueSongsCount.coerceAtLeast(1)
    val uniqueArtists = summary.uniqueArtistsCount.coerceAtLeast(1)
    val replayRatio = plays.toDouble() / uniqueSongs.toDouble()

    val top5ArtistsMs = artists.take(5).sumOf { (it.timeListened ?: 0).toLong() * 1000L }
    val loyaltyPct = if (totalMs > 0L) {
        ((top5ArtistsMs.toDouble() / totalMs.toDouble()) * 100.0).roundToInt().coerceIn(8, 99)
    } else 58

    val discoveryScore = ((uniqueArtists.toDouble() / plays.toDouble()) * 140.0).roundToInt().coerceIn(12, 98)
    val peakHour = byHour.indices.maxByOrNull { byHour[it] } ?: 21
    val peakDayIdx = byWeekday.indices.maxByOrNull { byWeekday[it] } ?: 5

    val nightMs = listOf(21, 22, 23, 0, 1, 2, 3).sumOf { byHour[it] }
    val totalHourSum = byHour.sum().coerceAtLeast(1L)
    val nightPct = (nightMs * 100L / totalHourSum).toInt()

    val (archTitle, archBadge, archDesc) = when {
        nightPct >= 38 -> Triple(
            "Midnight Sonic Alchemist",
            "SIMPMUSIC × NAMIDA · NIGHT OWL",
            "$nightPct% sesi musikmu hidup di malam hari (21:00–03:00), larut dalam atmosfer frekuensi gelap.",
        )
        replayRatio >= 3.2 -> Triple(
            "Heavy-Rotation Devotee",
            "ON REPEAT OBSESSION",
            "Saat satu lagu menyentuh hati, kamu memutarnya rata-rata ${"%.1f".format(replayRatio)}× per lagu.",
        )
        loyaltyPct >= 62 -> Triple(
            "Core Artist Loyalist",
            "NAMIDA LOYALTY $loyaltyPct%",
            "$loyaltyPct% waktu dengarmu didedikasikan penuh untuk 5 artis teratas pilihanmu.",
        )
        discoveryScore >= 55 -> Triple(
            "Boundless Genre Explorer",
            "DISCOVERY INDEX $discoveryScore/100",
            "Menjelajahi $uniqueArtists artis berbeda dari $uniqueSongs lagu — selalu mencari warna suara baru.",
        )
        else -> Triple(
            "Curated Vibe Architect",
            "BALANCED CURATOR",
            "Keseimbangan harmonis antara lagu favorit abadi dan eksplorasi katalog baru sepanjang waktu.",
        )
    }

    return NamidaSonicDna(
        totalMinutes = totalMinutes,
        totalHours = totalHours,
        nonStopDays = nonStopDays,
        replayRatio = replayRatio,
        loyaltyPercent = loyaltyPct,
        discoveryScore = discoveryScore,
        peakHour = peakHour,
        peakDayIdx = peakDayIdx,
        archetypeTitle = archTitle,
        archetypeBadge = archBadge,
        archetypeDesc = archDesc,
        byHour = byHour,
        byWeekday = byWeekday,
    )
}

@Composable
internal fun SimpNamidaWrappedContent(
    navController: NavController,
    viewModel: StatsViewModel,
    storyOpen: Boolean,
    onStoryOpenChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val playerConnection = LocalPlayerConnection.current

    val indexChips by viewModel.indexChips.collectAsStateWithLifecycle()
    val mostPlayedSongs by viewModel.mostPlayedSongs.collectAsStateWithLifecycle()
    val mostPlayedSongsStats by viewModel.mostPlayedSongsStats.collectAsStateWithLifecycle()
    val mostPlayedArtists by viewModel.mostPlayedArtists.collectAsStateWithLifecycle()
    val firstEvent by viewModel.firstEvent.collectAsStateWithLifecycle()
    val selectedOption by viewModel.selectedOption.collectAsStateWithLifecycle()
    val listeningByHour by viewModel.listeningByHour.collectAsStateWithLifecycle()
    val listeningByDayOfWeek by viewModel.listeningByDayOfWeek.collectAsStateWithLifecycle()
    val listeningSummary by viewModel.listeningSummary.collectAsStateWithLifecycle()

    val currentDate = remember { LocalDateTime.now() }
    var posterSkin by remember { mutableStateOf(WrappedPosterSkin.SIMPMUSIC_MESH) }

    val dna = remember(listeningSummary, mostPlayedArtists, mostPlayedSongsStats, listeningByHour, listeningByDayOfWeek) {
        buildNamidaSonicDna(
            summary = listeningSummary,
            artists = mostPlayedArtists,
            topSongs = mostPlayedSongsStats,
            hourSlots = listeningByHour,
            daySlots = listeningByDayOfWeek,
        )
    }

    BackHandler(enabled = storyOpen) {
        onStoryOpenChange(false)
    }

    if (storyOpen) {
        SimpNamidaStoryReelOverlay(
            year = currentDate.year,
            summary = listeningSummary,
            dna = dna,
            topSongs = mostPlayedSongsStats,
            topArtists = mostPlayedArtists,
            posterSkin = posterSkin,
            onPosterSkinChange = { posterSkin = it },
            onPlayTopMix = {
                if (mostPlayedSongs.isNotEmpty()) {
                    playerConnection?.playQueue(
                        ListQueue(
                            title = "SimpMusic × Namida Wrapped Mix",
                            items = mostPlayedSongs.take(30).map { it.toMediaMetadata().toMediaItem() },
                        ),
                    )
                }
            },
            onSharePoster = {
                scope.launch {
                    shareSimpNamidaPosterPng(
                        context = context,
                        year = currentDate.year,
                        summary = listeningSummary,
                        dna = dna,
                        topSongs = mostPlayedSongsStats.take(5),
                        topArtists = mostPlayedArtists.take(4),
                        skin = posterSkin,
                    )
                }
            },
            onClose = { onStoryOpenChange(false) },
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Wrapped · SimpMusic × Namida",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp,
                        )
                        Text(
                            text = "Story Reel 9-Slide · 24h Clock · Sonic DNA · 4 Poster",
                            fontSize = 11.5.sp,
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
        val bottomInset = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()

        LazyColumn(
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 6.dp,
                bottom = bottomInset + 104.dp,
                start = 16.dp,
                end = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // 1. Period Selector Strip (1W / 1M / 6M / 1Y / All-Time)
            item {
                StatsPeriodSelector(
                    selectedOption = selectedOption,
                    indexChips = indexChips,
                    firstEvent = firstEvent,
                    onSelectionChange = viewModel::onOptionSelected,
                    onValueUpdate = viewModel::onChipIndexChanged,
                    currentDate = currentDate,
                )
            }

            // 2. SimpMusic × Namida Story Reel Hero Card
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1A0E36), Color(0xFF0E233E), Color(0xFF2B0F28)),
                            ),
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(26.dp))
                        .padding(20.dp),
                ) {
                    Text(
                        text = dna.archetypeBadge,
                        color = Color(0xFF7DD3FC),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = dna.archetypeTitle,
                        color = Color.White,
                        fontSize = 26.sp,
                        lineHeight = 31.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        text = dna.archetypeDesc,
                        color = Color.White.copy(alpha = 0.80f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )

                    // 4 Key Metric Pills
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        WrappedMetricBox("${dna.totalMinutes}", "Menit", Color(0xFFA78BFA), Modifier.weight(1f))
                        WrappedMetricBox("${listeningSummary.totalPlayCount}", "Putaran", Color(0xFF38BDF8), Modifier.weight(1f))
                        WrappedMetricBox("${dna.loyaltyPercent}%", "Loyalitas", Color(0xFFF472B6), Modifier.weight(1f))
                        WrappedMetricBox("${"%.1f".format(dna.replayRatio)}×", "Replay", Color(0xFF34D399), Modifier.weight(1f))
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1.25f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF8B5CF6), Color(0xFFEC4899)),
                                    ),
                                )
                                .clickable {
                                    if (mostPlayedSongs.isNotEmpty()) {
                                        playerConnection?.playQueue(
                                            ListQueue(
                                                title = "SimpMusic × Namida Wrapped",
                                                items = mostPlayedSongs.take(25).map { it.toMediaMetadata().toMediaItem() },
                                            ),
                                        )
                                    }
                                    onStoryOpenChange(true)
                                }
                                .padding(vertical = 12.dp),
                        ) {
                            Text(
                                text = "▶ Putar Story Reel (9 Slide)",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(0.75f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                                .clickable {
                                    scope.launch {
                                        shareSimpNamidaPosterPng(
                                            context = context,
                                            year = currentDate.year,
                                            summary = listeningSummary,
                                            dna = dna,
                                            topSongs = mostPlayedSongsStats.take(5),
                                            topArtists = mostPlayedArtists.take(4),
                                            skin = posterSkin,
                                        )
                                    }
                                }
                                .padding(vertical = 12.dp),
                        ) {
                            Text(
                                text = "Bagikan PNG",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                            )
                        }
                    }
                }
            }

            // 3. SimpMusic 24-Hour Radial Listening Clock (`WrappedClockCard`)
            item {
                SimpMusic24hClockCard(dna = dna)
            }

            // 4. Namida Deep Sonic DNA & Weekday Pulse Card
            item {
                NamidaSonicDnaCard(dna = dna, summary = listeningSummary)
            }

            // 5. Top 5 Tracks & Top 5 Artists Loyalty Breakdown
            if (mostPlayedSongsStats.isNotEmpty()) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "Top 5 Lagu Teratas",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                        )
                        mostPlayedSongsStats.take(5).forEachIndexed { idx, song ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.width(28.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                ) {
                                    AsyncImage(
                                        model = song.thumbnailUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${song.songCountListened}× diputar · ${(song.timeListened ?: 0L) / 60_000L} mnt",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.5.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (mostPlayedArtists.isNotEmpty()) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "Top Artis & Namida Loyalty Share",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                        )
                        val maxArtistSec = mostPlayedArtists.maxOfOrNull { it.timeListened ?: 1 }?.coerceAtLeast(1) ?: 1
                        mostPlayedArtists.take(5).forEachIndexed { idx, art ->
                            val frac = ((art.timeListened ?: 0).toFloat() / maxArtistSec.toFloat()).coerceIn(0.08f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${art.artist.name}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "${(art.timeListened ?: 0) / 60} mnt",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(frac)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. 4-Theme Poster Exporter Card
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(16.dp),
                ) {
                    Text(
                        text = "Studio Poster Share (4 Tema)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        WrappedPosterSkin.entries.forEach { s ->
                            val active = posterSkin == s
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (active) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    )
                                    .clickable { posterSkin = s }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                            ) {
                                Text(
                                    text = s.label,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable {
                                scope.launch {
                                    shareSimpNamidaPosterPng(
                                        context = context,
                                        year = currentDate.year,
                                        summary = listeningSummary,
                                        dna = dna,
                                        topSongs = mostPlayedSongsStats.take(5),
                                        topArtists = mostPlayedArtists.take(4),
                                        skin = posterSkin,
                                    )
                                }
                            }
                            .padding(vertical = 12.dp),
                    ) {
                        Text(
                            text = "Ekspor & Bagikan Poster '${posterSkin.label}' (1080p PNG)",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WrappedMetricBox(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(0.8.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(vertical = 9.dp, horizontal = 4.dp),
    ) {
        Text(
            text = value,
            color = accent,
            fontWeight = FontWeight.Black,
            fontSize = 15.sp,
            maxLines = 1,
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 10.5.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun SimpMusic24hClockCard(dna: NamidaSonicDna) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Text(
                    text = "SimpMusic 24-Hour Sonic Clock",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                )
                Text(
                    text = "Jam puncak mendengarkan: %02d:00".format(dna.peakHour),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
        ) {
            Canvas(modifier = Modifier.size(180.dp)) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.5f
                val innerR = size.minDimension * 0.22f
                val maxBarLen = size.minDimension * 0.24f
                val maxHourVal = (dna.byHour.maxOrNull() ?: 1L).coerceAtLeast(1L).toFloat()

                drawCircle(
                    color = primary.copy(alpha = 0.10f),
                    radius = innerR + maxBarLen,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx()),
                )
                drawCircle(
                    color = primary.copy(alpha = 0.18f),
                    radius = innerR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx()),
                )

                for (h in 0 until 24) {
                    val angle = ((h / 24f) * 2f * PI - PI / 2.0).toFloat()
                    val norm = (dna.byHour[h].toFloat() / maxHourVal).coerceIn(0.10f, 1f)
                    val rStart = innerR + 4.dp.toPx()
                    val rEnd = rStart + maxBarLen * norm
                    val isPeak = h == dna.peakHour
                    drawLine(
                        color = if (isPeak) secondary else primary.copy(alpha = 0.38f + 0.58f * norm),
                        start = Offset(cx + cos(angle) * rStart, cy + sin(angle) * rStart),
                        end = Offset(cx + cos(angle) * rEnd, cy + sin(angle) * rEnd),
                        strokeWidth = if (isPeak) 6.dp.toPx() else 4.2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "%02d:00".format(dna.peakHour),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = primary,
                )
                Text(
                    text = "PEAK",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun NamidaSonicDnaCard(
    dna: NamidaSonicDna,
    summary: ListeningSummary,
) {
    val maxDay = (dna.byWeekday.maxOrNull() ?: 1L).coerceAtLeast(1L).toFloat()
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp),
    ) {
        Text(
            text = "Namida Deep Sonic DNA",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
        )
        Text(
            text = "${summary.uniqueSongsCount} Lagu Unik · ${summary.uniqueArtistsCount} Artis · Skor Eksplorasi ${dna.discoveryScore}/100 · Hari Puncak: ${WrappedDaysId.getOrElse(dna.peakDayIdx) { "Sab" }}",
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .padding(top = 8.dp),
        ) {
            for (d in 0 until 7) {
                val frac = (dna.byWeekday[d].toFloat() / maxDay).coerceIn(0.10f, 1f)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.62f)
                            .weight(1f),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(frac)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (d == dna.peakDayIdx) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                ),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = WrappedDaysId[d],
                        fontSize = 10.5.sp,
                        fontWeight = if (d == dna.peakDayIdx) FontWeight.ExtraBold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun SimpNamidaStoryReelOverlay(
    year: Int,
    summary: ListeningSummary,
    dna: NamidaSonicDna,
    topSongs: List<SongWithStats>,
    topArtists: List<Artist>,
    posterSkin: WrappedPosterSkin,
    onPosterSkinChange: (WrappedPosterSkin) -> Unit,
    onPlayTopMix: () -> Unit,
    onSharePoster: () -> Unit,
    onClose: () -> Unit,
) {
    val totalSlides = 6
    var slide by remember { mutableIntStateOf(0) }
    var slideProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(slide) {
        slideProgress = 0f
        if (slide == totalSlides - 1) {
            slideProgress = 1f
            return@LaunchedEffect
        }
        val durationMs = 6_500L
        val step = 50L
        var elapsed = 0L
        while (isActive && elapsed < durationMs) {
            delay(step)
            elapsed += step
            slideProgress = (elapsed.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        }
        if (slide < totalSlides - 1) slide++
    }

    val inf = rememberInfiniteTransition(label = "WrappedStoryAurora")
    val drift by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse),
        label = "AuroraDrift",
    )

    val safeInsets = WindowInsets.safeDrawing.asPaddingValues()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0B0719),
                        Color(0xFF1A103C),
                        Color(0xFF0A1D33),
                    ),
                    start = Offset(0f, 300f * drift),
                    end = Offset(1000f, 1800f * (1f - drift * 0.3f)),
                ),
            )
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    if (pos.x < size.width * 0.34f) {
                        slide = (slide - 1).coerceAtLeast(0)
                    } else if (slide < totalSlides - 1) {
                        slide = (slide + 1).coerceAtMost(totalSlides - 1)
                    }
                }
            }
            .padding(
                top = safeInsets.calculateTopPadding() + 12.dp,
                bottom = safeInsets.calculateBottomPadding() + 20.dp,
                start = 20.dp,
                end = 20.dp,
            ),
    ) {
        // Top Story Progress Bars + Close Button
        Column(modifier = Modifier.align(Alignment.TopCenter)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                for (i in 0 until totalSlides) {
                    val fill = when {
                        i < slide -> 1f
                        i == slide -> slideProgress
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.24f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fill)
                                .background(Color.White),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "SIMPMUSIC × NAMIDA WRAPPED · $year",
                    color = Color.White.copy(alpha = 0.80f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                IconButton(onClick = onClose) {
                    Icon(painterResource(R.drawable.close), contentDescription = "Close", tint = Color.White)
                }
            }
        }

        AnimatedContent(
            targetState = slide,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
            label = "StorySlideContent",
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
        ) { idx ->
            when (idx) {
                0 -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("✦ $year SONIC REEL ✦", color = Color(0xFF7DD3FC), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${dna.totalMinutes} Menit\nMusik Tanpa Henti",
                        color = Color.White,
                        fontSize = 36.sp,
                        lineHeight = 42.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Setara dengan ${"%.1f".format(dna.totalHours)} jam · ${summary.totalPlayCount} kali putar · ${summary.uniqueSongsCount} lagu berbeda.",
                        color = Color.White.copy(alpha = 0.80f),
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                    )
                }

                1 -> SimpMusic24hClockCard(dna = dna)

                2 -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(dna.archetypeBadge, color = Color(0xFFF472B6), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text(
                        text = dna.archetypeTitle,
                        color = Color.White,
                        fontSize = 32.sp,
                        lineHeight = 38.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = dna.archetypeDesc,
                        color = Color.White.copy(alpha = 0.84f),
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Namida Loyalty: ${dna.loyaltyPercent}% · Replay Ratio: ${"%.1f".format(dna.replayRatio)}× · Discovery: ${dna.discoveryScore}/100",
                        color = Color(0xFFA78BFA),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }

                3 -> {
                    val anthem = topSongs.firstOrNull()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("#1 LAGU TERATASMU", color = Color(0xFF34D399), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        if (anthem != null) {
                            Box(
                                modifier = Modifier
                                    .size(176.dp)
                                    .clip(RoundedCornerShape(26.dp))
                                    .border(2.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(26.dp)),
                            ) {
                                AsyncImage(
                                    model = anthem.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Text(anthem.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                            Text(
                                text = "Diputar ${anthem.songCountListened}× (${(anthem.timeListened ?: 0L) / 60_000L} menit)",
                                color = Color.White.copy(alpha = 0.80f),
                                fontSize = 14.sp,
                            )
                        } else {
                            Text("Mulai putar lagu favoritmu untuk merekam Anthem #1!", color = Color.White, textAlign = TextAlign.Center)
                        }
                    }
                }

                4 -> Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("TOP 5 LAGU & ARTIS", color = Color(0xFF38BDF8), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    topSongs.take(5).forEachIndexed { i, s ->
                        Text(
                            text = "${i + 1}. ${s.title} (${s.songCountListened}×)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    topArtists.take(3).forEachIndexed { i, a ->
                        Text(
                            text = "★ Artis #${i + 1}: ${a.artist.name}",
                            color = Color(0xFFFDE047),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                else -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("BAGIKAN WRAPPED POSTER", color = Color(0xFFF472B6), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text(
                        text = dna.archetypeTitle,
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        WrappedPosterSkin.entries.forEach { sk ->
                            val sel = posterSkin == sk
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (sel) Color.White else Color.White.copy(alpha = 0.14f))
                                    .clickable { onPosterSkinChange(sk) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = sk.label,
                                    color = if (sel) Color(0xFF0F0D1A) else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF9B8AFB))
                            .clickable(onClick = onSharePoster)
                            .padding(vertical = 13.dp),
                    ) {
                        Text("Bagikan Poster 1080p PNG", color = Color(0xFF0E0C1A), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable(onClick = onPlayTopMix)
                            .padding(vertical = 12.dp),
                    ) {
                        Text("▶ Putar Playlist Wrapped Top Mix", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

private suspend fun shareSimpNamidaPosterPng(
    context: Context,
    year: Int,
    summary: ListeningSummary,
    dna: NamidaSonicDna,
    topSongs: List<SongWithStats>,
    topArtists: List<Artist>,
    skin: WrappedPosterSkin,
) = withContext(Dispatchers.IO) {
    runCatching {
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)

        val gradColors = when (skin) {
            WrappedPosterSkin.SIMPMUSIC_MESH -> intArrayOf(0xFF140B2E.toInt(), 0xFF1E1B4B.toInt(), 0xFF092038.toInt())
            WrappedPosterSkin.NAMIDA_TOKYO -> intArrayOf(0xFF1A0626.toInt(), 0xFF330A3D.toInt(), 0xFF071B2E.toInt())
            WrappedPosterSkin.MELO_RECEIPT -> intArrayOf(0xFF050506.toInt(), 0xFF111114.toInt(), 0xFF050506.toInt())
            WrappedPosterSkin.MOCHY_TICKET -> intArrayOf(0xFF12100E.toInt(), 0xFF1E1812.toInt(), 0xFF0F0D0B.toInt())
        }
        val accentInt = when (skin) {
            WrappedPosterSkin.SIMPMUSIC_MESH -> 0xFF818CF8.toInt()
            WrappedPosterSkin.NAMIDA_TOKYO -> 0xFFFF4ECD.toInt()
            WrappedPosterSkin.MELO_RECEIPT -> 0xFFFAFAFA.toInt()
            WrappedPosterSkin.MOCHY_TICKET -> 0xFFFFB020.toInt()
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                gradColors, floatArrayOf(0f, 0.52f, 1f), Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentInt
            alpha = 90
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRoundRect(RectF(64f, 84f, w - 64f, h - 84f), 52f, 52f, borderPaint)

        val monoBold = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        val sansBold = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)

        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentInt
            textSize = 36f
            typeface = monoBold
        }
        canvas.drawText("NOCTYRA · SIMPMUSIC × NAMIDA WRAPPED $year", 118f, 188f, tagPaint)

        val heroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 74f
            typeface = sansBold
        }
        canvas.drawText(dna.archetypeTitle.take(26), 118f, 310f, heroPaint)

        val statPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE2E8F0.toInt()
            textSize = 42f
            typeface = monoBold
        }
        canvas.drawText("${dna.totalMinutes} MIN · ${summary.totalPlayCount} PLAYS · LOYALTY ${dna.loyaltyPercent}%", 118f, 404f, statPaint)
        canvas.drawText("REPLAY ${"%.1f".format(dna.replayRatio)}x · PEAK %02d:00 · DISCOVERY ${dna.discoveryScore}".format(dna.peakHour), 118f, 466f, statPaint)

        var y = 590f
        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentInt
            textSize = 34f
            typeface = monoBold
        }
        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 44f
            typeface = sansBold
        }

        canvas.drawText("TOP TRACKS", 118f, y, headPaint)
        y += 72f
        topSongs.take(5).forEachIndexed { i, s ->
            val t = if (s.title.length > 31) s.title.take(30) + "…" else s.title
            canvas.drawText("${i + 1}. $t (${s.songCountListened}x)", 118f, y, rowPaint)
            y += 70f
        }

        y += 56f
        canvas.drawText("TOP ARTISTS", 118f, y, headPaint)
        y += 72f
        topArtists.take(4).forEachIndexed { i, a ->
            val n = if (a.artist.name.length > 31) a.artist.name.take(30) + "…" else a.artist.name
            canvas.drawText("${i + 1}. $n", 118f, y, rowPaint)
            y += 70f
        }

        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xAAFFFFFF.toInt()
            textSize = 32f
            typeface = monoBold
        }
        canvas.drawText("NOCTYRA MUSIC v1.8 · ${skin.label.uppercase()}", 118f, h - 140f, footPaint)

        val dir = File(context.cacheDir, "images").apply { mkdirs() }
        val file = File(dir, "noctyra_simp_namida_wrapped_$year.png")
        FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.FileProvider", file)
        withContext(Dispatchers.Main) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Wrapped Poster"))
        }
    }
}
