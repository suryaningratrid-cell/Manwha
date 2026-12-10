/*
 * Noctyra Music v1.9.0 — Live Optical Liquid Glass (RenderNode + AGSL) & Authentic Ported Mini-Players
 * Ported 1:1 from:
 * - `realidkroo/Mochy-Music` (`BottomSheet.kt` `PhoneMiniPill`, `MorphingCover.kt`, `MorphingSongInfo.kt`, `FrostedGlass.kt`) — GPL-3.0
 * - `TycamiTech/FlaCore` (`lib/presentation/widgets/mini_player.dart`, `lib/core/theme/app_theme.dart`) — MIT
 * - `LUC4N3X/Levyra-deepsound` (`MiniPlayerStyles.kt` `SuperExpressive` & `Connected`, `LevyraMiniPlayerStudio.kt`) — GPL-3.0
 * - `aarush-io/melo` (`ClearLiquidGlass.kt`, `MeloGlass.kt`, `MeloColors.kt`) — GPL-3.0
 * - `Kyant0/AndroidLiquidGlass` (`Shaders.kt` Chromatic Dispersion) — Apache-2.0
 */

package moe.rukamori.archivetune.ui.player.player_0

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.request.ImageRequest
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.LiquidGlassFrostBlurKey
import moe.rukamori.archivetune.constants.LiquidGlassRefractionKey
import moe.rukamori.archivetune.constants.LiquidGlassRimGlowKey
import moe.rukamori.archivetune.constants.LiquidGlassTintMode
import moe.rukamori.archivetune.constants.LiquidGlassTintModeKey
import moe.rukamori.archivetune.constants.MeloDotMatrixHeaderKey
import moe.rukamori.archivetune.constants.MeloSurfaceMode
import moe.rukamori.archivetune.constants.MeloSurfaceModeKey
import moe.rukamori.archivetune.constants.MiniPlayerHeight
import moe.rukamori.archivetune.ui.component.MarqueeText
import moe.rukamori.archivetune.ui.glass.LocalLiquidGlassBackdrop
import moe.rukamori.archivetune.ui.glass.OpticalLiquidGlassLens
import moe.rukamori.archivetune.ui.haptics.rememberYumaHaptics
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.ui.theme.MeloDotMatrixFontFamily
import moe.rukamori.archivetune.ui.theme.MeloPalette
import moe.rukamori.archivetune.ui.theme.MeloSansFontFamily
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

/**
 * True Live Optical Liquid Glass Mini-Player (`LIQUID_GLASS`):
 * Captures the live scrolling screen into a hardware `RenderNode` (`LocalLiquidGlassBackdrop`) and
 * bends + chromatically disperses background pixels through Melo's convex meniscus AGSL shader!
 */
@Composable
internal fun LiquidGlassMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    vibrantAccent: Color,
    progressFraction: Float,
    progressMs: Long,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val density = LocalDensity.current
    val backdropState = LocalLiquidGlassBackdrop.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val (refraction) = rememberPreference(LiquidGlassRefractionKey, defaultValue = 1.05f)
    val (rimGlow) = rememberPreference(LiquidGlassRimGlowKey, defaultValue = 0.92f)
    val (frostBlurDp) = rememberPreference(LiquidGlassFrostBlurKey, defaultValue = 0f)
    val (tintMode) = rememberEnumPreference(LiquidGlassTintModeKey, defaultValue = LiquidGlassTintMode.CRYSTAL_CLEAR)

    val glassTint = remember(tintMode, vibrantAccent, isDark) {
        when (tintMode) {
            LiquidGlassTintMode.CRYSTAL_CLEAR ->
                if (isDark) Color(0xFFEAF3FF).copy(alpha = 0.05f) else Color.White.copy(alpha = 0.08f)
            LiquidGlassTintMode.AUTO_SONG ->
                lerp(if (isDark) Color(0xFF9AC2FF) else Color.White, vibrantAccent, 0.65f).copy(alpha = 0.13f)
            LiquidGlassTintMode.ICE_CYAN -> Color(0xFF66E4FF).copy(alpha = 0.13f)
            LiquidGlassTintMode.SAKURA_PINK -> Color(0xFFFF88B8).copy(alpha = 0.13f)
            LiquidGlassTintMode.EMERALD_MINT -> Color(0xFF56F0B0).copy(alpha = 0.13f)
        }
    }

    val shape = RoundedCornerShape(32.dp)
    val cornerRadiusPx = with(density) { 32.dp.toPx() }
    val frostBlurPx = with(density) { frostBlurDp.coerceIn(0f, 20f).dp.toPx() }
    val fgPrimary = if (isDark) Color.White else Color(0xFF0B0F17)
    val fgSecondary = if (isDark) Color.White.copy(alpha = 0.80f) else Color(0xFF0B0F17).copy(alpha = 0.72f)
    val textLegibilityShadow = remember(isDark) {
        if (isDark) {
            Shadow(
                color = Color.Black.copy(alpha = 0.52f),
                offset = Offset(0f, 1.4f),
                blurRadius = 5f,
            )
        } else {
            Shadow(
                color = Color.White.copy(alpha = 0.65f),
                offset = Offset(0f, 1f),
                blurRadius = 4f,
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(shape),
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backdropState != null) {
            OpticalLiquidGlassLens(
                backdropState = backdropState,
                cornerRadiusPx = cornerRadiusPx,
                refractionStrength = refraction,
                frostBlurPx = frostBlurPx,
                rimGlowStrength = rimGlow,
                dispersionStrength = (refraction * 0.95f).coerceIn(0f, 1.6f),
                isDarkTheme = isDark,
                tintColor = glassTint,
                tiltOffset = Offset((dragOffsetPx / 90f).coerceIn(-1f, 1f), 0f),
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Specular optical rim + bottom luminous progress filament
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rPx = 32.dp.toPx()
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || backdropState == null) {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        0.0f to Color.White.copy(alpha = 0.22f * rimGlow),
                        0.50f to glassTint.copy(alpha = 0.08f),
                        1.0f to Color.White.copy(alpha = 0.16f * refraction),
                    ),
                    cornerRadius = CornerRadius(rPx, rPx),
                )
            }
            drawRoundRect(
                brush = Brush.linearGradient(
                    0.0f to Color.White.copy(alpha = (0.58f * rimGlow).coerceIn(0f, 0.85f)),
                    0.45f to Color.White.copy(alpha = 0.12f),
                    1.0f to Color.White.copy(alpha = (0.36f * rimGlow).coerceIn(0f, 0.70f)),
                ),
                cornerRadius = CornerRadius(rPx, rPx),
                style = Stroke(width = 1.1.dp.toPx()),
            )

            if (progressFraction > 0.005f) {
                val inset = 24.dp.toPx()
                val usable = (size.width - inset * 2f).coerceAtLeast(0f)
                val endX = inset + usable * progressFraction.coerceIn(0f, 1f)
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.28f),
                            lerp(Color.White, vibrantAccent, 0.32f).copy(alpha = 0.92f),
                        ),
                        startX = inset,
                        endX = endX.coerceAtLeast(inset + 2f),
                    ),
                    start = Offset(inset, size.height - 2.2.dp.toPx()),
                    end = Offset(endX, size.height - 2.2.dp.toPx()),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.46f), CircleShape)
                    .clickable(onClick = onMediaAreaClick),
            ) {
                MiniArtworkSlot(
                    coverImageRequest = coverImageRequest,
                    placeholderResId = state.placeholderResId,
                    hideForMorph = false,
                )
            }

            Spacer(Modifier.width(11.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                MarqueeText(
                    text = state.title.ifEmpty { "Liquid Glass" },
                    style = TextStyle(
                        color = fgPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                        shadow = textLegibilityShadow,
                    ),
                    maxLines = 1,
                    isVisible = true,
                )
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    style = TextStyle(
                        color = if (!activeLyricLine.isNullOrBlank()) fgPrimary else fgSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (!activeLyricLine.isNullOrBlank()) FontWeight.SemiBold else FontWeight.Medium,
                        shadow = textLegibilityShadow,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(6.dp))

            // Specular Liquid Droplet Controls
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (isDark) 0.14f else 0.42f))
                    .border(0.9.dp, Color.White.copy(alpha = 0.48f), CircleShape)
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.PlayPause)
                    },
            ) {
                Icon(
                    painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = fgPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(Modifier.width(6.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (isDark) 0.09f else 0.30f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.34f), CircleShape)
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.Next)
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    tint = fgPrimary.copy(alpha = 0.92f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * 1:1 Authentic `realidkroo/Mochy-Music` Collapsed Mini-Player (`BottomSheet.kt` `PhoneMiniPill`,
 * `MorphingCover.kt` lines 790–865 & 1821–1846, `MorphingSongInfo.kt`, `FrostedGlass.kt`):
 * - `height = 64.dp` stadium pill (`pillCorner = height / 2 = 32.dp`, or `0.dp` on square skins)
 * - `#131313` (`0.78f` frosted chrome, `#1C1C1E` on Apple Dark) + subtle cover-palette tint wash +
 *   procedural `0.035f` anti-banding grain + `2px` `White.copy(alpha = 0.05f)` `drawChromeOutline`
 * - `48.dp × 48.dp` circular album cover (`ThumbnailCornerRadius = 24.dp`, `0.dp` on square skins)
 *   inset `8.dp` from left/top/bottom (`(64.dp - 48.dp) / 2`)
 * - `12.dp` gap to `MiniSongInfo` (`bodyMedium` `SemiBold` title + `artist` `bodySmall` with
 *   `CompositingStrategy.Offscreen` + `0.82f..1.0f` `BlendMode.DstIn` right-edge fade)
 * - Two `36.dp` borderless `onSurface` transport buttons (`8.dp` apart, `12.dp` from right edge,
 *   `pressBounce` `0.88f` + circular `White.copy(alpha = 0.09f)` highlight + spring Play/Pause swap)
 * - NO bottom progress bar (faithful to upstream Mochy collapsed `PhoneMiniPill`)!
 */
@Composable
internal fun MochyFlagshipMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    darkenedCoverWash: Color,
    @Suppress("UNUSED_PARAMETER") progressFraction: Float,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val preset = LocalAppThemePreset.current
    val isSquare = preset.isSquareLook
    val baseChrome = if (preset == AppThemePreset.MOCHY_APPLE_DARK) Color(0xFF1C1C1E) else Color(0xFF131313)
    val onSurfaceInk = when (preset) {
        AppThemePreset.MOCHY_BLUSH -> Color(0xFFFCEBF6)
        else -> Color(0xFFE0E0E0)
    }
    val subInk = Color(0xFF9A9AA0)
    val lyricAccent = when (preset) {
        AppThemePreset.MOCHY_APPLE_DARK -> Color(0xFFFA2D48)
        AppThemePreset.MOCHY_BLUSH -> Color(0xFFF4B8E4)
        else -> onSurfaceInk
    }

    val pillRadius = if (isSquare) 0.dp else 32.dp
    val pillShape = RoundedCornerShape(pillRadius)
    val coverShape = if (isSquare) RoundedCornerShape(0.dp) else CircleShape
    val surfaceTint = lerp(baseChrome, darkenedCoverWash, 0.16f).copy(alpha = 0.78f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(pillShape)
            .background(surfaceTint)
            .drawBehind {
                // Exact `FrostedGlass.kt` 3.5% anti-banding grain + `drawChromeOutline` (`2px` `5%` white)
                val step = 13.dp.toPx().coerceAtLeast(10f)
                val cols = (size.width / step).toInt()
                val rows = (size.height / step).toInt()
                for (r in 0..rows) {
                    for (c in 0..cols) {
                        val h = ((c * 73856093) xor (r * 19349663)) and 0xFF
                        if ((h and 3) == 0) {
                            val gx = (c * step + (h % 9)).coerceIn(0f, size.width)
                            val gy = (r * step + ((h shr 3) % 9)).coerceIn(0f, size.height)
                            drawCircle(
                                color = Color.White.copy(alpha = 0.035f),
                                radius = 0.85f,
                                center = Offset(gx, gy),
                            )
                        }
                    }
                }
                val cr = if (isSquare) 0f else size.height * 0.5f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.05f),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(width = 2f),
                )
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 8.dp, end = 12.dp),
        ) {
            // `48.dp × 48.dp` `CircleShape` cover inset `8.dp` (`(64 - 48) / 2`)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(coverShape)
                    .clickable(onClick = onMediaAreaClick),
            ) {
                MiniArtworkSlot(
                    coverImageRequest = coverImageRequest,
                    placeholderResId = state.placeholderResId,
                    hideForMorph = false,
                )
            }

            Spacer(Modifier.width(12.dp))

            // `MiniSongInfo` with `CompositingStrategy.Offscreen` + `0.82f..1.0f` `BlendMode.DstIn` right-edge fade
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    )
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.horizontalGradient(
                                0.0f to Color.Black,
                                0.82f to Color.Black,
                                1.0f to Color.Transparent,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    },
            ) {
                Text(
                    text = state.title.ifEmpty { "Mochy" },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = onSurfaceInk,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                )
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (!activeLyricLine.isNullOrBlank()) lyricAccent else subInk,
                        fontWeight = if (!activeLyricLine.isNullOrBlank()) FontWeight.Medium else FontWeight.Normal,
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                )
            }

            Spacer(Modifier.width(10.dp))

            // Two `36.dp` borderless `onSurface` buttons (`8.dp` apart) with `pressBounce` + circular press highlight
            MochyMiniChromeButton(
                iconRes = if (isAudible) R.drawable.pause else R.drawable.play,
                tint = onSurfaceInk,
                animateSwapKey = isAudible,
                onClick = {
                    haptics.click()
                    onAction(PlayerAction.PlayPause)
                },
            )

            Spacer(Modifier.width(8.dp))

            MochyMiniChromeButton(
                iconRes = R.drawable.skip_next,
                tint = onSurfaceInk,
                animateSwapKey = null,
                onClick = {
                    haptics.click()
                    onAction(PlayerAction.Next)
                },
            )
        }
    }
}

@Composable
private fun MochyMiniChromeButton(
    iconRes: Int,
    tint: Color,
    animateSwapKey: Boolean?,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "mochy_mini_btn_bounce",
    )
    val swapScale by animateFloatAsState(
        targetValue = if (animateSwapKey == true) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "mochy_mini_icon_swap",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(36.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(if (pressed) Color.White.copy(alpha = 0.09f) else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(19.dp)
                .graphicsLayer {
                    scaleX = swapScale
                    scaleY = swapScale
                },
        )
    }
}

/**
 * Authentic `realidkroo/Mochy-Music` Bedside Nightstand Mini-Player (`MOCHY_BEDSIDE`):
 * OLED burn-in safe `#040302` pitch black + `#FF8A3D` warm nightstand orange clock & controls!
 */
@Composable
internal fun MochyBedsideMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    progressMs: Long,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val orange = Color(0xFFFF8A3D)
    val shape = RoundedCornerShape(20.dp)
    val sec = (progressMs.coerceAtLeast(0L) / 1000L).toInt()
    val clockStr = "%02d:%02d".format(sec / 60, sec % 60)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(shape)
            .background(Color(0xFF070504))
            .border(1.dp, orange.copy(alpha = 0.28f), shape)
            .drawBehind {
                val y = size.height - 1.5.dp.toPx()
                drawLine(
                    color = orange.copy(alpha = 0.14f),
                    start = Offset(16.dp.toPx(), y),
                    end = Offset(size.width - 16.dp.toPx(), y),
                    strokeWidth = 2.dp.toPx(),
                )
                drawLine(
                    color = orange,
                    start = Offset(16.dp.toPx(), y),
                    end = Offset(16.dp.toPx() + (size.width - 32.dp.toPx()) * progressFraction.coerceIn(0f, 1f), y),
                    strokeWidth = 2.dp.toPx(),
                )
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(0.8.dp, orange.copy(alpha = 0.36f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onMediaAreaClick),
            ) {
                MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = false)
            }
            Spacer(Modifier.width(10.dp))
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = clockStr,
                        color = orange,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                    )
                    MarqueeText(
                        text = state.title.ifEmpty { "Bedside Mode" },
                        style = TextStyle(
                            color = Color(0xFFFFEDE2),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        maxLines = 1,
                        isVisible = true,
                    )
                }
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    color = Color(0xFFD99466),
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(6.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(orange.copy(alpha = 0.16f))
                    .border(0.8.dp, orange.copy(alpha = 0.45f), CircleShape)
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.PlayPause)
                    },
            ) {
                Icon(
                    painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = orange,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(5.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.Next)
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    tint = orange.copy(alpha = 0.85f),
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

/**
 * Authentic `realidkroo/Mochy-Music` Thermal Paper Receipt Mini-Player (`MOCHY_PAPER`):
 * `#F2F0EA` warm tactile paper, `#191919` sumi ink, dashed perforation progress rule, zero blur!
 */
@Composable
internal fun MochyPaperMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val paper = Color(0xFFF2F0EA)
    val ink = Color(0xFF191919)
    val mutedInk = Color(0xFF57534E)
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(shape)
            .background(paper)
            .border(1.2.dp, ink.copy(alpha = 0.22f), shape)
            .drawBehind {
                val y = size.height - 3.dp.toPx()
                drawLine(
                    color = ink.copy(alpha = 0.22f),
                    start = Offset(10.dp.toPx(), y),
                    end = Offset(size.width - 10.dp.toPx(), y),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                )
                if (progressFraction > 0.005f) {
                    drawLine(
                        color = ink,
                        start = Offset(10.dp.toPx(), y),
                        end = Offset(10.dp.toPx() + (size.width - 20.dp.toPx()) * progressFraction.coerceIn(0f, 1f), y),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, ink.copy(alpha = 0.30f), RoundedCornerShape(6.dp))
                    .clickable(onClick = onMediaAreaClick),
            ) {
                MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = false)
            }
            Spacer(Modifier.width(10.dp))
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                Text(
                    text = state.title.ifEmpty { "PAPER RECEIPT" },
                    color = ink,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    color = mutedInk,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(6.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(35.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(ink)
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.PlayPause)
                    },
            ) {
                Icon(
                    painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = paper,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(5.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(33.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .border(1.dp, ink.copy(alpha = 0.35f), RoundedCornerShape(7.dp))
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.Next)
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

/**
 * Authentic `aarush-io/melo` Mini-Player (`MELO_BAR`):
 * Pure monochrome surface ladder, `0.5dp` `surfaceEdgeColor` + `artworkOutline`,
 * optional `Doto` dot-matrix title, `MeloColors.controlFill` transport buttons,
 * and Melo's subtle brightening bottom progress edge.
 */
@Composable
internal fun MeloAuthenticMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val (surfaceMode) = rememberEnumPreference(MeloSurfaceModeKey, defaultValue = MeloSurfaceMode.GLASS)
    val (useDotMatrix) = rememberPreference(MeloDotMatrixHeaderKey, defaultValue = true)

    val bgAlpha = when (surfaceMode) {
        MeloSurfaceMode.GLASS -> if (isDark) 0.58f else 0.72f
        MeloSurfaceMode.FROST -> if (isDark) 0.84f else 0.90f
        MeloSurfaceMode.SOLID -> 1.0f
    }
    val surfaceBg = if (isDark) Color(0xFF1C1C1E).copy(alpha = bgAlpha) else Color(0xFFF2F2F7).copy(alpha = bgAlpha)
    val onSurf = if (isDark) MeloPalette.MonochromeWhite else MeloPalette.MonochromeInk
    val secondaryLabel = if (isDark) Color(0xFF8E8E93) else Color(0xFF6E6E73)
    val edgeColor = MeloPalette.surfaceEdgeColor(isDark)
    val shape = RoundedCornerShape(16.dp)
    val artShape = RoundedCornerShape(9.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(shape)
            .background(surfaceBg)
            .border(0.6.dp, edgeColor, shape)
            .drawBehind {
                val trackY = size.height - 1.2.dp.toPx()
                drawLine(
                    color = onSurf.copy(alpha = 0.08f),
                    start = Offset(0f, trackY),
                    end = Offset(size.width, trackY),
                    strokeWidth = 2.dp.toPx(),
                )
                if (progressFraction > 0.002f) {
                    drawLine(
                        color = onSurf.copy(alpha = 0.82f),
                        start = Offset(0f, trackY),
                        end = Offset(size.width * progressFraction, trackY),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 11.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(artShape)
                    .border(0.5.dp, MeloPalette.artworkOutline(onSurf), artShape)
                    .clickable(onClick = onMediaAreaClick),
            ) {
                MiniArtworkSlot(
                    coverImageRequest = coverImageRequest,
                    placeholderResId = state.placeholderResId,
                    hideForMorph = false,
                )
            }

            Spacer(Modifier.width(11.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                Text(
                    text = state.title.ifEmpty { "MELO" },
                    color = onSurf,
                    fontFamily = if (useDotMatrix) MeloDotMatrixFontFamily else MeloSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (useDotMatrix) 14.5.sp else 15.sp,
                    letterSpacing = if (useDotMatrix) 0.4.sp else (-0.2).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    color = if (!activeLyricLine.isNullOrBlank()) onSurf.copy(alpha = 0.88f) else secondaryLabel,
                    fontFamily = MeloSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(8.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MeloPalette.controlFill(onSurf))
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.PlayPause)
                    },
            ) {
                Icon(
                    painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = onSurf,
                    modifier = Modifier.size(19.dp),
                )
            }

            Spacer(Modifier.width(6.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MeloPalette.controlFill(onSurf))
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.Next)
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    tint = onSurf,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * Mochy `IpodLook.kt` Hardware Mini-Player (`MOCHY_IPOD`):
 * Supports all 4 authentic `IpodTheme` finishes (`SILVER`, `BLACK`, `U2` Special Edition Crimson Wheel, `TRUE_DARK`)!
 */
@Composable
internal fun MochyIpodMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    progressMs: Long,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val preset = LocalAppThemePreset.current
    val shellShape = RoundedCornerShape(16.dp)
    val lcdShape = RoundedCornerShape(8.dp)
    val sec = (progressMs.coerceAtLeast(0L) / 1000L).toInt()
    val clockStr = "%02d:%02d".format(sec / 60, sec % 60)

    val isBlack = preset == AppThemePreset.MOCHY_IPOD_BLACK
    val isU2 = preset == AppThemePreset.MOCHY_IPOD_U2
    val isTrueDark = preset == AppThemePreset.MOCHY_IPOD_DARK

    val bodyGradient = when {
        isTrueDark -> listOf(Color(0xFF0A0A0A), Color(0xFF000000))
        isU2 -> listOf(Color(0xFF2B2B2E), Color(0xFF141416))
        isBlack -> listOf(Color(0xFF606064), Color(0xFF222225), Color(0xFF1A1A1C))
        else -> listOf(Color(0xFFEFEFEF), Color(0xFFDCDCDC), Color(0xFFCFCFD2))
    }
    val bodyBorder = when {
        isTrueDark -> Color(0xFF2C2C2C)
        isU2 -> Color(0xFFDE2029).copy(alpha = 0.55f)
        isBlack -> Color(0xFF56565A)
        else -> Color(0xFFA5A5AA)
    }
    val lcdGradient = if (isTrueDark) {
        listOf(Color(0xFF111113), Color(0xFF0B0B0D))
    } else {
        listOf(Color(0xFFFFFFFF), Color(0xFFEDF2F7))
    }
    val lcdInk = if (isTrueDark) Color(0xFFF2F2F2) else Color(0xFF0E1722)
    val lcdSubInk = if (isTrueDark) Color(0xFF9C9CA4) else Color(0xFF475569)
    val lcdBarFill = if (isU2) Color(0xFFDE2029) else Color(0xFF3578F6)

    val wheelFill = when {
        isU2 -> Color(0xFFDE2029)
        isTrueDark -> Color(0xFF141416)
        isBlack -> Color(0xFF2A2A2D)
        else -> Color(0xFFFFFFFF)
    }
    val wheelGlyph = when {
        isU2 || isBlack || isTrueDark -> Color(0xFFF2F2F5)
        else -> Color(0xFF6E6E75)
    }
    val centerCapGradient = when {
        isTrueDark -> listOf(Color(0xFF0A0A0C), Color(0xFF000000))
        isU2 || isBlack -> listOf(Color(0xFF3A3A3E), Color(0xFF1E1E20))
        else -> listOf(Color(0xFFE9E9EC), Color(0xFFD2D2D7))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(shellShape)
            .background(Brush.verticalGradient(bodyGradient))
            .border(1.2.dp, bodyBorder, shellShape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(lcdShape)
                    .background(Brush.verticalGradient(lcdGradient))
                    .border(1.3.dp, if (isTrueDark) Color(0xFF2A2A2E) else Color(0xFF64748B), lcdShape)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(onClick = onMediaAreaClick)
                    .padding(horizontal = 7.dp, vertical = 4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .border(0.8.dp, lcdSubInk.copy(alpha = 0.45f), RoundedCornerShape(4.dp)),
                ) {
                    MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = false)
                }
                Spacer(Modifier.width(8.dp))
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (isU2) "▶ iPod U2" else if (isAudible) "▶ iPod" else "❚❚ iPod",
                            color = if (isU2 && !isTrueDark) Color(0xFFB91C1C) else lcdInk,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = clockStr,
                            color = lcdSubInk,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = state.title.ifEmpty { "iPod Classic" },
                        color = lcdInk,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val sub = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist
                    Text(
                        text = sub,
                        color = lcdSubInk,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(lcdSubInk.copy(alpha = 0.22f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                                .background(lcdBarFill),
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            // Authentic Click-Wheel (`White` / `Black` / `U2 Red #DE2029` / `True Dark`)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(wheelFill)
                    .border(1.1.dp, bodyBorder, CircleShape),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 3.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.skip_previous),
                        contentDescription = null,
                        tint = wheelGlyph,
                        modifier = Modifier
                            .size(13.dp)
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.Previous())
                            },
                    )
                    Icon(
                        painter = painterResource(R.drawable.skip_next),
                        contentDescription = null,
                        tint = wheelGlyph,
                        modifier = Modifier
                            .size(13.dp)
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.Next)
                            },
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(centerCapGradient))
                        .border(0.8.dp, bodyBorder.copy(alpha = 0.7f), CircleShape)
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.PlayPause)
                        },
                ) {
                    Icon(
                        painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                        contentDescription = null,
                        tint = if (isBlack || isU2 || isTrueDark) Color.White else Color(0xFF1D2633),
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
    }
}

/**
 * Mochy Amber Vacuum-Tube & Dual VU Meter Deck (`MOCHY_AMBER`):
 * Warm `#120B04` brushed bronze-black chassis, glowing `#FFB020` Nixie readout,
 * and live animated L/R 12-segment amber/red LED VU meters!
 */
@Composable
internal fun MochyAmberNixieMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    progressMs: Long,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val amber = Color(0xFFFFB020)
    val amberPeak = Color(0xFFFF4D2A)
    val chassis = Color(0xFF120B04)
    val shape = RoundedCornerShape(6.dp)
    val sec = (progressMs.coerceAtLeast(0L) / 1000L).toInt()
    val clockStr = "%02d:%02d".format(sec / 60, sec % 60)

    val inf = rememberInfiniteTransition(label = "AmberVu")
    val vuTick by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "VuPhase",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(shape)
            .background(chassis)
            .border(1.2.dp, amber.copy(alpha = 0.58f), shape)
            .drawBehind {
                drawLine(
                    color = amber.copy(alpha = 0.16f),
                    start = Offset(0f, size.height - 1.5.dp.toPx()),
                    end = Offset(size.width, size.height - 1.5.dp.toPx()),
                    strokeWidth = 2.4.dp.toPx(),
                )
                drawLine(
                    color = amber,
                    start = Offset(0f, size.height - 1.5.dp.toPx()),
                    end = Offset(size.width * progressFraction, size.height - 1.5.dp.toPx()),
                    strokeWidth = 2.4.dp.toPx(),
                )
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .border(1.dp, amber.copy(alpha = 0.60f))
                    .clickable(onClick = onMediaAreaClick),
            ) {
                MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = false)
            }

            Spacer(Modifier.width(9.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = clockStr,
                        color = amber,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                    )
                    Text(
                        text = state.title.ifEmpty { "AMBER TUBE DECK" },
                        color = Color(0xFFFFD88A),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(3.dp))
                if (!activeLyricLine.isNullOrBlank()) {
                    Text(
                        text = activeLyricLine,
                        color = amber.copy(alpha = 0.86f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                    ) {
                        val segments = 12
                        val gap = 2.5.dp.toPx()
                        val segW = ((size.width - gap * (segments - 1)) / segments).coerceAtLeast(2f)
                        val levelL = if (isAudible) (0.58f + 0.36f * abs(sin(vuTick * 1.7f))) else 0.12f
                        val levelR = if (isAudible) (0.52f + 0.42f * abs(sin(vuTick * 2.3f + 0.9f))) else 0.12f
                        for (i in 0 until segments) {
                            val thresh = (i + 1).toFloat() / segments
                            val c = if (i >= segments - 2) amberPeak else amber
                            val x = i * (segW + gap)
                            drawRect(
                                color = c.copy(alpha = if (levelL >= thresh) 0.95f else 0.16f),
                                topLeft = Offset(x, 0f),
                                size = Size(segW, 4.dp.toPx()),
                            )
                            drawRect(
                                color = c.copy(alpha = if (levelR >= thresh) 0.95f else 0.16f),
                                topLeft = Offset(x, 5.5.dp.toPx()),
                                size = Size(segW, 4.dp.toPx()),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(32.dp)
                    .background(if (isAudible) amber else Color(0xFF241608))
                    .border(1.dp, amber)
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.PlayPause)
                    }
                    .padding(horizontal = 9.dp),
            ) {
                Icon(
                    painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = if (isAudible) chassis else amber,
                    modifier = Modifier.size(17.dp),
                )
            }

            Spacer(Modifier.width(5.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .background(Color(0xFF241608))
                    .border(1.dp, amber.copy(alpha = 0.7f))
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.Next)
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    tint = amber,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/**
 * Authentic `realidkroo/Mochy-Music` `MixItTheme.kt` DJ Deck Mini-Player (`MOCHY_MIXIT`):
 * `SheetSurface = 0xFF101013`, `DeckBackground = 0xFF15151A`, `CardSurface = 0xFF1B1B21`,
 * `Gold = 0xFFF5D64B` & `SyncAccent = 0xFF7BE3FF` spinning DJ jog platter + `MIX` / `SYNC` pads!
 */
@Composable
internal fun MochyMixItClubMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    spinDeg: Float,
    progressFraction: Float,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val gold = Color(0xFFF5D64B)
    val goldBright = Color(0xFFFFE97D)
    val syncCyan = Color(0xFF7BE3FF)
    val onGold = Color(0xFF13120D)
    val clubShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(clubShape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF101013), Color(0xFF18181F), Color(0xFF121217)),
                ),
            )
            .border(
                width = 1.1.dp,
                brush = Brush.horizontalGradient(listOf(gold.copy(alpha = 0.68f), syncCyan.copy(alpha = 0.45f))),
                shape = clubShape,
            )
            .drawBehind {
                val y = size.height - 1.5.dp.toPx()
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(20.dp.toPx(), y),
                    end = Offset(size.width - 20.dp.toPx(), y),
                    strokeWidth = 2.dp.toPx(),
                )
                if (progressFraction > 0.004f) {
                    val startX = 20.dp.toPx()
                    val endX = startX + (size.width - 40.dp.toPx()) * progressFraction.coerceIn(0f, 1f)
                    drawLine(
                        brush = Brush.horizontalGradient(listOf(gold, syncCyan), startX = startX, endX = endX + 2f),
                        start = Offset(startX, y),
                        end = Offset(endX, y),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onMediaAreaClick)
                    .drawBehind {
                        rotate(if (isAudible) spinDeg * 2.2f else 0f) {
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    listOf(gold, goldBright, syncCyan, Color.Transparent, gold),
                                ),
                                style = Stroke(width = 2.4.dp.toPx()),
                            )
                        }
                    }
                    .padding(4.dp)
                    .clip(CircleShape),
            ) {
                MiniArtworkSlot(
                    coverImageRequest = coverImageRequest,
                    placeholderResId = state.placeholderResId,
                    hideForMorph = false,
                    modifier = Modifier.graphicsLayer {
                        rotationZ = if (isAudible) spinDeg else 0f
                    },
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(gold)
                            .padding(horizontal = 4.5.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = "MIXIT",
                            color = onGold,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                    MarqueeText(
                        text = state.title.ifEmpty { "MixIt DJ Deck" },
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        maxLines = 1,
                        isVisible = true,
                    )
                }
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    color = if (!activeLyricLine.isNullOrBlank()) syncCyan else Color.White.copy(alpha = 0.65f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(6.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Brush.linearGradient(listOf(goldBright, gold)))
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.PlayPause)
                    },
            ) {
                Icon(
                    painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = onGold,
                    modifier = Modifier.size(19.dp),
                )
            }

            Spacer(Modifier.width(5.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1B1B21))
                    .border(1.dp, syncCyan.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.Next)
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    tint = syncCyan,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

// ============================================================================================
// 1:1 `TycamiTech/FlaCore` Soft Porcelain Neumorphic Mini-Player (`lib/presentation/widgets/mini_player.dart`)
// ============================================================================================

/**
 * 1:1 Authentic Port of `TycamiTech/FlaCore` `MiniPlayer` (`mini_player.dart` + `app_theme.dart`):
 * - `66.dp` `#FFFFFF` convex Soft Porcelain Neumorphic card (`22.dp` radius, dual diffused
 *   white `-6,-6` & `#1F7A859E` `+6,+6` shadows + `#99FFFFFF` specular rim)
 * - `46.dp` `#14171E` 12-second rotating grooved vinyl disc with `#22FFFFFF` groove ring,
 *   `26.dp` circular album cover center label, and `5.dp` `#0F1218` center spindle hole
 * - `14.5.sp` Bold `#1E232E` title + `12.sp` Medium `#6B7385` artist / synced lyric
 * - `38.dp` Play/Pause & `36.dp` Skip Next white convex neumorphic circular buttons
 * - Bottom `2.dp` slim progress bar (`#E5E9F0` track + `#7E8695` fill) clipped inside `22.dp`!
 */
@Composable
internal fun FlaCoreNeumorphicMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val cardShape = RoundedCornerShape(22.dp)
    val charcoal = Color(0xFF1E232E)
    val slate = Color(0xFF6B7385)

    // Exact 12-second linear vinyl rotation (`Duration(seconds: 12)` in `mini_player.dart`)
    val spinDeg = if (isAudible) {
        val spinTransition = rememberInfiniteTransition(label = "flacore_vinyl_spin")
        spinTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "flacore_vinyl_deg",
        ).value
    } else {
        0f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
            .drawBehind {
                val cr = CornerRadius(22.dp.toPx(), 22.dp.toPx())
                // Bottom-right cool slate neumorphic drop shadow (`+4,+6` `#1F7A859E`)
                drawRoundRect(
                    color = Color(0x227A859E),
                    topLeft = Offset(3.dp.toPx(), 4.dp.toPx()),
                    size = size,
                    cornerRadius = cr,
                )
                // Top-left porcelain white highlight (`-3,-3` `#E6FFFFFF`)
                drawRoundRect(
                    color = Color(0xE6FFFFFF),
                    topLeft = Offset((-2).dp.toPx(), (-2.5).dp.toPx()),
                    size = size,
                    cornerRadius = cr,
                )
            }
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFF6F9FD)),
                ),
            )
            .border(width = 1.dp, color = Color(0x307A859E), shape = cardShape),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 12.dp, bottom = 2.dp),
        ) {
            // 46dp Rotating Grooved Vinyl Disc (`#14171E`, `#22FFFFFF` groove, `26.dp` cover, `5.dp` spindle)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .graphicsLayer { rotationZ = spinDeg }
                    .clip(CircleShape)
                    .background(Color(0xFF14171E))
                    .border(width = 0.8.dp, color = Color(0x337A859E), shape = CircleShape)
                    .drawBehind {
                        // Concentric micro-grooves + diagonal vinyl sheen (`mini_player.dart`)
                        drawCircle(
                            color = Color(0x22FFFFFF),
                            radius = size.minDimension * 0.41f,
                            style = Stroke(width = 1.dp.toPx()),
                        )
                        drawCircle(
                            color = Color(0x16FFFFFF),
                            radius = size.minDimension * 0.34f,
                            style = Stroke(width = 0.8.dp.toPx()),
                        )
                    }
                    .clickable(onClick = onMediaAreaClick),
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape),
                ) {
                    MiniArtworkSlot(
                        coverImageRequest = coverImageRequest,
                        placeholderResId = state.placeholderResId,
                        hideForMorph = false,
                    )
                }
                // 5dp center spindle hole (`#0F1218`)
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0F1218))
                        .border(0.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                MarqueeText(
                    text = state.title.ifEmpty { "Noctyra Music" },
                    style = TextStyle(
                        color = charcoal,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                    ),
                    maxLines = 1,
                    isVisible = true,
                )
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    color = if (!activeLyricLine.isNullOrBlank()) charcoal.copy(alpha = 0.85f) else slate,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(8.dp))

            // 38dp Play/Pause convex porcelain circle
            FlaCoreConvexCircleButton(
                sizeDp = 38,
                iconRes = if (isAudible) R.drawable.pause else R.drawable.play,
                iconSizeDp = 19,
                tint = charcoal,
                onClick = {
                    haptics.click()
                    onAction(PlayerAction.PlayPause)
                },
            )

            Spacer(Modifier.width(8.dp))

            // 36dp Skip Next convex porcelain circle
            FlaCoreConvexCircleButton(
                sizeDp = 36,
                iconRes = R.drawable.skip_next,
                iconSizeDp = 18,
                tint = charcoal,
                onClick = {
                    haptics.click()
                    onAction(PlayerAction.Next)
                },
            )
        }

        // Bottom 2.dp slim progress bar (`#E5E9F0` track + `#7E8695` fill)
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(2.dp)
                .background(Color(0xFFE5E9F0)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                    .background(Color(0xFF7E8695)),
            )
        }
    }
}

@Composable
private fun FlaCoreConvexCircleButton(
    sizeDp: Int,
    iconRes: Int,
    iconSizeDp: Int,
    tint: Color,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "flacore_btn_scale",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(sizeDp.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                if (!pressed) {
                    drawCircle(
                        color = Color(0x247A859E),
                        radius = size.minDimension * 0.50f,
                        center = Offset(center.x + 1.5.dp.toPx(), center.y + 2.dp.toPx()),
                    )
                }
            }
            .clip(CircleShape)
            .background(
                if (pressed) Color(0xFFEAEFF7) else Color(0xFFFFFFFF),
            )
            .border(width = 0.8.dp, color = Color(0x2E7A859E), shape = CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSizeDp.dp),
        )
    }
}

// ============================================================================================
// 1:1 `LUC4N3X/Levyra-deepsound` MiniPlayerStudio (`MiniPlayerStyles.kt`: SuperExpressive & Connected)
// ============================================================================================

private val LevyraCookie12Shape = GenericShape { size, _ ->
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val baseR = minOf(cx, cy)
    val steps = 120
    for (s in 0..steps) {
        val theta = (s.toFloat() / steps.toFloat()) * (2f * PI.toFloat())
        val r = baseR * (0.90f + 0.10f * cos(12f * theta))
        val px = cx + r * cos(theta)
        val py = cy + r * sin(theta)
        if (s == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
}

/**
 * 1:1 Authentic Port of `LUC4N3X/Levyra-deepsound` `MiniPlayerStyle.SuperExpressive` (`MiniPlayerStyles.kt`):
 * - Spring-morphing outer corner (`32.dp` stadium pill when playing ↔ `22.dp` squircle when paused)
 * - 12-lobed Material 3 Expressive Cookie scalloped spinning cover (`18s` per revolution)
 * - Dynamic spring-morphing Play/Pause button (`CircleShape` playing ↔ `14.dp` squircle paused)
 * - Animated sinusoidal Wavy progress bar along the bottom edge!
 */
@Composable
internal fun LevyraExpressiveMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    accentColor: Color,
    progressFraction: Float,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val scheme = MaterialTheme.colorScheme
    val accent = if (scheme.primary.luminance() > 0.04f) scheme.primary else accentColor

    val outerCorner by animateDpAsState(
        targetValue = if (isAudible) 32.dp else 22.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "levyra_expressive_corner",
    )
    val playBtnCorner by animateDpAsState(
        targetValue = if (isAudible) 20.dp else 13.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "levyra_play_corner",
    )

    val infinite = rememberInfiniteTransition(label = "levyra_expressive_wave")
    val cookieRot = if (isAudible) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "levyra_cookie_rot",
        ).value
    } else {
        0f
    }
    val wavePhase = if (isAudible) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1_600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "levyra_wave_phase",
        ).value
    } else {
        0f
    }

    val shape = RoundedCornerShape(outerCorner)
    val wavePath = remember { Path() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        scheme.surfaceContainerHigh.copy(alpha = 0.94f),
                        lerp(scheme.surfaceContainer, accent, 0.14f).copy(alpha = 0.94f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.42f), Color.White.copy(alpha = 0.10f)),
                ),
                shape = shape,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 12.dp, bottom = 5.dp),
        ) {
            // 12-lobed Cookie scalloped spinning cover (`MiniPlayerStyle.SuperExpressive`)
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .graphicsLayer { rotationZ = cookieRot }
                    .clip(LevyraCookie12Shape)
                    .border(1.dp, accent.copy(alpha = 0.55f), LevyraCookie12Shape)
                    .clickable(onClick = onMediaAreaClick),
            ) {
                MiniArtworkSlot(
                    coverImageRequest = coverImageRequest,
                    placeholderResId = state.placeholderResId,
                    hideForMorph = false,
                )
            }

            Spacer(Modifier.width(11.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                MarqueeText(
                    text = state.title.ifEmpty { "Levyra Studio" },
                    style = TextStyle(
                        color = scheme.onSurface,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    isVisible = true,
                )
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    color = if (!activeLyricLine.isNullOrBlank()) accent else scheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(8.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(playBtnCorner))
                    .background(accent)
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.PlayPause)
                    },
            ) {
                Icon(
                    painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = if (accent.luminance() > 0.52f) Color(0xFF0E1015) else Color.White,
                    modifier = Modifier.size(19.dp),
                )
            }

            Spacer(Modifier.width(6.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(scheme.onSurface.copy(alpha = 0.08f))
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.Next)
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    tint = scheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // Sinusoidal Wavy Progress Bar (`MiniPlayerStyles.kt` `WavyMiniProgress`)
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(8.dp),
        ) {
            val midY = size.height * 0.5f
            val frac = progressFraction.coerceIn(0f, 1f)
            val activeEndX = size.width * frac
            val amp = if (isAudible) 2.1.dp.toPx() else 0.7.dp.toPx()
            val wavelength = 18.dp.toPx().coerceAtLeast(8f)

            if (activeEndX > 2f) {
                wavePath.reset()
                var x = 0f
                var first = true
                while (x <= activeEndX) {
                    val y = midY + sin((x / wavelength) * (2f * PI.toFloat()) - wavePhase) * amp
                    if (first) {
                        wavePath.moveTo(x, y)
                        first = false
                    } else {
                        wavePath.lineTo(x, y)
                    }
                    x += 3f
                }
                drawPath(
                    path = wavePath,
                    color = accent,
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            if (activeEndX < size.width) {
                drawLine(
                    color = scheme.onSurface.copy(alpha = 0.16f),
                    start = Offset(activeEndX, midY),
                    end = Offset(size.width, midY),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

/**
 * 1:1 Authentic Port of `LUC4N3X/Levyra-deepsound` `MiniPlayerStyle.Connected` (`MiniPlayerStyles.kt` +
 * `LevyraMiniPlayerStudio.kt`):
 * - Dual-Island Connected Bridge: Left Track Info Island (`28dp` outer, `10dp` inner seam) +
 *   animated elastic seam gap (`4.dp` playing ↔ `8.dp` paused) + Right Controls Island (`10dp` inner, `28dp` outer)
 * - Diagonal `liquidCapsuleRim` specular border across both islands!
 */
@Composable
internal fun LevyraConnectedMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    accentColor: Color,
    progressFraction: Float,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val scheme = MaterialTheme.colorScheme
    val accent = if (scheme.primary.luminance() > 0.04f) scheme.primary else accentColor

    val bridgeGap by animateDpAsState(
        targetValue = if (isAudible) 4.dp else 8.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "levyra_connected_gap",
    )

    val leftShape = RoundedCornerShape(
        topStart = 28.dp,
        bottomStart = 28.dp,
        topEnd = 10.dp,
        bottomEnd = 10.dp,
    )
    val rightShape = RoundedCornerShape(
        topStart = 10.dp,
        bottomStart = 10.dp,
        topEnd = 28.dp,
        bottomEnd = 28.dp,
    )
    val rimBrush = Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = 0.22f),
            accent.copy(alpha = 0.36f),
            Color.White.copy(alpha = 0.06f),
        ),
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
    ) {
        // Left Island: Track Info + Slim Progress Accent
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(leftShape)
                .background(scheme.surfaceContainerHigh.copy(alpha = 0.92f))
                .border(1.dp, rimBrush, leftShape)
                .drawBehind {
                    val y = size.height - 1.5.dp.toPx()
                    val startX = 20.dp.toPx()
                    val usable = (size.width - 30.dp.toPx()).coerceAtLeast(0f)
                    drawLine(
                        color = scheme.onSurface.copy(alpha = 0.12f),
                        start = Offset(startX, y),
                        end = Offset(startX + usable, y),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    if (progressFraction > 0.004f) {
                        drawLine(
                            color = accent,
                            start = Offset(startX, y),
                            end = Offset(startX + usable * progressFraction.coerceIn(0f, 1f), y),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 8.dp, end = 12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .border(0.8.dp, accent.copy(alpha = 0.40f), CircleShape)
                        .clickable(onClick = onMediaAreaClick),
                ) {
                    MiniArtworkSlot(
                        coverImageRequest = coverImageRequest,
                        placeholderResId = state.placeholderResId,
                        hideForMorph = false,
                    )
                }

                Spacer(Modifier.width(10.dp))

                Column(
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .then(swipeGestureModifier)
                        .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onMediaAreaClick,
                        ),
                ) {
                    MarqueeText(
                        text = state.title.ifEmpty { "Levyra Connected" },
                        style = TextStyle(
                            color = scheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        maxLines = 1,
                        isVisible = true,
                    )
                    Text(
                        text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                        color = if (!activeLyricLine.isNullOrBlank()) accent else scheme.onSurfaceVariant,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(Modifier.width(bridgeGap))

        // Right Island: Connected Transport Controls Pod
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxHeight()
                .clip(rightShape)
                .background(lerp(scheme.surfaceContainerHigh, accent, 0.16f).copy(alpha = 0.94f))
                .border(1.dp, rimBrush, rightShape)
                .padding(start = 10.dp, end = 12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent)
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.PlayPause)
                    },
            ) {
                Icon(
                    painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = if (accent.luminance() > 0.52f) Color(0xFF0E1015) else Color.White,
                    modifier = Modifier.size(19.dp),
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.Next)
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    tint = scheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
