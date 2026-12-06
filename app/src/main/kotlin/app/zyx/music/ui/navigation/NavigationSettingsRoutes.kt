/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.navigation

import android.net.Uri
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import app.zyx.music.constants.UpdateChannel
import app.zyx.music.defaultUpdateChannel
import app.zyx.music.ui.screens.audiolab.AudioFxScreen
import app.zyx.music.ui.screens.audiolab.AudioLabEqualizerScreen
import app.zyx.music.ui.screens.audiolab.AudioLabScreen
import app.zyx.music.ui.screens.audiolab.AudioPassScreen
import app.zyx.music.ui.screens.audiolab.quality.AudioQualitySourcesScreen
import app.zyx.music.ui.screens.audiolab.stage.StageScreen
import app.zyx.music.ui.screens.audiolab.transitions.TransitionsScreen
import app.zyx.music.ui.screens.login.LOGIN_ROUTE
import app.zyx.music.ui.screens.login.LOGIN_URL_ARGUMENT
import app.zyx.music.ui.screens.login.LoginScreen
import app.zyx.music.ui.screens.settings.AboutScreen
import app.zyx.music.ui.screens.settings.AccountSettings
import app.zyx.music.ui.screens.settings.AiIntegrationSettings
import app.zyx.music.ui.screens.settings.AppearanceContract
import app.zyx.music.ui.screens.settings.AppearanceSettings
import app.zyx.music.ui.screens.settings.BackupAndRestore
import app.zyx.music.ui.screens.settings.ChangelogScreen
import app.zyx.music.ui.screens.settings.ContentSettings
import app.zyx.music.ui.screens.settings.DebugSettings
import app.zyx.music.ui.screens.settings.DiscordSettings
import app.zyx.music.ui.screens.settings.graphics.GraphicsContract
import app.zyx.music.ui.screens.settings.graphics.GraphicsSettings
import app.zyx.music.ui.screens.settings.HiddenPlaylistsScreen
import app.zyx.music.ui.screens.settings.IconScreen
import app.zyx.music.ui.screens.settings.IntegrationScreen
import app.zyx.music.ui.screens.settings.InternetSettings
import app.zyx.music.ui.screens.settings.LastFMSettings
import app.zyx.music.ui.screens.settings.LyricsSettings
import app.zyx.music.ui.screens.settings.MusicTogetherScreen
import app.zyx.music.ui.screens.settings.PalettePickerScreen
import app.zyx.music.ui.screens.settings.player.PlayerSettings
import app.zyx.music.ui.screens.settings.PoTokenScreen
import app.zyx.music.ui.screens.settings.PrivacySettings
import app.zyx.music.ui.screens.settings.StorageSettings
import app.zyx.music.ui.screens.settings.ThemeCreatorScreen
import app.zyx.music.ui.state.UpdateState

internal fun NavGraphBuilder.settingsNavigationRoutes(
    navController: NavHostController,
    updateState: UpdateState,
) {
    composable("settings/account") {
        AccountSettings(navController, updateState)
    }
    composable("settings/hidden_playlists") {
        HiddenPlaylistsScreen(navController)
    }
    composable("settings/appearance") {
        AppearanceSettings(navController)
    }
    composable(GraphicsContract.GRAPHICS_SETTINGS_ROUTE) {
        GraphicsSettings(navController)
    }
    composable(AppearanceContract.CANVAS_ROUTE) {
        app.zyx.music.ui.screens.settings.canvas.CanvasSettings(navController)
    }
    composable("settings/appearance/icon") {
        IconScreen(navController)
    }
    composable("settings/appearance/palette_picker") {
        PalettePickerScreen(navController)
    }
    composable("settings/appearance/theme_creator") {
        ThemeCreatorScreen(navController)
    }
    composable("settings/content") {
        ContentSettings(navController)
    }
    composable("settings/player") {
        PlayerSettings(navController)
    }
    composable("settings/audio_lab") {
        AudioLabScreen(navController = navController)
    }
    composable("settings/audio_lab/equalizer") {
        AudioLabEqualizerScreen(navController = navController)
    }
    composable("settings/audio_lab/fx") {
        AudioFxScreen(navController = navController)
    }
    composable("settings/audio_lab/stage") {
        StageScreen(navController = navController)
    }
    composable("settings/audio_lab/quality") {
        AudioQualitySourcesScreen(navController = navController)
    }
    composable("settings/audio_lab/pass") {
        AudioPassScreen(navController = navController)
    }
    composable("settings/audio_lab/transitions") {
        TransitionsScreen(navController = navController)
    }
    composable("settings/lyrics") {
        LyricsSettings(navController)
    }
    composable("settings/internet") {
        InternetSettings(navController)
    }
    composable("settings/storage") {
        StorageSettings(navController)
    }
    composable("settings/privacy") {
        PrivacySettings(navController)
    }
    composable("settings/backup_restore") {
        BackupAndRestore(navController)
    }
    composable("settings/discord") {
        DiscordSettings(navController)
    }
    composable("settings/integration") {
        IntegrationScreen(navController)
    }
    composable("settings/ai_integration") {
        AiIntegrationSettings(navController)
    }
    composable("settings/music_together") {
        MusicTogetherScreen(navController)
    }
    composable("settings/lastfm") {
        LastFMSettings(navController)
    }
    composable("settings/discord/experimental") {
        app.zyx.music.ui.screens.settings
            .DiscordExperimental(navController)
    }
    composable("settings/misc") {
        DebugSettings(navController)
    }
    composable(
        route = "settings/changelog?channel={channel}",
        arguments =
            listOf(
                navArgument("channel") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) { backStackEntry ->
        val channelName = backStackEntry.arguments?.getString("channel")
        val channel =
            channelName?.let {
                runCatching { UpdateChannel.valueOf(it) }.getOrNull()
            } ?: defaultUpdateChannel
        ChangelogScreen(navController, channel = channel)
    }
    composable("settings/about") {
        AboutScreen(navController)
    }
    composable("settings/po_token") {
        PoTokenScreen(navController)
    }
    composable(
        route = "$LOGIN_ROUTE?$LOGIN_URL_ARGUMENT={$LOGIN_URL_ARGUMENT}",
        arguments =
            listOf(
                navArgument(LOGIN_URL_ARGUMENT) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) { backStackEntry ->
        LoginScreen(
            navController,
            startUrl = backStackEntry.arguments?.getString(LOGIN_URL_ARGUMENT)?.let(Uri::decode),
        )
    }
}
