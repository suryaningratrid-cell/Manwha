/*
 * ZYX Music Player (2026)
 * Animated lyrics renderer — a native Compose implementation of NetherFlow's lyric stage
 * (GPL-3.0, https://github.com/volodya-rua/NetherFlow, see ZyxLyricsModel.kt for the port note).
 *
 * Rendering strategy: one Canvas, three visible lines (previous / current / next), the current
 * line drawn word by word with the style's motion vocabulary. Everything is a pure function of
 * the playback position, so seeking and paused states are exact.
 */

package app.zyx.music.zyx.lyrics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@androidx.compose.runtime.Immutable
data class ZyxLyricsStyleConfig(
    val animation: ZyxLyricsAnimation = ZyxLyricsAnimation.Sweep,
    val timingMode: ZyxLyricsTimingMode = ZyxLyricsTimingMode.Auto,
    val accentColor: Color = Color(0xFF7C5CFF),
    val textColor: Color = Color.White,
    val fontFamily: FontFamily? = null,
    val baseFontSizeSp: Float = 27f,
    val lineGapRatio: Float = 1.25f,
    val showPreviousLine: Boolean = true,
    val autoScroll: Boolean = true,
    val letterByLetter: Boolean = true,
)

data class ZyxLyricsStageState(
    val lines: List<ZyxLyricLine>,
    val activeIndex: Int,
    val positionSec: Double,
)

/**
 * @param lines the document, sorted by time and already carrying end times
 * @param positionMsProvider playback position in ms (including the user's sync offset)
 * @param onSeek called when a line is tapped
 */
@Composable
fun ZyxAnimatedLyrics(
    lines: List<ZyxLyricLine>,
    positionMsProvider: () -> Long,
    modifier: Modifier = Modifier,
    style: ZyxLyricsStyleConfig = ZyxLyricsStyleConfig(),
    isPlaying: Boolean = true,
    onSeek: (Long) -> Unit = {},
    pauseScrollLabel: String = "Resume autoscroll",
) {
    if (lines.isEmpty()) return
    val textMeasurer = rememberTextMeasurer()
    var frameNanos by remember { mutableStateOf(0L) }
    LaunchedEffect(lines, isPlaying) {
        var last = 0L
        while (isPlaying) {
            withFrameNanos { now ->
                if (now - last >= 16_000_000L) {
                    last = now
                    frameNanos = now
                }
            }
        }
    }

    // User drag pauses auto-scroll for a moment (same behaviour as Yuma's own lyrics view).
    var userScrollUntilMs by remember(lines) { mutableFloatStateOf(0f) }
    val nowMs = frameNanos / 1_000_000f
    val scrollPaused = userScrollUntilMs > nowMs

    val positionSec = positionMsProvider() / 1000.0
    val activeIndex = remember(lines, positionSec) { activeLineIndex(lines, positionSec) }
    val activeLine = lines.getOrNull(activeIndex)

    // Smooth animated offset: we keep the last "slot" and interpolate to the anchor.
    var scrollTarget by remember(lines) { mutableFloatStateOf(0f) }
    val scroll by animateFloatAsState(
        targetValue = scrollTarget,
        animationSpec = tween(420),
        label = "zyxLyricsScroll",
    )
    LaunchedEffect(activeIndex, scrollPaused) {
        if (!scrollPaused) scrollTarget = activeIndex.toFloat()
    }

    Box(modifier = modifier.clipToBounds()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(lines) {
                    detectTapGestures { offset ->
                        val viewport = size.height.toFloat()
                        val slot = slotHeightPx(viewport, style)
                        val centerY = viewport * 0.42f
                        val delta = offset.y - centerY
                        val srcIndex = (scroll + delta / slot).toInt().coerceIn(0, lines.lastIndex)
                        // Tapping the active line re-syncs; tapping another line seeks to it.
                        val target = lines.getOrNull(srcIndex) ?: return@detectTapGestures
                        userScrollUntilMs = nowMs + 26_000f
                        onSeek((target.startSec * 1000).toLong())
                    }
                }
        ) {
            frameNanos
            drawLyricsStage(
                lines = lines,
                activeIndex = activeIndex,
                scroll = scroll,
                positionSec = positionSec,
                style = style,
                textMeasurer = textMeasurer,
            )
        }

        AnimatedVisibility(
            visible = scrollPaused,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
        ) {
            Surface(
                onClick = { userScrollUntilMs = 0f },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shadowElevation = 6.dp,
            ) {
                Text(
                    text = pauseScrollLabel,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
        @Suppress("UNUSED_VARIABLE") val unused = activeLine
    }
}

internal fun activeLineIndex(lines: List<ZyxLyricLine>, positionSec: Double): Int {
    if (lines.isEmpty()) return 0
    var lo = 0
    var hi = lines.lastIndex
    var answer = 0
    while (lo <= hi) {
        val mid = (lo + hi) ushr 1
        if (lines[mid].startSec <= positionSec) {
            answer = mid
            lo = mid + 1
        } else {
            hi = mid - 1
        }
    }
    return answer
}

private fun slotHeightPx(viewport: Float, style: ZyxLyricsStyleConfig): Float =
    viewport * 0.30f * style.lineGapRatio

private fun DrawScope.drawLyricsStage(
    lines: List<ZyxLyricLine>,
    activeIndex: Int,
    scroll: Float,
    positionSec: Double,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val w = size.width
    val h = size.height
    if (w < 2f || h < 2f) return
    val slot = slotHeightPx(h, style)
    val centerY = h * 0.42f
    val baseFontPx = style.baseFontSizeSp.sp.toPx()
    val left = 20.dp.toPx()
    val right = w - 20.dp.toPx()
    val contentWidth = (right - left).coerceAtLeast(40f)

    // Distance window: draw everything within ~2.6 slots of the anchor.
    val from = (scroll - 2.6f).toInt().coerceAtLeast(0)
    val to = (scroll + 2.6f).toInt().coerceAtMost(lines.lastIndex)
    for (i in from..to) {
        val line = lines[i]
        val rel = i - scroll
        val y = centerY + rel * slot
        val isActive = i == activeIndex
        val distance = abs(rel)
        if (line.isInstrumental) {
            if (distance < 1.5f) drawInstrumentalDots(line, positionSec, y, w, style)
            continue
        }
        if (isActive) {
            drawActiveLine(
                line = line,
                positionSec = positionSec,
                centerY = y,
                left = left,
                maxWidth = contentWidth,
                baseFontPx = baseFontPx,
                style = style,
                textMeasurer = textMeasurer,
            )
        } else {
            if (!style.showPreviousLine && i < activeIndex) continue
            drawContextLine(
                line = line,
                y = y,
                distance = distance,
                left = left,
                maxWidth = contentWidth,
                baseFontPx = baseFontPx * 0.82f,
                style = style,
                textMeasurer = textMeasurer,
            )
        }
    }
}

private fun DrawScope.drawContextLine(
    line: ZyxLyricLine,
    y: Float,
    distance: Float,
    left: Float,
    maxWidth: Float,
    baseFontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val alphaBase = (0.34f - distance * 0.12f).coerceIn(0.08f, 0.34f)
    val layout = measureLine(textMeasurer, line.text, baseFontPx, maxWidth, style)
    val x = left + (maxWidth - layout.size.width).coerceAtLeast(0f) / 2f
    val dy = y - layout.size.height / 2f
    drawText(
        textLayoutResult = layout,
        color = style.textColor.copy(alpha = alphaBase),
        topLeft = Offset(x, dy),
    )
}

private fun DrawScope.drawInstrumentalDots(
    line: ZyxLyricLine,
    positionSec: Double,
    y: Float,
    w: Float,
    style: ZyxLyricsStyleConfig,
) {
    val progress = if (line.endSec > line.startSec) {
        ((positionSec - line.startSec) / (line.endSec - line.startSec)).toFloat().coerceIn(0f, 1f)
    } else 0f
    val r = 3.dp.toPx()
    val gap = 16.dp.toPx()
    val total = gap * 2
    val startX = w / 2f - total
    for (i in 0 until 5) {
        val lit = i / 4f <= progress
        drawCircle(
            color = if (lit) style.accentColor else style.textColor.copy(alpha = 0.22f),
            radius = r,
            center = Offset(startX + i * gap, y),
        )
    }
}

/* ------------------------------------------------------------------ active line */

private fun DrawScope.drawActiveLine(
    line: ZyxLyricLine,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    baseFontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val words = line.words.ifEmpty {
        ZyxWordTiming.estimate(line.startSec, line.endSec, line.text.split(Regex("\\s+")).filter(String::isNotBlank))
    }
    when (style.animation) {
        ZyxLyricsAnimation.Sweep -> drawSweepLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer)
        ZyxLyricsAnimation.Letters -> drawLettersLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer, wave = false)
        ZyxLyricsAnimation.Wave -> drawLettersLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer, wave = true)
        ZyxLyricsAnimation.Shatter -> drawShatterLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer)
        ZyxLyricsAnimation.Pop -> drawPopLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer)
        ZyxLyricsAnimation.Drift -> drawDriftLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer)
        ZyxLyricsAnimation.Tower -> drawTowerLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer)
        ZyxLyricsAnimation.Wall -> drawWallLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer)
        ZyxLyricsAnimation.Lens -> drawLensLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer)
        ZyxLyricsAnimation.Glow -> drawGlowLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer)
        ZyxLyricsAnimation.Aether -> drawAetherLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer)
        ZyxLyricsAnimation.Extreme -> drawExtremeLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer)
        ZyxLyricsAnimation.Hush -> drawHushLine(words, positionSec, centerY, left, maxWidth, baseFontPx, style, textMeasurer)
    }
}

private fun DrawScope.measureLine(
    textMeasurer: TextMeasurer,
    text: String,
    fontPx: Float,
    maxWidth: Float,
    style: ZyxLyricsStyleConfig,
): TextLayoutResult {
    val fontSize = fontPx.pxToSp(density)
    val tStyle = TextStyle(
        fontSize = fontSize,
        fontWeight = FontWeight.Bold,
        fontFamily = style.fontFamily,
        textAlign = TextAlign.Center,
        lineHeight = fontSize * 1.18f,
    )
    return textMeasurer.measure(
        text = AnnotatedString(text),
        style = tStyle,
        maxLines = 3,
        constraints = androidx.compose.ui.unit.Constraints(maxWidth = maxWidth.toInt().coerceAtLeast(1)),
    )
}

private fun Float.pxToSp(density: Float): TextUnit = (this / density).sp


/**
 * Draws a measured multi-word layout by re-rendering each word at its measured x offset.
 * DrawScope.drawText cannot recolour a laid-out paragraph per call, so this keeps the exact
 * layout while still allowing the dim/lit split and any alpha the styles need.
 */
private fun DrawScope.drawLayoutWords(
    textMeasurer: TextMeasurer,
    words: List<ZyxLyricWord>,
    layout: WordLayout,
    x0: Float,
    top: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    lit: Boolean,
    dy: Float = 0f,
) {
    val baselineY = top + layout.height - layout.ascent + dy
    for ((wi, word) in words.withIndex()) {
        drawWordText(
            textMeasurer = textMeasurer,
            text = word.text,
            fontPx = fontPx,
            style = style,
            color = if (lit) style.textColor else style.textColor.copy(alpha = 0.34f),
            x = x0 + layout.wordLeft[wi],
            baselineY = baselineY,
        )
    }
}

/* -- Sweep: the line's words are laid out and a soft clipped light runs across them. -- */

private fun DrawScope.drawSweepLine(
    words: List<ZyxLyricWord>,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val layout = layoutWords(textMeasurer, words, fontPx, maxWidth, style)
    val top = centerY - layout.height / 2f
    val x0 = left + max(layout.width - layout.contentWidth, 0f) / 2f
    drawLayoutWords(textMeasurer, words, layout, x0, top, fontPx, style, lit = false)
    // Lit part: everything fully sung, then the active word by its progress.
    val active = words.activeIndexAt(positionSec)
    if (active >= 0) {
        val progress = words[active].progressAt(positionSec)
        val cut = layout.wordLeft[active] + layout.wordWidth[active] * progress
        clipRect(left = 0f, top = top - fontPx, right = x0 + cut, bottom = top + layout.height + fontPx) {
            drawLayoutWords(textMeasurer, words, layout, x0, top, fontPx, style, lit = true)
        }
    }
}

/* -- Letters / Wave: each letter lights individually; Wave also bobs them. -- */

private fun DrawScope.drawLettersLine(
    words: List<ZyxLyricWord>,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
    wave: Boolean,
) {
    val layout = layoutWords(textMeasurer, words, fontPx, maxWidth, style)
    val x0 = left + max(layout.width - layout.contentWidth, 0f) / 2f
    var letterIndex = 0
    for ((wi, word) in words.withIndex()) {
        val len = word.text.length.coerceAtLeast(1)
        val baseX = x0 + layout.wordLeft[wi]
        val baselineY = centerY + layout.height / 2f - layout.ascent
        for (li in 0 until len) {
            val lit = (positionSec >= word.startSec + (word.endSec - word.startSec) * li / len)
            val bob = if (wave) {
                sin(((positionSec * 3.4 + letterIndex * 0.42) * Math.PI).toFloat()) * fontPx * 0.05f
            } else 0f
            drawWordText(
                textMeasurer = textMeasurer,
                text = word.text[li].toString(),
                fontPx = fontPx,
                style = style,
                color = if (lit) style.textColor else style.textColor.copy(alpha = 0.24f),
                x = baseX + layout.letterOffset[wi][li],
                baselineY = baselineY - bob,
                shadow = if (lit && word.isHighlight) Shadow(style.accentColor, Offset.Zero, 14f) else null,
            )
            letterIndex++
        }
    }
}

/* -- Shatter: letters fly in from a scatter as they are sung. -- */

private fun DrawScope.drawShatterLine(
    words: List<ZyxLyricWord>,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val layout = layoutWords(textMeasurer, words, fontPx, maxWidth, style)
    val x0 = left + max(layout.width - layout.contentWidth, 0f) / 2f
    var letterIndex = 0
    for ((wi, word) in words.withIndex()) {
        val len = word.text.length.coerceAtLeast(1)
        val baseX = x0 + layout.wordLeft[wi]
        val baselineY = centerY + layout.height / 2f - layout.ascent
        for (li in 0 until len) {
            val raw = word.progressAt(positionSec + (word.endSec - word.startSec) * (li - len) / (len * 2.0))
            val settled = easeOutCubic(raw)
            val scatter = shatterOffset(letterIndex)
            val dx = (1f - settled) * scatter[0] * fontPx
            val dy = (1f - settled) * scatter[1] * fontPx
            val rot = (1f - settled) * scatter[2]
            val alpha = 0.25f + 0.75f * settled
            withTransform({
                translate(dx, dy)
                rotate(rot, Offset(baseX + layout.letterOffset[wi][li], baselineY - fontPx / 2))
            }) {
                drawWordText(
                    textMeasurer = textMeasurer,
                    text = word.text[li].toString(),
                    fontPx = fontPx,
                    style = style,
                    color = if (settled > 0.98f) style.textColor else style.textColor.copy(alpha = alpha),
                    x = baseX + layout.letterOffset[wi][li],
                    baselineY = baselineY,
                )
            }
            letterIndex++
        }
    }
}

/* -- Pop: unsung words small & faint; the sung word pops with a springy scale. -- */

private fun DrawScope.drawPopLine(
    words: List<ZyxLyricWord>,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val layout = layoutWords(textMeasurer, words, fontPx, maxWidth, style)
    val x0 = left + max(layout.width - layout.contentWidth, 0f) / 2f
    for ((wi, word) in words.withIndex()) {
        val active = positionSec in word.startSec..word.endSec || (wi == words.lastIndex && positionSec > word.endSec)
        val on = positionSec >= word.startSec
        val scaleK = when {
            active -> 1.08f
            on -> 1f
            else -> 0.86f
        }
        val alpha = if (on) 1f else 0.35f
        val anchor = Offset(x0 + layout.wordLeft[wi] + layout.wordWidth[wi] / 2f, centerY)
        scale(scaleK, scaleK, anchor) {
            drawWordText(
                textMeasurer = textMeasurer,
                text = word.text,
                fontPx = fontPx,
                style = style,
                color = if (active && word.isHighlight) style.accentColor else style.textColor.copy(alpha = alpha),
                x = x0 + layout.wordLeft[wi],
                baselineY = centerY + layout.height / 2f - layout.ascent,
                shadow = if (active) Shadow(style.accentColor.copy(alpha = 0.9f), Offset.Zero, fontPx * 0.22f) else null,
            )
        }
    }
}

/* -- Drift: the line floats in space; the sung word lifts towards the viewer. -- */

private fun DrawScope.drawDriftLine(
    words: List<ZyxLyricWord>,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val layout = layoutWords(textMeasurer, words, fontPx, maxWidth, style)
    val x0 = left + max(layout.width - layout.contentWidth, 0f) / 2f
    val sway = sin(positionSec * 0.32 * Math.PI).toFloat() * fontPx * 0.05f
    for ((wi, word) in words.withIndex()) {
        val isNow = positionSec in word.startSec..word.endSec
        val lift = if (isNow) fontPx * 0.16f else 0f
        drawWordText(
            textMeasurer = textMeasurer,
            text = word.text,
            fontPx = fontPx * (if (isNow) 1.04f else 1f),
            style = style,
            color = style.textColor.copy(alpha = if (isNow) 1f else 0.5f),
            x = x0 + layout.wordLeft[wi] + sway,
            baselineY = centerY + layout.height / 2f - layout.ascent - lift,
        )
    }
}

/* -- Tower: words stacked, one per row, swinging gently in space. -- */

private fun DrawScope.drawTowerLine(
    words: List<ZyxLyricWord>,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val indent = 0.55f
    val rowH = fontPx * 0.94f
    val total = words.size * rowH
    var y = centerY - total / 2f + rowH / 2f - fontPx / 2f
    val sway = sin(positionSec * 0.26 * Math.PI).toFloat() * 0.05f
    for ((wi, word) in words.withIndex()) {
        val reveal = ((positionSec - word.startSec) / 0.35).toFloat().coerceIn(0f, 1f)
        val alpha = easeOutCubic(reveal)
        val shift = (1f - alpha) * -fontPx * 0.4f
        val x = left + maxWidth * (0.18f + (wi % 3) * indent * 0.55f) + shift
        rotate(sway * 60f * (wi % 2 * 2 - 1), Offset(x + fontPx * 2, y + rowH / 2)) {
            drawWordText(
                textMeasurer = textMeasurer,
                text = word.text,
                fontPx = fontPx * (1f + (wi % 4) * 0.04f),
                style = style,
                color = style.textColor.copy(alpha = alpha * (if (positionSec in word.startSec..word.endSec) 1f else 0.62f)),
                x = x,
                baselineY = y + rowH / 2,
                shadow = if (positionSec in word.startSec..word.endSec) {
                    Shadow(style.accentColor.copy(alpha = 0.8f), Offset.Zero, 18f)
                } else null,
            )
        }
        y += rowH
    }
}

/* -- Wall: a staggered wall of words; the sung one lifts on an accent block. -- */

private fun DrawScope.drawWallLine(
    words: List<ZyxLyricWord>,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val perRow = if (words.size > 4) 3 else 2
    val rows = (words.size + perRow - 1) / perRow
    val rowH = fontPx * 1.02f
    var y = centerY - rows * rowH / 2f + rowH / 2f
    var wi = 0
    for (row in 0 until rows) {
        val rowWords = words.drop(wi).take(perRow)
        val widths = rowWords.map { textMeasurer.measure(AnnotatedString(it.text), style = wordStyle(fontPx, style)).size.width.toFloat() }
        val gap = fontPx * 0.30f
        val rowWidth = widths.sum() + gap * (rowWords.size - 1)
        var x = left + (maxWidth - rowWidth) / 2f + (row % 2) * fontPx * 0.22f
        for (w in rowWords) {
            val isNow = positionSec in w.startSec..w.endSec
            val sung = positionSec >= w.startSec
            if (isNow) {
                drawRoundRect(
                    color = style.accentColor.copy(alpha = 0.9f),
                    topLeft = Offset(x - fontPx * 0.12f, y - rowH * 0.45f),
                    size = androidx.compose.ui.geometry.Size(
                        widths[rowWords.indexOf(w)] + fontPx * 0.24f,
                        rowH * 0.9f,
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(fontPx * 0.12f),
                )
            }
            drawWordText(
                textMeasurer = textMeasurer,
                text = w.text,
                fontPx = fontPx,
                style = style,
                color = when {
                    isNow -> Color.Black.copy(alpha = 0.9f)
                    sung -> style.textColor
                    else -> style.textColor.copy(alpha = 0.42f)
                },
                x = x,
                baselineY = y + rowH / 2f - fontPx * 0.34f,
            )
            x += widths[rowWords.indexOf(w)] + gap
            wi++
        }
        y += rowH
    }
}

/* -- Lens: the sung word nearest and big, the others smaller & turned away. -- */

private fun DrawScope.drawLensLine(
    words: List<ZyxLyricWord>,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val active = words.activeIndexAt(positionSec).coerceAtLeast(0)
    val gap = fontPx * 0.24f
    val widths = words.map { textMeasurer.measure(AnnotatedString(it.text), style = wordStyle(fontPx, style)).size.width.toFloat() }
    val totalNominal = widths.sum() + gap * (words.size - 1)
    var x = left + (maxWidth - min(totalNominal, maxWidth)) / 2f
    if (totalNominal > maxWidth) x = left
    for ((wi, word) in words.withIndex()) {
        val d = abs(wi - active).coerceAtMost(3)
        val k = when (d) {
            0 -> 1.5f
            1 -> 1.06f
            2 -> 0.86f
            else -> 0.7f
        }
        val alpha = when (d) {
            0 -> 1f
            1 -> 0.62f
            2 -> 0.4f
            else -> 0.25f
        }
        val anchorY = centerY + fontPx * 0.2f
        withTransform({
            translate(x + widths[wi] / 2f, anchorY)
            scale(k, k, Offset.Zero)
            rotate(min(d, 3) * -7f * if (wi < active) -1f else 1f, Offset.Zero)
            translate(-(x + widths[wi] / 2f), -anchorY)
        }) {
            drawWordText(
                textMeasurer = textMeasurer,
                text = word.text,
                fontPx = fontPx,
                style = style,
                color = if (d == 0) style.textColor else style.textColor.copy(alpha = alpha),
                x = x,
                baselineY = centerY - fontPx * 0.55f + fontPx * 0.85f,
            )
        }
        x += widths[wi] * (if (d == 0) 1.5f else 1f) * 0.96f + gap
    }
}

/* -- Glow: the whole line breathes with the word progress (ZYX original). -- */

private fun DrawScope.drawGlowLine(
    words: List<ZyxLyricWord>,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val layout = layoutWords(textMeasurer, words, fontPx, maxWidth, style)
    val x0 = left + max(layout.width - layout.contentWidth, 0f) / 2f
    val top = centerY - layout.height / 2f
    drawLayoutWords(textMeasurer, words, layout, x0, top, fontPx, style, lit = false)
    val active = words.activeIndexAt(positionSec)
    if (active < 0) return
    val progress = words[active].progressAt(positionSec)
    val cut = layout.wordLeft[active] + layout.wordWidth[active] * progress
    val glowColor = style.accentColor.copy(alpha = 0.55f)
    clipRect(left = 0f, top = top - fontPx, right = x0 + cut, bottom = top + layout.height + fontPx) {
        // Soft bloom drawn from the same text, several passes.
        for (pass in 3 downTo 1) {
            for ((wi, word) in words.withIndex()) {
                drawWordText(
                    textMeasurer = textMeasurer,
                    text = word.text,
                    fontPx = fontPx,
                    style = style,
                    color = glowColor.copy(alpha = 0.10f * pass),
                    x = x0 + layout.wordLeft[wi],
                    baselineY = top + layout.height - layout.ascent,
                    shadow = Shadow(glowColor, Offset.Zero, fontPx * 0.5f * pass),
                )
            }
        }
        drawLayoutWords(textMeasurer, words, layout, x0, top, fontPx, style, lit = true)
    }
}

/* ------------------------------------------------------------------ helpers */

private data class WordLayout(
    val dim: TextLayoutResult,
    val lit: TextLayoutResult,
    val width: Float,
    val contentWidth: Float,
    val height: Float,
    val ascent: Float,
    val wordLeft: FloatArray,
    val wordWidth: FloatArray,
    val letterOffset: Array<FloatArray>,
)

private fun DrawScope.wordStyle(fontPx: Float, style: ZyxLyricsStyleConfig) = TextStyle(
    fontSize = fontPx.pxToSp(density),
    fontWeight = FontWeight.Bold,
    fontFamily = style.fontFamily,
)

/* -- Aether: cinematic line — dark nebula behind, letters rise with a soft focus pull. -- */

private fun DrawScope.drawAetherLine(
    words: List<ZyxLyricWord>,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val layout = layoutWords(textMeasurer, words, fontPx, maxWidth, style)
    val top = centerY - layout.height / 2f
    val x0 = left + max(layout.width - layout.contentWidth, 0f) / 2f
    val active = words.activeIndexAt(positionSec)
    val progress = if (active >= 0) words[active].progressAt(positionSec) else 0f

    // Nebula: three soft blobs that drift with the sung progress; cheap radial gradients.
    val pulse = 0.35f + progress * 0.5f
    val cx = x0 + layout.width * 0.5f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(style.accentColor.copy(alpha = 0.16f * pulse), Color.Transparent),
            center = Offset(cx, top + layout.height * 0.4f),
            radius = layout.width * 0.75f,
        ),
        radius = layout.width * 0.75f,
        center = Offset(cx, top + layout.height * 0.4f),
    )
    drawLayoutWords(textMeasurer, words, layout, x0, top, fontPx, style, lit = false)
    if (active >= 0) {
        // Focus pull: the active word lifts a few px and is drawn fully lit.
        val lift = (1f - progress) * fontPx * 0.16f
        clipRect(
            left = 0f,
            top = top - fontPx,
            right = x0 + layout.wordLeft[active] + layout.wordWidth[active] * progress,
            bottom = top + layout.height + fontPx,
        ) {
            drawLayoutWords(textMeasurer, words, layout, x0, top - lift, fontPx, style, lit = true, dy = -lift)
        }
    }
    // Thin horizon line that fills as the line is sung.
    val hy = top + layout.height + fontPx * 0.55f
    drawLine(
        color = style.accentColor.copy(alpha = 0.18f),
        start = Offset(x0, hy),
        end = Offset(x0 + layout.width, hy),
        strokeWidth = 1.2f,
    )
    val sung = if (words.isEmpty()) progress else words.count { it.startSec < positionSec }.toFloat() / words.size
    drawLine(
        brush = Brush.horizontalGradient(
            listOf(style.accentColor, style.accentColor.copy(alpha = 0.1f)),
        ),
        start = Offset(x0, hy),
        end = Offset(x0 + layout.width * sung.coerceIn(0f, 1f), hy),
        strokeWidth = 2.2f,
    )
}

/* -- Extreme (NetherFlow): the line flies in from depth and snaps into place word by word. -- */

private fun DrawScope.drawExtremeLine(
    words: List<ZyxLyricWord>,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val layout = layoutWords(textMeasurer, words, fontPx, maxWidth, style)
    val top = centerY - layout.height / 2f
    val x0 = left + max(layout.width - layout.contentWidth, 0f) / 2f
    val baselineY = centerY + layout.height / 2f - layout.ascent
    for ((wi, word) in words.withIndex()) {
        val t = word.progressAt(positionSec)
        if (t <= 0f) continue
        // Depth entry: 1.9x -> 1.0x over the first 30% of the word, then settle.
        val ease = easeOutCubic((t / 0.3f).coerceIn(0f, 1f))
        val settle = 1f - ease
        val scaleK = 1f + settle * 0.85f
        val alpha = (t * 1.6f).coerceIn(0f, 1f)
        val dy = settle * -fontPx * 0.55f
        val anchor = Offset(x0 + layout.wordLeft[wi] + layout.wordWidth[wi] / 2f, baselineY - fontPx * 0.35f)
        withTransform({ rotate(settle * 18f, anchor) }) {
            scale(scaleK, scaleK, anchor) {
                drawWordText(
                    textMeasurer = textMeasurer,
                    text = word.text,
                    fontPx = fontPx,
                    style = style,
                    color = (if (t >= 0.3f) style.textColor else style.accentColor).copy(alpha = alpha),
                    x = x0 + layout.wordLeft[wi],
                    baselineY = baselineY + dy,
                    shadow = if (t >= 0.3f) Shadow(style.accentColor.copy(alpha = 0.35f), Offset.Zero, fontPx * 0.14f) else null,
                )
            }
        }
    }
    // Trailing shock line under the newest word.
    val active = words.activeIndexAt(positionSec)
    if (active >= 0) {
        val wx = x0 + layout.wordLeft[active]
        val wy = top + layout.height + fontPx * 0.35f
        drawLine(
            color = style.accentColor.copy(alpha = 0.6f),
            start = Offset(wx, wy),
            end = Offset(wx + layout.wordWidth[active], wy),
            strokeWidth = 2.4f,
        )
    }
}

/* -- Hush (NetherFlow): quiet minimal fade, the whole line lit softly with a hairline underline. -- */

private fun DrawScope.drawHushLine(
    words: List<ZyxLyricWord>,
    positionSec: Double,
    centerY: Float,
    left: Float,
    maxWidth: Float,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    textMeasurer: TextMeasurer,
) {
    val layout = layoutWords(textMeasurer, words, fontPx, maxWidth, style)
    val top = centerY - layout.height / 2f
    val x0 = left + max(layout.width - layout.contentWidth, 0f) / 2f
    val active = words.activeIndexAt(positionSec)
    val start = words.firstOrNull()?.startSec ?: 0.0
    val end = words.lastOrNull()?.endSec ?: (start + 1.0)
    val lineT = ((positionSec - start) / (end - start).coerceAtLeast(0.1)).toFloat().coerceIn(0f, 1f)
    drawLayoutWords(textMeasurer, words, layout, x0, top, fontPx, style, lit = false)
    if (active >= 0) {
        clipRect(
            left = 0f,
            top = top - fontPx,
            right = x0 + layout.wordLeft[active] + layout.wordWidth[active] * words[active].progressAt(positionSec),
            bottom = top + layout.height + fontPx,
        ) {
            drawLayoutWords(textMeasurer, words, layout, x0, top, fontPx, style, lit = true)
        }
    }
    val uy = top + layout.height + fontPx * 0.42f
    drawLine(
        color = style.textColor.copy(alpha = 0.10f),
        start = Offset(x0, uy),
        end = Offset(x0 + layout.width, uy),
        strokeWidth = 1f,
    )
    drawLine(
        color = style.textColor.copy(alpha = 0.45f),
        start = Offset(x0, uy),
        end = Offset(x0 + layout.width * lineT, uy),
        strokeWidth = 1.4f,
    )
}

/**
 * Lays out the words of a line as a single centred paragraph and remembers where each word
 * starts. Letter offsets are measured with the same style so Letters/Shatter line up exactly.
 */
private fun DrawScope.layoutWordsX(
    textMeasurer: TextMeasurer,
    words: List<ZyxLyricWord>,
    fontPx: Float,
    maxWidth: Float,
    style: ZyxLyricsStyleConfig,
): WordLayout {
    val text = words.joinToString(" ") { it.text }
    val full = textMeasurer.measure(
        text = AnnotatedString(text),
        style = TextStyle(
            fontSize = fontPx.pxToSp(density),
            fontWeight = FontWeight.Bold,
            fontFamily = style.fontFamily,
            lineHeight = (fontPx * 1.16f).pxToSp(density),
        ),
        constraints = androidx.compose.ui.unit.Constraints(maxWidth = maxWidth.toInt().coerceAtLeast(1)),
    )
    val dim = full
    val left = FloatArray(words.size)
    val width = FloatArray(words.size)
    val letterOffset = Array(words.size) { FloatArray(words[it].text.length) }
    var cursor = 0
    for ((i, w) in words.withIndex()) {
        val startIndex = text.indexOf(w.text, cursor).coerceAtLeast(cursor)
        cursor = startIndex + w.text.length
        val r = full.getBoundingBox(startIndex)
        left[i] = r.left
        width[i] = r.width
        for (li in w.text.indices) {
            letterOffset[i][li] = if (li == 0) 0f else {
                textMeasurer.measure(AnnotatedString(w.text.substring(0, li)), style = wordStyle(fontPx, style)).size.width.toFloat()
            }
        }
    }
    return WordLayout(
        dim = dim,
        lit = full,
        width = full.size.width.toFloat(),
        contentWidth = full.size.width.toFloat(),
        height = full.size.height.toFloat(),
        ascent = full.firstBaseline,
        wordLeft = left,
        wordWidth = width,
        letterOffset = letterOffset,
    )
}

private fun DrawScope.layoutWords(
    textMeasurer: TextMeasurer,
    words: List<ZyxLyricWord>,
    fontPx: Float,
    maxWidth: Float,
    style: ZyxLyricsStyleConfig,
): WordLayout = layoutWordsX(textMeasurer, words, fontPx, maxWidth, style)

private fun DrawScope.drawWordText(
    textMeasurer: TextMeasurer,
    text: String,
    fontPx: Float,
    style: ZyxLyricsStyleConfig,
    color: Color,
    x: Float,
    baselineY: Float,
    shadow: Shadow? = null,
) {
    val layout = textMeasurer.measure(
        text = AnnotatedString(text),
        style = TextStyle(
            fontSize = fontPx.pxToSp(density),
            fontWeight = FontWeight.Bold,
            fontFamily = style.fontFamily,
        ),
    )
    drawText(
        textLayoutResult = layout,
        color = color,
        topLeft = Offset(x, baselineY - layout.firstBaseline),
        shadow = shadow,
    )
}

@Suppress("unused")
private fun DrawScope.debugStroke() {
    drawRect(color = Color.Red, style = Stroke(1f), size = size)
    val r = Rect(0f, 0f, size.width, size.height)
    @Suppress("UNUSED_VARIABLE") val unused = r
}
