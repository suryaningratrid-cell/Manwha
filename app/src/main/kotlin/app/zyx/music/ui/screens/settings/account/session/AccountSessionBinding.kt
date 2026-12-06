/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.screens.settings.account.session

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import app.zyx.music.constants.AccountChannelHandleKey
import app.zyx.music.constants.AccountEmailKey
import app.zyx.music.constants.AccountNameKey
import app.zyx.music.constants.DataSyncIdKey
import app.zyx.music.constants.ForceSyncOnAccountSwitchKey
import app.zyx.music.constants.HideYtmLikedSongsKey
import app.zyx.music.constants.InnerTubeCookieKey
import app.zyx.music.constants.SavedAccountsKey
import app.zyx.music.constants.SelectedYtmPlaylistsKey
import app.zyx.music.constants.ShowSpotifyPlaylistsKey
import app.zyx.music.constants.SpotifySyncLikesKey
import app.zyx.music.constants.UseLoginForBrowse
import app.zyx.music.constants.UseSpotifyHomeKey
import app.zyx.music.constants.VisitorDataKey
import app.zyx.music.constants.YtmSyncKey
import app.zyx.music.innertube.YouTube
import app.zyx.music.innertube.utils.hasYouTubeLoginCookie
import app.zyx.music.utils.PreferenceStore
import app.zyx.music.utils.SavedAccountCollection
import app.zyx.music.utils.dataStore
import app.zyx.music.utils.decodeSavedAccounts
import app.zyx.music.utils.putLegacyPoToken
import app.zyx.music.utils.rememberPreference

internal class AccountSessionData(
    val accountNamePref: String,
    val onAccountNameChange: (String) -> Unit,
    val accountEmail: String,
    val onAccountEmailChange: (String) -> Unit,
    val accountChannelHandle: String,
    val onAccountChannelHandleChange: (String) -> Unit,
    val innerTubeCookie: String,
    val onInnerTubeCookieChange: (String) -> Unit,
    val visitorData: String,
    val onVisitorDataChange: (String) -> Unit,
    val dataSyncId: String,
    val onDataSyncIdChange: (String) -> Unit,
    val useLoginForBrowse: Boolean,
    val onUseLoginForBrowseChange: (Boolean) -> Unit,
    val ytmSync: Boolean,
    val onYtmSyncChange: (Boolean) -> Unit,
    val forceSyncOnAccountSwitch: Boolean,
    val onForceSyncOnAccountSwitchChange: (Boolean) -> Unit,
    val selectedYtmPlaylists: String,
    val savedAccountsJson: String,
    val onSavedAccountsJsonChange: (String) -> Unit,
    val savedAccounts: SavedAccountCollection,
    val onLegacyPoTokenChange: (String) -> Unit,
    val isLoggedIn: Boolean,
    val showSpotifyPlaylists: Boolean,
    val onShowSpotifyPlaylistsChange: (Boolean) -> Unit,
    val useSpotifyHome: Boolean,
    val onUseSpotifyHomeChange: (Boolean) -> Unit,
    val spotifySyncLikes: Boolean,
    val onSpotifySyncLikesChange: (Boolean) -> Unit,
    val hideYtmLikedSongs: Boolean,
    val onHideYtmLikedSongsChange: (Boolean) -> Unit,
)

@Composable
internal fun rememberAccountSessionBinding(context: Context): AccountSessionData {
    val (accountNamePref, onAccountNameChange) = rememberPreference(AccountNameKey, "")
    val (accountEmail, onAccountEmailChange) = rememberPreference(AccountEmailKey, "")
    val (accountChannelHandle, onAccountChannelHandleChange) = rememberPreference(AccountChannelHandleKey, "")
    val (innerTubeCookie, onInnerTubeCookieChange) = rememberPreference(InnerTubeCookieKey, "")
    val (visitorData, onVisitorDataChange) = rememberPreference(VisitorDataKey, "")
    val (dataSyncId, onDataSyncIdChange) = rememberPreference(DataSyncIdKey, "")
    val (useLoginForBrowse, onUseLoginForBrowseChange) = rememberPreference(UseLoginForBrowse, true)
    val (ytmSync, onYtmSyncChange) = rememberPreference(YtmSyncKey, true)
    val (forceSyncOnAccountSwitch, onForceSyncOnAccountSwitchChange) =
        rememberPreference(ForceSyncOnAccountSwitchKey, false)
    val (selectedYtmPlaylists, _) = rememberPreference(SelectedYtmPlaylistsKey, "")
    val (savedAccountsJson, onSavedAccountsJsonChange) = rememberPreference(SavedAccountsKey, "")
    val savedAccounts =
        remember(savedAccountsJson) {
            SavedAccountCollection(decodeSavedAccounts(savedAccountsJson))
        }

    val onLegacyPoTokenChange: (String) -> Unit = { value ->
        PreferenceStore.launchEdit(context.dataStore) { putLegacyPoToken(value) }
    }

    val isLoggedIn = remember(innerTubeCookie) { hasYouTubeLoginCookie(innerTubeCookie) }

    LaunchedEffect(useLoginForBrowse) {
        YouTube.useLoginForBrowse = useLoginForBrowse
    }

    val (showSpotifyPlaylists, onShowSpotifyPlaylistsChange) = rememberPreference(ShowSpotifyPlaylistsKey, true)
    val (useSpotifyHome, onUseSpotifyHomeChange) = rememberPreference(UseSpotifyHomeKey, false)
    val (spotifySyncLikes, onSpotifySyncLikesChange) = rememberPreference(SpotifySyncLikesKey, false)
    val (hideYtmLikedSongs, onHideYtmLikedSongsChange) = rememberPreference(HideYtmLikedSongsKey, false)

    return AccountSessionData(
        accountNamePref = accountNamePref,
        onAccountNameChange = onAccountNameChange,
        accountEmail = accountEmail,
        onAccountEmailChange = onAccountEmailChange,
        accountChannelHandle = accountChannelHandle,
        onAccountChannelHandleChange = onAccountChannelHandleChange,
        innerTubeCookie = innerTubeCookie,
        onInnerTubeCookieChange = onInnerTubeCookieChange,
        visitorData = visitorData,
        onVisitorDataChange = onVisitorDataChange,
        dataSyncId = dataSyncId,
        onDataSyncIdChange = onDataSyncIdChange,
        useLoginForBrowse = useLoginForBrowse,
        onUseLoginForBrowseChange = onUseLoginForBrowseChange,
        ytmSync = ytmSync,
        onYtmSyncChange = onYtmSyncChange,
        forceSyncOnAccountSwitch = forceSyncOnAccountSwitch,
        onForceSyncOnAccountSwitchChange = onForceSyncOnAccountSwitchChange,
        selectedYtmPlaylists = selectedYtmPlaylists,
        savedAccountsJson = savedAccountsJson,
        onSavedAccountsJsonChange = onSavedAccountsJsonChange,
        savedAccounts = savedAccounts,
        onLegacyPoTokenChange = onLegacyPoTokenChange,
        isLoggedIn = isLoggedIn,
        showSpotifyPlaylists = showSpotifyPlaylists,
        onShowSpotifyPlaylistsChange = onShowSpotifyPlaylistsChange,
        useSpotifyHome = useSpotifyHome,
        onUseSpotifyHomeChange = onUseSpotifyHomeChange,
        spotifySyncLikes = spotifySyncLikes,
        onSpotifySyncLikesChange = onSpotifySyncLikesChange,
        hideYtmLikedSongs = hideYtmLikedSongs,
        onHideYtmLikedSongsChange = onHideYtmLikedSongsChange,
    )
}
