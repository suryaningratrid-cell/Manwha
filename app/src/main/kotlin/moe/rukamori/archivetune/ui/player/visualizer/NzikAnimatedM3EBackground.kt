/*
 * Noctyra Music — Material 3 Expressive Morphing Geometry Background
 * Faithfully ported from N-Zik (`N-Zik-Group/N-Zik` — `AnimatedM3EBackground.kt`, GPL-3.0)
 */

package moe.rukamori.archivetune.ui.player.visualizer

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import android.graphics.Matrix as AndroidMatrix
import android.graphics.Path as AndroidPath
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path as ComposePath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import kotlinx.coroutines.isActive

private const val SHAPE_COUNT = 20
private const val MORPHING_SHAPE_COUNT = 18
private const val GRID_SIZE = 8
private const val CELL_SIZE = 1f / GRID_SIZE
private const val MAX_NEIGHBORS_PER_CELL = 8

private class NzikShapeState(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var rotation: Float,
    var vr: Float,
    val baseSize: Float,
    val morphIndex: Int,
    var morphProgress: Float,
    val morphSpeed: Float,
    val colorRole: Int,
    val baseAlpha: Float,
    val phaseOffset: Float,
    val androidPath: AndroidPath = AndroidPath(),
) {
    val composePath: ComposePath = androidPath.asComposePath()
}

private val NzikExpressivePolygons: List<RoundedPolygon> by lazy {
    listOf(
        // 0: Soft 4-point cookie / clover
        RoundedPolygon.star(
            numVerticesPerRadius = 4,
            innerRadius = 0.54f,
            rounding = CornerRounding(0.32f),
            innerRounding = CornerRounding(0.28f),
        ),
        // 1: 6-petal flower
        RoundedPolygon.star(
            numVerticesPerRadius = 6,
            innerRadius = 0.62f,
            rounding = CornerRounding(0.35f),
            innerRounding = CornerRounding(0.30f),
        ),
        // 2: Rounded squircle
        RoundedPolygon(
            numVertices = 4,
            rounding = CornerRounding(0.42f),
        ),
        // 3: 8-point expressive starburst
        RoundedPolygon.star(
            numVerticesPerRadius = 8,
            innerRadius = 0.70f,
            rounding = CornerRounding(0.24f),
            innerRounding = CornerRounding(0.24f),
        ),
        // 4: Soft pentagon
        RoundedPolygon(
            numVertices = 5,
            rounding = CornerRounding(0.36f),
        ),
        // 5: 5-point rounded star
        RoundedPolygon.star(
            numVerticesPerRadius = 5,
            innerRadius = 0.56f,
            rounding = CornerRounding(0.28f),
            innerRounding = CornerRounding(0.26f),
        ),
        // 6: Rounded triangle pebble
        RoundedPolygon(
            numVertices = 3,
            rounding = CornerRounding(0.38f),
        ),
        // 7: 7-petal bloom
        RoundedPolygon.star(
            numVerticesPerRadius = 7,
            innerRadius = 0.66f,
            rounding = CornerRounding(0.30f),
            innerRounding = CornerRounding(0.28f),
        ),
        // 8: Rounded hexagon
        RoundedPolygon(
            numVertices = 6,
            rounding = CornerRounding(0.36f),
        ),
        // 9: 12-point M3E sunny badge
        RoundedPolygon.star(
            numVerticesPerRadius = 12,
            innerRadius = 0.78f,
            rounding = CornerRounding(0.20f),
            innerRounding = CornerRounding(0.20f),
        ),
    )
}

private val NzikSequenceMorphs: List<Morph> by lazy {
    val polys = NzikExpressivePolygons
    List(polys.size) { i ->
        Morph(polys[i], polys[(i + 1) % polys.size])
    }
}

/**
 * N-Zik `AnimatedM3EBackground` — 20 floating, colliding, continuously morphing
 * Material 3 Expressive `RoundedPolygon` shapes with track-switch retraction/burst,
 * accelerometer shake impulse, and live audio-reactive pulse.
 */
@Composable
fun NzikAnimatedM3EBackground(
    vibrantColor: Color,
    darkMutedColor: Color,
    gradientColor: Color,
    trackKey: String,
    isPlaying: Boolean,
    isVisible: Boolean,
    visualizerState: AudioVisualizerState? = null,
    alphaMultiplier: Float = 1f,
    modifier: Modifier = Modifier,
) {
    if (alphaMultiplier <= 0.01f) return

    val context = LocalContext.current
    val currentPlaying by rememberUpdatedState(isPlaying)
    val currentVisible by rememberUpdatedState(isVisible)

    val animVibrant by animateColorAsState(
        targetValue = vibrantColor,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "nzik_vibrant",
    )
    val animMuted by animateColorAsState(
        targetValue = lerp(darkMutedColor, vibrantColor, 0.35f),
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "nzik_muted",
    )
    val animAccent by animateColorAsState(
        targetValue = lerp(gradientColor, Color.White, 0.28f),
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "nzik_accent",
    )

    // Track-change retraction + elastic bloom (from N-Zik AnimatedM3EBackground)
    val trackScale = remember { Animatable(1f) }
    var burstPending by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(trackKey) {
        if (trackKey.isNotEmpty()) {
            burstPending = 1f
            trackScale.animateTo(
                targetValue = 0.80f,
                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
            )
            trackScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.56f,
                    stiffness = Spring.StiffnessLow,
                ),
            )
        }
    }

    // Accelerometer shake impulse (exact N-Zik feature, lightweight GAME/UI delay)
    var shakeImpulseX by remember { mutableFloatStateOf(0f) }
    var shakeImpulseY by remember { mutableFloatStateOf(0f) }
    DisposableEffect(isVisible) {
        if (!isVisible) return@DisposableEffect onDispose {}
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sm == null || accel == null) return@DisposableEffect onDispose {}
        var lastAccX = 0f
        var lastAccY = 0f
        var initialized = false
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val values = event?.values ?: return
                if (!initialized) {
                    lastAccX = values[0]
                    lastAccY = values[1]
                    initialized = true
                    return
                }
                val dx = values[0] - lastAccX
                val dy = values[1] - lastAccY
                lastAccX = values[0]
                lastAccY = values[1]
                if (dx * dx + dy * dy > 22f) {
                    shakeImpulseX = (-dx * 0.045f).coerceIn(-0.45f, 0.45f)
                    shakeImpulseY = (dy * 0.045f).coerceIn(-0.45f, 0.45f)
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        runCatching {
            sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            runCatching { sm.unregisterListener(listener) }
        }
    }

    val shapes = remember {
        val rng = Random(7331)
        val cols = 5
        val rows = 4
        List(SHAPE_COUNT) { idx ->
            val col = idx % cols
            val row = idx / cols
            val baseX = (col + 0.5f) / cols + (rng.nextFloat() - 0.5f) * 0.14f
            val baseY = (row + 0.5f) / rows + (rng.nextFloat() - 0.5f) * 0.16f
            val angle = rng.nextFloat() * (2f * PI.toFloat())
            val speed = 0.026f + rng.nextFloat() * 0.032f
            NzikShapeState(
                x = baseX.coerceIn(0.08f, 0.92f),
                y = baseY.coerceIn(0.08f, 0.92f),
                vx = cos(angle) * speed,
                vy = sin(angle) * speed,
                rotation = rng.nextFloat() * 360f,
                vr = (rng.nextFloat() - 0.5f) * 28f,
                baseSize = 0.115f + rng.nextFloat() * 0.115f,
                morphIndex = idx % NzikSequenceMorphs.size,
                morphProgress = rng.nextFloat() * NzikSequenceMorphs.size,
                morphSpeed = if (idx < MORPHING_SHAPE_COUNT) 0.18f + rng.nextFloat() * 0.24f else 0f,
                colorRole = idx % 3,
                baseAlpha = 0.16f + rng.nextFloat() * 0.16f,
                phaseOffset = rng.nextFloat() * (2f * PI.toFloat()),
            )
        }
    }

    // Pre-allocated 8x8 spatial collision grid (zero GC allocations per frame)
    val gridCounts = remember { IntArray(GRID_SIZE * GRID_SIZE) }
    val gridCells = remember { IntArray(GRID_SIZE * GRID_SIZE * MAX_NEIGHBORS_PER_CELL) }
    val transformMatrix = remember { AndroidMatrix() }
    var simTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isVisible) {
        if (!isVisible) return@LaunchedEffect
        var lastNanos = -1L
        while (isActive && currentVisible) {
            withFrameNanos { frameNanos ->
                val rawDt = if (lastNanos < 0L) 0.016f else ((frameNanos - lastNanos) / 1_000_000_000f)
                lastNanos = frameNanos
                val dt = rawDt.coerceIn(0.001f, 0.040f)
                val motionScale = if (currentPlaying) 1f else 0.22f
                val bassBoost = (visualizerState?.bassEnergy ?: 0f) * 0.85f
                val effectiveRate = motionScale * (1f + bassBoost * 0.55f)

                if (burstPending > 0f) {
                    for (i in shapes.indices) {
                        val s = shapes[i]
                        val dx = s.x - 0.5f
                        val dy = s.y - 0.5f
                        val len = sqrt(dx * dx + dy * dy).coerceAtLeast(0.05f)
                        s.vx += (dx / len) * 0.22f
                        s.vy += (dy / len) * 0.22f
                    }
                    burstPending = 0f
                }

                if (shakeImpulseX != 0f || shakeImpulseY != 0f) {
                    for (i in shapes.indices) {
                        shapes[i].vx += shakeImpulseX
                        shapes[i].vy += shakeImpulseY
                    }
                    shakeImpulseX = 0f
                    shakeImpulseY = 0f
                }

                // Populate 8x8 spatial hash grid
                gridCounts.fill(0)
                for (i in shapes.indices) {
                    val s = shapes[i]
                    val gx = (s.x / CELL_SIZE).toInt().coerceIn(0, GRID_SIZE - 1)
                    val gy = (s.y / CELL_SIZE).toInt().coerceIn(0, GRID_SIZE - 1)
                    val cell = gy * GRID_SIZE + gx
                    val c = gridCounts[cell]
                    if (c < MAX_NEIGHBORS_PER_CELL) {
                        gridCells[cell * MAX_NEIGHBORS_PER_CELL + c] = i
                        gridCounts[cell] = c + 1
                    }
                }

                // Neighbor repulsion + soft boundary steering + velocity damping
                for (i in shapes.indices) {
                    val a = shapes[i]
                    val gx = (a.x / CELL_SIZE).toInt().coerceIn(0, GRID_SIZE - 1)
                    val gy = (a.y / CELL_SIZE).toInt().coerceIn(0, GRID_SIZE - 1)

                    for (ny in maxOf(0, gy - 1)..minOf(GRID_SIZE - 1, gy + 1)) {
                        for (nx in maxOf(0, gx - 1)..minOf(GRID_SIZE - 1, gx + 1)) {
                            val cell = ny * GRID_SIZE + nx
                            val count = gridCounts[cell]
                            val base = cell * MAX_NEIGHBORS_PER_CELL
                            for (k in 0 until count) {
                                val j = gridCells[base + k]
                                if (j <= i) continue
                                val b = shapes[j]
                                val dx = b.x - a.x
                                val dy = b.y - a.y
                                val minDist = (a.baseSize + b.baseSize) * 0.56f
                                val distSq = dx * dx + dy * dy
                                if (distSq < minDist * minDist && distSq > 1e-6f) {
                                    val dist = sqrt(distSq)
                                    val overlap = (minDist - dist) * 0.42f
                                    val nxDir = dx / dist
                                    val nyDir = dy / dist
                                    a.vx -= nxDir * overlap
                                    a.vy -= nyDir * overlap
                                    b.vx += nxDir * overlap
                                    b.vy += nyDir * overlap
                                }
                            }
                        }
                    }

                    // Soft edge steering
                    val margin = 0.06f
                    if (a.x < margin) a.vx += (margin - a.x) * 1.8f * dt
                    if (a.x > 1f - margin) a.vx -= (a.x - (1f - margin)) * 1.8f * dt
                    if (a.y < margin) a.vy += (margin - a.y) * 1.8f * dt
                    if (a.y > 1f - margin) a.vy -= (a.y - (1f - margin)) * 1.8f * dt

                    // Clamp speed so shapes glide organically
                    val speedSq = a.vx * a.vx + a.vy * a.vy
                    val maxSpeed = 0.24f
                    val minSpeed = 0.022f
                    if (speedSq > maxSpeed * maxSpeed) {
                        val inv = maxSpeed / sqrt(speedSq)
                        a.vx *= inv
                        a.vy *= inv
                    } else if (speedSq < minSpeed * minSpeed && speedSq > 1e-6f) {
                        val inv = minSpeed / sqrt(speedSq)
                        a.vx *= inv
                        a.vy *= inv
                    }

                    a.x = (a.x + a.vx * dt * effectiveRate).coerceIn(-0.08f, 1.08f)
                    a.y = (a.y + a.vy * dt * effectiveRate).coerceIn(-0.08f, 1.08f)
                    a.rotation = (a.rotation + a.vr * dt * effectiveRate) % 360f
                    a.morphProgress = (a.morphProgress + a.morphSpeed * dt * effectiveRate) % NzikSequenceMorphs.size
                }

                simTick = frameNanos
            }
        }
    }

    Canvas(modifier = modifier) {
        @Suppress("UNUSED_VARIABLE")
        val tick = simTick
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val minDim = minOf(w, h)
        val morphs = NzikSequenceMorphs
        val polys = NzikExpressivePolygons
        val bass = visualizerState?.bassEnergy ?: 0f
        val mid = visualizerState?.midEnergy ?: 0f
        val globalScale = trackScale.value

        for (i in shapes.indices) {
            val s = shapes[i]
            val pulse = 1f + bass * 0.14f * (0.6f + 0.4f * sin(s.phaseOffset + s.morphProgress * PI.toFloat()))
            val radiusPx = minDim * s.baseSize * globalScale * pulse

            s.androidPath.reset()
            if (s.morphSpeed > 0f) {
                val seqIdx = s.morphProgress.toInt().coerceIn(0, morphs.lastIndex)
                val frac = (s.morphProgress - seqIdx).coerceIn(0f, 1f)
                // Smooth Hermite ease between consecutive M3E polygons
                val smoothFrac = frac * frac * (3f - 2f * frac)
                morphs[seqIdx].toPath(progress = smoothFrac, path = s.androidPath)
            } else {
                polys[s.morphIndex].toPath(path = s.androidPath)
            }

            transformMatrix.reset()
            transformMatrix.setScale(radiusPx, radiusPx)
            s.androidPath.transform(transformMatrix)

            val baseColor = when (s.colorRole) {
                0 -> animVibrant
                1 -> animMuted
                else -> animAccent
            }
            val dynamicAlpha = ((s.baseAlpha + mid * 0.08f) * alphaMultiplier).coerceIn(0f, 0.55f)
            val cx = s.x * w
            val cy = s.y * h

            withTransform({
                translate(left = cx, top = cy)
                rotate(degrees = s.rotation, pivot = androidx.compose.ui.geometry.Offset.Zero)
            }) {
                drawPath(
                    path = s.composePath,
                    color = baseColor.copy(alpha = dynamicAlpha),
                )
            }
        }
    }
}
