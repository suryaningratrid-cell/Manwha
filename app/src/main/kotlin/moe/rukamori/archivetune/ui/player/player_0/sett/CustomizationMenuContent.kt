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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
    val (deckStyle, onDeckStyleChange) = rememberEnumPreference(
        moe.rukamori.archivetune.constants.FullPlayerDeckStyleKey,
        defaultValue = moe.rukamori.archivetune.constants.FullPlayerDeckStyle.AUTO_THEME,
    )
    val (lyricsMode, onLyricsModeChange) = rememberEnumPreference(
        LyricsAnimationModeKey,
        defaultValue = LyricsAnimationMode.AETHER,
    )
    val (miniStyle, onMiniStyleChange) = rememberEnumPreference(
        MiniPlayerDesignStyleKey,
        defaultValue = MiniPlayerDesignStyle.AUTO_THEME,
    )
    val (followTheme, onFollowThemeChange) = rememberPreference(
        moe.rukamori.archivetune.constants.MiniPlayerFollowThemeKey,
        defaultValue = true,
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
    val (_, onActiveSkinModuleIdChange) = rememberPreference(
        moe.rukamori.archivetune.constants.ActiveSkinModuleIdKey,
        defaultValue = "",
    )
    val (_, onDynamicThemePrefChange) = rememberPreference(
        moe.rukamori.archivetune.constants.DynamicThemeKey,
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

        // 0. Signature Full-App Theme Studio (35 Looks · Liquid Glass Music + Melo + Mochy + ZYX + Levyra)
        NoctyraQuickChipGroup(
            title = "Full-App Theme Studio (35 · Geser ke samping)",
            accent = vibrant,
            items = listOf(
                AppThemePreset.LIQUID_GLASS to "✦ Liquid Glass Music",
                AppThemePreset.LIQUID_GLASS_PEARL to "✦ Liquid Glass Pearl",
                AppThemePreset.MELO to "● Melo Full (OLED)",
                AppThemePreset.MELO_DAYLIGHT to "● Melo Daylight",
                AppThemePreset.MELO_FROST to "● Melo Frost 24dp",
                AppThemePreset.MOCHY to "Mochy Flagship",
                AppThemePreset.MOCHY_APPLE_DARK to "Mochy Apple Dark",
                AppThemePreset.MOCHY_IPOD to "iPod Silver",
                AppThemePreset.MOCHY_IPOD_BLACK to "iPod Black",
                AppThemePreset.MOCHY_IPOD_U2 to "iPod U2 Red",
                AppThemePreset.MOCHY_IPOD_DARK to "iPod True Dark",
                AppThemePreset.MOCHY_MIXIT to "Mochy MixIt DJ",
                AppThemePreset.MOCHY_BEDSIDE to "Mochy Bedside",
                AppThemePreset.MOCHY_OUTLINE to "Mochy Outline",
                AppThemePreset.MOCHY_TERMINAL to "Mochy TTY0",
                AppThemePreset.MOCHY_AMBER to "Mochy Amber",
                AppThemePreset.MOCHY_BLUSH to "Mochy Sakura",
                AppThemePreset.MOCHY_PAPER to "Mochy Paper",
                AppThemePreset.FLACORE_PORCELAIN to "FlaCore Porcelain",
                AppThemePreset.LEVYRA_AURA to "Levyra Aura",
                AppThemePreset.LEVYRA_ATELIER to "Levyra Atelier",
                AppThemePreset.LEVYRA_NOCTURNE to "Levyra Nocturne 78",
                AppThemePreset.LEVYRA_PRISM to "Levyra Prism",
                AppThemePreset.LEVYRA_NEON_CYAN to "Levyra Neon Cyan",
                AppThemePreset.ZYX_AURORA to "ZYX Aurora",
                AppThemePreset.ZYX_METEOR to "ZYX Meteor",
                AppThemePreset.ZYX_STARRY to "ZYX Starry",
                AppThemePreset.ZYX_SMOKE to "ZYX Smoke",
                AppThemePreset.ZYX_SAKURA to "ZYX Sakura",
                AppThemePreset.ZYX_FOREST to "ZYX Forest",
                AppThemePreset.ZYX_OCEAN to "ZYX Ocean",
                AppThemePreset.ZYX_LATTE to "ZYX Latte",
                AppThemePreset.ZYX_SNOW to "ZYX Snow",
                AppThemePreset.ZYX_POP to "ZYX Neo-Pop",
                AppThemePreset.NOCTYRA to "Noctyra",
                AppThemePreset.BITCHORD to "BitChord",
                AppThemePreset.DYNAMIC to "Dynamic",
            ),
            selected = themePreset,
            onSelect = { next ->
                onThemePresetChange(next)
                onActiveSkinModuleIdChange("")
                onDynamicThemePrefChange(next == AppThemePreset.DYNAMIC)
                onFollowThemeChange(true)
                onMiniStyleChange(MiniPlayerDesignStyle.AUTO_THEME)
                onDeckStyleChange(moe.rukamori.archivetune.constants.FullPlayerDeckStyle.AUTO_THEME)
                if (next.isMeloLook) {
                    onLyricsModeChange(LyricsAnimationMode.MELO)
                } else if (next.isLiquidGlassLook) {
                    onLyricsModeChange(LyricsAnimationMode.LIQUID_GLASS)
                }
                when {
                    next.isLiquidGlassLook -> onHomeBackgroundStyleChange(HomeBackgroundStyle.AURORA)
                    next == AppThemePreset.ZYX_AURORA -> onHomeBackgroundStyleChange(HomeBackgroundStyle.AURORA)
                    next == AppThemePreset.ZYX_METEOR -> onHomeBackgroundStyleChange(HomeBackgroundStyle.STARRY_METEOR)
                    next == AppThemePreset.ZYX_STARRY -> onHomeBackgroundStyleChange(HomeBackgroundStyle.ZYX_STARRY)
                    next == AppThemePreset.ZYX_SMOKE -> onHomeBackgroundStyleChange(HomeBackgroundStyle.SMOKE_NEBULA)
                    next == AppThemePreset.ZYX_SAKURA -> onHomeBackgroundStyleChange(HomeBackgroundStyle.SAKURA)
                    next == AppThemePreset.ZYX_FOREST -> onHomeBackgroundStyleChange(HomeBackgroundStyle.AUTUMN_LEAVES)
                    next == AppThemePreset.ZYX_OCEAN -> onHomeBackgroundStyleChange(HomeBackgroundStyle.OCEAN_RIPPLE)
                    next == AppThemePreset.ZYX_LATTE -> onHomeBackgroundStyleChange(HomeBackgroundStyle.ZYX_COFFEE)
                    next == AppThemePreset.ZYX_SNOW -> onHomeBackgroundStyleChange(HomeBackgroundStyle.ZYX_SNOW)
                    next == AppThemePreset.NOCTYRA -> onHomeBackgroundStyleChange(HomeBackgroundStyle.TONAL)
                    else -> onHomeBackgroundStyleChange(HomeBackgroundStyle.OFF)
                }
            },
        )

        NoctyraQuickChipGroup(
            title = "Full Now Playing Deck Style (22 Decks · Melo, Mochy, Audiophile, ZYX)",
            accent = vibrant,
            items = moe.rukamori.archivetune.constants.FullPlayerDeckStyle.entries.map { it to it.label },
            selected = deckStyle,
            onSelect = onDeckStyleChange,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 0b. ZYX Live Moving Backgrounds Quick Switcher
        NoctyraQuickChipGroup(
            title = "ZYX Live Moving Backgrounds (9 Scenes)",
            accent = vibrant,
            items = listOf(
                HomeBackgroundStyle.AURORA to "Aurora",
                HomeBackgroundStyle.STARRY_METEOR to "Meteor Sky",
                HomeBackgroundStyle.ZYX_STARRY to "Galactic Starry",
                HomeBackgroundStyle.SMOKE_NEBULA to "Velvet Smoke",
                HomeBackgroundStyle.SAKURA to "Sakura",
                HomeBackgroundStyle.AUTUMN_LEAVES to "Canopy Leaves",
                HomeBackgroundStyle.OCEAN_RIPPLE to "Ocean Fish",
                HomeBackgroundStyle.ZYX_COFFEE to "Coffee Beans",
                HomeBackgroundStyle.ZYX_SNOW to "Crystal Snow",
                HomeBackgroundStyle.RAIN_NEON to "Rain Neon",
                HomeBackgroundStyle.SPACE to "Space",
                HomeBackgroundStyle.PARTICLES to "Particles",
                HomeBackgroundStyle.LAVA to "Lava",
                HomeBackgroundStyle.OFF to "Off",
            ),
            selected = homeBackgroundStyle,
            onSelect = onHomeBackgroundStyleChange,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 1. N-Zik Geometry & Visualizer Quick Picker (All 11 Modes)
        NoctyraQuickChipGroup(
            title = "N-Zik Geometry & Visualizer (11 Modes · Geser ke samping)",
            accent = vibrant,
            items = listOf(
                NoctyraVisualizerType.M3E_AND_FANCY to "✦ M3E + Spectrum",
                NoctyraVisualizerType.M3E_GEOMETRY to "✦ M3E Geometry",
                NoctyraVisualizerType.FANCY to "Fancy Bars",
                NoctyraVisualizerType.CIRCULAR to "Cover Halo",
                NoctyraVisualizerType.DOUBLESIDE_CIRCULAR to "Dual Cover Halo",
                NoctyraVisualizerType.STACKED to "Stacked LED",
                NoctyraVisualizerType.FULL to "Full Horizon",
                NoctyraVisualizerType.ONESIDE to "Edge Bars",
                NoctyraVisualizerType.DOUBLESIDE to "Mirror Edge",
                NoctyraVisualizerType.ANALOG_WAVE to "Oscilloscope",
                NoctyraVisualizerType.DISABLED to "Off",
            ),
            selected = visualizerType,
            onSelect = onVisualizerTypeChange,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 1b. Liquid Glass Dynamic Island Quick Picker (HyperIsland × One UI × Colored Glass)
        val (islandMode, onIslandModeChange) = rememberEnumPreference(
            moe.rukamori.archivetune.constants.BitChordDynamicIslandModeKey,
            defaultValue = moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.IN_APP,
        )
        val (islandStyle, onIslandStyleChange) = rememberEnumPreference(
            moe.rukamori.archivetune.constants.BitChordDynamicIslandStyleKey,
            defaultValue = moe.rukamori.archivetune.constants.BitChordDynamicIslandStyle.HYPER_SPLIT_GLASS,
        )
        val (islandTint, onIslandTintChange) = rememberEnumPreference(
            moe.rukamori.archivetune.constants.DynamicIslandGlassTintKey,
            defaultValue = moe.rukamori.archivetune.constants.DynamicIslandGlassTint.ICE_CYAN,
        )
        NoctyraQuickChipGroup(
            title = "🫧 Liquid Glass Dynamic Island (Bisa Ditaruh Luar Aplikasi & Ditutup ✕)",
            accent = vibrant,
            items = moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.entries.map { it to it.label },
            selected = islandMode,
            onSelect = { nextMode ->
                moe.rukamori.archivetune.floating.FloatingLyricsController.setDynamicIslandMode(localContext, nextMode)
            },
        )
        if (islandMode != moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.OFF) {
            Spacer(modifier = Modifier.height(8.dp))
            NoctyraQuickChipGroup(
                title = "Gaya Kapsul Dynamic Island",
                accent = vibrant,
                items = moe.rukamori.archivetune.constants.BitChordDynamicIslandStyle.entries.map { it to it.label },
                selected = islandStyle,
                onSelect = onIslandStyleChange,
            )
            Spacer(modifier = Modifier.height(8.dp))
            NoctyraQuickChipGroup(
                title = "Warna Kaca Liquid Glass",
                accent = vibrant,
                items = moe.rukamori.archivetune.constants.DynamicIslandGlassTint.entries.map { it to it.label },
                selected = islandTint,
                onSelect = onIslandTintChange,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 1c. Lyrics Live Ambient Animations (14 Modes)
        val (lyricsBgAnim, onLyricsBgAnimChange) = rememberEnumPreference(
            moe.rukamori.archivetune.constants.LyricsBackgroundAnimationKey,
            defaultValue = moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.NZIK_M3E_SPECTRUM,
        )
        NoctyraQuickChipGroup(
            title = "✨ Animasi Latar Lirik Live (14 Efek · Geser ke samping)",
            accent = vibrant,
            items = moe.rukamori.archivetune.constants.LyricsBackgroundAnimation.entries.map { it to it.label },
            selected = lyricsBgAnim,
            onSelect = onLyricsBgAnimChange,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Lyrics Animation Engine Quick Picker (Liquid Glass / Melo / Aether / Valen / NetherFlow / Classic)
        NoctyraQuickChipGroup(
            title = "Lyrics Animation Engine (6 Modes · Geser ke samping)",
            accent = vibrant,
            items = listOf(
                LyricsAnimationMode.LIQUID_GLASS to "✦ Liquid Glass Lyrics",
                LyricsAnimationMode.MELO to "● Melo Apple Lyrics",
                LyricsAnimationMode.AETHER to "✦ Aether (Sky/Verse/Line/Vinyl)",
                LyricsAnimationMode.VALEN to "✒ Valen (Stage + Scribbles)",
                LyricsAnimationMode.NETHER_FLOW to "▣ NetherFlow (Flow + 27 Stages)",
                LyricsAnimationMode.STANDARD to "Classic Karaoke",
            ),
            selected = lyricsMode,
            onSelect = onLyricsModeChange,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Distinct Mini Player Gallery + Contextual Per-Style Settings
        NoctyraQuickChipGroup(
            title = "Mini Player Studio (Distinct + Live Liquid Glass)",
            accent = vibrant,
            items = listOf(
                MiniPlayerDesignStyle.AUTO_THEME to "Auto (Follow Theme)",
                MiniPlayerDesignStyle.LIQUID_GLASS to "✦ Liquid Glass",
                MiniPlayerDesignStyle.MOCHY_FLAGSHIP to "Mochy Pill (1:1)",
                MiniPlayerDesignStyle.FLACORE_NEUMORPHIC to "FlaCore Vinyl",
                MiniPlayerDesignStyle.LEVYRA_EXPRESSIVE to "Levyra Cookie+Wave",
                MiniPlayerDesignStyle.LEVYRA_CONNECTED to "Levyra Bridge",
                MiniPlayerDesignStyle.MOCHY_IPOD to "Mochy iPod",
                MiniPlayerDesignStyle.MOCHY_MIXIT to "Mochy MixIt DJ",
                MiniPlayerDesignStyle.MOCHY_BEDSIDE to "Mochy Bedside",
                MiniPlayerDesignStyle.MOCHY_PAPER to "Mochy Paper",
                MiniPlayerDesignStyle.MOCHY_AMBER to "Mochy Amber VU",
                MiniPlayerDesignStyle.MOCHY_OUTLINE to "Mochy Outline",
                MiniPlayerDesignStyle.MOCHY_BUBBLE to "Mochy Bubble",
                MiniPlayerDesignStyle.MOCHY_TERMINAL to "Mochy TTY0",
                MiniPlayerDesignStyle.MELO_BAR to "Melo Dot",
                MiniPlayerDesignStyle.NOCTYRA_CAPSULE to "Noctyra Capsule",
                MiniPlayerDesignStyle.VALEN_GLASS to "Valen Glass",
                MiniPlayerDesignStyle.AETHER_LIQUID to "Aether Vinyl",
                MiniPlayerDesignStyle.NZIK_DOCK to "N-Zik 4-Btn",
                MiniPlayerDesignStyle.AURIS_SLIM to "Auris Ring",
                MiniPlayerDesignStyle.NOMATUNE_PALETTE to "NomaTune",
                MiniPlayerDesignStyle.CLASSIC to "SimpMusic Bar",
            ),
            selected = miniStyle,
            onSelect = { picked ->
                if (picked == MiniPlayerDesignStyle.AUTO_THEME) {
                    onFollowThemeChange(true)
                    onMiniStyleChange(MiniPlayerDesignStyle.AUTO_THEME)
                } else {
                    onFollowThemeChange(false)
                    onMiniStyleChange(picked)
                }
            },
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Contextual Per-Style Mini-Player Settings (different controls for each style!)
        val effectiveMini = moe.rukamori.archivetune.ui.player.player_0.resolveEffectiveMiniPlayerStyle(
            miniStyle,
            themePreset,
            followTheme,
        )
        when (effectiveMini) {
            MiniPlayerDesignStyle.LIQUID_GLASS -> {
                val (tintMode, onTintMode) = rememberEnumPreference(
                    moe.rukamori.archivetune.constants.LiquidGlassTintModeKey,
                    defaultValue = moe.rukamori.archivetune.constants.LiquidGlassTintMode.AUTO_SONG,
                )
                val (refraction, onRefraction) = rememberPreference(
                    moe.rukamori.archivetune.constants.LiquidGlassRefractionKey,
                    defaultValue = 0.72f,
                )
                val (frostBlur, onFrostBlur) = rememberPreference(
                    moe.rukamori.archivetune.constants.LiquidGlassFrostBlurKey,
                    defaultValue = 6f,
                )
                NoctyraQuickChipGroup(
                    title = "Liquid Glass · Optical Tint & Lens Preset",
                    accent = vibrant,
                    items = listOf(
                        moe.rukamori.archivetune.constants.LiquidGlassTintMode.AUTO_SONG to "Auto Cover",
                        moe.rukamori.archivetune.constants.LiquidGlassTintMode.CRYSTAL_CLEAR to "Crystal Clear",
                        moe.rukamori.archivetune.constants.LiquidGlassTintMode.ICE_CYAN to "Ice Cyan",
                        moe.rukamori.archivetune.constants.LiquidGlassTintMode.SAKURA_PINK to "Sakura",
                        moe.rukamori.archivetune.constants.LiquidGlassTintMode.EMERALD_MINT to "Emerald",
                    ),
                    selected = tintMode,
                    onSelect = onTintMode,
                )
                Spacer(modifier = Modifier.height(8.dp))
                NoctyraQuickChipGroup(
                    title = "Liquid Glass · Refraction & Clearness",
                    accent = vibrant,
                    items = listOf(
                        0.92f to "Ultra Lens (Clear 3dp)",
                        0.72f to "Balanced Liquid (6dp)",
                        0.45f to "Soft Dew (14dp)",
                    ),
                    selected = when {
                        refraction >= 0.84f -> 0.92f
                        refraction <= 0.55f -> 0.45f
                        else -> 0.72f
                    },
                    onSelect = { presetRef ->
                        onRefraction(presetRef)
                        onFrostBlur(
                            when {
                                presetRef >= 0.84f -> 3f
                                presetRef <= 0.55f -> 14f
                                else -> 6f
                            },
                        )
                    },
                )
            }
            MiniPlayerDesignStyle.MELO_BAR -> {
                val (meloSurf, onMeloSurf) = rememberEnumPreference(
                    moe.rukamori.archivetune.constants.MeloSurfaceModeKey,
                    defaultValue = moe.rukamori.archivetune.constants.MeloSurfaceMode.GLASS,
                )
                val (meloDot, onMeloDot) = rememberPreference(
                    moe.rukamori.archivetune.constants.MeloDotMatrixHeaderKey,
                    defaultValue = true,
                )
                NoctyraQuickChipGroup(
                    title = "Melo Mini-Player · Surface & Typography",
                    accent = vibrant,
                    items = listOf(
                        moe.rukamori.archivetune.constants.MeloSurfaceMode.GLASS to "Clear Glass",
                        moe.rukamori.archivetune.constants.MeloSurfaceMode.FROST to "Melo Frost",
                        moe.rukamori.archivetune.constants.MeloSurfaceMode.SOLID to "Pure Solid",
                    ),
                    selected = meloSurf,
                    onSelect = onMeloSurf,
                )
                Spacer(modifier = Modifier.height(6.dp))
                SettingsSwitchRow(
                    title = "Melo Doto Dot-Matrix Title",
                    subtitle = "Tampilkan judul lagu mini-player dengan font matriks titik khas Melo",
                    checked = meloDot,
                    onCheckedChange = onMeloDot,
                    vibrantColor = vibrant,
                    index = 0,
                    count = 1,
                )
            }
            MiniPlayerDesignStyle.NOCTYRA_CAPSULE,
            MiniPlayerDesignStyle.MOCHY_BUBBLE,
            -> {
                val (tilt3d, onTilt3d) = rememberPreference(
                    moe.rukamori.archivetune.constants.Mochy3DTiltEnabledKey,
                    defaultValue = true,
                )
                val (wash, onWash) = rememberPreference(
                    moe.rukamori.archivetune.constants.MochyCoverWashIntensityKey,
                    defaultValue = 0.65f,
                )
                NoctyraQuickChipGroup(
                    title = "Mochy Pill · Cover Wash Strength",
                    accent = vibrant,
                    items = listOf(
                        0.25f to "Subtle Graphite",
                        0.65f to "Mochy Balanced",
                        0.95f to "Deep Cover Tint",
                    ),
                    selected = when {
                        wash < 0.42f -> 0.25f
                        wash > 0.80f -> 0.95f
                        else -> 0.65f
                    },
                    onSelect = onWash,
                )
                Spacer(modifier = Modifier.height(6.dp))
                SettingsSwitchRow(
                    title = "Mochy 3D Perspective Touch Tilt",
                    subtitle = "Efek kemiringan 3D saat menekan mini-player ala Mochy",
                    checked = tilt3d,
                    onCheckedChange = onTilt3d,
                    vibrantColor = vibrant,
                    index = 0,
                    count = 1,
                )
            }
            else -> {
                val (miniLyrics, onMiniLyrics) = rememberPreference(
                    moe.rukamori.archivetune.constants.MiniPlayerSyncedLyricsKey,
                    defaultValue = true,
                )
                SettingsSwitchRow(
                    title = "Live Lyric Readout on ${effectiveMini.name}",
                    subtitle = "Tampilkan baris lirik aktif langsung di layar hardware mini-player",
                    checked = miniLyrics,
                    onCheckedChange = onMiniLyrics,
                    vibrantColor = vibrant,
                    index = 0,
                    count = 1,
                )
            }
        }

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

@Composable
private fun <T> NoctyraQuickChipGroup(
    title: String,
    accent: Color,
    items: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(selected, items.size) {
        val idx = items.indexOfFirst { it.first == selected }
        if (idx >= 0) {
            listState.animateScrollToItem((idx - 1).coerceAtLeast(0))
        }
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(items) { _, (value, label) ->
                val isSelected = value == selected
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isSelected) lerp(accent, Color.White, 0.16f).copy(alpha = 0.36f)
                            else Color.White.copy(alpha = 0.08f),
                        )
                        .border(
                            width = 0.85.dp,
                            color = if (isSelected) lerp(accent, Color.White, 0.42f) else Color.White.copy(alpha = 0.14f),
                            shape = CircleShape,
                        )
                        .clickable { onSelect(value) }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.76f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}
