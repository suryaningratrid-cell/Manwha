/*
 * ZYX Music Player (2026)
 * Reads the ZYX feature preferences into plain value objects the UI consumes.
 */

package app.zyx.music.zyx

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import app.zyx.music.utils.rememberEnumPreference
import app.zyx.music.utils.rememberPreference
import app.zyx.music.zyx.aura.ZyxAuraConfig
import app.zyx.music.zyx.background.ZyxAmbientReactivity
import app.zyx.music.zyx.background.ZyxAmbientSettings
import app.zyx.music.zyx.background.ZyxAmbientStyle
import app.zyx.music.zyx.lyrics.ZyxLyricsAnimation
import app.zyx.music.zyx.lyrics.ZyxLyricsStyleConfig
import app.zyx.music.zyx.lyrics.ZyxLyricsTimingMode
import app.zyx.music.zyx.settings.ZyxAmbientFollowArtworkKey
import app.zyx.music.zyx.settings.ZyxAmbientIntensityKey
import app.zyx.music.zyx.settings.ZyxAmbientOnHomeKey
import app.zyx.music.zyx.settings.ZyxAmbientOnPlayerKey
import app.zyx.music.zyx.settings.ZyxAmbientReactivityKey
import app.zyx.music.zyx.settings.ZyxAmbientSpeedKey
import app.zyx.music.zyx.settings.ZyxAmbientStyleKey
import app.zyx.music.zyx.settings.ZyxAuraEnabledKey
import app.zyx.music.zyx.settings.ZyxAuraIntensityKey
import app.zyx.music.zyx.settings.ZyxAuraPulseKey
import app.zyx.music.zyx.settings.ZyxAuraThemeLinkedKey
import app.zyx.music.zyx.settings.ZyxLyricsAccentKey
import app.zyx.music.zyx.settings.ZyxLyricsAnimatedEnabledKey
import app.zyx.music.zyx.settings.ZyxLyricsAnimationKey
import app.zyx.music.zyx.settings.ZyxLyricsFontSizeKey
import app.zyx.music.zyx.settings.ZyxLyricsTimingModeKey
import app.zyx.music.zyx.settings.ZyxThemeAccentOverrideKey
import app.zyx.music.zyx.settings.ZyxThemePackKey
import app.zyx.music.zyx.settings.ZyxVisualizerBarsKey
import app.zyx.music.zyx.settings.ZyxVisualizerOnPlayerKey
import app.zyx.music.zyx.settings.ZyxVisualizerSensitivityKey
import app.zyx.music.zyx.settings.ZyxVisualizerStyleKey
import app.zyx.music.zyx.theme.ZyxThemePack
import app.zyx.music.zyx.theme.ZyxThemeSpec
import app.zyx.music.zyx.visualizer.ZyxVisualizerConfig
import app.zyx.music.zyx.visualizer.ZyxVisualizerStyle

@Composable
fun rememberZyxAmbientSettings(): ZyxAmbientSettings {
    val (style) = rememberEnumPreference(ZyxAmbientStyleKey, ZyxAmbientStyle.Aurora)
    val (reactivity) = rememberEnumPreference(ZyxAmbientReactivityKey, ZyxAmbientReactivity.Subtle)
    val (intensity) = rememberPreference(ZyxAmbientIntensityKey, 0.65f)
    val (speed) = rememberPreference(ZyxAmbientSpeedKey, 1f)
    val (follow) = rememberPreference(ZyxAmbientFollowArtworkKey, true)
    return remember(style, reactivity, intensity, speed, follow) {
        ZyxAmbientSettings(
            style = style,
            reactivity = reactivity,
            intensity = intensity.coerceIn(0f, 1f),
            speed = speed.coerceIn(0.2f, 2.5f),
            followArtwork = follow,
        )
    }
}

@Composable
fun rememberZyxAmbientOnPlayer(): Boolean {
    val (on) = rememberPreference(ZyxAmbientOnPlayerKey, true)
    return on
}

@Composable
fun rememberZyxAmbientOnHome(): Boolean {
    val (on) = rememberPreference(ZyxAmbientOnHomeKey, false)
    return on
}

@Composable
fun rememberZyxLyricsStyle(accentFallback: Color): ZyxLyricsStyleConfig {
    val (animation) = rememberEnumPreference(ZyxLyricsAnimationKey, ZyxLyricsAnimation.Sweep)
    val (timing) = rememberEnumPreference(ZyxLyricsTimingModeKey, ZyxLyricsTimingMode.Auto)
    val (fontSize) = rememberPreference(ZyxLyricsFontSizeKey, 27f)
    val (accentHex) = rememberPreference(ZyxLyricsAccentKey, "")
    val accent = remember(accentHex, accentFallback) {
        parseColorOrNull(accentHex) ?: accentFallback
    }
    return remember(animation, timing, fontSize, accent) {
        ZyxLyricsStyleConfig(
            animation = animation,
            timingMode = timing,
            accentColor = accent,
            baseFontSizeSp = fontSize.coerceIn(18f, 44f),
        )
    }
}

@Composable
fun rememberZyxAnimatedLyricsEnabled(): Boolean {
    val (on) = rememberPreference(ZyxLyricsAnimatedEnabledKey, true)
    return on
}

@Composable
fun rememberZyxVisualizerConfig(accent: Color, secondary: Color): ZyxVisualizerConfig {
    val (style) = rememberEnumPreference(ZyxVisualizerStyleKey, ZyxVisualizerStyle.Bars)
    val (bars) = rememberPreference(ZyxVisualizerBarsKey, 48f)
    val (sensitivity) = rememberPreference(ZyxVisualizerSensitivityKey, 1.35f)
    return remember(style, bars, sensitivity, accent, secondary) {
        ZyxVisualizerConfig(
            style = style,
            barCount = bars.toInt().coerceIn(8, 128),
            accent = accent,
            secondary = secondary,
            sensitivity = sensitivity.coerceIn(0.3f, 3f),
        )
    }
}

@Composable
fun rememberZyxVisualizerOnPlayer(): Boolean {
    val (on) = rememberPreference(ZyxVisualizerOnPlayerKey, true)
    return on
}

@Composable
fun rememberZyxThemeSpec(accentFallback: Color): ZyxThemeSpec {
    val (pack) = rememberEnumPreference(ZyxThemePackKey, ZyxThemePack.Default)
    val (overrideHex) = rememberPreference(ZyxThemeAccentOverrideKey, "")
    val override = remember(overrideHex) { parseColorOrNull(overrideHex) }
    return remember(pack, override, accentFallback) {
        ZyxThemeSpec(pack, override ?: accentFallback.takeIf { pack == ZyxThemePack.Default })
    }
}

@Composable
fun rememberZyxAuraConfig(accent: Color, secondary: Color): ZyxAuraConfig {
    val (enabled) = rememberPreference(ZyxAuraEnabledKey, true)
    val (intensity) = rememberPreference(ZyxAuraIntensityKey, 0.85f)
    val (pulse) = rememberPreference(ZyxAuraPulseKey, true)
    val (themeLinked) = rememberPreference(ZyxAuraThemeLinkedKey, true)
    return remember(enabled, intensity, pulse, themeLinked, accent, secondary) {
        ZyxAuraConfig(
            enabled = enabled && themeLinked,
            intensity = intensity.coerceIn(0f, 1f),
            pulseWithMusic = pulse,
            accent = accent,
            secondary = secondary,
        )
    }
}

private fun parseColorOrNull(hex: String?): Color? {
    val clean = hex?.trim()?.removePrefix("#")?.takeIf { it.length == 6 || it.length == 8 } ?: return null
    return runCatching {
        val value = clean.toLong(16)
        if (clean.length == 6) Color(0xFF000000 or value) else Color(value)
    }.getOrNull()
}
