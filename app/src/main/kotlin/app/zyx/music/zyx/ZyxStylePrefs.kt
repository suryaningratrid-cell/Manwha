/*
 * ZYX Music Player (2026)
 * Visualizer + Wrapped look selectors, on top of the base preferences in ZyxSettings.kt.
 */

package app.zyx.music.zyx

import androidx.compose.runtime.Composable
import app.zyx.music.utils.rememberEnumPreference
import app.zyx.music.utils.rememberPreference
import app.zyx.music.zyx.settings.ZyxMiniPlayerEnabledKey
import app.zyx.music.zyx.settings.ZyxNzikEnabledKey
import app.zyx.music.zyx.settings.ZyxNzikStyleKey
import app.zyx.music.zyx.settings.ZyxSpatialVisualizerEnabledKey
import app.zyx.music.zyx.settings.ZyxWrappedStyleKey
import app.zyx.music.zyx.visualizer.ZyxNzikStyle
import app.zyx.music.zyx.wrapped.ZyxWrappedLook

@Composable
fun rememberZyxNzikEnabled(): Boolean {
    val (on) = rememberPreference(ZyxNzikEnabledKey, false)
    return on
}

@Composable
fun rememberZyxNzikStyle(): ZyxNzikStyle {
    val (style) = rememberEnumPreference(ZyxNzikStyleKey, ZyxNzikStyle.InkFlow)
    return style
}

@Composable
fun rememberZyxSpatialVisualizerEnabled(): Boolean {
    val (on) = rememberPreference(ZyxSpatialVisualizerEnabledKey, false)
    return on
}

@Composable
fun rememberZyxWrappedLook(): ZyxWrappedLook {
    val (look) = rememberEnumPreference(ZyxWrappedStyleKey, ZyxWrappedLook.Classic)
    return look
}

@Composable
fun rememberZyxMiniPlayerEnabled(): Boolean {
    val (on) = rememberPreference(ZyxMiniPlayerEnabledKey, true)
    return on
}
