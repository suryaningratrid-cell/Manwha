package moe.rukamori.archivetune.home.effects

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import kotlinx.coroutines.isActive
import moe.rukamori.archivetune.LocalAnimationsDisabled
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.HomeBackgroundStyle
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 1:1 Authentic Port of all 9 live moving `Ambient` backgrounds from `henrywizzrd/zyx`:
 * - `src/effects/Ambient.tsx`
 * - `src/effects/scenes.ts` (`makeSnowScene`, `makeSakuraScene`, `makeMeteorScene`,
 *   `makeStarryScene`, `makeAuroraScene`, `makeLeavesScene`, `makeOceanScene`, `makeCoffeeScene`)
 * - `src/effects/shaders.ts` (`SMOKE_FRAG`, `AURORA_FRAG`) & `src/theme/smokeTones.ts`
 * - `src/effects/snowflakes.ts` (`FLAKE_SVGS` 6-fold crystal arms)
 * - `src/effects/leaves.ts` (`LEAF_SVGS` even-odd carved midrib & V-veins)
 * - `src/effects/ocean.ts` (`FISH_BODY_SVG` + wagging `FISH_TAIL_SVG` + shine bubbles)
 * - `src/effects/beans.ts` (`BEAN_SVG` even-odd roasted coffee bean S-crevice)
 */
fun HomeBackgroundStyle.isZyxAmbientStyle(): Boolean =
    when (this) {
        HomeBackgroundStyle.AURORA,
        HomeBackgroundStyle.SAKURA,
        HomeBackgroundStyle.STARRY_METEOR,
        HomeBackgroundStyle.ZYX_STARRY,
        HomeBackgroundStyle.SMOKE_NEBULA,
        HomeBackgroundStyle.OCEAN_RIPPLE,
        HomeBackgroundStyle.AUTUMN_LEAVES,
        HomeBackgroundStyle.ZYX_SNOW,
        HomeBackgroundStyle.ZYX_COFFEE,
        HomeBackgroundStyle.RAIN_NEON,
        -> true
        else -> false
    }

private class ZyxParticleField(count: Int, seed: Int) {
    val x = FloatArray(count)
    val y = FloatArray(count)
    val size = FloatArray(count)
    val speed = FloatArray(count)
    val phase = FloatArray(count)
    val spin = FloatArray(count)

    init {
        val rng = Random(seed)
        for (i in 0 until count) {
            x[i] = rng.nextFloat()
            y[i] = rng.nextFloat()
            size[i] = rng.nextFloat()
            speed[i] = 0.25f + rng.nextFloat() * 0.75f
            phase[i] = rng.nextFloat() * (2f * PI.toFloat())
            spin[i] = (rng.nextFloat() - 0.5f) * 2f
        }
    }
}

private class ZyxGeometryCache {
    val ribbonPath = Path()

    // Exact V-notched cherry blossom petal (`scenes.ts` `makeSakuraScene`)
    val sakuraPetalPath = Path().apply {
        moveTo(0f, -1f)
        lineTo(0.15f, -0.78f)
        cubicTo(0.62f, -0.92f, 0.88f, -0.34f, 0.72f, 0.26f)
        cubicTo(0.54f, 0.74f, 0.18f, 0.96f, 0f, 1f)
        cubicTo(-0.18f, 0.96f, -0.54f, 0.74f, -0.72f, 0.26f)
        cubicTo(-0.88f, -0.34f, -0.62f, -0.92f, -0.15f, -0.78f)
        close()
    }

    // Exact even-odd veined leaf (`leaves.ts` `LEAF_SVGS[0]`)
    val veinedLeafPath = Path().apply {
        fillType = PathFillType.EvenOdd
        // Outer pointed blade + petiole stem
        moveTo(0f, -1f)
        cubicTo(0.56f, -0.62f, 0.65f, 0.18f, 0.05f, 0.80f)
        lineTo(0.05f, 1.05f)
        lineTo(-0.05f, 1.05f)
        lineTo(-0.05f, 0.80f)
        cubicTo(-0.65f, 0.18f, -0.56f, -0.62f, 0f, -1f)
        close()
        // Carved midrib vein
        moveTo(-0.032f, -0.74f)
        lineTo(0.032f, -0.74f)
        lineTo(0.032f, 0.68f)
        lineTo(-0.032f, 0.68f)
        close()
        // Upper V-veins
        moveTo(0.03f, -0.30f)
        lineTo(0.30f, -0.50f)
        lineTo(0.33f, -0.44f)
        lineTo(0.03f, -0.22f)
        close()
        moveTo(-0.03f, -0.30f)
        lineTo(-0.30f, -0.50f)
        lineTo(-0.33f, -0.44f)
        lineTo(-0.03f, -0.22f)
        close()
        // Lower V-veins
        moveTo(0.03f, 0.14f)
        lineTo(0.34f, -0.08f)
        lineTo(0.37f, -0.02f)
        lineTo(0.03f, 0.22f)
        close()
        moveTo(-0.03f, 0.14f)
        lineTo(-0.34f, -0.08f)
        lineTo(-0.37f, -0.02f)
        lineTo(-0.03f, 0.22f)
        close()
    }

    // Exact even-odd roasted coffee bean with S-curved central crease (`beans.ts` `BEAN_SVG`)
    val coffeeBeanPath = Path().apply {
        fillType = PathFillType.EvenOdd
        // Tilted plump oval body
        moveTo(0f, -0.96f)
        cubicTo(0.56f, -0.96f, 0.78f, -0.46f, 0.76f, 0.04f)
        cubicTo(0.74f, 0.56f, 0.48f, 0.96f, -0.02f, 0.96f)
        cubicTo(-0.56f, 0.96f, -0.78f, 0.46f, -0.76f, -0.04f)
        cubicTo(-0.74f, -0.56f, -0.48f, -0.96f, 0f, -0.96f)
        close()
        // S-shaped roast crease cutout
        moveTo(0.08f, -0.82f)
        cubicTo(-0.22f, -0.36f, 0.26f, 0.34f, -0.06f, 0.82f)
        lineTo(-0.18f, 0.78f)
        cubicTo(0.12f, 0.32f, -0.36f, -0.36f, -0.04f, -0.84f)
        close()
    }

    // Exact ZYX aquarium fish body + dorsal/pectoral fin (`ocean.ts` `FISH_BODY_SVG`, facing +X)
    val fishBodyPath = Path().apply {
        // Streamlined body
        moveTo(-0.75f, 0f)
        cubicTo(-0.36f, -0.55f, 0.48f, -0.52f, 0.95f, 0f)
        cubicTo(0.48f, 0.52f, -0.36f, 0.55f, -0.75f, 0f)
        close()
        // Dorsal fin
        moveTo(-0.12f, -0.40f)
        cubicTo(0.05f, -0.72f, 0.30f, -0.66f, 0.34f, -0.36f)
        close()
    }

    // Wagging forked tail (`ocean.ts` `FISH_TAIL_SVG`, pivoted at `(-0.70, 0)`)
    val fishTailPath = Path().apply {
        moveTo(0f, 0f)
        lineTo(-0.52f, -0.44f)
        lineTo(-0.34f, 0f)
        lineTo(-0.52f, 0.44f)
        close()
    }
}

@Composable
fun ZyxAmbientBackground(
    style: HomeBackgroundStyle,
    brightness: Float = 1f,
    isVisible: Boolean = true,
    tintOverride: Color? = null,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    val animationsDisabled = LocalAnimationsDisabled.current
    val themePreset = LocalAppThemePreset.current
    val tint = tintOverride ?: MaterialTheme.colorScheme.primary
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isVisible, animationsDisabled, style) {
        if (!isVisible || animationsDisabled) return@LaunchedEffect
        var startNanos = 0L
        while (isActive) {
            withFrameNanos { now ->
                if (startNanos == 0L) startNanos = now
                elapsedSec = ((now - startNanos) / 1_000_000_000.0).toFloat()
            }
        }
    }

    val particleField = remember(style) { ZyxParticleField(count = 96, seed = style.ordinal * 997 + 42) }
    val geo = remember { ZyxGeometryCache() }
    val timeSec = if (!animationsDisabled) elapsedSec else 3.7f
    val intensity = brightness.coerceIn(0.08f, 1.5f)

    Canvas(modifier = modifier) {
        when (style) {
            HomeBackgroundStyle.AURORA -> drawZyxAurora(timeSec, intensity, tint, particleField, geo.ribbonPath)
            HomeBackgroundStyle.SAKURA -> drawZyxSakura(timeSec, intensity, particleField, geo.sakuraPetalPath)
            HomeBackgroundStyle.STARRY_METEOR -> drawZyxStarryMeteor(timeSec, intensity, tint, particleField)
            HomeBackgroundStyle.ZYX_STARRY -> drawZyxGalacticStarry(timeSec, intensity, tint, particleField)
            HomeBackgroundStyle.SMOKE_NEBULA -> drawZyxSmokeNebula(
                t = timeSec,
                brightness = intensity,
                tint = tint,
                isZyxSmokePreset = themePreset == AppThemePreset.ZYX_SMOKE,
            )
            HomeBackgroundStyle.OCEAN_RIPPLE -> drawZyxOceanAquarium(
                t = timeSec,
                brightness = intensity,
                field = particleField,
                geo = geo,
                isLightOcean = themePreset == AppThemePreset.ZYX_OCEAN,
            )
            HomeBackgroundStyle.AUTUMN_LEAVES -> drawZyxCanopyLeaves(
                t = timeSec,
                brightness = intensity,
                field = particleField,
                leafPath = geo.veinedLeafPath,
                isForestPreset = themePreset == AppThemePreset.ZYX_FOREST || !themePreset.isZyxPopLook,
            )
            HomeBackgroundStyle.ZYX_SNOW -> drawZyxSnowfall(
                t = timeSec,
                brightness = intensity,
                field = particleField,
                isLightSnow = themePreset == AppThemePreset.ZYX_SNOW,
            )
            HomeBackgroundStyle.ZYX_COFFEE -> drawZyxCoffeeBeans(
                t = timeSec,
                brightness = intensity,
                field = particleField,
                beanPath = geo.coffeeBeanPath,
                ribbonPath = geo.ribbonPath,
            )
            HomeBackgroundStyle.RAIN_NEON -> drawZyxRainNeon(timeSec, intensity, tint, particleField)
            else -> Unit
        }
    }
}

// ============================================================================================
// 1. ZYX AURORA (`AURORA_FRAG` + `makeAuroraScene`: 130 stars + vertical ray curtains)
// ============================================================================================
private fun DrawScope.drawZyxAurora(
    t: Float,
    brightness: Float,
    tint: Color,
    stars: ZyxParticleField,
    ribbonPath: Path,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFF0A2438).copy(alpha = (0.50f * brightness).coerceIn(0f, 0.88f)),
            0.55f to Color(0xFF061522).copy(alpha = (0.24f * brightness).coerceIn(0f, 0.65f)),
            1.0f to Color.Transparent,
        ),
    )

    // Upper-sky twinkling stars (`makeAuroraScene`)
    for (i in 0 until 72) {
        val idx = i % stars.x.size
        val sx = stars.x[idx] * w
        val sy = stars.y[idx] * h * 0.72f
        val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin(t * (0.7f + stars.speed[idx] * 2.1f) + stars.phase[idx]))
        val alpha = (twinkle * 0.62f * brightness).coerceIn(0f, 0.95f)
        val r = 0.8f + stars.size[idx] * 1.9f
        drawCircle(
            color = if (i % 3 == 0) Color(0xFFC8F7EE).copy(alpha = alpha) else Color.White.copy(alpha = alpha),
            radius = r,
            center = Offset(sx, sy),
        )
    }

    // Exact `AURORA_FRAG` palette: emerald `vec3(0.14,0.92,0.66)`, cyan `vec3(0.16,0.83,0.86)`, violet `vec3(0.64,0.28,0.92)`
    val auroraColors = listOf(
        Color(0xFF24EBAA),
        lerp(Color(0xFF29D4DC), tint, 0.25f),
        Color(0xFFA347EB),
    )

    for (band in 0 until 3) {
        val baseY = h * (0.13f + band * 0.11f)
        val bandHeight = h * (0.29f - band * 0.03f)
        val speed = 0.38f + band * 0.16f
        val color = auroraColors[band]

        ribbonPath.reset()
        val segments = 32
        val dx = w / segments
        ribbonPath.moveTo(0f, baseY + bandHeight)
        for (s in 0..segments) {
            val x = s * dx
            val wave1 = sin(s * 0.28f + t * speed + band * 1.5f) * (h * 0.052f)
            val wave2 = cos(s * 0.16f - t * speed * 0.70f) * (h * 0.028f)
            ribbonPath.lineTo(x, baseY + wave1 + wave2)
        }
        ribbonPath.lineTo(w, baseY + bandHeight)
        ribbonPath.close()

        drawPath(
            path = ribbonPath,
            brush = Brush.verticalGradient(
                0.0f to color.copy(alpha = (0.44f * brightness).coerceIn(0f, 0.88f)),
                0.50f to color.copy(alpha = (0.19f * brightness).coerceIn(0f, 0.65f)),
                1.0f to Color.Transparent,
                startY = baseY - h * 0.06f,
                endY = baseY + bandHeight,
            ),
        )
    }

    // Vertical geomagnetic curtain striations (`rays = fbm(vec2(p.x * 5.5, t * 0.35))`)
    for (r in 0 until 12) {
        val rx = w * ((0.05f + r * 0.085f + sin(t * 0.21f + r) * 0.028f).coerceIn(0f, 1f))
        val topY = h * (0.06f + 0.05f * sin(t * 0.45f + r * 0.9f))
        val botY = topY + h * (0.24f + (r % 3) * 0.06f)
        val rayAlpha = ((0.10f + 0.08f * sin(t * 0.82f + r * 1.3f)) * brightness).coerceIn(0f, 0.38f)
        drawLine(
            brush = Brush.verticalGradient(
                0f to Color.Transparent,
                0.35f to Color(0xFF5CF2B0).copy(alpha = rayAlpha),
                1f to Color.Transparent,
                startY = topY,
                endY = botY,
            ),
            start = Offset(rx, topY),
            end = Offset(rx, botY),
            strokeWidth = w * 0.032f,
            cap = StrokeCap.Round,
        )
    }
}

// ============================================================================================
// 2. ZYX SAKURA (`makeSakuraScene`: V-notched cherry blossom petals + 3D flutter)
// ============================================================================================
private val ZyxSakuraColors = arrayOf(
    Color(0xFFFFB7CE),
    Color(0xFFFFC6D8),
    Color(0xFFFFA3C0),
    Color(0xFFFFD8E4),
    Color(0xFFF598B8),
)

private fun DrawScope.drawZyxSakura(
    t: Float,
    brightness: Float,
    field: ZyxParticleField,
    petalPath: Path,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(
        brush = Brush.radialGradient(
            0f to Color(0xFFFFB7CE).copy(alpha = (0.26f * brightness).coerceIn(0f, 0.68f)),
            0.65f to Color(0xFFF598B8).copy(alpha = (0.10f * brightness).coerceIn(0f, 0.45f)),
            1f to Color.Transparent,
            center = Offset(w * 0.78f, h * 0.12f),
            radius = w * 0.95f,
        ),
    )

    for (i in 0 until 52) {
        val fall = (field.y[i] + t * (0.045f + field.speed[i] * 0.055f)) % 1.16f - 0.08f
        val drift = (field.x[i] + t * 0.024f + sin(t * 1.25f + field.phase[i]) * 0.046f + 10f) % 1.10f - 0.05f
        val px = drift * w
        val py = fall * h
        val scale = 6.8f + field.size[i] * 9.5f
        val rotDeg = (t * 38f * field.spin[i] + field.phase[i] * 57.3f) % 360f
        val tilt = 0.40f + 0.60f * absCos(t * 1.5f + field.phase[i])
        val c = ZyxSakuraColors[i % ZyxSakuraColors.size]
            .copy(alpha = ((0.52f + field.size[i] * 0.34f) * brightness).coerceIn(0f, 0.92f))

        withTransform({
            translate(left = px, top = py)
            rotate(degrees = rotDeg, pivot = Offset.Zero)
            scale(scaleX = scale, scaleY = scale * tilt, pivot = Offset.Zero)
        }) {
            drawPath(path = petalPath, color = c)
        }
    }
}

// ============================================================================================
// 3. ZYX METEOR (`makeMeteorScene`: 96 twinkling cosmic stars + diagonal shooting meteors)
// ============================================================================================
private val ZyxStarColors = arrayOf(
    Color(0xFFFFFFFF),
    Color(0xFFDCE6FF),
    Color(0xFFFFD9EC),
    Color(0xFFC8DCFF),
)

private fun DrawScope.drawZyxStarryMeteor(
    t: Float,
    brightness: Float,
    tint: Color,
    field: ZyxParticleField,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawCircle(
        brush = Brush.radialGradient(
            0f to lerp(Color(0xFF283878), tint, 0.32f).copy(alpha = (0.34f * brightness).coerceIn(0f, 0.78f)),
            0.65f to Color(0xFF0E1638).copy(alpha = (0.14f * brightness).coerceIn(0f, 0.45f)),
            1f to Color.Transparent,
            center = Offset(w * 0.30f, h * 0.22f),
            radius = w * 0.95f,
        ),
        radius = w * 0.95f,
        center = Offset(w * 0.30f, h * 0.22f),
    )

    for (i in field.x.indices) {
        val sx = field.x[i] * w
        val sy = field.y[i] * h * 0.92f
        val twinkle = 0.25f + 0.75f * (0.5f + 0.5f * sin(t * (0.8f + field.speed[i] * 2.4f) + field.phase[i]))
        val alpha = (twinkle * 0.72f * brightness).coerceIn(0f, 0.96f)
        val r = 0.9f + field.size[i] * 2.1f
        val c = ZyxStarColors[i % ZyxStarColors.size]
        drawCircle(color = c.copy(alpha = alpha), radius = r, center = Offset(sx, sy))
        if (field.size[i] > 0.76f) {
            val flare = r * (2.6f + twinkle * 1.8f)
            val fc = c.copy(alpha = (alpha * 0.55f).coerceIn(0f, 0.80f))
            drawLine(fc, Offset(sx - flare, sy), Offset(sx + flare, sy), strokeWidth = 1.0f)
            drawLine(fc, Offset(sx, sy - flare), Offset(sx, sy + flare), strokeWidth = 1.0f)
        }
    }

    // Staggered diagonal meteors (`makeMeteorScene`: angle ~26°..38°, glowing head + `#8CAEFF` tail)
    for (m in 0 until 4) {
        val cycle = 3.8f + m * 1.45f
        val local = (t + m * 1.75f) % cycle
        if (local < 1.15f) {
            val p = local / 1.15f
            val headX = w * (0.12f + m * 0.16f) + p * w * 0.64f
            val headY = h * (0.04f + m * 0.09f) + p * h * 0.42f
            val tailX = headX - w * 0.19f
            val tailY = headY - h * 0.125f
            val fade = sin(p * PI.toFloat()).coerceIn(0f, 1f)
            drawLine(
                brush = Brush.linearGradient(
                    0f to Color.White.copy(alpha = (0.95f * fade * brightness).coerceIn(0f, 1f)),
                    0.35f to Color(0xFF8CAEFF).copy(alpha = (0.58f * fade * brightness).coerceIn(0f, 1f)),
                    1f to Color.Transparent,
                    start = Offset(headX, headY),
                    end = Offset(tailX, tailY),
                ),
                start = Offset(headX, headY),
                end = Offset(tailX, tailY),
                strokeWidth = 2.6f,
                cap = StrokeCap.Round,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    0f to Color.White.copy(alpha = (0.95f * fade * brightness).coerceIn(0f, 1f)),
                    1f to Color.Transparent,
                    center = Offset(headX, headY),
                    radius = 7.5f,
                ),
                radius = 7.5f,
                center = Offset(headX, headY),
            )
        }
    }
}

// ============================================================================================
// 4. ZYX STARRY (`makeStarryScene`: -28° Milky Way nebula band + 2-layer parallax stars)
// ============================================================================================
private val ZyxGalacticStarColors = arrayOf(
    Color(0xFFFFFFFF),
    Color(0xFFDFE8FF),
    Color(0xFFFFD9EC),
    Color(0xFFC8DCFF),
    Color(0xFFFFE6C4),
)

private fun DrawScope.drawZyxGalacticStarry(
    t: Float,
    brightness: Float,
    tint: Color,
    field: ZyxParticleField,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    // Diagonal Milky Way nebula band rotated -28° (`makeStarryScene`)
    withTransform({
        rotate(degrees = -28f, pivot = Offset(w * 0.5f, h * 0.45f))
    }) {
        drawOval(
            brush = Brush.radialGradient(
                0.0f to lerp(Color(0xFF9B8CFF), tint, 0.24f).copy(alpha = (0.25f * brightness).coerceIn(0f, 0.65f)),
                0.55f to Color(0xFFD2A5F5).copy(alpha = (0.12f * brightness).coerceIn(0f, 0.42f)),
                1.0f to Color.Transparent,
                center = Offset(w * 0.50f, h * 0.42f),
                radius = w * 0.88f,
            ),
            topLeft = Offset(-w * 0.35f, h * 0.18f),
            size = Size(w * 1.7f, h * 0.48f),
        )
        drawOval(
            brush = Brush.radialGradient(
                0.0f to Color(0xFF6EAFFF).copy(alpha = (0.18f * brightness).coerceIn(0f, 0.52f)),
                1.0f to Color.Transparent,
                center = Offset(w * 0.66f, h * 0.48f),
                radius = w * 0.56f,
            ),
            topLeft = Offset(w * 0.10f, h * 0.26f),
            size = Size(w * 1.12f, h * 0.36f),
        )
    }

    // 2-layer parallax drifting stars with 4-point diffraction cross spikes on bright stars
    for (i in field.x.indices) {
        val nearLayer = i >= 60
        val vx = if (nearLayer) 0.011f else 0.0048f
        val vy = if (nearLayer) 0.0044f else 0.0019f
        val sx = ((field.x[i] + t * vx) % 1.04f - 0.02f) * w
        val sy = ((field.y[i] + t * vy) % 1.04f - 0.02f) * h
        val tw = 0.5f + 0.5f * sin(t * (0.7f + field.speed[i] * 1.9f) + field.phase[i])
        val alpha = ((0.30f + 0.70f * tw) * (if (nearLayer) 0.85f else 0.58f) * brightness).coerceIn(0f, 0.98f)
        val r = (if (nearLayer) 1.5f else 0.85f) + field.size[i] * (if (nearLayer) 1.8f else 1.1f)
        val col = ZyxGalacticStarColors[i % ZyxGalacticStarColors.size]

        if (nearLayer && field.size[i] > 0.62f) {
            drawCircle(
                brush = Brush.radialGradient(
                    0f to col.copy(alpha = (alpha * 0.42f).coerceIn(0f, 0.75f)),
                    1f to Color.Transparent,
                    center = Offset(sx, sy),
                    radius = r * 4.2f,
                ),
                radius = r * 4.2f,
                center = Offset(sx, sy),
            )
            val spike = r * (3.2f + tw * 1.6f)
            val sc = col.copy(alpha = (alpha * 0.55f).coerceIn(0f, 0.82f))
            drawLine(sc, Offset(sx - spike, sy), Offset(sx + spike, sy), strokeWidth = 0.9f)
            drawLine(sc, Offset(sx, sy - spike), Offset(sx, sy + spike), strokeWidth = 0.9f)
        }
        drawCircle(color = col.copy(alpha = alpha), radius = r, center = Offset(sx, sy))
    }
}

// ============================================================================================
// 5. ZYX SMOKE (`SMOKE_FRAG` + `smokeTones.ts`: swirling espresso-amber / cover-toned plumes)
// ============================================================================================
private fun DrawScope.drawZyxSmokeNebula(
    t: Float,
    brightness: Float,
    tint: Color,
    isZyxSmokePreset: Boolean,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    // Exact `smokeTones.ts` default espresso-amber (`mid #98501F`, `high #F6BE78`) or cover-adapted tones
    val smokeMid = if (isZyxSmokePreset) Color(0xFF98501F) else lerp(tint, Color(0xFF98501F), 0.35f)
    val smokeHigh = if (isZyxSmokePreset) Color(0xFFF6BE78) else lerp(tint, Color(0xFFF6BE78), 0.42f)
    val smokeRose = if (isZyxSmokePreset) Color(0xFFC96846) else lerp(tint, Color(0xFFD8B4FE), 0.45f)

    for (i in 0 until 9) {
        val fi = i.toFloat()
        val cx = w * (0.50f + 0.38f * sin(t * (0.14f + fi * 0.024f) + fi * 1.22f))
        val cy = h * (0.48f - 0.34f * sin(t * (0.11f + fi * 0.019f) + fi * 0.86f))
        val radius = w * (0.44f + (i % 3) * 0.17f)
        val c = when (i % 3) {
            0 -> smokeMid
            1 -> smokeHigh
            else -> smokeRose
        }
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to c.copy(alpha = (0.28f * brightness).coerceIn(0f, 0.68f)),
                0.52f to c.copy(alpha = (0.12f * brightness).coerceIn(0f, 0.44f)),
                1.0f to Color.Transparent,
                center = Offset(cx, cy),
                radius = radius,
            ),
            radius = radius,
            center = Offset(cx, cy),
        )
    }
}

// ============================================================================================
// 6. ZYX OCEAN (`makeOceanScene` + `ocean.ts`: sunbeams, wagging fish & specular shine bubbles)
// ============================================================================================
private val ZyxFishColors = arrayOf(
    Color(0xFFFF8A4C),
    Color(0xFFFFA94D),
    Color(0xFF3FA7E8),
    Color(0xFFF26B8A),
    Color(0xFF5CC8B8),
    Color(0xFFFFD166),
)

private fun DrawScope.drawZyxOceanAquarium(
    t: Float,
    brightness: Float,
    field: ZyxParticleField,
    geo: ZyxGeometryCache,
    isLightOcean: Boolean,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val waterTint = if (isLightOcean) Color(0xFF2878C8) else Color(0xFF38BDF8)

    // Top surface sunlight shafts (`makeOceanScene`)
    for (ray in 0 until 4) {
        val rx = w * (0.18f + ray * 0.22f + sin(t * 0.25f + ray) * 0.04f)
        drawLine(
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = ((if (isLightOcean) 0.34f else 0.16f) * brightness).coerceIn(0f, 0.55f)),
                0.75f to waterTint.copy(alpha = (0.06f * brightness).coerceIn(0f, 0.25f)),
                1f to Color.Transparent,
                startY = 0f,
                endY = h * 0.72f,
            ),
            start = Offset(rx, -20f),
            end = Offset(rx + w * 0.12f, h * 0.72f),
            strokeWidth = w * 0.085f,
            cap = StrokeCap.Round,
        )
    }

    // 10 swimming fish (`ocean.ts`: streamlined body + wagging forked tail + eye)
    for (f in 0 until 10) {
        val dir = if (f % 2 == 0) 1f else -1f
        val speed = 0.032f + (f % 4) * 0.011f
        val rawX = ((field.x[f] + t * speed) % 1.28f) - 0.14f
        val fx = (if (dir > 0f) rawX else (1f - rawX)) * w
        val fy = (0.12f + (field.y[f] * 0.74f) + sin(t * 1.4f + field.phase[f]) * 0.026f) * h
        val fishScale = 12f + field.size[f] * 11f
        val wagDeg = sin(t * (5.5f + (f % 3) * 1.4f) + field.phase[f]) * 20f
        val fishAlpha = ((if (isLightOcean) 0.72f else 0.62f) * brightness).coerceIn(0f, 0.90f)
        val fishColor = ZyxFishColors[f % ZyxFishColors.size].copy(alpha = fishAlpha)

        withTransform({
            translate(left = fx, top = fy)
            scale(scaleX = dir * fishScale, scaleY = fishScale, pivot = Offset.Zero)
        }) {
            // Wagging tail pivoted at `(-0.70, 0)`
            withTransform({
                translate(left = -0.70f, top = 0f)
                rotate(degrees = wagDeg, pivot = Offset.Zero)
            }) {
                drawPath(path = geo.fishTailPath, color = fishColor.copy(alpha = fishAlpha * 0.88f))
            }
            drawPath(path = geo.fishBodyPath, color = fishColor)
            // Eye sclera + pupil
            drawCircle(
                color = Color.White.copy(alpha = fishAlpha),
                radius = 0.11f,
                center = Offset(0.52f, -0.08f),
            )
            drawCircle(
                color = Color(0xFF0C2540).copy(alpha = fishAlpha),
                radius = 0.055f,
                center = Offset(0.55f, -0.08f),
            )
        }
    }

    // 36 rising bubbles with rim stroke + top-left specular shine (`makeOceanScene`)
    val rimBase = if (isLightOcean) Color(0xFF2878C8) else Color(0xFF7DD3FC)
    for (i in 12 until 48) {
        val rise = 1.08f - ((field.y[i] + t * (0.045f + field.speed[i] * 0.065f)) % 1.16f)
        val bx = ((field.x[i] + sin(t * 1.6f + field.phase[i]) * 0.022f).coerceIn(0f, 1f)) * w
        val by = rise * h
        val r = 3.0f + field.size[i] * 7.5f
        val bAlpha = ((0.28f + field.size[i] * 0.26f) * brightness).coerceIn(0f, 0.78f)
        drawCircle(
            color = rimBase.copy(alpha = bAlpha),
            radius = r,
            center = Offset(bx, by),
            style = Stroke(width = 1.25f),
        )
        drawCircle(
            color = Color.White.copy(alpha = (bAlpha * 1.15f).coerceIn(0f, 0.92f)),
            radius = r * 0.26f,
            center = Offset(bx - r * 0.32f, by - r * 0.32f),
        )
    }
}

// ============================================================================================
// 7. ZYX LEAVES (`makeLeavesScene` + `leaves.ts`: even-odd veined canopy leaves)
// ============================================================================================
private val ZyxCanopyLeafColors = arrayOf(
    Color(0xFF74C657),
    Color(0xFF5BAE48),
    Color(0xFF8FD968),
    Color(0xFF4A963C),
    Color(0xFFA6DE6E),
)

private val ZyxAutumnLeafColors = arrayOf(
    Color(0xFFFFB74D),
    Color(0xFFE65100),
    Color(0xFFFFD54F),
    Color(0xFFF57C00),
)

private fun DrawScope.drawZyxCanopyLeaves(
    t: Float,
    brightness: Float,
    field: ZyxParticleField,
    leafPath: Path,
    isForestPreset: Boolean,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val palette = if (isForestPreset) ZyxCanopyLeafColors else ZyxAutumnLeafColors
    drawRect(
        brush = Brush.radialGradient(
            0f to palette[0].copy(alpha = (0.20f * brightness).coerceIn(0f, 0.62f)),
            1f to Color.Transparent,
            center = Offset(w * 0.24f, h * 0.14f),
            radius = w * 0.90f,
        ),
    )

    for (i in 0 until 38) {
        val fall = (field.y[i] + t * (0.038f + field.speed[i] * 0.048f)) % 1.16f - 0.08f
        val sway = (field.x[i] + t * 0.016f + sin(t * 0.95f + field.phase[i]) * 0.058f + 10f) % 1.10f - 0.05f
        val lx = sway * w
        val ly = fall * h
        val scale = 8.5f + field.size[i] * 10.5f
        val tilt = 0.45f + 0.55f * absCos(t * 1.15f + field.phase[i])
        val c = palette[i % palette.size]
            .copy(alpha = ((0.46f + field.size[i] * 0.34f) * brightness).coerceIn(0f, 0.90f))

        withTransform({
            translate(left = lx, top = ly)
            rotate(degrees = (t * 32f * field.spin[i] + field.phase[i] * 57f) % 360f, pivot = Offset.Zero)
            scale(scaleX = scale * tilt, scaleY = scale, pivot = Offset.Zero)
        }) {
            drawPath(path = leafPath, color = c)
        }
    }
}

// ============================================================================================
// 8. ZYX SNOW (`makeSnowScene` + `snowflakes.ts` `FLAKE_SVGS`: 6-arm crystalline snowflakes)
// ============================================================================================
private fun DrawScope.drawZyxSnowfall(
    t: Float,
    brightness: Float,
    field: ZyxParticleField,
    isLightSnow: Boolean,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val crystalTint = if (isLightSnow) Color(0xFF5E84AD) else Color(0xFFE2EEFF)
    val glowTint = if (isLightSnow) Color(0xFF8BB4DC) else Color(0xFF93C5FD)

    drawRect(
        brush = Brush.verticalGradient(
            0f to glowTint.copy(alpha = (0.20f * brightness).coerceIn(0f, 0.55f)),
            0.65f to Color.Transparent,
        ),
    )

    // Soft distant snow bokeh (`blur` flakes in `makeSnowScene`)
    for (b in 60 until 88) {
        val fall = (field.y[b] + t * (0.025f + field.speed[b] * 0.032f)) % 1.12f - 0.06f
        val sx = ((field.x[b] + sin(t * 0.7f + field.phase[b]) * 0.03f + 5f) % 1.04f - 0.02f) * w
        val sy = fall * h
        val r = 4.5f + field.size[b] * 7.5f
        drawCircle(
            brush = Brush.radialGradient(
                0f to crystalTint.copy(alpha = (0.28f * brightness).coerceIn(0f, 0.65f)),
                1f to Color.Transparent,
                center = Offset(sx, sy),
                radius = r,
            ),
            radius = r,
            center = Offset(sx, sy),
        )
    }

    // Crisp 6-arm dendritic snowflakes (`snowflakes.ts` `sixfold` arms + V-branches)
    for (i in 0 until 44) {
        val fall = (field.y[i] + t * (0.036f + field.speed[i] * 0.048f)) % 1.16f - 0.08f
        val sx = ((field.x[i] + sin(t * 0.85f + field.phase[i]) * 0.042f + 10f) % 1.08f - 0.04f) * w
        val sy = fall * h
        val r = 6.5f + field.size[i] * 10.5f
        val rotDeg = (t * 24f * field.spin[i] + field.phase[i] * 57.3f) % 360f
        val alpha = ((0.44f + field.size[i] * 0.38f) * brightness).coerceIn(0f, 0.92f)
        val col = crystalTint.copy(alpha = alpha)
        val strokeW = (r * 0.11f).coerceAtLeast(1.1f)

        withTransform({
            translate(left = sx, top = sy)
            rotate(degrees = rotDeg, pivot = Offset.Zero)
        }) {
            for (arm in 0 until 6) {
                withTransform({
                    rotate(degrees = arm * 60f, pivot = Offset.Zero)
                }) {
                    drawLine(col, Offset.Zero, Offset(0f, -r), strokeWidth = strokeW, cap = StrokeCap.Round)
                    // Outer V-branch (`(-0.62, ±0.22)` in `snowflakes.ts`)
                    drawLine(
                        col,
                        Offset(0f, -r * 0.58f),
                        Offset(-r * 0.24f, -r * 0.78f),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        col,
                        Offset(0f, -r * 0.58f),
                        Offset(r * 0.24f, -r * 0.78f),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round,
                    )
                    if (i % 2 == 0) {
                        // Inner crystal ring / second branch (`FLAKE_SVGS[1..2]`)
                        drawLine(
                            col,
                            Offset(0f, -r * 0.32f),
                            Offset(-r * 0.16f, -r * 0.46f),
                            strokeWidth = strokeW * 0.75f,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            col,
                            Offset(0f, -r * 0.32f),
                            Offset(r * 0.16f, -r * 0.46f),
                            strokeWidth = strokeW * 0.75f,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================================
// 9. ZYX COFFEE LATTE (`makeCoffeeScene` + `beans.ts`: rising steam + S-crevice coffee beans)
// ============================================================================================
private val ZyxCoffeeBeanColors = arrayOf(
    Color(0xFF6E4124),
    Color(0xFF85512F),
    Color(0xFF56311A),
    Color(0xFF9A6340),
)

private fun DrawScope.drawZyxCoffeeBeans(
    t: Float,
    brightness: Float,
    field: ZyxParticleField,
    beanPath: Path,
    ribbonPath: Path,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    // Soft warm crema glow + rising espresso steam wisps (`makeCoffeeScene`)
    for (s in 0 until 5) {
        val baseX = w * (0.16f + s * 0.17f)
        ribbonPath.reset()
        val steps = 20
        for (k in 0..steps) {
            val frac = k / steps.toFloat()
            val y = h * (1.02f - frac * 0.78f)
            val x = baseX + sin(frac * 4.5f - t * (0.75f + s * 0.12f) + s) * (w * 0.045f)
            if (k == 0) ribbonPath.moveTo(x, y) else ribbonPath.lineTo(x, y)
        }
        drawPath(
            path = ribbonPath,
            brush = Brush.verticalGradient(
                0.0f to Color.Transparent,
                0.45f to Color(0xFFB68A60).copy(alpha = (0.16f * brightness).coerceIn(0f, 0.40f)),
                1.0f to Color.Transparent,
                startY = h * 0.24f,
                endY = h,
            ),
            style = Stroke(width = w * 0.075f, cap = StrokeCap.Round),
        )
    }

    // Drifting roasted coffee beans with even-odd S-curved central crease (`BEAN_SVG`)
    for (i in 0 until 28) {
        val fall = (field.y[i] + t * (0.026f + field.speed[i] * 0.034f)) % 1.18f - 0.09f
        val sway = (field.x[i] + sin(t * 0.72f + field.phase[i]) * 0.042f + 10f) % 1.08f - 0.04f
        val bx = sway * w
        val by = fall * h
        val scale = 7.8f + field.size[i] * 8.2f
        val rotDeg = (t * 22f * field.spin[i] + field.phase[i] * 57.3f) % 360f
        val c = ZyxCoffeeBeanColors[i % ZyxCoffeeBeanColors.size]
            .copy(alpha = ((0.38f + field.size[i] * 0.30f) * brightness).coerceIn(0f, 0.84f))

        withTransform({
            translate(left = bx, top = by)
            rotate(degrees = rotDeg, pivot = Offset.Zero)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            drawPath(path = beanPath, color = c)
        }
    }
}

// ============================================================================================
// 10. RAIN NEON (Retained Noctyra bonus style)
// ============================================================================================
private fun DrawScope.drawZyxRainNeon(
    t: Float,
    brightness: Float,
    tint: Color,
    field: ZyxParticleField,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val neonCyan = Color(0xFF00E5FF)
    val neonMagenta = lerp(Color(0xFFFF2A85), tint, 0.35f)

    for (b in 0 until 8) {
        val bx = field.x[b] * w
        val by = (0.18f + field.y[b] * 0.55f) * h
        val c = if (b % 2 == 0) neonCyan else neonMagenta
        drawCircle(
            brush = Brush.radialGradient(
                0f to c.copy(alpha = (0.22f * brightness).coerceIn(0f, 0.62f)),
                1f to Color.Transparent,
                center = Offset(bx, by),
                radius = w * 0.30f,
            ),
            radius = w * 0.30f,
            center = Offset(bx, by),
        )
    }

    for (i in field.x.indices) {
        val fall = (field.y[i] + t * (0.55f + field.speed[i] * 3.8f)) % 1.15f - 0.1f
        val rx = ((field.x[i] - fall * 0.08f) + 2f) % 1f * w
        val ry = fall * h
        val len = 18f + field.size[i] * 28f
        val streakColor = if (i % 3 == 0) neonCyan else Color(0xFFB3E5FC)
        drawLine(
            color = streakColor.copy(alpha = ((0.22f + field.size[i] * 0.24f) * brightness).coerceIn(0f, 0.72f)),
            start = Offset(rx, ry),
            end = Offset(rx - len * 0.14f, ry + len),
            strokeWidth = 1.5f,
            cap = StrokeCap.Round,
        )
    }
}

private fun absCos(rad: Float): Float {
    val v = cos(rad)
    return if (v < 0f) -v else v
}
