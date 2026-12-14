/*
 * Noctyra Music — 1:1 Verbatim Upstream GitHub Theme Palettes (GPL-3.0-or-later)
 * Sources:
 * - code4nigel/ChordPlay: `composeApp/src/commonMain/kotlin/com/music/bitchord/ui/theme/ChordPlayTheme.kt`
 * - aarush-io/melo: `app/src/main/java/in/melo/ui/theme/MeloBrutal.kt`
 * - ImAxRay/arc: `app/src/main/kotlin/com/metrolist/music/arc/vinyl/VinylArt.kt`
 * - rajendra7169/blazify: `app/src/main/kotlin/com/blazify/music/festival/FestivalLogoArt.kt` & `VinylTurntable.kt`
 * - cosmictaserdev-creator/Convx: `app/src/main/kotlin/com/convx/music/ui/theme/CupertinoColors.kt`
 * - richyrichs-daylab/TrackLab: `app/src/main/java/com/tracklab/audiomix/ui/theme/Theme.kt`
 * - EchoMusicApp/Echo-Music: `app/src/main/kotlin/moe/koiverse/archivetune/dj/CrossmixStyles.kt`
 */

package moe.rukamori.archivetune.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import moe.rukamori.archivetune.constants.AppThemePreset

/**
 * Verbatim `BrutalPalette` from `aarush-io/melo` (`app/src/main/java/in/melo/ui/theme/MeloBrutal.kt`).
 */
object MeloBrutalPalette {
    val Ink = Color(0xFF1A1714)
    val Paper = Color(0xFFFAF6EE)
    val Cream = Color(0xFFF2ECE0)
    val Warm = Color(0xFFE6DFD1)
    val Charcoal = Color(0xFF18161A)
    val Slate = Color(0xFF242128)
    val Plum = Color(0xFF312D37)
    val Cobalt = Color(0xFF2F5BFF)
    val Electric = Color(0xFF7EA0FF)
    val Lime = Color(0xFFB8F23E)
    val Yellow = Color(0xFFFFD84D)
    val Coral = Color(0xFFFF6B3D)
}

private fun buildUpstreamDarkScheme(
    bg: Color,
    surface: Color,
    primary: Color,
    secondary: Color,
    tertiary: Color = lerp(primary, secondary, 0.5f),
    onSurface: Color = Color(0xFFF4F4F6),
    onSurfaceVariant: Color = Color(0xFFB3B6C2),
): ColorScheme {
    val onPrimary = if (primary.luminance() > 0.55f) Color(0xFF0A0B0E) else Color.White
    val onSecondary = if (secondary.luminance() > 0.55f) Color(0xFF0A0B0E) else Color.White
    return darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = lerp(surface, primary, 0.25f),
        onPrimaryContainer = lerp(primary, Color.White, 0.72f),
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = lerp(surface, secondary, 0.22f),
        onSecondaryContainer = lerp(secondary, Color.White, 0.72f),
        tertiary = tertiary,
        onTertiary = if (tertiary.luminance() > 0.55f) Color(0xFF0A0B0E) else Color.White,
        tertiaryContainer = lerp(surface, tertiary, 0.24f),
        onTertiaryContainer = lerp(tertiary, Color.White, 0.72f),
        background = bg,
        onBackground = onSurface,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = lerp(surface, Color.White, 0.08f),
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainerLowest = lerp(bg, Color.Black, 0.35f),
        surfaceContainerLow = lerp(bg, surface, 0.55f),
        surfaceContainer = surface,
        surfaceContainerHigh = lerp(surface, Color.White, 0.06f),
        surfaceContainerHighest = lerp(surface, Color.White, 0.12f),
        outline = Color.White.copy(alpha = 0.22f),
        outlineVariant = Color.White.copy(alpha = 0.10f),
    )
}

private fun buildDarkExpansionYuma(
    surface: Color,
    primary: Color,
    textPrimary: Color,
    textSecondary: Color,
    borderColor: Color,
    glassAlpha: Float = 0.86f,
): YumaColorScheme =
    YumaColorScheme(
        glassSurface = surface.copy(alpha = glassAlpha),
        glassSurfaceSubtle = surface.copy(alpha = (glassAlpha - 0.14f).coerceAtLeast(0.55f)),
        glassSurfaceElevated = lerp(surface, Color.White, 0.08f).copy(alpha = 0.92f),
        glassOverlay = Color.Black.copy(alpha = 0.56f),
        borderSubtle = borderColor,
        borderMedium = borderColor.copy(alpha = (borderColor.alpha + 0.12f).coerceAtMost(1f)),
        borderHighlight = primary.copy(alpha = 0.50f),
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        textTertiary = textSecondary.copy(alpha = 0.68f),
        textDisabled = textSecondary.copy(alpha = 0.38f),
        accentGlow = primary.copy(alpha = 0.30f),
        accentMuted = primary.copy(alpha = 0.18f),
        scrimTop = Color.Black.copy(alpha = 0.45f),
        scrimBottom = Color.Black.copy(alpha = 0.78f),
        surfaceTinted = lerp(surface, primary, 0.12f),
        isDark = true,
    )

private fun buildLightExpansionYuma(
    surface: Color,
    primary: Color,
    ink: Color,
    borderColor: Color = ink.copy(alpha = 0.18f),
): YumaColorScheme =
    YumaColorScheme(
        glassSurface = surface.copy(alpha = 0.94f),
        glassSurfaceSubtle = surface.copy(alpha = 0.84f),
        glassSurfaceElevated = Color.White,
        glassOverlay = ink.copy(alpha = 0.18f),
        borderSubtle = borderColor,
        borderMedium = borderColor.copy(alpha = (borderColor.alpha + 0.16f).coerceAtMost(1f)),
        borderHighlight = primary.copy(alpha = 0.58f),
        textPrimary = ink,
        textSecondary = ink.copy(alpha = 0.72f),
        textTertiary = ink.copy(alpha = 0.52f),
        textDisabled = ink.copy(alpha = 0.34f),
        accentGlow = primary.copy(alpha = 0.24f),
        accentMuted = primary.copy(alpha = 0.14f),
        scrimTop = Color.White.copy(alpha = 0.35f),
        scrimBottom = ink.copy(alpha = 0.12f),
        surfaceTinted = lerp(surface, primary, 0.10f),
        isDark = false,
    )

object NoctyraExpansionPalettes {
    // ── 1. VERBATIM `code4nigel/ChordPlay` (`ChordPlayTheme.kt` lines 55–290) ──

    val ChordPlayCrimsonDark = darkColorScheme(
        primary = Color(0xFFFD3F69),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF5A1025),
        onPrimaryContainer = Color(0xFFFFD9DE),
        secondary = Color(0xFFFF758F),
        onSecondary = Color(0xFF420618),
        secondaryContainer = Color(0xFF3E1824),
        onSecondaryContainer = Color(0xFFFFD9DE),
        tertiary = Color(0xFFA78BFA),
        onTertiary = Color(0xFF28135A),
        tertiaryContainer = Color(0xFF3A246E),
        onTertiaryContainer = Color(0xFFE9DDFF),
        background = Color(0xFF0F080B),
        onBackground = Color(0xFFF6EAEE),
        surface = Color(0xFF170D11),
        onSurface = Color(0xFFF6EAEE),
        surfaceVariant = Color(0xFF29181F),
        onSurfaceVariant = Color(0xFFD6BCC4),
        surfaceContainerLowest = Color(0xFF0A0507),
        surfaceContainerLow = Color(0xFF150C10),
        surfaceContainer = Color(0xFF1D1116),
        surfaceContainerHigh = Color(0xFF27171E),
        surfaceContainerHighest = Color(0xFF331F28),
        outline = Color(0xFF9F848D),
        outlineVariant = Color(0xFF513B43),
    )

    val ChordPlayCrimsonLight = lightColorScheme(
        primary = Color(0xFFD60237),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFD9DE),
        onPrimaryContainer = Color(0xFF40000B),
        secondary = Color(0xFF9C3E53),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFD9DE),
        onSecondaryContainer = Color(0xFF3F0013),
        tertiary = Color(0xFF6B4EA2),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFEBDDFF),
        onTertiaryContainer = Color(0xFF250558),
        background = Color(0xFFFFF8F9),
        onBackground = Color(0xFF23191B),
        surface = Color(0xFFFFF8F9),
        onSurface = Color(0xFF23191B),
        surfaceVariant = Color(0xFFF5DCE0),
        onSurfaceVariant = Color(0xFF534346),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFFF0F2),
        surfaceContainer = Color(0xFFFAEAEC),
        surfaceContainerHigh = Color(0xFFF4E4E7),
        surfaceContainerHighest = Color(0xFFEFDFE1),
        outline = Color(0xFF857376),
        outlineVariant = Color(0xFFD8C1C5),
    )

    val ChordPlayElectricVioletDark = darkColorScheme(
        primary = Color(0xFF7C4DFF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF351B80),
        onPrimaryContainer = Color(0xFFE6DEFF),
        secondary = Color(0xFF00D2D3),
        onSecondary = Color(0xFF003737),
        secondaryContainer = Color(0xFF004F50),
        onSecondaryContainer = Color(0xFF84F6F6),
        tertiary = Color(0xFFFF6AC1),
        onTertiary = Color(0xFF5A0038),
        tertiaryContainer = Color(0xFF7C0050),
        onTertiaryContainer = Color(0xFFFFD8EC),
        background = Color(0xFF0B0C10),
        onBackground = Color(0xFFEAE8F3),
        surface = Color(0xFF12131A),
        onSurface = Color(0xFFEAE8F3),
        surfaceVariant = Color(0xFF222332),
        onSurfaceVariant = Color(0xFFC6C3D8),
        surfaceContainerLowest = Color(0xFF07080C),
        surfaceContainerLow = Color(0xFF101118),
        surfaceContainer = Color(0xFF171822),
        surfaceContainerHigh = Color(0xFF202230),
        surfaceContainerHighest = Color(0xFF2B2D3E),
        outline = Color(0xFF8F8CA3),
        outlineVariant = Color(0xFF454358),
    )

    val ChordPlayElectricVioletLight = lightColorScheme(
        primary = Color(0xFF673AB7),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE8DDFF),
        onPrimaryContainer = Color(0xFF21005E),
        secondary = Color(0xFF00838F),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFB2EBF2),
        onSecondaryContainer = Color(0xFF002022),
        tertiary = Color(0xFFAD1457),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFD8E4),
        onTertiaryContainer = Color(0xFF3E001D),
        background = Color(0xFFF8F9FD),
        onBackground = Color(0xFF1B1B22),
        surface = Color(0xFFF8F9FD),
        onSurface = Color(0xFF1B1B22),
        surfaceVariant = Color(0xFFE4E1F0),
        onSurfaceVariant = Color(0xFF474654),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF2F1FA),
        surfaceContainer = Color(0xFFECEBF5),
        surfaceContainerHigh = Color(0xFFE6E5F0),
        surfaceContainerHighest = Color(0xFFE0DFEA),
        outline = Color(0xFF787686),
        outlineVariant = Color(0xFFC9C5D6),
    )

    val ChordPlaySunsetAmberDark = darkColorScheme(
        primary = Color(0xFFFF9F43),
        onPrimary = Color(0xFF3E1F00),
        primaryContainer = Color(0xFF633600),
        onPrimaryContainer = Color(0xFFFFDDB8),
        secondary = Color(0xFFFF6B6B),
        onSecondary = Color(0xFF4A0A0A),
        secondaryContainer = Color(0xFF5C1E1E),
        onSecondaryContainer = Color(0xFFFFDAD6),
        tertiary = Color(0xFFFECA57),
        onTertiary = Color(0xFF3D2E00),
        tertiaryContainer = Color(0xFF584400),
        onTertiaryContainer = Color(0xFFFFE08D),
        background = Color(0xFF0E0B09),
        onBackground = Color(0xFFF5ECE6),
        surface = Color(0xFF17120F),
        onSurface = Color(0xFFF5ECE6),
        surfaceVariant = Color(0xFF2A211B),
        onSurfaceVariant = Color(0xFFD6C3B7),
        surfaceContainerLowest = Color(0xFF090705),
        surfaceContainerLow = Color(0xFF15100D),
        surfaceContainer = Color(0xFF1D1713),
        surfaceContainerHigh = Color(0xFF28201B),
        surfaceContainerHighest = Color(0xFF342A23),
        outline = Color(0xFF9F8D82),
        outlineVariant = Color(0xFF51443B),
    )

    val ChordPlaySunsetAmberLight = lightColorScheme(
        primary = Color(0xFFE65100),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFDBCA),
        onPrimaryContainer = Color(0xFF331200),
        secondary = Color(0xFFC62828),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFDAD6),
        onSecondaryContainer = Color(0xFF410002),
        tertiary = Color(0xFF8D6E00),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFE086),
        onTertiaryContainer = Color(0xFF2C2200),
        background = Color(0xFFFDFBF7),
        onBackground = Color(0xFF221A15),
        surface = Color(0xFFFDFBF7),
        onSurface = Color(0xFF221A15),
        surfaceVariant = Color(0xFFF4DFD2),
        onSurfaceVariant = Color(0xFF52443B),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFAF3EC),
        surfaceContainer = Color(0xFFF4EDE6),
        surfaceContainerHigh = Color(0xFFEEE7E0),
        surfaceContainerHighest = Color(0xFFE8E1DA),
        outline = Color(0xFF857369),
        outlineVariant = Color(0xFFD7C2B6),
    )

    val ChordPlayEmeraldNoirDark = darkColorScheme(
        primary = Color(0xFF00E676),
        onPrimary = Color(0xFF003919),
        primaryContainer = Color(0xFF005227),
        onPrimaryContainer = Color(0xFF75FFAC),
        secondary = Color(0xFF00B0FF),
        onSecondary = Color(0xFF00344F),
        secondaryContainer = Color(0xFF004B70),
        onSecondaryContainer = Color(0xFFC7E7FF),
        tertiary = Color(0xFF64FFDA),
        onTertiary = Color(0xFF00382B),
        tertiaryContainer = Color(0xFF005140),
        onTertiaryContainer = Color(0xFF88FFE1),
        background = Color(0xFF08100C),
        onBackground = Color(0xFFE2F2E8),
        surface = Color(0xFF0E1813),
        onSurface = Color(0xFFE2F2E8),
        surfaceVariant = Color(0xFF1B2B22),
        onSurfaceVariant = Color(0xFFB9CFC2),
        surfaceContainerLowest = Color(0xFF050A07),
        surfaceContainerLow = Color(0xFF0C1510),
        surfaceContainer = Color(0xFF132019),
        surfaceContainerHigh = Color(0xFF1B2B22),
        surfaceContainerHighest = Color(0xFF25372D),
        outline = Color(0xFF84998D),
        outlineVariant = Color(0xFF3C4D43),
    )

    val ChordPlayEmeraldNoirLight = lightColorScheme(
        primary = Color(0xFF00897B),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFB2DFDB),
        onPrimaryContainer = Color(0xFF00201C),
        secondary = Color(0xFF0277BD),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFB3E5FC),
        onSecondaryContainer = Color(0xFF001F2A),
        tertiary = Color(0xFF2E7D32),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFC8E6C9),
        onTertiaryContainer = Color(0xFF002106),
        background = Color(0xFFF6FBF8),
        onBackground = Color(0xFF171D1A),
        surface = Color(0xFFF6FBF8),
        onSurface = Color(0xFF171D1A),
        surfaceVariant = Color(0xFFDBE6DF),
        onSurfaceVariant = Color(0xFF404944),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF0F6F2),
        surfaceContainer = Color(0xFFEAF0EC),
        surfaceContainerHigh = Color(0xFFE4EAE6),
        surfaceContainerHighest = Color(0xFFDEE4E0),
        outline = Color(0xFF707973),
        outlineVariant = Color(0xFFBFC9C2),
    )

    val ChordPlayMonochromeDark = darkColorScheme(
        primary = Color(0xFFFFFFFF),
        onPrimary = Color(0xFF0A0A0C),
        primaryContainer = Color(0xFF2C2C32),
        onPrimaryContainer = Color(0xFFF4F4F6),
        secondary = Color(0xFFA1A1AA),
        onSecondary = Color(0xFF18181B),
        secondaryContainer = Color(0xFF27272A),
        onSecondaryContainer = Color(0xFFE4E4E7),
        tertiary = Color(0xFFD4D4D8),
        onTertiary = Color(0xFF18181B),
        tertiaryContainer = Color(0xFF3F3F46),
        onTertiaryContainer = Color(0xFFF4F4F5),
        background = Color(0xFF09090B),
        onBackground = Color(0xFFFAFAFA),
        surface = Color(0xFF111114),
        onSurface = Color(0xFFFAFAFA),
        surfaceVariant = Color(0xFF1F1F24),
        onSurfaceVariant = Color(0xFFA1A1AA),
        surfaceContainerLowest = Color(0xFF050506),
        surfaceContainerLow = Color(0xFF0E0E11),
        surfaceContainer = Color(0xFF16161A),
        surfaceContainerHigh = Color(0xFF1F1F24),
        surfaceContainerHighest = Color(0xFF2A2A30),
        outline = Color(0xFF71717A),
        outlineVariant = Color(0xFF3F3F46),
    )

    val ChordPlayMonochromeLight = lightColorScheme(
        primary = Color(0xFF09090B),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE4E4E7),
        onPrimaryContainer = Color(0xFF09090B),
        secondary = Color(0xFF52525B),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE4E4E7),
        onSecondaryContainer = Color(0xFF18181B),
        tertiary = Color(0xFF3F3F46),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFD4D4D8),
        onTertiaryContainer = Color(0xFF18181B),
        background = Color(0xFFFFFFFF),
        onBackground = Color(0xFF09090B),
        surface = Color(0xFFFAFAFA),
        onSurface = Color(0xFF09090B),
        surfaceVariant = Color(0xFFF4F4F5),
        onSurfaceVariant = Color(0xFF52525B),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFAFAFA),
        surfaceContainer = Color(0xFFF4F4F5),
        surfaceContainerHigh = Color(0xFFE4E4E7),
        surfaceContainerHighest = Color(0xFFD4D4D8),
        outline = Color(0xFF71717A),
        outlineVariant = Color(0xFFD4D4D8),
    )

    // ── 2. VERBATIM `aarush-io/melo` (`MeloBrutal.kt`) + `OreoMuncher45/Auris` ──

    val MeloBrutalPaperScheme = lightColorScheme(
        primary = MeloBrutalPalette.Cobalt,
        onPrimary = Color.White,
        primaryContainer = MeloBrutalPalette.Yellow,
        onPrimaryContainer = MeloBrutalPalette.Ink,
        secondary = MeloBrutalPalette.Lime,
        onSecondary = MeloBrutalPalette.Ink,
        secondaryContainer = MeloBrutalPalette.Lime,
        onSecondaryContainer = MeloBrutalPalette.Ink,
        tertiary = MeloBrutalPalette.Coral,
        onTertiary = MeloBrutalPalette.Ink,
        tertiaryContainer = MeloBrutalPalette.Coral,
        onTertiaryContainer = MeloBrutalPalette.Ink,
        background = MeloBrutalPalette.Paper,
        onBackground = MeloBrutalPalette.Ink,
        surface = MeloBrutalPalette.Paper,
        onSurface = MeloBrutalPalette.Ink,
        surfaceVariant = MeloBrutalPalette.Warm,
        onSurfaceVariant = Color(0xFF4A443C),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = MeloBrutalPalette.Paper,
        surfaceContainer = MeloBrutalPalette.Cream,
        surfaceContainerHigh = MeloBrutalPalette.Warm,
        surfaceContainerHighest = Color(0xFFD9D0BE),
        outline = MeloBrutalPalette.Ink,
        outlineVariant = MeloBrutalPalette.Ink,
    )

    val MeloBrutalNightScheme = darkColorScheme(
        primary = MeloBrutalPalette.Electric,
        onPrimary = MeloBrutalPalette.Ink,
        primaryContainer = MeloBrutalPalette.Cobalt,
        onPrimaryContainer = Color.White,
        secondary = MeloBrutalPalette.Lime,
        onSecondary = MeloBrutalPalette.Ink,
        secondaryContainer = MeloBrutalPalette.Lime,
        onSecondaryContainer = MeloBrutalPalette.Ink,
        tertiary = MeloBrutalPalette.Yellow,
        onTertiary = MeloBrutalPalette.Ink,
        tertiaryContainer = MeloBrutalPalette.Yellow,
        onTertiaryContainer = MeloBrutalPalette.Ink,
        background = MeloBrutalPalette.Charcoal,
        onBackground = MeloBrutalPalette.Paper,
        surface = MeloBrutalPalette.Slate,
        onSurface = MeloBrutalPalette.Paper,
        surfaceVariant = MeloBrutalPalette.Plum,
        onSurfaceVariant = Color(0xFFCFC7B8),
        surfaceContainerLowest = Color(0xFF121014),
        surfaceContainerLow = MeloBrutalPalette.Charcoal,
        surfaceContainer = MeloBrutalPalette.Slate,
        surfaceContainerHigh = MeloBrutalPalette.Plum,
        surfaceContainerHighest = Color(0xFF3E3946),
        outline = MeloBrutalPalette.Paper,
        outlineVariant = Color(0xFF5A5462),
    )

    val AurisLosslessInkScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF000000),
        surface = Color(0xFF0B0E14),
        primary = Color(0xFF5EEAD4),
        secondary = Color(0xFF818CF8),
        tertiary = Color(0xFFFBBF24),
    )

    // ── 3. VERBATIM `ImAxRay/arc` (`VinylArt.kt`) + `blazify` (`VinylTurntable.kt`) + `ChordPlay` + `Convx` ──

    val VinylArcBlackScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF060607),
        surface = Color(0xFF141416),
        primary = Color(0xFFEDEEF2),
        secondary = Color(0xFF93949A),
        tertiary = Color(0xFFF59E0B),
    )
    val VinylArcColorScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF080A10),
        surface = Color(0xFF141924),
        primary = Color(0xFF38BDF8),
        secondary = Color(0xFFF43F5E),
        tertiary = Color(0xFFA78BFA),
    )
    val VinylArcMarbleScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF100C0A),
        surface = Color(0xFF1C1512),
        primary = Color(0xFFEEE4D4),
        secondary = Color(0xFFD97706),
        tertiary = Color(0xFFF59E0B),
        onSurface = Color(0xFFFAF5EE),
    )
    val VinylChordPlaySleeveScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF0F080B),
        surface = Color(0xFF191015),
        primary = Color(0xFFFD3F69),
        secondary = Color(0xFFA78BFA),
        tertiary = Color(0xFFFBBF24),
    )
    val VinylArcClearScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF070C14),
        surface = Color(0xFF111B2B),
        primary = Color(0xFFBAE6FD),
        secondary = Color(0xFF67E8F9),
        tertiary = Color(0xFFC4B5FD),
    )
    val VinylArcSplatterScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF0E0B10),
        surface = Color(0xFF18131C),
        primary = Color(0xFFE879F9),
        secondary = Color(0xFF2DD4BF),
        tertiary = Color(0xFFFACC15),
    )
    val VinylConvxCloverScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF000000),
        surface = Color(0xFF1C1C1E),
        primary = Color(0xFFFA233B),
        secondary = Color(0xFF5E5CE6),
        tertiary = Color(0xFFAF52DE),
    )

    // ── 4. VERBATIM `rajendra7169/blazify` (`FestivalLogoArt.kt`) & `Convx` (`CupertinoColors.kt`) ──

    val BlazifyHalloweenScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF120B18),
        surface = Color(0xFF1A1020),
        primary = Color(0xFFFFA726), // jackOLantern outer lobe
        secondary = Color(0xFFAB47BC), // BatPurple
        tertiary = Color(0xFFFFE082), // PaleGold full moon
    )
    val BlazifyChristmasScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF08120E),
        surface = Color(0xFF102019),
        primary = Color(0xFFEF5350), // santaHat gradient top
        secondary = Color(0xFF90CAF9), // snowflake stroke
        tertiary = Color(0xFFFAFAFA), // Santa brim
    )
    val BlazifyNewYearScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF080912),
        surface = Color(0xFF121526),
        primary = Color(0xFFFFC107), // Gold firework burst
        secondary = Color(0xFFEC407A), // Burst magenta
        tertiary = Color(0xFF26C6DA), // Burst cyan
    )
    val BlazifyDiwaliScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF140905),
        surface = Color(0xFF23110A),
        primary = Color(0xFFFF9800), // Marigold garland
        secondary = Color(0xFFFFC107), // Diya Gold flame
        tertiary = Color(0xFFEC407A), // Rangoli petal
    )
    val BlazifyHoliScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF100818),
        surface = Color(0xFF1C1029),
        primary = Color(0xFFEC407A), // Gulal pink
        secondary = Color(0xFF1E88E5), // Gulal cobalt
        tertiary = Color(0xFFFDD835), // Gulal yellow
    )
    val BlazifyLunarScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF140708),
        surface = Color(0xFF240D10),
        primary = Color(0xFFEF5350), // Red lantern
        secondary = Color(0xFFFFC107), // Gold tassel
        tertiary = Color(0xFFF48FB1), // Plum blossom
    )
    val BlazifyEidScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF06130B),
        surface = Color(0xFF0E2216),
        primary = Color(0xFF81C784), // Crescent green
        secondary = Color(0xFFFFC107), // Gold fanous
        tertiary = Color(0xFFFFE082), // PaleGold sparkle
    )
    // Verbatim `cosmictaserdev-creator/Convx` `CupertinoColors.kt` (`AppleColors`)
    val ConvxCupertinoGlassScheme = darkColorScheme(
        primary = Color(0xFFFA233B),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF4A0E17),
        onPrimaryContainer = Color(0xFFFFD9DC),
        secondary = Color(0xFF5E5CE6),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF24235C),
        onSecondaryContainer = Color(0xFFE0E0FF),
        tertiary = Color(0xFFAF52DE),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFF431B59),
        onTertiaryContainer = Color(0xFFF7D8FF),
        background = Color(0xFF000000),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF1C1C1E),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF2C2C2E),
        onSurfaceVariant = Color(0xFF98989F),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF141416),
        surfaceContainer = Color(0xFF1C1C1E),
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
        outline = Color(0xFF545458),
        outlineVariant = Color(0xFF38383A),
    )

    // ── 5. VERBATIM `richyrichs-daylab/TrackLab` (`AudioMixTheme.kt`) + `CrossmixStyles.kt` ──

    val AudioMixStudioDarkScheme = darkColorScheme(
        primary = Color(0xFF8FB1FF),
        onPrimary = Color(0xFF001A4D),
        primaryContainer = Color(0xFF2B2B2B),
        onPrimaryContainer = Color(0xFFFFFFFF),
        secondary = Color(0xFF8FB1FF),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF1E1E1E),
        onSecondaryContainer = Color(0xFFD6E3FF),
        tertiary = Color(0xFF67E8F9),
        onTertiary = Color(0xFF002026),
        background = Color(0xFF000000),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF1E1E1E),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF2B2B2B),
        onSurfaceVariant = Color(0xFFB8BDC7),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF141414),
        surfaceContainer = Color(0xFF1E1E1E),
        surfaceContainerHigh = Color(0xFF2B2B2B),
        surfaceContainerHighest = Color(0xFF383838),
        outline = Color(0xFF525252),
        outlineVariant = Color(0xFF2B2B2B),
    )

    val AudioMixStudioLightScheme = lightColorScheme(
        primary = Color(0xFF0044CC),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFCCCCCC),
        onPrimaryContainer = Color(0xFF000000),
        secondary = Color(0xFF0044CC),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE8EEFF),
        onSecondaryContainer = Color(0xFF001A4D),
        tertiary = Color(0xFF0284C7),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFFFFFFF),
        onBackground = Color(0xFF000000),
        surface = Color(0xFFF7F7F7),
        onSurface = Color(0xFF000000),
        surfaceVariant = Color(0xFFEAEAEA),
        onSurfaceVariant = Color(0xFF444444),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFAFAFA),
        surfaceContainer = Color(0xFFF7F7F7),
        surfaceContainerHigh = Color(0xFFEEEEEE),
        surfaceContainerHighest = Color(0xFFE2E2E2),
        outline = Color(0xFF999999),
        outlineVariant = Color(0xFFCCCCCC),
    )

    val CrossmixBassSwapScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF05070E),
        surface = Color(0xFF0E1322),
        primary = Color(0xFF00E5FF),
        secondary = Color(0xFF7C4DFF),
        tertiary = Color(0xFFFF4081),
    )
    val CrossmixHarmonicGlideScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF0A0907),
        surface = Color(0xFF16130E),
        primary = Color(0xFFEAB308),
        secondary = Color(0xFF38BDF8),
        tertiary = Color(0xFFF472B6),
    )
    val CrossmixSilkBlendScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF070B12),
        surface = Color(0xFF101826),
        primary = Color(0xFF93C5FD),
        secondary = Color(0xFFC4B5FD),
        tertiary = Color(0xFF6EE7B7),
    )
    val CrossmixDubThrowScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF100C08),
        surface = Color(0xFF1C150F),
        primary = Color(0xFFF59E0B),
        secondary = Color(0xFF10B981),
        tertiary = Color(0xFFEF4444),
    )
    val CrossmixFilterSweepScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF0C0716),
        surface = Color(0xFF170E29),
        primary = Color(0xFFE879F9),
        secondary = Color(0xFF22D3EE),
        tertiary = Color(0xFFFACC15),
    )
    val CrossmixHighPassLiftScheme = buildUpstreamDarkScheme(
        bg = Color(0xFF060B08),
        surface = Color(0xFF0F1A13),
        primary = Color(0xFF4ADE80),
        secondary = Color(0xFF38BDF8),
        tertiary = Color(0xFFF43F5E),
    )

    fun colorSchemeFor(preset: AppThemePreset, darkTheme: Boolean = true): ColorScheme? =
        when (preset) {
            AppThemePreset.CHORDPLAY_MELO_FUSION -> if (darkTheme) ChordPlayCrimsonDark else ChordPlayCrimsonLight
            AppThemePreset.CHORDPLAY_FROST -> if (darkTheme) ChordPlayElectricVioletDark else ChordPlayElectricVioletLight
            AppThemePreset.CHORDPLAY_SUNSET_AMBER -> if (darkTheme) ChordPlaySunsetAmberDark else ChordPlaySunsetAmberLight
            AppThemePreset.CHORDPLAY_EMERALD_NOIR -> if (darkTheme) ChordPlayEmeraldNoirDark else ChordPlayEmeraldNoirLight
            AppThemePreset.CHORDPLAY_MONOCHROME -> if (darkTheme) ChordPlayMonochromeDark else ChordPlayMonochromeLight
            AppThemePreset.MELO_NEO_BRUTAL_PAPER -> MeloBrutalPaperScheme
            AppThemePreset.MELO_NEO_BRUTAL_NIGHT -> MeloBrutalNightScheme
            AppThemePreset.AURIS_LOSSLESS_INK -> AurisLosslessInkScheme
            AppThemePreset.VINYL_CLASSIC_33 -> VinylArcBlackScheme
            AppThemePreset.VINYL_SL1200_CLUB -> VinylArcColorScheme
            AppThemePreset.VINYL_WALNUT_TUBE -> VinylArcMarbleScheme
            AppThemePreset.VINYL_JACKET_SLEEVE -> VinylChordPlaySleeveScheme
            AppThemePreset.VINYL_CRYSTAL_ACRYLIC -> VinylArcClearScheme
            AppThemePreset.VINYL_GOLD_MASTER -> VinylArcSplatterScheme
            AppThemePreset.VINYL_CYBER_SYNTH -> VinylConvxCloverScheme
            AppThemePreset.CONVX_HALLOWEEN -> BlazifyHalloweenScheme
            AppThemePreset.CONVX_CHRISTMAS -> BlazifyChristmasScheme
            AppThemePreset.CONVX_NEW_YEAR -> BlazifyNewYearScheme
            AppThemePreset.CONVX_DIWALI -> BlazifyDiwaliScheme
            AppThemePreset.CONVX_HOLI -> BlazifyHoliScheme
            AppThemePreset.CONVX_LUNAR_LANTERN -> BlazifyLunarScheme
            AppThemePreset.CONVX_EID_CRESCENT -> BlazifyEidScheme
            AppThemePreset.CONVX_CUPERTINO_GLASS -> ConvxCupertinoGlassScheme
            AppThemePreset.AUDIOMIX_STUDIO_DARK -> AudioMixStudioDarkScheme
            AppThemePreset.AUDIOMIX_STUDIO_LIGHT -> AudioMixStudioLightScheme
            AppThemePreset.AUDIOMIX_CLUB_NEON -> CrossmixBassSwapScheme
            AppThemePreset.AUDIOMIX_CINEMATIC_GOLD -> CrossmixHarmonicGlideScheme
            AppThemePreset.AUDIOMIX_IN_FRAME_GLASS -> CrossmixSilkBlendScheme
            AppThemePreset.AUDIOMIX_ANALOG_VU -> CrossmixDubThrowScheme
            AppThemePreset.AUDIOMIX_SYNTHWAVE_84 -> CrossmixFilterSweepScheme
            AppThemePreset.AUDIOMIX_ACID_RAVE -> CrossmixHighPassLiftScheme
            else -> null
        }

    fun yumaColorsFor(preset: AppThemePreset, scheme: ColorScheme): YumaColorScheme? =
        when (preset) {
            AppThemePreset.MELO_NEO_BRUTAL_PAPER -> buildLightExpansionYuma(
                surface = MeloBrutalPalette.Paper,
                primary = MeloBrutalPalette.Cobalt,
                ink = MeloBrutalPalette.Ink,
                borderColor = MeloBrutalPalette.Ink,
            )
            AppThemePreset.MELO_NEO_BRUTAL_NIGHT -> buildDarkExpansionYuma(
                surface = MeloBrutalPalette.Slate,
                primary = MeloBrutalPalette.Yellow,
                textPrimary = MeloBrutalPalette.Paper,
                textSecondary = Color(0xFFCFC7B8),
                borderColor = MeloBrutalPalette.Paper,
                glassAlpha = 0.96f,
            )
            AppThemePreset.AUDIOMIX_STUDIO_LIGHT -> buildLightExpansionYuma(
                surface = Color(0xFFF7F7F7),
                primary = Color(0xFF0044CC),
                ink = Color(0xFF000000),
            )
            AppThemePreset.CHORDPLAY_MELO_FUSION,
            AppThemePreset.CHORDPLAY_FROST,
            AppThemePreset.CHORDPLAY_SUNSET_AMBER,
            AppThemePreset.CHORDPLAY_EMERALD_NOIR,
            AppThemePreset.CHORDPLAY_MONOCHROME,
            -> if (scheme.background.luminance() > 0.5f) {
                buildLightExpansionYuma(
                    surface = scheme.surface,
                    primary = scheme.primary,
                    ink = scheme.onSurface,
                    borderColor = scheme.outlineVariant,
                )
            } else {
                buildDarkExpansionYuma(
                    surface = scheme.surface,
                    primary = scheme.primary,
                    textPrimary = scheme.onSurface,
                    textSecondary = scheme.onSurfaceVariant,
                    borderColor = Color.White.copy(alpha = 0.14f),
                )
            }
            AppThemePreset.AURIS_LOSSLESS_INK,
            AppThemePreset.VINYL_CLASSIC_33,
            AppThemePreset.VINYL_SL1200_CLUB,
            AppThemePreset.VINYL_WALNUT_TUBE,
            AppThemePreset.VINYL_JACKET_SLEEVE,
            AppThemePreset.VINYL_CRYSTAL_ACRYLIC,
            AppThemePreset.VINYL_GOLD_MASTER,
            AppThemePreset.VINYL_CYBER_SYNTH,
            AppThemePreset.CONVX_HALLOWEEN,
            AppThemePreset.CONVX_CHRISTMAS,
            AppThemePreset.CONVX_NEW_YEAR,
            AppThemePreset.CONVX_DIWALI,
            AppThemePreset.CONVX_HOLI,
            AppThemePreset.CONVX_LUNAR_LANTERN,
            AppThemePreset.CONVX_EID_CRESCENT,
            AppThemePreset.CONVX_CUPERTINO_GLASS,
            AppThemePreset.AUDIOMIX_STUDIO_DARK,
            AppThemePreset.AUDIOMIX_CLUB_NEON,
            AppThemePreset.AUDIOMIX_CINEMATIC_GOLD,
            AppThemePreset.AUDIOMIX_IN_FRAME_GLASS,
            AppThemePreset.AUDIOMIX_ANALOG_VU,
            AppThemePreset.AUDIOMIX_SYNTHWAVE_84,
            AppThemePreset.AUDIOMIX_ACID_RAVE,
            -> buildDarkExpansionYuma(
                surface = scheme.surface,
                primary = scheme.primary,
                textPrimary = scheme.onSurface,
                textSecondary = scheme.onSurfaceVariant,
                borderColor = scheme.primary.copy(alpha = 0.22f),
            )
            else -> null
        }
}

val ExpansionThemePresetDescriptors: List<ThemePresetDescriptor> = listOf(
    // --- code4nigel/ChordPlay (`ChordPlayTheme.kt`) × aarush-io/melo (`MeloBrutal.kt`) ---
    ThemePresetDescriptor(
        preset = AppThemePreset.CHORDPLAY_MELO_FUSION,
        title = "ChordPlay Crimson × Melo",
        familyBadge = "CHORDPLAY×MELO",
        subtitle = "code4nigel/ChordPlay Signature Crimson (#FD3F69 / #0F080B) + Melo MiniPlayerGlow",
        backgroundSwatch = Color(0xFF0F080B),
        surfaceSwatch = Color(0xFF170D11),
        accentSwatch = Color(0xFFFD3F69),
        secondarySwatch = Color(0xFFA78BFA),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CHORDPLAY_FROST,
        title = "ChordPlay Electric Violet",
        familyBadge = "CHORDPLAY",
        subtitle = "code4nigel/ChordPlay ElectricViolet (#7C4DFF / #00D2D3 / #0B0C10)",
        backgroundSwatch = Color(0xFF0B0C10),
        surfaceSwatch = Color(0xFF12131A),
        accentSwatch = Color(0xFF7C4DFF),
        secondarySwatch = Color(0xFF00D2D3),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CHORDPLAY_SUNSET_AMBER,
        title = "ChordPlay Sunset Amber",
        familyBadge = "CHORDPLAY",
        subtitle = "code4nigel/ChordPlay SunsetAmber (#FF9F43 / #FF6B6B / #0E0B09)",
        backgroundSwatch = Color(0xFF0E0B09),
        surfaceSwatch = Color(0xFF17120F),
        accentSwatch = Color(0xFFFF9F43),
        secondarySwatch = Color(0xFFFF6B6B),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CHORDPLAY_EMERALD_NOIR,
        title = "ChordPlay Emerald Noir",
        familyBadge = "CHORDPLAY",
        subtitle = "code4nigel/ChordPlay EmeraldNoir (#00E676 / #00B0FF / #08100C)",
        backgroundSwatch = Color(0xFF08100C),
        surfaceSwatch = Color(0xFF0E1813),
        accentSwatch = Color(0xFF00E676),
        secondarySwatch = Color(0xFF00B0FF),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CHORDPLAY_MONOCHROME,
        title = "ChordPlay Monochrome",
        familyBadge = "CHORDPLAY",
        subtitle = "code4nigel/ChordPlay Monochrome (#FFFFFF / #09090B)",
        backgroundSwatch = Color(0xFF09090B),
        surfaceSwatch = Color(0xFF111114),
        accentSwatch = Color(0xFFFFFFFF),
        secondarySwatch = Color(0xFFA1A1AA),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MELO_NEO_BRUTAL_PAPER,
        title = "Melo Neo-Brutalism (Paper)",
        familyBadge = "MELO",
        subtitle = "aarush-io/melo BrutalLightColorScheme: Paper #FAF6EE, Cobalt #2F5BFF, Yellow #FFD84D bar",
        backgroundSwatch = Color(0xFFFAF6EE),
        surfaceSwatch = Color(0xFFF2ECE0),
        accentSwatch = Color(0xFF2F5BFF),
        secondarySwatch = Color(0xFFFFD84D),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MELO_NEO_BRUTAL_NIGHT,
        title = "Melo Neo-Brutalism (Dark)",
        familyBadge = "MELO",
        subtitle = "aarush-io/melo BrutalDarkColorScheme: Charcoal #18161A, Electric #7EA0FF, Yellow #FFD84D bar",
        backgroundSwatch = Color(0xFF18161A),
        surfaceSwatch = Color(0xFF242128),
        accentSwatch = Color(0xFF7EA0FF),
        secondarySwatch = Color(0xFFB8F23E),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AURIS_LOSSLESS_INK,
        title = "Auris Lossless Ink",
        familyBadge = "AURIS",
        subtitle = "OreoMuncher45/Auris OLED ink for Flow ∞, 3-Mode Sing & Hi-Res DAC",
        backgroundSwatch = Color(0xFF000000),
        surfaceSwatch = Color(0xFF0B0E14),
        accentSwatch = Color(0xFF5EEAD4),
        secondarySwatch = Color(0xFF818CF8),
    ),

    // --- ImAxRay/arc (`VinylArt.kt`) + rajendra7169/blazify (`VinylTurntable.kt`) + ChordPlay + Convx ---
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_CLASSIC_33,
        title = "Arc Vinyl — Black Pressing",
        familyBadge = "ARC/BLAZIFY",
        subtitle = "ImAxRay/arc VinylFinish.BLACK + blazify J-shaped chrome tonearm (33⅓ RPM)",
        backgroundSwatch = Color(0xFF060607),
        surfaceSwatch = Color(0xFF141416),
        accentSwatch = Color(0xFFEDEEF2),
        secondarySwatch = Color(0xFF93949A),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_SL1200_CLUB,
        title = "Arc Vinyl — Color Pressing",
        familyBadge = "ARC VINYL",
        subtitle = "ImAxRay/arc VinylFinish.COLOR HSV translucent colored vinyl pressing",
        backgroundSwatch = Color(0xFF080A10),
        surfaceSwatch = Color(0xFF141924),
        accentSwatch = Color(0xFF38BDF8),
        secondarySwatch = Color(0xFFF43F5E),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_WALNUT_TUBE,
        title = "Arc Vinyl — Marble Pressing",
        familyBadge = "ARC VINYL",
        subtitle = "ImAxRay/arc VinylFinish.MARBLE procedural harmonic wave cream marble (#EEE4D4)",
        backgroundSwatch = Color(0xFF100C0A),
        surfaceSwatch = Color(0xFF1C1512),
        accentSwatch = Color(0xFFEEE4D4),
        secondarySwatch = Color(0xFFD97706),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_JACKET_SLEEVE,
        title = "ChordPlay VinylRecord Sleeve",
        familyBadge = "CHORDPLAY",
        subtitle = "code4nigel/ChordPlay ChordPlayVinylRecord.kt (6500ms spin + 25° tonearm + sleeve)",
        backgroundSwatch = Color(0xFF0F080B),
        surfaceSwatch = Color(0xFF191015),
        accentSwatch = Color(0xFFFD3F69),
        secondarySwatch = Color(0xFFA78BFA),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_CRYSTAL_ACRYLIC,
        title = "Arc Vinyl — Clear Pressing",
        familyBadge = "ARC VINYL",
        subtitle = "ImAxRay/arc VinylFinish.CLEAR alpha-72 clear disc over blurred cover backdrop",
        backgroundSwatch = Color(0xFF070C14),
        surfaceSwatch = Color(0xFF111B2B),
        accentSwatch = Color(0xFFBAE6FD),
        secondarySwatch = Color(0xFF67E8F9),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_GOLD_MASTER,
        title = "Arc Vinyl — Splatter Pressing",
        familyBadge = "ARC VINYL",
        subtitle = "ImAxRay/arc VinylFinish.SPLATTER 640-droplet radial tri-ink splatter pressing",
        backgroundSwatch = Color(0xFF0E0B10),
        surfaceSwatch = Color(0xFF18131C),
        accentSwatch = Color(0xFFE879F9),
        secondarySwatch = Color(0xFF2DD4BF),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_CYBER_SYNTH,
        title = "ConvX Vinyl & Clover Cover",
        familyBadge = "CONVX",
        subtitle = "cosmictaserdev-creator/Convx VinylCoverStyle (20s frame-clock) + Clover geometry",
        backgroundSwatch = Color(0xFF000000),
        surfaceSwatch = Color(0xFF1C1C1E),
        accentSwatch = Color(0xFFFA233B),
        secondarySwatch = Color(0xFF5E5CE6),
    ),

    // --- rajendra7169/blazify (`Festival.kt` / `FestivalLogoArt.kt`) + Convx (`CupertinoColors.kt`) ---
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_HALLOWEEN,
        title = "Blazify Festival — Halloween",
        familyBadge = "BLAZIFY",
        subtitle = "rajendra7169/blazify FestivalLogoArt.halloween(): Moon, Bats (#AB47BC) & Jack-o'-Lantern",
        backgroundSwatch = Color(0xFF120B18),
        surfaceSwatch = Color(0xFF1A1020),
        accentSwatch = Color(0xFFFFA726),
        secondarySwatch = Color(0xFFAB47BC),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_CHRISTMAS,
        title = "Blazify Festival — Christmas",
        familyBadge = "BLAZIFY",
        subtitle = "rajendra7169/blazify FestivalLogoArt.santaHat(): Santa Hat (#EF5350) & Snowflakes",
        backgroundSwatch = Color(0xFF08120E),
        surfaceSwatch = Color(0xFF102019),
        accentSwatch = Color(0xFFEF5350),
        secondarySwatch = Color(0xFF90CAF9),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_NEW_YEAR,
        title = "Blazify Festival — New Year",
        familyBadge = "BLAZIFY",
        subtitle = "rajendra7169/blazify FestivalLogoArt.fireworks(): Radial Bursts & Drifting Confetti",
        backgroundSwatch = Color(0xFF080912),
        surfaceSwatch = Color(0xFF121526),
        accentSwatch = Color(0xFFFFC107),
        secondarySwatch = Color(0xFFEC407A),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_DIWALI,
        title = "Blazify Festival — Diwali",
        familyBadge = "BLAZIFY",
        subtitle = "rajendra7169/blazify FestivalLogoArt.diya() + garland(): Clay Lamp & Marigold",
        backgroundSwatch = Color(0xFF140905),
        surfaceSwatch = Color(0xFF23110A),
        accentSwatch = Color(0xFFFF9800),
        secondarySwatch = Color(0xFFFFC107),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_HOLI,
        title = "Blazify Festival — Holi",
        familyBadge = "BLAZIFY",
        subtitle = "rajendra7169/blazify FestivalLogoArt.holi(): Gulal Powder Splashes & Color Dust",
        backgroundSwatch = Color(0xFF100818),
        surfaceSwatch = Color(0xFF1C1029),
        accentSwatch = Color(0xFFEC407A),
        secondarySwatch = Color(0xFF1E88E5),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_LUNAR_LANTERN,
        title = "Blazify Festival — Lunar New Year",
        familyBadge = "BLAZIFY",
        subtitle = "rajendra7169/blazify FestivalLogoArt.lantern(): Swinging Red Lantern & Plum Blossom",
        backgroundSwatch = Color(0xFF140708),
        surfaceSwatch = Color(0xFF240D10),
        accentSwatch = Color(0xFFEF5350),
        secondarySwatch = Color(0xFFFFC107),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_EID_CRESCENT,
        title = "Blazify Festival — Eid",
        familyBadge = "BLAZIFY",
        subtitle = "rajendra7169/blazify FestivalLogoArt.eid(): Crescent Moon & Swinging Brass Fanous",
        backgroundSwatch = Color(0xFF06130B),
        surfaceSwatch = Color(0xFF0E2216),
        accentSwatch = Color(0xFF81C784),
        secondarySwatch = Color(0xFFFFC107),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_CUPERTINO_GLASS,
        title = "ConvX AppleColors Glass",
        familyBadge = "CONVX",
        subtitle = "cosmictaserdev-creator/Convx CupertinoColors.kt (#FA233B / #000000 / #1C1C1E / #2C2C2E)",
        backgroundSwatch = Color(0xFF000000),
        surfaceSwatch = Color(0xFF1C1C1E),
        accentSwatch = Color(0xFFFA233B),
        secondarySwatch = Color(0xFF5E5CE6),
    ),

    // --- richyrichs-daylab/TrackLab (`AudioMixTheme.kt`) + Echo-Music (`CrossmixStyles.kt`) ---
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_STUDIO_DARK,
        title = "TrackLab AudioMix Dark",
        familyBadge = "TRACKLAB",
        subtitle = "richyrichs-daylab/TrackLab AudioMixDarkColorScheme (#000000 / #1E1E1E / #8FB1FF)",
        backgroundSwatch = Color(0xFF000000),
        surfaceSwatch = Color(0xFF1E1E1E),
        accentSwatch = Color(0xFF8FB1FF),
        secondarySwatch = Color(0xFF2B2B2B),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_STUDIO_LIGHT,
        title = "TrackLab AudioMix Light",
        familyBadge = "TRACKLAB",
        subtitle = "richyrichs-daylab/TrackLab AudioMixLightColorScheme (#FFFFFF / #F7F7F7 / #0044CC)",
        backgroundSwatch = Color(0xFFFFFFFF),
        surfaceSwatch = Color(0xFFF7F7F7),
        accentSwatch = Color(0xFF0044CC),
        secondarySwatch = Color(0xFFCCCCCC),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_CLUB_NEON,
        title = "Crossmix — BassSwap",
        familyBadge = "CROSSMIX",
        subtitle = "EchoMusicApp/Echo-Music CrossmixStyles.BassSwap (200 Hz DJ Bass-Swap)",
        backgroundSwatch = Color(0xFF05070E),
        surfaceSwatch = Color(0xFF0E1322),
        accentSwatch = Color(0xFF00E5FF),
        secondarySwatch = Color(0xFF7C4DFF),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_CINEMATIC_GOLD,
        title = "Crossmix — HarmonicGlide",
        familyBadge = "CROSSMIX",
        subtitle = "EchoMusicApp/Echo-Music CrossmixStyles.HarmonicGlide (Camelot Key-Lock Blend)",
        backgroundSwatch = Color(0xFF0A0907),
        surfaceSwatch = Color(0xFF16130E),
        accentSwatch = Color(0xFFEAB308),
        secondarySwatch = Color(0xFF38BDF8),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_IN_FRAME_GLASS,
        title = "Crossmix — SilkBlend",
        familyBadge = "CROSSMIX",
        subtitle = "EchoMusicApp/Echo-Music CrossmixStyles.SilkBlend (Equal-Power Silk Curve)",
        backgroundSwatch = Color(0xFF070B12),
        surfaceSwatch = Color(0xFF101826),
        accentSwatch = Color(0xFF93C5FD),
        secondarySwatch = Color(0xFFC4B5FD),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_ANALOG_VU,
        title = "Crossmix — DubThrow",
        familyBadge = "CROSSMIX",
        subtitle = "EchoMusicApp/Echo-Music CrossmixStyles.DubThrow (Feedback Echo Tail)",
        backgroundSwatch = Color(0xFF100C08),
        surfaceSwatch = Color(0xFF1C150F),
        accentSwatch = Color(0xFFF59E0B),
        secondarySwatch = Color(0xFF10B981),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_SYNTHWAVE_84,
        title = "Crossmix — FilterSweep",
        familyBadge = "CROSSMIX",
        subtitle = "EchoMusicApp/Echo-Music CrossmixStyles.FilterSweep (18 kHz -> 240 Hz LPF)",
        backgroundSwatch = Color(0xFF0C0716),
        surfaceSwatch = Color(0xFF170E29),
        accentSwatch = Color(0xFFE879F9),
        secondarySwatch = Color(0xFF22D3EE),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_ACID_RAVE,
        title = "Crossmix — HighPassLift",
        familyBadge = "CROSSMIX",
        subtitle = "EchoMusicApp/Echo-Music CrossmixStyles.HighPassLift (30 Hz -> 2.4 kHz HPF)",
        backgroundSwatch = Color(0xFF060B08),
        surfaceSwatch = Color(0xFF0F1A13),
        accentSwatch = Color(0xFF4ADE80),
        secondarySwatch = Color(0xFF38BDF8),
    ),
)
