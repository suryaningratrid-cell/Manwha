/*
 * Noctyra Music (2026)
 * Prism × BitChord × Beatless Lyrics Image & Synced Audio+Video MP4 Export Studio
 * Features:
 *  - Featured `BEATLESS_CODE_VINYL` template (Spinning LP Vinyl + VS Code Python Typewriter Lyrics)
 *  - Real synced song audio muxed into exported `.mp4` (`MediaExtractor` -> PCM Fade -> `AAC-LC` + `H.264` `MediaMuxer`)
 *  - Live synced audio preview inside the Studio sheet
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
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.ConnectivityManager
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.palette.graphics.Palette
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.AudioQuality
import moe.rukamori.archivetune.lyrics.model.LyricsEntry
import moe.rukamori.archivetune.playback.engine.createMediaSourceFactory
import moe.rukamori.archivetune.ui.component.LyricsSharePayload
import moe.rukamori.archivetune.ui.component.shareLyricsAsText
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.utils.YTPlayerUtils
import okhttp3.OkHttpClient
import okhttp3.Request

enum class PrismExportFormat(val label: String) {
    VIDEO_MP4("🎬 Video MP4 + Suara"),
    IMAGE_PNG("🖼 Gambar HD"),
    PLAIN_TEXT("📝 Teks"),
}

enum class PrismCardTemplate(val label: String) {
    BEATLESS_CODE_VINYL("💻💿 Beatless Code + Vinyl"),
    PRISM_LIQUID_GLASS("✦ Prism Liquid Glass"),
    VINYL_TURNTABLE("💿 Vinyl Spin"),
    STORY_GRADIENT("🎨 Story Gradient"),
    AURORA_MOTION("🌌 Aurora Motion"),
    SAKURA_STARLIGHT("🌸 Sakura Glow"),
    MELO_MONOCHROME("● Melo OLED"),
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
            LyricsEntry(time = idx * 2800L, text = line, durationMs = 2800L)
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
    val clipStartMs: Long,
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

/**
 * Builds an audio-locked timeline (`clipStartMs` + per-line windows).
 * When selected lines carry real synced timestamps within an 18s span, exact relative timestamps
 * from the song are preserved so the singer's vocals match the Beatless typewriter / karaoke 1:1!
 */
private fun buildPrismTimeline(
    allLines: List<LyricsEntry>,
    pickedIndices: List<Int>,
): PrismVideoTimeline {
    if (pickedIndices.isEmpty()) {
        return PrismVideoTimeline(0L, listOf(PrismLineWindow(0, 0L, 6500L)), 6500L)
    }

    val firstIdx = pickedIndices.first()
    val firstEntry = allLines.getOrNull(firstIdx)
    val baseStartMs = firstEntry?.time?.coerceAtLeast(0L) ?: 0L
    val maxTotalMs = 17_500L

    // Check if picked indices are monotonically timed within a realistic clip window
    val lastIdx = pickedIndices.last()
    val lastEntry = allLines.getOrNull(lastIdx)
    val lastNext = allLines.getOrNull(lastIdx + 1)
    val naturalLastEnd = when {
        lastEntry == null -> baseStartMs + 6000L
        lastEntry.durationMs in 800L..7500L -> lastEntry.time + lastEntry.durationMs
        lastNext != null && lastNext.time > lastEntry.time ->
            lastEntry.time + (lastNext.time - lastEntry.time).coerceIn(1400L, 5200L)
        else -> lastEntry.time + 3000L
    }

    val isContiguousSynced = firstEntry != null &&
        lastEntry != null &&
        pickedIndices.zipWithNext().all { (a, b) -> b == a + 1 } &&
        (naturalLastEnd - baseStartMs) in 2500L..maxTotalMs

    if (isContiguousSynced) {
        val windows = mutableListOf<PrismLineWindow>()
        pickedIndices.forEachIndexed { orderIdx, srcIdx ->
            val entry = allLines.getOrNull(srcIdx) ?: return@forEachIndexed
            val nextEntry = allLines.getOrNull(srcIdx + 1)
            val relStart = (entry.time - baseStartMs).coerceAtLeast(0L)
            val relEnd = when {
                nextEntry != null && nextEntry.time > entry.time && orderIdx < pickedIndices.lastIndex ->
                    (nextEntry.time - baseStartMs).coerceAtMost(maxTotalMs)
                entry.durationMs in 800L..7000L ->
                    (relStart + entry.durationMs).coerceAtMost(maxTotalMs)
                nextEntry != null && nextEntry.time > entry.time ->
                    (relStart + (nextEntry.time - entry.time).coerceIn(1500L, 5000L)).coerceAtMost(maxTotalMs)
                else -> (relStart + 3000L).coerceAtMost(maxTotalMs)
            }
            if (relEnd > relStart + 250L) {
                windows += PrismLineWindow(orderIdx, relStart, relEnd)
            }
        }
        if (windows.isNotEmpty()) {
            val total = windows.last().endMs.coerceIn(3500L, maxTotalMs)
            val fixedLast = windows.last().copy(endMs = total)
            windows[windows.lastIndex] = fixedLast
            return PrismVideoTimeline(
                clipStartMs = baseStartMs,
                windows = windows,
                totalDurationMs = total,
            )
        }
    }

    val windows = mutableListOf<PrismLineWindow>()
    var cursorMs = 0L
    pickedIndices.forEachIndexed { orderIdx, srcIdx ->
        val entry = allLines.getOrNull(srcIdx) ?: return@forEachIndexed
        val nextEntry = allLines.getOrNull(srcIdx + 1)
        val rawDur = when {
            entry.durationMs in 900L..6500L -> entry.durationMs
            nextEntry != null && nextEntry.time > entry.time ->
                (nextEntry.time - entry.time).coerceIn(1500L, 4500L)
            else -> 2700L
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
    return PrismVideoTimeline(
        clipStartMs = baseStartMs,
        windows = windows,
        totalDurationMs = finalTotal,
    )
}

/**
 * Software Canvas painter shared 1:1 between Live Studio Preview, 1080p PNG, and H.264+AAC MP4!
 * Includes the signature `BEATLESS_CODE_VINYL` template (Spinning LP Vinyl + VS Code Python Typewriter).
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
    private val hiResVinylLabelBitmap: Bitmap?

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val activeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val dimTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    }
    private val monoBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }
    private val monoRegularPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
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
            val smallW = (width / 10).coerceAtLeast(32)
            val smallH = (height / 10).coerceAtLeast(32)
            val tiny = centerCropBitmap(src, smallW, smallH)
            val soft = fastBoxBlur(tiny, 3)
            Bitmap.createScaledBitmap(soft, width, height, true)
        }
        val thumbSize = (min(width, height) * 0.125f).roundToInt().coerceAtLeast(48)
        thumbBitmap = coverBitmap?.let { centerCropBitmap(it, thumbSize, thumbSize) }

        val labelSize = (min(width, height) * 0.28f).roundToInt().coerceAtLeast(96)
        hiResVinylLabelBitmap = coverBitmap?.let { centerCropBitmap(it, labelSize, labelSize) }
    }

    fun renderFrame(
        target: Bitmap,
        isAnimatedVideo: Boolean,
        activeLineOrder: Int,
        lineSweepFraction: Float,
        overallProgress: Float,
        phaseRad: Float,
    ) {
        if (template == PrismCardTemplate.BEATLESS_CODE_VINYL) {
            renderBeatlessCodeVinylFrame(
                target = target,
                isAnimatedVideo = isAnimatedVideo,
                activeLineOrder = activeLineOrder,
                lineSweepFraction = lineSweepFraction,
                overallProgress = overallProgress,
                phaseRad = phaseRad,
            )
            return
        }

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
                    (w * 0.85f).coerceAtLeast(1f),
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

                val orbA = ColorUtils.setAlphaComponent(vibrantColor, 115)
                val orbB = ColorUtils.setAlphaComponent(
                    if (template == PrismCardTemplate.SAKURA_STARLIGHT) 0xFFFF85B3.toInt() else 0xFF5CE1FF.toInt(),
                    90,
                )
                fillPaint.shader = RadialGradient(
                    w * (0.26f + 0.18f * cos(phaseRad)),
                    h * (0.24f + 0.12f * sin(phaseRad)),
                    (w * 0.78f).coerceAtLeast(1f),
                    intArrayOf(orbA, 0x00000000),
                    null,
                    Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, w, h, fillPaint)
                fillPaint.shader = RadialGradient(
                    w * (0.76f - 0.16f * sin(phaseRad * 0.8f)),
                    h * (0.72f + 0.10f * cos(phaseRad * 0.8f)),
                    (w * 0.72f).coerceAtLeast(1f),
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

        // 3. Header: Sleeve Artwork / Spinning Vinyl + Song Title & Artist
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
                canvas.rotate(overallProgress * 720f, cx, cy)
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

        // 4. Lyrics Passage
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

    /**
     * Featured "Beatless" Aesthetics Lyrics Video Renderer (`BEATLESS_CODE_VINYL`):
     * - Upper stage: Realistic spinning multi-groove LP Vinyl record with anisotropic specular cones,
     *   rotating album art label, metallic spindle, S-shaped tonearm, and live audio equalizer bars.
     * - Lower stage: VS Code / Python terminal window (`beatless_lyrics.py`) with macOS traffic-light dots,
     *   line numbers, syntax-highlighted header, and character-by-character typewriter lyrics + blinking `▋` cursor!
     */
    private fun renderBeatlessCodeVinylFrame(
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
        val isStory = height > (width * 1.2f)

        // 1. Deep Midnight Engineering Studio Backdrop + Blurred Cover Aura
        canvas.drawColor(0xFF070A12.toInt())
        if (scaledBlurredCover != null) {
            val bgPaint = Paint(Paint.FILTER_BITMAP_FLAG).apply { alpha = 64 }
            canvas.drawBitmap(scaledBlurredCover, 0f, 0f, bgPaint)
        }
        val accentBright = ColorUtils.blendARGB(vibrantColor, 0xFF5CE1FF.toInt(), 0.32f)
        fillPaint.shader = RadialGradient(
            w * 0.50f,
            h * (if (isStory) 0.24f else 0.28f),
            (minDim * 0.62f).coerceAtLeast(1f),
            intArrayOf(
                ColorUtils.setAlphaComponent(accentBright, 96),
                ColorUtils.setAlphaComponent(vibrantColor, 34),
                0x00000000,
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, fillPaint)
        fillPaint.shader = null

        // Subtle engineering grid dots
        fillPaint.color = 0x1688C0FF
        val gridStep = minDim * 0.055f
        var gy = gridStep * 0.6f
        while (gy < h) {
            var gx = gridStep * 0.6f
            while (gx < w) {
                canvas.drawCircle(gx, gy, max(1.2f, minDim * 0.002f), fillPaint)
                gx += gridStep
            }
            gy += gridStep
        }

        // 2. Upper Stage: Spinning LP Vinyl Turntable + Tonearm + Song Pill
        val vinylRadius = if (isStory) minDim * 0.245f else minDim * 0.165f
        val vinylCx = if (isStory) w * 0.48f else w * 0.28f
        val vinylCy = if (isStory) h * 0.225f else h * 0.22f
        val spinDeg = if (isAnimatedVideo) overallProgress * 900f else 28f

        // Platter ambient drop shadow & outer neon halo
        fillPaint.shader = RadialGradient(
            vinylCx,
            vinylCy + vinylRadius * 0.06f,
            (vinylRadius * 1.18f).coerceAtLeast(1f),
            intArrayOf(0xAA000000.toInt(), ColorUtils.setAlphaComponent(accentBright, 55), 0x00000000),
            floatArrayOf(0f, 0.78f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(vinylCx, vinylCy + vinylRadius * 0.04f, vinylRadius * 1.16f, fillPaint)
        fillPaint.shader = null

        // Outer metallic platter rim
        fillPaint.color = 0xFF1D2434.toInt()
        canvas.drawCircle(vinylCx, vinylCy, vinylRadius * 1.03f, fillPaint)

        // Obsidian Vinyl Disc body
        fillPaint.shader = RadialGradient(
            vinylCx - vinylRadius * 0.2f,
            vinylCy - vinylRadius * 0.2f,
            (vinylRadius * 1.1f).coerceAtLeast(1f),
            intArrayOf(0xFF1E222D.toInt(), 0xFF0B0D13.toInt(), 0xFF06070B.toInt()),
            floatArrayOf(0f, 0.65f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(vinylCx, vinylCy, vinylRadius, fillPaint)
        fillPaint.shader = null

        // Rotating Anisotropic Specular Light Cones + Concentric Micro-Grooves
        canvas.save()
        canvas.rotate(spinDeg, vinylCx, vinylCy)
        fillPaint.shader = SweepGradient(
            vinylCx,
            vinylCy,
            intArrayOf(
                0x00FFFFFF,
                0x2EFFFFFF,
                0x05FFFFFF,
                0x00FFFFFF,
                0x287CE8FF,
                0x00FFFFFF,
            ),
            floatArrayOf(0f, 0.14f, 0.28f, 0.50f, 0.66f, 1f),
        )
        canvas.drawCircle(vinylCx, vinylCy, vinylRadius * 0.98f, fillPaint)
        fillPaint.shader = null

        strokePaint.strokeWidth = max(1.1f, minDim * 0.0018f)
        for (g in 1..7) {
            val gr = vinylRadius * (0.50f + g * 0.066f)
            strokePaint.color = if (g % 2 == 0) 0x28FFFFFF else 0x167CE8FF
            canvas.drawCircle(vinylCx, vinylCy, gr, strokePaint)
        }

        // Rotating Center Record Cover Art Label
        val labelR = vinylRadius * 0.45f
        val labelRect = RectF(vinylCx - labelR, vinylCy - labelR, vinylCx + labelR, vinylCy + labelR)
        if (hiResVinylLabelBitmap != null) {
            canvas.save()
            val clipLabel = Path().apply { addCircle(vinylCx, vinylCy, labelR, Path.Direction.CW) }
            canvas.clipPath(clipLabel)
            canvas.drawBitmap(hiResVinylLabelBitmap, null, labelRect, Paint(Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        } else {
            fillPaint.color = vibrantColor
            canvas.drawCircle(vinylCx, vinylCy, labelR, fillPaint)
        }
        strokePaint.strokeWidth = max(2f, minDim * 0.0032f)
        strokePaint.color = ColorUtils.setAlphaComponent(accentBright, 210)
        canvas.drawCircle(vinylCx, vinylCy, labelR, strokePaint)
        canvas.restore()

        // Center Spindle Hole
        fillPaint.color = 0xFFE2E8F0.toInt()
        canvas.drawCircle(vinylCx, vinylCy, vinylRadius * 0.075f, fillPaint)
        fillPaint.color = 0xFF070A12.toInt()
        canvas.drawCircle(vinylCx, vinylCy, vinylRadius * 0.042f, fillPaint)

        // Audiophile S-Shaped Tonearm + Stylus Cartridge
        val pivotX = vinylCx + vinylRadius * 1.18f
        val pivotY = vinylCy - vinylRadius * 0.68f
        fillPaint.color = 0xFF283246.toInt()
        canvas.drawCircle(pivotX, pivotY, vinylRadius * 0.14f, fillPaint)
        strokePaint.color = 0xFFD0DCEB.toInt()
        strokePaint.strokeWidth = max(3f, minDim * 0.0055f)
        val stylusWobble = if (isAnimatedVideo) sin(phaseRad * 3f) * vinylRadius * 0.012f else 0f
        val stylusX = vinylCx + vinylRadius * 0.74f + stylusWobble
        val stylusY = vinylCy + vinylRadius * 0.34f
        val armPath = Path().apply {
            moveTo(pivotX, pivotY)
            cubicTo(
                pivotX + vinylRadius * 0.04f,
                pivotY + vinylRadius * 0.48f,
                stylusX + vinylRadius * 0.25f,
                stylusY - vinylRadius * 0.16f,
                stylusX,
                stylusY,
            )
        }
        canvas.drawPath(armPath, strokePaint)
        // Headshell cartridge
        fillPaint.color = accentBright
        canvas.save()
        canvas.rotate(26f, stylusX, stylusY)
        canvas.drawRoundRect(
            RectF(
                stylusX - vinylRadius * 0.06f,
                stylusY - vinylRadius * 0.04f,
                stylusX + vinylRadius * 0.09f,
                stylusY + vinylRadius * 0.05f,
            ),
            4f,
            4f,
            fillPaint,
        )
        canvas.restore()

        // Song Metadata + Mini Equalizer Badge
        if (isStory) {
            val pillTop = vinylCy + vinylRadius * 1.12f
            val pillH = minDim * 0.095f
            val pillRect = RectF(w * 0.08f, pillTop, w * 0.92f, pillTop + pillH)
            fillPaint.color = 0xB8111827.toInt()
            canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, fillPaint)
            strokePaint.strokeWidth = max(1.5f, minDim * 0.0024f)
            strokePaint.color = ColorUtils.setAlphaComponent(accentBright, 130)
            canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, strokePaint)

            titlePaint.textSize = minDim * 0.034f
            titlePaint.color = android.graphics.Color.WHITE
            subPaint.textSize = minDim * 0.025f
            subPaint.color = 0xFF94A3B8.toInt()
            val textMaxW = pillRect.width() - pillH * 1.8f
            canvas.drawText(
                ellipsizeLine(songTitle, titlePaint, textMaxW),
                pillRect.left + pillH * 0.45f,
                pillRect.top + pillH * 0.46f,
                titlePaint,
            )
            canvas.drawText(
                ellipsizeLine(artists, subPaint, textMaxW),
                pillRect.left + pillH * 0.45f,
                pillRect.top + pillH * 0.80f,
                subPaint,
            )
            // Mini animated equalizer on right side of pill
            val eqRight = pillRect.right - pillH * 0.42f
            val barW = max(3f, minDim * 0.006f)
            val gap = barW * 0.85f
            for (b in 0 until 5) {
                val amp = if (isAnimatedVideo) {
                    0.28f + 0.68f * abs(sin(phaseRad * 3.2f + b * 0.95f))
                } else {
                    0.35f + (b % 3) * 0.22f
                }
                val bh = pillH * 0.52f * amp
                val bx = eqRight - (4 - b) * (barW + gap) - barW
                val by = pillRect.centerY() - bh * 0.5f
                fillPaint.color = if (b % 2 == 0) accentBright else 0xFFFFFFFF.toInt()
                canvas.drawRoundRect(RectF(bx, by, bx + barW, by + bh), barW * 0.5f, barW * 0.5f, fillPaint)
            }
        } else {
            // Square layout: metadata to the right of the vinyl platter
            val metaLeft = vinylCx + vinylRadius * 1.38f
            val metaMaxW = (w * 0.93f - metaLeft).coerceAtLeast(80f)
            titlePaint.textSize = minDim * 0.040f
            titlePaint.color = android.graphics.Color.WHITE
            subPaint.textSize = minDim * 0.029f
            subPaint.color = 0xFFA5B4FC.toInt()
            canvas.drawText(ellipsizeLine(songTitle, titlePaint, metaMaxW), metaLeft, vinylCy - minDim * 0.015f, titlePaint)
            canvas.drawText(ellipsizeLine(artists, subPaint, metaMaxW), metaLeft, vinylCy + minDim * 0.032f, subPaint)
        }

        // 3. Lower Stage: VS Code / Python Terminal Window (`beatless_lyrics.py`)
        val termLeft = w * 0.06f
        val termRight = w * 0.94f
        val termTop = if (isStory) h * 0.445f else h * 0.42f
        val termBottom = if (isStory) h * 0.925f else h * 0.94f
        val termRect = RectF(termLeft, termTop, termRight, termBottom)
        val termCorner = minDim * 0.042f

        // Terminal window shadow & dark slate body (`#0D1117`)
        fillPaint.color = 0xEE0D1117.toInt()
        canvas.drawRoundRect(termRect, termCorner, termCorner, fillPaint)

        // Terminal Title Bar (`#161B22`)
        val titleBarH = minDim * 0.068f
        canvas.save()
        val termClip = Path().apply { addRoundRect(termRect, termCorner, termCorner, Path.Direction.CW) }
        canvas.clipPath(termClip)
        fillPaint.color = 0xFF161B22.toInt()
        canvas.drawRect(termLeft, termTop, termRight, termTop + titleBarH, fillPaint)

        // macOS Traffic-Light Dots
        val dotR = minDim * 0.0105f
        val dotY = termTop + titleBarH * 0.5f
        val dotStart = termLeft + minDim * 0.034f
        fillPaint.color = 0xFFFF5F56.toInt()
        canvas.drawCircle(dotStart, dotY, dotR, fillPaint)
        fillPaint.color = 0xFFFFBD2E.toInt()
        canvas.drawCircle(dotStart + dotR * 3.1f, dotY, dotR, fillPaint)
        fillPaint.color = 0xFF27C93F.toInt()
        canvas.drawCircle(dotStart + dotR * 6.2f, dotY, dotR, fillPaint)

        // Filename tab in title bar
        monoBoldPaint.textSize = minDim * 0.024f
        monoBoldPaint.color = 0xFFC9D1D9.toInt()
        val tabTitle = "beatless_lyrics.py — Noctyra"
        val tabX = dotStart + dotR * 9.5f
        canvas.drawText(
            ellipsizeLine(tabTitle, monoBoldPaint, (termRight - tabX - minDim * 0.03f).coerceAtLeast(40f)),
            tabX,
            dotY + monoBoldPaint.textSize * 0.35f,
            monoBoldPaint,
        )

        // Bottom status bar inside terminal (`#161B22`)
        val statusH = minDim * 0.052f
        val statusTop = termBottom - statusH
        fillPaint.color = 0xFF161B22.toInt()
        canvas.drawRect(termLeft, statusTop, termRight, termBottom, fillPaint)

        monoRegularPaint.textSize = minDim * 0.020f
        monoRegularPaint.color = accentBright
        val statusLeftText = if (isAnimatedVideo) "● RUN  Python 3.12  UTF-8" else "● READY  Python 3.12"
        canvas.drawText(
            statusLeftText,
            termLeft + minDim * 0.028f,
            statusTop + statusH * 0.66f,
            monoRegularPaint,
        )
        if (showBrandMark) {
            val brandTxt = "✦ Noctyra"
            monoBoldPaint.textSize = minDim * 0.020f
            monoBoldPaint.color = 0xFFE2E8F0.toInt()
            val bw = monoBoldPaint.measureText(brandTxt)
            canvas.drawText(brandTxt, termRight - bw - minDim * 0.028f, statusTop + statusH * 0.66f, monoBoldPaint)
        }

        // Progress hairline along top of status bar
        if (isAnimatedVideo) {
            val pH = max(3f, minDim * 0.0045f)
            fillPaint.color = 0x26FFFFFF
            canvas.drawRect(termLeft, statusTop - pH, termRight, statusTop, fillPaint)
            fillPaint.color = accentBright
            val pW = (termRight - termLeft) * overallProgress.coerceIn(0.02f, 1f)
            canvas.drawRect(termLeft, statusTop - pH, termLeft + pW, statusTop, fillPaint)
        }

        // 4. Syntax-Highlighted Code Header + Synced Typewriter Lyrics Body
        val editorTop = termTop + titleBarH + minDim * 0.024f
        val editorBottom = statusTop - minDim * 0.018f
        val availEditorH = (editorBottom - editorTop).coerceAtLeast(minDim * 0.18f)

        val gutterW = minDim * 0.068f
        val codeLeft = termLeft + gutterW + minDim * 0.014f
        val codeRight = termRight - minDim * 0.030f
        val codeMaxW = (codeRight - codeLeft).roundToInt().coerceAtLeast(80)

        // Gutter separator line
        strokePaint.strokeWidth = max(1f, minDim * 0.0018f)
        strokePaint.color = 0x22FFFFFF
        canvas.drawLine(termLeft + gutterW, termTop + titleBarH, termLeft + gutterW, statusTop, strokePaint)

        // Auto-fit monospace font size so header + all picked lyric lines fit cleanly
        val fontLadder = floatArrayOf(0.032f, 0.0285f, 0.0255f, 0.023f, 0.0205f)
        var codeFontSize = minDim * fontLadder.last()
        val headerLineCount = if (isStory) 2 else 1
        for (f in fontLadder) {
            val cand = minDim * f
            monoBoldPaint.textSize = cand
            val headerH = headerLineCount * (cand * 1.48f)
            var lyricsH = 0f
            pickedLines.forEach { rawLine ->
                val wrapped = StaticLayout.Builder
                    .obtain(">>> \"$rawLine\"▋", 0, rawLine.length + 7, monoBoldPaint, codeMaxW)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(0f, 1.16f)
                    .setIncludePad(false)
                    .build()
                lyricsH += wrapped.height + cand * 0.42f
            }
            if (headerH + lyricsH <= availEditorH) {
                codeFontSize = cand
                break
            }
        }

        monoBoldPaint.textSize = codeFontSize
        monoRegularPaint.textSize = codeFontSize
        val rowStep = codeFontSize * 1.46f
        var yCursor = editorTop + codeFontSize
        var lineNum = 1

        fun drawLineNumber(num: Int, baselineY: Float, isActive: Boolean) {
            val prevSize = monoRegularPaint.textSize
            monoRegularPaint.textSize = codeFontSize * 0.86f
            monoRegularPaint.color = if (isActive) accentBright else 0xFF485466.toInt()
            val s = "%02d".format(num)
            val nw = monoRegularPaint.measureText(s)
            canvas.drawText(s, termLeft + gutterW - nw - minDim * 0.012f, baselineY, monoRegularPaint)
            monoRegularPaint.textSize = prevSize
        }

        // Line 01: `from beatless import Vinyl, Lyrics`
        drawLineNumber(lineNum++, yCursor, false)
        drawSyntaxTokens(
            canvas = canvas,
            xStart = codeLeft,
            baselineY = yCursor,
            maxWidth = codeMaxW.toFloat(),
            paint = monoRegularPaint,
            tokens = listOf(
                "from " to 0xFFFF7B72.toInt(),
                "noctyra " to 0xFF79C0FF.toInt(),
                "import " to 0xFFFF7B72.toInt(),
                "Vinyl, Lyrics" to 0xFFD2A8FF.toInt(),
            ),
        )
        yCursor += rowStep

        if (isStory) {
            // Line 02: `async def play_chorus():`
            drawLineNumber(lineNum++, yCursor, false)
            drawSyntaxTokens(
                canvas = canvas,
                xStart = codeLeft,
                baselineY = yCursor,
                maxWidth = codeMaxW.toFloat(),
                paint = monoRegularPaint,
                tokens = listOf(
                    "async def " to 0xFFFF7B72.toInt(),
                    "sing_lyrics" to 0xFFD2A8FF.toInt(),
                    "():" to 0xFFC9D1D9.toInt(),
                ),
            )
            yCursor += rowStep * 1.05f
        }

        // Render each selected lyric line as executable Python typewriter code!
        val topOfLyrics = yCursor - codeFontSize * 0.85f
        pickedLines.forEachIndexed { idx, line ->
            val isLit = !isAnimatedVideo || idx == activeLineOrder
            val isPast = isAnimatedVideo && idx < activeLineOrder

            val displayString: String
            val textPaintToUse: TextPaint
            when {
                !isAnimatedVideo -> {
                    displayString = ">>> \"$line\""
                    monoBoldPaint.color = if (idx == 0) accentBright else 0xFFE6EDF3.toInt()
                    textPaintToUse = monoBoldPaint
                }
                isLit -> {
                    val revealCount = (line.length * lineSweepFraction.coerceIn(0.04f, 1f))
                        .roundToInt()
                        .coerceIn(1, line.length)
                    val typed = line.substring(0, revealCount)
                    val cursorOn = revealCount < line.length || sin(phaseRad * 8f) >= -0.2f
                    val blockCursor = if (cursorOn) "▋" else " "
                    displayString = ">>> \"$typed\"$blockCursor"
                    monoBoldPaint.color = 0xFFFFFFFF.toInt()
                    monoBoldPaint.setShadowLayer(
                        minDim * 0.016f,
                        0f,
                        0f,
                        ColorUtils.setAlphaComponent(accentBright, 195),
                    )
                    textPaintToUse = monoBoldPaint
                }
                isPast -> {
                    displayString = "✓ \"$line\""
                    monoRegularPaint.color = 0xFF7EE787.toInt() // executed green!
                    textPaintToUse = monoRegularPaint
                }
                else -> {
                    displayString = "# $line"
                    monoRegularPaint.color = 0xFF546275.toInt() // upcoming comment!
                    textPaintToUse = monoRegularPaint
                }
            }

            val sl = StaticLayout.Builder
                .obtain(displayString, 0, displayString.length, textPaintToUse, codeMaxW)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 1.16f)
                .setIncludePad(false)
                .build()

            val rowTop = topOfLyrics + (yCursor - topOfLyrics - codeFontSize * 0.82f)
            if (isAnimatedVideo && isLit) {
                // Active IDE line highlight + left neon bar
                val hlRect = RectF(
                    termLeft + 2f,
                    rowTop - codeFontSize * 0.18f,
                    termRight - 2f,
                    rowTop + sl.height + codeFontSize * 0.22f,
                )
                fillPaint.color = ColorUtils.setAlphaComponent(accentBright, 36)
                canvas.drawRect(hlRect, fillPaint)
                fillPaint.color = accentBright
                canvas.drawRect(termLeft + 2f, hlRect.top, termLeft + 2f + max(3f, minDim * 0.005f), hlRect.bottom, fillPaint)
            }

            drawLineNumber(lineNum++, rowTop + codeFontSize * 0.84f, isLit && isAnimatedVideo)

            canvas.save()
            canvas.translate(codeLeft, rowTop)
            sl.draw(canvas)
            monoBoldPaint.clearShadowLayer()
            canvas.restore()

            yCursor = rowTop + sl.height + codeFontSize * 1.24f
        }
        canvas.restore() // end termClip

        // Outer glowing border around terminal window
        strokePaint.strokeWidth = max(1.8f, minDim * 0.0028f)
        strokePaint.shader = LinearGradient(
            termLeft,
            termTop,
            termRight,
            termBottom,
            intArrayOf(
                ColorUtils.setAlphaComponent(accentBright, 190),
                0x55FFFFFF,
                ColorUtils.setAlphaComponent(vibrantColor, 150),
            ),
            null,
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(termRect, termCorner, termCorner, strokePaint)
        strokePaint.shader = null
    }

    private fun drawSyntaxTokens(
        canvas: Canvas,
        xStart: Float,
        baselineY: Float,
        maxWidth: Float,
        paint: TextPaint,
        tokens: List<Pair<String, Int>>,
    ) {
        var x = xStart
        val limitX = xStart + maxWidth
        for ((txt, col) in tokens) {
            if (x >= limitX) break
            paint.color = col
            val avail = (limitX - x).coerceAtLeast(0f)
            val clipped = ellipsizeLine(txt, paint, avail)
            canvas.drawText(clipped, x, baselineY, paint)
            x += paint.measureText(clipped)
        }
    }
}

private fun ellipsizeLine(text: String, paint: TextPaint, maxWidth: Float): String {
    if (maxWidth <= 0f) return ""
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

// ============================================================================
// REAL SYNCED SONG AUDIO EXTRACTOR & UNIVERSAL AAC-LC TRANSCODER FOR MP4 MUXER
// ============================================================================

private sealed interface StudioAudioSource {
    data class Local(val uri: Uri) : StudioAudioSource
    data class Cached(
        val cache: androidx.media3.datasource.cache.Cache,
        val cacheKey: String,
        val songId: String,
    ) : StudioAudioSource
    data class Remote(val streamUrl: String, val contentLength: Long?) : StudioAudioSource
}

private data class EncodedAudioPacket(
    val bytes: ByteArray,
    val ptsUs: Long,
    val flags: Int,
)

private data class PreparedAacTrack(
    val format: MediaFormat,
    val packets: List<EncodedAudioPacket>,
)

private val studioAudioHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
}

private fun findFullyOrSubstantiallyCachedKey(
    musicService: moe.rukamori.archivetune.playback.MusicService?,
    songId: String,
): StudioAudioSource.Cached? {
    val svc = musicService ?: return null
    val candidateKeys = listOf(
        moe.rukamori.archivetune.playback.engine.ytStreamCacheKey(songId),
        moe.rukamori.archivetune.playback.engine.flacStreamCacheKey(songId),
        songId,
        moe.rukamori.archivetune.playback.engine.flacCacheKey(songId),
    )
    val caches = listOf(svc.downloadCache, svc.playerCache)
    for (cache in caches) {
        for (key in candidateKeys) {
            val metaLen = runCatching {
                cache.getContentMetadata(key)
                    .get(androidx.media3.datasource.cache.ContentMetadata.KEY_CONTENT_LENGTH, -1L)
            }.getOrDefault(-1L)
            if (metaLen > 0L && runCatching { cache.isCached(key, 0L, metaLen) }.getOrDefault(false)) {
                return StudioAudioSource.Cached(cache = cache, cacheKey = key, songId = songId)
            }
            // Fallback if metadata length was omitted on an older cached entry: verify contiguous span from 0L
            val spans = runCatching { cache.getCachedSpans(key) }.getOrNull().orEmpty().sortedBy { it.position }
            if (spans.isNotEmpty() && spans.first().position == 0L) {
                var contiguousEnd = 0L
                for (sp in spans) {
                    if (!sp.isCached || sp.position > contiguousEnd) break
                    contiguousEnd = kotlin.math.max(contiguousEnd, sp.position + sp.length)
                }
                if ((metaLen > 0L && contiguousEnd >= metaLen) || (metaLen <= 0L && contiguousEnd >= 1_200_000L)) {
                    return StudioAudioSource.Cached(cache = cache, cacheKey = key, songId = songId)
                }
            }
        }
    }
    return null
}

private suspend fun resolveStudioAudioSource(
    context: Context,
    songId: String?,
    localMediaUri: Uri?,
    musicService: moe.rukamori.archivetune.playback.MusicService?,
): StudioAudioSource? = withContext(Dispatchers.IO) {
    if (localMediaUri != null &&
        (localMediaUri.scheme == "content" || localMediaUri.scheme == "file")
    ) {
        return@withContext StudioAudioSource.Local(localMediaUri)
    }
    val id = songId?.takeIf { it.isNotBlank() } ?: return@withContext null

    // Zero-Quota Cache-First: reuse `downloadCache` / `playerCache` directly (0 API calls, 0 internet bytes, works offline!)
    findFullyOrSubstantiallyCachedKey(musicService, id)?.let { cachedHit ->
        return@withContext cachedHit
    }

    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val playbackData = try {
        YTPlayerUtils.playerResponseForPlayback(
            videoId = id,
            audioQuality = AudioQuality.AUTO,
            connectivityManager = cm,
        ).getOrNull() ?: YTPlayerUtils.playerResponseForDownload(
            videoId = id,
            audioQuality = AudioQuality.AUTO,
            connectivityManager = cm,
        ).getOrNull()
    } catch (ce: CancellationException) {
        throw ce
    } catch (_: Throwable) {
        null
    } ?: return@withContext null

    if (playbackData.streamUrl.isBlank()) return@withContext null
    StudioAudioSource.Remote(
        streamUrl = playbackData.streamUrl,
        contentLength = playbackData.format.contentLength,
    )
}

/**
 * Downloads the stream in 512 KB HTTP `Range` chunks (bypasses YouTube CDN non-ranged throttling)
 * to a temporary file so `MediaExtractor` seeks instantaneously on local flash storage.
 */
private fun downloadRemoteAudioToTempFile(
    context: Context,
    streamUrl: String,
    contentLength: Long?,
): File? {
    val dir = File(context.cacheDir, "prism_audio_tmp").apply { mkdirs() }
    val outFile = File(dir, "clip_src_${System.currentTimeMillis()}.bin")
    val maxBytes = (contentLength ?: 9_500_000L).coerceAtMost(14_000_000L)
    val chunkSize = 524_288L // 512 KB

    return try {
        FileOutputStream(outFile).use { fos ->
            var offset = 0L
            var knownTotal = maxBytes
            val copyBuf = ByteArray(32_768)

            while (offset < knownTotal) {
                val end = min(offset + chunkSize - 1L, knownTotal - 1L)
                val req = Request.Builder()
                    .url(streamUrl)
                    .header("Range", "bytes=$offset-$end")
                    .header(
                        "User-Agent",
                        "com.google.android.youtube.music/7.03.52 (Linux; U; Android 14)",
                    )
                    .build()

                var stopLoop = false
                studioAudioHttpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        stopLoop = true
                        return@use
                    }
                    // Parse `Content-Range: bytes 0-524287/3412890` if present
                    resp.header("Content-Range")?.let { cr ->
                        val slash = cr.lastIndexOf('/')
                        if (slash > 0) {
                            cr.substring(slash + 1).trim().toLongOrNull()?.let { total ->
                                knownTotal = min(total, 14_000_000L)
                            }
                        }
                    }
                    val body = resp.body ?: run {
                        stopLoop = true
                        return@use
                    }
                    val stream = body.byteStream()
                    var chunkRead = 0L
                    while (true) {
                        val n = stream.read(copyBuf)
                        if (n <= 0) break
                        fos.write(copyBuf, 0, n)
                        chunkRead += n
                        if (resp.code == 200 && offset + chunkRead >= knownTotal) break
                    }
                    if (resp.code == 200 || chunkRead <= 0L) {
                        offset += chunkRead
                        stopLoop = true
                    } else {
                        offset += chunkRead
                    }
                }
                if (stopLoop) break
            }
        }
        outFile.takeIf { it.exists() && it.length() > 8_192L } ?: run {
            outFile.delete()
            null
        }
    } catch (_: Throwable) {
        runCatching { outFile.delete() }
        null
    }
}

/**
 * Universal audio clip pipeline:
 * 1. Extracts `[clipStartMs .. clipStartMs + durationMs]` via `MediaExtractor`
 * 2. Decodes ANY source codec (YouTube Opus `audio/opus`, Vorbis, MP3, FLAC, M4A AAC) to 16-bit PCM
 * 3. Applies smooth 120ms fade-in & 220ms fade-out
 * 4. Encodes to universal `AAC-LC` (`audio/mp4a-latm`, 128 kbps) so `MediaMuxer` produces a 100% compatible MP4!
 */
private suspend fun prepareSyncedAacAudioTrack(
    context: Context,
    source: StudioAudioSource,
    clipStartMs: Long,
    durationMs: Long,
): PreparedAacTrack? = withContext(Dispatchers.IO) {
    var tempFile: File? = null
    var extractor: MediaExtractor? = null
    var decoder: MediaCodec? = null
    var encoder: MediaCodec? = null

    try {
        extractor = MediaExtractor()
        when (source) {
            is StudioAudioSource.Local -> extractor.setDataSource(context, source.uri, null)
            is StudioAudioSource.Cached -> {
                extractor.setDataSource(
                    moe.rukamori.archivetune.playback.smart.CacheMediaDataSource(
                        cache = source.cache,
                        cacheKey = source.cacheKey,
                    ),
                )
            }
            is StudioAudioSource.Remote -> {
                val estNeededBytes = ((clipStartMs + durationMs + 8_000L) * 32L)
                    .coerceIn(786_432L, 11_000_000L)
                val boundedLen = source.contentLength?.let { kotlin.math.min(it, estNeededBytes) } ?: estNeededBytes
                tempFile = downloadRemoteAudioToTempFile(context, source.streamUrl, boundedLen)
                    ?: return@withContext null
                extractor.setDataSource(tempFile.absolutePath)
            }
        }

        var audioTrackIndex = -1
        var srcFormat: MediaFormat? = null
        var srcMime = ""
        for (i in 0 until extractor.trackCount) {
            val fmt = extractor.getTrackFormat(i)
            val mime = fmt.getString(MediaFormat.KEY_MIME).orEmpty()
            if (mime.startsWith("audio/")) {
                audioTrackIndex = i
                srcFormat = fmt
                srcMime = mime
                break
            }
        }
        val trackFmt = srcFormat ?: return@withContext null
        extractor.selectTrack(audioTrackIndex)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            runCatching {
                trackFmt.setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
            }
        }

        val clipStartUs = clipStartMs.coerceAtLeast(0L) * 1000L
        val clipDurationUs = durationMs.coerceIn(1500L, 20_000L) * 1000L
        val clipEndUs = clipStartUs + clipDurationUs

        extractor.seekTo(clipStartUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

        var pcmSampleRate = runCatching { trackFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE) }
            .getOrDefault(44_100)
            .coerceIn(8_000, 96_000)
        var pcmChannels = runCatching { trackFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT) }
            .getOrDefault(2)
            .coerceIn(1, 2)
        var pcmEncoding = AudioFormat.ENCODING_PCM_16BIT

        decoder = MediaCodec.createDecoderByType(srcMime)
        decoder.configure(trackFmt, null, null, 0)
        decoder.start()

        val pcmOut = ByteArrayOutputStream(2 * 1024 * 1024)
        val decInfo = MediaCodec.BufferInfo()
        var inputDone = false
        var outputDone = false
        var safety = 0

        while (!outputDone && safety++ < 25_000) {
            if (!inputDone) {
                val inIdx = decoder.dequeueInputBuffer(5_000L)
                if (inIdx >= 0) {
                    val inBuf = decoder.getInputBuffer(inIdx)
                    if (inBuf != null) {
                        inBuf.clear()
                        val sampleSize = extractor.readSampleData(inBuf, 0)
                        val sampleTimeUs = extractor.sampleTime
                        if (sampleSize < 0 || (sampleTimeUs > clipEndUs + 350_000L)) {
                            decoder.queueInputBuffer(
                                inIdx,
                                0,
                                0,
                                0L,
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM,
                            )
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(
                                inIdx,
                                0,
                                sampleSize,
                                sampleTimeUs.coerceAtLeast(0L),
                                0,
                            )
                            extractor.advance()
                        }
                    }
                }
            }

            val outIdx = decoder.dequeueOutputBuffer(decInfo, 5_000L)
            when {
                outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    val of = decoder.outputFormat
                    pcmSampleRate = runCatching { of.getInteger(MediaFormat.KEY_SAMPLE_RATE) }
                        .getOrDefault(pcmSampleRate)
                        .coerceIn(8_000, 96_000)
                    pcmChannels = runCatching { of.getInteger(MediaFormat.KEY_CHANNEL_COUNT) }
                        .getOrDefault(pcmChannels)
                        .coerceIn(1, 2)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && of.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                        pcmEncoding = runCatching { of.getInteger(MediaFormat.KEY_PCM_ENCODING) }
                            .getOrDefault(AudioFormat.ENCODING_PCM_16BIT)
                    }
                }
                outIdx >= 0 -> {
                    val outBuf = decoder.getOutputBuffer(outIdx)
                    if (outBuf != null && decInfo.size > 0 &&
                        (decInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0
                    ) {
                        outBuf.position(decInfo.offset)
                        outBuf.limit(decInfo.offset + decInfo.size)
                        val rawBytes = ByteArray(decInfo.size)
                        outBuf.get(rawBytes)

                        val pcm16 = if (pcmEncoding == AudioFormat.ENCODING_PCM_FLOAT) {
                            convertFloatPcmTo16BitLe(rawBytes)
                        } else {
                            rawBytes
                        }

                        val bytesPerSec = (pcmSampleRate * pcmChannels * 2).coerceAtLeast(1)
                        val frameDurationUs = (pcm16.size * 1_000_000L) / bytesPerSec
                        val frameEndUs = decInfo.presentationTimeUs + frameDurationUs

                        if (frameEndUs > clipStartUs) {
                            var startByte = 0
                            if (decInfo.presentationTimeUs < clipStartUs) {
                                val skipUs = clipStartUs - decInfo.presentationTimeUs
                                val frameAlign = pcmChannels * 2
                                startByte = (((skipUs * bytesPerSec) / 1_000_000L).toInt() / frameAlign) * frameAlign
                                startByte = startByte.coerceIn(0, pcm16.size)
                            }
                            val targetMaxBytes = ((clipDurationUs * bytesPerSec) / 1_000_000L).toInt()
                            val remainingNeed = (targetMaxBytes - pcmOut.size()).coerceAtLeast(0)
                            val copyLen = min(pcm16.size - startByte, remainingNeed)
                            if (copyLen > 0) {
                                pcmOut.write(pcm16, startByte, copyLen)
                            }
                            if (pcmOut.size() >= targetMaxBytes) {
                                outputDone = true
                            }
                        }
                    }
                    decoder.releaseOutputBuffer(outIdx, false)
                    if ((decInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        outputDone = true
                    }
                }
            }
        }

        val pcmData = pcmOut.toByteArray()
        if (pcmData.size < 4096) return@withContext null

        // Apply silky 120ms fade-in & 220ms fade-out on 16-bit LE PCM samples
        applyPcm16FadeInOut(
            pcm = pcmData,
            sampleRate = pcmSampleRate,
            channels = pcmChannels,
            fadeInMs = 120,
            fadeOutMs = 220,
        )

        // Encode 16-bit PCM -> Universal AAC-LC (`audio/mp4a-latm`)
        val aacFormat = MediaFormat.createAudioFormat(
            MediaFormat.MIMETYPE_AUDIO_AAC,
            pcmSampleRate,
            pcmChannels,
        ).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, 128_000)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 32_768)
        }

        encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        encoder.configure(aacFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        encoder.start()

        val packets = mutableListOf<EncodedAudioPacket>()
        var muxAudioFormat: MediaFormat? = null
        val encInfo = MediaCodec.BufferInfo()
        val bytesPerSec = (pcmSampleRate * pcmChannels * 2).coerceAtLeast(1)
        var readCursor = 0
        var encInputDone = false
        var encOutputDone = false
        var lastPtsUs = 0L
        var encSafety = 0

        while (!encOutputDone && encSafety++ < 25_000) {
            if (!encInputDone) {
                val inIdx = encoder.dequeueInputBuffer(5_000L)
                if (inIdx >= 0) {
                    val inBuf = encoder.getInputBuffer(inIdx)
                    if (inBuf != null) {
                        inBuf.clear()
                        val remaining = pcmData.size - readCursor
                        if (remaining <= 0) {
                            val eosPts = (pcmData.size * 1_000_000L) / bytesPerSec
                            encoder.queueInputBuffer(
                                inIdx,
                                0,
                                0,
                                eosPts,
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM,
                            )
                            encInputDone = true
                        } else {
                            val frameAlign = pcmChannels * 2
                            val chunk = (min(remaining, min(inBuf.remaining(), 8192)) / frameAlign) * frameAlign
                            val sendLen = if (chunk > 0) chunk else remaining
                            val ptsUs = (readCursor * 1_000_000L) / bytesPerSec
                            inBuf.put(pcmData, readCursor, sendLen)
                            encoder.queueInputBuffer(inIdx, 0, sendLen, ptsUs, 0)
                            readCursor += sendLen
                        }
                    }
                }
            }

            val outIdx = encoder.dequeueOutputBuffer(encInfo, 5_000L)
            when {
                outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    muxAudioFormat = encoder.outputFormat
                }
                outIdx >= 0 -> {
                    val outBuf = encoder.getOutputBuffer(outIdx)
                    if (outBuf != null &&
                        encInfo.size > 0 &&
                        (encInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0
                    ) {
                        outBuf.position(encInfo.offset)
                        outBuf.limit(encInfo.offset + encInfo.size)
                        val bytes = ByteArray(encInfo.size)
                        outBuf.get(bytes)
                        val monotonicPts = max(lastPtsUs, encInfo.presentationTimeUs.coerceAtLeast(0L))
                        lastPtsUs = monotonicPts + 1L
                        packets += EncodedAudioPacket(
                            bytes = bytes,
                            ptsUs = monotonicPts,
                            flags = encInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM.inv(),
                        )
                    }
                    encoder.releaseOutputBuffer(outIdx, false)
                    if ((encInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        encOutputDone = true
                    }
                }
            }
        }

        val finalFmt = muxAudioFormat ?: return@withContext null
        if (packets.isEmpty()) return@withContext null
        PreparedAacTrack(format = finalFmt, packets = packets)
    } catch (_: Throwable) {
        null
    } finally {
        runCatching { decoder?.stop() }
        runCatching { decoder?.release() }
        runCatching { encoder?.stop() }
        runCatching { encoder?.release() }
        runCatching { extractor?.release() }
        runCatching { tempFile?.delete() }
    }
}

private fun convertFloatPcmTo16BitLe(floatBytes: ByteArray): ByteArray {
    val sampleCount = floatBytes.size / 4
    val src = ByteBuffer.wrap(floatBytes).order(ByteOrder.LITTLE_ENDIAN)
    val dst = ByteBuffer.allocate(sampleCount * 2).order(ByteOrder.LITTLE_ENDIAN)
    for (i in 0 until sampleCount) {
        val f = src.float.coerceIn(-1f, 1f)
        val s = (f * 32767f).roundToInt().coerceIn(-32768, 32767).toShort()
        dst.putShort(s)
    }
    return dst.array()
}

private fun applyPcm16FadeInOut(
    pcm: ByteArray,
    sampleRate: Int,
    channels: Int,
    fadeInMs: Int,
    fadeOutMs: Int,
) {
    val totalSamples = pcm.size / 2
    val ch = channels.coerceAtLeast(1)
    val totalFrames = totalSamples / ch
    if (totalFrames <= 0) return

    val fadeInFrames = ((sampleRate * fadeInMs) / 1000).coerceIn(1, totalFrames / 3 + 1)
    val fadeOutFrames = ((sampleRate * fadeOutMs) / 1000).coerceIn(1, totalFrames / 3 + 1)
    val buf = ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN)

    for (frame in 0 until fadeInFrames) {
        val gain = frame.toFloat() / fadeInFrames.toFloat()
        for (c in 0 until ch) {
            val bytePos = (frame * ch + c) * 2
            if (bytePos + 1 < pcm.size) {
                val s = buf.getShort(bytePos)
                buf.putShort(bytePos, (s * gain).roundToInt().coerceIn(-32768, 32767).toShort())
            }
        }
    }
    val outStartFrame = (totalFrames - fadeOutFrames).coerceAtLeast(0)
    for (frame in outStartFrame until totalFrames) {
        val gain = (totalFrames - 1 - frame).toFloat() / fadeOutFrames.toFloat()
        for (c in 0 until ch) {
            val bytePos = (frame * ch + c) * 2
            if (bytePos + 1 < pcm.size) {
                val s = buf.getShort(bytePos)
                buf.putShort(bytePos, (s * gain).roundToInt().coerceIn(-32768, 32767).toShort())
            }
        }
    }
}

/**
 * Hardware H.264 + Synced AAC-LC MP4 encoder (`MediaCodec` + `MediaMuxer`).
 */
private suspend fun exportPrismLyricsVideoMp4(
    context: Context,
    painter: PrismCardPainter,
    timeline: PrismVideoTimeline,
    audioSource: StudioAudioSource?,
    includeAudio: Boolean,
    onProgress: (Float) -> Unit,
): Pair<File?, Boolean> = withContext(Dispatchers.Default) {
    var hasMuxedAudio = false
    val file = runCatching {
        onProgress(0.03f)
        val preparedAudio = if (includeAudio && audioSource != null) {
            prepareSyncedAacAudioTrack(
                context = context,
                source = audioSource,
                clipStartMs = timeline.clipStartMs,
                durationMs = timeline.totalDurationMs,
            )
        } else {
            null
        }
        val baseProgress = if (includeAudio && audioSource != null) 0.22f else 0.04f
        onProgress(baseProgress)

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
            setInteger(MediaFormat.KEY_BIT_RATE, 3_800_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var videoTrackIndex = -1
        var audioTrackIndex = -1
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
                                videoTrackIndex = muxer.addTrack(codec.outputFormat)
                                if (preparedAudio != null) {
                                    audioTrackIndex = runCatching { muxer.addTrack(preparedAudio.format) }
                                        .getOrDefault(-1)
                                }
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
                                muxer.writeSampleData(videoTrackIndex, encoded, bufferInfo)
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
                            codec.queueInputBuffer(inIndex, 0, w * h * 3 / 2, ptsUs, 0)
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
                    val vFrac = (frameIdx + 1).toFloat() / totalFrames.toFloat()
                    onProgress(baseProgress + (0.97f - baseProgress) * vFrac)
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

            // Write synced AAC-LC audio packets into MP4 container
            if (muxerStarted && audioTrackIndex >= 0 && preparedAudio != null) {
                val audioInfo = MediaCodec.BufferInfo()
                for (pkt in preparedAudio.packets) {
                    audioInfo.set(0, pkt.bytes.size, pkt.ptsUs, pkt.flags)
                    muxer.writeSampleData(audioTrackIndex, ByteBuffer.wrap(pkt.bytes), audioInfo)
                }
                hasMuxedAudio = true
            }
            onProgress(1f)
            outFile.takeIf { it.exists() && it.length() > 1024L }
        } finally {
            runCatching { codec.stop() }
            runCatching { codec.release() }
            if (muxerStarted) runCatching { muxer.stop() }
            runCatching { muxer.release() }
        }
    }.getOrNull()

    file to hasMuxedAudio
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
    out: ByteBuffer,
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
 * Global Prism × Beatless Lyrics Video & Card Studio Host.
 */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun PrismLyricsMediaStudioHost() {
    val req by PrismShareStudioController.request.collectAsState()
    val currentReq = req ?: return

    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var exportFormat by remember(currentReq) { mutableStateOf(PrismExportFormat.VIDEO_MP4) }
    var isStoryAspect by remember(currentReq) { mutableStateOf(true) }
    var template by remember(currentReq) { mutableStateOf(PrismCardTemplate.BEATLESS_CODE_VINYL) }
    var includeAudio by remember(currentReq) { mutableStateOf(true) }
    var showBrandMark by remember(currentReq) { mutableStateOf(true) }
    var selectedIndices by remember(currentReq) {
        mutableStateOf(currentReq.initialSelectedIndices.ifEmpty { listOf(0) })
    }

    val currentLocalMediaUri = remember(currentReq.songId, playerConnection) {
        val currentItem = playerConnection?.player?.currentMediaItem
        if (currentItem != null && currentItem.mediaId == currentReq.songId) {
            currentItem.localConfiguration?.uri
        } else {
            null
        }
    }

    var resolvedAudioSource by remember(currentReq.songId) { mutableStateOf<StudioAudioSource?>(null) }
    LaunchedEffect(currentReq.songId, currentLocalMediaUri, playerConnection?.service) {
        resolvedAudioSource = resolveStudioAudioSource(
            context = context,
            songId = currentReq.songId,
            localMediaUri = currentLocalMediaUri,
            musicService = playerConnection?.service,
        )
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

    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableFloatStateOf(0f) }

    // Live synced snippet audio player inside Studio preview — uses `MusicService` Cache-First factory (0 Kuota!)
    val previewExo = remember(context, playerConnection?.service) {
        val http = DefaultHttpDataSource.Factory()
            .setUserAgent("com.google.android.youtube.music/7.03.52 (Linux; U; Android 14)")
            .setAllowCrossProtocolRedirects(true)
        val mediaSourceFactory = playerConnection?.service?.createMediaSourceFactory()
            ?: DefaultMediaSourceFactory(http)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
            .apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(C.USAGE_MEDIA)
                        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                        .build(),
                    false,
                )
                repeatMode = Player.REPEAT_MODE_OFF
            }
    }

    DisposableEffect(previewExo) {
        val mainPlayer = playerConnection?.player
        val wasMainPlaying = mainPlayer?.isPlaying == true
        if (wasMainPlaying) {
            runCatching { mainPlayer?.pause() }
        }
        onDispose {
            runCatching { previewExo.release() }
            if (wasMainPlaying) {
                runCatching { mainPlayer?.play() }
            }
        }
    }

    LaunchedEffect(resolvedAudioSource, previewExo) {
        val src = resolvedAudioSource ?: return@LaunchedEffect
        val mediaItem = when (src) {
            is StudioAudioSource.Local -> MediaItem.fromUri(src.uri)
            is StudioAudioSource.Cached ->
                MediaItem.Builder()
                    .setMediaId(src.songId)
                    .setUri(src.songId)
                    .setCustomCacheKey(src.songId)
                    .build()
            is StudioAudioSource.Remote -> MediaItem.fromUri(Uri.parse(src.streamUrl))
        }
        runCatching {
            previewExo.setMediaItem(mediaItem)
            previewExo.prepare()
        }
    }

    val shouldPlayPreviewAudio = includeAudio &&
        exportFormat == PrismExportFormat.VIDEO_MP4 &&
        !isExporting &&
        resolvedAudioSource != null

    LaunchedEffect(shouldPlayPreviewAudio, timeline.clipStartMs, timeline.totalDurationMs, resolvedAudioSource) {
        runCatching {
            if (shouldPlayPreviewAudio) {
                previewExo.seekTo(timeline.clipStartMs)
                previewExo.volume = 1f
                previewExo.playWhenReady = true
                previewExo.play()
            } else {
                previewExo.pause()
            }
        }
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

    LaunchedEffect(previewPainter, exportFormat, timeline, shouldPlayPreviewAudio) {
        val startMs = System.currentTimeMillis()
        while (isActive) {
            withFrameMillis {
                val durMs = timeline.totalDurationMs.coerceAtLeast(1L)
                val nowElapsed = if (shouldPlayPreviewAudio && previewExo.playbackState == Player.STATE_READY) {
                    val pos = previewExo.currentPosition
                    if (pos >= timeline.clipStartMs + durMs || pos < timeline.clipStartMs - 400L) {
                        previewExo.seekTo(timeline.clipStartMs)
                        0L
                    } else {
                        (pos - timeline.clipStartMs).coerceIn(0L, durMs)
                    }
                } else {
                    (System.currentTimeMillis() - startMs) % durMs
                }

                val (activeOrd, sweep) = timeline.activeAt(nowElapsed)
                val overall = nowElapsed.toFloat() / durMs.toFloat()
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
        exportProgress = 0.03f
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
                val audioSrc = resolvedAudioSource ?: resolveStudioAudioSource(
                    context = context,
                    songId = currentReq.songId,
                    localMediaUri = currentLocalMediaUri,
                    musicService = playerConnection?.service,
                )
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
                val (mp4, muxedAudioOk) = exportPrismLyricsVideoMp4(
                    context = context,
                    painter = vidPainter,
                    timeline = timeline,
                    audioSource = audioSrc,
                    includeAudio = includeAudio,
                    onProgress = { p -> exportProgress = p },
                )
                if (mp4 == null) {
                    Toast.makeText(context, "Gagal merender video MP4 pada perangkat ini", Toast.LENGTH_SHORT).show()
                } else if (forShare) {
                    shareMediaFile(context, mp4, "video/mp4", caption)
                } else {
                    val uri = saveFileToGallery(context, mp4, "video/mp4", isVideo = true)
                    val audioBadge = if (muxedAudioOk) "dengan Suara AAC" else "(Tanpa Audio)"
                    Toast.makeText(
                        context,
                        if (uri != null) "Video Lirik MP4 $audioBadge tersimpan ke Galeri (Movies/Noctyra)"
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
            verticalArrangement = Arrangement.spacedBy(11.dp),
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
                        text = "✦ Beatless & Prism Lyrics Video Studio",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = "Coding + Vinyl Berputar & Ekspor MP4 dengan Suara Lagu Asli",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.72f),
                    )
                }
            }

            // 1. Format Switcher (Video MP4 + Suara / Gambar HD / Teks)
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
                            .padding(vertical = 9.dp, horizontal = 4.dp),
                    ) {
                        Text(
                            text = fmt.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) Color(0xFF04101E) else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // 2. Aspect Ratio + Audio Sound Toggle (`suaranya bisa nyala`)
            if (exportFormat != PrismExportFormat.PLAIN_TEXT) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    listOf(true to "📱 9:16 Story", false to "⬜ 1:1 Square").forEach { (story, label) ->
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
                                .padding(vertical = 7.dp, horizontal = 6.dp),
                        ) {
                            Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1)
                        }
                    }

                    if (exportFormat == PrismExportFormat.VIDEO_MP4) {
                        val isZeroQuotaAudio = resolvedAudioSource is StudioAudioSource.Cached ||
                            resolvedAudioSource is StudioAudioSource.Local
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1.22f)
                                .clip(CircleShape)
                                .background(
                                    if (includeAudio) Color(0xFF22C55E).copy(alpha = 0.28f)
                                    else Color.White.copy(alpha = 0.08f),
                                )
                                .border(
                                    0.9.dp,
                                    if (includeAudio) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.18f),
                                    CircleShape,
                                )
                                .clickable(enabled = !isExporting) { includeAudio = !includeAudio }
                                .padding(vertical = 7.dp, horizontal = 8.dp),
                        ) {
                            Text(
                                text = when {
                                    !includeAudio -> "🔇 Suara: OFF"
                                    isZeroQuotaAudio -> "⚡🔊 Cache (0 Kuota)"
                                    else -> "🔊 Suara Lagu: ON"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (includeAudio) Color(0xFFBBF7D0) else Color.White.copy(alpha = 0.7f),
                                maxLines = 1,
                            )
                        }
                    }
                }

                // 3. Horizontally Scrollable Templates (`BEATLESS_CODE_VINYL` first!)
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
                                    if (sel) Color(0xFF7CE8FF).copy(alpha = 0.30f)
                                    else Color.White.copy(alpha = 0.08f),
                                )
                                .border(
                                    0.9.dp,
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

                // 4. Live Animated + Audio-Synced Preview Frame
                @Suppress("UNUSED_EXPRESSION")
                previewTick
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(if (isStoryAspect) 196.dp else 236.dp)
                        .aspectRatio(if (isStoryAspect) 9f / 16f else 1f)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.26f), RoundedCornerShape(20.dp)),
                ) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "Live Lyrics Video Preview",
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
                    val stageLabel = if (includeAudio && exportProgress < 0.22f) {
                        "Menyiapkan audio lagu AAC (${(exportProgress * 100).roundToInt()}%)..."
                    } else {
                        "Merender video & menyatukan audio (${(exportProgress * 100).roundToInt()}%)..."
                    }
                    Text(
                        text = stageLabel,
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
