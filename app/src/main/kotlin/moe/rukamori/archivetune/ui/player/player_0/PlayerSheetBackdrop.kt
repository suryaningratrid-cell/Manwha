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
    if (!followTheme && designStyle != MiniPlayerDesignStyle.AUTO_THEME) {
        return when (designStyle) {
            MiniPlayerDesignStyle.COMPACT_GLASS -> MiniPlayerDesignStyle.LIQUID_GLASS
            else -> designStyle
        }
    }
    return when (themePreset) {
        AppThemePreset.CHORDPLAY_MELO_FUSION,
        AppThemePreset.CHORDPLAY_FROST,
        AppThemePreset.CHORDPLAY_SUNSET_AMBER,
        AppThemePreset.CHORDPLAY_EMERALD_NOIR,
        AppThemePreset.CHORDPLAY_MONOCHROME,
        AppThemePreset.MELO_NEO_BRUTAL_PAPER,
        AppThemePreset.MELO_NEO_BRUTAL_NIGHT,
        AppThemePreset.AURIS_LOSSLESS_INK,
        AppThemePreset.CONVX_HALLOWEEN,
        AppThemePreset.CONVX_CHRISTMAS,
        AppThemePreset.CONVX_NEW_YEAR,
        AppThemePreset.CONVX_DIWALI,
        AppThemePreset.CONVX_HOLI,
        AppThemePreset.CONVX_LUNAR_LANTERN,
        AppThemePreset.CONVX_EID_CRESCENT,
        -> MiniPlayerDesignStyle.CHORDPLAY_MELO_FUSION
        AppThemePreset.VINYL_CLASSIC_33,
        AppThemePreset.VINYL_SL1200_CLUB,
        AppThemePreset.VINYL_WALNUT_TUBE,
        AppThemePreset.VINYL_JACKET_SLEEVE,
        AppThemePreset.VINYL_CRYSTAL_ACRYLIC,
        AppThemePreset.VINYL_GOLD_MASTER,
        AppThemePreset.VINYL_CYBER_SYNTH,
        -> MiniPlayerDesignStyle.VINYL_TURNTABLE_DOCK
        AppThemePreset.CONVX_CUPERTINO_GLASS,
        AppThemePreset.AUDIOMIX_IN_FRAME_GLASS,
        -> MiniPlayerDesignStyle.LIQUID_GLASS
        AppThemePreset.AUDIOMIX_CLUB_NEON,
        AppThemePreset.AUDIOMIX_SYNTHWAVE_84,
        AppThemePreset.AUDIOMIX_ACID_RAVE,
        -> MiniPlayerDesignStyle.MOCHY_MIXIT
        AppThemePreset.AUDIOMIX_ANALOG_VU,
        AppThemePreset.AUDIOMIX_CINEMATIC_GOLD,
        -> MiniPlayerDesignStyle.MOCHY_AMBER
        AppThemePreset.AUDIOMIX_STUDIO_DARK,
        AppThemePreset.AUDIOMIX_STUDIO_LIGHT,
        -> MiniPlayerDesignStyle.AURIS_SLIM
        AppThemePreset.LIQUID_GLASS,
        AppThemePreset.LIQUID_GLASS_PEARL,
        -> MiniPlayerDesignStyle.LIQUID_GLASS
        AppThemePreset.MELO,
        AppThemePreset.MELO_DAYLIGHT,
        AppThemePreset.MELO_FROST,
        -> MiniPlayerDesignStyle.MELO_BAR
        AppThemePreset.MOCHY,
        AppThemePreset.MOCHY_APPLE_DARK,
        AppThemePreset.MOCHY_BLUSH,
        -> MiniPlayerDesignStyle.MOCHY_FLAGSHIP
        AppThemePreset.MOCHY_IPOD,
        AppThemePreset.MOCHY_IPOD_BLACK,
        AppThemePreset.MOCHY_IPOD_U2,
        AppThemePreset.MOCHY_IPOD_DARK,
        -> MiniPlayerDesignStyle.MOCHY_IPOD
        AppThemePreset.MOCHY_AMBER -> MiniPlayerDesignStyle.MOCHY_AMBER
        AppThemePreset.MOCHY_MIXIT -> MiniPlayerDesignStyle.MOCHY_MIXIT
        AppThemePreset.MOCHY_BEDSIDE -> MiniPlayerDesignStyle.MOCHY_BEDSIDE
        AppThemePreset.MOCHY_PAPER -> MiniPlayerDesignStyle.MOCHY_PAPER
        AppThemePreset.MOCHY_TERMINAL -> MiniPlayerDesignStyle.MOCHY_TERMINAL
        AppThemePreset.MOCHY_OUTLINE -> MiniPlayerDesignStyle.MOCHY_OUTLINE
        AppThemePreset.FLACORE_PORCELAIN -> MiniPlayerDesignStyle.FLACORE_NEUMORPHIC
        AppThemePreset.LEVYRA_AURA,
        AppThemePreset.LEVYRA_PRISM,
        AppThemePreset.LEVYRA_NEON_CYAN,
        -> MiniPlayerDesignStyle.LEVYRA_EXPRESSIVE
        AppThemePreset.LEVYRA_ATELIER,
        AppThemePreset.LEVYRA_NOCTURNE,
        -> MiniPlayerDesignStyle.LEVYRA_CONNECTED
        AppThemePreset.ZYX_AURORA,
        AppThemePreset.ZYX_METEOR,
        AppThemePreset.ZYX_STARRY,
        AppThemePreset.ZYX_SMOKE,
        AppThemePreset.ZYX_SAKURA,
        AppThemePreset.ZYX_FOREST,
        AppThemePreset.ZYX_OCEAN,
        AppThemePreset.ZYX_LATTE,
        AppThemePreset.ZYX_SNOW,
        -> MiniPlayerDesignStyle.LIQUID_GLASS
        AppThemePreset.ZYX_POP -> MiniPlayerDesignStyle.MOCHY_BUBBLE
        AppThemePreset.BITCHORD -> MiniPlayerDesignStyle.AURIS_SLIM
        AppThemePreset.NOCTYRA,
        AppThemePreset.DYNAMIC,
        -> MiniPlayerDesignStyle.CHORDPLAY_MELO_FUSION
    }
}

internal fun resolveMiniPlayerCornerDp(
    effectiveStyle: MiniPlayerDesignStyle,
    themePreset: AppThemePreset = AppThemePreset.NOCTYRA,
): androidx.compose.ui.unit.Dp =
    when {
        effectiveStyle == MiniPlayerDesignStyle.CHORDPLAY_MELO_FUSION -> if (themePreset.isMeloBrutalLook) 14.dp else 24.dp
        effectiveStyle == MiniPlayerDesignStyle.VINYL_TURNTABLE_DOCK -> 22.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_TERMINAL -> 0.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_AMBER -> 6.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_OUTLINE -> 10.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_PAPER -> 12.dp
        effectiveStyle == MiniPlayerDesignStyle.MELO_BAR -> 16.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_IPOD -> 16.dp
        effectiveStyle == MiniPlayerDesignStyle.CLASSIC -> 12.dp
        effectiveStyle == MiniPlayerDesignStyle.AURIS_SLIM -> 16.dp
        effectiveStyle == MiniPlayerDesignStyle.LIQUID_GLASS -> 32.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_FLAGSHIP -> if (themePreset.isSquareLook) 0.dp else 32.dp
        effectiveStyle == MiniPlayerDesignStyle.FLACORE_NEUMORPHIC -> 22.dp
        effectiveStyle == MiniPlayerDesignStyle.LEVYRA_EXPRESSIVE -> 28.dp
        effectiveStyle == MiniPlayerDesignStyle.LEVYRA_CONNECTED -> 28.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_BEDSIDE -> 20.dp
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_MIXIT -> 24.dp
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

    val isApi33OpticalGlass = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU
    val effectiveBlurDp = when {
        effectiveStyle == MiniPlayerDesignStyle.LIQUID_GLASS && isApi33OpticalGlass -> 0f
        effectiveStyle == MiniPlayerDesignStyle.LIQUID_GLASS -> liquidBlurDp.coerceIn(0f, 24f)
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_PAPER ||
            effectiveStyle == MiniPlayerDesignStyle.FLACORE_NEUMORPHIC ||
            effectiveStyle == MiniPlayerDesignStyle.LEVYRA_CONNECTED -> 0f
        effectiveStyle == MiniPlayerDesignStyle.MOCHY_FLAGSHIP -> 24f
        effectiveStyle == MiniPlayerDesignStyle.MELO_BAR -> 18f
        else -> blurRadius
    }

    val (tintColor, fixedTintAlpha, fallbackBg, noise) = remember(
        pureBlack,
        gradientColor,
        effectiveStyle,
        themePreset,
        isLightSurface,
        isApi33OpticalGlass,
    ) {
        when {
            effectiveStyle == MiniPlayerDesignStyle.LIQUID_GLASS && isApi33OpticalGlass ->
                QuadHazeSpec(Color.Transparent, 0f, Color.Transparent, 0f)
            effectiveStyle == MiniPlayerDesignStyle.LEVYRA_CONNECTED ->
                QuadHazeSpec(Color.Transparent, 0f, Color.Transparent, 0f)
            effectiveStyle == MiniPlayerDesignStyle.FLACORE_NEUMORPHIC ->
                QuadHazeSpec(Color.White, 0.98f, Color.White, 0f)
            effectiveStyle == MiniPlayerDesignStyle.LIQUID_GLASS -> {
                val base = if (isLightSurface) Color.White else Color(0xFF0E121B)
                QuadHazeSpec(base, 0.10f, base.copy(alpha = 0.16f), 0.008f)
            }
            pureBlack || effectiveStyle == MiniPlayerDesignStyle.MOCHY_TERMINAL || effectiveStyle == MiniPlayerDesignStyle.MOCHY_OUTLINE ->
                QuadHazeSpec(Color.Black, 0.94f, Color.Black, 0f)
            effectiveStyle == MiniPlayerDesignStyle.MOCHY_BEDSIDE ->
                QuadHazeSpec(Color(0xFF040302), 0.95f, Color(0xFF040302), 0f)
            effectiveStyle == MiniPlayerDesignStyle.MOCHY_PAPER ->
                QuadHazeSpec(Color(0xFFF2F0EA), 0.96f, Color(0xFFF2F0EA), 0.02f)
            effectiveStyle == MiniPlayerDesignStyle.MOCHY_IPOD -> {
                when (themePreset) {
                    AppThemePreset.MOCHY_IPOD_BLACK -> QuadHazeSpec(Color(0xFF222224), 0.94f, Color(0xFF222224), 0.015f)
                    AppThemePreset.MOCHY_IPOD_U2 -> QuadHazeSpec(Color(0xFF1E1E20), 0.95f, Color(0xFF1E1E20), 0.015f)
                    AppThemePreset.MOCHY_IPOD_DARK -> QuadHazeSpec(Color(0xFF0B0B0B), 0.96f, Color(0xFF0B0B0B), 0.01f)
                    else -> QuadHazeSpec(Color(0xFFE9E9E9), 0.94f, Color(0xFFE9E9E9), 0.015f)
                }
            }
            effectiveStyle == MiniPlayerDesignStyle.MOCHY_AMBER ->
                QuadHazeSpec(Color(0xFF120B04), 0.95f, Color(0xFF120B04), 0.02f)
            effectiveStyle == MiniPlayerDesignStyle.MOCHY_MIXIT ->
                QuadHazeSpec(Color(0xFF101013), 0.90f, Color(0xFF101013), 0.02f)
            effectiveStyle == MiniPlayerDesignStyle.MOCHY_FLAGSHIP -> {
                val baseChrome = if (themePreset == AppThemePreset.MOCHY_APPLE_DARK) Color(0xFF1C1C1E) else Color(0xFF131313)
                QuadHazeSpec(baseChrome, 0.78f, baseChrome, 0.035f)
            }
            effectiveStyle == MiniPlayerDesignStyle.MELO_BAR -> {
                val meloBg = if (isLightSurface) Color(0xFFF2F2F7) else Color(0xFF161618)
                QuadHazeSpec(meloBg, 0.72f, meloBg, 0.015f)
            }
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
    val isApi33OpticalGlass =
        android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
            effectiveStyle == MiniPlayerDesignStyle.LIQUID_GLASS

    val currentProvider by rememberUpdatedState(expansionFractionProvider)
    val isCollapsedOpticalLens by remember(isApi33OpticalGlass) {
        derivedStateOf { isApi33OpticalGlass && currentProvider() < 0.14f }
    }

    if (isCollapsedOpticalLens) {
        Modifier
    } else {
        val effectiveBlurNavBar = blurNavBar ?: blurNavBarPref

        val baseBackground = if (pureBlack) {
            Modifier.background(Color.Black)
        } else {
            Modifier.background(backgroundBrush)
        }

        if (hazeState != null && !pureBlack && effectiveBlurNavBar && !disableBlur) {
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
