package app.zyx.music.lossless

import app.zyx.music.constants.FlacQuality
import app.zyx.music.db.entities.Song
import app.zyx.music.flaccore.streaming.FlacStreamRegistry
import app.zyx.music.flaccore.model.TrackQuery
import app.zyx.music.playback.resolvers.LosslessStreamResolver
import app.zyx.music.playback.resolvers.StreamUrl
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlacCoreLosslessStreamResolver @Inject constructor(
    private val registry: FlacStreamRegistry
) : LosslessStreamResolver {
    override suspend fun resolve(song: Song, quality: FlacQuality): StreamUrl? {
        val artistName = song.artists.mapNotNull { it.name.takeIf(String::isNotBlank) }.joinToString(", ")
        val query = TrackQuery(
            artist = artistName,
            title = song.title,
            album = song.album?.title,
            isrc = song.song.isrc?.takeIf { it.isNotBlank() },
            durationMs = song.song.duration * 1000L,
            explicit = song.song.explicit
        )
        
        val flacUrl = registry.resolve(query, quality.streamQuality) ?: return null
        
        return StreamUrl(
            url = flacUrl.url,
            expiresAtMs = flacUrl.expiresAtMs,
            codec = flacUrl.codec,
            bitsPerSample = flacUrl.bitsPerSample,
            sampleRateHz = flacUrl.sampleRateHz,
            bitrateKbps = flacUrl.bitrateKbps,
            coverArtUrl = flacUrl.coverArtUrl,
            origin = flacUrl.origin
        )
    }
}
