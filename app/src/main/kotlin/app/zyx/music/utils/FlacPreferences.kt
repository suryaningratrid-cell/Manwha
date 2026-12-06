/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.utils

import androidx.compose.runtime.Composable
import app.zyx.music.constants.EnableLosslessKey
import app.zyx.music.constants.EnableQobuzKey
import app.zyx.music.constants.PlaybackSource
import app.zyx.music.constants.PlaybackSourceKey
import app.zyx.music.constants.QobuzAppIdKey
import app.zyx.music.constants.QobuzAppSecretKey
import app.zyx.music.constants.QobuzUserAuthTokenKey

@Composable
fun rememberCanDownloadFlac(): Boolean {
    val (enableLossless) = rememberPreference(EnableLosslessKey, false)
    val (playbackSource) = rememberEnumPreference(PlaybackSourceKey, PlaybackSource.YT_MUSIC)
    val (enableQobuz) = rememberPreference(EnableQobuzKey, true)
    val (qobuzAppId) = rememberPreference(QobuzAppIdKey, "")
    val (qobuzAppSecret) = rememberPreference(QobuzAppSecretKey, "")
    val (qobuzUserAuthToken) = rememberPreference(QobuzUserAuthTokenKey, "")

    return (enableLossless || playbackSource == PlaybackSource.FLAC) &&
        enableQobuz &&
        qobuzAppId.isNotBlank() &&
        qobuzAppSecret.isNotBlank() &&
        qobuzUserAuthToken.isNotBlank()
}
