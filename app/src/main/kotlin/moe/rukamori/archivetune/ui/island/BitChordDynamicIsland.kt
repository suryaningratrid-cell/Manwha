/*
 * Noctyra Music (2026)
 * Fused Colored Liquid Glass Dynamic Island
 * Combines:
 *  1. 1812z/HyperIsland & D4vidDf/HyperBridge (HyperOS Dual-Wing & Detached Split Satellite Island)
 *  2. sampple-korea/dynamicisland (One UI FrostedSurface, LiquidBridge tangent metaball, AmbientGlow outer halo,
 *     continuous 3-color WaveformGradient, and MediaBody symmetric expanded card)
 *  3. Refractive Colored Liquid Glass (Crystal specular dome, chromatic prism rim, customizable glass tints)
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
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
import androidx.compose.ui.unit.Dp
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

/**
 * 3-stop Liquid Glass Palette inspired by `sampple-korea/dynamicisland`
 * (`FROSTED-MATERIAL.md` 1.25x chroma boost + `WaveformGradient` + `AmbientGlow`)
 * and Option 2 Colored Liquid Glass dispersion.
 */
private data class LiquidGlassPalette(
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

private fun resolveLiquidGlassPalette(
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

/**
 * Colored Liquid Glass modifier combining:
 * - `sampple-korea/dynamicisland` `AmbientGlow.java` (diffuse halo clipped OUTSIDE capsule so crystal stays pure)
 * - `sampple-korea/dynamicisland` `FrostedSurface.java` (COUI curved upper white dome highlight + tinted refraction)
 * - Option 2 Chromatic Prism Rim (iridescent top-left to bottom-right refractive edge)
 */
private fun Modifier.liquidGlassSurface(
    palette: LiquidGlassPalette,
    cornerRadius: Dp,
    shimmerPhase: Float,
    enableOuterGlow: Boolean = true,
    frostOpacity: Float = 0.54f,
): Modifier = this
    .drawBehind {
        if (!enableOuterGlow) return@drawBehind
        val rPx = cornerRadius.toPx().coerceAtMost(size.minDimension * 0.5f)
        val pillPath = Path().apply {
            addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(rPx, rPx)))
        }
        // `AmbientGlow.java`: clip OUT the interior so the outer glow never muddies the translucent crystal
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

        // 1. Translucent Colored Crystal Base (`FrostedSurface` bright 60%->46% + tinted refraction)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    lerp(palette.deepTint, palette.primary, 0.34f).copy(alpha = (frostOpacity + 0.08f).coerceIn(0.35f, 0.82f)),
                    palette.deepTint.copy(alpha = (frostOpacity + 0.16f).coerceIn(0.42f, 0.86f)),
                    lerp(palette.deepTint, palette.secondary, 0.28f).copy(alpha = (frostOpacity + 0.12f).coerceIn(0.40f, 0.84f)),
                ),
            ),
            cornerRadius = rr,
        )

        // 2. Diagonal Iridescent Liquid Color Wash (Option 2 Colored Liquid Glass)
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

        // 3. COUI Curved Upper Specular Dome (`FrostedSurface.java` upper glossy lens reflection)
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

        // 4. Foreground UI content
        drawContent()

        // 5. Chromatic Prism Specular Rim (top-left bright crystal white -> primary -> secondary refraction)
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
)

/**
 * Binary-search synced line + word-level karaoke sweep.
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
 * Root Dynamic Island Host mounted inside `YumaApp.kt`.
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
                start = 10.dp,
                end = 10.dp,
            ),
    ) {
        BitChordDynamicIslandCapsule(
            snapshot = snapshot,
            islandMode = islandMode,
            onIslandModeChange = onIslandModeChange,
            islandStyle = islandStyle,
            onIslandStyleChange = onIslandStyleChange,
            glassTint = glassTint,
            onGlassTintChange = onGlassTintChange,
            customHue = customHue,
            onCustomHueChange = onCustomHueChange,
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
    glassTint: DynamicIslandGlassTint,
    onGlassTintChange: (DynamicIslandGlassTint) -> Unit,
    customHue: Float,
    onCustomHueChange: (Float) -> Unit,
    karaokeSweep: Boolean,
    vinylSpin: Boolean,
    compactWhenPlayerOpen: Boolean,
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
            "Dynamic Island disembunyikan • Ketuk '🏝 Island' di Player untuk menampilkan lagi",
            Toast.LENGTH_SHORT,
        ).show()
    }

    LaunchedEffect(compactWhenPlayerOpen) {
        if (compactWhenPlayerOpen) expanded = false
    }

    LaunchedEffect(snapshot.songId) {
        if (snapshot.songId.isNotBlank()) {
            trackChangeBanner = true
            delay(2000L)
            trackChangeBanner = false
        }
    }

    LaunchedEffect(snapshot.isPlaying, snapshot.anchorPositionMs, snapshot.songId) {
        livePosMs = snapshot.currentPositionMs()
        while (isActive && snapshot.isPlaying) {
            livePosMs = snapshot.currentPositionMs()
            delay(60L)
        }
    }

    val rawPalette = remember(glassTint, customHue, snapshot.vibrantColor) {
        resolveLiquidGlassPalette(glassTint, customHue, snapshot.vibrantColor)
    }
    val animPrimary by animateColorAsState(rawPalette.primary, tween(420), label = "lg_p")
    val animSecondary by animateColorAsState(rawPalette.secondary, tween(420), label = "lg_s")
    val animRim by animateColorAsState(rawPalette.prismRim, tween(420), label = "lg_r")
    val animDeep by animateColorAsState(rawPalette.deepTint, tween(420), label = "lg_d")
    val palette = remember(animPrimary, animSecondary, animRim, animDeep) {
        LiquidGlassPalette(animPrimary, animSecondary, animRim, animDeep)
    }

    val islandLines = remember(snapshot.lyrics, snapshot.isSynced, livePosMs) {
        resolveBitChordIslandLines(snapshot.lyrics, snapshot.isSynced, livePosMs)
    }

    val visualizer = rememberAudioVisualizerState(active = snapshot.isPlaying)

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

    val cornerDp = if (expanded) 30.dp else 999.dp
    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }

    val gestureMod = Modifier
        .pointerInput(expanded) {
            detectHorizontalDragGestures(
                onDragStart = { dragAccumX = 0f },
                onHorizontalDrag = { _, dragAmount -> dragAccumX += dragAmount },
                onDragEnd = {
                    when {
                        dragAccumX <= -72f -> FloatingLyricsController.skipNext()
                        dragAccumX >= 72f -> FloatingLyricsController.skipPrevious()
                    }
                    dragAccumX = 0f
                },
            )
        }
        .pointerInput(expanded) {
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

    // FUSED HYPERISLAND SPLIT SATELLITE MODE (`1812z/HyperIsland` + `sampple-korea` `LiquidBridge`)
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
            // Left Detached Crystal Vinyl Satellite Bubble
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .shadow(12.dp, CircleShape, ambientColor = palette.primary, spotColor = palette.primary)
                    .liquidGlassSurface(
                        palette = palette,
                        cornerRadius = 20.dp,
                        shimmerPhase = shimmerPhase,
                        enableOuterGlow = true,
                    )
                    .clip(CircleShape)
                    .combinedClickable(
                        onClick = { FloatingLyricsController.togglePlayPause() },
                        onLongClick = { expanded = true },
                    ),
            ) {
                MiniSpinningVinylBadge(
                    thumbnailUrl = snapshot.coverUrl,
                    accentColor = palette.primary,
                    rotationDeg = if (snapshot.isPlaying && vinylSpin) vinylAngle else 0f,
                    sizeDp = 30,
                )
            }

            // Middle `sampple-korea/dynamicisland` `LiquidBridge.java` Tangent Metaball Bridge
            LiquidMetaballBridge(
                palette = palette,
                pinchProgress = if (snapshot.isPlaying) bridgeBreath else 0.82f,
                modifier = Modifier
                    .width(12.dp)
                    .height(26.dp),
            )

            // Right Colored Liquid Glass Lyric + Waveform + `✕` Capsule
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(min = 175.dp, max = 282.dp)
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
                    .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            ) {
                CollapsedKaraokeTitleBlock(
                    snapshot = snapshot,
                    islandLines = islandLines,
                    palette = palette,
                    karaokeSweep = karaokeSweep,
                    trackChangeBanner = trackChangeBanner,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.width(8.dp))
                SamppleWaveformBars(
                    isPlaying = snapshot.isPlaying,
                    levels = visualizer.bands,
                    palette = palette,
                    phase = shimmerPhase,
                    barCount = 4,
                    modifier = Modifier
                        .width(17.dp)
                        .height(15.dp),
                )
                Spacer(Modifier.width(6.dp))
                IslandDismissXButton(
                    palette = palette,
                    onClick = dismissIsland,
                )
            }
        }
        return
    }

    // UNIFIED CAPSULE & EXPANDED FOCUS MEDIA CARD
    Box(
        modifier = gestureMod
            .then(
                if (expanded) {
                    Modifier.widthIn(max = 388.dp).fillMaxWidth()
                } else {
                    when (islandStyle) {
                        BitChordDynamicIslandStyle.WAVE_COMPACT -> Modifier.widthIn(min = 136.dp, max = 198.dp)
                        BitChordDynamicIslandStyle.ONEUI_FROST_GLOW -> Modifier.widthIn(min = 216.dp, max = 334.dp)
                        BitChordDynamicIslandStyle.LYRICS_AND_WAVE -> Modifier.widthIn(min = 216.dp, max = 334.dp)
                        BitChordDynamicIslandStyle.WIDE_KARAOKE -> Modifier.widthIn(min = 252.dp, max = 358.dp)
                        BitChordDynamicIslandStyle.HYPER_SPLIT_GLASS -> Modifier.widthIn(min = 216.dp, max = 334.dp)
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
                frostOpacity = if (expanded) 0.64f else 0.50f,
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
                // Left Wing: One UI rounded badge OR Spinning Vinyl
                if (islandStyle == BitChordDynamicIslandStyle.ONEUI_FROST_GLOW) {
                    OneUiRoundedArtBadge(
                        thumbnailUrl = snapshot.coverUrl,
                        songId = snapshot.songId,
                        palette = palette,
                        sizeDp = 28,
                    )
                } else {
                    MiniSpinningVinylBadge(
                        thumbnailUrl = snapshot.coverUrl,
                        accentColor = palette.primary,
                        rotationDeg = if (snapshot.isPlaying && vinylSpin) vinylAngle else 0f,
                        sizeDp = 28,
                    )
                }

                if (islandStyle != BitChordDynamicIslandStyle.WAVE_COMPACT) {
                    Spacer(Modifier.width(8.dp))
                    CollapsedKaraokeTitleBlock(
                        snapshot = snapshot,
                        islandLines = islandLines,
                        palette = palette,
                        karaokeSweep = karaokeSweep,
                        trackChangeBanner = trackChangeBanner,
                        maxLines = if (islandStyle == BitChordDynamicIslandStyle.WIDE_KARAOKE) 2 else 1,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }

                Spacer(Modifier.width(8.dp))

                // Right Wing: `sampple-korea` 3-color WaveformGradient + Direct `✕` Close Button
                SamppleWaveformBars(
                    isPlaying = snapshot.isPlaying,
                    levels = visualizer.bands,
                    palette = palette,
                    phase = shimmerPhase,
                    barCount = 4,
                    modifier = Modifier
                        .width(18.dp)
                        .height(16.dp),
                )

                Spacer(Modifier.width(6.dp))

                IslandDismissXButton(
                    palette = palette,
                    onClick = dismissIsland,
                )
            }
        } else {
            // EXPANDED FOCUS CARD (`sampple-korea/dynamicisland` `MediaBody` × `HyperIsland` × Color Picker)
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

@Composable
private fun CollapsedKaraokeTitleBlock(
    snapshot: FloatingLyricsSnapshot,
    islandLines: BitChordIslandLines,
    palette: LiquidGlassPalette,
    karaokeSweep: Boolean,
    trackChangeBanner: Boolean,
    maxLines: Int,
    modifier: Modifier = Modifier,
) {
    val activeText = when {
        trackChangeBanner -> "${snapshot.title} • ${snapshot.artist}"
        !islandLines.current.isNullOrBlank() -> islandLines.current
        else -> snapshot.title.ifBlank { "Noctyra Music" }
    }
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = modifier,
    ) {
        AnimatedContent(
            targetState = activeText,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "island_collapsed_lyric",
        ) { line ->
            val sweep = if (karaokeSweep && !trackChangeBanner && !islandLines.current.isNullOrBlank()) {
                islandLines.sweepFraction.coerceIn(0f, 1f)
            } else {
                1f
            }
            val s0 = (sweep - 0.05f).coerceIn(0f, 0.96f)
            val s1 = (sweep + 0.05f).coerceAtLeast(s0 + 0.02f).coerceAtMost(1f)
            val karaokeBrush = Brush.horizontalGradient(
                0.0f to Color.White,
                s0 to palette.prismRim,
                s1 to Color.White.copy(alpha = 0.52f),
                1.0f to Color.White.copy(alpha = 0.48f),
            )
            Text(
                text = line,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    brush = karaokeBrush,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
        if (maxLines >= 2 && !islandLines.next.isNullOrBlank() && !trackChangeBanner) {
            Text(
                text = islandLines.next,
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Direct `✕` Dismiss button (`bisa dihilangkan bisa di x`) on the Dynamic Island.
 */
@Composable
private fun IslandDismissXButton(
    palette: LiquidGlassPalette,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .border(0.75.dp, palette.prismRim.copy(alpha = 0.55f), CircleShape)
            .clickable(onClick = onClick),
    ) {
        Icon(
            painter = painterResource(R.drawable.close),
            contentDescription = "Sembunyikan Dynamic Island",
            tint = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.size(12.dp),
        )
    }
}

/**
 * Port of `sampple-korea/dynamicisland` `LiquidBridge.java` tangent hourglass Bezier metaball bridge!
 * Connects the detached left vinyl satellite and right lyric pill with refractive liquid surface tension.
 */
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

/**
 * Port of `sampple-korea/dynamicisland` `MediaBody.java` One UI 12dp-rounded cover badge with flip transition.
 */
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

/**
 * Port of `sampple-korea/dynamicisland` `WaveformGradient.java`:
 * Single continuous horizontal 3-color gradient (`primary -> prismRim -> secondary`) spanning all bars!
 */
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
    onCollapse: () -> Unit,
    onDismissIsland: () -> Unit,
    onOpenFullPlayer: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        // 1. Top Liquid Glass Control Bar: Brand + Collapse + Direct `✕ Tutup` (`bisa dihilangkan bisa di x`)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.primary.copy(alpha = 0.22f))
                    .border(0.8.dp, palette.prismRim.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "✦ LIQUID GLASS ISLAND",
                    color = palette.prismRim,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                )
            }

            Spacer(Modifier.weight(1f))

            // Collapse back to compact capsule
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onCollapse)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "⌃ Ringkas",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(Modifier.width(6.dp))

            // Prominent `✕ Tutup` button to hide Dynamic Island completely
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFFF4D6D).copy(alpha = 0.28f))
                    .border(0.8.dp, Color(0xFFFF8FA3).copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onDismissIsland)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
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
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(Modifier.height(11.dp))

        // 2. `sampple-korea/dynamicisland` `MediaBody` Header Row (54dp Cover/Vinyl + Title/Artist + Waveform + Video Studio)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            MiniSpinningVinylBadge(
                thumbnailUrl = snapshot.thumbnailUrl,
                accentColor = palette.primary,
                rotationDeg = vinylRotation,
                sizeDp = 52,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                     = snapshot.title.ifBlank { "Tidak ada lagu" },
                    color = Color.White,
                    fontSize = 14.5.sp,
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

        Spacer(Modifier.height(10.dp))

        // 3. Frosted Crystal 3-Line Karaoke Stage
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.09f))
                .border(0.8.dp, palette.prismRim.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenFullPlayer)
                .padding(horizontal = 12.dp, vertical = 9.dp),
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
            val sweep = islandLines.sweepFraction.coerceIn(0f, 1f)
            val s0 = (sweep - 0.06f).coerceIn(0f, 0.95f)
            val s1 = (sweep + 0.06f).coerceAtLeast(s0 + 0.02f).coerceAtMost(1f)
            Text(
                text = mainLine,
                style = TextStyle(
                    brush = Brush.horizontalGradient(
                        0.0f to Color.White,
                        s0 to palette.prismRim,
                        s1 to Color.White.copy(alpha = 0.55f),
                        1.0f to Color.White.copy(alpha = 0.50f),
                    ),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 2.dp),
            )
            if (!islandLines.next.isNullOrBlank()) {
                Text(
                    text = islandLines.next,
                    color = Color.White.copy(alpha = 0.62f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // 4. `sampple-korea/dynamicisland` `MediaBody` Interactive Glowing Seek Bar (`01:23 ====o---- 03:45`)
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
                    .height(18.dp)
                    .pointerInput(dur) {
                        detectTapGestures { offset ->
                            if (snapshot.durationMs > 0L && size.width > 0) {
                                val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                val target = (frac * snapshot.durationMs).toLong()
                                FloatingLyricsController.seekTo(target)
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

        // 5. `sampple-korea/dynamicisland` `MediaBody` Symmetric 5-Button Transport Row
        val isGlobal = islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Slot 1: Global / In-App Overlay toggle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isGlobal) palette.primary.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.12f))
                    .border(0.8.dp, if (isGlobal) palette.prismRim else Color.White.copy(alpha = 0.22f), CircleShape)
                    .clickable {
                        onIslandModeChange(
                            if (isGlobal) BitChordDynamicIslandMode.IN_APP
                            else BitChordDynamicIslandMode.SYSTEM_WIDE,
                        )
                    },
            ) {
                Text(
                    text = if (isGlobal) "🌐" else "📱",
                    fontSize = 14.sp,
                )
            }

            // Slot 2: Skip Previous
            Icon(
                painter = painterResource(R.drawable.skip_previous),
                contentDescription = "Sebelumnya",
                tint = Color.White,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable { FloatingLyricsController.skipPrevious() }
                    .padding(5.dp),
            )

            // Slot 3: Center 50dp Translucent Crystal Play/Pause Circle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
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
                    modifier = Modifier.size(24.dp),
                )
            }

            // Slot 4: Skip Next
            Icon(
                painter = painterResource(R.drawable.skip_next),
                contentDescription = "Berikutnya",
                tint = Color.White,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable { FloatingLyricsController.skipNext() }
                    .padding(5.dp),
            )

            // Slot 5: Launch Beatless / Lyrics Video Studio directly!
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(0.8.dp, palette.prismRim.copy(alpha = 0.45f), CircleShape)
                    .clickable {
                        if (snapshot.entries.isNotEmpty()) {
                            onCollapse()
                            PrismShareStudioController.open(
                                songId = snapshot.songId,
                                songTitle = snapshot.title,
                                artists = snapshot.artist,
                                coverUrl = snapshot.thumbnailUrl,
                                lines = snapshot.entries,
                                activeIndex = islandLines.activeIndex,
                                accentColor = palette.primary,
                            )
                        } else {
                            onOpenFullPlayer()
                        }
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.share),
                    contentDescription = "Studio Video Lirik",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        Spacer(Modifier.height(11.dp))

        // 6. Live Style Selector Row (HyperIsland Split / One UI Glow / Liquid Dual-Wing / Karaoke / Mini)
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

        Spacer(Modifier.height(9.dp))

        // 7. Live Liquid Glass Color Tint Swatches + Custom Hue Slider!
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
                        defaultValue = BitChordDynamicIslandStyle.HYPER_SPLIT_GLASS,
                    )
                    val (tint, onTint) = rememberEnumPreference(
                        DynamicIslandGlassTintKey,
                        defaultValue = DynamicIslandGlassTint.ICE_CYAN,
                    )
                    val (hue, onHue) = rememberPreference(
                        DynamicIslandCustomHueKey,
                        defaultValue = 195f,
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
                                glassTint = tint,
                                onGlassTintChange = onTint,
                                customHue = hue,
                                onCustomHueChange = onHue,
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
)
    }
}
