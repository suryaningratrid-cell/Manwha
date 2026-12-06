package app.zyx.music.playback.crossfade

import app.zyx.music.playback.MusicService

import androidx.media3.common.MediaItem
import app.zyx.music.extensions.metadata

@Deprecated("Use app.zyx.music.audiodsp.effectiveCrossfadeDuration directly")
internal fun MusicService.effectiveCrossfadeDuration(duration: Long): Long? =
    app.zyx.music.audiodsp.effectiveCrossfadeDuration(duration, crossfadeDurationMs)

@Deprecated("Use app.zyx.music.audiodsp.isGaplessAlbumTransition directly")
internal fun MusicService.isGaplessAlbumTransition(
    currentItem: MediaItem,
    targetItem: MediaItem,
): Boolean {
    val currentAlbum =
        currentItem.metadata
            ?.album
            ?.id
            ?.takeIf { it.isNotBlank() }
            ?: currentItem.metadata
                ?.album
                ?.title
                ?.takeIf { it.isNotBlank() }
            ?: currentItem.mediaMetadata.albumTitle
                ?.toString()
                ?.takeIf { it.isNotBlank() }
    val targetAlbum =
        targetItem.metadata
            ?.album
            ?.id
            ?.takeIf { it.isNotBlank() }
            ?: targetItem.metadata
                ?.album
                ?.title
                ?.takeIf { it.isNotBlank() }
            ?: targetItem.mediaMetadata.albumTitle
                ?.toString()
                ?.takeIf { it.isNotBlank() }
    return app.zyx.music.audiodsp.isGaplessAlbumTransition(currentAlbum, targetAlbum)
}

@Deprecated("Use app.zyx.music.audiodsp.requiredStartBufferMs directly")
internal fun MusicService.requiredCrossfadeStartBufferMs(durationMs: Long): Long =
    app.zyx.music.audiodsp.requiredStartBufferMs(crossfadeDurationMs)
