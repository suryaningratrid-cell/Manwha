/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.ui.theme

import android.graphics.Bitmap
import android.os.Build
import android.util.Base64
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.palette.graphics.Palette
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import moe.rukamori.archivetune.constants.AppFontPreference
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.core.common.math.calculateGradientDistanceScore

val DefaultThemeColor = Color(0xFFED5564)
val LocalArchiveTuneFontPreference = staticCompositionLocalOf { AppFontPreference.DEFAULT }
val LocalArchiveTuneFontFamily = staticCompositionLocalOf<FontFamily> { AppFontFamily }
val LocalDisableAnimations = staticCompositionLocalOf { false }

@Composable
fun rememberArchiveTuneLyricsFontFamily(): FontFamily {
    val fontPreference = LocalArchiveTuneFontPreference.current
    val fontFamily = LocalArchiveTuneFontFamily.current
    return remember(fontPreference, fontFamily) {
        if (fontPreference == AppFontPreference.DEFAULT) LyricsFontFamily else fontFamily
    }
}

data class ThemeSeedPalette(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val neutral: Color,
)

data class NoctyraSkinModuleSpec(
    val id: String,
    val name: String,
    val background: Color? = null,
    val surface: Color? = null,
    val primary: Color? = null,
    val secondary: Color? = null,
    val textPrimary: Color? = null,
    val border: Color? = null,
    val cornerRadiusDp: Float? = null,
    val forceDark: Boolean? = null,
    val useDotMatrix: Boolean = false,
    val useMonospace: Boolean = false,
)

val LocalNoctyraSkinModule = staticCompositionLocalOf<NoctyraSkinModuleSpec?> { null }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ArchiveTuneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    themeColor: Color = DefaultThemeColor,
    seedPalette: ThemeSeedPalette? = null,
    themePreset: AppThemePreset = AppThemePreset.NOCTYRA,
    skinModule: NoctyraSkinModuleSpec? = null,
    disableAnimations: Boolean = false,
    fontPreference: AppFontPreference = AppFontPreference.DEFAULT,
    customFontUri: String = "",
    meloRuntimeConfig: MeloThemeRuntimeConfig = MeloThemeRuntimeConfig(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val effectiveDarkTheme = remember(themePreset, darkTheme, skinModule) {
        skinModule?.forceDark ?: themePreset.resolveEffectiveDarkTheme(darkTheme)
    }
    val presetColorScheme = remember(themePreset, effectiveDarkTheme) {
        resolvePresetColorScheme(themePreset, effectiveDarkTheme)
    }
    val useSystemDynamicColor =
        (presetColorScheme == null && seedPalette == null && themeColor == DefaultThemeColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)

    val customFontFamily =
        produceState<FontFamily?>(
            initialValue = null,
            context,
            fontPreference,
            customFontUri,
        ) {
            value =
                if (fontPreference == AppFontPreference.CUSTOM && customFontUri.isNotBlank()) {
                    CustomFontLoader.loadFontFamily(context.applicationContext, customFontUri)
                } else {
                    null
                }
        }.value

    val resolvedFontFamily =
        remember(fontPreference, customFontFamily, themePreset, skinModule) {
            when {
                fontPreference == AppFontPreference.CUSTOM -> customFontFamily ?: AppFontFamily
                fontPreference == AppFontPreference.SYSTEM -> FontFamily.Default
                skinModule?.useMonospace == true -> MochyTerminalFontFamily
                skinModule?.useDotMatrix == true -> MeloSansFontFamily
                themePreset.isTerminalLook -> MochyTerminalFontFamily
                themePreset.isChordPlayMeloFusion -> MeloSansFontFamily
                themePreset.isVinylThemeFamily -> MeloSansFontFamily
                themePreset.isConvxFamily -> MeloSansFontFamily
                themePreset.isAudioMixFamily -> MeloSansFontFamily
                themePreset.isMeloLook -> MeloSansFontFamily
                themePreset.isLiquidGlassLook -> MeloSansFontFamily
                themePreset.isZyxFamily -> MeloSansFontFamily
                else -> AppFontFamily
            }
        }

    val typography =
        remember(themePreset, resolvedFontFamily, fontPreference, skinModule) {
            themeTypographyFor(
                preset = if (skinModule?.useDotMatrix == true) AppThemePreset.MELO else themePreset,
                resolvedFontFamily = resolvedFontFamily,
                isDefaultFontPref = fontPreference == AppFontPreference.DEFAULT,
            )
        }

    val motionScheme =
        remember(disableAnimations) {
            if (disableAnimations) DisabledMotionScheme else MotionScheme.expressive()
        }

    val appColorScheme =
        remember(seedPalette, themeColor, effectiveDarkTheme) {
            if (seedPalette != null) {
                if (effectiveDarkTheme) {
                    darkColorScheme(
                        primary = seedPalette.primary,
                        secondary = seedPalette.secondary,
                        tertiary = seedPalette.tertiary,
                        surface = seedPalette.neutral,
                        background = seedPalette.neutral
                    )
                } else {
                    lightColorScheme(
                        primary = seedPalette.primary,
                        secondary = seedPalette.secondary,
                        tertiary = seedPalette.tertiary,
                        surface = seedPalette.neutral,
                        background = seedPalette.neutral
                    )
                }
            } else {
                if (effectiveDarkTheme) {
                    generateDarkColorSchemeFromSeed(themeColor)
                } else {
                    generateLightColorSchemeFromSeed(themeColor)
                }
            }
        }



    val baseColorScheme =
        when {
            presetColorScheme != null -> presetColorScheme
            useSystemDynamicColor -> if (effectiveDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            else -> appColorScheme
        }

    val colorScheme =
        remember(baseColorScheme, pureBlack, effectiveDarkTheme, themePreset, skinModule) {
            val pb = if (
                effectiveDarkTheme &&
                pureBlack &&
                !themePreset.isChordPlayMeloFusion &&
                !themePreset.isVinylThemeFamily &&
                !themePreset.isConvxFamily &&
                !themePreset.isAudioMixFamily &&
                !themePreset.isMeloLook &&
                !themePreset.isLiquidGlassLook &&
                !themePreset.isZyxFamily &&
                !themePreset.isMochyFamily &&
                !themePreset.isLevyraFamily &&
                !themePreset.isFlaCoreLook
            ) {
                baseColorScheme.pureBlack(true)
            } else {
                baseColorScheme
            }
            if (skinModule == null) {
                pb
            } else {
                val modPri = skinModule.primary ?: pb.primary
                val modBg = skinModule.background ?: pb.background
                val modSurf = skinModule.surface ?: pb.surface
                val modTxt = skinModule.textPrimary ?: pb.onSurface
                val modSec = skinModule.secondary ?: pb.secondary
                pb.copy(
                    primary = modPri,
                    onPrimary = if (modPri.luminance() > 0.52f) Color(0xFF101012) else Color.White,
                    primaryContainer = modPri.copy(alpha = 0.22f),
                    onPrimaryContainer = modTxt,
                    secondary = modSec,
                    background = modBg,
                    onBackground = modTxt,
                    surface = modSurf,
                    onSurface = modTxt,
                    surfaceContainerLowest = modBg,
                    surfaceContainerLow = modSurf,
                    surfaceContainer = modSurf,
                    outlineVariant = skinModule.border ?: pb.outlineVariant,
                )
            }
        }

    val expressiveShapes =
        remember(themePreset) {
            when (themePreset) {
                AppThemePreset.MELO_NEO_BRUTAL_PAPER,
                AppThemePreset.MELO_NEO_BRUTAL_NIGHT,
                -> Shapes(
                    // Exact `aarush-io/melo` `BrutalTokens` (`CornerSm=6dp, CornerMd=10dp, CornerLg=16dp`)
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                )
                AppThemePreset.CHORDPLAY_MELO_FUSION,
                AppThemePreset.CHORDPLAY_FROST,
                AppThemePreset.CHORDPLAY_SUNSET_AMBER,
                AppThemePreset.CHORDPLAY_EMERALD_NOIR,
                AppThemePreset.CHORDPLAY_MONOCHROME,
                AppThemePreset.AURIS_LOSSLESS_INK,
                AppThemePreset.CONVX_HALLOWEEN,
                AppThemePreset.CONVX_CHRISTMAS,
                AppThemePreset.CONVX_NEW_YEAR,
                AppThemePreset.CONVX_DIWALI,
                AppThemePreset.CONVX_HOLI,
                AppThemePreset.CONVX_LUNAR_LANTERN,
                AppThemePreset.CONVX_EID_CRESCENT,
                AppThemePreset.CONVX_CUPERTINO_GLASS,
                -> Shapes(
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(26.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
                )
                AppThemePreset.VINYL_CLASSIC_33,
                AppThemePreset.VINYL_SL1200_CLUB,
                AppThemePreset.VINYL_WALNUT_TUBE,
                AppThemePreset.VINYL_JACKET_SLEEVE,
                AppThemePreset.VINYL_CRYSTAL_ACRYLIC,
                AppThemePreset.VINYL_GOLD_MASTER,
                AppThemePreset.VINYL_CYBER_SYNTH,
                AppThemePreset.AUDIOMIX_STUDIO_DARK,
                AppThemePreset.AUDIOMIX_STUDIO_LIGHT,
                AppThemePreset.AUDIOMIX_CLUB_NEON,
                AppThemePreset.AUDIOMIX_CINEMATIC_GOLD,
                AppThemePreset.AUDIOMIX_IN_FRAME_GLASS,
                AppThemePreset.AUDIOMIX_ANALOG_VU,
                AppThemePreset.AUDIOMIX_SYNTHWAVE_84,
                AppThemePreset.AUDIOMIX_ACID_RAVE,
                -> Shapes(
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(30.dp),
                )
                AppThemePreset.MOCHY_TERMINAL,
                AppThemePreset.MOCHY_AMBER,
                -> Shapes(
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
                )
                AppThemePreset.MOCHY_OUTLINE -> Shapes(
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                )
                AppThemePreset.LEVYRA_ATELIER -> Shapes(
                    // Exact `LUC4N3X/Levyra-deepsound` AtelierShapeScale (`AtelierTheme.kt`)
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(3.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                )
                AppThemePreset.LEVYRA_NOCTURNE -> Shapes(
                    // Exact `LUC4N3X/Levyra-deepsound` Nocturne78Shapes (`Nocturne78.kt`)
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                )
                AppThemePreset.FLACORE_PORCELAIN -> Shapes(
                    // Exact `TycamiTech/FlaCore` Soft Neumorphic 18dp..28dp radius ladder (`app_theme.dart`)
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                )
                AppThemePreset.MOCHY_IPOD,
                AppThemePreset.MOCHY_IPOD_BLACK,
                AppThemePreset.MOCHY_IPOD_U2,
                AppThemePreset.MOCHY_IPOD_DARK,
                -> Shapes(
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                )
                AppThemePreset.LIQUID_GLASS,
                AppThemePreset.LIQUID_GLASS_PEARL,
                -> Shapes(
                    // iOS 26 Apple Music Liquid Glass fluid capsule hierarchy
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
                )
                AppThemePreset.MELO,
                AppThemePreset.MELO_DAYLIGHT,
                AppThemePreset.MELO_FROST,
                -> Shapes(
                    // Exact `in.melo.ui.theme.Shapes` (`aarush-io/melo`)
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                )
                AppThemePreset.ZYX_POP -> Shapes(
                    // Exact `zyx/src/theme/pop.ts` Neo-Brutalist 14dp geometry
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(9.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
                )
                AppThemePreset.ZYX_AURORA,
                AppThemePreset.ZYX_METEOR,
                AppThemePreset.ZYX_STARRY,
                AppThemePreset.ZYX_SMOKE,
                AppThemePreset.ZYX_SAKURA,
                AppThemePreset.ZYX_FOREST,
                AppThemePreset.ZYX_OCEAN,
                AppThemePreset.ZYX_LATTE,
                AppThemePreset.ZYX_SNOW,
                -> Shapes(
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                )
                AppThemePreset.LEVYRA_AURA,
                AppThemePreset.LEVYRA_PRISM,
                AppThemePreset.LEVYRA_NEON_CYAN,
                -> Shapes(
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(26.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
                )
                AppThemePreset.BITCHORD -> Shapes(
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                )
                AppThemePreset.MOCHY,
                AppThemePreset.MOCHY_APPLE_DARK,
                AppThemePreset.MOCHY_BEDSIDE,
                AppThemePreset.MOCHY_BLUSH,
                AppThemePreset.MOCHY_MIXIT,
                AppThemePreset.MOCHY_PAPER,
                -> Shapes(
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(36.dp),
                )
                AppThemePreset.NOCTYRA,
                AppThemePreset.DYNAMIC,
                -> Shapes(
                    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    medium = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
                )
            }
        }

    val finalShapes = remember(expressiveShapes, skinModule) {
        val overrideR = skinModule?.cornerRadiusDp
        if (overrideR != null) {
            val r = overrideR.coerceIn(0f, 36f)
            Shapes(
                extraSmall = androidx.compose.foundation.shape.RoundedCornerShape((r * 0.45f).dp),
                small = androidx.compose.foundation.shape.RoundedCornerShape((r * 0.70f).dp),
                medium = androidx.compose.foundation.shape.RoundedCornerShape(r.dp),
                large = androidx.compose.foundation.shape.RoundedCornerShape((r * 1.35f).dp),
                extraLarge = androidx.compose.foundation.shape.RoundedCornerShape((r * 1.75f).dp),
            )
        } else {
            expressiveShapes
        }
    }

    CompositionLocalProvider(
        LocalArchiveTuneFontPreference provides fontPreference,
        LocalArchiveTuneFontFamily provides resolvedFontFamily,
        LocalDisableAnimations provides disableAnimations,
        LocalAppThemePreset provides themePreset,
        LocalNoctyraSkinModule provides skinModule,
        LocalMeloRuntimeConfig provides meloRuntimeConfig,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motionScheme,
            typography = typography,
            shapes = finalShapes,
        ) {
            YumaTheme(
                darkTheme = effectiveDarkTheme,
                themePreset = themePreset,
                content = content
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private object DisabledMotionScheme : MotionScheme {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = snap()
    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = snap()
}

private fun Int.toComposeColor(): Color = Color(this.toLong() and 0xFFFFFFFFL)

fun Bitmap.extractThemeColor(): Color {
    val palette = Palette.from(this).maximumColorCount(16).generate()
    val swatch = palette.vibrantSwatch
        ?: palette.dominantSwatch
        ?: palette.mutedSwatch
        ?: palette.lightVibrantSwatch
        ?: palette.darkVibrantSwatch
        ?: palette.lightMutedSwatch
        ?: palette.darkMutedSwatch

    return swatch?.rgb?.toComposeColor() ?: DefaultThemeColor
}

fun Bitmap.extractGradientColors(): List<Color> {
    val palette = Palette.from(this).maximumColorCount(48).generate()
    val swatches = palette.swatches.filter { it.population > 0 }.sortedByDescending { it.population }

    if (swatches.isEmpty()) {
        return listOf(Color(0xFF595959), Color(0xFF0D0D0D))
    }

    val first = swatches.first()
    val firstHsv = FloatArray(3)
    android.graphics.Color.colorToHSV(first.rgb, firstHsv)

    val second = swatches.drop(1).maxByOrNull { candidate ->
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(candidate.rgb, hsv)
        calculateGradientDistanceScore(firstHsv, hsv)
    } ?: first

    return listOf(first.rgb.toComposeColor(), second.rgb.toComposeColor()).sortedByDescending { it.luminance() }
}

fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) {
        copy(
            surface = Color.Black,
            background = Color.Black,
        )
    } else {
        this
    }

val ColorSaver = object : Saver<Color, Int> {
    override fun restore(value: Int): Color = value.toComposeColor()
    override fun SaverScope.save(value: Color): Int = value.toArgb()
}

@Serializable
data class ThemeExportV1(
    val version: Int = 1,
    val name: String? = null,
    val primary: String,
    val secondary: String,
    val tertiary: String,
    val neutral: String,
)

object ThemeSeedPaletteCodec {
    private const val PreferencePrefix = "seedPalette:"
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    fun encodeForPreference(palette: ThemeSeedPalette, name: String? = null): String {
        val payload = json.encodeToString(
            ThemeExportV1(
                name = name,
                primary = palette.primary.toHexArgbString(),
                secondary = palette.secondary.toHexArgbString(),
                tertiary = palette.tertiary.toHexArgbString(),
                neutral = palette.neutral.toHexArgbString(),
            ),
        )
        val b64 = Base64.encodeToString(payload.toByteArray(Charsets.UTF_8), Base64.URL_SAFE or Base64.NO_WRAP)
        return PreferencePrefix + b64
    }

    fun decodeFromPreference(value: String): ThemeSeedPalette? {
        if (!value.startsWith(PreferencePrefix)) return null
        val b64 = value.removePrefix(PreferencePrefix)
        val decoded = runCatching {
            val bytes = Base64.decode(b64, Base64.URL_SAFE or Base64.NO_WRAP)
            bytes.toString(Charsets.UTF_8)
        }.getOrNull() ?: return null
        return decodeFromJson(decoded)
    }

    fun encodeAsJson(palette: ThemeSeedPalette, name: String? = null): String =
        json.encodeToString(
            ThemeExportV1(
                name = name,
                primary = palette.primary.toHexArgbString(),
                secondary = palette.secondary.toHexArgbString(),
                tertiary = palette.tertiary.toHexArgbString(),
                neutral = palette.neutral.toHexArgbString(),
            ),
        )

    fun decodeFromJson(text: String): ThemeSeedPalette? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        return runCatching {
            val element = json.parseToJsonElement(trimmed)
            val obj = element.jsonObject

            val version = obj["version"]?.jsonPrimitive?.content?.toIntOrNull() ?: 1
            if (version != 1) return@runCatching null

            fun getColor(key: String): Color? = obj[key]?.jsonPrimitive?.content?.toColorOrNull()

            val primary = getColor("primary") ?: return@runCatching null
            val secondary = getColor("secondary") ?: primary
            val tertiary = getColor("tertiary") ?: primary
            val neutral = getColor("neutral") ?: primary

            ThemeSeedPalette(primary, secondary, tertiary, neutral)
        }.getOrNull() ?: decodeFromLegacyObject(trimmed)
    }

    fun extractNameFromJsonOrNull(text: String): String? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        return runCatching {
            val element: JsonElement = json.parseToJsonElement(trimmed)
            element.jsonObject["name"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    fun extractNameFromPreference(value: String): String? {
        if (!value.startsWith(PreferencePrefix)) return null
        val b64 = value.removePrefix(PreferencePrefix)
        val decoded = runCatching {
            val bytes = Base64.decode(b64, Base64.URL_SAFE or Base64.NO_WRAP)
            bytes.toString(Charsets.UTF_8)
        }.getOrNull() ?: return null
        return extractNameFromJsonOrNull(decoded)
    }

    private fun decodeFromLegacyObject(text: String): ThemeSeedPalette? {
        val trimmed = text.trim()
        if (!trimmed.startsWith("{")) return null
        return runCatching {
            val element = json.parseToJsonElement(trimmed)
            val obj = element.jsonObject

            fun getHex(key: String): String? = obj[key]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }

            val primary = getHex("primary")?.toColorOrNull() ?: return@runCatching null
            val secondary = getHex("secondary")?.toColorOrNull() ?: primary
            val tertiary = getHex("tertiary")?.toColorOrNull() ?: primary
            val neutral = getHex("neutral")?.toColorOrNull() ?: primary

            ThemeSeedPalette(primary, secondary, tertiary, neutral)
        }.getOrNull()
    }

    private fun Color.toHexArgbString(): String = String.format("#%08X", this.toArgb())

    private fun String.toColorOrNull(): Color? {
        val normalized = trim()
        if (normalized.isEmpty()) return null
        return runCatching {
            val withHash = if (normalized.startsWith("#")) normalized else "#$normalized"
            Color(android.graphics.Color.parseColor(withHash))
        }.getOrNull()
    }
    object ThemePalettes {
        fun generateRandomPalette(): ThemeSeedPalette {
            val random = java.util.Random()
            val primaryHue = random.nextFloat() * 360f
            val primarySaturation = 0.5f + random.nextFloat() * 0.4f
            val primaryLightness = 0.4f + random.nextFloat() * 0.25f

            val primary = hctToColor(primaryHue, primarySaturation, primaryLightness)
            val secondaryHue = (primaryHue + 30f + random.nextFloat() * 60f) % 360f
            val secondary = hctToColor(secondaryHue, primarySaturation * 0.9f, primaryLightness * 1.1f)
            val tertiaryHue = (primaryHue - 30f - random.nextFloat() * 60f + 360f) % 360f
            val tertiary = hctToColor(tertiaryHue, primarySaturation * 0.8f, primaryLightness * 0.95f)
            val neutralHue = (primaryHue + random.nextFloat() * 20f - 10f) % 360f
            val neutral = hctToColor(neutralHue, 0.1f, primaryLightness * 0.8f)

            return ThemeSeedPalette(
                primary = primary,
                secondary = secondary,
                tertiary = tertiary,
                neutral = neutral
            )
        }

        private fun hctToColor(hue: Float, saturation: Float, lightness: Float): Color {
            val hsv = floatArrayOf(hue, saturation, lightness)
            val argb = android.graphics.Color.HSVToColor(hsv)
            return Color(argb)
        }
    }

}
