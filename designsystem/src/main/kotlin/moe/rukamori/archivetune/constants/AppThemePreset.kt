/*
 * Flacore Music (2026)
 * Complete Theme & Design System Presets ported natively from:
 * - Mochy-Music (https://github.com/realidkroo/Mochy-Music) — GPL-3.0
 * - ZYX (https://github.com/henrywizzrd/zyx) — MIT
 * - Melo (https://github.com/aarush-io/melo) — GPL-3.0
 * - BitChord (https://github.com/kushagrasinghx/BitChord) — GPL-3.0
 */

package moe.rukamori.archivetune.constants

enum class AppThemePreset {
    NOCTYRA,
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
    MELO,
    ZYX_AURORA,
    ZYX_METEOR,
    ZYX_SMOKE,
    ZYX_SAKURA,
    ZYX_FOREST,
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

    val isZyxFamily: Boolean
        get() =
            when (this) {
                ZYX_AURORA,
                ZYX_METEOR,
                ZYX_SMOKE,
                ZYX_SAKURA,
                ZYX_FOREST,
                ZYX_POP,
                -> true
                else -> false
            }

    val isZyxLiquidGlass: Boolean
        get() = isZyxFamily && this != ZYX_POP

    val isZyxPopLook: Boolean
        get() = this == ZYX_POP

    val isMeloLook: Boolean
        get() = this == MELO

    val isTerminalLook: Boolean
        get() = this == MOCHY_TERMINAL || this == MOCHY_AMBER

    val isPureOutlineLook: Boolean
        get() = this == MOCHY_OUTLINE

    /**
     * Skins with a fixed dark/light visual identity in their upstream repos (`Mochy-Music` & `ZYX`)
     * return `true` (always dark) or `false` (always light) so clicking them in Settings or Player
     * immediately renders their signature skin regardless of the phone's system Dark Mode toggle!
     */
    val intrinsicDarkMode: Boolean?
        get() =
            when (this) {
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
                ZYX_AURORA,
                ZYX_METEOR,
                ZYX_SMOKE,
                ZYX_FOREST,
                -> true

                MOCHY_IPOD,
                MOCHY_PAPER,
                ZYX_SAKURA,
                -> false

                NOCTYRA,
                MELO,
                ZYX_POP,
                BITCHORD,
                DYNAMIC,
                -> null
            }

    fun resolveEffectiveDarkTheme(systemOrPrefDark: Boolean): Boolean =
        intrinsicDarkMode ?: systemOrPrefDark
}
