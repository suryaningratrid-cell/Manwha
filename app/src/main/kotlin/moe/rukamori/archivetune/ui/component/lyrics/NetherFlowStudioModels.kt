/*
 * Noctyra Music — NetherFlow Moods, Complete 32 Font Pairs, Backdrop Shaders & Edge Reactive Frames
 * 1:1 Port from volodya-rua/NetherFlow (`index.html`: `FONT_PAIRS` [all 32 pairs], `MOODS`, `EDGE_STYLES`, WebGL backdrops).
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.component.lyrics

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import moe.rukamori.archivetune.designsystem.R as DesignSystemR
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Immutable
internal data class NetherFlowMoodPalette(
    val name: String,
    val bg: Color,
    val a: Color,
    val b: Color,
    val ink: Color,
)

internal val NetherFlowMoods: List<NetherFlowMoodPalette> = listOf(
    NetherFlowMoodPalette("Auto", Color(0xFF050403), Color(0xFFFF4A1C), Color(0xFFFFB21E), Color(0xFFF3ECE4)),
    NetherFlowMoodPalette("Ember", Color(0xFF050403), Color(0xFFFF4A1C), Color(0xFFFFB21E), Color(0xFFF3ECE4)),
    NetherFlowMoodPalette("Acid", Color(0xFF040603), Color(0xFFD4FF1A), Color(0xFF18FF9C), Color(0xFFEEF4E2)),
    NetherFlowMoodPalette("Ultra", Color(0xFF07040F), Color(0xFFA066FF), Color(0xFFFF3FB4), Color(0xFFF1EBFF)),
    NetherFlowMoodPalette("Glacier", Color(0xFF02060B), Color(0xFF5CE9FF), Color(0xFF3557FF), Color(0xFFE8F5FF)),
    NetherFlowMoodPalette("Venom", Color(0xFF090306), Color(0xFFFF2357), Color(0xFF7A1FFF), Color(0xFFFBE9EF)),
    NetherFlowMoodPalette("Midnight Drive", Color(0xFF03040C), Color(0xFFFF5EA8), Color(0xFF2B7BFF), Color(0xFFEEF0FF)),
    NetherFlowMoodPalette("Jade", Color(0xFF020806), Color(0xFF00E6A0), Color(0xFF0B6E4F), Color(0xFFE6FFF6)),
    NetherFlowMoodPalette("Solar", Color(0xFF0A0700), Color(0xFFFFD23F), Color(0xFFFF7B00), Color(0xFFFFF7E0)),
    NetherFlowMoodPalette("Rose Quartz", Color(0xFF0B0507), Color(0xFFFFA3C4), Color(0xFFB56CFF), Color(0xFFFFF0F5)),
    NetherFlowMoodPalette("Blood Moon", Color(0xFF070101), Color(0xFFFF3838), Color(0xFFFF8E53), Color(0xFFF7E6E6)),
    NetherFlowMoodPalette("Deep Sea", Color(0xFF010509), Color(0xFF19C3FF), Color(0xFF00FFD0), Color(0xFFE3F8FF)),
    NetherFlowMoodPalette("Vapor", Color(0xFF06040A), Color(0xFF7DF9FF), Color(0xFFFF71CE), Color(0xFFF5EDFF)),
    NetherFlowMoodPalette("Lime Noir", Color(0xFF050505), Color(0xFFB6FF00), Color(0xFFFFFFFF), Color(0xFFF4F4F4)),
    NetherFlowMoodPalette("Aurora", Color(0xFF020610), Color(0xFF4DFF9A), Color(0xFF9B5CFF), Color(0xFFEAF6FF)),
    NetherFlowMoodPalette("Neon Tokyo", Color(0xFF05030C), Color(0xFFFF2FD6), Color(0xFF00E5FF), Color(0xFFF6ECFF)),
    NetherFlowMoodPalette("Sakura", Color(0xFF0C0608), Color(0xFFFFB7D5), Color(0xFFFF6F91), Color(0xFFFFF2F7)),
    NetherFlowMoodPalette("Inferno", Color(0xFF0B0200), Color(0xFFFF3D00), Color(0xFFFFCC00), Color(0xFFFFF1E6)),
    NetherFlowMoodPalette("Mono", Color(0xFF070707), Color(0xFFFFFFFF), Color(0xFF8A8A8A), Color(0xFFF2F2F2)),
)

/**
 * All 32 authentic dual-font pairs from `volodya-rua/NetherFlow` (`const FONT_PAIRS = [...]` in `index.html`),
 * plus optional `Clean` at the end.
 */
val NetherFlowFontPairNames: List<String> = listOf(
    "Poster",
    "Vogue",
    "Neon",
    "Arcade",
    "Vinyl",
    "Glitch",
    "Graffiti",
    "Cyber",
    "Wide",
    "Stencil",
    "Bubble",
    "Melt",
    "Gothic",
    "Voxel",
    "Hype",
    "Glaze",
    "Foil",
    "Groove",
    "Epic",
    "Disco",
    "Deco",
    "Haunt",
    "Rodeo",
    "Waltz",
    "Brush",
    "Bounce",
    "Varsity",
    "Marquee",
    "Gummy",
    "Boom",
    "Letter",
    "Laser",
    "Clean",
)

internal val NetherFlowEdgeStyleNames = listOf("Rim", "Wave", "Bars", "Neon", "Aurora", "Spikes", "Dots", "Frame", "Ripple", "Off")
internal val NetherFlowBackdropNames = listOf("Aurora", "Lava", "Plasma", "Starfield", "Tunnel", "Off")

// --- Bundled Authentic NetherFlow FontFamilies (all 32 pairs) ---
private val NfAntonFamily = FontFamily(Font(DesignSystemR.font.nf_anton, FontWeight.Normal))
private val NfInstrumentSerifItalicFamily = FontFamily(
    Font(DesignSystemR.font.nf_instrument_serif, FontWeight.Normal, FontStyle.Normal),
    Font(DesignSystemR.font.nf_instrument_serif_italic, FontWeight.Normal, FontStyle.Italic),
)
private val NfAbrilFatfaceFamily = FontFamily(Font(DesignSystemR.font.nf_abril_fatface, FontWeight.Normal))
private val NfPlayfairItalicFamily = FontFamily(Font(DesignSystemR.font.nf_playfair_italic, FontWeight.Normal, FontStyle.Italic))
private val NfTiltNeonFamily = FontFamily(Font(DesignSystemR.font.nf_tilt_neon, FontWeight.Normal))
private val NfYellowtailFamily = FontFamily(Font(DesignSystemR.font.nf_yellowtail, FontWeight.Normal, FontStyle.Italic))
private val NfPressStartFamily = FontFamily(Font(DesignSystemR.font.nf_press_start_2p, FontWeight.Normal))
private val NfVt323Family = FontFamily(Font(DesignSystemR.font.nf_vt323, FontWeight.Normal))
private val NfRubikVinylFamily = FontFamily(Font(DesignSystemR.font.nf_rubik_vinyl, FontWeight.Normal))
private val NfDmSerifItalicFamily = FontFamily(Font(DesignSystemR.font.nf_dm_serif_italic, FontWeight.Normal, FontStyle.Italic))
private val NfRubikGlitchFamily = FontFamily(Font(DesignSystemR.font.nf_rubik_glitch, FontWeight.Normal))
private val NfSpaceMonoFamily = FontFamily(
    Font(DesignSystemR.font.nf_space_mono_bold, FontWeight.Bold, FontStyle.Normal),
    Font(DesignSystemR.font.nf_space_mono_italic, FontWeight.Normal, FontStyle.Italic),
)
private val NfSedgwickAveDisplayFamily = FontFamily(Font(DesignSystemR.font.nf_sedgwick_ave_display, FontWeight.Normal))
private val NfPermanentMarkerFamily = FontFamily(Font(DesignSystemR.font.nf_permanent_marker, FontWeight.Normal, FontStyle.Italic))
private val NfOrbitronFamily = FontFamily(Font(DesignSystemR.font.nf_orbitron, FontWeight.Black))
private val NfChakraBoldItalicFamily = FontFamily(Font(DesignSystemR.font.nf_chakra_petch_bold_italic, FontWeight.Bold, FontStyle.Italic))
private val NfUnboundedFamily = FontFamily(Font(DesignSystemR.font.nf_unbounded, FontWeight.Black))
private val NfCormorantItalicFamily = FontFamily(Font(DesignSystemR.font.nf_cormorant_garamond_italic, FontWeight.Medium, FontStyle.Italic))
private val NfBlackOpsOneFamily = FontFamily(Font(DesignSystemR.font.nf_black_ops_one, FontWeight.Normal))
private val NfSpecialEliteFamily = FontFamily(Font(DesignSystemR.font.nf_special_elite, FontWeight.Normal))
private val NfBagelFatOneFamily = FontFamily(Font(DesignSystemR.font.nf_bagel_fat_one, FontWeight.Normal))
private val NfPacificoFamily = FontFamily(Font(DesignSystemR.font.nf_pacifico, FontWeight.Normal, FontStyle.Italic))
private val NfClimateCrisisFamily = FontFamily(Font(DesignSystemR.font.nf_climate_crisis, FontWeight.Normal))
private val NfLibreBodoniItalicFamily = FontFamily(Font(DesignSystemR.font.nf_libre_bodoni_italic, FontWeight.Normal, FontStyle.Italic))
private val NfPirataOneFamily = FontFamily(Font(DesignSystemR.font.nf_pirata_one, FontWeight.Normal))
private val NfImFellItalicFamily = FontFamily(Font(DesignSystemR.font.nf_im_fell_english_italic, FontWeight.Normal, FontStyle.Italic))
private val NfNablaFamily = FontFamily(Font(DesignSystemR.font.nf_nabla, FontWeight.Normal))
private val NfBungeeSpiceFamily = FontFamily(Font(DesignSystemR.font.nf_bungee_spice, FontWeight.Normal))
private val NfShrikhandFamily = FontFamily(Font(DesignSystemR.font.nf_shrikhand, FontWeight.Normal, FontStyle.Italic))
private val NfKalniaGlazeFamily = FontFamily(Font(DesignSystemR.font.nf_kalnia_glaze, FontWeight.Bold))
private val NfFolditFamily = FontFamily(Font(DesignSystemR.font.nf_foldit, FontWeight.Black))
private val NfFrauncesBlackFamily = FontFamily(Font(DesignSystemR.font.nf_fraunces_black, FontWeight.Black))
private val NfFrauncesItalicFamily = FontFamily(Font(DesignSystemR.font.nf_fraunces_italic, FontWeight.Normal, FontStyle.Italic))
private val NfCinzelBlackFamily = FontFamily(Font(DesignSystemR.font.nf_cinzel_black, FontWeight.Black))
private val NfMonotonFamily = FontFamily(Font(DesignSystemR.font.nf_monoton, FontWeight.Normal))
private val NfLimelightFamily = FontFamily(Font(DesignSystemR.font.nf_limelight, FontWeight.Normal))
private val NfPoiretOneFamily = FontFamily(Font(DesignSystemR.font.nf_poiret_one, FontWeight.Normal))
private val NfNosiferFamily = FontFamily(Font(DesignSystemR.font.nf_nosifer, FontWeight.Normal))
private val NfSancreekFamily = FontFamily(Font(DesignSystemR.font.nf_sancreek, FontWeight.Normal))
private val NfCorinthiaBoldFamily = FontFamily(Font(DesignSystemR.font.nf_corinthia_bold, FontWeight.Bold))
private val NfKaushanScriptFamily = FontFamily(Font(DesignSystemR.font.nf_kaushan_script, FontWeight.Normal, FontStyle.Italic))
private val NfShantellBoldFamily = FontFamily(Font(DesignSystemR.font.nf_shantell_sans_bold, FontWeight.Bold))
private val NfShantellItalicFamily = FontFamily(Font(DesignSystemR.font.nf_shantell_sans_italic, FontWeight.Medium, FontStyle.Italic))
private val NfAnybodyBlackFamily = FontFamily(Font(DesignSystemR.font.nf_anybody_black, FontWeight.Black))
private val NfAnybodyItalicFamily = FontFamily(Font(DesignSystemR.font.nf_anybody_italic, FontWeight.ExtraBold, FontStyle.Italic))
private val NfDotoFamily = FontFamily(Font(DesignSystemR.font.melo_doto, FontWeight.Black))
private val NfSourGummyBlackFamily = FontFamily(Font(DesignSystemR.font.nf_sour_gummy_black, FontWeight.Black))
private val NfSourGummyItalicFamily = FontFamily(Font(DesignSystemR.font.nf_sour_gummy_italic, FontWeight.SemiBold, FontStyle.Italic))
private val NfBangersFamily = FontFamily(Font(DesignSystemR.font.nf_bangers, FontWeight.Normal))
private val NfXanhMonoItalicFamily = FontFamily(Font(DesignSystemR.font.nf_xanh_mono_italic, FontWeight.Normal, FontStyle.Italic))
private val NfTiltPrismFamily = FontFamily(Font(DesignSystemR.font.nf_tilt_prism, FontWeight.Normal))
private val NfJakartaCleanFamily = FontFamily(Font(DesignSystemR.font.melo_jakarta_sans, FontWeight.ExtraBold))

@Immutable
internal data class NetherFlowFontSpec(
    val name: String,
    val family: FontFamily,
    val weight: FontWeight,
    val accentFamily: FontFamily,
    val accentWeight: FontWeight = FontWeight.Normal,
    val accentItalic: Boolean = true,
    val accentScale: Float = 1.08f,
    val uppercase: Boolean = true,
    val letterSpacingSp: Float = -0.2f,
    val lineHeightRatio: Float = 1.04f,
    val widthScale: Float = 1.0f,
    val glow: Boolean = false,
    val colrPalette: List<Color>? = null,
    val colrMoodGradient: Boolean = false,
)

private val VoxelColrPalette = listOf(
    Color(0xFFFFD214),
    Color(0xFFFF552D),
    Color(0xFFFF9B00),
    Color(0xFFFFEB6E),
)

private val GlazeColrPalette = listOf(
    Color(0xFFB740AF),
    Color(0xFFFF306F),
    Color(0xFFA762FF),
    Color(0xFFFF4DB2),
)

private val FoilColrPalette = listOf(
    Color(0xFFE8EEF7),
    Color(0xFF9FB4D4),
    Color(0xFFFFFFFF),
    Color(0xFF8AA4C8),
)

internal fun resolveNetherFlowFont(name: String): NetherFlowFontSpec = when (name.trim().lowercase(Locale.ROOT)) {
    "poster" -> NetherFlowFontSpec(
        name = "Poster",
        family = NfAntonFamily,
        weight = FontWeight.Normal,
        accentFamily = NfInstrumentSerifItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.08f,
        uppercase = true,
        letterSpacingSp = 0.2f,
        lineHeightRatio = 1.02f,
        widthScale = 1.05f,
    )
    "vogue", "serif" -> NetherFlowFontSpec(
        name = "Vogue",
        family = NfAbrilFatfaceFamily,
        weight = FontWeight.Normal,
        accentFamily = NfPlayfairItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.08f,
        uppercase = true,
        letterSpacingSp = 0.0f,
        lineHeightRatio = 1.08f,
        widthScale = 0.94f,
    )
    "neon" -> NetherFlowFontSpec(
        name = "Neon",
        family = NfTiltNeonFamily,
        weight = FontWeight.Normal,
        accentFamily = NfYellowtailFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.14f,
        uppercase = true,
        letterSpacingSp = 0.4f,
        lineHeightRatio = 1.08f,
        widthScale = 0.96f,
        glow = true,
    )
    "arcade" -> NetherFlowFontSpec(
        name = "Arcade",
        family = NfPressStartFamily,
        weight = FontWeight.Normal,
        accentFamily = NfVt323Family,
        accentWeight = FontWeight.Normal,
        accentItalic = false,
        accentScale = 1.48f,
        uppercase = true,
        letterSpacingSp = 0.4f,
        lineHeightRatio = 1.30f,
        widthScale = 0.58f,
    )
    "vinyl", "heavy" -> NetherFlowFontSpec(
        name = "Vinyl",
        family = NfRubikVinylFamily,
        weight = FontWeight.Normal,
        accentFamily = NfDmSerifItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.10f,
        uppercase = true,
        letterSpacingSp = 0.2f,
        lineHeightRatio = 1.06f,
        widthScale = 0.88f,
    )
    "glitch" -> NetherFlowFontSpec(
        name = "Glitch",
        family = NfRubikGlitchFamily,
        weight = FontWeight.Normal,
        accentFamily = NfSpaceMonoFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 0.96f,
        uppercase = true,
        letterSpacingSp = 0.3f,
        lineHeightRatio = 1.06f,
        widthScale = 0.88f,
    )
    "graffiti" -> NetherFlowFontSpec(
        name = "Graffiti",
        family = NfSedgwickAveDisplayFamily,
        weight = FontWeight.Normal,
        accentFamily = NfPermanentMarkerFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.06f,
        uppercase = true,
        letterSpacingSp = 0.2f,
        lineHeightRatio = 1.10f,
        widthScale = 0.96f,
    )
    "cyber" -> NetherFlowFontSpec(
        name = "Cyber",
        family = NfOrbitronFamily,
        weight = FontWeight.Black,
        accentFamily = NfChakraBoldItalicFamily,
        accentWeight = FontWeight.Bold,
        accentItalic = true,
        accentScale = 1.06f,
        uppercase = true,
        letterSpacingSp = 0.6f,
        lineHeightRatio = 1.12f,
        widthScale = 0.84f,
    )
    "wide" -> NetherFlowFontSpec(
        name = "Wide",
        family = NfUnboundedFamily,
        weight = FontWeight.Black,
        accentFamily = NfCormorantItalicFamily,
        accentWeight = FontWeight.Medium,
        accentItalic = true,
        accentScale = 1.18f,
        uppercase = true,
        letterSpacingSp = -0.3f,
        lineHeightRatio = 1.10f,
        widthScale = 0.80f,
    )
    "stencil" -> NetherFlowFontSpec(
        name = "Stencil",
        family = NfBlackOpsOneFamily,
        weight = FontWeight.Normal,
        accentFamily = NfSpecialEliteFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = false,
        accentScale = 1.02f,
        uppercase = true,
        letterSpacingSp = 0.3f,
        lineHeightRatio = 1.06f,
        widthScale = 0.90f,
    )
    "bubble" -> NetherFlowFontSpec(
        name = "Bubble",
        family = NfBagelFatOneFamily,
        weight = FontWeight.Normal,
        accentFamily = NfPacificoFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.08f,
        uppercase = true,
        letterSpacingSp = 0.1f,
        lineHeightRatio = 1.08f,
        widthScale = 0.90f,
    )
    "melt" -> NetherFlowFontSpec(
        name = "Melt",
        family = NfClimateCrisisFamily,
        weight = FontWeight.Normal,
        accentFamily = NfLibreBodoniItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.12f,
        uppercase = true,
        letterSpacingSp = 0.0f,
        lineHeightRatio = 1.06f,
        widthScale = 0.78f,
    )
    "gothic" -> NetherFlowFontSpec(
        name = "Gothic",
        family = NfPirataOneFamily,
        weight = FontWeight.Normal,
        accentFamily = NfImFellItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.08f,
        uppercase = true,
        letterSpacingSp = 0.3f,
        lineHeightRatio = 1.04f,
        widthScale = 1.04f,
    )
    "voxel" -> NetherFlowFontSpec(
        name = "Voxel",
        family = NfNablaFamily,
        weight = FontWeight.Normal,
        accentFamily = NfInstrumentSerifItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.10f,
        uppercase = true,
        letterSpacingSp = 0.3f,
        lineHeightRatio = 1.12f,
        widthScale = 0.88f,
        colrPalette = VoxelColrPalette,
    )
    "hype" -> NetherFlowFontSpec(
        name = "Hype",
        family = NfBungeeSpiceFamily,
        weight = FontWeight.Normal,
        accentFamily = NfShrikhandFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.08f,
        uppercase = true,
        letterSpacingSp = 0.2f,
        lineHeightRatio = 1.06f,
        widthScale = 0.88f,
        colrMoodGradient = true,
    )
    "glaze" -> NetherFlowFontSpec(
        name = "Glaze",
        family = NfKalniaGlazeFamily,
        weight = FontWeight.Bold,
        accentFamily = NfLibreBodoniItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.08f,
        uppercase = true,
        letterSpacingSp = 0.0f,
        lineHeightRatio = 1.06f,
        widthScale = 0.86f,
        colrPalette = GlazeColrPalette,
    )
    "foil" -> NetherFlowFontSpec(
        name = "Foil",
        family = NfFolditFamily,
        weight = FontWeight.Black,
        accentFamily = NfChakraBoldItalicFamily,
        accentWeight = FontWeight.Bold,
        accentItalic = true,
        accentScale = 1.04f,
        uppercase = true,
        letterSpacingSp = 0.2f,
        lineHeightRatio = 1.04f,
        widthScale = 0.86f,
        colrPalette = FoilColrPalette,
    )
    "groove" -> NetherFlowFontSpec(
        name = "Groove",
        family = NfFrauncesBlackFamily,
        weight = FontWeight.Black,
        accentFamily = NfFrauncesItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.08f,
        uppercase = true,
        letterSpacingSp = -0.2f,
        lineHeightRatio = 1.04f,
        widthScale = 0.94f,
    )
    "epic" -> NetherFlowFontSpec(
        name = "Epic",
        family = NfCinzelBlackFamily,
        weight = FontWeight.Black,
        accentFamily = NfCormorantItalicFamily,
        accentWeight = FontWeight.Medium,
        accentItalic = true,
        accentScale = 1.14f,
        uppercase = true,
        letterSpacingSp = 0.5f,
        lineHeightRatio = 1.04f,
        widthScale = 0.90f,
    )
    "disco" -> NetherFlowFontSpec(
        name = "Disco",
        family = NfMonotonFamily,
        weight = FontWeight.Normal,
        accentFamily = NfPacificoFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.12f,
        uppercase = true,
        letterSpacingSp = 0.6f,
        lineHeightRatio = 1.06f,
        widthScale = 0.78f,
        glow = true,
    )
    "deco" -> NetherFlowFontSpec(
        name = "Deco",
        family = NfLimelightFamily,
        weight = FontWeight.Normal,
        accentFamily = NfPoiretOneFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = false,
        accentScale = 1.06f,
        uppercase = true,
        letterSpacingSp = 0.3f,
        lineHeightRatio = 1.06f,
        widthScale = 0.92f,
    )
    "haunt" -> NetherFlowFontSpec(
        name = "Haunt",
        family = NfNosiferFamily,
        weight = FontWeight.Normal,
        accentFamily = NfImFellItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.12f,
        uppercase = true,
        letterSpacingSp = 0.3f,
        lineHeightRatio = 1.16f,
        widthScale = 0.76f,
    )
    "rodeo" -> NetherFlowFontSpec(
        name = "Rodeo",
        family = NfSancreekFamily,
        weight = FontWeight.Normal,
        accentFamily = NfYellowtailFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.14f,
        uppercase = true,
        letterSpacingSp = 0.3f,
        lineHeightRatio = 1.06f,
        widthScale = 0.90f,
    )
    "waltz" -> NetherFlowFontSpec(
        name = "Waltz",
        family = NfCorinthiaBoldFamily,
        weight = FontWeight.Bold,
        accentFamily = NfCormorantItalicFamily,
        accentWeight = FontWeight.Medium,
        accentItalic = true,
        accentScale = 0.96f,
        uppercase = false, // NetherFlow `script: true` keeps natural mixed case!
        letterSpacingSp = 0.0f,
        lineHeightRatio = 1.16f,
        widthScale = 1.16f,
    )
    "brush" -> NetherFlowFontSpec(
        name = "Brush",
        family = NfKaushanScriptFamily,
        weight = FontWeight.Normal,
        accentFamily = NfKaushanScriptFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.08f,
        uppercase = false,
        letterSpacingSp = 0.0f,
        lineHeightRatio = 1.10f,
        widthScale = 0.98f,
    )
    "bounce" -> NetherFlowFontSpec(
        name = "Bounce",
        family = NfShantellBoldFamily,
        weight = FontWeight.Bold,
        accentFamily = NfShantellItalicFamily,
        accentWeight = FontWeight.Medium,
        accentItalic = true,
        accentScale = 1.06f,
        uppercase = true,
        letterSpacingSp = 0.0f,
        lineHeightRatio = 1.10f,
        widthScale = 0.92f,
    )
    "varsity" -> NetherFlowFontSpec(
        name = "Varsity",
        family = NfAnybodyBlackFamily,
        weight = FontWeight.Black,
        accentFamily = NfAnybodyItalicFamily,
        accentWeight = FontWeight.ExtraBold,
        accentItalic = true,
        accentScale = 1.06f,
        uppercase = true,
        letterSpacingSp = 0.1f,
        lineHeightRatio = 1.02f,
        widthScale = 0.98f,
    )
    "marquee", "dot", "mono" -> NetherFlowFontSpec(
        name = "Marquee",
        family = NfDotoFamily,
        weight = FontWeight.Black,
        accentFamily = NfSpaceMonoFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 0.94f,
        uppercase = true,
        letterSpacingSp = 0.8f,
        lineHeightRatio = 1.10f,
        widthScale = 0.88f,
        glow = true,
    )
    "gummy" -> NetherFlowFontSpec(
        name = "Gummy",
        family = NfSourGummyBlackFamily,
        weight = FontWeight.Black,
        accentFamily = NfSourGummyItalicFamily,
        accentWeight = FontWeight.SemiBold,
        accentItalic = true,
        accentScale = 1.06f,
        uppercase = true,
        letterSpacingSp = -0.1f,
        lineHeightRatio = 1.06f,
        widthScale = 0.86f,
    )
    "boom" -> NetherFlowFontSpec(
        name = "Boom",
        family = NfBangersFamily,
        weight = FontWeight.Normal,
        accentFamily = NfPermanentMarkerFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.04f,
        uppercase = true,
        letterSpacingSp = 0.6f,
        lineHeightRatio = 1.04f,
        widthScale = 1.04f,
    )
    "letter" -> NetherFlowFontSpec(
        name = "Letter",
        family = NfSpecialEliteFamily,
        weight = FontWeight.Normal,
        accentFamily = NfXanhMonoItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.06f,
        uppercase = true,
        letterSpacingSp = 0.2f,
        lineHeightRatio = 1.10f,
        widthScale = 0.90f,
    )
    "laser" -> NetherFlowFontSpec(
        name = "Laser",
        family = NfTiltPrismFamily,
        weight = FontWeight.Normal,
        accentFamily = NfSpaceMonoFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 0.94f,
        uppercase = true,
        letterSpacingSp = 0.6f,
        lineHeightRatio = 1.08f,
        widthScale = 0.88f,
        glow = true,
    )
    "poster" -> NetherFlowFontSpec(
        name = "Poster",
        family = NfAntonFamily,
        weight = FontWeight.Normal,
        accentFamily = NfInstrumentSerifItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.06f,
        uppercase = true,
        letterSpacingSp = 0.2f,
        lineHeightRatio = 1.12f,
        widthScale = 0.96f,
    )
    "clean", "modern sans", "liquid sans", "apple clean" -> NetherFlowFontSpec(
        name = "Clean",
        family = NfJakartaCleanFamily,
        weight = FontWeight.ExtraBold,
        accentFamily = NfInstrumentSerifItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.05f,
        uppercase = false,
        letterSpacingSp = -0.25f,
        lineHeightRatio = 1.22f,
        widthScale = 0.96f,
        glow = true,
    )
    else -> NetherFlowFontSpec(
        // Clean editorial mixed-case default (no screaming all-caps condensed blocks!)
        name = "Clean",
        family = NfJakartaCleanFamily,
        weight = FontWeight.ExtraBold,
        accentFamily = NfInstrumentSerifItalicFamily,
        accentWeight = FontWeight.Normal,
        accentItalic = true,
        accentScale = 1.05f,
        uppercase = false,
        letterSpacingSp = -0.25f,
        lineHeightRatio = 1.22f,
        widthScale = 0.96f,
        glow = true,
    )
}

private val NetherStopWords = setOf(
    "the", "and", "for", "that", "with", "you", "your", "are", "was", "but", "not",
    "this", "from", "its", "it's", "i'm", "can", "will", "just", "into", "out", "all",
    "yang", "dan", "aku", "kau", "ini", "itu", "tak", "ada", "dari", "untuk",
)

/**
 * Deterministic NetherFlow `.w.em` editorial contrast picker:
 * Highlights focal content word(s) using the pair's contrasting serif/script `accentFamily`
 * just like `volodya-rua/NetherFlow` (`<i>` / `.em` words in `.deck.lyr`).
 */
internal fun isNetherFlowEmphasizedWord(
    rawText: String,
    wordIndex: Int,
    totalWords: Int,
): Boolean {
    if (totalWords < 3) return false
    val cleaned = rawText.trim { !it.isLetterOrDigit() && it != '\'' }.lowercase(Locale.ROOT)
    if (cleaned.length < 4 || cleaned in NetherStopWords) return false
    return wordIndex == totalWords - 1 || (totalWords >= 6 && wordIndex == totalWords / 2)
}

/**
 * Resolves a guaranteed high-contrast, high-chroma NetherFlow mood palette so dark/brown/muted
 * album covers NEVER produce muddy dark highlight blocks behind `#0A0B10` dark ink!
 */
internal fun resolveNetherFlowMood(name: String, autoAccent: Color): NetherFlowMoodPalette {
    val found = NetherFlowMoods.firstOrNull { it.name.equals(name, ignoreCase = true) }
    if (found != null && found.name != "Auto") return found

    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(autoAccent.toArgb(), hsv)
    val hue = hsv[0]
    val rawSat = hsv[1]
    val rawVal = hsv[2]

    // If the seed accent is desaturated or muddy (like brown/grey), lean into NetherFlow's signature Ember/Gold (`#ff4a1c` / `#ffb21e`)
    val vividA = if (rawSat < 0.34f && rawVal < 0.72f) {
        Color(0xFFFF5E2B)
    } else {
        val boostedArgb = AndroidColor.HSVToColor(
            floatArrayOf(
                hue,
                rawSat.coerceIn(0.58f, 0.90f),
                rawVal.coerceAtLeast(0.96f),
            ),
        )
        val candidate = Color(boostedArgb)
        // Ensure luminance >= 0.42f so `#0A0B10` dark block ink always has >= 7:1 contrast!
        if (candidate.luminance() < 0.42f) lerp(candidate, Color(0xFFFFE57F), 0.42f) else candidate
    }
    val secondaryHue = (hue + 48f) % 360f
    val vividB = Color(
        AndroidColor.HSVToColor(
            floatArrayOf(secondaryHue, 0.78f, 0.98f),
        ),
    )

    return NetherFlowMoodPalette(
        name = "Auto",
        bg = lerp(Color(0xFF050403), vividA, 0.08f),
        a = vividA,
        b = vividB,
        ink = Color(0xFFF3ECE4),
    )
}

@Composable
internal fun NetherFlowBackdropCanvas(
    backdropName: String,
    palette: NetherFlowMoodPalette,
    phase: Float,
    beatPulse: Float,
    modifier: Modifier = Modifier,
) {
    if (backdropName.equals("Off", ignoreCase = true)) return
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val minDim = size.minDimension
        drawRect(color = palette.bg.copy(alpha = 0.62f))

        when (backdropName) {
            "Lava" -> {
                for (i in 0 until 4) {
                    val f = i.toFloat()
                    val cx = w * (0.5f + 0.34f * sin(phase * (0.7f + f * 0.18f) + f * 1.7f))
                    val cy = h * (0.5f + 0.32f * cos(phase * (0.55f + f * 0.21f) + f * 2.1f))
                    val r = minDim * (0.38f + 0.10f * sin(phase * 1.3f + f) + beatPulse * 0.08f)
                    val col = if (i % 2 == 0) palette.a else palette.b
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to col.copy(alpha = 0.30f),
                            0.55f to col.copy(alpha = 0.10f),
                            1f to Color.Transparent,
                            center = Offset(cx, cy),
                            radius = r,
                        ),
                        radius = r,
                        center = Offset(cx, cy),
                    )
                }
            }

            "Plasma" -> {
                val bands = 5
                for (b in 0 until bands) {
                    val t = b / bands.toFloat()
                    val col = lerp(palette.a, palette.b, 0.5f + 0.5f * sin(phase + b * 1.1f))
                    val path = Path()
                    val baseY = h * (0.18f + 0.64f * t)
                    path.moveTo(0f, baseY)
                    val steps = 20
                    for (s in 1..steps) {
                        val x = w * s / steps.toFloat()
                        val y = baseY + sin(s * 0.45f + phase * 2.1f + b) * (28f + beatPulse * 24f)
                        path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = col.copy(alpha = 0.22f),
                        style = Stroke(width = minDim * 0.08f, cap = StrokeCap.Round),
                    )
                }
            }

            "Starfield" -> {
                val cx = w * 0.5f
                val cy = h * 0.48f
                for (i in 0 until 64) {
                    val seed = i * 97.13f
                    val ang = (seed % 6.28318f)
                    val travel = ((phase * 0.42f + (i % 17) / 17f) % 1f)
                    val dist = travel * travel * minDim * 0.78f
                    val sx = cx + cos(ang) * dist
                    val sy = cy + sin(ang) * dist
                    val col = if (i % 3 == 0) palette.a else if (i % 3 == 1) palette.b else palette.ink
                    drawCircle(
                        color = col.copy(alpha = (0.15f + 0.75f * travel).coerceIn(0f, 0.85f)),
                        radius = (1.2f + 3.4f * travel),
                        center = Offset(sx, sy),
                    )
                }
            }

            "Tunnel" -> {
                val cx = w * 0.5f
                val cy = h * 0.48f
                for (rIdx in 0 until 8) {
                    val prog = ((phase * 0.35f + rIdx / 8f) % 1f)
                    val rad = (prog * prog * minDim * 0.78f).coerceAtLeast(8f)
                    val col = if (rIdx % 2 == 0) palette.a else palette.b
                    drawCircle(
                        color = col.copy(alpha = (1f - prog) * 0.28f),
                        radius = rad,
                        center = Offset(cx, cy),
                        style = Stroke(width = (1.5f + prog * 5f)),
                    )
                }
            }

            else -> {
                val c1 = Offset(w * (0.32f + 0.22f * sin(phase * 0.8f)), h * (0.30f + 0.12f * cos(phase * 0.6f)))
                val c2 = Offset(w * (0.70f + 0.20f * cos(phase * 0.7f)), h * (0.64f + 0.14f * sin(phase * 0.9f)))
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to palette.a.copy(alpha = 0.26f + beatPulse * 0.08f),
                        0.6f to palette.a.copy(alpha = 0.06f),
                        1f to Color.Transparent,
                        center = c1,
                        radius = minDim * 0.68f,
                    ),
                    radius = minDim * 0.68f,
                    center = c1,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to palette.b.copy(alpha = 0.24f + beatPulse * 0.08f),
                        0.6f to palette.b.copy(alpha = 0.06f),
                        1f to Color.Transparent,
                        center = c2,
                        radius = minDim * 0.65f,
                    ),
                    radius = minDim * 0.65f,
                    center = c2,
                )
            }
        }
    }
}

@Composable
internal fun NetherFlowEdgeFrameCanvas(
    edgeStyle: String,
    palette: NetherFlowMoodPalette,
    phase: Float,
    beatPulse: Float,
    modifier: Modifier = Modifier,
) {
    if (edgeStyle.equals("Off", ignoreCase = true)) return
    Canvas(modifier = modifier.fillMaxSize()) {
        drawNetherFlowEdges(edgeStyle, palette, phase, beatPulse)
    }
}

private fun DrawScope.drawNetherFlowEdges(
    edgeStyle: String,
    palette: NetherFlowMoodPalette,
    phase: Float,
    beatPulse: Float,
) {
    val w = size.width
    val h = size.height
    val corner = 28.dp.toPx()

    when (edgeStyle) {
        "Rim", "Aurora" -> {
            val depth = (22.dp.toPx() * (1f + beatPulse * 0.45f))
            val mix = 0.5f + 0.5f * sin(phase * 1.4f)
            val topCol = lerp(palette.a, palette.b, mix)
            val botCol = lerp(palette.b, palette.a, mix)
            val alpha = if (edgeStyle == "Aurora") 0.36f else 0.28f
            drawRect(
                brush = Brush.verticalGradient(listOf(topCol.copy(alpha = alpha), Color.Transparent), 0f, depth * 2.2f),
                size = Size(w, depth * 2.2f),
            )
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, botCol.copy(alpha = alpha)), h - depth * 2.2f, h),
                topLeft = Offset(0f, h - depth * 2.2f),
                size = Size(w, depth * 2.2f),
            )
            drawRect(
                brush = Brush.horizontalGradient(listOf(topCol.copy(alpha = alpha * 0.85f), Color.Transparent), 0f, depth * 1.6f),
                size = Size(depth * 1.6f, h),
            )
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, botCol.copy(alpha = alpha * 0.85f)), w - depth * 1.6f, w),
                topLeft = Offset(w - depth * 1.6f, 0f),
                size = Size(depth * 1.6f, h),
            )
        }

        "Neon", "Frame" -> {
            val pad = 6.dp.toPx()
            val strokeW = if (edgeStyle == "Neon") (2.6.dp.toPx() + beatPulse * 2.dp.toPx()) else 1.6.dp.toPx()
            val brush = Brush.sweepGradient(
                0.0f to palette.a,
                0.5f to palette.b,
                1.0f to palette.a,
                center = Offset(w * 0.5f, h * 0.5f),
            )
            if (edgeStyle == "Neon") {
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2f, h - pad * 2f),
                    cornerRadius = CornerRadius(corner, corner),
                    alpha = 0.24f + beatPulse * 0.18f,
                    style = Stroke(width = strokeW * 3.5f),
                )
            }
            drawRoundRect(
                brush = brush,
                topLeft = Offset(pad, pad),
                size = Size(w - pad * 2f, h - pad * 2f),
                cornerRadius = CornerRadius(corner, corner),
                alpha = 0.72f,
                style = Stroke(width = strokeW),
            )
        }

        "Wave", "Ripple" -> {
            val amp = (6.dp.toPx() + beatPulse * 10.dp.toPx())
            val steps = 42
            for (side in 0..1) {
                val p = Path()
                val baseY = if (side == 0) 10.dp.toPx() else h - 10.dp.toPx()
                val dir = if (side == 0) 1f else -1f
                for (i in 0..steps) {
                    val x = w * i / steps.toFloat()
                    val env = sin((i / steps.toFloat()) * PI).toFloat()
                    val y = baseY + dir * amp * env * (0.5f + 0.5f * sin(i * 0.55f + phase * 4.2f + side * 1.8f))
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                val col = if (side == 0) palette.a else palette.b
                drawPath(p, col.copy(alpha = 0.68f), style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
            }
        }

        "Bars", "Spikes" -> {
            val count = 28
            val barW = if (edgeStyle == "Spikes") 2.dp.toPx() else 4.dp.toPx()
            val maxLen = (14.dp.toPx() + beatPulse * 18.dp.toPx())
            for (i in 0 until count) {
                val t = (i + 0.5f) / count.toFloat()
                val y = h * (0.10f + 0.80f * t)
                val energy = abs(sin(i * 0.75f + phase * 4.8f)) * (0.35f + 0.65f * beatPulse)
                val len = 3.dp.toPx() + maxLen * energy
                val col = lerp(palette.a, palette.b, t)
                drawLine(col.copy(alpha = 0.72f), Offset(4.dp.toPx(), y), Offset(4.dp.toPx() + len, y), strokeWidth = barW, cap = StrokeCap.Round)
                drawLine(col.copy(alpha = 0.72f), Offset(w - 4.dp.toPx(), y), Offset(w - 4.dp.toPx() - len, y), strokeWidth = barW, cap = StrokeCap.Round)
            }
        }

        "Dots" -> {
            val count = 22
            for (i in 0 until count) {
                val t = (i + 0.5f) / count.toFloat()
                val pulse = 0.45f + 0.55f * abs(sin(i * 0.65f + phase * 3.6f))
                val r = (2.dp.toPx() + 3.dp.toPx() * pulse * (0.6f + 0.4f * beatPulse))
                val col = lerp(palette.a, palette.b, t).copy(alpha = 0.68f)
                drawCircle(col, r, Offset(8.dp.toPx(), h * (0.10f + 0.80f * t)))
                drawCircle(col, r, Offset(w - 8.dp.toPx(), h * (0.10f + 0.80f * t)))
            }
        }
    }
}
