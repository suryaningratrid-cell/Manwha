/*
 * Noctyra Music (2026) | Typography & Bundled Open-Source Typefaces
 * Includes native typography scales for:
 * - Melo (`aarush-io/melo`: Doto Dot-Matrix + tight neo-grotesk scale)
 * - ZYX (`henrywizzrd/zyx`: Archivo Display + Condensed Pop/Glass scale)
 * - Mochy Terminal (`realidkroo/Mochy-Music`: Space Mono CRT scale)
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.designsystem.R

val AppFontFamily = FontFamily(Font(R.font.poppins))
val LyricsFontFamily = FontFamily(Font(R.font.sfprodisplaybold))

// Exact `DotMatrixFamily` (`in.melo.ui.theme.Type`, `aarush-io/melo`): Doto Variable `wght=700, ROND=100`
@OptIn(ExperimentalTextApi::class)
val MeloDotMatrixFontFamily = FontFamily(
    Font(
        resId = R.font.melo_doto,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(700),
            FontVariation.Setting("ROND", 100f),
        ),
    ),
    Font(
        resId = R.font.melo_doto,
        weight = FontWeight.Black,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(800),
            FontVariation.Setting("ROND", 100f),
        ),
    ),
)

// Exact `MeloSans` (`in.melo.ui.theme.Type`, `aarush-io/melo`): Bundled SF Pro Display 5-weight family
val MeloSansFontFamily = FontFamily(
    Font(R.font.melo_sf_pro_regular, FontWeight.Normal),
    Font(R.font.melo_sf_pro_medium, FontWeight.Medium),
    Font(R.font.melo_sf_pro_semibold, FontWeight.SemiBold),
    Font(R.font.sfprodisplaybold, FontWeight.Bold),
    Font(R.font.melo_sf_pro_heavy, FontWeight.ExtraBold),
)

val ZyxDisplayFontFamily = FontFamily(
    Font(R.font.zyx_display, FontWeight.Normal),
    Font(R.font.zyx_display, FontWeight.Bold),
    Font(R.font.zyx_display, FontWeight.Black),
)

val ZyxCondensedFontFamily = FontFamily(
    Font(R.font.zyx_condensed, FontWeight.Normal),
    Font(R.font.zyx_condensed, FontWeight.SemiBold),
    Font(R.font.zyx_condensed, FontWeight.Bold),
)

val MochyTerminalFontFamily = FontFamily(
    Font(R.font.nf_space_mono_bold, FontWeight.Normal),
    Font(R.font.nf_space_mono_bold, FontWeight.Medium),
    Font(R.font.nf_space_mono_bold, FontWeight.Bold),
)

private fun buildTypography(fontFamily: FontFamily) =
    Typography(
        displayLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = 0.sp),
        displayMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 45.sp, lineHeight = 52.sp, letterSpacing = 0.sp),
        displaySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = 0.sp),
        headlineLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = 0.sp),
        headlineMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = 0.sp),
        headlineSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.sp),
        titleLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.sp),
        titleMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
        titleSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
        bodyLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
        bodyMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
        bodySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
        labelLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
        labelMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
        labelSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    )

private fun meloSansStyle(
    size: Int,
    height: Int,
    weight: FontWeight = FontWeight.Normal,
    spacing: Float = 0f,
    family: FontFamily = MeloSansFontFamily,
) = TextStyle(
    fontFamily = family,
    fontSize = size.sp,
    lineHeight = height.sp,
    fontWeight = weight,
    letterSpacing = spacing.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

/**
 * Exact 1:1 `in.melo.ui.theme.Typography` (`aarush-io/melo`):
 * All standard Material roles use bundled SF Pro Display (`MeloSansFontFamily`) with iOS Apple Music
 * tight tracking (`-0.6sp` to `-0.1sp`), while `MeloDotMatrixFontFamily` (`Doto ROND=100`) is reserved
 * for Melo's signature dot-matrix wordmarks, status cards, and badges.
 */
val MeloTypography = Typography(
    displayLarge = meloSansStyle(38, 44, FontWeight.Bold, -0.6f, MeloSansFontFamily),
    displayMedium = meloSansStyle(34, 41, FontWeight.Bold, -0.4f, MeloSansFontFamily),
    displaySmall = meloSansStyle(34, 41, FontWeight.Bold, -0.4f, MeloSansFontFamily),
    headlineLarge = meloSansStyle(34, 41, FontWeight.Bold, -0.4f, MeloSansFontFamily),
    headlineMedium = meloSansStyle(28, 34, FontWeight.Bold, -0.3f, MeloSansFontFamily),
    headlineSmall = meloSansStyle(22, 28, FontWeight.Bold, -0.25f, MeloSansFontFamily),
    titleLarge = meloSansStyle(20, 25, FontWeight.Bold, -0.2f, MeloSansFontFamily),
    titleMedium = meloSansStyle(17, 22, FontWeight.SemiBold, -0.2f, MeloSansFontFamily),
    titleSmall = meloSansStyle(15, 20, FontWeight.SemiBold, -0.1f, MeloSansFontFamily),
    bodyLarge = meloSansStyle(16, 22, FontWeight.Normal, -0.1f, MeloSansFontFamily),
    bodyMedium = meloSansStyle(14, 19, FontWeight.Normal, 0f, MeloSansFontFamily),
    bodySmall = meloSansStyle(12, 16, FontWeight.Normal, 0f, MeloSansFontFamily),
    labelLarge = meloSansStyle(15, 20, FontWeight.SemiBold, -0.1f, MeloSansFontFamily),
    labelMedium = meloSansStyle(13, 18, FontWeight.Medium, 0f, MeloSansFontFamily),
    labelSmall = meloSansStyle(11, 13, FontWeight.SemiBold, 0.1f, MeloSansFontFamily),
)

/**
 * ZYX Typography (`henrywizzrd/zyx` `fonts.ts`):
 * Bold `ZyxDisplay` (`Archivo Black`) for Neo-Pop & Liquid Glass headlines, paired with crisp sans body.
 */
val ZyxTypography = Typography(
    displayLarge = meloSansStyle(44, 48, FontWeight.Black, -0.5f, ZyxDisplayFontFamily),
    displayMedium = meloSansStyle(36, 40, FontWeight.Black, -0.4f, ZyxDisplayFontFamily),
    displaySmall = meloSansStyle(30, 34, FontWeight.Bold, -0.3f, ZyxDisplayFontFamily),
    headlineLarge = meloSansStyle(30, 35, FontWeight.Bold, -0.2f, ZyxDisplayFontFamily),
    headlineMedium = meloSansStyle(25, 30, FontWeight.Bold, -0.2f, ZyxDisplayFontFamily),
    headlineSmall = meloSansStyle(21, 26, FontWeight.Bold, -0.1f, ZyxDisplayFontFamily),
    titleLarge = meloSansStyle(19, 24, FontWeight.Bold, -0.1f, ZyxDisplayFontFamily),
    titleMedium = meloSansStyle(16, 22, FontWeight.SemiBold, 0f, MeloSansFontFamily),
    titleSmall = meloSansStyle(14, 19, FontWeight.SemiBold, 0.05f, MeloSansFontFamily),
    bodyLarge = meloSansStyle(15, 22, FontWeight.Normal, 0.05f, MeloSansFontFamily),
    bodyMedium = meloSansStyle(14, 20, FontWeight.Normal, 0.05f, MeloSansFontFamily),
    bodySmall = meloSansStyle(12, 16, FontWeight.Normal, 0.1f, MeloSansFontFamily),
    labelLarge = meloSansStyle(14, 18, FontWeight.Bold, 0.2f, ZyxCondensedFontFamily),
    labelMedium = meloSansStyle(12, 16, FontWeight.SemiBold, 0.25f, ZyxCondensedFontFamily),
    labelSmall = meloSansStyle(11, 14, FontWeight.Bold, 0.35f, ZyxCondensedFontFamily),
)

val MochyTerminalTypography = buildTypography(MochyTerminalFontFamily)
val AppTypography = buildTypography(AppFontFamily)
val SystemTypography = buildTypography(FontFamily.Default)

fun typographyFor(fontFamily: FontFamily) = buildTypography(fontFamily)

fun themeTypographyFor(
    preset: AppThemePreset,
    resolvedFontFamily: FontFamily,
    isDefaultFontPref: Boolean,
): Typography =
    when {
        !isDefaultFontPref -> typographyFor(resolvedFontFamily)
        preset.isChordPlayMeloFusion -> MeloTypography
        preset.isVinylThemeFamily -> MeloTypography
        preset.isConvxFamily -> MeloTypography
        preset.isAudioMixFamily -> MeloTypography
        preset.isMeloLook -> MeloTypography
        preset.isLiquidGlassLook -> MeloTypography
        preset.isZyxFamily -> ZyxTypography
        preset.isTerminalLook -> MochyTerminalTypography
        resolvedFontFamily == AppFontFamily -> AppTypography
        resolvedFontFamily == FontFamily.Default -> SystemTypography
        else -> typographyFor(resolvedFontFamily)
    }
