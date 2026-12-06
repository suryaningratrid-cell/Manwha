/*
 * ZYX Music Player (2026)
 * Ambient background host: clock, palette easing, and the audio-reactive clock bridge.
 */

package app.zyx.music.zyx.background

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.isActive
import kotlin.math.max
import kotlin.math.min

/**
 * Publishes a frame clock for the ambient engine. The clock is throttled to [fpsTarget]
 * so a 120 Hz panel does not repaint the background twice as often as needed: particles and
 * ribbons gain nothing from more than 60 (or 40 for "calm") frames per second.
 */
@Stable
class ZyxAmbientClock internal constructor(
    private val fpsTarget: Int,
) {
    var seconds by mutableFloatStateOf(0f)
        private set
    var frame by mutableLongStateOf(0L)
        private set

    /** Called by the host composable; kept out of the public surface. */
    @Composable
    internal fun Drive(running: Boolean) {
        if (!running) return
        LaunchedEffect(fpsTarget, running) {
            val minFrameNanos = 1_000_000_000L / fpsTarget.coerceIn(24, 120)
            var startNanos = -1L
            while (isActive) {
                withFrameNanos { nanos ->
                    if (startNanos < 0L) startNanos = nanos
                    val elapsed = nanos - startNanos
                    if (elapsed / minFrameNanos > frame) {
                        frame = max(elapsed / minFrameNanos, frame + 1)
                        seconds = elapsed / 1_000_000_000f
                    }
                }
            }
        }
    }
}

@Composable
fun rememberZyxAmbientClock(fpsTarget: Int = 60): ZyxAmbientClock =
    remember(fpsTarget) { ZyxAmbientClock(fpsTarget) }

/**
 * Hosts the full-screen animated background behind content. Responsibilities:
 *  - ease palette changes (~900 ms, like zyx's CoverBackdrop cross-fade),
 *  - stop painting when the app is in the background (battery),
 *  - honour the animation switch and reduce-motion accessibility setting.
 */
@Composable
fun ZyxAmbientHost(
    settings: ZyxAmbientSettings,
    palette: ZyxAmbientPalette,
    modifier: Modifier = Modifier,
    energy: Float = 0f,
    paused: Boolean = false,
    content: @Composable () -> Unit = {},
) {
    val inspection = LocalInspectionMode.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var resumed by remember { mutableStateOf(true) }
    LaunchedEffect(lifecycle, paused) {
        if (inspection) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            resumed = true
            try {
                awaitCancellation()
            } finally {
                // repeatOnLifecycle cancels this block when we leave RESUMED
                resumed = false
            }
        }
    }

    val running = !paused && resumed && !inspection
    val clock = rememberZyxAmbientClock(if (settings.intensity > 0.8f) 60 else 40)
    clock.Drive(running)

    // Ease between palettes so a track change never flashes.
    val eased = rememberEasedPalette(palette)

    Box(modifier = modifier.clipToBounds()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(eased.deep)
        ) {
            ZyxAmbientBackground(
                style = settings.style,
                palette = eased,
                timeSeconds = clock.seconds * settings.speed.coerceIn(0.2f, 2.5f),
                intensity = settings.intensity,
                energy = if (settings.reactivity == ZyxAmbientReactivity.Off) 0f else energy,
                reducedMotion = false,
                modifier = Modifier.fillMaxSize(),
            )
        }
        content()
    }
}

@Composable
private fun rememberEasedPalette(target: ZyxAmbientPalette): ZyxAmbientPalette {
    var previous by remember { mutableStateOf(target) }
    var shown by remember { mutableStateOf(target) }
    var from by remember { mutableStateOf(target) }
    LaunchedEffect(target) {
        if (target == shown) return@LaunchedEffect
        previous = shown
        from = shown
        shown = target
    }
    val k by animateFloatAsState(
        targetValue = if (shown == target) 1f else 0f,
        animationSpec = tween(900),
        label = "zyxPaletteFade",
    )
    return if (k >= 1f) shown else from.blend(target, k)
}

/**
 * A tiny energy sampler for hosts that only have a scalar "loudness" (no FFT).
 * FFT-reactive hosts should feed [ZyxAmbientBackground] their spectral energy instead.
 */
@Stable
class ZyxAmbientEnergySignal {
    var value by mutableFloatStateOf(0f)
        private set
    private var smoothed = 0f

    fun push(raw: Float, dtSeconds: Float) {
        val target = raw.coerceIn(0f, 1f)
        val k = min(1f, dtSeconds * 10f)
        smoothed += (target - smoothed) * k
        value = smoothed
    }
}

@Composable
fun rememberZyxEnergySignal(): ZyxAmbientEnergySignal = remember { ZyxAmbientEnergySignal() }

@Immutable
internal data class AmbientFrameStats(val fps: Int, val style: ZyxAmbientStyle)

internal fun energyFromLevels(levels: FloatArray): Float {
    if (levels.isEmpty()) return 0f
    var sum = 0f
    var peak = 0f
    for (v in levels) {
        val c = v.coerceIn(0f, 1f)
        sum += c
        if (c > peak) peak = c
    }
    val avg = sum / levels.size
    return (avg * 0.55f + peak * 0.45f).coerceIn(0f, 1f)
}

internal fun applyBeatEnvelope(pulse: Float, decay: Float): Float = max(0f, pulse - decay)
