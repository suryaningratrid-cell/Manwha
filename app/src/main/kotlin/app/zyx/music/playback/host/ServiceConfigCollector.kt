/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:Suppress("DEPRECATION")

package app.zyx.music.playback.host

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import app.zyx.music.constants.AudioQuality
import app.zyx.music.constants.AudioQualityKey
import app.zyx.music.constants.MemoryCacheToggleKey
import app.zyx.music.constants.PlaybackSource
import app.zyx.music.constants.PlaybackSourceKey
import app.zyx.music.constants.PlayerStreamClient
import app.zyx.music.constants.PlayerStreamClientKey
import app.zyx.music.utils.StreamUrlCache
import app.zyx.music.constants.TogetherClientIdKey
import app.zyx.music.db.MusicDatabase
import app.zyx.music.db.entities.FormatEntity
import app.zyx.music.db.entities.Song
import app.zyx.music.extensions.toEnum
import app.zyx.music.models.MediaMetadata
import app.zyx.music.spotify.SpotifyPlaceholders
import app.zyx.music.utils.LikeSourceResolver
import app.zyx.music.playback.EqSettings
import app.zyx.music.playback.resolvers.formatForSource
import app.zyx.music.together.ControlAction
import app.zyx.music.together.TogetherClient
import app.zyx.music.together.TogetherClock
import app.zyx.music.together.TogetherOnlineHost
import app.zyx.music.together.TogetherRole
import app.zyx.music.together.TogetherServer
import app.zyx.music.together.TogetherSessionState
import app.zyx.music.utils.enumPreference
import app.zyx.music.utils.getAsync
import app.zyx.music.utils.preference
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
internal class ServiceConfigCollector(
    private val context: Context,
    private val scope: CoroutineScope,
    private val database: MusicDatabase,
    private val dataStore: DataStore<Preferences>,
    private val actualPlaybackSources: StateFlow<Map<String, PlaybackSource>> = MutableStateFlow(emptyMap()),
) {
    val audioQuality by enumPreference(
        context,
        AudioQualityKey,
        AudioQuality.AUTO,
    )
    val preferredStreamClient by enumPreference(
        context,
        PlayerStreamClientKey,
        PlayerStreamClient.ANDROID_VR,
    )
    val enableMemoryCache by preference(
        context,
        MemoryCacheToggleKey,
        true,
    )

    init {
        scope.launch(Dispatchers.IO) {
            dataStore.data
                .map { it[AudioQualityKey] }
                .distinctUntilChanged()
                .drop(1)
                .collect {
                    StreamUrlCache.clearStreamUrls()
                }
        }
    }

    val currentMediaMetadata = MutableStateFlow<MediaMetadata?>(null)

    val currentSong: StateFlow<Song?> =
        currentMediaMetadata
            .flatMapLatest { mediaMetadata ->
                if (mediaMetadata == null) {
                    kotlinx.coroutines.flow.flowOf(null)
                } else {
                    val cleanSpotifyId = LikeSourceResolver.extractCleanSpotifyId(mediaMetadata.spotifyTrackId ?: mediaMetadata.id)
                    database.songByMetadata(
                        songId = mediaMetadata.id,
                        spotifyId = cleanSpotifyId,
                        isrc = mediaMetadata.isrc?.takeIf { it.isNotBlank() },
                    )
                }
            }.flowOn(Dispatchers.IO)
            .stateIn(scope, SharingStarted.Lazily, null)

    val currentFormat: Flow<FormatEntity?> =
        combine(
            currentMediaMetadata,
            dataStore.data.map { it[PlaybackSourceKey]?.toEnum(PlaybackSource.YT_MUSIC) ?: PlaybackSource.YT_MUSIC },
            actualPlaybackSources,
        ) { metadata, selectedSource, actualSources ->
            val id = metadata?.id
            if (id == null) {
                null
            } else {
                val effective = actualSources[id] ?: selectedSource
                id to effective
            }
        }.distinctUntilChanged().flatMapLatest { target ->
            if (target == null) {
                kotlinx.coroutines.flow.flowOf(null)
            } else {
                val rawId = target.first
                val resolvedId =
                    if (SpotifyPlaceholders.isPlaceholder(rawId)) {
                        val ytId = SpotifyPlaceholders.youtubeIdFor(rawId)
                        if (ytId != rawId) {
                            ytId
                        } else {
                            val cleanSpotifyId = LikeSourceResolver.extractCleanSpotifyId(rawId) ?: rawId
                            database.getSpotifyMatch(cleanSpotifyId)?.youtubeId
                                ?: database.getSpotifyMatch(rawId)?.youtubeId
                                ?: rawId
                        }
                    } else {
                        rawId
                    }
                database.formatForSource(resolvedId, target.second)
            }
        }.flowOn(Dispatchers.IO)

    val desiredEqSettings =
        MutableStateFlow(
            EqSettings(
                enabled = false,
                bandLevelsMb = emptyList(),
                outputGainEnabled = false,
                outputGainMb = 0,
                bassBoostEnabled = false,
                bassBoostStrength = 0,
                virtualizerEnabled = false,
                virtualizerStrength = 0,
            ),
        )

    val togetherSessionState =
        MutableStateFlow<TogetherSessionState>(
            TogetherSessionState.Idle,
        )
    var togetherServer: TogetherServer? = null
    var togetherOnlineHost: TogetherOnlineHost? = null
    var togetherClient: TogetherClient? = null
    var togetherBroadcastJob: Job? = null
    var togetherOnlineConnectJob: Job? = null
    var togetherClientEventsJob: Job? = null
    var togetherHeartbeatJob: Job? = null
    var togetherClock: TogetherClock? = null
    var togetherSelfParticipantId: String? = null
    var togetherAuthorityParticipantId: String? = null
    var togetherLastAppliedQueueHash: String? = null
    var togetherIsOnlineSession: Boolean = false

    @Volatile
    var togetherApplyingRemote: Boolean = false

    @Volatile
    var togetherSuppressEchoUntilElapsedMs: Long = 0L

    @Volatile
    var togetherLastAppliedRoomStateSentAtElapsedMs: Long = 0L

    @Volatile
    var togetherLastRemoteAppliedPlayWhenReady: Boolean? = null

    @Volatile
    var togetherLastRemoteAppliedIndex: Int = -1

    @Volatile
    var togetherLastSentControlAtElapsedMs: Long = 0L

    @Volatile
    var togetherLastSentControlAction: ControlAction? = null

    val togetherHostId: String = "host"

    fun isTogetherApplyingRemote(): Boolean = togetherApplyingRemote

    fun isTogetherHostSessionActive(): Boolean {
        val state = togetherSessionState.value
        return state is TogetherSessionState.Hosting ||
            state is TogetherSessionState.HostingOnline ||
            (
                state is TogetherSessionState.Joined &&
                    state.role is TogetherRole.Host
            )
    }

    fun isTogetherSessionIdle(): Boolean =
        togetherSessionState.value is TogetherSessionState.Idle

    fun resetTogetherSessionState() {
        togetherSessionState.value = TogetherSessionState.Idle
    }

    suspend fun getOrCreateTogetherClientId(): String {
        val existing = dataStore.getAsync(TogetherClientIdKey)?.trim().orEmpty()
        if (existing.isNotBlank()) return existing
        val generated = UUID.randomUUID().toString()
        dataStore.edit { prefs -> prefs[TogetherClientIdKey] = generated }
        return generated
    }
}
