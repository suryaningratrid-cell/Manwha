/*
 * Noctyra Music (2026)
 * BitChord Dynamic Island (In-App & System-Wide Cutout Capsule)
 * Ported & adapted from BitChord / Bitchord-HyperIsland (`HyperIslandNotifier.kt`, `LiquidGlassComponents.kt`)
 * and Lirika (`DesktopIslandCard.kt`, `DesktopIslandState.kt`)
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.island

import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import coil3.compose.AsyncImage
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.BitChordDynamicIslandKaraokeKey
import moe.rukamori.archivetune.constants.BitChordDynamicIslandMode
import moe.rukamori.archivetune.constants.BitChordDynamicIslandModeKey
import moe.rukamori.archivetune.constants.BitChordDynamicIslandStyle
import moe.rukamori.archivetune.constants.BitChordDynamicIslandStyleKey
import moe.rukamori.archivetune.constants.BitChordDynamicIslandVinylSpinKey
import moe.rukamori.archivetune.floating.FloatingLyricsController
import moe.rukamori.archivetune.floating.FloatingLyricsSnapshot
import moe.rukamori.archivetune.lyrics.model.LyricsEntry
import moe.rukamori.archivetune.ui.component.lyrics.PrismShareStudioController
import moe.rukamori.archivetune.ui.player.visualizer.rememberAudioVisualizerState
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

object BitChordIslandEvents {
    private val _expandPlayerRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val expandPlayerRequests: SharedFlow<Unit> = _expandPlayerRequests.asSharedFlow()

    fun requestExpandFullPlayer() {
        _expandPlayerRequests.tryEmit(Unit)
    }
}

private data class BitChordIslandLines(
    val prev: String?,
    val current: String?,
    val next: String?,
    val activeIndex: Int,
    val sweepFraction: Float,
)

/**
 * Binary-search synced line + word-level karaoke sweep ported from `Lirika` `DesktopIslandCard.kt`.
 */
private fun resolveBitChordIslandLines(
    entries: List<LyricsEntry>,
    isSynced: Boolean,
    posMs: Long,
): BitChordIslandLines {
    val clean = entries.filter { it.text.isNotBlank() && !it.isInstrumental }
    if (clean.isEmpty()) {
        return BitChordIslandLines(null, null, null, 0, 0f)
    }
    if (!isSynced) {
        return BitChordIslandLines(
            prev = null,
            current = clean.firstOrNull()?.text,
            next = clean.getOrNull(1)?.text,
            activeIndex = 0,
            sweepFraction = 1f,
        )
    }

    var lo = 0
    var hi = clean.lastIndex
    var idx = -1
    while (lo <= hi) {
        val mid = (lo + hi) ushr 1
        if (clean[mid].time <= posMs) {
            idx = mid
            lo = mid + 1
        } else {
            hi = mid - 1
        }
    }
    if (idx < 0) {
        return BitChordIslandLines(
            prev = null,
            current = null,
            next = clean.firstOrNull()?.text,
            activeIndex = 0,
            sweepFraction = 0f,
        )
    }

    val cur = clean[idx]
    val nextEntry = clean.getOrNull(idx + 1)
    val endMs = when {
        cur.durationMs > 300L -> cur.time + cur.durationMs
        nextEntry != null && nextEntry.time > cur.time -> nextEntry.time
        else -> cur.time + 3200L
    }

    // Word-level precision if available (`WordTimestamp` in seconds), else line-duration interpolation
    val words = cur.words
    val sweep = if (!words.isNullOrEmpty()) {
        val posSec = posMs / 1000.0
        var litChars = 0f
        var totalChars = 0f
        for (w in words) {
            val len = w.text.length.coerceAtLeast(1).toFloat()
            totalChars += len
            when {
                posSec >= w.endTime -> litChars += len
                posSec > w.startTime -> {
                    val span = (w.endTime - w.startTime).coerceAtLeast(0.05)
                    litChars += len * ((posSec - w.startTime) / span).toFloat().coerceIn(0f, 1f)
                }
            }
        }
        if (totalChars > 0f) (litChars / totalChars).coerceIn(0f, 1f) else 0.5f
    } else {
        val span = (endMs - cur.time).coerceAtLeast(1L)
        ((posMs - cur.time).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    return BitChordIslandLines(
        prev = clean.getOrNull(idx - 1)?.text,
        current = cur.text,
        next = nextEntry?.text,
        activeIndex = idx,
        sweepFraction = sweep,
    )
}

/**
 * Root BitChord Dynamic Island Host mounted inside `YumaApp.kt`.
 * Renders the In-App Cutout Capsule + manages the optional System-Wide WindowManager Overlay!
 */
@Composable
fun BitChordDynamicIslandHost(
    isFullPlayerExpanded: Boolean,
    onExpandFullPlayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val (islandMode, onIslandModeChange) = rememberEnumPreference(
        BitChordDynamicIslandModeKey,
        defaultValue = BitChordDynamicIslandMode.IN_APP,
    )
    val (islandStyle, onIslandStyleChange) = rememberEnumPreference(
        BitChordDynamicIslandStyleKey,
        defaultValue = BitChordDynamicIslandStyle.LYRICS_AND_WAVE,
    )
    val (karaokeSweep) = rememberPreference(BitChordDynamicIslandKaraokeKey, defaultValue = true)
    val (vinylSpin) = rememberPreference(BitChordDynamicIslandVinylSpinKey, defaultValue = true)

    val snapshot by FloatingLyricsController.snapshot.collectAsState()

    // Prompt overlay permission once if user picks SYSTEM_WIDE without permission
    LaunchedEffect(islandMode) {
        if (islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE && !Settings.canDrawOverlays(context)) {
            Toast.makeText(
                context,
                "Aktifkan izin 'Tampilkan di atas aplikasi lain' untuk Dynamic Island Global",
                Toast.LENGTH_LONG,
            ).show()
            runCatching {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}"),
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                context.startActivity(intent)
            }
        }
    }

    // Manage System-Wide BitChord Dynamic Island when app goes to background (`!appInForeground`)
    val showSystemOverlay = islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE &&
        !snapshot.appInForeground &&
        snapshot.hasTrack &&
        Settings.canDrawOverlays(context)

    DisposableEffect(showSystemOverlay) {
        if (showSystemOverlay) {
            BitChordSystemOverlayWindow.show(context.applicationContext)
        } else {
            BitChordSystemOverlayWindow.hide(context.applicationContext)
        }
        onDispose {
            if (!showSystemOverlay) {
                BitChordSystemOverlayWindow.hide(context.applicationContext)
            }
        }
    }

    if (islandMode == BitChordDynamicIslandMode.OFF || !snapshot.hasTrack) return

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = (statusTop - 2.dp).coerceAtLeast(4.dp),
                start = 12.dp,
                end = 12.dp,
            ),
    ) {
        BitChordDynamicIslandCapsule(
            snapshot = snapshot,
            islandMode = islandMode,
            onIslandModeChange = onIslandModeChange,
            islandStyle = islandStyle,
            onIslandStyleChange = onIslandStyleChange,
            karaokeSweep = karaokeSweep,
            vinylSpin = vinylSpin,
            compactWhenPlayerOpen = isFullPlayerExpanded,
            onOpenFullPlayer = onExpandFullPlayer,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun BitChordDynamicIslandCapsule(
    snapshot: FloatingLyricsSnapshot,
    islandMode: BitChordDynamicIslandMode,
    onIslandModeChange: (BitChordDynamicIslandMode) -> Unit,
    islandStyle: BitChordDynamicIslandStyle,
    onIslandStyleChange: (BitChordDynamicIslandStyle) -> Unit,
    karaokeSweep: Boolean,
    vinylSpin: Boolean,
    compactWhenPlayerOpen: Boolean,
    onOpenFullPlayer: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var livePosMs by remember { mutableLongStateOf(snapshot.currentPositionMs()) }
    var trackChangeBanner by remember { mutableStateOf(false) }

    // Collapse automatically if user expands full player sheet unless they explicitly tap it
    LaunchedEffect(compactWhenPlayerOpen) {
        if (compactWhenPlayerOpen) expanded = false
    }

    // Track-change brief pulse ported from BitChord HyperIsland
    LaunchedEffect(snapshot.songId) {
        if (snapshot.songId.isNotBlank()) {
            trackChangeBanner = true
            delay(2200L)
            trackChangeBanner = false
        }
    }

    // Smooth 60ms position clock for synced karaoke sweep & progress bar
    LaunchedEffect(snapshot.isPlaying, snapshot.anchorPositionMs, snapshot.songId) {
        livePosMs = snapshot.currentPositionMs()
        while (isActive && snapshot.isPlaying) {
            livePosMs = snapshot.currentPositionMs()
            delay(60L)
        }
    }

    val accentColor = remember(snapshot.vibrantColor) {
        if (snapshot.vibrantColor != 0) {
            val c = Color(snapshot.vibrantColor or (0xFF shl 24))
            if (c.red + c.green + c.blue < 0.28f) Color(0xFF7CE8FF) else c
        } else {
            Color(0xFF7CE8FF)
        }
    }

    val effectivePosMs = (livePosMs + snapshot.syncOffsetMs).coerceAtLeast(0L)
    val islandLines = remember(snapshot.lyrics, snapshot.isSynced, effectivePosMs / 60L) {
        resolveBitChordIslandLines(snapshot.lyrics, snapshot.isSynced, effectivePosMs)
    }
    val progress = remember(livePosMs, snapshot.durationMs) {
        if (snapshot.durationMs > 0L) {
            (livePosMs.toFloat() / snapshot.durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    }

    val visState = rememberAudioVisualizerState(active = snapshot.isPlaying)

    // Continuous vinyl disc spin
    val spinTransition = rememberInfiniteTransition(label = "BitChordVinyl")
    val spinDeg by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "VinylAngle",
    )
    val currentSpin = if (vinylSpin && snapshot.isPlaying) spinDeg else 0f

    val cornerRadius = if (expanded) 30.dp else 999.dp
    val shape = RoundedCornerShape(cornerRadius)

    var dragAccumX by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .then(
                if (expanded) {
                    Modifier.widthIn(max = 392.dp).fillMaxWidth()
                } else {
                    when (islandStyle) {
                        BitChordDynamicIslandStyle.WAVE_COMPACT -> Modifier.widthIn(min = 128.dp, max = 186.dp)
                        BitChordDynamicIslandStyle.LYRICS_AND_WAVE -> Modifier.widthIn(min = 210.dp, max = 320.dp)
                        BitChordDynamicIslandStyle.WIDE_KARAOKE -> Modifier.widthIn(min = 250.dp, max = 356.dp)
                    }
                },
            )
            .shadow(
                elevation = if (expanded) 22.dp else 12.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.35f),
                spotColor = Color.Black,
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xF507090F),
                        Color(0xFA040508),
                    ),
                ),
            )
            .border(
                width = 0.9.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.24f),
                        accentColor.copy(alpha = 0.48f),
                        Color.White.copy(alpha = 0.10f),
                    ),
                ),
                shape = shape,
            )
            .pointerInput(expanded) {
                if (!expanded) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragAccumX = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragAccumX += dragAmount
                        },
                        onDragEnd = {
                            if (dragAccumX > 72f) {
                                FloatingLyricsController.skipPrevious()
                            } else if (dragAccumX < -72f) {
                                FloatingLyricsController.skipNext()
                            }
                            dragAccumX = 0f
                        },
                    )
                }
            }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            ),
    ) {
        // Living radial palette aura inside Expanded Island
        if (expanded) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.22f),
                        radius = size.width * 0.72f,
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.18f, size.height * 0.22f),
                )
            }
        }

        if (!expanded) {
            // ================= COLLAPSED DUAL-WING BITCHORD PILL =================
            Column(
                modifier = Modifier
                    .combinedClickable(
                        onClick = { expanded = true },
                        onLongClick = { onOpenFullPlayer() },
                    ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                ) {
                    // Left Wing: Spinning Vinyl Sleeve
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF151822))
                            .border(0.75.dp, accentColor.copy(alpha = 0.6f), CircleShape),
                    ) {
                        AsyncImage(
                            model = snapshot.coverUrl,
                            contentDescription = snapshot.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationZ = currentSpin },
                        )
                        if (vinylSpin) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF06070B))
                                    .border(0.5.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                            )
                        }
                    }

                    // Center Stage: Synced Karaoke Sweep Line OR Track Title
                    if (islandStyle != BitChordDynamicIslandStyle.WAVE_COMPACT) {
                        val headline = when {
                            trackChangeBanner -> "♪ ${snapshot.title}"
                            !islandLines.current.isNullOrBlank() -> islandLines.current
                            else -> "${snapshot.title} · ${snapshot.artist}"
                        }
                        val sweepP = if (karaokeSweep && !trackChangeBanner && !islandLines.current.isNullOrBlank()) {
                            islandLines.sweepFraction.coerceIn(0.05f, 1f)
                        } else {
                            1f
                        }

                        Box(modifier = Modifier.weight(1f, fill = false)) {
                            AnimatedContent(
                                targetState = headline,
                                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                                label = "IslandLyricLine",
                            ) { text ->
                                val s1 = (sweepP - 0.04f).coerceIn(0.02f, 0.92f)
                                val s2 = (sweepP + 0.05f).coerceIn(s1 + 0.02f, 0.98f)
                                val brush = Brush.horizontalGradient(
                                    0f to Color.White,
                                    s1 to accentColor,
                                    s2 to Color.White.copy(alpha = 0.45f),
                                    1f to Color.White.copy(alpha = 0.42f),
                                )
                                Text(
                                    text = text.ifBlank { "♪" },
                                    maxLines = if (islandStyle == BitChordDynamicIslandStyle.WIDE_KARAOKE) 2 else 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        brush = brush,
                                    ),
                                )
                            }
                        }
                    }

                    // Right Wing: 4-Bar Live BitChord Audio Equalizer
                    BitChordMiniEqualizer(
                        bands = visState.bands,
                        isPlaying = snapshot.isPlaying,
                        accentColor = accentColor,
                    )
                }

                // Bottom 1.5dp Progress Hairline (`islandProgress` from `DesktopIslandCard.kt`)
                if (progress > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .height(1.6.dp)
                            .background(Color.White.copy(alpha = 0.10f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                .background(accentColor),
                        )
                    }
                }
            }
        } else {
            // ================= EXPANDED BITCHORD DYNAMIC ISLAND =================
            val context = LocalContext.current
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                // 1. Header: Vinyl Cover + Title/Artist + Style/Global/Collapse Pills
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(if (vinylSpin) CircleShape else RoundedCornerShape(13.dp))
                            .background(Color(0xFF141824))
                            .border(
                                1.dp,
                                accentColor.copy(alpha = 0.55f),
                                if (vinylSpin) CircleShape else RoundedCornerShape(13.dp),
                            )
                            .clickable {
                                expanded = false
                                onOpenFullPlayer()
                            },
                    ) {
                        AsyncImage(
                            model = snapshot.coverUrl,
                            contentDescription = snapshot.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationZ = if (vinylSpin) currentSpin else 0f },
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                expanded = false
                                onOpenFullPlayer()
                            },
                    ) {
                        Text(
                            text = snapshot.title.ifBlank { "Now Playing" },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = snapshot.artist.ifBlank { "Noctyra Music" },
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.68f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Cycle Style Pill
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.09f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                            .clickable {
                                val list = BitChordDynamicIslandStyle.entries
                                val next = list[(list.indexOf(islandStyle) + 1) % list.size]
                                onIslandStyleChange(next)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = when (islandStyle) {
                                BitChordDynamicIslandStyle.LYRICS_AND_WAVE -> "Lirik"
                                BitChordDynamicIslandStyle.WAVE_COMPACT -> "Mini"
                                BitChordDynamicIslandStyle.WIDE_KARAOKE -> "Karaoke"
                            },
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor,
                        )
                    }

                    // Global Overlay Mode Toggle
                    val isGlobal = islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isGlobal) accentColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.09f))
                            .border(
                                0.75.dp,
                                if (isGlobal) accentColor else Color.White.copy(alpha = 0.18f),
                                CircleShape,
                            )
                            .clickable {
                                onIslandModeChange(
                                    if (isGlobal) BitChordDynamicIslandMode.IN_APP
                                    else BitChordDynamicIslandMode.SYSTEM_WIDE,
                                )
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = if (isGlobal) "🌐 Global" else "📱 App",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }

                    // Collapse Pill
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable { expanded = false },
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.close),
                            contentDescription = "Tutup Island",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                // 2. 3-Line Rolling BitChord Synced Lyrics Stage (`prev` / `current` / `next`)
                if (snapshot.lyrics.isNotEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                    ) {
                        if (!islandLines.prev.isNullOrBlank()) {
                            Text(
                                text = islandLines.prev,
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.34f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                        val activeText = islandLines.current?.takeIf { it.isNotBlank() } ?: "♪  ♪  ♪"
                        val sweepP = islandLines.sweepFraction.coerceIn(0.06f, 1f)
                        val es1 = (sweepP - 0.03f).coerceIn(0.02f, 0.92f)
                        val es2 = (sweepP + 0.06f).coerceIn(es1 + 0.02f, 0.98f)
                        Text(
                            text = activeText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                brush = Brush.horizontalGradient(
                                    0f to Color.White,
                                    es1 to accentColor,
                                    es2 to Color.White.copy(alpha = 0.50f),
                                    1f to Color.White.copy(alpha = 0.45f),
                                ),
                            ),
                        )
                        if (!islandLines.next.isNullOrBlank()) {
                            Text(
                                text = islandLines.next,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.48f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                // 3. Interactive Progress Scrubber + Timecodes
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = formatIslandTime(livePosMs),
                        fontSize = 10.5.sp,
                        color = Color.White.copy(alpha = 0.62f),
                    )
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    FloatingLyricsController.seekToFraction(frac)
                                }
                            },
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f)),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(listOf(accentColor, Color.White)),
                                ),
                        )
                    }
                    Text(
                        text = formatIslandTime(snapshot.durationMs),
                        fontSize = 10.5.sp,
                        color = Color.White.copy(alpha = 0.62f),
                    )
                }

                // 4. Transport Controls + Prism Video/Card Share Trigger
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    BitChordRoundBtn(
                        iconRes = R.drawable.skip_previous,
                        tint = Color.White,
                        onClick = { FloatingLyricsController.skipPrevious() },
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(38.dp)
                            .width(64.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                            .clickable { FloatingLyricsController.togglePlayPause() },
                    ) {
                        Icon(
                            painter = painterResource(
                                if (snapshot.isPlaying) R.drawable.pause else R.drawable.play,
                            ),
                            contentDescription = "Play/Pause",
                            tint = Color(0xFF040812),
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    BitChordRoundBtn(
                        iconRes = R.drawable.skip_next,
                        tint = Color.White,
                        onClick = { FloatingLyricsController.skipNext() },
                    )

                    if (snapshot.lyrics.isNotEmpty() && snapshot.appInForeground) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(0.75.dp, accentColor.copy(alpha = 0.45f), CircleShape)
                                .clickable {
                                    expanded = false
                                    PrismShareStudioController.open(
                                        songId = snapshot.songId,
                                        songTitle = snapshot.title,
                                        artists = snapshot.artist,
                                        coverUrl = snapshot.coverUrl,
                                        lines = snapshot.lyrics,
                                        activeIndex = islandLines.activeIndex,
                                        accentColor = accentColor,
                                    )
                                }
                                .padding(horizontal = 11.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = "🎬 Share Video",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    } else if (!snapshot.appInForeground) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .clickable {
                                    expanded = false
                                    FloatingLyricsController.openMainApp(context)
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = "Buka Noctyra",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BitChordRoundBtn(
    iconRes: Int,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.09f))
            .clickable(onClick = onClick),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun BitChordMiniEqualizer(
    bands: FloatArray,
    isPlaying: Boolean,
    accentColor: Color,
) {
    val infinite = rememberInfiniteTransition(label = "EqIdle")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "EqPhase",
    )

    Canvas(modifier = Modifier.size(width = 18.dp, height = 16.dp)) {
        val barCount = 4
        val gap = 2.dp.toPx()
        val barW = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(2f)
        for (i in 0 until barCount) {
            val bandIdx = (i * 5 + 2).coerceIn(0, (bands.size - 1).coerceAtLeast(0))
            val raw = if (bands.isNotEmpty()) bands[bandIdx] else 0f
            val level = if (!isPlaying) {
                0.22f
            } else if (raw > 0.05f) {
                raw.coerceIn(0.22f, 1f)
            } else {
                (0.35f + 0.55f * abs(sin(phase + i * 1.15f))).coerceIn(0.22f, 1f)
            }
            val h = size.height * level
            val x = i * (barW + gap)
            val y = (size.height - h) * 0.5f
            drawRoundRect(
                color = if (i % 2 == 0) accentColor else Color.White.copy(alpha = 0.9f),
                topLeft = Offset(x, y),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW * 0.5f, barW * 0.5f),
            )
        }
    }
}

private fun formatIslandTime(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%d:%02d".format(min, sec)
}

/**
 * Lightweight System-Wide WindowManager host for `BitChordDynamicIslandMode.SYSTEM_WIDE`
 * when Noctyra is in the background!
 */
internal object BitChordSystemOverlayWindow {
    private var composeView: ComposeView? = null
    private var owner: IslandOverlayOwner? = null
    private var attached = false

    fun show(appContext: Context) {
        if (attached || !Settings.canDrawOverlays(appContext)) return
        runCatching {
            val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val treeOwner = IslandOverlayOwner().apply { onCreate() }
            val view = ComposeView(appContext).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
                setViewTreeLifecycleOwner(treeOwner)
                setViewTreeViewModelStoreOwner(treeOwner)
                setViewTreeSavedStateRegistryOwner(treeOwner)
                setContent {
                    val snap by FloatingLyricsController.snapshot.collectAsState()
                    val (mode, onMode) = rememberEnumPreference(
                        BitChordDynamicIslandModeKey,
                        defaultValue = BitChordDynamicIslandMode.SYSTEM_WIDE,
                    )
                    val (style, onStyle) = rememberEnumPreference(
                        BitChordDynamicIslandStyleKey,
                        defaultValue = BitChordDynamicIslandStyle.LYRICS_AND_WAVE,
                    )
                    val (karaoke) = rememberPreference(BitChordDynamicIslandKaraokeKey, defaultValue = true)
                    val (spin) = rememberPreference(BitChordDynamicIslandVinylSpinKey, defaultValue = true)

                    if (snap.hasTrack && mode == BitChordDynamicIslandMode.SYSTEM_WIDE) {
                        Box(
                            contentAlignment = Alignment.TopCenter,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            BitChordDynamicIslandCapsule(
                                snapshot = snap,
                                islandMode = mode,
                                onIslandModeChange = onMode,
                                islandStyle = style,
                                onIslandStyleChange = onStyle,
                                karaokeSweep = karaoke,
                                vinylSpin = spin,
                                compactWhenPlayerOpen = false,
                                onOpenFullPlayer = { FloatingLyricsController.openMainApp(appContext) },
                            )
                        }
                    }
                }
            }

            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT,
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                y = (appContext.resources.displayMetrics.density * 6f).toInt()
            }

            wm.addView(view, lp)
            treeOwner.onResume()
            composeView = view
            owner = treeOwner
            attached = true
        }
    }

    fun hide(appContext: Context) {
        if (!attached) return
        runCatching {
            val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            composeView?.let { wm.removeViewImmediate(it) }
        }
        runCatching { owner?.onDestroy() }
        composeView = null
        owner = null
        attached = false
    }
}

private class IslandOverlayOwner :
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun onCreate() {
        savedStateController.performAttach()
        savedStateController.performRestore(Bundle())
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
    }

    fun onResume() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }
}
