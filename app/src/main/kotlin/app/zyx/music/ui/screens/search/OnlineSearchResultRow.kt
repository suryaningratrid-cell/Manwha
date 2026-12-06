/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.screens.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import app.zyx.music.R
import app.zyx.music.innertube.models.AlbumItem
import app.zyx.music.innertube.models.ArtistItem
import app.zyx.music.innertube.models.PlaylistItem
import app.zyx.music.innertube.models.YTItem
import app.zyx.music.ui.component.YouTubeListItem
import app.zyx.music.ui.haptics.rememberYumaHaptics
import app.zyx.music.ui.navigation.containerTransformSource

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LazyItemScope.OnlineSearchResultRow(
    item: YTItem,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    YouTubeListItem(
        item = item,
        isActive = isActive,
        isPlaying = isPlaying,
        trailingContent = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = null,
                )
            }
        },
        modifier =
            modifier
                .containerTransformSource(
                    key =
                        when (item) {
                            is AlbumItem -> "album-${item.id}"
                            is ArtistItem -> "artist-${item.id}"
                            is PlaylistItem -> "playlist-${item.id}"
                            else -> null
                        },
                    coverUrl = item.thumbnail,
                )
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptics.longPress()
                        onMenuClick()
                    },
                ).animateItem(),
    )
}
