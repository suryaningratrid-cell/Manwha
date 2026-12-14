/*
 * Noctyra Music — Authentic Upstream GitHub Theme Presets (GPL-3.0-or-later)
 * Ported 1:1 from:
 * - code4nigel/ChordPlay (`ChordPlayTheme.kt`: Crimson, ElectricViolet, SunsetAmber, EmeraldNoir, Monochrome)
 * - aarush-io/melo (`MeloBrutal.kt` & `QuickThemes.kt`: BrutalLightColorScheme, BrutalDarkColorScheme, Yellow #FFD84D)
 * - OreoMuncher45/Auris (Auris Lossless Ink)
 * - ImAxRay/arc (`VinylArt.kt`: BLACK, COLOR, MARBLE, SPLATTER, CLEAR) + rajendra7169/blazify (`VinylTurntable.kt`)
 * - rajendra7169/blazify (`Festival.kt` & `FestivalLogoArt.kt`: Halloween, Christmas, New Year, Diwali, Holi, Lunar New Year, Eid)
 * - cosmictaserdev-creator/Convx (`CupertinoColors.kt`: AppleColors #FA233B / #1C1C1E / #2C2C2E)
 * - richyrichs-daylab/TrackLab (`AudioMixTheme.kt`) + EchoMusicApp/Echo-Music (`CrossmixStyles.kt`)
 */

package moe.rukamori.archivetune.constants

enum class AppThemePreset {
    NOCTYRA,
    // code4nigel/ChordPlay (All 5 official `ChordPlayTheme.kt` palettes) × aarush-io/melo (`MeloBrutal.kt`) + Auris
    CHORDPLAY_MELO_FUSION,      // ChordPlayCrimson (#FD3F69 / #0F080B) × Melo Chrome
    CHORDPLAY_FROST,            // ElectricViolet (#7C4DFF / #00D2D3 / #0B0C10)
    CHORDPLAY_SUNSET_AMBER,     // SunsetAmber (#FF9F43 / #FF6B6B / #0E0B09)
    CHORDPLAY_EMERALD_NOIR,     // EmeraldNoir (#00E676 / #00B0FF / #08100C)
    CHORDPLAY_MONOCHROME,       // Monochrome (#FFFFFF / #09090B)
    MELO_NEO_BRUTAL_PAPER,      // aarush-io/melo `BrutalLightColorScheme` (#FAF6EE / #2F5BFF / #FFD84D)
    MELO_NEO_BRUTAL_NIGHT,      // aarush-io/melo `BrutalDarkColorScheme` (#18161A / #7EA0FF / #FFD84D)
    AURIS_LOSSLESS_INK,         // OreoMuncher45/Auris Pure Dark Ink
    // Authentic Vinyl Collection: ImAxRay/arc (5 `VinylFinish`) + code4nigel/ChordPlay + cosmictaserdev-creator/Convx
    VINYL_CLASSIC_33,           // ImAxRay/arc `VinylFinish.BLACK` + blazify `VinylTurntable`
    VINYL_SL1200_CLUB,          // ImAxRay/arc `VinylFinish.COLOR`
    VINYL_WALNUT_TUBE,          // ImAxRay/arc `VinylFinish.MARBLE` (#EEE4D4 wave marble)
    VINYL_JACKET_SLEEVE,        // code4nigel/ChordPlay `ChordPlayVinylRecord` (Jacket Sleeve)
    VINYL_CRYSTAL_ACRYLIC,      // ImAxRay/arc `VinylFinish.CLEAR` (Translucent over blurred cover)
    VINYL_GOLD_MASTER,          // ImAxRay/arc `VinylFinish.SPLATTER` (640-droplet tri-ink splatter)
    VINYL_CYBER_SYNTH,          // cosmictaserdev-creator/Convx `VinylCoverStyle` + `CloverCoverStyle`
    // Authentic Festival & ConvX Pack: rajendra7169/blazify (`Festival.kt`) + cosmictaserdev-creator/Convx (`CupertinoColors.kt`)
    CONVX_HALLOWEEN,            // blazify `Festival.HALLOWEEN` (Moon + Bats #AB47BC + Jack-o'-Lantern #FFA726)
    CONVX_CHRISTMAS,            // blazify `Festival.CHRISTMAS` (Santa Hat #EF5350 + Snowflakes #90CAF9)
    CONVX_NEW_YEAR,             // blazify `Festival.NEW_YEAR` (Fireworks #FFC107 / #EC407A / #26C6DA)
    CONVX_DIWALI,               // blazify `Festival.DIWALI` (Clay Diya #BF360C + Marigold #FF9800)
    CONVX_HOLI,                 // blazify `Festival.HOLI` (Gulal Powder #EC407A / #43A047 / #1E88E5 / #FDD835)
    CONVX_LUNAR_LANTERN,        // blazify `Festival.LUNAR_NEW_YEAR` (Red Lantern #EF5350 + Plum Blossom #F48FB1)
    CONVX_EID_CRESCENT,         // blazify `Festival.EID_AL_FITR` (Crescent #81C784 + Brass Fanous #FFC107)
    CONVX_CUPERTINO_GLASS,      // Convx `AppleColors` (#FA233B / #000000 / #1C1C1E / #2C2C2E)
    // Authentic AudioMix & Crossmix Pack: TrackLab `AudioMixTheme` + Echo-Music `CrossmixStyles.kt`
    AUDIOMIX_STUDIO_DARK,       // TrackLab `AudioMixDarkColorScheme` (#000000 / #1E1E1E / #2B2B2B / #8FB1FF)
    AUDIOMIX_STUDIO_LIGHT,      // TrackLab `AudioMixLightColorScheme` (#FFFFFF / #F7F7F7 / #CCCCCC / #0044CC)
    AUDIOMIX_CLUB_NEON,         // CrossmixStyles `BassSwap`
    AUDIOMIX_CINEMATIC_GOLD,    // CrossmixStyles `HarmonicGlide`
    AUDIOMIX_IN_FRAME_GLASS,    // CrossmixStyles `SilkBlend`
    AUDIOMIX_ANALOG_VU,         // CrossmixStyles `DubThrow`
    AUDIOMIX_SYNTHWAVE_84,      // CrossmixStyles `FilterSweep`
    AUDIOMIX_ACID_RAVE,         // CrossmixStyles `HighPassLift`
    // Liquid Glass Music
    LIQUID_GLASS,
    LIQUID_GLASS_PEARL,
    // realidkroo/Mochy-Music
    MOCHY,
    MOCHY_APPLE_DARK,
    MOCHY_IPOD,
    MOCHY_IPOD_BLACK,
    MOCHY_IPOD_U2,
    MOCHY_IPOD_DARK,
    MOCHY_MIXIT,
    MOCHY_BEDSIDE,
    MOCHY_OUTLINE,
    MOCHY_TERMINAL,
    MOCHY_AMBER,
    MOCHY_BLUSH,
    MOCHY_PAPER,
    // LUC4N3X/Levyra-deepsound
    LEVYRA_AURA,
    LEVYRA_ATELIER,
    LEVYRA_NOCTURNE,
    LEVYRA_PRISM,
    LEVYRA_NEON_CYAN,
    // TycamiTech/FlaCore
    FLACORE_PORCELAIN,
    // aarush-io/melo
    MELO,
    MELO_DAYLIGHT,
    MELO_FROST,
    // henrywizzrd/zyx
    ZYX_AURORA,
    ZYX_METEOR,
    ZYX_STARRY,
    ZYX_SMOKE,
    ZYX_SAKURA,
    ZYX_FOREST,
    ZYX_OCEAN,
    ZYX_LATTE,
    ZYX_SNOW,
    ZYX_POP,
    BITCHORD,
    DYNAMIC,
    ;

    val isChordPlayMeloFusion: Boolean
        get() =
            when (this) {
                CHORDPLAY_MELO_FUSION,
                CHORDPLAY_FROST,
                CHORDPLAY_SUNSET_AMBER,
                CHORDPLAY_EMERALD_NOIR,
                CHORDPLAY_MONOCHROME,
                MELO_NEO_BRUTAL_PAPER,
                MELO_NEO_BRUTAL_NIGHT,
                AURIS_LOSSLESS_INK,
                -> true
                else -> false
            }

    val isMeloBrutalLook: Boolean
        get() = this == MELO_NEO_BRUTAL_PAPER || this == MELO_NEO_BRUTAL_NIGHT

    val isVinylThemeFamily: Boolean
        get() =
            when (this) {
                VINYL_CLASSIC_33,
                VINYL_SL1200_CLUB,
                VINYL_WALNUT_TUBE,
                VINYL_JACKET_SLEEVE,
                VINYL_CRYSTAL_ACRYLIC,
                VINYL_GOLD_MASTER,
                VINYL_CYBER_SYNTH,
                -> true
                else -> false
            }

    val isConvxFamily: Boolean
        get() =
            when (this) {
                CONVX_HALLOWEEN,
                CONVX_CHRISTMAS,
                CONVX_NEW_YEAR,
                CONVX_DIWALI,
                CONVX_HOLI,
                CONVX_LUNAR_LANTERN,
                CONVX_EID_CRESCENT,
                CONVX_CUPERTINO_GLASS,
                -> true
                else -> false
            }

    val isConvxSeasonal: Boolean
        get() = isConvxFamily && this != CONVX_CUPERTINO_GLASS

    val isAudioMixFamily: Boolean
        get() =
            when (this) {
                AUDIOMIX_STUDIO_DARK,
                AUDIOMIX_STUDIO_LIGHT,
                AUDIOMIX_CLUB_NEON,
                AUDIOMIX_CINEMATIC_GOLD,
                AUDIOMIX_IN_FRAME_GLASS,
                AUDIOMIX_ANALOG_VU,
                AUDIOMIX_SYNTHWAVE_84,
                AUDIOMIX_ACID_RAVE,
                -> true
                else -> false
            }

    val isMochyFamily: Boolean
        get() =
            when (this) {
                MOCHY,
                MOCHY_APPLE_DARK,
                MOCHY_IPOD,
                MOCHY_IPOD_BLACK,
                MOCHY_IPOD_U2,
                MOCHY_IPOD_DARK,
                MOCHY_MIXIT,
                MOCHY_BEDSIDE,
                MOCHY_OUTLINE,
                MOCHY_TERMINAL,
                MOCHY_AMBER,
                MOCHY_BLUSH,
                MOCHY_PAPER,
                -> true
                else -> false
            }

    val isMochyIpodFamily: Boolean
        get() =
            when (this) {
                MOCHY_IPOD,
                MOCHY_IPOD_BLACK,
                MOCHY_IPOD_U2,
                MOCHY_IPOD_DARK,
                -> true
                else -> false
            }

    val isLevyraFamily: Boolean
        get() =
            when (this) {
                LEVYRA_AURA,
                LEVYRA_ATELIER,
                LEVYRA_NOCTURNE,
                LEVYRA_PRISM,
                LEVYRA_NEON_CYAN,
                -> true
                else -> false
            }

    val isFlaCoreLook: Boolean
        get() = this == FLACORE_PORCELAIN

    val isZyxFamily: Boolean
        get() =
            when (this) {
                ZYX_AURORA,
                ZYX_METEOR,
                ZYX_STARRY,
                ZYX_SMOKE,
                ZYX_SAKURA,
                ZYX_FOREST,
                ZYX_OCEAN,
                ZYX_LATTE,
                ZYX_SNOW,
                ZYX_POP,
                -> true
                else -> false
            }

    val isZyxLiquidGlass: Boolean
        get() = isZyxFamily && this != ZYX_POP

    val isZyxPopLook: Boolean
        get() = this == ZYX_POP || isMeloBrutalLook

    val isMeloLook: Boolean
        get() =
            this == MELO ||
                this == MELO_DAYLIGHT ||
                this == MELO_FROST ||
                this == CHORDPLAY_MELO_FUSION ||
                this == CHORDPLAY_FROST ||
                this == CHORDPLAY_SUNSET_AMBER ||
                this == CHORDPLAY_EMERALD_NOIR ||
                this == CHORDPLAY_MONOCHROME ||
                isMeloBrutalLook

    val isLiquidGlassLook: Boolean
        get() =
            this == LIQUID_GLASS ||
                this == LIQUID_GLASS_PEARL ||
                this == CONVX_CUPERTINO_GLASS ||
                this == AUDIOMIX_IN_FRAME_GLASS ||
                this == VINYL_CRYSTAL_ACRYLIC

    val isTerminalLook: Boolean
        get() = this == MOCHY_TERMINAL || this == MOCHY_AMBER

    val isSquareLook: Boolean
        get() = isTerminalLook

    val isPureOutlineLook: Boolean
        get() = this == MOCHY_OUTLINE

    val seasonalEmojiBadge: String?
        get() =
            when (this) {
                CONVX_HALLOWEEN -> "Halloween"
                CONVX_CHRISTMAS -> "Christmas"
                CONVX_NEW_YEAR -> "New Year"
                CONVX_DIWALI -> "Diwali"
                CONVX_HOLI -> "Holi"
                CONVX_LUNAR_LANTERN -> "Lunar New Year"
                CONVX_EID_CRESCENT -> "Eid"
                else -> null
            }

    val intrinsicDarkMode: Boolean?
        get() =
            when (this) {
                MELO_NEO_BRUTAL_NIGHT,
                AURIS_LOSSLESS_INK,
                VINYL_CLASSIC_33,
                VINYL_SL1200_CLUB,
                VINYL_WALNUT_TUBE,
                VINYL_JACKET_SLEEVE,
                VINYL_CRYSTAL_ACRYLIC,
                VINYL_GOLD_MASTER,
                VINYL_CYBER_SYNTH,
                CONVX_HALLOWEEN,
                CONVX_CHRISTMAS,
                CONVX_NEW_YEAR,
                CONVX_DIWALI,
                CONVX_HOLI,
                CONVX_LUNAR_LANTERN,
                CONVX_EID_CRESCENT,
                CONVX_CUPERTINO_GLASS,
                AUDIOMIX_STUDIO_DARK,
                AUDIOMIX_CLUB_NEON,
                AUDIOMIX_CINEMATIC_GOLD,
                AUDIOMIX_IN_FRAME_GLASS,
                AUDIOMIX_ANALOG_VU,
                AUDIOMIX_SYNTHWAVE_84,
                AUDIOMIX_ACID_RAVE,
                LIQUID_GLASS,
                MOCHY,
                MOCHY_APPLE_DARK,
                MOCHY_IPOD_BLACK,
                MOCHY_IPOD_U2,
                MOCHY_IPOD_DARK,
                MOCHY_MIXIT,
                MOCHY_BEDSIDE,
                MOCHY_OUTLINE,
                MOCHY_TERMINAL,
                MOCHY_AMBER,
                MOCHY_BLUSH,
                LEVYRA_AURA,
                LEVYRA_ATELIER,
                LEVYRA_NOCTURNE,
                LEVYRA_PRISM,
                LEVYRA_NEON_CYAN,
                MELO_FROST,
                ZYX_AURORA,
                ZYX_METEOR,
                ZYX_STARRY,
                ZYX_SMOKE,
                ZYX_FOREST,
                -> true
                MELO_NEO_BRUTAL_PAPER,
                AUDIOMIX_STUDIO_LIGHT,
                MOCHY_IPOD,
                LIQUID_GLASS_PEARL,
                MOCHY_PAPER,
                FLACORE_PORCELAIN,
                MELO_DAYLIGHT,
                ZYX_SAKURA,
                ZYX_OCEAN,
                ZYX_LATTE,
                ZYX_SNOW,
                -> false
                NOCTYRA,
                CHORDPLAY_MELO_FUSION,
                CHORDPLAY_FROST,
                CHORDPLAY_SUNSET_AMBER,
                CHORDPLAY_EMERALD_NOIR,
                CHORDPLAY_MONOCHROME,
                MELO,
                ZYX_POP,
                BITCHORD,
                DYNAMIC,
                -> null
            }

    fun resolveEffectiveDarkTheme(userDarkTheme: Boolean): Boolean =
        intrinsicDarkMode ?: userDarkTheme
}
