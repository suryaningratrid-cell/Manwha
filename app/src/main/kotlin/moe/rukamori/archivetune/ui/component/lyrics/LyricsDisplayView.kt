/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * Noctyra (2026) | Unified Scrollable, Zero-Overlap Lyrics Stage Host
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.ui.component.lyrics

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.LyricsAnimationMode
import moe.rukamori.archivetune.constants.LyricsAnimationModeKey
import moe.rukamori.archivetune.db.entities.LyricsEntity.Companion.LYRICS_NOT_FOUND
import moe.rukamori.archivetune.ui.component.shimmer.ShimmerHost
import moe.rukamori.archivetune.ui.component.shimmer.TextPlaceholder
import moe.rukamori.archivetune.utils.rememberEnumPreference

@Composable
internal fun LyricsDisplayView(
    lyrics: String?,
    isSynced: Boolean,
    plainLyrics: PlainLyrics,
    listState: LazyListState,
    selectedLineKeySet: Set<String>,
    textColor: Color,
    normalTextStyle: TextStyle,
    onPlainLineClicked: (String) -> Unit,
    onPlainLinePressed: (String) -> Unit,
    isParsing: Boolean = false,
    yumaDocument: YumaLyricsDocument = YumaLyricsDocument(emptyList()),
    lyricsSessionKey: Any = yumaDocument,
    yumaPositionMsProvider: () -> Long = { 0L },
    yumaStyle: YumaLyricsStyle = YumaLyricsStyle(),
    autoScrollEnabled: Boolean = true,
    onYumaSeek: (Long) -> Unit = {},
    onYumaLineLongPress: ((YumaLyricsLine) -> Unit)? = null,
    bottomOverlayPadding: Dp = 0.dp,
    modifier: Modifier = Modifier,
) {
    val (lyricsMode, onLyricsModeChange) = rememberEnumPreference(
        LyricsAnimationModeKey,
        defaultValue = LyricsAnimationMode.AETHER,
    )
    val isFullBleedStage =
        lyricsMode == LyricsAnimationMode.NETHER_FLOW ||
            lyricsMode == LyricsAnimationMode.VALEN ||
            lyricsMode == LyricsAnimationMode.LIQUID_GLASS ||
            lyricsMode == LyricsAnimationMode.MELO

    val density = LocalDensity.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerBaseTop = if (isFullBleedStage) {
        (if (statusBarTop > 0.dp) statusBarTop + 8.dp else 44.dp) + 64.dp + 8.dp
    } else {
        6.dp
    }
    var stripHeightPx by remember { mutableIntStateOf(0) }
    val stripHeightDp = with(density) { stripHeightPx.toDp() }.coerceAtLeast(68.dp)
    val topSafePaddingDp = headerBaseTop + stripHeightDp + 6.dp

    val hudController = LocalLyricsHudController.current
    val switcherAlpha by animateFloatAsState(
        targetValue = if (isFullBleedStage && hudController?.hudVisible == false) 0f else 1f,
        animationSpec = tween(220),
        label = "LyricsSwitcherStripAlpha",
    )
    val accentColor = MaterialTheme.colorScheme.primary

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .then(if (isFullBleedStage) Modifier else Modifier.padding(bottom = 12.dp)),
    ) {
        when {
            lyrics == LYRICS_NOT_FOUND -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.lyrics_not_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            lyrics == null || isParsing -> {
                Box(modifier = Modifier.fillMaxSize().padding(top = topSafePaddingDp)) {
                    ShimmerHost { repeat(6) { TextPlaceholder() } }
                }
            }

            isSynced && yumaDocument.lines.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.lyrics_not_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            !isSynced && plainLyrics.items.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.lyrics_not_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            !isSynced && lyricsMode == LyricsAnimationMode.STANDARD -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    PlainLyricsView(
                        lines = plainLyrics,
                        listState = listState,
                        selectedLineKeys = selectedLineKeySet,
                        textColor = textColor,
                        textStyle = normalTextStyle,
                        onLineClicked = onPlainLineClicked,
                        onLinePressed = onPlainLinePressed,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = topSafePaddingDp, start = 4.dp, end = 4.dp),
                    )
                }
            }

            else -> {
                val effectiveDocument = remember(isSynced, yumaDocument, plainLyrics) {
                    if (isSynced && yumaDocument.lines.isNotEmpty()) {
                        yumaDocument
                    } else {
                        val stepMs = 4_000L
                        val synthLines = plainLyrics.items
                            .filter { it.text.isNotBlank() }
                            .mapIndexed { idx, item ->
                                val start = idx * stepMs
                                YumaLyricsLine(
                                    timeMs = start,
                                    endTimeMs = start + stepMs - 160L,
                                    text = item.text.trim(),
                                    translationText = item.translation,
                                )
                            }
                        YumaLyricsDocument(lines = synthLines, isWordSynced = false)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (lyricsMode) {
                        LyricsAnimationMode.LIQUID_GLASS -> {
                            LiquidGlassLyricsView(
                                document = effectiveDocument,
                                positionMsProvider = yumaPositionMsProvider,
                                listState = listState,
                                autoScrollEnabled = autoScrollEnabled,
                                accentColor = accentColor,
                                textColor = textColor,
                                topOverlayPadding = topSafePaddingDp,
                                bottomOverlayPadding = bottomOverlayPadding,
                                onSeek = onYumaSeek,
                                onLineLongPress = onYumaLineLongPress,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        LyricsAnimationMode.MELO -> {
                            MeloLyricsView(
                                document = effectiveDocument,
                                positionMsProvider = yumaPositionMsProvider,
                                listState = listState,
                                autoScrollEnabled = autoScrollEnabled,
                                accentColor = accentColor,
                                textColor = textColor,
                                topOverlayPadding = topSafePaddingDp,
                                bottomOverlayPadding = bottomOverlayPadding,
                                onSeek = onYumaSeek,
                                onLineLongPress = onYumaLineLongPress,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        LyricsAnimationMode.STANDARD -> {
                            YumaKaraokeView(
                                document = effectiveDocument,
                                positionMsProvider = yumaPositionMsProvider,
                                sessionKey = lyricsSessionKey,
                                style = yumaStyle,
                                autoScrollEnabled = autoScrollEnabled,
                                resumeAutoscrollLabel = stringResource(R.string.resume_autoscroll),
                                writtenByFormat = stringResource(R.string.written_by),
                                bottomOverlayPadding = bottomOverlayPadding,
                                listState = listState,
                                onSeek = onYumaSeek,
                                onLineLongPress = onYumaLineLongPress,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = topSafePaddingDp, start = 4.dp, end = 4.dp),
                            )
                        }

                        LyricsAnimationMode.NETHER_FLOW -> {
                            NetherFlowLyricsView(
                                document = effectiveDocument,
                                positionMsProvider = yumaPositionMsProvider,
                                accentColor = accentColor,
                                textColor = textColor,
                                topOverlayPadding = topSafePaddingDp,
                                bottomOverlayPadding = bottomOverlayPadding,
                                onSeek = onYumaSeek,
                                onLineLongPress = onYumaLineLongPress,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        LyricsAnimationMode.AETHER -> {
                            AetherLyricsView(
                                document = effectiveDocument,
                                positionMsProvider = yumaPositionMsProvider,
                                listState = listState,
                                autoScrollEnabled = autoScrollEnabled,
                                accentColor = accentColor,
                                textColor = textColor,
                                topOverlayPadding = topSafePaddingDp,
                                bottomOverlayPadding = bottomOverlayPadding,
                                onSeek = onYumaSeek,
                                onLineLongPress = onYumaLineLongPress,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        LyricsAnimationMode.VALEN -> {
                            ValenLyricsView(
                                document = effectiveDocument,
                                positionMsProvider = yumaPositionMsProvider,
                                listState = listState,
                                autoScrollEnabled = autoScrollEnabled,
                                accentColor = accentColor,
                                textColor = textColor,
                                topOverlayPadding = topSafePaddingDp,
                                bottomOverlayPadding = bottomOverlayPadding,
                                onSeek = onYumaSeek,
                                onLineLongPress = onYumaLineLongPress,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }

        // Single Unified Horizontally Scrollable Style & Settings Strip (Zero Overlap!)
        if (switcherAlpha > 0.02f) {
            LyricsUnifiedControlStrip(
                lyricsMode = lyricsMode,
                onLyricsModeChange = onLyricsModeChange,
                accentColor = accentColor,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = headerBaseTop)
                    .onSizeChanged { stripHeightPx = it.height }
                    .graphicsLayer { alpha = switcherAlpha },
            )
        }
    }
}
