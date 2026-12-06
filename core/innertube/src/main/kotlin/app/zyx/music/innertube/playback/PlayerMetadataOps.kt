/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.innertube.playback

import io.ktor.client.call.body
import app.zyx.music.innertube.InnerTube
import app.zyx.music.innertube.models.AlbumItem
import app.zyx.music.innertube.models.ArtistItem
import app.zyx.music.innertube.models.BrowseEndpoint
import app.zyx.music.innertube.models.PlaylistItem
import app.zyx.music.innertube.models.SongItem
import app.zyx.music.innertube.models.WatchEndpoint.WatchEndpointMusicSupportedConfigs.WatchEndpointMusicConfig.Companion.MUSIC_VIDEO_TYPE_ATV
import app.zyx.music.innertube.models.YouTubeClient.Companion.WEB
import app.zyx.music.innertube.models.YouTubeClient.Companion.WEB_REMIX
import app.zyx.music.innertube.models.response.BrowseResponse
import app.zyx.music.innertube.models.response.GetTranscriptResponse
import app.zyx.music.innertube.pages.RelatedPage

internal object PlayerMetadataOps {
    suspend fun lyrics(
        innerTube: InnerTube,
        endpoint: BrowseEndpoint,
    ): Result<String?> = runCatching {
        val response = innerTube.browse(WEB_REMIX, endpoint.browseId, endpoint.params).body<BrowseResponse>()
        response.contents
            ?.sectionListRenderer
            ?.contents
            ?.firstOrNull()
            ?.musicDescriptionShelfRenderer
            ?.description
            ?.runs
            ?.firstOrNull()
            ?.text
    }

    suspend fun related(
        innerTube: InnerTube,
        endpoint: BrowseEndpoint,
    ): Result<RelatedPage> = runCatching {
        val response = innerTube.browse(WEB_REMIX, endpoint.browseId).body<BrowseResponse>()
        val songs = mutableListOf<SongItem>()
        val albums = mutableListOf<AlbumItem>()
        val artists = mutableListOf<ArtistItem>()
        val playlists = mutableListOf<PlaylistItem>()
        response.contents?.sectionListRenderer?.contents?.forEach { sectionContent ->
            sectionContent.musicCarouselShelfRenderer?.contents?.forEach { content ->
                when (
                    val item =
                        content.musicResponsiveListItemRenderer?.let(RelatedPage.Companion::fromMusicResponsiveListItemRenderer)
                            ?: content.musicTwoRowItemRenderer?.let(RelatedPage.Companion::fromMusicTwoRowItemRenderer)
                ) {
                    is SongItem -> {
                        if (content.musicResponsiveListItemRenderer
                                ?.overlay
                                ?.musicItemThumbnailOverlayRenderer
                                ?.content
                                ?.musicPlayButtonRenderer
                                ?.playNavigationEndpoint
                                ?.watchEndpoint
                                ?.watchEndpointMusicSupportedConfigs
                                ?.watchEndpointMusicConfig
                                ?.musicVideoType == MUSIC_VIDEO_TYPE_ATV
                        ) {
                            songs.add(item)
                        }
                    }

                    is AlbumItem -> albums.add(item)
                    is ArtistItem -> artists.add(item)
                    is PlaylistItem -> playlists.add(item)
                    null -> {}
                }
            }
        }
        RelatedPage(songs, albums, artists, playlists)
    }

    suspend fun transcript(
        innerTube: InnerTube,
        videoId: String,
    ): Result<String> = runCatching {
        val response = innerTube.getTranscript(WEB, videoId).body<GetTranscriptResponse>()
        response.actions
            ?.firstOrNull()
            ?.updateEngagementPanelAction
            ?.content
            ?.transcriptRenderer
            ?.body
            ?.transcriptBodyRenderer
            ?.cueGroups
            ?.joinToString(separator = "\n") { group ->
                val time =
                    group.transcriptCueGroupRenderer.cues[0]
                        .transcriptCueRenderer.startOffsetMs
                val text =
                    group.transcriptCueGroupRenderer.cues[0]
                        .transcriptCueRenderer.cue.simpleText
                        .trim('♪')
                        .trim(' ')
                "[%02d:%02d.%03d]$text".format(time / 60000, (time / 1000) % 60, time % 1000)
            }!!
    }
}
