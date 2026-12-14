// Noctyra Music v1.10.0 — 1:1 Upstream Wrapped & Recap Engines
// 1. SimpMusic (maxrave-dev/SimpMusic — ui/screen/home/wrapped/):
//    Fullscreen 10-card HorizontalPager Editorial Reel, 6000ms segmented bars, 9:16 Share Poster
// 2. Namida Wrapped (bebrriko/Namida-wrapped — index.html, script.js, style.css):
//    Fullscreen 15-slide VerticalPager (100vh), bundled CircularStd 900/700, 2+3 Album Grid,
//    interactive #1 Song Quiz, and sharp-edged #F2F0E9 brutalist summary card
// 3. Mochy Thermal Receipt (realidkroo/Mochy-Music — RecapReceipt.kt):
//    ReceiptZigzagShape #F2F0EA paper, #191919 monospace ink, CODE-128 barcode & PNG share
// Licensed under GPL-3.0

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.LocalPlayerAwareWindowInsets
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.db.entities.Album
import moe.rukamori.archivetune.db.entities.Artist
import moe.rukamori.archivetune.db.entities.ListeningBySlot
import moe.rukamori.archivetune.db.entities.ListeningSummary
import moe.rukamori.archivetune.db.entities.Song
import moe.rukamori.archivetune.db.entities.SongWithStats
import moe.rukamori.archivetune.designsystem.R as DesignR
import moe.rukamori.archivetune.extensions.toMediaItem
import moe.rukamori.archivetune.models.toMediaMetadata
import moe.rukamori.archivetune.playback.queues.ListQueue
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.ui.screens.stats.StatsPeriodSelector
import moe.rukamori.archivetune.ui.screens.stats.StatsViewModel

/* ============================================================================
 * BUNDLED NAMIDA `CircularStd` FONT FAMILY (`CircularStd-Bold` & `CircularStd-Black`)
 * ============================================================================ */

private val NamidaCircularFont = FontFamily(
    Font(DesignR.font.namida_circular_bold, FontWeight.Normal),
    Font(DesignR.font.namida_circular_bold, FontWeight.Medium),
    Font(DesignR.font.namida_circular_bold, FontWeight.Bold),
    Font(DesignR.font.namida_circular_black, FontWeight.ExtraBold),
    Font(DesignR.font.namida_circular_black, FontWeight.Black),
)

private val NamidaBg = Color(0xFF0D0D0D)
private val NamidaLime = Color(0xFFD2FA39)
private val NamidaPurple = Color(0xFFB49BFF)
private val NamidaCardPaper = Color(0xFFF2F0E9)
private val NamidaCardInk = Color(0xFF121212)

/* ============================================================================
 * SHARED DATA MODEL & ANALYTICS SNAPSHOT
 * ============================================================================ */

private data class WrappedAlbumItem(
    val title: String,
    val artist: String,
    val thumbnailUrl: String?,
    val playCount: Int,
)

private data class WrappedEraBucket(
    val label: String,
    val share: Float,
)

private data class WrappedAnalyticsSnapshot(
    val year: Int,
    val totalMinutes: Long,
    val wholeDays: Long,
    val totalHoursFormatted: String,
    val totalPlays: Int,
    val uniqueSongs: Int,
    val uniqueArtists: Int,
    val byHour: LongArray,
    val byWeekday: LongArray,
    val peakHour: Int,
    val peakWeekdayIndex: Int,
    val peakWeekdayName: String,
    val peakDayPlaysEst: Int,
    val typicalDayPlaysEst: Int,
    // Morning (06-11), Day (12-17), Evening (18-23), Night (00-05)
    val periodShares: FloatArray,
    // SimpMusic 5-axis radar [0f..1f]: Consistency, Discovery, Diversity, Replay, Concentration
    val radarAxes: FloatArray,
    val archetypeShortName: String,
    val archetypeDescription: String,
    val loyaltyPct: Int,
    val replayRatio: Double,
    val eraBuckets: List<WrappedEraBucket>,
)

private val WeekdayNames = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

private fun formatInt(n: Number): String = NumberFormat.getIntegerInstance(Locale.US).format(n.toLong())

private fun formatHoursMins(ms: Long): String {
    val totalMins = (ms / 60_000L).coerceAtLeast(0L)
    val h = totalMins / 60L
    val m = totalMins % 60L
    return if (h > 0L) "${h}h ${m}m" else "${m}m"
}

private fun deriveVibrantSeedAccent(seedKey: String): Color {
    val palettes = listOf(
        Color(0xFFFF6B4A),
        Color(0xFF5CE1E6),
        Color(0xFFD2FA39),
        Color(0xFFFFB84D),
        Color(0xFFB49BFF),
        Color(0xFFFF5E99),
        Color(0xFF4ADE80),
    )
    return palettes[abs(seedKey.hashCode()) % palettes.size]
}

private fun computeWrappedAnalytics(
    summary: ListeningSummary,
    artists: List<Artist>,
    topSongs: List<SongWithStats>,
    songsEntities: List<Song>,
    hourSlots: List<ListeningBySlot>,
    daySlots: List<ListeningBySlot>,
): WrappedAnalyticsSnapshot {
    val byHour = LongArray(24)
    hourSlots.forEach { if (it.slot in 0..23) byHour[it.slot] = it.timeListened }
    val byWeekday = LongArray(7)
    daySlots.forEach { if (it.slot in 0..6) byWeekday[it.slot] = it.timeListened }

    val totalMs = summary.totalTimeListened.coerceAtLeast(0L)
    val totalMinutes = totalMs / 60_000L
    val wholeDays = totalMinutes / (60L * 24L)
    val plays = summary.totalPlayCount.coerceAtLeast(1)
    val uniqueSongs = summary.uniqueSongsCount.coerceAtLeast(1)
    val uniqueArtists = summary.uniqueArtistsCount.coerceAtLeast(1)

    val activeDays = byWeekday.count { it > 0L }
    val consistency = (activeDays / 7f).coerceIn(0.24f, 1f)
    val discovery = ((uniqueSongs.toFloat() / plays.toFloat()) * 1.35f).coerceIn(0.20f, 1f)
    val diversity = ((uniqueArtists.toFloat() / uniqueSongs.toFloat()) * 1.45f).coerceIn(0.22f, 1f)
    val replayRatio = plays.toDouble() / uniqueSongs.toDouble()
    val replay = (replayRatio / 4.5).toFloat().coerceIn(0.20f, 1f)

    val top5ArtistsMs = artists.take(5).sumOf { (it.timeListened ?: 0).toLong() * 1000L }
    val loyaltyPct = if (totalMs > 0L) {
        ((top5ArtistsMs.toDouble() / totalMs.toDouble()) * 100.0).roundToInt().coerceIn(12, 98)
    } else 58
    val concentration = (loyaltyPct / 100f).coerceIn(0.22f, 1f)

    val axes = floatArrayOf(consistency, discovery, diversity, replay, concentration)
    val maxIdx = axes.indices.maxByOrNull { axes[it] } ?: 0
    val (archShort, archDesc) = when (maxIdx) {
        1 -> "Explorer" to "You spun ${formatInt(uniqueSongs)} distinct songs this year, rarely settling on the same rotation twice."
        2 -> "Omnivore" to "Your library spanned ${formatInt(uniqueArtists)} different artists across wide-open sonic territory."
        3 -> "Deep Diver" to "When a song connects, you stay with it — averaging ${"%.1f".format(replayRatio)} plays per track."
        4 -> "Devotee" to "$loyaltyPct% of your total listening time went straight to your top five artists."
        else -> "Regular" to "Music anchored $activeDays days of your week with steady, unbroken momentum."
    }

    val peakHour = byHour.indices.maxByOrNull { byHour[it] } ?: 21
    val peakWd = byWeekday.indices.maxByOrNull { byWeekday[it] } ?: 5
    val totalWdMs = byWeekday.sum().coerceAtLeast(1L)
    val avgWdMs = (totalWdMs / 7L).coerceAtLeast(1L)
    val typicalDayPlays = (plays / 30).coerceAtLeast(4)
    val peakRatio = (byWeekday[peakWd].toDouble() / avgWdMs.toDouble()).coerceIn(1.4, 4.2)
    val peakDayPlays = (typicalDayPlays * peakRatio).roundToInt().coerceAtLeast(typicalDayPlays + 3)

    val morningMs = (6..11).sumOf { byHour[it] }
    val dayMs = (12..17).sumOf { byHour[it] }
    val eveningMs = (18..23).sumOf { byHour[it] }
    val nightMs = (0..5).sumOf { byHour[it] }
    val sumPeriod = (morningMs + dayMs + eveningMs + nightMs).coerceAtLeast(1L).toFloat()
    val periodShares = if (morningMs + dayMs + eveningMs + nightMs > 0L) {
        floatArrayOf(morningMs / sumPeriod, dayMs / sumPeriod, eveningMs / sumPeriod, nightMs / sumPeriod)
    } else {
        floatArrayOf(0.16f, 0.28f, 0.36f, 0.20f)
    }

    // Build decade buckets from real song release years when available, else rotation depth buckets
    val yearCounts = mutableMapOf<Int, Int>()
    songsEntities.forEach { s ->
        val y = s.song.year
        if (y != null && y in 1950..2035) {
            val dec = if (y < 1970) 1960 else (y / 10) * 10
            yearCounts[dec] = (yearCounts[dec] ?: 0) + 1
        }
    }
    val eraBuckets = if (yearCounts.size >= 2) {
        val totalTagged = yearCounts.values.sum().coerceAtLeast(1).toFloat()
        yearCounts.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { (dec, cnt) ->
                val lbl = if (dec <= 1960) "Before 1970" else "${dec}s"
                WrappedEraBucket(lbl, (cnt / totalTagged).coerceIn(0.03f, 0.92f))
            }
    } else {
        // Honest Top-Track Concentration distribution when metadata lacks release years
        val top1Plays = topSongs.firstOrNull()?.songCountListened ?: 1
        val top5Plays = topSongs.take(5).sumOf { it.songCountListened }.coerceAtLeast(top1Plays)
        val top15Plays = topSongs.take(15).sumOf { it.songCountListened }.coerceAtLeast(top5Plays)
        val totalP = plays.coerceAtLeast(top15Plays).toFloat()
        val s1 = (top1Plays / totalP).coerceIn(0.08f, 0.55f)
        val s2 = ((top5Plays - top1Plays).coerceAtLeast(1) / totalP).coerceIn(0.12f, 0.45f)
        val s3 = ((top15Plays - top5Plays).coerceAtLeast(1) / totalP).coerceIn(0.10f, 0.35f)
        val s4 = (1f - s1 - s2 - s3).coerceIn(0.06f, 0.50f)
        val norm = s1 + s2 + s3 + s4
        listOf(
            WrappedEraBucket("Heavy Rotation", s2 / norm),
            WrappedEraBucket("Deep Catalogue", s4 / norm),
            WrappedEraBucket("Core Favorites", s3 / norm),
            WrappedEraBucket("#1 Obsession", s1 / norm),
        ).sortedByDescending { it.share }
    }

    return WrappedAnalyticsSnapshot(
        year = LocalDate.now().year,
        totalMinutes = totalMinutes,
        wholeDays = wholeDays,
        totalHoursFormatted = formatHoursMins(totalMs),
        totalPlays = summary.totalPlayCount,
        uniqueSongs = summary.uniqueSongsCount,
        uniqueArtists = summary.uniqueArtistsCount,
        byHour = byHour,
        byWeekday = byWeekday,
        peakHour = peakHour,
        peakWeekdayIndex = peakWd,
        peakWeekdayName = WeekdayNames[peakWd],
        peakDayPlaysEst = peakDayPlays,
        typicalDayPlaysEst = typicalDayPlays,
        periodShares = periodShares,
        radarAxes = axes,
        archetypeShortName = archShort,
        archetypeDescription = archDesc,
        loyaltyPct = loyaltyPct,
        replayRatio = replayRatio,
        eraBuckets = eraBuckets,
    )
}

/* ============================================================================
 * COMPACT ENGINE SWITCHER HEADER CHIP ROW (Shared by Fullscreen Engines)
 * ============================================================================ */

@Composable
private fun CompactWrappedEngineBar(
    activeEngine: Int,
    accent: Color,
    onBack: () -> Unit,
    onSwitchEngine: (Int) -> Unit,
    trailingAction: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
                .clickable(onClick = onBack),
        ) {
            Icon(
                painter = painterResource(R.drawable.arrow_back),
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(17.dp),
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
        ) {
            listOf(
                0 to "SimpMusic",
                1 to "Namida",
                4 to "Receipt",
                2 to "Prism",
                3 to "NomaTune",
            ).forEach { (idx, title) ->
                val selected = idx == activeEngine
                val inkOnAccent = if (accent.luminance() > 0.45f) Color(0xFF0A0B0E) else Color.White
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) accent else Color.White.copy(alpha = 0.09f))
                        .clickable { onSwitchEngine(idx) }
                        .padding(horizontal = 10.dp, vertical = 4.5.dp),
                ) {
                    Text(
                        text = title,
                        maxLines = 1,
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (selected) inkOnAccent else Color.White.copy(alpha = 0.75f),
                        ),
                    )
                }
            }
        }

        trailingAction?.invoke()
    }
}

/* ============================================================================
 * 1. SIMPMUSIC 1:1 WRAPPED REEL (`maxrave-dev/SimpMusic` `WrappedScreen.kt` + 10 Cards)
 * ============================================================================ */

private object SimpTokens {
    val Ground = Color(0xFF0A0B0E)
    val ContainerHigh = Color(0xFF1E212B)
    val ContainerMid = Color(0xFF171922)
    val ContainerLow = Color(0xFF12141B)
    val ScreenPadding = 22.dp
    val HeaderClearance = 82.dp
    val FooterClearance = 72.dp
    const val CardAdvanceMs = 6_000L
    const val ShareCardAdvanceMs = 30_000L
}

private fun Modifier.simpCrtScanlines(): Modifier = this.drawWithContent {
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
private fun SimpWrappedEyebrow(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(Locale.ROOT),
        style = TextStyle(
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.22.em,
            color = accent,
        ),
        modifier = modifier,
    )
}

@Composable
internal fun SimpMusicAuthenticWrappedContent(
    navController: NavController,
    viewModel: StatsViewModel,
    storyOpen: Boolean,
    onStoryOpenChange: (Boolean) -> Unit,
    activeEngine: Int = 0,
    onSwitchEngine: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val playerConnection = LocalPlayerConnection.current

    val mostPlayedSongs by viewModel.mostPlayedSongs.collectAsStateWithLifecycle()
    val mostPlayedSongsStats by viewModel.mostPlayedSongsStats.collectAsStateWithLifecycle()
    val mostPlayedArtists by viewModel.mostPlayedArtists.collectAsStateWithLifecycle()
    val mostPlayedAlbums by viewModel.mostPlayedAlbums.collectAsStateWithLifecycle()
    val listeningByHour by viewModel.listeningByHour.collectAsStateWithLifecycle()
    val listeningByDayOfWeek by viewModel.listeningByDayOfWeek.collectAsStateWithLifecycle()
    val listeningSummary by viewModel.listeningSummary.collectAsStateWithLifecycle()

    val songArtistMap = remember(mostPlayedSongs) {
        mostPlayedSongs.associate { song -> song.id to song.artists.joinToString { it.name } }
    }
    val songEntityMap = remember(mostPlayedSongs) {
        mostPlayedSongs.associateBy { it.id }
    }

    val albumItems = remember(mostPlayedAlbums, mostPlayedSongsStats, songArtistMap) {
        if (mostPlayedAlbums.isNotEmpty()) {
            mostPlayedAlbums.take(5).map { alb: Album ->
                WrappedAlbumItem(
                    title = alb.album.title,
                    artist = alb.artists.joinToString { it.name },
                    thumbnailUrl = alb.album.thumbnailUrl,
                    playCount = alb.album.songCount,
                )
            }
        } else {
            mostPlayedSongsStats.take(5).map { s ->
                WrappedAlbumItem(
                    title = s.title,
                    artist = songArtistMap[s.id].orEmpty(),
                    thumbnailUrl = s.thumbnailUrl,
                    playCount = s.songCountListened,
                )
            }
        }
    }

    val snap = remember(
        listeningSummary,
        mostPlayedArtists,
        mostPlayedSongsStats,
        mostPlayedSongs,
        listeningByHour,
        listeningByDayOfWeek,
    ) {
        computeWrappedAnalytics(
            summary = listeningSummary,
            artists = mostPlayedArtists,
            topSongs = mostPlayedSongsStats,
            songsEntities = mostPlayedSongs,
            hourSlots = listeningByHour,
            daySlots = listeningByDayOfWeek,
        )
    }

    val totalPages = 10
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    var isHolding by remember { mutableStateOf(false) }
    var pageProgress by remember { mutableFloatStateOf(0f) }

    // Per-card vibrant accent seeded from the card's hero cover / artist
    val rawAccent = remember(pagerState.currentPage, mostPlayedSongsStats, mostPlayedArtists, albumItems) {
        val seed = when (pagerState.currentPage) {
            2 -> mostPlayedSongsStats.firstOrNull()?.title ?: "tracks"
            3 -> mostPlayedArtists.firstOrNull()?.artist?.name ?: "artists"
            4 -> albumItems.firstOrNull()?.title ?: "albums"
            5 -> "clock_${snap.peakHour}"
            7 -> snap.archetypeShortName
            else -> mostPlayedSongsStats.firstOrNull()?.id ?: "simp_2026"
        }
        deriveVibrantSeedAccent(seed)
    }
    val accent by animateColorAsState(
        targetValue = rawAccent,
        animationSpec = tween(480, easing = FastOutSlowInEasing),
        label = "SimpReelAccent",
    )

    // Auto-advance timer (`6_000ms` per card, `30_000ms` on Share card, pauses on finger hold or drag)
    LaunchedEffect(pagerState.settledPage, isHolding, pagerState.isScrollInProgress) {
        pageProgress = 0f
        val durationMs = if (pagerState.settledPage == totalPages - 1) {
            SimpTokens.ShareCardAdvanceMs
        } else {
            SimpTokens.CardAdvanceMs
        }
        var elapsedMs = 0f
        var lastNanos = withFrameNanos { it }
        while (isActive && elapsedMs < durationMs) {
            val now = withFrameNanos { it }
            val dtMs = ((now - lastNanos) / 1_000_000f).coerceIn(0f, 100f)
            lastNanos = now
            if (!isHolding && !pagerState.isScrollInProgress) {
                elapsedMs += dtMs
                pageProgress = (elapsedMs / durationMs).coerceIn(0f, 1f)
            }
        }
        if (elapsedMs >= durationMs && pagerState.settledPage < totalPages - 1) {
            pagerState.animateScrollToPage(pagerState.settledPage + 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SimpTokens.Ground)
            .simpCrtScanlines()
            .pointerInput(totalPages) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downTime = System.currentTimeMillis()
                    val downPos = down.position
                    isHolding = true
                    val up = waitForUpOrCancellation()
                    isHolding = false
                    if (up != null) {
                        val dt = System.currentTimeMillis() - downTime
                        val moved = (up.position - downPos).getDistance()
                        // Tap left 26% or right 26% outside header/footer to step cards cleanly
                        val inBody = up.position.y > 110.dp.toPx() && up.position.y < (size.height - 96.dp.toPx())
                        if (dt < 260L && moved < 18.dp.toPx() && inBody) {
                            if (up.position.x < size.width * 0.26f && pagerState.currentPage > 0) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            } else if (up.position.x > size.width * 0.74f && pagerState.currentPage < totalPages - 1) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        }
                    }
                }
            },
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val cardModifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = SimpTokens.HeaderClearance, bottom = SimpTokens.FooterClearance)

            when (page) {
                0 -> SimpCard01Opening(
                    snap = snap,
                    songs = mostPlayedSongsStats,
                    albums = albumItems,
                    accent = accent,
                    modifier = cardModifier,
                )
                1 -> SimpCard02Minutes(
                    snap = snap,
                    heroCover = mostPlayedSongsStats.firstOrNull()?.thumbnailUrl,
                    accent = accent,
                    modifier = cardModifier,
                )
                2 -> SimpCard03TopTracks(
                    songs = mostPlayedSongsStats,
                    artistMap = songArtistMap,
                    accent = accent,
                    onPlaySong = { songId ->
                        songEntityMap[songId]?.let { entity ->
                            playerConnection?.playQueue(
                                ListQueue(
                                    title = "Wrapped #1",
                                    items = listOf(entity.toMediaMetadata().toMediaItem()),
                                )
                            )
                        }
                    },
                    modifier = cardModifier,
                )
                3 -> SimpCard04TopArtists(
                    artists = mostPlayedArtists,
                    accent = accent,
                    modifier = cardModifier,
                )
                4 -> SimpCard05TopAlbumsMosaic(
                    albums = albumItems,
                    accent = accent,
                    modifier = cardModifier,
                )
                5 -> SimpCard06Clock24h(
                    snap = snap,
                    accent = accent,
                    modifier = cardModifier,
                )
                6 -> SimpCard07BiggestDay(
                    snap = snap,
                    topSong = mostPlayedSongsStats.firstOrNull(),
                    accent = accent,
                    modifier = cardModifier,
                )
                7 -> SimpCard08FingerprintType(
                    snap = snap,
                    accent = accent,
                    modifier = cardModifier,
                )
                8 -> SimpCard09ErasStack(
                    snap = snap,
                    accent = accent,
                    modifier = cardModifier,
                )
                else -> SimpCard10SharePoster(
                    snap = snap,
                    songs = mostPlayedSongsStats,
                    artists = mostPlayedArtists,
                    accent = accent,
                    modifier = cardModifier,
                )
            }
        }

        // Top Glass Header Chrome (Segmented Progress Bars + Engine Bar)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(SimpTokens.Ground.copy(alpha = 0.88f), Color.Transparent)
                    )
                )
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                for (i in 0 until totalPages) {
                    val fill = when {
                        i < pagerState.currentPage -> 1f
                        i == pagerState.currentPage -> pageProgress
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.8.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fill)
                                .fillMaxHeight()
                                .background(Color.White),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            CompactWrappedEngineBar(
                activeEngine = activeEngine,
                accent = accent,
                onBack = { navController.navigateUp() },
                onSwitchEngine = onSwitchEngine,
            )
        }

        // Bottom SimpMusic Footer (`72.dp` clearance: Card counter + Share button)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, SimpTokens.Ground.copy(alpha = 0.94f))
                    )
                )
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = SimpTokens.ScreenPadding, vertical = 12.dp),
        ) {
            Text(
                text = "%02d / %02d  ·  SIMPMUSIC REEL".format(pagerState.currentPage + 1, totalPages),
                style = TextStyle(
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.16.em,
                    color = Color.White.copy(alpha = 0.54f),
                ),
            )
            val inkOnAccent = if (accent.luminance() > 0.45f) SimpTokens.Ground else Color.White
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(accent)
                    .clickable {
                        scope.launch {
                            shareSimpEditorialPosterPng(context, snap, mostPlayedSongsStats, mostPlayedArtists)
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.share),
                    contentDescription = "Share",
                    tint = inkOnAccent,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Share",
                    style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = inkOnAccent),
                )
            }
        }
    }
}

/* --- SimpMusic Card 01: Full-Bleed 3×4 Sleeve Mosaic + Giant Year --- */
@Composable
private fun SimpCard01Opening(
    snap: WrappedAnalyticsSnapshot,
    songs: List<SongWithStats>,
    albums: List<WrappedAlbumItem>,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val urls = remember(songs, albums) {
        val pool = (albums.mapNotNull { it.thumbnailUrl } + songs.mapNotNull { it.thumbnailUrl }).distinct()
        if (pool.isEmpty()) List(12) { null } else List(12) { idx -> pool[idx % pool.size] }
    }
    Box(modifier = modifier.background(SimpTokens.Ground)) {
        // 3 columns × 4 rows flush mosaic behind SimpMusic's vertical scrim
        Column(modifier = Modifier.fillMaxSize()) {
            for (r in 0 until 4) {
                Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    for (c in 0 until 3) {
                        val u = urls[r * 3 + c]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(SimpTokens.ContainerMid),
                        ) {
                            if (u != null) {
                                AsyncImage(
                                    model = u,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.00f to SimpTokens.Ground.copy(alpha = 0.42f),
                        0.48f to SimpTokens.Ground.copy(alpha = 0.72f),
                        0.82f to SimpTokens.Ground.copy(alpha = 0.95f),
                        1.00f to SimpTokens.Ground,
                    )
                ),
        )

        Column(
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = SimpTokens.ScreenPadding, vertical = 20.dp),
        ) {
            SimpWrappedEyebrow("YOUR YEAR IN MUSIC", accent)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${snap.year}",
                style = TextStyle(
                    fontSize = 102.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 96.sp,
                    letterSpacing = (-0.045).em,
                    color = Color.White,
                ),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "${formatInt(snap.totalPlays)} plays across ${formatInt(snap.uniqueSongs)} songs and ${formatInt(snap.uniqueArtists)} artists.",
                style = TextStyle(
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = Color.White.copy(alpha = 0.80f),
                ),
            )
        }
    }
}

/* --- SimpMusic Card 02: Horizontal Artwork Band + Giant Minutes Figure --- */
@Composable
private fun SimpCard02Minutes(
    snap: WrappedAnalyticsSnapshot,
    heroCover: String?,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.background(SimpTokens.Ground)) {
        Spacer(modifier = Modifier.weight(0.9f))
        SimpWrappedEyebrow(
            text = "TIME SPENT LISTENING",
            accent = accent,
            modifier = Modifier.padding(horizontal = SimpTokens.ScreenPadding),
        )
        Spacer(modifier = Modifier.height(22.dp))

        // Hard-cut artwork band (`0.40 -> 0.62 -> 0.78` scrim)
        Box(modifier = Modifier.fillMaxWidth()) {
            if (heroCover != null) {
                AsyncImage(
                    model = heroCover,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            } else {
                Box(modifier = Modifier.matchParentSize().background(SimpTokens.ContainerHigh))
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.00f to SimpTokens.Ground.copy(alpha = 0.40f),
                            0.46f to SimpTokens.Ground.copy(alpha = 0.62f),
                            1.00f to SimpTokens.Ground.copy(alpha = 0.78f),
                        )
                    ),
            )
            Column(
                modifier = Modifier.padding(start = SimpTokens.ScreenPadding, end = 16.dp, top = 14.dp, bottom = 24.dp),
            ) {
                Text(
                    text = formatInt(snap.totalMinutes),
                    maxLines = 1,
                    style = TextStyle(
                        fontSize = if (snap.totalMinutes >= 100_000L) 68.sp else 88.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 86.sp,
                        letterSpacing = (-0.045).em,
                        color = Color.White,
                    ),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "MINUTES",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.34.em,
                        color = accent,
                    ),
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.55f))
        Text(
            text = "That's ${formatInt(snap.wholeDays)} whole days (${snap.totalHoursFormatted}) of uninterrupted sound.",
            style = TextStyle(
                fontSize = 15.sp,
                lineHeight = 23.sp,
                color = Color.White.copy(alpha = 0.78f),
            ),
            modifier = Modifier.padding(horizontal = SimpTokens.ScreenPadding),
        )
        Spacer(modifier = Modifier.weight(0.9f))
    }
}

/* --- SimpMusic Card 03: Top Half #1 Track Bleed + Runners-Up 02..05 --- */
@Composable
private fun SimpCard03TopTracks(
    songs: List<SongWithStats>,
    artistMap: Map<String, String>,
    accent: Color,
    onPlaySong: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val leader = songs.firstOrNull()
    val runnersUp = songs.drop(1).take(4)

    Box(modifier = modifier.background(SimpTokens.Ground)) {
        if (leader != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .fillMaxHeight(0.54f),
            ) {
                AsyncImage(
                    model = leader.thumbnailUrl,
                    contentDescription = leader.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.00f to SimpTokens.Ground.copy(alpha = 0.28f),
                                0.55f to SimpTokens.Ground.copy(alpha = 0.68f),
                                1.00f to SimpTokens.Ground,
                            )
                        ),
                )
            }

            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.height(10.dp))
                SimpWrappedEyebrow(
                    text = "YOUR TOP TRACKS",
                    accent = accent,
                    modifier = Modifier.padding(horizontal = SimpTokens.ScreenPadding),
                )
                Spacer(modifier = Modifier.weight(1f))

                // #1 Hero Title + Play Pill
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlaySong(leader.id) }
                        .padding(horizontal = SimpTokens.ScreenPadding),
                ) {
                    Text(
                        text = leader.title,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 38.sp,
                            letterSpacing = (-0.025).em,
                            color = Color.White,
                        ),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = buildString {
                            val art = artistMap[leader.id].orEmpty()
                            if (art.isNotBlank()) append("$art  ·  ")
                            append("${formatInt(leader.songCountListened)} plays")
                        },
                        style = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = accent),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // 02..05 Runners-Up (`30.dp` square sleeves)
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SimpTokens.ScreenPadding)
                        .padding(bottom = 14.dp),
                ) {
                    runnersUp.forEachIndexed { idx, track ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlaySong(track.id) },
                        ) {
                            Text(
                                text = "%02d".format(idx + 2),
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White.copy(alpha = 0.46f),
                                ),
                            )
                            AsyncImage(
                                model = track.thumbnailUrl,
                                contentDescription = track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SimpTokens.ContainerHigh),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White),
                                )
                                val sub = artistMap[track.id].orEmpty()
                                if (sub.isNotBlank()) {
                                    Text(
                                        text = sub,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.58f)),
                                    )
                                }
                            }
                            Text(
                                text = "${formatInt(track.songCountListened)} plays",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White.copy(alpha = 0.62f),
                                ),
                            )
                        }
                    }
                }
            }
        } else {
            SimpEmptyCardPlaceholder("YOUR TOP TRACKS", "Listen to songs to unlock your Top Tracks chart.", accent)
        }
    }
}

/* --- SimpMusic Card 04: 70% Deep Portrait Crop + Circular Artist Runners-Up --- */
@Composable
private fun SimpCard04TopArtists(
    artists: List<Artist>,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val leader = artists.firstOrNull()
    val runnersUp = artists.drop(1).take(4)

    Box(modifier = modifier.background(SimpTokens.Ground)) {
        if (leader != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .fillMaxHeight(0.68f),
            ) {
                AsyncImage(
                    model = leader.artist.thumbnailUrl,
                    contentDescription = leader.artist.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.00f to SimpTokens.Ground.copy(alpha = 0.25f),
                                0.58f to SimpTokens.Ground.copy(alpha = 0.68f),
                                1.00f to SimpTokens.Ground,
                            )
                        ),
                )
            }

            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.height(10.dp))
                SimpWrappedEyebrow(
                    text = "YOUR TOP ARTISTS",
                    accent = accent,
                    modifier = Modifier.padding(horizontal = SimpTokens.ScreenPadding),
                )
                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = leader.artist.name,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 46.sp,
                        letterSpacing = (-0.025).em,
                        color = Color.White,
                    ),
                    modifier = Modifier.padding(horizontal = SimpTokens.ScreenPadding),
                )
                Spacer(modifier = Modifier.height(8.dp))
                val leaderMs = (leader.timeListened ?: 0).toLong() * 1000L
                Text(
                    text = buildAnnotatedString {
                        append("${formatInt(leader.songCount)} tracks  ·  ${formatHoursMins(leaderMs)}  ·  ")
                        withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) {
                            append("#1 Artist of the Year")
                        }
                    },
                    style = TextStyle(fontSize = 13.sp, color = Color.White.copy(alpha = 0.72f)),
                    modifier = Modifier.padding(horizontal = SimpTokens.ScreenPadding),
                )

                Spacer(modifier = Modifier.height(22.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SimpTokens.ScreenPadding)
                        .padding(bottom = 14.dp),
                ) {
                    runnersUp.forEachIndexed { idx, artist ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "%02d".format(idx + 2),
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White.copy(alpha = 0.46f),
                                ),
                            )
                            AsyncImage(
                                model = artist.artist.thumbnailUrl,
                                contentDescription = artist.artist.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(SimpTokens.ContainerHigh),
                            )
                            Text(
                                text = artist.artist.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White),
                                modifier = Modifier.weight(1f),
                            )
                            val ms = (artist.timeListened ?: 0).toLong() * 1000L
                            Text(
                                text = formatHoursMins(ms),
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White.copy(alpha = 0.62f),
                                ),
                            )
                        }
                    }
                }
            }
        } else {
            SimpEmptyCardPlaceholder("YOUR TOP ARTISTS", "Listen to artists to populate your portrait reel.", accent)
        }
    }
}

/* --- SimpMusic Card 05: Hole-Free Flush Sleeve Mosaic (`WrappedTopAlbumsCard.kt`) --- */
@Composable
private fun SimpCard05TopAlbumsMosaic(
    albums: List<WrappedAlbumItem>,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val leader = albums.firstOrNull()
    val runnersUp = albums.drop(1).take(4)

    Box(modifier = modifier.background(SimpTokens.Ground)) {
        if (leader != null) {
            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.height(38.dp))
                Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    // #1 Banner at 2.0f weight with lower-third caption inside the sleeve
                    Box(modifier = Modifier.fillMaxWidth().weight(2f)) {
                        AsyncImage(
                            model = leader.thumbnailUrl,
                            contentDescription = leader.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().background(SimpTokens.ContainerHigh),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.00f to Color.Transparent,
                                        0.30f to Color.Transparent,
                                        0.62f to SimpTokens.Ground.copy(alpha = 0.62f),
                                        1.00f to SimpTokens.Ground.copy(alpha = 0.94f),
                                    )
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = SimpTokens.ScreenPadding, vertical = 14.dp),
                        ) {
                            Text(
                                text = leader.title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White),
                            )
                            if (leader.artist.isNotBlank()) {
                                Text(
                                    text = leader.artist,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(fontSize = 13.sp, color = Color.White.copy(alpha = 0.72f)),
                                )
                            }
                        }
                    }

                    // Flush zero-gap rows of 2 sleeves underneath
                    runnersUp.chunked(2).forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                            row.forEach { alb ->
                                AsyncImage(
                                    model = alb.thumbnailUrl,
                                    contentDescription = alb.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(SimpTokens.ContainerMid),
                                )
                            }
                        }
                    }
                }
            }

            // Bottom 110dp ground fade so sleeves clear the footer cleanly
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(
                        Brush.verticalGradient(
                            0.00f to Color.Transparent,
                            0.70f to SimpTokens.Ground,
                            1.00f to SimpTokens.Ground,
                        )
                    ),
            )

            SimpWrappedEyebrow(
                text = "RECORDS ON ROTATION",
                accent = accent,
                modifier = Modifier.padding(horizontal = SimpTokens.ScreenPadding, vertical = 10.dp),
            )
        } else {
            SimpEmptyCardPlaceholder("RECORDS ON ROTATION", "Play albums to build your sleeve mosaic.", accent)
        }
    }
}

/* --- SimpMusic Card 06: 24-Wedge Radial Clock (`WrappedClockCard.kt`) --- */
@Composable
private fun SimpCard06Clock24h(
    snap: WrappedAnalyticsSnapshot,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val persona = when (snap.peakHour) {
        in 5..11 -> "Morning Listener"
        in 12..16 -> "Afternoon Listener"
        in 17..21 -> "Evening Listener"
        else -> "Late-Night Listener"
    }

    Column(
        modifier = modifier
            .background(SimpTokens.Ground)
            .padding(horizontal = SimpTokens.ScreenPadding),
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        SimpWrappedEyebrow("WHEN YOU LISTENED", accent)

        BoxWithConstraints(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            val dialSize = min(maxWidth, maxHeight).coerceAtMost(290.dp)
            Canvas(modifier = Modifier.size(dialSize)) {
                val maxVal = (snap.byHour.maxOrNull() ?: 1L).coerceAtLeast(1L).toFloat()
                val outerMaxR = size.minDimension * 0.44f
                val innerR = size.minDimension * 0.17f
                val sweepPerHour = 360f / 24f

                // Reference ring
                drawCircle(
                    color = Color.White.copy(alpha = 0.07f),
                    radius = outerMaxR,
                    style = Stroke(width = 1.dp.toPx()),
                )

                for (h in 0 until 24) {
                    val norm = if (snap.byHour.sum() > 0L) {
                        (snap.byHour[h] / maxVal).coerceIn(0.14f, 1f)
                    } else {
                        if (h == snap.peakHour) 1f else 0.25f
                    }
                    val wedgeR = innerR + (outerMaxR - innerR) * norm
                    val startDeg = -90f + h * sweepPerHour + 1.5f
                    val isPeak = h == snap.peakHour
                    drawArc(
                        color = if (isPeak) accent else Color.White.copy(alpha = 0.14f + 0.42f * norm),
                        startAngle = startDeg,
                        sweepAngle = sweepPerHour - 3f,
                        useCenter = true,
                        topLeft = Offset(center.x - wedgeR, center.y - wedgeR),
                        size = Size(wedgeR * 2f, wedgeR * 2f),
                    )
                }
                // Hollow center
                drawCircle(color = SimpTokens.Ground, radius = innerR)
            }
            Text(
                text = "%02d:00".format(snap.peakHour),
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = accent,
                ),
            )
        }

        Text(
            text = persona,
            style = TextStyle(
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 40.sp,
                letterSpacing = (-0.03).em,
                color = Color.White,
            ),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your heaviest hour hit around %02d:00 — when everything else quieted down and the music took over.".format(snap.peakHour),
            style = TextStyle(fontSize = 14.5.sp, lineHeight = 22.sp, color = Color.White.copy(alpha = 0.74f)),
        )
        Spacer(modifier = Modifier.height(18.dp))
    }
}

/* --- SimpMusic Card 07: Biggest Day Solid Two-Bar Block (`WrappedBiggestDayCard.kt`) --- */
@Composable
private fun SimpCard07BiggestDay(
    snap: WrappedAnalyticsSnapshot,
    topSong: SongWithStats?,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.background(SimpTokens.Ground)) {
        Spacer(modifier = Modifier.height(10.dp))
        SimpWrappedEyebrow(
            text = "YOUR BIGGEST DAY",
            accent = accent,
            modifier = Modifier.padding(horizontal = SimpTokens.ScreenPadding),
        )

        Spacer(modifier = Modifier.weight(1.2f))
        Text(
            text = snap.peakWeekdayName,
            style = TextStyle(
                fontSize = 58.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 58.sp,
                letterSpacing = (-0.035).em,
                color = Color.White,
            ),
            modifier = Modifier.padding(horizontal = SimpTokens.ScreenPadding),
        )

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = SimpTokens.ScreenPadding),
        ) {
            Text(
                text = "${formatInt(snap.peakDayPlaysEst)} plays",
                style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = accent),
                modifier = Modifier.alignByBaseline(),
            )
            Text(
                text = "against a typical day of ${formatInt(snap.typicalDayPlaysEst)}",
                style = TextStyle(fontSize = 14.sp, color = Color.White.copy(alpha = 0.72f)),
                modifier = Modifier.alignByBaseline(),
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Full-bleed solid two-bar comparison (`primary` vs `surfaceContainerHighest`)
        val typicalRatio = (snap.typicalDayPlaysEst.toFloat() / snap.peakDayPlaysEst.coerceAtLeast(1).toFloat()).coerceIn(0.18f, 0.75f)
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .padding(horizontal = SimpTokens.ScreenPadding),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(accent),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(typicalRatio)
                    .background(SimpTokens.ContainerHigh),
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        if (topSong != null) {
            Text(
                text = "Led by \"${topSong.title}\" (${formatInt(topSong.songCountListened)} total plays).",
                style = TextStyle(fontSize = 14.sp, lineHeight = 21.sp, color = Color.White.copy(alpha = 0.72f)),
                modifier = Modifier
                    .padding(horizontal = SimpTokens.ScreenPadding)
                    .padding(bottom = 18.dp),
            )
        }
    }
}

/* --- SimpMusic Card 08: 5-Axis Fingerprint Radar (`WrappedTypeCard.kt`) --- */
@Composable
private fun SimpCard08FingerprintType(
    snap: WrappedAnalyticsSnapshot,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val labels = remember { listOf("Consistency", "Discovery", "Diversity", "Replay", "Loyalty") }
    val polyPath = remember { Path() }
    val gridPath = remember { Path() }

    Column(
        modifier = modifier
            .background(SimpTokens.Ground)
            .padding(horizontal = SimpTokens.ScreenPadding),
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        SimpWrappedEyebrow("LISTENING FINGERPRINT", accent)

        BoxWithConstraints(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            val d = min(maxWidth, maxHeight).coerceAtMost(290.dp)
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(d)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val rMax = size.minDimension * 0.34f
                    // 3 concentric pentagons
                    listOf(0.35f, 0.68f, 1.0f).forEach { ring ->
                        gridPath.reset()
                        for (i in 0 until 5) {
                            val a = (-PI / 2.0 + i * (2.0 * PI / 5.0)).toFloat()
                            val pt = Offset(center.x + cos(a) * rMax * ring, center.y + sin(a) * rMax * ring)
                            if (i == 0) gridPath.moveTo(pt.x, pt.y) else gridPath.lineTo(pt.x, pt.y)
                        }
                        gridPath.close()
                        drawPath(gridPath, color = Color.White.copy(alpha = 0.12f), style = Stroke(width = 1.dp.toPx()))
                    }
                    // Spokes
                    for (i in 0 until 5) {
                        val a = (-PI / 2.0 + i * (2.0 * PI / 5.0)).toFloat()
                        drawLine(
                            color = Color.White.copy(alpha = 0.10f),
                            start = center,
                            end = Offset(center.x + cos(a) * rMax, center.y + sin(a) * rMax),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                    // Listener polygon
                    polyPath.reset()
                    for (i in 0 until 5) {
                        val a = (-PI / 2.0 + i * (2.0 * PI / 5.0)).toFloat()
                        val v = snap.radarAxes[i].coerceIn(0.18f, 1f)
                        val pt = Offset(center.x + cos(a) * rMax * v, center.y + sin(a) * rMax * v)
                        if (i == 0) polyPath.moveTo(pt.x, pt.y) else polyPath.lineTo(pt.x, pt.y)
                    }
                    polyPath.close()
                    drawPath(polyPath, color = accent.copy(alpha = 0.28f))
                    drawPath(
                        polyPath,
                        color = accent,
                        style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round),
                    )
                }

                // 5 perimeter axis labels
                labels.forEachIndexed { i, lbl ->
                    val angle = (-PI / 2.0 + i * (2.0 * PI / 5.0)).toFloat()
                    val radDp = d * 0.43f
                    Text(
                        text = lbl,
                        style = TextStyle(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.72f),
                        ),
                        modifier = Modifier.offset(
                            x = radDp * cos(angle),
                            y = radDp * sin(angle),
                        ),
                    )
                }
            }
        }

        Text(
            text = "The\n${snap.archetypeShortName}",
            style = TextStyle(
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 44.sp,
                letterSpacing = (-0.03).em,
                color = Color.White,
            ),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = snap.archetypeDescription,
            style = TextStyle(fontSize = 14.5.sp, lineHeight = 22.sp, color = Color.White.copy(alpha = 0.76f)),
        )
        Spacer(modifier = Modifier.height(18.dp))
    }
}

/* --- SimpMusic Card 09: Proportional Stacked Blocks (`WrappedDecadesCard.kt`) --- */
@Composable
private fun SimpCard09ErasStack(
    snap: WrappedAnalyticsSnapshot,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.background(SimpTokens.Ground)) {
        Spacer(modifier = Modifier.height(10.dp))
        SimpWrappedEyebrow(
            text = "HOW YOUR YEAR DIVIDED",
            accent = accent,
            modifier = Modifier.padding(horizontal = SimpTokens.ScreenPadding),
        )
        Spacer(modifier = Modifier.height(24.dp))

        Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
            snap.eraBuckets.forEachIndexed { rank, bucket ->
                SimpEraBarRow(bucket = bucket, rank = rank, accent = accent)
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "Computed across ${formatInt(snap.totalPlays)} total plays in ${snap.year}.",
            style = TextStyle(fontSize = 13.sp, color = Color.White.copy(alpha = 0.62f)),
            modifier = Modifier
                .padding(horizontal = SimpTokens.ScreenPadding)
                .padding(bottom = 18.dp),
        )
    }
}

@Composable
private fun ColumnScope.SimpEraBarRow(
    bucket: WrappedEraBucket,
    rank: Int,
    accent: Color,
) {
    val isWinner = rank == 0
    val bg = when (rank) {
        0 -> accent
        1 -> Color(0xFF232734)
        2 -> Color(0xFF1A1D27)
        else -> Color(0xFF13151D)
    }
    val fg = if (isWinner && accent.luminance() > 0.45f) SimpTokens.Ground else Color.White
    val pct = (bucket.share * 100f).roundToInt()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .weight((bucket.share + 0.085f).coerceAtLeast(0.10f))
            .background(bg)
            .padding(horizontal = SimpTokens.ScreenPadding),
    ) {
        Text(
            text = bucket.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontSize = if (isWinner) 22.sp else 16.sp,
                fontWeight = if (isWinner) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = fg,
            ),
        )
        Text(
            text = "$pct%",
            style = TextStyle(
                fontSize = if (isWinner) 22.sp else 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = fg,
            ),
        )
    }
}

/* --- SimpMusic Card 10: Framed 9:16 Share Summary Poster (`WrappedShareCard.kt`) --- */
@Composable
private fun SimpCard10SharePoster(
    snap: WrappedAnalyticsSnapshot,
    songs: List<SongWithStats>,
    artists: List<Artist>,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(SimpTokens.Ground)
            .padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(9f / 16f, matchHeightConstraintsFirst = true)
                .shadow(24.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0E1017))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(20.dp)),
        ) {
            // Top Artwork Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.34f),
            ) {
                AsyncImage(
                    model = songs.firstOrNull()?.thumbnailUrl ?: artists.firstOrNull()?.artist?.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().background(SimpTokens.ContainerHigh),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xFF0E1017))
                            )
                        ),
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Column {
                        Text(
                            text = "WRAPPED",
                            style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.24.em, color = accent),
                        )
                        Text(
                            text = "${snap.year}",
                            style = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = Color.White),
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = formatInt(snap.totalMinutes),
                            style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = accent),
                        )
                        Text(
                            text = "MINUTES",
                            style = TextStyle(fontSize = 8.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.2.em, color = Color.White.copy(alpha = 0.65f)),
                        )
                    }
                }
            }

            // Two-Column Top Songs & Top Artists
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.48f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "TOP TRACKS",
                        style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.18.em, color = accent),
                    )
                    songs.take(5).forEachIndexed { i, s ->
                        Text(
                            text = "${i + 1}  ${s.title}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White),
                        )
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "TOP ARTISTS",
                        style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.18.em, color = accent),
                    )
                    artists.take(5).forEachIndexed { i, a ->
                        Text(
                            text = "${i + 1}  ${a.artist.name}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White),
                        )
                    }
                }
            }

            // Bottom Archetype Strip
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "The ${snap.archetypeShortName}",
                    style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White),
                )
                Text(
                    text = "NOCTYRA MUSIC",
                    style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.18.em, color = accent),
                )
            }
        }
    }
}

@Composable
private fun SimpEmptyCardPlaceholder(title: String, message: String, accent: Color) {
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = SimpTokens.ScreenPadding),
    ) {
        SimpWrappedEyebrow(title, accent)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White),
        )
    }
}

/* ============================================================================
 * 2. NAMIDA WRAPPED 1:1 VERTICAL STORY (`bebrriko/Namida-wrapped`)
 *    15-Slide Fullscreen `VerticalPager` (`100vh`), `CircularStd` 900/700,
 *    Drifting `#D2FA39` & `#B49BFF` Orbs, `2+3` Album Grid, `#1 Song` Quiz,
 *    and Sharp-Edged Brutalist `#F2F0E9` `.summary-card`!
 * ============================================================================ */

@Composable
internal fun NamidaAuthenticWrappedContent(
    navController: NavController,
    viewModel: StatsViewModel,
    activeEngine: Int = 1,
    onSwitchEngine: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val playerConnection = LocalPlayerConnection.current

    val mostPlayedSongs by viewModel.mostPlayedSongs.collectAsStateWithLifecycle()
    val mostPlayedSongsStats by viewModel.mostPlayedSongsStats.collectAsStateWithLifecycle()
    val mostPlayedArtists by viewModel.mostPlayedArtists.collectAsStateWithLifecycle()
    val mostPlayedAlbums by viewModel.mostPlayedAlbums.collectAsStateWithLifecycle()
    val listeningByHour by viewModel.listeningByHour.collectAsStateWithLifecycle()
    val listeningByDayOfWeek by viewModel.listeningByDayOfWeek.collectAsStateWithLifecycle()
    val listeningSummary by viewModel.listeningSummary.collectAsStateWithLifecycle()

    val songArtistMap = remember(mostPlayedSongs) {
        mostPlayedSongs.associate { song -> song.id to song.artists.joinToString { it.name } }
    }
    val songEntityMap = remember(mostPlayedSongs) {
        mostPlayedSongs.associateBy { it.id }
    }

    val topCovers = remember(mostPlayedAlbums, mostPlayedSongsStats, songArtistMap) {
        if (mostPlayedAlbums.size >= 5) {
            mostPlayedAlbums.take(5).map { alb ->
                WrappedAlbumItem(
                    title = alb.album.title,
                    artist = alb.artists.joinToString { it.name },
                    thumbnailUrl = alb.album.thumbnailUrl,
                    playCount = alb.album.songCount,
                )
            }
        } else {
            mostPlayedSongsStats.take(5).map { s ->
                WrappedAlbumItem(
                    title = s.title,
                    artist = songArtistMap[s.id].orEmpty(),
                    thumbnailUrl = s.thumbnailUrl,
                    playCount = s.songCountListened,
                )
            }
        }
    }

    val snap = remember(
        listeningSummary,
        mostPlayedArtists,
        mostPlayedSongsStats,
        mostPlayedSongs,
        listeningByHour,
        listeningByDayOfWeek,
    ) {
        computeWrappedAnalytics(
            summary = listeningSummary,
            artists = mostPlayedArtists,
            topSongs = mostPlayedSongsStats,
            songsEntities = mostPlayedSongs,
            hourSlots = listeningByHour,
            daySlots = listeningByDayOfWeek,
        )
    }

    // Quiz state (`Namida-wrapped/script.js` `#1 Song` guesser)
    val quizOptions = remember(mostPlayedSongsStats) {
        val pool = mostPlayedSongsStats.take(4)
        pool.sortedBy { it.id.hashCode() }
    }
    var selectedQuizSongId by remember(mostPlayedSongsStats) { mutableStateOf<String?>(null) }
    val winningSongId = mostPlayedSongsStats.firstOrNull()?.id

    val slideCount = 15
    val vPagerState = rememberPagerState(initialPage = 0, pageCount = { slideCount })

    // Drifting Orb Positions per Slide (`updateBackground(index)` in `Namida-wrapped/script.js`)
    val orbShiftX1 by animateFloatAsState(
        targetValue = sin(vPagerState.currentPage * 0.85f) * 0.24f,
        animationSpec = tween(1400, easing = FastOutSlowInEasing),
        label = "NamidaOrbX1",
    )
    val orbShiftY1 by animateFloatAsState(
        targetValue = cos(vPagerState.currentPage * 0.65f) * 0.18f,
        animationSpec = tween(1400, easing = FastOutSlowInEasing),
        label = "NamidaOrbY1",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NamidaBg),
    ) {
        // Namida `.bg-container` with `.orb-1` (Lime/Warm) and `.orb-2` (Purple/Gold)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r1 = size.maxDimension * 0.72f
            val c1 = Offset(
                x = size.width * (0.18f + orbShiftX1),
                y = size.height * (0.16f + orbShiftY1),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NamidaLime.copy(alpha = 0.22f), Color.Transparent),
                    center = c1,
                    radius = r1,
                ),
                radius = r1,
                center = c1,
            )

            val r2 = size.maxDimension * 0.76f
            val c2 = Offset(
                x = size.width * (0.85f - orbShiftX1),
                y = size.height * (0.84f - orbShiftY1),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NamidaPurple.copy(alpha = 0.22f), Color.Transparent),
                    center = c2,
                    radius = r2,
                ),
                radius = r2,
                center = c2,
            )
        }

        // Fullscreen 100vh Vertical Story Pager (`#app` mobile vertical scroll)
        VerticalPager(
            state = vPagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize(),
        ) { slide ->
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 56.dp, bottom = 20.dp, start = 24.dp, end = 30.dp),
            ) {
                when (slide) {
                    // Slide 01: Intro
                    0 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        NamidaTagPill("NAMIDA WRAPPED · ${snap.year}", NamidaLime)
                        Text(
                            text = "YOUR ${snap.year}\nIN SOUND.",
                            style = namidaDisplayStyle(52.sp),
                        )
                        Text(
                            text = "Every obsession, late-night loop, and record that carried you through the year.",
                            style = namidaBodyStyle(),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        NamidaGeoButton(
                            text = "LET'S GO ↓",
                            onClick = { scope.launch { vPagerState.animateScrollToPage(1) } },
                        )
                    }

                    // Slide 02: Total Plays (`.big-stat`)
                    1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Over the year, you hit play", style = namidaSubheadStyle())
                        Text(
                            text = formatInt(snap.totalPlays),
                            style = namidaBigStatStyle(NamidaLime),
                        )
                        Text("times without looking back.", style = namidaDisplayStyle(32.sp))
                    }

                    // Slide 03: Total Listening Time Breakdown
                    2 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Total time immersed in music", style = namidaSubheadStyle())
                        Text(
                            text = "${formatInt(snap.totalMinutes)}m",
                            style = namidaBigStatStyle(NamidaLime),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            NamidaStatTile("HOURS", snap.totalHoursFormatted, Modifier.weight(1f))
                            NamidaStatTile("WHOLE DAYS", "${snap.wholeDays}d", Modifier.weight(1f))
                        }
                    }

                    // Slide 04: 4-Part Day Rhythm (`Morning / Day / Evening / Night` from `script.js`)
                    3 -> {
                        val names = listOf("Morning (06–12)", "Afternoon (12–18)", "Evening (18–24)", "Late Night (00–06)")
                        val maxShare = (snap.periodShares.maxOrNull() ?: 1f).coerceAtLeast(0.01f)
                        val winIdx = snap.periodShares.indices.maxByOrNull { snap.periodShares[it] } ?: 2
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            NamidaTagPill("DAILY RHYTHM", NamidaPurple)
                            Text("When your headphones came alive", style = namidaDisplayStyle(34.sp))
                            names.forEachIndexed { i, lbl ->
                                val s = snap.periodShares[i]
                                val pct = (s * 100f).roundToInt()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(lbl, style = namidaBoldStyle(14.sp, Color.White))
                                        Text("$pct%", style = namidaBoldStyle(14.sp, if (i == winIdx) NamidaLime else Color(0xFFAAAAAA)))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(12.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF222222)),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth((s / maxShare).coerceIn(0.06f, 1f))
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (i == winIdx) NamidaLime else NamidaPurple.copy(alpha = 0.65f)),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Slide 05: Unique Artists Count
                    4 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Your rotation featured", style = namidaSubheadStyle())
                        Text(
                            text = formatInt(snap.uniqueArtists),
                            style = namidaBigStatStyle(NamidaPurple),
                        )
                        Text("distinct artists —\nfrom new finds to lifelong staples.", style = namidaDisplayStyle(28.sp))
                    }

                    // Slide 06: #1 Artist Reveal
                    5 -> {
                        val topArt = mostPlayedArtists.firstOrNull()
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            NamidaTagPill("YOUR #1 ARTIST", NamidaLime)
                            if (topArt != null) {
                                AsyncImage(
                                    model = topArt.artist.thumbnailUrl,
                                    contentDescription = topArt.artist.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(164.dp)
                                        .clip(CircleShape)
                                        .border(4.dp, NamidaLime, CircleShape)
                                        .background(Color(0xFF222222)),
                                )
                                Text(topArt.artist.name, style = namidaDisplayStyle(40.sp))
                                val ms = (topArt.timeListened ?: 0).toLong() * 1000L
                                Text(
                                    text = "${formatHoursMins(ms)} streamed · ${topArt.songCount} tracks in rotation",
                                    style = namidaBoldStyle(15.sp, NamidaLime),
                                )
                            } else {
                                Text("Keep listening to crown your #1 Artist.", style = namidaDisplayStyle(30.sp))
                            }
                        }
                    }

                    // Slide 07: Top 5 Artists Ranked
                    6 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NamidaTagPill("TOP 5 ARTISTS", NamidaPurple)
                        Text("Voices of your year", style = namidaDisplayStyle(34.sp))
                        mostPlayedArtists.take(5).forEachIndexed { idx, a ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = namidaDisplayStyle(22.sp, if (idx == 0) NamidaLime else Color(0xFF888888)),
                                    modifier = Modifier.width(22.dp),
                                )
                                AsyncImage(
                                    model = a.artist.thumbnailUrl,
                                    contentDescription = a.artist.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF222222)),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = a.artist.name,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = namidaBoldStyle(16.sp, Color.White),
                                    )
                                    val ms = (a.timeListened ?: 0).toLong() * 1000L
                                    Text(formatHoursMins(ms), style = namidaBoldStyle(12.sp, Color(0xFF999999)))
                                }
                            }
                        }
                    }

                    // Slide 08: Album Teaser
                    7 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NamidaTagPill("ALBUMS & SLEEVES", NamidaLime)
                        Text("Singles come and go,\nbut five records owned your screen.", style = namidaDisplayStyle(36.sp))
                        Text("Swipe up for your 2+3 sleeve wall ↓", style = namidaSubheadStyle())
                    }

                    // Slide 09: Authentic Namida `2+3` `.album-grid-container` + `.album-text-list`!
                    8 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text("TOP ALBUMS", style = namidaDisplayStyle(30.sp))
                        if (topCovers.isNotEmpty()) {
                            // Row 1: 2 big square covers (`grid-pos-1`, `grid-pos-2`)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                topCovers.take(2).forEachIndexed { idx, item ->
                                    NamidaAlbumGridTile(item = item, rank = idx + 1, modifier = Modifier.weight(1f))
                                }
                            }
                            // Row 2: 3 square covers (`grid-pos-3`, `grid-pos-4`, `grid-pos-5`)
                            if (topCovers.size > 2) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    topCovers.drop(2).take(3).forEachIndexed { idx, item ->
                                        NamidaAlbumGridTile(item = item, rank = idx + 3, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                            // `.album-text-list`
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                topCovers.take(5).forEachIndexed { idx, item ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = namidaDisplayStyle(13.sp, Color(0xFF888888)),
                                            modifier = Modifier.width(16.dp),
                                        )
                                        Text(
                                            text = buildAnnotatedString {
                                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                                    append(item.title)
                                                }
                                                if (item.artist.isNotBlank()) {
                                                    withStyle(SpanStyle(color = Color(0xFFAAAAAA))) {
                                                        append("  ·  ${item.artist}")
                                                    }
                                                }
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = namidaBoldStyle(12.5.sp, Color.White),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Slide 10: Unique Songs Count
                    9 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Across the entire year, you spun", style = namidaSubheadStyle())
                        Text(
                            text = formatInt(snap.uniqueSongs),
                            style = namidaBigStatStyle(NamidaLime),
                        )
                        Text("unique songs.", style = namidaDisplayStyle(34.sp))
                    }

                    // Slide 11: Interactive `#1 Song` Guess Quiz (`.guess-btn`, `.guess-correct`, `.guess-wrong`)
                    10 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        NamidaTagPill("INTERACTIVE QUIZ", NamidaLime)
                        Text("Can you guess your #1 song?", style = namidaDisplayStyle(32.sp))
                        Spacer(modifier = Modifier.height(4.dp))
                        quizOptions.forEach { option ->
                            val answered = selectedQuizSongId != null
                            val isWinner = option.id == winningSongId
                            val isPicked = option.id == selectedQuizSongId
                            val bg = when {
                                !answered -> Color(0xFF222222)
                                isWinner -> NamidaLime
                                isPicked -> Color(0xFFFF4444)
                                else -> Color(0xFF1A1A1A)
                            }
                            val fg = if (answered && isWinner) Color.Black else Color.White
                            val borderCol = when {
                                !answered -> Color(0xFF333333)
                                isWinner -> NamidaLime
                                isPicked -> Color(0xFFFF4444)
                                else -> Color(0xFF2A2A2A)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                                    .clickable { selectedQuizSongId = option.id }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                            ) {
                                AsyncImage(
                                    model = option.thumbnailUrl,
                                    contentDescription = option.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF333333)),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = option.title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = namidaBoldStyle(14.5.sp, fg),
                                    )
                                    val sub = songArtistMap[option.id].orEmpty()
                                    if (sub.isNotBlank()) {
                                        Text(
                                            text = sub,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = namidaBoldStyle(12.sp, fg.copy(alpha = 0.72f)),
                                        )
                                    }
                                }
                                if (answered && isWinner) {
                                    Text("#1 · ${option.songCountListened}×", style = namidaDisplayStyle(12.sp, Color.Black))
                                }
                            }
                        }
                    }

                    // Slide 12: #1 Song Spotlight + `.btn-geo` Play Button
                    11 -> {
                        val topSong = mostPlayedSongsStats.firstOrNull()
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            NamidaTagPill("YOUR #1 SONG", NamidaLime)
                            if (topSong != null) {
                                AsyncImage(
                                    model = topSong.thumbnailUrl,
                                    contentDescription = topSong.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(172.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF222222)),
                                )
                                Text(topSong.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = namidaDisplayStyle(36.sp))
                                Text(
                                    text = "${songArtistMap[topSong.id].orEmpty()}  ·  ${formatInt(topSong.songCountListened)} plays",
                                    style = namidaBoldStyle(15.sp, NamidaLime),
                                )
                                NamidaGeoButton(
                                    text = "▶ PLAY #1 ANTHEM",
                                    onClick = {
                                        songEntityMap[topSong.id]?.let { entity ->
                                            playerConnection?.playQueue(
                                                ListQueue(
                                                    title = "Namida #1 Song",
                                                    items = listOf(entity.toMediaMetadata().toMediaItem()),
                                                )
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }

                    // Slide 13: Top 5 Songs List
                    12 -> Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        NamidaTagPill("TOP 5 SONGS", NamidaPurple)
                        Text("Unstoppable repeats", style = namidaDisplayStyle(34.sp))
                        mostPlayedSongsStats.take(5).forEachIndexed { idx, s ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = namidaDisplayStyle(20.sp, if (idx == 0) NamidaLime else Color(0xFF888888)),
                                    modifier = Modifier.width(20.dp),
                                )
                                AsyncImage(
                                    model = s.thumbnailUrl,
                                    contentDescription = s.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF222222)),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = namidaBoldStyle(15.sp, Color.White))
                                    Text(
                                        songArtistMap[s.id].orEmpty(),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = namidaBoldStyle(12.sp, Color(0xFF999999)),
                                    )
                                }
                                Text("${s.songCountListened}×", style = namidaDisplayStyle(14.sp, NamidaLime))
                            }
                        }
                    }

                    // Slide 14: Sonic Persona & Peak Hour
                    13 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NamidaTagPill("LISTENER DNA", NamidaPurple)
                        Text("THE ${snap.archetypeShortName.uppercase(Locale.ROOT)}", style = namidaDisplayStyle(46.sp, NamidaLime))
                        Text(snap.archetypeDescription, style = namidaBodyStyle())
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            NamidaStatTile("PEAK HOUR", "%02d:00".format(snap.peakHour), Modifier.weight(1f))
                            NamidaStatTile("TOP-5 LOYALTY", "${snap.loyaltyPct}%", Modifier.weight(1f))
                        }
                    }

                    // Slide 15: Authentic Sharp-Cornered `#F2F0E9` `.summary-card` (`style.css:151`)!
                    else -> Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        // `.summary-card`: background #F2F0E9, color #121212, border-radius: 0!
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(28.dp, RoundedCornerShape(0.dp))
                                .background(NamidaCardPaper)
                                .padding(18.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                AsyncImage(
                                    model = mostPlayedSongsStats.firstOrNull()?.thumbnailUrl
                                        ?: mostPlayedArtists.firstOrNull()?.artist?.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(NamidaCardInk),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "NAMIDA WRAPPED",
                                        style = TextStyle(
                                            fontFamily = NamidaCircularFont,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 10.sp,
                                            letterSpacing = 0.14.em,
                                            color = NamidaCardInk.copy(alpha = 0.6f),
                                        ),
                                    )
                                    Text(
                                        text = "${snap.year}",
                                        style = namidaDisplayStyle(34.sp, NamidaCardInk),
                                    )
                                }
                            }

                            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(NamidaCardInk))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                    Text("TOP ARTISTS", style = namidaDisplayStyle(11.sp, NamidaCardInk))
                                    mostPlayedArtists.take(5).forEachIndexed { i, a ->
                                        Text(
                                            text = "${i + 1} ${a.artist.name}",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = namidaBoldStyle(12.sp, NamidaCardInk),
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                    Text("TOP SONGS", style = namidaDisplayStyle(11.sp, NamidaCardInk))
                                    mostPlayedSongsStats.take(5).forEachIndexed { i, s ->
                                        Text(
                                            text = "${i + 1} ${s.title}",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = namidaBoldStyle(12.sp, NamidaCardInk),
                                        )
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(NamidaCardInk)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Column {
                                    Text("TIME LISTENED", style = namidaBoldStyle(9.sp, Color(0xFFAAAAAA)))
                                    Text("${formatInt(snap.totalMinutes)} MIN", style = namidaDisplayStyle(18.sp, NamidaLime))
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("PERSONA", style = namidaBoldStyle(9.sp, Color(0xFFAAAAAA)))
                                    Text(snap.archetypeShortName.uppercase(Locale.ROOT), style = namidaDisplayStyle(16.sp, Color.White))
                                }
                            }
                        }

                        NamidaGeoButton(
                            text = "SHARE SUMMARY CARD PNG",
                            onClick = {
                                scope.launch {
                                    shareNamidaBrutalistCardPng(context, snap, mostPlayedSongsStats, mostPlayedArtists)
                                }
                            },
                        )
                    }
                }
            }
        }

        // Top Fixed Engine Header Bar
        CompactWrappedEngineBar(
            activeEngine = activeEngine,
            accent = NamidaLime,
            onBack = { navController.navigateUp() },
            onSwitchEngine = onSwitchEngine,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        )

        // Right-Edge Vertical Slide Indicator Dots
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp),
        ) {
            for (i in 0 until slideCount) {
                val active = i == vPagerState.currentPage
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = if (active) 16.dp else 4.dp)
                        .clip(CircleShape)
                        .background(if (active) NamidaLime else Color.White.copy(alpha = 0.24f)),
                )
            }
        }
    }
}

private fun namidaDisplayStyle(size: androidx.compose.ui.unit.TextUnit, color: Color = Color.White) = TextStyle(
    fontFamily = NamidaCircularFont,
    fontWeight = FontWeight.Black,
    fontSize = size,
    lineHeight = (size.value * 0.96f).sp,
    letterSpacing = (-0.03).em,
    color = color,
)

private fun namidaBigStatStyle(color: Color) = TextStyle(
    fontFamily = NamidaCircularFont,
    fontWeight = FontWeight.Black,
    fontSize = 66.sp,
    lineHeight = 64.sp,
    letterSpacing = (-0.035).em,
    color = color,
)

private fun namidaSubheadStyle() = TextStyle(
    fontFamily = NamidaCircularFont,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    color = Color.White.copy(alpha = 0.78f),
)

private fun namidaBodyStyle() = TextStyle(
    fontFamily = NamidaCircularFont,
    fontWeight = FontWeight.Normal,
    fontSize = 15.5.sp,
    lineHeight = 22.sp,
    color = Color.White.copy(alpha = 0.76f),
)

private fun namidaBoldStyle(size: androidx.compose.ui.unit.TextUnit, color: Color) = TextStyle(
    fontFamily = NamidaCircularFont,
    fontWeight = FontWeight.Bold,
    fontSize = size,
    color = color,
)

@Composable
private fun NamidaTagPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.48f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = NamidaCircularFont,
                fontWeight = FontWeight.Black,
                fontSize = 10.5.sp,
                letterSpacing = 0.12.em,
                color = color,
            ),
        )
    }
}

@Composable
private fun NamidaGeoButton(text: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50.dp))
            .background(NamidaLime)
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp, horizontal = 24.dp),
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = NamidaCircularFont,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                letterSpacing = 0.04.em,
                color = Color.Black,
            ),
        )
    }
}

@Composable
private fun NamidaStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1C1C1E))
            .border(1.dp, Color(0xFF2E2E32), RoundedCornerShape(12.dp))
            .padding(14.dp),
    ) {
        Text(label, style = namidaBoldStyle(10.5.sp, Color(0xFF999999)))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = namidaDisplayStyle(24.sp, Color.White))
    }
}

@Composable
private fun NamidaAlbumGridTile(
    item: WrappedAlbumItem,
    rank: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF222222)),
    ) {
        AsyncImage(
            model = item.thumbnailUrl,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // `.grid-rank`: bottom 4px, right 4px, white 20×20 square, black CircularStd-Black
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
                .size(22.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White),
        ) {
            Text(
                text = "$rank",
                style = namidaDisplayStyle(12.sp, Color.Black),
            )
        }
    }
}

/* ============================================================================
 * 3. MOCHY 1:1 THERMAL RECEIPT (`realidkroo/Mochy-Music` `RecapReceipt.kt`)
 * ============================================================================ */

private class ReceiptZigzagShape(
    private val toothWidth: Dp = 10.dp,
    private val toothHeight: Dp = 6.dp,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val tw = with(density) { toothWidth.toPx() }.coerceAtLeast(6f)
        val th = with(density) { toothHeight.toPx() }.coerceAtLeast(4f)
        val count = (size.width / tw).toInt().coerceAtLeast(6)
        val actualTw = size.width / count
        val p = Path().apply {
            moveTo(0f, th)
            for (i in 0 until count) {
                lineTo(i * actualTw + actualTw * 0.5f, 0f)
                lineTo((i + 1) * actualTw, th)
            }
            lineTo(size.width, size.height - th)
            for (i in count downTo 1) {
                lineTo(i * actualTw - actualTw * 0.5f, size.height)
                lineTo((i - 1) * actualTw, size.height - th)
            }
            close()
        }
        return Outline.Generic(p)
    }
}

@Composable
internal fun MochyReceiptWrappedContent(
    navController: NavController,
    viewModel: StatsViewModel,
    activeEngine: Int = 4,
    onSwitchEngine: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val indexChips by viewModel.indexChips.collectAsStateWithLifecycle()
    val selectedOption by viewModel.selectedOption.collectAsStateWithLifecycle()
    val firstEvent by viewModel.firstEvent.collectAsStateWithLifecycle()
    val currentDate = remember { java.time.LocalDateTime.now() }
    val mostPlayedSongs by viewModel.mostPlayedSongs.collectAsStateWithLifecycle()
    val mostPlayedSongsStats by viewModel.mostPlayedSongsStats.collectAsStateWithLifecycle()
    val mostPlayedArtists by viewModel.mostPlayedArtists.collectAsStateWithLifecycle()
    val listeningByHour by viewModel.listeningByHour.collectAsStateWithLifecycle()
    val listeningByDayOfWeek by viewModel.listeningByDayOfWeek.collectAsStateWithLifecycle()
    val listeningSummary by viewModel.listeningSummary.collectAsStateWithLifecycle()

    val songArtistMap = remember(mostPlayedSongs) {
        mostPlayedSongs.associate { song -> song.id to song.artists.joinToString { it.name } }
    }
    val snap = remember(
        listeningSummary,
        mostPlayedArtists,
        mostPlayedSongsStats,
        mostPlayedSongs,
        listeningByHour,
        listeningByDayOfWeek,
    ) {
        computeWrappedAnalytics(
            summary = listeningSummary,
            artists = mostPlayedArtists,
            topSongs = mostPlayedSongsStats,
            songsEntities = mostPlayedSongs,
            hourSlots = listeningByHour,
            daySlots = listeningByDayOfWeek,
        )
    }

    val paperColor = Color(0xFFF2F0EA)
    val inkColor = Color(0xFF191919)
    val bottomInset = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111216)),
    ) {
        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                top = 64.dp,
                bottom = bottomInset + 96.dp,
                start = 18.dp,
                end = 18.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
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

            item {
                // Authentic Mochy `RecapReceiptPaper` (`#F2F0EA` paper + `#191919` mono ink + `-1.0°` tilt)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth()
                        .rotate(-0.8f)
                        .shadow(22.dp, ReceiptZigzagShape())
                        .clip(ReceiptZigzagShape())
                        .background(paperColor)
                        .padding(horizontal = 22.dp, vertical = 26.dp),
                ) {
                    Text(
                        text = "NOCTYRA AUDIO MARKET",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = inkColor,
                        ),
                    )
                    Text(
                        text = "MOCHY THERMAL RECAP · ORDER #${snap.year}",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = inkColor.copy(alpha = 0.72f),
                        ),
                    )
                    Text(
                        text = "DATE: ${LocalDate.now()}   PEAK: %02d:00".format(snap.peakHour),
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.5.sp,
                            color = inkColor.copy(alpha = 0.65f),
                        ),
                    )

                    MochyReceiptDashedDivider(inkColor)

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("QTY  ITEM", style = mochyMonoBold(11.sp, inkColor))
                        Text("PLAYS", style = mochyMonoBold(11.sp, inkColor))
                    }

                    MochyReceiptDashedDivider(inkColor)

                    if (mostPlayedSongsStats.isEmpty()) {
                        Text(
                            text = "NO ITEMS SCANNED YET",
                            style = mochyMonoBold(12.sp, inkColor.copy(alpha = 0.6f)),
                            modifier = Modifier.padding(vertical = 16.dp),
                        )
                    } else {
                        mostPlayedSongsStats.take(10).forEachIndexed { idx, s ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.5.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "%02d   %s".format(idx + 1, s.title.uppercase(Locale.ROOT)),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = mochyMonoBold(11.5.sp, inkColor),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${s.songCountListened}x",
                                        style = mochyMonoBold(11.5.sp, inkColor),
                                    )
                                }
                                val art = songArtistMap[s.id].orEmpty()
                                if (art.isNotBlank()) {
                                    Text(
                                        text = "     ${art.uppercase(Locale.ROOT)}",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.5.sp,
                                            color = inkColor.copy(alpha = 0.62f),
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    MochyReceiptDashedDivider(inkColor)

                    MochyReceiptTotalRow("SUBTOTAL TRACKS", formatInt(snap.uniqueSongs), inkColor)
                    MochyReceiptTotalRow("UNIQUE ARTISTS", formatInt(snap.uniqueArtists), inkColor)
                    MochyReceiptTotalRow("TOP ARTIST", mostPlayedArtists.firstOrNull()?.artist?.name?.uppercase(Locale.ROOT)?.take(18) ?: "-", inkColor)
                    MochyReceiptTotalRow("TOTAL TIME", "${formatInt(snap.totalMinutes)} MIN", inkColor)
                    MochyReceiptTotalRow("ARCHETYPE", "THE ${snap.archetypeShortName.uppercase(Locale.ROOT)}", inkColor)

                    MochyReceiptDashedDivider(inkColor)

                    // Variable-width CODE-128 Barcode
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .height(44.dp)
                            .padding(top = 4.dp),
                    ) {
                        var x = 0f
                        var idx = 0
                        while (x < size.width - 3f) {
                            val wBar = when ((idx * 7 + snap.year) % 4) {
                                0 -> 1.6.dp.toPx()
                                1 -> 3.2.dp.toPx()
                                2 -> 1.2.dp.toPx()
                                else -> 2.4.dp.toPx()
                            }
                            val gap = if (idx % 3 == 0) 2.6.dp.toPx() else 1.5.dp.toPx()
                            drawRect(
                                color = inkColor,
                                topLeft = Offset(x, 0f),
                                size = Size(wBar, size.height),
                            )
                            x += wBar + gap
                            idx++
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "THANK YOU FOR LISTENING",
                        style = mochyMonoBold(10.5.sp, inkColor.copy(alpha = 0.72f)),
                    )
                }
            }

            item {
                Surface(
                    onClick = {
                        scope.launch {
                            shareMochyReceiptPng(context, snap, mostPlayedSongsStats, mostPlayedArtists)
                        }
                    },
                    shape = CircleShape,
                    color = paperColor,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.share),
                            contentDescription = null,
                            tint = inkColor,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "SHARE THERMAL RECEIPT PNG",
                            style = mochyMonoBold(12.sp, inkColor),
                        )
                    }
                }
            }
        }

        CompactWrappedEngineBar(
            activeEngine = activeEngine,
            accent = paperColor,
            onBack = { navController.navigateUp() },
            onSwitchEngine = onSwitchEngine,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .background(Color(0xFF111216).copy(alpha = 0.90f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

private fun mochyMonoBold(size: androidx.compose.ui.unit.TextUnit, color: Color) = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Bold,
    fontSize = size,
    color = color,
)

@Composable
private fun MochyReceiptDashedDivider(color: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .height(1.5.dp),
    ) {
        drawLine(
            color = color.copy(alpha = 0.55f),
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f),
        )
    }
}

@Composable
private fun MochyReceiptTotalRow(label: String, value: String, color: Color) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
    ) {
        Text(label, style = mochyMonoBold(11.sp, color.copy(alpha = 0.78f)))
        Text(value, style = mochyMonoBold(11.sp, color))
    }
}

/* ============================================================================
 * SHAREABLE 1:1 BITMAP EXPORTERS (SimpMusic Editorial, Namida Brutalist, Mochy Receipt)
 * ============================================================================ */

private suspend fun shareSimpEditorialPosterPng(
    context: Context,
    snap: WrappedAnalyticsSnapshot,
    songs: List<SongWithStats>,
    artists: List<Artist>,
) = withContext(Dispatchers.IO) {
    val w = 1080
    val h = 1920
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = AndroidCanvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)

    p.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), 0xFF161A26.toInt(), 0xFF0A0B0E.toInt(), Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
    p.shader = null

    val accent = 0xFFFF6B4A.toInt()
    p.color = accent
    p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    p.textSize = 30f
    p.letterSpacing = 0.22f
    c.drawText("YOUR YEAR IN MUSIC", 84f, 150f, p)

    p.letterSpacing = -0.04f
    p.color = android.graphics.Color.WHITE
    p.textSize = 210f
    c.drawText("${snap.year}", 78f, 360f, p)

    p.letterSpacing = 0f
    p.color = accent
    p.textSize = 56f
    c.drawText("${formatInt(snap.totalMinutes)} MINUTES", 84f, 456f, p)

    p.color = 0xFFB8C0D0.toInt()
    p.textSize = 34f
    c.drawText("Archetype · The ${snap.archetypeShortName}  (${formatInt(snap.totalPlays)} plays)", 84f, 520f, p)

    p.color = accent
    p.textSize = 28f
    p.letterSpacing = 0.18f
    c.drawText("TOP TRACKS", 84f, 640f, p)
    p.letterSpacing = 0f
    p.color = android.graphics.Color.WHITE
    p.textSize = 38f
    songs.take(5).forEachIndexed { idx, s ->
        c.drawText("0${idx + 1}   ${s.title.take(28)}  (${s.songCountListened}×)", 84f, 712f + idx * 74f, p)
    }

    p.color = accent
    p.textSize = 28f
    p.letterSpacing = 0.18f
    c.drawText("TOP ARTISTS", 84f, 1170f, p)
    p.letterSpacing = 0f
    p.color = android.graphics.Color.WHITE
    p.textSize = 38f
    artists.take(5).forEachIndexed { idx, a ->
        c.drawText("0${idx + 1}   ${a.artist.name.take(30)}", 84f, 1242f + idx * 74f, p)
    }

    p.color = 0xFF7E879B.toInt()
    p.textSize = 26f
    c.drawText("NOCTYRA MUSIC · SIMPMUSIC WRAPPED REEL", 84f, 1820f, p)

    shareWrappedBitmap(context, bmp, "noctyra_simpmusic_wrapped.png")
}

private suspend fun shareNamidaBrutalistCardPng(
    context: Context,
    snap: WrappedAnalyticsSnapshot,
    songs: List<SongWithStats>,
    artists: List<Artist>,
) = withContext(Dispatchers.IO) {
    val w = 1080
    val h = 1520
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = AndroidCanvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)

    // `#0D0D0D` outer frame + `#F2F0E9` sharp-edged `.summary-card`
    c.drawColor(0xFF0D0D0D.toInt())
    p.color = 0xFFF2F0E9.toInt()
    c.drawRect(64f, 64f, w - 64f, h - 64f, p)

    val ink = 0xFF121212.toInt()
    val lime = 0xFFD2FA39.toInt()
    p.color = ink
    p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    p.textSize = 30f
    c.drawText("NAMIDA WRAPPED", 120f, 165f, p)
    p.textSize = 136f
    c.drawText("${snap.year}", 116f, 298f, p)

    p.strokeWidth = 6f
    c.drawLine(120f, 340f, w - 120f, 340f, p)

    // Left column: TOP ARTISTS | Right column: TOP SONGS
    p.textSize = 30f
    c.drawText("TOP ARTISTS", 120f, 412f, p)
    c.drawText("TOP SONGS", 560f, 412f, p)

    p.textSize = 32f
    artists.take(5).forEachIndexed { i, a ->
        c.drawText("${i + 1}. ${a.artist.name.take(18)}", 120f, 480f + i * 68f, p)
    }
    songs.take(5).forEachIndexed { i, s ->
        c.drawText("${i + 1}. ${s.title.take(18)}", 560f, 480f + i * 68f, p)
    }

    // Bottom brutalist black stat block
    p.color = ink
    c.drawRect(120f, 920f, w - 120f, 1340f, p)
    p.color = 0xFFAAAAAA.toInt()
    p.textSize = 26f
    c.drawText("TIME LISTENED", 164f, 995f, p)
    p.color = lime
    p.textSize = 86f
    c.drawText("${formatInt(snap.totalMinutes)} MIN", 160f, 1095f, p)

    p.color = android.graphics.Color.WHITE
    p.textSize = 34f
    c.drawText("PERSONA: THE ${snap.archetypeShortName.uppercase(Locale.ROOT)}  ·  ${formatInt(snap.uniqueSongs)} SONGS", 164f, 1205f, p)
    p.color = lime
    p.textSize = 26f
    c.drawText("NOCTYRA × NAMIDA WRAPPED", 164f, 1285f, p)

    shareWrappedBitmap(context, bmp, "noctyra_namida_wrapped.png")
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
    c.drawRoundRect(RectF(64f, 64f, w - 64f, h - 64f), 12f, 12f, p)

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
        val title = s.title.uppercase(Locale.ROOT).take(24)
        c.drawText("%02d  %-24s %4dx".format(idx + 1, title, s.songCountListened), 110f, y, p)
        y += 66f
    }

    val rulePath2 = AndroidPath().apply {
        moveTo(110f, y + 10f)
        lineTo(w - 110f, y + 10f)
    }
    c.drawPath(rulePath2, dashPaint)
    y += 74f
    c.drawText("UNIQUE SONGS:    ${formatInt(snap.uniqueSongs)}", 110f, y, p)
    y += 56f
    c.drawText("UNIQUE ARTISTS:  ${formatInt(snap.uniqueArtists)} (TOP: ${artists.firstOrNull()?.artist?.name?.take(14) ?: "-"})", 110f, y, p)
    y += 56f
    c.drawText("TOTAL TIME:      ${formatInt(snap.totalMinutes)} MIN", 110f, y, p)
    y += 56f
    c.drawText("ARCHETYPE:       THE ${snap.archetypeShortName.uppercase(Locale.ROOT)}", 110f, y, p)

    shareWrappedBitmap(context, bmp, "noctyra_mochy_receipt.png")
}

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
