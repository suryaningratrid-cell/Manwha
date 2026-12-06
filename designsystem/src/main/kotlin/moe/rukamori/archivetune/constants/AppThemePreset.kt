/*
 * Noctyra Music (2026)
 * Complete Theme & Look Presets ported from:
 * - Mochy-Music (https://github.com/realidkroo/Mochy-Music) — GPL-3.0
 * - BitChord (https://github.com/kushagrasinghx/BitChord) — GPL-3.0
 * - Melo (https://github.com/aarush-io/melo) — GPL-3.0
 */

package moe.rukamori.archivetune.constants

enum class AppThemePreset {
    NOCTYRA,
    MOCHY,
    MOCHY_OUTLINE,
    MOCHY_TERMINAL,
    MOCHY_AMBER,
    MOCHY_MIXIT,
    MOCHY_IPOD,
    MOCHY_BLUSH,
    MOCHY_PAPER,
    BITCHORD,
    MELO,
    DYNAMIC,
    ;

    val isMochyFamily: Boolean
        get() =
            when (this) {
                MOCHY,
                MOCHY_OUTLINE,
                MOCHY_TERMINAL,
                MOCHY_AMBER,
                MOCHY_MIXIT,
                MOCHY_IPOD,
                MOCHY_BLUSH,
                MOCHY_PAPER,
                -> true
                else -> false
            }

    val isTerminalLook: Boolean
        get() = this == MOCHY_TERMINAL || this == MOCHY_AMBER

    val isPureOutlineLook: Boolean
        get() = this == MOCHY_OUTLINE
}
