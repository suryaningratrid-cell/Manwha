/*
 * Noctyra Music (2026) — Rebuilt Colored Liquid Glass Dynamic Island (v2)
 * Unifies:
 *  - `1812z/HyperIsland` Detached Split Satellite + Dual-Wing Capsule
 *  - `sampple-korea/dynamicisland` FrostedSurface, AmbientGlow, LiquidBridge metaball, WaveformGradient & MediaBody
 *  - Colored Liquid Glass (8 Tints + Custom Hue)
 *  - True System-Wide Draggable Overlay (`DynamicIslandOverlayService`), Auto-Panning Animated Karaoke Lyrics,
 *    direct 1-tap `⏮` / `⏯` / `⏭` song switching, and instant `✕` dismiss.
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.island

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlin.math.abs
import kotlin.math.cos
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
import moe.rukamori.archivetune.constants.DynamicIslandCustomHueKey
import moe.rukamori.archivetune.constants.DynamicIslandGlassTint
import moe.rukamori.archivetune.constants.DynamicIslandGlassTintKey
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

internal data class LiquidGlassPalette(
    val primary: Color,
    val secondary: Color,
    val prismRim: Color,
    val deepTint: Color,
)

private fun boostChromaColor(raw: Color, factor: Float = 1.28f): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (raw.red * 255f).toInt().coerceIn(0, 255),
        (raw.green * 255f).toInt().coerceIn(0, 255),
        (raw.blue * 255f).toInt().coerceIn(0, 255),
        hsv,
    )
    hsv[1] = (hsv[1] * factor).coerceIn(0.32f, 0.95f)
    hsv[2] = hsv[2].coerceIn(0.78f, 1.0f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

private fun hueToColor(hueDeg: Float, sat: Float = 0.72f, value: Float = 1.0f): Color {
    val h = ((hueDeg % 360f) + 360f) % 360f
    return Color(android.graphics.Color.HSVToColor(floatArrayOf(h, sat.coerceIn(0f, 1f), value.coerceIn(0f, 1f))))
}

internal fun resolveLiquidGlassPalette(
    tint: DynamicIslandGlassTint,
    customHue: Float,
    vibrantInt: Int,
): LiquidGlassPalette {
    return when (tint) {
        DynamicIslandGlassTint.ICE_CYAN -> LiquidGlassPalette(
            primary = Color(0xFF5CE1FF),
            secondary = Color(0xFF7B9CFF),
            prismRim = Color(0xFFC4F5FF),
            deepTint = Color(0xFF102A3D),
        )
        DynamicIslandGlassTint.SAKURA_ROSE -> LiquidGlassPalette(
            primary = Color(0xFFFF7EB6),
            secondary = Color(0xFFC084FC),
            prismRim = Color(0xFFFFD1E8),
            deepTint = Color(0xFF351329),
        )
        DynamicIslandGlassTint.AURORA_VIOLET -> LiquidGlassPalette(
            primary = Color(0xFFB388FF),
            secondary = Color(0xFF38BDF8),
            prismRim = Color(0xFFE5D4FF),
            deepTint = Color(0xFF22143B),
        )
        DynamicIslandGlassTint.EMERALD_MINT -> LiquidGlassPalette(
            primary = Color(0xFF4ADE80),
            secondary = Color(0xFF2DD4BF),
            prismRim = Color(0xFFCCFBF1),
            deepTint = Color(0xFF0E2F26),
        )
        DynamicIslandGlassTint.AMBER_GOLD -> LiquidGlassPalette(
            primary = Color(0xFFFFB74D),
            secondary = Color(0xFFFF7043),
            prismRim = Color(0xFFFFECB3),
            deepTint = Color(0xFF38210D),
        )
        DynamicIslandGlassTint.CRYSTAL_CLEAR -> LiquidGlassPalette(
            primary = Color(0xFFE2F1FF),
            secondary = Color(0xFF93C5FD),
            prismRim = Color(0xFFFFFFFF),
            deepTint = Color(0xFF1A2433),
        )
        DynamicIslandGlassTint.AUTO_COVER -> {
            val base = if (vibrantInt != 0) boostChromaColor(Color(vibrantInt), 1.25f) else Color(0xFF5CE1FF)
            val hsv = FloatArray(3)
            android.graphics.Color.RGBToHSV(
                (base.red * 255f).toInt().coerceIn(0, 255),
                (base.green * 255f).toInt().coerceIn(0, 255),
                (base.blue * 255f).toInt().coerceIn(0, 255),
                hsv,
            )
            val shifted = hueToColor(hsv[0] + 38f, (hsv[1] * 0.92f).coerceIn(0.35f, 0.95f), 0.98f)
            val rim = lerp(base, Color.White, 0.58f)
            val deep = lerp(base, Color(0xFF0B101B), 0.74f)
            LiquidGlassPalette(primary = base, secondary = shifted, prismRim = rim, deepTint = deep)
        }
        DynamicIslandGlassTint.CUSTOM_HUE -> {
            val primary = hueToColor(customHue, 0.74f, 1.0f)
            val secondary = hueToColor(customHue + 42f, 0.78f, 0.98f)
            val rim = lerp(primary, Color.White, 0.55f)
            val deep = lerp(primary, Color(0xFF0B101B), 0.74f)
            LiquidGlassPalette(primary = primary, secondary = secondary, prismRim = rim, deepTint = deep)
        }
    }
}

private fun Modifier.liquidGlassSurface(
    palette: LiquidGlassPalette,
    cornerRadius: Dp,
    shimmerPhase: Float,
    enableOuterGlow: Boolean = true,
    frostOpacity: Float = 0.56f,
): Modifier = this
    .drawBehind {
        if (!enableOuterGlow) return@drawBehind
        val rPx = cornerRadius.toPx().coerceAtMost(size.minDimension * 0.5f)
        val pillPath = Path().apply {
            addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(rPx, rPx)))
        }
        clipPath(pillPath, clipOp = ClipOp.Difference) {
            val spread = 8.dp.toPx()
            val shift = size.width * 0.35f * sin(shimmerPhase)
            val glowBrush = Brush.linearGradient(
                colors = listOf(
                    palette.primary.copy(alpha = 0.42f),
                    palette.secondary.copy(alpha = 0.36f),
                    palette.prismRim.copy(alpha = 0.32f),
                    palette.primary.copy(alpha = 0.40f),
                ),
                start = Offset(-spread + shift, 0f),
                end = Offset(size.width + spread + shift, size.height),
            )
            drawRoundRect(
                brush = glowBrush,
                topLeft = Offset(-spread * 0.55f, -spread * 0.45f),
                size = Size(size.width + spread * 1.1f, size.height + spread * 1.05f),
                cornerRadius = CornerRadius(rPx + spread * 0.55f, rPx + spread * 0.55f),
            )
        }
    }
    .drawWithContent {
        val rPx = cornerRadius.toPx().coerceAtMost(size.minDimension * 0.5f)
        val rr = CornerRadius(rPx, rPx)

        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    lerp(palette.deepTint, palette.primary, 0.34f).copy(alpha = (frostOpacity + 0.10f).coerceIn(0.40f, 0.86f)),
                    palette.deepTint.copy(alpha = (frostOpacity + 0.18f).coerceIn(0.46f, 0.88f)),
                    lerp(palette.deepTint, palette.secondary, 0.28f).copy(alpha = (frostOpacity + 0.14f).coerceIn(0.44f, 0.86f)),
                ),
            ),
            cornerRadius = rr,
        )

        val diagShift = size.width * 0.18f * cos(shimmerPhase)
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    palette.primary.copy(alpha = 0.30f),
                    Color.White.copy(alpha = 0.10f),
                    palette.secondary.copy(alpha = 0.28f),
                ),
                start = Offset(diagShift, 0f),
                end = Offset(size.width + diagShift, size.height),
            ),
            cornerRadius = rr,
        )

        val domeHeight = (size.height * 0.46f).coerceAtLeast(2f)
        val pillClip = Path().apply {
            addRoundRect(RoundRect(Rect(Offset.Zero, size), rr))
        }
        clipPath(pillClip) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f),
                        palette.prismRim.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = domeHeight,
                ),
                topLeft = Offset(1.5.dp.toPx(), 1.dp.toPx()),
                size = Size((size.width - 3.dp.toPx()).coerceAtLeast(1f), domeHeight),
                cornerRadius = rr,
            )
        }

        drawContent()

        val strokePx = 1.25.dp.toPx()
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.82f),
                    palette.prismRim.copy(alpha = 0.68f),
                    palette.primary.copy(alpha = 0.56f),
                    palette.secondary.copy(alpha = 0.64f),
                    Color.White.copy(alpha = 0.45f),
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
            topLeft = Offset(strokePx * 0.5f, strokePx * 0.5f),
            size = Size((size.width - strokePx).coerceAtLeast(1f), (size.height - strokePx).coerceAtLeast(1f)),
            cornerRadius = rr,
            style = Stroke(width = strokePx),
        )
    }

private data class BitChordIslandLines(
    val prev: String?,
    val current: String?,
    val next: String?,
    val activeIndex: Int,
    val sweepFraction: Float,
    val isIntroGap: Boolean,
)

private fun resolveBitChordIslandLines(
    entries: List<LyricsEntry>,
    isSynced: Boolean,
    posMs: Long,
): BitChordIslandLines {
    val clean = entries.filter { it.text.isNotBlank() && !it.isInstrumental }
    if (clean.isEmpty()) {
        return BitChordIslandLines(null, null, null, -1, 1f, false)
    }
    if (!isSynced) {
        return BitChordIslandLines(
            prev = null,
            current = clean.firstOrNull()?.text,
            next = clean.getOrNull(1)?.text,
            activeIndex = 0,
            sweepFraction = 1f,
            isIntroGap = false,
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
            current = "♪  •  •  •",
            next = clean.firstOrNull()?.text,
            activeIndex = -1,
            sweepFraction = 0.4f,
            isIntroGap = true,
        )
    }

    val cur = clean[idx]
    val nextEntry = clean.getOrNull(idx + 1)
    val endMs = when {
        cur.durationMs > 300L -> cur.time + cur.durationMs
        nextEntry != null && nextEntry.time > cur.time -> nextEntry.time
        else -> cur.time + 3400L
    }

    val words = cur.words
    val sweep = if (!words.isNullOrEmpty() && cur.text.isNotEmpty()) {
        val posSec = posMs / 1000.0
        var charsDone = 0f
        val totalChars = cur.text.length.coerceAtLeast(1).toFloat()
        for (w in words) {
            val wLen = w.text.length.toFloat()
            when {
                posSec >= w.endTime -> charsDone += wLen + 1f
                posSec > w.startTime -> {
                    val span = (w.endTime - w.startTime).coerceAtLeast(0.05)
                    charsDone += wLen * ((posSec - w.startTime) / span).toFloat().coerceIn(0f, 1f)
                    break
                }
                else -> break
            }
        }
        (charsDone / totalChars).coerceIn(0f, 1f)
    } else {
        val span = (endMs - cur.time).coerceAtLeast(1L)
        ((posMs - cur.time).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    val subLine = cur.providerTranslationText?.takeIf { it.isNotBlank() }
        ?: nextEntry?.text

    return BitChordIslandLines(
        prev = clean.getOrNull(idx - 1)?.text,
        current = cur.text,
        next = subLine,
        activeIndex = idx,
        sweepFraction = sweep,
        isIntroGap = false,
    )
}

/**
 * In-App Dynamic Island Host mounted inside `YumaApp.kt`.
 * When `SYSTEM_WIDE` mode is active and `DynamicIslandOverlayService` is mounted on screen,
 * this host yields cleanly to the single draggable system-wide overlay window!
 */
@Composable
fun BitChordDynamicIslandHost(
    isFullPlayerExpanded: Boolean,
    onExpandFullPlayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val (islandMode, _) = rememberEnumPreference(
        BitChordDynamicIslandModeKey,
        defaultValue = BitChordDynamicIslandMode.IN_APP,
    )
    val (islandStyle, onIslandStyleChange) = rememberEnumPreference(
        BitChordDynamicIslandStyleKey,
        defaultValue = BitChordDynamicIslandStyle.HYPER_SPLIT_GLASS,
    )
    val (glassTint, onGlassTintChange) = rememberEnumPreference(
        DynamicIslandGlassTintKey,
        defaultValue = DynamicIslandGlassTint.ICE_CYAN,
    )
    val (customHue, onCustomHueChange) = rememberPreference(
        DynamicIslandCustomHueKey,
        defaultValue = 195f,
    )
    val (karaokeSweep) = rememberPreference(BitChordDynamicIslandKaraokeKey, defaultValue = true)
    val (vinylSpin) = rememberPreference(BitChordDynamicIslandVinylSpinKey, defaultValue = true)

    val snapshot by FloatingLyricsController.snapshot.collectAsState()
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    // Ensure `DynamicIslandOverlayService` mounts automatically both on mode change AND when returning from Settings after granting overlay permission!
    LaunchedEffect(islandMode) {
        FloatingLyricsController.initializeFromContext(context)
        if (islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE) {
            if (FloatingLyricsController.canDrawOverlays(context)) {
                FloatingLyricsController.syncDynamicIslandService(context, true)
            }
        } else {
            FloatingLyricsController.syncDynamicIslandService(context, false)
        }
    }

    androidx.compose.runtime.DisposableEffect(lifecycleOwner, islandMode) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME &&
                islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE &&
                FloatingLyricsController.canDrawOverlays(context)
            ) {
                FloatingLyricsController.syncDynamicIslandService(context, true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (islandMode == BitChordDynamicIslandMode.OFF || !snapshot.hasTrack) return

    // If `DynamicIslandOverlayService` is actively rendering the draggable system-wide island, avoid duplicating!
    if (islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE && snapshot.islandOverlayMounted) return

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = (statusTop - 2.dp).coerceAtLeast(4.dp),
                start = 8.dp,
                end = 8.dp,
            ),
    ) {
        BitChordDynamicIslandCapsule(
            snapshot = snapshot,
            islandMode = islandMode,
            onIslandModeChange = { nextMode ->
                FloatingLyricsController.setDynamicIslandMode(context, nextMode)
            },
            islandStyle = islandStyle,
            onIslandStyleChange = onIslandStyleChange,
            glassTint = glassTint,
            onGlassTintChange = onGlassTintChange,
            customHue = customHue,
            onCustomHueChange = onCustomHueChange,
            karaokeSweep = karaokeSweep,
            vinylSpin = vinylSpin,
            compactWhenPlayerOpen = isFullPlayerExpanded,
            isSystemOverlayWindow = false,
            onResetOverlayPosition = null,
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
    glassTint: DynamicIslandGlassTint,
    onGlassTintChange: (DynamicIslandGlassTint) -> Unit,
    customHue: Float,
    onCustomHueChange: (Float) -> Unit,
    karaokeSweep: Boolean,
    vinylSpin: Boolean,
    compactWhenPlayerOpen: Boolean,
    isSystemOverlayWindow: Boolean,
    onResetOverlayPosition: (() -> Unit)?,
    onOpenFullPlayer: () -> Unit,
) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var livePosMs by remember { mutableLongStateOf(snapshot.currentPositionMs()) }
    var trackChangeBanner by remember { mutableStateOf(false) }

    val dismissIsland: () -> Unit = {
        expanded = false
        onIslandModeChange(BitChordDynamicIslandMode.OFF)
        Toast.makeText(
            context,
            "Dynamic Island disembunyikan • Ketuk '🏝 Island' di Player untuk mengaktifkan lagi",
            Toast.LENGTH_SHORT,
        ).show()
    }

    LaunchedEffect(compactWhenPlayerOpen) {
        if (compactWhenPlayerOpen) expanded = false
    }

    LaunchedEffect(snapshot.songId) {
        livePosMs = snapshot.currentPositionMs()
        if (snapshot.songId.isNotBlank()) {
            trackChangeBanner = true
            delay(1700L)
            trackChangeBanner = false
        }
    }

    // Smooth 32ms (~30fps+) clock for real-time animated karaoke panning & scrubber
    LaunchedEffect(
        snapshot.songId,
        snapshot.isPlaying,
        snapshot.anchorPositionMs,
        snapshot.anchorElapsedRealtimeMs,
        snapshot.playbackSpeed,
    ) {
        livePosMs = snapshot.currentPositionMs()
        while (isActive && snapshot.isPlaying) {
            livePosMs = snapshot.currentPositionMs()
            delay(32L)
        }
    }

    val rawPalette = remember(glassTint, customHue, snapshot.vibrantColor) {
        resolveLiquidGlassPalette(glassTint, customHue, snapshot.vibrantColor)
    }
    val animPrimary by animateColorAsState(rawPalette.primary, tween(380), label = "lg_p")
    val animSecondary by animateColorAsState(rawPalette.secondary, tween(380), label = "lg_s")
    val animRim by animateColorAsState(rawPalette.prismRim, tween(380), label = "lg_r")
    val animDeep by animateColorAsState(rawPalette.deepTint, tween(380), label = "lg_d")
    val palette = remember(animPrimary, animSecondary, animRim, animDeep) {
        LiquidGlassPalette(animPrimary, animSecondary, animRim, animDeep)
    }

    val syncedEffectivePosMs = (livePosMs + snapshot.syncOffsetMs).coerceAtLeast(0L)
    val islandLines = remember(snapshot.lyrics, snapshot.isSynced, syncedEffectivePosMs / 35L) {
        resolveBitChordIslandLines(snapshot.lyrics, snapshot.isSynced, syncedEffectivePosMs)
    }

    val visualizer = rememberAudioVisualizerState(active = snapshot.isPlaying && !isSystemOverlayWindow)

    val inf = rememberInfiniteTransition(label = "liquid_glass_island_inf")
    val vinylAngle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "vinyl_spin",
    )
    val shimmerPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_phase",
    )
    val bridgeBreath by inf.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.68f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bridge_breath",
    )

    // In-app vertical swipe to expand/dismiss; in system overlay mode `IslandDraggableFrame` handles 2D dragging!
    var dragAccumY by remember { mutableFloatStateOf(0f) }
    val gestureMod = if (isSystemOverlayWindow) {
        Modifier
    } else {
        Modifier.pointerInput(expanded) {
            detectVerticalDragGestures(
                onDragStart = { dragAccumY = 0f },
                onVerticalDrag = { _, dragAmount -> dragAccumY += dragAmount },
                onDragEnd = {
                    if (dragAccumY <= -48f) {
                        if (expanded) expanded = false else dismissIsland()
                    } else if (dragAccumY >= 48f && !expanded) {
                        expanded = true
                    }
                    dragAccumY = 0f
                },
            )
        }
    }

    // 1. FUSED HYPERISLAND SPLIT SATELLITE MODE (`1812z/HyperIsland` + `sampple-korea` `LiquidBridge`)
    if (!expanded && islandStyle == BitChordDynamicIslandStyle.HYPER_SPLIT_GLASS) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = gestureMod.animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            ),
        ) {
            // Left Detached Crystal Vinyl Satellite Bubble (Tap = Play/Pause, Long-press = Expand)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .shadow(12.dp, CircleShape, ambientColor = palette.primary, spotColor = palette.primary)
                    .liquidGlassSurface(
                        palette = palette,
                        cornerRadius = 21.dp,
                        shimmerPhase = shimmerPhase,
                        enableOuterGlow = true,
                    )
                    .clip(CircleShape)
                    .combinedClickable(
                        onClick = { expanded = true },
                        onLongClick = onOpenFullPlayer,
                    ),
            ) {
                MiniSpinningVinylBadge(
                    thumbnailUrl = snapshot.coverUrl,
                    accentColor = palette.primary,
                    rotationDeg = if (snapshot.isPlaying && vinylSpin) vinylAngle else 0f,
                    sizeDp = 32,
                )
            }

            // Middle `sampple-korea/dynamicisland` `LiquidBridge` Tangent Metaball Bridge
            LiquidMetaballBridge(
                palette = palette,
                pinchProgress = if (snapshot.isPlaying) bridgeBreath else 0.82f,
                modifier = Modifier
                    .width(10.dp)
                    .height(26.dp),
            )

            // Right Colored Liquid Glass Animated Lyrics + 1-Tap `⏮ ⏯ ⏭` + `✕` Capsule
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(min = 212.dp, max = 318.dp)
                    .shadow(14.dp, RoundedCornerShape(999.dp), ambientColor = palette.primary, spotColor = palette.secondary)
                    .liquidGlassSurface(
                        palette = palette,
                        cornerRadius = 999.dp,
                        shimmerPhase = shimmerPhase,
                        enableOuterGlow = true,
                    )
                    .clip(RoundedCornerShape(999.dp))
                    .combinedClickable(
                        onClick = { expanded = true },
                        onLongClick = onOpenFullPlayer,
                    )
                    .padding(start = 11.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            ) {
                CollapsedAnimatedLyricsBlock(
                    snapshot = snapshot,
                    islandLines = islandLines,
                    palette = palette,
                    karaokeSweep = karaokeSweep,
                    trackChangeBanner = trackChangeBanner,
                    showSubtitleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(6.dp))
                CollapsedMiniTransportCluster(
                    isPlaying = snapshot.isPlaying,
                    palette = palette,
                    showPrev = true,
                    onDismiss = dismissIsland,
                )
            }
        }
        return
    }

    val cornerDp = if (expanded) 30.dp else 999.dp

    // 2. UNIFIED CAPSULE & EXPANDED FOCUS MEDIA CARD
    Box(
        modifier = gestureMod
            .then(
                if (expanded) {
                    Modifier.widthIn(min = 300.dp, max = 382.dp).fillMaxWidth()
                } else {
                    when (islandStyle) {
                        BitChordDynamicIslandStyle.WAVE_COMPACT -> Modifier.widthIn(min = 168.dp, max = 224.dp)
                        BitChordDynamicIslandStyle.ONEUI_FROST_GLOW -> Modifier.widthIn(min = 246.dp, max = 352.dp)
                        BitChordDynamicIslandStyle.LYRICS_AND_WAVE -> Modifier.widthIn(min = 246.dp, max = 352.dp)
                        BitChordDynamicIslandStyle.WIDE_KARAOKE -> Modifier.widthIn(min = 268.dp, max = 366.dp)
                        BitChordDynamicIslandStyle.HYPER_SPLIT_GLASS -> Modifier.widthIn(min = 246.dp, max = 352.dp)
                    }
                },
            )
            .shadow(
                elevation = if (expanded) 24.dp else 14.dp,
                shape = RoundedCornerShape(cornerDp),
                ambientColor = palette.primary.copy(alpha = 0.55f),
                spotColor = palette.secondary.copy(alpha = 0.55f),
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
            .liquidGlassSurface(
                palette = palette,
                cornerRadius = cornerDp,
                shimmerPhase = shimmerPhase,
                enableOuterGlow = expanded || islandStyle == BitChordDynamicIslandStyle.ONEUI_FROST_GLOW || trackChangeBanner,
                frostOpacity = if (expanded) 0.66f else 0.54f,
            )
            .clip(RoundedCornerShape(cornerDp))
            .combinedClickable(
                onClick = { expanded = !expanded },
                onLongClick = onOpenFullPlayer,
            ),
    ) {
        if (!expanded) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            ) {
                if (islandStyle == BitChordDynamicIslandStyle.ONEUI_FROST_GLOW) {
                    OneUiRoundedArtBadge(
                        thumbnailUrl = snapshot.coverUrl,
                        songId = snapshot.songId,
                        palette = palette,
                        sizeDp = 30,
                    )
                } else {
                    MiniSpinningVinylBadge(
                        thumbnailUrl = snapshot.coverUrl,
                        accentColor = palette.primary,
                        rotationDeg = if (snapshot.isPlaying && vinylSpin) vinylAngle else 0f,
                        sizeDp = 30,
                    )
                }

                if (islandStyle != BitChordDynamicIslandStyle.WAVE_COMPACT) {
                    Spacer(Modifier.width(8.dp))
                    CollapsedAnimatedLyricsBlock(
                        snapshot = snapshot,
                        islandLines = islandLines,
                        palette = palette,
                        karaokeSweep = karaokeSweep,
                        trackChangeBanner = trackChangeBanner,
                        showSubtitleLine = islandStyle == BitChordDynamicIslandStyle.WIDE_KARAOKE ||
                            islandStyle == BitChordDynamicIslandStyle.ONEUI_FROST_GLOW,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.width(8.dp))
                    SamppleWaveformBars(
                        isPlaying = snapshot.isPlaying,
                        levels = visualizer.bands,
                        palette = palette,
                        phase = shimmerPhase,
                        barCount = 4,
                        modifier = Modifier
                            .width(20.dp)
                            .height(16.dp),
                    )
                }

                Spacer(Modifier.width(6.dp))

                CollapsedMiniTransportCluster(
                    isPlaying = snapshot.isPlaying,
                    palette = palette,
                    showPrev = islandStyle != BitChordDynamicIslandStyle.WAVE_COMPACT,
                    onDismiss = dismissIsland,
                )
            }
        } else {
            ExpandedLiquidGlassCard(
                snapshot = snapshot,
                islandMode = islandMode,
                onIslandModeChange = onIslandModeChange,
                islandStyle = islandStyle,
                onIslandStyleChange = onIslandStyleChange,
                glassTint = glassTint,
                onGlassTintChange = onGlassTintChange,
                customHue = customHue,
                onCustomHueChange = onCustomHueChange,
                palette = palette,
                islandLines = islandLines,
                livePosMs = livePosMs,
                onSeekLocal = { livePosMs = it },
                vinylRotation = if (snapshot.isPlaying && vinylSpin) vinylAngle else 0f,
                visualizerBands = visualizer.bands,
                shimmerPhase = shimmerPhase,
                isSystemOverlayWindow = isSystemOverlayWindow,
                onResetOverlayPosition = onResetOverlayPosition,
                onCollapse = { expanded = false },
                onDismissIsland = dismissIsland,
                onOpenFullPlayer = {
                    expanded = false
                    onOpenFullPlayer()
                },
            )
        }
    }
}

/**
 * 1-Tap Mini Transport Cluster right on the Collapsed Dynamic Island (`⏮`, `⏯`, `⏭`, `✕`)
 * so users can switch songs (`mau ganti lagu juga bisa`) or hide the island without even expanding!
 */
@Composable
private fun CollapsedMiniTransportCluster(
    isPlaying: Boolean,
    palette: LiquidGlassPalette,
    showPrev: Boolean,
    onDismiss: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (showPrev) {
            MiniCrystalIconButton(
                iconRes = R.drawable.skip_previous,
                contentDesc = "Lagu Sebelumnya",
                palette = palette,
                onClick = { FloatingLyricsController.skipPrevious() },
            )
        }
        MiniCrystalIconButton(
            iconRes = if (isPlaying) R.drawable.pause else R.drawable.play,
            contentDesc = "Putar / Jeda",
            palette = palette,
            highlighted = true,
            onClick = { FloatingLyricsController.togglePlayPause() },
        )
        MiniCrystalIconButton(
            iconRes = R.drawable.skip_next,
            contentDesc = "Lagu Berikutnya",
            palette = palette,
            onClick = { FloatingLyricsController.skipNext() },
        )
        IslandDismissXButton(
            palette = palette,
            onClick = onDismiss,
        )
    }
}

@Composable
private fun MiniCrystalIconButton(
    iconRes: Int,
    contentDesc: String,
    palette: LiquidGlassPalette,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(
                if (highlighted) palette.primary.copy(alpha = 0.32f)
                else Color.White.copy(alpha = 0.12f),
            )
            .border(
                width = 0.7.dp,
                color = if (highlighted) palette.prismRim.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.24f),
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDesc,
            tint = Color.White,
            modifier = Modifier.size(13.dp),
        )
    }
}

/**
 * Spring-cascading + Horizontal Auto-Panning Karaoke Lyrics Block (`sesuai lirik animasi`)!
 */
@Composable
private fun CollapsedAnimatedLyricsBlock(
    snapshot: FloatingLyricsSnapshot,
    islandLines: BitChordIslandLines,
    palette: LiquidGlassPalette,
    karaokeSweep: Boolean,
    trackChangeBanner: Boolean,
    showSubtitleLine: Boolean,
    modifier: Modifier = Modifier,
) {
    val activeText = when {
        trackChangeBanner -> "${snapshot.title} • ${snapshot.artist}"
        !islandLines.current.isNullOrBlank() -> islandLines.current
        else -> snapshot.title.ifBlank { "Noctyra Music" }
    }
    val animKey = if (trackChangeBanner) {
        -999 to snapshot.songId
    } else {
        islandLines.activeIndex to activeText
    }

    Column(
        verticalArrangement = Arrangement.Center,
        modifier = modifier,
    ) {
        AnimatedContent(
            targetState = animKey,
            transitionSpec = {
                (fadeIn(tween(170)) + slideInVertically(
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 410f),
                ) { it * 2 / 3 }) togetherWith
                    (fadeOut(tween(120)) + slideOutVertically(tween(130)) { -it * 2 / 3 }) using
                    SizeTransform(clip = false)
            },
            label = "island_animated_lyric_cascade",
        ) { (_, lineText) ->
            val sweep = if (karaokeSweep && !trackChangeBanner && !islandLines.current.isNullOrBlank()) {
                islandLines.sweepFraction.coerceIn(0f, 1f)
            } else {
                1f
            }
            IslandPanningKaraokeText(
                text = lineText,
                sweepFraction = sweep,
                litColor = palette.prismRim,
                fontSizeSp = 12.2f,
            )
        }
        if (showSubtitleLine) {
            val sub = when {
                trackChangeBanner -> snapshot.artist
                !islandLines.next.isNullOrBlank() -> islandLines.next
                else -> snapshot.artist
            }
            if (sub.isNotBlank()) {
                Text(
                    text = sub,
                    color = Color.White.copy(alpha = 0.64f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Auto-panning single-line karaoke renderer (`SweepKeep = 0.58f`):
 * Long lyric lines pan smoothly to the left as words are sung so the second half of a long sentence
 * is NEVER cut off by `...`, while painting a luminous Liquid Glass karaoke glow across sung syllables!
 */
@Composable
private fun IslandPanningKaraokeText(
    text: String,
    sweepFraction: Float,
    litColor: Color,
    fontSizeSp: Float,
) {
    val clamped = sweepFraction.coerceIn(0f, 1f)
    val textMeasurer = rememberTextMeasurer()
    val style = TextStyle(
        color = Color.White,
        fontSize = fontSizeSp.sp,
        fontWeight = FontWeight.ExtraBold,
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
        val keepX = viewportPx * 0.58f
        val targetPanPx = if (overflowPx <= 0f) {
            0f
        } else {
            (sweepPx - keepX).coerceIn(0f, overflowPx)
        }
        val animatedPanPx by animateFloatAsState(
            targetValue = targetPanPx,
            animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
            label = "islandKaraokePan",
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height((fontSizeSp + 5f).dp)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
        ) {
            val topY = ((size.height - layoutResult.size.height) * 0.5f).coerceAtLeast(0f)
            val drawX = -animatedPanPx
            drawText(
                textLayoutResult = layoutResult,
                color = Color.White,
                topLeft = Offset(drawX, topY),
            )
            val visibleSweepX = (sweepPx - animatedPanPx).coerceIn(0f, size.width.coerceAtLeast(1f))
            val leadFrac = (visibleSweepX / size.width.coerceAtLeast(1f)).coerceIn(0f, 1f)
            val s0 = (leadFrac - 0.08f).coerceIn(0f, 0.94f)
            val s1 = (leadFrac + 0.08f).coerceAtLeast(s0 + 0.02f).coerceAtMost(1f)
            drawRect(
                brush = Brush.horizontalGradient(
                    0.0f to Color.White,
                    s0 to litColor,
                    s1 to Color.White.copy(alpha = 0.45f),
                    1.0f to Color.White.copy(alpha = 0.42f),
                ),
                blendMode = BlendMode.SrcIn,
            )
        }
    }
}

@Composable
private fun IslandDismissXButton(
    palette: LiquidGlassPalette,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(23.dp)
            .clip(CircleShape)
            .background(Color(0xFFFF4D6D).copy(alpha = 0.24f))
            .border(0.75.dp, palette.prismRim.copy(alpha = 0.55f), CircleShape)
            .clickable(onClick = onClick),
    ) {
        Icon(
            painter = painterResource(R.drawable.close),
            contentDescription = "Sembunyikan Dynamic Island",
            tint = Color.White.copy(alpha = 0.94f),
            modifier = Modifier.size(12.dp),
        )
    }
}

@Composable
private fun LiquidMetaballBridge(
    palette: LiquidGlassPalette,
    pinchProgress: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h * 0.5f
        val p = pinchProgress.coerceIn(0.15f, 0.92f)
        val anchorHalfH = h * 0.34f * (1f - 0.35f * p)
        val waistHalfH = h * 0.13f * (1f - 0.55f * p)
        val ctrlDx = w * 0.34f

        val bridgePath = Path().apply {
            moveTo(0f, cy - anchorHalfH)
            cubicTo(
                ctrlDx, cy - waistHalfH,
                w - ctrlDx, cy - waistHalfH,
                w, cy - anchorHalfH,
            )
            lineTo(w, cy + anchorHalfH)
            cubicTo(
                w - ctrlDx, cy + waistHalfH,
                ctrlDx, cy + waistHalfH,
                0f, cy + anchorHalfH,
            )
            close()
        }
        drawPath(
            path = bridgePath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    palette.primary.copy(alpha = 0.72f),
                    palette.prismRim.copy(alpha = 0.85f),
                    palette.secondary.copy(alpha = 0.72f),
                ),
            ),
        )
    }
}

@Composable
private fun OneUiRoundedArtBadge(
    thumbnailUrl: String?,
    songId: String,
    palette: LiquidGlassPalette,
    sizeDp: Int,
) {
    val flipAnim by animateFloatAsState(
        targetValue = 0f,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "oneui_flip_$songId",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(sizeDp.dp)
            .graphicsLayer { rotationY = flipAnim }
            .clip(RoundedCornerShape(9.dp))
            .background(palette.deepTint)
            .border(1.dp, palette.prismRim.copy(alpha = 0.65f), RoundedCornerShape(9.dp)),
    ) {
        if (!thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.music_note),
                contentDescription = null,
                tint = palette.prismRim,
                modifier = Modifier.size((sizeDp * 0.55f).dp),
            )
        }
    }
}

@Composable
private fun SamppleWaveformBars(
    isPlaying: Boolean,
    levels: FloatArray,
    palette: LiquidGlassPalette,
    phase: Float,
    barCount: Int = 4,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val count = barCount.coerceAtLeast(3)
        val gap = size.width * 0.13f
        val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(1.5f)
        val continuousBrush = Brush.horizontalGradient(
            colors = listOf(palette.primary, palette.prismRim, palette.secondary),
            startX = 0f,
            endX = size.width.coerceAtLeast(1f),
        )
        for (i in 0 until count) {
            val bandIdx = (i * 2).coerceAtMost((levels.size - 1).coerceAtLeast(0))
            val raw = if (bandIdx in levels.indices) levels[bandIdx] else 0f
            val level = when {
                !isPlaying -> 0.24f
                raw > 0.05f -> raw.coerceIn(0.24f, 1f)
                else -> (0.34f + 0.56f * abs(sin(phase * 2.2f + i * 1.15f))).coerceIn(0.24f, 1f)
            }
            val h = (size.height * level).coerceAtLeast(barW)
            val x = i * (barW + gap)
            val y = (size.height - h) * 0.5f
            drawRoundRect(
                brush = continuousBrush,
                topLeft = Offset(x, y),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW * 0.5f, barW * 0.5f),
            )
        }
    }
}

@Composable
private fun ExpandedLiquidGlassCard(
    snapshot: FloatingLyricsSnapshot,
    islandMode: BitChordDynamicIslandMode,
    onIslandModeChange: (BitChordDynamicIslandMode) -> Unit,
    islandStyle: BitChordDynamicIslandStyle,
    onIslandStyleChange: (BitChordDynamicIslandStyle) -> Unit,
    glassTint: DynamicIslandGlassTint,
    onGlassTintChange: (DynamicIslandGlassTint) -> Unit,
    customHue: Float,
    onCustomHueChange: (Float) -> Unit,
    palette: LiquidGlassPalette,
    islandLines: BitChordIslandLines,
    livePosMs: Long,
    onSeekLocal: (Long) -> Unit,
    vinylRotation: Float,
    visualizerBands: FloatArray,
    shimmerPhase: Float,
    isSystemOverlayWindow: Boolean,
    onResetOverlayPosition: (() -> Unit)?,
    onCollapse: () -> Unit,
    onDismissIsland: () -> Unit,
    onOpenFullPlayer: () -> Unit,
) {
    val isGlobal = islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 13.dp),
    ) {
        // 1. Top Control Bar: Outside-App Toggle (`🌐 Luar Aplikasi`), Position Reset (`⌖`), Collapse (`⌃`), Close (`✕`)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (isGlobal) Color(0xFF22C55E).copy(alpha = 0.28f)
                        else palette.primary.copy(alpha = 0.22f),
                    )
                    .border(
                        0.85.dp,
                        if (isGlobal) Color(0xFF4ADE80) else palette.prismRim.copy(alpha = 0.60f),
                        RoundedCornerShape(999.dp),
                    )
                    .clickable {
                        onIslandModeChange(
                            if (isGlobal) BitChordDynamicIslandMode.IN_APP
                            else BitChordDynamicIslandMode.SYSTEM_WIDE,
                        )
                    }
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            ) {
                Text(
                    text = if (isGlobal) "🌐 Luar Aplikasi: ON (Geser Bebas)" else "🌐 Taruh di Luar Aplikasi",
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Spacer(Modifier.weight(1f))

            if (isSystemOverlayWindow && onResetOverlayPosition != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
                        .clickable(onClick = onResetOverlayPosition)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "⌖ Atas",
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.width(5.dp))
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onCollapse)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "⌃ Ringkas",
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(Modifier.width(5.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFFF4D6D).copy(alpha = 0.28f))
                    .border(0.8.dp, Color(0xFFFF8FA3).copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onDismissIsland)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.close),
                    contentDescription = "Tutup Dynamic Island",
                    tint = Color.White,
                    modifier = Modifier.size(11.dp),
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = "Tutup",
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // 2. `MediaBody` Header Row (Spinning LP Vinyl + Song Title/Artist + 3-Color Waveform)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            MiniSpinningVinylBadge(
                thumbnailUrl = snapshot.coverUrl,
                accentColor = palette.primary,
                rotationDeg = vinylRotation,
                sizeDp = 50,
            )
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = snapshot.title.ifBlank { "Tidak ada lagu" },
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = snapshot.artist.ifBlank { "Noctyra Music" },
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            SamppleWaveformBars(
                isPlaying = snapshot.isPlaying,
                levels = visualizerBands,
                palette = palette,
                phase = shimmerPhase,
                barCount = 5,
                modifier = Modifier
                    .width(24.dp)
                    .height(20.dp),
            )
        }

        Spacer(Modifier.height(9.dp))

        // 3. Spring-Animated 3-Line Karaoke Stage
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.09f))
                .border(0.8.dp, palette.prismRim.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenFullPlayer)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            if (!islandLines.prev.isNullOrBlank()) {
                Text(
                    text = islandLines.prev,
                    color = Color.White.copy(alpha = 0.44f),
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }

            val mainLine = islandLines.current ?: "♪ Ketuk untuk membuka lirik penuh ♪"
            AnimatedContent(
                targetState = islandLines.activeIndex to mainLine,
                transitionSpec = {
                    (fadeIn(tween(170)) + slideInVertically(
                        animationSpec = spring(dampingRatio = 0.80f, stiffness = 400f),
                    ) { it / 2 }) togetherWith
                        (fadeOut(tween(120)) + slideOutVertically { -it / 2 }) using
                        SizeTransform(clip = false)
                },
                label = "expanded_island_lyric",
            ) { (_, curTxt) ->
                val sweep = islandLines.sweepFraction.coerceIn(0f, 1f)
                val s0 = (sweep - 0.06f).coerceIn(0f, 0.95f)
                val s1 = (sweep + 0.06f).coerceAtLeast(s0 + 0.02f).coerceAtMost(1f)
                Text(
                    text = curTxt,
                    style = TextStyle(
                        brush = Brush.horizontalGradient(
                            0.0f to Color.White,
                            s0 to palette.prismRim,
                            s1 to Color.White.copy(alpha = 0.52f),
                            1.0f to Color.White.copy(alpha = 0.48f),
                        ),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(vertical = 2.dp),
                )
            }

            if (!islandLines.next.isNullOrBlank()) {
                Text(
                    text = islandLines.next,
                    color = Color.White.copy(alpha = 0.64f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(Modifier.height(9.dp))

        // 4. Interactive Glowing Seek Bar (`01:23 ====o---- 03:45`)
        val dur = snapshot.durationMs.coerceAtLeast(1L)
        val progress = if (snapshot.durationMs > 0L) {
            (livePosMs.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = formatIslandTime(livePosMs),
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.width(8.dp))
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .weight(1f)
                    .height(20.dp)
                    .pointerInput(dur) {
                        detectTapGestures { offset ->
                            if (snapshot.durationMs > 0L && size.width > 0) {
                                val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                val target = (frac * snapshot.durationMs).toLong()
                                FloatingLyricsController.seekToFraction(frac)
                                onSeekLocal(target)
                            }
                        }
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
                    val cy = size.height * 0.5f
                    val trackH = 4.dp.toPx()
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.20f),
                        topLeft = Offset(0f, cy - trackH * 0.5f),
                        size = Size(size.width, trackH),
                        cornerRadius = CornerRadius(trackH * 0.5f, trackH * 0.5f),
                    )
                    val fillW = (size.width * progress).coerceIn(0f, size.width)
                    if (fillW > 1f) {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(palette.primary, palette.prismRim, palette.secondary),
                            ),
                            topLeft = Offset(0f, cy - trackH * 0.5f),
                            size = Size(fillW, trackH),
                            cornerRadius = CornerRadius(trackH * 0.5f, trackH * 0.5f),
                        )
                    }
                    val thumbX = fillW.coerceIn(5.dp.toPx(), (size.width - 5.dp.toPx()).coerceAtLeast(5.dp.toPx()))
                    drawCircle(
                        color = palette.primary.copy(alpha = 0.45f),
                        radius = 7.dp.toPx(),
                        center = Offset(thumbX, cy),
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 4.2.dp.toPx(),
                        center = Offset(thumbX, cy),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatIslandTime(snapshot.durationMs),
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Spacer(Modifier.height(8.dp))

        // 5. Symmetric 5-Button One UI Transport Row (`🌐`, `⏮`, `52dp Play/Pause`, `⏭`, `Studio / Buka App`)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isGlobal) palette.primary.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.12f))
                    .border(0.8.dp, if (isGlobal) palette.prismRim else Color.White.copy(alpha = 0.24f), CircleShape)
                    .clickable {
                        onIslandModeChange(
                            if (isGlobal) BitChordDynamicIslandMode.IN_APP
                            else BitChordDynamicIslandMode.SYSTEM_WIDE,
                        )
                    },
            ) {
                Text(text = if (isGlobal) "🌐" else "📱", fontSize = 15.sp)
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    .clickable { FloatingLyricsController.skipPrevious() },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_previous),
                    contentDescription = "Lagu Sebelumnya",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .shadow(10.dp, CircleShape, ambientColor = palette.primary, spotColor = palette.secondary)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                palette.prismRim.copy(alpha = 0.92f),
                                palette.primary.copy(alpha = 0.88f),
                                palette.secondary.copy(alpha = 0.88f),
                            ),
                        ),
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                    .clickable { FloatingLyricsController.togglePlayPause() },
            ) {
                Icon(
                    painter = painterResource(if (snapshot.isPlaying) R.drawable.pause else R.drawable.play),
                    contentDescription = "Putar / Jeda",
                    tint = Color(0xFF08101C),
                    modifier = Modifier.size(25.dp),
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    .clickable { FloatingLyricsController.skipNext() },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = "Lagu Berikutnya",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(0.8.dp, palette.prismRim.copy(alpha = 0.45f), CircleShape)
                    .clickable {
                        if (!isSystemOverlayWindow && snapshot.lyrics.isNotEmpty()) {
                            onCollapse()
                            PrismShareStudioController.open(
                                songId = snapshot.songId,
                                songTitle = snapshot.title,
                                artists = snapshot.artist,
                                coverUrl = snapshot.coverUrl,
                                lines = snapshot.lyrics,
                                activeIndex = islandLines.activeIndex.coerceAtLeast(0),
                                accentColor = palette.primary,
                            )
                        } else {
                            onOpenFullPlayer()
                        }
                    },
            ) {
                Icon(
                    painter = painterResource(
                        if (isSystemOverlayWindow) R.drawable.arrow_upward else R.drawable.share,
                    ),
                    contentDescription = if (isSystemOverlayWindow) "Buka Aplikasi" else "Studio Video Lirik",
                    tint = Color.White,
                    modifier = Modifier.size(17.dp),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // 6. Live Style Selector Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
            BitChordDynamicIslandStyle.entries.forEach { st ->
                val selected = st == islandStyle
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (selected) palette.primary.copy(alpha = 0.34f)
                            else Color.White.copy(alpha = 0.10f),
                        )
                        .border(
                            width = 0.85.dp,
                            color = if (selected) palette.prismRim else Color.White.copy(alpha = 0.20f),
                            shape = RoundedCornerShape(999.dp),
                        )
                        .clickable { onIslandStyleChange(st) }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = st.label,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // 7. Live Liquid Glass Color Tint Swatches + Custom Hue Slider
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
            Text(
                text = "Warna Kaca:",
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
            DynamicIslandGlassTint.entries.forEach { tintOption ->
                val selected = tintOption == glassTint
                val swatchColor = if (tintOption == DynamicIslandGlassTint.CUSTOM_HUE) {
                    hueToColor(customHue)
                } else {
                    Color(tintOption.swatchHex)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (selected) swatchColor.copy(alpha = 0.30f)
                            else Color.White.copy(alpha = 0.08f),
                        )
                        .border(
                            width = if (selected) 1.2.dp else 0.7.dp,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(999.dp),
                        )
                        .clickable { onGlassTintChange(tintOption) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(0.6.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = tintOption.label.substringAfter(' '),
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }

        if (glassTint == DynamicIslandGlassTint.CUSTOM_HUE) {
            Spacer(Modifier.height(4.dp))
            Slider(
                value = customHue.coerceIn(0f, 360f),
                onValueChange = onCustomHueChange,
                valueRange = 0f..360f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = palette.primary,
                    inactiveTrackColor = Color.White.copy(alpha = 0.24f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp),
            )
        }
    }
}

@Composable
private fun MiniSpinningVinylBadge(
    thumbnailUrl: String?,
    accentColor: Color,
    rotationDeg: Float,
    sizeDp: Int,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(sizeDp.dp)
            .graphicsLayer { rotationZ = rotationDeg }
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        Color(0xFF283044),
                        Color(0xFF101522),
                        Color(0xFF070A12),
                    ),
                ),
            )
            .border(1.dp, accentColor.copy(alpha = 0.72f), CircleShape),
    ) {
        if (!thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size((sizeDp * 0.72f).dp)
                    .clip(CircleShape),
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.music_note),
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size((sizeDp * 0.48f).dp),
            )
        }
        Box(
            modifier = Modifier
                .size((sizeDp * 0.17f).dp)
                .clip(CircleShape)
                .background(Color(0xFF080B12))
                .border(0.75.dp, Color.White.copy(alpha = 0.65f), CircleShape),
        )
    }
}

private fun formatIslandTime(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%d:%02d".format(min, sec)
}
