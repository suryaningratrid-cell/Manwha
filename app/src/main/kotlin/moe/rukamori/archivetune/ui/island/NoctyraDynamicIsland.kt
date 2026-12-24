/*
 * Noctyra Music (2026) — Liquid Glass Dynamic Island
 *
 * Native Jetpack Compose port of the Noctyra 1.17.0 BitChord Dynamic Island, re-wired onto the
 * Noctyra 1.50 (Yuma) playback + lyrics pipeline, restyled with a YouPlay-inspired
 * "Crystal Liquid Glass" capsule (Sayan201/YouPlay, GPL-3.0) and extended so that the track's
 * canvas VIDEO plays INSIDE the island surface (collapsed thumb and expanded stage).
 *
 * Credits: BitChord (Kushagra Singh) Dynamic Island DNA, 1812z/HyperIsland,
 * sampple-korea/dynamicisland, Sayan201/YouPlay (Crystal Liquid Glass look). GPL-3.0 License.
 */

@file:Suppress("UnstableApi")

package moe.rukamori.archivetune.ui.island

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.ui.AspectRatioFrameLayout
import coil3.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.canvas.CanvasSource
import moe.rukamori.archivetune.constants.CanvasSourceKey
import moe.rukamori.archivetune.constants.NoctyraIslandKaraokeKey
import moe.rukamori.archivetune.constants.NoctyraIslandLyricsKey
import moe.rukamori.archivetune.constants.NoctyraIslandMode
import moe.rukamori.archivetune.constants.NoctyraIslandModeKey
import moe.rukamori.archivetune.constants.NoctyraIslandVideoKey
import moe.rukamori.archivetune.lyrics.model.LyricsEntry
import moe.rukamori.archivetune.lyrics.parsing.LrcParser
import moe.rukamori.archivetune.ui.player.CanvasArtworkPlaybackCache
import moe.rukamori.archivetune.ui.player.canvas.ui.CanvasArtworkPlayer
import moe.rukamori.archivetune.ui.player.resolveCanvasArtworkForPlayback
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

private val IslandSpring = spring<androidx.compose.ui.unit.IntSize>(dampingRatio = 0.78f, stiffness = 420f)
private val GlassTop = Color(0xF2141418)
private val GlassBottom = Color(0xF0050507)

private enum class IslandPanel { COLLAPSED, EXPANDED, SETTINGS }

/** Resolved state of the current lyric line for the island. */
private data class IslandLyricLine(
    val text: String,
    val nextText: String?,
    val fraction: Float,
)

/**
 * The full Dynamic Island capsule. Used both in-app (PlayerOverlayHost) and inside the system-wide
 * WindowManager overlay ([DynamicIslandOverlayService]).
 */
@Composable
fun NoctyraDynamicIsland(
    source: IslandSource,
    isSystemOverlay: Boolean,
    onOpenFullPlayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val metadata by source.metadata.collectAsState()
    val isPlaying by source.isPlaying.collectAsState()
    val uiState by source.uiState.collectAsState()
    val parsedLyrics by source.parsedLyrics.collectAsState()

    val (videoEnabled, setVideoEnabled) = rememberPreference(NoctyraIslandVideoKey, defaultValue = true)
    val (lyricsEnabled, setLyricsEnabled) = rememberPreference(NoctyraIslandLyricsKey, defaultValue = true)
    val (karaokeEnabled, setKaraokeEnabled) = rememberPreference(NoctyraIslandKaraokeKey, defaultValue = true)
    val (islandMode, setIslandMode) = rememberEnumPreference(NoctyraIslandModeKey, defaultValue = NoctyraIslandMode.IN_APP)

    val meta = metadata ?: return
    val mediaId = meta.id
    val title = meta.title
    val artist = remember(meta) { meta.artists.joinToString(", ") { it.name } }
    val coverUrl = meta.thumbnailUrl ?: uiState.coverUrl
    val accent = remember(uiState.vibrantColor) {
        val c = Color(uiState.vibrantColor)
        if (c == Color.White || c.alpha == 0f) Color(0xFF8FD8FF) else c
    }

    // ── Live playback position, polled straight from the Media3 player (main thread) ──
    var positionMs by remember(mediaId) { mutableLongStateOf(source.playerProvider().currentPosition) }
    var durationMs by remember(mediaId) { mutableLongStateOf(0L) }
    LaunchedEffect(mediaId, isPlaying) {
        while (true) {
            positionMs = source.playerProvider().currentPosition.coerceAtLeast(0L)
            val d = source.playerProvider().duration
            durationMs = if (d > 0) d else (meta.duration * 1000L).coerceAtLeast(0L)
            delay(if (isPlaying) 50L else 400L)
        }
    }

    // ── Synced lyric line (Violence-style word/syllable aware karaoke fraction) ──
    val entries: List<LyricsEntry> = remember(parsedLyrics, mediaId) {
        if (parsedLyrics.trackId == mediaId && !parsedLyrics.isParsing && parsedLyrics.isSynced) {
            parsedLyrics.entries.filter { it.time >= 0L }
        } else {
            emptyList()
        }
    }
    val lyricLine: IslandLyricLine? =
        if (!lyricsEnabled || entries.isEmpty()) {
            null
        } else {
            val adjusted = (positionMs + uiState.lyricsSyncOffset).coerceAtLeast(0L)
            resolveLyricLine(entries, adjusted)
        }

    // ── Canvas video for this track (the same videos the full player plays) ──
    val canvasUrls = rememberIslandCanvasUrls(
        mediaId = mediaId,
        title = title,
        artist = artist,
        enabled = videoEnabled,
    )
    var videoReady by remember(mediaId) { mutableStateOf(false) }
    val hasVideo = videoEnabled && (canvasUrls.first != null || canvasUrls.second != null)

    var panel by remember { mutableStateOf(IslandPanel.COLLAPSED) }
    val shape: Shape = RoundedCornerShape(if (panel == IslandPanel.COLLAPSED) 26.dp else 30.dp)

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.TopCenter) {
        val expandedWidth: Dp = (maxWidth - 16.dp).coerceIn(260.dp, 380.dp)
        Box(
            modifier = Modifier
                .animateContentSize(IslandSpring)
                .then(
                    if (panel == IslandPanel.COLLAPSED) {
                        Modifier.widthIn(min = 168.dp, max = 300.dp)
                    } else {
                        Modifier.width(expandedWidth)
                    },
                )
                .crystalGlass(shape = shape, accent = accent)
                .pointerInput(panel) {
                    detectTapGestures(
                        onTap = {
                            panel = if (panel == IslandPanel.COLLAPSED) IslandPanel.EXPANDED else IslandPanel.COLLAPSED
                        },
                        onDoubleTap = { onOpenFullPlayer() },
                        onLongPress = {
                            panel = if (panel == IslandPanel.SETTINGS) IslandPanel.EXPANDED else IslandPanel.SETTINGS
                        },
                    )
                },
        ) {
            when (panel) {
                IslandPanel.COLLAPSED -> CollapsedIsland(
                    title = title,
                    artist = artist,
                    coverUrl = coverUrl,
                    isPlaying = isPlaying,
                    accent = accent,
                    lyricLine = lyricLine,
                    karaoke = karaokeEnabled,
                    hasVideo = hasVideo,
                    canvasUrls = canvasUrls,
                    onVideoReady = { videoReady = it },
                )

                IslandPanel.EXPANDED -> ExpandedIsland(
                    title = title,
                    artist = artist,
                    coverUrl = coverUrl,
                    isPlaying = isPlaying,
                    accent = accent,
                    lyricLine = lyricLine,
                    karaoke = karaokeEnabled,
                    hasVideo = hasVideo,
                    videoReady = videoReady,
                    canvasUrls = canvasUrls,
                    onVideoReady = { videoReady = it },
                    positionMs = positionMs,
                    durationMs = durationMs,
                    onSeek = source.onSeek,
                    onPrevious = source.onPrevious,
                    onTogglePlay = source.onTogglePlay,
                    onNext = source.onNext,
                    onOpenFullPlayer = onOpenFullPlayer,
                    onCollapse = { panel = IslandPanel.COLLAPSED },
                )

                IslandPanel.SETTINGS -> IslandSettingsPanel(
                    accent = accent,
                    videoEnabled = videoEnabled,
                    onVideoChange = setVideoEnabled,
                    lyricsEnabled = lyricsEnabled,
                    onLyricsChange = setLyricsEnabled,
                    karaokeEnabled = karaokeEnabled,
                    onKaraokeChange = setKaraokeEnabled,
                    mode = islandMode,
                    isSystemOverlay = isSystemOverlay,
                    onModeChange = { next ->
                        if (next == NoctyraIslandMode.SYSTEM_WIDE && !NoctyraIslandBridge.canDrawOverlays(context)) {
                            runCatching { context.startActivity(NoctyraIslandBridge.overlayPermissionIntent(context)) }
                        }
                        setIslandMode(next)
                        NoctyraIslandBridge.applyMode(context, next)
                    },
                    onDone = { panel = IslandPanel.EXPANDED },
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────────────────────
// Collapsed pill
// ─────────────────────────────────────────────────────────────────────────────────────────────

@Composable
private fun CollapsedIsland(
    title: String,
    artist: String,
    coverUrl: String?,
    isPlaying: Boolean,
    accent: Color,
    lyricLine: IslandLyricLine?,
    karaoke: Boolean,
    hasVideo: Boolean,
    canvasUrls: Pair<String?, String?>,
    onVideoReady: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .height(46.dp)
            .padding(start = 7.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IslandMedia(
            coverUrl = coverUrl,
            isPlaying = isPlaying,
            hasVideo = hasVideo,
            canvasUrls = canvasUrls,
            onVideoReady = onVideoReady,
            spinWhenStatic = true,
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
        )
        Spacer(Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f, fill = false).widthIn(max = 200.dp)) {
            AnimatedContent(
                targetState = lyricLine?.text ?: "$title • $artist",
                transitionSpec = {
                    (slideInVertically { it / 2 } + fadeIn(tween(220)))
                        .togetherWith(slideOutVertically { -it / 2 } + fadeOut(tween(160)))
                },
                label = "islandCollapsedLine",
            ) { line ->
                KaraokeText(
                    text = line,
                    fraction = if (lyricLine != null && karaoke && line == lyricLine.text) lyricLine.fraction else 1f,
                    accent = accent,
                    fontSize = 13,
                    maxLines = 1,
                    bold = lyricLine != null,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        EqualizerBars(isPlaying = isPlaying, accent = accent, barHeight = 16.dp)
    }
}

// ─────────────────────────────────────────────────────────────────────────────────────────────
// Expanded stage (video + lyrics + controls)
// ─────────────────────────────────────────────────────────────────────────────────────────────

@Composable
private fun ExpandedIsland(
    title: String,
    artist: String,
    coverUrl: String?,
    isPlaying: Boolean,
    accent: Color,
    lyricLine: IslandLyricLine?,
    karaoke: Boolean,
    hasVideo: Boolean,
    videoReady: Boolean,
    canvasUrls: Pair<String?, String?>,
    onVideoReady: (Boolean) -> Unit,
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    onPrevious: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    onCollapse: () -> Unit,
) {
    Column(modifier = Modifier.padding(14.dp)) {
        // Video stage — the track's canvas video plays right inside the island.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black),
        ) {
            IslandMedia(
                coverUrl = coverUrl,
                isPlaying = isPlaying,
                hasVideo = hasVideo,
                canvasUrls = canvasUrls,
                onVideoReady = onVideoReady,
                spinWhenStatic = false,
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(20.dp),
            )
            // Bottom scrim + title for readability over video
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.55f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.78f),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, end = 56.dp, bottom = 10.dp),
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = artist,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (hasVideo && videoReady) {
                    GlassChip(text = "VIDEO", accent = accent)
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
            ) {
                EqualizerBars(isPlaying = isPlaying, accent = accent, barHeight = 18.dp)
            }
        }

        // Synced lyrics (current line karaoke sweep + next line preview)
        AnimatedVisibility(
            visible = lyricLine != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                val line = lyricLine
                if (line != null) {
                    AnimatedContent(
                        targetState = line.text,
                        transitionSpec = {
                            (slideInVertically { it } + fadeIn(tween(240)))
                                .togetherWith(slideOutVertically { -it } + fadeOut(tween(180)))
                        },
                        label = "islandExpandedLine",
                    ) { text ->
                        KaraokeText(
                            text = text,
                            fraction = if (karaoke && text == line.text) line.fraction else 1f,
                            accent = accent,
                            fontSize = 17,
                            maxLines = 2,
                            bold = true,
                        )
                    }
                    line.nextText?.let { next ->
                        Text(
                            text = next,
                            color = Color.White.copy(alpha = 0.38f),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }

        // Aurora-silk seek bar
        Spacer(Modifier.height(12.dp))
        AuroraSeekBar(
            positionMs = positionMs,
            durationMs = durationMs,
            accent = accent,
            onSeek = onSeek,
        )
        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
            Text(formatTime(positionMs), color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
            Spacer(Modifier.weight(1f))
            Text(formatTime(durationMs), color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
        }

        // Controls ⏮ ⏯ ⏭
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassIconButton(iconRes = R.drawable.close, size = 38.dp, iconSize = 16.dp, onClick = onCollapse)
            GlassIconButton(iconRes = R.drawable.skip_previous, size = 46.dp, iconSize = 24.dp, onClick = onPrevious)
            GlassIconButton(
                iconRes = if (isPlaying) R.drawable.pause else R.drawable.play,
                size = 58.dp,
                iconSize = 30.dp,
                filled = true,
                accent = accent,
                onClick = onTogglePlay,
            )
            GlassIconButton(iconRes = R.drawable.skip_next, size = 46.dp, iconSize = 24.dp, onClick = onNext)
            GlassIconButton(iconRes = R.drawable.lyrics, size = 38.dp, iconSize = 18.dp, onClick = onOpenFullPlayer)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────────────────────
// Settings panel (long-press the island)
// ─────────────────────────────────────────────────────────────────────────────────────────────

@Composable
private fun IslandSettingsPanel(
    accent: Color,
    videoEnabled: Boolean,
    onVideoChange: (Boolean) -> Unit,
    lyricsEnabled: Boolean,
    onLyricsChange: (Boolean) -> Unit,
    karaokeEnabled: Boolean,
    onKaraokeChange: (Boolean) -> Unit,
    mode: NoctyraIslandMode,
    isSystemOverlay: Boolean,
    onModeChange: (NoctyraIslandMode) -> Unit,
    onDone: () -> Unit,
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Dynamic Island", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(
            if (isSystemOverlay) "Mode: system-wide overlay" else "Mode: in-app",
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 12.sp,
        )
        Spacer(Modifier.height(10.dp))
        IslandToggleRow("Play video in island", videoEnabled, accent, onVideoChange)
        IslandToggleRow("Synced lyrics", lyricsEnabled, accent, onLyricsChange)
        IslandToggleRow("Karaoke sweep", karaokeEnabled, accent, onKaraokeChange)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NoctyraIslandMode.entries.forEach { m ->
                val label = when (m) {
                    NoctyraIslandMode.OFF -> "Off"
                    NoctyraIslandMode.IN_APP -> "In-app"
                    NoctyraIslandMode.SYSTEM_WIDE -> "Everywhere"
                }
                ModeChip(label = label, selected = m == mode, accent = accent, onClick = { onModeChange(m) })
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(modifier = Modifier.align(Alignment.End)) {
            ModeChip(label = "Done", selected = true, accent = accent, onClick = onDone)
        }
    }
}

@Composable
private fun IslandToggleRow(label: String, checked: Boolean, accent: Color, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent.copy(alpha = 0.85f),
                uncheckedThumbColor = Color.White.copy(alpha = 0.8f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.12f),
                uncheckedBorderColor = Color.White.copy(alpha = 0.2f),
            ),
        )
    }
}

@Composable
private fun ModeChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = if (selected) 0.35f else 0.12f), RoundedCornerShape(50))
            .pointerInput(label) { detectTapGestures(onTap = { onClick() }) }
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(label, color = if (selected) Color.Black else Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ─────────────────────────────────────────────────────────────────────────────────────────────
// Building blocks
// ─────────────────────────────────────────────────────────────────────────────────────────────

/**
 * Artwork with the track's canvas video layered on top. When the video becomes ready it fades
 * in over the artwork, so the island always shows either the moving video or the cover.
 */
@Composable
private fun IslandMedia(
    coverUrl: String?,
    isPlaying: Boolean,
    hasVideo: Boolean,
    canvasUrls: Pair<String?, String?>,
    onVideoReady: (Boolean) -> Unit,
    spinWhenStatic: Boolean,
    modifier: Modifier,
    shape: Shape,
) {
    var ready by remember(canvasUrls) { mutableStateOf(false) }
    val transition = rememberInfiniteTransition(label = "islandMedia")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "vinyl",
    )
    val kenBurns by transition.animateFloat(
        initialValue = 1.04f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Reverse),
        label = "kenBurns",
    )
    Box(modifier = modifier.clip(shape).background(Color(0xFF111114))) {
        AsyncImage(
            model = coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (spinWhenStatic && isPlaying && !ready) {
                        rotationZ = rotation
                    } else if (!spinWhenStatic && isPlaying && !ready) {
                        scaleX = kenBurns
                        scaleY = kenBurns
                    }
                },
        )
        if (hasVideo) {
            CanvasArtworkPlayer(
                primaryUrl = canvasUrls.first,
                fallbackUrl = canvasUrls.second,
                isPlaying = isPlaying,
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM,
                modifier = Modifier.fillMaxSize(),
                onReadyChange = {
                    ready = it
                    onVideoReady(it)
                },
            )
        }
    }
}

/** Two stacked texts: dim base + bright copy clipped to the karaoke [fraction]. */
@Composable
private fun KaraokeText(
    text: String,
    fraction: Float,
    accent: Color,
    fontSize: Int,
    maxLines: Int,
    bold: Boolean,
) {
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(90, easing = LinearEasing),
        label = "karaoke",
    )
    val weight = if (bold) FontWeight.Bold else FontWeight.Medium
    Box {
        Text(
            text = text,
            color = Color.White.copy(alpha = if (animated >= 0.999f) 1f else 0.42f),
            fontSize = fontSize.sp,
            fontWeight = weight,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
        if (animated < 0.999f) {
            Text(
                text = text,
                fontSize = fontSize.sp,
                fontWeight = weight,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                color = Color.White,
                modifier = Modifier.drawWithContent {
                    clipRect(right = size.width * animated) {
                        this@drawWithContent.drawContent()
                    }
                },
            )
            // Soft accent glow at the sweep edge
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawWithContent {
                        val x = size.width * animated
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, accent.copy(alpha = 0.35f), Color.Transparent),
                                startX = x - 18f,
                                endX = x + 18f,
                            ),
                        )
                    },
            )
        }
    }
}

@Composable
private fun EqualizerBars(isPlaying: Boolean, accent: Color, barHeight: Dp) {
    val transition = rememberInfiniteTransition(label = "eq")
    val bars = listOf(520, 380, 610, 450)
    Row(horizontalArrangement = Arrangement.spacedBy(2.5.dp), verticalAlignment = Alignment.Bottom) {
        bars.forEachIndexed { i, dur ->
            val h by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(dur, delayMillis = i * 60, easing = LinearEasing), RepeatMode.Reverse),
                label = "bar$i",
            )
            val frac = if (isPlaying) h else 0.22f
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(barHeight * frac)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.verticalGradient(listOf(Color.White, accent))),
            )
        }
    }
}

@Composable
private fun AuroraSeekBar(
    positionMs: Long,
    durationMs: Long,
    accent: Color,
    onSeek: (Long) -> Unit,
) {
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    var widthPx by remember { mutableFloatStateOf(1f) }
    val progress = dragFraction ?: if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(18.dp)
            .pointerInput(durationMs) {
                widthPx = size.width.toFloat().coerceAtLeast(1f)
                detectTapGestures { offset ->
                    if (durationMs > 0) onSeek(((offset.x / widthPx).coerceIn(0f, 1f) * durationMs).toLong())
                }
            }
            .pointerInput(durationMs) {
                widthPx = size.width.toFloat().coerceAtLeast(1f)
                detectHorizontalDragGestures(
                    onDragStart = { o -> dragFraction = (o.x / widthPx).coerceIn(0f, 1f) },
                    onHorizontalDrag = { change, _ ->
                        dragFraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        val f = dragFraction
                        if (f != null && durationMs > 0) onSeek((f * durationMs).toLong())
                        dragFraction = null
                    },
                    onDragCancel = { dragFraction = null },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.14f)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceAtLeast(0.001f))
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.7f), Color.White))),
        )
    }
}

@Composable
private fun GlassIconButton(
    iconRes: Int,
    size: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    filled: Boolean = false,
    accent: Color = Color.White,
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "btnScale",
    )
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(
                if (filled) {
                    Brush.verticalGradient(listOf(Color.White, accent.copy(alpha = 0.9f)))
                } else {
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.05f)))
                },
            )
            .border(1.dp, Color.White.copy(alpha = if (filled) 0.5f else 0.14f), CircleShape)
            .pointerInput(onClick) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = if (filled) Color.Black else Color.White,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun GlassChip(text: String, accent: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFFF3B5C)))
            Spacer(Modifier.width(5.dp))
            Text(text, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * YouPlay-style "Crystal Liquid Glass": deep translucent body, specular top highlight, refractive
 * rim gradient and a faint accent caustic. Drawn without a backdrop so it also works in the
 * system overlay window (where no blur source exists).
 */
private fun Modifier.crystalGlass(shape: Shape, accent: Color): Modifier =
    this
        .clip(shape)
        .background(Brush.verticalGradient(listOf(GlassTop, GlassBottom)))
        .drawWithContent {
            // accent caustic
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 1.1f),
                    radius = size.maxDimension * 0.75f,
                ),
            )
            drawContent()
            // specular highlight
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.45f,
                ),
            )
        }
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.42f),
                    Color.White.copy(alpha = 0.06f),
                    accent.copy(alpha = 0.45f),
                ),
            ),
            shape = shape,
        )
        .clipToBounds()

// ─────────────────────────────────────────────────────────────────────────────────────────────
// Logic helpers
// ─────────────────────────────────────────────────────────────────────────────────────────────

private fun resolveLyricLine(entries: List<LyricsEntry>, positionMs: Long): IslandLyricLine? {
    if (entries.isEmpty()) return null
    if (positionMs + 300L < entries.first().time) {
        // Before the first line: show an intro hint with the upcoming line.
        return IslandLyricLine(text = "♪", nextText = entries.first().text, fraction = 1f)
    }
    val idx = LrcParser.findCurrentLineIndex(entries, positionMs, 0L)
    val line = entries.getOrNull(idx) ?: return null
    val next = entries.getOrNull(idx + 1)
    val text = if (line.isInstrumental || line.text.isBlank()) "♪ ♪ ♪" else line.text
    val fraction = lineFraction(line, next, positionMs)
    return IslandLyricLine(
        text = text,
        nextText = next?.text?.takeIf { it.isNotBlank() && !next.isInstrumental },
        fraction = fraction,
    )
}

/** Word/syllable-aware progress through [line]. Falls back to linear time progress. */
private fun lineFraction(line: LyricsEntry, next: LyricsEntry?, positionMs: Long): Float {
    val words = line.words
    if (!words.isNullOrEmpty()) {
        val totalChars = words.sumOf { it.text.length }.coerceAtLeast(1)
        var done = 0.0
        for (w in words) {
            val start = (w.startTime * 1000.0)
            val end = (w.endTime * 1000.0).coerceAtLeast(start + 1.0)
            when {
                positionMs >= end -> done += w.text.length
                positionMs > start -> done += w.text.length * ((positionMs - start) / (end - start))
                else -> break
            }
        }
        return (done / totalChars).toFloat().coerceIn(0f, 1f)
    }
    val end = when {
        line.durationMs > 0L -> line.time + line.durationMs
        next != null -> next.time
        else -> line.time + 4000L
    }
    val span = (end - line.time).coerceAtLeast(1L)
    return ((positionMs - line.time).toFloat() / span).coerceIn(0f, 1f)
}

private fun formatTime(ms: Long): String {
    val total = (ms / 1000L).coerceAtLeast(0L)
    val m = total / 60
    val s = total % 60
    return "$m:${s.toString().padStart(2, '0')}"
}

/**
 * Resolves the canvas video URLs (primary, fallback) for the current track using the same
 * resolver + cache as the full player, but independent of the full player's canvas toggle so the
 * island can play video even when the big-player canvas is off.
 */
@Composable
private fun rememberIslandCanvasUrls(
    mediaId: String,
    title: String,
    artist: String,
    enabled: Boolean,
): Pair<String?, String?> {
    val (sourcePref) = rememberPreference(CanvasSourceKey, defaultValue = CanvasSource.ALL.name)
    val canvasSource = remember(sourcePref) { CanvasSource.fromPreference(sourcePref) }
    var urls by remember(mediaId) { mutableStateOf<Pair<String?, String?>>(null to null) }
    LaunchedEffect(mediaId, enabled, canvasSource, title, artist) {
        if (!enabled || mediaId.isBlank()) {
            urls = null to null
            return@LaunchedEffect
        }
        val artwork = runCatching {
            withContext(Dispatchers.IO) {
                CanvasArtworkPlaybackCache.get(mediaId = mediaId, source = canvasSource)
            } ?: if (title.isNotBlank() || artist.isNotBlank()) {
                resolveCanvasArtworkForPlayback(
                    mediaId = mediaId,
                    songTitleRaw = title,
                    artistNameRaw = artist,
                    storefront = "us",
                    requireVertical = false,
                    allowNetwork = true,
                    source = canvasSource,
                )
            } else {
                null
            }
        }.getOrNull()
        urls = if (artwork == null) {
            null to null
        } else {
            val primary = artwork.preferredAnimationUrl?.takeIf { it.isNotBlank() }
            val fallback = artwork.videoUrl?.takeIf { it.isNotBlank() && it != primary }
            primary to fallback
        }
    }
    return urls
}
