package app.zyx.music.download

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import app.zyx.music.db.MusicDatabase
import app.zyx.music.playback.resolvers.LosslessStreamResolver

@EntryPoint
@InstallIn(SingletonComponent::class)
interface FlacDownloaderEntryPoint {
    fun losslessStreamResolver(): LosslessStreamResolver

    fun database(): MusicDatabase
}
