/*
 * Noctyra Music (2026)
 * Complete Theme & Visual System Presets ported natively from:
 * - Mochy-Music (https://github.com/realidkroo/Mochy-Music):
 *     Theme.kt, FrostedGlass.kt, LookTheme.kt, SkinTheme.kt, MixItTheme.kt, IpodLook.kt
 * - Melo (https://github.com/aarush-io/melo):
 *     Theme.kt, Type.kt, Shape.kt, MeloLayout.kt, MeloGlass.kt, ArtworkPalette.kt
 * - ZYX (https://github.com/henrywizzrd/zyx):
 *     presets.ts, pop.ts, smokeTones.ts, Glass.tsx, Ambient.tsx
 * - BitChord (https://github.com/kushagrasinghx/BitChord)
 */

package moe.rukamori.archivetune.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import moe.rukamori.archivetune.constants.AppThemePreset

@Immutable
data class ThemePresetDescriptor(
    val preset: AppThemePreset,
    val title: String,
    val familyBadge: String,
    val subtitle: String,
    val backgroundSwatch: Color,
    val surfaceSwatch: Color,
    val accentSwatch: Color,
    val secondarySwatch: Color,
)

/**
 * BitChord Theme Tokens (ported from `kushagrasinghx/BitChord` Theme.kt)
 */
object BitChordPalette {
    val AccentRed = Color(0xFFFA2D48)
    val AccentRedContainerDark = Color(0xFF3A1219)
    val AccentRedContainerLight = Color(0xFFFFD9DE)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = AccentRed,
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = AccentRedContainerDark,
        onPrimaryContainer = Color(0xFFFFD9DE),
        secondary = Color(0xFFD1D1D6),
        onSecondary = Color(0xFF111111),
        secondaryContainer = Color(0xFF2C2C2E),
        onSecondaryContainer = Color(0xFFFAFAFA),
        tertiary = Color(0xFFFF6482),
        onTertiary = Color(0xFF2A050D),
        tertiaryContainer = Color(0xFF3A171F),
        onTertiaryContainer = Color(0xFFFFD9E0),
        background = Color(0xFF000000),
        onBackground = Color(0xFFFAFAFA),
        surface = Color(0xFF0D0D0F),
        onSurface = Color(0xFFFAFAFA),
        surfaceVariant = Color(0xFF1C1C1E),
        onSurfaceVariant = Color(0xFF8E8E93),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF141416),
        surfaceContainer = Color(0xFF1C1C1E),
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
        outline = Color(0xFF48484A),
        outlineVariant = Color(0xFF38383A),
        scrim = Color(0xFF000000),
        inverseSurface = Color(0xFFFAFAFA),
        inverseOnSurface = Color(0xFF141416),
        inversePrimary = Color(0xFFD70015),
    )

    val LightColorScheme: ColorScheme = lightColorScheme(
        primary = Color(0xFFE01E3A),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = AccentRedContainerLight,
        onPrimaryContainer = Color(0xFF3F000B),
        secondary = Color(0xFF3C3C43),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE5E5EA),
        onSecondaryContainer = Color(0xFF1C1C1E),
        tertiary = Color(0xFFC91F47),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFD9E0),
        onTertiaryContainer = Color(0xFF3F0012),
        background = Color(0xFFFFFFFF),
        onBackground = Color(0xFF111111),
        surface = Color(0xFFF2F2F7),
        onSurface = Color(0xFF111111),
        surfaceVariant = Color(0xFFE5E5EA),
        onSurfaceVariant = Color(0xFF6E6E73),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F7FA),
        surfaceContainer = Color(0xFFF2F2F7),
        surfaceContainerHigh = Color(0xFFE5E5EA),
        surfaceContainerHighest = Color(0xFFD1D1D6),
        outline = Color(0xFFC7C7CC),
        outlineVariant = Color(0xFFD8D8DC),
        scrim = Color(0xFF000000),
    )

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = Color(0xFF1C1C1E).copy(alpha = 0.78f),
                glassBorder = Color(0xFF38383A).copy(alpha = 0.76f),
                cardBackgroundOpaque = Color(0xFF141416),
                textPrimary = Color(0xFFFAFAFA),
                textSecondary = Color(0xFF8E8E93),
                rippleColor = AccentRed.copy(alpha = 0.20f),
                chipSelectedBackground = AccentRed,
                chipSelectedContent = Color.White,
                chipUnselectedBackground = Color(0xFF1C1C1E),
                chipUnselectedBorder = Color(0xFF38383A),
                chipUnselectedContent = Color(0xFFD1D1D6),
            )
        } else {
            lightYumaColorScheme(scheme)
        }
}

/**
 * Exact Melo Visual System (`aarush-io/melo` — `in.melo.ui.theme.Theme` + `MELO.md`):
 * Restraint, monochrome iOS/Nothing-OS surface ladder (`#000000` -> `#0D0D0F` -> `#1C1C1E` -> `#2C2C2E` -> `#3A3A3C`
 * in dark; `#F7F6F2` -> `#FFFFFF` -> `#F2F2F7` -> `#E5E5EA` in light), `#FAFAFA` / `#111111` monochrome primary,
 * `#38383A` / `#CBCBC7` `0.5dp` hairlines, paired with `Doto` dot-matrix display headers and tight neo-grotesk body.
 */
object MeloPalette {
    val MonochromeWhite = Color(0xFFFAFAFA)
    val MonochromeInk = Color(0xFF111111)

    // Exact 1:1 `in.melo.ui.theme.Theme.DarkColorScheme` (`aarush-io/melo`)
    // Every Material role — including fixed roles — stays pure neutral monochrome.
    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = MonochromeWhite,
        onPrimary = MonochromeInk,
        primaryContainer = Color(0xFF2C2C2E),
        onPrimaryContainer = MonochromeWhite,
        secondary = Color(0xFFD1D1D6),
        onSecondary = MonochromeInk,
        secondaryContainer = Color(0xFF2C2C2E),
        onSecondaryContainer = MonochromeWhite,
        tertiary = Color(0xFFE5E5EA),
        onTertiary = MonochromeInk,
        tertiaryContainer = Color(0xFF2C2C2E),
        onTertiaryContainer = MonochromeWhite,
        background = Color(0xFF000000),
        onBackground = MonochromeWhite,
        surface = Color(0xFF0D0D0F),
        onSurface = MonochromeWhite,
        surfaceVariant = Color(0xFF1C1C1E),
        onSurfaceVariant = Color(0xFF8E8E93),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF141416),
        surfaceContainer = Color(0xFF1C1C1E),
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
        surfaceBright = Color(0xFF2C2C2E),
        surfaceDim = Color(0xFF0D0D0F),
        surfaceTint = Color.Transparent,
        outline = Color(0xFF636366),
        outlineVariant = Color(0xFF38383A),
        scrim = Color(0xFF000000),
        inverseSurface = Color(0xFFE5E5EA),
        inverseOnSurface = Color(0xFF1C1C1E),
        inversePrimary = Color(0xFF2C2C2E),
        error = MonochromeWhite,
        onError = MonochromeInk,
        errorContainer = Color(0xFF3A3A3C),
        onErrorContainer = MonochromeWhite,
        primaryFixed = MonochromeWhite,
        primaryFixedDim = Color(0xFFD1D1D6),
        onPrimaryFixed = MonochromeInk,
        onPrimaryFixedVariant = Color(0xFF2C2C2E),
        secondaryFixed = Color(0xFFE5E5EA),
        secondaryFixedDim = Color(0xFFD1D1D6),
        onSecondaryFixed = MonochromeInk,
        onSecondaryFixedVariant = Color(0xFF2C2C2E),
        tertiaryFixed = MonochromeWhite,
        tertiaryFixedDim = MonochromeWhite,
        onTertiaryFixed = MonochromeInk,
        onTertiaryFixedVariant = Color(0xFF2C2C2E),
    )

    // Exact 1:1 `in.melo.ui.theme.Theme.LightColorScheme` (`aarush-io/melo`)
    val LightColorScheme: ColorScheme = lightColorScheme(
        primary = MonochromeInk,
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE5E5EA),
        onPrimaryContainer = MonochromeInk,
        secondary = Color(0xFF3A3A3C),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFF2F2F7),
        onSecondaryContainer = MonochromeInk,
        tertiary = Color(0xFF48484A),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFE5E5EA),
        onTertiaryContainer = MonochromeInk,
        background = Color(0xFFFFFFFF),
        onBackground = MonochromeInk,
        surface = Color(0xFFF2F2F7),
        onSurface = MonochromeInk,
        surfaceVariant = Color(0xFFE5E5EA),
        onSurfaceVariant = Color(0xFF6E6E73),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F7FA),
        surfaceContainer = Color(0xFFF2F2F7),
        surfaceContainerHigh = Color(0xFFE5E5EA),
        surfaceContainerHighest = Color(0xFFD1D1D6),
        surfaceBright = Color(0xFFFFFFFF),
        surfaceDim = Color(0xFFE5E5EA),
        surfaceTint = Color.Transparent,
        outline = Color(0xFF8E8E93),
        outlineVariant = Color(0xFFC6C6C8),
        scrim = Color(0xFF000000),
        inverseSurface = Color(0xFF1C1C1E),
        inverseOnSurface = Color(0xFFFFFFFF),
        inversePrimary = Color(0xFFE5E5EA),
        primaryFixed = MonochromeInk,
        primaryFixedDim = Color(0xFF3A3A3C),
        onPrimaryFixed = Color(0xFFFFFFFF),
        onPrimaryFixedVariant = Color(0xFFE5E5EA),
        secondaryFixed = Color(0xFF3A3A3C),
        secondaryFixedDim = Color(0xFF48484A),
        onSecondaryFixed = Color(0xFFFFFFFF),
        onSecondaryFixedVariant = Color(0xFFE5E5EA),
        tertiaryFixed = MonochromeInk,
        tertiaryFixedDim = MonochromeInk,
        onTertiaryFixed = Color(0xFFFFFFFF),
        onTertiaryFixedVariant = Color(0xFFE5E5EA),
    )

    // `in.melo.ui.theme.MeloColors` helpers
    fun controlFill(onSurface: Color): Color = onSurface.copy(alpha = 0.10f)
    fun selectedFill(onSurface: Color): Color = onSurface.copy(alpha = 0.18f)
    fun artworkOutline(onSurface: Color): Color = onSurface.copy(alpha = 0.12f)
    fun surfaceEdgeColor(dark: Boolean): Color =
        if (dark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.10f)

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = Color(0xFF1C1C1E).copy(alpha = 0.86f),
                glassBorder = Color(0xFF38383A),
                cardBackgroundOpaque = Color(0xFF1C1C1E),
                textPrimary = MonochromeWhite,
                textSecondary = Color(0xFF8E8E93),
                rippleColor = Color.White.copy(alpha = 0.12f),
                chipSelectedBackground = MonochromeWhite,
                chipSelectedContent = MonochromeInk,
                chipUnselectedBackground = Color(0xFF1C1C1E),
                chipUnselectedBorder = Color(0xFF38383A),
                chipUnselectedContent = Color(0xFFD1D1D6),
            )
        } else {
            YumaColorScheme(
                glassBackground = Color(0xFFF2F2F7).copy(alpha = 0.90f),
                glassBorder = Color(0xFFC6C6C8),
                cardBackgroundOpaque = Color(0xFFF2F2F7),
                textPrimary = MonochromeInk,
                textSecondary = Color(0xFF6E6E73),
                rippleColor = Color.Black.copy(alpha = 0.08f),
                chipSelectedBackground = MonochromeInk,
                chipSelectedContent = Color.White,
                chipUnselectedBackground = Color(0xFFF2F2F7),
                chipUnselectedBorder = Color(0xFFC6C6C8),
                chipUnselectedContent = Color(0xFF3A3A3C),
            )
        }

    /**
     * Ported from `in.melo.ui.theme.ArtworkPalette.artworkPaletteFrom`:
     * Restrains high-chroma cover colors into a deep near-black (`10%` tone) or crisp near-white (`96%` tone)
     * wash with guaranteed WCAG-AA readable accents.
     */
    fun playerBackdropFromSeed(seed: Color, dark: Boolean): Color =
        if (dark) lerp(Color(0xFF070709), seed, 0.14f) else lerp(Color(0xFFF2F2F7), seed, 0.08f)
}

/**
 * Noctyra Signature Theme (Midnight Amethyst & Electric Iris)
 */
object NoctyraPalette {
    val AmethystPrimary = Color(0xFF9B8AFB)
    val MidnightBg = Color(0xFF080910)
    val MidnightSurface = Color(0xFF0F1220)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = AmethystPrimary,
        onPrimary = Color(0xFF12082E),
        primaryContainer = Color(0xFF28204F),
        onPrimaryContainer = Color(0xFFE7E1FF),
        secondary = Color(0xFFC4B5FD),
        onSecondary = Color(0xFF1E143B),
        secondaryContainer = Color(0xFF212438),
        onSecondaryContainer = Color(0xFFE9E7F7),
        tertiary = Color(0xFF67E8F9),
        onTertiary = Color(0xFF052830),
        tertiaryContainer = Color(0xFF11353E),
        onTertiaryContainer = Color(0xFFCFFAFE),
        background = MidnightBg,
        onBackground = Color(0xFFF5F3FF),
        surface = MidnightSurface,
        onSurface = Color(0xFFF5F3FF),
        surfaceVariant = Color(0xFF1A1E32),
        onSurfaceVariant = Color(0xFFA5ACC7),
        surfaceContainerLowest = Color(0xFF05060B),
        surfaceContainerLow = Color(0xFF0F1220),
        surfaceContainer = Color(0xFF15192B),
        surfaceContainerHigh = Color(0xFF1E233A),
        surfaceContainerHighest = Color(0xFF282E4A),
        outline = Color(0xFF434A6B),
        outlineVariant = Color(0xFF2A304A),
        scrim = Color.Black,
    )

    val LightColorScheme: ColorScheme = lightColorScheme(
        primary = Color(0xFF6D28D9),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEDE9FE),
        onPrimaryContainer = Color(0xFF24005A),
        secondary = Color(0xFF5B21B6),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF3E8FF),
        onSecondaryContainer = Color(0xFF2E1065),
        tertiary = Color(0xFF0284C7),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFE0F2FE),
        onTertiaryContainer = Color(0xFF082F49),
        background = Color(0xFFF8F7FF),
        onBackground = Color(0xFF121024),
        surface = Color(0xFFF3F1FC),
        onSurface = Color(0xFF121024),
        surfaceVariant = Color(0xFFE7E3F8),
        onSurfaceVariant = Color(0xFF565270),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF6F4FD),
        surfaceContainer = Color(0xFFEEEBFA),
        surfaceContainerHigh = Color(0xFFE5E0F6),
        surfaceContainerHighest = Color(0xFFDAD3F0),
        outline = Color(0xFFB9B1D6),
        outlineVariant = Color(0xFFD5CEF0),
    )

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = Color(0xFF15192B).copy(alpha = 0.72f),
                glassBorder = AmethystPrimary.copy(alpha = 0.24f),
                cardBackgroundOpaque = Color(0xFF0F1220),
                textPrimary = Color(0xFFF5F3FF),
                textSecondary = Color(0xFFA5ACC7),
                rippleColor = AmethystPrimary.copy(alpha = 0.20f),
                chipSelectedBackground = AmethystPrimary,
                chipSelectedContent = Color(0xFF12082E),
                chipUnselectedBackground = Color(0xFF15192B).copy(alpha = 0.80f),
                chipUnselectedBorder = AmethystPrimary.copy(alpha = 0.18f),
                chipUnselectedContent = Color(0xFFDDD6FE),
            )
        } else {
            lightYumaColorScheme(scheme)
        }
}

/**
 * 1. MOCHY GRAPHITE CHROME — Exact default from `realidkroo/Mochy-Music` (`Theme.kt` + `FrostedGlass.kt`)
 */
object MochyPalette {
    val PureBlack = Color(0xFF000000)
    val FrostedChrome = Color(0xFF131313)
    val GraphiteCard = Color(0xFF1C1C1E)
    val BoneInk = Color(0xFFE0E0E0)
    val CrispWhite = Color(0xFFF5F5F7)
    val MutedGrey = Color(0xFF8E8E8E)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = BoneInk,
        onPrimary = Color(0xFF0A0A0B),
        primaryContainer = Color(0xFF262629),
        onPrimaryContainer = CrispWhite,
        secondary = Color(0xFFB8B8BE),
        onSecondary = Color(0xFF101012),
        secondaryContainer = Color(0xFF202023),
        onSecondaryContainer = CrispWhite,
        tertiary = Color(0xFFD4D4DC),
        onTertiary = Color(0xFF111114),
        tertiaryContainer = Color(0xFF252529),
        onTertiaryContainer = CrispWhite,
        background = PureBlack,
        onBackground = CrispWhite,
        surface = PureBlack,
        onSurface = CrispWhite,
        surfaceVariant = GraphiteCard,
        onSurfaceVariant = MutedGrey,
        surfaceContainerLowest = PureBlack,
        surfaceContainerLow = FrostedChrome,
        surfaceContainer = Color(0xFF171719),
        surfaceContainerHigh = Color(0xFF202023),
        surfaceContainerHighest = Color(0xFF2B2B2F),
        outline = Color.White.copy(alpha = 0.16f),
        outlineVariant = Color.White.copy(alpha = 0.08f),
        scrim = Color.Black,
    )

    fun yumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = FrostedChrome.copy(alpha = 0.78f),
        glassBorder = Color.White.copy(alpha = 0.10f),
        cardBackgroundOpaque = FrostedChrome,
        textPrimary = CrispWhite,
        textSecondary = MutedGrey,
        rippleColor = Color.White.copy(alpha = 0.14f),
        chipSelectedBackground = BoneInk,
        chipSelectedContent = Color(0xFF0A0A0B),
        chipUnselectedBackground = FrostedChrome.copy(alpha = 0.82f),
        chipUnselectedBorder = Color.White.copy(alpha = 0.09f),
        chipUnselectedContent = Color(0xFFD4D4D8),
    )
}

/**
 * 2. MOCHY PURE INK OUTLINE — Ported from `LookTheme.pureOutline` (`realidkroo/Mochy-Music`)
 */
object MochyOutlinePalette {
    val InkWhite = Color(0xFFF4F4F6)
    val InkMuted = Color(0xFFA1A1AA)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = InkWhite,
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF141416),
        onPrimaryContainer = InkWhite,
        secondary = Color(0xFFD4D4D8),
        onSecondary = Color.Black,
        secondaryContainer = Color(0xFF0A0A0B),
        onSecondaryContainer = InkWhite,
        tertiary = Color(0xFFE4E4E7),
        onTertiary = Color.Black,
        background = Color.Black,
        onBackground = InkWhite,
        surface = Color.Black,
        onSurface = InkWhite,
        surfaceVariant = Color(0xFF080809),
        onSurfaceVariant = InkMuted,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF040405),
        surfaceContainer = Color(0xFF080809),
        surfaceContainerHigh = Color(0xFF0E0E10),
        surfaceContainerHighest = Color(0xFF161618),
        outline = InkWhite.copy(alpha = 0.76f),
        outlineVariant = InkWhite.copy(alpha = 0.38f),
        scrim = Color.Black,
    )

    fun yumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = Color.Black.copy(alpha = 0.88f),
        glassBorder = InkWhite.copy(alpha = 0.72f),
        cardBackgroundOpaque = Color(0xFF030304),
        textPrimary = InkWhite,
        textSecondary = InkMuted,
        rippleColor = InkWhite.copy(alpha = 0.16f),
        chipSelectedBackground = InkWhite,
        chipSelectedContent = Color.Black,
        chipUnselectedBackground = Color.Black,
        chipUnselectedBorder = InkWhite.copy(alpha = 0.56f),
        chipUnselectedContent = InkWhite,
    )
}

/**
 * 3. MOCHY TERMINAL TTY0 PHOSPHOR — Ported from `SkinTheme.kt` (`ThemeLyrics.Terminal`, `SquareShapes`)
 */
object MochyTerminalPalette {
    val PhosphorGreen = Color(0xFF5CFF8A)
    val PhosphorDim = Color(0xFF5FA876)
    val CathodeBg = Color(0xFF030805)
    val CathodeSurface = Color(0xFF07110B)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = PhosphorGreen,
        onPrimary = Color(0xFF021A09),
        primaryContainer = Color(0xFF0D2916),
        onPrimaryContainer = Color(0xFFB8FFCC),
        secondary = Color(0xFF34D399),
        onSecondary = Color(0xFF021A10),
        secondaryContainer = Color(0xFF0B2216),
        onSecondaryContainer = Color(0xFFA7F3D0),
        tertiary = Color(0xFF86EFAC),
        onTertiary = Color(0xFF031C0C),
        background = CathodeBg,
        onBackground = Color(0xFFD9FFE4),
        surface = CathodeBg,
        onSurface = Color(0xFFD9FFE4),
        surfaceVariant = Color(0xFF0A1910),
        onSurfaceVariant = PhosphorDim,
        surfaceContainerLowest = Color(0xFF010402),
        surfaceContainerLow = CathodeSurface,
        surfaceContainer = Color(0xFF0A180F),
        surfaceContainerHigh = Color(0xFF102417),
        surfaceContainerHighest = Color(0xFF16301F),
        outline = PhosphorGreen.copy(alpha = 0.58f),
        outlineVariant = PhosphorGreen.copy(alpha = 0.28f),
        scrim = Color.Black,
    )

    fun yumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = CathodeSurface.copy(alpha = 0.86f),
        glassBorder = PhosphorGreen.copy(alpha = 0.55f),
        cardBackgroundOpaque = CathodeSurface,
        textPrimary = Color(0xFFD9FFE4),
        textSecondary = PhosphorDim,
        rippleColor = PhosphorGreen.copy(alpha = 0.20f),
        chipSelectedBackground = PhosphorGreen,
        chipSelectedContent = Color(0xFF021A09),
        chipUnselectedBackground = CathodeSurface,
        chipUnselectedBorder = PhosphorGreen.copy(alpha = 0.40f),
        chipUnselectedContent = PhosphorGreen,
    )
}

/**
 * 4. MOCHY TERMINAL TTY1 AMBER CRT
 */
object MochyAmberPalette {
    val PhosphorAmber = Color(0xFFFFB340)
    val AmberDim = Color(0xFFB8873D)
    val AmberBg = Color(0xFF090602)
    val AmberSurface = Color(0xFF130C04)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = PhosphorAmber,
        onPrimary = Color(0xFF241300),
        primaryContainer = Color(0xFF2E1B05),
        onPrimaryContainer = Color(0xFFFFDFAA),
        secondary = Color(0xFFFBBF24),
        onSecondary = Color(0xFF241500),
        secondaryContainer = Color(0xFF261705),
        onSecondaryContainer = Color(0xFFFDE68A),
        tertiary = Color(0xFFFB923C),
        onTertiary = Color(0xFF290F00),
        background = AmberBg,
        onBackground = Color(0xFFFFEDD2),
        surface = AmberBg,
        onSurface = Color(0xFFFFEDD2),
        surfaceVariant = Color(0xFF1B1206),
        onSurfaceVariant = AmberDim,
        surfaceContainerLowest = Color(0xFF050301),
        surfaceContainerLow = AmberSurface,
        surfaceContainer = Color(0xFF191005),
        surfaceContainerHigh = Color(0xFF241708),
        surfaceContainerHighest = Color(0xFF301F0B),
        outline = PhosphorAmber.copy(alpha = 0.58f),
        outlineVariant = PhosphorAmber.copy(alpha = 0.28f),
        scrim = Color.Black,
    )

    fun yumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = AmberSurface.copy(alpha = 0.86f),
        glassBorder = PhosphorAmber.copy(alpha = 0.55f),
        cardBackgroundOpaque = AmberSurface,
        textPrimary = Color(0xFFFFEDD2),
        textSecondary = AmberDim,
        rippleColor = PhosphorAmber.copy(alpha = 0.20f),
        chipSelectedBackground = PhosphorAmber,
        chipSelectedContent = Color(0xFF241300),
        chipUnselectedBackground = AmberSurface,
        chipUnselectedBorder = PhosphorAmber.copy(alpha = 0.40f),
        chipUnselectedContent = PhosphorAmber,
    )
}

/**
 * 5. MOCHY MIXIT DJ STUDIO — Exact 1:1 port of `MixItTheme.kt` (`realidkroo/Mochy-Music`):
 *    `SheetSurface = 0xFF101013`, `DeckBackground = 0xFF15151A`, `CardSurface = 0xFF1B1B21`,
 *    `CardSurfaceElevated = 0xFF23232B`, `Gold = 0xFFF5D64B`, `GoldBright = 0xFFFFE97D`, `SyncAccent = 0xFF7BE3FF`.
 */
object MochyMixItPalette {
    val Gold = Color(0xFFF5D64B)
    val GoldBright = Color(0xFFFFE97D)
    val OnGold = Color(0xFF13120D)
    val SyncAccent = Color(0xFF7BE3FF)
    val SheetSurface = Color(0xFF101013)
    val DeckBackground = Color(0xFF15151A)
    val CardSurface = Color(0xFF1B1B21)
    val CardSurfaceElevated = Color(0xFF23232B)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = Gold,
        onPrimary = OnGold,
        primaryContainer = Color(0xFF2D2812),
        onPrimaryContainer = GoldBright,
        secondary = SyncAccent,
        onSecondary = Color(0xFF002731),
        secondaryContainer = Color(0xFF122832),
        onSecondaryContainer = Color(0xFFD6F7FF),
        tertiary = Color(0xFFFFF4BD),
        onTertiary = OnGold,
        background = SheetSurface,
        onBackground = Color.White,
        surface = DeckBackground,
        onSurface = Color.White,
        surfaceVariant = CardSurface,
        onSurfaceVariant = Color.White.copy(alpha = 0.62f),
        surfaceContainerLowest = Color(0xFF0A0A0D),
        surfaceContainerLow = SheetSurface,
        surfaceContainer = DeckBackground,
        surfaceContainerHigh = CardSurface,
        surfaceContainerHighest = CardSurfaceElevated,
        outline = Gold.copy(alpha = 0.72f),
        outlineVariant = Color.White.copy(alpha = 0.09f),
        scrim = Color.Black,
    )

    fun yumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = DeckBackground.copy(alpha = 0.84f),
        glassBorder = Gold.copy(alpha = 0.36f),
        cardBackgroundOpaque = CardSurface,
        textPrimary = Color.White,
        textSecondary = Color.White.copy(alpha = 0.62f),
        rippleColor = Gold.copy(alpha = 0.20f),
        chipSelectedBackground = Gold,
        chipSelectedContent = OnGold,
        chipUnselectedBackground = CardSurface,
        chipUnselectedBorder = Color.White.copy(alpha = 0.11f),
        chipUnselectedContent = Color.White,
    )
}

/**
 * 6A. MOCHY APPLE DARK CHROME — Ported from `AppleMusicDarkChromeKey` (`realidkroo/Mochy-Music` `Theme.kt`):
 *     Deep smoked `#1C1C1E` frosted chrome over `#0A0A0C` velvet with `#FA2D48` Apple Music crimson.
 */
object MochyAppleDarkPalette {
    val Crimson = Color(0xFFFA2D48)
    val SmokedChrome = Color(0xFF1C1C1E)
    val VelvetBlack = Color(0xFF0A0A0C)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = Crimson,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF3A1018),
        onPrimaryContainer = Color(0xFFFFD9DE),
        secondary = Color(0xFFFF6482),
        onSecondary = Color(0xFF2B000A),
        secondaryContainer = Color(0xFF2C2C2E),
        onSecondaryContainer = Color(0xFFF5F5F7),
        tertiary = Color(0xFF64D2FF),
        onTertiary = Color(0xFF002736),
        background = VelvetBlack,
        onBackground = Color(0xFFF5F5F7),
        surface = SmokedChrome,
        onSurface = Color(0xFFF5F5F7),
        surfaceVariant = Color(0xFF2C2C2E),
        onSurfaceVariant = Color(0xFF98989D),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF141416),
        surfaceContainer = SmokedChrome,
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
        outline = Color.White.copy(alpha = 0.14f),
        outlineVariant = Color.White.copy(alpha = 0.07f),
        scrim = Color.Black,
    )

    fun yumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = SmokedChrome.copy(alpha = 0.80f),
        glassBorder = Color.White.copy(alpha = 0.08f),
        cardBackgroundOpaque = SmokedChrome,
        textPrimary = Color(0xFFF5F5F7),
        textSecondary = Color(0xFF98989D),
        rippleColor = Crimson.copy(alpha = 0.18f),
        chipSelectedBackground = Crimson,
        chipSelectedContent = Color.White,
        chipUnselectedBackground = Color(0xFF2C2C2E),
        chipUnselectedBorder = Color.White.copy(alpha = 0.08f),
        chipUnselectedContent = Color(0xFFF5F5F7),
    )
}

/**
 * 6B. MOCHY BEDSIDE NIGHTSTAND — Ported from `BedsideNightTint.ORANGE` (`realidkroo/Mochy-Music` `BedsideChrome.kt`):
 *     OLED burn-in safe pitch black (`#040302`) with warm nightstand amber-orange (`#FF8A3D`).
 */
object MochyBedsidePalette {
    val NightOrange = Color(0xFFFF8A3D)
    val NightSoft = Color(0xFFD99466)
    val OledPitch = Color(0xFF040302)
    val NightTile = Color(0xFF110B07)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = NightOrange,
        onPrimary = Color(0xFF240D00),
        primaryContainer = Color(0xFF331807),
        onPrimaryContainer = Color(0xFFFFDBC7),
        secondary = Color(0xFFFFB27D),
        onSecondary = Color(0xFF261100),
        secondaryContainer = Color(0xFF26160B),
        onSecondaryContainer = Color(0xFFFFE4D4),
        tertiary = Color(0xFFFBBF24),
        onTertiary = Color(0xFF261700),
        background = OledPitch,
        onBackground = Color(0xFFFFEDE2),
        surface = NightTile,
        onSurface = Color(0xFFFFEDE2),
        surfaceVariant = Color(0xFF1B120C),
        onSurfaceVariant = NightSoft,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = NightTile,
        surfaceContainer = Color(0xFF18100A),
        surfaceContainerHigh = Color(0xFF22170F),
        surfaceContainerHighest = Color(0xFF2E1F14),
        outline = NightOrange.copy(alpha = 0.34f),
        outlineVariant = NightOrange.copy(alpha = 0.14f),
        scrim = Color.Black,
    )

    fun yumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = NightTile.copy(alpha = 0.84f),
        glassBorder = NightOrange.copy(alpha = 0.24f),
        cardBackgroundOpaque = NightTile,
        textPrimary = Color(0xFFFFEDE2),
        textSecondary = NightSoft,
        rippleColor = NightOrange.copy(alpha = 0.18f),
        chipSelectedBackground = NightOrange,
        chipSelectedContent = Color(0xFF240D00),
        chipUnselectedBackground = NightTile,
        chipUnselectedBorder = NightOrange.copy(alpha = 0.18f),
        chipUnselectedContent = Color(0xFFFFEDE2),
    )
}

/**
 * 6C. MOCHY IPOD CLASSIC SUITE — Exact 1:1 port of all 4 `IpodTheme` variants in `IpodLook.kt` (`realidkroo/Mochy-Music`):
 *     - `IpodTheme.SILVER`: `SilverBody(0xFFE9E9E9, 0xFFD9D9D9)` + `WhiteWheel(0xFFFFFFFF)` + `LightScreen(0xFFFFFFFF)` + Aqua `#3578F6`
 *     - `IpodTheme.BLACK`:  `BlackBody(0xFF7D7C7D, 0xFF1E1E1E)` + `BlackWheel(0xFF2A2A2A)` + Chrome `#E0E0E0`
 *     - `IpodTheme.U2`:     `BlackBody(0xFF1E1E1E)` + `RedWheel(0xFFDE2029)` U2 Special Edition Crimson
 *     - `IpodTheme.TRUE_DARK`: `DarkBody(0xFF000000)` + `DarkWheel(0xFF121212)` + `DarkScreen(0xFF0B0B0B)`
 */
object MochyIpodPalette {
    val AquaBlue = Color(0xFF3578F6)
    val SilverTop = Color(0xFFE9E9E9)
    val SilverBottom = Color(0xFFD9D9D9)
    val U2Red = Color(0xFFDE2029)

    val SilverLightScheme: ColorScheme = lightColorScheme(
        primary = AquaBlue,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD6E4FF),
        onPrimaryContainer = Color(0xFF082459),
        secondary = Color(0xFF555555),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD4D4D4),
        onSecondaryContainer = Color(0xFF1A1A1A),
        tertiary = Color(0xFF2468E8),
        onTertiary = Color.White,
        background = SilverTop,
        onBackground = Color.Black,
        surface = Color.White,
        onSurface = Color.Black,
        surfaceVariant = SilverBottom,
        onSurfaceVariant = Color(0xFF555555),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF4F4F5),
        surfaceContainer = SilverTop,
        surfaceContainerHigh = SilverBottom,
        surfaceContainerHighest = Color(0xFFC8C8CC),
        outline = Color(0xFF8A8A8A),
        outlineVariant = Color(0xFFC4C4C4),
    )

    val ClassicBlackScheme: ColorScheme = darkColorScheme(
        primary = AquaBlue,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF162D59),
        onPrimaryContainer = Color(0xFFD8E6FF),
        secondary = Color(0xFFE0E0E0),
        onSecondary = Color(0xFF1A1A1A),
        secondaryContainer = Color(0xFF2A2A2A),
        onSecondaryContainer = Color.White,
        tertiary = Color(0xFF64A4FF),
        onTertiary = Color(0xFF06204A),
        background = Color(0xFF181819),
        onBackground = Color(0xFFF2F2F2),
        surface = Color(0xFF222224),
        onSurface = Color(0xFFF2F2F2),
        surfaceVariant = Color(0xFF2A2A2C),
        onSurfaceVariant = Color(0xFFB5B5B8),
        surfaceContainerLowest = Color(0xFF0E0E0F),
        surfaceContainerLow = Color(0xFF1E1E20),
        surfaceContainer = Color(0xFF262629),
        surfaceContainerHigh = Color(0xFF323236),
        surfaceContainerHighest = Color(0xFF3E3E42),
        outline = Color(0xFF656465),
        outlineVariant = Color(0xFF343438),
    )

    val U2EditionScheme: ColorScheme = darkColorScheme(
        primary = U2Red,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF470C11),
        onPrimaryContainer = Color(0xFFFFD9DC),
        secondary = Color(0xFFE0E0E0),
        onSecondary = Color(0xFF1A1A1A),
        secondaryContainer = Color(0xFF2A2A2A),
        onSecondaryContainer = Color.White,
        tertiary = Color(0xFFFF5E67),
        onTertiary = Color(0xFF360004),
        background = Color(0xFF141415),
        onBackground = Color(0xFFF5F5F5),
        surface = Color(0xFF1E1E20),
        onSurface = Color(0xFFF5F5F5),
        surfaceVariant = Color(0xFF2A2A2C),
        onSurfaceVariant = Color(0xFFB4B4B8),
        surfaceContainerLowest = Color(0xFF0A0A0B),
        surfaceContainerLow = Color(0xFF1A1A1C),
        surfaceContainer = Color(0xFF232326),
        surfaceContainerHigh = Color(0xFF2E2E32),
        surfaceContainerHighest = Color(0xFF3A3A3F),
        outline = U2Red.copy(alpha = 0.55f),
        outlineVariant = Color(0xFF323236),
    )

    val TrueDarkScheme: ColorScheme = darkColorScheme(
        primary = Color(0xFFE5E5EA),
        onPrimary = Color(0xFF0B0B0B),
        primaryContainer = Color(0xFF242426),
        onPrimaryContainer = Color(0xFFF2F2F2),
        secondary = Color(0xFF8A8A8A),
        onSecondary = Color(0xFF0B0B0B),
        secondaryContainer = Color(0xFF1C1C1C),
        onSecondaryContainer = Color(0xFFE5E5EA),
        tertiary = AquaBlue,
        onTertiary = Color.White,
        background = Color.Black,
        onBackground = Color(0xFFF2F2F2),
        surface = Color(0xFF0B0B0B),
        onSurface = Color(0xFFF2F2F2),
        surfaceVariant = Color(0xFF151515),
        onSurfaceVariant = Color(0xFF9C9C9C),
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF0B0B0B),
        surfaceContainer = Color(0xFF121212),
        surfaceContainerHigh = Color(0xFF1C1C1C),
        surfaceContainerHighest = Color(0xFF262626),
        outline = Color(0xFF444444),
        outlineVariant = Color(0xFF242424),
    )

    fun silverYumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = Color.White.copy(alpha = 0.88f),
        glassBorder = Color(0xFF8A8A8A).copy(alpha = 0.35f),
        cardBackgroundOpaque = Color(0xFFF4F4F5),
        textPrimary = Color.Black,
        textSecondary = Color(0xFF555555),
        rippleColor = AquaBlue.copy(alpha = 0.16f),
        chipSelectedBackground = AquaBlue,
        chipSelectedContent = Color.White,
        chipUnselectedBackground = Color.White,
        chipUnselectedBorder = Color(0xFFB9B9B9),
        chipUnselectedContent = Color(0xFF1E1E1E),
    )

    fun blackYumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = Color(0xFF222224).copy(alpha = 0.86f),
        glassBorder = Color.White.copy(alpha = 0.14f),
        cardBackgroundOpaque = Color(0xFF222224),
        textPrimary = Color(0xFFF2F2F2),
        textSecondary = Color(0xFFB5B5B8),
        rippleColor = AquaBlue.copy(alpha = 0.20f),
        chipSelectedBackground = AquaBlue,
        chipSelectedContent = Color.White,
        chipUnselectedBackground = Color(0xFF2A2A2A),
        chipUnselectedBorder = Color.White.copy(alpha = 0.12f),
        chipUnselectedContent = Color(0xFFF2F2F2),
    )

    fun u2YumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = Color(0xFF1E1E20).copy(alpha = 0.88f),
        glassBorder = U2Red.copy(alpha = 0.42f),
        cardBackgroundOpaque = Color(0xFF1E1E20),
        textPrimary = Color(0xFFF5F5F5),
        textSecondary = Color(0xFFB4B4B8),
        rippleColor = U2Red.copy(alpha = 0.22f),
        chipSelectedBackground = U2Red,
        chipSelectedContent = Color.White,
        chipUnselectedBackground = Color(0xFF2A2A2A),
        chipUnselectedBorder = U2Red.copy(alpha = 0.28f),
        chipUnselectedContent = Color(0xFFF5F5F5),
    )

    fun trueDarkYumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = Color(0xFF0B0B0B).copy(alpha = 0.90f),
        glassBorder = Color(0xFF2E2E2E),
        cardBackgroundOpaque = Color(0xFF121212),
        textPrimary = Color(0xFFF2F2F2),
        textSecondary = Color(0xFF9C9C9C),
        rippleColor = Color.White.copy(alpha = 0.14f),
        chipSelectedBackground = Color(0xFFF2F2F2),
        chipSelectedContent = Color(0xFF0B0B0B),
        chipUnselectedBackground = Color(0xFF121212),
        chipUnselectedBorder = Color(0xFF2E2E2E),
        chipUnselectedContent = Color(0xFFF2F2F2),
    )
}

/**
 * 7. MOCHY SAKURA BLUSH
 */
object MochyBlushPalette {
    val MochiChrome = Color(0xFF131313)
    val MochiInk = Color(0xFFF7F4F6)
    val MochiBlush = Color(0xFFF4B8E4)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = MochiBlush,
        onPrimary = Color(0xFF261021),
        primaryContainer = Color(0xFF33222F),
        onPrimaryContainer = Color(0xFFFCE7F6),
        secondary = Color(0xFFE5E5EA),
        onSecondary = Color(0xFF141416),
        secondaryContainer = Color(0xFF242426),
        onSecondaryContainer = MochiInk,
        tertiary = Color(0xFFC7D2FE),
        onTertiary = Color(0xFF171E3B),
        background = Color(0xFF050506),
        onBackground = MochiInk,
        surface = MochiChrome,
        onSurface = MochiInk,
        surfaceVariant = Color(0xFF1C1C1E),
        onSurfaceVariant = Color(0xFFA19CA2),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = MochiChrome,
        surfaceContainer = Color(0xFF19191B),
        surfaceContainerHigh = Color(0xFF232326),
        surfaceContainerHighest = Color(0xFF2E2E32),
        outline = MochiBlush.copy(alpha = 0.28f),
        outlineVariant = Color.White.copy(alpha = 0.08f),
    )

    fun yumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = MochiChrome.copy(alpha = 0.78f),
        glassBorder = MochiBlush.copy(alpha = 0.22f),
        cardBackgroundOpaque = MochiChrome,
        textPrimary = MochiInk,
        textSecondary = Color(0xFFA19CA2),
        rippleColor = MochiBlush.copy(alpha = 0.18f),
        chipSelectedBackground = MochiBlush,
        chipSelectedContent = Color(0xFF261021),
        chipUnselectedBackground = MochiChrome.copy(alpha = 0.80f),
        chipUnselectedBorder = MochiBlush.copy(alpha = 0.14f),
        chipUnselectedContent = MochiInk,
    )
}

/**
 * 8. MOCHY WARM BONE PAPER
 */
object MochyPaperPalette {
    val BonePrimary = Color(0xFFF3EDE2)
    val WarmMuted = Color(0xFFB5AC9D)
    val CharcoalBg = Color(0xFF0A0908)
    val CharcoalCard = Color(0xFF151311)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = BonePrimary,
        onPrimary = Color(0xFF1A1612),
        primaryContainer = Color(0xFF2B2621),
        onPrimaryContainer = BonePrimary,
        secondary = Color(0xFFD6CCBC),
        onSecondary = Color(0xFF1C1915),
        secondaryContainer = Color(0xFF24201C),
        onSecondaryContainer = BonePrimary,
        tertiary = Color(0xFFE5B887),
        onTertiary = Color(0xFF261708),
        background = CharcoalBg,
        onBackground = BonePrimary,
        surface = CharcoalBg,
        onSurface = BonePrimary,
        surfaceVariant = Color(0xFF1E1B18),
        onSurfaceVariant = WarmMuted,
        surfaceContainerLowest = Color(0xFF050404),
        surfaceContainerLow = CharcoalCard,
        surfaceContainer = Color(0xFF1B1815),
        surfaceContainerHigh = Color(0xFF24201C),
        surfaceContainerHighest = Color(0xFF2F2A25),
        outline = BonePrimary.copy(alpha = 0.22f),
        outlineVariant = BonePrimary.copy(alpha = 0.10f),
    )

    val LightColorScheme: ColorScheme = lightColorScheme(
        primary = Color(0xFF292524),
        onPrimary = Color(0xFFFAF7F2),
        primaryContainer = Color(0xFFE7E0D5),
        onPrimaryContainer = Color(0xFF1C1917),
        secondary = Color(0xFF57534E),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFEDE7DD),
        onSecondaryContainer = Color(0xFF1C1917),
        background = Color(0xFFF7F3EB),
        onBackground = Color(0xFF1C1917),
        surface = Color(0xFFF2ECE1),
        onSurface = Color(0xFF1C1917),
        surfaceVariant = Color(0xFFE6DFD3),
        onSurfaceVariant = Color(0xFF57534E),
        surfaceContainerLowest = Color(0xFFFAF7F2),
        surfaceContainerLow = Color(0xFFF2ECE1),
        surfaceContainer = Color(0xFFECE5D8),
        surfaceContainerHigh = Color(0xFFE4DCCD),
        surfaceContainerHighest = Color(0xFFD9D0BF),
        outline = Color(0xFFA8A29E),
        outlineVariant = Color(0xFFD6CFC2),
    )

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = CharcoalCard.copy(alpha = 0.80f),
                glassBorder = BonePrimary.copy(alpha = 0.16f),
                cardBackgroundOpaque = CharcoalCard,
                textPrimary = BonePrimary,
                textSecondary = WarmMuted,
                rippleColor = BonePrimary.copy(alpha = 0.14f),
                chipSelectedBackground = BonePrimary,
                chipSelectedContent = Color(0xFF1A1612),
                chipUnselectedBackground = CharcoalCard,
                chipUnselectedBorder = BonePrimary.copy(alpha = 0.14f),
                chipUnselectedContent = BonePrimary,
            )
        } else {
            YumaColorScheme(
                glassBackground = Color(0xFFFAF7F2).copy(alpha = 0.84f),
                glassBorder = Color(0xFF292524).copy(alpha = 0.14f),
                cardBackgroundOpaque = Color(0xFFECE5D8),
                textPrimary = Color(0xFF1C1917),
                textSecondary = Color(0xFF57534E),
                rippleColor = Color(0xFF292524).copy(alpha = 0.10f),
                chipSelectedBackground = Color(0xFF292524),
                chipSelectedContent = Color(0xFFFAF7F2),
                chipUnselectedBackground = Color(0xFFECE5D8),
                chipUnselectedBorder = Color(0xFF292524).copy(alpha = 0.14f),
                chipUnselectedContent = Color(0xFF292524),
            )
        }
}

/**
 * ZYX Theme System — Ported 1:1 from `henrywizzrd/zyx` (`src/theme/presets.ts`, `pop.ts`, `smokeTones.ts`)
 * Includes translucent Liquid Glass (`58%-65%` alpha so ZYX's live moving background shines through every card!)
 * AND ZYX's signature Neo-Brutalist `Pop` comic look (`2.5dp` ink outline + `4dp` hard offset shadow).
 */
object ZyxPalettes {
    // 1. ZYX AURORA (`presets.ts` `aurora`: `#04101A`, `#0D1D2A`, `#5CF2B0`, `rgba(13,29,42,0.62)`)
    val AuroraDarkScheme: ColorScheme = darkColorScheme(
        primary = Color(0xFF5CF2B0),
        onPrimary = Color(0xFF03140D),
        primaryContainer = Color(0xFF0E3828),
        onPrimaryContainer = Color(0xFFD5FFF0),
        secondary = Color(0xFF2BD9E8),
        onSecondary = Color(0xFF021E24),
        secondaryContainer = Color(0xFF0F2C38),
        onSecondaryContainer = Color(0xFFD4F8FF),
        tertiary = Color(0xFF9B6CFF),
        onTertiary = Color(0xFF1B093B),
        background = Color(0xFF04101A),
        onBackground = Color(0xFFE8FBF3),
        surface = Color(0xFF091824),
        onSurface = Color(0xFFE8FBF3),
        surfaceVariant = Color(0xFF0D1D2A),
        onSurfaceVariant = Color(0xFF8DB3A8),
        surfaceContainerLowest = Color(0xFF020910),
        surfaceContainerLow = Color(0xFF0A1924),
        surfaceContainer = Color(0xFF0D1D2A),
        surfaceContainerHigh = Color(0xFF142938),
        surfaceContainerHighest = Color(0xFF1C3648),
        outline = Color(0xFFA0FFDC).copy(alpha = 0.24f),
        outlineVariant = Color(0xFFA0FFDC).copy(alpha = 0.14f),
        scrim = Color.Black,
    )

    fun auroraYumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = Color(0xFF0D1D2A).copy(alpha = 0.58f),
        glassBorder = Color(0xFFA0FFDC).copy(alpha = 0.24f),
        cardBackgroundOpaque = Color(0xFF0D1D2A),
        textPrimary = Color(0xFFE8FBF3),
        textSecondary = Color(0xFF8DB3A8),
        rippleColor = Color(0xFF5CF2B0).copy(alpha = 0.20f),
        chipSelectedBackground = Color(0xFF5CF2B0),
        chipSelectedContent = Color(0xFF03140D),
        chipUnselectedBackground = Color(0xFF0D1D2A).copy(alpha = 0.62f),
        chipUnselectedBorder = Color(0xFFA0FFDC).copy(alpha = 0.18f),
        chipUnselectedContent = Color(0xFFE8FBF3),
    )

    // 2. ZYX METEOR SHOWER (`presets.ts` `meteor`: `#070B1A`, `#141B36`, `#9DB4FF`, `rgba(20,27,54,0.62)`)
    val MeteorDarkScheme: ColorScheme = darkColorScheme(
        primary = Color(0xFF9DB4FF),
        onPrimary = Color(0xFF0A0F24),
        primaryContainer = Color(0xFF1E2952),
        onPrimaryContainer = Color(0xFFE8EDFF),
        secondary = Color(0xFFBDD0FF),
        onSecondary = Color(0xFF0E1633),
        secondaryContainer = Color(0xFF1A2346),
        onSecondaryContainer = Color(0xFFEEF1FF),
        tertiary = Color(0xFFC49BFF),
        onTertiary = Color(0xFF210E3D),
        background = Color(0xFF070B1A),
        onBackground = Color(0xFFEEF1FF),
        surface = Color(0xFF0D132B),
        onSurface = Color(0xFFEEF1FF),
        surfaceVariant = Color(0xFF141B36),
        onSurfaceVariant = Color(0xFF9CA7CC),
        surfaceContainerLowest = Color(0xFF040712),
        surfaceContainerLow = Color(0xFF0F152E),
        surfaceContainer = Color(0xFF141B36),
        surfaceContainerHigh = Color(0xFF1C2547),
        surfaceContainerHighest = Color(0xFF25305B),
        outline = Color(0xFFC8D2FF).copy(alpha = 0.24f),
        outlineVariant = Color(0xFFC8D2FF).copy(alpha = 0.14f),
        scrim = Color.Black,
    )

    fun meteorYumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = Color(0xFF141B36).copy(alpha = 0.58f),
        glassBorder = Color(0xFFC8D2FF).copy(alpha = 0.24f),
        cardBackgroundOpaque = Color(0xFF141B36),
        textPrimary = Color(0xFFEEF1FF),
        textSecondary = Color(0xFF9CA7CC),
        rippleColor = Color(0xFF9DB4FF).copy(alpha = 0.20f),
        chipSelectedBackground = Color(0xFF9DB4FF),
        chipSelectedContent = Color(0xFF0A0F24),
        chipUnselectedBackground = Color(0xFF141B36).copy(alpha = 0.62f),
        chipUnselectedBorder = Color(0xFFC8D2FF).copy(alpha = 0.18f),
        chipUnselectedContent = Color(0xFFEEF1FF),
    )

    // 3. ZYX FLOWING SMOKE (`presets.ts` `smoke` + `smokeTones.ts`: `#120905`, `#2C160B`, `#E8A862`)
    val SmokeDarkScheme: ColorScheme = darkColorScheme(
        primary = Color(0xFFE8A862),
        onPrimary = Color(0xFF1A0E06),
        primaryContainer = Color(0xFF422310),
        onPrimaryContainer = Color(0xFFFFE9CF),
        secondary = Color(0xFFD9B38C),
        onSecondary = Color(0xFF241409),
        secondaryContainer = Color(0xFF331B0E),
        onSecondaryContainer = Color(0xFFFBF4EC),
        tertiary = Color(0xFFFF8099),
        onTertiary = Color(0xFF2B0710),
        background = Color(0xFF120905),
        onBackground = Color(0xFFFBF4EC),
        surface = Color(0xFF1C0E08),
        onSurface = Color(0xFFFBF4EC),
        surfaceVariant = Color(0xFF2C160B),
        onSurfaceVariant = Color(0xFFC9B5A4),
        surfaceContainerLowest = Color(0xFF0B0503),
        surfaceContainerLow = Color(0xFF221109),
        surfaceContainer = Color(0xFF2C160B),
        surfaceContainerHigh = Color(0xFF3A1E10),
        surfaceContainerHighest = Color(0xFF4A2816),
        outline = Color(0xFFFFF0E1).copy(alpha = 0.22f),
        outlineVariant = Color(0xFFFFF0E1).copy(alpha = 0.13f),
        scrim = Color.Black,
    )

    fun smokeYumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = Color(0xFF2C160B).copy(alpha = 0.56f),
        glassBorder = Color(0xFFFFF0E1).copy(alpha = 0.22f),
        cardBackgroundOpaque = Color(0xFF2C160B),
        textPrimary = Color(0xFFFBF4EC),
        textSecondary = Color(0xFFC9B5A4),
        rippleColor = Color(0xFFE8A862).copy(alpha = 0.20f),
        chipSelectedBackground = Color(0xFFE8A862),
        chipSelectedContent = Color(0xFF1A0E06),
        chipUnselectedBackground = Color(0xFF2C160B).copy(alpha = 0.60f),
        chipUnselectedBorder = Color(0xFFFFF0E1).copy(alpha = 0.16f),
        chipUnselectedContent = Color(0xFFFBF4EC),
    )

    // 4. ZYX SAKURA PETALS (`presets.ts` `sakura`: `#FCEFF3`, `#F8DCE5`, `#B83A62`, `#5A2A3C`)
    val SakuraLightScheme: ColorScheme = lightColorScheme(
        primary = Color(0xFFB83A62),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFAD1DF),
        onPrimaryContainer = Color(0xFF421223),
        secondary = Color(0xFF8C3B58),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF8DCE5),
        onSecondaryContainer = Color(0xFF5A2A3C),
        tertiary = Color(0xFFD95B86),
        onTertiary = Color.White,
        background = Color(0xFFFCEFF3),
        onBackground = Color(0xFF5A2A3C),
        surface = Color(0xFFFBE6ED),
        onSurface = Color(0xFF5A2A3C),
        surfaceVariant = Color(0xFFF8DCE5),
        onSurfaceVariant = Color(0xFF7A4860),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFCEAF0),
        surfaceContainer = Color(0xFFF8DCE5),
        surfaceContainerHigh = Color(0xFFF3CFDB),
        surfaceContainerHighest = Color(0xFFECBFD0),
        outline = Color(0xFF5A2A3C).copy(alpha = 0.24f),
        outlineVariant = Color(0xFF5A2A3C).copy(alpha = 0.14f),
        scrim = Color.Black,
    )

    fun sakuraYumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = Color(0xFFFCECF1).copy(alpha = 0.68f),
        glassBorder = Color(0xFFB83A62).copy(alpha = 0.22f),
        cardBackgroundOpaque = Color(0xFFF8DCE5),
        textPrimary = Color(0xFF5A2A3C),
        textSecondary = Color(0xFF7A4860),
        rippleColor = Color(0xFFB83A62).copy(alpha = 0.16f),
        chipSelectedBackground = Color(0xFFB83A62),
        chipSelectedContent = Color.White,
        chipUnselectedBackground = Color(0xFFFCECF1).copy(alpha = 0.72f),
        chipUnselectedBorder = Color(0xFF5A2A3C).copy(alpha = 0.16f),
        chipUnselectedContent = Color(0xFF5A2A3C),
    )

    // 5. ZYX FOREST CANOPY (`presets.ts` `green`: `#1E321E`, `#284228`, `#7ACD57`, `#EAF6E6`)
    val ForestDarkScheme: ColorScheme = darkColorScheme(
        primary = Color(0xFF7ACD57),
        onPrimary = Color(0xFF0D1F0B),
        primaryContainer = Color(0xFF284A24),
        onPrimaryContainer = Color(0xFFE3FBD8),
        secondary = Color(0xFFA6E089),
        onSecondary = Color(0xFF10240D),
        secondaryContainer = Color(0xFF253E25),
        onSecondaryContainer = Color(0xFFEAF6E6),
        tertiary = Color(0xFF5CF2B0),
        onTertiary = Color(0xFF042416),
        background = Color(0xFF152615),
        onBackground = Color(0xFFEAF6E6),
        surface = Color(0xFF1E321E),
        onSurface = Color(0xFFEAF6E6),
        surfaceVariant = Color(0xFF284228),
        onSurfaceVariant = Color(0xFFA6C4A0),
        surfaceContainerLowest = Color(0xFF0F1B0F),
        surfaceContainerLow = Color(0xFF1E321E),
        surfaceContainer = Color(0xFF284228),
        surfaceContainerHigh = Color(0xFF314F31),
        surfaceContainerHighest = Color(0xFF3B5E3B),
        outline = Color(0xFFC8F0BE).copy(alpha = 0.24f),
        outlineVariant = Color(0xFFC8F0BE).copy(alpha = 0.14f),
        scrim = Color.Black,
    )

    fun forestYumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = Color(0xFF284228).copy(alpha = 0.58f),
        glassBorder = Color(0xFFC8F0BE).copy(alpha = 0.24f),
        cardBackgroundOpaque = Color(0xFF284228),
        textPrimary = Color(0xFFEAF6E6),
        textSecondary = Color(0xFFA6C4A0),
        rippleColor = Color(0xFF7ACD57).copy(alpha = 0.20f),
        chipSelectedBackground = Color(0xFF7ACD57),
        chipSelectedContent = Color(0xFF0D1F0B),
        chipUnselectedBackground = Color(0xFF284228).copy(alpha = 0.62f),
        chipUnselectedBorder = Color(0xFFC8F0BE).copy(alpha = 0.18f),
        chipUnselectedContent = Color(0xFFEAF6E6),
    )

    // 6. ZYX NEO-POP STUDIO (`src/theme/pop.ts`: `night` `#161618` / `paper` `#FBFAF5`, `#D4F25A` Acid Lime,
    //    `2.5dp` ink outline + `4dp` hard offset shadow!)
    val PopDarkScheme: ColorScheme = darkColorScheme(
        primary = Color(0xFFD4F25A),
        onPrimary = Color(0xFF111111),
        primaryContainer = Color(0xFF343B16),
        onPrimaryContainer = Color(0xFFF4FCE0),
        secondary = Color(0xFFA98BF5),
        onSecondary = Color(0xFF111111),
        secondaryContainer = Color(0xFF2C2442),
        onSecondaryContainer = Color(0xFFF4F0FF),
        tertiary = Color(0xFFFF9BD0),
        onTertiary = Color(0xFF111111),
        background = Color(0xFF161618),
        onBackground = Color(0xFFF4F4F0),
        surface = Color(0xFF222226),
        onSurface = Color(0xFFF4F4F0),
        surfaceVariant = Color(0xFF2A2A30),
        onSurfaceVariant = Color(0xFFA4A4A0),
        surfaceContainerLowest = Color(0xFF111113),
        surfaceContainerLow = Color(0xFF1C1C20),
        surfaceContainer = Color(0xFF222226),
        surfaceContainerHigh = Color(0xFF2B2B30),
        surfaceContainerHighest = Color(0xFF35353C),
        outline = Color(0xFFF4F4F0),
        outlineVariant = Color(0xFFF4F4F0).copy(alpha = 0.45f),
        scrim = Color.Black,
    )

    val PopLightScheme: ColorScheme = lightColorScheme(
        primary = Color(0xFF4D6600),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD4F25A),
        onPrimaryContainer = Color(0xFF111111),
        secondary = Color(0xFFA98BF5),
        onSecondary = Color(0xFF111111),
        secondaryContainer = Color(0xFFEAE2FF),
        onSecondaryContainer = Color(0xFF111111),
        tertiary = Color(0xFFFF7A59),
        onTertiary = Color(0xFF111111),
        background = Color(0xFFFBFAF5),
        onBackground = Color(0xFF111111),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF111111),
        surfaceVariant = Color(0xFFF2EFE4),
        onSurfaceVariant = Color(0xFF5A5A5A),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFFFFFF),
        surfaceContainer = Color(0xFFFFFFFF),
        surfaceContainerHigh = Color(0xFFF4F1E6),
        surfaceContainerHighest = Color(0xFFE8E4D5),
        outline = Color(0xFF111111),
        outlineVariant = Color(0xFF111111),
        scrim = Color.Black,
    )

    fun popYumaColors(darkTheme: Boolean): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = Color(0xFF222226),
                glassBorder = Color(0xFFF4F4F0),
                cardBackgroundOpaque = Color(0xFF222226),
                textPrimary = Color(0xFFF4F4F0),
                textSecondary = Color(0xFFA4A4A0),
                rippleColor = Color(0xFFD4F25A).copy(alpha = 0.24f),
                chipSelectedBackground = Color(0xFFD4F25A),
                chipSelectedContent = Color(0xFF111111),
                chipUnselectedBackground = Color(0xFF222226),
                chipUnselectedBorder = Color(0xFFF4F4F0),
                chipUnselectedContent = Color(0xFFF4F4F0),
            )
        } else {
            YumaColorScheme(
                glassBackground = Color(0xFFFFFFFF),
                glassBorder = Color(0xFF111111),
                cardBackgroundOpaque = Color(0xFFFFFFFF),
                textPrimary = Color(0xFF111111),
                textSecondary = Color(0xFF5A5A5A),
                rippleColor = Color(0xFFD4F25A).copy(alpha = 0.32f),
                chipSelectedBackground = Color(0xFFD4F25A),
                chipSelectedContent = Color(0xFF111111),
                chipUnselectedBackground = Color(0xFFFFFFFF),
                chipUnselectedBorder = Color(0xFF111111),
                chipUnselectedContent = Color(0xFF111111),
            )
        }
}

val LocalAppThemePreset = staticCompositionLocalOf { AppThemePreset.NOCTYRA }

val AllThemePresetDescriptors: List<ThemePresetDescriptor> = listOf(
    // --- ZYX COMPLETE THEMES (Live Moving Background + Liquid Glass / Neo-Pop) ---
    ThemePresetDescriptor(
        preset = AppThemePreset.ZYX_AURORA,
        title = "ZYX Polar Aurora",
        familyBadge = "ZYX LIVE",
        subtitle = "3-band aurora ribbons + twinkling stars & translucent emerald glass",
        backgroundSwatch = Color(0xFF04101A),
        surfaceSwatch = Color(0xFF0D1D2A),
        accentSwatch = Color(0xFF5CF2B0),
        secondarySwatch = Color(0xFF2BD9E8),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.ZYX_METEOR,
        title = "ZYX Meteor Shower",
        familyBadge = "ZYX LIVE",
        subtitle = "Cross-sparkle starfield + shooting meteors & indigo liquid glass",
        backgroundSwatch = Color(0xFF070B1A),
        surfaceSwatch = Color(0xFF141B36),
        accentSwatch = Color(0xFF9DB4FF),
        secondarySwatch = Color(0xFFC49BFF),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.ZYX_SMOKE,
        title = "ZYX Velvet Smoke",
        familyBadge = "ZYX LIVE",
        subtitle = "Swirling espresso-amber smoke sky & warm translucent glass",
        backgroundSwatch = Color(0xFF120905),
        surfaceSwatch = Color(0xFF2C160B),
        accentSwatch = Color(0xFFE8A862),
        secondarySwatch = Color(0xFFFF8099),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.ZYX_SAKURA,
        title = "ZYX Sakura Drift",
        familyBadge = "ZYX LIVE",
        subtitle = "Drifting cherry blossom petals on frosted petal-pink glass",
        backgroundSwatch = Color(0xFFFCEFF3),
        surfaceSwatch = Color(0xFFF8DCE5),
        accentSwatch = Color(0xFFB83A62),
        secondarySwatch = Color(0xFFD95B86),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.ZYX_FOREST,
        title = "ZYX Canopy Leaves",
        familyBadge = "ZYX LIVE",
        subtitle = "Deep woodland glass (#1E321E) with drifting leaves & #7ACD57 accent",
        backgroundSwatch = Color(0xFF152615),
        surfaceSwatch = Color(0xFF284228),
        accentSwatch = Color(0xFF7ACD57),
        secondarySwatch = Color(0xFF5CF2B0),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.ZYX_POP,
        title = "ZYX Neo-Pop Studio",
        familyBadge = "ZYX POP",
        subtitle = "Bold Archivo type, 2.5dp ink outlines & 4dp hard offset comic shadows",
        backgroundSwatch = Color(0xFF161618),
        surfaceSwatch = Color(0xFF222226),
        accentSwatch = Color(0xFFD4F25A),
        secondarySwatch = Color(0xFFA98BF5),
    ),
    // --- MELO COMPLETE VISUAL SYSTEM ---
    ThemePresetDescriptor(
        preset = AppThemePreset.MELO,
        title = "Melo Monochrome",
        familyBadge = "MELO",
        subtitle = "Doto dot-matrix headers, tight neo-grotesk type & iOS/Nothing monochrome",
        backgroundSwatch = Color(0xFF000000),
        surfaceSwatch = Color(0xFF1C1C1E),
        accentSwatch = Color(0xFFFAFAFA),
        secondarySwatch = Color(0xFF34C77B),
    ),
    // --- MOCHY COMPLETE SKINS (`realidkroo/Mochy-Music` 1:1 Port) ---
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY,
        title = "Mochy Flagship",
        familyBadge = "MOCHY",
        subtitle = "OLED #000 + #131313 78% frosted chrome glass, grain & #E0E0E0 bone ink",
        backgroundSwatch = Color(0xFF000000),
        surfaceSwatch = Color(0xFF131313),
        accentSwatch = Color(0xFFE0E0E0),
        secondarySwatch = Color(0xFF8E8E8E),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_APPLE_DARK,
        title = "Mochy Apple Dark",
        familyBadge = "MOCHY",
        subtitle = "Smoked #1C1C1E dark chrome over velvet black with #FA2D48 crimson",
        backgroundSwatch = Color(0xFF0A0A0C),
        surfaceSwatch = Color(0xFF1C1C1E),
        accentSwatch = Color(0xFFFA2D48),
        secondarySwatch = Color(0xFF64D2FF),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_IPOD,
        title = "Mochy iPod Silver",
        familyBadge = "MOCHY",
        subtitle = "Anodized #E9E9E9 silver body, white Click-Wheel & #3578F6 Aqua LCD",
        backgroundSwatch = Color(0xFFE9E9E9),
        surfaceSwatch = Color(0xFFFFFFFF),
        accentSwatch = Color(0xFF3578F6),
        secondarySwatch = Color(0xFF8A8A8A),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_IPOD_BLACK,
        title = "Mochy iPod Black",
        familyBadge = "MOCHY",
        subtitle = "Gunmetal #1E1E1E anodized body, #2A2A2A black Click-Wheel & Aqua LCD",
        backgroundSwatch = Color(0xFF181819),
        surfaceSwatch = Color(0xFF2A2A2A),
        accentSwatch = Color(0xFF3578F6),
        secondarySwatch = Color(0xFFE0E0E0),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_IPOD_U2,
        title = "Mochy iPod U2",
        familyBadge = "MOCHY",
        subtitle = "Jet black #141415 U2 Special Edition body & #DE2029 crimson Click-Wheel",
        backgroundSwatch = Color(0xFF141415),
        surfaceSwatch = Color(0xFF1E1E20),
        accentSwatch = Color(0xFFDE2029),
        secondarySwatch = Color(0xFFE0E0E0),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_IPOD_DARK,
        title = "Mochy iPod True Dark",
        familyBadge = "MOCHY",
        subtitle = "Pitch #000000 body, #0B0B0B OLED screen & #121212 stealth Click-Wheel",
        backgroundSwatch = Color(0xFF000000),
        surfaceSwatch = Color(0xFF121212),
        accentSwatch = Color(0xFFF2F2F2),
        secondarySwatch = Color(0xFF8A8A8A),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_MIXIT,
        title = "Mochy MixIt DJ",
        familyBadge = "MOCHY",
        subtitle = "Studio #101013 DJ transition deck with #F5D64B Gold & #7BE3FF Beat-Sync",
        backgroundSwatch = Color(0xFF101013),
        surfaceSwatch = Color(0xFF1B1B21),
        accentSwatch = Color(0xFFF5D64B),
        secondarySwatch = Color(0xFF7BE3FF),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_BEDSIDE,
        title = "Mochy Bedside",
        familyBadge = "MOCHY",
        subtitle = "OLED burn-in safe pitch black (#040302) & #FF8A3D nightstand orange",
        backgroundSwatch = Color(0xFF040302),
        surfaceSwatch = Color(0xFF110B07),
        accentSwatch = Color(0xFFFF8A3D),
        secondarySwatch = Color(0xFFFBBF24),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_OUTLINE,
        title = "Mochy Pure Outline",
        familyBadge = "MOCHY",
        subtitle = "Zero-fill pure black surfaces with razor 1dp white ink borders",
        backgroundSwatch = Color(0xFF000000),
        surfaceSwatch = Color(0xFF050506),
        accentSwatch = Color(0xFFF4F4F6),
        secondarySwatch = Color(0xFFA1A1AA),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_TERMINAL,
        title = "Mochy Terminal TTY0",
        familyBadge = "MOCHY",
        subtitle = "P1 green CRT phosphor (#5CFF8A), 0dp square corners & Space Mono",
        backgroundSwatch = Color(0xFF030805),
        surfaceSwatch = Color(0xFF07110B),
        accentSwatch = Color(0xFF5CFF8A),
        secondarySwatch = Color(0xFF34D399),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_AMBER,
        title = "Mochy Amber CRT",
        familyBadge = "MOCHY",
        subtitle = "Warm P3 amber phosphor (#FFB340), 0dp square corners & Space Mono",
        backgroundSwatch = Color(0xFF090602),
        surfaceSwatch = Color(0xFF130C04),
        accentSwatch = Color(0xFFFFB340),
        secondarySwatch = Color(0xFFFB923C),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_BLUSH,
        title = "Mochy Sakura",
        familyBadge = "MOCHY",
        subtitle = "Frosted #131313 chrome glass with soft #F4B8E4 pastel sakura blush",
        backgroundSwatch = Color(0xFF050506),
        surfaceSwatch = Color(0xFF131313),
        accentSwatch = Color(0xFFF4B8E4),
        secondarySwatch = Color(0xFFC7D2FE),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_PAPER,
        title = "Mochy Paper Receipt",
        familyBadge = "MOCHY",
        subtitle = "Tactile #F2F0EA warm receipt paper & #191919 sumi ink (no blur)",
        backgroundSwatch = Color(0xFFF2ECE1),
        surfaceSwatch = Color(0xFFFAF7F2),
        accentSwatch = Color(0xFF191919),
        secondarySwatch = Color(0xFF57534E),
    ),
    // --- NOCTYRA / BITCHORD / DYNAMIC ---
    ThemePresetDescriptor(
        preset = AppThemePreset.NOCTYRA,
        title = "Flacore Amethyst",
        familyBadge = "FLACORE",
        subtitle = "Midnight obsidian (#080910) with electric amethyst (#9B8AFB)",
        backgroundSwatch = Color(0xFF080910),
        surfaceSwatch = Color(0xFF15192B),
        accentSwatch = Color(0xFF9B8AFB),
        secondarySwatch = Color(0xFF67E8F9),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.BITCHORD,
        title = "BitChord Crimson",
        familyBadge = "BITCHORD",
        subtitle = "AMOLED pitch black with signature #FA2D48 crimson-rose accent",
        backgroundSwatch = Color(0xFF000000),
        surfaceSwatch = Color(0xFF1C1C1E),
        accentSwatch = Color(0xFFFA2D48),
        secondarySwatch = Color(0xFFFF6482),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.DYNAMIC,
        title = "Dynamic You",
        familyBadge = "M3",
        subtitle = "Adaptive Material You palette from album cover or wallpaper",
        backgroundSwatch = Color(0xFF10131A),
        surfaceSwatch = Color(0xFF1E2433),
        accentSwatch = Color(0xFFA8C7FA),
        secondarySwatch = Color(0xFFD0BCFF),
    ),
)

fun AppThemePreset.descriptor(): ThemePresetDescriptor =
    AllThemePresetDescriptors.firstOrNull { it.preset == this } ?: AllThemePresetDescriptors.first()

fun resolvePresetColorScheme(
    preset: AppThemePreset,
    darkTheme: Boolean,
): ColorScheme? {
    val effectiveDark = preset.resolveEffectiveDarkTheme(darkTheme)
    return when (preset) {
        AppThemePreset.NOCTYRA -> if (effectiveDark) NoctyraPalette.DarkColorScheme else NoctyraPalette.LightColorScheme
        AppThemePreset.MOCHY -> MochyPalette.DarkColorScheme
        AppThemePreset.MOCHY_APPLE_DARK -> MochyAppleDarkPalette.DarkColorScheme
        AppThemePreset.MOCHY_IPOD -> MochyIpodPalette.SilverLightScheme
        AppThemePreset.MOCHY_IPOD_BLACK -> MochyIpodPalette.ClassicBlackScheme
        AppThemePreset.MOCHY_IPOD_U2 -> MochyIpodPalette.U2EditionScheme
        AppThemePreset.MOCHY_IPOD_DARK -> MochyIpodPalette.TrueDarkScheme
        AppThemePreset.MOCHY_MIXIT -> MochyMixItPalette.DarkColorScheme
        AppThemePreset.MOCHY_BEDSIDE -> MochyBedsidePalette.DarkColorScheme
        AppThemePreset.MOCHY_OUTLINE -> MochyOutlinePalette.DarkColorScheme
        AppThemePreset.MOCHY_TERMINAL -> MochyTerminalPalette.DarkColorScheme
        AppThemePreset.MOCHY_AMBER -> MochyAmberPalette.DarkColorScheme
        AppThemePreset.MOCHY_BLUSH -> MochyBlushPalette.DarkColorScheme
        AppThemePreset.MOCHY_PAPER -> MochyPaperPalette.LightColorScheme
        AppThemePreset.MELO -> if (effectiveDark) MeloPalette.DarkColorScheme else MeloPalette.LightColorScheme
        AppThemePreset.ZYX_AURORA -> ZyxPalettes.AuroraDarkScheme
        AppThemePreset.ZYX_METEOR -> ZyxPalettes.MeteorDarkScheme
        AppThemePreset.ZYX_SMOKE -> ZyxPalettes.SmokeDarkScheme
        AppThemePreset.ZYX_SAKURA -> ZyxPalettes.SakuraLightScheme
        AppThemePreset.ZYX_FOREST -> ZyxPalettes.ForestDarkScheme
        AppThemePreset.ZYX_POP -> if (effectiveDark) ZyxPalettes.PopDarkScheme else ZyxPalettes.PopLightScheme
        AppThemePreset.BITCHORD -> if (effectiveDark) BitChordPalette.DarkColorScheme else BitChordPalette.LightColorScheme
        AppThemePreset.DYNAMIC -> null
    }
}

fun resolvePresetYumaColors(
    preset: AppThemePreset,
    darkTheme: Boolean,
    colorScheme: ColorScheme,
): YumaColorScheme {
    val effectiveDark = preset.resolveEffectiveDarkTheme(darkTheme)
    return when (preset) {
        AppThemePreset.NOCTYRA -> NoctyraPalette.yumaColors(effectiveDark, colorScheme)
        AppThemePreset.MOCHY -> MochyPalette.yumaColors()
        AppThemePreset.MOCHY_APPLE_DARK -> MochyAppleDarkPalette.yumaColors()
        AppThemePreset.MOCHY_IPOD -> MochyIpodPalette.silverYumaColors()
        AppThemePreset.MOCHY_IPOD_BLACK -> MochyIpodPalette.blackYumaColors()
        AppThemePreset.MOCHY_IPOD_U2 -> MochyIpodPalette.u2YumaColors()
        AppThemePreset.MOCHY_IPOD_DARK -> MochyIpodPalette.trueDarkYumaColors()
        AppThemePreset.MOCHY_MIXIT -> MochyMixItPalette.yumaColors()
        AppThemePreset.MOCHY_BEDSIDE -> MochyBedsidePalette.yumaColors()
        AppThemePreset.MOCHY_OUTLINE -> MochyOutlinePalette.yumaColors()
        AppThemePreset.MOCHY_TERMINAL -> MochyTerminalPalette.yumaColors()
        AppThemePreset.MOCHY_AMBER -> MochyAmberPalette.yumaColors()
        AppThemePreset.MOCHY_BLUSH -> MochyBlushPalette.yumaColors()
        AppThemePreset.MOCHY_PAPER -> MochyPaperPalette.yumaColors(false, colorScheme)
        AppThemePreset.MELO -> MeloPalette.yumaColors(effectiveDark, colorScheme)
        AppThemePreset.ZYX_AURORA -> ZyxPalettes.auroraYumaColors()
        AppThemePreset.ZYX_METEOR -> ZyxPalettes.meteorYumaColors()
        AppThemePreset.ZYX_SMOKE -> ZyxPalettes.smokeYumaColors()
        AppThemePreset.ZYX_SAKURA -> ZyxPalettes.sakuraYumaColors()
        AppThemePreset.ZYX_FOREST -> ZyxPalettes.forestYumaColors()
        AppThemePreset.ZYX_POP -> ZyxPalettes.popYumaColors(effectiveDark)
        AppThemePreset.BITCHORD -> BitChordPalette.yumaColors(effectiveDark, colorScheme)
        AppThemePreset.DYNAMIC ->
            if (colorScheme.background.luminance() < 0.45f) darkYumaColorScheme(colorScheme)
            else lightYumaColorScheme(colorScheme)
    }
}
