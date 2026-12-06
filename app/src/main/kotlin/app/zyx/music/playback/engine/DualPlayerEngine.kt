package app.zyx.music.playback.engine

import androidx.media3.exoplayer.ExoPlayer
import app.zyx.music.audiodsp.CrossfadeTarget
import app.zyx.music.playback.MusicService

internal fun MusicService.prepareNext(target: CrossfadeTarget): ExoPlayer? {
    val success = controller.prepareNext(target)
    return if (success) transitionDeck?.player as? ExoPlayer else null
}
