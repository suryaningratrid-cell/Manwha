/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * Noctyra (2026) | ZYX + Melo + Mochy Theme & Live Moving Background Studio
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.ui.screens.settings

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.ActiveSkinModuleIdKey
import moe.rukamori.archivetune.constants.AppFontPreference
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.AppThemePresetKey
import moe.rukamori.archivetune.constants.DynamicThemeKey
import moe.rukamori.archivetune.constants.FullPlayerDeckStyle
import moe.rukamori.archivetune.constants.FullPlayerDeckStyleKey
import moe.rukamori.archivetune.constants.HomeBackgroundBrightnessKey
import moe.rukamori.archivetune.constants.HomeBackgroundStyle
import moe.rukamori.archivetune.constants.HomeBackgroundStyleKey
import moe.rukamori.archivetune.constants.LyricsAnimationMode
import moe.rukamori.archivetune.constants.LyricsAnimationModeKey
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyle
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyleKey
import moe.rukamori.archivetune.constants.MiniPlayerFollowThemeKey
import moe.rukamori.archivetune.constants.RandomHomeBackgroundOnStartupKey
import moe.rukamori.archivetune.constants.SplashShapePreference
import moe.rukamori.archivetune.home.effects.ZyxAmbientBackground
import moe.rukamori.archivetune.ui.component.EnumListPreference
import moe.rukamori.archivetune.ui.component.PreferenceEntry
import moe.rukamori.archivetune.ui.component.PreferenceGroup
import moe.rukamori.archivetune.ui.component.SwitchPreference
import moe.rukamori.archivetune.ui.theme.AllThemePresetDescriptors
import moe.rukamori.archivetune.ui.theme.MeloDotMatrixFontFamily
import moe.rukamori.archivetune.ui.theme.MochyTerminalFontFamily
import moe.rukamori.archivetune.ui.theme.ZyxDisplayFontFamily
import moe.rukamori.archivetune.ui.theme.descriptor
import moe.rukamori.archivetune.utils.dataStore
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference
import kotlin.math.roundToInt

private enum class ThemeStudioFilter(val label: String) {
    ALL("All 63"),
    CHORDPLAY_MELO("✦ ChordPlay×Melo"),
    VINYL_LP("💿 Vinyl LP (7)"),
    CONVX("🎃 ConvX & Halloween (8)"),
    AUDIOMIX("🎚 AudioMix (8)"),
    LIQUID_GLASS("✦ Liquid Glass"),
    MELO("● Melo Full"),
    MOCHY("Mochy 13"),
    ZYX("ZYX 10"),
    LEVYRA("Levyra 5"),
    FLACORE("FlaCore"),
    CORE("Noctyra"),
}

private data class MovingSceneDescriptor(
    val style: HomeBackgroundStyle,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val bgTop: Color,
    val bgBottom: Color,
)

private val MovingSceneCatalog = listOf(
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.AURORA,
        title = "ZYX Aurora",
        subtitle = "Northern Lights ribbons + stars",
        accent = Color(0xFF34E2C4),
        bgTop = Color(0xFF0A2438),
        bgBottom = Color(0xFF060A14),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.STARRY_METEOR,
        title = "ZYX Meteor Sky",
        subtitle = "Sparkling starfield + shooting meteors",
        accent = Color(0xFF7BB8FF),
        bgTop = Color(0xFF1A237E),
        bgBottom = Color(0xFF070914),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.ZYX_STARRY,
        title = "ZYX Galactic Starry",
        subtitle = "-28° Milky Way nebula + 2-layer parallax",
        accent = Color(0xFFAFC0FF),
        bgTop = Color(0xFF161B45),
        bgBottom = Color(0xFF0B0F2E),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.SMOKE_NEBULA,
        title = "ZYX Velvet Smoke",
        subtitle = "Swirling espresso-amber FBM plumes",
        accent = Color(0xFFE8A862),
        bgTop = Color(0xFF2C160B),
        bgBottom = Color(0xFF120905),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.SAKURA,
        title = "ZYX Sakura",
        subtitle = "V-notched 3D fluttering blossom petals",
        accent = Color(0xFFFF7EB6),
        bgTop = Color(0xFF2B1222),
        bgBottom = Color(0xFF120812),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.AUTUMN_LEAVES,
        title = "ZYX Canopy Leaves",
        subtitle = "Even-odd veined woodland leaves",
        accent = Color(0xFF74C657),
        bgTop = Color(0xFF1E321E),
        bgBottom = Color(0xFF0B150B),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.OCEAN_RIPPLE,
        title = "ZYX Ocean Aquarium",
        subtitle = "Sunbeams, wagging fish & shine bubbles",
        accent = Color(0xFF3FA7E8),
        bgTop = Color(0xFF103862),
        bgBottom = Color(0xFF061526),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.ZYX_COFFEE,
        title = "ZYX Coffee Latte",
        subtitle = "Rising steam + S-crevice roasted beans",
        accent = Color(0xFF9A6340),
        bgTop = Color(0xFF382418),
        bgBottom = Color(0xFF180E08),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.ZYX_SNOW,
        title = "ZYX Crystal Snow",
        subtitle = "6-arm dendritic crystal snowflakes",
        accent = Color(0xFF93C5FD),
        bgTop = Color(0xFF15263D),
        bgBottom = Color(0xFF080F1A),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.RAIN_NEON,
        title = "ZYX Rain Neon",
        subtitle = "Midnight bokeh + rain streaks",
        accent = Color(0xFF00E5FF),
        bgTop = Color(0xFF16132B),
        bgBottom = Color(0xFF070912),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.SPACE,
        title = "Deep Space",
        subtitle = "Parallax star warp",
        accent = Color(0xFF90CAF9),
        bgTop = Color(0xFF0E1629),
        bgBottom = Color(0xFF05070D),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.PARTICLES,
        title = "Floating Dust",
        subtitle = "Ambient glowing fireflies",
        accent = Color(0xFFA78BFA),
        bgTop = Color(0xFF1A1429),
        bgBottom = Color(0xFF090710),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.LAVA,
        title = "Liquid Lava",
        subtitle = "Morphing metaball glow",
        accent = Color(0xFFFF7043),
        bgTop = Color(0xFF2B120D),
        bgBottom = Color(0xFF0F0705),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.SNOW,
        title = "Winter Snow",
        subtitle = "Soft drifting snowfall",
        accent = Color(0xFFE0F2FE),
        bgTop = Color(0xFF132030),
        bgBottom = Color(0xFF080D14),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.TONAL,
        title = "Static Tonal",
        subtitle = "Subtle static top glow",
        accent = Color(0xFF94A3B8),
        bgTop = Color(0xFF1E222B),
        bgBottom = Color(0xFF0E1015),
    ),
    MovingSceneDescriptor(
        style = HomeBackgroundStyle.OFF,
        title = "Solid Surface",
        subtitle = "Disable moving backdrop",
        accent = Color(0xFF64748B),
        bgTop = Color(0xFF141416),
        bgBottom = Color(0xFF0A0A0C),
    ),
)

private fun defaultZyxMovingSceneFor(preset: AppThemePreset): HomeBackgroundStyle? =
    when (preset) {
        AppThemePreset.ZYX_AURORA -> HomeBackgroundStyle.AURORA
        AppThemePreset.ZYX_METEOR -> HomeBackgroundStyle.STARRY_METEOR
        AppThemePreset.ZYX_STARRY -> HomeBackgroundStyle.ZYX_STARRY
        AppThemePreset.ZYX_SMOKE -> HomeBackgroundStyle.SMOKE_NEBULA
        AppThemePreset.ZYX_SAKURA -> HomeBackgroundStyle.SAKURA
        AppThemePreset.ZYX_FOREST -> HomeBackgroundStyle.AUTUMN_LEAVES
        AppThemePreset.ZYX_OCEAN -> HomeBackgroundStyle.OCEAN_RIPPLE
        AppThemePreset.ZYX_LATTE -> HomeBackgroundStyle.ZYX_COFFEE
        AppThemePreset.ZYX_SNOW -> HomeBackgroundStyle.ZYX_SNOW
        else -> null
    }

@Composable
fun AppearanceThemeSection(
    state: AppearanceUiState,
    actions: AppearanceUiActions,
    modifier: Modifier = Modifier,
) {
    AppearanceThemeSection(
        themePreset = state.themePreset,
        onThemePresetChange = actions.onThemePresetChange,
        dynamicTheme = state.dynamicTheme,
        onDynamicThemeChange = actions.onDynamicThemeChange,
        randomThemeOnStartup = state.randomThemeOnStartup,
        onRandomThemeOnStartupChange = actions.onRandomThemeOnStartupChange,
        onNavigatePalettePicker = actions.onNavigatePalettePicker,
        onNavigateGraphics = actions.onNavigateGraphics,
        darkMode = state.darkMode,
        onDarkModeChange = actions.onDarkModeChange,
        useDarkTheme = state.useDarkTheme,
        pureBlack = state.pureBlack,
        onPureBlackChange = actions.onPureBlackChange,
        splashOverlayEnabled = state.splashOverlayEnabled,
        onSplashOverlayEnabledChange = actions.onSplashOverlayEnabledChange,
        splashShapePreference = state.splashShapePreference,
        onSplashShapePreferenceChange = actions.onSplashShapePreferenceChange,
        onNavigateCanvas = actions.onNavigateCanvas,
        fontPreference = state.fontPreference,
        onFontPreferenceChange = actions.onFontPreferenceChange,
        customFontUri = state.customFontUri,
        customFontName = state.customFontName,
        onPickCustomFont = actions.onPickCustomFont,
        modifier = modifier,
    )
}

@Composable
fun AppearanceThemeSection(
    themePreset: AppThemePreset = AppThemePreset.NOCTYRA,
    onThemePresetChange: (AppThemePreset) -> Unit = {},
    dynamicTheme: Boolean,
    onDynamicThemeChange: (Boolean) -> Unit,
    randomThemeOnStartup: Boolean,
    onRandomThemeOnStartupChange: (Boolean) -> Unit,
    onNavigatePalettePicker: () -> Unit,
    onNavigateGraphics: () -> Unit,
    darkMode: DarkMode,
    onDarkModeChange: (DarkMode) -> Unit,
    useDarkTheme: Boolean,
    pureBlack: Boolean,
    onPureBlackChange: (Boolean) -> Unit,
    splashOverlayEnabled: Boolean,
    onSplashOverlayEnabledChange: (Boolean) -> Unit,
    splashShapePreference: SplashShapePreference,
    onSplashShapePreferenceChange: (SplashShapePreference) -> Unit,
    onNavigateCanvas: () -> Unit,
    fontPreference: AppFontPreference,
    onFontPreferenceChange: (AppFontPreference) -> Unit,
    customFontUri: String,
    customFontName: String,
    onPickCustomFont: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val (homeBackgroundStyle, onHomeBackgroundStyleChange) =
        rememberEnumPreference(HomeBackgroundStyleKey, defaultValue = HomeBackgroundStyle.TONAL)
    val (homeBackgroundBrightness, onHomeBackgroundBrightnessChange) =
        rememberPreference(HomeBackgroundBrightnessKey, defaultValue = 1f)
    val (randomHomeBgOnStartup, onRandomHomeBgOnStartupChange) =
        rememberPreference(RandomHomeBackgroundOnStartupKey, defaultValue = false)

    val handleSelectPreset: (AppThemePreset) -> Unit = { nextPreset ->
        onThemePresetChange(nextPreset)
        coroutineScope.launch {
            context.dataStore.edit { prefs ->
                prefs[AppThemePresetKey] = nextPreset.name
                prefs[ActiveSkinModuleIdKey] = ""
                prefs[DynamicThemeKey] = (nextPreset == AppThemePreset.DYNAMIC)
                prefs[FullPlayerDeckStyleKey] = FullPlayerDeckStyle.AUTO_THEME.name
                prefs[MiniPlayerFollowThemeKey] = true
                prefs[MiniPlayerDesignStyleKey] = MiniPlayerDesignStyle.AUTO_THEME.name
                prefs[RandomHomeBackgroundOnStartupKey] = false
                if (nextPreset.isMeloLook) {
                    prefs[LyricsAnimationModeKey] = LyricsAnimationMode.MELO.name
                } else if (nextPreset.isLiquidGlassLook) {
                    prefs[LyricsAnimationModeKey] = LyricsAnimationMode.LIQUID_GLASS.name
                }
                val targetScene =
                    when {
                        nextPreset.isLiquidGlassLook -> HomeBackgroundStyle.AURORA
                        defaultZyxMovingSceneFor(nextPreset) != null -> defaultZyxMovingSceneFor(nextPreset)!!
                        nextPreset == AppThemePreset.NOCTYRA -> HomeBackgroundStyle.TONAL
                        else -> HomeBackgroundStyle.OFF
                    }
                prefs[HomeBackgroundStyleKey] = targetScene.name
            }
        }
    }

    Column(modifier = modifier) {
        FeaturedSignatureThemesBanner(
            selectedPreset = themePreset,
            onSelectPreset = handleSelectPreset,
            onOpenMeloStudio = { moe.rukamori.archivetune.ui.screens.home.MeloStudioSheetController.open() },
        )

        Spacer(Modifier.height(10.dp))

        PreferenceGroup(
            title = stringResource(R.string.theme),
        ) {
            item {
                MochyThemeStudioGallery(
                    selectedPreset = themePreset,
                    onSelectPreset = handleSelectPreset,
                )
            }

            item {
                EnumListPreference(
                    title = { Text(stringResource(R.string.noctyra_theme_preset)) },
                    description = themePreset.descriptor().subtitle,
                    icon = { Icon(painterResource(R.drawable.ic_palette), null, modifier = Modifier.size(24.dp)) },
                    selectedValue = themePreset,
                    onValueSelected = handleSelectPreset,
                    valueText = { it.descriptor().title },
                )
            }

            item(visible = themePreset == AppThemePreset.DYNAMIC) {
                SwitchPreference(
                    title = { Text(stringResource(R.string.enable_dynamic_theme)) },
                    icon = { Icon(painterResource(R.drawable.ic_palette), null, modifier = Modifier.size(24.dp)) },
                    checked = dynamicTheme,
                    onCheckedChange = onDynamicThemeChange,
                )
            }

            item(visible = !dynamicTheme || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                SwitchPreference(
                    title = { Text(stringResource(R.string.random_theme_on_startup)) },
                    description = stringResource(R.string.random_theme_on_startup_desc),
                    icon = { Icon(painterResource(R.drawable.shuffle), null, modifier = Modifier.size(24.dp)) },
                    checked = randomThemeOnStartup,
                    onCheckedChange = onRandomThemeOnStartupChange,
                )
            }

            item(visible = !dynamicTheme || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                PreferenceEntry(
                    title = { Text(stringResource(R.string.color_palette)) },
                    description = stringResource(R.string.customize_theme_colors),
                    icon = { Icon(painterResource(R.drawable.format_paint), null, modifier = Modifier.size(24.dp)) },
                    onClick = onNavigatePalettePicker,
                    showChevron = true,
                )
            }

            item {
                DarkModeSelector(
                    darkMode = darkMode,
                    onDarkModeChange = onDarkModeChange,
                )
            }

            item(visible = useDarkTheme && !themePreset.isMeloLook && !themePreset.isZyxFamily) {
                SwitchPreference(
                    title = { Text(stringResource(R.string.pure_black)) },
                    icon = { Icon(painterResource(R.drawable.contrast), null, modifier = Modifier.size(24.dp)) },
                    checked = pureBlack,
                    onCheckedChange = onPureBlackChange,
                )
            }

            item {
                EnumListPreference(
                    title = { Text(stringResource(R.string.font_preference)) },
                    description = stringResource(R.string.font_preference_desc),
                    icon = { Icon(painterResource(R.drawable.text_fields), null, modifier = Modifier.size(24.dp)) },
                    selectedValue = fontPreference,
                    onValueSelected = onFontPreferenceChange,
                    valueText = {
                        when (it) {
                            AppFontPreference.DEFAULT -> stringResource(R.string.font_preference_default)
                            AppFontPreference.SYSTEM -> stringResource(R.string.font_preference_system)
                            AppFontPreference.CUSTOM -> stringResource(R.string.font_preference_custom)
                        }
                    },
                )
            }

            item(visible = fontPreference == AppFontPreference.CUSTOM) {
                val customFontDescription =
                    if (customFontName.isNotBlank()) {
                        customFontName
                    } else if (customFontUri.isBlank()) {
                        stringResource(R.string.custom_font_desc)
                    } else {
                        customFontUri
                    }
                PreferenceEntry(
                    title = { Text(stringResource(R.string.custom_font)) },
                    description = customFontDescription,
                    icon = { Icon(painterResource(R.drawable.text_fields), null, modifier = Modifier.size(24.dp)) },
                    onClick = onPickCustomFont,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        PreferenceGroup(
            title = "ZYX Live Moving Backgrounds",
        ) {
            item {
                ZyxMovingBackgroundStudio(
                    selectedStyle = homeBackgroundStyle,
                    onSelectStyle = onHomeBackgroundStyleChange,
                    brightness = homeBackgroundBrightness,
                    onBrightnessChange = onHomeBackgroundBrightnessChange,
                )
            }

            item {
                SwitchPreference(
                    title = { Text("Random Moving Scene on Startup") },
                    description = "Cycle through Aurora, Meteor, Sakura, Smoke & Ocean on launch",
                    icon = { Icon(painterResource(R.drawable.shuffle), null, modifier = Modifier.size(24.dp)) },
                    checked = randomHomeBgOnStartup,
                    onCheckedChange = onRandomHomeBgOnStartupChange,
                )
            }

            item {
                PreferenceEntry(
                    title = { Text(stringResource(R.string.settings_graphics_title)) },
                    description = stringResource(R.string.settings_graphics_summary),
                    icon = { Icon(painterResource(R.drawable.speed), null, modifier = Modifier.size(24.dp)) },
                    onClick = onNavigateGraphics,
                    showChevron = true,
                )
            }

            item {
                SwitchPreference(
                    title = { Text(stringResource(R.string.splash_overlay_enabled)) },
                    description = stringResource(R.string.splash_overlay_enabled_desc),
                    icon = { Icon(painterResource(R.drawable.auto_awesome), null, modifier = Modifier.size(24.dp)) },
                    checked = splashOverlayEnabled,
                    onCheckedChange = onSplashOverlayEnabledChange,
                )
            }

            item(visible = splashOverlayEnabled) {
                EnumListPreference(
                    title = { Text(stringResource(R.string.splash_shape_preference)) },
                    description = stringResource(R.string.splash_shape_preference_desc),
                    icon = { Icon(painterResource(R.drawable.bolt), null, modifier = Modifier.size(24.dp)) },
                    selectedValue = splashShapePreference,
                    onValueSelected = onSplashShapePreferenceChange,
                    valueText = {
                        when (it) {
                            SplashShapePreference.LOGO -> stringResource(R.string.splash_shape_logo)
                            SplashShapePreference.BOLT -> stringResource(R.string.splash_shape_bolt)
                            SplashShapePreference.RANDOM -> stringResource(R.string.splash_shape_random)
                        }
                    },
                )
            }

            item {
                PreferenceEntry(
                    title = { Text(stringResource(R.string.archivetune_canvas)) },
                    description = stringResource(R.string.canvas_settings_subtitle),
                    icon = { Icon(painterResource(R.drawable.motion_photos_on), null, modifier = Modifier.size(24.dp)) },
                    onClick = onNavigateCanvas,
                    showChevron = true,
                )
            }
        }
    }
}

@Composable
fun ZyxMovingBackgroundStudio(
    selectedStyle: HomeBackgroundStyle,
    onSelectStyle: (HomeBackgroundStyle) -> Unit,
    brightness: Float,
    onBrightnessChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ambient Moving Canvas",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "60fps Canvas backdrop across Home, Library, Settings & Player",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = MovingSceneCatalog.firstOrNull { it.style == selectedStyle }?.title ?: selectedStyle.name,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(MovingSceneCatalog, key = { it.style.name }) { scene ->
                val isSelected = scene.style == selectedStyle
                val shape = RoundedCornerShape(16.dp)
                val isZyxLiveScene = scene.style in setOf(
                    HomeBackgroundStyle.AURORA,
                    HomeBackgroundStyle.STARRY_METEOR,
                    HomeBackgroundStyle.SMOKE_NEBULA,
                    HomeBackgroundStyle.SAKURA,
                    HomeBackgroundStyle.AUTUMN_LEAVES,
                    HomeBackgroundStyle.OCEAN_RIPPLE,
                    HomeBackgroundStyle.RAIN_NEON,
                )

                Box(
                    modifier = Modifier
                        .width(142.dp)
                        .height(106.dp)
                        .clip(shape)
                        .background(
                            Brush.verticalGradient(listOf(scene.bgTop, scene.bgBottom)),
                        )
                        .border(
                            width = if (isSelected) 2.2.dp else 1.dp,
                            color = if (isSelected) scene.accent else Color.White.copy(alpha = 0.14f),
                            shape = shape,
                        )
                        .clickable { onSelectStyle(scene.style) },
                ) {
                    if (isZyxLiveScene) {
                        ZyxAmbientBackground(
                            style = scene.style,
                            brightness = 1.15f,
                            isVisible = true,
                            tintOverride = scene.accent,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Transparent,
                                    0.55f to Color.Black.copy(alpha = 0.25f),
                                    1.0f to Color.Black.copy(alpha = 0.78f),
                                ),
                            )
                            .padding(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.align(Alignment.TopStart),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(scene.accent),
                            )
                            Text(
                                text = if (isSelected) "LIVE" else if (isZyxLiveScene) "ZYX" else "SCENE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = scene.accent,
                            )
                        }

                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                            Text(
                                text = scene.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = scene.subtitle,
                                fontSize = 10.sp,
                                color = Color(0xFFD1D5DB),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        if (selectedStyle != HomeBackgroundStyle.OFF) {
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Moving Scene Brightness",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${(brightness * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = brightness.coerceIn(0.2f, 1.5f),
                    onValueChange = onBrightnessChange,
                    valueRange = 0.2f..1.5f,
                )
            }
        }
    }
}

@Composable
fun MochyThemeStudioGallery(
    selectedPreset: AppThemePreset,
    onSelectPreset: (AppThemePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeFilter by remember { mutableStateOf(ThemeStudioFilter.ALL) }
    val filteredPresets = remember(activeFilter) {
        AllThemePresetDescriptors.filter { desc ->
            when (activeFilter) {
                ThemeStudioFilter.ALL -> true
                ThemeStudioFilter.CHORDPLAY_MELO -> desc.preset.isChordPlayMeloFusion
                ThemeStudioFilter.VINYL_LP -> desc.preset.isVinylThemeFamily
                ThemeStudioFilter.CONVX -> desc.preset.isConvxFamily
                ThemeStudioFilter.AUDIOMIX -> desc.preset.isAudioMixFamily
                ThemeStudioFilter.LIQUID_GLASS -> desc.preset.isLiquidGlassLook
                ThemeStudioFilter.ZYX -> desc.preset.isZyxFamily
                ThemeStudioFilter.LEVYRA -> desc.preset.isLevyraFamily
                ThemeStudioFilter.FLACORE -> desc.preset.isFlaCoreLook
                ThemeStudioFilter.MELO -> desc.preset.isMeloLook
                ThemeStudioFilter.MOCHY -> desc.preset.isMochyFamily
                ThemeStudioFilter.CORE ->
                    desc.preset == AppThemePreset.NOCTYRA ||
                        desc.preset == AppThemePreset.DYNAMIC ||
                        desc.preset == AppThemePreset.BITCHORD
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "ChordPlay×Melo · Vinyl · ConvX · AudioMix Studio",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${AllThemePresetDescriptors.size} themes",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(Modifier.height(6.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(ThemeStudioFilter.entries) { filter ->
                FilterChip(
                    selected = activeFilter == filter,
                    onClick = { activeFilter = filter },
                    label = { Text(filter.label, fontSize = 11.sp) },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(filteredPresets, key = { it.preset.name }) { desc ->
                val isSelected = desc.preset == selectedPreset
                val isLightSwatch = desc.backgroundSwatch.luminance() > 0.45f
                val primaryTextColor = if (isLightSwatch) Color(0xFF111111) else Color(0xFFF5F5F7)
                val secondaryTextColor = if (isLightSwatch) Color(0xFF52525B) else Color(0xFF9CA3AF)
                val badgeColor = if (isLightSwatch && desc.accentSwatch.luminance() > 0.65f) {
                    Color(0xFF111111)
                } else {
                    desc.accentSwatch
                }

                val cardShape =
                    when {
                        desc.preset.isTerminalLook -> RoundedCornerShape(0.dp)
                        desc.preset.isPureOutlineLook -> RoundedCornerShape(8.dp)
                        desc.preset.isMeloLook -> RoundedCornerShape(12.dp)
                        desc.preset.isZyxPopLook -> RoundedCornerShape(14.dp)
                        else -> RoundedCornerShape(18.dp)
                    }

                val cardFont =
                    when {
                        desc.preset.isTerminalLook -> MochyTerminalFontFamily
                        desc.preset.isMeloLook -> MeloDotMatrixFontFamily
                        desc.preset.isZyxFamily -> ZyxDisplayFontFamily
                        else -> FontFamily.Default
                    }

                Column(
                    modifier = Modifier
                        .width(146.dp)
                        .then(
                            if (desc.preset.isZyxPopLook) {
                                Modifier
                                    .padding(end = 3.dp, bottom = 3.dp)
                                    .drawBehind {
                                        val off = 3.dp.toPx()
                                        val outline = cardShape.createOutline(size, layoutDirection, this)
                                        translate(left = off, top = off) {
                                            drawOutline(outline = outline, color = Color(0xFF111111))
                                        }
                                    }
                            } else {
                                Modifier
                            },
                        )
                        .clip(cardShape)
                        .background(desc.backgroundSwatch)
                        .border(
                            width = when {
                                desc.preset.isZyxPopLook -> 2.2.dp
                                isSelected -> 2.dp
                                else -> 1.dp
                            },
                            color = when {
                                desc.preset.isZyxPopLook -> if (isSelected) desc.accentSwatch else Color(0xFF111111)
                                isSelected -> badgeColor
                                isLightSwatch -> Color(0xFF111111).copy(alpha = 0.22f)
                                else -> desc.accentSwatch.copy(alpha = 0.28f)
                            },
                            shape = cardShape,
                        )
                        .clickable { onSelectPreset(desc.preset) }
                        .padding(11.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = desc.familyBadge,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = cardFont,
                            color = badgeColor,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(if (desc.preset.isTerminalLook) RoundedCornerShape(0.dp) else CircleShape)
                                    .background(desc.accentSwatch)
                                    .border(
                                        width = 0.6.dp,
                                        color = primaryTextColor.copy(alpha = 0.25f),
                                        shape = if (desc.preset.isTerminalLook) RoundedCornerShape(0.dp) else CircleShape,
                                    ),
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(if (desc.preset.isTerminalLook) RoundedCornerShape(0.dp) else CircleShape)
                                    .background(desc.secondarySwatch),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .clip(if (desc.preset.isTerminalLook) RoundedCornerShape(0.dp) else RoundedCornerShape(8.dp))
                            .background(desc.surfaceSwatch)
                            .border(
                                width = if (desc.preset.isZyxPopLook) 1.6.dp else 1.dp,
                                color = when {
                                    desc.preset.isZyxPopLook -> Color(0xFF111111)
                                    desc.preset.isPureOutlineLook || desc.preset.isTerminalLook ->
                                        badgeColor.copy(alpha = 0.65f)
                                    isLightSwatch -> Color.Black.copy(alpha = 0.12f)
                                    else -> Color.White.copy(alpha = 0.12f)
                                },
                                shape = if (desc.preset.isTerminalLook) RoundedCornerShape(0.dp) else RoundedCornerShape(8.dp),
                            )
                            .padding(horizontal = 7.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(if (desc.preset.isTerminalLook) RoundedCornerShape(0.dp) else CircleShape)
                                    .background(badgeColor),
                            )
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(4.dp)
                                    .background(badgeColor.copy(alpha = 0.75f)),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = desc.title,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = if (desc.preset.isTerminalLook) MochyTerminalFontFamily else FontFamily.Default,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (isSelected) "Active" else desc.subtitle,
                        fontSize = 10.sp,
                        fontFamily = if (desc.preset.isTerminalLook) MochyTerminalFontFamily else FontFamily.Default,
                        color = if (isSelected) badgeColor else secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedSignatureThemesBanner(
    selectedPreset: AppThemePreset,
    onSelectPreset: (AppThemePreset) -> Unit,
    onOpenMeloStudio: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        // 0. ChordPlay × Melo Fusion + Vinyl LP + ConvX Halloween + AudioMix Flagship Card
        val (hideAiMusic, onHideAiMusicChange) = rememberPreference(
            moe.rukamori.archivetune.constants.HideAiMusicEnabledKey,
            defaultValue = false,
        )
        val (artistSignatureWatermark, onArtistSignatureChange) = rememberPreference(
            moe.rukamori.archivetune.constants.ArtistSignatureWatermarkKey,
            defaultValue = true,
        )
        val (playAlongInline, onPlayAlongInlineChange) = rememberPreference(
            moe.rukamori.archivetune.constants.PlayAlongInlineEnabledKey,
            defaultValue = true,
        )
        val fusionShape = RoundedCornerShape(24.dp)
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(fusionShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF0A0D16),
                            Color(0xFF1A1228),
                            Color(0xFF130E0A),
                        ),
                    ),
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF63F5C8), Color(0xFFFF7A18), Color(0xFF8FB1FF)),
                    ),
                    shape = fusionShape,
                )
                .padding(16.dp),
        ) {
            Text(
                text = "✦ ChordPlay × Melo · Vinyl · ConvX · AudioMix",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            Text(
                text = "Full-App UI Fusion · 7 Tema Piringan Hitam · ConvX Halloween & Seasonal · 8 Tema AudioMix",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.76f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    AppThemePreset.CHORDPLAY_MELO_FUSION to "✦ Chord×Melo",
                    AppThemePreset.MELO_NEO_BRUTAL_PAPER to "📄 Brutal",
                    AppThemePreset.VINYL_SL1200_CLUB to "💿 SL-1200",
                ).forEach { (preset, label) ->
                    val sel = selectedPreset == preset
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (sel) Color(0xFF63F5C8) else Color.White.copy(alpha = 0.10f))
                            .clickable { onSelectPreset(preset) }
                            .padding(vertical = 8.dp),
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) Color(0xFF061014) else Color.White,
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    AppThemePreset.CONVX_HALLOWEEN to "🎃 Halloween",
                    AppThemePreset.VINYL_WALNUT_TUBE to "🪵 Walnut LP",
                    AppThemePreset.AUDIOMIX_STUDIO_DARK to "🎚 AudioMix",
                ).forEach { (preset, label) ->
                    val sel = selectedPreset == preset
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (sel) Color(0xFFFF7A18) else Color.White.copy(alpha = 0.10f))
                            .clickable { onSelectPreset(preset) }
                            .padding(vertical = 8.dp),
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) Color(0xFF140800) else Color.White,
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    Triple("🎸 Inline Chords", playAlongInline, onPlayAlongInlineChange),
                    Triple("✍ Signature", artistSignatureWatermark, onArtistSignatureChange),
                    Triple("🤖 Hide AI", hideAiMusic, onHideAiMusicChange),
                ).forEach { (label, checked, onToggle) ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (checked) Color(0xFF63F5C8).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                            .border(
                                0.8.dp,
                                if (checked) Color(0xFF63F5C8) else Color.White.copy(alpha = 0.18f),
                                RoundedCornerShape(10.dp),
                            )
                            .clickable { onToggle(!checked) }
                            .padding(vertical = 7.dp),
                    ) {
                        Text(
                            text = if (checked) "✓ $label" else label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // 1. Liquid Glass Music Full-App Card
        val isLiquidActive = selectedPreset.isLiquidGlassLook
        val liquidShape = RoundedCornerShape(24.dp)
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(liquidShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF0A162C),
                            Color(0xFF142A4F),
                            Color(0xFF071122),
                        ),
                    ),
                )
                .border(
                    width = if (isLiquidActive) 1.8.dp else 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = if (isLiquidActive) 0.85f else 0.35f),
                            Color(0xFF7CE8FF).copy(alpha = if (isLiquidActive) 0.85f else 0.35f),
                        ),
                    ),
                    shape = liquidShape,
                )
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "✦ Liquid Glass Music",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = "Full App · Refractive Glass Nav, Cards, Player, Mini-Player & Lyrics",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.74f),
                    )
                }
                if (isLiquidActive) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF7CE8FF).copy(alpha = 0.24f))
                            .border(0.8.dp, Color(0xFF7CE8FF), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text("ACTIVE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    AppThemePreset.LIQUID_GLASS to "✦ Crystal Dark",
                    AppThemePreset.LIQUID_GLASS_PEARL to "✦ Daylight Pearl",
                ).forEach { (preset, label) ->
                    val sel = selectedPreset == preset
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(
                                if (sel) Color(0xFF7CE8FF) else Color.White.copy(alpha = 0.12f),
                            )
                            .border(
                                0.8.dp,
                                if (sel) Color.White else Color.White.copy(alpha = 0.28f),
                                CircleShape,
                            )
                            .clickable { onSelectPreset(preset) }
                            .padding(vertical = 9.dp),
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) Color(0xFF04101E) else Color.White,
                        )
                    }
                }
            }
        }

        // 2. Full Tema Melo (aarush-io/melo) Card — Whole App, Not Just Mini-Player!
        val isMeloActive = selectedPreset.isMeloLook
        val meloShape = RoundedCornerShape(22.dp)
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(meloShape)
                .background(Color(0xFF0D0D0F))
                .border(
                    width = if (isMeloActive) 1.8.dp else 0.8.dp,
                    color = if (isMeloActive) Color.White else Color.White.copy(alpha = 0.22f),
                    shape = meloShape,
                )
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "melo · Full Theme",
                        fontFamily = MeloDotMatrixFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = Color.White,
                    )
                    Text(
                        text = "Seluruh Aplikasi · Home, Search, Library, Full Player, Mini & Lyrics",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.68f),
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(0.7.dp, Color.White.copy(alpha = 0.30f), CircleShape)
                        .clickable { onOpenMeloStudio() }
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                ) {
                    Text("Studio ⚙", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    AppThemePreset.MELO to "Monochrome",
                    AppThemePreset.MELO_DAYLIGHT to "Daylight",
                    AppThemePreset.MELO_FROST to "Frost 24dp",
                ).forEach { (preset, label) ->
                    val sel = selectedPreset == preset
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (sel) Color.White else Color(0xFF1C1C1E))
                            .border(0.6.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                            .clickable { onSelectPreset(preset) }
                            .padding(vertical = 9.dp),
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) Color.Black else Color.White,
                        )
                    }
                }
            }
        }
    }
}

