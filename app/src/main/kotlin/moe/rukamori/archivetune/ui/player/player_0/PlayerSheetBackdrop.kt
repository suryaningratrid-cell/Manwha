/*
 * YumaPlayer (2026) | Original work by MuwMix
 * https://github.com/MuwMx/YumaPlayer
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.ui.player.player_0

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.composed
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.BlurNavBarKey
import moe.rukamori.archivetune.constants.DisableBlurKey
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyle
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyleKey
import moe.rukamori.archivetune.ui.settings.SettingsDimensions
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

internal fun resolveEffectiveMiniPlayerStyle(
    designStyle: MiniPlayerDesignStyle,
    themePreset: AppThemePreset,
): MiniPlayerDesignStyle =
    if (designStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE) {
        when {
            themePreset.isTerminalLook -> MiniPlayerDesignStyle.MOCHY_TERMINAL
            themePreset.isPureOutlineLook -> MiniPlayerDesignStyle.MOCHY_OUTLINE
            else -> designStyle
        }
    } else {
        designStyle
    }

internal fun resolveMiniPlayerCornerDp(
    effectiveStyle: MiniPlayerDesignStyle,
    themePreset: AppThemePreset = AppThemePreset.NOCTYRA,
): androidx.compose.ui.unit.Dp =
    when {
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_TERMINAL -> 0.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_OUTLINE -> 10.dp
        effectiveStyle == MiniPlayerDesignStyle.CLASSIC -> 12.dp
        effectiveStyle == MiniPlayerDesignStyle.AURIS_SLIM -> 16.dp
        effectiveStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE && themePreset.isZyxPopLook -> 14.dp
        effectiveStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE && themePreset.isMeloLook -> 12.dp
        effectiveStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE -> 20.dp
        effectiveStyle == MiniPlayerDesignStyle.VALEN_GLASS -> 22.dp
        effectiveStyle == MiniPlayerDesignStyle.COMPACT_GLASS -> 22.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_BUBBLE,
        effectiveStyle == MiniPlayerDesignStyle.AETHER_LIQUID,
        -> 34.dp
        effectiveStyle == MiniPlayerDesignStyle.NZIK_DOCK,
        effectiveStyle == MiniPlayerDesignStyle.NOMATUNE_PALETTE,
        -> 26.dp
        else -> 20.dp
    }

@Composable
internal fun rememberMiniHazeStyle(
    pureBlack: Boolean,
    blurRadius: Float,
    gradientColor: Int = 0,
): HazeBlurStyle {
    // Mochy FrostedChromeGlass: #131313 at 78% mixed with darkened cover wash
    val mochyChrome = Color(0xFF131313)
    val tintColor = remember(pureBlack, gradientColor) {
        if (pureBlack) {
            Color.Black
        } else if (gradientColor != 0) {
            val hsl = FloatArray(3)
            androidx.core.graphics.ColorUtils.colorToHSL(gradientColor, hsl)
            hsl[1] = (hsl[1] * 0.9f).coerceAtMost(0.62f)
            hsl[2] = (hsl[2] * 0.5f).coerceIn(0.09f, 0.26f)
            val darkenedCover = Color(androidx.core.graphics.ColorUtils.HSLToColor(hsl))
            androidx.compose.ui.graphics.lerp(mochyChrome, darkenedCover, 0.34f)
        } else {
            mochyChrome
        }
    }
    val fixedTintAlpha = if (pureBlack) 0.92f else 0.78f

    return remember(tintColor, blurRadius, pureBlack) {
        val tintEffect = HazeColorEffect.tint(tintColor.copy(alpha = fixedTintAlpha))
        HazeBlurStyle {
            backgroundColor(if (pureBlack) Color.Black else mochyChrome)
            colorEffects(listOf(tintEffect))
            fallbackColorEffect(tintEffect)
            blurRadius(blurRadius.dp)
            noiseFactor(0.035f)
        }
    }
}

@Composable
internal fun rememberBackgroundGradient(gradientColor: Int): Brush {
    val defaultContainer = MaterialTheme.colorScheme.surfaceContainer
    val color = remember(gradientColor, defaultContainer) {
        if (gradientColor != 0) Color(gradientColor) else defaultContainer
    }

    return remember(color) {
        Brush.verticalGradient(
            colors = listOf(color, color)
        )
    }
}

@OptIn(ExperimentalHazeApi::class)
internal fun Modifier.playerSheetBackdrop(
    hazeState: HazeState?,
    hazeStyle: HazeBlurStyle,
    backgroundBrush: Brush,
    pureBlack: Boolean = false,
    blurNavBar: Boolean? = null,
    expansionFractionProvider: () -> Float = { 0f },
): Modifier = this.composed {
    val (blurNavBarPref) = rememberPreference(BlurNavBarKey, defaultValue = true)
    val (disableBlur) = rememberPreference(DisableBlurKey, defaultValue = false)
    val effectiveBlurNavBar = blurNavBar ?: blurNavBarPref

    val baseBackground = if (pureBlack) {
        Modifier.background(Color.Black)
    } else {
        Modifier.background(backgroundBrush)
    }

    if (hazeState != null && !pureBlack && effectiveBlurNavBar && !disableBlur) {
        val currentProvider by rememberUpdatedState(expansionFractionProvider)
        val isBlurEnabled by remember {
            derivedStateOf { currentProvider() < 0.99f }
        }
        val dynamicStyle = remember(hazeStyle, isBlurEnabled) {
            hazeStyle.then {
                blurEnabled(isBlurEnabled)
            }
        }
        if (isBlurEnabled) {
            Modifier.hazeBlur(
                input = HazeInput.Sources(hazeState),
                style = dynamicStyle,
                performanceMode = HazePerformanceMode.Fixed(SettingsDimensions.HazeQualityFraction),
            )
        } else {
            baseBackground
        }
    } else {
        baseBackground
    }
}

internal fun Modifier.playerSheetGlassBorder(
    expansionFractionProvider: () -> Float,
    density: Density,
): Modifier = this.composed {
    val (designStyle) = rememberEnumPreference(
        MiniPlayerDesignStyleKey,
        defaultValue = MiniPlayerDesignStyle.NOCTYRA_CAPSULE,
    )
    val themePreset = LocalAppThemePreset.current
    val effectiveStyle = resolveEffectiveMiniPlayerStyle(designStyle, themePreset)
    val collapsedCornerDp = resolveMiniPlayerCornerDp(effectiveStyle, themePreset)

    this.drawWithCache {
        val strokeWidthPx = SettingsDimensions.GlassBorderThickness.toPx()
        val halfStroke = strokeWidthPx / 2f
        val borderBrush = Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = SettingsDimensions.GlassBorderTopAlpha),
            1.0f to Color.Black.copy(alpha = SettingsDimensions.GlassBorderBottomAlpha)
        )

        onDrawWithContent {
            val fraction = expansionFractionProvider()
            drawContent()

            // All Noctyra/Mochy/Valen mini-player styles draw their own bespoke rim when collapsed,
            // so only fade in the sheet transition border mid-drag (`0.08f..0.99f`).
            if (fraction in 0.08f..SettingsDimensions.FullyExpandedThreshold) {
                val borderFade = (1f - (fraction / SettingsDimensions.ExpansionThresholdFraction)).coerceIn(0f, 1f)
                if (borderFade > 0f) {
                    val radiusPx = with(density) {
                        androidx.compose.ui.unit.lerp(collapsedCornerDp, 0.dp, fraction.coerceIn(0f, 1f)).toPx()
                    }
                    drawRoundRect(
                        brush = borderBrush,
                        alpha = borderFade * 0.55f,
                        topLeft = Offset(halfStroke, halfStroke),
                        size = Size(size.width - strokeWidthPx, size.height - strokeWidthPx),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        style = Stroke(width = strokeWidthPx)
                    )
                }
            }
        }
    }
}

internal fun miniPlayerCollapsedCornerDp(style: MiniPlayerDesignStyle): androidx.compose.ui.unit.Dp =
    resolveMiniPlayerCornerDp(style, AppThemePreset.NOCTYRA)

@Composable
internal fun rememberPlayerSheetPillShape(
    density: Density,
    expansionFraction: Animatable<Float, *>,
    isDocked: Boolean = true,
): Shape {
    val (designStyle) = rememberEnumPreference(
        MiniPlayerDesignStyleKey,
        defaultValue = MiniPlayerDesignStyle.NOCTYRA_CAPSULE,
    )
    val themePreset = LocalAppThemePreset.current
    val effectiveStyle = resolveEffectiveMiniPlayerStyle(designStyle, themePreset)
    val collapsedCornerDp = resolveMiniPlayerCornerDp(effectiveStyle, themePreset)
    return remember(density, isDocked, collapsedCornerDp) {
        object : Shape {
            override fun createOutline(
                size: Size,
                layoutDirection: LayoutDirection,
                density: Density
            ): Outline {
                if (size.width <= 0f || size.height <= 0f) return Outline.Rectangle(Rect.Zero)
                val fraction = expansionFraction.value
                if (fraction >= 0.99f) return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
                val radiusPx = with(density) {
                    androidx.compose.ui.unit.lerp(collapsedCornerDp, 0.dp, fraction.coerceIn(0f, 1f)).toPx()
                }
                if (radiusPx <= 0.5f) {
                    return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
                }
                val corner = CornerRadius(radiusPx, radiusPx)
                return Outline.Rounded(
                    RoundRect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = size.height,
                        topLeftCornerRadius = corner,
                        topRightCornerRadius = corner,
                        bottomRightCornerRadius = corner,
                        bottomLeftCornerRadius = corner
                    )
                )
            }
        }
    }
}
