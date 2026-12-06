/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.screens.settings.player

import androidx.compose.runtime.Immutable
import app.zyx.music.constants.AudioNormalizationKey
import app.zyx.music.constants.AudioQuality
import app.zyx.music.constants.AudioQualityKey
import app.zyx.music.constants.AutoSkipNextOnErrorKey
import app.zyx.music.constants.AutoStartOnBluetoothKey
import app.zyx.music.constants.AutomixEnabledKey
import app.zyx.music.constants.AutomixTransitionDuration
import app.zyx.music.constants.AutomixTransitionDurationKey
import app.zyx.music.constants.CrossfadeDurationKey
import app.zyx.music.constants.CrossfadeEnabledKey
import app.zyx.music.constants.CrossfadeGaplessKey
import app.zyx.music.constants.DownloadLocationUriKey
import app.zyx.music.constants.EnableLosslessKey
import app.zyx.music.constants.FlacDownloadQualityKey
import app.zyx.music.constants.FlacQuality
import app.zyx.music.constants.FlacStreamingQualityKey
import app.zyx.music.constants.LowDataModeKey
import app.zyx.music.constants.MemoryCacheToggleKey
import app.zyx.music.constants.PauseOnDeviceMuteKey
import app.zyx.music.constants.PlaybackSource
import app.zyx.music.constants.PlaybackSourceKey
import app.zyx.music.constants.QobuzAppIdKey
import app.zyx.music.constants.QobuzAppSecretKey
import app.zyx.music.constants.QobuzUserAuthTokenKey
import app.zyx.music.constants.SkipSilenceKey
import app.zyx.music.constants.StopMusicOnTaskClearKey
import app.zyx.music.constants.TransitionMode
import app.zyx.music.constants.WakelockKey

internal object PlayerContract {
    val PlaybackSource = PlaybackSourceKey
    val FlacStreamingQuality = FlacStreamingQualityKey
    val FlacDownloadQuality = FlacDownloadQualityKey
    val AudioQuality = AudioQualityKey
    val LowDataMode = LowDataModeKey
    val SkipSilence = SkipSilenceKey
    val AudioNormalization = AudioNormalizationKey
    val AutoSkipNextOnError = AutoSkipNextOnErrorKey
    val PauseOnDeviceMute = PauseOnDeviceMuteKey
    val AutoStartOnBluetooth = AutoStartOnBluetoothKey
    val StopMusicOnTaskClear = StopMusicOnTaskClearKey
    val Wakelock = WakelockKey
    val CrossfadeEnabled = CrossfadeEnabledKey
    val CrossfadeDuration = CrossfadeDurationKey
    val CrossfadeGapless = CrossfadeGaplessKey
    val AutomixEnabled = AutomixEnabledKey
    val AutomixTransitionDuration = AutomixTransitionDurationKey
    val EnableLossless = EnableLosslessKey
    val MemoryCacheToggle = MemoryCacheToggleKey
    val DownloadLocationUri = DownloadLocationUriKey
    val QobuzAppId = QobuzAppIdKey
    val QobuzAppSecret = QobuzAppSecretKey
    val QobuzUserAuthToken = QobuzUserAuthTokenKey
}

@Immutable
data class PlayerSettingsUiState(
    val playbackSource: PlaybackSource = PlaybackSource.YT_MUSIC,
    val flacStreamingQuality: FlacQuality = FlacQuality.CD,
    val flacDownloadQuality: FlacQuality = FlacQuality.HI_RES,
    val audioQuality: AudioQuality = AudioQuality.AUTO,
    val lowDataMode: Boolean = true,
    val skipSilence: Boolean = false,
    val audioNormalization: Boolean = true,
    val autoSkipNextOnError: Boolean = false,
    val pauseOnDeviceMute: Boolean = false,
    val autoStartOnBluetooth: Boolean = false,
    val stopMusicOnTaskClear: Boolean = false,
    val wakelockEnabled: Boolean = false,
    val crossfadeEnabled: Boolean = false,
    val crossfadeDurationSeconds: Float = 5f,
    val crossfadeGapless: Boolean = true,
    val automixEnabled: Boolean = false,
    val automixTransitionDuration: AutomixTransitionDuration = AutomixTransitionDuration.AUTO,
    val transitionMode: TransitionMode = TransitionMode.OFF,
    val memoryCacheToggle: Boolean = false,
    val downloadLocationUri: String = "",
    val flacFolderPath: String? = null,
    val qobuzAppId: String = "",
    val qobuzAppSecret: String = "",
    val qobuzUserAuthToken: String = "",
)

@Immutable
data class PlayerSettingsUiActions(
    val onNavigateUp: () -> Unit = {},
    val onNavigateHome: () -> Unit = {},
    val onPlaybackSourceChange: (PlaybackSource) -> Unit = {},
    val onEnableLosslessChange: (Boolean) -> Unit = {},
    val onFlacStreamingQualityChange: (FlacQuality) -> Unit = {},
    val onFlacDownloadQualityChange: (FlacQuality) -> Unit = {},
    val onAudioQualityChange: (AudioQuality) -> Unit = {},
    val onLowDataModeChange: (Boolean) -> Unit = {},
    val onSkipSilenceChange: (Boolean) -> Unit = {},
    val onAudioNormalizationChange: (Boolean) -> Unit = {},
    val onAutoSkipNextOnErrorChange: (Boolean) -> Unit = {},
    val onPauseOnDeviceMuteChange: (Boolean) -> Unit = {},
    val onAutoStartOnBluetoothChange: (Boolean) -> Unit = {},
    val onStopMusicOnTaskClearChange: (Boolean) -> Unit = {},
    val onWakelockChange: (Boolean) -> Unit = {},
    val onCrossfadeEnabledChange: (Boolean) -> Unit = {},
    val onCrossfadeDurationSecondsChange: (Float) -> Unit = {},
    val onCrossfadeGaplessChange: (Boolean) -> Unit = {},
    val onAutomixEnabledChange: (Boolean) -> Unit = {},
    val onAutomixTransitionDurationChange: (AutomixTransitionDuration) -> Unit = {},
    val onMemoryCacheToggleChange: (Boolean) -> Unit = {},
    val onSelectFlacDownloadFolder: () -> Unit = {},
    val onQobuzAppIdChange: (String) -> Unit = {},
    val onQobuzAppSecretChange: (String) -> Unit = {},
    val onQobuzUserAuthTokenChange: (String) -> Unit = {},
    val onEqualizerClick: () -> Unit = {},
    val onAudioQualitySourcesClick: () -> Unit = {},
    val onTransitionsClick: () -> Unit = {},
)

typealias PlayerSettingsActions = PlayerSettingsUiActions
