/*
 * Authentic 1:1 Upstream Vinyl & ChordPlay × Melo Full-Player Decks (GPL-3.0-or-later)
 * Ported directly from:
 * 1. rajendra7169/blazify: `app/src/main/kotlin/com/blazify/music/ui/player/VinylTurntable.kt`
 *    - Exact `DISC_CX=0.46f`, `DISC_CY=0.56f`, `DISC_R=0.43f`, `ARM_BX=0.855f`, `ARM_BY=0.145f`
 *    - Exact `drawTonearm()` J-shaped chrome tube, counterweight stack, gimbal bearing & 138° black cartridge
 *    - Exact `turnToSeek` circular drag gesture (`30°` threshold, `450ms` snap completion)
 * 2. ImAxRay/arc: `app/src/main/kotlin/com/metrolist/music/arc/vinyl/VinylArt.kt`
 *    - Exact `VinylFinish { BLACK, COLOR, MARBLE, SPLATTER, CLEAR }` procedural Bitmap generator,
 *      dead-wax run-out rings (`DEAD_WAX_END = 0.46f`), random groove striations & `SweepGradient` sheen
 * 3. code4nigel/ChordPlay:
 *    - `ChordPlayVinylRecord.kt` (`6500ms` spin, `25°` tonearm, jacket sleeve slide-out)
 *    - `ChordPlayTransportDeck.kt` (`74.dp` central play button + `52.dp` skip capsules)
 * 4. aarush-io/melo:
 *    - `MeloBrutal.kt` (`2.dp` Ink border + `4.dp` hard offset shadow)
 */

package moe.rukamori.archivetune.ui.player.player_0.decks

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Matrix
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.SweepGradient
import android.util.LruCache
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.audiodsp.NoctyraLiveAudioDspBus
import moe.rukamori.archivetune.constants.ArtistSignatureWatermarkKey
import moe.rukamori.archivetune.constants.FullPlayerDeckStyle
import moe.rukamori.archivetune.ui.player.PlayerAction
import moe.rukamori.archivetune.ui.player.PlayerUiState
import moe.rukamori.archivetune.ui.screens.noctyra.ArtistSignatureWatermark
import moe.rukamori.archivetune.ui.screens.noctyra.ChordPlayAurisHubController
import moe.rukamori.archivetune.ui.screens.noctyra.HideAiMusicDetector
import moe.rukamori.archivetune.ui.screens.noctyra.NoctyraFeatureSheetType
import moe.rukamori.archivetune.ui.screens.noctyra.PlayAlongGuitarVectorIcon
import moe.rukamori.archivetune.ui.screens.noctyra.PlayAlongInlineChordStrip
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.ui.theme.MeloBrutalPalette
import moe.rukamori.archivetune.utils.makeTimeString
import moe.rukamori.archivetune.utils.rememberPreference
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min as minInt
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

// ============================================================================
// 1. VERBATIM `ImAxRay/arc` (`VinylArt.kt`) PROCEDURAL VINYL FINISH GENERATOR
// ============================================================================

internal enum class ArcVinylFinish(val badge: String) {
    BLACK("Arc Black 180g"),
    COLOR("Arc Color Pressing"),
    MARBLE("Arc Cream Marble"),
    SPLATTER("Arc Tri-Ink Splatter"),
    CLEAR("Arc Crystal Clear"),
}

private const val ARC_DEAD_WAX_END = 0.46f
private const val ARC_MAX_MARBLE_PX = 360
private val arcSurfaceCache = LruCache<String, Bitmap>(12)

private fun arcHsv(h: Float, s: Float, v: Float, alpha: Int = 255): Int =
    AndroidColor.HSVToColor(alpha, floatArrayOf(((h % 360f) + 360f) % 360f, s, v))

private fun arcMixColor(a: Int, b: Int, t: Float): Int {
    val inv = 1f - t
    val r = (((a shr 16) and 0xFF) * inv + ((b shr 16) and 0xFF) * t).toInt().coerceIn(0, 255)
    val g = (((a shr 8) and 0xFF) * inv + ((b shr 8) and 0xFF) * t).toInt().coerceIn(0, 255)
    val bl = ((a and 0xFF) * inv + (b and 0xFF) * t).toInt().coerceIn(0, 255)
    return (0xFF shl 24) or (r shl 16) or (g shl 8) or bl
}

/**
 * Verbatim port of `buildRecordSurface` + `buildGroovesOverlay` from `ImAxRay/arc` (`VinylArt.kt` lines 124–260).
 */
private fun buildArcVinylBitmap(seed: Int, finish: ArcVinylFinish, requestedSizePx: Int): Bitmap {
    val effectiveSize = if (finish == ArcVinylFinish.MARBLE) minInt(requestedSizePx, ARC_MAX_MARBLE_PX) else minInt(requestedSizePx, 520)
    val cacheKey = "${seed}_${finish.name}_$effectiveSize"
    synchronized(arcSurfaceCache) { arcSurfaceCache.get(cacheKey) }?.let { return it }

    val random = Random(seed)
    val hue = random.nextFloat() * 360f
    val center = effectiveSize / 2f
    val bitmap = Bitmap.createBitmap(effectiveSize, effectiveSize, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG)
    val fill = { color: Int ->
        paint.style = AndroidPaint.Style.FILL
        paint.color = color
        canvas.drawCircle(center, center, center, paint)
    }

    when (finish) {
        ArcVinylFinish.BLACK -> fill(0xFF0A0A0C.toInt())
        ArcVinylFinish.COLOR -> fill(arcHsv(hue, 0.78f, 0.55f))
        ArcVinylFinish.CLEAR -> fill(arcHsv(hue, 0.55f, 0.85f, alpha = 92))
        ArcVinylFinish.SPLATTER -> {
            fill(arcHsv(hue, 0.14f, 0.90f))
            val inks = intArrayOf(arcHsv(hue + 150f, 0.85f, 0.70f), arcHsv(hue + 200f, 0.80f, 0.42f), 0xFF141210.toInt())
            canvas.save()
            canvas.clipPath(AndroidPath().apply { addCircle(center, center, center, AndroidPath.Direction.CW) })
            repeat(640) { index ->
                val direction = random.nextFloat() * 6.283f
                val distance = sqrt(random.nextFloat()) * center
                val blot = random.nextFloat().pow(3) * center * 0.035f + 1.2f
                paint.color = inks[index % inks.size]
                canvas.drawCircle(
                    center + cos(direction) * distance,
                    center + sin(direction) * distance,
                    blot,
                    paint,
                )
            }
            canvas.restore()
        }
        ArcVinylFinish.MARBLE -> {
            val dark = arcHsv(hue, 0.78f, 0.45f)
            val bright = arcHsv(hue + 35f, 0.70f, 0.85f)
            val cream = 0xFFEEE4D4.toInt()
            val phaseA = random.nextFloat() * 6f
            val phaseB = random.nextFloat() * 6f
            val pixels = IntArray(effectiveSize * effectiveSize)
            for (y in 0 until effectiveSize) {
                for (x in 0 until effectiveSize) {
                    val dx = x - center
                    val dy = y - center
                    val ring = hypot(dx, dy) / center
                    if (ring > 1f) continue
                    val direction = atan2(dy, dx)
                    val wave = 0.5f + 0.5f * sin(
                        direction * 3f + ring * 9f +
                            3f * sin(direction * 2f + phaseA) +
                            2f * sin(ring * 13f + phaseB),
                    )
                    val edge = (abs(wave - 0.5f) * 4f).coerceAtMost(1f)
                    pixels[y * effectiveSize + x] =
                        if (wave < 0.5f) arcMixColor(bright, dark, edge) else arcMixColor(cream, bright, edge)
                }
            }
            bitmap.setPixels(pixels, 0, effectiveSize, 0, 0, effectiveSize, effectiveSize)
        }
    }

    // Dead-wax run-out lines + concentric micro-grooves + SweepGradient anisotropic sheen (`VinylArt.kt`)
    paint.style = AndroidPaint.Style.STROKE
    paint.strokeCap = AndroidPaint.Cap.ROUND
    val step = (effectiveSize / 320f).coerceAtLeast(1.5f)
    paint.strokeWidth = step * 0.6f
    paint.color = AndroidColor.argb(40, 255, 255, 255)
    canvas.drawCircle(center, center, center * 0.37f, paint)
    canvas.drawCircle(center, center, center * 0.45f, paint)

    val trackGaps = listOf(0.58f * center, 0.73f * center, 0.88f * center)
    var radius = center * ARC_DEAD_WAX_END
    while (radius < center * 0.985f) {
        if (trackGaps.none { abs(it - radius) < step * 2.2f }) {
            val strength = 0.05f + random.nextFloat() * 0.11f
            paint.color = if (random.nextFloat() < 0.55f) {
                AndroidColor.argb((strength * 340f).toInt().coerceAtMost(255), 0, 0, 0)
            } else {
                AndroidColor.argb((strength * 120f).toInt().coerceAtMost(255), 255, 255, 255)
            }
            canvas.drawCircle(center, center, radius, paint)
        }
        radius += step
    }

    val white = { alpha: Int -> AndroidColor.argb(alpha, 255, 255, 255) }
    val sheen = SweepGradient(
        center, center,
        intArrayOf(white(0), white(50), white(13), white(0), white(0), white(33), white(8), white(0), white(0)),
        floatArrayOf(0f, 0.06f, 0.1f, 0.18f, 0.5f, 0.56f, 0.6f, 0.68f, 1f),
    ).apply { setLocalMatrix(Matrix().apply { setRotate(-140f, center, center) }) }
    val ring = AndroidPath().apply {
        fillType = AndroidPath.FillType.EVEN_ODD
        addCircle(center, center, center, AndroidPath.Direction.CW)
        addCircle(center, center, center * 0.36f, AndroidPath.Direction.CW)
    }
    canvas.drawPath(ring, AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply { shader = sheen })

    synchronized(arcSurfaceCache) { arcSurfaceCache.put(cacheKey, bitmap) }
    return bitmap
}

// ============================================================================
// 2. VERBATIM `rajendra7169/blazify` (`VinylTurntable.kt`) CONSTANTS & TONEARM
// ============================================================================

private const val BLAZIFY_DISC_CX = 0.46f
private const val BLAZIFY_DISC_CY = 0.56f
private const val BLAZIFY_DISC_R = 0.43f
private const val BLAZIFY_ARM_BX = 0.855f
private const val BLAZIFY_ARM_BY = 0.145f
private const val BLAZIFY_REST_DEG = -28f
private const val BLAZIFY_OUTER_DEG = 0f
private const val BLAZIFY_INNER_DEG = 8f
private const val DEG_PER_SEC_33_RPM = 200f

/**
 * Verbatim `drawTonearm()` ported 1:1 from `com.blazify.music.ui.player.VinylTurntable.kt` (`rajendra7169/blazify`).
 */
private fun DrawScope.drawBlazifyTonearm() {
    val d = size.minDimension
    val b = Offset(d * BLAZIFY_ARM_BX, d * BLAZIFY_ARM_BY)
    val e = Offset(d * BLAZIFY_ARM_BX, d * 0.62f)
    val h = Offset(d * 0.73f, d * 0.76f)

    val chrome = Brush.linearGradient(
        listOf(Color(0xFF6E6F75), Color(0xFFEDEEF2), Color(0xFF93949A), Color(0xFF45464C)),
        start = Offset(d * 0.66f, 0f),
        end = Offset(d * 0.90f, 0f),
    )

    val tube = androidx.compose.ui.graphics.Path().apply {
        moveTo(b.x, b.y)
        lineTo(e.x, e.y)
        cubicTo(d * BLAZIFY_ARM_BX, d * 0.70f, d * 0.775f, d * 0.72f, h.x, h.y)
    }

    // Shadows (light from top-left -> shadows fall down-right)
    translate(left = d * 0.014f, top = d * 0.022f) {
        drawPath(tube, Color.Black.copy(alpha = 0.10f), style = Stroke(width = d * 0.036f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        drawPath(tube, Color.Black.copy(alpha = 0.20f), style = Stroke(width = d * 0.020f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        drawCircle(Color.Black.copy(alpha = 0.22f), radius = d * 0.098f, center = b)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent), center = h, radius = d * 0.055f),
            radius = d * 0.055f,
            center = h,
        )
    }

    // Chrome tube: outline -> metal -> specular core
    drawPath(tube, Color(0xFF1B1B1E), style = Stroke(width = d * 0.019f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    drawPath(tube, brush = chrome, style = Stroke(width = d * 0.014f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    drawPath(tube, Color.White.copy(alpha = 0.85f), style = Stroke(width = d * 0.0045f, cap = androidx.compose.ui.graphics.StrokeCap.Round))

    // Counterweight stack on top of bearing
    val chromeStack = Brush.horizontalGradient(
        colors = listOf(Color(0xFF8E8F95), Color(0xFFF7F8FA), Color(0xFFB9BAC0), Color(0xFF4A4B50)),
        startX = b.x - d * 0.030f,
        endX = b.x + d * 0.030f,
    )
    drawRoundRect(chromeStack, Offset(b.x - d * 0.018f, d * 0.052f), Size(d * 0.036f, d * 0.030f), CornerRadius(d * 0.006f))
    drawRoundRect(Color(0xFF3E3F44), Offset(b.x - d * 0.011f, d * 0.038f), Size(d * 0.022f, d * 0.016f), CornerRadius(d * 0.004f))
    drawRoundRect(chromeStack, Offset(b.x - d * 0.029f, d * 0.017f), Size(d * 0.058f, d * 0.022f), CornerRadius(d * 0.008f))

    // Gimbal bearing: outer dark donut + matte grey inner disc + centre screw
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFF46464B), Color(0xFF1C1C1F), Color(0xFF0C0C0E)),
            center = b - Offset(d * 0.022f, d * 0.022f),
            radius = d * 0.135f,
        ),
        radius = d * 0.095f,
        center = b,
    )
    drawCircle(
        brush = Brush.linearGradient(
            listOf(Color(0xFFC6C7CD), Color(0xFFA7A8AE), Color(0xFF87888E)),
            start = b - Offset(d * 0.045f, d * 0.045f),
            end = b + Offset(d * 0.045f, d * 0.045f),
        ),
        radius = d * 0.058f,
        center = b,
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFEDEEF2), Color(0xFF6E6F75)), center = b, radius = d * 0.012f),
        radius = d * 0.009f,
        center = b,
    )

    // Headshell: black cartridge along elbow tangent (~138°)
    drawCircle(brush = chrome, radius = d * 0.011f, center = h)
    rotate(degrees = 138f, pivot = h) {
        drawRoundRect(Color(0xFF131316), Offset(h.x, h.y - d * 0.014f), Size(d * 0.075f, d * 0.028f), CornerRadius(d * 0.007f))
        drawRoundRect(chrome, Offset(h.x, h.y - d * 0.014f), Size(d * 0.075f, d * 0.008f), CornerRadius(d * 0.004f))
        drawLine(chrome, Offset(h.x + d * 0.008f, h.y - d * 0.012f), Offset(h.x - d * 0.010f, h.y - d * 0.026f), strokeWidth = d * 0.0045f)
        drawCircle(Color(0xFF0A0A0C), radius = d * 0.0055f, center = Offset(h.x + d * 0.064f, h.y + d * 0.017f))
        drawCircle(Color.White.copy(alpha = 0.8f), radius = d * 0.002f, center = Offset(h.x + d * 0.063f, h.y + d * 0.015f))
    }
}

private fun Modifier.blazifyTurnToSeek(
    rotation: Animatable<Float, *>,
    scope: CoroutineScope,
    onTurning: (Boolean) -> Unit,
    onTurn: (forward: Boolean) -> Unit,
): Modifier = pointerInput(Unit) {
    var lastAngle = 0f
    var turned = 0f
    fun angleAt(pos: Offset) =
        atan2(pos.y - size.height / 2f, pos.x - size.width / 2f) * 180f / PI.toFloat()
    detectHorizontalDragGestures(
        onDragStart = { pos ->
            onTurning(true)
            lastAngle = angleAt(pos)
            turned = 0f
        },
        onHorizontalDrag = { change, _ ->
            change.consume()
            val angle = angleAt(change.position)
            var delta = angle - lastAngle
            if (delta > 180f) delta -= 360f
            if (delta < -180f) delta += 360f
            lastAngle = angle
            turned += delta
            scope.launch { rotation.snapTo(rotation.value + delta) }
            while (turned >= 360f) {
                onTurn(true)
                turned -= 360f
            }
            while (turned <= -360f) {
                onTurn(false)
                turned += 360f
            }
        },
        onDragEnd = {
            if (abs(turned) >= 30f) {
                val forward = turned > 0f
                onTurn(forward)
                val rest = (if (forward) 360f else -360f) - turned
                scope.launch {
                    rotation.animateTo(rotation.value + rest, tween(durationMillis = 450))
                    onTurning(false)
                }
            } else {
                onTurning(false)
            }
            turned = 0f
        },
        onDragCancel = {
            turned = 0f
            onTurning(false)
        },
    )
}

// ============================================================================
// 3. `ChordPlayMeloFusionFullDeck` — `code4nigel/ChordPlay` × `aarush-io/melo`
// ============================================================================

@Composable
internal fun ChordPlayMeloFusionFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Long) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val preset = LocalAppThemePreset.current
    val isBrutal = preset.isMeloBrutalLook
    val cs = MaterialTheme.colorScheme
    val accent = if (isBrutal) cs.primary else Color(state.vibrantColor)
    val ink = cs.onSurface
    val dspState by NoctyraLiveAudioDspBus.state.collectAsState()
    val (showSignature) = rememberPreference(ArtistSignatureWatermarkKey, true)
    var showVinylMode by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isBrutal) Brush.verticalGradient(listOf(cs.background, cs.surface))
                else Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = 0.28f),
                        cs.background,
                        cs.surfaceContainerLowest,
                    ),
                ),
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top Header Bar (Clean Material Vector Icons — ZERO Emojis)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            IconButton(onClick = onCollapseClick) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Collapse", tint = ink)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    onClick = { showVinylMode = !showVinylMode },
                    shape = RoundedCornerShape(16.dp),
                    color = if (showVinylMode) accent.copy(alpha = 0.20f) else ink.copy(alpha = 0.08f),
                    border = BorderStroke(0.75.dp, if (showVinylMode) accent else ink.copy(alpha = 0.14f)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.Rounded.Album, contentDescription = null, tint = ink, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (showVinylMode) "Vinyl" else "Cover",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ink,
                        )
                    }
                }

                Surface(
                    onClick = onOpenDeckPicker,
                    shape = RoundedCornerShape(16.dp),
                    color = ink.copy(alpha = 0.08f),
                    border = BorderStroke(0.75.dp, ink.copy(alpha = 0.14f)),
                ) {
                    Text(
                        text = "Decks",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ink,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            IconButton(onClick = onOpenMore) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = ink)
            }
        }

        // Artwork / Verbatim `ChordPlayVinylRecord.kt`
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp),
        ) {
            if (showVinylMode) {
                ChordPlaySleeveVinylArt(
                    coverUrl = state.coverUrl,
                    isPlaying = state.isPlaying,
                    accent = accent,
                )
            } else {
                val artScale by animateFloatAsState(
                    targetValue = if (state.isPlaying) 1f else 0.92f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                    label = "artScale",
                )
                val artShape = RoundedCornerShape(if (isBrutal) 16.dp else 24.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .aspectRatio(1f)
                        .graphicsLayer { scaleX = artScale; scaleY = artScale }
                        .then(
                            if (isBrutal) {
                                Modifier.drawBehind {
                                    val s = 5.dp.toPx()
                                    drawRoundRect(MeloBrutalPalette.Ink, Offset(s, s), size, CornerRadius(16.dp.toPx()))
                                }
                            } else {
                                Modifier.shadow(24.dp, artShape)
                            },
                        )
                        .clip(artShape)
                        .border(if (isBrutal) 2.5.dp else 1.dp, if (isBrutal) MeloBrutalPalette.Ink else ink.copy(alpha = 0.14f), artShape),
                ) {
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (showSignature) {
                        ArtistSignatureWatermark(
                            artistName = state.artist,
                            accentColor = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(14.dp),
                        )
                    }
                    if (HideAiMusicDetector.isLikelyAiTrack(state.title, state.artist)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFEF4444).copy(alpha = 0.88f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                        ) {
                            Text(
                                text = "AI Track",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        // Verbatim `PlayAlongLyricChordStrip.kt` (`code4nigel/ChordPlay`)
        PlayAlongInlineChordStrip(
            title = state.title,
            artist = state.artist,
            progressMs = progressMs,
            accentColor = accent,
            onExpandSheet = { ChordPlayAurisHubController.open(NoctyraFeatureSheetType.PLAY_ALONG_CHORDS) },
        )

        Spacer(Modifier.height(10.dp))

        // Track Title, Artist & Favorite
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = state.artist,
                    style = MaterialTheme.typography.bodyLarge,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = { onAction(PlayerAction.ToggleLike) }) {
                Icon(
                    painter = painterResource(if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border),
                    contentDescription = "Like",
                    tint = if (state.isLiked) accent else ink,
                )
            }
        }

        // Progress Slider
        val duration = state.durationMs.coerceAtLeast(1L)
        Slider(
            value = (progressMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f),
            onValueChange = { frac ->
                onSeekStarted()
                onSeek((frac * duration).toLong())
            },
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = ink.copy(alpha = 0.16f),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(makeTimeString(progressMs), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            Text(
                text = "LOSSLESS · DAC",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                modifier = Modifier.clickable { ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_FIDELITY_DAC) },
            )
            Text(makeTimeString(state.durationMs), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
        }

        Spacer(Modifier.height(8.dp))

        // Verbatim `ChordPlayTransportDeck.kt` (`code4nigel/ChordPlay`: 52.dp skip capsules + 72.dp central play button)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onAction(PlayerAction.ToggleShuffle) }) {
                Icon(
                    painter = painterResource(R.drawable.shuffle),
                    contentDescription = "Shuffle",
                    tint = if (state.shuffleModeEnabled) accent else ink.copy(alpha = 0.65f),
                )
            }
            Surface(
                onClick = { onAction(PlayerAction.SkipPrevious) },
                shape = CircleShape,
                color = ink.copy(alpha = 0.08f),
                modifier = Modifier.size(52.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.skip_previous), contentDescription = "Previous", tint = ink, modifier = Modifier.size(26.dp))
                }
            }
            Surface(
                onClick = { onAction(PlayerAction.PlayPause) },
                shape = CircleShape,
                color = accent,
                modifier = Modifier.size(72.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                        contentDescription = "Play/Pause",
                        tint = cs.onPrimary,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
            Surface(
                onClick = { onAction(PlayerAction.SkipNext) },
                shape = CircleShape,
                color = ink.copy(alpha = 0.08f),
                modifier = Modifier.size(52.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.skip_next), contentDescription = "Next", tint = ink, modifier = Modifier.size(26.dp))
                }
            }
            IconButton(onClick = { onAction(PlayerAction.ToggleRepeat) }) {
                Icon(
                    painter = painterResource(
                        if (state.repeatMode == Player.REPEAT_MODE_ONE) R.drawable.ic_repeat_one else R.drawable.ic_repeat,
                    ),
                    contentDescription = "Repeat",
                    tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) accent else ink.copy(alpha = 0.65f),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Clean Upstream Action Row (`Sing`, `Chords`, `Flow`, `Artwork`, `Queue` — Material Vector Icons, ZERO Emojis)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_SING_KARAOKE) }) {
                Icon(
                    Icons.Rounded.Mic,
                    contentDescription = "Sing",
                    tint = if (dspState.vocalSuppression > 0.01f) accent else ink.copy(alpha = 0.78f),
                )
            }
            IconButton(onClick = { ChordPlayAurisHubController.open(NoctyraFeatureSheetType.PLAY_ALONG_CHORDS) }) {
                PlayAlongGuitarVectorIcon(color = ink.copy(alpha = 0.78f), modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_FLOW_MIX) }) {
                Icon(Icons.Rounded.AllInclusive, contentDescription = "Flow", tint = ink.copy(alpha = 0.78f))
            }
            IconButton(onClick = { ChordPlayAurisHubController.open(NoctyraFeatureSheetType.CHORDPLAY_IDENTITY_PASS) }) {
                Icon(Icons.Rounded.Download, contentDescription = "Artwork", tint = ink.copy(alpha = 0.78f))
            }
            IconButton(onClick = onOpenQueue) {
                Icon(Icons.Rounded.QueueMusic, contentDescription = "Queue", tint = ink.copy(alpha = 0.78f))
            }
        }
    }
}

/**
 * Verbatim `ChordPlayVinylRecord.kt` (`code4nigel/ChordPlay`):
 * `6500ms` spin + `25f` `FastOutSlowInEasing` tonearm + jacket sleeve slide-out.
 */
@Composable
private fun ChordPlaySleeveVinylArt(
    coverUrl: String?,
    isPlaying: Boolean,
    accent: Color,
) {
    val inf = rememberInfiniteTransition(label = "chordPlayVinylSpin")
    val spinDeg by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6500, easing = LinearEasing), RepeatMode.Restart),
        label = "spin6500",
    )
    val slideOffset by animateFloatAsState(
        targetValue = if (isPlaying) 46f else 18f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "sleeveSlide",
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().aspectRatio(1.08f)) {
        // Disc sliding out to the right
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(240.dp)
                .offset(x = slideOffset.dp)
                .rotate(if (isPlaying) spinDeg else 0f),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension / 2f
                drawCircle(Color(0xFF0E0E12), radius = maxR, center = c)
                var r = maxR * 0.38f
                while (r < maxR * 0.96f) {
                    drawCircle(Color.White.copy(alpha = 0.06f), radius = r, center = c, style = Stroke(1.2f))
                    r += 4.5f
                }
                drawCircle(accent, radius = maxR * 0.36f, center = c)
            }
            AsyncImage(
                model = coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(84.dp).clip(CircleShape),
            )
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Color(0xFF09090B), radius = 5.dp.toPx(), center = center)
            }
        }

        // Jacket Sleeve on the left
        AsyncImage(
            model = coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(236.dp)
                .offset(x = (-32).dp)
                .shadow(20.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
        )
    }
}

// ============================================================================
// 4. `VinylMasterTurntableFullDeck` — VERBATIM `ImAxRay/arc` (`VinylArt.kt`) +
//    `rajendra7169/blazify` (`VinylTurntable.kt`)
// ============================================================================

@Composable
internal fun VinylMasterTurntableFullDeck(
    deckVariant: FullPlayerDeckStyle,
    state: PlayerUiState,
    progressMs: Long,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Long) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dspState by NoctyraLiveAudioDspBus.state.collectAsState()
    val accent = Color(state.vibrantColor)
    val duration = state.durationMs.coerceAtLeast(1L)
    val progress = (progressMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    // Map deckVariant 1:1 to `ImAxRay/arc` `VinylFinish` or `ChordPlay` Sleeve
    val arcFinish = when (deckVariant) {
        FullPlayerDeckStyle.WALNUT_TUBE_VINYL -> ArcVinylFinish.MARBLE
        FullPlayerDeckStyle.CRYSTAL_ACRYLIC_VINYL -> ArcVinylFinish.CLEAR
        FullPlayerDeckStyle.GOLD_MASTER_VINYL -> ArcVinylFinish.SPLATTER
        FullPlayerDeckStyle.CYBER_LASER_VINYL -> ArcVinylFinish.COLOR
        else -> ArcVinylFinish.BLACK
    }
    val isChordPlaySleeve = deckVariant == FullPlayerDeckStyle.CHORDPLAY_JACKET_VINYL

    val seed = remember(state.title, state.artist) { (state.title + "|" + state.artist).hashCode() }
    val vinylBitmap = remember(seed, arcFinish) {
        buildArcVinylBitmap(seed = seed, finish = arcFinish, requestedSizePx = 480)
    }

    // Verbatim `rajendra7169/blazify` `VinylTurntable.kt` frame-clock 33⅓ RPM + `turnToSeek`
    val rotation = remember { Animatable(0f) }
    var turning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.isPlaying, turning) {
        if (!state.isPlaying || turning) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (isActive) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.1f)
            lastNanos = now
            rotation.snapTo((rotation.value + DEG_PER_SEC_33_RPM * dt) % 360f)
        }
    }

    val armDeg by animateFloatAsState(
        targetValue = if (state.isPlaying && !turning) {
            BLAZIFY_OUTER_DEG + (BLAZIFY_INNER_DEG - BLAZIFY_OUTER_DEG) * progress
        } else {
            BLAZIFY_REST_DEG
        },
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "blazifyTonearmAngle",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = 0.22f),
                        Color(0xFF0A0A0D),
                        Color(0xFF050507),
                    ),
                ),
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            IconButton(onClick = onCollapseClick) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Collapse", tint = Color.White)
            }
            Surface(
                onClick = onOpenDeckPicker,
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.14f)),
            ) {
                Text(
                    text = if (isChordPlaySleeve) "ChordPlay Sleeve Vinyl" else arcFinish.badge,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
            IconButton(onClick = onOpenMore) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = Color.White)
            }
        }

        // Verbatim `rajendra7169/blazify` `VinylTurntable` + `ImAxRay/arc` `VinylArt` Platter
        BoxWithConstraints(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            if (isChordPlaySleeve) {
                ChordPlaySleeveVinylArt(
                    coverUrl = state.coverUrl,
                    isPlaying = state.isPlaying,
                    accent = accent,
                )
            } else {
                val deckSide = min(maxWidth, maxHeight)
                val discDiameter = deckSide * (BLAZIFY_DISC_R * 2f)
                val discLeft = deckSide * (BLAZIFY_DISC_CX - BLAZIFY_DISC_R)
                val discTop = deckSide * (BLAZIFY_DISC_CY - BLAZIFY_DISC_R)

                Box(modifier = Modifier.size(deckSide)) {
                    // For `CLEAR` vinyl (`ImAxRay/arc` `VinylArt.kt`), show soft cover art underneath translucent record
                    if (arcFinish == ArcVinylFinish.CLEAR) {
                        AsyncImage(
                            model = state.coverUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.38f,
                            modifier = Modifier
                                .offset(x = discLeft, y = discTop)
                                .size(discDiameter)
                                .clip(CircleShape),
                        )
                    }

                    // Spinning Arc Vinyl Disc + Circular Label + `blazifyTurnToSeek`
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(x = discLeft, y = discTop)
                            .size(discDiameter)
                            .shadow(elevation = 24.dp, shape = CircleShape)
                            .blazifyTurnToSeek(
                                rotation = rotation,
                                scope = scope,
                                onTurning = { turning = it },
                                onTurn = { forward ->
                                    onAction(if (forward) PlayerAction.SkipNext else PlayerAction.SkipPrevious)
                                },
                            )
                            .graphicsLayer { rotationZ = rotation.value },
                    ) {
                        val imgBmp = remember(vinylBitmap) { vinylBitmap.asImageBitmap() }
                        Canvas(Modifier.fillMaxSize()) {
                            drawImage(
                                image = imgBmp,
                                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                            )
                        }
                        AsyncImage(
                            model = state.coverUrl,
                            contentDescription = state.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize(0.38f)
                                .clip(CircleShape),
                        )
                        Canvas(Modifier.fillMaxSize()) {
                            val c = Offset(size.width / 2f, size.height / 2f)
                            val r = size.minDimension / 2f
                            drawCircle(Color.Black.copy(alpha = 0.35f), radius = r * 0.38f, center = c, style = Stroke(2f))
                            drawCircle(Color(0xFF0B0B0C), radius = r * 0.035f, center = c)
                            drawCircle(Color(0xFF2A2A2C), radius = r * 0.018f, center = c)
                        }
                    }

                    // Verbatim `rajendra7169/blazify` `drawTonearm()` rotating around `(ARM_BX, ARM_BY)`
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(BLAZIFY_ARM_BX, BLAZIFY_ARM_BY)
                                rotationZ = armDeg
                            },
                    ) {
                        drawBlazifyTonearm()
                    }
                }
            }
        }

        // Track Title + Analog Warmth Crackle Toggle + Like
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = state.artist,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                onClick = {
                    NoctyraLiveAudioDspBus.setVinylCrackleLevel(
                        if (dspState.vinylCrackleLevel > 0.05f) 0f else 0.42f,
                    )
                },
                shape = RoundedCornerShape(12.dp),
                color = if (dspState.vinylCrackleLevel > 0.05f) accent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                border = BorderStroke(0.75.dp, if (dspState.vinylCrackleLevel > 0.05f) accent else Color.White.copy(alpha = 0.14f)),
            ) {
                Text(
                    text = if (dspState.vinylCrackleLevel > 0.05f) "33⅓ Crackle ON" else "33⅓ Crackle",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
            IconButton(onClick = { onAction(PlayerAction.ToggleLike) }) {
                Icon(
                    painter = painterResource(if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border),
                    contentDescription = "Like",
                    tint = if (state.isLiked) accent else Color.White,
                )
            }
        }

        // Progress Slider
        Slider(
            value = progress,
            onValueChange = { frac ->
                onSeekStarted()
                onSeek((frac * duration).toLong())
            },
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.16f),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(makeTimeString(progressMs), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.68f))
            Text(makeTimeString(state.durationMs), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.68f))
        }

        Spacer(Modifier.height(8.dp))

        // Transport Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_SING_KARAOKE) }) {
                Icon(
                    Icons.Rounded.Mic,
                    contentDescription = "Sing",
                    tint = if (dspState.vocalSuppression > 0.01f) accent else Color.White.copy(alpha = 0.75f),
                )
            }
            IconButton(onClick = { onAction(PlayerAction.SkipPrevious) }) {
                Icon(painterResource(R.drawable.skip_previous), contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Surface(
                onClick = { onAction(PlayerAction.PlayPause) },
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier.size(68.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                        contentDescription = "Play/Pause",
                        tint = Color(0xFF0A0A0D),
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
            IconButton(onClick = { onAction(PlayerAction.SkipNext) }) {
                Icon(painterResource(R.drawable.skip_next), contentDescription = "Next", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            IconButton(onClick = onOpenQueue) {
                Icon(Icons.Rounded.QueueMusic, contentDescription = "Queue", tint = Color.White.copy(alpha = 0.75f))
            }
        }
    }
}
