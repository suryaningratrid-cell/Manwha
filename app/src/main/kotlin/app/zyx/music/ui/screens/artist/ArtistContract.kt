/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.screens.artist

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import app.zyx.music.constants.CONTENT_TYPE_ALBUM
import app.zyx.music.constants.CONTENT_TYPE_ARTIST
import app.zyx.music.constants.CONTENT_TYPE_HEADER
import app.zyx.music.constants.CONTENT_TYPE_LIST
import app.zyx.music.constants.CONTENT_TYPE_PLAYLIST
import app.zyx.music.constants.CONTENT_TYPE_SONG
import app.zyx.music.db.entities.Album
import app.zyx.music.db.entities.Artist
import app.zyx.music.db.entities.Song
import app.zyx.music.innertube.pages.ArtistPage
import app.zyx.music.ui.screens.artist.ArtistBlockState

internal const val ARTIST_KEY_SHIMMER = "shimmer"
internal const val ARTIST_KEY_HEADER = "header"

@Immutable
data class ArtistUiState(
    val artistPage: ArtistPage? = null,
    val libraryArtist: Artist? = null,
    val librarySongs: List<Song> = emptyList(),
    val libraryAlbums: List<Album> = emptyList(),
    val blockState: ArtistBlockState = ArtistBlockState.Loading,
    val showLocal: Boolean = false,
)

@Immutable
data class ArtistActions(
    val onPlay: () -> Unit = {},
    val onShuffle: () -> Unit = {},
    val onRadio: () -> Unit = {},
    val onOpen: (String) -> Unit = {},
    val onMenu: (Any) -> Unit = {},
    val onBlock: () -> Unit = {},
    val onShare: () -> Unit = {},
    val onShowLocal: (Boolean) -> Unit = {},
)

@Immutable
data class ArtistStatItemUiModel(
    val icon: ImageVector,
    val value: String,
    val contentDescription: String,
)
