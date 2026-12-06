/*
 * Noctyra Music (2026)
 * Theme presets adapted from:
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

/**
 * BitChord Theme Tokens (ported from kushagrasinghx/BitChord Theme.kt)
 * Crimson-rose signature accent (#FA2D48) over pitch-black AMOLED & Apple-Music stepped neutrals.
 */
object BitChordPalette {
    val AccentRed = Color(0xFFFA2D48)
    val AccentRedSoft = Color(0xFFFF5E73)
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
            YumaColorScheme(
                glassBackground = Color.White.copy(alpha = 0.82f),
                glassBorder = Color(0xFFD8D8DC),
                cardBackgroundOpaque = Color(0xFFFFFFFF),
                textPrimary = Color(0xFF111111),
                textSecondary = Color(0xFF6E6E73),
                rippleColor = scheme.primary.copy(alpha = 0.14f),
                chipSelectedBackground = scheme.primary,
                chipSelectedContent = Color.White,
                chipUnselectedBackground = Color(0xFFE5E5EA),
                chipUnselectedBorder = Color(0xFFD1D1D6),
                chipUnselectedContent = Color(0xFF3C3C43),
            )
        }
}

/**
 * Melo Theme Tokens (ported from aarush-io/melo MeloColors.kt & Theme.kt)
 * Mint-emerald luminous accent (#8FE3BC) over deep obsidian (#0B0B0C) & cool glass containers.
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
        surfaceVariant = Color(0xFFE0E9E4),
        onSurfaceVariant = Color(0xFF56655F),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF2F6F4),
        surfaceContainer = Color(0xFFEAEFEA),
        surfaceContainerHigh = Color(0xFFDFE7E2),
        surfaceContainerHighest = Color(0xFFD3DDD7),
        outline = Color(0xFFB5C4BC),
        outlineVariant = Color(0xFFCBD8D1),
        scrim = Color(0xFF000000),
    )

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = Color(0xFF181C1F).copy(alpha = 0.72f),
                glassBorder = MintAccent.copy(alpha = 0.18f),
                cardBackgroundOpaque = Color(0xFF121517),
                textPrimary = Color(0xFFF3F6F4),
                textSecondary = Color(0xFF93A19B),
                rippleColor = MintAccent.copy(alpha = 0.18f),
                chipSelectedBackground = MintAccent,
                chipSelectedContent = Color(0xFF062116),
                chipUnselectedBackground = Color(0xFF181C1F).copy(alpha = 0.85f),
                chipUnselectedBorder = MintAccent.copy(alpha = 0.14f),
                chipUnselectedContent = Color(0xFFC5D4CE),
            )
        } else {
            YumaColorScheme(
                glassBackground = Color.White.copy(alpha = 0.78f),
                glassBorder = MintAccentDeep.copy(alpha = 0.18f),
                cardBackgroundOpaque = Color.White,
                textPrimary = Color(0xFF101412),
                textSecondary = Color(0xFF56655F),
                rippleColor = scheme.primary.copy(alpha = 0.14f),
                chipSelectedBackground = scheme.primary,
                chipSelectedContent = Color.White,
                chipUnselectedBackground = Color(0xFFE0E9E4),
                chipUnselectedBorder = Color(0xFFCBD8D1),
                chipUnselectedContent = Color(0xFF3B5449),
            )
        }
}

@Immutable
data class MeloSemanticColors(
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val separator: Color,
    val controlFill: Color,
    val selectedFill: Color,
    val artworkOutline: Color,
)

/**
 * Noctyra Signature Theme Tokens
 * Deep Nocturnal Obsidian (#07080F) + Luminous Amethyst (#A78BFA) & Stellar Cyan (#38BDF8) glass.
 */
object NoctyraPalette {
    val AmethystPrimary = Color(0xFFA78BFA)
    val CyanTertiary = Color(0xFF38BDF8)
    val MidnightBg = Color(0xFF07080F)

    val DarkColorScheme: ColorScheme = darkColorScheme(
        primary = AmethystPrimary,
        onPrimary = Color(0xFF140933),
        primaryContainer = Color(0xFF2B1F52),
        onPrimaryContainer = Color(0xFFEDE9FE),
        secondary = Color(0xFFC4B5FD),
        onSecondary = Color(0xFF1E1638),
        secondaryContainer = Color(0xFF221E35),
        onSecondaryContainer = Color(0xFFE9D5FF),
        tertiary = CyanTertiary,
        onTertiary = Color(0xFF042436),
        tertiaryContainer = Color(0xFF0E344B),
        onTertiaryContainer = Color(0xFFE0F2FE),
        background = MidnightBg,
        onBackground = Color(0xFFF5F3FF),
        surface = Color(0xFF0B0D17),
        onSurface = Color(0xFFF5F3FF),
        surfaceVariant = Color(0xFF171A2B),
        onSurfaceVariant = Color(0xFFA5ACC7),
        surfaceContainerLowest = Color(0xFF05060B),
        surfaceContainerLow = Color(0xFF0F1220),
        surfaceContainer = Color(0xFF15192B),
        surfaceContainerHigh = Color(0xFF1E233A),
        surfaceContainerHighest = Color(0xFF282F4B),
        outline = Color(0xFF475075),
        outlineVariant = Color(0xFF2C3350),
        scrim = Color(0xFF000000),
    )

    val LightColorScheme: ColorScheme = lightColorScheme(
        primary = Color(0xFF6D28D9),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEDE9FE),
        onPrimaryContainer = Color(0xFF2E1065),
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
 * Mochy Theme Tokens (ported from realidkroo/Mochy-Music `FrostedGlass.kt` & `LookTheme.kt`)
 * `#131313` @ `78%` frosted chrome glass, `5%` white inner hairline border, warm mochi-ivory ink.
 */
object MochyPalette {
    val MochiChrome = Color(0xFF131313)
    val MochiInk = Color(0xFFF5F5F7)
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
        tertiaryContainer = Color(0xFF262B3D),
        onTertiaryContainer = Color(0xFFE0E7FF),
        background = Color(0xFF0A0A0B),
        onBackground = MochiInk,
        surface = MochiChrome,
        onSurface = MochiInk,
        surfaceVariant = Color(0xFF1C1C1E),
        onSurfaceVariant = Color(0xFF9E9EA6),
        surfaceContainerLowest = Color(0xFF060607),
        surfaceContainerLow = MochiChrome,
        surfaceContainer = Color(0xFF19191B),
        surfaceContainerHigh = Color(0xFF232326),
        surfaceContainerHighest = Color(0xFF2E2E32),
        outline = Color.White.copy(alpha = 0.14f),
        outlineVariant = Color.White.copy(alpha = 0.06f),
        scrim = Color.Black,
    )

    val LightColorScheme: ColorScheme = lightColorScheme(
        primary = Color(0xFF9D174D),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFCE7F3),
        onPrimaryContainer = Color(0xFF500724),
        secondary = Color(0xFF3F3F46),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE4E4E7),
        onSecondaryContainer = Color(0xFF18181B),
        background = Color(0xFFFAFAFB),
        onBackground = Color(0xFF121214),
        surface = Color(0xFFF4F4F6),
        onSurface = Color(0xFF121214),
        surfaceVariant = Color(0xFFE4E4E7),
        onSurfaceVariant = Color(0xFF52525B),
    )

    fun yumaColors(darkTheme: Boolean, scheme: ColorScheme): YumaColorScheme =
        if (darkTheme) {
            YumaColorScheme(
                glassBackground = MochiChrome.copy(alpha = 0.78f),
                glassBorder = Color.White.copy(alpha = 0.07f),
                cardBackgroundOpaque = MochiChrome,
                textPrimary = MochiInk,
                textSecondary = Color(0xFF9E9EA6),
                rippleColor = Color.White.copy(alpha = 0.12f),
                chipSelectedBackground = MochiInk,
                chipSelectedContent = Color(0xFF111113),
                chipUnselectedBackground = MochiChrome.copy(alpha = 0.78f),
                chipUnselectedBorder = Color.White.copy(alpha = 0.06f),
                chipUnselectedContent = Color(0xFFD4D4D8),
            )
        } else {
            lightYumaColorScheme(scheme)
        }
}

val LocalAppThemePreset = staticCompositionLocalOf { AppThemePreset.NOCTYRA }

fun resolvePresetColorScheme(
    preset: AppThemePreset,
    darkTheme: Boolean,
): ColorScheme? = when (preset) {
    AppThemePreset.NOCTYRA -> if (darkTheme) NoctyraPalette.DarkColorScheme else NoctyraPalette.LightColorScheme
    AppThemePreset.MOCHY -> if (darkTheme) MochyPalette.DarkColorScheme else MochyPalette.LightColorScheme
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
    AppThemePreset.BITCHORD -> BitChordPalette.yumaColors(darkTheme, colorScheme)
    AppThemePreset.MELO -> MeloPalette.yumaColors(darkTheme, colorScheme)
    AppThemePreset.DYNAMIC -> if (darkTheme) darkYumaColorScheme(colorScheme) else lightYumaColorScheme(colorScheme)
}
