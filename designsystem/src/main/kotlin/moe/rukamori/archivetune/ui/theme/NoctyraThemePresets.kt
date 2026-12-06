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

val LocalAppThemePreset = staticCompositionLocalOf { AppThemePreset.NOCTYRA }

fun resolvePresetColorScheme(
    preset: AppThemePreset,
    darkTheme: Boolean,
): ColorScheme? = when (preset) {
    AppThemePreset.NOCTYRA -> null
    AppThemePreset.BITCHORD -> if (darkTheme) BitChordPalette.DarkColorScheme else BitChordPalette.LightColorScheme
    AppThemePreset.MELO -> if (darkTheme) MeloPalette.DarkColorScheme else MeloPalette.LightColorScheme
}

fun resolvePresetYumaColors(
    preset: AppThemePreset,
    darkTheme: Boolean,
    colorScheme: ColorScheme,
): YumaColorScheme = when (preset) {
    AppThemePreset.NOCTYRA -> if (darkTheme) darkYumaColorScheme(colorScheme) else lightYumaColorScheme(colorScheme)
    AppThemePreset.BITCHORD -> BitChordPalette.yumaColors(darkTheme, colorScheme)
    AppThemePreset.MELO -> MeloPalette.yumaColors(darkTheme, colorScheme)
}
