package app.zyx.music

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import app.zyx.music.app.init.rememberAppSplashState
import app.zyx.music.constants.AppFontPreference
import app.zyx.music.constants.CustomFontUriKey
import app.zyx.music.constants.CustomThemeColorKey
import app.zyx.music.constants.DarkModeKey
import app.zyx.music.constants.DisableAnimationsKey
import app.zyx.music.constants.DynamicThemeKey
import app.zyx.music.constants.FontPreferenceKey
import app.zyx.music.constants.HomeBackgroundBrightnessKey
import app.zyx.music.constants.HomeBackgroundParallaxEnabledKey
import app.zyx.music.constants.HomeBackgroundParallaxStrengthKey
import app.zyx.music.constants.HomeBackgroundStyle
import app.zyx.music.constants.HomeBackgroundStyleKey
import app.zyx.music.constants.MarqueeEnabledKey
import app.zyx.music.constants.PureBlackKey
import app.zyx.music.constants.RandomHomeBackgroundOnStartupKey
import app.zyx.music.constants.UpdateChannelKey
import app.zyx.music.constants.UseSystemFontKey
import app.zyx.music.db.MusicDatabase
import app.zyx.music.onboarding.OnboardingViewModel
import app.zyx.music.download.DownloadUtil
import app.zyx.music.playback.PlayerConnection
import app.zyx.music.ui.PlayerViewModel
import app.zyx.music.ui.component.BottomSheetPageState
import app.zyx.music.ui.component.MenuState
import app.zyx.music.ui.rememberDynamicThemeColor
import app.zyx.music.ui.scaffold.ScaffoldShell
import app.zyx.music.ui.screens.onboarding.OnboardingRoute
import app.zyx.music.ui.screens.settings.DarkMode
import app.zyx.music.ui.system.SystemBarController
import app.zyx.music.ui.theme.ArchiveTuneTheme
import app.zyx.music.utils.SyncUtils
import app.zyx.music.utils.dataStore
import app.zyx.music.utils.isLowRamDevice
import app.zyx.music.utils.rememberEnumPreference
import app.zyx.music.utils.rememberPreference
import app.zyx.music.zyx.theme.darkScheme
import app.zyx.music.zyx.theme.lightScheme
import androidx.compose.ui.unit.dp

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
        derivedStateOf { playerExpansionFractionProvider() < 0.7f }
    }

    val updateChannel by rememberEnumPreference(UpdateChannelKey, defaultValue = defaultUpdateChannel)

    val bottomSheetPageState = remember { BottomSheetPageState() }
    val menuState = remember { MenuState() }

    val enableDynamicTheme by rememberPreference(DynamicThemeKey, defaultValue = true)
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
        if (randomHomeBackgroundOnStartup) {
            randomStartupStyle
        } else {
            homeBackgroundStyle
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
    val useDarkTheme =
        remember(darkTheme, isSystemInDarkTheme) {
            if (darkTheme == DarkMode.AUTO) isSystemInDarkTheme else darkTheme == DarkMode.ON
        }
    val pureBlackEnabled by rememberPreference(PureBlackKey, defaultValue = false)
    val pureBlack = pureBlackEnabled && useDarkTheme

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

    // ZYX Theme Studio: Bitchord / Melo / Aura packs replace the Material scheme when selected.
    val zyxThemeSpec = app.zyx.music.zyx.rememberZyxThemeSpec(dynamicThemeColorState.themeColor)
    val zyxPackActive = zyxThemeSpec.pack != app.zyx.music.zyx.theme.ZyxThemePack.Default
    val zyxOverrideScheme = if (zyxPackActive) {
        if (useDarkTheme) zyxThemeSpec.darkScheme() else zyxThemeSpec.lightScheme()
    } else null
    val zyxShapes = if (zyxPackActive) {
        androidx.compose.material3.Shapes(
            extraSmall = androidx.compose.foundation.shape.RoundedCornerShape((7 * zyxThemeSpec.cornerScale).dp),
            small = androidx.compose.foundation.shape.RoundedCornerShape((11 * zyxThemeSpec.cornerScale).dp),
            medium = androidx.compose.foundation.shape.RoundedCornerShape((15 * zyxThemeSpec.cornerScale).dp),
            large = androidx.compose.foundation.shape.RoundedCornerShape((23 * zyxThemeSpec.cornerScale).dp),
            extraLarge = androidx.compose.foundation.shape.RoundedCornerShape((31 * zyxThemeSpec.cornerScale).dp),
        )
    } else null

    ArchiveTuneTheme(
        darkTheme = useDarkTheme,
        pureBlack = pureBlack,
        themeColor = dynamicThemeColorState.themeColor,
        seedPalette = if (!enableDynamicTheme) dynamicThemeColorState.seedPalette else null,
        disableAnimations = disableAnimations,
        fontPreference = fontPreference,
        customFontUri = customFontUri,
        colorSchemeOverride = zyxOverrideScheme,
        shapesOverride = zyxShapes,
    ) {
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
    }
}
