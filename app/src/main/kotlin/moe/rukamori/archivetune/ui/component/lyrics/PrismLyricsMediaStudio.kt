/*
 * Noctyra Music (2026)
 * Prism × BitChord Lyrics Image & Synced Video Export Studio
 * Ported & adapted from Prism (`ShareSheet.kt` / `ShareCapture.kt`) and
 * PrismTube-Music / BitChord (`AndroidLyricsShareSheet.kt`, `LyricsShareCard.kt`, `LyricsShareVideo.kt`)
 * GPL-3.0 License
 */

@file:OptIn(ExperimentalMaterial3Api::class)

package moe.rukamori.archivetune.ui.component.lyrics

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.lyrics.model.LyricsEntry
import moe.rukamori.archivetune.ui.component.LyricsSharePayload
import moe.rukamori.archivetune.ui.component.shareLyricsAsText

enum class PrismExportFormat(val label: String) {
    VIDEO_MP4("🎬 Video MP4"),
    IMAGE_PNG("🖼 Gambar HD"),
    PLAIN_TEXT("📝 Teks"),
}

enum class PrismCardTemplate(val label: String) {
    PRISM_LIQUID_GLASS("✦ Prism Glass"),
    STORY_GRADIENT("🎨 Story Gradient"),
    AURORA_MOTION("🌌 Aurora Motion"),
    MELO_MONOCHROME("● Melo OLED"),
    SAKURA_STARLIGHT("🌸 Sakura Glow"),
    VINYL_TURNTABLE("💿 Vinyl Spin"),
}

data class PrismLyricsStudioRequest(
    val songId: String?,
    val songTitle: String,
    val artists: String,
    val coverUrl: String?,
    val lines: List<LyricsEntry>,
    val initialSelectedIndices: List<Int>,
    val accentColorArgb: Int,
)

object PrismShareStudioController {
    private val _request = MutableStateFlow<PrismLyricsStudioRequest?>(null)
    val request: StateFlow<PrismLyricsStudioRequest?> = _request.asStateFlow()

    fun open(
        songId: String?,
        songTitle: String,
        artists: String,
        coverUrl: String?,
        lines: List<LyricsEntry>,
        activeIndex: Int,
        accentColor: Color,
    ) {
        val cleanLines = lines.filter { it.text.isNotBlank() && !it.isInstrumental }
        if (cleanLines.isEmpty()) return
        val startIdx = activeIndex.coerceIn(0, (cleanLines.size - 1).coerceAtLeast(0))
        val picked = (startIdx until min(cleanLines.size, startIdx + 4)).toList()
        _request.value = PrismLyricsStudioRequest(
            songId = songId,
            songTitle = songTitle.ifBlank { "Unknown Track" },
            artists = artists.ifBlank { "Unknown Artist" },
            coverUrl = coverUrl,
            lines = cleanLines,
            initialSelectedIndices = picked,
            accentColorArgb = accentColor.toArgb(),
        )
    }

    fun openFromRawText(
        songId: String?,
        songTitle: String,
        artists: String,
        coverUrl: String?,
        rawLyricsText: String,
        accentColor: Color = Color(0xFF7CE8FF),
    ) {
        val split = rawLyricsText
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
        if (split.isEmpty()) return
        val entries = split.mapIndexed { idx, line ->
            LyricsEntry(time = idx * 2600L, text = line, durationMs = 2600L)
        }
        _request.value = PrismLyricsStudioRequest(
            songId = songId,
            songTitle = songTitle.ifBlank { "Unknown Track" },
            artists = artists.ifBlank { "Unknown Artist" },
            coverUrl = coverUrl,
            lines = entries,
            initialSelectedIndices = entries.indices.take(5).toList(),
            accentColorArgb = accentColor.toArgb(),
        )
    }

    fun close() {
        _request.value = null
    }
}

private data class PrismLineWindow(
    val lineOrderIndex: Int,
    val startMs: Long,
    val endMs: Long,
)

private data class PrismVideoTimeline(
    val windows: List<PrismLineWindow>,
    val totalDurationMs: Long,
) {
    fun activeAt(elapsedMs: Long): Pair<Int, Float> {
        val clamped = elapsedMs.coerceIn(0L, totalDurationMs)
        for (w in windows) {
            if (clamped in w.startMs..w.endMs) {
                val span = (w.endMs - w.startMs).coerceAtLeast(1L)
                return w.lineOrderIndex to ((clamped - w.startMs).toFloat() / span.toFloat()).coerceIn(0f, 1f)
            }
        }
        val last = windows.lastOrNull() ?: return 0 to 1f
        return if (clamped < windows.first().startMs) 0 to 0f else last.lineOrderIndex to 1f
    }
}

private fun buildPrismTimeline(
    allLines: List<LyricsEntry>,
    pickedIndices: List<Int>,
): PrismVideoTimeline {
    if (pickedIndices.isEmpty()) {
        return PrismVideoTimeline(listOf(PrismLineWindow(0, 0L, 6000L)), 6000L)
    }
    val windows = mutableListOf<PrismLineWindow>()
    var cursorMs = 0L
    val maxTotalMs = 16_000L
    pickedIndices.forEachIndexed { orderIdx, srcIdx ->
        val entry = allLines.getOrNull(srcIdx) ?: return@forEachIndexed
        val nextEntry = allLines.getOrNull(srcIdx + 1)
        val rawDur = when {
            entry.durationMs in 900L..6500L -> entry.durationMs
            nextEntry != null && nextEntry.time > entry.time ->
                (nextEntry.time - entry.time).coerceIn(1400L, 4200L)
            else -> 2500L
        }
        val remaining = (maxTotalMs - cursorMs).coerceAtLeast(0L)
        if (remaining < 700L) return@forEachIndexed
        val dur = min(rawDur, remaining)
        windows += PrismLineWindow(orderIdx, cursorMs, cursorMs + dur)
        cursorMs += dur
    }
    val finalTotal = cursorMs.coerceIn(4500L, maxTotalMs)
    if (windows.isEmpty()) {
        windows += PrismLineWindow(0, 0L, finalTotal)
    } else if (windows.last().endMs < finalTotal) {
        val last = windows.removeAt(windows.lastIndex)
        windows += last.copy(endMs = finalTotal)
    }
    return PrismVideoTimeline(windows, finalTotal)
}

/**
 * Reusable software Canvas painter ported from `PrismTube-Music` / `BitChord` `LyricsCardPainter`
 * so live sheet preview, 1080p PNG export, and 24fps H.264 MP4 video export share 1:1 identical visuals!
 */
private class PrismCardPainter(
    val width: Int,
    val height: Int,
    private val songTitle: String,
    private val artists: String,
    private val pickedLines: List<String>,
    private val template: PrismCardTemplate,
    private val showBrandMark: Boolean,
    coverBitmap: Bitmap?,
    fallbackAccentArgb: Int,
) {
    private val vibrantColor: Int
    private val darkMutedColor: Int
    private val scaledBlurredCover: Bitmap?
    private val thumbBitmap: Bitmap?

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val activeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val dimTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    }
    private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    init {
        val palette = coverBitmap?.let { runCatching { Palette.from(it).generate() }.getOrNull() }
        vibrantColor = palette?.getVibrantColor(fallbackAccentArgb)
            ?: palette?.getLightVibrantColor(fallbackAccentArgb)
            ?: fallbackAccentArgb
        darkMutedColor = palette?.getDarkMutedColor(0xFF0E1322.toInt()) ?: 0xFF0E1322.toInt()

        scaledBlurredCover = coverBitmap?.let { src ->
            // Fast 1/8 downscale + bilinear upscale gives smooth optical blur on all API levels
            val smallW = (width / 10).coerceAtLeast(32)
            val smallH = (height / 10).coerceAtLeast(32)
            val tiny = centerCropBitmap(src, smallW, smallH)
            val soft = fastBoxBlur(tiny, 3)
            Bitmap.createScaledBitmap(soft, width, height, true)
        }
        val thumbSize = (min(width, height) * 0.125f).roundToInt().coerceAtLeast(48)
        thumbBitmap = coverBitmap?.let { centerCropBitmap(it, thumbSize, thumbSize) }
    }

    fun renderFrame(
        target: Bitmap,
        isAnimatedVideo: Boolean,
        activeLineOrder: Int,
        lineSweepFraction: Float,
        overallProgress: Float,
        phaseRad: Float,
    ) {
        val canvas = Canvas(target)
        val w = width.toFloat()
        val h = height.toFloat()
        val minDim = min(w, h)

        // 1. Background Layer per Prism Template
        when (template) {
            PrismCardTemplate.MELO_MONOCHROME -> {
                canvas.drawColor(0xFF050507.toInt())
                fillPaint.shader = RadialGradient(
                    w * (0.5f + 0.14f * cos(phaseRad)),
                    h * (0.28f + 0.10f * sin(phaseRad)),
                    w * 0.85f,
                    intArrayOf(0x28FFFFFF, 0x00000000),
                    null,
                    Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, w, h, fillPaint)
                fillPaint.shader = null
            }

            PrismCardTemplate.STORY_GRADIENT -> {
                val topCol = ColorUtils.blendARGB(vibrantColor, 0xFF101424.toInt(), 0.35f)
                val botCol = ColorUtils.blendARGB(darkMutedColor, 0xFF05070E.toInt(), 0.55f)
                fillPaint.shader = LinearGradient(
                    w * (0.2f + 0.2f * cos(phaseRad)),
                    0f,
                    w * (0.8f - 0.2f * sin(phaseRad)),
                    h,
                    intArrayOf(topCol, botCol, 0xFF05060A.toInt()),
                    floatArrayOf(0f, 0.62f, 1f),
                    Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, w, h, fillPaint)
                fillPaint.shader = null
            }

            else -> {
                if (scaledBlurredCover != null) {
                    canvas.drawBitmap(scaledBlurredCover, 0f, 0f, null)
                } else {
                    canvas.drawColor(darkMutedColor)
                }
                fillPaint.color = 0x96050811.toInt()
                canvas.drawRect(0f, 0f, w, h, fillPaint)

                // Living animated caustic / aurora / sakura overlay
                val orbA = ColorUtils.setAlphaComponent(vibrantColor, 115)
                val orbB = ColorUtils.setAlphaComponent(
                    if (template == PrismCardTemplate.SAKURA_STARLIGHT) 0xFFFF85B3.toInt() else 0xFF5CE1FF.toInt(),
                    90,
                )
                fillPaint.shader = RadialGradient(
                    w * (0.26f + 0.18f * cos(phaseRad)),
                    h * (0.24f + 0.12f * sin(phaseRad)),
                    w * 0.78f,
                    intArrayOf(orbA, 0x00000000),
                    null,
                    Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, w, h, fillPaint)
                fillPaint.shader = RadialGradient(
                    w * (0.76f - 0.16f * sin(phaseRad * 0.8f)),
                    h * (0.72f + 0.10f * cos(phaseRad * 0.8f)),
                    w * 0.72f,
                    intArrayOf(orbB, 0x00000000),
                    null,
                    Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, w, h, fillPaint)
                fillPaint.shader = null

                if (template == PrismCardTemplate.SAKURA_STARLIGHT || template == PrismCardTemplate.AURORA_MOTION) {
                    for (i in 0 until 18) {
                        val seed = i * 1.73f
                        val px = ((0.08f + (i * 0.053f) + 0.06f * sin(phaseRad + seed)) % 1f) * w
                        val py = ((0.05f + (i * 0.061f) + overallProgress * 0.45f) % 1f) * h
                        val r = minDim * (0.004f + (i % 4) * 0.0022f)
                        fillPaint.color = if (template == PrismCardTemplate.SAKURA_STARLIGHT) {
                            0x66FFB6D5.toInt()
                        } else {
                            0x557CE8FF.toInt()
                        }
                        canvas.drawCircle(px, py, r, fillPaint)
                    }
                }
            }
        }

        // 2. Frosted Prism Card Container
        val padX = w * 0.068f
        val isStory = height > (width * 1.25f)
        val padY = if (isStory) h * 0.11f else h * 0.068f
        val cardRect = RectF(padX, padY, w - padX, h - padY)
        val cornerR = minDim * 0.062f

        fillPaint.shader = LinearGradient(
            cardRect.left,
            cardRect.top,
            cardRect.left,
            cardRect.bottom,
            intArrayOf(
                if (template == PrismCardTemplate.MELO_MONOCHROME) 0xCC121215.toInt() else 0x33FFFFFF,
                0x44080E1C,
            ),
            null,
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(cardRect, cornerR, cornerR, fillPaint)
        fillPaint.shader = null

        strokePaint.strokeWidth = max(2f, minDim * 0.0028f)
        strokePaint.shader = LinearGradient(
            cardRect.left,
            cardRect.top,
            cardRect.right,
            cardRect.bottom,
            intArrayOf(0x99FFFFFF.toInt(), ColorUtils.setAlphaComponent(vibrantColor, 110), 0x33FFFFFF),
            null,
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(cardRect, cornerR, cornerR, strokePaint)
        strokePaint.shader = null

        val innerPad = minDim * 0.062f
        val contentLeft = cardRect.left + innerPad
        val contentRight = cardRect.right - innerPad
        val contentWidth = (contentRight - contentLeft).roundToInt().coerceAtLeast(100)

        // 3. Header: Sleeve Artwork / Spinning Vinyl + Song Title & Artist + Prism Brand
        val thumbSize = (minDim * 0.125f).roundToInt().coerceAtLeast(48)
        val headerTop = cardRect.top + innerPad
        val thumbRect = RectF(contentLeft, headerTop, contentLeft + thumbSize, headerTop + thumbSize)

        if (template == PrismCardTemplate.VINYL_TURNTABLE) {
            val cx = thumbRect.centerX()
            val cy = thumbRect.centerY()
            val rad = thumbSize * 0.5f
            fillPaint.color = 0xFF111114.toInt()
            canvas.drawCircle(cx, cy, rad, fillPaint)
            if (thumbBitmap != null) {
                canvas.save()
                val clipP = Path().apply { addCircle(cx, cy, rad * 0.68f, Path.Direction.CW) }
                canvas.clipPath(clipP)
                canvas.rotate(overallProgress * 360f, cx, cy)
                canvas.drawBitmap(thumbBitmap, null, thumbRect, Paint(Paint.FILTER_BITMAP_FLAG))
                canvas.restore()
            }
            fillPaint.color = 0xFF0A0A0D.toInt()
            canvas.drawCircle(cx, cy, rad * 0.14f, fillPaint)
        } else if (thumbBitmap != null) {
            canvas.save()
            val rThumb = thumbSize * 0.22f
            val clipP = Path().apply { addRoundRect(thumbRect, rThumb, rThumb, Path.Direction.CW) }
            canvas.clipPath(clipP)
            canvas.drawBitmap(thumbBitmap, null, thumbRect, Paint(Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        }

        val metaLeft = thumbRect.right + minDim * 0.034f
        val metaMaxW = (contentRight - metaLeft).coerceAtLeast(60f)
        titlePaint.textSize = minDim * 0.040f
        titlePaint.color = android.graphics.Color.WHITE
        subPaint.textSize = minDim * 0.031f
        subPaint.color = 0xB8FFFFFF.toInt()

        canvas.drawText(
            ellipsizeLine(songTitle, titlePaint, metaMaxW),
            metaLeft,
            headerTop + thumbSize * 0.44f,
            titlePaint,
        )
        canvas.drawText(
            ellipsizeLine(artists, subPaint, metaMaxW),
            metaLeft,
            headerTop + thumbSize * 0.80f,
            subPaint,
        )

        // 4. Lyrics Passage (Auto-Fitted Ladder ported from `LyricsShareCard.kt`)
        val footerReserved = minDim * 0.11f
        val bodyTop = thumbRect.bottom + minDim * 0.058f
        val bodyBottom = cardRect.bottom - footerReserved
        val availableH = (bodyBottom - bodyTop).coerceAtLeast(minDim * 0.25f)

        val ladder = floatArrayOf(0.064f, 0.056f, 0.049f, 0.043f, 0.038f, 0.033f)
        var chosenSize = minDim * ladder.last()
        for (factor in ladder) {
            val candidate = minDim * factor
            activeTextPaint.textSize = candidate
            val lineGap = candidate * 0.42f
            var totalH = 0f
            pickedLines.forEachIndexed { i, line ->
                val sl = StaticLayout.Builder
                    .obtain(line, 0, line.length, activeTextPaint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(0f, 1.12f)
                    .setIncludePad(false)
                    .build()
                totalH += sl.height + if (i > 0) lineGap else 0f
            }
            if (totalH <= availableH) {
                chosenSize = candidate
                break
            }
        }

        activeTextPaint.textSize = chosenSize
        dimTextPaint.textSize = chosenSize
        val lineGap = chosenSize * 0.42f

        val layouts = pickedLines.map { line ->
            StaticLayout.Builder
                .obtain(line, 0, line.length, activeTextPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 1.12f)
                .setIncludePad(false)
                .build()
        }
        val totalTextH = layouts.sumOf { it.height } + max(0, layouts.size - 1) * lineGap
        var cursorY = bodyTop + ((availableH - totalTextH) * 0.42f).coerceAtLeast(0f)

        layouts.forEachIndexed { idx, layout ->
            val isLit = !isAnimatedVideo || idx == activeLineOrder
            val isPast = isAnimatedVideo && idx < activeLineOrder

            canvas.save()
            val liftY = if (isAnimatedVideo && isLit) {
                -minDim * 0.008f * sin(lineSweepFraction.coerceIn(0f, 1f) * PI.toFloat())
            } else {
                0f
            }
            canvas.translate(contentLeft, cursorY + liftY)

            if (!isAnimatedVideo) {
                activeTextPaint.color = android.graphics.Color.WHITE
                activeTextPaint.clearShadowLayer()
                layout.draw(canvas)
            } else if (isLit) {
                // Base soft line + horizontal karaoke sweep highlight!
                dimTextPaint.color = 0x66FFFFFF
                val dimLayout = StaticLayout.Builder
                    .obtain(pickedLines[idx], 0, pickedLines[idx].length, dimTextPaint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(0f, 1.12f)
                    .setIncludePad(false)
                    .build()
                dimLayout.draw(canvas)

                val sweepRight = contentWidth * (0.18f + 0.82f * lineSweepFraction.coerceIn(0f, 1f))
                canvas.save()
                canvas.clipRect(0f, -chosenSize * 0.3f, sweepRight, layout.height + chosenSize * 0.3f)
                activeTextPaint.color = android.graphics.Color.WHITE
                activeTextPaint.setShadowLayer(
                    minDim * 0.022f,
                    0f,
                    0f,
                    ColorUtils.setAlphaComponent(vibrantColor, 180),
                )
                layout.draw(canvas)
                activeTextPaint.clearShadowLayer()
                canvas.restore()
            } else {
                dimTextPaint.color = if (isPast) 0x82FFFFFF.toInt() else 0x48FFFFFF
                val subLayout = StaticLayout.Builder
                    .obtain(pickedLines[idx], 0, pickedLines[idx].length, dimTextPaint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(0f, 1.12f)
                    .setIncludePad(false)
                    .build()
                subLayout.draw(canvas)
            }
            canvas.restore()
            cursorY += layout.height + lineGap
        }

        // 5. Footer Progress Hairline + Brand Mark
        val footerY = cardRect.bottom - innerPad * 0.85f
        if (isAnimatedVideo) {
            val barH = max(4f, minDim * 0.006f)
            val barRect = RectF(contentLeft, footerY - barH, contentRight, footerY)
            fillPaint.color = 0x2EFFFFFF
            canvas.drawRoundRect(barRect, barH, barH, fillPaint)
            val progRight = contentLeft + (contentRight - contentLeft) * overallProgress.coerceIn(0.02f, 1f)
            fillPaint.color = if (template == PrismCardTemplate.MELO_MONOCHROME) {
                android.graphics.Color.WHITE
            } else {
                ColorUtils.blendARGB(vibrantColor, android.graphics.Color.WHITE, 0.35f)
            }
            canvas.drawRoundRect(RectF(contentLeft, footerY - barH, progRight, footerY), barH, barH, fillPaint)
        }

        if (showBrandMark) {
            subPaint.textSize = minDim * 0.026f
            subPaint.color = 0x99FFFFFF.toInt()
            val brand = "✦ Noctyra · Prism Studio"
            val bw = subPaint.measureText(brand)
            canvas.drawText(
                brand,
                contentRight - bw,
                if (isAnimatedVideo) footerY - minDim * 0.024f else footerY,
                subPaint,
            )
        }
    }
}

private fun ellipsizeLine(text: String, paint: TextPaint, maxWidth: Float): String {
    if (paint.measureText(text) <= maxWidth) return text
    var end = text.length
    while (end > 1 && paint.measureText(text, 0, end) + paint.measureText("…") > maxWidth) {
        end--
    }
    return text.substring(0, end) + "…"
}

private fun centerCropBitmap(src: Bitmap, targetW: Int, targetH: Int): Bitmap {
    val scale = max(targetW.toFloat() / src.width, targetH.toFloat() / src.height)
    val dx = (targetW - src.width * scale) * 0.5f
    val dy = (targetH - src.height * scale) * 0.5f
    val out = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
    val m = Matrix().apply {
        setScale(scale, scale)
        postTranslate(dx, dy)
    }
    Canvas(out).drawBitmap(src, m, Paint(Paint.FILTER_BITMAP_FLAG))
    return out
}

private fun fastBoxBlur(src: Bitmap, passes: Int): Bitmap {
    val w = src.width
    val h = src.height
    val pixels = IntArray(w * h)
    val temp = IntArray(w * h)
    src.getPixels(pixels, 0, w, 0, 0, w, h)
    repeat(passes) {
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) {
                var r = 0
                var g = 0
                var b = 0
                var c = 0
                for (dx in -2..2) {
                    val nx = (x + dx).coerceIn(0, w - 1)
                    val p = pixels[row + nx]
                    r += (p shr 16) and 0xFF
                    g += (p shr 8) and 0xFF
                    b += p and 0xFF
                    c++
                }
                temp[row + x] = (0xFF shl 24) or ((r / c) shl 16) or ((g / c) shl 8) or (b / c)
            }
        }
        for (x in 0 until w) {
            for (y in 0 until h) {
                var r = 0
                var g = 0
                var b = 0
                var c = 0
                for (dy in -2..2) {
                    val ny = (y + dy).coerceIn(0, h - 1)
                    val p = temp[ny * w + x]
                    r += (p shr 16) and 0xFF
                    g += (p shr 8) and 0xFF
                    b += p and 0xFF
                    c++
                }
                pixels[y * w + x] = (0xFF shl 24) or ((r / c) shl 16) or ((g / c) shl 8) or (b / c)
            }
        }
    }
    return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
}

/**
 * Hardware H.264 MP4 encoder using `MediaCodec.getInputImage` (universal across NV12/NV21/I420/YV12)
 * + `MediaMuxer` — zero external library bloat and 100% deterministic frame timestamps!
 */
private suspend fun exportPrismLyricsVideoMp4(
    context: Context,
    painter: PrismCardPainter,
    timeline: PrismVideoTimeline,
    onProgress: (Float) -> Unit,
): File? = withContext(Dispatchers.Default) {
    runCatching {
        val w = painter.width and 1.inv()
        val h = painter.height and 1.inv()
        val fps = 24
        val totalFrames = ((timeline.totalDurationMs * fps) / 1000L).toInt().coerceIn(72, 432)

        val outDir = File(context.cacheDir, "prism_shares").apply { mkdirs() }
        val outFile = File(outDir, "Noctyra_Lyrics_${System.currentTimeMillis()}.mp4")

        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, w, h).apply {
            setInteger(
                MediaFormat.KEY_COLOR_FORMAT,
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible,
            )
            setInteger(MediaFormat.KEY_BIT_RATE, 3_600_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var trackIndex = -1
        var muxerStarted = false

        val frameBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val argb = IntArray(w * h)
        val bufferInfo = MediaCodec.BufferInfo()

        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()

            fun drainEncoder(endOfStream: Boolean) {
                while (true) {
                    val outIndex = codec.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000L else 0L)
                    when {
                        outIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> break
                        outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            if (!muxerStarted) {
                                trackIndex = muxer.addTrack(codec.outputFormat)
                                muxer.start()
                                muxerStarted = true
                            }
                        }
                        outIndex >= 0 -> {
                            val encoded = codec.getOutputBuffer(outIndex)
                            if (encoded != null &&
                                (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 &&
                                bufferInfo.size > 0 &&
                                muxerStarted
                            ) {
                                encoded.position(bufferInfo.offset)
                                encoded.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(trackIndex, encoded, bufferInfo)
                            }
                            codec.releaseOutputBuffer(outIndex, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                        }
                    }
                }
            }

            for (frameIdx in 0 until totalFrames) {
                yield()
                val elapsedMs = (frameIdx * 1000L) / fps
                val (activeOrder, sweep) = timeline.activeAt(elapsedMs)
                val overall = frameIdx.toFloat() / (totalFrames - 1).coerceAtLeast(1)
                val phase = overall * (2f * PI.toFloat())

                painter.renderFrame(
                    target = frameBitmap,
                    isAnimatedVideo = true,
                    activeLineOrder = activeOrder,
                    lineSweepFraction = sweep,
                    overallProgress = overall,
                    phaseRad = phase,
                )
                frameBitmap.getPixels(argb, 0, w, 0, 0, w, h)

                var queued = false
                while (!queued) {
                    val inIndex = codec.dequeueInputBuffer(10_000L)
                    if (inIndex >= 0) {
                        val image = codec.getInputImage(inIndex)
                        if (image != null) {
                            writeArgbToYuv420Image(argb, w, h, image)
                            val ptsUs = (frameIdx * 1_000_000L) / fps
                            codec.queueInputBuffer(
                                inIndex,
                                0,
                                w * h * 3 / 2,
                                ptsUs,
                                0,
                            )
                        } else {
                            val inBuf = codec.getInputBuffer(inIndex)
                            if (inBuf != null) {
                                inBuf.clear()
                                writeArgbToNv12Buffer(argb, w, h, inBuf)
                                val ptsUs = (frameIdx * 1_000_000L) / fps
                                codec.queueInputBuffer(inIndex, 0, w * h * 3 / 2, ptsUs, 0)
                            }
                        }
                        queued = true
                    }
                    drainEncoder(endOfStream = false)
                }

                if (frameIdx % 4 == 0 || frameIdx == totalFrames - 1) {
                    onProgress((frameIdx + 1).toFloat() / totalFrames.toFloat())
                }
            }

            val eosIndex = codec.dequeueInputBuffer(10_000L)
            if (eosIndex >= 0) {
                codec.queueInputBuffer(
                    eosIndex,
                    0,
                    0,
                    (totalFrames * 1_000_000L) / fps,
                    MediaCodec.BUFFER_FLAG_END_OF_STREAM,
                )
            }
            drainEncoder(endOfStream = true)
            outFile.takeIf { it.exists() && it.length() > 1024L }
        } finally {
            runCatching { codec.stop() }
            runCatching { codec.release() }
            if (muxerStarted) runCatching { muxer.stop() }
            runCatching { muxer.release() }
        }
    }.getOrNull()
}

private fun writeArgbToYuv420Image(
    argb: IntArray,
    width: Int,
    height: Int,
    image: android.media.Image,
) {
    val yPlane = image.planes[0]
    val uPlane = image.planes[1]
    val vPlane = image.planes[2]
    val yBuf = yPlane.buffer
    val uBuf = uPlane.buffer
    val vBuf = vPlane.buffer
    val yRowStride = yPlane.rowStride
    val yPixelStride = yPlane.pixelStride
    val uRowStride = uPlane.rowStride
    val uPixelStride = uPlane.pixelStride
    val vRowStride = vPlane.rowStride
    val vPixelStride = vPlane.pixelStride

    for (y in 0 until height) {
        val srcRow = y * width
        val yRowOffset = y * yRowStride
        val uvRow = y shr 1
        val uRowOffset = uvRow * uRowStride
        val vRowOffset = uvRow * vRowStride
        val sampleChroma = (y and 1) == 0

        for (x in 0 until width) {
            val c = argb[srcRow + x]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF

            val yVal = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255)
            yBuf.put(yRowOffset + x * yPixelStride, yVal.toByte())

            if (sampleChroma && (x and 1) == 0) {
                val uvCol = x shr 1
                val uVal = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255)
                val vVal = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255)
                uBuf.put(uRowOffset + uvCol * uPixelStride, uVal.toByte())
                vBuf.put(vRowOffset + uvCol * vPixelStride, vVal.toByte())
            }
        }
    }
}

private fun writeArgbToNv12Buffer(
    argb: IntArray,
    width: Int,
    height: Int,
    out: java.nio.ByteBuffer,
) {
    val frameSize = width * height
    for (y in 0 until height) {
        val srcRow = y * width
        for (x in 0 until width) {
            val c = argb[srcRow + x]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            val yVal = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255)
            out.put(srcRow + x, yVal.toByte())
            if ((y and 1) == 0 && (x and 1) == 0) {
                val uvOffset = frameSize + (y shr 1) * width + x
                val uVal = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255)
                val vVal = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255)
                out.put(uvOffset, uVal.toByte())
                out.put(uvOffset + 1, vVal.toByte())
            }
        }
    }
}

private suspend fun saveFileToGallery(
    context: Context,
    file: File,
    mimeType: String,
    isVideo: Boolean,
): Uri? = withContext(Dispatchers.IO) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    if (isVideo) Environment.DIRECTORY_MOVIES + "/Noctyra"
                    else Environment.DIRECTORY_PICTURES + "/Noctyra",
                )
            }
            val collection = if (isVideo) {
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }
            val uri = context.contentResolver.insert(collection, values) ?: return@runCatching null
            context.contentResolver.openOutputStream(uri)?.use { out ->
                file.inputStream().use { it.copyTo(out) }
            }
            uri
        } else {
            FileProvider.getUriForFile(context, "${context.packageName}.FileProvider", file)
        }
    }.getOrNull()
}

private fun shareMediaFile(
    context: Context,
    file: File,
    mimeType: String,
    caption: String,
) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.FileProvider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, caption)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, caption))
}

/**
 * Global Prism × BitChord Lyrics Image & Video Studio Host.
 * Mount once at app root (`YumaApp.kt`) so ANY lyrics engine or share button can launch it!
 */
@Composable
fun PrismLyricsMediaStudioHost() {
    val req by PrismShareStudioController.request.collectAsState()
    val currentReq = req ?: return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var exportFormat by remember(currentReq) { mutableStateOf(PrismExportFormat.VIDEO_MP4) }
    var isStoryAspect by remember(currentReq) { mutableStateOf(true) }
    var template by remember(currentReq) { mutableStateOf(PrismCardTemplate.PRISM_LIQUID_GLASS) }
    var showBrandMark by remember(currentReq) { mutableStateOf(true) }
    var selectedIndices by remember(currentReq) {
        mutableStateOf(currentReq.initialSelectedIndices.ifEmpty { listOf(0) })
    }

    var coverBitmap by remember(currentReq.coverUrl) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(currentReq.coverUrl) {
        val url = currentReq.coverUrl ?: return@LaunchedEffect
        coverBitmap = withContext(Dispatchers.IO) {
            runCatching {
                val loader = ImageLoader(context)
                val r = ImageRequest.Builder(context)
                    .data(url)
                    .size(720)
                    .allowHardware(false)
                    .build()
                loader.execute(r).image?.toBitmap()
            }.getOrNull()
        }
    }

    val sortedSelected = remember(selectedIndices) { selectedIndices.sorted() }
    val pickedTexts = remember(currentReq.lines, sortedSelected) {
        sortedSelected.mapNotNull { currentReq.lines.getOrNull(it)?.text }.ifEmpty {
            listOf(currentReq.lines.firstOrNull()?.text ?: currentReq.songTitle)
        }
    }
    val timeline = remember(currentReq.lines, sortedSelected) {
        buildPrismTimeline(currentReq.lines, sortedSelected)
    }

    val previewPainter = remember(
        currentReq,
        isStoryAspect,
        template,
        showBrandMark,
        pickedTexts,
        coverBitmap,
    ) {
        val pw = 540
        val ph = if (isStoryAspect) 960 else 540
        PrismCardPainter(
            width = pw,
            height = ph,
            songTitle = currentReq.songTitle,
            artists = currentReq.artists,
            pickedLines = pickedTexts,
            template = template,
            showBrandMark = showBrandMark,
            coverBitmap = coverBitmap,
            fallbackAccentArgb = currentReq.accentColorArgb,
        )
    }

    var previewBitmap by remember(previewPainter) {
        mutableStateOf(
            Bitmap.createBitmap(previewPainter.width, previewPainter.height, Bitmap.Config.ARGB_8888),
        )
    }
    var previewTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(previewPainter, exportFormat, timeline) {
        val startMs = System.currentTimeMillis()
        while (isActive) {
            withFrameMillis {
                val nowElapsed = (System.currentTimeMillis() - startMs) % timeline.totalDurationMs.coerceAtLeast(1L)
                val (activeOrd, sweep) = timeline.activeAt(nowElapsed)
                val overall = nowElapsed.toFloat() / timeline.totalDurationMs.coerceAtLeast(1L).toFloat()
                val phase = overall * (2f * PI.toFloat())
                val outBmp = Bitmap.createBitmap(
                    previewPainter.width,
                    previewPainter.height,
                    Bitmap.Config.ARGB_8888,
                )
                previewPainter.renderFrame(
                    target = outBmp,
                    isAnimatedVideo = exportFormat == PrismExportFormat.VIDEO_MP4,
                    activeLineOrder = activeOrd,
                    lineSweepFraction = sweep,
                    overallProgress = overall,
                    phaseRad = phase,
                )
                previewBitmap = outBmp
                previewTick++
            }
            kotlinx.coroutines.delay(if (exportFormat == PrismExportFormat.VIDEO_MP4) 42L else 250L)
        }
    }

    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableFloatStateOf(0f) }

    suspend fun generateOutputFile(forShare: Boolean) {
        if (isExporting) return
        val caption = "${currentReq.songTitle} — ${currentReq.artists}"
        if (exportFormat == PrismExportFormat.PLAIN_TEXT) {
            shareLyricsAsText(
                context = context,
                payload = LyricsSharePayload(
                    lyricsText = pickedTexts.joinToString("\n"),
                    songTitle = currentReq.songTitle,
                    artists = currentReq.artists,
                ),
                songId = currentReq.songId,
            )
            PrismShareStudioController.close()
            return
        }

        isExporting = true
        exportProgress = 0.04f
        try {
            if (exportFormat == PrismExportFormat.IMAGE_PNG) {
                val file = withContext(Dispatchers.Default) {
                    val hdW = 1080
                    val hdH = if (isStoryAspect) 1920 else 1080
                    val hdPainter = PrismCardPainter(
                        width = hdW,
                        height = hdH,
                        songTitle = currentReq.songTitle,
                        artists = currentReq.artists,
                        pickedLines = pickedTexts,
                        template = template,
                        showBrandMark = showBrandMark,
                        coverBitmap = coverBitmap,
                        fallbackAccentArgb = currentReq.accentColorArgb,
                    )
                    val bmp = Bitmap.createBitmap(hdW, hdH, Bitmap.Config.ARGB_8888)
                    hdPainter.renderFrame(bmp, false, 0, 1f, 0.5f, 0.8f)
                    val outDir = File(context.cacheDir, "prism_shares").apply { mkdirs() }
                    val f = File(outDir, "Noctyra_Lyrics_${System.currentTimeMillis()}.png")
                    FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    f
                }
                exportProgress = 1f
                if (forShare) {
                    shareMediaFile(context, file, "image/png", caption)
                } else {
                    val uri = saveFileToGallery(context, file, "image/png", isVideo = false)
                    Toast.makeText(
                        context,
                        if (uri != null) "Gambar Lirik HD tersimpan ke Galeri (Pictures/Noctyra)"
                        else "Gagal menyimpan gambar",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            } else {
                val vidW = 720
                val vidH = if (isStoryAspect) 1280 else 720
                val vidPainter = PrismCardPainter(
                    width = vidW,
                    height = vidH,
                    songTitle = currentReq.songTitle,
                    artists = currentReq.artists,
                    pickedLines = pickedTexts,
                    template = template,
                    showBrandMark = showBrandMark,
                    coverBitmap = coverBitmap,
                    fallbackAccentArgb = currentReq.accentColorArgb,
                )
                val mp4 = exportPrismLyricsVideoMp4(
                    context = context,
                    painter = vidPainter,
                    timeline = timeline,
                    onProgress = { p -> exportProgress = p },
                )
                if (mp4 == null) {
                    Toast.makeText(context, "Gagal merender video MP4 pada perangkat ini", Toast.LENGTH_SHORT).show()
                } else if (forShare) {
                    shareMediaFile(context, mp4, "video/mp4", caption)
                } else {
                    val uri = saveFileToGallery(context, mp4, "video/mp4", isVideo = true)
                    Toast.makeText(
                        context,
                        if (uri != null) "Video Lirik MP4 tersimpan ke Galeri (Movies/Noctyra)"
                        else "Gagal menyimpan video",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        } finally {
            isExporting = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isExporting) PrismShareStudioController.close() },
        sheetState = sheetState,
        containerColor = Color(0xFF0C101B),
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "✦ Prism Lyrics Video & Card Studio",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = "Buat Video Lirik Animasi (MP4) atau Gambar Kartu HD (PNG)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.68f),
                    )
                }
            }

            // 1. Format Switcher (Video MP4 / Gambar HD / Teks)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                PrismExportFormat.entries.forEach { fmt ->
                    val sel = exportFormat == fmt
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (sel) Color(0xFF7CE8FF) else Color.White.copy(alpha = 0.09f))
                            .border(
                                0.8.dp,
                                if (sel) Color.White else Color.White.copy(alpha = 0.18f),
                                CircleShape,
                            )
                            .clickable(enabled = !isExporting) { exportFormat = fmt }
                            .padding(vertical = 9.dp),
                    ) {
                        Text(
                            text = fmt.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) Color(0xFF04101E) else Color.White,
                            maxLines = 1,
                        )
                    }
                }
            }

            // 2. Aspect Ratio + Brand Toggle Row
            if (exportFormat != PrismExportFormat.PLAIN_TEXT) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    listOf(true to "📱 9:16 Story (IG/WA/TikTok)", false to "⬜ 1:1 Post Square").forEach { (story, label) ->
                        val sel = isStoryAspect == story
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (sel) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.07f))
                                .border(
                                    0.8.dp,
                                    if (sel) Color(0xFF7CE8FF) else Color.White.copy(alpha = 0.14f),
                                    CircleShape,
                                )
                                .clickable(enabled = !isExporting) { isStoryAspect = story }
                                .padding(vertical = 7.dp, horizontal = 8.dp),
                        ) {
                            Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1)
                        }
                    }
                }

                // 3. Horizontally Scrollable Prism Card Templates
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(PrismCardTemplate.entries) { item ->
                        val sel = template == item
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (sel) Color(0xFF7CE8FF).copy(alpha = 0.28f)
                                    else Color.White.copy(alpha = 0.08f),
                                )
                                .border(
                                    0.85.dp,
                                    if (sel) Color(0xFF7CE8FF) else Color.White.copy(alpha = 0.16f),
                                    CircleShape,
                                )
                                .clickable(enabled = !isExporting) { template = item }
                                .padding(horizontal = 13.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = item.label,
                                fontSize = 12.sp,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                color = Color.White,
                            )
                        }
                    }
                }

                // 4. Live Animated Preview Frame
                @Suppress("UNUSED_EXPRESSION")
                previewTick
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(if (isStoryAspect) 196.dp else 236.dp)
                        .aspectRatio(if (isStoryAspect) 9f / 16f else 1f)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(20.dp)),
                ) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "Live Lyrics Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // 5. Horizontally Scrollable Line Picker (Pick 1–6 Lyrics Lines)
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Pilih Baris Lirik (${selectedIndices.size}/6 dipilih · Geser ke samping)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.78f),
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    itemsIndexed(currentReq.lines) { idx, entry ->
                        val picked = idx in selectedIndices
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (picked) Color(0xFF7CE8FF).copy(alpha = 0.26f)
                                    else Color.White.copy(alpha = 0.07f),
                                )
                                .border(
                                    0.8.dp,
                                    if (picked) Color(0xFF7CE8FF) else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(14.dp),
                                )
                                .clickable(enabled = !isExporting) {
                                    selectedIndices = when {
                                        picked && selectedIndices.size > 1 -> selectedIndices - idx
                                        !picked && selectedIndices.size < 6 -> selectedIndices + idx
                                        !picked -> selectedIndices.drop(1) + idx
                                        else -> selectedIndices
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = entry.text,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal,
                                color = Color.White,
                                modifier = Modifier.width(160.dp),
                            )
                        }
                    }
                }
            }

            if (isExporting) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    LinearProgressIndicator(
                        progress = { exportProgress.coerceIn(0f, 1f) },
                        color = Color(0xFF7CE8FF),
                        trackColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                    )
                    Text(
                        text = "Merender ${(exportProgress * 100).roundToInt()}%...",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF7CE8FF),
                    )
                }
            }

            // 6. Save to Gallery & Share Action Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            ) {
                if (exportFormat != PrismExportFormat.PLAIN_TEXT) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(0.9.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable(enabled = !isExporting) {
                                scope.launch { generateOutputFile(forShare = false) }
                            },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.download),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Text("Simpan Galeri", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF7CE8FF))
                        .clickable(enabled = !isExporting) {
                            scope.launch { generateOutputFile(forShare = true) }
                        },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (isExporting) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color(0xFF04101E),
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.ic_share),
                                contentDescription = null,
                                tint = Color(0xFF04101E),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = when (exportFormat) {
                                PrismExportFormat.VIDEO_MP4 -> "Bagikan Video"
                                PrismExportFormat.IMAGE_PNG -> "Bagikan Gambar"
                                PrismExportFormat.PLAIN_TEXT -> "Bagikan Teks"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF04101E),
                        )
                    }
                }
            }
        }
    }
}
