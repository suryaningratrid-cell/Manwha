/*
 * Noctyra Music (2026)
 * - iOS 26 Apple Music "Liquid Glass Music" Synced Lyrics View
 * - Authentic 1:1 `aarush-io/melo` Fullscreen Synced Lyrics View
 * - Unified Horizontally Scrollable, Non-Overlapping Lyrics Style & Settings Bar
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.component.lyrics

import android.os.Build
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import moe.rukamori.archivetune.constants.AetherSubMode
import moe.rukamori.archivetune.constants.AetherSubModeKey
import moe.rukamori.archivetune.constants.LiquidGlassLyricsStyle
import moe.rukamori.archivetune.constants.LiquidGlassLyricsStyleKey
import moe.rukamori.archivetune.constants.LyricsAnimationMode
import moe.rukamori.archivetune.constants.LyricsClickKey
import moe.rukamori.archivetune.constants.LyricsLineBlurKey
import moe.rukamori.archivetune.constants.LyricsScrollKey
import moe.rukamori.archivetune.constants.LyricsTextSizeKey
import moe.rukamori.archivetune.constants.MeloLyricsPreset
import moe.rukamori.archivetune.constants.MeloLyricsPresetKey
import moe.rukamori.archivetune.constants.NetherFlowFontPairKey
import moe.rukamori.archivetune.constants.NetherFlowMoodKey
import moe.rukamori.archivetune.constants.NetherFlowSubEffect
import moe.rukamori.archivetune.constants.NetherFlowSubEffectKey
import moe.rukamori.archivetune.constants.ValenDepthBlurKey
import moe.rukamori.archivetune.constants.ValenScribbleIntensity
import moe.rukamori.archivetune.constants.ValenScribbleIntensityKey
import moe.rukamori.archivetune.ui.theme.MeloDotMatrixFontFamily
import moe.rukamori.archivetune.ui.theme.MeloSansFontFamily
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

private val CuratedNetherFlowEffects = listOf(
    NetherFlowSubEffect.FLOW,
    NetherFlowSubEffect.CLASSIC,
    NetherFlowSubEffect.POP,
    NetherFlowSubEffect.LENS,
    NetherFlowSubEffect.WALL,
    NetherFlowSubEffect.TOWER,
    NetherFlowSubEffect.WAVE,
    NetherFlowSubEffect.DRIFT,
    NetherFlowSubEffect.RIBBON,
    NetherFlowSubEffect.ORBIT,
    NetherFlowSubEffect.SPIRAL,
    NetherFlowSubEffect.HELIX,
    NetherFlowSubEffect.GLOBE,
    NetherFlowSubEffect.CYLINDER,
    NetherFlowSubEffect.TUNNEL,
    NetherFlowSubEffect.FISHEYE,
)

private val CuratedNetherFlowFonts = listOf(
    "Clean",
    "Vogue",
    "Neon",
    "Poster",
    "Cyber",
    "Wide",
    "Groove",
    "Marquee",
    "Gummy",
)

private val CuratedNetherFlowMoods = listOf(
    "Auto",
    "Aurora",
    "Glacier",
    "Ultra",
    "Midnight Drive",
    "Rose Quartz",
    "Neon Tokyo",
    "Mono",
)

/**
 * Unified 2-row horizontally scrollable (`LazyRow`), zero-overlap Lyrics Style & Settings Strip.
 * Never wraps vertically or collides with `LyricsHeader` or bottom transport controls!
 */
@Composable
fun LyricsUnifiedControlStrip(
    lyricsMode: LyricsAnimationMode,
    onLyricsModeChange: (LyricsAnimationMode) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
    showSubControls: Boolean = true,
    onOpenPrismStudio: (() -> Unit)? = null,
) {
    val hudController = LocalLyricsHudController.current
    val engineRowState = rememberLazyListState()
    val (bgAnim, onBgAnimChange) = rememberEnumPreference(
        moe.rukamori.archivetune.constants.LyricsBackgroundAnimationKey,
        defaultValue = moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.NZIK_M3E_SPECTRUM,
    )
    var showBgAnimStrip by remember { mutableStateOf(false) }

    val engines = remember {
        listOf(
            LyricsAnimationMode.LIQUID_GLASS to "✦ Liquid Glass",
            LyricsAnimationMode.MELO to "● Melo",
            LyricsAnimationMode.AETHER to "✧ Aether",
            LyricsAnimationMode.VALEN to "✒ Valen",
            LyricsAnimationMode.NETHER_FLOW to "▣ NetherFlow",
            LyricsAnimationMode.STANDARD to "♪ Karaoke",
        )
    }

    LaunchedEffect(lyricsMode) {
        val idx = engines.indexOfFirst { it.first == lyricsMode }
        if (idx >= 0) {
            runCatching { engineRowState.animateScrollToItem((idx - 1).coerceAtLeast(0)) }
        }
    }

    val (liquidStyle, onLiquidStyleChange) = rememberEnumPreference(
        LiquidGlassLyricsStyleKey,
        defaultValue = LiquidGlassLyricsStyle.CRYSTAL_LENS,
    )
    val (meloPreset, onMeloPresetChange) = rememberEnumPreference(
        MeloLyricsPresetKey,
        defaultValue = MeloLyricsPreset.MESH_GLOW,
    )
    val (aetherSubMode, onAetherSubModeChange) = rememberEnumPreference(
        AetherSubModeKey,
        defaultValue = AetherSubMode.CONSTELLATIONS,
    )
    val (valenScribble, onValenScribbleChange) = rememberEnumPreference(
        ValenScribbleIntensityKey,
        defaultValue = ValenScribbleIntensity.EXPRESSIVE,
    )
    val (valenDepthBlur, onValenDepthBlurChange) = rememberPreference(
        ValenDepthBlurKey,
        defaultValue = true,
    )
    val (netherEffect, onNetherEffectChange) = rememberEnumPreference(
        NetherFlowSubEffectKey,
        defaultValue = NetherFlowSubEffect.FLOW,
    )
    val (netherFont, onNetherFontChange) = rememberPreference(
        NetherFlowFontPairKey,
        defaultValue = "Clean",
    )
    val (netherMood, onNetherMoodChange) = rememberPreference(
        NetherFlowMoodKey,
        defaultValue = "Auto",
    )
    val (karaokeBlur, onKaraokeBlurChange) = rememberPreference(
        LyricsLineBlurKey,
        defaultValue = true,
    )
    val (karaokeScroll, onKaraokeScrollChange) = rememberPreference(
        LyricsScrollKey,
        defaultValue = true,
    )
    val (karaokeClick, onKaraokeClickChange) = rememberPreference(
        LyricsClickKey,
        defaultValue = true,
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        // Row 1: Main Lyrics Style Picker (Horizontally Swipeable, Never Stacked)
        LazyRow(
            state = engineRowState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(engines, key = { _, pair -> pair.first.name }) { _, (mode, label) ->
                val selected = mode == lyricsMode
                ScrollableGlassChip(
                    text = label,
                    selected = selected,
                    accentColor = accentColor,
                    prominent = true,
                    onClick = {
                        hudController?.showHudAndBump()
                        onLyricsModeChange(mode)
                    },
                )
            }
        }

        // Row 2: Active Engine Sub-Style + 1-Tap Prism Video/Image Studio + Live Animation Picker
        if (showSubControls) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (onOpenPrismStudio != null) {
                    item(key = "prism_studio_btn") {
                        ScrollableGlassChip(
                            text = "🎬 Video / Gambar",
                            selected = true,
                            accentColor = Color(0xFF7CE8FF),
                            onClick = {
                                hudController?.showHudAndBump()
                                onOpenPrismStudio()
                            },
                        )
                    }
                }
                item(key = "bg_anim_toggle") {
                    ScrollableGlassChip(
                        text = if (bgAnim == moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.AUTO_ENGINE) {
                            "✨ Animasi Latar"
                        } else {
                            "✨ ${bgAnim.label}"
                        },
                        selected = showBgAnimStrip || bgAnim != moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.AUTO_ENGINE,
                        accentColor = accentColor,
                        onClick = {
                            hudController?.showHudAndBump()
                            showBgAnimStrip = !showBgAnimStrip
                        },
                    )
                }

                when (lyricsMode) {
                    LyricsAnimationMode.LIQUID_GLASS -> {
                        itemsIndexed(
                            LiquidGlassLyricsStyle.entries,
                            key = { _, item -> "lg_${item.name}" },
                        ) { _, style ->
                            ScrollableGlassChip(
                                text = style.label,
                                selected = style == liquidStyle,
                                accentColor = Color(0xFF7CE8FF),
                                onClick = {
                                    hudController?.showHudAndBump()
                                    onLiquidStyleChange(style)
                                },
                            )
                        }
                    }

                    LyricsAnimationMode.MELO -> {
                        itemsIndexed(
                            MeloLyricsPreset.entries,
                            key = { _, item -> "melo_${item.name}" },
                        ) { _, preset ->
                            ScrollableGlassChip(
                                text = preset.label,
                                selected = preset == meloPreset,
                                accentColor = Color.White,
                                onClick = {
                                    hudController?.showHudAndBump()
                                    onMeloPresetChange(preset)
                                },
                            )
                        }
                    }

                    LyricsAnimationMode.AETHER -> {
                        val aetherItems = listOf(
                            AetherSubMode.CONSTELLATIONS to "✦ Sky",
                            AetherSubMode.VERSE to "¶ Verse",
                            AetherSubMode.CONTINUOUS_LINE to "✒ Line",
                            AetherSubMode.VINYL to "◎ Vinyl",
                        )
                        itemsIndexed(aetherItems, key = { _, p -> "ae_${p.first.name}" }) { _, (sub, title) ->
                            ScrollableGlassChip(
                                text = title,
                                selected = sub == aetherSubMode,
                                accentColor = accentColor,
                                onClick = {
                                    hudController?.showHudAndBump()
                                    onAetherSubModeChange(sub)
                                },
                            )
                        }
                    }

                    LyricsAnimationMode.VALEN -> {
                        val scribbleItems = listOf(
                            ValenScribbleIntensity.EXPRESSIVE to "Ink: Expressive",
                            ValenScribbleIntensity.WILD to "Ink: Full",
                            ValenScribbleIntensity.SUBTLE to "Ink: Subtle",
                            ValenScribbleIntensity.OFF to "Ink: Off",
                        )
                        itemsIndexed(scribbleItems, key = { _, p -> "vl_${p.first.name}" }) { _, (lvl, title) ->
                            ScrollableGlassChip(
                                text = title,
                                selected = lvl == valenScribble,
                                accentColor = accentColor,
                                onClick = {
                                    hudController?.showHudAndBump()
                                    onValenScribbleChange(lvl)
                                },
                            )
                        }
                        item(key = "vl_depth") {
                            ScrollableGlassChip(
                                text = if (valenDepthBlur) "Depth Blur: ON" else "Depth Blur: OFF",
                                selected = valenDepthBlur,
                                accentColor = accentColor,
                                onClick = {
                                    hudController?.showHudAndBump()
                                    onValenDepthBlurChange(!valenDepthBlur)
                                },
                            )
                        }
                    }

                    LyricsAnimationMode.NETHER_FLOW -> {
                        item(key = "nf_mood_cycle") {
                            ScrollableGlassChip(
                                text = "Mood: $netherMood",
                                selected = !netherMood.equals("Auto", ignoreCase = true),
                                accentColor = accentColor,
                                onClick = {
                                    hudController?.showHudAndBump()
                                    val idx = CuratedNetherFlowMoods.indexOfFirst {
                                        it.equals(netherMood, ignoreCase = true)
                                    }
                                    val next = CuratedNetherFlowMoods[(idx + 1) % CuratedNetherFlowMoods.size]
                                    onNetherMoodChange(next)
                                },
                            )
                        }
                        item(key = "nf_font_cycle") {
                            ScrollableGlassChip(
                                text = "Font: $netherFont",
                                selected = true,
                                accentColor = accentColor,
                                onClick = {
                                    hudController?.showHudAndBump()
                                    val idx = CuratedNetherFlowFonts.indexOfFirst {
                                        it.equals(netherFont, ignoreCase = true)
                                    }
                                    val next = CuratedNetherFlowFonts[(idx + 1) % CuratedNetherFlowFonts.size]
                                    onNetherFontChange(next)
                                },
                            )
                        }
                        itemsIndexed(
                            CuratedNetherFlowEffects,
                            key = { _, eff -> "nf_${eff.name}" },
                        ) { _, eff ->
                            val badge = if (eff.is3DShape) "3D · ${eff.label}" else eff.label
                            ScrollableGlassChip(
                                text = badge,
                                selected = eff == netherEffect,
                                accentColor = accentColor,
                                onClick = {
                                    hudController?.showHudAndBump()
                                    onNetherEffectChange(eff)
                                },
                            )
                        }
                    }

                    LyricsAnimationMode.STANDARD -> {
                        item(key = "std_blur") {
                            ScrollableGlassChip(
                                text = if (karaokeBlur) "Focus Blur: ON" else "Focus Blur: OFF",
                                selected = karaokeBlur,
                                accentColor = accentColor,
                                onClick = {
                                    hudController?.showHudAndBump()
                                    onKaraokeBlurChange(!karaokeBlur)
                                },
                            )
                        }
                        item(key = "std_scroll") {
                            ScrollableGlassChip(
                                text = if (karaokeScroll) "Auto-Scroll: ON" else "Auto-Scroll: OFF",
                                selected = karaokeScroll,
                                accentColor = accentColor,
                                onClick = {
                                    hudController?.showHudAndBump()
                                    onKaraokeScrollChange(!karaokeScroll)
                                },
                            )
                        }
                        item(key = "std_click") {
                            ScrollableGlassChip(
                                text = if (karaokeClick) "Tap Seek: ON" else "Tap Seek: OFF",
                                selected = karaokeClick,
                                accentColor = accentColor,
                                onClick = {
                                    hudController?.showHudAndBump()
                                    onKaraokeClickChange(!karaokeClick)
                                },
                            )
                        }
                    }
                }
            }

            // Expandable Row 3: 14 Selectable Live Ambient Animations behind Lyrics!
            if (showBgAnimStrip) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    itemsIndexed(
                        moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.entries,
                        key = { _, anim -> "lbg_${anim.name}" },
                    ) { _, anim ->
                        ScrollableGlassChip(
                            text = anim.label,
                            selected = anim == bgAnim,
                            accentColor = Color(0xFF7CE8FF),
                            onClick = {
                                hudController?.showHudAndBump()
                                onBgAnimChange(anim)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScrollableGlassChip(
    text: String,
    selected: Boolean,
    accentColor: Color,
    prominent: Boolean = false,
    onClick: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            selected && prominent -> lerp(accentColor, Color.White, 0.22f).copy(alpha = 0.34f)
            selected -> lerp(accentColor, Color.White, 0.18f).copy(alpha = 0.26f)
            else -> Color.Black.copy(alpha = 0.42f)
        },
        animationSpec = tween(180),
        label = "LyricsChipBg",
    )
    val borderColor = when {
        selected -> lerp(accentColor, Color.White, 0.55f).copy(alpha = 0.72f)
        else -> Color.White.copy(alpha = 0.16f)
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(width = if (selected) 1.dp else 0.75.dp, color = borderColor, shape = CircleShape)
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (prominent) 13.dp else 11.dp,
                vertical = if (prominent) 6.5.dp else 5.dp,
            ),
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                fontFamily = MeloSansFontFamily,
                fontSize = if (prominent) 12.sp else 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.76f),
                letterSpacing = 0.1.sp,
            ),
        )
    }
}

/**
 * iOS 26 Apple Music-inspired "Liquid Glass Music" Synced Lyrics View:
 * - Living refractive multi-blob color aura
 * - Floating frosted Liquid Glass capsule around the active lyric line with prism specular rim
 * - Silky word-by-word luminous crystal sweep + gentle spring lift + optical depth blur
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun LiquidGlassLyricsView(
    document: YumaLyricsDocument,
    positionMsProvider: () -> Long,
    listState: LazyListState,
    autoScrollEnabled: Boolean,
    accentColor: Color,
    textColor: Color,
    topOverlayPadding: Dp = 16.dp,
    bottomOverlayPadding: Dp = 0.dp,
    onSeek: (Long) -> Unit,
    onLineLongPress: ((YumaLyricsLine) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val lines = document.lines
    val density = LocalDensity.current
    val hudController = LocalLyricsHudController.current
    val (liquidStyle) = rememberEnumPreference(
        LiquidGlassLyricsStyleKey,
        defaultValue = LiquidGlassLyricsStyle.CRYSTAL_LENS,
    )
    val (baseTextSizeSp) = rememberPreference(LyricsTextSizeKey, 26f)

    var posMs by remember { mutableLongStateOf(positionMsProvider()) }
    LaunchedEffect(positionMsProvider) {
        while (isActive) {
            withFrameNanos {
                val now = positionMsProvider()
                if (abs(now - posMs) >= 16L) posMs = now
            }
        }
    }

    val activeIndex by remember(lines, posMs) {
        derivedStateOf {
            if (lines.isEmpty()) 0
            else {
                var idx = 0
                for (i in lines.indices) {
                    if (posMs >= lines[i].timeMs) idx = i else break
                }
                idx
            }
        }
    }

    var manualScrollActive by remember { mutableStateOf(false) }
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            manualScrollActive = true
            hudController?.showHudAndBump()
        } else if (manualScrollActive) {
            delay(3_200L)
            manualScrollActive = false
        }
    }

    LaunchedEffect(activeIndex, autoScrollEnabled, manualScrollActive, lines.size) {
        if (!autoScrollEnabled || manualScrollActive || lines.isEmpty()) return@LaunchedEffect
        val viewportH = listState.layoutInfo.viewportSize.height
        val targetOffset = if (viewportH > 0) -(viewportH * 0.28f).roundToInt() else -200
        runCatching {
            listState.animateScrollToItem(
                index = activeIndex.coerceIn(0, lines.lastIndex),
                scrollOffset = targetOffset,
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "LiquidGlassLyricsAura")
    val driftPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(11_000, easing = LinearEasing), RepeatMode.Restart),
        label = "LiquidGlassDrift",
    )

    val prismPrimary = when (liquidStyle) {
        LiquidGlassLyricsStyle.CRYSTAL_LENS -> lerp(accentColor, Color(0xFF7CE8FF), 0.48f)
        LiquidGlassLyricsStyle.AURORA_PRISM -> Color(0xFF5CF2B0)
        LiquidGlassLyricsStyle.DEEP_FROST -> lerp(accentColor, Color(0xFFC4B5FD), 0.42f)
        LiquidGlassLyricsStyle.MINIMAL_GLOW -> lerp(accentColor, Color.White, 0.35f)
    }
    val prismSecondary = when (liquidStyle) {
        LiquidGlassLyricsStyle.CRYSTAL_LENS -> Color(0xFFFF375F)
        LiquidGlassLyricsStyle.AURORA_PRISM -> Color(0xFF38BDF8)
        LiquidGlassLyricsStyle.DEEP_FROST -> Color(0xFF60A5FA)
        LiquidGlassLyricsStyle.MINIMAL_GLOW -> accentColor
    }

    val (customLyricsBg) = rememberEnumPreference(
        moe.rukamori.archivetune.constants.LyricsBackgroundAnimationKey,
        defaultValue = moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.NZIK_M3E_SPECTRUM,
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (customLyricsBg != moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.AUTO_ENGINE) {
                    Color.Transparent
                } else {
                    Color(0xFF060A14)
                }
            )
            .pointerInput(Unit) {
                detectTapGestures(onTap = { hudController?.toggleHud() })
            },
    ) {
        // Refractive Living Fluid Glass Backdrop Mesh
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val c1 = Offset(w * (0.28f + 0.14f * sin(driftPhase)), h * (0.28f + 0.10f * cos(driftPhase)))
            val c2 = Offset(w * (0.74f - 0.12f * cos(driftPhase * 0.8f)), h * (0.64f + 0.12f * sin(driftPhase * 0.7f)))
            val c3 = Offset(w * 0.50f, h * 0.42f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(prismPrimary.copy(alpha = 0.30f), Color.Transparent),
                    center = c1,
                    radius = w * 0.82f,
                ),
                radius = w * 0.82f,
                center = c1,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(prismSecondary.copy(alpha = 0.22f), Color.Transparent),
                    center = c2,
                    radius = w * 0.78f,
                ),
                radius = w * 0.78f,
                center = c2,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.18f), Color.Transparent),
                    center = c3,
                    radius = w * 0.70f,
                ),
                radius = w * 0.70f,
                center = c3,
            )
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = topOverlayPadding + 20.dp,
                bottom = bottomOverlayPadding + 160.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(
                items = lines,
                key = { idx, line -> "lg_${idx}_${line.timeMs}" },
            ) { index, line ->
                val distance = index - activeIndex
                val absDist = abs(distance)
                val targetFocus = when (absDist) {
                    0 -> 1f
                    1 -> 0.62f
                    2 -> 0.40f
                    else -> 0.24f
                }
                val animFocus by animateFloatAsState(
                    targetValue = targetFocus,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
                    label = "LgLineFocus",
                )
                val animScale by animateFloatAsState(
                    targetValue = if (distance == 0) 1.0f else 0.94f,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 240f),
                    label = "LgLineScale",
                )
                val blurPx = if (absDist >= 2 && liquidStyle != LiquidGlassLyricsStyle.MINIMAL_GLOW) {
                    with(density) { ((absDist - 1).coerceAtMost(4) * 1.4f).dp.toPx() }
                } else {
                    0f
                }

                val isCurrent = distance == 0
                val cardShape = RoundedCornerShape(22.dp)
                val showGlassLens = isCurrent && liquidStyle != LiquidGlassLyricsStyle.MINIMAL_GLOW

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = animFocus
                            scaleX = animScale
                            scaleY = animScale
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.4f) {
                                renderEffect = BlurEffect(blurPx, blurPx, TileMode.Decal)
                            }
                        }
                        .then(
                            if (showGlassLens) {
                                val lensAlpha = if (liquidStyle == LiquidGlassLyricsStyle.DEEP_FROST) 0.18f else 0.11f
                                Modifier
                                    .clip(cardShape)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = lensAlpha + 0.06f),
                                                prismPrimary.copy(alpha = lensAlpha * 0.65f),
                                            ),
                                        ),
                                    )
                                    .border(
                                        width = 0.9.dp,
                                        brush = Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.52f),
                                                prismPrimary.copy(alpha = 0.24f),
                                            ),
                                        ),
                                        shape = cardShape,
                                    )
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            } else {
                                Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            },
                        )
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                manualScrollActive = false
                                onSeek(line.timeMs)
                            },
                            onLongClick = { onLineLongPress?.invoke(line) },
                        ),
                ) {
                    if (line.isInstrumental || line.text.isBlank()) {
                        if (absDist <= 1) {
                            LiquidGlassBreathingDots(color = prismPrimary, phase = driftPhase * 3f)
                        } else {
                            Spacer(Modifier.height(10.dp))
                        }
                    } else {
                        val words = remember(line) { buildEffectiveWords(line) }
                        val fontSp = baseTextSizeSp.coerceIn(21f, 34f)
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            if (isCurrent && words.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    words.forEach { word ->
                                        val dur = (word.endMs - word.startMs).coerceAtLeast(80L)
                                        val frac = ((posMs - word.startMs).toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                                        val isSung = posMs >= word.startMs
                                        val isNow = posMs in word.startMs..(word.endMs + 90L)
                                        val liftDp by animateFloatAsState(
                                            targetValue = if (isNow) -2.2f else 0f,
                                            animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium),
                                            label = "LgWordLift",
                                        )
                                        val wordAlpha = when {
                                            isNow -> 0.55f + 0.45f * frac
                                            isSung -> 1f
                                            else -> 0.42f
                                        }
                                        Text(
                                            text = word.text,
                                            style = TextStyle(
                                                fontFamily = MeloSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = fontSp.sp,
                                                lineHeight = (fontSp * 1.24f).sp,
                                                letterSpacing = (-0.3).sp,
                                                color = if (isNow) lerp(Color.White, prismPrimary, 0.22f)
                                                else Color.White.copy(alpha = wordAlpha),
                                                shadow = if (isSung) {
                                                    Shadow(
                                                        color = prismPrimary.copy(alpha = if (isNow) 0.62f else 0.28f),
                                                        offset = Offset.Zero,
                                                        blurRadius = if (isNow) 22f else 10f,
                                                    )
                                                } else null,
                                            ),
                                            modifier = Modifier.graphicsLayer {
                                                translationY = liftDp * density.density
                                            },
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = line.text,
                                    style = TextStyle(
                                        fontFamily = MeloSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (fontSp * 0.94f).sp,
                                        lineHeight = (fontSp * 1.22f).sp,
                                        letterSpacing = (-0.25).sp,
                                        color = if (distance < 0) textColor.copy(alpha = 0.72f)
                                        else textColor.copy(alpha = 0.85f),
                                    ),
                                )
                            }

                            val sub = line.translationText?.takeIf { it.isNotBlank() }
                                ?: line.romanizedText?.takeIf { it.isNotBlank() }
                            if (sub != null) {
                                Text(
                                    text = sub,
                                    style = TextStyle(
                                        fontFamily = MeloSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 14.5.sp,
                                        lineHeight = 19.sp,
                                        color = Color.White.copy(alpha = if (isCurrent) 0.74f else 0.46f),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (manualScrollActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = bottomOverlayPadding + 14.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f))
                    .border(0.9.dp, Color.White.copy(alpha = 0.48f), CircleShape)
                    .clickable { manualScrollActive = false }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            ) {
                Text(
                    text = "↻ Sync",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MeloSansFontFamily,
                )
            }
        }
    }
}

/**
 * Authentic 1:1 `aarush-io/melo` Fullscreen Lyrics Sheet (`MeloLyricsView`):
 * - Clean 4-blob album mesh (`MESH_GLOW`), Pure `#000000` (`PURE_OLED`), or Nothing-OS Doto (`DOTO_ACCENT`)
 * - Crisp SF Pro left-aligned lyrics with smooth word-by-word ink fill & zero visual clutter
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun MeloLyricsView(
    document: YumaLyricsDocument,
    positionMsProvider: () -> Long,
    listState: LazyListState,
    autoScrollEnabled: Boolean,
    accentColor: Color,
    textColor: Color,
    topOverlayPadding: Dp = 16.dp,
    bottomOverlayPadding: Dp = 0.dp,
    onSeek: (Long) -> Unit,
    onLineLongPress: ((YumaLyricsLine) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val lines = document.lines
    val density = LocalDensity.current
    val hudController = LocalLyricsHudController.current
    val (meloPreset) = rememberEnumPreference(
        MeloLyricsPresetKey,
        defaultValue = MeloLyricsPreset.MESH_GLOW,
    )
    val (baseTextSizeSp) = rememberPreference(LyricsTextSizeKey, 27f)

    var posMs by remember { mutableLongStateOf(positionMsProvider()) }
    LaunchedEffect(positionMsProvider) {
        while (isActive) {
            withFrameNanos {
                val now = positionMsProvider()
                if (abs(now - posMs) >= 16L) posMs = now
            }
        }
    }

    val activeIndex by remember(lines, posMs) {
        derivedStateOf {
            if (lines.isEmpty()) 0
            else {
                var idx = 0
                for (i in lines.indices) {
                    if (posMs >= lines[i].timeMs) idx = i else break
                }
                idx
            }
        }
    }

    var manualScrollActive by remember { mutableStateOf(false) }
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            manualScrollActive = true
            hudController?.showHudAndBump()
        } else if (manualScrollActive) {
            delay(3_200L)
            manualScrollActive = false
        }
    }

    LaunchedEffect(activeIndex, autoScrollEnabled, manualScrollActive, lines.size) {
        if (!autoScrollEnabled || manualScrollActive || lines.isEmpty()) return@LaunchedEffect
        val viewportH = listState.layoutInfo.viewportSize.height
        val targetOffset = if (viewportH > 0) -(viewportH * 0.27f).roundToInt() else -190
        runCatching {
            listState.animateScrollToItem(
                index = activeIndex.coerceIn(0, lines.lastIndex),
                scrollOffset = targetOffset,
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "MeloMeshLyrics")
    val meshPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Restart),
        label = "MeloMeshPhase",
    )

    val (customMeloBg) = rememberEnumPreference(
        moe.rukamori.archivetune.constants.LyricsBackgroundAnimationKey,
        defaultValue = moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.NZIK_M3E_SPECTRUM,
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (customMeloBg != moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.AUTO_ENGINE) {
                    Color.Transparent
                } else {
                    Color.Black
                }
            )
            .pointerInput(Unit) {
                detectTapGestures(onTap = { hudController?.toggleHud() })
            },
    ) {
        if (meloPreset != MeloLyricsPreset.PURE_OLED) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val p1 = Offset(w * (0.22f + 0.10f * sin(meshPhase)), h * (0.24f + 0.08f * cos(meshPhase)))
                val p2 = Offset(w * (0.78f - 0.10f * cos(meshPhase)), h * (0.68f + 0.08f * sin(meshPhase)))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.26f), Color.Transparent),
                        center = p1,
                        radius = w * 0.85f,
                    ),
                    radius = w * 0.85f,
                    center = p1,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(lerp(accentColor, Color.White, 0.20f).copy(alpha = 0.16f), Color.Transparent),
                        center = p2,
                        radius = w * 0.80f,
                    ),
                    radius = w * 0.80f,
                    center = p2,
                )
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                start = 24.dp,
                end = 24.dp,
                top = topOverlayPadding + 22.dp,
                bottom = bottomOverlayPadding + 160.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(
                items = lines,
                key = { idx, line -> "melo_${idx}_${line.timeMs}" },
            ) { index, line ->
                val distance = index - activeIndex
                val absDist = abs(distance)
                val isCurrent = distance == 0
                val targetAlpha = when (absDist) {
                    0 -> 1f
                    1 -> 0.42f
                    2 -> 0.26f
                    else -> 0.16f
                }
                val animAlpha by animateFloatAsState(
                    targetValue = targetAlpha,
                    animationSpec = tween(240, easing = FastOutSlowInEasing),
                    label = "MeloLineAlpha",
                )
                val animScale by animateFloatAsState(
                    targetValue = if (isCurrent) 1f else 0.95f,
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 260f),
                    label = "MeloLineScale",
                )
                val blurPx = if (absDist >= 2) {
                    with(density) { ((absDist - 1).coerceAtMost(3) * 1.2f).dp.toPx() }
                } else 0f

                val activeFont = if (isCurrent && meloPreset == MeloLyricsPreset.DOTO_ACCENT) {
                    MeloDotMatrixFontFamily
                } else {
                    MeloSansFontFamily
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = animAlpha
                            scaleX = animScale
                            scaleY = animScale
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.4f) {
                                renderEffect = BlurEffect(blurPx, blurPx, TileMode.Decal)
                            }
                        }
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                manualScrollActive = false
                                onSeek(line.timeMs)
                            },
                            onLongClick = { onLineLongPress?.invoke(line) },
                        )
                        .padding(vertical = 2.dp),
                ) {
                    if (line.isInstrumental || line.text.isBlank()) {
                        if (absDist <= 1) {
                            LiquidGlassBreathingDots(color = Color.White, phase = meshPhase * 3f)
                        } else {
                            Spacer(Modifier.height(8.dp))
                        }
                    } else {
                        val words = remember(line) { buildEffectiveWords(line) }
                        val fontSp = baseTextSizeSp.coerceIn(22f, 36f)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (isCurrent && words.isNotEmpty() && meloPreset != MeloLyricsPreset.DOTO_ACCENT) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    words.forEach { word ->
                                        val dur = (word.endMs - word.startMs).coerceAtLeast(80L)
                                        val frac = ((posMs - word.startMs).toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                                        val isSung = posMs >= word.startMs
                                        val isNow = posMs in word.startMs..(word.endMs + 80L)
                                        val wAlpha = when {
                                            isNow -> 0.45f + 0.55f * frac
                                            isSung -> 1f
                                            else -> 0.34f
                                        }
                                        Text(
                                            text = word.text,
                                            style = TextStyle(
                                                fontFamily = MeloSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = fontSp.sp,
                                                lineHeight = (fontSp * 1.20f).sp,
                                                letterSpacing = (-0.4).sp,
                                                color = Color(0xFFFAFAFA).copy(alpha = wAlpha),
                                            ),
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = line.text,
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = fontSp.sp,
                                        lineHeight = (fontSp * 1.22f).sp,
                                        letterSpacing = if (activeFont == MeloDotMatrixFontFamily) 0.5.sp else (-0.35).sp,
                                        color = Color(0xFFFAFAFA),
                                    ),
                                )
                            }

                            val sub = line.translationText?.takeIf { it.isNotBlank() }
                                ?: line.romanizedText?.takeIf { it.isNotBlank() }
                            if (sub != null) {
                                Text(
                                    text = sub,
                                    style = TextStyle(
                                        fontFamily = MeloSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        lineHeight = 18.sp,
                                        color = Color(0xFF8E8E93),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassBreathingDots(
    color: Color,
    phase: Float,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 10.dp),
    ) {
        repeat(3) { i ->
            val pulse = 0.5f + 0.5f * sin(phase + i * 0.85f)
            Canvas(modifier = Modifier.size(10.dp)) {
                drawCircle(
                    color = color.copy(alpha = (0.35f + 0.55f * pulse).coerceIn(0f, 1f)),
                    radius = size.minDimension * 0.5f * (0.65f + 0.35f * pulse),
                )
            }
        }
    }
}
