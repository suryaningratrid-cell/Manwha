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
import androidx.compose.ui.graphics.luminance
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
    followTheme: Boolean = false,
): MiniPlayerDesignStyle {
    if (followTheme || designStyle == MiniPlayerDesignStyle.AUTO_THEME) {
        return when (themePreset) {
            AppThemePreset.MELO -> MiniPlayerDesignStyle.MELO_BAR
            AppThemePreset.MOCHY_IPOD -> MiniPlayerDesignStyle.MOCHY_IPOD
            AppThemePreset.MOCHY_AMBER -> MiniPlayerDesignStyle.MOCHY_AMBER
            AppThemePreset.MOCHY_MIXIT -> MiniPlayerDesignStyle.MOCHY_MIXIT
            AppThemePreset.MOCHY_TERMINAL -> MiniPlayerDesignStyle.MOCHY_TERMINAL
            AppThemePreset.MOCHY_OUTLINE -> MiniPlayerDesignStyle.MOCHY_OUTLINE
            AppThemePreset.MOCHY,
            AppThemePreset.MOCHY_BLUSH,
            AppThemePreset.MOCHY_PAPER,
            -> MiniPlayerDesignStyle.NOCTYRA_CAPSULE
            AppThemePreset.ZYX_AURORA,
            AppThemePreset.ZYX_METEOR,
            AppThemePreset.ZYX_SMOKE,
            AppThemePreset.ZYX_SAKURA,
            AppThemePreset.ZYX_FOREST,
            -> MiniPlayerDesignStyle.LIQUID_GLASS
            AppThemePreset.ZYX_POP -> MiniPlayerDesignStyle.MOCHY_BUBBLE
            AppThemePreset.BITCHORD -> MiniPlayerDesignStyle.AURIS_SLIM
            AppThemePreset.NOCTYRA,
            AppThemePreset.DYNAMIC,
            -> MiniPlayerDesignStyle.NOCTYRA_CAPSULE
        }
    }
    return when (designStyle) {
        MiniPlayerDesignStyle.COMPACT_GLASS -> MiniPlayerDesignStyle.LIQUID_GLASS
        else -> designStyle
    }
}

internal fun resolveMiniPlayerCornerDp(
    effectiveStyle: MiniPlayerDesignStyle,
    themePreset: AppThemePreset = AppThemePreset.NOCTYRA,
): androidx.compose.ui.unit.Dp =
    when {
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_TERMINAL -> 0.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_AMBER -> 6.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_OUTLINE -> 10.dp
        effectiveStyle == MiniPlayerDesignStyle.MELO_BAR -> 16.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_IPOD -> 16.dp
        effectiveStyle == MiniPlayerDesignStyle.CLASSIC -> 12.dp
        effectiveStyle == MiniPlayerDesignStyle.AURIS_SLIM -> 16.dp
        effectiveStyle == MiniPlayerDesignStyle.LIQUID_GLASS -> 32.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_MIXIT -> 28.dp
        effectiveStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE && themePreset.isZyxPopLook -> 14.dp
        effectiveStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE && themePreset.isMeloLook -> 14.dp
        effectiveStyle == MiniPlayerDesignStyle.NOCTYRA_CAPSULE -> 22.dp
        effectiveStyle == MiniPlayerDesignStyle.VALEN_GLASS -> 24.dp
        effectiveStyle == MiniPlayerDesignStyle.COMPACT_GLASS -> 28.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_BUBBLE ||
            effectiveStyle == MiniPlayerDesignStyle.AETHER_LIQUID -> 34.dp
        effectiveStyle == MiniPlayerDesignStyle.NZIK_DOCK ||
            effectiveStyle == MiniPlayerDesignStyle.NOMATUNE_PALETTE -> 26.dp
        else -> 22.dp
    }

@Composable
internal fun rememberMiniHazeStyle(
    pureBlack: Boolean,
    blurRadius: Float,
    gradientColor: Int = 0,
): HazeBlurStyle {
    val themePreset = LocalAppThemePreset.current
    val (designStyle) = rememberEnumPreference(
        MiniPlayerDesignStyleKey,
        defaultValue = MiniPlayerDesignStyle.AUTO_THEME,
    )
    val (followTheme) = rememberPreference(
        moe.rukamori.archivetune.constants.MiniPlayerFollowThemeKey,
        defaultValue = true,
    )
    val (liquidBlurDp) = rememberPreference(
        moe.rukamori.archivetune.constants.LiquidGlassFrostBlurKey,
        defaultValue = 6f,
    )
    val effectiveStyle = resolveEffectiveMiniPlayerStyle(designStyle, themePreset, followTheme)
    val isLightSurface = MaterialTheme.colorScheme.surface.luminance() > 0.55f

    val effectiveBlurDp = when (effectiveStyle) {
        MiniPlayerDesignStyle.LIQUID_GLASS -> liquidBlurDp.coerceIn(0f, 24f)
        MiniPlayerDesignStyle.MELO_BAR -> 18f
        else -> blurRadius
    }

    val (tintColor, fixedTintAlpha, fallbackBg, noise) = remember(
        pureBlack,
        gradientColor,
        effectiveStyle,
        themePreset,
        isLightSurface,
    ) {
        when {
            pureBlack || effectiveStyle == MiniPlayerDesignStyle.MOCHY_TERMINAL || effectiveStyle == MiniPlayerDesignStyle.MOCHY_OUTLINE ->
                QuadHazeSpec(Color.Black, 0.94f, Color.Black, 0f)
            effectiveStyle == MiniPlayerDesignStyle.LIQUID_GLASS -> {
                val base = if (isLightSurface) Color.White else Color(0xFF0E121B)
                QuadHazeSpec(base, 0.14f, base.copy(alpha = 0.24f), 0.01f)
            }
            effectiveStyle == MiniPlayerDesignStyle.MOCHY_IPOD ->
                QuadHazeSpec(Color(0xFFD9DEE5), 0.94f, Color(0xFFD9DEE5), 0.02f)
            effectiveStyle == MiniPlayerDesignStyle.MOCHY_AMBER ->
                QuadHazeSpec(Color(0xFF120B04), 0.95f, Color(0xFF120B04), 0.02f)
            effectiveStyle == MiniPlayerDesignStyle.MOCHY_MIXIT ->
                QuadHazeSpec(Color(0xFF110A1E), 0.88f, Color(0xFF110A1E), 0.02f)
            effectiveStyle == MiniPlayerDesignStyle.MELO_BAR -> {
                val meloBg = if (isLightSurface) Color(0xFFF2F2F7) else Color(0xFF161618)
                QuadHazeSpec(meloBg, 0.72f, meloBg, 0.015f)
            }
            themePreset == AppThemePreset.MOCHY_BLUSH ->
                QuadHazeSpec(Color(0xFFFDF0F5), 0.90f, Color(0xFFFDF0F5), 0.02f)
            themePreset == AppThemePreset.MOCHY_PAPER ->
                QuadHazeSpec(Color(0xFFF5F1E8), 0.92f, Color(0xFFF5F1E8), 0.02f)
            else -> {
                val mochyChrome = if (isLightSurface) Color(0xFFF2F2F6) else Color(0xFF131313)
                val tinted = if (gradientColor != 0 && !isLightSurface) {
                    val hsl = FloatArray(3)
                    androidx.core.graphics.ColorUtils.colorToHSL(gradientColor, hsl)
                    hsl[1] = (hsl[1] * 0.9f).coerceAtMost(0.62f)
                    hsl[2] = (hsl[2] * 0.5f).coerceIn(0.09f, 0.26f)
                    val darkenedCover = Color(androidx.core.graphics.ColorUtils.HSLToColor(hsl))
                    androidx.compose.ui.graphics.lerp(mochyChrome, darkenedCover, 0.34f)
                } else {
                    mochyChrome
                }
                QuadHazeSpec(tinted, 0.78f, mochyChrome, 0.035f)
            }
        }
    }

    return remember(tintColor, fixedTintAlpha, fallbackBg, effectiveBlurDp, noise) {
        val tintEffect = HazeColorEffect.tint(tintColor.copy(alpha = fixedTintAlpha))
        HazeBlurStyle {
            backgroundColor(fallbackBg)
            colorEffects(listOf(tintEffect))
            fallbackColorEffect(tintEffect)
            blurRadius(effectiveBlurDp.dp)
            noiseFactor(noise)
        }
    }
}

private data class QuadHazeSpec(
    val tintColor: Color,
    val tintAlpha: Float,
    val fallbackBg: Color,
    val noise: Float,
)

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
        defaultValue = MiniPlayerDesignStyle.AUTO_THEME,
    )
    val (followTheme) = rememberPreference(
        moe.rukamori.archivetune.constants.MiniPlayerFollowThemeKey,
        defaultValue = true,
    )
    val themePreset = LocalAppThemePreset.current
    val effectiveStyle = resolveEffectiveMiniPlayerStyle(designStyle, themePreset, followTheme)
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
        defaultValue = MiniPlayerDesignStyle.AUTO_THEME,
    )
    val (followTheme) = rememberPreference(
        moe.rukamori.archivetune.constants.MiniPlayerFollowThemeKey,
        defaultValue = true,
    )
    val themePreset = LocalAppThemePreset.current
    val effectiveStyle = resolveEffectiveMiniPlayerStyle(designStyle, themePreset, followTheme)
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
