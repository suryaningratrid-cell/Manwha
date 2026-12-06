package app.zyx.music.playback.host

import app.zyx.music.playback.PlayerConnection

import app.zyx.music.playback.MusicService

import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerConnectionHolder @Inject constructor() {
    val connection = MutableStateFlow<PlayerConnection?>(null)
}
