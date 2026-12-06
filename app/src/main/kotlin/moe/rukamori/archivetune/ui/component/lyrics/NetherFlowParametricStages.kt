/*
 * Noctyra Music — NetherFlow 27-Stage Lyrics Engine (Deck + 3D Parametric `PLACE` Stages)
 * Ported from volodya-rua/NetherFlow (`index.html`: `LANIMS`, `SELF_LAID`, `PLACE`, `CURVES`, `orbitPlace`).
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.component.lyrics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.isActive
import moe.rukamori.archivetune.constants.NetherFlowSubEffect

private fun formatNetherText(raw: String, fontSpec: NetherFlowFontSpec): String =
    if (fontSpec.uppercase) raw.uppercase(Locale.ROOT) else raw

private fun lyricEmojiFor(text: String): String {
    val l = text.lowercase(Locale.ROOT)
    return when {
        "fire" in l || "burn" in l || "flame" in l || "hot" in l -> "🔥"
        "love" in l || "heart" in l || "kiss" in l || "baby" in l -> "❤️‍🔥"
        "night" in l || "moon" in l || "dream" in l || "sleep" in l -> "🌙"
        "star" in l || "sky" in l || "shine" in l || "light" in l -> "✨"
        "cry" in l || "tear" in l || "rain" in l || "sad" in l -> "🌧️"
        "dance" in l || "party" in l || "move" in l || "beat" in l -> "🪩"
        "fly" in l || "high" in l || "wing" in l -> "🕊️"
        "time" in l || "wait" in l || "hour" in l -> "⏳"
        "world" in l || "earth" in l || "ocean" in l || "sea" in l -> "🌊"
        else -> listOf("⚡", "✦", "🔮", "🎵", "💫", "🌌")[abs(text.hashCode()) % 6]
    }
}

private fun backOutEase(x: Float): Float {
    val t = x.coerceIn(0f, 1f) - 1f
    val c1 = 1.70158f
    val c3 = c1 + 1f
    return 1f + c3 * t * t * t + c1 * t * t
}

/**
 * Renders the 9 extended Deck/Poster stages (`CLASSIC`, `DRIFT`, `FISHEYE`, `FISHEYE_EMOJI`,
 * `EMOJI_STACK`, `WAVE`, `SHATTER`, `TUNNEL`, `CUBE`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NetherFlowExtendedDeckStage(
    style: NetherFlowSubEffect,
    prevLine: YumaLyricsLine?,
    line: YumaLyricsLine,
    nextLine: YumaLyricsLine?,
    words: List<YumaLyricsWord>,
    posMs: Long,
    baseFontSp: TextUnit,
    palette: NetherFlowMoodPalette,
    fontSpec: NetherFlowFontSpec,
    darkBlockInk: Color,
    phase: Float,
    onSeek: (Long) -> Unit,
) {
    val activeWordIdx = remember(words, posMs) {
        val idx = words.indexOfLast { posMs >= it.startMs }
        if (idx >= 0) idx else 0
    }
    val lineDur = (line.endTimeMs - line.timeMs).coerceAtLeast(500L)
    val lineFrac = ((posMs - line.timeMs).toFloat() / lineDur.toFloat()).coerceIn(0f, 1f)

    when (style) {
        NetherFlowSubEffect.CLASSIC -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
                modifier = Modifier.fillMaxWidth(),
            ) {
                prevLine?.takeIf { !it.isInstrumental && it.text.isNotBlank() }?.let { prev ->
                    Text(
                        text = formatNetherText(prev.text, fontSpec),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontFamily = fontSpec.family,
                            fontWeight = fontSpec.weight,
                            fontSize = (baseFontSp.value * 0.50f).sp,
                            color = palette.ink.copy(alpha = 0.24f),
                        ),
                        modifier = Modifier.clickable { onSeek(prev.timeMs) },
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    words.forEach { w ->
                        NetherFlowDeckWordChip(w, posMs, baseFontSp, palette, fontSpec, darkBlockInk)
                    }
                }
                NetherFlowTranslationCaption(line = line, textColor = palette.ink, centered = true)
                nextLine?.takeIf { !it.isInstrumental && it.text.isNotBlank() }?.let { nxt ->
                    Text(
                        text = formatNetherText(nxt.text, fontSpec),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontFamily = fontSpec.family,
                            fontWeight = fontSpec.weight,
                            fontSize = (baseFontSp.value * 0.52f).sp,
                            color = palette.ink.copy(alpha = 0.32f),
                        ),
                        modifier = Modifier.clickable { onSeek(nxt.timeMs) },
                    )
                }
            }
        }

        NetherFlowSubEffect.DRIFT -> {
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                modifier = Modifier.fillMaxWidth(),
            ) {
                words.chunked(2).forEachIndexed { rowIdx, pair ->
                    val dir = if (rowIdx % 2 == 0) 1f else -1f
                    val driftX = sin(phase * 1.4f + rowIdx * 0.9f) * 18f * dir + (0.5f - lineFrac) * 26f * dir
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.offset { IntOffset(driftX.roundToInt(), 0) },
                    ) {
                        pair.forEach { w ->
                            NetherFlowDeckWordChip(w, posMs, baseFontSp, palette, fontSpec, darkBlockInk)
                        }
                    }
                }
                NetherFlowTranslationCaption(line = line, textColor = palette.ink)
            }
        }

        NetherFlowSubEffect.FISHEYE, NetherFlowSubEffect.FISHEYE_EMOJI -> {
            val withEmoji = style == NetherFlowSubEffect.FISHEYE_EMOJI
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (withEmoji) {
                    Text(
                        text = lyricEmojiFor(line.text),
                        fontSize = 42.sp,
                        modifier = Modifier.graphicsLayer {
                            val b = 1f + 0.14f * sin(phase * 3.5f)
                            scaleX = b
                            scaleY = b
                        },
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    words.forEachIndexed { idx, w ->
                        val dist = abs(idx - activeWordIdx).toFloat()
                        // Barrel lens magnification curve: 1.30x at optical center, tapering toward periphery
                        val barrelScale = (1.30f / (1f + 0.28f * dist * dist)).coerceIn(0.66f, 1.30f)
                        val tiltY = ((idx - activeWordIdx) * 8f).coerceIn(-28f, 28f)
                        Box(
                            modifier = Modifier.graphicsLayer {
                                scaleX = barrelScale
                                scaleY = barrelScale
                                rotationY = tiltY
                                cameraDistance = 12f * density
                            },
                        ) {
                            NetherFlowDeckWordChip(
                                word = w,
                                posMs = posMs,
                                fontSize = (baseFontSp.value * 0.90f).sp,
                                palette = palette,
                                fontSpec = fontSpec,
                                darkBlockInk = darkBlockInk,
                            )
                        }
                    }
                }
                NetherFlowTranslationCaption(line = line, textColor = palette.ink, centered = true)
            }
        }

        NetherFlowSubEffect.EMOJI_STACK -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                modifier = Modifier.fillMaxWidth(),
            ) {
                val emoji = remember(line.text) { lyricEmojiFor(line.text) }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(emoji, fontSize = 26.sp)
                    Text(emoji, fontSize = 36.sp)
                    Text(emoji, fontSize = 26.sp)
                }
                Spacer(Modifier.height(4.dp))
                words.forEachIndexed { idx, w ->
                    val scale = if (idx % 3 == 0) 1.12f else 0.96f
                    NetherFlowDeckWordChip(
                        word = w,
                        posMs = posMs,
                        fontSize = (baseFontSp.value * scale * 0.92f).sp,
                        palette = palette,
                        fontSpec = fontSpec,
                        darkBlockInk = darkBlockInk,
                    )
                }
                NetherFlowTranslationCaption(line = line, textColor = palette.ink, centered = true)
            }
        }

        NetherFlowSubEffect.WAVE -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    words.forEachIndexed { idx, w ->
                        val bobY = sin(phase * 3.6f + idx * 0.85f) * 12f
                        val tiltZ = cos(phase * 3.6f + idx * 0.85f) * 4.5f
                        Box(
                            modifier = Modifier.graphicsLayer {
                                translationY = bobY
                                rotationZ = tiltZ
                            },
                        ) {
                            NetherFlowDeckWordChip(w, posMs, baseFontSp, palette, fontSpec, darkBlockInk)
                        }
                    }
                }
                NetherFlowTranslationCaption(line = line, textColor = palette.ink, centered = true)
            }
        }

        NetherFlowSubEffect.SHATTER -> {
            // Words snap in from shattered angles as sung, and blow apart at the tail of the line
            val leaveFrac = ((lineFrac - 0.86f) / 0.14f).coerceIn(0f, 1f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    words.forEachIndexed { idx, w ->
                        val sinceWord = (posMs - w.startMs).toFloat()
                        val assemble = if (sinceWord < 0f) 0f else backOutEase((sinceWord / 340f).coerceIn(0f, 1f))
                        val seed = (idx * 73 + 19)
                        val dirX = if (seed % 2 == 0) 1f else -1f
                        val dirY = if ((seed / 2) % 2 == 0) -1f else 1f
                        val preScatter = 1f - assemble
                        val explode = leaveFrac * leaveFrac
                        Box(
                            modifier = Modifier.graphicsLayer {
                                translationX = dirX * (preScatter * 28f + explode * 140f)
                                translationY = dirY * (preScatter * 22f + explode * 110f)
                                rotationZ = dirX * (preScatter * 14f + explode * 36f)
                                val sc = (0.82f + 0.18f * assemble) * (1f - 0.35f * explode)
                                scaleX = sc
                                scaleY = sc
                                alpha = (0.35f + 0.65f * assemble) * (1f - explode)
                            },
                        ) {
                            NetherFlowDeckWordChip(w, posMs, baseFontSp, palette, fontSpec, darkBlockInk)
                        }
                    }
                }
                NetherFlowTranslationCaption(line = line, textColor = palette.ink, centered = true)
            }
        }

        NetherFlowSubEffect.TUNNEL -> {
            // Concentric Z-depth zoom: upcoming line small in center, current line sharp, previous zooming past viewer
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                nextLine?.takeIf { !it.isInstrumental && it.text.isNotBlank() }?.let { nxt ->
                    Text(
                        text = formatNetherText(nxt.text, fontSpec),
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontFamily = fontSpec.family,
                            fontWeight = fontSpec.weight,
                            fontSize = (baseFontSp.value * 0.56f).sp,
                            color = palette.b.copy(alpha = 0.24f + 0.20f * lineFrac),
                        ),
                        modifier = Modifier.graphicsLayer {
                            val s = 0.52f + 0.32f * lineFrac
                            scaleX = s
                            scaleY = s
                        },
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        val s = 0.90f + 0.28f * lineFrac
                        scaleX = s
                        scaleY = s
                        alpha = (1f - ((lineFrac - 0.88f) / 0.12f).coerceIn(0f, 1f))
                    },
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        words.forEach { w ->
                            NetherFlowDeckWordChip(w, posMs, baseFontSp, palette, fontSpec, darkBlockInk)
                        }
                    }
                    NetherFlowTranslationCaption(line = line, textColor = palette.ink, centered = true)
                }
            }
        }

        else -> {
            // CUBE: 3D rotating prism faces (top = prevLine, front = currentLine, bottom = nextLine)
            val rotX = (0.5f - lineFrac) * 26f
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationX = rotX
                        rotationY = sin(phase) * 7f
                        cameraDistance = 16f * density
                    },
            ) {
                prevLine?.takeIf { !it.isInstrumental && it.text.isNotBlank() }?.let { prev ->
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                rotationX = 58f
                                transformOrigin = TransformOrigin(0.5f, 1f)
                                alpha = 0.30f
                                cameraDistance = 14f * density
                            }
                            .clickable { onSeek(prev.timeMs) },
                    ) {
                        Text(
                            text = formatNetherText(prev.text, fontSpec),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                fontFamily = fontSpec.family,
                                fontWeight = fontSpec.weight,
                                fontSize = (baseFontSp.value * 0.62f).sp,
                                color = palette.ink,
                            ),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .drawBehind {
                            drawRect(palette.bg.copy(alpha = 0.42f))
                            drawRect(
                                brush = Brush.linearGradient(listOf(palette.a.copy(alpha = 0.45f), palette.b.copy(alpha = 0.45f))),
                                style = Stroke(width = 1.5.dp.toPx()),
                            )
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        words.forEach { w ->
                            NetherFlowDeckWordChip(w, posMs, baseFontSp, palette, fontSpec, darkBlockInk)
                        }
                    }
                }

                nextLine?.takeIf { !it.isInstrumental && it.text.isNotBlank() }?.let { nxt ->
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                rotationX = -58f
                                transformOrigin = TransformOrigin(0.5f, 0f)
                                alpha = 0.34f
                                cameraDistance = 14f * density
                            }
                            .clickable { onSeek(nxt.timeMs) },
                    ) {
                        Text(
                            text = formatNetherText(nxt.text, fontSpec),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                fontFamily = fontSpec.family,
                                fontWeight = fontSpec.weight,
                                fontSize = (baseFontSp.value * 0.62f).sp,
                                color = palette.ink,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun NetherFlowDeckWordChip(
    word: YumaLyricsWord,
    posMs: Long,
    fontSize: TextUnit,
    palette: NetherFlowMoodPalette,
    fontSpec: NetherFlowFontSpec,
    darkBlockInk: Color,
) {
    val dur = (word.endMs - word.startMs).coerceAtLeast(90L)
    val rawProgress = ((posMs - word.startMs).toFloat() / dur.toFloat()).coerceIn(0f, 1f)
    val isCurrentlySung = posMs >= word.startMs && posMs <= word.endMs + 140L
    val isPast = posMs > word.endMs + 140L
    val skewPath = remember { Path() }

    val displayColor = when {
        isCurrentlySung -> darkBlockInk
        isPast -> palette.ink
        else -> palette.ink.copy(alpha = 0.32f)
    }

    Box(
        modifier = Modifier
            .drawBehind {
                if (isCurrentlySung) {
                    val sweep = (0.28f + 0.72f * rawProgress).coerceIn(0f, 1f)
                    val padH = 6.dp.toPx()
                    val padV = 2.dp.toPx()
                    val skewX = 5.dp.toPx()
                    val left = -padH
                    val right = -padH + (size.width + padH * 2f) * sweep
                    val top = -padV
                    val bottom = size.height + padV
                    skewPath.reset()
                    skewPath.moveTo(left + skewX, top)
                    skewPath.lineTo(right + skewX, top)
                    skewPath.lineTo(right - skewX * 0.5f, bottom)
                    skewPath.lineTo(left - skewX * 0.5f, bottom)
                    skewPath.close()
                    drawPath(
                        path = skewPath,
                        brush = Brush.horizontalGradient(listOf(palette.a, lerp(palette.a, palette.b, 0.38f))),
                    )
                }
            }
            .padding(horizontal = 3.dp, vertical = 1.dp),
    ) {
        Text(
            text = formatNetherText(word.text, fontSpec),
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                fontFamily = fontSpec.family,
                fontWeight = fontSpec.weight,
                fontSize = fontSize,
                lineHeight = (fontSize.value * 1.04f).sp,
                letterSpacing = if (fontSpec.name == "Mono") 0.sp else (-0.7).sp,
                color = displayColor,
            ),
        )
    }
}

private data class ParametricGlyph(
    val charText: String,
    val wordIdx: Int,
    val charIndexInLine: Int,
    val s: Float,
    val startMs: Long,
    val endMs: Long,
    val homeX: Float,
    val homeY: Float,
    val orbitPhase: Float,
    val orbitSpeed: Float,
    val orbitRadius: Float,
    val orbitIncl: Float,
    val orbitAzim: Float,
    val spin: Float,
)

private data class DrawableItem3D(
    val z: Float,
    val x: Float,
    val y: Float,
    val rotDeg: Float,
    val scaleX: Float,
    val scaleY: Float,
    val alpha: Float,
    val lit: Boolean,
    val active: Boolean,
    val layout: TextLayoutResult,
)

/**
 * Direct port of NetherFlow's 14 `SELF_LAID` 3D Parametric `PLACE` stages:
 * `SPIRAL`, `FIREWORKS`, `SWARM`, `BLACK_HOLE`, `CYLINDER`, `GLOBE`, `HELIX`, `DNA`,
 * `TORNADO`, `KNOT`, `MOBIUS`, `RIBBON`, `ORBIT`, `ATOM`.
 */
@Composable
internal fun NetherFlowParametricStage(
    style: NetherFlowSubEffect,
    line: YumaLyricsLine,
    nextLine: YumaLyricsLine?,
    words: List<YumaLyricsWord>,
    posMsProvider: () -> Long,
    palette: NetherFlowMoodPalette,
    fontSpec: NetherFlowFontSpec,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    var smoothOff by remember(line.timeMs, style) { mutableFloatStateOf(0f) }
    var elapsedSec by remember(style) { mutableFloatStateOf(0f) }

    LaunchedEffect(line.timeMs, style) {
        var prevNanos = withFrameNanos { it }
        while (isActive) {
            val now = withFrameNanos { it }
            val dt = ((now - prevNanos) / 1_000_000_000f).coerceIn(0f, 0.08f)
            prevNanos = now
            elapsedSec += dt
        }
    }

    val glyphFontSp = when (style) {
        NetherFlowSubEffect.CYLINDER,
        NetherFlowSubEffect.ORBIT,
        NetherFlowSubEffect.ATOM -> 26.sp
        NetherFlowSubEffect.FIREWORKS,
        NetherFlowSubEffect.SWARM -> 27.sp
        else -> 24.sp
    }

    val baseTextStyle = remember(fontSpec, glyphFontSp) {
        TextStyle(
            fontFamily = fontSpec.family,
            fontWeight = fontSpec.weight,
            fontSize = glyphFontSp,
        )
    }
    val centerOrbStyle = remember(fontSpec) {
        TextStyle(
            fontFamily = fontSpec.family,
            fontWeight = FontWeight.Black,
            fontSize = 36.sp,
        )
    }

    // Pre-build character stream & word stream with home positions & deterministic orbital seeds
    val glyphs = remember(line, words, fontSpec) {
        val list = ArrayList<ParametricGlyph>()
        val stepPx = 22f
        val perRow = 14
        var cursorS = 0f
        var charCounter = 0
        words.forEachIndexed { wIdx, w ->
            val formatted = formatNetherText(w.text, fontSpec)
            val chars = if (wIdx < words.lastIndex) "$formatted " else formatted
            val dur = (w.endMs - w.startMs).coerceAtLeast(80L)
            chars.forEachIndexed { cIdx, ch ->
                val row = charCounter / perRow
                val col = charCounter % perRow
                val hx = (col - (perRow - 1) * 0.5f) * stepPx
                val hy = (row - 1f) * 36f
                val seed = (charCounter * 131 + wIdx * 37 + 17)
                val cStart = w.startMs + (dur * cIdx) / chars.length.coerceAtLeast(1)
                val cEnd = w.startMs + (dur * (cIdx + 1)) / chars.length.coerceAtLeast(1)
                list += ParametricGlyph(
                    charText = ch.toString(),
                    wordIdx = wIdx,
                    charIndexInLine = charCounter,
                    s = cursorS,
                    startMs = cStart,
                    endMs = cEnd,
                    homeX = hx,
                    homeY = hy,
                    orbitPhase = (seed % 628) / 100f,
                    orbitSpeed = 0.75f + (seed % 90) / 100f,
                    orbitRadius = 95f + (seed % 140).toFloat(),
                    orbitIncl = -1.1f + (seed % 220) / 100f,
                    orbitAzim = (seed % 314) / 100f,
                    spin = (if (seed % 2 == 0) 1f else -1f) * (1.2f + (seed % 180) / 100f),
                )
                cursorS += if (ch == ' ') stepPx * 0.65f else stepPx
                charCounter++
            }
        }
        list
    }

    val nextGlyphs = remember(nextLine, fontSpec) {
        val nxt = nextLine?.takeIf { !it.isInstrumental && it.text.isNotBlank() }?.text ?: return@remember emptyList()
        val formatted = formatNetherText(nxt, fontSpec)
        formatted.take(42).mapIndexed { idx, ch -> idx * 22f to ch.toString() }
    }

    val glyphLayouts = remember(glyphs, baseTextStyle) {
        glyphs.map { g -> measurer.measure(g.charText, baseTextStyle) }
    }
    val nextGlyphLayouts = remember(nextGlyphs, baseTextStyle) {
        nextGlyphs.map { (_, ch) -> measurer.measure(ch, baseTextStyle.copy(fontSize = 19.sp)) }
    }
    val wordLayouts = remember(words, fontSpec, baseTextStyle) {
        words.map { w -> measurer.measure(formatNetherText(w.text, fontSpec), baseTextStyle) }
    }
    val centerWordLayouts = remember(words, fontSpec, centerOrbStyle) {
        words.map { w -> measurer.measure(formatNetherText(w.text, fontSpec), centerOrbStyle) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val tSec = elapsedSec // trigger 60/120fps redraw
            val posMs = posMsProvider()
            val cx = size.width * 0.5f
            val cy = size.height * 0.46f
            val minDim = size.minDimension
            val R = minDim * 0.32f
            val eye = 980f

            // Compute sung arc-length target (`sungTo(s)`)
            var targetOff = 0f
            for (g in glyphs) {
                if (posMs >= g.endMs) {
                    targetOff = g.s
                } else if (posMs >= g.startMs) {
                    val f = ((posMs - g.startMs).toFloat() / (g.endMs - g.startMs).coerceAtLeast(1L)).coerceIn(0f, 1f)
                    targetOff = g.s + f * 22f
                    break
                } else {
                    break
                }
            }
            smoothOff += (targetOff - smoothOff) * 0.14f

            val drawQueue = ArrayList<DrawableItem3D>(glyphs.size + 16)

            when (style) {
                NetherFlowSubEffect.SPIRAL -> {
                    // Upstream `PLACE.Spiral`: logarithmic spiral `sc = exp(-B * a)`, `r = R * sc`
                    val spiralB = 0.155f
                    val kStep = R * 0.42f
                    val leanDeg = (atan(spiralB) * 180f / PI.toFloat())
                    glyphs.forEachIndexed { idx, g ->
                        if (g.charText.isBlank()) return@forEachIndexed
                        val a = (g.s - smoothOff) / kStep.coerceAtLeast(1f)
                        val sc = exp(-spiralB * a).coerceIn(0.04f, 2.2f)
                        val r = R * 0.92f * sc
                        val x = cx + sin(a) * r
                        val y = cy + R * 0.16f - cos(a) * r
                        val fade = if (a < 0f) (1f + a / 2.8f) else ((sc - 0.04f) / 0.16f)
                        val op = fade.coerceIn(0f, 1f)
                        if (op > 0.03f) {
                            drawQueue += DrawableItem3D(
                                z = sc,
                                x = x,
                                y = y,
                                rotDeg = (a * 180f / PI.toFloat()) + leanDeg,
                                scaleX = sc,
                                scaleY = sc,
                                alpha = op,
                                lit = posMs >= g.startMs,
                                active = posMs in g.startMs..(g.endMs + 120L),
                                layout = glyphLayouts[idx],
                            )
                        }
                    }
                }

                NetherFlowSubEffect.SWARM -> {
                    // Upstream `PLACE.Swarm`: tilted 3D orbits snapping via `backOut` into home line positions
                    glyphs.forEachIndexed { idx, g ->
                        if (g.charText.isBlank()) return@forEachIndexed
                        val a = g.orbitPhase + tSec * g.orbitSpeed
                        val r = g.orbitRadius * (minDim / 420f)
                        val ox = cos(a) * r
                        val oy = sin(a) * r * cos(g.orbitIncl)
                        val oz = sin(a) * r * sin(g.orbitIncl)
                        val k = eye / (eye - oz).coerceAtLeast(120f)
                        val fx = (ox * cos(g.orbitAzim) - oy * sin(g.orbitAzim)) * k
                        val fy = (ox * sin(g.orbitAzim) + oy * cos(g.orbitAzim)) * k
                        val dtMs = (posMs - g.startMs).toFloat()
                        val snap = if (dtMs < 0f) 0f else backOutEase((dtMs / 560f).coerceIn(0f, 1f))
                        val tumbleDeg = ((g.spin * tSec * 52f) % 360f) * (1f - snap)
                        val X = cx + fx + (g.homeX * (minDim / 360f) - fx) * snap
                        val Y = cy + fy + (g.homeY * (minDim / 360f) - fy) * snap
                        val sc = k * 0.62f + (1f - k * 0.62f) * snap
                        drawQueue += DrawableItem3D(
                            z = oz + snap * 500f,
                            x = X,
                            y = Y,
                            rotDeg = tumbleDeg,
                            scaleX = sc,
                            scaleY = sc,
                            alpha = (0.38f + 0.62f * snap).coerceIn(0f, 1f),
                            lit = dtMs >= 0f,
                            active = posMs in g.startMs..(g.endMs + 140L),
                            layout = glyphLayouts[idx],
                        )
                    }
                }

                NetherFlowSubEffect.FIREWORKS -> {
                    // Upstream `PLACE.Fireworks`: rising rocket 450ms before each word + 14 gravity sparks + letter burst
                    val gravity = size.height * 0.95f
                    val scaleHome = (minDim / 360f)
                    words.forEachIndexed { wIdx, w ->
                        val wGlyphs = glyphs.filter { it.wordIdx == wIdx && it.charText.isNotBlank() }
                        if (wGlyphs.isEmpty()) return@forEachIndexed
                        val wHx = cx + wGlyphs.map { it.homeX }.average().toFloat() * scaleHome
                        val wHy = cy + wGlyphs.first().homeY * scaleHome
                        val dtSec = (posMs - w.startMs) / 1000f
                        // Rising rocket
                        if (dtSec in -0.45f..0f) {
                            val e = 1f - (-dtSec / 0.45f).pow(2)
                            val ry = size.height * 0.86f + (wHy - size.height * 0.86f) * e
                            val rx = wHx + sin(e * 9f) * 5f
                            drawCircle(palette.a, radius = 5.dp.toPx(), center = Offset(rx, ry))
                            drawLine(
                                brush = Brush.verticalGradient(listOf(palette.a, Color.Transparent), ry, ry + 36f),
                                start = Offset(rx, ry),
                                end = Offset(rx, ry + 36f),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                        // 14 ballistic sparks
                        if (dtSec in 0f..1.45f) {
                            val fade = (1f - dtSec / 1.45f).coerceIn(0f, 1f)
                            for (sp in 0 until 14) {
                                val ang = (sp / 14f) * (2f * PI.toFloat()) + wIdx * 0.37f
                                val spd = 95f + (sp % 3) * 48f
                                val vx = cos(ang) * spd
                                val vy = sin(ang) * spd - 65f
                                val sx = wHx + vx * dtSec * (1f - dtSec * 0.28f)
                                val sy = wHy + vy * dtSec + 0.5f * gravity * dtSec * dtSec * 0.38f
                                val col = if (sp % 2 == 0) palette.a else palette.b
                                drawCircle(col.copy(alpha = fade), radius = (3.5f * fade + 1.2f), center = Offset(sx, sy))
                            }
                        }
                    }
                    glyphs.forEachIndexed { idx, g ->
                        if (g.charText.isBlank()) return@forEachIndexed
                        val w = words.getOrNull(g.wordIdx) ?: return@forEachIndexed
                        val dtSec = (posMs - w.startMs) / 1000f
                        val burst = if (dtSec < 0f) 0f else backOutEase((dtSec / 0.48f).coerceIn(0f, 1f))
                        val scaleHome2 = (minDim / 360f)
                        val hx = cx + g.homeX * scaleHome2
                        val hy = cy + g.homeY * scaleHome2
                        val sc = if (dtSec < 0f) 0.90f else (0.35f + 0.65f * burst)
                        val rot = if (dtSec < 0f) 0f else g.spin * 22f * (1f - burst)
                        val op = if (dtSec < 0f) 0.36f else (0.55f + dtSec * 3.2f).coerceIn(0f, 1f)
                        drawQueue += DrawableItem3D(
                            z = burst,
                            x = hx,
                            y = hy,
                            rotDeg = rot,
                            scaleX = sc,
                            scaleY = sc,
                            alpha = op,
                            lit = dtSec >= 0f,
                            active = posMs in w.startMs..(w.endMs + 140L),
                            layout = glyphLayouts[idx],
                        )
                    }
                }

                NetherFlowSubEffect.BLACK_HOLE -> {
                    // Upstream `PLACE['Black Hole']`: accretion disk + photon ring + tilted log spiral falling inward
                    val se = 0.38f
                    val ce = sqrt(1f - se * se)
                    val rh = R * 0.24f
                    // Accretion disk & event horizon
                    withTransform({
                        translate(cx, cy)
                        scale(1f, se, Offset.Zero)
                    }) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                0.0f to palette.a.copy(alpha = 0.46f),
                                0.35f to palette.b.copy(alpha = 0.22f),
                                0.7f to palette.a.copy(alpha = 0.52f),
                                1.0f to palette.a.copy(alpha = 0.46f),
                                center = Offset.Zero,
                            ),
                            radius = R * 1.18f,
                            center = Offset.Zero,
                            style = Stroke(width = R * 0.36f),
                        )
                    }
                    drawCircle(Color.Black, radius = rh, center = Offset(cx, cy))
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.72f to Color.Transparent,
                            0.88f to palette.a.copy(alpha = 0.88f),
                            1.0f to Color.Transparent,
                            center = Offset(cx, cy),
                            radius = rh * 1.32f,
                        ),
                        radius = rh * 1.32f,
                        center = Offset(cx, cy),
                    )
                    glyphs.forEachIndexed { idx, g ->
                        if (g.charText.isBlank()) return@forEachIndexed
                        val ph = (g.s - smoothOff) / (R * 0.62f).coerceAtLeast(1f)
                        val r = R * exp(0.24f * ph).coerceIn(0.08f, 2.2f)
                        val sn = sin(ph)
                        val cs = cos(ph)
                        val z = cs * r
                        val k = 1200f / (1200f - z * ce).coerceAtLeast(200f)
                        val X = cx + sn * r * k
                        val Y = cy + z * se * k
                        val sc = min(1.45f, r / R)
                        val stretch = 1f + (1f - r / R).coerceAtLeast(0f) * 1.35f
                        val fall = ((r - rh * 1.05f) / (rh * 0.9f)).coerceIn(0f, 1f)
                        val far = if (ph > 2.6f) (1f - (ph - 2.6f) / 1.4f).coerceIn(0f, 1f) else 1f
                        val op = (if (cs > 0f) 1f else 0.42f) * fall * far
                        if (op > 0.04f) {
                            val dX = (cs + 0.24f * sn) * r * k
                            val dY = (-sn + 0.24f * cs) * r * se * k
                            val rotRad = if (cs < 0f) atan2(-dY, -dX) else atan2(dY, dX)
                            drawQueue += DrawableItem3D(
                                z = z,
                                x = X,
                                y = Y,
                                rotDeg = rotRad * 180f / PI.toFloat(),
                                scaleX = (cs.let { abs(it).coerceAtLeast(0.22f) }) * k * sc * stretch,
                                scaleY = k * sc,
                                alpha = op.coerceIn(0f, 1f),
                                lit = posMs >= g.startMs,
                                active = posMs in g.startMs..(g.endMs + 120L),
                                layout = glyphLayouts[idx],
                            )
                        }
                    }
                }

                NetherFlowSubEffect.CYLINDER -> {
                    // Upstream `PLACE.Cylinder`: rotating 3D drum turning each word to the front
                    val n = words.size.coerceAtLeast(1)
                    val activeW = words.indexOfLast { posMs >= it.startMs }.coerceAtLeast(0)
                    val curW = words.getOrNull(activeW)
                    val wFrac = if (curW != null) {
                        ((posMs - curW.startMs).toFloat() / (curW.endMs - curW.startMs).coerceAtLeast(80L)).coerceIn(0f, 1f)
                    } else 0f
                    val stepAng = (2f * PI.toFloat() / maxOf(n, 6)).coerceAtMost(0.68f)
                    val centerAng = (activeW + wFrac * 0.65f) * stepAng
                    val drumR = minDim * 0.38f
                    words.forEachIndexed { idx, w ->
                        val a = idx * stepAng - centerAng
                        val c = cos(a)
                        if (c > -0.15f) {
                            val depth = (1f - c) * drumR
                            val k = 1100f / (1100f + depth)
                            val X = cx + sin(a) * drumR * k
                            val Y = cy - depth * 0.16f * k + (idx - activeW) * 10f * k
                            val op = if (c > 0f) (0.16f + 0.84f * c.pow(1.4f)) else 0.08f
                            drawQueue += DrawableItem3D(
                                z = c * 100f,
                                x = X,
                                y = Y,
                                rotDeg = 0f,
                                scaleX = (abs(c).coerceAtLeast(0.18f) * k),
                                scaleY = k,
                                alpha = op.coerceIn(0f, 1f),
                                lit = posMs >= w.startMs,
                                active = idx == activeW,
                                layout = wordLayouts[idx],
                            )
                        }
                    }
                }

                NetherFlowSubEffect.GLOBE -> {
                    // Upstream `PLACE.Globe`: spherical glass lat/lon spiral + glowing sphere rim
                    val globeR = minDim * 0.35f
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to palette.b.copy(alpha = 0.10f),
                            0.78f to palette.a.copy(alpha = 0.18f),
                            1.0f to Color.Transparent,
                            center = Offset(cx, cy),
                            radius = globeR * 1.06f,
                        ),
                        radius = globeR * 1.06f,
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        color = palette.a.copy(alpha = 0.28f),
                        radius = globeR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                    val topLat = 0.68f
                    val drop = 0.0018f
                    val lat0 = (topLat - smoothOff * drop).coerceIn(-0.85f, 0.85f)
                    val lon0 = smoothOff / (globeR * cos(lat0).coerceAtLeast(0.25f)) - sin(tSec * 0.6f) * 0.12f
                    val ca = cos(lat0)
                    val sa = sin(lat0)
                    glyphs.forEachIndexed { idx, g ->
                        if (g.charText.isBlank()) return@forEachIndexed
                        val lat = (topLat - g.s * drop).coerceIn(-1.2f, 1.2f)
                        val lon = g.s / (globeR * cos(lat).coerceAtLeast(0.25f)) - lon0
                        val cl = cos(lat)
                        val sl = sin(lat)
                        val co = cos(lon)
                        val so = sin(lon)
                        val x = cl * so
                        val y = sl * ca - cl * co * sa
                        val z = sl * sa + cl * co * ca
                        val k = 1300f / (1300f - z * globeR)
                        val op = if (z > 0f) (0.25f + 0.75f * z) else (0.08f + 0.06f * z).coerceAtLeast(0f)
                        if (op > 0.04f) {
                            drawQueue += DrawableItem3D(
                                z = z * 100f,
                                x = cx + x * globeR * k,
                                y = cy - y * globeR * k,
                                rotDeg = (-so * sa) * 24f,
                                scaleX = (abs(co).coerceAtLeast(0.24f)) * k,
                                scaleY = k,
                                alpha = op.coerceIn(0f, 1f),
                                lit = posMs >= g.startMs,
                                active = posMs in g.startMs..(g.endMs + 120L),
                                layout = glyphLayouts[idx],
                            )
                        }
                    }
                }

                NetherFlowSubEffect.HELIX, NetherFlowSubEffect.DNA -> {
                    // Upstream `PLACE.Helix` & `PLACE.DNA` (dual antipodal strands + 22 rotating rungs!)
                    val helixR = minDim * 0.30f
                    val pitch = 0.34f
                    fun helixPoint(u: Float, phaseShift: Float): Triple<Offset, Float, Float> {
                        val du = u - smoothOff
                        val ang = du / (helixR * 0.68f) + phaseShift + sin(tSec * 0.5f) * 0.08f
                        val sn = sin(ang)
                        val cs = cos(ang)
                        val z = cs * helixR
                        val k = 1050f / (1050f - z)
                        val px = cx + sn * helixR * k
                        val py = cy + du * pitch * k
                        return Triple(Offset(px, py), cs, k)
                    }

                    if (style == NetherFlowSubEffect.DNA) {
                        val gap = 28f
                        val baseU = (smoothOff / gap).roundToInt() * gap
                        for (j in -10..10) {
                            val u = baseU + j * gap
                            val (aPt, aCs, _) = helixPoint(u, 0f)
                            val (bPt, bCs, _) = helixPoint(u, PI.toFloat())
                            val vis = (1f - abs((aPt.y + bPt.y) * 0.5f - cy) / (size.height * 0.45f)).coerceIn(0f, 1f)
                            if (vis > 0.04f) {
                                val rungCol = lerp(palette.b, palette.a, ((aCs + bCs) * 0.25f + 0.5f).coerceIn(0f, 1f))
                                drawLine(
                                    color = rungCol.copy(alpha = 0.38f * vis),
                                    start = aPt,
                                    end = bPt,
                                    strokeWidth = 2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                                drawCircle(palette.a.copy(alpha = 0.55f * vis), 3.dp.toPx(), aPt)
                                drawCircle(palette.b.copy(alpha = 0.55f * vis), 3.dp.toPx(), bPt)
                            }
                        }
                        nextGlyphs.forEachIndexed { nIdx, (uNext, _) ->
                            val (pt, cs, k) = helixPoint(uNext, PI.toFloat())
                            val yFade = (1f - abs(pt.y - cy) / (size.height * 0.46f)).coerceIn(0f, 1f)
                            val op = (if (cs > 0f) 0.22f + 0.46f * cs else 0.10f) * yFade
                            if (op > 0.04f) {
                                drawQueue += DrawableItem3D(
                                    z = cs * 80f - 10f,
                                    x = pt.x,
                                    y = pt.y,
                                    rotDeg = -11f,
                                    scaleX = abs(cs).coerceAtLeast(0.22f) * k * 0.85f,
                                    scaleY = k * 0.85f,
                                    alpha = op,
                                    lit = false,
                                    active = false,
                                    layout = nextGlyphLayouts[nIdx],
                                )
                            }
                        }
                    }

                    glyphs.forEachIndexed { idx, g ->
                        if (g.charText.isBlank()) return@forEachIndexed
                        val (pt, cs, k) = helixPoint(g.s, 0f)
                        val yFade = (1f - abs(pt.y - cy) / (size.height * 0.46f)).coerceIn(0f, 1f)
                        val op = (if (cs > 0f) 0.30f + 0.70f * cs else 0.12f) * yFade
                        if (op > 0.04f) {
                            drawQueue += DrawableItem3D(
                                z = cs * 100f,
                                x = pt.x,
                                y = pt.y,
                                rotDeg = -11f,
                                scaleX = abs(cs).coerceAtLeast(0.22f) * k,
                                scaleY = k,
                                alpha = op.coerceIn(0f, 1f),
                                lit = posMs >= g.startMs,
                                active = posMs in g.startMs..(g.endMs + 120L),
                                layout = glyphLayouts[idx],
                            )
                        }
                    }
                }

                NetherFlowSubEffect.TORNADO -> {
                    // Upstream `PLACE.Tornado`: funnel vortex narrowing downward, whirling letters upward
                    val R0 = minDim * 0.32f
                    val sway = sin(tSec * 0.85f) * 0.12f
                    val cw = cos(sway)
                    val sw = sin(sway)
                    val pitch = 115f
                    glyphs.forEachIndexed { idx, g ->
                        if (g.charText.isBlank()) return@forEachIndexed
                        val turns = (g.s - smoothOff) / (2f * PI.toFloat() * R0 * 0.55f).coerceAtLeast(1f)
                        val r = (R0 * exp(-turns * 0.45f)).coerceIn(14f, R0 * 1.7f)
                        val th = (2f * PI.toFloat() / 0.45f) * (exp(turns * 0.45f) - 1f) +
                            sign(turns) * tSec * 1.6f * (1f - exp(-abs(turns) * 1.4f))
                        val cz = cos(th)
                        val k = 1000f / (1000f + (1f - cz) * r)
                        val x = sin(th) * r * k
                        val y = turns * pitch * k
                        val X = cx + (x * cw - y * sw)
                        val Y = cy + (x * sw + y * cw)
                        val gScale = sqrt((r / R0).coerceAtLeast(0.08f))
                        val yFade = (1f - abs(Y - cy) / (size.height * 0.48f)).coerceIn(0f, 1f)
                        val op = (if (cz > 0f) 0.32f + 0.68f * cz else 0.12f) * yFade
                        if (op > 0.04f) {
                            drawQueue += DrawableItem3D(
                                z = cz * 100f,
                                x = X,
                                y = Y,
                                rotDeg = (sway + (if (cz < 0f) -0.12f else 0.12f)) * 57.3f,
                                scaleX = abs(cz).coerceAtLeast(0.20f) * k * gScale,
                                scaleY = k * gScale,
                                alpha = op.coerceIn(0f, 1f),
                                lit = posMs >= g.startMs,
                                active = posMs in g.startMs..(g.endMs + 120L),
                                layout = glyphLayouts[idx],
                            )
                        }
                    }
                }

                NetherFlowSubEffect.KNOT, NetherFlowSubEffect.MOBIUS, NetherFlowSubEffect.RIBBON -> {
                    // Upstream `CURVES` + `curvePlace`: 3D Trefoil Knot / Möbius Strip / Undulating Silk Ribbon with dual-color band!
                    val scaleR = minDim * 0.115f
                    fun curve3D(tParam: Float): Triple<Float, Float, Float> = when (style) {
                        NetherFlowSubEffect.KNOT -> {
                            // Trefoil knot: (sin t + 2 sin 2t, cos t - 2 cos 2t, -sin 3t)
                            val x = (sin(tParam) + 2f * sin(2f * tParam)) * scaleR
                            val y = (cos(tParam) - 2f * cos(2f * tParam)) * scaleR
                            val z = (-sin(3f * tParam)) * scaleR * 1.2f
                            Triple(x, y, z)
                        }
                        NetherFlowSubEffect.MOBIUS -> {
                            val mr = minDim * 0.30f
                            val twist = cos(tParam * 0.5f)
                            val x = mr * cos(tParam) * (1f + 0.22f * twist)
                            val y = mr * sin(tParam) * (1f + 0.22f * twist) * 0.72f
                            val z = mr * 0.42f * sin(tParam * 0.5f)
                            Triple(x, y, z)
                        }
                        else -> {
                            // Undulating 3D Ribbon banner
                            val rx = tParam * minDim * 0.22f
                            val ry = sin(tParam * 1.4f + tSec * 1.2f) * minDim * 0.14f
                            val rz = cos(tParam * 1.1f + tSec * 0.9f) * minDim * 0.18f
                            Triple(rx, ry, rz)
                        }
                    }

                    val rotY = tSec * 0.28f
                    val cyRot = cos(rotY)
                    val syRot = sin(rotY)
                    fun project3D(pt: Triple<Float, Float, Float>): Pair<Offset, Float> {
                        val rx = if (style == NetherFlowSubEffect.RIBBON) pt.first else (pt.first * cyRot + pt.third * syRot)
                        val rz = if (style == NetherFlowSubEffect.RIBBON) pt.third else (-pt.first * syRot + pt.third * cyRot)
                        val k = 1050f / (1050f - rz).coerceAtLeast(220f)
                        return Offset(cx + rx * k, cy + pt.second * k) to rz
                    }

                    // Draw glowing 2-edge parametric ribbon band
                    val steps = 72
                    val tFrom = if (style == NetherFlowSubEffect.RIBBON) -2.2f else 0f
                    val tTo = if (style == NetherFlowSubEffect.RIBBON) 2.2f else (2f * PI.toFloat())
                    var prevPt: Offset? = null
                    for (i in 0..steps) {
                        val u = tFrom + (tTo - tFrom) * (i / steps.toFloat())
                        val (scr, rz) = project3D(curve3D(u))
                        prevPt?.let { p0 ->
                            val front = rz >= 0f
                            val col = if (front) palette.a else palette.b
                            val alpha = if (front) 0.34f else 0.16f
                            drawLine(col.copy(alpha = alpha), p0, scr, strokeWidth = 22.dp.toPx(), cap = StrokeCap.Round)
                            drawLine(col.copy(alpha = alpha * 1.9f), p0, scr, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                        }
                        prevPt = scr
                    }

                    glyphs.forEachIndexed { idx, g ->
                        if (g.charText.isBlank()) return@forEachIndexed
                        val ds = (g.s - smoothOff)
                        val u = if (style == NetherFlowSubEffect.RIBBON) {
                            ds / (minDim * 0.36f).coerceAtLeast(1f)
                        } else {
                            ds / (minDim * 0.42f).coerceAtLeast(1f)
                        }
                        if (style == NetherFlowSubEffect.RIBBON && abs(u) > 2.1f) return@forEachIndexed
                        val (scr, rz) = project3D(curve3D(u))
                        val (scrAhead, _) = project3D(curve3D(u + 0.05f))
                        val tangDeg = atan2(scrAhead.y - scr.y, scrAhead.x - scr.x) * 180f / PI.toFloat()
                        val k = 1050f / (1050f - rz).coerceAtLeast(220f)
                        val op = (if (rz >= 0f) 0.88f else 0.42f) * (1f - (abs(ds) / (minDim * 2.1f)).coerceIn(0f, 0.85f))
                        drawQueue += DrawableItem3D(
                            z = rz,
                            x = scr.x,
                            y = scr.y,
                            rotDeg = if (abs(tangDeg) > 95f) tangDeg + 180f else tangDeg,
                            scaleX = k,
                            scaleY = k,
                            alpha = op.coerceIn(0f, 1f),
                            lit = posMs >= g.startMs,
                            active = posMs in g.startMs..(g.endMs + 120L),
                            layout = glyphLayouts[idx],
                        )
                    }
                }

                else -> {
                    // Upstream `orbitPlace`: `ORBIT` (single ring + central `.orb` word) & `ATOM` (3 Rutherford rings + `.orb` nucleus)
                    val isAtom = style == NetherFlowSubEffect.ATOM
                    val ringCount = if (isAtom) 3 else 1
                    val ringR = minDim * 0.36f
                    val ringSquash = if (isAtom) 0.38f else 0.44f

                    for (rIdx in 0 until ringCount) {
                        val tilt = if (isAtom) rIdx * 60f else -14f
                        withTransform({
                            translate(cx, cy)
                            rotate(tilt, Offset.Zero)
                            scale(1f, ringSquash, Offset.Zero)
                        }) {
                            drawCircle(
                                color = (if (rIdx % 2 == 0) palette.a else palette.b).copy(alpha = 0.30f),
                                radius = ringR,
                                center = Offset.Zero,
                                style = Stroke(width = 2.dp.toPx()),
                            )
                        }
                    }

                    val activeW = words.indexOfLast { posMs >= it.startMs }.coerceAtLeast(0)
                    val n = words.size.coerceAtLeast(1)
                    words.forEachIndexed { idx, w ->
                        if (idx == activeW) return@forEachIndexed
                        val ringIdx = if (isAtom) idx % 3 else 0
                        val tiltRad = (if (isAtom) ringIdx * 60f else -14f) * PI.toFloat() / 180f
                        val ang = (idx.toFloat() / n) * (2f * PI.toFloat()) + tSec * (0.65f + ringIdx * 0.18f)
                        val lx = cos(ang) * ringR
                        val ly = sin(ang) * ringR * ringSquash
                        val lz = sin(ang) * ringR * 0.6f
                        val rx = lx * cos(tiltRad) - ly * sin(tiltRad)
                        val ry = lx * sin(tiltRad) + ly * cos(tiltRad)
                        val k = 1100f / (1100f - lz)
                        drawQueue += DrawableItem3D(
                            z = lz,
                            x = cx + rx * k,
                            y = cy + ry * k,
                            rotDeg = 0f,
                            scaleX = k * 0.78f,
                            scaleY = k * 0.78f,
                            alpha = if (lz >= 0f) 0.78f else 0.34f,
                            lit = posMs >= w.startMs,
                            active = false,
                            layout = wordLayouts[idx],
                        )
                    }

                    // Central `.orb` glowing nucleus word!
                    centerWordLayouts.getOrNull(activeW)?.let { orbLayout ->
                        drawCircle(
                            brush = Brush.radialGradient(
                                0.0f to palette.a.copy(alpha = 0.42f),
                                0.55f to palette.b.copy(alpha = 0.14f),
                                1.0f to Color.Transparent,
                                center = Offset(cx, cy),
                                radius = minDim * 0.24f,
                            ),
                            radius = minDim * 0.24f,
                            center = Offset(cx, cy),
                        )
                        drawQueue += DrawableItem3D(
                            z = 999f,
                            x = cx,
                            y = cy,
                            rotDeg = 0f,
                            scaleX = 1.08f,
                            scaleY = 1.08f,
                            alpha = 1f,
                            lit = true,
                            active = true,
                            layout = orbLayout,
                        )
                    }
                }
            }

            // Painter's algorithm Z-sort (`setZ`)
            drawQueue.sortBy { it.z }
            for (item in drawQueue) {
                val tw = item.layout.size.width.toFloat()
                val th = item.layout.size.height.toFloat()
                withTransform({
                    translate(item.x, item.y)
                    rotate(item.rotDeg, Offset.Zero)
                    scale(item.scaleX, item.scaleY, Offset.Zero)
                }) {
                    if (item.active) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                0f to palette.a.copy(alpha = 0.45f * item.alpha),
                                1f to Color.Transparent,
                                center = Offset.Zero,
                                radius = maxOf(tw, th) * 0.85f,
                            ),
                            radius = maxOf(tw, th) * 0.85f,
                            center = Offset.Zero,
                        )
                    }
                    val tint = when {
                        item.active -> palette.a
                        item.lit -> palette.ink
                        else -> lerp(palette.ink, palette.b, 0.28f).copy(alpha = 0.52f)
                    }
                    drawText(
                        textLayoutResult = item.layout,
                        color = tint.copy(alpha = (tint.alpha * item.alpha).coerceIn(0f, 1f)),
                        topLeft = Offset(-tw * 0.5f, -th * 0.5f),
                    )
                }
            }
        }

        // Subtitle / translation caption anchored gently at bottom of parametric stage
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 14.dp),
        ) {
            NetherFlowTranslationCaption(line = line, textColor = palette.ink, centered = true)
        }
    }
}
