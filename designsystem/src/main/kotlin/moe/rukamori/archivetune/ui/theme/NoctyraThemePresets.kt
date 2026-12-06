/*
 * Noctyra Music (2026)
 * Complete Theme & Look System ported from:
 * - Mochy-Music (https://github.com/realidkroo/Mochy-Music):
 *     Theme.kt, FrostedGlass.kt, LookTheme.kt, SkinTheme.kt, MixItTheme.kt, IpodLook.kt
 * - BitChord (https://github.com/kushagrasinghx/BitChord) — GPL-3.0
 * - Melo (https://github.com/aarush-io/melo) — GPL-3.0
 */

package moe.rukamori.archivetune.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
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
 * BitChord Theme Tokens (ported from kushagrasinghx/BitChord Theme.kt)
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
                glassBackground = Color(0xFF1C1C1E).copy(alpha = 0.76f),
                glassBorder = Color(0xFF38383A).copy(alpha = 0.72f),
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
 * Melo Theme Tokens (ported from aarush-io/melo MeloColors.kt)
 */
object MeloPalette {
    val MintAccent = Color(0xFF8FE3BC)
    val MintAccentDeep = Color(0xFF1E8E63)
    val MintContainerDark = Color(0xFF153326)
    val MintContainerLight = Color(0xFFCFF7E3)
    val ObsidianBackground = Color(0xFF0B0B0C)
    val ObsidianSurface = Color(0xFF111315)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = MintAccent,
        onPrimary = Color(0xFF062116),
        primaryContainer = MintContainerDark,
        onPrimaryContainer = Color(0xFFBDF5DA),
        secondary = Color(0xFFB4CFC2),
        onSecondary = Color(0xFF12261D),
        secondaryContainer = Color(0xFF1F2B26),
        onSecondaryContainer = Color(0xFFD7EFE3),
        tertiary = Color(0xFF9AD9E8),
        onTertiary = Color(0xFF07252C),
        tertiaryContainer = Color(0xFF173138),
        onTertiaryContainer = Color(0xFFC9F0FA),
        background = ObsidianBackground,
        onBackground = Color(0xFFF3F6F4),
        surface = ObsidianSurface,
        onSurface = Color(0xFFF3F6F4),
        surfaceVariant = Color(0xFF1B2023),
        onSurfaceVariant = Color(0xFF93A19B),
        surfaceContainerLowest = Color(0xFF070809),
        surfaceContainerLow = Color(0xFF121517),
        surfaceContainer = Color(0xFF181C1F),
        surfaceContainerHigh = Color(0xFF21272B),
        surfaceContainerHighest = Color(0xFF2C3439),
        outline = Color(0xFF3E4A45),
        outlineVariant = Color(0xFF28312E),
        scrim = Color(0xFF000000),
        inverseSurface = Color(0xFFF3F6F4),
        inverseOnSurface = Color(0xFF111315),
        inversePrimary = MintAccentDeep,
    )

    val LightColorScheme: ColorScheme = lightColorScheme(
        primary = MintAccentDeep,
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = MintContainerLight,
        onPrimaryContainer = Color(0xFF05291A),
        secondary = Color(0xFF3B5449),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFDBEBE3),
        onSecondaryContainer = Color(0xFF13261E),
        tertiary = Color(0xFF236473),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFCBEBF4),
        onTertiaryContainer = Color(0xFF052128),
        background = Color(0xFFF6F9F7),
        onBackground = Color(0xFF101412),
        surface = Color(0xFFEEF3F0),
        onSurface = Color(0xFF101412),
        surfaceVariant = Color(0xFFDFE8E3),
        onSurfaceVariant = Color(0xFF52635B),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF2F6F4),
        surfaceContainer = Color(0xFFE9F0EC),
        surfaceContainerHigh = Color(0xFFE0E9E4),
        surfaceContainerHighest = Color(0xFFD5E1DB),
        outline = Color(0xFFB5C5BD),
        outlineVariant = Color(0xFFD0DDD6),
        scrim = Color(0xFF000000),
    )

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = Color(0xFF181C1F).copy(alpha = 0.78f),
                glassBorder = MintAccent.copy(alpha = 0.18f),
                cardBackgroundOpaque = Color(0xFF121517),
                textPrimary = Color(0xFFF3F6F4),
                textSecondary = Color(0xFF93A19B),
                rippleColor = MintAccent.copy(alpha = 0.18f),
                chipSelectedBackground = MintAccent,
                chipSelectedContent = Color(0xFF062116),
                chipUnselectedBackground = Color(0xFF181C1F),
                chipUnselectedBorder = Color(0xFF28312E),
                chipUnselectedContent = Color(0xFFD7EFE3),
            )
        } else {
            lightYumaColorScheme(scheme)
        }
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
                glassBackground = Color(0xFF15192B).copy(alpha = 0.76f),
                glassBorder = AmethystPrimary.copy(alpha = 0.22f),
                cardBackgroundOpaque = Color(0xFF0F1220),
                textPrimary = Color(0xFFF5F3FF),
                textSecondary = Color(0xFFA5ACC7),
                rippleColor = AmethystPrimary.copy(alpha = 0.20f),
                chipSelectedBackground = AmethystPrimary,
                chipSelectedContent = Color(0xFF12082E),
                chipUnselectedBackground = Color(0xFF15192B).copy(alpha = 0.85f),
                chipUnselectedBorder = AmethystPrimary.copy(alpha = 0.16f),
                chipUnselectedContent = Color(0xFFDDD6FE),
            )
        } else {
            lightYumaColorScheme(scheme)
        }
}

/**
 * 1. MOCHY GRAPHITE CHROME — Exact default from `realidkroo/Mochy-Music` (`Theme.kt` + `FrostedGlass.kt`)
 * Pure `#000000` background, `#131313` @ `78%` frosted chrome glass, `#E0E0E0` Bone primary,
 * `#8E8E8E` muted, `5%` inner white hairline borders.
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
        outline = Color.White.copy(alpha = 0.14f),
        outlineVariant = Color.White.copy(alpha = 0.06f),
        scrim = Color.Black,
    )

    val LightColorScheme: ColorScheme = lightColorScheme(
        primary = Color(0xFF18181B),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE4E4E7),
        onPrimaryContainer = Color(0xFF09090B),
        secondary = Color(0xFF3F3F46),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFECECEF),
        onSecondaryContainer = Color(0xFF18181B),
        background = Color(0xFFFAFAFB),
        onBackground = Color(0xFF0E0E10),
        surface = Color(0xFFF4F4F6),
        onSurface = Color(0xFF0E0E10),
        surfaceVariant = Color(0xFFE4E4E7),
        onSurfaceVariant = Color(0xFF63636B),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF6F6F8),
        surfaceContainer = Color(0xFFEEEEF1),
        surfaceContainerHigh = Color(0xFFE4E4E8),
        surfaceContainerHighest = Color(0xFFD8D8DE),
        outline = Color(0xFFC4C4CC),
        outlineVariant = Color(0xFFE0E0E6),
    )

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = FrostedChrome.copy(alpha = 0.78f),
                glassBorder = Color.White.copy(alpha = 0.06f),
                cardBackgroundOpaque = FrostedChrome,
                textPrimary = CrispWhite,
                textSecondary = MutedGrey,
                rippleColor = Color.White.copy(alpha = 0.12f),
                chipSelectedBackground = BoneInk,
                chipSelectedContent = Color(0xFF0A0A0B),
                chipUnselectedBackground = FrostedChrome.copy(alpha = 0.82f),
                chipUnselectedBorder = Color.White.copy(alpha = 0.06f),
                chipUnselectedContent = Color(0xFFD4D4D8),
            )
        } else {
            lightYumaColorScheme(scheme)
        }
}

/**
 * 2. MOCHY PURE INK OUTLINE — Ported from `LookTheme.pureOutline` (`realidkroo/Mochy-Music`)
 * Zero-wash `#000000` pure black cards & surfaces, crisp high-contrast `#F2F2F2` ink strokes
 * (`glassBorder = 0.68f`), industrial razor contrast.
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
        outline = InkWhite.copy(alpha = 0.72f),
        outlineVariant = InkWhite.copy(alpha = 0.36f),
        scrim = Color.Black,
    )

    val LightColorScheme: ColorScheme = lightColorScheme(
        primary = Color.Black,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF0F0F2),
        onPrimaryContainer = Color.Black,
        secondary = Color(0xFF18181B),
        onSecondary = Color.White,
        secondaryContainer = Color.White,
        onSecondaryContainer = Color.Black,
        background = Color.White,
        onBackground = Color.Black,
        surface = Color.White,
        onSurface = Color.Black,
        surfaceVariant = Color(0xFFF8F8FA),
        onSurfaceVariant = Color(0xFF3F3F46),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color.White,
        surfaceContainer = Color(0xFFFAFAFB),
        surfaceContainerHigh = Color(0xFFF4F4F5),
        surfaceContainerHighest = Color(0xFFEAEAEF),
        outline = Color.Black.copy(alpha = 0.78f),
        outlineVariant = Color.Black.copy(alpha = 0.32f),
    )

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = Color.Black.copy(alpha = 0.94f),
                glassBorder = InkWhite.copy(alpha = 0.65f),
                cardBackgroundOpaque = Color(0xFF040405),
                textPrimary = InkWhite,
                textSecondary = InkMuted,
                rippleColor = InkWhite.copy(alpha = 0.16f),
                chipSelectedBackground = InkWhite,
                chipSelectedContent = Color.Black,
                chipUnselectedBackground = Color.Black,
                chipUnselectedBorder = InkWhite.copy(alpha = 0.52f),
                chipUnselectedContent = InkWhite,
            )
        } else {
            YumaColorScheme(
                glassBackground = Color.White.copy(alpha = 0.96f),
                glassBorder = Color.Black.copy(alpha = 0.68f),
                cardBackgroundOpaque = Color.White,
                textPrimary = Color.Black,
                textSecondary = Color(0xFF3F3F46),
                rippleColor = Color.Black.copy(alpha = 0.12f),
                chipSelectedBackground = Color.Black,
                chipSelectedContent = Color.White,
                chipUnselectedBackground = Color.White,
                chipUnselectedBorder = Color.Black.copy(alpha = 0.55f),
                chipUnselectedContent = Color.Black,
            )
        }
}

/**
 * 3. MOCHY TERMINAL TTY0 PHOSPHOR — Ported from `SkinTheme.kt` (`ThemeLyrics.Terminal`, `SquareShapes`)
 * P1 green CRT phosphor (`#5CFF8A`) over deep cathode screen (`#030805`), sharp `0.dp` corners & monospace font.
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
        outline = PhosphorGreen.copy(alpha = 0.55f),
        outlineVariant = PhosphorGreen.copy(alpha = 0.24f),
        scrim = Color.Black,
    )

    fun yumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = CathodeSurface.copy(alpha = 0.90f),
        glassBorder = PhosphorGreen.copy(alpha = 0.48f),
        cardBackgroundOpaque = CathodeSurface,
        textPrimary = Color(0xFFD9FFE4),
        textSecondary = PhosphorDim,
        rippleColor = PhosphorGreen.copy(alpha = 0.20f),
        chipSelectedBackground = PhosphorGreen,
        chipSelectedContent = Color(0xFF021A09),
        chipUnselectedBackground = CathodeSurface,
        chipUnselectedBorder = PhosphorGreen.copy(alpha = 0.36f),
        chipUnselectedContent = PhosphorGreen,
    )
}

/**
 * 4. MOCHY TERMINAL TTY1 AMBER CRT — Warm P3 amber phosphor (`#FFB340`) over `#090602` CRT glass.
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
        outline = PhosphorAmber.copy(alpha = 0.55f),
        outlineVariant = PhosphorAmber.copy(alpha = 0.24f),
        scrim = Color.Black,
    )

    fun yumaColors(): YumaColorScheme = YumaColorScheme(
        glassBackground = AmberSurface.copy(alpha = 0.90f),
        glassBorder = PhosphorAmber.copy(alpha = 0.48f),
        cardBackgroundOpaque = AmberSurface,
        textPrimary = Color(0xFFFFEDD2),
        textSecondary = AmberDim,
        rippleColor = PhosphorAmber.copy(alpha = 0.20f),
        chipSelectedBackground = PhosphorAmber,
        chipSelectedContent = Color(0xFF241300),
        chipUnselectedBackground = AmberSurface,
        chipUnselectedBorder = PhosphorAmber.copy(alpha = 0.36f),
        chipUnselectedContent = PhosphorAmber,
    )
}

/**
 * 5. MOCHY MIXIT STUDIO — Ported from `MixItTheme.kt` (`realidkroo/Mochy-Music`)
 * Dual-deck DJ booth obsidian (`#08080D`) with Deck-A neon rose (`#FF4D79`) & Deck-B electric cyan (`#4DE8FF`).
 */
object MochyMixItPalette {
    val DeckRose = Color(0xFFFF4D79)
    val DeckCyan = Color(0xFF4DE8FF)
    val BoothBg = Color(0xFF07070C)
    val BoothChrome = Color(0xFF12131C)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = DeckRose,
        onPrimary = Color(0xFF29000B),
        primaryContainer = Color(0xFF3B1020),
        onPrimaryContainer = Color(0xFFFFD9E1),
        secondary = DeckCyan,
        onSecondary = Color(0xFF00262D),
        secondaryContainer = Color(0xFF102A33),
        onSecondaryContainer = Color(0xFFC7F7FF),
        tertiary = Color(0xFFC084FC),
        onTertiary = Color(0xFF240A3D),
        background = BoothBg,
        onBackground = Color(0xFFF6F6FA),
        surface = BoothBg,
        onSurface = Color(0xFFF6F6FA),
        surfaceVariant = Color(0xFF191B28),
        onSurfaceVariant = Color(0xFF9CA0B8),
        surfaceContainerLowest = Color(0xFF040407),
        surfaceContainerLow = BoothChrome,
        surfaceContainer = Color(0xFF171824),
        surfaceContainerHigh = Color(0xFF202232),
        surfaceContainerHighest = Color(0xFF2B2E42),
        outline = DeckRose.copy(alpha = 0.34f),
        outlineVariant = Color.White.copy(alpha = 0.08f),
        scrim = Color.Black,
    )

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = BoothChrome.copy(alpha = 0.82f),
                glassBorder = DeckRose.copy(alpha = 0.24f),
                cardBackgroundOpaque = BoothChrome,
                textPrimary = Color(0xFFF6F6FA),
                textSecondary = Color(0xFF9CA0B8),
                rippleColor = DeckRose.copy(alpha = 0.20f),
                chipSelectedBackground = DeckRose,
                chipSelectedContent = Color.White,
                chipUnselectedBackground = BoothChrome,
                chipUnselectedBorder = DeckCyan.copy(alpha = 0.22f),
                chipUnselectedContent = Color(0xFFE2E5F4),
            )
        } else {
            lightYumaColorScheme(scheme)
        }
}

/**
 * 6. MOCHY CLASSIC CLICKWHEEL (iPod Look) — Ported from `IpodLook.kt` (`realidkroo/Mochy-Music`)
 * Anodized aluminum / graphite chassis + signature classic LCD backlight blue (`#3A82F7`).
 */
object MochyIpodPalette {
    val LcdBlue = Color(0xFF3A82F7)
    val AnodizedDark = Color(0xFF0E1014)
    val ClickWheelDark = Color(0xFF181B21)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = LcdBlue,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF162C52),
        onPrimaryContainer = Color(0xFFD8E6FF),
        secondary = Color(0xFF94A3B8),
        onSecondary = Color(0xFF0F172A),
        secondaryContainer = Color(0xFF1E2430),
        onSecondaryContainer = Color(0xFFE2E8F0),
        tertiary = Color(0xFF38BDF8),
        onTertiary = Color(0xFF052436),
        background = AnodizedDark,
        onBackground = Color(0xFFF1F5F9),
        surface = AnodizedDark,
        onSurface = Color(0xFFF1F5F9),
        surfaceVariant = ClickWheelDark,
        onSurfaceVariant = Color(0xFF94A3B8),
        surfaceContainerLowest = Color(0xFF08090C),
        surfaceContainerLow = ClickWheelDark,
        surfaceContainer = Color(0xFF1E222A),
        surfaceContainerHigh = Color(0xFF272C36),
        surfaceContainerHighest = Color(0xFF323845),
        outline = Color(0xFF475569),
        outlineVariant = Color(0xFF29313D),
    )

    val LightColorScheme: ColorScheme = lightColorScheme(
        primary = Color(0xFF2563EB),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF0B2559),
        secondary = Color(0xFF475569),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE2E8F0),
        onSecondaryContainer = Color(0xFF0F172A),
        background = Color(0xFFE9EDF2),
        onBackground = Color(0xFF0F172A),
        surface = Color(0xFFF3F6F9),
        onSurface = Color(0xFF0F172A),
        surfaceVariant = Color(0xFFDCE3EC),
        onSurfaceVariant = Color(0xFF475569),
    )

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = ClickWheelDark.copy(alpha = 0.84f),
                glassBorder = Color.White.copy(alpha = 0.12f),
                cardBackgroundOpaque = ClickWheelDark,
                textPrimary = Color(0xFFF1F5F9),
                textSecondary = Color(0xFF94A3B8),
                rippleColor = LcdBlue.copy(alpha = 0.20f),
                chipSelectedBackground = LcdBlue,
                chipSelectedContent = Color.White,
                chipUnselectedBackground = ClickWheelDark,
                chipUnselectedBorder = Color.White.copy(alpha = 0.10f),
                chipUnselectedContent = Color(0xFFE2E8F0),
            )
        } else {
            lightYumaColorScheme(scheme)
        }
}

/**
 * 7. MOCHY SAKURA BLUSH — Frosted `#131313` chrome glass + soft pastel sakura mochi-blush (`#F4B8E4`).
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
        outline = MochiBlush.copy(alpha = 0.24f),
        outlineVariant = Color.White.copy(alpha = 0.07f),
    )

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = MochiChrome.copy(alpha = 0.78f),
                glassBorder = MochiBlush.copy(alpha = 0.18f),
                cardBackgroundOpaque = MochiChrome,
                textPrimary = MochiInk,
                textSecondary = Color(0xFFA19CA2),
                rippleColor = MochiBlush.copy(alpha = 0.18f),
                chipSelectedBackground = MochiBlush,
                chipSelectedContent = Color(0xFF261021),
                chipUnselectedBackground = MochiChrome.copy(alpha = 0.80f),
                chipUnselectedBorder = Color.White.copy(alpha = 0.07f),
                chipUnselectedContent = MochiInk,
            )
        } else {
            lightYumaColorScheme(scheme)
        }
}

/**
 * 8. MOCHY WARM BONE PAPER — Editorial parchment bone ink (`#F3EDE2`) over warm espresso charcoal (`#0A0908`).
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
        outlineVariant = BonePrimary.copy(alpha = 0.09f),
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
    )

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = CharcoalCard.copy(alpha = 0.82f),
                glassBorder = BonePrimary.copy(alpha = 0.14f),
                cardBackgroundOpaque = CharcoalCard,
                textPrimary = BonePrimary,
                textSecondary = WarmMuted,
                rippleColor = BonePrimary.copy(alpha = 0.14f),
                chipSelectedBackground = BonePrimary,
                chipSelectedContent = Color(0xFF1A1612),
                chipUnselectedBackground = CharcoalCard,
                chipUnselectedBorder = BonePrimary.copy(alpha = 0.12f),
                chipUnselectedContent = BonePrimary,
            )
        } else {
            lightYumaColorScheme(scheme)
        }
}

val LocalAppThemePreset = staticCompositionLocalOf { AppThemePreset.NOCTYRA }

val AllThemePresetDescriptors: List<ThemePresetDescriptor> = listOf(
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY,
        title = "Mochy Graphite",
        familyBadge = "MOCHY",
        subtitle = "OLED #000 + #131313 frosted chrome glass & #E0E0E0 bone ink",
        backgroundSwatch = Color(0xFF000000),
        surfaceSwatch = Color(0xFF131313),
        accentSwatch = Color(0xFFE0E0E0),
        secondarySwatch = Color(0xFF8E8E8E),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_OUTLINE,
        title = "Mochy Pure Outline",
        familyBadge = "MOCHY",
        subtitle = "Zero-fill pure black surfaces with razor 1px white ink borders",
        backgroundSwatch = Color(0xFF000000),
        surfaceSwatch = Color(0xFF050506),
        accentSwatch = Color(0xFFF4F4F6),
        secondarySwatch = Color(0xFFA1A1AA),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_TERMINAL,
        title = "Mochy Terminal TTY0",
        familyBadge = "MOCHY",
        subtitle = "P1 green CRT phosphor (#5CFF8A), 0dp square corners & monospace",
        backgroundSwatch = Color(0xFF030805),
        surfaceSwatch = Color(0xFF07110B),
        accentSwatch = Color(0xFF5CFF8A),
        secondarySwatch = Color(0xFF34D399),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_AMBER,
        title = "Mochy Amber CRT",
        familyBadge = "MOCHY",
        subtitle = "Warm P3 amber phosphor (#FFB340), 0dp square corners & monospace",
        backgroundSwatch = Color(0xFF090602),
        surfaceSwatch = Color(0xFF130C04),
        accentSwatch = Color(0xFFFFB340),
        secondarySwatch = Color(0xFFFB923C),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_MIXIT,
        title = "Mochy MixIt Club",
        familyBadge = "MOCHY",
        subtitle = "Dual-deck DJ booth obsidian with #FF4D79 rose & #4DE8FF cyan",
        backgroundSwatch = Color(0xFF07070C),
        surfaceSwatch = Color(0xFF12131C),
        accentSwatch = Color(0xFFFF4D79),
        secondarySwatch = Color(0xFF4DE8FF),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MOCHY_IPOD,
        title = "Mochy Clickwheel",
        familyBadge = "MOCHY",
        subtitle = "Anodized slate & brushed aluminum with classic #3A82F7 LCD blue",
        backgroundSwatch = Color(0xFF0E1014),
        surfaceSwatch = Color(0xFF181B21),
        accentSwatch = Color(0xFF3A82F7),
        secondarySwatch = Color(0xFF94A3B8),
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
        title = "Mochy Warm Bone",
        familyBadge = "MOCHY",
        subtitle = "Warm parchment bone ink (#F3EDE2) on espresso charcoal",
        backgroundSwatch = Color(0xFF0A0908),
        surfaceSwatch = Color(0xFF151311),
        accentSwatch = Color(0xFFF3EDE2),
        secondarySwatch = Color(0xFFE5B887),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.NOCTYRA,
        title = "Noctyra Amethyst",
        familyBadge = "NOCTYRA",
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
        preset = AppThemePreset.MELO,
        title = "Melo Mint Glass",
        familyBadge = "MELO",
        subtitle = "Cool obsidian glass (#0B0B0C) with #8FE3BC luminous emerald-mint",
        backgroundSwatch = Color(0xFF0B0B0C),
        surfaceSwatch = Color(0xFF181C1F),
        accentSwatch = Color(0xFF8FE3BC),
        secondarySwatch = Color(0xFF9AD9E8),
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
): ColorScheme? = when (preset) {
    AppThemePreset.NOCTYRA -> if (darkTheme) NoctyraPalette.DarkColorScheme else NoctyraPalette.LightColorScheme
    AppThemePreset.MOCHY -> if (darkTheme) MochyPalette.DarkColorScheme else MochyPalette.LightColorScheme
    AppThemePreset.MOCHY_OUTLINE -> if (darkTheme) MochyOutlinePalette.DarkColorScheme else MochyOutlinePalette.LightColorScheme
    AppThemePreset.MOCHY_TERMINAL -> MochyTerminalPalette.DarkColorScheme
    AppThemePreset.MOCHY_AMBER -> MochyAmberPalette.DarkColorScheme
    AppThemePreset.MOCHY_MIXIT -> if (darkTheme) MochyMixItPalette.DarkColorScheme else MochyPalette.LightColorScheme
    AppThemePreset.MOCHY_IPOD -> if (darkTheme) MochyIpodPalette.DarkColorScheme else MochyIpodPalette.LightColorScheme
    AppThemePreset.MOCHY_BLUSH -> if (darkTheme) MochyBlushPalette.DarkColorScheme else MochyPalette.LightColorScheme
    AppThemePreset.MOCHY_PAPER -> if (darkTheme) MochyPaperPalette.DarkColorScheme else MochyPaperPalette.LightColorScheme
    AppThemePreset.BITCHORD -> if (darkTheme) BitChordPalette.DarkColorScheme else BitChordPalette.LightColorScheme
    AppThemePreset.MELO -> if (darkTheme) MeloPalette.DarkColorScheme else MeloPalette.LightColorScheme
    AppThemePreset.DYNAMIC -> null
}

fun resolvePresetYumaColors(
    preset: AppThemePreset,
    darkTheme: Boolean,
    colorScheme: ColorScheme,
): YumaColorScheme = when (preset) {
    AppThemePreset.NOCTYRA -> NoctyraPalette.yumaColors(darkTheme, colorScheme)
    AppThemePreset.MOCHY -> MochyPalette.yumaColors(darkTheme, colorScheme)
    AppThemePreset.MOCHY_OUTLINE -> MochyOutlinePalette.yumaColors(darkTheme, colorScheme)
    AppThemePreset.MOCHY_TERMINAL -> MochyTerminalPalette.yumaColors()
    AppThemePreset.MOCHY_AMBER -> MochyAmberPalette.yumaColors()
    AppThemePreset.MOCHY_MIXIT -> MochyMixItPalette.yumaColors(darkTheme, colorScheme)
    AppThemePreset.MOCHY_IPOD -> MochyIpodPalette.yumaColors(darkTheme, colorScheme)
    AppThemePreset.MOCHY_BLUSH -> MochyBlushPalette.yumaColors(darkTheme, colorScheme)
    AppThemePreset.MOCHY_PAPER -> MochyPaperPalette.yumaColors(darkTheme, colorScheme)
    AppThemePreset.BITCHORD -> BitChordPalette.yumaColors(darkTheme, colorScheme)
    AppThemePreset.MELO -> MeloPalette.yumaColors(darkTheme, colorScheme)
    AppThemePreset.DYNAMIC -> if (darkTheme) darkYumaColorScheme(colorScheme) else lightYumaColorScheme(colorScheme)
}
