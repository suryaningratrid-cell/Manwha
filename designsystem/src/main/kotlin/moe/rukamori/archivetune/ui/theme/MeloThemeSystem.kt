// Noctyra Music (2026) — 1:1 Authentic Melo Visual & Glass System
// Ported from `aarush-io/melo` (GPL-3.0):
// - in.melo.ui.theme.MeloColors
// - in.melo.ui.theme.MeloLayout
// - in.melo.ui.theme.MeloMotion
// - in.melo.ui.glass.MeloGlass / MeloControls / PressBounce
// - in.melo.presentation.components.MeloHomeStyle

package moe.rukamori.archivetune.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ---------------------------------------------------------------------------
// 1. Named Semantic Roles (`in.melo.ui.theme.MeloColors`)
// ---------------------------------------------------------------------------

val ColorScheme.meloLabel: Color get() = onSurface
val ColorScheme.meloSecondaryLabel: Color get() = onSurfaceVariant
val ColorScheme.meloTertiaryLabel: Color get() = onSurface.copy(alpha = 0.32f)
val ColorScheme.meloSeparator: Color get() = outlineVariant
val ColorScheme.meloControlFill: Color get() = onSurface.copy(alpha = 0.10f)
val ColorScheme.meloSelectedFill: Color get() = onSurface.copy(alpha = 0.18f)
val ColorScheme.meloPressedFill: Color get() = onSurface.copy(alpha = 0.08f)
val ColorScheme.meloGroupedBackground: Color get() = surfaceContainerLowest
val ColorScheme.meloGroupedSurface: Color get() = surfaceContainer
val ColorScheme.meloArtworkOutline: Color get() = onSurface.copy(alpha = 0.12f)

// ---------------------------------------------------------------------------
// 2. Melo Layout Grid & Corner Ladder (`in.melo.ui.theme.MeloLayout`)
// ---------------------------------------------------------------------------

object MeloLayout {
    val Space1 = 4.dp
    val Space2 = 8.dp
    val Space3 = 12.dp
    val Space4 = 16.dp
    val Space5 = 20.dp
    val Space6 = 24.dp
    val Space8 = 32.dp
    val Space12 = 48.dp

    val PageGutter = Space4
    val BarGutter = PageGutter
    val ItemGap = Space2
    val SectionGap = Space8
    val HeaderGap = Space2
    val LargeTitleTop = Space2

    val CornerTiny = 4.dp
    val CornerSmall = 6.dp
    val CornerArtwork = 8.dp
    val CornerControl = 10.dp
    val CornerCard = 12.dp
    val CornerRow = 14.dp
    val CornerTile = 16.dp
    val CornerGroup = 18.dp
    val CornerPanel = 20.dp
    val CornerDock = 22.dp
    val CornerPopup = 24.dp
    val CornerMenu = 26.dp
    val CornerSheet = 28.dp
    val FloatingNavCorner = 32.dp

    val SmallArtworkShape = RoundedCornerShape(CornerSmall)
    val ArtworkShape = RoundedCornerShape(CornerArtwork)
    val CardShape = RoundedCornerShape(CornerCard)
    val GroupShape = RoundedCornerShape(CornerGroup)
    val PanelShape = RoundedCornerShape(CornerPanel)
    val SheetShape = RoundedCornerShape(topStart = CornerSheet, topEnd = CornerSheet)
    val PillShape = RoundedCornerShape(percent = 50)
    val ArtistShape = CircleShape

    val ButtonLarge = 56.dp
    val ButtonMedium = 48.dp
    val ControlSize = 48.dp
    val ControlVisual = 40.dp

    val ArtTiny = 40.dp
    val ArtCompact = 48.dp
    val ArtList = 56.dp
    val ArtHero = 64.dp

    val RowMinHeight = 72.dp
    val RowArtGap = Space3
    val RowDividerInset = PageGutter + ArtList + RowArtGap

    val ShelfCardWidth = 150.dp
    val GridCardMinWidth = 140.dp
    val FloatingBarMaxWidth = 440.dp
    val Hairline = 0.5.dp
}

// ---------------------------------------------------------------------------
// 3. Melo Motion Physics (`in.melo.ui.theme.MeloMotion`)
// ---------------------------------------------------------------------------

object MeloMotion {
    fun <T> press() = spring<T>(dampingRatio = 0.8f, stiffness = 650f)
    fun <T> pillLift() = spring<T>(dampingRatio = 0.58f, stiffness = 520f)
    fun <T> pillTravel() = spring<T>(dampingRatio = 0.76f, stiffness = 380f)
    fun <T> gentle() = spring<T>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
}

// ---------------------------------------------------------------------------
// 4. Melo Surface Material, Tint Wash & Scrubber Style (`in.melo.ui.glass`)
// ---------------------------------------------------------------------------

enum class MeloGlassTintChoice(val key: String, val label: String, val swatchArgb: Long?) {
    SONG("song", "Song Art", null),
    WHITE("white", "Pure White", 0xFFFFFFFF),
    BLACK("black", "Pure Black", 0xFF000000),
    BLUE("blue", "Cobalt Blue", 0xFF3D7BFF),
    PURPLE("purple", "Amethyst", 0xFF9B5CFF),
    PINK("pink", "Rose Pink", 0xFFFF4F9A),
    ORANGE("orange", "Solar Orange", 0xFFFF8A3D),
    GREEN("green", "Emerald", 0xFF34C77B),
    ;

    fun resolveColor(nowPlayingColor: Color?): Color? =
        if (swatchArgb == null) nowPlayingColor else Color(swatchArgb)

    companion object {
        fun of(key: String?): MeloGlassTintChoice =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) }
                ?: SONG
    }
}

enum class MeloScrubberVisualStyle(val key: String, val label: String) {
    PLAIN("plain", "Plain iOS"),
    GLOW("glow", "Cover Glow"),
    WAVE("wave", "Living Wave"),
    ;

    companion object {
        fun of(key: String?): MeloScrubberVisualStyle =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) }
                ?: GLOW
    }
}

@Immutable
data class MeloThemeRuntimeConfig(
    val surfaceStyleKey: String = "GLASS", // GLASS, FROST, SOLID
    val glassTint: MeloGlassTintChoice = MeloGlassTintChoice.SONG,
    val scrubberStyle: MeloScrubberVisualStyle = MeloScrubberVisualStyle.GLOW,
    val dotMatrixHeaders: Boolean = true,
    val nowPlayingAccent: Color? = null,
)

val LocalMeloRuntimeConfig = staticCompositionLocalOf { MeloThemeRuntimeConfig() }

/**
 * Resolves the authentic Melo surface fill + directional specular glass rim
 * (`in.melo.ui.glass.MeloGlass`).
 */
@Composable
@ReadOnlyComposable
fun resolveMeloGlassFill(
    config: MeloThemeRuntimeConfig = LocalMeloRuntimeConfig.current,
    baseSurface: Color = MaterialTheme.colorScheme.surfaceContainer,
): Color {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val style = config.surfaceStyleKey.uppercase()
    val tint = config.glassTint.resolveColor(config.nowPlayingAccent)
    return when (style) {
        "SOLID" -> {
            if (tint != null && config.glassTint != MeloGlassTintChoice.WHITE && config.glassTint != MeloGlassTintChoice.BLACK) {
                tint.copy(alpha = if (isDark) 0.14f else 0.10f).compositeOver(baseSurface)
            } else {
                baseSurface
            }
        }
        "FROST" -> {
            val frostBase = if (isDark) Color(0xFF161619).copy(alpha = 0.84f) else Color(0xFFF5F5FA).copy(alpha = 0.88f)
            if (tint != null) tint.copy(alpha = if (isDark) 0.18f else 0.12f).compositeOver(frostBase) else frostBase
        }
        else -> {
            val glassBase = if (isDark) Color(0xFF1C1C1E).copy(alpha = 0.72f) else Color(0xFFFFFFFF).copy(alpha = 0.76f)
            if (tint != null) tint.copy(alpha = if (isDark) 0.16f else 0.10f).compositeOver(glassBase) else glassBase
        }
    }
}

/**
 * Specular directional glass edge + tinted surface from `aarush-io/melo`.
 */
@Composable
fun Modifier.meloGlassSurface(
    shape: Shape,
    config: MeloThemeRuntimeConfig = LocalMeloRuntimeConfig.current,
    baseSurface: Color = MaterialTheme.colorScheme.surfaceContainer,
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val fill = resolveMeloGlassFill(config = config, baseSurface = baseSurface)
    val isSolid = config.surfaceStyleKey.equals("SOLID", ignoreCase = true)
    val rimColorTop = if (isDark) {
        Color.White.copy(alpha = if (isSolid) 0.10f else 0.34f)
    } else {
        Color.Black.copy(alpha = if (isSolid) 0.08f else 0.14f)
    }
    val rimColorMid = if (isDark) {
        Color.White.copy(alpha = if (isSolid) 0.06f else 0.10f)
    } else {
        Color.Black.copy(alpha = 0.06f)
    }
    val rimColorBottom = if (isDark) {
        Color.White.copy(alpha = if (isSolid) 0.06f else 0.16f)
    } else {
        Color.Black.copy(alpha = 0.09f)
    }
    return this
        .clip(shape)
        .background(fill, shape)
        .drawWithCache {
            val strokePx = MeloLayout.Hairline.toPx().coerceAtLeast(1f)
            val outline = shape.createOutline(
                size.copy(width = (size.width - strokePx).coerceAtLeast(1f), height = (size.height - strokePx).coerceAtLeast(1f)),
                layoutDirection,
                this,
            )
            val brush = Brush.verticalGradient(
                0.0f to rimColorTop,
                0.35f to rimColorMid,
                0.75f to rimColorMid.copy(alpha = rimColorMid.alpha * 0.6f),
                1.0f to rimColorBottom,
            )
            onDrawWithContent {
                drawContent()
                translate(strokePx / 2f, strokePx / 2f) {
                    drawOutline(outline, brush = brush, style = Stroke(width = strokePx))
                }
            }
        }
}

/**
 * Exact `Modifier.artworkRim` from `in.melo.presentation.components.MeloHomeStyle`:
 * draws a subtle light-catching 0.75dp/1.25dp specular rim around album covers so dark
 * covers on `#000000` (or white covers on `#FFFFFF`) always read as crisp squares.
 */
fun Modifier.meloArtworkRim(shape: Shape = MeloLayout.ArtworkShape, glass: Boolean = false): Modifier =
    drawWithCache {
        val width = if (glass) 1.25.dp.toPx() else 0.75.dp.toPx()
        val outline = shape.createOutline(
            size.copy(width = (size.width - width).coerceAtLeast(1f), height = (size.height - width).coerceAtLeast(1f)),
            layoutDirection,
            this,
        )
        val rim = Brush.verticalGradient(
            0f to Color.White.copy(alpha = if (glass) 0.48f else 0.22f),
            0.22f to Color.White.copy(alpha = 0.16f),
            0.65f to Color.White.copy(alpha = 0.06f),
            1f to Color.White.copy(alpha = 0.16f),
        )
        onDrawWithContent {
            drawContent()
            translate(width / 2f, width / 2f) {
                drawOutline(outline, rim, style = Stroke(width))
            }
        }
    }

@Composable
fun Modifier.meloArtworkBorder(shape: Shape = MeloLayout.ArtworkShape): Modifier =
    border(MeloLayout.Hairline, MaterialTheme.colorScheme.meloArtworkOutline, shape)

/**
 * Exact `Modifier.meloPress` (`in.melo.presentation.components.MeloHomeStyle`):
 * `0.96f` spring bounce (`dampingRatio = 0.8f, stiffness = 650f`).
 */
@Composable
fun Modifier.meloPress(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val disableAnimations = LocalDisableAnimations.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !disableAnimations) pressedScale else 1f,
        animationSpec = MeloMotion.press(),
        label = "meloPressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Exact `PressDent` (`pressSink` + `pressShade`) from `in.melo.ui.glass.PressBounce`:
 * transport buttons sink into the surface like a pushed-in dish while light inverts across the face.
 */
@Stable
class MeloPressDent(
    val interactions: MutableInteractionSource,
)

@Composable
fun rememberMeloPressDent(): MeloPressDent =
    remember { MeloPressDent(MutableInteractionSource()) }

@Composable
fun Modifier.meloPressSink(dent: MeloPressDent, sinkScale: Float = 0.91f): Modifier {
    val pressed by dent.interactions.collectIsPressedAsState()
    val disableAnimations = LocalDisableAnimations.current
    val progress by animateFloatAsState(
        targetValue = if (pressed && !disableAnimations) 1f else 0f,
        animationSpec = MeloMotion.press(),
        label = "meloDentSink",
    )
    return graphicsLayer {
        val s = 1f - (1f - sinkScale) * progress
        scaleX = s
        scaleY = s
        translationY = 1.5.dp.toPx() * progress
    }
}

@Composable
fun Modifier.meloPressShade(dent: MeloPressDent): Modifier {
    val pressed by dent.interactions.collectIsPressedAsState()
    val disableAnimations = LocalDisableAnimations.current
    val progress by animateFloatAsState(
        targetValue = if (pressed && !disableAnimations) 1f else 0f,
        animationSpec = MeloMotion.press(),
        label = "meloDentShade",
    )
    return drawWithCache {
        onDrawWithContent {
            drawContent()
            if (progress > 0.01f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.18f * progress),
                        0.55f to Color.Transparent,
                        1f to Color.White.copy(alpha = 0.12f * progress),
                    ),
                )
            }
        }
    }
}
