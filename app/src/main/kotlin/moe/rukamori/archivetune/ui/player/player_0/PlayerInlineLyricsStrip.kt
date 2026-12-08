/*
 * YumaPlayer (2026) | Original work by MuwMix
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.ui.player.player_0

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToLong
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.AetherSubMode
import moe.rukamori.archivetune.constants.AetherSubModeKey
import moe.rukamori.archivetune.constants.LyricsAnimationMode
import moe.rukamori.archivetune.constants.LyricsAnimationModeKey
import moe.rukamori.archivetune.constants.NetherFlowFontPairKey
import moe.rukamori.archivetune.constants.NetherFlowMoodKey
import moe.rukamori.archivetune.constants.NetherFlowSubEffect
import moe.rukamori.archivetune.constants.NetherFlowSubEffectKey
import moe.rukamori.archivetune.lyrics.model.LyricsEntry
import moe.rukamori.archivetune.ui.ParsedLyricsState
import moe.rukamori.archivetune.ui.component.lyrics.LocalParsedLyrics
import moe.rukamori.archivetune.ui.component.lyrics.MAX_SYLLABLES_PER_LINE
import moe.rukamori.archivetune.ui.component.lyrics.YumaKaraokeSingleLine
import moe.rukamori.archivetune.ui.component.lyrics.YumaLyricsAlignment
import moe.rukamori.archivetune.ui.component.lyrics.YumaLyricsLine
import moe.rukamori.archivetune.ui.component.lyrics.YumaLyricsStyle
import moe.rukamori.archivetune.ui.component.lyrics.YumaLyricsTokens
import moe.rukamori.archivetune.ui.component.lyrics.YumaLyricsWord
import moe.rukamori.archivetune.ui.component.lyrics.buildEffectiveWords
import moe.rukamori.archivetune.ui.component.lyrics.formatNetherText
import moe.rukamori.archivetune.ui.component.lyrics.insertInstrumentalBreaks
import moe.rukamori.archivetune.ui.component.lyrics.isNetherFlowEmphasizedWord
import moe.rukamori.archivetune.ui.component.lyrics.resolveNetherFlowFont
import moe.rukamori.archivetune.ui.component.lyrics.resolveNetherFlowMood
import moe.rukamori.archivetune.ui.theme.LocalArchiveTuneFontFamily
import moe.rukamori.archivetune.ui.theme.yumaClickable
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

private val InlineLyricsSlotHeight = 30.dp

@Composable
internal fun PlayerInlineLyricsStrip(
    trackId: String,
    playbackProgress: StateFlow<Long>,
    isPlaying: Boolean,
    lyricsSyncOffset: Int,
    visible: Boolean,
    enabled: Boolean = true,
    onOpenLyrics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val parsedLyricsFlow = LocalParsedLyrics.current
    val fallbackLyricsFlow = remember { MutableStateFlow(ParsedLyricsState()) }
    val parsedLyrics by (parsedLyricsFlow ?: fallbackLyricsFlow).collectAsStateWithLifecycle()

    val hasValidLyrics =
        trackId.isNotEmpty() &&
            parsedLyrics.trackId.isNotEmpty() &&
            parsedLyrics.trackId == trackId &&
            !parsedLyrics.isParsing &&
            parsedLyrics.entries.isNotEmpty()

    val yumaLines = remember(hasValidLyrics, parsedLyrics) {
        if (!hasValidLyrics) {
            emptyList()
        } else {
            parsedLyrics.entries.toInlineYumaLines(isSynced = parsedLyrics.isSynced)
        }
    }

    val progressMs by playbackProgress.collectAsStateWithLifecycle()
    var smoothProgressMs by remember(trackId) { mutableLongStateOf(progressMs) }
    var animFrameNanos by remember(trackId) { mutableLongStateOf(0L) }

    LaunchedEffect(progressMs, isPlaying, hasValidLyrics) {
        smoothProgressMs = progressMs
        if (!isPlaying || !hasValidLyrics) return@LaunchedEffect
        val anchorMs = progressMs
        val anchorNanos = System.nanoTime()
        while (true) {
            withFrameNanos { frameNanos ->
                animFrameNanos = frameNanos
                val elapsedMs = (frameNanos - anchorNanos) / 1_000_000L
                if (elapsedMs in 0..1000L) {
                    smoothProgressMs = anchorMs + elapsedMs
                }
            }
        }
    }

    val adjustedProgressMs = (smoothProgressMs + lyricsSyncOffset).coerceAtLeast(0L)
    val activeIndex: Int = remember(hasValidLyrics, yumaLines, parsedLyrics.isSynced, progressMs, lyricsSyncOffset) {
        if (!hasValidLyrics || yumaLines.isEmpty()) {
            -1
        } else if (parsedLyrics.isSynced) {
            val baseAdjusted = (progressMs + lyricsSyncOffset).coerceAtLeast(0L)
            findActiveYumaLineIndex(yumaLines, baseAdjusted)
        } else {
            yumaLines.indexOfFirst { !it.isInstrumental && it.text.isNotBlank() }
        }
    }
    val activeLine: YumaLyricsLine? = yumaLines.getOrNull(activeIndex)
    val nextLineStartMs: Long? =
        if (activeIndex >= 0) yumaLines.getOrNull(activeIndex + 1)?.timeMs else null

    val isLineVisible = hasValidLyrics && activeLine != null
    val contentAlpha by animateFloatAsState(
        targetValue = if (isLineVisible) 1f else 0f,
        animationSpec = tween(durationMillis = if (isLineVisible) 220 else 180),
        label = "InlineLyricsVisibility",
    )

    var lastLine by remember(trackId) { mutableStateOf<YumaLyricsLine?>(null) }
    LaunchedEffect(activeLine) {
        if (activeLine != null) {
            lastLine = activeLine
        }
    }
    val displayLine = activeLine ?: lastLine

    val fontFamily = LocalArchiveTuneFontFamily.current
    val inlineLyricsStyle = remember(fontFamily) {
        YumaLyricsStyle(
            textScale = 15f / YumaLyricsTokens.Default.visual.baseFontSizeSp,
            alignment = YumaLyricsAlignment.Start,
            blurEnabled = false,
            showTranslation = false,
            showRomanization = false,
            textColor = Color.White,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
        )
    }

    val (lyricsMode) = rememberEnumPreference(LyricsAnimationModeKey, defaultValue = LyricsAnimationMode.AETHER)
    val (aetherSubMode) = rememberEnumPreference(AetherSubModeKey, defaultValue = AetherSubMode.CONSTELLATIONS)
    val (netherSubEffect) = rememberEnumPreference(NetherFlowSubEffectKey, defaultValue = NetherFlowSubEffect.CLASSIC)
    val (netherMoodName) = rememberPreference(NetherFlowMoodKey, "Auto")
    val (netherFontName) = rememberPreference(NetherFlowFontPairKey, "Clean")
    val autoAccent = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = InlineLyricsSlotHeight),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (displayLine != null && contentAlpha > 0.001f) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = contentAlpha }
                    .yumaClickable(enabled = enabled && isLineVisible, onClick = onOpenLyrics)
                    .clip(RoundedCornerShape(10.dp))
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedContent(
                    targetState = displayLine,
                    contentKey = { "${it.timeMs}:${it.isInstrumental}:${it.text}" },
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(220)) + slideInVertically(animationSpec = tween(220)) { it / 3 })
                            .togetherWith(
                                fadeOut(animationSpec = tween(180)) + slideOutVertically(animationSpec = tween(180)) { -it / 3 }
                            )
                    },
                    label = "InlineLyricsLine",
                    modifier = Modifier.weight(1f, fill = false),
                ) { yumaLine ->
                    when (lyricsMode) {
                        LyricsAnimationMode.NETHER_FLOW -> {
                            InlineNetherFlowStrip(
                                line = yumaLine,
                                posMs = adjustedProgressMs,
                                moodName = netherMoodName,
                                fontName = netherFontName,
                                autoAccent = autoAccent,
                                subEffect = netherSubEffect,
                            )
                        }
                        LyricsAnimationMode.AETHER -> {
                            InlineAetherStrip(
                                line = yumaLine,
                                posMs = adjustedProgressMs,
                                subMode = aetherSubMode,
                                accent = autoAccent,
                            )
                        }
                        LyricsAnimationMode.VALEN,
                        LyricsAnimationMode.STANDARD,
                        -> {
                            val nextStartSec = if (parsedLyrics.isSynced) {
                                (nextLineStartMs ?: yumaLine.endTimeMs) / 1000.0
                            } else {
                                60.0
                            }
                            YumaKaraokeSingleLine(
                                line = yumaLine,
                                nextLineStartSec = nextStartSec,
                                positionMsProvider = {
                                    if (parsedLyrics.isSynced) adjustedProgressMs else 1000L
                                },
                                style = inlineLyricsStyle,
                                animFrameProvider = { animFrameNanos },
                                maxLines = 2,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_right),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InlineNetherFlowStrip(
    line: YumaLyricsLine,
    posMs: Long,
    moodName: String,
    fontName: String,
    autoAccent: Color,
    subEffect: NetherFlowSubEffect,
) {
    val palette = remember(moodName, autoAccent) { resolveNetherFlowMood(moodName, autoAccent) }
    val fontSpec = remember(fontName) { resolveNetherFlowFont(fontName) }
    val darkInk = Color(0xFF0A0B10)
    if (line.isInstrumental || line.text.isBlank()) {
        Text(
            text = "✦ · · ·",
            style = TextStyle(fontFamily = fontSpec.family, fontWeight = fontSpec.weight, fontSize = 14.sp, color = palette.a),
        )
        return
    }
    val words = remember(line) { buildEffectiveWords(line) }
    val skewPath = remember { Path() }
    val widthAdj = if (fontSpec.name == "Arcade") 0.76f else if (fontSpec.name == "Disco") 0.88f else 1.0f
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.a.copy(alpha = 0.20f))
                .border(0.7.dp, palette.a.copy(alpha = 0.55f), CircleShape)
                .padding(horizontal = 5.dp, vertical = 1.5.dp),
        ) {
            Text(
                text = subEffect.label.uppercase(Locale.ROOT),
                style = TextStyle(fontSize = 8.5.sp, fontWeight = FontWeight.Black, color = palette.a),
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            maxLines = 2,
        ) {
            words.forEachIndexed { idx, w ->
                val active = posMs in w.startMs..(w.endMs + 120L)
                val lit = posMs > w.endMs + 120L
                val isEm = remember(w.text, idx, words.size) {
                    isNetherFlowEmphasizedWord(w.text, idx, words.size)
                }
                val dur = (w.endMs - w.startMs).coerceAtLeast(80L)
                val sweep = ((posMs - w.startMs).toFloat() / dur.toFloat()).coerceIn(0.28f, 1f)
                val wordFontSize = (14f * widthAdj * (if (isEm) fontSpec.accentScale else 1f)).sp
                Box(
                    modifier = Modifier
                        .drawBehind {
                            if (active) {
                                val padH = 3.dp.toPx()
                                val skew = 3.dp.toPx()
                                val r = -padH + (size.width + padH * 2f) * sweep
                                skewPath.reset()
                                skewPath.moveTo(-padH + skew, 0f)
                                skewPath.lineTo(r + skew, 0f)
                                skewPath.lineTo(r - skew * 0.5f, size.height)
                                skewPath.lineTo(-padH - skew * 0.5f, size.height)
                                skewPath.close()
                                drawPath(skewPath, Brush.horizontalGradient(listOf(palette.a, lerp(palette.a, palette.b, 0.35f))))
                            }
                        }
                        .padding(horizontal = 2.dp),
                ) {
                    Text(
                        text = if (isEm && fontSpec.accentItalic) w.text else formatNetherText(w.text, fontSpec),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = if (isEm) fontSpec.accentFamily else fontSpec.family,
                            fontWeight = if (isEm) fontSpec.accentWeight else fontSpec.weight,
                            fontStyle = if (isEm && fontSpec.accentItalic) FontStyle.Italic else FontStyle.Normal,
                            fontSize = wordFontSize,
                            letterSpacing = if (isEm) 0.sp else fontSpec.letterSpacingSp.sp,
                            color = when {
                                active -> darkInk
                                lit && isEm -> lerp(palette.ink, palette.a, 0.25f)
                                lit -> palette.ink
                                else -> palette.ink.copy(alpha = 0.44f)
                            },
                        ),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InlineAetherStrip(
    line: YumaLyricsLine,
    posMs: Long,
    subMode: AetherSubMode,
    accent: Color,
) {
    if (line.isInstrumental || line.text.isBlank()) {
        Text(
            text = "• • •",
            style = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White.copy(alpha = 0.6f)),
        )
        return
    }
    val words = remember(line) { buildEffectiveWords(line) }
    val lineDur = (line.endTimeMs - line.timeMs).coerceAtLeast(400L)
    val lineFrac = ((posMs - line.timeMs).toFloat() / lineDur.toFloat()).coerceIn(0f, 1f)
    val badge = when (subMode) {
        AetherSubMode.CONSTELLATIONS -> "✦"
        AetherSubMode.VERSE -> "¶"
        AetherSubMode.CONTINUOUS_LINE -> "✒"
        AetherSubMode.VINYL -> "◎"
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.drawBehind {
            if (subMode == AetherSubMode.CONTINUOUS_LINE) {
                val endX = size.width * lineFrac
                drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = Offset(0f, size.height - 1.dp.toPx()),
                    end = Offset(endX, size.height - 1.dp.toPx()),
                    strokeWidth = 3.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.88f),
                    start = Offset(0f, size.height - 1.dp.toPx()),
                    end = Offset(endX, size.height - 1.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(Color.White, radius = 2.4.dp.toPx(), center = Offset(endX, size.height - 1.dp.toPx()))
            }
        },
    ) {
        Text(
            text = badge,
            style = TextStyle(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = lerp(Color.White, accent, 0.35f),
            ),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.5.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            maxLines = 2,
        ) {
            words.forEach { w ->
                val active = posMs in w.startMs..(w.endMs + 120L)
                val lit = posMs > w.endMs + 120L
                Text(
                    text = w.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontFamily = FontFamily.Serif,
                        fontWeight = if (active || subMode == AetherSubMode.VERSE) FontWeight.ExtraBold else FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = when {
                            active -> Color.White
                            lit -> Color.White.copy(alpha = 0.86f)
                            else -> Color.White.copy(alpha = 0.44f)
                        },
                    ),
                    modifier = Modifier.graphicsLayer {
                        translationY = if (active) -1.5f else 0f
                    },
                )
            }
        }
    }
}

private fun List<LyricsEntry>.toInlineYumaLines(isSynced: Boolean): List<YumaLyricsLine> {
    if (isEmpty()) return emptyList()
    if (!isSynced) {
        val firstText = firstOrNull { !it.isInstrumental && it.text.isNotBlank() }?.text?.trim() ?: return emptyList()
        return listOf(
            YumaLyricsLine(
                timeMs = 0L,
                endTimeMs = 60_000L,
                text = firstText,
            )
        )
    }

    val mapped = ArrayList<YumaLyricsLine>(size)
    for (index in indices) {
        val entry = this[index]
        if (entry.time < 0L) continue
        val isInst = entry.isInstrumental || (entry.text.isBlank() && entry.words.isNullOrEmpty())
        val mappedWords = if (isInst) {
            emptyList()
        } else {
            entry.words
                ?.filter { !it.isBackground }
                ?.take(MAX_SYLLABLES_PER_LINE)
                ?.map { word ->
                    YumaLyricsWord(
                        text = if (word.text.length > 100) word.text.take(100) else word.text,
                        startMs = (word.startTime * 1000.0).roundToLong().coerceAtLeast(0L),
                        endMs = (word.endTime * 1000.0).roundToLong().coerceAtLeast(0L),
                        isBackground = false,
                    )
                }
                .orEmpty()
        }
        val nextTimeMs = getOrNull(index + 1)?.time
        val endTimeMs = when {
            mappedWords.isNotEmpty() -> mappedWords.last().endMs.coerceAtLeast(entry.time + 1L)
            entry.durationMs > 0L -> entry.time + entry.durationMs
            nextTimeMs != null && nextTimeMs > entry.time -> (nextTimeMs - 1L).coerceAtLeast(entry.time + 1L)
            else -> entry.time + 4000L
        }
        mapped.add(
            YumaLyricsLine(
                timeMs = entry.time,
                endTimeMs = endTimeMs,
                text = if (isInst) "" else entry.text.trim(),
                words = mappedWords,
                isInstrumental = isInst,
            )
        )
    }

    if (mapped.isEmpty()) return emptyList()
    val withBreaks = insertInstrumentalBreaks(mapped)
    val first = withBreaks.first()
    return if (!first.isInstrumental && first.timeMs > 0L) {
        buildList(withBreaks.size + 1) {
            add(
                YumaLyricsLine(
                    timeMs = 0L,
                    endTimeMs = first.timeMs,
                    text = "",
                    isInstrumental = true,
                )
            )
            addAll(withBreaks)
        }
    } else {
        withBreaks
    }
}

private fun findActiveYumaLineIndex(
    lines: List<YumaLyricsLine>,
    positionMs: Long,
): Int {
    if (lines.isEmpty()) return -1
    var low = 0
    var high = lines.lastIndex
    var result = -1
    while (low <= high) {
        val mid = (low + high) ushr 1
        if (lines[mid].timeMs <= positionMs) {
            result = mid
            low = mid + 1
        } else {
            high = mid - 1
        }
    }
    return result
}
