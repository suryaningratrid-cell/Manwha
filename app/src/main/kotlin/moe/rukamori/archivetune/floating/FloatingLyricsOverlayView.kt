/*
 * Noctyra Music — Floating Lyrics Overlay Compose UI
 * Ported & adapted from realidkroo/Mochy-Music `floating/{FloatingPill,PillLyrics,PillControls,PillLook}.kt` (GPL-3.0)
 */

package moe.rukamori.archivetune.floating

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.FloatingLyricsStyle
import moe.rukamori.archivetune.lyrics.model.LyricsEntry

private data class ActiveFloatingLyricFrame(
    val lineIndex: Int,
    val primaryText: String,
    val secondaryText: String,
    val sungChars: Int,
    val lineFraction: Float,
    val isInterlude: Boolean,
)

private fun computeFloatingLyricFrame(
    entries: List<LyricsEntry>,
    isSynced: Boolean,
    positionMs: Long,
    fallbackTitle: String,
    fallbackArtist: String,
): ActiveFloatingLyricFrame {
    val valid = entries.filter { it.time >= 0L }
    if (valid.isEmpty()) {
        return ActiveFloatingLyricFrame(
            lineIndex = -1,
            primaryText = fallbackTitle.ifBlank { "Noctyra Music" },
            secondaryText = fallbackArtist.ifBlank { "Waiting for lyrics…" },
            sungChars = fallbackTitle.length,
            lineFraction = 0f,
            isInterlude = false,
        )
    }

    if (!isSynced) {
        val firstNonBlank = valid.firstOrNull { it.text.isNotBlank() }
        val nextNonBlank = valid.drop(1).firstOrNull { it.text.isNotBlank() }
        return ActiveFloatingLyricFrame(
            lineIndex = 0,
            primaryText = firstNonBlank?.text ?: fallbackTitle,
            secondaryText = nextNonBlank?.text ?: fallbackArtist,
            sungChars = (firstNonBlank?.text ?: fallbackTitle).length,
            lineFraction = 0f,
            isInterlude = false,
        )
    }

    if (positionMs < valid.first().time) {
        val firstLine = valid.firstOrNull { it.text.isNotBlank() }?.text.orEmpty()
        return ActiveFloatingLyricFrame(
            lineIndex = -1,
            primaryText = "",
            secondaryText = firstLine.ifBlank { fallbackArtist },
            sungChars = 0,
            lineFraction = 0f,
            isInterlude = true,
        )
    }

    val idx = valid.indexOfLast { it.time <= positionMs }.coerceAtLeast(0)
    val current = valid[idx]
    val nextEntry = valid.drop(idx + 1).firstOrNull { it.text.isNotBlank() }
    val nextTime = valid.getOrNull(idx + 1)?.time ?: (current.time + 5_000L)
    val cleanText = current.text.trim()

    if (cleanText.isEmpty() || current.isInstrumental) {
        return ActiveFloatingLyricFrame(
            lineIndex = idx,
            primaryText = "",
            secondaryText = nextEntry?.text?.trim().orEmpty().ifBlank { fallbackArtist },
            sungChars = 0,
            lineFraction = 0f,
            isInterlude = true,
        )
    }

    val spanMs = (nextTime - current.time).coerceAtLeast(380L)
    val frac = ((positionMs - current.time).toFloat() / spanMs.toFloat()).coerceIn(0f, 1f)

    val words = current.words
    val litChars = if (!words.isNullOrEmpty()) {
        val posSec = positionMs / 1000.0
        var count = 0
        for (w in words) {
            when {
                posSec >= w.endTime -> count += w.text.length + 1
                posSec > w.startTime -> {
                    val wf = ((posSec - w.startTime) / (w.endTime - w.startTime).coerceAtLeast(0.04)).toFloat().coerceIn(0f, 1f)
                    count += (w.text.length * wf).roundToInt()
                    break
                }
                else -> break
            }
        }
        count.coerceIn(0, cleanText.length)
    } else {
        (cleanText.length * frac).roundToInt().coerceIn(0, cleanText.length)
    }

    val subLine = current.providerTranslationText?.takeIf { it.isNotBlank() }
        ?: current.providerRomanizedText?.takeIf { it.isNotBlank() }
        ?: nextEntry?.text?.trim().orEmpty()

    return ActiveFloatingLyricFrame(
        lineIndex = idx,
        primaryText = cleanText,
        secondaryText = subLine,
        sungChars = litChars,
        lineFraction = frac,
        isInterlude = false,
    )
}

private fun formatFloatingClock(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    return "%d:%02d".format(totalSec / 60, totalSec % 60)
}

@Composable
internal fun FloatingLyricsOverlayContent(
    dockEnd: Boolean,
    isDragging: Boolean,
    onCloseRequested: () -> Unit,
) {
    val context = LocalContext.current
    val snap by FloatingLyricsController.snapshot.collectAsState()

    var positionMs by remember { mutableLongStateOf(snap.currentPositionMs()) }
    LaunchedEffect(snap.isPlaying, snap.anchorElapsedRealtimeMs, snap.songId) {
        positionMs = snap.currentPositionMs()
        if (!snap.isPlaying) return@LaunchedEffect
        while (isActive) {
            positionMs = snap.currentPositionMs()
            delay(40L)
        }
    }

    var expanded by remember { mutableStateOf(false) }
    var interactionTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(expanded, interactionTick, isDragging, snap.touchLocked) {
        if (isDragging || snap.touchLocked) {
            expanded = false
            return@LaunchedEffect
        }
        if (expanded) {
            delay(4_500L)
            expanded = false
        }
    }

    val adjustedPositionMs = (positionMs + snap.syncOffsetMs).coerceAtLeast(0L)
    val lyricFrame = remember(snap.lyrics, snap.isSynced, adjustedPositionMs / 45L, snap.title, snap.artist) {
        computeFloatingLyricFrame(
            entries = snap.lyrics,
            isSynced = snap.isSynced,
            positionMs = adjustedPositionMs,
            fallbackTitle = snap.title,
            fallbackArtist = snap.artist,
        )
    }

    val progressFraction = if (snap.durationMs > 0L) {
        (positionMs.toFloat() / snap.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val coverRequest = remember(context, snap.coverUrl) {
        snap.coverUrl.takeIf { it.isNotBlank() }?.let { url ->
            ImageRequest.Builder(context)
                .data(url)
                .size(168, 168)
                .allowHardware(false)
                .build()
        }
    }

    val (rawBubbleColor, rawInkColor) = remember(snap.vibrantColor) {
        resolveFloatingBubbleColors(snap.vibrantColor)
    }
    val bubbleColor by animateColorAsState(rawBubbleColor, tween(380), label = "FloatBubbleBg")
    val inkColor by animateColorAsState(rawInkColor, tween(380), label = "FloatBubbleInk")
    val vibrantAccent = remember(snap.vibrantColor) {
        if (snap.vibrantColor != 0) Color(snap.vibrantColor) else Color(0xFF9B8AFB)
    }

    when (snap.style) {
        FloatingLyricsStyle.MOCHY_BUBBLE -> {
            MochySpeechBubbleOverlay(
                snap = snap,
                lyricFrame = lyricFrame,
                progressFraction = progressFraction,
                positionMs = positionMs,
                coverRequest = coverRequest,
                bubbleColor = bubbleColor,
                inkColor = inkColor,
                dockEnd = dockEnd,
                isDragging = isDragging,
                expanded = expanded,
                onToggleExpanded = {
                    if (!snap.touchLocked) {
                        interactionTick++
                        expanded = !expanded
                    }
                },
                onControlTouched = { interactionTick++ },
                onCloseRequested = onCloseRequested,
            )
        }

        FloatingLyricsStyle.CINEMA_GLASS -> {
            CinemaGlassFloatingBar(
                snap = snap,
                lyricFrame = lyricFrame,
                progressFraction = progressFraction,
                positionMs = positionMs,
                coverRequest = coverRequest,
                accent = vibrantAccent,
                expanded = expanded,
                onToggleExpanded = {
                    if (!snap.touchLocked) {
                        interactionTick++
                        expanded = !expanded
                    }
                },
                onControlTouched = { interactionTick++ },
                onCloseRequested = onCloseRequested,
            )
        }
    }
}

@Composable
private fun MochySpeechBubbleOverlay(
    snap: FloatingLyricsSnapshot,
    lyricFrame: ActiveFloatingLyricFrame,
    progressFraction: Float,
    positionMs: Long,
    coverRequest: ImageRequest?,
    bubbleColor: Color,
    inkColor: Color,
    dockEnd: Boolean,
    isDragging: Boolean,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onControlTouched: () -> Unit,
    onCloseRequested: () -> Unit,
) {
    val context = LocalContext.current
    val fontScale = snap.fontScale.coerceIn(0.75f, 1.45f)
    val bubbleShape = remember(dockEnd) {
        if (dockEnd) {
            RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 20.dp, bottomEnd = 6.dp)
        } else {
            RoundedCornerShape(topStart = 20.dp, bottomStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp)
        }
    }

    Column(
        horizontalAlignment = if (dockEnd) Alignment.End else Alignment.Start,
        modifier = Modifier.padding(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (!dockEnd) {
                MochyFloatingCoverBadge(
                    coverRequest = coverRequest,
                    progressFraction = progressFraction,
                    ringColor = bubbleColor,
                    isPlaying = snap.isPlaying,
                    onClick = if (!snap.touchLocked) {
                        { FloatingLyricsController.toggleCollapsedOrb(context) }
                    } else null,
                )
            }

            // Speech bubble collapses cleanly to cover-only while actively dragged OR tucked into Cover Orb (`PillShape.COVER`)
            AnimatedVisibility(
                visible = !isDragging && !snap.collapsedToOrb,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(120)),
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 148.dp, max = 268.dp)
                        .shadow(8.dp, bubbleShape, clip = false)
                        .clip(bubbleShape)
                        .background(bubbleColor)
                        .border(0.8.dp, inkColor.copy(alpha = 0.12f), bubbleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = !snap.touchLocked,
                            onClick = onToggleExpanded,
                        )
                        .padding(horizontal = 13.dp, vertical = 9.dp),
                ) {
                    FloatingSweptLyricsColumn(
                        lyricFrame = lyricFrame,
                        litColor = inkColor,
                        unsungColor = inkColor.copy(alpha = 0.42f),
                        secondaryColor = inkColor.copy(alpha = 0.58f),
                        fontScale = fontScale,
                        fallbackTitle = snap.title,
                    )
                }
            }

            if (dockEnd) {
                MochyFloatingCoverBadge(
                    coverRequest = coverRequest,
                    progressFraction = progressFraction,
                    ringColor = bubbleColor,
                    isPlaying = snap.isPlaying,
                    onClick = if (!snap.touchLocked) {
                        { FloatingLyricsController.toggleCollapsedOrb(context) }
                    } else null,
                )
            }
        }

        // Expanded Mochy PillControls deck (Play/Pause, Prev, Next, Scrub Bar, Open App, Close)
        AnimatedVisibility(
            visible = expanded && !isDragging && !snap.touchLocked,
            enter = expandVertically(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(160)),
            exit = shrinkVertically(tween(150)) + fadeOut(tween(120)),
        ) {
            FloatingExpandedControlsDeck(
                isPlaying = snap.isPlaying,
                progressFraction = progressFraction,
                positionMs = positionMs,
                durationMs = snap.durationMs,
                surfaceColor = bubbleColor,
                inkColor = inkColor,
                onControlTouched = onControlTouched,
                onOpenApp = { FloatingLyricsController.openMainApp(context) },
                onLockTouch = { FloatingLyricsController.setTouchLocked(context, true) },
                onClose = onCloseRequested,
            )
        }
    }
}

@Composable
private fun CinemaGlassFloatingBar(
    snap: FloatingLyricsSnapshot,
    lyricFrame: ActiveFloatingLyricFrame,
    progressFraction: Float,
    positionMs: Long,
    coverRequest: ImageRequest?,
    accent: Color,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onControlTouched: () -> Unit,
    onCloseRequested: () -> Unit,
) {
    val context = LocalContext.current
    val glassBg = Color(0xFF0A0B10).copy(alpha = if (snap.touchLocked) 0.56f else 0.82f)
    val litAccent = lerp(Color.White, accent, 0.35f)
    val shape = RoundedCornerShape(22.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(6.dp),
    ) {
        Box(
            modifier = Modifier
                .widthIn(min = 210.dp, max = 320.dp)
                .shadow(10.dp, shape, clip = false)
                .clip(shape)
                .background(glassBg)
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            accent.copy(alpha = 0.52f),
                            Color.White.copy(alpha = 0.16f),
                            accent.copy(alpha = 0.36f),
                        ),
                    ),
                    shape = shape,
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !snap.touchLocked,
                    onClick = onToggleExpanded,
                )
                .padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Color.White.copy(alpha = 0.08f)),
                ) {
                    if (coverRequest != null) {
                        AsyncImage(
                            model = coverRequest,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f, fill = false)) {
                    FloatingSweptLyricsColumn(
                        lyricFrame = lyricFrame,
                        litColor = litAccent,
                        unsungColor = Color.White.copy(alpha = 0.42f),
                        secondaryColor = Color.White.copy(alpha = 0.62f),
                        fontScale = snap.fontScale.coerceIn(0.75f, 1.45f),
                        fallbackTitle = snap.title,
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = expanded && !snap.touchLocked,
            enter = expandVertically(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(160)),
            exit = shrinkVertically(tween(150)) + fadeOut(tween(120)),
        ) {
            FloatingExpandedControlsDeck(
                isPlaying = snap.isPlaying,
                progressFraction = progressFraction,
                positionMs = positionMs,
                durationMs = snap.durationMs,
                surfaceColor = Color(0xFF12131A).copy(alpha = 0.92f),
                inkColor = Color.White,
                onControlTouched = onControlTouched,
                onOpenApp = { FloatingLyricsController.openMainApp(context) },
                onLockTouch = { FloatingLyricsController.setTouchLocked(context, true) },
                onClose = onCloseRequested,
            )
        }
    }
}

@Composable
private fun MochyFloatingCoverBadge(
    coverRequest: ImageRequest?,
    progressFraction: Float,
    ringColor: Color,
    isPlaying: Boolean,
    onClick: (() -> Unit)? = null,
) {
    val coverShape = RoundedCornerShape(18.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(56.dp)
            .shadow(8.dp, coverShape, clip = false)
            .clip(coverShape)
            .background(Color(0xFF17181E))
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .drawWithContent {
                drawContent()
                val strokePx = 2.5.dp.toPx()
                val inset = 3.5.dp.toPx()
                drawCircle(
                    color = Color.Black.copy(alpha = 0.28f),
                    radius = (size.minDimension / 2f) - inset,
                    style = Stroke(width = strokePx),
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progressFraction,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = androidx.compose.ui.geometry.Size(
                        size.width - inset * 2f,
                        size.height - inset * 2f,
                    ),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            },
    ) {
        if (coverRequest != null) {
            AsyncImage(
                model = coverRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                painter = painterResource(if (isPlaying) R.drawable.lyrics else R.drawable.play),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun FloatingSweptLyricsColumn(
    lyricFrame: ActiveFloatingLyricFrame,
    litColor: Color,
    unsungColor: Color,
    secondaryColor: Color,
    fontScale: Float,
    fallbackTitle: String,
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val primaryStyle = remember(fontScale) {
        TextStyle(
            fontSize = (13.8f * fontScale).sp,
            lineHeight = (18f * fontScale).sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.15).sp,
        )
    }
    val secondaryStyle = remember(fontScale) {
        TextStyle(
            fontSize = (11.5f * fontScale).sp,
            lineHeight = (15f * fontScale).sp,
            fontWeight = FontWeight.Medium,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        AnimatedContent(
            targetState = lyricFrame.lineIndex to lyricFrame.isInterlude,
            transitionSpec = {
                (slideInVertically(spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessLow)) { h -> (h * 0.8f).roundToInt() } +
                    fadeIn(tween(160))) togetherWith
                    (slideOutVertically(spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessLow)) { h -> -(h * 0.7f).roundToInt() } +
                        scaleOut(targetScale = 0.92f, transformOrigin = TransformOrigin(0f, 0.5f), animationSpec = tween(140)) +
                        fadeOut(tween(120)))
            },
            label = "FloatingPillLineSwap",
        ) { (_, isInterlude) ->
            if (isInterlude) {
                val inf = rememberInfiniteTransition(label = "FloatInterludeDots")
                val phase by inf.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
                    label = "FloatDotPhase",
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.height((19f * fontScale).dp),
                ) {
                    repeat(3) { idx ->
                        val d = abs(((phase * 3f) - idx + 3f) % 3f - 1f)
                        val alpha = (0.32f + (1f - d.coerceIn(0f, 1f)) * 0.62f).coerceIn(0.28f, 0.95f)
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(litColor.copy(alpha = alpha)),
                        )
                    }
                    if (fallbackTitle.isNotBlank()) {
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = fallbackTitle,
                            color = secondaryColor,
                            style = secondaryStyle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                val lineText = lyricFrame.primaryText
                val lit = lyricFrame.sungChars.coerceIn(0, lineText.length)
                val annotated = buildAnnotatedString {
                    if (lit > 0) {
                        withStyle(SpanStyle(color = litColor)) {
                            append(lineText.substring(0, lit))
                        }
                    }
                    if (lit < lineText.length) {
                        withStyle(SpanStyle(color = unsungColor)) {
                            append(lineText.substring(lit))
                        }
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((19f * fontScale).dp),
                ) {
                    val viewportPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                    val fadePx = with(density) { 16.dp.toPx() }
                    val measuredWidth = remember(lineText, fontScale) {
                        runCatching { textMeasurer.measure(lineText, style = primaryStyle, maxLines = 1).size.width.toFloat() }
                            .getOrDefault(viewportPx)
                    }
                    val overflowPx = (measuredWidth - viewportPx + fadePx).coerceAtLeast(0f)
                    val targetScroll = if (overflowPx <= 1f) {
                        0f
                    } else {
                        (measuredWidth * lyricFrame.lineFraction - viewportPx * 0.62f).coerceIn(0f, overflowPx)
                    }
                    val scrollPx by animateFloatAsState(
                        targetValue = targetScroll,
                        animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessLow),
                        label = "FloatSweepScroll",
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                if (overflowPx > 1f) {
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            listOf(Color.Black, Color.Transparent),
                                            startX = (size.width - fadePx).coerceAtLeast(0f),
                                            endX = size.width,
                                        ),
                                        blendMode = BlendMode.DstIn,
                                    )
                                }
                            },
                    ) {
                        Text(
                            text = annotated,
                            style = primaryStyle,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Visible,
                            modifier = Modifier.graphicsLayer { translationX = -scrollPx },
                        )
                    }
                }
            }
        }

        if (lyricFrame.secondaryText.isNotBlank()) {
            Text(
                text = lyricFrame.secondaryText,
                color = secondaryColor,
                style = secondaryStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FloatingExpandedControlsDeck(
    isPlaying: Boolean,
    progressFraction: Float,
    positionMs: Long,
    durationMs: Long,
    surfaceColor: Color,
    inkColor: Color,
    onControlTouched: () -> Unit,
    onOpenApp: () -> Unit,
    onLockTouch: () -> Unit,
    onClose: () -> Unit,
) {
    var scrubFrac by remember { mutableFloatStateOf(-1f) }
    val shownFrac = if (scrubFrac >= 0f) scrubFrac else progressFraction
    val cardShape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .padding(top = 6.dp)
            .widthIn(min = 216.dp, max = 286.dp)
            .shadow(8.dp, cardShape, clip = false)
            .clip(cardShape)
            .background(surfaceColor)
            .border(0.8.dp, inkColor.copy(alpha = 0.14f), cardShape)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        // Scrubbable progress bar + timestamps
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        onControlTouched()
                        val f = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        FloatingLyricsController.seekToFraction(f)
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            onControlTouched()
                            scrubFrac = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            onControlTouched()
                            scrubFrac = (change.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            if (scrubFrac >= 0f) {
                                FloatingLyricsController.seekToFraction(scrubFrac)
                            }
                            scrubFrac = -1f
                        },
                        onDragCancel = { scrubFrac = -1f },
                    )
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(inkColor.copy(alpha = 0.20f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(shownFrac.coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(inkColor),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formatFloatingClock(if (scrubFrac >= 0f) (durationMs * scrubFrac).toLong() else positionMs),
                color = inkColor.copy(alpha = 0.65f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = formatFloatingClock(durationMs),
                color = inkColor.copy(alpha = 0.65f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FloatingMiniActionButton(inkColor, onClick = {
                onControlTouched()
                FloatingLyricsController.skipPrevious()
            }) {
                Icon(painterResource(R.drawable.skip_previous), null, tint = inkColor, modifier = Modifier.size(18.dp))
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(inkColor)
                    .clickable {
                        onControlTouched()
                        FloatingLyricsController.togglePlayPause()
                    },
            ) {
                Icon(
                    painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = surfaceColor,
                    modifier = Modifier.size(18.dp),
                )
            }

            FloatingMiniActionButton(inkColor, onClick = {
                onControlTouched()
                FloatingLyricsController.skipNext()
            }) {
                Icon(painterResource(R.drawable.skip_next), null, tint = inkColor, modifier = Modifier.size(18.dp))
            }

            // Open Noctyra app
            FloatingMiniActionButton(inkColor, onClick = onOpenApp) {
                Icon(painterResource(R.drawable.lyrics), null, tint = inkColor, modifier = Modifier.size(16.dp))
            }

            // Lock touch (pass-through mode)
            FloatingMiniActionButton(inkColor, onClick = onLockTouch) {
                Icon(painterResource(R.drawable.lock), null, tint = inkColor, modifier = Modifier.size(15.dp))
            }

            // Hide / Close floating lyrics
            FloatingMiniActionButton(inkColor, onClick = onClose) {
                Icon(painterResource(R.drawable.close), null, tint = inkColor, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun FloatingMiniActionButton(
    inkColor: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(inkColor.copy(alpha = 0.10f))
            .clickable(onClick = onClick),
    ) {
        content()
    }
}

/**
 * Zero-permission In-App Mochy Floating Pill + Guided System-Wide Overlay Setup Dialog.
 * Ensures Mochy Floating Lyrics works immediately inside Noctyra even before Android's
 * `SYSTEM_ALERT_WINDOW` ("Appear on top") permission is granted, and guides Android 13–16
 * sideloaded APK users through enabling system-wide overlay over WhatsApp/Games/Home.
 */
@Composable
fun InAppMochyFloatingLyricsHost(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val snap by FloatingLyricsController.snapshot.collectAsState()

    val showInAppFallback = snap.userEnabled && !snap.systemOverlayPermitted && snap.hasTrack && snap.showInApp

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val maxW = constraints.maxWidth.toFloat().coerceAtLeast(320f)
        val maxH = constraints.maxHeight.toFloat().coerceAtLeast(480f)

        if (showInAppFallback) {
            var offsetX by remember { mutableFloatStateOf((snap.savedPosX?.toFloat() ?: (maxW * 0.28f)).coerceIn(8f, (maxW - 180f).coerceAtLeast(8f))) }
            var offsetY by remember { mutableFloatStateOf((snap.savedPosY?.toFloat() ?: (maxH * 0.12f)).coerceIn(48f, (maxH - 160f).coerceAtLeast(48f))) }
            var dockEnd by remember { mutableStateOf(offsetX >= maxW * 0.35f) }
            var isDragging by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .padding(top = 0.dp)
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
                                        offsetX = (offsetX + delta.x).coerceIn(6f, (maxW - 84f).coerceAtLeast(6f))
                                        offsetY = (offsetY + delta.y).coerceIn(36f, (maxH - 84f).coerceAtLeast(36f))
                                    }
                                } while (true)
                                if (dragging) {
                                    isDragging = false
                                    if (offsetY >= maxH * 0.86f) {
                                        FloatingLyricsController.setFloatingLyricsEnabled(context, false)
                                    } else {
                                        dockEnd = (offsetX + 90f) >= maxW * 0.5f
                                        val edgePx = with(density) { 8.dp.toPx() }
                                        offsetX = if (dockEnd) (maxW - 280f).coerceAtLeast(edgePx) else edgePx
                                        FloatingLyricsController.saveOverlayPosition(context, offsetX.roundToInt(), offsetY.roundToInt())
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

            // Mochy bottom `✕ Tutup` drop target while dragging
            AnimatedVisibility(
                visible = isDragging,
                enter = fadeIn(tween(140)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(120)) + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 36.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xDD1A1014))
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
                        text = "Geser ke sini untuk tutup",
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
                        text = "Mochy Floating Lyrics Overlay",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "✓ Bubble lirik ala Mochy sudah AKTIF di dalam aplikasi Noctyra!\n\nAgar bubble lirik tetap melayang di atas WhatsApp, Game, Instagram, atau Home Screen:",
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                    Text(
                        text = "1. Ketuk tombol 'Izinkan Overlay Luar Aplikasi' di bawah.\n2. Aktifkan sakelar 'Muncul di atas aplikasi lain' untuk Noctyra.\n3. Catatan Android 13–16 (APK GitHub): jika sakelar abu-abu ('Pengaturan Terbatas'), buka 'Info Aplikasi' → ketuk titik tiga (⋮) pojok kanan atas → pilih 'Izinkan pengaturan terbatas', lalu aktifkan.",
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
                            .background(Color(0xFF9B8AFB))
                            .clickable {
                                FloatingLyricsController.dismissSetupPrompt()
                                FloatingLyricsController.requestOverlayPermission(context)
                            }
                            .padding(vertical = 12.dp),
                    ) {
                        Text(
                            text = "Izinkan Overlay Luar Aplikasi →",
                            color = Color(0xFF0E0D14),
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
                                text = "Info Aplikasi (⋮)",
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
                                text = "Pakai di App Dulu",
                                color = Color.White.copy(alpha = 0.85f),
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
