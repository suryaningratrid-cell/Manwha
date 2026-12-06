/*
 * ZYX Wrapped (2026)
 * A story-style listening recap built on the statistics ZYX already records (play history, play
 * counts, listening time). The *data* comes from the host through [ZyxWrappedData]; this file
 * only renders and animates it, so Wrapped is never a mockup.
 */

package app.zyx.music.zyx.wrapped

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min
import kotlin.math.sin

@Immutable
data class ZyxWrappedTrack(
    val title: String,
    val artist: String,
    val plays: Long,
    val minutes: Long,
)

@Immutable
data class ZyxWrappedData(
    val userName: String,
    val year: Int,
    val totalMinutes: Long,
    val totalPlays: Long,
    val uniqueArtists: Int,
    val uniqueTracks: Int,
    val topTracks: List<ZyxWrappedTrack> = emptyList(),
    val topArtists: List<ZyxWrappedTrack> = emptyList(),
    val topGenres: List<Pair<String, Long>> = emptyList(),
    val busiestHour: Int = -1,
    val topDayOfWeek: String = "",
    val firstListenDate: String = "",
    val listeningStreakDays: Int = 0,
)

/** A single recap page. Pages are pure data so they can be shared/exported later. */
@Immutable
data class ZyxWrappedPage(
    val kicker: String,
    val headline: String,
    val body: String,
    val bigValue: String? = null,
    val track: ZyxWrappedTrack? = null,
    val kind: Kind = Kind.Generic,
) {
    enum class Kind { Intro, Minutes, Plays, TopTrack, TopArtist, Genres, Hour, Outro, Generic }

    companion object {
        fun build(data: ZyxWrappedData, appName: String = "ZYX"): List<ZyxWrappedPage> {
            val pages = mutableListOf<ZyxWrappedPage>()
            pages += ZyxWrappedPage(
                kicker = appName,
                headline = "Your $appName Wrapped",
                body = "${data.year} in music, told by what you actually played.",
                kind = Kind.Intro,
            )
            pages += ZyxWrappedPage(
                kicker = "You listened for",
                headline = "${format(data.totalMinutes)} minutes",
                body = "That's about ${format(data.totalMinutes / 60)} hours of sound.",
                bigValue = format(data.totalMinutes),
                kind = Kind.Minutes,
            )
            pages += ZyxWrappedPage(
                kicker = "Presses of play",
                headline = "${format(data.totalPlays)} plays",
                body = "Across ${format(data.uniqueTracks.toLong())} tracks and ${format(data.uniqueArtists.toLong())} artists.",
                bigValue = format(data.totalPlays),
                kind = Kind.Plays,
            )
            data.topTracks.firstOrNull()?.let {
                pages += ZyxWrappedPage(
                    kicker = "Your #1 track",
                    headline = it.title,
                    body = "by ${it.artist} · ${format(it.plays)} plays",
                    track = it,
                    kind = Kind.TopTrack,
                )
            }
            data.topArtists.firstOrNull()?.let {
                pages += ZyxWrappedPage(
                    kicker = "Your #1 artist",
                    headline = it.artist,
                    body = "${format(it.plays)} plays · ${format(it.minutes)} minutes",
                    track = it,
                    kind = Kind.TopArtist,
                )
            }
            if (data.topGenres.isNotEmpty()) {
                pages += ZyxWrappedPage(
                    kicker = "Your sound",
                    headline = data.topGenres.take(3).joinToString(" · ") { it.first },
                    body = "These carried your year.",
                    kind = Kind.Genres,
                )
            }
            if (data.busiestHour in 0..23) {
                pages += ZyxWrappedPage(
                    kicker = "Your listening hour",
                    headline = "%02d:00".format(data.busiestHour),
                    body = "When the music meant the most, you pressed play at ${"%02d:00".format(data.busiestHour)}.",
                    kind = Kind.Hour,
                )
            }
            pages += ZyxWrappedPage(
                kicker = "See you next year",
                headline = "Keep listening.",
                body = "Your Wrapped lives in ${appName} › Home › Wrapped.",
                kind = Kind.Outro,
            )
            return pages
        }

        private fun format(v: Long): String {
            if (v < 1_000) return v.toString()
            if (v < 1_000_000) return "%.1fk".format(v / 1000f).replace(".0k", "k")
            return "%.1fM".format(v / 1_000_000f).replace(".0M", "M")
        }
    }
}

/**
 * The Wrapped story. Caller supplies [accent]/[secondary] from the active theme so Wrapped
 * inherits the ZYX look; no theme coupling inside the module.
 */
@Composable
fun ZyxWrappedStory(
    data: ZyxWrappedData,
    accent: Color,
    secondary: Color,
    modifier: Modifier = Modifier,
    appName: String = "ZYX",
    onClose: () -> Unit = {},
) {
    val pages = ZyxWrappedPage.build(data, appName)
    val pager = rememberPagerState(pageCount = { pages.size })
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF08060F), accent.darken(0.55f), Color(0xFF050308))))) {
        // Background sparkles: deterministic, cheap.
        ZyxWrappedBackdrop(accent, secondary)
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { index ->
            val page = pages[index]
            ZyxWrappedPageContent(page, accent, secondary, appName)
        }
        // Progress dots + close
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
                .fillMaxWidth(0.72f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            pages.indices.forEach { i ->
                val active = i == pager.currentPage
                Box(
                    Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(if (active) Color.White else Color.White.copy(alpha = 0.25f))
                )
            }
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(20.dp)
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f))
                .clickable { onClose() },
            contentAlignment = Alignment.Center,
        ) { Text("✕", color = Color.White.copy(alpha = 0.8f)) }
    }
}

@Composable
private fun ZyxWrappedPageContent(
    page: ZyxWrappedPage,
    accent: Color,
    secondary: Color,
    appName: String,
) {
    val appear by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "zyxWrappedAppear",
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = page.kicker.uppercase(),
            color = secondary.copy(alpha = 0.9f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = page.headline,
            color = Color.White,
            fontSize = 40.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.Black,
        )
        page.bigValue?.let {
            Spacer(Modifier.height(10.dp))
            Text(
                text = it,
                color = accent.lighten(0.25f),
                fontSize = 64.sp,
                fontWeight = FontWeight.Black,
            )
        }
        page.track?.let { track ->
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.75f), secondary.copy(alpha = 0.55f))))
                    .padding(20.dp),
                contentAlignment = Alignment.BottomStart,
            ) {
                Column {
                    Text(track.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = page.body,
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 16.sp,
            lineHeight = 22.sp,
            modifier = Modifier.fillMaxWidth(0.9f),
        )
        Spacer(Modifier.height(26.dp))
        Text(
            text = "swipe →",
            color = Color.White.copy(alpha = 0.45f),
            fontSize = 13.sp,
        )
        Spacer(Modifier.height(4.dp))
        Text(text = appName, color = Color.White.copy(alpha = 0.25f), fontSize = 11.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(min(8f, appear * 8f).dp))
    }
}

@Composable
private fun ZyxWrappedBackdrop(accent: Color, secondary: Color) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        rotate(0f) {
            for (i in 0 until 3) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            (if (i % 2 == 0) accent else secondary).copy(alpha = 0.16f),
                            Color.Transparent,
                        ),
                        center = Offset(w * (0.2f + i * 0.3f), h * (0.25f + 0.2f * sin(i.toFloat()))),
                        radius = w * 0.7f,
                    ),
                    radius = w * 0.7f,
                    center = Offset(w * (0.2f + i * 0.3f), h * (0.25f + 0.2f * sin(i.toFloat()))),
                )
            }
        }
        val step = w / 14f
        for (i in 0..14) {
            for (j in 0..24) {
                val a = 0.10f
                drawCircle(
                    color = Color.White.copy(alpha = a),
                    radius = 1.1f,
                    center = Offset(i * step, j * step * 1.6f),
                )
            }
        }
    }
}

private fun Color.lighten(k: Float): Color = Color(
    red = (red + (1f - red) * k).coerceIn(0f, 1f),
    green = (green + (1f - green) * k).coerceIn(0f, 1f),
    blue = (blue + (1f - blue) * k).coerceIn(0f, 1f),
    alpha = alpha,
)

private fun Color.darken(k: Float): Color = Color(
    red = (red * (1f - k)).coerceIn(0f, 1f),
    green = (green * (1f - k)).coerceIn(0f, 1f),
    blue = (blue * (1f - k)).coerceIn(0f, 1f),
    alpha = alpha,
)

@Composable
fun ZyxWrappedEmpty(accent: Color, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.widthIn(max = 280.dp)) {
            Box(
                Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f))
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "Nothing to wrap yet",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                "Play a few songs and come back.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Suppress("unused")
private fun aspect() = Modifier.aspectRatio(1f)
