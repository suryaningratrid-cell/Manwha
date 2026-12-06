package app.zyx.music.spotify

import androidx.compose.runtime.Immutable
import app.zyx.music.spotify.models.SpotifyAlbum
import app.zyx.music.spotify.models.SpotifyArtist
import app.zyx.music.spotify.models.SpotifyPlaylist
import app.zyx.music.spotify.models.SpotifyTrack

@Immutable
data class SpotifyHomeSection(
    val title: String,
    val type: SectionType,
    val tracks: List<SpotifyTrack> = emptyList(),
    val artists: List<SpotifyArtist> = emptyList(),
    val albums: List<SpotifyAlbum> = emptyList(),
    val playlists: List<SpotifyPlaylist> = emptyList()
)

enum class SectionType {
    TRACKS,
    ARTISTS,
    ALBUMS,
    PLAYLISTS
}
