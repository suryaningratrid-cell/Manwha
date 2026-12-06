package app.zyx.music.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import app.zyx.music.constants.AccountChannelHandleKey
import app.zyx.music.constants.AccountEmailKey
import app.zyx.music.constants.AccountNameKey
import app.zyx.music.constants.DataSyncIdKey
import app.zyx.music.constants.InnerTubeCookieKey
import app.zyx.music.constants.SavedAccountsKey
import app.zyx.music.innertube.utils.hasYouTubeLoginCookie
import app.zyx.music.utils.PreferenceStore
import app.zyx.music.utils.SavedAccountCollection
import app.zyx.music.utils.clearPlaybackAuthSession
import app.zyx.music.utils.dataStore
import app.zyx.music.utils.decodeSavedAccounts
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : AccountRepository {
    private val dataStore: DataStore<Preferences> = context.dataStore

    override fun getAccountInfo(): Flow<UserAccountInfo> {
        return dataStore.data.map { preferences ->
            val cookie = preferences[InnerTubeCookieKey].orEmpty()
            val isLoggedIn = hasYouTubeLoginCookie(cookie)
            val savedJson = preferences[SavedAccountsKey].orEmpty()
            val savedAccounts = SavedAccountCollection(decodeSavedAccounts(savedJson))

            UserAccountInfo(
                name = preferences[AccountNameKey].orEmpty(),
                email = preferences[AccountEmailKey].orEmpty(),
                handle = preferences[AccountChannelHandleKey].orEmpty(),
                avatarUrl = null,
                savedAccounts = savedAccounts,
                activeInnerTubeCookie = cookie,
                activeDataSyncId = preferences[DataSyncIdKey].orEmpty(),
                isLoggedIn = isLoggedIn
            )
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            PreferenceStore.launchEdit(context.dataStore) {
                clearPlaybackAuthSession(clearAccountIdentity = true)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
