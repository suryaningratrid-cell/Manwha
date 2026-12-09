/*
 * YumaPlayer (2026) | Original work by MuwMix / GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import moe.rukamori.archivetune.constants.NavigationTabSelectorAlpha
import moe.rukamori.archivetune.constants.NavigationTabSlotPaddingVertical
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.ui.theme.LocalMeloRuntimeConfig
import moe.rukamori.archivetune.ui.theme.meloSelectedFill

@Composable
internal fun NavigationDragSelectorOverlay(
    selectorState: NavigationTabSelectorState,
    modifier: Modifier = Modifier,
) {
    val activePreset = LocalAppThemePreset.current
    val isMelo = activePreset.isMeloLook
    val isLiquidGlass = activePreset.isLiquidGlassLook
    val meloConfig = LocalMeloRuntimeConfig.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val selectorColor = when {
        isMelo -> {
            val baseSelected = MaterialTheme.colorScheme.meloSelectedFill
            val tint = meloConfig.glassTint.resolveColor(meloConfig.nowPlayingAccent)
            if (tint != null) tint.copy(alpha = if (isDark) 0.24f else 0.16f).compositeOver(baseSelected) else baseSelected
        }
        isLiquidGlass -> {
            if (isDark) Color.White.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.78f)
        }
        else -> MaterialTheme.colorScheme.primary.copy(alpha = NavigationTabSelectorAlpha)
    }
    val density = LocalDensity.current
    val verticalPaddingPx = with(density) { NavigationTabSlotPaddingVertical.toPx() }
    val meloGrowPx = with(density) { 5.dp.toPx() }
    val rimStrokePx = with(density) { 0.85.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithContent {
                if (selectorState.tabWidthPx > 0f && selectorState.selectorWidthAnimatable.value > 0f) {
                    val baseWidth = selectorState.selectorWidthAnimatable.value
                    val currentX = selectorState.selectorXAnimatable.value
                    val velocity = abs(selectorState.selectorXAnimatable.velocity)
                    val motionFactor = if (isMelo || isLiquidGlass) (velocity / 1400f).coerceIn(0f, 1f) else 0f

                    // `GlassPillMotion` (`in.melo.ui.glass.GlassSelectionPill`):
                    // Lifts taller and stretches slightly along travel axis while moving across tabs
                    val extraHeight = meloGrowPx * motionFactor
                    val stretchX = 1f + 0.08f * motionFactor
                    val currentWidth = baseWidth * stretchX
                    val height = (size.height - (verticalPaddingPx * 2) + extraHeight).coerceAtMost(size.height - 2f)
                    val top = (size.height - height) / 2f
                    val left = currentX - currentWidth / 2f
                    val cornerRadius = CornerRadius(height / 2f, height / 2f)

                    drawRoundRect(
                        color = selectorColor,
                        topLeft = Offset(left, top),
                        size = Size(currentWidth, height),
                        cornerRadius = cornerRadius,
                    )
                    if (isMelo || isLiquidGlass) {
                        val rimTopAlpha = (if (isDark) 0.42f else 0.28f) + 0.22f * motionFactor
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                0.0f to (if (isDark) Color.White else Color.Black).copy(alpha = rimTopAlpha),
                                0.5f to Color.Transparent,
                                1.0f to (if (isDark) Color.White else Color.Black).copy(alpha = rimTopAlpha * 0.45f),
                                startY = top,
                                endY = top + height,
                            ),
                            topLeft = Offset(left + rimStrokePx * 0.5f, top + rimStrokePx * 0.5f),
                            size = Size((currentWidth - rimStrokePx).coerceAtLeast(1f), (height - rimStrokePx).coerceAtLeast(1f)),
                            cornerRadius = cornerRadius,
                            style = Stroke(width = rimStrokePx),
                        )
                    }
                }
            },
    )
}

@Composable
internal fun NavigationDragSelectorOverlay(
    dragState: NavigationBarGestureState,
    modifier: Modifier = Modifier,
) {
    NavigationDragSelectorOverlay(
        selectorState = dragState.selectorState,
        modifier = modifier,
    )
}
