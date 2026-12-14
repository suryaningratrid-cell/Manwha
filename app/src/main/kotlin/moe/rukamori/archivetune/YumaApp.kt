/*
 * YumaPlayer (2026) | Original work by MuwMix / GPL-3.0 License
 */

package moe.rukamori.archivetune

import android.app.UiModeManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.datastore.preferences.core.edit
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.first
import moe.rukamori.archivetune.app.init.rememberAppSplashState
import moe.rukamori.archivetune.constants.AppFontPreference
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.AppThemePresetKey
import moe.rukamori.archivetune.constants.CustomFontUriKey
import moe.rukamori.archivetune.constants.CustomThemeColorKey
import moe.rukamori.archivetune.constants.DarkModeKey
import moe.rukamori.archivetune.constants.DisableAnimationsKey
import moe.rukamori.archivetune.constants.DynamicThemeKey
import moe.rukamori.archivetune.constants.FontPreferenceKey
import moe.rukamori.archivetune.constants.HomeBackgroundBrightnessKey
import moe.rukamori.archivetune.constants.HomeBackgroundParallaxEnabledKey
import moe.rukamori.archivetune.constants.HomeBackgroundParallaxStrengthKey
import moe.rukamori.archivetune.constants.HomeBackgroundStyle
import moe.rukamori.archivetune.constants.HomeBackgroundStyleKey
import moe.rukamori.archivetune.constants.MarqueeEnabledKey
import moe.rukamori.archivetune.constants.PureBlackKey
import moe.rukamori.archivetune.constants.RandomHomeBackgroundOnStartupKey
import moe.rukamori.archivetune.constants.UpdateChannelKey
import moe.rukamori.archivetune.constants.UseSystemFontKey
import moe.rukamori.archivetune.db.MusicDatabase
import moe.rukamori.archivetune.onboarding.OnboardingViewModel
import moe.rukamori.archivetune.download.DownloadUtil
import moe.rukamori.archivetune.playback.PlayerConnection
import moe.rukamori.archivetune.ui.PlayerViewModel
import moe.rukamori.archivetune.ui.component.BottomSheetPageState
import moe.rukamori.archivetune.ui.component.MenuState
import moe.rukamori.archivetune.ui.rememberDynamicThemeColor
import moe.rukamori.archivetune.ui.scaffold.ScaffoldShell
import moe.rukamori.archivetune.ui.screens.onboarding.OnboardingRoute
import moe.rukamori.archivetune.ui.screens.settings.DarkMode
import moe.rukamori.archivetune.ui.system.SystemBarController
import moe.rukamori.archivetune.ui.theme.ArchiveTuneTheme
import moe.rukamori.archivetune.utils.SyncUtils
import moe.rukamori.archivetune.utils.dataStore
import moe.rukamori.archivetune.utils.isLowRamDevice
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

@Composable
fun YumaApp(
    activity: ComponentActivity,
    database: MusicDatabase,
    downloadUtil: DownloadUtil,
    syncUtils: SyncUtils,
    playerConnection: PlayerConnection?,
    systemBarController: SystemBarController,
    playerViewModel: PlayerViewModel,
    onboardingViewModel: OnboardingViewModel,
    pendingIntent: Intent?,
    onClearPendingIntent: () -> Unit,
    pendingBackupRestoreUri: Uri?,
    onClearPendingBackupRestoreUri: () -> Unit,
    aodModeLaunchRequestCount: Int,
    onResetAodLaunchRequestCount: () -> Unit,
    onNavControllerCreated: (NavHostController) -> Unit,
    onHandleIntent: (Intent?, NavHostController) -> Unit,
    isOnboardingCompleted: Boolean?,
    isReady: Boolean,
    onReadyChange: (Boolean) -> Unit,
) {
    val navController = rememberNavController()
    DisposableEffect(navController) {
        onNavControllerCreated(navController)
        onDispose {}
    }

    var playerExpansionFractionProvider by remember { mutableStateOf<() -> Float>({ 0f }) }
    val isHomeScreenVisible by remember {
        derivedStateOf { playerExpansionFractionProvider() < 0.98f }
    }

    val updateChannel by rememberEnumPreference(UpdateChannelKey, defaultValue = defaultUpdateChannel)

    val bottomSheetPageState = remember { BottomSheetPageState() }
    val menuState = remember { MenuState() }

    val enableDynamicTheme by rememberPreference(DynamicThemeKey, defaultValue = true)
    val themePreset by rememberEnumPreference(AppThemePresetKey, defaultValue = AppThemePreset.CHORDPLAY_MELO_FUSION)
    val customThemeColorValue by rememberPreference(CustomThemeColorKey, defaultValue = "default")
    val darkTheme by rememberEnumPreference(DarkModeKey, defaultValue = DarkMode.AUTO)
    val defaultDisableAnimations = remember(activity) { activity.applicationContext.isLowRamDevice() }
    val disableAnimations by rememberPreference(
        DisableAnimationsKey,
        defaultValue = defaultDisableAnimations,
    )
    val marqueeEnabled by rememberPreference(
        MarqueeEnabledKey,
        defaultValue = true,
    )
    val splashState =
        rememberAppSplashState(
            activity = activity,
            isReady = isReady,
            disableAnimations = disableAnimations,
            onReadyChange = onReadyChange,
        )
    val homeBackgroundStyle by
    rememberEnumPreference(
        HomeBackgroundStyleKey,
        HomeBackgroundStyle.TONAL,
    )

    val randomHomeBackgroundOnStartup by
    rememberPreference(
        RandomHomeBackgroundOnStartupKey,
        defaultValue = false,
    )

    val randomStartupStyle =
        remember(randomHomeBackgroundOnStartup) {
            HomeBackgroundStyle.entries.filterNot { it == HomeBackgroundStyle.OFF }.random()
        }

    val effectiveHomeBackgroundStyle =
        when {
            randomHomeBackgroundOnStartup -> randomStartupStyle
            themePreset.isMochyFamily ||
                themePreset.isMeloLook ||
                themePreset == AppThemePreset.ZYX_POP ||
                themePreset == AppThemePreset.BITCHORD ->
                HomeBackgroundStyle.OFF
            (homeBackgroundStyle == HomeBackgroundStyle.TONAL || homeBackgroundStyle == HomeBackgroundStyle.OFF) &&
                themePreset.isLiquidGlassLook ->
                HomeBackgroundStyle.AURORA
            (homeBackgroundStyle == HomeBackgroundStyle.TONAL || homeBackgroundStyle == HomeBackgroundStyle.OFF) &&
                themePreset == AppThemePreset.ZYX_AURORA ->
                HomeBackgroundStyle.AURORA
            (homeBackgroundStyle == HomeBackgroundStyle.TONAL || homeBackgroundStyle == HomeBackgroundStyle.OFF) &&
                themePreset == AppThemePreset.ZYX_METEOR ->
                HomeBackgroundStyle.STARRY_METEOR
            (homeBackgroundStyle == HomeBackgroundStyle.TONAL || homeBackgroundStyle == HomeBackgroundStyle.OFF) &&
                themePreset == AppThemePreset.ZYX_SMOKE ->
                HomeBackgroundStyle.SMOKE_NEBULA
            (homeBackgroundStyle == HomeBackgroundStyle.TONAL || homeBackgroundStyle == HomeBackgroundStyle.OFF) &&
                themePreset == AppThemePreset.ZYX_SAKURA ->
                HomeBackgroundStyle.SAKURA
            (homeBackgroundStyle == HomeBackgroundStyle.TONAL || homeBackgroundStyle == HomeBackgroundStyle.OFF) &&
                themePreset == AppThemePreset.ZYX_FOREST ->
                HomeBackgroundStyle.AUTUMN_LEAVES
            (homeBackgroundStyle == HomeBackgroundStyle.TONAL || homeBackgroundStyle == HomeBackgroundStyle.OFF) &&
                themePreset == AppThemePreset.ZYX_STARRY ->
                HomeBackgroundStyle.ZYX_STARRY
            (homeBackgroundStyle == HomeBackgroundStyle.TONAL || homeBackgroundStyle == HomeBackgroundStyle.OFF) &&
                themePreset == AppThemePreset.ZYX_OCEAN ->
                HomeBackgroundStyle.OCEAN_RIPPLE
            (homeBackgroundStyle == HomeBackgroundStyle.TONAL || homeBackgroundStyle == HomeBackgroundStyle.OFF) &&
                themePreset == AppThemePreset.ZYX_LATTE ->
                HomeBackgroundStyle.ZYX_COFFEE
            (homeBackgroundStyle == HomeBackgroundStyle.TONAL || homeBackgroundStyle == HomeBackgroundStyle.OFF) &&
                themePreset == AppThemePreset.ZYX_SNOW ->
                HomeBackgroundStyle.ZYX_SNOW
            else -> homeBackgroundStyle
        }

    val homeBackgroundParallaxEnabled by
    rememberPreference(
        HomeBackgroundParallaxEnabledKey,
        defaultValue = true,
    )
    val homeBackgroundParallaxStrength by rememberPreference(HomeBackgroundParallaxStrengthKey, defaultValue = 0.6f)
    val homeBackgroundBrightness by rememberPreference(HomeBackgroundBrightnessKey, defaultValue = 1f)
    val fontPreference by rememberEnumPreference(FontPreferenceKey, defaultValue = AppFontPreference.DEFAULT)
    val customFontUri by rememberPreference(CustomFontUriKey, defaultValue = "")
    val legacyUseSystemFont by rememberPreference(UseSystemFontKey, defaultValue = false)
    val isSystemInDarkTheme = isSystemInDarkTheme()
    val rawUseDarkTheme =
        remember(darkTheme, isSystemInDarkTheme) {
            if (darkTheme == DarkMode.AUTO) isSystemInDarkTheme else darkTheme == DarkMode.ON
        }
    val useDarkTheme =
        remember(themePreset, rawUseDarkTheme) {
            themePreset.resolveEffectiveDarkTheme(rawUseDarkTheme)
        }
    val pureBlackEnabled by rememberPreference(PureBlackKey, defaultValue = false)
    val pureBlack =
        pureBlackEnabled &&
            useDarkTheme &&
            !themePreset.isMeloLook &&
            !themePreset.isLiquidGlassLook &&
            !themePreset.isZyxFamily &&
            !themePreset.isMochyFamily &&
            !themePreset.isLevyraFamily &&
            !themePreset.isFlaCoreLook

    LaunchedEffect(Unit) {
        moe.rukamori.archivetune.floating.FloatingLyricsController.initializeFromContext(activity.applicationContext)
    }

    val dynamicThemeColorState =
        rememberDynamicThemeColor(
            activity = activity,
            playerConnection = playerConnection,
            enableDynamicTheme = enableDynamicTheme,
            customThemeColorValue = customThemeColorValue,
            isSystemInDarkTheme = isSystemInDarkTheme,
        )

    LaunchedEffect(legacyUseSystemFont) {
        if (!legacyUseSystemFont) return@LaunchedEffect
        val preferences = activity.dataStore.data.first()
        if (preferences[FontPreferenceKey] == null) {
            activity.dataStore.edit { it[FontPreferenceKey] = AppFontPreference.SYSTEM.name }
        }
    }

    LaunchedEffect(isReady, darkTheme) {
        if (!isReady) return@LaunchedEffect
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            activity.getSystemService(UiModeManager::class.java)?.setApplicationNightMode(
                when (darkTheme) {
                    DarkMode.ON -> UiModeManager.MODE_NIGHT_YES
                    DarkMode.OFF -> UiModeManager.MODE_NIGHT_NO
                    DarkMode.AUTO -> UiModeManager.MODE_NIGHT_AUTO
                },
            )
        } else {
            AppCompatDelegate.setDefaultNightMode(
                when (darkTheme) {
                    DarkMode.ON -> AppCompatDelegate.MODE_NIGHT_YES
                    DarkMode.OFF -> AppCompatDelegate.MODE_NIGHT_NO
                    DarkMode.AUTO -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                },
            )
        }
    }

    val installedModulesRaw by rememberPreference(
        moe.rukamori.archivetune.constants.InstalledModulesJsonKey,
        defaultValue = "",
    )
    val activeSkinModuleId by rememberPreference(
        moe.rukamori.archivetune.constants.ActiveSkinModuleIdKey,
        defaultValue = "",
    )
    val activeSkinSpec = remember(installedModulesRaw, activeSkinModuleId) {
        if (activeSkinModuleId.isBlank()) {
            null
        } else {
            val found = moe.rukamori.archivetune.modules.NoctyraModuleManager
                .parseInstalledList(installedModulesRaw)
                .firstOrNull { it.id == activeSkinModuleId }
            moe.rukamori.archivetune.modules.NoctyraModuleManager.toSkinSpec(found)
        }
    }

    val meloSurfaceMode by rememberPreference(
        moe.rukamori.archivetune.constants.MeloSurfaceModeKey,
        defaultValue = if (themePreset == AppThemePreset.MELO_FROST) "FROST" else "GLASS",
    )
    val meloGlassTintRaw by rememberPreference(
        moe.rukamori.archivetune.constants.MeloGlassTintKey,
        defaultValue = "song",
    )
    val meloScrubberRaw by rememberPreference(
        moe.rukamori.archivetune.constants.MeloScrubberStyleKey,
        defaultValue = "glow",
    )
    val meloDotMatrixHeader by rememberPreference(
        moe.rukamori.archivetune.constants.MeloDotMatrixHeaderKey,
        defaultValue = true,
    )
    val meloRuntimeConfig = remember(
        themePreset,
        meloSurfaceMode,
        meloGlassTintRaw,
        meloScrubberRaw,
        meloDotMatrixHeader,
        dynamicThemeColorState.themeColor,
    ) {
        val effectiveSurface = if (themePreset == AppThemePreset.MELO_FROST && meloSurfaceMode == "GLASS") {
            "FROST"
        } else {
            meloSurfaceMode
        }
        moe.rukamori.archivetune.ui.theme.MeloThemeRuntimeConfig(
            surfaceStyleKey = effectiveSurface,
            glassTint = moe.rukamori.archivetune.ui.theme.MeloGlassTintChoice.of(meloGlassTintRaw),
            scrubberStyle = moe.rukamori.archivetune.ui.theme.MeloScrubberVisualStyle.of(meloScrubberRaw),
            dotMatrixHeaders = meloDotMatrixHeader,
            nowPlayingAccent = dynamicThemeColorState.themeColor,
        )
    }

    ArchiveTuneTheme(
        darkTheme = useDarkTheme,
        pureBlack = pureBlack,
        themeColor = dynamicThemeColorState.themeColor,
        seedPalette = if (!enableDynamicTheme) dynamicThemeColorState.seedPalette else null,
        themePreset = themePreset,
        skinModule = activeSkinSpec,
        disableAnimations = disableAnimations,
        fontPreference = fontPreference,
        customFontUri = customFontUri,
        meloRuntimeConfig = meloRuntimeConfig,
    ) {
        LaunchedEffect(useDarkTheme) {
            systemBarController.setSystemBarAppearance(useDarkTheme)
        }

        if (isOnboardingCompleted == null || !isReady) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                LoadingIndicator()
            }
            return@ArchiveTuneTheme
        }

        if (isOnboardingCompleted == false || activity.intent.getBooleanExtra("force_onboarding", false)) {
            OnboardingRoute(viewModel = onboardingViewModel)
            return@ArchiveTuneTheme
        }

        val isFullPlayerExpanded by remember {
            derivedStateOf { playerExpansionFractionProvider() > 0.65f }
        }

        CompositionLocalProvider(
            moe.rukamori.archivetune.ui.main.LocalPlayerConnection provides playerConnection,
        ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ScaffoldShell(
                activity = activity,
                navController = navController,
                database = database,
                downloadUtil = downloadUtil,
                syncUtils = syncUtils,
                playerConnection = playerConnection,
                systemBarController = systemBarController,
                playerViewModel = playerViewModel,
                bottomSheetPageState = bottomSheetPageState,
                menuState = menuState,
                updateChannel = updateChannel,
                isHomeScreenVisible = isHomeScreenVisible,
                playerExpansionFraction = { playerExpansionFractionProvider() },
                onExpansionFraction = { playerExpansionFractionProvider = it },
                disableAnimations = disableAnimations,
                marqueeEnabled = marqueeEnabled,
                splashEnabled = splashState.splashEnabled,
                useDarkTheme = useDarkTheme,
                pureBlack = pureBlack,
                homeBackgroundStyle = effectiveHomeBackgroundStyle,
                homeBackgroundParallaxEnabled = homeBackgroundParallaxEnabled,
                homeBackgroundParallaxStrength = homeBackgroundParallaxStrength,
                homeBackgroundBrightness = homeBackgroundBrightness,
                contentAlpha = splashState.contentAlpha,
                contentMounted = splashState.contentMounted,
                contentVisible = splashState.contentVisible,
                onPrewarmStart = splashState.onPrewarmStart,
                onBurstStart = splashState.onBurstStart,
                splashDone = splashState.splashDone,
                onSplashDismiss = splashState.onSplashDismiss,
                pendingIntent = pendingIntent,
                onClearPendingIntent = onClearPendingIntent,
                pendingBackupRestoreUri = pendingBackupRestoreUri,
                onClearPendingBackupRestoreUri = onClearPendingBackupRestoreUri,
                aodModeLaunchRequestCount = aodModeLaunchRequestCount,
                onResetAodLaunchRequestCount = onResetAodLaunchRequestCount,
                onHandleIntent = onHandleIntent,
            )

            moe.rukamori.archivetune.floating.InAppMochyFloatingLyricsHost()

            // BitChord Dynamic Island (Top Cutout Capsule + Synced Karaoke + Live Equalizer)
            moe.rukamori.archivetune.ui.island.BitChordDynamicIslandHost(
                isFullPlayerExpanded = isFullPlayerExpanded,
                onExpandFullPlayer = {
                    moe.rukamori.archivetune.ui.island.BitChordIslandEvents.requestExpandFullPlayer()
                },
            )

            // Prism × BitChord Lyrics Video (MP4) & Card (PNG) Export Studio
            moe.rukamori.archivetune.ui.component.lyrics.PrismLyricsMediaStudioHost()

            // Top-level unclipped Edge-to-Edge Fullscreen Music Video Cinema + Quality Sheet
            val rootPlayerState by playerViewModel.uiState.collectAsState()
            moe.rukamori.archivetune.ui.player.video.FullscreenMusicVideoOverlay(
                primaryPlayer = playerConnection?.player,
                trackId = rootPlayerState.trackUrl,
                title = rootPlayerState.title,
                artist = rootPlayerState.artist,
                accentColor = androidx.compose.ui.graphics.Color(rootPlayerState.vibrantColor),
            )
            moe.rukamori.archivetune.ui.player.video.MusicVideoQualityBottomSheet()
            moe.rukamori.archivetune.ui.screens.noctyra.MochyConnectGlobalBottomSheet(
                playerConnection = playerConnection,
                navController = navController,
            )
            moe.rukamori.archivetune.ui.screens.home.MeloThemeStudioBottomSheet()
        }
        }
    }
}
