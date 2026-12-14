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
import androidx.compose.runtime.remember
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
            val (deckStyle, onDeckStyleChange) = rememberEnumPreference(
                moe.rukamori.archivetune.constants.FullPlayerDeckStyleKey,
                defaultValue = moe.rukamori.archivetune.constants.FullPlayerDeckStyle.AUTO_THEME,
            )
            EnumListPreference(
                title = { Text("Now Playing Full Deck Style (23 Decks)") },
                icon = { Icon(painterResource(R.drawable.album), null, modifier = Modifier.size(24.dp)) },
                selectedValue = deckStyle,
                onValueSelected = onDeckStyleChange,
                valueText = { it.label },
            )
        }

        item {
            moe.rukamori.archivetune.ui.component.PreferenceEntry(
                title = { Text("Full Tema Melo & Glass Studio") },
                description = "Full-App Melo (Monochrome/Daylight/Frost), 8 Glass Tints, Doto headers & Scrubber",
                icon = { Icon(painterResource(R.drawable.ic_palette), null, modifier = Modifier.size(24.dp)) },
                onClick = { moe.rukamori.archivetune.ui.screens.home.MeloStudioSheetController.open() },
            )
        }

        item {
            moe.rukamori.archivetune.ui.component.PreferenceEntry(
                title = { Text("Mochy Sambungkan") },
                description = "Audio Output Router, Bluetooth/Speaker switch & Wi-Fi Device Link",
                icon = { Icon(painterResource(R.drawable.link), null, modifier = Modifier.size(24.dp)) },
                onClick = { moe.rukamori.archivetune.ui.screens.noctyra.MochyConnectController.openSheet() },
            )
        }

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
            val activeThemePreset = moe.rukamori.archivetune.ui.theme.LocalAppThemePreset.current
            val (miniStyle, onMiniStyleChange) = rememberEnumPreference(
                MiniPlayerDesignStyleKey,
                defaultValue = MiniPlayerDesignStyle.AUTO_THEME,
            )
            val (followTheme, onFollowThemeChange) = rememberPreference(
                moe.rukamori.archivetune.constants.MiniPlayerFollowThemeKey,
                defaultValue = true,
            )
            val selectableStyles = remember {
                MiniPlayerDesignStyle.entries.filterNot { it == MiniPlayerDesignStyle.COMPACT_GLASS }
            }
            ListPreference(
                title = { Text(stringResource(R.string.mini_player_design_title)) },
                icon = { Icon(painterResource(R.drawable.nav_bar), null, modifier = Modifier.size(24.dp)) },
                selectedValue = miniStyle,
                values = selectableStyles,
                onValueSelected = { picked ->
                    if (picked == MiniPlayerDesignStyle.AUTO_THEME) {
                        onFollowThemeChange(true)
                        onMiniStyleChange(MiniPlayerDesignStyle.AUTO_THEME)
                    } else {
                        onFollowThemeChange(false)
                        onMiniStyleChange(picked)
                    }
                },
                valueText = { s ->
                    when (s) {
                        MiniPlayerDesignStyle.AUTO_THEME -> "Auto · Follow Active Theme (${activeThemePreset.name})"
                        MiniPlayerDesignStyle.CHORDPLAY_MELO_FUSION -> "ChordPlay × Melo Fused Capsule (Chords + Wave Bar)"
                        MiniPlayerDesignStyle.VINYL_TURNTABLE_DOCK -> "Vinyl SL-1200 Turntable Platter Dock"
                        MiniPlayerDesignStyle.LIQUID_GLASS -> "Liquid Glass (Live Optical Refraction Lens)"
                        MiniPlayerDesignStyle.MELO_BAR -> "Melo Glass & Dot-Matrix (aarush-io/melo)"
                        MiniPlayerDesignStyle.MOCHY_FLAGSHIP -> "Mochy 1:1 Stadium Pill (#131313 + Circle Cover)"
                        MiniPlayerDesignStyle.FLACORE_NEUMORPHIC -> "FlaCore Porcelain Neumorphic + Rotating Vinyl"
                        MiniPlayerDesignStyle.LEVYRA_EXPRESSIVE -> "Levyra SuperExpressive (Cookie Cover + Wavy Bar)"
                        MiniPlayerDesignStyle.LEVYRA_CONNECTED -> "Levyra Connected Dual-Island Bridge"
                        MiniPlayerDesignStyle.NOCTYRA_CAPSULE -> "Noctyra Frosted Capsule"
                        MiniPlayerDesignStyle.MOCHY_IPOD -> "Mochy iPod Classic Click-Wheel (Silver/Black/U2/Dark)"
                        MiniPlayerDesignStyle.MOCHY_AMBER -> "Mochy Amber Nixie & Dual VU Deck"
                        MiniPlayerDesignStyle.MOCHY_MIXIT -> "Mochy MixIt DJ Deck (#F5D64B Gold + Sync)"
                        MiniPlayerDesignStyle.MOCHY_BEDSIDE -> "Mochy Bedside OLED Nightstand (#FF8A3D)"
                        MiniPlayerDesignStyle.MOCHY_PAPER -> "Mochy Thermal Paper Receipt (#F2F0EA)"
                        MiniPlayerDesignStyle.VALEN_GLASS -> stringResource(R.string.mini_player_style_valen_glass)
                        MiniPlayerDesignStyle.MOCHY_OUTLINE -> "Mochy Pure Ink Wireframe"
                        MiniPlayerDesignStyle.MOCHY_BUBBLE -> "Mochy PillLook Accent Bubble"
                        MiniPlayerDesignStyle.MOCHY_TERMINAL -> "Mochy TTY0 Phosphor Terminal"
                        MiniPlayerDesignStyle.AETHER_LIQUID -> "Aether Liquid Vinyl Capsule"
                        MiniPlayerDesignStyle.NZIK_DOCK -> "N-Zik Expressive 4-Button Dock"
                        MiniPlayerDesignStyle.AURIS_SLIM -> "Auris / BitChord Progress Ring"
                        MiniPlayerDesignStyle.NOMATUNE_PALETTE -> "NomaTune Tonal Palette Card"
                        MiniPlayerDesignStyle.COMPACT_GLASS -> "Liquid Glass"
                        MiniPlayerDesignStyle.CLASSIC -> "SimpMusic Classic Edge Bar"
                    }
                },
            )
        }

        item {
            val activeThemePreset = moe.rukamori.archivetune.ui.theme.LocalAppThemePreset.current
            val (miniStyle) = rememberEnumPreference(MiniPlayerDesignStyleKey, defaultValue = MiniPlayerDesignStyle.AUTO_THEME)
            val (followTheme) = rememberPreference(moe.rukamori.archivetune.constants.MiniPlayerFollowThemeKey, defaultValue = true)
            val effectiveMini = moe.rukamori.archivetune.ui.player.player_0.resolveEffectiveMiniPlayerStyle(miniStyle, activeThemePreset, followTheme)

            when (effectiveMini) {
                MiniPlayerDesignStyle.LIQUID_GLASS -> {
                    val (refraction, onRefraction) = rememberPreference(moe.rukamori.archivetune.constants.LiquidGlassRefractionKey, 0.72f)
                    val (rimGlow, onRimGlow) = rememberPreference(moe.rukamori.archivetune.constants.LiquidGlassRimGlowKey, 0.80f)
                    val (tintMode, onTintMode) = rememberEnumPreference(
                        moe.rukamori.archivetune.constants.LiquidGlassTintModeKey,
                        moe.rukamori.archivetune.constants.LiquidGlassTintMode.AUTO_SONG,
                    )
                    Column {
                        EnumListPreference(
                            title = { Text("Liquid Glass Optical Tint") },
                            icon = { Icon(painterResource(R.drawable.ic_palette), null, modifier = Modifier.size(24.dp)) },
                            selectedValue = tintMode,
                            onValueSelected = onTintMode,
                            valueText = { m ->
                                when (m) {
                                    moe.rukamori.archivetune.constants.LiquidGlassTintMode.AUTO_SONG -> "Auto Cover Tint"
                                    moe.rukamori.archivetune.constants.LiquidGlassTintMode.CRYSTAL_CLEAR -> "Crystal Clear"
                                    moe.rukamori.archivetune.constants.LiquidGlassTintMode.ICE_CYAN -> "Ice Cyan"
                                    moe.rukamori.archivetune.constants.LiquidGlassTintMode.SAKURA_PINK -> "Sakura Pink"
                                    moe.rukamori.archivetune.constants.LiquidGlassTintMode.EMERALD_MINT -> "Emerald Mint"
                                }
                            },
                        )
                        SwitchPreference(
                            title = { Text("High Optical Bevel Refraction") },
                            description = "Strong AGSL curved lens bend & caustic light arc",
                            icon = { Icon(painterResource(R.drawable.ic_palette), null, modifier = Modifier.size(24.dp)) },
                            checked = refraction >= 0.65f,
                            onCheckedChange = { hi ->
                                onRefraction(if (hi) 0.85f else 0.35f)
                                onRimGlow(if (hi) 0.90f else 0.50f)
                            },
                        )
                    }
                }
                MiniPlayerDesignStyle.MELO_BAR -> {
                    val (surfMode, onSurfMode) = rememberEnumPreference(
                        moe.rukamori.archivetune.constants.MeloSurfaceModeKey,
                        moe.rukamori.archivetune.constants.MeloSurfaceMode.GLASS,
                    )
                    val (dotMatrix, onDotMatrix) = rememberPreference(moe.rukamori.archivetune.constants.MeloDotMatrixHeaderKey, true)
                    Column {
                        EnumListPreference(
                            title = { Text("Melo Surface Style") },
                            icon = { Icon(painterResource(R.drawable.ic_palette), null, modifier = Modifier.size(24.dp)) },
                            selectedValue = surfMode,
                            onValueSelected = onSurfMode,
                            valueText = { m ->
                                when (m) {
                                    moe.rukamori.archivetune.constants.MeloSurfaceMode.GLASS -> "Clear Glass (Melo Default)"
                                    moe.rukamori.archivetune.constants.MeloSurfaceMode.FROST -> "Dense Frost (#1C1C1E)"
                                    moe.rukamori.archivetune.constants.MeloSurfaceMode.SOLID -> "Opaque Solid"
                                }
                            },
                        )
                        SwitchPreference(
                            title = { Text("Melo Doto Dot-Matrix Title") },
                            description = "Render mini-player title in Nothing-OS / Melo Doto font",
                            icon = { Icon(painterResource(R.drawable.lyrics), null, modifier = Modifier.size(24.dp)) },
                            checked = dotMatrix,
                            onCheckedChange = onDotMatrix,
                        )
                    }
                }
                else -> {
                    val (tilt3d, onTilt3d) = rememberPreference(moe.rukamori.archivetune.constants.Mochy3DTiltEnabledKey, true)
                    SwitchPreference(
                        title = { Text("Mochy 3D Perspective Press Tilt") },
                        description = "Interactive 3D touch tilt & press bounce on mini-player",
                        icon = { Icon(painterResource(R.drawable.nav_bar), null, modifier = Modifier.size(24.dp)) },
                        checked = tilt3d,
                        onCheckedChange = onTilt3d,
                    )
                }
            }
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
                    HomeBackgroundStyle.ZYX_STARRY,
                    HomeBackgroundStyle.SMOKE_NEBULA,
                    HomeBackgroundStyle.OCEAN_RIPPLE,
                    HomeBackgroundStyle.AUTUMN_LEAVES,
                    HomeBackgroundStyle.ZYX_COFFEE,
                    HomeBackgroundStyle.ZYX_SNOW,
                    HomeBackgroundStyle.RAIN_NEON,
                ),
                valueText = { style ->
                    when (style) {
                        HomeBackgroundStyle.OFF -> stringResource(R.string.home_bg_off)
                        HomeBackgroundStyle.AURORA -> stringResource(R.string.home_bg_aurora)
                        HomeBackgroundStyle.SAKURA -> stringResource(R.string.home_bg_sakura)
                        HomeBackgroundStyle.STARRY_METEOR -> stringResource(R.string.home_bg_starry_meteor)
                        HomeBackgroundStyle.ZYX_STARRY -> "ZYX Galactic Starry"
                        HomeBackgroundStyle.SMOKE_NEBULA -> stringResource(R.string.home_bg_smoke_nebula)
                        HomeBackgroundStyle.OCEAN_RIPPLE -> stringResource(R.string.home_bg_ocean_ripple)
                        HomeBackgroundStyle.AUTUMN_LEAVES -> stringResource(R.string.home_bg_autumn_leaves)
                        HomeBackgroundStyle.ZYX_COFFEE -> "ZYX Roasted Coffee Beans"
                        HomeBackgroundStyle.ZYX_SNOW -> "ZYX Crystal Snowfall"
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

        item {
            val ctx = androidx.compose.ui.platform.LocalContext.current
            val (islandMode, _) = rememberEnumPreference(
                moe.rukamori.archivetune.constants.BitChordDynamicIslandModeKey,
                defaultValue = moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.IN_APP,
            )
            ListPreference(
                title = { Text("🫧 Liquid Glass Dynamic Island") },
                icon = { Icon(painterResource(R.drawable.graphic_eq), null, modifier = Modifier.size(24.dp)) },
                selectedValue = islandMode,
                values = moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.entries,
                valueText = { it.label },
                onValueSelected = { nextMode ->
                    moe.rukamori.archivetune.floating.FloatingLyricsController.setDynamicIslandMode(ctx, nextMode)
                },
            )
        }

        item {
            val (islandStyle, onIslandStyleChange) = rememberEnumPreference(
                moe.rukamori.archivetune.constants.BitChordDynamicIslandStyleKey,
                defaultValue = moe.rukamori.archivetune.constants.BitChordDynamicIslandStyle.HYPER_SPLIT_GLASS,
            )
            ListPreference(
                title = { Text("Gaya Kapsul Dynamic Island") },
                icon = { Icon(painterResource(R.drawable.lyrics), null, modifier = Modifier.size(24.dp)) },
                selectedValue = islandStyle,
                values = moe.rukamori.archivetune.constants.BitChordDynamicIslandStyle.entries,
                valueText = { it.label },
                onValueSelected = onIslandStyleChange,
            )
        }

        item {
            val (islandTint, onIslandTintChange) = rememberEnumPreference(
                moe.rukamori.archivetune.constants.DynamicIslandGlassTintKey,
                defaultValue = moe.rukamori.archivetune.constants.DynamicIslandGlassTint.ICE_CYAN,
            )
            ListPreference(
                title = { Text("🎨 Warna Kaca Dynamic Island") },
                icon = { Icon(painterResource(R.drawable.ic_palette), null, modifier = Modifier.size(24.dp)) },
                selectedValue = islandTint,
                values = moe.rukamori.archivetune.constants.DynamicIslandGlassTint.entries,
                valueText = { it.label },
                onValueSelected = onIslandTintChange,
            )
        }

        item {
            val (lyricsAnim, onLyricsAnimChange) = rememberEnumPreference(
                moe.rukamori.archivetune.constants.LyricsBackgroundAnimationKey,
                defaultValue = moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.NZIK_M3E_SPECTRUM,
            )
            ListPreference(
                title = { Text("✨ Animasi Latar Lirik Live") },
                icon = { Icon(painterResource(R.drawable.ic_palette), null, modifier = Modifier.size(24.dp)) },
                selectedValue = lyricsAnim,
                values = moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.entries,
                valueText = { it.label },
                onValueSelected = onLyricsAnimChange,
            )
        }
    }
}
