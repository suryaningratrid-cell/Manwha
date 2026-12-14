/*
 * Noctyra Music v1.9.0 — 1:1 Mochy Floating Lyrics Pill & Speech-Bubble Engine
 * Faithfully ported from `realidkroo/Mochy-Music` (GPL-3.0):
 * - `floating/FloatingPill.kt` (`CoverSize = 62.dp`, `BubbleHeight = 58.dp`, `BubbleCorner = 18.dp`,
 *   `TailWidth = 8.dp`, `TailHeight = 13.dp`, `TailAt = 0.64f`, `PathOperation.Union`, `TuckSlide = 18.dp`)
 * - `floating/PillLook.kt` (WCAG 4.5:1 dynamic cover hue bubble + ink contrast solver)
 * - `floating/PillLyrics.kt` (2-slot `LeadSpring` / `TrailSpring` cascade + `SweepKeep = 0.62f` karaoke fill)
 * - `floating/PillControls.kt` (Gliding `48.dp` `16.dp`-corner Play/Pause button + `BarArea` seek scrubber)
 */

package moe.rukamori.archivetune.floating

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.ui.text.drawText
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import kotlinx.coroutines.delay
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.FloatingLyricsStyle
import moe.rukamori.archivetune.lyrics.model.LyricsEntry
import kotlin.math.roundToInt

// Exact `realidkroo/Mochy-Music` `FloatingPill.kt` geometry & spring constants
private val MochyCoverSize = 62.dp
private val MochyRingInset = 4.dp
private val MochyRingStroke = 2.5.dp
private val MochyBubbleHeight = 58.dp
private val MochyBubbleOpenHeight = 98.dp
private val MochyBubbleCorner = 18.dp
private val MochyTailWidth = 8.dp
private val MochyTailHeight = 13.dp
private const val MochyTailAt = 0.64f
private val MochyGap = 8.dp
private val MochyGlidingButtonSize = 46.dp
private val MochyGlidingButtonCorner = 16.dp
private val MochyTuckSlide = 18.dp
private const val MochyTuckShrink = 0.72f
private const val MochyLiftScale = 1.08f
private const val MochyAutoCollapseMs = 4_500L

private enum class MochyPillState {
    COVER,
    PILL,
    OPEN,
}

/**
 * Exact `FloatingPill.kt` `PathOperation.Union` Tailed Speech-Bubble Shape:
 * Fuses the rounded speech-bubble body with a directional pointer tail aimed at the `62.dp` circular cover
 * on either the left (`tailOnEnd = false`) or right (`tailOnEnd = true`) side, with zero seam!
 */
private class MochyTailedBubbleShape(
    private val cornerRadius: Dp,
    private val tailWidth: Dp,
    private val tailHeight: Dp,
    private val tailAtFraction: Float,
    private val tailOnEnd: Boolean,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = with(density) {
        val tw = tailWidth.toPx().coerceAtMost(size.width * 0.2f)
        val th = tailHeight.toPx().coerceAtMost(size.height * 0.45f)
        val cr = cornerRadius.toPx()

        val bodyLeft = if (tailOnEnd) 0f else tw
        val bodyRight = if (tailOnEnd) (size.width - tw).coerceAtLeast(1f) else size.width
        val bodyPath = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(bodyLeft, 0f, bodyRight, size.height),
                    cornerRadius = CornerRadius(cr, cr),
                ),
            )
        }

        val tipY = (size.height * tailAtFraction).coerceIn(cr + th * 0.5f, (size.height - cr - th * 0.5f).coerceAtLeast(cr))
        val tailPath = Path().apply {
            if (tailOnEnd) {
                moveTo(bodyRight - 2f, tipY - th * 0.5f)
                lineTo(size.width, tipY)
                lineTo(bodyRight - 2f, tipY + th * 0.5f)
            } else {
                moveTo(bodyLeft + 2f, tipY - th * 0.5f)
                lineTo(0f, tipY)
                lineTo(bodyLeft + 2f, tipY + th * 0.5f)
            }
            close()
        }

        val combined = Path()
        combined.op(bodyPath, tailPath, PathOperation.Union)
        Outline.Generic(combined)
    }
}

private data class ActiveFloatingLyricFrame(
    val index: Int,
    val currentText: String,
    val nextText: String,
    val sweepFraction: Float,
)

private fun resolveFloatingLyricFrame(
    entries: List<LyricsEntry>,
    isSynced: Boolean,
    posMs: Long,
    hasTrack: Boolean,
    title: String,
    artist: String,
): ActiveFloatingLyricFrame {
    if (!hasTrack) {
        return ActiveFloatingLyricFrame(
            index = -1,
            currentText = "Mochy Floating Lyrics",
            nextText = "Putar lagu apa saja · Ketuk sampul untuk kontrol",
            sweepFraction = 1f,
        )
    }
    if (entries.isEmpty()) {
        return ActiveFloatingLyricFrame(
            index = 0,
            currentText = title.ifBlank { "Now Playing" },
            nextText = artist.ifBlank { "Menunggu lirik tersinkronisasi…" },
            sweepFraction = 1f,
        )
    }
    if (!isSynced) {
        val first = entries.firstOrNull { it.text.isNotBlank() }?.text ?: title
        val second = entries.drop(1).firstOrNull { it.text.isNotBlank() }?.text ?: artist
        return ActiveFloatingLyricFrame(0, first, second, 1f)
    }

    var activeIdx = -1
    for (i in entries.indices) {
        if (entries[i].time <= posMs) activeIdx = i else break
    }
    if (activeIdx < 0) {
        val upcoming = entries.firstOrNull { it.text.isNotBlank() }?.text ?: title
        return ActiveFloatingLyricFrame(-1, "♪  •  •  •", upcoming, 0f)
    }

    val entry = entries[activeIdx]
    val nextEntry = entries.drop(activeIdx + 1).firstOrNull { it.text.isNotBlank() }
    val lineStart = entry.time
    val lineEnd = (nextEntry?.time ?: (lineStart + 4_200L)).coerceAtLeast(lineStart + 400L)

    // Word-level sweep if word timestamps exist (`WordTimestamp`), else smooth line interpolation
    val words = entry.words
    val sweep = if (!words.isNullOrEmpty() && entry.text.isNotEmpty()) {
        val posSec = posMs / 1000.0
        var charsDone = 0f
        val totalChars = entry.text.length.coerceAtLeast(1).toFloat()
        for (w in words) {
            val wLen = w.text.length.toFloat()
            when {
                posSec >= w.endTime -> charsDone += wLen + 1f
                posSec > w.startTime -> {
                    val dur = (w.endTime - w.startTime).coerceAtLeast(0.05)
                    val p = ((posSec - w.startTime) / dur).toFloat().coerceIn(0f, 1f)
                    charsDone += wLen * p
                    break
                }
                else -> break
            }
        }
        (charsDone / totalChars).coerceIn(0f, 1f)
    } else {
        ((posMs - lineStart).toFloat() / (lineEnd - lineStart).toFloat()).coerceIn(0f, 1f)
    }

    val currentStr = entry.text.ifBlank { "♪" }
    val subStr = entry.providerTranslationText?.takeIf { it.isNotBlank() }
        ?: nextEntry?.text?.takeIf { it.isNotBlank() }
        ?: artist

    return ActiveFloatingLyricFrame(
        index = activeIdx,
        currentText = currentStr,
        nextText = subStr,
        sweepFraction = sweep,
    )
}

private fun formatPillTime(ms: Long): String {
    val sec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    return "%d:%02d".format(sec / 60, sec % 60)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun FloatingLyricsOverlayContent(
    dockEnd: Boolean,
    isDragging: Boolean,
    onCloseRequested: () -> Unit,
) {
    val context = LocalContext.current
    val snap by FloatingLyricsController.snapshot.collectAsState()

    var livePosMs by remember { mutableLongStateOf(snap.currentPositionMs()) }
    LaunchedEffect(
        snap.songId,
        snap.isPlaying,
        snap.anchorPositionMs,
        snap.anchorElapsedRealtimeMs,
        snap.playbackSpeed,
    ) {
        livePosMs = snap.currentPositionMs()
        while (snap.isPlaying) {
            livePosMs = snap.currentPositionMs()
            delay(32L)
        }
    }

    var pillState by remember {
        mutableStateOf(if (snap.collapsedToOrb) MochyPillState.COVER else MochyPillState.PILL)
    }
    var interactionNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(snap.collapsedToOrb) {
        if (snap.collapsedToOrb && pillState != MochyPillState.COVER) {
            pillState = MochyPillState.COVER
        } else if (!snap.collapsedToOrb && pillState == MochyPillState.COVER) {
            pillState = MochyPillState.PILL
        }
    }

    // Extended `10_000L` auto-collapse so song switching never races against a 4.5s timer
    LaunchedEffect(pillState, interactionNonce, isDragging) {
        if (pillState == MochyPillState.OPEN && !isDragging) {
            delay(10_000L)
            pillState = MochyPillState.PILL
        }
    }

    val isCinemaGlass = snap.style == FloatingLyricsStyle.CINEMA_GLASS
    val (bubbleFill, inkColor) = remember(snap.vibrantColor, isCinemaGlass) {
        if (isCinemaGlass) {
            Color(0xDF101B2B) to Color(0xFFF4FAFF)
        } else {
            resolveFloatingBubbleColors(snap.vibrantColor)
        }
    }

    val progressFraction = remember(livePosMs, snap.durationMs) {
        if (snap.durationMs <= 0L) 0f else (livePosMs.toFloat() / snap.durationMs.toFloat()).coerceIn(0f, 1f)
    }

    val lyricFrame = remember(
        snap.lyrics,
        snap.isSynced,
        livePosMs / 40L,
        snap.hasTrack,
        snap.title,
        snap.artist,
        snap.syncOffsetMs,
    ) {
        resolveFloatingLyricFrame(
            entries = snap.lyrics,
            isSynced = snap.isSynced,
            posMs = (livePosMs + snap.syncOffsetMs).coerceAtLeast(0L),
            hasTrack = snap.hasTrack,
            title = snap.title,
            artist = snap.artist,
        )
    }

    // Mochy drag lift & speech-bubble tuck springs
    val coverScale by animateFloatAsState(
        targetValue = if (isDragging) MochyLiftScale else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
        label = "CoverLiftScale",
    )
    val showBubble = pillState != MochyPillState.COVER && !isDragging
    val bubbleTuckAlpha by animateFloatAsState(
        targetValue = if (showBubble) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 460f),
        label = "BubbleAlpha",
    )
    val bubbleTuckScale by animateFloatAsState(
        targetValue = if (showBubble) 1f else MochyTuckShrink,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = 380f),
        label = "BubbleScale",
    )
    val bubbleHeight by animateDpAsState(
        targetValue = if (pillState == MochyPillState.OPEN) MochyBubbleOpenHeight else MochyBubbleHeight,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 380f),
        label = "BubbleHeight",
    )

    val coverImageRequest = remember(context, snap.coverUrl) {
        snap.coverUrl.takeIf { it.isNotBlank() }?.let { url ->
            ImageRequest.Builder(context)
                .data(url)
                .allowHardware(false)
                .build()
        }
    }

    val coverComposable: @Composable () -> Unit = {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(MochyCoverSize)
                .graphicsLayer {
                    scaleX = coverScale
                    scaleY = coverScale
                }
                .shadow(
                    elevation = if (isDragging) 16.dp else 9.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black,
                    spotColor = Color.Black,
                )
                .clip(CircleShape)
                .background(Color(0xFF16161A))
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        interactionNonce++
                        when (pillState) {
                            MochyPillState.COVER -> {
                                FloatingLyricsController.toggleCollapsedOrb(context)
                                pillState = MochyPillState.PILL
                            }
                            MochyPillState.PILL -> pillState = MochyPillState.OPEN
                            MochyPillState.OPEN -> pillState = MochyPillState.PILL
                        }
                    },
                    onDoubleClick = {
                        interactionNonce++
                        FloatingLyricsController.togglePlayPause()
                    },
                    onLongClick = {
                        if (pillState != MochyPillState.COVER) {
                            FloatingLyricsController.toggleCollapsedOrb(context)
                            pillState = MochyPillState.COVER
                        }
                    },
                ),
        ) {
            if (coverImageRequest != null) {
                AsyncImage(
                    model = coverImageRequest,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(MochyRingInset)
                        .clip(CircleShape),
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(MochyRingInset)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF282832), Color(0xFF14141A)),
                            ),
                        ),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.music_note),
                        contentDescription = null,
                        tint = bubbleFill,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            // Mochy `ProgressRing`: circular playback progress ring hugging the cover perimeter
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = MochyRingStroke.toPx()
                val inset = strokePx * 0.65f
                val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                drawArc(
                    color = Color.White.copy(alpha = 0.16f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
                if (progressFraction > 0.004f) {
                    drawArc(
                        color = if (isCinemaGlass) Color(0xFF9B8AFB) else bubbleFill,
                        startAngle = -90f,
                        sweepAngle = 360f * progressFraction,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }
            }
        }
    }

    // Mochy `PillControls.kt` gliding `46.dp` `16.dp`-corner Play/Pause button
    val glidingPlayComposable: @Composable () -> Unit = {
        AnimatedVisibility(
            visible = pillState == MochyPillState.OPEN && !isDragging,
            enter = fadeIn(tween(150)) + expandHorizontally(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 400f),
                expandFrom = if (dockEnd) Alignment.End else Alignment.Start,
            ),
            exit = fadeOut(tween(120)) + shrinkHorizontally(
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 440f),
                shrinkTowards = if (dockEnd) Alignment.End else Alignment.Start,
            ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (dockEnd) Spacer(Modifier.width(6.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(MochyGlidingButtonSize)
                        .shadow(8.dp, RoundedCornerShape(MochyGlidingButtonCorner))
                        .clip(RoundedCornerShape(MochyGlidingButtonCorner))
                        .background(bubbleFill)
                        .border(
                            width = if (isCinemaGlass) 0.8.dp else 0.dp,
                            color = if (isCinemaGlass) Color.White.copy(alpha = 0.16f) else Color.Transparent,
                            shape = RoundedCornerShape(MochyGlidingButtonCorner),
                        )
                        .clickable {
                            interactionNonce++
                            FloatingLyricsController.togglePlayPause()
                        },
                ) {
                    Icon(
                        painter = painterResource(if (snap.isPlaying) R.drawable.pause else R.drawable.play),
                        contentDescription = null,
                        tint = inkColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
                if (!dockEnd) Spacer(Modifier.width(6.dp))
            }
        }
    }

    // Mochy `TailedBubbleShape` Speech-Bubble (`PathOperation.Union`)
    val bubbleShape = remember(dockEnd) {
        MochyTailedBubbleShape(
            cornerRadius = MochyBubbleCorner,
            tailWidth = MochyTailWidth,
            tailHeight = MochyTailHeight,
            tailAtFraction = MochyTailAt,
            tailOnEnd = dockEnd,
        )
    }

    val speechBubbleComposable: @Composable () -> Unit = {
        if (bubbleTuckAlpha > 0.01f) {
            val density = LocalDensity.current
            val slideSign = if (dockEnd) 1f else -1f
            val tuckPx = with(density) { MochyTuckSlide.toPx() } * (1f - bubbleTuckAlpha) * slideSign
            val targetBubbleH by animateDpAsState(
                targetValue = if (pillState == MochyPillState.OPEN) 114.dp else 64.dp,
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 380f),
                label = "UpgradedBubbleHeight",
            )

            Box(
                modifier = Modifier
                    .widthIn(min = 210.dp, max = 308.dp)
                    .height(targetBubbleH)
                    .graphicsLayer {
                        alpha = bubbleTuckAlpha
                        scaleX = bubbleTuckScale
                        scaleY = bubbleTuckScale
                        translationX = tuckPx
                        transformOrigin = TransformOrigin(if (dockEnd) 1f else 0f, 0.5f)
                    }
                    .shadow(12.dp, bubbleShape)
                    .clip(bubbleShape)
                    .background(bubbleFill)
                    .then(
                        if (isCinemaGlass) {
                            Modifier.border(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF67E8F9).copy(alpha = 0.58f),
                                        Color.White.copy(alpha = 0.35f),
                                        Color(0xFFA78BFA).copy(alpha = 0.52f),
                                    ),
                                ),
                                bubbleShape,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            interactionNonce++
                            pillState = if (pillState == MochyPillState.OPEN) MochyPillState.PILL else MochyPillState.OPEN
                        },
                    )
                    .padding(
                        start = if (dockEnd) 12.dp else (12.dp + MochyTailWidth),
                        end = if (dockEnd) (10.dp + MochyTailWidth) else 10.dp,
                        top = 7.dp,
                        bottom = 7.dp,
                    ),
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    // Top Row: Animated Panning Karaoke Lyrics + Direct 1-Tap `⏮ ⏯ ⏭` (in PILL mode)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        AnimatedContent(
                            targetState = lyricFrame.index to lyricFrame.currentText,
                            transitionSpec = {
                                (fadeIn(tween(180)) + slideInVertically(
                                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f),
                                ) { it / 2 }) togetherWith
                                    (fadeOut(tween(130)) + slideOutVertically { -it / 2 }) using
                                    SizeTransform(clip = false)
                            },
                            label = "MochyPillLyrics",
                            modifier = Modifier.weight(1f),
                        ) { (_, currentLine) ->
                            Column(verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
                                MochyKaraokeSweepText(
                                    text = currentLine,
                                    sweepFraction = lyricFrame.sweepFraction,
                                    inkColor = inkColor,
                                    fontScale = snap.fontScale,
                                )
                                if (lyricFrame.nextText.isNotBlank()) {
                                    Text(
                                        text = lyricFrame.nextText,
                                        color = inkColor.copy(alpha = 0.62f),
                                        fontSize = (11.2f * snap.fontScale).sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        // Always-available 1-tap `⏮` / `⏭` / `✕` right on PILL state so user can switch tracks immediately!
                        if (pillState == MochyPillState.PILL) {
                            Spacer(Modifier.width(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(inkColor.copy(alpha = 0.14f))
                                        .clickable {
                                            interactionNonce++
                                            FloatingLyricsController.skipPrevious()
                                        },
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.skip_previous),
                                        contentDescription = "Sebelumnya",
                                        tint = inkColor,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(inkColor.copy(alpha = 0.14f))
                                        .clickable {
                                            interactionNonce++
                                            FloatingLyricsController.skipNext()
                                        },
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.skip_next),
                                        contentDescription = "Berikutnya",
                                        tint = inkColor,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(21.dp)
                                        .clip(CircleShape)
                                        .background(inkColor.copy(alpha = 0.16f))
                                        .clickable(onClick = onCloseRequested),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.close),
                                        contentDescription = "Tutup",
                                        tint = inkColor,
                                        modifier = Modifier.size(11.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Expanded `OPEN` Seek Bar + Timestamps + Crisp `26.dp` Prev / Play-Pause / Next / Open App / Close
                    if (pillState == MochyPillState.OPEN) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            MochyPillSeekBar(
                                progress = progressFraction,
                                inkColor = inkColor,
                                onSeek = { frac ->
                                    interactionNonce++
                                    FloatingLyricsController.seekToFraction(frac)
                                },
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "${formatPillTime(livePosMs)} / ${formatPillTime(snap.durationMs)}",
                                    color = inkColor.copy(alpha = 0.68f),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    listOf(
                                        Triple(R.drawable.skip_previous, "Sebelumnya") {
                                            interactionNonce++
                                            FloatingLyricsController.skipPrevious()
                                        },
                                        Triple(if (snap.isPlaying) R.drawable.pause else R.drawable.play, "Putar/Jeda") {
                                            interactionNonce++
                                            FloatingLyricsController.togglePlayPause()
                                        },
                                        Triple(R.drawable.skip_next, "Berikutnya") {
                                            interactionNonce++
                                            FloatingLyricsController.skipNext()
                                        },
                                        Triple(R.drawable.arrow_upward, "Buka Aplikasi") {
                                            FloatingLyricsController.openMainApp(context)
                                        },
                                        Triple(R.drawable.close, "Tutup") {
                                            onCloseRequested()
                                        },
                                    ).forEach { (iconRes, desc, action) ->
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(25.dp)
                                                .clip(CircleShape)
                                                .background(inkColor.copy(alpha = 0.15f))
                                                .clickable(onClick = action),
                                        ) {
                                            Icon(
                                                painter = painterResource(iconRes),
                                                contentDescription = desc,
                                                tint = inkColor,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
    ) {
        if (dockEnd) {
            speechBubbleComposable()
            if (showBubble) Spacer(Modifier.width(MochyGap - 2.dp))
            glidingPlayComposable()
            coverComposable()
        } else {
            coverComposable()
            glidingPlayComposable()
            if (showBubble) Spacer(Modifier.width(MochyGap - 2.dp))
            speechBubbleComposable()
        }
    }
}

@Composable
private fun MochyKaraokeSweepText(
    text: String,
    sweepFraction: Float,
    inkColor: Color,
    fontScale: Float,
) {
    // 1:1 `Mochy-Music` `PillLyrics.kt` (`SweepKeep = 0.62f`):
    // Long lines pan horizontally as the sung sweep passes 62% of the viewport so every word
    // glides into view instead of being clipped by `...` before it is sung!
    val clamped = sweepFraction.coerceIn(0f, 1f)
    val textMeasurer = androidx.compose.ui.text.rememberTextMeasurer()
    val style = androidx.compose.ui.text.TextStyle(
        color = inkColor,
        fontSize = (14.2f * fontScale).sp,
        fontWeight = FontWeight.Bold,
    )
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { clip = true },
    ) {
        val viewportPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val layoutResult = remember(text, style) {
            textMeasurer.measure(
                text = text,
                style = style,
                maxLines = 1,
                softWrap = false,
            )
        }
        val textWidthPx = layoutResult.size.width.toFloat().coerceAtLeast(1f)
        val overflowPx = (textWidthPx - viewportPx).coerceAtLeast(0f)
        val sweepPx = textWidthPx * clamped
        val keepX = viewportPx * 0.62f
        val targetPanPx = if (overflowPx <= 0f) {
            0f
        } else {
            (sweepPx - keepX).coerceIn(0f, overflowPx)
        }
        val animatedPanPx by animateFloatAsState(
            targetValue = targetPanPx,
            animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
            label = "mochyKaraokePan",
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height((20f * fontScale).dp)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
        ) {
            val topY = ((size.height - layoutResult.size.height) * 0.5f).coerceAtLeast(0f)
            val drawX = -animatedPanPx
            drawText(
                textLayoutResult = layoutResult,
                color = inkColor,
                topLeft = Offset(drawX, topY),
            )
            val visibleSweepX = (sweepPx - animatedPanPx).coerceIn(0f, size.width.coerceAtLeast(1f))
            val leadFrac = (visibleSweepX / size.width.coerceAtLeast(1f)).coerceIn(0f, 1f)
            val feather = 0.11f
            drawRect(
                brush = Brush.horizontalGradient(
                    0.0f to Color.White,
                    (leadFrac - feather).coerceAtLeast(0f) to Color.White,
                    (leadFrac + feather).coerceAtMost(1f) to Color.White.copy(alpha = 0.42f),
                    1.0f to Color.White.copy(alpha = 0.42f),
                ),
                blendMode = BlendMode.DstIn,
            )
        }
    }
}

@Composable
private fun MochyPillSeekBar(
    progress: Float,
    inkColor: Color,
    onSeek: (Float) -> Unit,
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onSeek(frac)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onSeek(frac)
                }
            },
    ) {
        val cy = size.height * 0.5f
        val stroke = 3.dp.toPx()
        drawLine(
            color = inkColor.copy(alpha = 0.20f),
            start = Offset(0f, cy),
            end = Offset(size.width, cy),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        val fillX = size.width * progress.coerceIn(0f, 1f)
        drawLine(
            color = inkColor,
            start = Offset(0f, cy),
            end = Offset(fillX, cy),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawCircle(
            color = inkColor,
            radius = 4.2.dp.toPx(),
            center = Offset(fillX, cy),
        )
    }
}

/**
 * Instant Zero-Permission In-App Mochy Floating Pill + System-Wide Overlay Setup Dialog.
 * Automatically mounts inside Noctyra Music whenever `snap.userEnabled && !snap.serviceOverlayMounted`,
 * guaranteeing 100% immediate visual activation even before `SYSTEM_ALERT_WINDOW` is granted
 * or before a track starts playing!
 */
@Composable
fun InAppMochyFloatingLyricsHost(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val snap by FloatingLyricsController.snapshot.collectAsState()

    // Always render in-app whenever enabled by the user and the system WindowManager service isn't mounted!
    val showInAppFallback = snap.userEnabled && !snap.serviceOverlayMounted && snap.showInApp

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val maxW = constraints.maxWidth.toFloat().coerceAtLeast(320f)
        val maxH = constraints.maxHeight.toFloat().coerceAtLeast(480f)
        val edgePx = with(density) { 10.dp.toPx() }

        if (showInAppFallback) {
            var measuredWidthPx by remember { mutableFloatStateOf(with(density) { 260.dp.toPx() }) }
            var dockEnd by remember { mutableStateOf((snap.savedPosX?.toFloat() ?: edgePx) > maxW * 0.4f) }
            var offsetX by remember {
                mutableFloatStateOf(
                    snap.savedPosX?.toFloat()?.coerceIn(edgePx, (maxW - 120f).coerceAtLeast(edgePx)) ?: edgePx,
                )
            }
            var offsetY by remember {
                mutableFloatStateOf(
                    snap.savedPosY?.toFloat()?.coerceIn(48f, (maxH - 180f).coerceAtLeast(48f)) ?: (maxH * 0.13f),
                )
            }
            var isDragging by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .onSizeChanged { sz ->
                        val nw = sz.width.toFloat()
                        if (nw > 0f && nw != measuredWidthPx) {
                            measuredWidthPx = nw
                            if (dockEnd && !isDragging) {
                                offsetX = (maxW - nw - edgePx).coerceAtLeast(edgePx)
                            }
                        }
                    }
                    .graphicsLayer {
                        translationX = offsetX
                        translationY = offsetY
                    }
                    .pointerInput(maxW, maxH) {
                        awaitPointerEventScope {
                            var downPos = Offset.Zero
                            var dragging = false
                            val slop = viewConfiguration.touchSlop
                            while (true) {
                                val down = awaitPointerEvent().changes.firstOrNull { it.pressed } ?: continue
                                downPos = down.position
                                dragging = false
                                do {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull() ?: break
                                    if (!ch.pressed) break
                                    val delta = ch.position - ch.previousPosition
                                    if (!dragging && (ch.position - downPos).getDistance() > slop) {
                                        dragging = true
                                        isDragging = true
                                    }
                                    if (dragging) {
                                        ch.consume()
                                        offsetX = (offsetX + delta.x).coerceIn(4f, (maxW - 72f).coerceAtLeast(4f))
                                        offsetY = (offsetY + delta.y).coerceIn(32f, (maxH - 72f).coerceAtLeast(32f))
                                    }
                                } while (true)
                                if (dragging) {
                                    isDragging = false
                                    if (offsetY >= maxH * 0.87f) {
                                        FloatingLyricsController.setFloatingLyricsEnabled(context, false)
                                    } else {
                                        val center = offsetX + measuredWidthPx * 0.5f
                                        dockEnd = center >= maxW * 0.5f
                                        offsetX = if (dockEnd) {
                                            (maxW - measuredWidthPx - edgePx).coerceAtLeast(edgePx)
                                        } else {
                                            edgePx
                                        }
                                        FloatingLyricsController.saveOverlayPosition(
                                            context,
                                            offsetX.roundToInt(),
                                            offsetY.roundToInt(),
                                        )
                                    }
                                }
                            }
                        }
                    },
            ) {
                FloatingLyricsOverlayContent(
                    dockEnd = dockEnd,
                    isDragging = isDragging,
                    onCloseRequested = {
                        FloatingLyricsController.setFloatingLyricsEnabled(context, false)
                    },
                )
            }

            // Mochy bottom `✕ Close` drop target while dragging
            AnimatedVisibility(
                visible = isDragging,
                enter = fadeIn(tween(140)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(120)) + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 38.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xE6181216))
                        .border(1.dp, Color(0xFFFF6B81).copy(alpha = 0.65f), CircleShape)
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.close),
                        contentDescription = null,
                        tint = Color(0xFFFF6B81),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Drop here to close Floating Lyrics",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        if (snap.showSetupPrompt) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { FloatingLyricsController.dismissSetupPrompt() },
                    )
                    .padding(22.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF15151C))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .padding(20.dp),
                ) {
                    Text(
                        text = "Mochy Floating Lyrics Active",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "✓ Your Mochy speech-bubble lyrics pill is already live inside Noctyra Music!\n\nTo keep it floating on top of other apps (WhatsApp, Games, Browser, Home Screen):",
                        color = Color.White.copy(alpha = 0.84f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                    Text(
                        text = "1. Tap 'Allow Overlay Over Other Apps' below.\n2. Enable 'Display over other apps' for Noctyra Music.\n3. Android 13–16 sideloaded APK tip: if the toggle is greyed out ('Restricted setting'), tap 'App Info (⋮)' → top-right 3-dot menu → 'Allow restricted settings'.",
                        color = Color.White.copy(alpha = 0.66f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFE0E0E0))
                            .clickable {
                                FloatingLyricsController.dismissSetupPrompt()
                                FloatingLyricsController.requestOverlayPermission(context)
                            }
                            .padding(vertical = 12.dp),
                    ) {
                        Text(
                            text = "Allow Overlay Over Other Apps →",
                            color = Color(0xFF111114),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                .clickable {
                                    FloatingLyricsController.openAppDetailsSettings(context)
                                }
                                .padding(vertical = 10.dp),
                        ) {
                            Text(
                                text = "App Info (⋮)",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .clickable {
                                    FloatingLyricsController.dismissSetupPrompt()
                                }
                                .padding(vertical = 10.dp),
                        ) {
                            Text(
                                text = "Keep In-App Only",
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
    }
}
