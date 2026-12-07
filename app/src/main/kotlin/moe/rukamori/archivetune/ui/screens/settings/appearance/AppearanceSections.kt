/*
 * Noctyra Music (2026)
 * Modified work from YumaPlayer (MuwMix) & ArchiveTune (Rukamori) | GPL-3.0
 */

package moe.rukamori.archivetune.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.AuraCoverEnabledKey
import moe.rukamori.archivetune.constants.AuraWaveformRingEnabledKey
import moe.rukamori.archivetune.constants.HomeBackgroundStyle
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyle
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyleKey
import moe.rukamori.archivetune.constants.MiniPlayerSyncedLyricsKey
import moe.rukamori.archivetune.constants.MusicVideoMaxHeightKey
import moe.rukamori.archivetune.constants.NoctyraVisualizerType
import moe.rukamori.archivetune.constants.NowPlayingAmbientSceneKey
import moe.rukamori.archivetune.constants.PlayerVisualizerTypeKey
import moe.rukamori.archivetune.constants.SeekBarVisualizerEnabledKey
import moe.rukamori.archivetune.constants.SliderStyle
import moe.rukamori.archivetune.constants.SliderStyleKey
import moe.rukamori.archivetune.ui.component.EnumListPreference
import moe.rukamori.archivetune.ui.component.ListPreference
import moe.rukamori.archivetune.ui.component.PreferenceGroup
import moe.rukamori.archivetune.ui.component.SwitchPreference
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

@Composable
internal fun AppearanceSettingsContent(
    state: AppearanceSettingsUiState,
    actions: AppearanceSettingsUiActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
    ) {
        AppearanceThemeSection(
            state = state,
            actions = actions,
        )
        NoctyraVisualsSection()
        AppearanceMiscSection(
            state = state,
            actions = actions,
        )
    }
}

@Composable
private fun NoctyraVisualsSection() {
    PreferenceGroup(
        title = stringResource(R.string.noctyra_visualizer_title),
    ) {
        item {
            val (visType, onVisTypeChange) = rememberEnumPreference(
                PlayerVisualizerTypeKey,
                defaultValue = NoctyraVisualizerType.M3E_AND_FANCY,
            )
            EnumListPreference(
                title = { Text(stringResource(R.string.noctyra_visualizer_title)) },
                icon = { Icon(painterResource(R.drawable.graphic_eq), null, modifier = Modifier.size(24.dp)) },
                selectedValue = visType,
                onValueSelected = onVisTypeChange,
                valueText = { mode ->
                    when (mode) {
                        NoctyraVisualizerType.DISABLED -> stringResource(R.string.visualizer_disabled)
                        NoctyraVisualizerType.M3E_AND_FANCY -> "N-Zik M3E Geometry + Spectrum"
                        NoctyraVisualizerType.M3E_GEOMETRY -> "N-Zik M3E Morphing Geometry"
                        NoctyraVisualizerType.FANCY -> stringResource(R.string.visualizer_fancy)
                        NoctyraVisualizerType.CIRCULAR -> stringResource(R.string.visualizer_circular)
                        NoctyraVisualizerType.DOUBLESIDE_CIRCULAR -> stringResource(R.string.visualizer_doubleside_circular)
                        NoctyraVisualizerType.STACKED -> stringResource(R.string.visualizer_stacked)
                        NoctyraVisualizerType.FULL -> stringResource(R.string.visualizer_full)
                        NoctyraVisualizerType.ONESIDE -> stringResource(R.string.visualizer_oneside)
                        NoctyraVisualizerType.DOUBLESIDE -> stringResource(R.string.visualizer_doubleside)
                        NoctyraVisualizerType.ANALOG_WAVE -> stringResource(R.string.visualizer_analog_wave)
                    }
                },
            )
        }

        item {
            val (sliderStyle, onSliderStyleChange) = rememberEnumPreference(
                SliderStyleKey,
                defaultValue = SliderStyle.Wavy,
            )
            EnumListPreference(
                title = { Text(stringResource(R.string.slider_style)) },
                icon = { Icon(painterResource(R.drawable.sliders), null, modifier = Modifier.size(24.dp)) },
                selectedValue = sliderStyle,
                onValueSelected = onSliderStyleChange,
                valueText = { s ->
                    when (s) {
                        SliderStyle.Standard -> stringResource(R.string.default_)
                        SliderStyle.Wavy -> stringResource(R.string.slider_style_wavy)
                        SliderStyle.Thick -> "Thick"
                        SliderStyle.Circular -> "Circular"
                        SliderStyle.Simple -> stringResource(R.string.slim)
                    }
                },
            )
        }

        item {
            val (seekVis, onSeekVisChange) = rememberPreference(SeekBarVisualizerEnabledKey, defaultValue = true)
            SwitchPreference(
                title = { Text(stringResource(R.string.seekbar_visualizer)) },
                description = stringResource(R.string.seekbar_visualizer_desc),
                icon = { Icon(painterResource(R.drawable.graphic_eq), null, modifier = Modifier.size(24.dp)) },
                checked = seekVis,
                onCheckedChange = onSeekVisChange,
            )
        }

        item {
            val (miniStyle, onMiniStyleChange) = rememberEnumPreference(
                MiniPlayerDesignStyleKey,
                defaultValue = MiniPlayerDesignStyle.NOCTYRA_CAPSULE,
            )
            EnumListPreference(
                title = { Text(stringResource(R.string.mini_player_design_title)) },
                icon = { Icon(painterResource(R.drawable.nav_bar), null, modifier = Modifier.size(24.dp)) },
                selectedValue = miniStyle,
                onValueSelected = onMiniStyleChange,
                valueText = { s ->
                    when (s) {
                        MiniPlayerDesignStyle.NOCTYRA_CAPSULE -> "Mochy Frosted Pill"
                        MiniPlayerDesignStyle.VALEN_GLASS -> stringResource(R.string.mini_player_style_valen_glass)
                        MiniPlayerDesignStyle.MOCHY_OUTLINE -> "Mochy Pure Ink Outline"
                        MiniPlayerDesignStyle.MOCHY_BUBBLE -> "Mochy PillLook Accent Bubble"
                        MiniPlayerDesignStyle.MOCHY_TERMINAL -> "Mochy TTY0 Phosphor Terminal"
                        MiniPlayerDesignStyle.AETHER_LIQUID -> "Aether Liquid Vinyl Capsule"
                        MiniPlayerDesignStyle.NZIK_DOCK -> "N-Zik Expressive 4-Button Dock"
                        MiniPlayerDesignStyle.AURIS_SLIM -> "Auris / BitChord Progress Ring"
                        MiniPlayerDesignStyle.NOMATUNE_PALETTE -> "NomaTune Tonal Palette Card"
                        MiniPlayerDesignStyle.COMPACT_GLASS -> "Prism Translucent Glass"
                        MiniPlayerDesignStyle.CLASSIC -> "SimpMusic Classic Edge Bar"
                    }
                },
            )
        }

        item {
            val (miniLyrics, onMiniLyricsChange) = rememberPreference(MiniPlayerSyncedLyricsKey, defaultValue = true)
            SwitchPreference(
                title = { Text(stringResource(R.string.mini_player_synced_lyrics)) },
                description = stringResource(R.string.mini_player_synced_lyrics_desc),
                icon = { Icon(painterResource(R.drawable.lyrics), null, modifier = Modifier.size(24.dp)) },
                checked = miniLyrics,
                onCheckedChange = onMiniLyricsChange,
            )
        }

        item {
            val (auraEnabled, onAuraChange) = rememberPreference(AuraCoverEnabledKey, defaultValue = true)
            SwitchPreference(
                title = { Text(stringResource(R.string.aura_cover_enabled)) },
                description = stringResource(R.string.aura_cover_desc),
                icon = { Icon(painterResource(R.drawable.ic_palette), null, modifier = Modifier.size(24.dp)) },
                checked = auraEnabled,
                onCheckedChange = onAuraChange,
            )
        }

        item {
            val (ringEnabled, onRingChange) = rememberPreference(AuraWaveformRingEnabledKey, defaultValue = true)
            SwitchPreference(
                title = { Text(stringResource(R.string.aura_waveform_ring)) },
                icon = { Icon(painterResource(R.drawable.graphic_eq), null, modifier = Modifier.size(24.dp)) },
                checked = ringEnabled,
                onCheckedChange = onRingChange,
            )
        }

        item {
            val (npScene, onNpSceneChange) = rememberEnumPreference(
                NowPlayingAmbientSceneKey,
                defaultValue = HomeBackgroundStyle.OFF,
            )
            ListPreference(
                title = { Text(stringResource(R.string.now_playing_ambient_scene)) },
                icon = { Icon(painterResource(R.drawable.ic_palette), null, modifier = Modifier.size(24.dp)) },
                selectedValue = npScene,
                values = listOf(
                    HomeBackgroundStyle.OFF,
                    HomeBackgroundStyle.AURORA,
                    HomeBackgroundStyle.SAKURA,
                    HomeBackgroundStyle.STARRY_METEOR,
                    HomeBackgroundStyle.SMOKE_NEBULA,
                    HomeBackgroundStyle.OCEAN_RIPPLE,
                    HomeBackgroundStyle.AUTUMN_LEAVES,
                    HomeBackgroundStyle.RAIN_NEON,
                ),
                valueText = { style ->
                    when (style) {
                        HomeBackgroundStyle.OFF -> stringResource(R.string.home_bg_off)
                        HomeBackgroundStyle.AURORA -> stringResource(R.string.home_bg_aurora)
                        HomeBackgroundStyle.SAKURA -> stringResource(R.string.home_bg_sakura)
                        HomeBackgroundStyle.STARRY_METEOR -> stringResource(R.string.home_bg_starry_meteor)
                        HomeBackgroundStyle.SMOKE_NEBULA -> stringResource(R.string.home_bg_smoke_nebula)
                        HomeBackgroundStyle.OCEAN_RIPPLE -> stringResource(R.string.home_bg_ocean_ripple)
                        HomeBackgroundStyle.AUTUMN_LEAVES -> stringResource(R.string.home_bg_autumn_leaves)
                        HomeBackgroundStyle.RAIN_NEON -> stringResource(R.string.home_bg_rain_neon)
                        else -> style.name
                    }
                },
                onValueSelected = onNpSceneChange,
            )
        }

        item {
            val (videoMaxH, onVideoMaxHChange) = rememberPreference(MusicVideoMaxHeightKey, defaultValue = 720)
            ListPreference(
                title = { Text(stringResource(R.string.music_video_quality_title)) },
                icon = { Icon(painterResource(R.drawable.slow_motion_video), null, modifier = Modifier.size(24.dp)) },
                selectedValue = videoMaxH,
                values = listOf(480, 720, 1080),
                valueText = { "${it}p" },
                onValueSelected = onVideoMaxHChange,
            )
        }
    }
}
