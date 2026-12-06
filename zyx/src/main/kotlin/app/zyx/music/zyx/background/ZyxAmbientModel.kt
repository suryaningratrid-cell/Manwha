/*
 * ZYX Music Player (2026)
 * Ambient background engine — native Compose port of the visual language of
 * henrywizzrd/zyx (MIT, https://github.com/henrywizzrd/zyx):
 *   src/theme/effects/{Ambient,starry,scenes,smoke,snowflakes,leaves,ocean,beans}.tsx
 *   src/theme/presets.ts
 * Original work: © henrywizzrd. Port to Compose/Canvas: ZYX contributors.
 *
 * Everything here is drawn with android.graphics + Compose Canvas (no WebView, no shaders
 * required, works down to API 26). All motion is a pure function of a single clock `t`
 * (seconds) plus a per-layer phase, so several layers can share one clock and stay in sync.
 */

package app.zyx.music.zyx.background

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** The ambient styles, in the order they are offered in ZYX settings. */
enum class ZyxAmbientStyle(val label: String, val credit: String) {
    Aurora("Aurora Ribbons", "zyx"),
    Starry("Starry Drift", "zyx"),
    Meteor("Meteor Shower", "zyx"),
    Sakura("Sakura Petals", "zyx"),
    Snow("Snowfall", "zyx"),
    Ocean("Ocean Bubbles", "zyx"),
    Latte("Coffee Beans", "zyx"),
    Smoke("Smoke Sky", "zyx"),
    Neon("Neon Bloom", "ZYX original"),
    Nebula("Nebula Flow", "ZYX original"),
}

/** How strongly the background reacts to the music. */
enum class ZyxAmbientReactivity(val label: String) {
    Off("Still"),
    Subtle("Subtle"),
    Strong("Strong"),
}

@Immutable
data class ZyxAmbientSettings(
    val style: ZyxAmbientStyle = ZyxAmbientStyle.Aurora,
    val reactivity: ZyxAmbientReactivity = ZyxAmbientReactivity.Subtle,
    val intensity: Float = 0.65f,
    val speed: Float = 1f,
    val followArtwork: Boolean = true,
) {
    companion object {
        val Default = ZyxAmbientSettings()
    }
}

/**
 * Four tones extracted the same way Yuma's AmbientColors extracts them
 * (seam-left, seam-right, deep base, accent highlight) — [ZyxAmbientPalette.of] adapts
 * anything with four colors into the roles the painters expect.
 */
@Immutable
data class ZyxAmbientPalette(
    val deep: Color,
    val mid: Color,
    val accent: Color,
    val highlight: Color,
) {
    val base: Color get() = deep

    fun blend(other: ZyxAmbientPalette, fraction: Float): ZyxAmbientPalette {
        val k = fraction.coerceIn(0f, 1f)
        return ZyxAmbientPalette(
            deep = lerpColor(deep, other.deep, k),
            mid = lerpColor(mid, other.mid, k),
            accent = lerpColor(accent, other.accent, k),
            highlight = lerpColor(highlight, other.highlight, k),
        )
    }

    companion object {
        /** Fallback when nothing is playing / artwork has no readable colors. */
        val Night = ZyxAmbientPalette(
            deep = Color(0xFF07070C),
            mid = Color(0xFF141A33),
            accent = Color(0xFF7C5CFF),
            highlight = Color(0xFF4DE1FF),
        )

        /** Built from the four Yuma ambient tones (see AmbientColors.Tone* order). */
        fun of(
            seamLeft: Color,
            seamRight: Color,
            deepTone: Color,
            accentTone: Color,
        ): ZyxAmbientPalette = ZyxAmbientPalette(
            deep = deepTone,
            mid = seamLeft,
            accent = seamRight,
            highlight = accentTone,
        )
    }
}

internal fun lerpColor(a: Color, b: Color, t: Float): Color {
    val k = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * k,
        green = a.green + (b.green - a.green) * k,
        blue = a.blue + (b.blue - a.blue) * k,
        alpha = a.alpha + (b.alpha - a.alpha) * k,
    )
}

/** Small deterministic RNG (PCG-ish): same layer seed ⇒ same particles on every frame. */
internal class ZyxRng(seed: Long) {
    private var state = seed * 6364136223846793005L + 1442695040888963407L

    fun nextFloat(): Float {
        state = state * 6364136223846793005L + 1442695040888963407L
        val x = (state ushr 33).toInt()
        return ((x.toLong() and 0xFFFFFFFFL).toFloat() / 4294967296f)
    }

    fun nextRange(from: Float, to: Float): Float = from + (to - from) * nextFloat()
}

/**
 * Deterministic star field (port of zyx `starryBand`): three depth layers, each star with its own
 * twinkle phase and drift speed. Values are in unit space so the painter can scale to any size.
 */
internal data class Star(
    val x: Float,
    val y: Float,
    val radius: Float,
    val twinklePhase: Float,
    val drift: Float,
    val depth: Int,
)

internal fun buildStarField(count: Int, seed: Long): List<Star> {
    val rng = ZyxRng(seed)
    return List(count) {
        val depth = when {
            rng.nextFloat() < 0.55f -> 0
            rng.nextFloat() < 0.75f -> 1
            else -> 2
        }
        Star(
            x = rng.nextFloat(),
            y = rng.nextFloat(),
            radius = when (depth) {
                0 -> rng.nextRange(0.4f, 1.0f)
                1 -> rng.nextRange(0.8f, 1.7f)
                else -> rng.nextRange(1.3f, 2.6f)
            },
            twinklePhase = rng.nextRange(0f, (2 * PI).toFloat()),
            drift = rng.nextRange(0.002f, 0.012f) * (depth + 1),
            depth = depth,
        )
    }
}

/** A single falling/rising particle (sakura petal, snow flake, bubble, coffee bean). */
internal data class Particle(
    val x: Float,
    val phase: Float,
    val speed: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val size: Float,
    val spin: Float,
    val opacity: Float,
    val tone: Float,
)

internal fun buildParticles(count: Int, seed: Long, speedFrom: Float, speedTo: Float): List<Particle> {
    val rng = ZyxRng(seed)
    return List(count) {
        Particle(
            x = rng.nextFloat(),
            phase = rng.nextFloat(),
            speed = rng.nextRange(speedFrom, speedTo),
            swayAmp = rng.nextRange(0.01f, 0.06f),
            swayFreq = rng.nextRange(0.15f, 0.55f),
            size = rng.nextRange(0.6f, 1.6f),
            spin = rng.nextRange(-1f, 1f),
            opacity = rng.nextRange(0.35f, 0.95f),
            tone = rng.nextFloat(),
        )
    }
}

/**
 * Wave model of the aurora ribbons (port of zyx `auroraSkySvg`): each ribbon is a sum of two
 * sines with its own phase; sampling it at `t` gives a smooth drifting curtain.
 */
internal fun auroraY(
    x: Float,
    ribbon: Int,
    t: Float,
    amplitude: Float,
    baseY: Float,
): Float {
    val phase = ribbon * 1.7f
    val a = sin((x * (2.2f + ribbon * 0.6f) + t * 0.32f + phase) * PI.toFloat())
    val b = sin((x * (5.1f - ribbon * 0.4f) - t * 0.21f + phase * 1.9f) * PI.toFloat()) * 0.42f
    val c = sin((x * 9.3f + t * 0.11f + phase * 0.5f) * PI.toFloat()) * 0.14f
    return baseY + (a + b + c) * amplitude
}

/**
 * Pulse helper: maps the raw audio "energy" (0..1) to a smoothed multiplier for scale/glow.
 * [ZyxAmbientReactivity] picks the amount; a tiny floor keeps the motion alive in silence.
 */
internal fun reactivityGain(reactivity: ZyxAmbientReactivity, energy: Float): Float {
    val e = energy.coerceIn(0f, 1f)
    return when (reactivity) {
        ZyxAmbientReactivity.Off -> 1f
        ZyxAmbientReactivity.Subtle -> 1f + e * 0.16f
        ZyxAmbientReactivity.Strong -> 1f + e * 0.45f
    }
}

/** Beat detector state for the "Neon Bloom" and "Nebula" styles (simple, cheap, stable). */
internal class BeatState {
    private var level = 0f
    private var avg = 0f
    var beat = 0f
        private set
    var pulse = 0f
        private set

    fun push(energy: Float, dt: Float): Float {
        val e = energy.coerceIn(0f, 1f)
        level += (e - level) * min(1f, dt * 12f)
        avg += (level - avg) * min(1f, dt * 1.5f)
        val hit = ((level - avg) / (avg + 0.08f)).coerceIn(0f, 2f)
        beat = max(0f, hit)
        pulse = max(pulse - dt * 2.6f, beat * 0.5f)
        return pulse
    }
}

/** Utility: a cheap value-noise so the smoke/nebula styles look organic without a shader. */
internal fun valueNoise(x: Float, y: Float, t: Float): Float {
    fun hash(ix: Int, iy: Int, iz: Int): Float {
        var h = ix * 374761393 + iy * 668265263 + iz * 1274126177
        h = (h xor (h shr 13)) * 1274126177
        h = h xor (h shr 16)
        return (h and 0x7FFFFFFF).toFloat() / 0x7FFFFFFF.toFloat()
    }
    val xi = floor(x).toInt()
    val yi = floor(y).toInt()
    val zi = floor(t).toInt()
    val xf = x - xi
    val yf = y - yi
    val tf = t - zi
    fun fade(v: Float) = v * v * (3 - 2 * v)
    val u = fade(xf)
    val v = fade(yf)
    val w = fade(tf)
    fun lerp(a: Float, b: Float, k: Float) = a + (b - a) * k
    val x00 = lerp(hash(xi, yi, zi), hash(xi + 1, yi, zi), u)
    val x10 = lerp(hash(xi, yi + 1, zi), hash(xi + 1, yi + 1, zi), u)
    val x01 = lerp(hash(xi, yi, zi + 1), hash(xi + 1, yi, zi + 1), u)
    val x11 = lerp(hash(xi, yi + 1, zi + 1), hash(xi + 1, yi + 1, zi + 1), u)
    return lerp(lerp(x00, x10, v), lerp(x01, x11, v), w)
}

/** Smoothstep for glows. */
internal fun smooth01(v: Float): Float = (v.coerceIn(0f, 1f).let { it * it * (3 - 2 * it) })

/** Distance from a point to a moving "shooting star" line, used by the Meteor style. */
internal fun meteorAlpha(progress: Float, trail: Float): Float {
    if (progress < 0f || progress > 1f) return 0f
    return (1f - progress / trail).coerceIn(0f, 1f)
}

internal fun length2(dx: Float, dy: Float): Float = sqrt(dx * dx + dy * dy)

internal fun clamp01(v: Float): Float = v.coerceIn(0f, 1f)

internal fun absf(v: Float): Float = abs(v)
