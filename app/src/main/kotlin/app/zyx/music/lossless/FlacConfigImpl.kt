package app.zyx.music.lossless

import android.content.Context
import app.zyx.music.constants.EnableLosslessKey
import app.zyx.music.constants.EnableQobuzKey
import app.zyx.music.constants.QobuzAppIdKey
import app.zyx.music.constants.QobuzAppSecretKey
import app.zyx.music.constants.QobuzUserAuthTokenKey
import app.zyx.music.flaccore.FlacConfig
import app.zyx.music.utils.dataStore
import app.zyx.music.utils.getAsync

class FlacConfigImpl(private val context: Context) : FlacConfig {
    override suspend fun qbdlxEnabled(): Boolean {
        return context.dataStore.getAsync(EnableLosslessKey, true)
    }

    override suspend fun qobuzEnabled(): Boolean {
        return context.dataStore.getAsync(EnableQobuzKey, true)
    }

    override suspend fun qbdlxAppId(): String {
        return context.dataStore.getAsync(QobuzAppIdKey, "")
    }

    override suspend fun qbdlxAppSecret(): String {
        return context.dataStore.getAsync(QobuzAppSecretKey, "")
    }

    override suspend fun qbdlxTokenPool(): String {
        return context.dataStore.getAsync(QobuzUserAuthTokenKey, "")
    }
}
