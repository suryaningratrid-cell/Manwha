/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.spotify.library

import android.content.Context
import androidx.datastore.preferences.core.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import app.zyx.music.R
import app.zyx.music.constants.SpotifyAccessTokenExpiresAtKey
import app.zyx.music.constants.SpotifyAccessTokenKey
import app.zyx.music.constants.SpotifyAccountAvatarUrlKey
import app.zyx.music.constants.SpotifyAccountNameKey
import app.zyx.music.constants.SpotifyLibraryPlaylistsCacheKey
import app.zyx.music.constants.SpotifyLikedSongsCacheKey
import app.zyx.music.constants.SpotifySpDcKey
import app.zyx.music.constants.SpotifySpKeyKey
import app.zyx.music.spotify.Spotify
import app.zyx.music.spotify.SpotifyAccountSession
import app.zyx.music.spotify.SpotifyAuth
import app.zyx.music.spotify.SpotifyProfileCache
import app.zyx.music.utils.clearWebAuthSession
import app.zyx.music.utils.dataStore
import app.zyx.music.utils.reportException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpotifySessionRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val profileCache: SpotifyProfileCache,
    ) {
        private val tokenMutex = Mutex()

        suspend fun restoreSession(): SpotifyAccountSession =
            withContext(Dispatchers.IO) {
                val prefs = context.dataStore.data.first()
                val token = prefs[SpotifyAccessTokenKey].orEmpty()
                val expiresAt = prefs[SpotifyAccessTokenExpiresAtKey] ?: 0L

                if (token.isNotBlank() && expiresAt > System.currentTimeMillis() + TOKEN_EXPIRY_GRACE_MS) {
                    Spotify.accessToken = token
                    refreshProfile()
                    val updated = context.dataStore.data.first()
                    return@withContext SpotifyAccountSession(
                        isAuthenticated = true,
                        accountName = updated[SpotifyAccountNameKey].orEmpty(),
                        accountAvatarUrl = updated[SpotifyAccountAvatarUrlKey],
                    )
                }

                val spDc = prefs[SpotifySpDcKey].orEmpty()
                if (spDc.isBlank()) return@withContext SpotifyAccountSession()

                refreshAccessToken(spDc = spDc, spKey = prefs[SpotifySpKeyKey].orEmpty())
                    .fold(
                        onSuccess = {
                            val refreshed = context.dataStore.data.first()
                            SpotifyAccountSession(
                                isAuthenticated = true,
                                accountName = refreshed[SpotifyAccountNameKey].orEmpty(),
                                accountAvatarUrl = refreshed[SpotifyAccountAvatarUrlKey],
                            )
                        },
                        onFailure = {
                            if (it is CancellationException) throw it
                            reportException(it)
                            SpotifyAccountSession()
                        },
                    )
            }

        suspend fun connectWithCookies(
            spDc: String,
            spKey: String,
        ): SpotifyAccountSession =
            withContext(Dispatchers.IO) {
                profileCache.clearCache()
                context.dataStore.edit { prefs ->
                    prefs[SpotifySpDcKey] = spDc
                    prefs.remove(SpotifyLibraryPlaylistsCacheKey)
                    prefs.remove(SpotifyLikedSongsCacheKey)
                    if (spKey.isNotBlank()) {
                        prefs[SpotifySpKeyKey] = spKey
                    } else {
                        prefs.remove(SpotifySpKeyKey)
                    }
                }
                refreshAccessToken(spDc = spDc, spKey = spKey).getOrThrow()
                val prefs = context.dataStore.data.first()
                SpotifyAccountSession(
                    isAuthenticated = true,
                    accountName = prefs[SpotifyAccountNameKey].orEmpty(),
                    accountAvatarUrl = prefs[SpotifyAccountAvatarUrlKey],
                )
            }

        suspend fun logout() {
            withContext(Dispatchers.IO) {
                profileCache.clearCache()
                context.dataStore.edit { prefs ->
                    prefs.remove(SpotifySpDcKey)
                    prefs.remove(SpotifySpKeyKey)
                    prefs.remove(SpotifyAccessTokenKey)
                    prefs.remove(SpotifyAccessTokenExpiresAtKey)
                    prefs.remove(SpotifyAccountNameKey)
                    prefs.remove(SpotifyAccountAvatarUrlKey)
                    prefs.remove(SpotifyLibraryPlaylistsCacheKey)
                    prefs.remove(SpotifyLikedSongsCacheKey)
                }
                Spotify.accessToken = null
                runCatching { clearWebAuthSession(context) }
                    .onFailure(::reportException)
            }
        }

        internal suspend fun ensureAuthenticated() {
            val prefs = context.dataStore.data.first()
            val token = prefs[SpotifyAccessTokenKey].orEmpty()
            val expiresAt = prefs[SpotifyAccessTokenExpiresAtKey] ?: 0L
            if (token.isNotBlank() && expiresAt > System.currentTimeMillis() + TOKEN_EXPIRY_GRACE_MS) {
                Spotify.accessToken = token
                return
            }

            val spDc = prefs[SpotifySpDcKey].orEmpty()
            if (spDc.isBlank()) {
                throw IllegalStateException(context.getString(R.string.spotify_not_connected))
            }
            refreshAccessToken(spDc = spDc, spKey = prefs[SpotifySpKeyKey].orEmpty()).getOrThrow()
        }

        internal suspend fun refreshAccessToken(
            spDc: String,
            spKey: String,
        ): Result<Unit> =
            tokenMutex.withLock {
                SpotifyAuth
                    .fetchAccessToken(spDc = spDc, spKey = spKey)
                    .mapCatching { token ->
                        Spotify.accessToken = token.accessToken
                        context.dataStore.edit { prefs ->
                            prefs[SpotifyAccessTokenKey] = token.accessToken
                            prefs[SpotifyAccessTokenExpiresAtKey] = token.accessTokenExpirationTimestampMs
                        }
                        refreshProfile()
                    }
            }

        internal suspend fun refreshProfile() {
            Spotify
                .me()
                .onSuccess { user ->
                    context.dataStore.edit { prefs ->
                        prefs[SpotifyAccountNameKey] = user.displayName.orEmpty()
                        val bestAvatarUrl = user.images
                            .maxByOrNull { (it.width ?: 0) * (it.height ?: 0) }
                            ?.url
                            ?: user.images.firstOrNull()?.url
                        bestAvatarUrl
                            ?.let { prefs[SpotifyAccountAvatarUrlKey] = it }
                            ?: prefs.remove(SpotifyAccountAvatarUrlKey)
                    }
                }.onFailure { error ->
                    if (error is CancellationException) throw error
                }
        }

        internal suspend fun <T> spotifyCallWithTokenRetry(block: suspend () -> T): T =
            runCatching { block() }
                .getOrElse { error ->
                    if ((error as? Spotify.SpotifyException)?.statusCode != 401) throw error
                    val prefs = context.dataStore.data.first()
                    val spDc = prefs[SpotifySpDcKey].orEmpty()
                    if (spDc.isBlank()) throw error
                    refreshAccessToken(spDc = spDc, spKey = prefs[SpotifySpKeyKey].orEmpty()).getOrThrow()
                    block()
                }

        companion object {
            private const val TOKEN_EXPIRY_GRACE_MS = 60_000L
        }
    }
