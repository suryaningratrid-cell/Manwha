/*
 * Noctyra Music (2026)
 * Ported & adapted from NomaTune by Shahdullah & Prism by Yigder (GPL-3.0)
 * Real-time Listening Stats + Wrapped Story Deck + Shareable Wrapped Poster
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.StatPeriod
import moe.rukamori.archivetune.ui.screens.OptionStats
import moe.rukamori.archivetune.ui.screens.settings.components.YumaSettingsScaffold
import moe.rukamori.archivetune.ui.screens.stats.StatsViewModel
import moe.rukamori.archivetune.ui.settings.SettingsDimensions
import moe.rukamori.archivetune.ui.theme.yumaGlassCard
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

@Composable
fun NoctyraWrappedScreen(
    navController: NavController,
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.onOptionSelected(OptionStats.CONTINUOUS)
    }

    val chipIdx by viewModel.indexChips.collectAsStateWithLifecycle()
    val summary by viewModel.listeningSummary.collectAsStateWithLifecycle()
    val topSongs by viewModel.mostPlayedSongs.collectAsStateWithLifecycle()
    val topArtists by viewModel.mostPlayedArtists.collectAsStateWithLifecycle()
    val topAlbums by viewModel.mostPlayedAlbums.collectAsStateWithLifecycle()

    val totalMinutes = (summary.totalTimeListened / 60_000L).coerceAtLeast(0L)
    val auraPersona = remember(totalMinutes, summary.uniqueArtistsCount) {
        when {
            totalMinutes >= 3_000L -> "Nocturnal Sonic Voyager"
            summary.uniqueArtistsCount >= 40 -> "Genre-Fluid Alchemist"
            totalMinutes >= 600L -> "Deep-Wave Curator"
            totalMinutes > 0L -> "Rising Frequency Explorer"
            else -> "Fresh Noctyra Listener"
        }
    }

    val periods = listOf(
        StatPeriod.WEEK_1 to "7 Days",
        StatPeriod.MONTH_1 to "30 Days",
        StatPeriod.MONTH_3 to "3 Months",
        StatPeriod.MONTH_6 to "6 Months",
        StatPeriod.YEAR_1 to "1 Year",
        StatPeriod.ALL to "All Time",
    )

    val pagerState = rememberPagerState(pageCount = { 3 })

    YumaSettingsScaffold(
        title = { Text(stringResource(R.string.noctyra_wrapped_title)) },
        onBackClick = { navController.navigateUp() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // NomaTune Real-Time Period Filter Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                periods.forEachIndexed { idx, (_, label) ->
                    val selected = chipIdx == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                            )
                            .border(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                RoundedCornerShape(50),
                            )
                            .clickable { viewModel.onChipIndexChanged(idx) }
                            .padding(horizontal = 15.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Prism Swipeable Wrapped Story Deck (3 Interactive Poster Slides)
            HorizontalPager(
                state = pagerState,
                pageSpacing = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(272.dp),
            ) { page ->
                when (page) {
                    0 -> WrappedHeroSlide(
                        totalMinutes = totalMinutes,
                        totalPlays = summary.totalPlayCount,
                        uniqueSongs = summary.uniqueSongsCount,
                        uniqueArtists = summary.uniqueArtistsCount,
                        auraPersona = auraPersona,
                    )
                    1 -> WrappedTopSongsSlide(
                        songs = topSongs.take(4).map {
                            Triple(it.song.title, it.artists.joinToString(", ") { a -> a.name }, it.song.thumbnailUrl)
                        },
                    )
                    else -> WrappedTopArtistsSlide(
                        artists = topArtists.take(4).map {
                            Pair(it.artist.name, it.artist.thumbnailUrl)
                        },
                        topAlbumTitle = topAlbums.firstOrNull()?.album?.title,
                    )
                }
            }

            // Pager Indicator Dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                repeat(3) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(width = if (active) 22.dp else 7.dp, height = 7.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                            ),
                    )
                }
            }

            // Real-Time Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatMetricTile(
                    value = totalMinutes.toString(),
                    label = "Minutes",
                    modifier = Modifier.weight(1f),
                )
                StatMetricTile(
                    value = summary.uniqueSongsCount.toString(),
                    label = "Songs",
                    modifier = Modifier.weight(1f),
                )
                StatMetricTile(
                    value = summary.uniqueArtistsCount.toString(),
                    label = "Artists",
                    modifier = Modifier.weight(1f),
                )
                StatMetricTile(
                    value = summary.uniqueAlbumsCount.toString(),
                    label = "Albums",
                    modifier = Modifier.weight(1f),
                )
            }

            // Share Wrapped Poster + Open Full Recap Story Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            shareWrappedPoster(
                                context = context,
                                periodLabel = periods.getOrNull(chipIdx)?.second ?: "Wrapped",
                                totalMinutes = totalMinutes,
                                auraPersona = auraPersona,
                                topSong = topSongs.firstOrNull()?.song?.title ?: "—",
                                topArtist = topArtists.firstOrNull()?.artist?.name ?: "—",
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(painterResource(R.drawable.share), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.noctyra_wrapped_share_card))
                }

                OutlinedButton(
                    onClick = {
                        val yr = LocalDate.now().year
                        navController.navigate("year_in_music?year=$yr")
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Full Story Recap")
                }
            }
        }
    }
}

@Composable
private fun WrappedHeroSlide(
    totalMinutes: Long,
    totalPlays: Int,
    uniqueSongs: Int,
    uniqueArtists: Int,
    auraPersona: String,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1A1038),
                        Color(0xFF3A125E),
                        Color(0xFFFA2D48).copy(alpha = 0.85f),
                    ),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
            .padding(22.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "NOCTYRA WRAPPED",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.6.sp,
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(auraPersona, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column {
                Text(
                    text = "$totalMinutes",
                    color = Color.White,
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    text = "Minutes Immersed • $totalPlays Plays",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Text(
                text = "$uniqueSongs unique tracks across $uniqueArtists artists",
                color = Color.White.copy(alpha = 0.74f),
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun WrappedTopSongsSlide(
    songs: List<Triple<String, String, String?>>,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0E2229), Color(0xFF134B46), Color(0xFF1F7A68)),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "TOP TRACKS",
            color = Color(0xFF8FE3BC),
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.4.sp,
        )
        if (songs.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Play music to populate your Top Tracks!", color = Color.White.copy(alpha = 0.75f))
            }
        } else {
            songs.forEachIndexed { i, (title, artist, art) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "#${i + 1}",
                        color = Color(0xFF8FE3BC),
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        modifier = Modifier.width(30.dp),
                    )
                    if (!art.isNullOrBlank()) {
                        AsyncImage(
                            model = art,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(artist, color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun WrappedTopArtistsSlide(
    artists: List<Pair<String, String?>>,
    topAlbumTitle: String?,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1F1124), Color(0xFF3E1B47), Color(0xFF7B2CBF)),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "TOP ARTISTS",
            color = Color(0xFFE0AAFF),
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.4.sp,
        )
        if (artists.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Listen to discover your Top Artists!", color = Color.White.copy(alpha = 0.75f))
            }
        } else {
            artists.forEachIndexed { i, (name, art) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "#${i + 1}",
                        color = Color(0xFFE0AAFF),
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        modifier = Modifier.width(30.dp),
                    )
                    if (!art.isNullOrBlank()) {
                        AsyncImage(
                            model = art,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape),
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (!topAlbumTitle.isNullOrBlank()) {
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Top Album: $topAlbumTitle",
                    color = Color.White.copy(alpha = 0.80f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun StatMetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .yumaGlassCard(shape = shape)
            .clip(shape)
            .padding(vertical = 14.dp, horizontal = 6.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private suspend fun shareWrappedPoster(
    context: Context,
    periodLabel: String,
    totalMinutes: Long,
    auraPersona: String,
    topSong: String,
    topArtist: String,
) {
    val uri = withContext(Dispatchers.IO) {
        runCatching {
            val w = 1080
            val h = 1350
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = AndroidCanvas(bmp)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    intArrayOf(0xFF0E0920.toInt(), 0xFF2D124D.toInt(), 0xFFFA2D48.toInt()),
                    floatArrayOf(0f, 0.58f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x33000000
            }
            canvas.drawRoundRect(RectF(64f, 64f, w - 64f, h - 64f), 56f, 56f, cardPaint)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xCCFFFFFF.toInt()
                textSize = 36f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                letterSpacing = 0.14f
            }
            canvas.drawText("NOCTYRA WRAPPED • ${periodLabel.uppercase()}", 120f, 160f, titlePaint)

            val bigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
                textSize = 168f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText("$totalMinutes", 120f, 420f, bigPaint)

            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xDDFFFFFF.toInt()
                textSize = 44f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            canvas.drawText("Minutes Immersed", 120f, 488f, subPaint)

            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF8FE3BC.toInt()
                textSize = 32f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
                textSize = 48f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }

            canvas.drawText("SONIC AURA", 120f, 660f, labelPaint)
            canvas.drawText(auraPersona, 120f, 725f, valPaint)

            canvas.drawText("TOP TRACK", 120f, 860f, labelPaint)
            canvas.drawText(topSong.take(32), 120f, 925f, valPaint)

            canvas.drawText("TOP ARTIST", 120f, 1060f, labelPaint)
            canvas.drawText(topArtist.take(32), 120f, 1125f, valPaint)

            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x99FFFFFF.toInt()
                textSize = 28f
            }
            canvas.drawText("Generated with Noctyra Music", 120f, 1235f, footerPaint)

            val dir = File(context.cacheDir, "images").apply { mkdirs() }
            val outFile = File(dir, "noctyra_wrapped_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            bmp.recycle()
            FileProvider.getUriForFile(context, "${context.packageName}.FileProvider", outFile)
        }.getOrNull()
    } ?: return

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.noctyra_wrapped_share_card)))
}
