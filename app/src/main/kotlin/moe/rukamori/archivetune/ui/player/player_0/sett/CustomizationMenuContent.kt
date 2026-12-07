/*
 * Noctyra Music (2026) | Modified from YumaPlayer (MuwMix) / GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.player.player_0.sett

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.AppThemePresetKey
import moe.rukamori.archivetune.constants.HomeBackgroundStyle
import moe.rukamori.archivetune.constants.HomeBackgroundStyleKey
import moe.rukamori.archivetune.constants.LyricsAnimationMode
import moe.rukamori.archivetune.constants.LyricsAnimationModeKey
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyle
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyleKey
import moe.rukamori.archivetune.constants.MusicVideoModeEnabledKey
import moe.rukamori.archivetune.constants.NoctyraVisualizerType
import moe.rukamori.archivetune.constants.PlayerVisualizerTypeKey
import moe.rukamori.archivetune.constants.SeekBarVisualizerEnabledKey
import moe.rukamori.archivetune.constants.ShowInlineLyricsKey
import moe.rukamori.archivetune.constants.SliderStyle
import moe.rukamori.archivetune.constants.SliderStyleKey
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.settings.SettingsDimensions
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.LocalArchiveTuneFontFamily
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizationMenuContent(
    state: PlayerUiState,
    onBackgroundStyleChanged: (Boolean) -> Unit,
    onImmersiveChanged: (Boolean) -> Unit,
    onAction: (PlayerAction) -> Unit,
) {
    val count = 9
    val vibrant = Color(state.vibrantColor)
    val (showInlineLyrics, setShowInlineLyrics) = rememberPreference(ShowInlineLyricsKey, defaultValue = true)
    val (videoModeEnabled, onVideoModeChange) = rememberPreference(MusicVideoModeEnabledKey, defaultValue = false)
    val (sliderStyle, onSliderStyleChange) = rememberEnumPreference(SliderStyleKey, defaultValue = SliderStyle.Wavy)
    val (seekBarVis, onSeekBarVisChange) = rememberPreference(SeekBarVisualizerEnabledKey, defaultValue = false)
    val (visualizerType, onVisualizerTypeChange) = rememberEnumPreference(
        PlayerVisualizerTypeKey,
        defaultValue = NoctyraVisualizerType.M3E_AND_FANCY,
    )
    val (lyricsMode, onLyricsModeChange) = rememberEnumPreference(
        LyricsAnimationModeKey,
        defaultValue = LyricsAnimationMode.AETHER,
    )
    val (miniStyle, onMiniStyleChange) = rememberEnumPreference(
        MiniPlayerDesignStyleKey,
        defaultValue = MiniPlayerDesignStyle.NOCTYRA_CAPSULE,
    )
    val (themePreset, onThemePresetChange) = rememberEnumPreference(
        AppThemePresetKey,
        defaultValue = AppThemePreset.NOCTYRA,
    )
    val (homeBackgroundStyle, onHomeBackgroundStyleChange) = rememberEnumPreference(
        HomeBackgroundStyleKey,
        defaultValue = HomeBackgroundStyle.AURORA,
    )
    val (floatingLyricsEnabled) = rememberPreference(
        moe.rukamori.archivetune.constants.FloatingLyricsEnabledKey,
        defaultValue = false,
    )
    val localContext = androidx.compose.ui.platform.LocalContext.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.customization),
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = LocalArchiveTuneFontFamily.current,
            modifier = Modifier.padding(start = 4.dp, bottom = 14.dp),
        )

        // 0. ZYX · Melo · Mochy · Noctyra Theme Studio (All 18 Looks)
        NoctyraQuickChipGroup(
            title = "ZYX · Melo · Mochy Theme Studio (18)",
            accent = vibrant,
            items = listOf(
                AppThemePreset.NOCTYRA to "Noctyra",
                AppThemePreset.ZYX_AURORA to "ZYX Aurora",
                AppThemePreset.ZYX_METEOR to "ZYX Meteor",
                AppThemePreset.ZYX_SMOKE to "ZYX Smoke",
                AppThemePreset.ZYX_SAKURA to "ZYX Sakura",
                AppThemePreset.ZYX_FOREST to "ZYX Forest",
                AppThemePreset.ZYX_POP to "ZYX Neo-Pop",
                AppThemePreset.MELO to "Melo Mono",
                AppThemePreset.MOCHY to "Mochy Graphite",
                AppThemePreset.MOCHY_OUTLINE to "Mochy Outline",
                AppThemePreset.MOCHY_TERMINAL to "Mochy TTY0",
                AppThemePreset.MOCHY_AMBER to "Mochy Amber",
                AppThemePreset.MOCHY_MIXIT to "Mochy MixIt",
                AppThemePreset.MOCHY_IPOD to "Mochy iPod",
                AppThemePreset.MOCHY_BLUSH to "Mochy Sakura",
                AppThemePreset.MOCHY_PAPER to "Mochy Bone",
                AppThemePreset.BITCHORD to "BitChord",
                AppThemePreset.DYNAMIC to "Dynamic",
            ),
            selected = themePreset,
            onSelect = { next ->
                onThemePresetChange(next)
                when {
                    next == AppThemePreset.ZYX_AURORA -> onHomeBackgroundStyleChange(HomeBackgroundStyle.AURORA)
                    next == AppThemePreset.ZYX_METEOR -> onHomeBackgroundStyleChange(HomeBackgroundStyle.STARRY_METEOR)
                    next == AppThemePreset.ZYX_SMOKE -> onHomeBackgroundStyleChange(HomeBackgroundStyle.SMOKE_NEBULA)
                    next == AppThemePreset.ZYX_SAKURA -> onHomeBackgroundStyleChange(HomeBackgroundStyle.SAKURA)
                    next == AppThemePreset.ZYX_FOREST -> onHomeBackgroundStyleChange(HomeBackgroundStyle.AUTUMN_LEAVES)
                    next == AppThemePreset.MOCHY_TERMINAL -> onMiniStyleChange(MiniPlayerDesignStyle.MOCHY_TERMINAL)
                    next == AppThemePreset.MOCHY_OUTLINE -> onMiniStyleChange(MiniPlayerDesignStyle.MOCHY_OUTLINE)
                    next.isMochyFamily -> onMiniStyleChange(MiniPlayerDesignStyle.NOCTYRA_CAPSULE)
                }
            },
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 0b. ZYX Live Moving Backgrounds Quick Switcher
        NoctyraQuickChipGroup(
            title = "ZYX Live Moving Backgrounds",
            accent = vibrant,
            items = listOf(
                HomeBackgroundStyle.AURORA to "Aurora",
                HomeBackgroundStyle.STARRY_METEOR to "Meteor Sky",
                HomeBackgroundStyle.SMOKE_NEBULA to "Smoke Nebula",
                HomeBackgroundStyle.SAKURA to "Sakura",
                HomeBackgroundStyle.AUTUMN_LEAVES to "Canopy Leaves",
                HomeBackgroundStyle.OCEAN_RIPPLE to "Ocean",
                HomeBackgroundStyle.RAIN_NEON to "Rain Neon",
                HomeBackgroundStyle.SPACE to "Space",
                HomeBackgroundStyle.PARTICLES to "Particles",
                HomeBackgroundStyle.LAVA to "Lava",
                HomeBackgroundStyle.SNOW to "Snow",
                HomeBackgroundStyle.OFF to "Off",
            ),
            selected = homeBackgroundStyle,
            onSelect = onHomeBackgroundStyleChange,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 1. N-Zik Geometry & Visualizer Quick Picker
        NoctyraQuickChipGroup(
            title = "N-Zik Geometry & Visualizer",
            accent = vibrant,
            items = listOf(
                NoctyraVisualizerType.M3E_AND_FANCY to "M3E + Spectrum",
                NoctyraVisualizerType.M3E_GEOMETRY to "M3E Geometry",
                NoctyraVisualizerType.FANCY to "Fancy Bars",
                NoctyraVisualizerType.CIRCULAR to "Cover Halo",
                NoctyraVisualizerType.ANALOG_WAVE to "Oscilloscope",
                NoctyraVisualizerType.DISABLED to "Off",
            ),
            selected = visualizerType,
            onSelect = onVisualizerTypeChange,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Lyrics Animation Engine Quick Picker (Aether / Valen / NetherFlow / Classic)
        NoctyraQuickChipGroup(
            title = "Lyrics Animation Engine",
            accent = vibrant,
            items = listOf(
                LyricsAnimationMode.AETHER to "✦ Aether (Sky/Verse/Line)",
                LyricsAnimationMode.VALEN to "✒ Valen (Stage + 17 Scribbles)",
                LyricsAnimationMode.NETHER_FLOW to "▣ NetherFlow Fullscreen (27)",
                LyricsAnimationMode.STANDARD to "Classic Karaoke",
            ),
            selected = lyricsMode,
            onSelect = onLyricsModeChange,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 3. All 11 Mini Player Designs (including Valen Glass & Mochy Suite)
        NoctyraQuickChipGroup(
            title = "Mini Player Gallery (11 Styles)",
            accent = vibrant,
            items = listOf(
                MiniPlayerDesignStyle.NOCTYRA_CAPSULE to "Mochy Pill",
                MiniPlayerDesignStyle.VALEN_GLASS to "Valen Glass",
                MiniPlayerDesignStyle.MOCHY_OUTLINE to "Mochy Outline",
                MiniPlayerDesignStyle.MOCHY_BUBBLE to "Mochy Bubble",
                MiniPlayerDesignStyle.MOCHY_TERMINAL to "Mochy TTY0",
                MiniPlayerDesignStyle.AETHER_LIQUID to "Aether Vinyl",
                MiniPlayerDesignStyle.NZIK_DOCK to "N-Zik 4-Btn",
                MiniPlayerDesignStyle.AURIS_SLIM to "Auris Ring",
                MiniPlayerDesignStyle.NOMATUNE_PALETTE to "NomaTune",
                MiniPlayerDesignStyle.COMPACT_GLASS to "Prism Glass",
                MiniPlayerDesignStyle.CLASSIC to "SimpMusic Bar",
            ),
            selected = miniStyle,
            onSelect = onMiniStyleChange,
        )

        Spacer(modifier = Modifier.height(14.dp))

        SettingsSwitchRow(
            title = stringResource(R.string.floating_lyrics_enable),
            subtitle = stringResource(R.string.floating_lyrics_enable_desc),
            checked = floatingLyricsEnabled,
            onCheckedChange = { enabled ->
                moe.rukamori.archivetune.floating.FloatingLyricsController
                    .setFloatingLyricsEnabled(localContext, enabled)
            },
            vibrantColor = vibrant,
            index = 0,
            count = count,
        )

        Spacer(modifier = Modifier.height(SettingsDimensions.SegmentedItemGap))

        SettingsSwitchRow(
            title = "BitChord Official Music Video Mode",
            subtitle = "Stream synced 720p/1080p Official MVs with 1 MB Range Engine & Fullscreen",
            checked = videoModeEnabled,
            onCheckedChange = onVideoModeChange,
            vibrantColor = vibrant,
            index = 0,
            count = count,
        )

        Spacer(modifier = Modifier.height(SettingsDimensions.SegmentedItemGap))

        SettingsSwitchRow(
            title = "SpatialFlow WayV Wavy Slider",
            subtitle = "Bezier wave seekbar with morphing vertical pill thumb",
            checked = sliderStyle == SliderStyle.Wavy,
            onCheckedChange = { wavy ->
                onSliderStyleChange(if (wavy) SliderStyle.Wavy else SliderStyle.Standard)
            },
            vibrantColor = vibrant,
            index = 1,
            count = count,
        )

        Spacer(modifier = Modifier.height(SettingsDimensions.SegmentedItemGap))

        SettingsSwitchRow(
            title = "Seekbar Spectrum Bars",
            subtitle = "Overlay live N-Zik FFT bars along the seekbar",
            checked = seekBarVis,
            onCheckedChange = onSeekBarVisChange,
            vibrantColor = vibrant,
            index = 2,
            count = count,
        )

        Spacer(modifier = Modifier.height(SettingsDimensions.SegmentedItemGap))

        SettingsSwitchRow(
            title = stringResource(R.string.theme),
            subtitle = if (state.isBlurBackgroundEnabled) {
                stringResource(R.string.theme_blur_desc)
            } else {
                stringResource(R.string.theme_gradient_desc)
            },
            checked = state.isBlurBackgroundEnabled,
            onCheckedChange = onBackgroundStyleChanged,
            vibrantColor = vibrant,
            index = 3,
            count = count,
        )

        Spacer(modifier = Modifier.height(SettingsDimensions.SegmentedItemGap))

        SettingsSwitchRow(
            title = stringResource(R.string.live_background),
            subtitle = stringResource(R.string.live_background_desc),
            checked = state.isLiveBackgroundEnabled,
            onCheckedChange = { onAction(PlayerAction.ToggleLiveBackground) },
            vibrantColor = vibrant,
            index = 4,
            count = count,
        )

        Spacer(modifier = Modifier.height(SettingsDimensions.SegmentedItemGap))

        SettingsSwitchRow(
            title = stringResource(id = R.string.immersive_mode),
            subtitle = if (state.isImmersiveEnabled) {
                stringResource(R.string.theme_immersive_desc)
            } else {
                stringResource(R.string.theme_standard_desc)
            },
            checked = state.isImmersiveEnabled,
            onCheckedChange = onImmersiveChanged,
            vibrantColor = vibrant,
            index = 5,
            count = count,
        )

        Spacer(modifier = Modifier.height(SettingsDimensions.SegmentedItemGap))

        SettingsSwitchRow(
            title = stringResource(R.string.codec_info),
            subtitle = stringResource(R.string.codec_info_desc),
            checked = state.showCodecInfo,
            onCheckedChange = { onAction(PlayerAction.ToggleCodecInfo) },
            vibrantColor = vibrant,
            index = 6,
            count = count,
        )

        Spacer(modifier = Modifier.height(SettingsDimensions.SegmentedItemGap))

        SettingsSwitchRow(
            title = stringResource(R.string.ambient_glow),
            subtitle = stringResource(R.string.ambient_glow_desc),
            checked = state.isAlbumCoverGlowEnabled,
            onCheckedChange = { onAction(PlayerAction.ToggleAlbumCoverGlow) },
            vibrantColor = vibrant,
            index = 7,
            count = count,
        )

        Spacer(modifier = Modifier.height(SettingsDimensions.SegmentedItemGap))

        SettingsSwitchRow(
            title = stringResource(R.string.show_inline_lyrics),
            subtitle = stringResource(R.string.show_inline_lyrics_desc),
            checked = showInlineLyrics,
            onCheckedChange = setShowInlineLyrics,
            vibrantColor = vibrant,
            index = 8,
            count = count,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> NoctyraQuickChipGroup(
    title: String,
    accent: Color,
    items: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items.forEach { (value, label) ->
                val isSelected = value == selected
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isSelected) lerp(accent, Color.White, 0.16f).copy(alpha = 0.34f)
                            else Color.White.copy(alpha = 0.08f),
                        )
                        .border(
                            width = 0.8.dp,
                            color = if (isSelected) lerp(accent, Color.White, 0.35f) else Color.White.copy(alpha = 0.12f),
                            shape = CircleShape,
                        )
                        .clickable { onSelect(value) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}
