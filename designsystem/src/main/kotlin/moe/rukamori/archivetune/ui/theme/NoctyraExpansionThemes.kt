/*
 * Noctyra Music v1.16.0 (2026) — Expansion Theme Palettes & Descriptors
 * Ported & fused from:
 * 1. code4nigel/ChordPlay × aarush-io/melo (Frosted Haze + Melo Neo-Brutalism + Auris Ink)
 * 2. Complete Vinyl / Piringan Hitam Collection (33⅓ Classic, SL-1200 Club, Walnut Tube, Sleeve, Crystal, 24K Gold, Cyber Laser)
 * 3. cosmictaserdev-creator/Convx Seasonal & Cupertino Glass Pack (Halloween + 6 Festivals + Cupertino Glass)
 * 4. Complete AudioMix Collection (TrackLab Studio Dark/Light, Club Neon, Cinematic Gold, In-Frame Glass, Analog VU, Synthwave 84, Acid Rave)
 */

package moe.rukamori.archivetune.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import moe.rukamori.archivetune.constants.AppThemePreset

private fun buildDarkExpansionScheme(
    bg: Color,
    surface: Color,
    primary: Color,
    secondary: Color,
    tertiary: Color = lerp(primary, secondary, 0.5f),
    onSurface: Color = Color(0xFFF6F8FC),
    onSurfaceVariant: Color = Color(0xFFB3BDCC),
    outlineAlpha: Float = 0.24f,
): ColorScheme {
    val onPrimary = if ((primary.red * 0.299f + primary.green * 0.587f + primary.blue * 0.114f) > 0.60f) {
        Color(0xFF0B0D12)
    } else {
        Color.White
    }
    val onSecondary = if ((secondary.red * 0.299f + secondary.green * 0.587f + secondary.blue * 0.114f) > 0.60f) {
        Color(0xFF0B0D12)
    } else {
        Color.White
    }
    return darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = lerp(surface, primary, 0.26f),
        onPrimaryContainer = lerp(primary, Color.White, 0.72f),
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = lerp(surface, secondary, 0.22f),
        onSecondaryContainer = lerp(secondary, Color.White, 0.72f),
        tertiary = tertiary,
        onTertiary = Color.White,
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
        outline = Color.White.copy(alpha = outlineAlpha),
        outlineVariant = Color.White.copy(alpha = (outlineAlpha * 0.45f).coerceIn(0.06f, 0.30f)),
    )
}

private fun buildLightExpansionScheme(
    bg: Color,
    surface: Color,
    primary: Color,
    secondary: Color,
    ink: Color = Color(0xFF141519),
    mutedInk: Color = Color(0xFF525866),
    hardOutline: Color = ink.copy(alpha = 0.22f),
): ColorScheme =
    lightColorScheme(
        primary = primary,
        onPrimary = if ((primary.red * 0.299f + primary.green * 0.587f + primary.blue * 0.114f) > 0.62f) ink else Color.White,
        primaryContainer = lerp(surface, primary, 0.18f),
        onPrimaryContainer = ink,
        secondary = secondary,
        onSecondary = if ((secondary.red * 0.299f + secondary.green * 0.587f + secondary.blue * 0.114f) > 0.62f) ink else Color.White,
        secondaryContainer = lerp(surface, secondary, 0.18f),
        onSecondaryContainer = ink,
        tertiary = lerp(primary, secondary, 0.5f),
        onTertiary = Color.White,
        background = bg,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = lerp(bg, ink, 0.07f),
        onSurfaceVariant = mutedInk,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = lerp(bg, Color.White, 0.5f),
        surfaceContainer = surface,
        surfaceContainerHigh = lerp(surface, ink, 0.04f),
        surfaceContainerHighest = lerp(surface, ink, 0.08f),
        outline = hardOutline,
        outlineVariant = ink.copy(alpha = 0.12f),
    )

private fun buildDarkExpansionYuma(
    surface: Color,
    primary: Color,
    textPrimary: Color = Color(0xFFF7F9FD),
    textSecondary: Color = Color(0xFFB5BFCE),
    borderColor: Color = Color.White.copy(alpha = 0.14f),
    glassAlpha: Float = 0.64f,
): YumaColorScheme =
    YumaColorScheme(
        glassBackground = surface.copy(alpha = glassAlpha),
        glassBorder = borderColor,
        cardBackgroundOpaque = surface,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        rippleColor = primary.copy(alpha = 0.24f),
        chipSelectedBackground = primary,
        chipSelectedContent = if ((primary.red * 0.299f + primary.green * 0.587f + primary.blue * 0.114f) > 0.60f) Color(0xFF0D0F14) else Color.White,
        chipUnselectedBackground = Color.White.copy(alpha = 0.07f),
        chipUnselectedBorder = borderColor,
        chipUnselectedContent = textPrimary,
    )

private fun buildLightExpansionYuma(
    surface: Color,
    primary: Color,
    ink: Color = Color(0xFF1A1714),
    mutedInk: Color = Color(0xFF56534E),
    borderColor: Color = ink.copy(alpha = 0.20f),
): YumaColorScheme =
    YumaColorScheme(
        glassBackground = surface.copy(alpha = 0.88f),
        glassBorder = borderColor,
        cardBackgroundOpaque = surface,
        textPrimary = ink,
        textSecondary = mutedInk,
        rippleColor = primary.copy(alpha = 0.18f),
        chipSelectedBackground = primary,
        chipSelectedContent = if ((primary.red * 0.299f + primary.green * 0.587f + primary.blue * 0.114f) > 0.62f) ink else Color.White,
        chipUnselectedBackground = lerp(surface, ink, 0.05f),
        chipUnselectedBorder = borderColor,
        chipUnselectedContent = ink,
    )

object NoctyraExpansionPalettes {
    // 1. ChordPlay × Melo Full-App Fused UI & Auris
    val ChordPlayMeloFusionScheme = buildDarkExpansionScheme(
        bg = Color(0xFF07090F),
        surface = Color(0xFF121723),
        primary = Color(0xFF7DD3FC),
        secondary = Color(0xFFC084FC),
        tertiary = Color(0xFF34D399),
        outlineAlpha = 0.16f,
    )
    val ChordPlayFrostScheme = buildDarkExpansionScheme(
        bg = Color(0xFF090B10),
        surface = Color(0xFF151A24),
        primary = Color(0xFF93C5FD),
        secondary = Color(0xFFF472B6),
        tertiary = Color(0xFF6EE7B7),
        outlineAlpha = 0.14f,
    )
    // Authentic `aarush-io/melo` MeloBrutal.kt Paper & Night palettes
    val MeloBrutalPaperScheme = buildLightExpansionScheme(
        bg = Color(0xFFFFF8E7),
        surface = Color(0xFFFFFFFF),
        primary = Color(0xFF2F5BFF),
        secondary = Color(0xFFFF6B3D),
        ink = Color(0xFF1A1714),
        mutedInk = Color(0xFF4B453C),
        hardOutline = Color(0xFF1A1714),
    )
    val MeloBrutalNightScheme = buildDarkExpansionScheme(
        bg = Color(0xFF16140F),
        surface = Color(0xFF24211A),
        primary = Color(0xFFFFD84D),
        secondary = Color(0xFF5B7FFF),
        tertiary = Color(0xFFB8F23E),
        onSurface = Color(0xFFFFF3DA),
        onSurfaceVariant = Color(0xFFD6C8AA),
        outlineAlpha = 0.65f,
    )
    val AurisLosslessInkScheme = buildDarkExpansionScheme(
        bg = Color(0xFF06070B),
        surface = Color(0xFF12141D),
        primary = Color(0xFFFA2D48),
        secondary = Color(0xFFF5C542),
        tertiary = Color(0xFF60A5FA),
    )

    // 2. Complete Vinyl / Piringan Hitam Collection (7 Presets)
    val VinylClassic33Scheme = buildDarkExpansionScheme(
        bg = Color(0xFF08080A),
        surface = Color(0xFF141519),
        primary = Color(0xFFEF4444),
        secondary = Color(0xFFE2E8F0),
        tertiary = Color(0xFFF59E0B),
    )
    val VinylSl1200ClubScheme = buildDarkExpansionScheme(
        bg = Color(0xFF0B0D11),
        surface = Color(0xFF171B22),
        primary = Color(0xFFFF3333),
        secondary = Color(0xFF10B981),
        tertiary = Color(0xFF94A3B8),
    )
    val VinylWalnutTubeScheme = buildDarkExpansionScheme(
        bg = Color(0xFF140D08),
        surface = Color(0xFF241710),
        primary = Color(0xFFF59E0B),
        secondary = Color(0xFFFDE68A),
        tertiary = Color(0xFFD97706),
        onSurface = Color(0xFFFEF7ED),
        onSurfaceVariant = Color(0xFFD8BFA6),
    )
    val VinylJacketSleeveScheme = buildDarkExpansionScheme(
        bg = Color(0xFF0D1016),
        surface = Color(0xFF191E29),
        primary = Color(0xFFFB7185),
        secondary = Color(0xFFF8FAFC),
        tertiary = Color(0xFF38BDF8),
    )
    val VinylCrystalAcrylicScheme = buildDarkExpansionScheme(
        bg = Color(0xFF06111C),
        surface = Color(0xFF0F2133),
        primary = Color(0xFF22D3EE),
        secondary = Color(0xFFF472B6),
        tertiary = Color(0xFFA78BFA),
        outlineAlpha = 0.30f,
    )
    val VinylGoldMasterScheme = buildDarkExpansionScheme(
        bg = Color(0xFF0A0805),
        surface = Color(0xFF18140C),
        primary = Color(0xFFEAB308),
        secondary = Color(0xFFFEF08A),
        tertiary = Color(0xFFCA8A04),
        onSurface = Color(0xFFFEFCE8),
        onSurfaceVariant = Color(0xFFD4C598),
    )
    val VinylCyberSynthScheme = buildDarkExpansionScheme(
        bg = Color(0xFF080412),
        surface = Color(0xFF140B26),
        primary = Color(0xFFFF007F),
        secondary = Color(0xFF00F0FF),
        tertiary = Color(0xFFA855F7),
    )

    // 3. ConvX Halloween + Complete ConvX Seasonal & Signature Pack (8 Presets)
    val ConvxHalloweenScheme = buildDarkExpansionScheme(
        bg = Color(0xFF09050F),
        surface = Color(0xFF170E24),
        primary = Color(0xFFFF6D00),
        secondary = Color(0xFF9D4EDD),
        tertiary = Color(0xFF70E000),
        onSurface = Color(0xFFFFF5EB),
        onSurfaceVariant = Color(0xFFD3BCE8),
    )
    val ConvxChristmasScheme = buildDarkExpansionScheme(
        bg = Color(0xFF06130E),
        surface = Color(0xFF0E231B),
        primary = Color(0xFFFF3B30),
        secondary = Color(0xFFFFD166),
        tertiary = Color(0xFF34D399),
        onSurface = Color(0xFFF2FBF6),
        onSurfaceVariant = Color(0xFFB3D4C4),
    )
    val ConvxNewYearScheme = buildDarkExpansionScheme(
        bg = Color(0xFF080A14),
        surface = Color(0xFF13182B),
        primary = Color(0xFFFBBF24),
        secondary = Color(0xFFF472B6),
        tertiary = Color(0xFF60A5FA),
    )
    val ConvxDiwaliScheme = buildDarkExpansionScheme(
        bg = Color(0xFF140818),
        surface = Color(0xFF24102B),
        primary = Color(0xFFFFA726),
        secondary = Color(0xFFEC4899),
        tertiary = Color(0xFFFFEE58),
        onSurface = Color(0xFFFFF8EE),
    )
    val ConvxHoliScheme = buildDarkExpansionScheme(
        bg = Color(0xFF0B0919),
        surface = Color(0xFF171330),
        primary = Color(0xFFFF2E93),
        secondary = Color(0xFF00F5D4),
        tertiary = Color(0xFFFFD60A),
    )
    val ConvxLunarLanternScheme = buildDarkExpansionScheme(
        bg = Color(0xFF160608),
        surface = Color(0xFF280D11),
        primary = Color(0xFFEF233C),
        secondary = Color(0xFFFFB703),
        tertiary = Color(0xFF2EC4B6),
    )
    val ConvxEidCrescentScheme = buildDarkExpansionScheme(
        bg = Color(0xFF051510),
        surface = Color(0xFF0C261E),
        primary = Color(0xFF10B981),
        secondary = Color(0xFFF59E0B),
        tertiary = Color(0xFFA7F3D0),
    )
    val ConvxCupertinoGlassScheme = buildDarkExpansionScheme(
        bg = Color(0xFF0D0D0F),
        surface = Color(0xFF17171A),
        primary = Color(0xFFFF453A),
        secondary = Color(0xFF64D2FF),
        tertiary = Color(0xFFBF5AF2),
        outlineAlpha = 0.22f,
    )

    // 4. Complete AudioMix Theme Port (8 Presets)
    val AudioMixStudioDarkScheme = buildDarkExpansionScheme(
        bg = Color(0xFF0B0D12),
        surface = Color(0xFF1B1F28),
        primary = Color(0xFF8FB1FF),
        secondary = Color(0xFF38BDF8),
        tertiary = Color(0xFF34D399),
    )
    val AudioMixStudioLightScheme = buildLightExpansionScheme(
        bg = Color(0xFFF0F0F4),
        surface = Color(0xFFFFFFFF),
        primary = Color(0xFF0044CC),
        secondary = Color(0xFF0284C7),
        ink = Color(0xFF121418),
        mutedInk = Color(0xFF4A505C),
    )
    val AudioMixClubNeonScheme = buildDarkExpansionScheme(
        bg = Color(0xFF06080E),
        surface = Color(0xFF121724),
        primary = Color(0xFFFF5500),
        secondary = Color(0xFF00E5FF),
        tertiary = Color(0xFFFF007F),
    )
    val AudioMixCinematicGoldScheme = buildDarkExpansionScheme(
        bg = Color(0xFF0B0908),
        surface = Color(0xFF191512),
        primary = Color(0xFFF59E0B),
        secondary = Color(0xFFFDE68A),
        tertiary = Color(0xFFEA580C),
    )
    val AudioMixInFrameGlassScheme = buildDarkExpansionScheme(
        bg = Color(0xFF0A1020),
        surface = Color(0xFF141E38),
        primary = Color(0xFFA855F7),
        secondary = Color(0xFF67E8F9),
        tertiary = Color(0xFFF472B6),
        outlineAlpha = 0.28f,
    )
    val AudioMixAnalogVuScheme = buildDarkExpansionScheme(
        bg = Color(0xFF14100C),
        surface = Color(0xFF221C16),
        primary = Color(0xFFFACC15),
        secondary = Color(0xFFEF4444),
        tertiary = Color(0xFF84CC16),
        onSurface = Color(0xFFFEFCE8),
    )
    val AudioMixSynthwave84Scheme = buildDarkExpansionScheme(
        bg = Color(0xFF100620),
        surface = Color(0xFF1D0D38),
        primary = Color(0xFFFF2A85),
        secondary = Color(0xFF00F0FF),
        tertiary = Color(0xFFFACC15),
    )
    val AudioMixAcidRaveScheme = buildDarkExpansionScheme(
        bg = Color(0xFF050805),
        surface = Color(0xFF0E150E),
        primary = Color(0xFFCCFF00),
        secondary = Color(0xFF10B981),
        tertiary = Color(0xFFFAFAFA),
    )

    fun colorSchemeFor(preset: AppThemePreset): ColorScheme? =
        when (preset) {
            AppThemePreset.CHORDPLAY_MELO_FUSION -> ChordPlayMeloFusionScheme
            AppThemePreset.CHORDPLAY_FROST -> ChordPlayFrostScheme
            AppThemePreset.MELO_NEO_BRUTAL_PAPER -> MeloBrutalPaperScheme
            AppThemePreset.MELO_NEO_BRUTAL_NIGHT -> MeloBrutalNightScheme
            AppThemePreset.AURIS_LOSSLESS_INK -> AurisLosslessInkScheme
            AppThemePreset.VINYL_CLASSIC_33 -> VinylClassic33Scheme
            AppThemePreset.VINYL_SL1200_CLUB -> VinylSl1200ClubScheme
            AppThemePreset.VINYL_WALNUT_TUBE -> VinylWalnutTubeScheme
            AppThemePreset.VINYL_JACKET_SLEEVE -> VinylJacketSleeveScheme
            AppThemePreset.VINYL_CRYSTAL_ACRYLIC -> VinylCrystalAcrylicScheme
            AppThemePreset.VINYL_GOLD_MASTER -> VinylGoldMasterScheme
            AppThemePreset.VINYL_CYBER_SYNTH -> VinylCyberSynthScheme
            AppThemePreset.CONVX_HALLOWEEN -> ConvxHalloweenScheme
            AppThemePreset.CONVX_CHRISTMAS -> ConvxChristmasScheme
            AppThemePreset.CONVX_NEW_YEAR -> ConvxNewYearScheme
            AppThemePreset.CONVX_DIWALI -> ConvxDiwaliScheme
            AppThemePreset.CONVX_HOLI -> ConvxHoliScheme
            AppThemePreset.CONVX_LUNAR_LANTERN -> ConvxLunarLanternScheme
            AppThemePreset.CONVX_EID_CRESCENT -> ConvxEidCrescentScheme
            AppThemePreset.CONVX_CUPERTINO_GLASS -> ConvxCupertinoGlassScheme
            AppThemePreset.AUDIOMIX_STUDIO_DARK -> AudioMixStudioDarkScheme
            AppThemePreset.AUDIOMIX_STUDIO_LIGHT -> AudioMixStudioLightScheme
            AppThemePreset.AUDIOMIX_CLUB_NEON -> AudioMixClubNeonScheme
            AppThemePreset.AUDIOMIX_CINEMATIC_GOLD -> AudioMixCinematicGoldScheme
            AppThemePreset.AUDIOMIX_IN_FRAME_GLASS -> AudioMixInFrameGlassScheme
            AppThemePreset.AUDIOMIX_ANALOG_VU -> AudioMixAnalogVuScheme
            AppThemePreset.AUDIOMIX_SYNTHWAVE_84 -> AudioMixSynthwave84Scheme
            AppThemePreset.AUDIOMIX_ACID_RAVE -> AudioMixAcidRaveScheme
            else -> null
        }

    fun yumaColorsFor(preset: AppThemePreset, scheme: ColorScheme): YumaColorScheme? =
        when (preset) {
            AppThemePreset.MELO_NEO_BRUTAL_PAPER -> buildLightExpansionYuma(
                surface = Color(0xFFFFFFFF),
                primary = Color(0xFFFFD84D),
                ink = Color(0xFF1A1714),
                borderColor = Color(0xFF1A1714),
            )
            AppThemePreset.MELO_NEO_BRUTAL_NIGHT -> buildDarkExpansionYuma(
                surface = Color(0xFF24211A),
                primary = Color(0xFFFFD84D),
                textPrimary = Color(0xFFFFF3DA),
                textSecondary = Color(0xFFD6C8AA),
                borderColor = Color(0xFFFFF3DA).copy(alpha = 0.72f),
                glassAlpha = 0.94f,
            )
            AppThemePreset.AUDIOMIX_STUDIO_LIGHT -> buildLightExpansionYuma(
                surface = Color(0xFFFFFFFF),
                primary = Color(0xFF0044CC),
                ink = Color(0xFF121418),
            )
            AppThemePreset.CHORDPLAY_MELO_FUSION,
            AppThemePreset.CHORDPLAY_FROST,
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
                borderColor = scheme.primary.copy(alpha = 0.24f),
            )
            else -> null
        }
}

val ExpansionThemePresetDescriptors: List<ThemePresetDescriptor> = listOf(
    // --- CHORDPLAY × MELO FULL-APP UI FUSION & AURIS ---
    ThemePresetDescriptor(
        preset = AppThemePreset.CHORDPLAY_MELO_FUSION,
        title = "ChordPlay × Melo Fusion",
        familyBadge = "CHORDPLAY×MELO",
        subtitle = "Full-app fusion: Frosted Haze, Doto/Poppins header, Speed Dial, Play-Along Chords & DJ",
        backgroundSwatch = Color(0xFF07090F),
        surfaceSwatch = Color(0xFF121723),
        accentSwatch = Color(0xFF7DD3FC),
        secondarySwatch = Color(0xFFC084FC),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CHORDPLAY_FROST,
        title = "ChordPlay Frosted Haze",
        familyBadge = "CHORDPLAY×MELO",
        subtitle = "code4nigel/ChordPlay 1dp frosted glass, WCAG lifted palette & spring motion",
        backgroundSwatch = Color(0xFF090B10),
        surfaceSwatch = Color(0xFF151A24),
        accentSwatch = Color(0xFF93C5FD),
        secondarySwatch = Color(0xFFF472B6),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MELO_NEO_BRUTAL_PAPER,
        title = "Melo Neo-Brutal Paper",
        familyBadge = "CHORDPLAY×MELO",
        subtitle = "aarush-io/melo warm cream paper #FFF8E7, 2dp ink border & hard block shadows",
        backgroundSwatch = Color(0xFFFFF8E7),
        surfaceSwatch = Color(0xFFFFFFFF),
        accentSwatch = Color(0xFFFFD84D),
        secondarySwatch = Color(0xFF2F5BFF),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.MELO_NEO_BRUTAL_NIGHT,
        title = "Melo Neo-Brutal Night",
        familyBadge = "CHORDPLAY×MELO",
        subtitle = "Dark Neo-Brutalism #16140F with cream ink borders, cobalt & electric yellow",
        backgroundSwatch = Color(0xFF16140F),
        surfaceSwatch = Color(0xFF24211A),
        accentSwatch = Color(0xFFFFD84D),
        secondarySwatch = Color(0xFF5B7FFF),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AURIS_LOSSLESS_INK,
        title = "Auris Lossless Ink",
        familyBadge = "CHORDPLAY×MELO",
        subtitle = "OreoMuncher45/Auris full-bleed obsidian, crimson ink & 1411/4608 kbps PCM gold",
        backgroundSwatch = Color(0xFF06070B),
        surfaceSwatch = Color(0xFF12141D),
        accentSwatch = Color(0xFFFA2D48),
        secondarySwatch = Color(0xFFF5C542),
    ),

    // --- COMPLETE VINYL / PIRINGAN HITAM COLLECTION (7 PRESETS) ---
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_CLASSIC_33,
        title = "Vinyl 33⅓ Classic LP",
        familyBadge = "VINYL LP",
        subtitle = "Piringan hitam lakuer klasik 180g, alur mikro perak & label tengah merah",
        backgroundSwatch = Color(0xFF08080A),
        surfaceSwatch = Color(0xFF141519),
        accentSwatch = Color(0xFFEF4444),
        secondarySwatch = Color(0xFFE2E8F0),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_SL1200_CLUB,
        title = "Technics SL-1200 Club",
        familyBadge = "VINYL LP",
        subtitle = "Turntable DJ klub direct-drive, lampu strobo merah, jarum J-arm & pitch ±8%",
        backgroundSwatch = Color(0xFF0B0D11),
        surfaceSwatch = Color(0xFF171B22),
        accentSwatch = Color(0xFFFF3333),
        secondarySwatch = Color(0xFF10B981),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_WALNUT_TUBE,
        title = "Vinyl Walnut & Tube Hi-Fi",
        familyBadge = "VINYL LP",
        subtitle = "Plinth kayu kenari hangat, kuningan klasik & cahaya tabung vakum 300B",
        backgroundSwatch = Color(0xFF140D08),
        surfaceSwatch = Color(0xFF241710),
        accentSwatch = Color(0xFFF59E0B),
        secondarySwatch = Color(0xFFFDE68A),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_JACKET_SLEEVE,
        title = "Vinyl Sleeve Slide-Out",
        familyBadge = "VINYL LP",
        subtitle = "Sampul jaket album terbuka dengan piringan hitam keluar setengah (ChordPlay)",
        backgroundSwatch = Color(0xFF0D1016),
        surfaceSwatch = Color(0xFF191E29),
        accentSwatch = Color(0xFFFB7185),
        secondarySwatch = Color(0xFFF8FAFC),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_CRYSTAL_ACRYLIC,
        title = "Vinyl Crystal Clear Wax",
        familyBadge = "VINYL LP",
        subtitle = "Piringan hitam akrilik transparan berwarna bias es & kaca cair",
        backgroundSwatch = Color(0xFF06111C),
        surfaceSwatch = Color(0xFF0F2133),
        accentSwatch = Color(0xFF22D3EE),
        secondarySwatch = Color(0xFFF472B6),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_GOLD_MASTER,
        title = "Vinyl 24K Gold Master",
        familyBadge = "VINYL LP",
        subtitle = "Cetakan master audiophile berlapis emas 24K di atas beludru hitam",
        backgroundSwatch = Color(0xFF0A0805),
        surfaceSwatch = Color(0xFF18140C),
        accentSwatch = Color(0xFFEAB308),
        secondarySwatch = Color(0xFFFEF08A),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.VINYL_CYBER_SYNTH,
        title = "Vinyl Cyber Laser Neon",
        familyBadge = "VINYL LP",
        subtitle = "Piringan hitam masa depan dengan pembaca optik laser magenta & cyan",
        backgroundSwatch = Color(0xFF080412),
        surfaceSwatch = Color(0xFF140B26),
        accentSwatch = Color(0xFFFF007F),
        secondarySwatch = Color(0xFF00F0FF),
    ),

    // --- CONVX HALLOWEEN + COMPLETE SEASONAL & SIGNATURE COLLECTION (8 PRESETS) ---
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_HALLOWEEN,
        title = "ConvX · Halloween 🎃",
        familyBadge = "CONVX",
        subtitle = "Jack-o'-Lantern pumpkin orange #FF6D00, spectral violet & midnight crypt glass",
        backgroundSwatch = Color(0xFF09050F),
        surfaceSwatch = Color(0xFF170E24),
        accentSwatch = Color(0xFFFF6D00),
        secondarySwatch = Color(0xFF9D4EDD),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_CHRISTMAS,
        title = "ConvX · Winter Noel 🎄",
        familyBadge = "CONVX",
        subtitle = "Deep evergreen velvet, holly crimson #FF3B30 & warm fairy-light gold",
        backgroundSwatch = Color(0xFF06130E),
        surfaceSwatch = Color(0xFF0E231B),
        accentSwatch = Color(0xFFFF3B30),
        secondarySwatch = Color(0xFFFFD166),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_NEW_YEAR,
        title = "ConvX · Midnight Fireworks 🎆",
        familyBadge = "CONVX",
        subtitle = "Midnight starlight, sparkling champagne gold #FBBF24 & rose celebration",
        backgroundSwatch = Color(0xFF080A14),
        surfaceSwatch = Color(0xFF13182B),
        accentSwatch = Color(0xFFFBBF24),
        secondarySwatch = Color(0xFFF472B6),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_DIWALI,
        title = "ConvX · Diwali Lights 🪔",
        familyBadge = "CONVX",
        subtitle = "Royal plum velvet, glowing diya marigold #FFA726 & rangoli magenta",
        backgroundSwatch = Color(0xFF140818),
        surfaceSwatch = Color(0xFF24102B),
        accentSwatch = Color(0xFFFFA726),
        secondarySwatch = Color(0xFFEC4899),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_HOLI,
        title = "ConvX · Holi Gulal 🎨",
        familyBadge = "CONVX",
        subtitle = "Vibrant festival splash: gulal pink #FF2E93, cyan & turmeric yellow",
        backgroundSwatch = Color(0xFF0B0919),
        surfaceSwatch = Color(0xFF171330),
        accentSwatch = Color(0xFFFF2E93),
        secondarySwatch = Color(0xFF00F5D4),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_LUNAR_LANTERN,
        title = "ConvX · Lunar Lantern 🏮",
        familyBadge = "CONVX",
        subtitle = "Imperial lacquer crimson, vermilion lantern #EF233C & auspicious gold",
        backgroundSwatch = Color(0xFF160608),
        surfaceSwatch = Color(0xFF280D11),
        accentSwatch = Color(0xFFEF233C),
        secondarySwatch = Color(0xFFFFB703),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_EID_CRESCENT,
        title = "ConvX · Eid Crescent 🌙",
        familyBadge = "CONVX",
        subtitle = "Starlit oasis emerald #10B981, serene jade glass & crescent gold",
        backgroundSwatch = Color(0xFF051510),
        surfaceSwatch = Color(0xFF0C261E),
        accentSwatch = Color(0xFF10B981),
        secondarySwatch = Color(0xFFF59E0B),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.CONVX_CUPERTINO_GLASS,
        title = "ConvX · Cupertino Glass",
        familyBadge = "CONVX",
        subtitle = "Signature Convx #171717 iOS tinted glass with #FF453A Apple Music crimson",
        backgroundSwatch = Color(0xFF0D0D0F),
        surfaceSwatch = Color(0xFF17171A),
        accentSwatch = Color(0xFFFF453A),
        secondarySwatch = Color(0xFF64D2FF),
    ),

    // --- COMPLETE AUDIOMIX THEME PORT (8 PRESETS) ---
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_STUDIO_DARK,
        title = "AudioMix · Studio Pro Dark",
        familyBadge = "AUDIOMIX",
        subtitle = "Classic AudioMix DAW dark console: #1B1F28 fader strips & #8FB1FF cobalt VU",
        backgroundSwatch = Color(0xFF0B0D12),
        surfaceSwatch = Color(0xFF1B1F28),
        accentSwatch = Color(0xFF8FB1FF),
        secondarySwatch = Color(0xFF38BDF8),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_STUDIO_LIGHT,
        title = "AudioMix · Studio Daylight",
        familyBadge = "AUDIOMIX",
        subtitle = "Classic AudioMix daylight mixer: #F0F0F4 timeline & #0044CC studio ink",
        backgroundSwatch = Color(0xFFF0F0F4),
        surfaceSwatch = Color(0xFFFFFFFF),
        accentSwatch = Color(0xFF0044CC),
        secondarySwatch = Color(0xFF0284C7),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_CLUB_NEON,
        title = "AudioMix · Club Booth Neon",
        familyBadge = "AUDIOMIX",
        subtitle = "Rekordbox/Club DJ mixer: #FF5500 hot-cue orange & #00E5FF beat-grid cyan",
        backgroundSwatch = Color(0xFF06080E),
        surfaceSwatch = Color(0xFF121724),
        accentSwatch = Color(0xFFFF5500),
        secondarySwatch = Color(0xFF00E5FF),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_CINEMATIC_GOLD,
        title = "AudioMix · Cinematic Theatre",
        familyBadge = "AUDIOMIX",
        subtitle = "Studio AudioMix Cinematic mode: warm tungsten #F59E0B & anamorphic bronze",
        backgroundSwatch = Color(0xFF0B0908),
        surfaceSwatch = Color(0xFF191512),
        accentSwatch = Color(0xFFF59E0B),
        secondarySwatch = Color(0xFFFDE68A),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_IN_FRAME_GLASS,
        title = "AudioMix · In-Frame Glass",
        familyBadge = "AUDIOMIX",
        subtitle = "AudioMix Vocal In-Frame mode: refractive slate glass, iris violet & ice prism",
        backgroundSwatch = Color(0xFF0A1020),
        surfaceSwatch = Color(0xFF141E38),
        accentSwatch = Color(0xFFA855F7),
        secondarySwatch = Color(0xFF67E8F9),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_ANALOG_VU,
        title = "AudioMix · Analog VU Console",
        familyBadge = "AUDIOMIX",
        subtitle = "1970s Neve/SSL analog mixing desk: phosphor VU yellow & peak red",
        backgroundSwatch = Color(0xFF14100C),
        surfaceSwatch = Color(0xFF221C16),
        accentSwatch = Color(0xFFFACC15),
        secondarySwatch = Color(0xFFEF4444),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_SYNTHWAVE_84,
        title = "AudioMix · Synthwave 808",
        familyBadge = "AUDIOMIX",
        subtitle = "TR-808 retro-future AudioMix: #FF2A85 laser sunset & #00F0FF grid",
        backgroundSwatch = Color(0xFF100620),
        surfaceSwatch = Color(0xFF1D0D38),
        accentSwatch = Color(0xFFFF2A85),
        secondarySwatch = Color(0xFF00F0FF),
    ),
    ThemePresetDescriptor(
        preset = AppThemePreset.AUDIOMIX_ACID_RAVE,
        title = "AudioMix · TB-303 Acid Rave",
        familyBadge = "AUDIOMIX",
        subtitle = "Warehouse pitch-black mixer with #CCFF00 acid lime & sub-bass emerald",
        backgroundSwatch = Color(0xFF050805),
        surfaceSwatch = Color(0xFF0E150E),
        accentSwatch = Color(0xFFCCFF00),
        secondarySwatch = Color(0xFF10B981),
    ),
)
