/*
 * ZYX Music Player (2026)
 * The ZYX Studio screen: every ported feature has a real switch here, and each switch is wired
 * to the same preference keys the features read at runtime.
 */

package app.zyx.music.zyx

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import app.zyx.music.R
import app.zyx.music.ui.component.EnumListPreference
import app.zyx.music.ui.component.PreferenceEntry
import app.zyx.music.ui.component.PreferenceGroup
import app.zyx.music.ui.component.SwitchPreference
import app.zyx.music.ui.screens.settings.components.YumaSettingsScaffold
import app.zyx.music.ui.utils.backToMain
import app.zyx.music.utils.rememberEnumPreference
import app.zyx.music.utils.rememberPreference
import app.zyx.music.zyx.background.ZyxAmbientReactivity
import app.zyx.music.zyx.background.ZyxAmbientStyle
import app.zyx.music.zyx.lyrics.ZyxLyricsAnimation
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
import app.zyx.music.zyx.settings.ZyxLyricsAnimatedEnabledKey
import app.zyx.music.zyx.settings.ZyxLyricsAnimationKey
import app.zyx.music.zyx.settings.ZyxLyricsFontSizeKey
import app.zyx.music.zyx.settings.ZyxLyricsTimingModeKey
import app.zyx.music.zyx.settings.ZyxMiniPlayerEnabledKey
import app.zyx.music.zyx.settings.ZyxThemePackKey
import app.zyx.music.zyx.settings.ZyxNzikEnabledKey
import app.zyx.music.zyx.settings.ZyxNzikStyleKey
import app.zyx.music.zyx.settings.ZyxSpatialVisualizerEnabledKey
import app.zyx.music.zyx.settings.ZyxVisualizerBarsKey
import app.zyx.music.zyx.settings.ZyxVisualizerOnPlayerKey
import app.zyx.music.zyx.settings.ZyxVisualizerSensitivityKey
import app.zyx.music.zyx.settings.ZyxVisualizerStyleKey
import app.zyx.music.zyx.settings.ZyxWrappedEnabledKey
import app.zyx.music.zyx.settings.ZyxWrappedStyleKey
import app.zyx.music.zyx.theme.ZyxThemePack
import app.zyx.music.zyx.visualizer.ZyxNzikStyle
import app.zyx.music.zyx.visualizer.ZyxVisualizerStyle
import app.zyx.music.zyx.wrapped.ZyxWrappedLook
import kotlin.math.roundToInt

@Composable
fun ZyxSettingsScreen(navController: NavController) {
    YumaSettingsScaffold(
        title = { Text("ZYX Studio") },
        onBackClick = navController::navigateUp,
        onBackLongClick = navController::backToMain,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Background, lyrics, visualizer, themes and recap — every switch below drives the live feature.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            AmbientSection()
            LyricsSection()
            VisualizerSection()
            ThemeSection()
            AuraSection()
            MiniPlayerSection()
            WrappedSection()
            PreferenceGroup(title = "Credits") {
                item {
                    PreferenceEntry(
                        title = { Text("Ambient styles") },
                        description = "Port of henrywizzrd/zyx effects (MIT)",
                    )
                }
                item {
                    PreferenceEntry(
                        title = { Text("Animated lyrics") },
                        description = "Port of NetherFlow lyric stage (GPL-3.0)",
                    )
                }
                item {
                    PreferenceEntry(
                        title = { Text("Themes & Aura") },
                        description = "Inspired by BitChord (GPL-3.0) and the Aura fork",
                    )
                }
            }
        }
    }
}

@Composable
private fun AmbientSection() {
    val (style, onStyle) = rememberEnumPreference(ZyxAmbientStyleKey, ZyxAmbientStyle.Aurora)
    val (reactivity, onReactivity) = rememberEnumPreference(ZyxAmbientReactivityKey, ZyxAmbientReactivity.Subtle)
    val (intensity, onIntensity) = rememberPreference(ZyxAmbientIntensityKey, 0.65f)
    val (speed, onSpeed) = rememberPreference(ZyxAmbientSpeedKey, 1f)
    val (follow, onFollow) = rememberPreference(ZyxAmbientFollowArtworkKey, true)
    val (onPlayer, onPlayerChange) = rememberPreference(ZyxAmbientOnPlayerKey, true)
    val (onHome, onHomeChange) = rememberPreference(ZyxAmbientOnHomeKey, false)

    PreferenceGroup(title = "Animated background") {
        item {
            SwitchPreference(
                title = { Text("Show on Now Playing") },
                checked = onPlayer,
                onCheckedChange = onPlayerChange,
                icon = { Icon(painterResource(R.drawable.animation), null, Modifier.size(24.dp)) },
            )
        }
        item {
            SwitchPreference(
                title = { Text("Show on Home") },
                checked = onHome,
                onCheckedChange = onHomeChange,
            )
        }
        item {
            EnumListPreference(
                title = { Text("Style") },
                selectedValue = style,
                valueText = { it.label },
                icon = null,
                onValueSelected = onStyle,
            )
        }
        item {
            EnumListPreference(
                title = { Text("Music reactivity") },
                selectedValue = reactivity,
                valueText = { it.label },
                icon = null,
                onValueSelected = onReactivity,
            )
        }
        item {
            SwitchPreference(
                title = { Text("Follow artwork colours") },
                checked = follow,
                onCheckedChange = onFollow,
            )
        }
        item { FloatSlider("Intensity", intensity, 0.1f, 1f, onIntensity) }
        item { FloatSlider("Speed", speed, 0.3f, 2f, onSpeed) }
    }
}

@Composable
private fun LyricsSection() {
    val (enabled, onEnabled) = rememberPreference(ZyxLyricsAnimatedEnabledKey, true)
    val (animation, onAnimation) = rememberEnumPreference(ZyxLyricsAnimationKey, ZyxLyricsAnimation.Sweep)
    val (timing, onTiming) = rememberEnumPreference(ZyxLyricsTimingModeKey, ZyxLyricsTimingMode.Auto)
    val (size, onSize) = rememberPreference(ZyxLyricsFontSizeKey, 27f)

    PreferenceGroup(title = "Animated lyrics") {
        item {
            SwitchPreference(
                title = { Text("Use ZYX animated lyrics") },
                description = "Word-by-word, 10 motion styles. Turn off for Yuma's classic view.",
                checked = enabled,
                onCheckedChange = onEnabled,
                icon = { Icon(painterResource(R.drawable.ic_lyrics), null, Modifier.size(24.dp)) },
            )
        }
        if (enabled) {
            item {
                EnumListPreference(
                    title = { Text("Animation") },
                    selectedValue = animation,
                    valueText = { it.label },
                    icon = null,
                    onValueSelected = onAnimation,
                )
            }
            item {
                EnumListPreference(
                    title = { Text("Word timing") },
                    description = "Auto uses word times from TTML/QRC/YRC when the lyrics have them.",
                    selectedValue = timing,
                    valueText = { it.name },
                    icon = null,
                    onValueSelected = onTiming,
                )
            }
            item { FloatSlider("Line size", size, 18f, 44f, onSize) }
        }
    }
}

@Composable
private fun VisualizerSection() {
    val (style, onStyle) = rememberEnumPreference(ZyxVisualizerStyleKey, ZyxVisualizerStyle.Bars)
    val (onPlayer, onPlayerChange) = rememberPreference(ZyxVisualizerOnPlayerKey, true)
    val (bars, onBars) = rememberPreference(ZyxVisualizerBarsKey, 48f)
    val (sens, onSens) = rememberPreference(ZyxVisualizerSensitivityKey, 1.35f)
    val (nzik, onNzik) = rememberPreference(ZyxNzikEnabledKey, false)
    val (nzikStyle, onNzikStyle) = rememberEnumPreference(ZyxNzikStyleKey, ZyxNzikStyle.InkFlow)
    val (spatial, onSpatial) = rememberPreference(ZyxSpatialVisualizerEnabledKey, false)

    PreferenceGroup(title = "Visualizer") {
        item {
            SwitchPreference(
                title = { Text("Audio-reactive visualizer") },
                description = "Reads the live audio tap; it stops sampling when off screen.",
                checked = onPlayer,
                onCheckedChange = onPlayerChange,
                icon = { Icon(painterResource(R.drawable.graphic_eq), null, Modifier.size(24.dp)) },
            )
        }
        if (onPlayer) {
            item {
                EnumListPreference(
                    title = { Text("Style") },
                    selectedValue = style,
                    valueText = { it.label },
                    icon = null,
                    onValueSelected = onStyle,
                )
            }
            item { FloatSlider("Bands", bars, 8f, 96f, onBars) }
            item { FloatSlider("Sensitivity", sens, 0.4f, 2.5f, onSens) }
        }
        item {
            SwitchPreference(
                title = { Text("Nzik stage") },
                description = "Liquid ink, ribbon, bloom and orbit looks that replace the bar stage.",
                checked = nzik,
                onCheckedChange = onNzik,
            )
        }
        if (nzik) {
            item {
                EnumListPreference(
                    title = { Text("Nzik look") },
                    selectedValue = nzikStyle,
                    valueText = { it.label },
                    icon = null,
                    onValueSelected = onNzikStyle,
                )
            }
        }
        item {
            SwitchPreference(
                title = { Text("SpatialFlow rings") },
                description = "Concentric surround rings with frequency spokes (SpatialFlow-inspired).",
                checked = spatial,
                onCheckedChange = onSpatial,
            )
        }
    }
}

@Composable
private fun ThemeSection() {
    val (pack, onPack) = rememberEnumPreference(ZyxThemePackKey, ZyxThemePack.Default)
    PreferenceGroup(title = "Themes") {
        item {
            EnumListPreference(
                title = { Text("Theme pack") },
                description = pack.tagline,
                selectedValue = pack,
                valueText = { it.label },
                onValueSelected = onPack,
                icon = { Icon(painterResource(R.drawable.ic_palette), null, Modifier.size(24.dp)) },
            )
        }
    }
}

@Composable
private fun AuraSection() {
    val (enabled, onEnabled) = rememberPreference(ZyxAuraEnabledKey, true)
    val (intensity, onIntensity) = rememberPreference(ZyxAuraIntensityKey, 0.85f)
    val (pulse, onPulse) = rememberPreference(ZyxAuraPulseKey, true)
    PreferenceGroup(title = "Aura") {
        item {
            SwitchPreference(
                title = { Text("Aura glow") },
                description = "Rotating gradient rings behind the stage, modulated by playback energy.",
                checked = enabled,
                onCheckedChange = onEnabled,
                icon = { Icon(painterResource(R.drawable.all_inclusive), null, Modifier.size(24.dp)) },
            )
        }
        if (enabled) {
            item { FloatSlider("Aura intensity", intensity, 0.1f, 1f, onIntensity) }
            item {
                SwitchPreference(
                    title = { Text("Pulse with the music") },
                    checked = pulse,
                    onCheckedChange = onPulse,
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerSection() {
    val (enabled, onEnabled) = rememberPreference(ZyxMiniPlayerEnabledKey, true)
    PreferenceGroup(title = "Mini player") {
        item {
            SwitchPreference(
                title = { Text("ZYX capsule mini player") },
                description = "Glass capsule with swipe-to-skip; turn off for Yuma's original bar.",
                checked = enabled,
                onCheckedChange = onEnabled,
                icon = { Icon(painterResource(R.drawable.animation), null, Modifier.size(24.dp)) },
            )
        }
    }
}

@Composable
private fun WrappedSection() {
    val (enabled, onEnabled) = rememberPreference(ZyxWrappedEnabledKey, true)
    val (look, onLook) = rememberEnumPreference(ZyxWrappedStyleKey, ZyxWrappedLook.Classic)
    PreferenceGroup(title = "Wrapped") {
        item {
            SwitchPreference(
                title = { Text("Enable ZYX Wrapped") },
                description = "A story recap built from your real listening history.",
                checked = enabled,
                onCheckedChange = onEnabled,
                icon = { Icon(painterResource(R.drawable.stats), null, Modifier.size(24.dp)) },
            )
        }
        item {
            EnumListPreference(
                title = { Text("Wrapped look") },
                description = "Prism draws the same real data as faceted glass cards.",
                selectedValue = look,
                valueText = { it.label },
                icon = null,
                onValueSelected = onLook,
            )
        }
    }
}

@Composable
private fun FloatSlider(
    label: String,
    value: Float,
    from: Float,
    to: Float,
    onChange: (Float) -> Unit,
) {
    var local by remember(value) { mutableStateOf(value) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = if (to - from > 10f) local.roundToInt().toString() else "%.2f".format(local),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = local,
            onValueChange = { local = it },
            onValueChangeFinished = { onChange(local) },
            valueRange = from..to,
            modifier = Modifier.weight(1.4f),
        )
    }
}
