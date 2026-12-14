package com.manwha.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

private data class Star(
    val xFraction: Float,
    val yFraction: Float,
    val layer: Int,
    val phase: Float,
    val swaySeed: Float
)

/**
 * HarmonyOS-inspired starry-sky animation for the Control Center —
 * ORIGINAL implementation (audit found no reusable code on GitHub, see AUDIT.md).
 *
 * - 3 depth layers of stars (small / medium / large) drifting slowly upward
 * - each star twinkles with its own phase
 * - the largest stars render as 4-point sparkles
 * - a shooting star crosses every ~7 seconds
 * - animation only runs while this composable is on screen
 */
@Composable
fun StarfieldCanvas(modifier: Modifier = Modifier, enabled: Boolean = true) {
    var timeMillis by remember { mutableLongStateOf(0L) }

    LaunchedEffect(enabled) {
        if (!enabled) return@LaunchedEffect
        while (true) {
            timeMillis = System.currentTimeMillis()
            kotlinx.coroutines.delay(16)
        }
    }

    val stars = remember {
        val random = Random(20261214)
        List(130) { index ->
            val layer = when {
                index < 80 -> 0
                index < 115 -> 1
                else -> 2
            }
            Star(
                xFraction = random.nextFloat(),
                yFraction = random.nextFloat(),
                layer = layer,
                phase = random.nextFloat() * (Math.PI * 2f).toFloat(),
                swaySeed = random.nextFloat() * (Math.PI * 2f).toFloat()
            )
        }
    }

    Canvas(modifier = modifier) {
        if (!enabled) return@Canvas
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val driftSpeeds = floatArrayOf(0.004f, 0.010f, 0.020f) // fraction of height per second
        val radii = floatArrayOf(1.4f, 2.4f, 3.6f)

        for (star in stars) {
            val drift = (timeMillis / 1000f) * driftSpeeds[star.layer]
            var yFraction = (star.yFraction - drift) % 1f
            if (yFraction < 0f) yFraction += 1f
            val sway = sin((timeMillis / 1600f) + star.swaySeed) * 0.006f * (star.layer + 1)
            val x = ((star.xFraction + sway) % 1f + 1f) % 1f * w
            val y = yFraction * h

            val twinkle = 0.35f + 0.65f * abs(sin(timeMillis / 800f + star.phase))
            val layerAlpha = when (star.layer) {
                0 -> 0.55f
                1 -> 0.80f
                else -> 1.0f
            }
            val alpha = (twinkle * layerAlpha).coerceIn(0f, 1f)
            val radius = radii[star.layer]

            drawCircle(
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = alpha),
                radius = radius,
                center = Offset(x, y)
            )

            if (star.layer == 2) {
                // 4-point sparkle rays on the brightest stars
                val ray = radius * 3.2f * twinkle
                val rayColor = androidx.compose.ui.graphics.Color.White.copy(alpha = alpha * 0.5f)
                drawLine(
                    color = rayColor,
                    start = Offset(x - ray, y),
                    end = Offset(x + ray, y),
                    strokeWidth = 1.4f
                )
                drawLine(
                    color = rayColor,
                    start = Offset(x, y - ray),
                    end = Offset(x, y + ray),
                    strokeWidth = 1.4f
                )
            }
        }

        // Shooting star: one pass every 7 seconds, drawn as a fading tail.
        val cycle = (timeMillis % 7000L) / 7000f
        if (cycle < 0.16f) {
            val progress = cycle / 0.16f
            val headX = w * (0.88f - 0.62f * progress)
            val headY = h * (0.06f + 0.30f * progress)
            val tailLength = 90f
            val fade = 1f - progress
            for (step in 0..14) {
                val t = step / 14f
                val segAlpha = fade * (1f - t) * 0.9f
                if (segAlpha <= 0.02f) continue
                val segX = headX + tailLength * t * 0.94f
                val segY = headY - tailLength * t * 0.45f
                drawCircle(
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = segAlpha),
                    radius = 2.6f * (1f - t * 0.7f),
                    center = Offset(segX, segY)
                )
            }
            drawCircle(
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = fade),
                radius = 3.2f,
                center = Offset(headX, headY)
            )
        }
    }
}
