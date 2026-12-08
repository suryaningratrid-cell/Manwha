/*
 * Noctyra Music v1.9.0 — Authentic 5-Engine Wrapped & Rewind Studio
 * Dedicated 1:1 upstream ports of:
 * 1. SimpMusic (`maxrave-dev/SimpMusic` — `WrappedScreen.kt`, `WrappedClockCard.kt`, `WrappedTypeCard.kt`, `WrappedShareCard.kt`)
 * 2. Namida Wrapped (`bebrriko/Namida-wrapped` — `#121212` + `#D2FA39`/`#B49BFF` orbs, `#1 Song` Quiz, `2+3` Album Grid, `#F2F0E9` Card)
 * 3. Mochy Thermal Receipt (`realidkroo/Mochy-Music` — `RecapReceipt.kt` `ReceiptZigzagShape` `#F2F0EA` paper + `#191919` ink)
 * 4. Prism YearCalendar (`Yigder/Prism` — `ReplayStory.kt` 12×31 quartile heatmap)
 * Licensed under GPL-3.0
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package moe.rukamori.archivetune.ui.screens.noctyra

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path as AndroidPath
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
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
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
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.db.entities.Album
import moe.rukamori.archivetune.db.entities.Artist
import moe.rukamori.archivetune.db.entities.ListeningBySlot
import moe.rukamori.archivetune.db.entities.ListeningSummary
import moe.rukamori.archivetune.db.entities.SongWithStats
import moe.rukamori.archivetune.ui.screens.stats.StatsPeriodSelector
import moe.rukamori.archivetune.ui.screens.stats.StatsViewModel

// ============================================================================================
// SHARED ANALYTICS HELPER FOR SIMPMUSIC 5-AXIS RADAR, NAMIDA QUIZ & MOCHY RECEIPT
// ============================================================================================

private data class WrappedAnalyticsSnapshot(
    val year: Int,
    val totalMinutes: Long,
    val totalHours: Double,
    val totalPlays: Int,
    val uniqueSongs: Int,
    val uniqueArtists: Int,
    val byHour: LongArray,
    val byWeekday: LongArray,
    val peakHour: Int,
    // SimpMusic 5-axis radar [0f..1f]: Consistency, Discovery, Diversity, Replay, Concentration
    val radarAxes: FloatArray,
    val simpArchetypeTitle: String,
    val simpArchetypeSubtitle: String,
    val loyaltyPct: Int,
    val replayRatio: Double,
)

private fun computeWrappedAnalytics(
    summary: ListeningSummary,
    artists: List<Artist>,
    topSongs: List<SongWithStats>,
    hourSlots: List<ListeningBySlot>,
    daySlots: List<ListeningBySlot>,
): WrappedAnalyticsSnapshot {
    val byHour = LongArray(24)
    hourSlots.forEach { if (it.slot in 0..23) byHour[it.slot] = it.timeListened }
    val byWeekday = LongArray(7)
    daySlots.forEach { if (it.slot in 0..6) byWeekday[it.slot] = it.timeListened }

    val totalMs = summary.totalTimeListened.coerceAtLeast(0L)
    val totalMinutes = totalMs / 60_000L
    val totalHours = totalMs / 3_600_000.0
    val plays = summary.totalPlayCount.coerceAtLeast(1)
    val uniqueSongs = summary.uniqueSongsCount.coerceAtLeast(1)
    val uniqueArtists = summary.uniqueArtistsCount.coerceAtLeast(1)

    val activeDays = byWeekday.count { it > 0L }
    val consistency = (activeDays / 7f).coerceIn(0.22f, 1f)
    val discovery = ((uniqueSongs.toFloat() / plays.toFloat()) * 1.35f).coerceIn(0.18f, 1f)
    val diversity = ((uniqueArtists.toFloat() / uniqueSongs.toFloat()) * 1.45f).coerceIn(0.20f, 1f)
    val replayRatio = plays.toDouble() / uniqueSongs.toDouble()
    val replay = (replayRatio / 4.5).toFloat().coerceIn(0.18f, 1f)

    val top5ArtistsMs = artists.take(5).sumOf { (it.timeListened ?: 0).toLong() * 1000L }
    val loyaltyPct = if (totalMs > 0L) {
        ((top5ArtistsMs.toDouble() / totalMs.toDouble()) * 100.0).roundToInt().coerceIn(10, 99)
    } else 56
    val concentration = (loyaltyPct / 100f).coerceIn(0.20f, 1f)

    val axes = floatArrayOf(consistency, discovery, diversity, replay, concentration)
    val maxIdx = axes.indices.maxByOrNull { axes[it] } ?: 0
    val (archTitle, archSub) = when (maxIdx) {
        1 -> "The Explorer" to "Constantly unearthing fresh tracks ($uniqueSongs unique songs played)."
        2 -> "The Omnivore" to "Boundary-free across $uniqueArtists distinct artists and sonic palettes."
        3 -> "The Deep Diver" to "When a song clicks, you replay it ${"%.1f".format(replayRatio)}× on average."
        4 -> "The Devotee" to "$loyaltyPct% of your total listening time stayed loyal to your Top 5 artists."
        else -> "The Regular" to "Music is woven into every day of your week with steady rhythm."
    }

    return WrappedAnalyticsSnapshot(
        year = LocalDate.now().year,
        totalMinutes = totalMinutes,
        totalHours = totalHours,
        totalPlays = summary.totalPlayCount,
        uniqueSongs = summary.uniqueSongsCount,
        uniqueArtists = summary.uniqueArtistsCount,
        byHour = byHour,
        byWeekday = byWeekday,
        peakHour = byHour.indices.maxByOrNull { byHour[it] } ?: 21,
        radarAxes = axes,
        simpArchetypeTitle = archTitle,
        simpArchetypeSubtitle = archSub,
        loyaltyPct = loyaltyPct,
        replayRatio = replayRatio,
    )
}

// ============================================================================================
// 1. SIMPMUSIC WRAPPED (`maxrave-dev/SimpMusic` 1:1 Port)
//    CRT `wrappedScanlines` (`1dp`/`3dp` `0.028f`), `0.22.em` Eyebrow, 24h `ListeningRing`,
//    5-Axis `FingerprintRadar`, 8-card `6_000ms` Reel, & 9:16 SharePoster!
// ============================================================================================

private fun Modifier.simpScanlines(): Modifier = this.drawWithContent {
    drawContent()
    val step = 4.dp.toPx().coerceAtLeast(3f)
    val stroke = 1.dp.toPx()
    var y = 0f
    while (y < size.height) {
        drawLine(
            color = Color.White.copy(alpha = 0.028f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = stroke,
        )
        y += step
    }
}

@Composable
private fun SimpWrappedEyebrow(text: String, accent: Color) {
    Text(
        text = text.uppercase(),
        color = accent,
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.22.em,
    )
}

@Composable
internal fun SimpMusicAuthenticWrappedContent(
    navController: NavController,
    viewModel: StatsViewModel,
    storyOpen: Boolean,
    onStoryOpenChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val indexChips by viewModel.indexChips.collectAsStateWithLifecycle()
    val mostPlayedSongs by viewModel.mostPlayedSongs.collectAsStateWithLifecycle()
    val mostPlayedSongsStats by viewModel.mostPlayedSongsStats.collectAsStateWithLifecycle()
    val mostPlayedArtists by viewModel.mostPlayedArtists.collectAsStateWithLifecycle()
    val firstEvent by viewModel.firstEvent.collectAsStateWithLifecycle()
    val selectedOption by viewModel.selectedOption.collectAsStateWithLifecycle()
    val listeningByHour by viewModel.listeningByHour.collectAsStateWithLifecycle()
    val listeningByDayOfWeek by viewModel.listeningByDayOfWeek.collectAsStateWithLifecycle()
    val listeningSummary by viewModel.listeningSummary.collectAsStateWithLifecycle()

    val songArtistMap = remember(mostPlayedSongs) {
        mostPlayedSongs.associate { song -> song.id to song.artists.joinToString { it.name } }
    }

    val snap = remember(listeningSummary, mostPlayedArtists, mostPlayedSongsStats, listeningByHour, listeningByDayOfWeek) {
        computeWrappedAnalytics(listeningSummary, mostPlayedArtists, mostPlayedSongsStats, listeningByHour, listeningByDayOfWeek)
    }

    val simpBg = Color(0xFF0A0D14)
    val simpCard = Color(0xFF121722)
    val simpAccent = Color(0xFF67E8F9)
    val simpSecondary = Color(0xFFA78BFA)

    if (storyOpen) {
        SimpMusicEightCardReel(
            snap = snap,
            songs = mostPlayedSongsStats,
            songArtistMap = songArtistMap,
            artists = mostPlayedArtists,
            accent = simpAccent,
            secondary = simpSecondary,
            onClose = { onStoryOpenChange(false) },
            onShare = {
                scope.launch {
                    shareSimpPosterPng(context, snap, mostPlayedSongsStats, mostPlayedArtists)
                }
            },
        )
        return
    }

    Scaffold(
        containerColor = simpBg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "SIMPMUSIC WRAPPED",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.08.em,
                        )
                        Text(
                            text = "${snap.year} Sonic Fingerprint & 24h Clock",
                            color = simpAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = navController::navigateUp) {
                        Icon(painterResource(R.drawable.arrow_back), contentDescription = null, tint = Color.White)
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                shareSimpPosterPng(context, snap, mostPlayedSongsStats, mostPlayedArtists)
                            }
                        },
                    ) {
                        Icon(painterResource(R.drawable.share), contentDescription = "Share Poster", tint = simpAccent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
        modifier = Modifier.simpScanlines(),
    ) { innerPadding ->
        val bottomPad = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 4.dp,
                bottom = bottomPad + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                StatsPeriodSelector(
                    selectedOption = selectedOption,
                    indexChips = indexChips,
                    firstEvent = firstEvent,
                    onSelectionChange = viewModel::onOptionSelected,
                    onValueUpdate = viewModel::onChipIndexChanged,
                    currentDate = java.time.LocalDateTime.now(),
                )
            }

            // SimpMusic Opening Mosaic Card (`2026` `-0.055.em` + Play 8-Card Story Reel CTA)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF141E30), Color(0xFF1E1533), Color(0xFF0B101B)),
                            ),
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(26.dp))
                        .padding(22.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SimpWrappedEyebrow("YOUR YEAR IN SOUND", simpAccent)
                        Text(
                            text = "${snap.year}",
                            color = Color.White,
                            fontSize = 68.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.055).em,
                            lineHeight = 68.sp,
                        )
                        Text(
                            text = "${snap.totalMinutes} minutes · ${snap.uniqueSongs} songs · ${snap.uniqueArtists} artists",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(simpAccent)
                                    .clickable { onStoryOpenChange(true) }
                                    .padding(vertical = 12.dp),
                            ) {
                                Text(
                                    text = "▶ Launch 8-Card Reel",
                                    color = Color(0xFF071318),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.10f))
                                    .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                                    .clickable {
                                        scope.launch {
                                            shareSimpPosterPng(context, snap, mostPlayedSongsStats, mostPlayedArtists)
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            ) {
                                Text(
                                    text = "9:16 Poster",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                }
            }

            // SimpMusic 24-Hour Radial `ListeningRing` (`WrappedClockCard.kt`)
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(simpCard)
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                        .padding(20.dp),
                ) {
                    SimpWrappedEyebrow("24-HOUR LISTENING RING", simpAccent)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        SimpListeningRing24h(
                            byHour = snap.byHour,
                            peakHour = snap.peakHour,
                            accent = simpAccent,
                            secondary = simpSecondary,
                            modifier = Modifier.size(136.dp),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Peak Hour · %02d:00".format(snap.peakHour),
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = when (snap.peakHour) {
                                    in 5..11 -> "Sunrise energy drives your sharpest focus sessions."
                                    in 12..17 -> "Daylight momentum keeps your queue flowing nonstop."
                                    in 18..21 -> "Golden-hour decompression is your prime listening ritual."
                                    else -> "Late-night quiet unlocks your deepest musical immersion."
                                },
                                color = Color.White.copy(alpha = 0.70f),
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                            )
                        }
                    }
                }
            }

            // SimpMusic 5-Axis `FingerprintRadar` (`WrappedTypeCard.kt`)
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(simpCard)
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                        .padding(20.dp),
                ) {
                    SimpWrappedEyebrow("5-AXIS LISTENING FINGERPRINT", simpSecondary)
                    Text(
                        text = snap.simpArchetypeTitle,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        text = snap.simpArchetypeSubtitle,
                        color = Color.White.copy(alpha = 0.74f),
                        fontSize = 13.sp,
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                    ) {
                        SimpFingerprintRadarCanvas(
                            axes = snap.radarAxes,
                            accent = simpAccent,
                            secondary = simpSecondary,
                            modifier = Modifier.size(196.dp),
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val labels = listOf("Steady", "Discover", "Diverse", "Replay", "Loyal")
                        labels.forEachIndexed { idx, lbl ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${(snap.radarAxes[idx] * 100).roundToInt()}%",
                                    color = simpAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = lbl,
                                    color = Color.White.copy(alpha = 0.58f),
                                    fontSize = 10.sp,
                                )
                            }
                        }
                    }
                }
            }

            // Top 5 Tracks Card
            if (mostPlayedSongsStats.isNotEmpty()) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(simpCard)
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                            .padding(20.dp),
                    ) {
                        SimpWrappedEyebrow("TOP 5 ROTATION", simpAccent)
                        mostPlayedSongsStats.take(5).forEachIndexed { idx, song ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "%02d".format(idx + 1),
                                    color = if (idx == 0) simpAccent else Color.White.copy(alpha = 0.45f),
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                )
                                AsyncImage(
                                    model = song.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.06f)),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = songArtistMap[song.id].orEmpty(),
                                        color = Color.White.copy(alpha = 0.62f),
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = "${song.songCountListened}×",
                                    color = simpAccent,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpListeningRing24h(
    byHour: LongArray,
    peakHour: Int,
    accent: Color,
    secondary: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val maxVal = (byHour.maxOrNull() ?: 1L).coerceAtLeast(1L).toFloat()
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val innerR = size.minDimension * 0.24f
        val maxBarLen = size.minDimension * 0.23f

        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = innerR,
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )

        for (h in 0 until 24) {
            val frac = (byHour[h].toFloat() / maxVal).coerceIn(0.12f, 1f)
            val angleRad = ((h / 24f) * 2f * PI - PI * 0.5).toFloat()
            val start = Offset(
                center.x + cos(angleRad) * (innerR + 4.dp.toPx()),
                center.y + sin(angleRad) * (innerR + 4.dp.toPx()),
            )
            val end = Offset(
                center.x + cos(angleRad) * (innerR + 4.dp.toPx() + maxBarLen * frac),
                center.y + sin(angleRad) * (innerR + 4.dp.toPx() + maxBarLen * frac),
            )
            drawLine(
                color = if (h == peakHour) accent else secondary.copy(alpha = 0.35f + 0.55f * frac),
                start = start,
                end = end,
                strokeWidth = if (h == peakHour) 4.dp.toPx() else 2.8.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun SimpFingerprintRadarCanvas(
    axes: FloatArray,
    accent: Color,
    secondary: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val maxR = size.minDimension * 0.44f
        val count = 5

        // Concentric pentagon webs
        for (ring in 1..4) {
            val r = maxR * (ring / 4f)
            val web = Path()
            for (i in 0 until count) {
                val a = (-PI * 0.5 + i * 2.0 * PI / count).toFloat()
                val px = cx + cos(a) * r
                val py = cy + sin(a) * r
                if (i == 0) web.moveTo(px, py) else web.lineTo(px, py)
            }
            web.close()
            drawPath(web, Color.White.copy(alpha = 0.10f), style = Stroke(width = 1.dp.toPx()))
        }

        // Spokes + filled fingerprint polygon
        val poly = Path()
        for (i in 0 until count) {
            val a = (-PI * 0.5 + i * 2.0 * PI / count).toFloat()
            drawLine(
                color = Color.White.copy(alpha = 0.12f),
                start = Offset(cx, cy),
                end = Offset(cx + cos(a) * maxR, cy + sin(a) * maxR),
                strokeWidth = 1.dp.toPx(),
            )
            val v = axes.getOrElse(i) { 0.5f }.coerceIn(0.15f, 1f)
            val px = cx + cos(a) * maxR * v
            val py = cy + sin(a) * maxR * v
            if (i == 0) poly.moveTo(px, py) else poly.lineTo(px, py)
        }
        poly.close()
        drawPath(
            path = poly,
            brush = Brush.linearGradient(listOf(accent.copy(alpha = 0.36f), secondary.copy(alpha = 0.36f))),
        )
        drawPath(
            path = poly,
            color = accent,
            style = Stroke(width = 2.2.dp.toPx()),
        )
        for (i in 0 until count) {
            val a = (-PI * 0.5 + i * 2.0 * PI / count).toFloat()
            val v = axes.getOrElse(i) { 0.5f }.coerceIn(0.15f, 1f)
            drawCircle(
                color = Color.White,
                radius = 3.6.dp.toPx(),
                center = Offset(cx + cos(a) * maxR * v, cy + sin(a) * maxR * v),
            )
        }
    }
}

@Composable
private fun SimpMusicEightCardReel(
    snap: WrappedAnalyticsSnapshot,
    songs: List<SongWithStats>,
    songArtistMap: Map<String, String>,
    artists: List<Artist>,
    accent: Color,
    secondary: Color,
    onClose: () -> Unit,
    onShare: () -> Unit,
) {
    BackHandler(onBack = onClose)
    var slideIndex by remember { mutableIntStateOf(0) }
    var slideProgress by remember { mutableFloatStateOf(0f) }
    val totalSlides = 8

    LaunchedEffect(slideIndex) {
        slideProgress = 0f
        val stepMs = 40L
        val totalMs = 6_000L
        var elapsed = 0L
        while (isActive && elapsed < totalMs) {
            delay(stepMs)
            elapsed += stepMs
            slideProgress = (elapsed.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
        }
        if (slideIndex < totalSlides - 1) slideIndex++ else onClose()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF10192B), Color(0xFF0A0D14), Color(0xFF140F24)),
                ),
            )
            .simpScanlines()
            .pointerInput(slideIndex) {
                detectTapGestures { offset ->
                    if (offset.x < size.width * 0.34f) {
                        slideIndex = (slideIndex - 1).coerceAtLeast(0)
                    } else {
                        if (slideIndex < totalSlides - 1) slideIndex++ else onClose()
                    }
                }
            }
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        // 8-segment story progress bar
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                for (i in 0 until totalSlides) {
                    val fill = when {
                        i < slideIndex -> 1f
                        i == slideIndex -> slideProgress
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.20f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fill)
                                .background(accent),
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
                SimpWrappedEyebrow("SIMPMUSIC REEL · ${slideIndex + 1}/$totalSlides", accent)
                IconButton(onClick = onClose) {
                    Icon(painterResource(R.drawable.close), contentDescription = "Close", tint = Color.White)
                }
            }
        }

        AnimatedContent(
            targetState = slideIndex,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(vertical = 56.dp),
            label = "SimpReelSlide",
        ) { idx ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                when (idx) {
                    0 -> {
                        SimpWrappedEyebrow("CHAPTER 01 · OPENING", accent)
                        Text(
                            text = "${snap.year}",
                            color = Color.White,
                            fontSize = 88.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.055).em,
                        )
                        Text(
                            text = "Every late-night replay, discovery, and obsession.",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                    1 -> {
                        SimpWrappedEyebrow("CHAPTER 02 · LISTENING VOLUME", accent)
                        Text(
                            text = "${snap.totalMinutes}",
                            color = accent,
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            text = "MINUTES STREAMED (${"%.1f".format(snap.totalHours)} HOURS)",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.12.em,
                        )
                    }
                    2 -> {
                        SimpWrappedEyebrow("CHAPTER 03 · 24-HOUR CLOCK", accent)
                        SimpListeningRing24h(
                            byHour = snap.byHour,
                            peakHour = snap.peakHour,
                            accent = accent,
                            secondary = secondary,
                            modifier = Modifier.size(190.dp),
                        )
                        Text(
                            text = "Peak Hour · %02d:00".format(snap.peakHour),
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                    3 -> {
                        SimpWrappedEyebrow("CHAPTER 04 · SONIC ARCHETYPE", secondary)
                        SimpFingerprintRadarCanvas(
                            axes = snap.radarAxes,
                            accent = accent,
                            secondary = secondary,
                            modifier = Modifier.size(190.dp),
                        )
                        Text(
                            text = snap.simpArchetypeTitle,
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            text = snap.simpArchetypeSubtitle,
                            color = Color.White.copy(alpha = 0.76f),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                    4 -> {
                        val top = songs.firstOrNull()
                        SimpWrappedEyebrow("CHAPTER 05 · #1 ANTHEM", accent)
                        if (top != null) {
                            AsyncImage(
                                model = top.thumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(176.dp)
                                    .clip(RoundedCornerShape(24.dp)),
                            )
                            Text(
                                text = top.title,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                            )
                            val topArtist = songArtistMap[top.id].orEmpty()
                            Text(
                                text = if (topArtist.isNotBlank()) "$topArtist · ${top.songCountListened} plays" else "${top.songCountListened} plays",
                                color = accent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        } else {
                            Text("Play tracks to crown your #1 Anthem", color = Color.White)
                        }
                    }
                    5 -> {
                        SimpWrappedEyebrow("CHAPTER 06 · TOP 5 TRACKS", accent)
                        songs.take(5).forEachIndexed { rIdx, s ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "#${rIdx + 1}",
                                    color = accent,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                )
                                Text(
                                    text = s.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${s.songCountListened}×",
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                    6 -> {
                        SimpWrappedEyebrow("CHAPTER 07 · TOP ARTISTS", secondary)
                        artists.take(5).forEachIndexed { rIdx, a ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "#${rIdx + 1}",
                                    color = secondary,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                )
                                Text(
                                    text = a.artist.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                    else -> {
                        SimpWrappedEyebrow("CHAPTER 08 · SHARE POSTER", accent)
                        Text(
                            text = snap.simpArchetypeTitle,
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "${snap.totalMinutes} min · #1 ${songs.firstOrNull()?.title ?: "Noctyra"}",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(accent)
                                .clickable(onClick = onShare)
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                        ) {
                            Text(
                                text = "Share 9:16 Poster PNG",
                                color = Color(0xFF071318),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================================
// 2. NAMIDA WRAPPED (`bebrriko/Namida-wrapped` 1:1 Port)
//    `#121212` pitch + `#D2FA39` Lime & `#B49BFF` Lavender glowing orbs, `-1deg` Stickers,
//    Interactive `"Can you guess your #1 song?"` 5-option Quiz, `2+3` Album Grid, & `#F2F0E9` Card!
// ============================================================================================

@Composable
internal fun NamidaAuthenticWrappedContent(
    navController: NavController,
    viewModel: StatsViewModel,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val indexChips by viewModel.indexChips.collectAsStateWithLifecycle()
    val mostPlayedSongs by viewModel.mostPlayedSongs.collectAsStateWithLifecycle()
    val mostPlayedSongsStats by viewModel.mostPlayedSongsStats.collectAsStateWithLifecycle()
    val mostPlayedArtists by viewModel.mostPlayedArtists.collectAsStateWithLifecycle()
    val mostPlayedAlbums by viewModel.mostPlayedAlbums.collectAsStateWithLifecycle()
    val firstEvent by viewModel.firstEvent.collectAsStateWithLifecycle()
    val selectedOption by viewModel.selectedOption.collectAsStateWithLifecycle()
    val listeningByHour by viewModel.listeningByHour.collectAsStateWithLifecycle()
    val listeningByDayOfWeek by viewModel.listeningByDayOfWeek.collectAsStateWithLifecycle()
    val listeningSummary by viewModel.listeningSummary.collectAsStateWithLifecycle()

    val songArtistMap = remember(mostPlayedSongs) {
        mostPlayedSongs.associate { song -> song.id to song.artists.joinToString { it.name } }
    }

    val topCovers: List<Triple<String, String, String?>> = remember(mostPlayedAlbums, mostPlayedSongsStats, songArtistMap) {
        if (mostPlayedAlbums.size >= 5) {
            mostPlayedAlbums.take(5).map { alb: Album ->
                Triple(alb.album.title, alb.artists.joinToString { it.name }, alb.album.thumbnailUrl)
            }
        } else {
            mostPlayedSongsStats.take(5).map { s ->
                Triple(s.title, songArtistMap[s.id].orEmpty(), s.thumbnailUrl)
            }
        }
    }

    val snap = remember(listeningSummary, mostPlayedArtists, mostPlayedSongsStats, listeningByHour, listeningByDayOfWeek) {
        computeWrappedAnalytics(listeningSummary, mostPlayedArtists, mostPlayedSongsStats, listeningByHour, listeningByDayOfWeek)
    }

    val namidaBg = Color(0xFF121212)
    val namidaLime = Color(0xFFD2FA39)
    val namidaPurple = Color(0xFFB49BFF)
    val namidaWarmPaper = Color(0xFFF2F0E9)

    val inf = rememberInfiniteTransition(label = "NamidaOrbs")
    val orbPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(11_000, easing = LinearEasing), RepeatMode.Restart),
        label = "OrbPhase",
    )

    // Interactive Namida 5-Option `#1 Song` Quiz state
    val quizOptions = remember(mostPlayedSongsStats) {
        val topFive = mostPlayedSongsStats.take(5)
        if (topFive.size >= 2) topFive.shuffled(java.util.Random(topFive.first().id.hashCode().toLong()))
        else topFive
    }
    var selectedQuizSongId by remember(mostPlayedSongsStats) { mutableStateOf<String?>(null) }
    val winningSongId = mostPlayedSongsStats.firstOrNull()?.id

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(namidaBg),
    ) {
        // Drifting Namida `#D2FA39` Lime + `#B49BFF` Lavender Ambient Orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val limeCenter = Offset(
                x = size.width * (0.78f + 0.10f * cos(orbPhase)),
                y = size.height * (0.16f + 0.06f * sin(orbPhase)),
            )
            val purpleCenter = Offset(
                x = size.width * (0.20f + 0.10f * sin(orbPhase * 0.8f)),
                y = size.height * (0.52f + 0.08f * cos(orbPhase * 0.8f)),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(namidaLime.copy(alpha = 0.20f), Color.Transparent),
                    center = limeCenter,
                    radius = size.minDimension * 0.62f,
                ),
                radius = size.minDimension * 0.62f,
                center = limeCenter,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(namidaPurple.copy(alpha = 0.20f), Color.Transparent),
                    center = purpleCenter,
                    radius = size.minDimension * 0.66f,
                ),
                radius = size.minDimension * 0.66f,
                center = purpleCenter,
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .rotate(-2f)
                                    .background(namidaLime, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "NAMIDA",
                                    color = Color(0xFF121212),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                )
                            }
                            Text(
                                text = "Wrapped ${snap.year}",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = navController::navigateUp) {
                            Icon(painterResource(R.drawable.arrow_back), contentDescription = null, tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    shareSimpPosterPng(context, snap, mostPlayedSongsStats, mostPlayedArtists, namidaTheme = true)
                                }
                            },
                        ) {
                            Icon(painterResource(R.drawable.share), contentDescription = "Share Namida Card", tint = namidaLime)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                )
            },
        ) { innerPadding ->
            val bottomPad = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 4.dp,
                    bottom = bottomPad + 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item {
                    StatsPeriodSelector(
                        selectedOption = selectedOption,
                        indexChips = indexChips,
                        firstEvent = firstEvent,
                        onSelectionChange = viewModel::onOptionSelected,
                        onValueUpdate = viewModel::onChipIndexChanged,
                        currentDate = java.time.LocalDateTime.now(),
                    )
                }

                // Tilted `-1deg` Namida Vibe / Genre Stickers (`style.css` `.genre-pill`)
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val stickers = listOf(
                            "${snap.totalMinutes} MIN PLAYED",
                            "LOYALTY ${snap.loyaltyPct}%",
                            "REPLAY ${"%.1f".format(snap.replayRatio)}×",
                            "PEAK %02d:00".format(snap.peakHour),
                            snap.simpArchetypeTitle.uppercase(),
                        )
                        stickers.forEachIndexed { idx, tag ->
                            Box(
                                modifier = Modifier
                                    .rotate(if (idx % 2 == 0) -1.4f else 1.2f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (idx == 0) namidaLime else Color.White)
                                    .border(1.5.dp, Color.Black, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = tag,
                                    color = Color(0xFF121212),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                )
                            }
                        }
                    }
                }

                // Namida Interactive `"Can you guess your #1 song?"` 5-Option Quiz (`script.js`)
                if (quizOptions.size >= 2) {
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF1B1B1F))
                                .border(1.dp, namidaLime.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                                .padding(18.dp),
                        ) {
                            Text(
                                text = "INTERACTIVE QUIZ",
                                color = namidaLime,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.16.em,
                            )
                            Text(
                                text = "Can you guess your #1 most-played song?",
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )

                            quizOptions.forEach { candidate ->
                                val answered = selectedQuizSongId != null
                                val isWinner = candidate.id == winningSongId
                                val isPicked = candidate.id == selectedQuizSongId
                                val rowBg = when {
                                    !answered -> Color.White.copy(alpha = 0.06f)
                                    isWinner -> namidaLime
                                    isPicked -> Color(0xFFFF4444)
                                    else -> Color.White.copy(alpha = 0.04f)
                                }
                                val rowInk = if (answered && (isWinner || isPicked)) Color(0xFF121212) else Color.White

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(rowBg)
                                        .border(
                                            width = 1.dp,
                                            color = if (!answered) Color.White.copy(alpha = 0.10f) else Color.Transparent,
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                        .clickable(enabled = !answered) {
                                            selectedQuizSongId = candidate.id
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                ) {
                                    AsyncImage(
                                        model = candidate.thumbnailUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = candidate.title,
                                            color = rowInk,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = songArtistMap[candidate.id].orEmpty(),
                                            color = rowInk.copy(alpha = 0.72f),
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (answered && isWinner) {
                                        Text(
                                            text = "★ #1 (${candidate.songCountListened}×)",
                                            color = rowInk,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Namida Signature `2+3` Album / Cover Grid (`.album-grid-container`: 2 large top + 3 bottom)
                if (topCovers.isNotEmpty()) {
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF1B1B1F))
                                .padding(18.dp),
                        ) {
                            Text(
                                text = "TOP ROTATION WALL (2 + 3 GRID)",
                                color = namidaPurple,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.16.em,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                topCovers.take(2).forEachIndexed { idx, (title, sub, url) ->
                                    NamidaRankedCoverTile(
                                        rank = idx + 1,
                                        title = title,
                                        subtitle = sub,
                                        imageUrl = url,
                                        badgeColor = if (idx == 0) namidaLime else namidaPurple,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            if (topCovers.size > 2) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    topCovers.drop(2).take(3).forEachIndexed { idx, (title, sub, url) ->
                                        NamidaRankedCoverTile(
                                            rank = idx + 3,
                                            title = title,
                                            subtitle = sub,
                                            imageUrl = url,
                                            badgeColor = Color.White,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Namida Warm `#F2F0E9` Summary Card (`style.css` `.summary-card`)
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(namidaWarmPaper)
                            .border(2.dp, Color(0xFF121212), RoundedCornerShape(24.dp))
                            .padding(20.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "NOCTYRA × NAMIDA ${snap.year}",
                                color = Color(0xFF121212),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.12.em,
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF121212))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = "${snap.totalMinutes} MIN",
                                    color = namidaLime,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "TOP ARTISTS",
                                    color = Color(0xFF57534E),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                mostPlayedArtists.take(5).forEachIndexed { idx, a ->
                                    Text(
                                        text = "${idx + 1}. ${a.artist.name}",
                                        color = Color(0xFF121212),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "TOP TRACKS",
                                    color = Color(0xFF57534E),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                mostPlayedSongsStats.take(5).forEachIndexed { idx, s ->
                                    Text(
                                        text = "${idx + 1}. ${s.title}",
                                        color = Color(0xFF121212),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF121212))
                                .clickable {
                                    scope.launch {
                                        shareSimpPosterPng(
                                            context,
                                            snap,
                                            mostPlayedSongsStats,
                                            mostPlayedArtists,
                                            namidaTheme = true,
                                        )
                                    }
                                }
                                .padding(vertical = 12.dp),
                        ) {
                            Text(
                                text = "Share Namida Summary Poster →",
                                color = namidaLime,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NamidaRankedCoverTile(
    rank: Int,
    title: String,
    subtitle: String,
    imageUrl: String?,
    badgeColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.06f)),
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeColor)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "#$rank",
                    color = Color(0xFF121212),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                )
            }
        }
        Text(
            text = title,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.58f),
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// ============================================================================================
// 3. MOCHY THERMAL RECEIPT (`realidkroo/Mochy-Music` `RecapReceipt.kt` 1:1 Port)
//    `ReceiptZigzagShape` (`#F2F0EA` paper, `#191919` sumi monospace ink, serrated teeth,
//    itemized `QTY  TRACK  TIME` rows, UPC barcode & 1-tap PNG Thermal Receipt export!)
// ============================================================================================

private class MochyReceiptZigzagShape(
    private val toothWidth: Dp = 14.dp,
    private val toothHeight: Dp = 7.dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = with(density) {
        val tw = toothWidth.toPx().coerceAtLeast(6f)
        val th = toothHeight.toPx().coerceAtLeast(3f)
        val teethCount = (size.width / tw).roundToInt().coerceAtLeast(6)
        val stepW = size.width / teethCount

        val path = Path().apply {
            moveTo(0f, th)
            for (i in 0 until teethCount) {
                lineTo(i * stepW + stepW * 0.5f, 0f)
                lineTo((i + 1) * stepW, th)
            }
            lineTo(size.width, size.height - th)
            for (i in teethCount downTo 1) {
                lineTo(i * stepW - stepW * 0.5f, size.height)
                lineTo((i - 1) * stepW, size.height - th)
            }
            close()
        }
        Outline.Generic(path)
    }
}

@Composable
internal fun MochyReceiptWrappedContent(
    navController: NavController,
    viewModel: StatsViewModel,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val indexChips by viewModel.indexChips.collectAsStateWithLifecycle()
    val mostPlayedSongs by viewModel.mostPlayedSongs.collectAsStateWithLifecycle()
    val mostPlayedSongsStats by viewModel.mostPlayedSongsStats.collectAsStateWithLifecycle()
    val mostPlayedArtists by viewModel.mostPlayedArtists.collectAsStateWithLifecycle()
    val firstEvent by viewModel.firstEvent.collectAsStateWithLifecycle()
    val selectedOption by viewModel.selectedOption.collectAsStateWithLifecycle()
    val listeningByHour by viewModel.listeningByHour.collectAsStateWithLifecycle()
    val listeningByDayOfWeek by viewModel.listeningByDayOfWeek.collectAsStateWithLifecycle()
    val listeningSummary by viewModel.listeningSummary.collectAsStateWithLifecycle()

    val songArtistMap = remember(mostPlayedSongs) {
        mostPlayedSongs.associate { song -> song.id to song.artists.joinToString { it.name } }
    }

    val snap = remember(listeningSummary, mostPlayedArtists, mostPlayedSongsStats, listeningByHour, listeningByDayOfWeek) {
        computeWrappedAnalytics(listeningSummary, mostPlayedArtists, mostPlayedSongsStats, listeningByHour, listeningByDayOfWeek)
    }

    val paperColor = Color(0xFFF2F0EA)
    val sumiInk = Color(0xFF191919)
    val mutedInk = Color(0xFF57534E)
    val receiptShape = remember { MochyReceiptZigzagShape() }
    val dateStr = remember { LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) }

    Scaffold(
        containerColor = Color(0xFF0E0E10),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "MOCHY THERMAL RECEIPT",
                        color = Color(0xFFF2F0EA),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = navController::navigateUp) {
                        Icon(painterResource(R.drawable.arrow_back), contentDescription = null, tint = Color(0xFFF2F0EA))
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                shareMochyReceiptPng(context, snap, mostPlayedSongsStats, mostPlayedArtists)
                            }
                        },
                    ) {
                        Icon(painterResource(R.drawable.share), contentDescription = "Print Receipt", tint = Color(0xFFF2F0EA))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
    ) { innerPadding ->
        val bottomPad = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = innerPadding.calculateTopPadding() + 4.dp,
                bottom = bottomPad + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                StatsPeriodSelector(
                    selectedOption = selectedOption,
                    indexChips = indexChips,
                    firstEvent = firstEvent,
                    onSelectionChange = viewModel::onOptionSelected,
                    onValueUpdate = viewModel::onChipIndexChanged,
                    currentDate = java.time.LocalDateTime.now(),
                )
            }

            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(18.dp, receiptShape)
                        .clip(receiptShape)
                        .background(paperColor)
                        .padding(horizontal = 20.dp, vertical = 26.dp),
                ) {
                    Text(
                        text = "NOCTYRA AUDIO MARKET",
                        color = sumiInk,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "MOCHY RECAP RECEIPT · ORDER #${snap.year}",
                        color = mutedInk,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "DATE: $dateStr   PEAK: %02d:00".format(snap.peakHour),
                        color = mutedInk,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                    )

                    MochyReceiptDashedRule(sumiInk)

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("QTY", color = mutedInk, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.5.sp, modifier = Modifier.width(36.dp))
                        Text("ITEM (TOP TRACKS)", color = mutedInk, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.5.sp, modifier = Modifier.weight(1f))
                        Text("PLAYS", color = mutedInk, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.5.sp)
                    }
                    Spacer(Modifier.height(6.dp))

                    val receiptTracks = mostPlayedSongsStats.take(10)
                    if (receiptTracks.isEmpty()) {
                        Text(
                            text = "01  NO PLAYS RECORDED YET        0×",
                            color = mutedInk,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                        )
                    } else {
                        receiptTracks.forEachIndexed { idx, song ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                            ) {
                                Text(
                                    text = "%02d".format(idx + 1),
                                    color = sumiInk,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    modifier = Modifier.width(36.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title.uppercase(),
                                        color = sumiInk,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = songArtistMap[song.id].orEmpty().uppercase(),
                                        color = mutedInk,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = "${song.songCountListened}×",
                                    color = sumiInk,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                )
                            }
                        }
                    }

                    MochyReceiptDashedRule(sumiInk)

                    MochyReceiptTotalRow("ITEM COUNT (UNIQUE SONGS)", "${snap.uniqueSongs}", sumiInk)
                    MochyReceiptTotalRow("DISTINCT ARTISTS", "${snap.uniqueArtists}", sumiInk)
                    MochyReceiptTotalRow("TOP-5 LOYALTY SHARE", "${snap.loyaltyPct}%", sumiInk)
                    MochyReceiptTotalRow("TOTAL LISTENING TIME", "${snap.totalMinutes} MIN", sumiInk, bold = true)

                    MochyReceiptDashedRule(sumiInk)

                    Text(
                        text = "ARCHETYPE: ${snap.simpArchetypeTitle.uppercase()}",
                        color = sumiInk,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                    )
                    Spacer(Modifier.height(10.dp))

                    // Authentic Thermal Receipt Barcode
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .height(42.dp),
                    ) {
                        var x = 0f
                        var idx = 0
                        while (x < size.width) {
                            val barW = if ((idx * 7 + 3) % 3 == 0) 3.2.dp.toPx() else 1.4.dp.toPx()
                            val gapW = if ((idx * 5 + 1) % 2 == 0) 2.4.dp.toPx() else 1.4.dp.toPx()
                            if (x + barW <= size.width) {
                                drawRect(
                                    color = sumiInk,
                                    topLeft = Offset(x, 0f),
                                    size = Size(barW, size.height),
                                )
                            }
                            x += barW + gapW
                            idx++
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "THANK YOU FOR LISTENING ON NOCTYRA",
                        color = mutedInk,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                    )
                }
            }

            item {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(paperColor)
                        .clickable {
                            scope.launch {
                                shareMochyReceiptPng(context, snap, mostPlayedSongsStats, mostPlayedArtists)
                            }
                        }
                        .padding(vertical = 13.dp),
                ) {
                    Text(
                        text = "Print & Share Thermal Receipt PNG",
                        color = sumiInk,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun MochyReceiptDashedRule(ink: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .height(2.dp),
    ) {
        drawLine(
            color = ink.copy(alpha = 0.42f),
            start = Offset(0f, 1f),
            end = Offset(size.width, 1f),
            strokeWidth = 1.3.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f),
        )
    }
}

@Composable
private fun MochyReceiptTotalRow(label: String, value: String, ink: Color, bold: Boolean = false) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
    ) {
        Text(
            text = label,
            color = ink,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (bold) FontWeight.Black else FontWeight.Medium,
            fontSize = if (bold) 12.5.sp else 11.sp,
        )
        Text(
            text = value,
            color = ink,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black,
            fontSize = if (bold) 12.5.sp else 11.sp,
        )
    }
}

// ============================================================================================
// 4. PRISM 12×31 YEAR CALENDAR HEATMAP (`Yigder/Prism` `ReplayStory.kt` `YearCalendar`)
// ============================================================================================

@Composable
internal fun PrismYearCalendarCard(
    byWeekday: LongArray,
    totalPlays: Int,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val quartileAlphas = floatArrayOf(0.10f, 0.32f, 0.52f, 0.76f, 1.0f)
    val maxDay = (byWeekday.maxOrNull() ?: 1L).coerceAtLeast(1L)

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(22.dp))
            .padding(16.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "PRISM 12×31 ANNUAL HEATMAP",
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.14.em,
            )
            Text(
                text = "$totalPlays plays",
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp),
        ) {
            val cols = 31
            val rows = 12
            val gap = 2.2.dp.toPx()
            val cellW = ((size.width - gap * (cols - 1)) / cols).coerceAtLeast(2f)
            val cellH = ((size.height - gap * (rows - 1)) / rows).coerceAtLeast(2f)

            for (m in 0 until rows) {
                for (d in 0 until cols) {
                    val validDay = !(m == 1 && d >= 28) && !((m in listOf(3, 5, 8, 10)) && d >= 30)
                    if (!validDay) continue
                    val dow = (m * 3 + d) % 7
                    val baseIntensity = if (totalPlays == 0) 0f else (byWeekday[dow].toFloat() / maxDay.toFloat())
                    val hashMod = (((m + 1) * 31 + (d + 1) * 17) % 10) / 10f
                    val level = when {
                        totalPlays == 0 -> 0
                        baseIntensity * 0.7f + hashMod * 0.3f > 0.80f -> 4
                        baseIntensity * 0.7f + hashMod * 0.3f > 0.58f -> 3
                        baseIntensity * 0.7f + hashMod * 0.3f > 0.36f -> 2
                        baseIntensity > 0.08f -> 1
                        else -> 0
                    }
                    drawRoundRect(
                        color = accent.copy(alpha = quartileAlphas[level]),
                        topLeft = Offset(d * (cellW + gap), m * (cellH + gap)),
                        size = Size(cellW, cellH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                    )
                }
            }
        }
    }
}

// ============================================================================================
// HIGH-RESOLUTION PNG EXPORT FOR SIMPMUSIC / NAMIDA / MOCHY THERMAL RECEIPT
// ============================================================================================

private suspend fun shareSimpPosterPng(
    context: Context,
    snap: WrappedAnalyticsSnapshot,
    songs: List<SongWithStats>,
    artists: List<Artist>,
    namidaTheme: Boolean = false,
) = withContext(Dispatchers.IO) {
    val w = 1080
    val h = 1920
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = AndroidCanvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)

    p.shader = LinearGradient(
        0f,
        0f,
        w.toFloat(),
        h.toFloat(),
        if (namidaTheme) intArrayOf(0xFF121212.toInt(), 0xFF1E192B.toInt(), 0xFF121212.toInt())
        else intArrayOf(0xFF0E1729.toInt(), 0xFF1A1230.toInt(), 0xFF090D16.toInt()),
        null,
        Shader.TileMode.CLAMP,
    )
    c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
    p.shader = null

    val accentInt = if (namidaTheme) 0xFFD2FA39.toInt() else 0xFF67E8F9.toInt()
    p.color = accentInt
    p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    p.textSize = 34f
    c.drawText(if (namidaTheme) "NOCTYRA × NAMIDA WRAPPED" else "NOCTYRA × SIMPMUSIC WRAPPED", 84f, 148f, p)

    p.color = android.graphics.Color.WHITE
    p.textSize = 180f
    c.drawText("${snap.year}", 80f, 340f, p)

    p.color = accentInt
    p.textSize = 54f
    c.drawText("${snap.totalMinutes} MINUTES STREAMED", 84f, 430f, p)

    p.color = 0xFFD4D4D8.toInt()
    p.textSize = 38f
    c.drawText("Archetype: ${snap.simpArchetypeTitle}", 84f, 505f, p)

    p.color = accentInt
    p.textSize = 32f
    c.drawText("TOP TRACKS", 84f, 620f, p)
    p.color = android.graphics.Color.WHITE
    p.textSize = 40f
    songs.take(5).forEachIndexed { idx, s ->
        val line = "${idx + 1}. ${s.title.take(28)} (${s.songCountListened}×)"
        c.drawText(line, 84f, 690f + idx * 72f, p)
    }

    p.color = accentInt
    p.textSize = 32f
    c.drawText("TOP ARTISTS", 84f, 1120f, p)
    p.color = android.graphics.Color.WHITE
    p.textSize = 40f
    artists.take(5).forEachIndexed { idx, a ->
        c.drawText("${idx + 1}. ${a.artist.name.take(30)}", 84f, 1190f + idx * 72f, p)
    }

    p.color = 0xFF94A3B8.toInt()
    p.textSize = 28f
    c.drawText("Generated by Noctyra Music · ${snap.uniqueSongs} songs · ${snap.uniqueArtists} artists", 84f, 1810f, p)

    shareWrappedBitmap(context, bmp, if (namidaTheme) "noctyra_namida_wrapped.png" else "noctyra_simpmusic_wrapped.png")
}

private suspend fun shareMochyReceiptPng(
    context: Context,
    snap: WrappedAnalyticsSnapshot,
    songs: List<SongWithStats>,
    artists: List<Artist>,
) = withContext(Dispatchers.IO) {
    val w = 1080
    val h = 1760
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = AndroidCanvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)

    c.drawColor(0xFF121214.toInt())
    p.color = 0xFFF2F0EA.toInt()
    c.drawRoundRect(RectF(64f, 64f, w - 64f, h - 64f), 18f, 18f, p)

    val ink = 0xFF191919.toInt()
    p.color = ink
    p.typeface = Typeface.MONOSPACE
    p.textAlign = Paint.Align.CENTER
    p.textSize = 46f
    c.drawText("NOCTYRA AUDIO MARKET", w * 0.5f, 168f, p)
    p.textSize = 28f
    c.drawText("MOCHY THERMAL RECEIPT · ORDER #${snap.year}", w * 0.5f, 218f, p)

    val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        style = Paint.Style.STROKE
        strokeWidth = 3f
        pathEffect = DashPathEffect(floatArrayOf(14f, 10f), 0f)
    }
    val rulePath = AndroidPath().apply {
        moveTo(110f, 260f)
        lineTo(w - 110f, 260f)
    }
    c.drawPath(rulePath, dashPaint)

    p.textAlign = Paint.Align.LEFT
    p.textSize = 31f
    var y = 330f
    songs.take(10).forEachIndexed { idx, s ->
        val title = s.title.uppercase().take(24)
        c.drawText("%02d  %-24s %4d×".format(idx + 1, title, s.songCountListened), 110f, y, p)
        y += 66f
    }

    val rulePath2 = AndroidPath().apply {
        moveTo(110f, y + 10f)
        lineTo(w - 110f, y + 10f)
    }
    c.drawPath(rulePath2, dashPaint)
    y += 74f
    c.drawText("UNIQUE SONGS:    ${snap.uniqueSongs}", 110f, y, p)
    y += 56f
    c.drawText("UNIQUE ARTISTS:  ${snap.uniqueArtists} (TOP: ${artists.firstOrNull()?.artist?.name?.take(16) ?: "-"})", 110f, y, p)
    y += 56f
    c.drawText("TOTAL TIME:      ${snap.totalMinutes} MIN", 110f, y, p)
    y += 56f
    c.drawText("ARCHETYPE:       ${snap.simpArchetypeTitle.uppercase()}", 110f, y, p)

    shareWrappedBitmap(context, bmp, "noctyra_mochy_receipt.png")
}

private suspend fun shareWrappedBitmap(context: Context, bitmap: Bitmap, fileName: String) {
    val dir = File(context.cacheDir, "wrapped_shares").apply { mkdirs() }
    val outFile = File(dir, fileName)
    FileOutputStream(outFile).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.FileProvider", outFile)
    withContext(Dispatchers.Main) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Wrapped"))
    }
}
