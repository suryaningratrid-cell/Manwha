/*
 * ZYX Theme Studio (2026)
 * Extra themes ported/adapted for ZYX:
 *  - "Bitchord"  — Apple-Music-like restrained look with a warm chord accent
 *                  (inspired by kushagrasinghx/BitChord, GPL-3.0; not a verbatim copy of its assets)
 *  - "Melo"      — soft pastel, rounded, calm (Melo identity, adapted for ZYX)
 *  - "Aura"      — Bitchord's aura fork: gradient aura rings + glow behind the player
 * All three produce a full Material 3 ColorScheme so every existing Yuma screen picks them up
 * without per-screen changes.
 */

package app.zyx.music.zyx.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class ZyxThemePack(val label: String, val credit: String, val tagline: String) {
    Default("ZYX Default", "ZYX", "The neutral ZYX look: your accent colour, flowing glass."),
    Bitchord("Bitchord", "BitChord (GPL-3.0)", "Apple-Music calm, warm chord accent, dense typography."),
    Melo("Melo", "Melo", "Pastel, round and soft; big album art, gentle shadows."),
    Aura("Aura", "Aura (BitChord fork)", "Bitchord's structure with glowing aura rings."),
}

@Immutable
data class ZyxThemeSpec(
    val pack: ZyxThemePack,
    val accent: Color,
    val secondary: Color,
    val surfaceTint: Color,
    val cornerScale: Float,
    val auraGlow: Boolean,
    val auraIntensity: Float,
)

fun ZyxThemeSpec(
    pack: ZyxThemePack,
    accentOverride: Color? = null,
): ZyxThemeSpec {
    val base = when (pack) {
        ZyxThemePack.Default -> ZyxThemeSpec(
            pack = pack,
            accent = Color(0xFFED5564),
            secondary = Color(0xFFFF9AA5),
            surfaceTint = Color(0xFF2A2226),
            cornerScale = 1f,
            auraGlow = false,
            auraIntensity = 0f,
        )

        ZyxThemePack.Bitchord -> ZyxThemeSpec(
            pack = pack,
            accent = Color(0xFFFA2D48),
            secondary = Color(0xFFFF6B7A),
            surfaceTint = Color(0xFF1C1C1E),
            cornerScale = 0.85f,
            auraGlow = false,
            auraIntensity = 0f,
        )

        ZyxThemePack.Melo -> ZyxThemeSpec(
            pack = pack,
            accent = Color(0xFF7C9CFF),
            secondary = Color(0xFFFFA8C8),
            surfaceTint = Color(0xFFF3EFFA),
            cornerScale = 1.35f,
            auraGlow = false,
            auraIntensity = 0f,
        )

        ZyxThemePack.Aura -> ZyxThemeSpec(
            pack = pack,
            accent = Color(0xFF8B5CF6),
            secondary = Color(0xFF22D3EE),
            surfaceTint = Color(0xFF151224),
            cornerScale = 1.1f,
            auraGlow = true,
            auraIntensity = 0.85f,
        )
    }
    return accentOverride?.let {
        base.copy(accent = it, secondary = it.lighten(0.25f))
    } ?: base
}

/** Material 3 schemes derived from a spec, in ZYX's own tonal style. */
fun ZyxThemeSpec.darkScheme(): ColorScheme = darkColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = accent.darken(0.42f),
    onPrimaryContainer = accent.lighten(0.75f),
    secondary = secondary,
    onSecondary = Color.Black.copy(alpha = 0.85f),
    secondaryContainer = secondary.darken(0.55f),
    onSecondaryContainer = secondary.lighten(0.82f),
    tertiary = secondary.lighten(0.18f).rotateHue(pack, 18f),
    onTertiary = Color.Black,
    background = if (pack == ZyxThemePack.Melo) Color(0xFF141018) else Color(0xFF0B0B0F),
    onBackground = Color(0xFFEAE6F0),
    surface = if (pack == ZyxThemePack.Melo) Color(0xFF1A1420) else Color(0xFF101014),
    onSurface = Color(0xFFEAE6F0),
    surfaceVariant = Color(0xFF241E2C),
    onSurfaceVariant = Color(0xFFC9C2D6),
    surfaceContainer = Color(0xFF17121D),
    surfaceContainerHigh = Color(0xFF1E1826),
    surfaceContainerHighest = Color(0xFF261F30),
    surfaceContainerLow = Color(0xFF120E17),
    surfaceContainerLowest = Color(0xFF0A080D),
    outline = Color(0xFF6E6478),
    outlineVariant = Color(0xFF332B3D),
    error = Color(0xFFFF6B7A),
    inverseSurface = Color(0xFFEAE6F0),
    inverseOnSurface = Color(0xFF1A1420),
    inversePrimary = accent.darken(0.35f),
    scrim = Color.Black,
)

fun ZyxThemeSpec.lightScheme(): ColorScheme = lightColorScheme(
    primary = accent.darken(0.10f),
    onPrimary = Color.White,
    primaryContainer = accent.lighten(0.72f),
    onPrimaryContainer = accent.darken(0.55f),
    secondary = secondary.darken(0.18f),
    onSecondary = Color.White,
    secondaryContainer = secondary.lighten(0.66f),
    onSecondaryContainer = secondary.darken(0.5f),
    tertiary = secondary.darken(0.05f).rotateHue(pack, 24f),
    onTertiary = Color.White,
    background = if (pack == ZyxThemePack.Melo) Color(0xFFFBF8FF) else Color(0xFFF6F3F9),
    onBackground = Color(0xFF1B1522),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1522),
    surfaceVariant = Color(0xFFEDE7F3),
    onSurfaceVariant = Color(0xFF4E4659),
    surfaceContainer = Color(0xFFF3EEF8),
    surfaceContainerHigh = Color(0xFFEDE6F4),
    surfaceContainerHighest = Color(0xFFE6DEF0),
    surfaceContainerLow = Color(0xFFF9F6FC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    outline = Color(0xFF8A8095),
    outlineVariant = Color(0xFFD7CEE3),
    error = Color(0xFFB3261E),
    inverseSurface = Color(0xFF322B3B),
    inverseOnSurface = Color(0xFFF6EEFC),
    inversePrimary = accent.lighten(0.4f),
    scrim = Color.Black,
)

/** Accent roles for the ZYX-only surfaces (mini player, lyrics accents, aura rings). */
@Immutable
data class ZyxAccentRoles(
    val glowA: Color,
    val glowB: Color,
    val auraRing: Color,
    val lyricAccent: Color,
    val backgroundStyleHint: String?,
)

fun ZyxThemeSpec.accentRoles(): ZyxAccentRoles = ZyxAccentRoles(
    glowA = accent,
    glowB = secondary,
    auraRing = if (auraGlow) accent.copy(alpha = auraIntensity) else Color.Transparent,
    lyricAccent = accent.lighten(0.12f),
    backgroundStyleHint = when (pack) {
        ZyxThemePack.Bitchord -> "Smoke"
        ZyxThemePack.Melo -> "Sakura"
        ZyxThemePack.Aura -> "Nebula"
        else -> null
    },
)

internal fun Color.darken(amount: Float): Color = mixWith(Color.Black, amount.coerceIn(0f, 1f))

internal fun Color.lighten(amount: Float): Color = mixWith(Color.White, amount.coerceIn(0f, 1f))

internal fun Color.mixWith(other: Color, amount: Float): Color = Color(
    red = red + (other.red - red) * amount,
    green = green + (other.green - green) * amount,
    blue = blue + (other.blue - blue) * amount,
    alpha = alpha + (other.alpha - alpha) * amount,
)

internal fun Color.rotateHue(pack: ZyxThemePack, degrees: Float): Color {
    val shifted = when (pack) {
        ZyxThemePack.Melo -> degrees * 0.6f
        ZyxThemePack.Bitchord -> degrees * 0.25f
        ZyxThemePack.Aura -> degrees * 1.4f
        ZyxThemePack.Default -> 0f
    }
    if (shifted == 0f) return this
    // Cheap hue rotation in RGB (sufficient for tertiary accents).
    val rad = Math.toRadians(shifted.toDouble())
    val c = kotlin.math.cos(rad).toFloat()
    val s = kotlin.math.sin(rad).toFloat()
    val r = red * (0.213f + 0.787f * c - 0.213f * s) + green * (0.715f - 0.715f * c - 0.715f * s) + blue * (0.072f - 0.072f * c + 0.928f * s)
    val g = red * (0.213f - 0.213f * c + 0.143f * s) + green * (0.715f + 0.285f * c + 0.140f * s) + blue * (0.072f - 0.072f * c - 0.283f * s)
    val b = red * (0.213f - 0.213f * c - 0.787f * s) + green * (0.715f - 0.715f * c + 0.715f * s) + blue * (0.072f + 0.928f * c + 0.072f * s)
    return Color(r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f), alpha)
}
