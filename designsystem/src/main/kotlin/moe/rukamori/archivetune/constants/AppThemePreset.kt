/*
 * Noctyra Music (2026)
 * Complete Theme & Design System Presets ported natively from:
 * - ChordPlay × Melo Full-App UI Fusion (code4nigel/ChordPlay × aarush-io/melo) — GPL-3.0
 * - Auris (OreoMuncher45/Auris) — GPL-3.0
 * - Complete Vinyl / Piringan Hitam Turntable Collection (ChordPlay, Technics SL-1200, Blazify, FlaCore)
 * - ConvX Seasonal & Signature Pack (cosmictaserdev-creator/Convx + Halloween & Festivals) — GPL-3.0
 * - Complete AudioMix Studio & Club Pack (TrackLab AudioMix, Studio, Club, Cinematic, Synthwave, Acid)
 * - Mochy-Music (realidkroo/Mochy-Music), ZYX, Levyra, FlaCore, BitChord
 */

package moe.rukamori.archivetune.constants

enum class AppThemePreset {
    NOCTYRA,
    // ChordPlay × Melo Full-App Fused UI & Auris Collection
    CHORDPLAY_MELO_FUSION,
    CHORDPLAY_FROST,
    MELO_NEO_BRUTAL_PAPER,
    MELO_NEO_BRUTAL_NIGHT,
    AURIS_LOSSLESS_INK,
    // Complete Vinyl / Piringan Hitam Collection (7 Presets)
    VINYL_CLASSIC_33,
    VINYL_SL1200_CLUB,
    VINYL_WALNUT_TUBE,
    VINYL_JACKET_SLEEVE,
    VINYL_CRYSTAL_ACRYLIC,
    VINYL_GOLD_MASTER,
    VINYL_CYBER_SYNTH,
    // ConvX Halloween + Complete ConvX Seasonal & Signature Collection (8 Presets)
    CONVX_HALLOWEEN,
    CONVX_CHRISTMAS,
    CONVX_NEW_YEAR,
    CONVX_DIWALI,
    CONVX_HOLI,
    CONVX_LUNAR_LANTERN,
    CONVX_EID_CRESCENT,
    CONVX_CUPERTINO_GLASS,
    // Complete AudioMix Theme Port (8 Presets)
    AUDIOMIX_STUDIO_DARK,
    AUDIOMIX_STUDIO_LIGHT,
    AUDIOMIX_CLUB_NEON,
    AUDIOMIX_CINEMATIC_GOLD,
    AUDIOMIX_IN_FRAME_GLASS,
    AUDIOMIX_ANALOG_VU,
    AUDIOMIX_SYNTHWAVE_84,
    AUDIOMIX_ACID_RAVE,
    // Liquid Glass Music (iOS 26 Apple Music Refractive Liquid Glass System)
    LIQUID_GLASS,
    LIQUID_GLASS_PEARL,
    // realidkroo/Mochy-Music (13 Skins)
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
    // LUC4N3X/Levyra-deepsound (5 Skins)
    LEVYRA_AURA,
    LEVYRA_ATELIER,
    LEVYRA_NOCTURNE,
    LEVYRA_PRISM,
    LEVYRA_NEON_CYAN,
    // TycamiTech/FlaCore (Soft Porcelain Neumorphism)
    FLACORE_PORCELAIN,
    // aarush-io/melo (Complete Melo Theme Family)
    MELO,
    MELO_DAYLIGHT,
    MELO_FROST,
    // henrywizzrd/zyx (10 Presets)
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
                CONVX_HALLOWEEN -> "🎃"
                CONVX_CHRISTMAS -> "🎄"
                CONVX_NEW_YEAR -> "🎆"
                CONVX_DIWALI -> "🪔"
                CONVX_HOLI -> "🎨"
                CONVX_LUNAR_LANTERN -> "🏮"
                CONVX_EID_CRESCENT -> "🌙"
                else -> null
            }

    val intrinsicDarkMode: Boolean?
        get() =
            when (this) {
                CHORDPLAY_MELO_FUSION,
                CHORDPLAY_FROST,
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
                MELO,
                ZYX_POP,
                BITCHORD,
                DYNAMIC,
                -> null
            }

    fun resolveEffectiveDarkTheme(userDarkTheme: Boolean): Boolean =
        intrinsicDarkMode ?: userDarkTheme
}
