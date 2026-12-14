/*
 * Noctyra Music — Replay & Wrapped Studio
 * Faithfully ported & unified from:
 *   - Shahdullah/NomaTune (`StatsScreen.kt`, `YearInMusicScreen.kt`, `RecapRoute.kt`)
 *   - Yigder/Prism (`ReplayScreen.kt`, `ReplayStory.kt`, `ReplayStats.kt` — Habits & 7 Personalities)
 * Licensed under GPL-3.0
 */

@file:OptIn(ExperimentalMaterial3Api::class)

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
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.LocalPlayerAwareWindowInsets
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.db.entities.Artist
import moe.rukamori.archivetune.db.entities.ListeningBySlot
import moe.rukamori.archivetune.db.entities.ListeningSummary
import moe.rukamori.archivetune.db.entities.Song
import moe.rukamori.archivetune.db.entities.SongWithStats
import moe.rukamori.archivetune.extensions.toMediaItem
import moe.rukamori.archivetune.models.toMediaMetadata
import moe.rukamori.archivetune.playback.queues.ListQueue
import moe.rukamori.archivetune.ui.component.LocalMenuState
import moe.rukamori.archivetune.ui.component.YumaCollapsingScaffold
import moe.rukamori.archivetune.ui.component.rememberCollapseProgress
import moe.rukamori.archivetune.ui.haptics.rememberYumaHaptics
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.ui.screens.stats.StatsHighlightsSection
import moe.rukamori.archivetune.ui.screens.stats.StatsPeriodSelector
import moe.rukamori.archivetune.ui.screens.stats.StatsSummarySection
import moe.rukamori.archivetune.ui.screens.stats.StatsViewModel
import moe.rukamori.archivetune.ui.screens.stats.StatsYearPickerDialog
import moe.rukamori.archivetune.ui.screens.stats.statsAlbumsSection
import moe.rukamori.archivetune.ui.screens.stats.statsArtistsSection
import moe.rukamori.archivetune.ui.screens.stats.statsChartsSection
import moe.rukamori.archivetune.ui.screens.stats.statsSongsSection
import moe.rukamori.archivetune.ui.theme.yumaGlassCard
import moe.rukamori.archivetune.ui.utils.backToMain

/**
 * Direct port of `Prism` (`Yigder/Prism` `ReplayStats.kt`):
 * Computes `Habits` (`byHour`, `byWeekday`, `peakHour`, `topWeekday`, `nightShare`, `morningShare`)
 * and determines the listener's strongest `Personality` archetype from 7 candidates.
 */
private data class PrismPersonality(
    val title: String,
    val badge: String,
    val description: String,
    val accentHex: Color,
)

private data class PrismHabitsSnapshot(
    val byHour: LongArray,
    val byWeekday: LongArray,
    val peakHour: Int,
    val topWeekday: Int,
    val nightShare: Double,
    val morningShare: Double,
)

private val PrismWeekdayNames = listOf(
    "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday",
)

private val PrismShortWeekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

private fun prismHourLabel(h: Int): String = when (h % 24) {
    0 -> "12 AM"
    12 -> "12 PM"
    in 1..11 -> "$h AM"
    else -> "${h - 12} PM"
}

private fun computePrismHabits(
    hourSlots: List<ListeningBySlot>,
    daySlots: List<ListeningBySlot>,
): PrismHabitsSnapshot {
    val byHour = LongArray(24)
    for (s in hourSlots) {
        if (s.slot in 0..23) byHour[s.slot] = s.timeListened
    }
    val byWeekday = LongArray(7)
    for (s in daySlots) {
        if (s.slot in 0..6) byWeekday[s.slot] = s.timeListened
    }
    val peakHour = byHour.indices.maxByOrNull { byHour[it] } ?: 21
    val topWeekday = byWeekday.indices.maxByOrNull { byWeekday[it] } ?: 5
    val totalHour = byHour.sum().coerceAtLeast(1L).toDouble()
    val nightShare = listOf(22, 23, 0, 1, 2, 3).sumOf { byHour[it] } / totalHour
    val morningShare = (5..8).sumOf { byHour[it] } / totalHour
    return PrismHabitsSnapshot(
        byHour = byHour,
        byWeekday = byWeekday,
        peakHour = peakHour,
        topWeekday = topWeekday,
        nightShare = nightShare,
        morningShare = morningShare,
    )
}

private fun computePrismPersonality(
    summary: ListeningSummary,
    artists: List<Artist>,
    topSong: SongWithStats?,
    habits: PrismHabitsSnapshot,
): PrismPersonality {
    val totalMs = summary.totalTimeListened.coerceAtLeast(1L).toDouble()
    val topFiveArtistsMs = artists.take(5).sumOf { (it.timeListened ?: 0).toLong() * 1000L }.coerceAtMost(summary.totalTimeListened).toDouble()
    val loyalShare = if (topFiveArtistsMs > 0) (topFiveArtistsMs / totalMs).coerceIn(0.0, 1.0) else 0.45
    val plays = summary.totalPlayCount.coerceAtLeast(1)
    val songCount = summary.uniqueSongsCount.coerceAtLeast(1)
    val artistCount = summary.uniqueArtistsCount.coerceAtLeast(1)
    val minutesTotal = (summary.totalTimeListened / 60_000L).toInt()

    val candidates = buildList {
        add(
            
                (loyalShare / 0.55) to PrismPersonality(
                    title = "The Loyalist",
                    badge = "LOYAL HEART",
                    description = "You know what moves you — ${(loyalShare * 100).toInt()}% of your listening stayed devoted to your top 5 artists.",
                    accentHex = Color(0xFFA78BFA),
                ),
        )
        add(
            ((plays.toDouble() / songCount) / 3.8) to PrismPersonality(
                title = "The Replayer",
                badge = "ON REPEAT",
                description = if (topSong != null) {
                    "When a track hits, you run it back — \"${topSong.title}\" alone racked up ${topSong.songCountListened} plays."
                } else {
                    "When a song clicks with your mood, you keep it spinning on heavy rotation."
                },
                accentHex = Color(0xFFF472B6),
            ),
        )
        add(
            (habits.nightShare / 0.34) to PrismPersonality(
                title = "The Night Owl",
                badge = "AFTER MIDNIGHT",
                description = "Your music comes alive after dark — ${(habits.nightShare * 100).toInt()}% of your plays happened between 10 PM and 4 AM.",
                accentHex = Color(0xFF38BDF8),
            ),
        )
        add(
            (habits.morningShare / 0.28) to PrismPersonality(
                title = "The Early Riser",
                badge = "SUNRISE SOUNDTRACK",
                description = "You start the day with music — ${(habits.morningShare * 100).toInt()}% of your listening powered your 5–9 AM mornings.",
                accentHex = Color(0xFFFBBF24),
            ),
        )
        add(
            ((artistCount.toDouble() / plays.coerceAtLeast(1)) / 0.48) to PrismPersonality(
                title = "The Explorer",
                badge = "SONIC SEEKER",
                description = "Always hunting fresh voices — you explored $artistCount distinct artists across $songCount songs.",
                accentHex = Color(0xFF34D399),
            ),
        )
        add(
            (minutesTotal / 900.0) to PrismPersonality(
                title = "The Marathoner",
                badge = "DEEP IMMERSION",
                description = "Long uninterrupted sessions define your rhythm — $minutesTotal minutes of pure sound.",
                accentHex = Color(0xFFFB7185),
            ),
        )
    }

    return candidates.maxByOrNull { it.first }?.second ?: PrismPersonality(
        title = "The Listener",
        badge = "EVERY PLAY COUNTED",
        description = "Every track shaped your personal soundtrack.",
        accentHex = Color(0xFFA78BFA),
    )
}

@Composable
fun NoctyraWrappedScreen(
    navController: NavController,
    viewModel: StatsViewModel = hiltViewModel(),
) {
    // 0 = SimpMusic, 1 = Namida, 2 = Prism Rewind, 3 = NomaTune, 4 = Mochy Receipt
    var wrappedMode by rememberSaveable { mutableIntStateOf(0) }
    val currentEntry = navController.currentBackStackEntry
    val recapImmersiveFlow = remember(currentEntry) {
        currentEntry?.savedStateHandle?.getStateFlow("recap_immersive", false)
    }
    val recapImmersive = recapImmersiveFlow?.collectAsStateWithLifecycle()?.value ?: false
    var prismStoryOpen by rememberSaveable { mutableStateOf(false) }
    var simpStoryOpen by rememberSaveable { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        when (wrappedMode) {
            0 -> SimpMusicAuthenticWrappedContent(
                navController = navController,
                viewModel = viewModel,
                storyOpen = simpStoryOpen,
                onStoryOpenChange = { simpStoryOpen = it },
                activeEngine = wrappedMode,
                onSwitchEngine = { wrappedMode = it },
            )
            1 -> NamidaAuthenticWrappedContent(
                navController = navController,
                viewModel = viewModel,
                activeEngine = wrappedMode,
                onSwitchEngine = { wrappedMode = it },
            )
            2 -> PrismWrappedContent(
                navController = navController,
                viewModel = viewModel,
                storyOpen = prismStoryOpen,
                onStoryOpenChange = { prismStoryOpen = it },
            )
            3 -> moe.rukamori.archivetune.nomarecap.NomaYearInMusicScreen(
                navController = navController,
            )
            else -> MochyReceiptWrappedContent(
                navController = navController,
                viewModel = viewModel,
                activeEngine = wrappedMode,
                onSwitchEngine = { wrappedMode = it },
            )
        }

        if (!recapImmersive && !prismStoryOpen && !simpStoryOpen && (wrappedMode == 2 || wrappedMode == 3)) {
            val bottomInset = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f),
                tonalElevation = 6.dp,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 0.dp)
                    .padding(bottom = bottomInset + 14.dp),
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(
                        0 to "SimpMusic",
                        1 to "Namida",
                        2 to "Prism",
                        3 to "NomaTune",
                        4 to "Mochy Receipt",
                    ).forEach { (modeIdx, label) ->
                        val selected = wrappedMode == modeIdx
                        Surface(
                            onClick = { wrappedMode = modeIdx },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrismWrappedContent(
    navController: NavController,
    viewModel: StatsViewModel,
    storyOpen: Boolean,
    onStoryOpenChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val menuState = LocalMenuState.current
    val haptics = rememberYumaHaptics()
    val playerConnection = LocalPlayerConnection.current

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

    val isPlaying = playerConnection?.isPlaying?.collectAsStateWithLifecycle()?.value ?: false
    val mediaMetadata = playerConnection?.mediaMetadata?.collectAsStateWithLifecycle()?.value

    val lazyListState = rememberLazyListState()
    val collapseProgressState = rememberCollapseProgress(lazyListState)
    val currentDate = remember { LocalDateTime.now() }

    var isYearPickerOpen by remember { mutableStateOf(false) }

    val availableYears = remember(currentDate, firstEvent) {
        val startYear = firstEvent?.event?.timestamp?.year ?: currentDate.year
        (currentDate.year downTo startYear).toList()
    }

    val habits = remember(listeningByHour, listeningByDayOfWeek) {
        computePrismHabits(listeningByHour, listeningByDayOfWeek)
    }
    val personality = remember(listeningSummary, mostPlayedArtists, mostPlayedSongsStats, habits) {
        computePrismPersonality(
            summary = listeningSummary,
            artists = mostPlayedArtists,
            topSong = mostPlayedSongsStats.firstOrNull(),
            habits = habits,
        )
    }

    BackHandler(enabled = storyOpen) {
        onStoryOpenChange(false)
    }

    AnimatedContent(
        targetState = storyOpen,
        transitionSpec = {
            if (targetState) {
                (slideInVertically(spring(dampingRatio = 0.88f, stiffness = 320f)) { it } + fadeIn(tween(180))) togetherWith
                    fadeOut(tween(200))
            } else {
                fadeIn(tween(120)) togetherWith
                    (slideOutVertically(tween(300, easing = FastOutLinearInEasing)) { it } + fadeOut(tween(220)))
            }
        },
        label = "NomaPrismReplayTransition",
    ) { inStory ->
        if (inStory) {
            PrismReplayStoryReel(
                year = currentDate.year,
                summary = listeningSummary,
                topSongsStats = mostPlayedSongsStats,
                topSongsEntities = mostPlayedSongs,
                topArtists = mostPlayedArtists,
                habits = habits,
                personality = personality,
                onPlayAnthem = { song ->
                    playerConnection?.playQueue(
                        ListQueue(
                            title = "Replay Top Mix",
                            items = listOf(song.toMediaMetadata().toMediaItem()) +
                                mostPlayedSongs.filter { it.id != song.id }.take(15).map { it.toMediaMetadata().toMediaItem() },
                        ),
                    )
                },
                onSharePoster = {
                    coroutineScope.launch {
                        shareReplayPosterPng(
                            context = context,
                            year = currentDate.year,
                            summary = listeningSummary,
                            personality = personality,
                            topSongs = mostPlayedSongsStats.take(5),
                            topArtists = mostPlayedArtists.take(3),
                        )
                    }
                },
                onClose = { onStoryOpenChange(false) },
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                YumaCollapsingScaffold(
                    title = "Replay & Wrapped",
                    onBack = navController::navigateUp,
                    onBackLongClick = navController::backToMain,
                    progressProvider = { collapseProgressState.value },
                    actions = {
                        IconButton(onClick = { isYearPickerOpen = true }) {
                            Icon(
                                painter = painterResource(R.drawable.auto_awesome),
                                contentDescription = stringResource(R.string.year_in_music),
                            )
                        }
                    },
                ) { headerPadding ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        // NomaTune RecapAtmosphere dynamic top glow
                        RecapAtmosphereHeader(
                            accent = personality.accentHex,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(390.dp)
                                .align(Alignment.TopCenter),
                        )

                        LazyColumn(
                            state = lazyListState,
                            contentPadding = PaddingValues(
                                top = headerPadding.calculateTopPadding() + 8.dp,
                                bottom = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding() + 84.dp,
                            ),
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(
                                    LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal),
                                ),
                        ) {
                            // 1. Prism ReplayHomeCard + NomaTune Year-in-Music / Recap Launchers
                            item(key = "replay_hero", contentType = "hero") {
                                PrismRecapHeroCard(
                                    year = currentDate.year,
                                    summary = listeningSummary,
                                    personality = personality,
                                    onOpenStoryReel = { onStoryOpenChange(true) },
                                    onOpenNomaTuneRecap = {
                                        navController.navigate("year_in_music?year=${currentDate.year}")
                                    },
                                    onOpenMusicalPassport = {
                                        navController.navigate("year_in_music?year=${currentDate.year}")
                                    },
                                    onPlayTopMix = {
                                        if (mostPlayedSongs.isNotEmpty()) {
                                            playerConnection?.playQueue(
                                                ListQueue(
                                                    title = "${currentDate.year} Replay Mix",
                                                    items = mostPlayedSongs.take(35).map { it.toMediaMetadata().toMediaItem() },
                                                ),
                                            )
                                        }
                                    },
                                    onSharePoster = {
                                        coroutineScope.launch {
                                            shareReplayPosterPng(
                                                context = context,
                                                year = currentDate.year,
                                                summary = listeningSummary,
                                                personality = personality,
                                                topSongs = mostPlayedSongsStats.take(5),
                                                topArtists = mostPlayedArtists.take(3),
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                )
                            }

                            item(key = "prism_year_calendar", contentType = "calendar") {
                                val dayArray = remember(listeningByDayOfWeek) {
                                    val arr = LongArray(7)
                                    listeningByDayOfWeek.forEach { if (it.slot in 0..6) arr[it.slot] = it.timeListened }
                                    arr
                                }
                                PrismYearCalendarCard(
                                    byWeekday = dayArray,
                                    totalPlays = listeningSummary.totalPlayCount,
                                    accent = personality.accentHex,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                )
                            }

                            // 2. NomaTune Period Selector Chips (1W, 1M, 3M, 6M, 1Y, All + Weekly/Monthly/Yearly)
                            item(key = "period_chips", contentType = "chips") {
                                StatsPeriodSelector(
                                    selectedOption = selectedOption,
                                    indexChips = indexChips,
                                    firstEvent = firstEvent,
                                    onSelectionChange = viewModel::onOptionSelected,
                                    onValueUpdate = viewModel::onChipIndexChanged,
                                    currentDate = currentDate,
                                )
                            }

                            // 3. Prism Listening Personality & Peak Habit Card
                            item(key = "prism_personality", contentType = "personality") {
                                PrismPersonalityCard(
                                    personality = personality,
                                    habits = habits,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }

                            // 4. NomaTune Listening Summary Metrics
                            item(key = "noma_summary", contentType = "summary") {
                                StatsSummarySection(summary = listeningSummary)
                            }

                            // 5. NomaTune Top Artist & Top Song Highlights
                            item(key = "noma_highlights", contentType = "highlights") {
                                StatsHighlightsSection(
                                    topArtist = mostPlayedArtists.firstOrNull(),
                                    topSong = mostPlayedSongsStats.firstOrNull(),
                                    topSongEntity = mostPlayedSongs.firstOrNull(),
                                    navController = navController,
                                )
                            }

                            // 6. NomaTune Artist Donut + Day-of-Week + 24-Hour Listening Charts
                            statsChartsSection(
                                mostPlayedArtists = mostPlayedArtists,
                                listeningSummary = listeningSummary,
                                listeningByDayOfWeek = listeningByDayOfWeek,
                                listeningByHour = listeningByHour,
                            )

                            // 7. Ranked Songs, Artists & Albums
                            if (playerConnection != null) {
                                statsSongsSection(
                                    mostPlayedSongsStats = mostPlayedSongsStats,
                                    mostPlayedSongs = mostPlayedSongs,
                                    mediaMetadata = mediaMetadata,
                                    isPlaying = isPlaying,
                                    playerConnection = playerConnection,
                                    navController = navController,
                                    menuState = menuState,
                                    haptics = haptics,
                                )
                            }

                            statsArtistsSection(
                                mostPlayedArtists = mostPlayedArtists,
                                navController = navController,
                                menuState = menuState,
                                coroutineScope = coroutineScope,
                                haptics = haptics,
                            )

                            statsAlbumsSection(
                                mostPlayedAlbums = mostPlayedAlbums,
                                mediaMetadata = mediaMetadata,
                                isPlaying = isPlaying,
                                navController = navController,
                                menuState = menuState,
                                haptics = haptics,
                            )
                        }
                    }
                }

                if (isYearPickerOpen) {
                    StatsYearPickerDialog(
                        availableYears = availableYears,
                        selectedYear = currentDate.year,
                        onSelectYear = { year ->
                            isYearPickerOpen = false
                            navController.navigate("year_in_music?year=$year")
                        },
                        onDismiss = { isYearPickerOpen = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun RecapAtmosphereHeader(
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val inf = rememberInfiniteTransition(label = "RecapAtmosphere")
    val drift by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Restart),
        label = "drift",
    )
    val primary = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to accent.copy(alpha = 0.26f),
                0.65f to primary.copy(alpha = 0.08f),
                1.0f to Color.Transparent,
                center = Offset(w * (0.32f + 0.14f * cos(drift)), h * 0.28f),
                radius = w * 0.72f,
            ),
            radius = w * 0.72f,
            center = Offset(w * (0.32f + 0.14f * cos(drift)), h * 0.28f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to primary.copy(alpha = 0.20f),
                1.0f to Color.Transparent,
                center = Offset(w * (0.76f - 0.12f * sin(drift)), h * 0.36f),
                radius = w * 0.58f,
            ),
            radius = w * 0.58f,
            center = Offset(w * (0.76f - 0.12f * sin(drift)), h * 0.36f),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrismRecapHeroCard(
    year: Int,
    summary: ListeningSummary,
    personality: PrismPersonality,
    onOpenStoryReel: () -> Unit,
    onOpenNomaTuneRecap: () -> Unit,
    onOpenMusicalPassport: () -> Unit,
    onPlayTopMix: () -> Unit,
    onSharePoster: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(28.dp)
    val minutes = summary.totalTimeListened / 60_000L

    Box(
        modifier = modifier
            .yumaGlassCard(shape = shape)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        personality.accentHex.copy(alpha = 0.24f),
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f),
                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                    ),
                ),
            )
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(personality.accentHex.copy(alpha = 0.22f))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "NOCTYRA REPLAY · $year",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.1.sp,
                        color = lerp(personality.accentHex, Color.White, 0.35f),
                    )
                }

                IconButton(onClick = onSharePoster, modifier = Modifier.size(34.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.share),
                        contentDescription = "Share Poster",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            Text(
                text = if (minutes > 0L) "$minutes minutes of your sound" else "Your Listening Story",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = "Prism Replay Stories + NomaTune Year-in-Music Recap — explore your top anthems, hourly rhythm, and listening personality.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = onOpenStoryReel,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = personality.accentHex,
                        contentColor = Color(0xFF0A0A12),
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.play),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Watch Story", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onPlayTopMix,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.shuffle),
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Play Mix", fontWeight = FontWeight.SemiBold)
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ReplayActionChip(
                    label = "✦ NomaTune Recap",
                    onClick = onOpenNomaTuneRecap,
                )
                ReplayActionChip(
                    label = "▣ Musical Passport",
                    onClick = onOpenMusicalPassport,
                )
                ReplayActionChip(
                    label = "↗ Share Wrapped Card",
                    onClick = onSharePoster,
                )
            }
        }
    }
}

@Composable
private fun ReplayActionChip(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f))
            .border(0.8.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun PrismPersonalityCard(
    personality: PrismPersonality,
    habits: PrismHabitsSnapshot,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .yumaGlassCard(shape = shape)
            .clip(shape)
            .padding(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "LISTENING PERSONALITY · ${personality.badge}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = personality.accentHex,
                )
                Text(
                    text = "Peak: ${prismHourLabel(habits.peakHour)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = personality.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = personality.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                Text(
                    text = "Top Day: ${PrismWeekdayNames[habits.topWeekday]}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "•",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Night Share: ${(habits.nightShare * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Fullscreen Interactive 7-Chapter Replay Story Reel
 * Ported from `Prism/ReplayStory.kt` & `NomaTune/YearInMusicStories.kt`:
 * - Segmented progress bars at top with 6s auto-advance
 * - Hold anywhere to pause story timer
 * - Tap left 32% / right 68% to step chapters
 * - Chapters: Intro -> #1 Anthem -> Top 5 Songs -> Top Artists -> Habits -> Personality -> Summary Poster
 */
@Composable
private fun PrismReplayStoryReel(
    year: Int,
    summary: ListeningSummary,
    topSongsStats: List<SongWithStats>,
    topSongsEntities: List<Song>,
    topArtists: List<Artist>,
    habits: PrismHabitsSnapshot,
    personality: PrismPersonality,
    onPlayAnthem: (Song) -> Unit,
    onSharePoster: () -> Unit,
    onClose: () -> Unit,
) {
    val totalPages = 7
    var currentPage by rememberSaveable { mutableIntStateOf(0) }
    var pageProgress by remember { mutableFloatStateOf(0f) }
    var isHeldPaused by remember { mutableStateOf(false) }

    // Auto-play #1 song soundtrack when reaching Chapter 1 (#1 Anthem)
    LaunchedEffect(currentPage) {
        pageProgress = 0f
        if (currentPage == 1) {
            topSongsEntities.firstOrNull()?.let(onPlayAnthem)
        }
    }

    LaunchedEffect(currentPage, isHeldPaused) {
        if (isHeldPaused) return@LaunchedEffect
        val slideDurationSec = 6.2f
        var lastNanos = -1L
        while (isActive && !isHeldPaused) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos < 0L) 0f else ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                pageProgress = (pageProgress + dt / slideDurationSec).coerceIn(0f, 1f)
            }
            if (pageProgress >= 1f) {
                if (currentPage < totalPages - 1) {
                    currentPage += 1
                    pageProgress = 0f
                } else {
                    break
                }
            }
        }
    }

    val slideAccents = remember(personality.accentHex) {
        listOf(
            Color(0xFFA78BFA),
            Color(0xFFF472B6),
            Color(0xFF38BDF8),
            Color(0xFF34D399),
            Color(0xFFFBBF24),
            personality.accentHex,
            Color(0xFFC084FC),
        )
    }
    val activeAccent = slideAccents[currentPage.coerceIn(0, slideAccents.lastIndex)]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06070D))
            .pointerInput(totalPages) {
                detectTapGestures(
                    onPress = {
                        isHeldPaused = true
                        tryAwaitRelease()
                        isHeldPaused = false
                    },
                    onTap = { offset ->
                        if (offset.x < size.width * 0.32f) {
                            currentPage = (currentPage - 1).coerceAtLeast(0)
                            pageProgress = 0f
                        } else {
                            if (currentPage < totalPages - 1) {
                                currentPage += 1
                                pageProgress = 0f
                            } else {
                                onClose()
                            }
                        }
                    },
                )
            },
    ) {
        // Dynamic chapter backdrop glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to activeAccent.copy(alpha = 0.34f),
                    0.58f to activeAccent.copy(alpha = 0.08f),
                    1.0f to Color.Transparent,
                    center = Offset(size.width * 0.5f, size.height * 0.32f),
                    radius = size.maxDimension * 0.62f,
                ),
                radius = size.maxDimension * 0.62f,
                center = Offset(size.width * 0.5f, size.height * 0.32f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            // Segmented Story Progress Bars
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                for (i in 0 until totalPages) {
                    val fill = when {
                        i < currentPage -> 1f
                        i == currentPage -> pageProgress
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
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

            // Top bar (`NOCTYRA REPLAY` + Share + Close)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "NOCTYRA REPLAY · $year",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp,
                    color = Color.White.copy(alpha = 0.85f),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onSharePoster, modifier = Modifier.size(36.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.share),
                            contentDescription = "Share",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(36.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.close),
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Chapter Content
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                AnimatedContent(
                    targetState = currentPage,
                    transitionSpec = {
                        (slideInVertically(spring(dampingRatio = 0.84f, stiffness = 300f)) { it / 5 } + fadeIn(tween(220))) togetherWith
                            fadeOut(tween(150))
                    },
                    label = "ReplayStoryChapter",
                ) { chapter ->
                    val minutes = summary.totalTimeListened / 60_000L
                    when (chapter) {
                        0 -> StoryIntroSlide(year, minutes, summary, activeAccent)
                        1 -> StoryTopAnthemSlide(topSongsStats.firstOrNull(), activeAccent)
                        2 -> StoryTopSongsSlide(topSongsStats.take(5), activeAccent)
                        3 -> StoryTopArtistsSlide(topArtists.take(5), activeAccent)
                        4 -> StoryHabitsSlide(habits, activeAccent)
                        5 -> StoryPersonalitySlide(personality)
                        else -> StorySummarySlide(
                            year = year,
                            minutes = minutes,
                            personality = personality,
                            topSong = topSongsStats.firstOrNull(),
                            topArtist = topArtists.firstOrNull(),
                            onSharePoster = onSharePoster,
                        )
                    }
                }
            }

            Text(
                text = "Tap left/right to navigate · Hold to pause",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.42f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            )
        }
    }
}

@Composable
private fun StoryIntroSlide(
    year: Int,
    minutes: Long,
    summary: ListeningSummary,
    accent: Color,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
    ) {
        Text(
            text = "$year IN SOUND",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp,
            color = accent,
        )
        Text(
            text = "$minutes",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 72.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-2).sp,
            ),
            color = Color.White,
        )
        Text(
            text = "minutes listened across ${summary.totalPlayCount} plays",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.80f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            StoryStatPill("${summary.uniqueSongsCount}", "Songs")
            StoryStatPill("${summary.uniqueArtistsCount}", "Artists")
            StoryStatPill("${summary.uniqueAlbumsCount}", "Albums")
        }
    }
}

@Composable
private fun StoryStatPill(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.60f),
        )
    }
}

@Composable
private fun StoryTopAnthemSlide(
    topSong: SongWithStats?,
    accent: Color,
) {
    if (topSong == null) {
        EmptyStoryNotice("Play a few songs to unlock your #1 Anthem!")
        return
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "YOUR #1 ANTHEM",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.8.sp,
            color = accent,
        )
        AsyncImage(
            model = topSong.thumbnailUrl,
            contentDescription = topSong.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(228.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(1.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(28.dp)),
        )
        Text(
            text = topSong.title,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "${topSong.songCountListened} plays · ${(topSong.timeListened ?: 0L) / 60_000L} min",
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun StoryTopSongsSlide(
    songs: List<SongWithStats>,
    accent: Color,
) {
    if (songs.isEmpty()) {
        EmptyStoryNotice("Your Top 5 Songs will appear here as you listen.")
        return
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "TOP SONGS",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.8.sp,
            color = accent,
        )
        Text(
            text = "Tracks you couldn't put down",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
        )
        Spacer(Modifier.height(4.dp))
        songs.forEachIndexed { idx, song ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.07f))
                    .padding(10.dp),
            ) {
                Text(
                    text = "${idx + 1}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = accent,
                    modifier = Modifier.width(28.dp),
                )
                AsyncImage(
                    model = song.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${song.songCountListened} plays",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.65f),
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryTopArtistsSlide(
    artists: List<Artist>,
    accent: Color,
) {
    if (artists.isEmpty()) {
        EmptyStoryNotice("Your Top Artists will appear here as you listen.")
        return
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "TOP ARTISTS",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.8.sp,
            color = accent,
        )
        Text(
            text = "The voices behind your year",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
        )
        Spacer(Modifier.height(4.dp))
        artists.forEachIndexed { idx, artist ->
            val mins = ((artist.timeListened ?: 0).toLong() / 60L).coerceAtLeast(1L)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.07f))
                    .padding(10.dp),
            ) {
                Text(
                    text = "${idx + 1}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = accent,
                    modifier = Modifier.width(28.dp),
                )
                AsyncImage(
                    model = artist.artist.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = artist.artist.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$mins min listened",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.65f),
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryHabitsSlide(
    habits: PrismHabitsSnapshot,
    accent: Color,
) {
    val maxDay = (habits.byWeekday.maxOrNull() ?: 1L).coerceAtLeast(1L)
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "YOUR LISTENING RHYTHM",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.8.sp,
            color = accent,
        )
        Text(
            text = "Peak Hour: ${prismHourLabel(habits.peakHour)}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Your biggest day of the week is ${PrismWeekdayNames[habits.topWeekday]}",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.75f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .padding(16.dp),
        ) {
            for (d in 0..6) {
                val frac = (habits.byWeekday[d].toFloat() / maxDay).coerceIn(0.08f, 1f)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height((84.dp * frac))
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (d == habits.topWeekday) accent else Color.White.copy(alpha = 0.25f)),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = PrismShortWeekdays[d],
                        style = MaterialTheme.typography.labelSmall,
                        color = if (d == habits.topWeekday) accent else Color.White.copy(alpha = 0.6f),
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryPersonalitySlide(personality: PrismPersonality) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(personality.accentHex.copy(alpha = 0.24f))
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            Text(
                text = personality.badge,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.6.sp,
                color = personality.accentHex,
            )
        }
        Text(
            text = personality.title,
            style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = Color.White,
            textAlign = TextAlign.Center,
        )
        Text(
            text = personality.description,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.82f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun StorySummarySlide(
    year: Int,
    minutes: Long,
    personality: PrismPersonality,
    topSong: SongWithStats?,
    topArtist: Artist?,
    onSharePoster: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp))
            .padding(24.dp),
    ) {
        Text(
            text = "NOCTYRA WRAPPED · $year",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.4.sp,
            color = personality.accentHex,
        )
        Text(
            text = personality.title,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = Color.White,
        )
        Text(
            text = "$minutes minutes listened",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.82f),
        )
        if (topArtist != null) {
            Text(
                text = "Top Artist: ${topArtist.artist.name}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
        if (topSong != null) {
            Text(
                text = "Top Track: ${topSong.title}",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(6.dp))
        Button(
            onClick = onSharePoster,
            colors = ButtonDefaults.buttonColors(
                containerColor = personality.accentHex,
                contentColor = Color(0xFF0A0A12),
            ),
            shape = RoundedCornerShape(16.dp),
        ) {
            Icon(painter = painterResource(R.drawable.share), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Share Wrapped Poster", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyStoryNotice(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.titleMedium,
        color = Color.White.copy(alpha = 0.72f),
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(24.dp),
    )
}

private suspend fun shareReplayPosterPng(
    context: Context,
    year: Int,
    summary: ListeningSummary,
    personality: PrismPersonality,
    topSongs: List<SongWithStats>,
    topArtists: List<Artist>,
) = withContext(Dispatchers.IO) {
    runCatching {
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(0xFF090B16.toInt(), 0xFF191233.toInt(), 0xFF081426.toInt()),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x22FFFFFF
        }
        canvas.drawRoundRect(RectF(72f, 96f, w - 72f, h - 96f), 64f, 64f, cardPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFA78BFA.toInt()
            textSize = 40f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.14f
        }
        canvas.drawText("NOCTYRA REPLAY · $year", 136f, 210f, titlePaint)

        val heroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 96f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(personality.title, 136f, 350f, heroPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD4D8F0.toInt()
            textSize = 46f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val minutes = summary.totalTimeListened / 60_000L
        canvas.drawText("$minutes min · ${summary.totalPlayCount} plays", 136f, 440f, subPaint)

        var y = 580f
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF38BDF8.toInt()
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.12f
        }
        val itemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 44f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        canvas.drawText("TOP SONGS", 136f, y, sectionPaint)
        y += 74f
        topSongs.take(5).forEachIndexed { i, s ->
            val clipped = if (s.title.length > 30) s.title.take(29) + "…" else s.title
            canvas.drawText("${i + 1}. $clipped", 136f, y, itemPaint)
            y += 72f
        }

        y += 64f
        canvas.drawText("TOP ARTISTS", 136f, y, sectionPaint)
        y += 74f
        topArtists.take(3).forEachIndexed { i, a ->
            val clipped = if (a.artist.name.length > 30) a.artist.name.take(29) + "…" else a.artist.name
            canvas.drawText("${i + 1}. $clipped", 136f, y, itemPaint)
            y += 72f
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x99FFFFFF.toInt()
            textSize = 32f
        }
        canvas.drawText("noctyra music · app.noctyra.music", 136f, h - 160f, footerPaint)

        val dir = File(context.cacheDir, "images").apply { mkdirs() }
        val file = File(dir, "noctyra_replay_$year.png")
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.FileProvider", file)
        withContext(Dispatchers.Main) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Noctyra Replay"))
        }
    }
}
