/*
 * ZYX Wrapped — Prism look (2026)
 * A second rendering of the same recap data: instead of the soft gradient story, each page is a
 * faceted glass card with a prismatic refracted edge, a light sweep and a ranked list of the
 * user's top tracks/artists. Data still comes from [ZyxWrappedData] (real history), so switching
 * looks never changes the facts — only the presentation.
 *
 * Design credit: NomaTune's "Prism" recap (GPL-3.0, https://github.com/Shahdullah/NomaTune) for
 * the faceted-glass direction. The drawing code below is ZYX's own Compose implementation.
 */

package app.zyx.music.zyx.wrapped

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/** Which Wrapped rendering to use. Both read the same [ZyxWrappedData]. */
enum class ZyxWrappedLook(val label: String) {
    Classic("Classic story"),
    Prism("Prism (NomaTune style)"),
}

@Composable
fun ZyxWrappedPrismStory(
    data: ZyxWrappedData,
    accent: Color,
    secondary: Color,
    modifier: Modifier = Modifier,
    appName: String = "ZYX",
    onClose: () -> Unit = {},
) {
    val pages = ZyxWrappedPage.build(data, appName)
    val pager = rememberPagerState(pageCount = { pages.size })
    val shimmer = rememberInfiniteTransition(label = "prismSweep")
    val sweep by shimmer.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing)),
        label = "sweep",
    )

    Box(
        modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    0f to Color(0xFF0A0713),
                    0.55f to Color(0xFF14082A),
                    1f to Color(0xFF04030A),
                ),
            ),
    ) {
        // Faceted prism backdrop: a fan of thin triangles with additive colour.
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val origin = Offset(w * 0.5f, -h * 0.12f)
            val rays = 14
            for (i in 0 until rays) {
                val a0 = (-70f + i * 140f / rays) * (Math.PI.toFloat() / 180f)
                val a1 = (-70f + (i + 1) * 140f / rays) * (Math.PI.toFloat() / 180f)
                val len = h * 1.5f
                val path = Path().apply {
                    moveTo(origin.x, origin.y)
                    lineTo(origin.x + cos(a0) * len, origin.y + sin(a0) * len)
                    lineTo(origin.x + cos(a1) * len, origin.y + sin(a1) * len)
                    close()
                }
                val tint = when (i % 3) {
                    0 -> accent
                    1 -> secondary
                    else -> accent.copy(alpha = 0.5f)
                }
                drawPath(path, color = tint.copy(alpha = 0.045f + 0.012f * (i % 5)))
            }
            // Horizon band.
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, accent.copy(alpha = 0.10f), Color.Transparent),
                    startY = h * 0.55f,
                    endY = h * 0.95f,
                ),
                topLeft = Offset(0f, h * 0.55f),
                size = androidx.compose.ui.geometry.Size(w, h * 0.4f),
            )
        }

        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { index ->
            ZyxPrismPage(pages[index], data, accent, secondary, appName, sweep)
        }

        // Progress rail
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 26.dp)
                .fillMaxWidth(0.62f),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            pages.indices.forEach { i ->
                val active = i == pager.currentPage
                Box(
                    Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(if (active) accent else Color.White.copy(alpha = 0.16f)),
                )
            }
        }

        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(18.dp)
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
                .clickable { onClose() },
            contentAlignment = Alignment.Center,
        ) { Text("✕", color = Color.White.copy(alpha = 0.85f)) }
    }
}

@Composable
private fun ZyxPrismPage(
    page: ZyxWrappedPage,
    data: ZyxWrappedData,
    accent: Color,
    secondary: Color,
    appName: String,
    sweep: Float,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = page.kicker.uppercase(),
            color = secondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.4.sp,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = page.headline,
            color = Color.White,
            fontSize = 38.sp,
            lineHeight = 42.sp,
            fontWeight = FontWeight.Black,
        )
        page.bigValue?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = it,
                color = accent,
                fontSize = 60.sp,
                fontWeight = FontWeight.Black,
            )
        }
        Spacer(Modifier.height(18.dp))
        PrismCard(accent, secondary, sweep, Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    text = page.body,
                    color = Color.White.copy(alpha = 0.86f),
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                )
                if (page.track != null) {
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PrismFacet(accent, secondary, sweep)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = page.track.title,
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${page.track.artist} · ${page.track.plays} plays",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
                if (page.kind == ZyxWrappedPage.Kind.TopArtist && data.topArtists.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    RankedList(data.topArtists, accent, secondary, label = { it.artist })
                }
                if (page.kind == ZyxWrappedPage.Kind.TopTrack && data.topTracks.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    RankedList(data.topTracks.drop(1), accent, secondary, label = { it.title })
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("swipe →", color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text(appName, color = Color.White.copy(alpha = 0.22f), fontSize = 10.sp, letterSpacing = 3.sp)
        }
    }
}

@Composable
private fun RankedList(
    tracks: List<ZyxWrappedTrack>,
    accent: Color,
    secondary: Color,
    label: (ZyxWrappedTrack) -> String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        tracks.take(4).forEachIndexed { i, t ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "%02d".format(i + 2),
                    color = (if (i % 2 == 0) accent else secondary).copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = label(t),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${t.plays}",
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 11.sp,
                )
            }
        }
    }
}

/** A faceted glass card: dark body, two diagonal highlight seams, a light sweep on top. */
@Composable
private fun PrismCard(
    accent: Color,
    secondary: Color,
    sweep: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White.copy(alpha = 0.045f))
            .drawWithCache {
                val w = size.width
                val h = size.height
                val seam = Brush.linearGradient(
                    0f to accent.copy(alpha = 0.55f),
                    0.5f to Color.Transparent,
                    1f to secondary.copy(alpha = 0.45f),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                )
                val sweepBrush = Brush.linearGradient(
                    0f to Color.Transparent,
                    0.45f to Color.White.copy(alpha = 0.10f),
                    0.55f to Color.White.copy(alpha = 0.16f),
                    1f to Color.Transparent,
                    start = Offset(w * (sweep * 1.6f - 0.6f), 0f),
                    end = Offset(w * (sweep * 1.6f - 0.1f), h),
                )
                onDrawWithContent {
                    drawContent()
                    drawRect(brush = sweepBrush)
                    drawRoundRect(
                        brush = seam,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(26.dp.toPx()),
                        style = Stroke(width = 1.4.dp.toPx()),
                    )
                }
            },
    ) { content() }
}

@Composable
private fun PrismFacet(accent: Color, secondary: Color, sweep: Float) {
    Canvas(Modifier.size(44.dp)) {
        val n = 6
        val r = size.minDimension / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        val spin = sweep * 360f
        for (i in 0 until n) {
            val a0 = (spin + i * 360f / n) * (Math.PI.toFloat() / 180f)
            val a1 = (spin + (i + 1) * 360f / n) * (Math.PI.toFloat() / 180f)
            val path = Path().apply {
                moveTo(cx, cy)
                lineTo(cx + cos(a0) * r, cy + sin(a0) * r)
                lineTo(cx + cos(a1) * r, cy + sin(a1) * r)
                close()
            }
            drawPath(
                path,
                color = (if (i % 2 == 0) accent else secondary).copy(alpha = 0.18f + 0.06f * (i % 3)),
            )
        }
        drawCircle(Color.White.copy(alpha = 0.16f), radius = r * 0.28f, center = Offset(cx, cy))
    }
}
