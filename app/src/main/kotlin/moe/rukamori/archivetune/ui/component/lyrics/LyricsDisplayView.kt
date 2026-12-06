/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.ui.component.lyrics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize().padding(bottom = 12.dp),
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
                ShimmerHost { repeat(6) { TextPlaceholder() } }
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

            !isSynced -> {
                PlainLyricsView(
                    lines = plainLyrics,
                    listState = listState,
                    selectedLineKeys = selectedLineKeySet,
                    textColor = textColor,
                    textStyle = normalTextStyle,
                    onLineClicked = onPlainLineClicked,
                    onLinePressed = onPlainLinePressed,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                )
            }

            else -> {
                val (lyricsMode, onLyricsModeChange) = rememberEnumPreference(
                    LyricsAnimationModeKey,
                    defaultValue = LyricsAnimationMode.AETHER,
                )
                val accentColor = MaterialTheme.colorScheme.primary

                Box(modifier = Modifier.fillMaxSize()) {
                    when (lyricsMode) {
                        LyricsAnimationMode.STANDARD -> {
                            YumaKaraokeView(
                                document = yumaDocument,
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
                                modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                            )
                        }

                        LyricsAnimationMode.NETHER_FLOW -> {
                            NetherFlowLyricsView(
                                document = yumaDocument,
                                positionMsProvider = yumaPositionMsProvider,
                                accentColor = accentColor,
                                textColor = textColor,
                                bottomOverlayPadding = bottomOverlayPadding,
                                onSeek = onYumaSeek,
                                onLineLongPress = onYumaLineLongPress,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        LyricsAnimationMode.AETHER -> {
                            AetherLyricsView(
                                document = yumaDocument,
                                positionMsProvider = yumaPositionMsProvider,
                                listState = listState,
                                autoScrollEnabled = autoScrollEnabled,
                                accentColor = accentColor,
                                textColor = textColor,
                                bottomOverlayPadding = bottomOverlayPadding,
                                onSeek = onYumaSeek,
                                onLineLongPress = onYumaLineLongPress,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    // Inline Lyrics Engine Switcher Pill (`Aether` · `NetherFlow` · `Standard`)
                    androidx.compose.foundation.layout.Row(
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 14.dp, top = 10.dp)
                            .androidx.compose.ui.draw.clip(androidx.compose.foundation.shape.CircleShape)
                            .androidx.compose.foundation.background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.44f))
                            .androidx.compose.foundation.border(
                                0.8.dp,
                                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.14f),
                                androidx.compose.foundation.shape.CircleShape,
                            )
                            .padding(horizontal = 5.dp, vertical = 4.dp),
                    ) {
                        listOf(
                            LyricsAnimationMode.AETHER to "Aether",
                            LyricsAnimationMode.NETHER_FLOW to "Nether",
                            LyricsAnimationMode.STANDARD to "Classic",
                        ).forEach { (mode, label) ->
                            val selected = mode == lyricsMode
                            Box(
                                modifier = Modifier
                                    .androidx.compose.ui.draw.clip(androidx.compose.foundation.shape.CircleShape)
                                    .androidx.compose.foundation.background(
                                        if (selected) accentColor.copy(alpha = 0.34f)
                                        else androidx.compose.ui.graphics.Color.Transparent,
                                    )
                                    .androidx.compose.foundation.clickable { onLyricsModeChange(mode) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium,
                                        color = if (selected) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.65f),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
