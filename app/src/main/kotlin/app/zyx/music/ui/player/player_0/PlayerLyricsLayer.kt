/*
 * YumaPlayer (2026) | Original work by MuwMix
 * https://github.com/MuwMx/YumaPlayer
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.player.player_0

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import kotlinx.coroutines.flow.StateFlow
import app.zyx.music.ui.component.lyrics.LocalYumaLyricsScrollState
import app.zyx.music.ui.component.lyrics.YumaLyricsScrollState
import app.zyx.music.ui.haptics.rememberYumaHaptics
import app.zyx.music.ui.player.lyrics_0.LyricsColumn
import app.zyx.music.ui.player.lyrics_0.LyricsHeader
import app.zyx.music.ui.player.player_0.buttons.PlayerAction
import app.zyx.music.ui.player.player_0.scoped.ActiveDragSheet
import app.zyx.music.ui.player.player_0.scoped.SheetVerticalDragGestureHandler
import app.zyx.music.ui.state.PlayerUiState

@Composable
internal fun PlayerLyricsLayer(
    state: PlayerUiState,
    lyricsFractionProvider: () -> Float,
    playbackProgress: StateFlow<Long>,
    onAction: (PlayerAction) -> Unit,
    onCloseLyricsClick: () -> Unit,
    onMoreLyricsClick: () -> Unit,
    onSearchLyricsClick: () -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    modifier: Modifier = Modifier,
    dragHandler: SheetVerticalDragGestureHandler? = null,
) {
    val haptics = rememberYumaHaptics()

    val lyricsListState = rememberLazyListState()
    val yumaScrollState = remember { YumaLyricsScrollState() }
    val canDragLyrics by remember(lyricsListState, yumaScrollState) {
        derivedStateOf {
            lyricsFractionProvider() > 0.05f &&
                    lyricsListState.firstVisibleItemIndex == 0 &&
                    lyricsListState.firstVisibleItemScrollOffset == 0 &&
                    yumaScrollState.isAtTop
        }
    }
    val lyricsNestedScrollConnection = remember(dragHandler) {
        dragHandler?.createNestedScrollConnection(
            canDragProvider = { canDragLyrics },
            targetSheet = ActiveDragSheet.LYRICS
        )
    }



    PlayerOverlaySheet(
        fractionProvider = lyricsFractionProvider,
        backgroundColor = Color.Transparent,
        modifier = modifier,
        showDragHandle = false,
        dragHandler = dragHandler,
        headerContent = {
            val isHeaderVisible by remember {
                derivedStateOf { lyricsFractionProvider() > 0.05f }
            }

            if (isHeaderVisible) {
                LyricsHeader(
                    state = state,
                    animateProgressProvider = lyricsFractionProvider,
                    onCloseClick = onCloseLyricsClick,
                    onMoreClick = {
                        haptics.click()
                        onMoreLyricsClick()
                    },
                    isVisible = true,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (lyricsNestedScrollConnection != null) {
                        Modifier.nestedScroll(lyricsNestedScrollConnection)
                    } else {
                        Modifier
                    }
                )
        ) {
            CompositionLocalProvider(LocalYumaLyricsScrollState provides yumaScrollState) {
                val zyxAnimated = app.zyx.music.zyx.rememberZyxAnimatedLyricsEnabled()
                if (zyxAnimated && state.isSynced && state.lyricsList.isNotEmpty()) {
                    // ZYX animated lyrics (ported from NetherFlow). Turning the preference off in
                    // ZYX Studio brings back Yuma's classic lyrics view.
                    app.zyx.music.zyx.ZyxAnimatedLyricsScreen(
                        state = state,
                        accent = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                        positionMsProvider = { playbackProgress.value + state.lyricsSyncOffset },
                        onSeek = { ms -> onSeek(ms.toFloat()) },
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                LyricsColumn(
                    state = state,
                    animateProgressProvider = lyricsFractionProvider,
                    playbackProgress = playbackProgress,
                    onCloseClick = onCloseLyricsClick,
                    onMoreClick = onMoreLyricsClick,
                    onSearchClick = onSearchLyricsClick,
                    lazyListState = lyricsListState,
                    onAction = onAction,
                    onLineClick = { timeMs -> onSeek(timeMs.toFloat()) },
                    onSeek = onSeek,
                    onSeekStarted = onSeekStarted,
                    modifier = Modifier.fillMaxSize(),
                )
                }
            }
        }
    }
}
