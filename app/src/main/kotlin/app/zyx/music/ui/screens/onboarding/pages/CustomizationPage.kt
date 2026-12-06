/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.screens.onboarding.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavHostController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.zyx.music.App.Companion.forgetAccount
import app.zyx.music.R
import app.zyx.music.constants.HomeBackgroundStyle
import app.zyx.music.constants.PlaybackSource
import app.zyx.music.onboarding.OnboardingUiState
import app.zyx.music.spotify.SpotifyAccountViewModel
import app.zyx.music.ui.screens.login.LoginScreen
import app.zyx.music.ui.screens.onboarding.components.ExpressivePageHeader
import app.zyx.music.ui.screens.onboarding.components.OnboardingContentMaxWidth
import app.zyx.music.ui.screens.settings.DarkMode
import app.zyx.music.ui.screens.settings.SpotifyLoginSheet
import app.zyx.music.ui.screens.settings.account.component.ExpressiveSegmentedRow
import app.zyx.music.ui.screens.settings.account.header.ProfileIdentityCard
import app.zyx.music.ui.screens.settings.account.providers.TokenEditorDialog
import app.zyx.music.ui.screens.settings.player.FlacTokenInputs
import app.zyx.music.utils.PreferenceStore
import app.zyx.music.utils.SavedAccount
import app.zyx.music.utils.dataStore
import app.zyx.music.utils.encodeSavedAccounts
import app.zyx.music.utils.putLegacyPoToken
import java.util.UUID

@Composable
internal fun CustomizationPage(
    uiState: OnboardingUiState,
    pageIndex: Int,
) {
    val page = uiState.pages[pageIndex]
    val context = LocalContext.current

    val accountSettingsViewModel: app.zyx.music.ui.screens.settings.account.AccountSettingsViewModel = hiltViewModel()
    val accountUiState by accountSettingsViewModel.uiState.collectAsStateWithLifecycle()

    val spotifyAccountViewModel: SpotifyAccountViewModel = hiltViewModel()
    val spotifyState by spotifyAccountViewModel.uiState.collectAsStateWithLifecycle()

    val homeViewModel: app.zyx.music.home.HomeViewModel = hiltViewModel()
    val accountNameFromViewModel by homeViewModel.accountName.collectAsStateWithLifecycle()
    val accountImageUrl by homeViewModel.accountImageUrl.collectAsStateWithLifecycle()
    val accountChannelsState by homeViewModel.accountChannelsState.collectAsStateWithLifecycle()

    val (accountNamePref, onAccountNameChange) = app.zyx.music.utils.rememberPreference(app.zyx.music.constants.AccountNameKey, "")
    val (accountEmail, onAccountEmailChange) = app.zyx.music.utils.rememberPreference(app.zyx.music.constants.AccountEmailKey, "")
    val (accountChannelHandle, onAccountChannelHandleChange) = app.zyx.music.utils.rememberPreference(app.zyx.music.constants.AccountChannelHandleKey, "")
    val (innerTubeCookie, onInnerTubeCookieChange) = app.zyx.music.utils.rememberPreference(app.zyx.music.constants.InnerTubeCookieKey, "")
    val (visitorData, onVisitorDataChange) = app.zyx.music.utils.rememberPreference(app.zyx.music.constants.VisitorDataKey, "")
    val (dataSyncId, onDataSyncIdChange) = app.zyx.music.utils.rememberPreference(app.zyx.music.constants.DataSyncIdKey, "")
    val (savedAccountsJson, onSavedAccountsJsonChange) = app.zyx.music.utils.rememberPreference(app.zyx.music.constants.SavedAccountsKey, "")

    val savedAccounts = remember(savedAccountsJson) {
        app.zyx.music.utils.SavedAccountCollection(app.zyx.music.utils.decodeSavedAccounts(savedAccountsJson))
    }

    val isLoggedIn = remember(innerTubeCookie) {
        app.zyx.music.innertube.utils.hasYouTubeLoginCookie(innerTubeCookie)
    }

    val displayName = when {
        accountNameFromViewModel.isNotBlank() -> accountNameFromViewModel
        accountNamePref.isNotBlank() -> accountNamePref
        isLoggedIn -> stringResource(R.string.account)
        else -> stringResource(R.string.login)
    }

    val (darkMode, onDarkModeChange) = app.zyx.music.utils.rememberEnumPreference<DarkMode>(app.zyx.music.constants.DarkModeKey, defaultValue = DarkMode.AUTO)
    val (homeBackgroundStyle, onHomeBackgroundStyleChange) = app.zyx.music.utils.rememberEnumPreference<HomeBackgroundStyle>(app.zyx.music.constants.HomeBackgroundStyleKey, defaultValue = HomeBackgroundStyle.TONAL)

    val (useSpotifyHome, onUseSpotifyHomeChange) = app.zyx.music.utils.rememberPreference(app.zyx.music.constants.UseSpotifyHomeKey, false)

    val (playbackSource, onPlaybackSourceChange) = app.zyx.music.utils.rememberEnumPreference<PlaybackSource>(
        app.zyx.music.constants.PlaybackSourceKey,
        defaultValue = PlaybackSource.YT_MUSIC,
    )
    val (enableLossless, onEnableLosslessChange) = app.zyx.music.utils.rememberPreference(app.zyx.music.constants.EnableLosslessKey, defaultValue = false)

    val (qobuzAppId, onQobuzAppIdChange) = app.zyx.music.utils.rememberPreference(app.zyx.music.constants.QobuzAppIdKey, "")
    val (qobuzAppSecret, onQobuzAppSecretChange) = app.zyx.music.utils.rememberPreference(app.zyx.music.constants.QobuzAppSecretKey, "")
    val (qobuzUserAuthToken, onQobuzUserAuthTokenChange) = app.zyx.music.utils.rememberPreference(app.zyx.music.constants.QobuzUserAuthTokenKey, "")

    var showTokenEditor by remember { mutableStateOf(false) }
    var showSpotifyLogin by remember { mutableStateOf(false) }
    var showWebViewLogin by remember { mutableStateOf(false) }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            showWebViewLogin = false
        }
    }

    val onLegacyPoTokenChange: (String) -> Unit = { value ->
        PreferenceStore.launchEdit(context.dataStore) {
            putLegacyPoToken(value)
        }
    }

    val saveCurrentAccount: () -> Unit = {
        val existing = app.zyx.music.utils.decodeSavedAccounts(savedAccountsJson)
        if (isLoggedIn && existing.none { it.innerTubeCookie == innerTubeCookie }) {
            val newAccount =
                SavedAccount(
                    id = UUID.randomUUID().toString(),
                    name = if (accountNameFromViewModel.isNotBlank()) accountNameFromViewModel else accountNamePref,
                    email = accountEmail,
                    channelHandle = accountChannelHandle,
                    innerTubeCookie = innerTubeCookie,
                    visitorData = visitorData,
                    dataSyncId = dataSyncId,
                    ytmSync = true,
                    selectedYtmPlaylists = "",
                )
            onSavedAccountsJsonChange(encodeSavedAccounts(existing + newAccount))
        }
    }

    val lazyListState = rememberLazyListState()

    LaunchedEffect(playbackSource) {
        if (playbackSource == PlaybackSource.FLAC) {
            lazyListState.animateScrollToItem(2)
        }
    }

    LazyColumn(
        state = lazyListState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = page.id.name, contentType = "header") {
            Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                ExpressivePageHeader(
                    iconResId = page.iconResId,
                    titleResId = page.titleResId,
                    subtitleResId = page.subtitleResId,
                )
            }
        }

        item(contentType = "customizationGroup") {
            app.zyx.music.ui.component.PreferenceGroup(
                modifier = Modifier.widthIn(max = OnboardingContentMaxWidth).fillMaxWidth()
            ) {
                item {
                    ProfileIdentityCard(
                        isLoggedIn = isLoggedIn,
                        accountName = displayName,
                        accountEmail = accountEmail,
                        accountHandle = accountChannelHandle,
                        accountImageUrl = accountImageUrl,
                        savedAccounts = savedAccounts,
                        activeInnerTubeCookie = innerTubeCookie,
                        activeDataSyncId = dataSyncId,
                        accountChannelsState = accountChannelsState,
                        extractedColorHex = accountUiState.extractedColorHex,
                        onAvatarPixelsReady = accountSettingsViewModel::processAvatarPixels,
                        onPrimaryAction = {
                            if (!isLoggedIn) {
                                showWebViewLogin = true
                            }
                        },
                        onSecondaryAction = {
                            if (isLoggedIn) {
                                onInnerTubeCookieChange("")
                                forgetAccount(context, clearWebAuthSession = true)
                            } else {
                                showTokenEditor = true
                            }
                        },
                        onSaveAccount = saveCurrentAccount,
                        onSwitchAccount = { account ->
                            homeViewModel.switchToAccount(
                                account = account,
                                forceSyncOnSwitch = false,
                            )
                        },
                        onSwitchAccountChannel = { channel ->
                            homeViewModel.switchToAccountChannel(
                                channel = channel,
                                forceSyncOnSwitch = false,
                            )
                        },
                        onRemoveAccount = { account ->
                            val existing = app.zyx.music.utils.decodeSavedAccounts(savedAccountsJson)
                            onSavedAccountsJsonChange(encodeSavedAccounts(existing.filter { it.id != account.id }))
                        },
                        onAddAnotherAccount = {
                            showWebViewLogin = true
                        },
                    )
                }

                item {
                    ExpressiveSegmentedRow(
                        icon = painterResource(if (useSpotifyHome) R.drawable.spotify_icon else R.drawable.yt_music_icon),
                        title = stringResource(R.string.home_screen_provider),
                        subtitle = stringResource(R.string.home_screen_provider_desc),
                        selectedValue = useSpotifyHome,
                        onValueSelected = { isSpotify ->
                            if (isSpotify && !spotifyState.isAuthenticated) {
                                showSpotifyLogin = true
                            } else {
                                onUseSpotifyHomeChange(isSpotify)
                            }
                        },
                    )
                }

                item {
                    app.zyx.music.ui.screens.settings.DarkModeSelector(
                        darkMode = darkMode,
                        onDarkModeChange = onDarkModeChange
                    )
                }

                item {
                    app.zyx.music.ui.screens.settings.HomeBackgroundSelector(
                        homeBackgroundStyle = homeBackgroundStyle,
                        onHomeBackgroundStyleChange = onHomeBackgroundStyleChange
                    )
                }

                item {
                    app.zyx.music.ui.screens.settings.player.PlaybackSourceSelector(
                        playbackSource = playbackSource,
                        onPlaybackSourceChange = onPlaybackSourceChange,
                        onEnableLosslessChange = onEnableLosslessChange
                    )
                }
            }
        }

        if (playbackSource == PlaybackSource.FLAC) {
            item(contentType = "flacTokens") {
                app.zyx.music.ui.component.PreferenceGroup(
                    modifier = Modifier.widthIn(max = OnboardingContentMaxWidth).fillMaxWidth()
                ) {
                    FlacTokenInputs(
                        qobuzAppId = qobuzAppId,
                        onQobuzAppIdChange = onQobuzAppIdChange,
                        qobuzAppSecret = qobuzAppSecret,
                        onQobuzAppSecretChange = onQobuzAppSecretChange,
                        qobuzUserAuthToken = qobuzUserAuthToken,
                        onQobuzUserAuthTokenChange = onQobuzUserAuthTokenChange,
                    )
                }
            }
        }
    }

    if (showTokenEditor) {
        TokenEditorDialog(
            innerTubeCookie = innerTubeCookie,
            visitorData = visitorData,
            dataSyncId = dataSyncId,
            accountNamePref = accountNamePref,
            accountEmail = accountEmail,
            accountChannelHandle = accountChannelHandle,
            onInnerTubeCookieChange = onInnerTubeCookieChange,
            onPoTokenChange = onLegacyPoTokenChange,
            onVisitorDataChange = onVisitorDataChange,
            onDataSyncIdChange = onDataSyncIdChange,
            onAccountNameChange = onAccountNameChange,
            onAccountEmailChange = onAccountEmailChange,
            onAccountChannelHandleChange = onAccountChannelHandleChange,
            onDismiss = { showTokenEditor = false },
        )
    }

    if (showSpotifyLogin) {
        SpotifyLoginSheet(
            onDismiss = { showSpotifyLogin = false },
            onCookiesCaptured = { spDc, spKey ->
                spotifyAccountViewModel.connectWithCookies(spDc = spDc, spKey = spKey)
                onUseSpotifyHomeChange(true)
                showSpotifyLogin = false
            },
        )
    }

    if (showWebViewLogin) {
        Dialog(
            onDismissRequest = { showWebViewLogin = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
        ) {
            val loginNavController = remember(context) {
                object : NavHostController(context) {
                    override fun navigateUp(): Boolean {
                        showWebViewLogin = false
                        return true
                    }
                    override fun popBackStack(): Boolean {
                        showWebViewLogin = false
                        return true
                    }
                }.apply {
                    navigatorProvider.addNavigator(androidx.navigation.compose.ComposeNavigator())
                    navigatorProvider.addNavigator(androidx.navigation.compose.DialogNavigator())
                }
            }
            LoginScreen(
                navController = loginNavController,
            )
        }
    }
}
