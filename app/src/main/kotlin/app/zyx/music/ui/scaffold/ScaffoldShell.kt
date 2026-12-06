package app.zyx.music.ui.scaffold

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.valentinilk.shimmer.LocalShimmerTheme
import app.zyx.music.LocalAnimationsDisabled
import app.zyx.music.LocalMarqueeEnabled
import app.zyx.music.LocalPlayerAwareWindowInsets
import app.zyx.music.constants.HomeBackgroundStyle
import app.zyx.music.constants.SearchSource
import app.zyx.music.constants.UpdateChannel
import app.zyx.music.db.MusicDatabase
import app.zyx.music.download.DownloadUtil
import app.zyx.music.home.effects.HomeBackgroundSettings
import app.zyx.music.home.effects.LocalHomeBackgroundStyle
import app.zyx.music.home.effects.ScreenBackground
import app.zyx.music.playback.PlayerConnection
import app.zyx.music.ui.PlayerViewModel
import app.zyx.music.ui.component.BottomSheetPageState
import app.zyx.music.ui.component.LocalBottomSheetPageState
import app.zyx.music.ui.component.LocalMenuState
import app.zyx.music.ui.component.MenuState
import app.zyx.music.ui.component.shimmer.ShimmerTheme
import app.zyx.music.ui.component.splash.SplashConfig
import app.zyx.music.ui.component.splash.SplashOverlay
import app.zyx.music.ui.haptics.LocalYumaHaptics
import app.zyx.music.ui.main.LocalDatabase
import app.zyx.music.ui.main.LocalDownloadUtil
import app.zyx.music.ui.main.LocalPlayerConnection
import app.zyx.music.ui.main.LocalSyncUtils
import app.zyx.music.ui.player.host.PlayerOverlayHost
import app.zyx.music.ui.system.SystemBarController
import app.zyx.music.ui.system.rememberBarScrollVisibility
import app.zyx.music.ui.utils.LocalAppContentObscured
import app.zyx.music.ui.utils.LocalGlobalVisibility
import app.zyx.music.ui.utils.LocalPlayerIsExpanded
import app.zyx.music.utils.SyncUtils

@Composable
fun ScaffoldShell(
    activity: ComponentActivity,
    navController: NavHostController,
    database: MusicDatabase,
    downloadUtil: DownloadUtil,
    syncUtils: SyncUtils,
    playerConnection: PlayerConnection?,
    systemBarController: SystemBarController,
    playerViewModel: PlayerViewModel,
    bottomSheetPageState: BottomSheetPageState,
    menuState: MenuState,
    updateChannel: UpdateChannel,
    isHomeScreenVisible: Boolean,
    playerExpansionFraction: () -> Float = { 0f },
    onExpansionFraction: (() -> Float) -> Unit,
    disableAnimations: Boolean,
    marqueeEnabled: Boolean = true,
    splashEnabled: Boolean,
    useDarkTheme: Boolean,
    pureBlack: Boolean,
    homeBackgroundStyle: HomeBackgroundStyle,
    homeBackgroundParallaxEnabled: Boolean,
    homeBackgroundParallaxStrength: Float,
    homeBackgroundBrightness: Float,
    contentAlpha: () -> Float,
    contentMounted: Boolean,
    contentVisible: Boolean,
    onPrewarmStart: () -> Unit,
    onBurstStart: () -> Unit,
    splashDone: Boolean,
    onSplashDismiss: () -> Unit,
    pendingIntent: Intent?,
    onClearPendingIntent: () -> Unit,
    pendingBackupRestoreUri: Uri?,
    onClearPendingBackupRestoreUri: () -> Unit,
    aodModeLaunchRequestCount: Int,
    onResetAodLaunchRequestCount: () -> Unit,
    onHandleIntent: (Intent?, NavHostController) -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(if (pureBlack) Color.Black else MaterialTheme.colorScheme.surface),
    ) {
        val appState = rememberScaffoldAppState(
            activity = activity,
            navController = navController,
            playerViewModel = playerViewModel,
            updateChannel = updateChannel,
            maxHeight = maxHeight,
            pendingIntent = pendingIntent,
            onClearPendingIntent = onClearPendingIntent,
            onHandleIntent = onHandleIntent,
        )

        val isAppContentObscuredState = remember(playerExpansionFraction) {
            derivedStateOf { playerExpansionFraction() > 0.001f }
        }

        CompositionLocalProvider(
            LocalYumaHaptics provides appState.yumaHaptics,
            LocalHapticFeedback provides appState.customHaptic,
            LocalAnimationsDisabled provides disableAnimations,
            LocalMarqueeEnabled provides marqueeEnabled,
            LocalHomeBackgroundStyle provides HomeBackgroundSettings(homeBackgroundStyle, homeBackgroundParallaxEnabled, homeBackgroundParallaxStrength, homeBackgroundBrightness),
            LocalDatabase provides database,
            LocalContentColor provides if (pureBlack) Color.White else contentColorFor(MaterialTheme.colorScheme.surface),
            LocalPlayerConnection provides playerConnection,
            LocalPlayerAwareWindowInsets provides appState.playerAwareWindowInsets,
            LocalDownloadUtil provides downloadUtil,
            LocalShimmerTheme provides ShimmerTheme,
            LocalSyncUtils provides syncUtils,
            LocalBottomSheetPageState provides bottomSheetPageState,
            LocalMenuState provides menuState,
            LocalGlobalVisibility provides isHomeScreenVisible,
            LocalPlayerIsExpanded provides appState.playerBottomSheetState.isExpanded,
            LocalAppContentObscured provides isAppContentObscuredState,
        ) {
            ScreenBackground(
                isVisible = LocalGlobalVisibility.current && contentVisible && !LocalAppContentObscured.current.value,
                modifier = Modifier.fillMaxSize(),
            )
            if (contentMounted || !splashEnabled) {
                Row(
                    modifier = Modifier
                        .graphicsLayer {
                            val alphaValue = contentAlpha()
                            alpha = alphaValue
                            translationY = (1f - alphaValue) * SplashConfig.Reveal.RISE_DP.dp.toPx()
                            compositingStrategy = CompositingStrategy.ModulateAlpha
                        }
                        .pointerInput(contentVisible) {
                            if (!contentVisible) {
                                awaitPointerEventScope {
                                    while (true) awaitPointerEvent().changes.forEach { it.consume() }
                                }
                            }
                        },
                ) {
                    val scaffoldHazeState = rememberScaffoldHazeState(blurNavBar = appState.blurNavBar)
                    val barScrollVisibility = rememberBarScrollVisibility()

                    ScaffoldNavigationRailChrome(
                        appState = appState,
                        hazeState = scaffoldHazeState.effectiveHazeState,
                        disableAnimations = disableAnimations,
                        pureBlack = pureBlack,
                    )

                    Box(
                        modifier = Modifier.fillMaxSize().nestedScroll(barScrollVisibility.nestedScrollConnection),
                    ) {
                        ScaffoldChrome(
                            appState = appState,
                            navController = navController,
                            scaffoldHazeState = scaffoldHazeState,
                            pureBlack = pureBlack,
                            splashDone = splashDone,
                            disableAnimations = disableAnimations,
                        ) {
                            CompositionLocalProvider(LocalScaffoldHazeState provides scaffoldHazeState.effectiveHazeState) {
                                ScaffoldBody(
                                    navController = navController,
                                    appState = appState,
                                    scaffoldHazeState = scaffoldHazeState,
                                    updateChannel = updateChannel,
                                    playerExpansionFraction = playerExpansionFraction,
                                )
                            }
                        }

                        PlayerOverlayHost(
                            modifier = Modifier.fillMaxSize(),
                            navController = navController,
                            sheetState = appState.playerBottomSheetState,
                            shouldShowNav = appState.shouldShowNavigationBar,
                            isYearInMusic = appState.isYearInMusicScreen,
                            useRail = appState.useRail,
                            hazeState = scaffoldHazeState.effectiveHazeState,
                            blurRadius = appState.blurRadius,
                            pureBlack = pureBlack,
                            playerViewModel = playerViewModel,
                            blurNavBar = appState.blurNavBar,
                            homeViewModel = appState.homeViewModel,
                            systemBarController = systemBarController,
                            window = activity.window,
                            aodModeLaunchRequestCount = aodModeLaunchRequestCount,
                            onResetAodLaunchRequestCount = onResetAodLaunchRequestCount,
                            useDarkTheme = useDarkTheme,
                            shouldShowHomeShuffleButton = appState.shouldShowHomeShuffleButton,
                            navigationItems = appState.navigationItems,
                            navBackStackEntry = appState.navBackStackEntry,
                            handlePrimaryNavigationClick = appState.handlePrimaryNavigationClick,
                            onSearchItemDoubleClick = {
                                appState.searchState.onSearchSourceChange(SearchSource.ONLINE)
                                appState.searchState.openSearch()
                            },
                            disableAnimations = disableAnimations,
                            navVisibleHeight = appState.navVisibleHeight,
                            floatingToolbarBottomPadding = appState.floatingToolbarBottomPadding,
                            onExpansionFraction = onExpansionFraction,
                            scrollVisibilityFactor = barScrollVisibility.scrollVisibilityFactor,
                        )

                        GlobalDialogsHost(
                            navController = navController,
                            networkBannerState = appState.networkBannerState,
                            pendingBackupRestoreUri = pendingBackupRestoreUri,
                            onDismissBackupRestore = onClearPendingBackupRestoreUri,
                            splashDone = splashDone,
                            shouldShowTopBar = appState.shouldShowTopBar,
                            topInset = appState.topInset,
                            updateChannel = updateChannel,
                            coroutineScope = appState.coroutineScope,
                        )
                    }
                }
            }
            if (splashEnabled) {
                SplashOverlay(
                    isDark = useDarkTheme,
                    onBurstStart = onBurstStart,
                    onPrewarmStart = onPrewarmStart,
                    onDismiss = onSplashDismiss,
                )
            }
        }
    }
}
