package app.zyx.music.ui

import app.zyx.music.playback.together.*

import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import app.zyx.music.deeplink.ResolveAlbumBrowseIdUseCase
import app.zyx.music.deeplink.ResolveQueueMediaItemUseCase
import app.zyx.music.deeplink.ResolveWatchPlaylistEndpointUseCase
import app.zyx.music.models.ParsedIntentAction
import app.zyx.music.playback.PlayerConnection
import app.zyx.music.playback.together.joinTogether
import app.zyx.music.playback.queues.ListQueue
import app.zyx.music.playback.queues.YouTubeQueue
import app.zyx.music.ui.screens.login.buildLoginRoute
import app.zyx.music.ui.state.PlayerEvent

class DeepLinkHandler(
    private val coroutineScope: CoroutineScope,
    private val playerConnectionProvider: () -> PlayerConnection?,
    private val requestSheetCollapse: () -> Unit,
    private val sendEvent: suspend (PlayerEvent) -> Unit,
    private val resolveAlbumBrowseIdUseCase: ResolveAlbumBrowseIdUseCase?,
    private val resolveQueueMediaItemUseCase: ResolveQueueMediaItemUseCase?,
    private val resolveWatchPlaylistEndpointUseCase: ResolveWatchPlaylistEndpointUseCase?,
) {
    fun handleDeepLinkAction(action: ParsedIntentAction) {
        when (action) {
            is ParsedIntentAction.TogetherJoin -> {
                coroutineScope.launch {
                    val connection = playerConnectionProvider() ?: return@launch
                    val displayName = Build.MODEL ?: "Yuma Player"
                    connection.service.joinTogether(action.uri.toString(), displayName)
                }
            }
            is ParsedIntentAction.Login -> {
                coroutineScope.launch {
                    requestSheetCollapse()
                    sendEvent(PlayerEvent.Navigate(buildLoginRoute(action.loginUrl)))
                }
            }
            is ParsedIntentAction.YouTubePlaylist -> {
                val playlistId = action.playlistId
                if (playlistId.startsWith("OLAK5uy_")) {
                    coroutineScope.launch {
                        resolveAlbumBrowseIdUseCase?.invoke(playlistId)?.onSuccess { browseId ->
                            if (browseId != null) {
                                requestSheetCollapse()
                                sendEvent(PlayerEvent.Navigate("album/$browseId"))
                            }
                        }
                    }
                } else {
                    coroutineScope.launch {
                        requestSheetCollapse()
                        sendEvent(PlayerEvent.Navigate("online_playlist/$playlistId"))
                    }
                }
            }
            is ParsedIntentAction.YouTubeAlbum -> {
                coroutineScope.launch {
                    requestSheetCollapse()
                    sendEvent(PlayerEvent.Navigate("album/${action.browseId}"))
                }
            }
            is ParsedIntentAction.YouTubeArtist -> {
                coroutineScope.launch {
                    requestSheetCollapse()
                    sendEvent(PlayerEvent.Navigate("artist/${action.artistId}"))
                }
            }
            is ParsedIntentAction.YouTubeVideo -> {
                coroutineScope.launch {
                    resolveQueueMediaItemUseCase?.invoke(action.videoId, action.playlistId)?.onSuccess { mediaItem ->
                        withContext(Dispatchers.Main) {
                            playerConnectionProvider()?.playQueue(ListQueue(items = listOf(mediaItem)))
                        }
                    }
                }
            }
            is ParsedIntentAction.YouTubeWatchPlaylist -> {
                coroutineScope.launch {
                    resolveWatchPlaylistEndpointUseCase?.invoke(action.playlistId, action.shuffle)?.onSuccess { endpoint ->
                        withContext(Dispatchers.Main) {
                            if (endpoint != null) {
                                playerConnectionProvider()?.playQueue(YouTubeQueue.playlist(endpoint))
                            } else {
                                requestSheetCollapse()
                                sendEvent(PlayerEvent.Navigate("online_playlist/${action.playlistId}"))
                            }
                        }
                    }
                }
            }
            else -> {}
        }
    }
}
