/*
 * Noctyra Music v1.8.0 — Clear Liquid Glass (AGSL RuntimeShader) & Authentic Melo / Mochy Hardware Mini-Players
 * Ported & adapted from:
 * - `aarush-io/melo` (`ClearLiquidGlass.kt`, `MeloGlass.kt`, `MeloColors.kt`)
 * - `realidkroo/Mochy-Music` (`IpodLook.kt`, `SkinTheme.kt`, `MixItTheme.kt`)
 * Licensed under GPL-3.0
 */

package moe.rukamori.archivetune.ui.player.player_0

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.request.ImageRequest
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.LiquidGlassFrostBlurKey
import moe.rukamori.archivetune.constants.LiquidGlassRefractionKey
import moe.rukamori.archivetune.constants.LiquidGlassRimGlowKey
import moe.rukamori.archivetune.constants.LiquidGlassTintMode
import moe.rukamori.archivetune.constants.LiquidGlassTintModeKey
import moe.rukamori.archivetune.constants.MeloDotMatrixHeaderKey
import moe.rukamori.archivetune.constants.MeloSurfaceMode
import moe.rukamori.archivetune.constants.MeloSurfaceModeKey
import moe.rukamori.archivetune.constants.MiniPlayerHeight
import moe.rukamori.archivetune.ui.component.MarqueeText
import moe.rukamori.archivetune.ui.haptics.rememberYumaHaptics
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.MeloDotMatrixFontFamily
import moe.rukamori.archivetune.ui.theme.MeloPalette
import moe.rukamori.archivetune.ui.theme.MeloSansFontFamily
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

/**
 * Ported from `aarush-io/melo` `ClearLiquidGlass.kt`:
 * AGSL optical capsule shader computing rounded-rect SDF depth (`sdRoundedRect`),
 * outward lens curvature (`refrProfile`), internal caustic ring focus, folding band
 * chroma boost, and top-right / bottom-left specular glass rim glints!
 */
private const val NOCTYRA_LIQUID_GLASS_AGSL = """
uniform float2 uSize;
uniform float uCornerRadius;
uniform float uRefraction;
uniform float uRimGlow;
uniform float uPhase;
uniform float uDark;
uniform half4 uTint;

float sdRoundedRect(float2 p, float2 hs, float r) {
    float2 c = abs(p) - (hs - float2(r));
    return length(max(c, 0.0)) - r + min(max(c.x, c.y), 0.0);
}

float refrProfile(float q) {
    float u = clamp((q - 0.56) / 0.44, 0.0, 1.0);
    float v = clamp((q - 0.68) / 0.32, 0.0, 1.0);
    float v2 = v * v;
    return 0.48 * u * u * (3.0 - 2.0 * u) + 3.2 * v2 * v;
}

half4 main(float2 coord) {
    float2 hs = uSize * 0.5;
    float2 p = coord - hs;
    float r = min(uCornerRadius, min(hs.x, hs.y));
    float sdf = sdRoundedRect(p, hs, r);
    if (sdf > 0.5) return half4(0.0);

    float depth = max(-sdf, 0.0);
    float q = clamp(1.0 - depth / max(r, 1.0), 0.0, 1.0);
    float lens = refrProfile(q) * uRefraction;

    // Crystal clear center, refractive optical fold near curved lip
    float2 uv = coord / max(uSize, float2(1.0));
    float wave = 0.5 + 0.5 * sin(uv.x * 5.2 - uv.y * 2.4 + uPhase * 6.2831853);
    float3 baseTint = float3(uTint.rgb);

    // Caustic bundled light arc (strongest top-right & bottom-left like ClearLiquidGlass.kt)
    float2 c1 = (uv - float2(0.80, 0.08)) / float2(0.62, 1.15);
    float2 c2 = (uv - float2(0.20, 0.92)) / float2(0.62, 1.15);
    float causticMask = clamp(1.0 - min(length(c1), length(c2)), 0.0, 1.0);
    float causticRing = exp(-pow((depth - r * 0.20) / max(r * 0.16, 1.0), 2.0));
    float caustic = causticMask * causticRing * (0.28 + 0.35 * uRefraction);

    // Rim specular reflection at diagonal caps
    float rimBand = clamp(1.0 - depth / 4.2, 0.0, 1.0);
    float angle = atan(p.y, p.x * (hs.y / max(hs.x, 1.0)));
    float glint = 0.5 + 0.5 * cos(2.0 * (angle + 0.68 + uPhase * 0.35));
    float specular = rimBand * (0.25 + 0.75 * glint) * uRimGlow;

    // Center stays crystal clear (`0.06..0.14` alpha), curved bevel lip catches light (`0.38..0.82`)
    float centerAlpha = mix(0.16, 0.08, uDark) * float(uTint.a);
    float foldAlpha = clamp(lens * 0.24 + caustic * 0.42 + specular * 0.78, 0.0, 0.88);
    float outAlpha = clamp(centerAlpha + foldAlpha, 0.0, 0.92);

    float3 refrColor = mix(baseTint, float3(1.0), clamp(caustic * 0.65 + specular * 0.85 + wave * lens * 0.12, 0.0, 1.0));
    return half4(half3(refrColor * outAlpha), half(outAlpha));
}
"""

@Composable
internal fun LiquidGlassMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    vibrantAccent: Color,
    progressFraction: Float,
    progressMs: Long,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val (refraction) = rememberPreference(LiquidGlassRefractionKey, defaultValue = 0.72f)
    val (rimGlow) = rememberPreference(LiquidGlassRimGlowKey, defaultValue = 0.80f)
    val ( frostBlur) = rememberPreference(LiquidGlassFrostBlurKey, defaultValue = 6f)
    val (tintMode) = rememberEnumPreference(LiquidGlassTintModeKey, defaultValue = LiquidGlassTintMode.AUTO_SONG)

    val glassTint = remember(tintMode, vibrantAccent, isDark) {
        when (tintMode) {
            LiquidGlassTintMode.AUTO_SONG -> lerp(if (isDark) Color(0xFF8AB4FF) else Color.White, vibrantAccent, 0.68f)
            LiquidGlassTintMode.CRYSTAL_CLEAR -> if (isDark) Color(0xFFDCEBFF) else Color(0xFFFFFFFF)
            LiquidGlassTintMode.ICE_CYAN -> Color(0xFF66E4FF)
            LiquidGlassTintMode.SAKURA_PINK -> Color(0xFFFF88B8)
            LiquidGlassTintMode.EMERALD_MINT -> Color(0xFF56F0B0)
        }
    }

    val inf = rememberInfiniteTransition(label = "LiquidGlassOptics")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "LiquidPhase",
    )

    val shape = RoundedCornerShape(32.dp)
    val fgPrimary = if (isDark) Color.White else Color(0xFF0F131A)
    val fgSecondary = if (isDark) Color.White.copy(alpha = 0.72f) else Color(0xFF0F131A).copy(alpha = 0.66f)
    val runtimeShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(NOCTYRA_LIQUID_GLASS_AGSL) }.getOrNull()
        } else {
            null
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(shape),
    ) {
        // Optical Clear Liquid Glass Lens Surface (AGSL on Android 13+, Multi-layer Prism on Android 8-12)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rPx = 32.dp.toPx()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && runtimeShader != null) {
                runtimeShader.setFloatUniform("uSize", size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f))
                runtimeShader.setFloatUniform("uCornerRadius", rPx)
                runtimeShader.setFloatUniform("uRefraction", refraction.coerceIn(0f, 1.2f))
                runtimeShader.setFloatUniform("uRimGlow", rimGlow.coerceIn(0f, 1.2f))
                runtimeShader.setFloatUniform("uPhase", phase)
                runtimeShader.setFloatUniform("uDark", if (isDark) 1f else 0f)
                runtimeShader.setFloatUniform(
                    "uTint",
                    glassTint.red,
                    glassTint.green,
                    glassTint.blue,
                    (0.55f + frostBlur / 48f).coerceIn(0.25f, 1f),
                )
                drawRoundRect(
                    brush = ShaderBrush(runtimeShader),
                    cornerRadius = CornerRadius(rPx, rPx),
                )
            } else {
                // Prism Liquid Glass fallback for Android 8-12
                drawRoundRect(
                    brush = Brush.linearGradient(
                        0.0f to Color.White.copy(alpha = 0.24f * rimGlow),
                        0.45f to glassTint.copy(alpha = 0.10f),
                        1.0f to glassTint.copy(alpha = 0.22f * refraction),
                    ),
                    cornerRadius = CornerRadius(rPx, rPx),
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.62f * rimGlow),
                            glassTint.copy(alpha = 0.24f),
                            Color.White.copy(alpha = 0.48f * rimGlow),
                        ),
                    ),
                    cornerRadius = CornerRadius(rPx, rPx),
                    style = Stroke(width = 1.3.dp.toPx()),
                )
            }

            // Liquid luminous progress filament floating inside the bottom glass fold
            if (progressFraction > 0.005f) {
                val inset = 22.dp.toPx()
                val usable = (size.width - inset * 2f).coerceAtLeast(0f)
                val endX = inset + usable * progressFraction
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            glassTint.copy(alpha = 0.35f),
                            lerp(Color.White, glassTint, 0.35f).copy(alpha = 0.92f),
                        ),
                        startX = inset,
                        endX = endX.coerceAtLeast(inset + 2f),
                    ),
                    start = Offset(inset, size.height - 2.2.dp.toPx()),
                    end = Offset(endX, size.height - 2.2.dp.toPx()),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.38f), CircleShape)
                    .clickable(onClick = onMediaAreaClick),
            ) {
                MiniArtworkSlot(
                    coverImageRequest = coverImageRequest,
                    placeholderResId = state.placeholderResId,
                    hideForMorph = false,
                )
            }

            Spacer(Modifier.width(11.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                MarqueeText(
                    text = state.title.ifEmpty { "Liquid Glass" },
                    style = TextStyle(
                        color = fgPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                    ),
                    maxLines = 1,
                    isVisible = true,
                )
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    color = if (!activeLyricLine.isNullOrBlank()) lerp(fgPrimary, glassTint, 0.35f) else fgSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (!activeLyricLine.isNullOrBlank()) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(6.dp))

            // Specular Liquid Glass Pill Buttons
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (isDark) 0.16f else 0.55f))
                    .border(0.9.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.PlayPause)
                    },
            ) {
                Icon(
                    painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = fgPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(Modifier.width(6.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (isDark) 0.10f else 0.38f))
                    .border(0.7.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.Next)
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    tint = fgPrimary.copy(alpha = 0.90f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * Authentic `aarush-io/melo` Mini-Player (`MELO_BAR`):
 * Pure monochrome surface ladder, `0.5dp` `surfaceEdgeColor` + `artworkOutline`,
 * optional `Doto` dot-matrix title, `MeloColors.controlFill` transport buttons,
 * and Melo's subtle brightening bottom progress edge.
 */
@Composable
internal fun MeloAuthenticMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val (surfaceMode) = rememberEnumPreference(MeloSurfaceModeKey, defaultValue = MeloSurfaceMode.GLASS)
    val (useDotMatrix) = rememberPreference(MeloDotMatrixHeaderKey, defaultValue = true)

    val bgAlpha = when (surfaceMode) {
        MeloSurfaceMode.GLASS -> if (isDark) 0.58f else 0.72f
        MeloSurfaceMode.FROST -> if (isDark) 0.84f else 0.90f
        MeloSurfaceMode.SOLID -> 1.0f
    }
    val surfaceBg = if (isDark) Color(0xFF1C1C1E).copy(alpha = bgAlpha) else Color(0xFFF2F2F7).copy(alpha = bgAlpha)
    val onSurf = if (isDark) MeloPalette.MonochromeWhite else MeloPalette.MonochromeInk
    val secondaryLabel = if (isDark) Color(0xFF8E8E93) else Color(0xFF6E6E73)
    val edgeColor = MeloPalette.surfaceEdgeColor(isDark)
    val shape = RoundedCornerShape(16.dp)
    val artShape = RoundedCornerShape(9.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(shape)
            .background(surfaceBg)
            .border(0.6.dp, edgeColor, shape)
            .drawBehind {
                // Melo `MiniPlayerProgress`: subtle monochrome brightening line along bottom edge
                val trackY = size.height - 1.2.dp.toPx()
                drawLine(
                    color = onSurf.copy(alpha = 0.08f),
                    start = Offset(0f, trackY),
                    end = Offset(size.width, trackY),
                    strokeWidth = 2.dp.toPx(),
                )
                if (progressFraction > 0.002f) {
                    drawLine(
                        color = onSurf.copy(alpha = 0.82f),
                        start = Offset(0f, trackY),
                        end = Offset(size.width * progressFraction, trackY),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 11.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(artShape)
                    .border(0.5.dp, MeloPalette.artworkOutline(onSurf), artShape)
                    .clickable(onClick = onMediaAreaClick),
            ) {
                MiniArtworkSlot(
                    coverImageRequest = coverImageRequest,
                    placeholderResId = state.placeholderResId,
                    hideForMorph = false,
                )
            }

            Spacer(Modifier.width(11.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                Text(
                    text = state.title.ifEmpty { "MELO" },
                    color = onSurf,
                    fontFamily = if (useDotMatrix) MeloDotMatrixFontFamily else MeloSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (useDotMatrix) 14.5.sp else 15.sp,
                    letterSpacing = if (useDotMatrix) 0.4.sp else (-0.2).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    color = if (!activeLyricLine.isNullOrBlank()) onSurf.copy(alpha = 0.88f) else secondaryLabel,
                    fontFamily = MeloSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(8.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MeloPalette.controlFill(onSurf))
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.PlayPause)
                    },
            ) {
                Icon(
                    painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = onSurf,
                    modifier = Modifier.size(19.dp),
                )
            }

            Spacer(Modifier.width(6.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MeloPalette.controlFill(onSurf))
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.Next)
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    tint = onSurf,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * Mochy `IpodLook.kt` Hardware Mini-Player (`MOCHY_IPOD`):
 * Brushed anodized silver aluminum body, recessed backlit LCD display with status header & progress bar,
 * and a tactile white ClickWheel ring on the right!
 */
@Composable
internal fun MochyIpodMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    progressMs: Long,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val shellShape = RoundedCornerShape(16.dp)
    val lcdShape = RoundedCornerShape(8.dp)
    val sec = (progressMs.coerceAtLeast(0L) / 1000L).toInt()
    val clockStr = "%02d:%02d".format(sec / 60, sec % 60)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(shellShape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE8ECF2), Color(0xFFCFD6E0), Color(0xFFBDC6D2)),
                ),
            )
            .border(1.2.dp, Color(0xFF8F99A8), shellShape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize(),
        ) {
            // Recessed Backlit iPod Classic LCD Window
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(lcdShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFDCE6EC), Color(0xFFC8D6E0)),
                        ),
                    )
                    .border(1.4.dp, Color(0xFF596573), lcdShape)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(onClick = onMediaAreaClick)
                    .padding(horizontal = 7.dp, vertical = 4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .border(0.8.dp, Color(0xFF3E4A59), RoundedCornerShape(4.dp)),
                ) {
                    MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = false)
                }
                Spacer(Modifier.width(8.dp))
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (isAudible) "▶ iPod" else "❚❚ iPod",
                            color = Color(0xFF1A2533),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = clockStr,
                            color = Color(0xFF2B394A),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = state.title.ifEmpty { "Noctyra Classic" },
                        color = Color(0xFF0E1722),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val sub = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist
                    Text(
                        text = sub,
                        color = Color(0xFF2E3D4F),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    // Classic glossy blue iPod progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFF9FB0BF)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                                .background(Color(0xFF1E6CEB)),
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            // Tactile Physical White ClickWheel (`MENU` / Next / Play-Pause center)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFDFDFE))
                    .border(1.2.dp, Color(0xFFA2ABB8), CircleShape),
            ) {
                // Top Next tap zone + Bottom/Center PlayPause
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 3.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.skip_previous),
                        contentDescription = null,
                        tint = Color(0xFF6B7482),
                        modifier = Modifier
                            .size(13.dp)
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.Previous())
                            },
                    )
                    Icon(
                        painter = painterResource(R.drawable.skip_next),
                        contentDescription = null,
                        tint = Color(0xFF6B7482),
                        modifier = Modifier
                            .size(13.dp)
                            .clickable {
                                haptics.click()
                                onAction(PlayerAction.Next)
                            },
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFD6DCE5), Color(0xFFB8C1CE)),
                            ),
                        )
                        .border(0.8.dp, Color(0xFF939DAC), CircleShape)
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.PlayPause)
                        },
                ) {
                    Icon(
                        painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                        contentDescription = null,
                        tint = Color(0xFF1D2633),
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
    }
}

/**
 * Mochy Amber Vacuum-Tube & Dual VU Meter Deck (`MOCHY_AMBER`):
 * Warm `#120B04` brushed bronze-black chassis, glowing `#FFB020` Nixie readout,
 * and live animated L/R 8-segment amber/red LED VU meters!
 */
@Composable
internal fun MochyAmberNixieMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    progressMs: Long,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val amber = Color(0xFFFFB020)
    val amberPeak = Color(0xFFFF4D2A)
    val chassis = Color(0xFF120B04)
    val shape = RoundedCornerShape(6.dp)
    val sec = (progressMs.coerceAtLeast(0L) / 1000L).toInt()
    val clockStr = "%02d:%02d".format(sec / 60, sec % 60)

    val inf = rememberInfiniteTransition(label = "AmberVu")
    val vuTick by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "VuPhase",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(shape)
            .background(chassis)
            .border(1.2.dp, amber.copy(alpha = 0.58f), shape)
            .drawBehind {
                // Warm amber filament progress bar along bottom
                drawLine(
                    color = amber.copy(alpha = 0.16f),
                    start = Offset(0f, size.height - 1.5.dp.toPx()),
                    end = Offset(size.width, size.height - 1.5.dp.toPx()),
                    strokeWidth = 2.4.dp.toPx(),
                )
                drawLine(
                    color = amber,
                    start = Offset(0f, size.height - 1.5.dp.toPx()),
                    end = Offset(size.width * progressFraction, size.height - 1.5.dp.toPx()),
                    strokeWidth = 2.4.dp.toPx(),
                )
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .border(1.dp, amber.copy(alpha = 0.60f))
                    .clickable(onClick = onMediaAreaClick),
            ) {
                MiniArtworkSlot(coverImageRequest, state.placeholderResId, hideForMorph = false)
            }

            Spacer(Modifier.width(9.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = clockStr,
                        color = amber,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                    )
                    Text(
                        text = state.title.ifEmpty { "AMBER TUBE DECK" },
                        color = Color(0xFFFFD88A),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(3.dp))
                if (!activeLyricLine.isNullOrBlank()) {
                    Text(
                        text = activeLyricLine,
                        color = amber.copy(alpha = 0.86f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    // Live L/R 10-segment Amber LED VU Meter!
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                    ) {
                        val segments = 12
                        val gap = 2.5.dp.toPx()
                        val segW = ((size.width - gap * (segments - 1)) / segments).coerceAtLeast(2f)
                        val levelL = if (isAudible) (0.58f + 0.36f * abs(sin(vuTick * 1.7f))) else 0.12f
                        val levelR = if (isAudible) (0.52f + 0.42f * abs(sin(vuTick * 2.3f + 0.9f))) else 0.12f
                        for (i in 0 until segments) {
                            val thresh = (i + 1).toFloat() / segments
                            val c = if (i >= segments - 2) amberPeak else amber
                            val x = i * (segW + gap)
                            drawRect(
                                color = c.copy(alpha = if (levelL >= thresh) 0.95f else 0.16f),
                                topLeft = Offset(x, 0f),
                                size = Size(segW, 4.dp.toPx()),
                            )
                            drawRect(
                                color = c.copy(alpha = if (levelR >= thresh) 0.95f else 0.16f),
                                topLeft = Offset(x, 5.5.dp.toPx()),
                                size = Size(segW, 4.dp.toPx()),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(32.dp)
                    .background(if (isAudible) amber else Color(0xFF241608))
                    .border(1.dp, amber)
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.PlayPause)
                    }
                    .padding(horizontal = 9.dp),
            ) {
                Icon(
                    painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = if (isAudible) chassis else amber,
                    modifier = Modifier.size(17.dp),
                )
            }

            Spacer(Modifier.width(5.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .background(Color(0xFF241608))
                    .border(1.dp, amber.copy(alpha = 0.7f))
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.Next)
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    tint = amber,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/**
 * Mochy `MixItTheme.kt` Club DJ Jog Platter Mini-Player (`MOCHY_MIXIT`):
 * Spinning neon violet/magenta DJ platter with BPM strobe ring & illuminated club performance pads!
 */
@Composable
internal fun MochyMixItClubMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    spinDeg: Float,
    progressFraction: Float,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val neonViolet = Color(0xFFB85CFF)
    val neonPink = Color(0xFFFF3D9A)
    val clubShape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .clip(clubShape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF140924), Color(0xFF1D0D33), Color(0xFF120820)),
                ),
            )
            .border(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(listOf(neonViolet, neonPink)),
                shape = clubShape,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp),
        ) {
            // Spinning DJ Jog Platter with Neon Strobe Ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onMediaAreaClick)
                    .drawBehind {
                        rotate(if (isAudible) spinDeg * 2.4f else 0f) {
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    listOf(neonViolet, neonPink, Color.Transparent, neonViolet),
                                ),
                                style = Stroke(width = 2.6.dp.toPx()),
                            )
                        }
                    }
                    .padding(4.dp)
                    .clip(CircleShape),
            ) {
                MiniArtworkSlot(
                    coverImageRequest = coverImageRequest,
                    placeholderResId = state.placeholderResId,
                    hideForMorph = false,
                    modifier = Modifier.graphicsLayer {
                        rotationZ = if (isAudible) spinDeg else 0f
                    },
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .then(swipeGestureModifier)
                    .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMediaAreaClick,
                    ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(neonPink.copy(alpha = 0.25f))
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = "MIX",
                            color = neonPink,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                    MarqueeText(
                        text = state.title.ifEmpty { "MixIt Deck" },
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        maxLines = 1,
                        isVisible = true,
                    )
                }
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    color = lerp(Color.White, neonViolet, 0.38f).copy(alpha = 0.85f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(6.dp))

            // Club Performance Play/Cue Pad
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(listOf(neonViolet, neonPink)),
                    )
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.PlayPause)
                    },
            ) {
                Icon(
                    painter = painterResource(if (isAudible) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp),
                )
            }

            Spacer(Modifier.width(5.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(neonViolet.copy(alpha = 0.18f))
                    .border(1.dp, neonViolet.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .clickable {
                        haptics.click()
                        onAction(PlayerAction.Next)
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}
