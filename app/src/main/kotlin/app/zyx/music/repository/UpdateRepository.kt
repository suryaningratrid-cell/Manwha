package app.zyx.music.domain.repository

import app.zyx.music.constants.UpdateChannel
import app.zyx.music.models.AppUpdateInfo
import kotlinx.coroutines.flow.Flow

interface UpdateRepository {
    fun checkForUpdates(channel: UpdateChannel): Flow<AppUpdateInfo?>
    fun forceCheckForUpdates(channel: UpdateChannel): Flow<AppUpdateInfo?>
}