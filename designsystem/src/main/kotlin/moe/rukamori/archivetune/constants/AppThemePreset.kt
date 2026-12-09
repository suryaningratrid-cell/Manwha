/*
 * Noctyra Music (2026)
 * Complete Theme & Design System Presets ported natively from:
 * - Mochy-Music (https://github.com/realidkroo/Mochy-Music) — GPL-3.0
 * - ZYX (https://github.com/henrywizzrd/zyx) — MIT
 * - Levyra (https://github.com/LUC4N3X/Levyra-deepsound) — GPL-3.0
 * - FlaCore (https://github.com/TycamiTech/FlaCore) — Soft Porcelain Neumorphism
 * - Melo (https://github.com/aarush-io/melo) — GPL-3.0
 * - BitChord (https://github.com/kushagrasinghx/BitChord) — GPL-3.0
 */

package moe.rukamori.archivetune.constants

enum class AppThemePreset {
    NOCTYRA,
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
        get() = this == ZYX_POP

    val isMeloLook: Boolean
        get() = this == MELO || this == MELO_DAYLIGHT || this == MELO_FROST

    val isLiquidGlassLook: Boolean
        get() = this == LIQUID_GLASS || this == LIQUID_GLASS_PEARL

    val isTerminalLook: Boolean
        get() = this == MOCHY_TERMINAL || this == MOCHY_AMBER

    val isSquareLook: Boolean
        get() = isTerminalLook

    val isPureOutlineLook: Boolean
        get() = this == MOCHY_OUTLINE

    val intrinsicDarkMode: Boolean?
        get() =
            when (this) {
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
