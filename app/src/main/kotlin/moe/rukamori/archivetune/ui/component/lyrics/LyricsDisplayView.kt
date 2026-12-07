/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.ui.component.lyrics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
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
        isSynced &&
            yumaDocument.lines.isNotEmpty() &&
            (lyricsMode == LyricsAnimationMode.NETHER_FLOW || lyricsMode == LyricsAnimationMode.VALEN)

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

            !isSynced && lyricsMode == LyricsAnimationMode.STANDARD -> {
                val hudController = LocalLyricsHudController.current
                val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                val switcherAlpha = if (isFullBleedStage && hudController?.hudVisible == false) 0f else 1f
                Box(modifier = Modifier.fillMaxSize()) {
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
                    if (switcherAlpha > 0.02f) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 12.dp, top = if (isFullBleedStage) statusBarTop + 68.dp else 10.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.48f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                                .padding(horizontal = 4.dp, vertical = 3.dp),
                        ) {
                            listOf(
                                LyricsAnimationMode.AETHER to "Aether",
                                LyricsAnimationMode.VALEN to "Valen",
                                LyricsAnimationMode.NETHER_FLOW to "Nether",
                                LyricsAnimationMode.STANDARD to "Classic",
                            ).forEach { (mode, label) ->
                                val selected = mode == lyricsMode
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.34f) else Color.Transparent)
                                        .clickable { onLyricsModeChange(mode) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = label,
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.68f),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val effectiveDocument = androidx.compose.runtime.remember(isSynced, yumaDocument, plainLyrics) {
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
                val accentColor = MaterialTheme.colorScheme.primary
                val hudController = LocalLyricsHudController.current
                val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                val switcherAlpha = if (isFullBleedStage && hudController?.hudVisible == false) 0f else 1f

                Box(modifier = Modifier.fillMaxSize()) {
                    when (lyricsMode) {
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
                                modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                            )
                        }

                        LyricsAnimationMode.NETHER_FLOW -> {
                            NetherFlowLyricsView(
                                document = effectiveDocument,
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
                                document = effectiveDocument,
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

                        LyricsAnimationMode.VALEN -> {
                            ValenLyricsView(
                                document = effectiveDocument,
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

                    // Inline Lyrics Engine Switcher Pill (`Aether` · `Valen` · `Nether` · `Classic`)
                    if (switcherAlpha > 0.02f) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(
                                    end = 12.dp,
                                    top = if (isFullBleedStage) statusBarTop + 68.dp else 10.dp,
                                )
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.48f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                                .padding(horizontal = 4.dp, vertical = 3.dp),
                        ) {
                            listOf(
                                LyricsAnimationMode.AETHER to "Aether",
                                LyricsAnimationMode.VALEN to "Valen",
                                LyricsAnimationMode.NETHER_FLOW to "Nether",
                                LyricsAnimationMode.STANDARD to "Classic",
                            ).forEach { (mode, label) ->
                                val selected = mode == lyricsMode
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) accentColor.copy(alpha = 0.36f)
                                            else Color.Transparent,
                                        )
                                        .clickable {
                                            hudController?.showHudAndBump()
                                            onLyricsModeChange(mode)
                                        }
                                        .padding(horizontal = 7.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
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
}
