/*
 * Noctyra Music (2026)
 * Real-Time Live Optical Liquid Glass Capture & AGSL Curved-Dome Refraction Engine.
 * Combines:
 * - Melo `ClearLiquidGlass.kt` (https://github.com/aarush-io/melo — GPL-3.0)
 * - AndroidLiquidGlass `Shaders.kt` (https://github.com/Kyant0/AndroidLiquidGlass — Apache-2.0)
 * - Mochy `GlassKit.kt` RenderNode Backdrop Pipeline (https://github.com/realidkroo/Mochy-Music — GPL-3.0)
 */

package moe.rukamori.archivetune.ui.glass

import android.graphics.RecordingCanvas
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.draw
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import org.intellij.lang.annotations.Language
import kotlin.math.roundToInt

@Stable
class LiquidGlassBackdropState {
    var rootWindowOrigin by mutableStateOf(Offset.Zero)
    var activeLensCount by mutableIntStateOf(0)
    var frameTick by mutableIntStateOf(0)

    @get:RequiresApi(Build.VERSION_CODES.Q)
    val renderNode: RenderNode? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            RenderNode("NoctyraLiquidGlassBackdrop")
        } else {
            null
        }
}

val LocalLiquidGlassBackdrop = staticCompositionLocalOf<LiquidGlassBackdropState?> { null }

/**
 * Records live scrolling screen content into [state.renderNode] on API 33+ whenever at least one
 * optical Liquid Glass lens is visible on screen, with zero overhead when inactive.
 */
fun Modifier.recordLiquidGlassBackdrop(state: LiquidGlassBackdropState?): Modifier {
    if (state == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    return this
        .onGloballyPositioned { coords ->
            if (coords.isAttached) {
                state.rootWindowOrigin = coords.positionInWindow()
            }
        }
        .drawWithContent {
            // 1. Always render the main screen directly without extra latency.
            drawContent()

            // 2. When an optical Liquid Glass lens is mounted above us, mirror the live frame
            //    into the hardware RenderNode so the lens shader can refract real pixels.
            if (state.activeLensCount > 0 && drawContext.canvas.nativeCanvas.isHardwareAccelerated) {
                val node = state.renderNode ?: return@drawWithContent
                val w = size.width.roundToInt()
                val h = size.height.roundToInt()
                if (w > 0 && h > 0) {
                    node.setPosition(0, 0, w, h)
                    val recording: RecordingCanvas = node.beginRecording(w, h)
                    try {
                        draw(
                            density = this,
                            layoutDirection = layoutDirection,
                            canvas = Canvas(recording),
                            size = size,
                        ) {
                            this@drawWithContent.drawContent()
                        }
                    } finally {
                        node.endRecording()
                    }
                    Snapshot.withoutReadObservation {
                        state.frameTick = (state.frameTick + 1) and 0x3FFFFFFF
                    }
                }
            }
        }
}

@Language("AGSL")
private const val OPTICAL_LIQUID_GLASS_AGSL = """
    uniform shader content;
    uniform float2 uSize;
    uniform float uCornerRadius;
    uniform float uRefraction;
    uniform float uRimGlow;
    uniform float uDispersion;
    uniform float uDark;
    uniform float2 uTilt;
    uniform float4 uTint;

    float sdRoundBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + r;
        return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
    }

    float2 gradRoundBox(float2 p, float2 b, float r) {
        float eps = 1.0;
        float dx = sdRoundBox(p + float2(eps, 0.0), b, r) - sdRoundBox(p - float2(eps, 0.0), b, r);
        float dy = sdRoundBox(p + float2(0.0, eps), b, r) - sdRoundBox(p - float2(0.0, eps), b, r);
        float2 g = float2(dx, dy);
        float len = length(g);
        return len > 0.0001 ? g / len : float2(0.0, -1.0);
    }

    // Melo `ClearLiquidGlass` convex meniscus profile: flat 1:1 reading window in the center,
    // smooth S-curve shoulder from q = 0.56..1.0, and steep optical lip refraction at the rim.
    float meniscusProfile(float q) {
        float u = clamp((q - 0.54) / 0.46, 0.0, 1.0);
        float shoulder = 0.52 * u * u * (3.0 - 2.0 * u);
        float v = clamp((q - 0.72) / 0.28, 0.0, 1.0);
        float lip = 8.5 * v * v * v * v;
        float raw = shoulder + lip;
        float cap = 1.48 * max(q, 0.05);
        float x = raw / cap;
        return cap * x / sqrt(sqrt(1.0 + x * x * x * x));
    }

    float2 clampInside(float2 p, float2 sz) {
        return clamp(p, float2(1.0, 1.0), max(sz - float2(1.0, 1.0), float2(1.0, 1.0)));
    }

    half4 main(float2 fragCoord) {
        float2 halfSize = uSize * 0.5;
        float r = min(uCornerRadius, min(halfSize.x, halfSize.y));
        float2 p = fragCoord - halfSize;
        float d = sdRoundBox(p, halfSize, r);

        if (d > 0.5) {
            return half4(0.0);
        }

        float minHalf = max(min(halfSize.x, halfSize.y), 1.0);
        // q = 0 at capsule spine, q = 1 right at the curved glass boundary
        float q = clamp(1.0 + d / minHalf, 0.0, 1.0);
        float2 normal = gradRoundBox(p, halfSize, r);

        // Convex lens bending + subtle gyro/touch tilt parallax
        float bendPx = meniscusProfile(q) * minHalf * (0.42 * uRefraction);
        float2 tiltShift = uTilt * (6.0 * (0.35 + 0.65 * q));

        // 3-channel RGB chromatic dispersion at the curved glass bevel (`Kyant0/AndroidLiquidGlass`)
        float edgeBand = smoothstep(0.55, 1.0, q);
        float disp = uDispersion * edgeBand * (0.14 + 0.10 * abs(normal.x * normal.y));

        float2 baseShift = normal * bendPx - tiltShift;
        float2 posR = clampInside(fragCoord - baseShift * (1.0 + disp), uSize);
        float2 posG = clampInside(fragCoord - baseShift, uSize);
        float2 posB = clampInside(fragCoord - baseShift * (1.0 - disp), uSize);

        half4 sampleR = content.eval(posR);
        half4 sampleG = content.eval(posG);
        half4 sampleB = content.eval(posB);
        float3 col = float3(sampleR.r, sampleG.g, sampleB.b);

        // Optical glass vibrancy & luminance boost (`Melo ClearLiquidGlass` fold)
        float luma = dot(col, float3(0.2126, 0.7152, 0.0722));
        col = mix(float3(luma), col, 1.24);
        col *= mix(1.06, 1.03, uDark);

        // Subtle crystal tint wash (kept ultra-clear so underlying content stays legible)
        col = mix(col, uTint.rgb, clamp(uTint.a, 0.0, 0.28));

        // Internal caustic light ring just inside the bevel (86% radius)
        float causticRing = exp(-pow((q - 0.86) / 0.075, 2.0));
        float lightDir = clamp(dot(normal, normalize(float2(-0.55, -0.83))), 0.0, 1.0);
        float counterDir = clamp(dot(normal, normalize(float2(0.60, 0.80))), 0.0, 1.0);
        col += float3(1.0, 0.99, 0.97) * (causticRing * (0.05 + 0.09 * lightDir) * uRimGlow);

        // Crisp specular rim highlight on top-left + subtle counter-reflection on bottom-right
        float rimMask = smoothstep(-2.4, -0.2, d) * (1.0 - smoothstep(-0.2, 0.6, d));
        float spec = (0.20 + 0.62 * pow(lightDir, 2.2) + 0.26 * pow(counterDir, 3.0)) * uRimGlow;
        col += float3(1.0) * (rimMask * spec);

        // Soft inner top sheen for readability without opaque muddiness
        float topSheen = clamp((-p.y / max(halfSize.y, 1.0)) * 0.5 + 0.5, 0.0, 1.0);
        col += float3(1.0) * (0.028 * topSheen * (1.0 - 0.4 * uDark));

        float aa = 1.0 - smoothstep(-0.6, 0.5, d);
        return half4(half3(clamp(col, 0.0, 1.0) * aa), half(aa));
    }
"""

/**
 * Renders a live refracting, chromatically dispersing optical Liquid Glass lens over [backdropState]
 * on Android 13+ (API 33+).
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun OpticalLiquidGlassLens(
    backdropState: LiquidGlassBackdropState,
    cornerRadiusPx: Float,
    refractionStrength: Float,
    frostBlurPx: Float,
    rimGlowStrength: Float,
    dispersionStrength: Float,
    isDarkTheme: Boolean,
    tintColor: Color,
    tiltOffset: Offset = Offset.Zero,
    modifier: Modifier = Modifier,
) {
    DisposableEffect(backdropState) {
        backdropState.activeLensCount += 1
        onDispose {
            backdropState.activeLensCount = (backdropState.activeLensCount - 1).coerceAtLeast(0)
        }
    }

    var lensWindowPos by remember { mutableStateOf(Offset.Zero) }
    var lensSizePx by remember { mutableStateOf(Offset.Zero) }
    val runtimeShader = remember { RuntimeShader(OPTICAL_LIQUID_GLASS_AGSL) }

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    lensWindowPos = coords.positionInWindow()
                    lensSizePx = Offset(coords.size.width.toFloat(), coords.size.height.toFloat())
                }
            }
            .graphicsLayer {
                val w = size.width.coerceAtLeast(1f)
                val h = size.height.coerceAtLeast(1f)
                runtimeShader.setFloatUniform("uSize", w, h)
                runtimeShader.setFloatUniform("uCornerRadius", cornerRadiusPx.coerceAtLeast(0f))
                runtimeShader.setFloatUniform("uRefraction", refractionStrength.coerceIn(0f, 2.2f))
                runtimeShader.setFloatUniform("uRimGlow", rimGlowStrength.coerceIn(0f, 2.0f))
                runtimeShader.setFloatUniform("uDispersion", dispersionStrength.coerceIn(0f, 2.0f))
                runtimeShader.setFloatUniform("uDark", if (isDarkTheme) 1f else 0f)
                runtimeShader.setFloatUniform("uTilt", tiltOffset.x, tiltOffset.y)
                runtimeShader.setFloatUniform(
                    "uTint",
                    tintColor.red,
                    tintColor.green,
                    tintColor.blue,
                    tintColor.alpha,
                )

                val shaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader, "content")
                val finalEffect =
                    if (frostBlurPx > 0.75f) {
                        val blur = RenderEffect.createBlurEffect(
                            frostBlurPx,
                            frostBlurPx,
                            Shader.TileMode.CLAMP,
                        )
                        RenderEffect.createChainEffect(shaderEffect, blur)
                    } else {
                        shaderEffect
                    }
                renderEffect = finalEffect.asComposeRenderEffect()
                clip = true
            }
            .drawWithContent {
                // Observe live backdrop recording ticks purely in the draw phase (zero recomposition)
                @Suppress("UNUSED_VARIABLE")
                val liveFrame = backdropState.frameTick
                val node = backdropState.renderNode
                if (node != null && node.hasDisplayList() && drawContext.canvas.nativeCanvas.isHardwareAccelerated) {
                    val dx = lensWindowPos.x - backdropState.rootWindowOrigin.x
                    val dy = lensWindowPos.y - backdropState.rootWindowOrigin.y
                    val native = drawContext.canvas.nativeCanvas
                    val saveCount = native.save()
                    try {
                        native.translate(-dx, -dy)
                        native.drawRenderNode(node)
                    } finally {
                        native.restoreToCount(saveCount)
                    }
                } else {
                    // Fallback subtle translucent base if RenderNode hasn't recorded its first frame yet
                    drawRect(
                        color = if (isDarkTheme) Color(0xFF141822).copy(alpha = 0.42f) else Color.White.copy(alpha = 0.52f),
                    )
                }
            },
    )
}
