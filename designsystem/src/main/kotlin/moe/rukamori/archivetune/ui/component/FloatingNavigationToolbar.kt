/*
 * YumaPlayer (2026) | Original work by MuwMix / GPL-3.0 License
 */

@file:OptIn(dev.chrisbanes.haze.ExperimentalHazeApi::class)

package moe.rukamori.archivetune.ui.component

import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import moe.rukamori.archivetune.constants.NavigationBarCornerRadius
import moe.rukamori.archivetune.constants.NavigationBarHeight
import moe.rukamori.archivetune.constants.NavigationBarHideMinScale
import moe.rukamori.archivetune.constants.NavigationBarHideOffsetY
import moe.rukamori.archivetune.constants.NavigationBarInnerPaddingHorizontal
import moe.rukamori.archivetune.constants.NavigationBarOverflowPaddingHorizontal
import moe.rukamori.archivetune.constants.NavigationBarVisibilityDurationMs
import moe.rukamori.archivetune.ui.screens.Screens
import moe.rukamori.archivetune.ui.settings.SettingsDimensions
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.ui.theme.LocalMeloRuntimeConfig
import moe.rukamori.archivetune.ui.theme.MeloLayout
import moe.rukamori.archivetune.ui.theme.glassStroke
import moe.rukamori.archivetune.ui.theme.meloGlassSurface
import moe.rukamori.archivetune.ui.theme.resolveMeloGlassFill

internal object NavBarColors {
    @Composable
    fun container(pureBlack: Boolean): Color {
        val preset = LocalAppThemePreset.current
        if (preset.isMeloLook) {
            return resolveMeloGlassFill()
        }
        if (preset.isLiquidGlassLook) {
            return MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.48f)
        }
        return if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainer
    }

    @Composable
    fun iconActive(pureBlack: Boolean): Color {
        val preset = LocalAppThemePreset.current
        if (preset.isMeloLook) return MaterialTheme.colorScheme.onSurface
        if (preset.isLiquidGlassLook) return MaterialTheme.colorScheme.onSurface
        return if (pureBlack) Color.White else MaterialTheme.colorScheme.primary
    }

    @Composable
    fun iconInactive(pureBlack: Boolean): Color {
        val preset = LocalAppThemePreset.current
        if (preset.isMeloLook) return MaterialTheme.colorScheme.onSurfaceVariant
        if (preset.isLiquidGlassLook) return MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
        return if (pureBlack) Color.White.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant
    }
}

@Composable
fun FloatingNavigationToolbar(
    items: List<Screens>,
    pureBlack: Boolean,
    modifier: Modifier = Modifier,
    capsuleShape: Shape = RoundedCornerShape(NavigationBarCornerRadius),
    hazeState: HazeState? = null,
    blurRadius: Float = SettingsDimensions.BlurRadiusDefault,
    showBorder: Boolean = true,
    blurEnabled: Boolean = true,
    blurNavBar: Boolean = true,
    visibilityFactor: Float = 1f,
    onShuffleClick: (() -> Unit)? = null,
    shuffleIconRes: Int? = null,
    shuffleContentDescription: String = "",
    onMusicRecognitionClick: (() -> Unit)? = null,
    musicRecognitionContentDescription: String = "",
    onMusicTogetherClick: (() -> Unit)? = null,
    isSelected: (Screens) -> Boolean,
    onItemClick: (Screens, Boolean) -> Unit,
    onSearchItemDoubleClick: (() -> Unit)? = null,
) {
    val activePreset = LocalAppThemePreset.current
    val isMelo = activePreset.isMeloLook
    val isLiquidGlass = activePreset.isLiquidGlassLook
    val meloConfig = LocalMeloRuntimeConfig.current
    val effectiveCapsuleShape = when {
        activePreset.isMeloBrutalLook -> RoundedCornerShape(14.dp)
        isMelo -> RoundedCornerShape(MeloLayout.FloatingNavCorner)
        isLiquidGlass -> RoundedCornerShape(32.dp)
        else -> capsuleShape
    }
    val hasOverflow = false
    val containerColor = NavBarColors.container(pureBlack)
    val fallbackContainerColor = if (isMelo || isLiquidGlass) {
        containerColor
    } else if (pureBlack) {
        Color.Black
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }

    val effectiveBlurRadius = if (isMelo && meloConfig.surfaceStyleKey.equals("FROST", ignoreCase = true)) {
        24f
    } else if (isMelo && meloConfig.surfaceStyleKey.equals("SOLID", ignoreCase = true)) {
        0f
    } else if (isLiquidGlass) {
        28f
    } else {
        blurRadius
    }
    val effectiveBlurEnabled = if (isMelo && meloConfig.surfaceStyleKey.equals("SOLID", ignoreCase = true)) {
        false
    } else {
        blurEnabled
    }

    val fixedTintAlpha = if (isMelo) {
        if (meloConfig.surfaceStyleKey.equals("FROST", ignoreCase = true)) 0.80f else 0.68f
    } else if (isLiquidGlass) {
        0.44f
    } else if (pureBlack) {
        SettingsDimensions.HazePureBlackTintAlpha
    } else {
        SettingsDimensions.HazeDefaultTintAlpha
    }
    val hazeStyle = remember(containerColor, effectiveBlurRadius, pureBlack, effectiveBlurEnabled, isMelo, isLiquidGlass, fixedTintAlpha) {
        val tintEffect = HazeColorEffect.tint(containerColor.copy(alpha = fixedTintAlpha))
        HazeBlurStyle {
            blurEnabled(effectiveBlurEnabled)
            backgroundColor(containerColor)
            colorEffects(listOf(tintEffect))
            fallbackColorEffect(tintEffect)
            blurRadius(effectiveBlurRadius.dp)
            noiseFactor(if (isMelo || isLiquidGlass) 0.015f else SettingsDimensions.HazeNoiseFactor)
        }
    }

    val shadowPaint = rememberNavigationShadowPaint()

    val animatedVisibilityFactor by animateFloatAsState(
        targetValue = visibilityFactor.coerceIn(0f, 1f),
        animationSpec = tween(
            durationMillis = NavigationBarVisibilityDurationMs,
            easing = EaseOut,
        ),
        label = "FloatingToolbarVisibility",
    )

    if (animatedVisibilityFactor <= 0.01f) return

    val gestureState = rememberNavigationBarGestureState(
        items = items,
        isSelected = isSelected,
        onItemClick = onItemClick,
    )

    val selectedIndex = items.indexOfFirst { isSelected(it) }

    androidx.compose.runtime.LaunchedEffect(
        selectedIndex,
        gestureState.selectorState.rowWidthPx,
        gestureState.isDragging,
    ) {
        if (
            selectedIndex >= 0 &&
            !gestureState.isDragging &&
            gestureState.selectorState.tabWidthPx > 0f
        ) {
            gestureState.selectorState.syncToTab(selectedIndex)
        }
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                val hideOffsetY = NavigationBarHideOffsetY.toPx() * (1f - animatedVisibilityFactor)
                translationY = hideOffsetY + gestureState.barTranslationYAnimatable.value
                translationX = gestureState.barTranslationXAnimatable.value

                val baseScale = lerp(NavigationBarHideMinScale, 1.0f, animatedVisibilityFactor)
                val scale = baseScale * gestureState.barScaleAnimatable.value
                scaleX = scale
                scaleY = scale
                alpha = animatedVisibilityFactor
            }
            .fillMaxWidth()
            .height(NavigationBarHeight)
            .navigationShapeShadow(effectiveCapsuleShape, shadowPaint)
            .clip(effectiveCapsuleShape)
            .then(
                if (hazeState != null && blurNavBar && effectiveBlurEnabled) {
                    Modifier.hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = hazeStyle,
                        performanceMode = HazePerformanceMode.Fixed(SettingsDimensions.HazeQualityFraction),
                    )
                } else if (isMelo) {
                    Modifier.meloGlassSurface(shape = effectiveCapsuleShape, config = meloConfig)
                } else {
                    Modifier.background(fallbackContainerColor)
                },
            )
            .then(
                if (activePreset.isMeloBrutalLook) {
                    Modifier.glassStroke(
                        shape = RoundedCornerShape(14.dp),
                        strokeWidth = 2.2.dp,
                        topAlpha = 0.95f,
                        bottomAlpha = 0.95f,
                        topColor = MaterialTheme.colorScheme.onSurface,
                        bottomColor = MaterialTheme.colorScheme.onSurface,
                    )
                } else if (showBorder) {
                    Modifier.glassStroke(
                        shape = effectiveCapsuleShape,
                        strokeWidth = when {
                            activePreset.isChordPlayMeloFusion || activePreset.isConvxFamily -> 1.0.dp
                            isMelo -> MeloLayout.Hairline
                            isLiquidGlass -> 1.0.dp
                            else -> SettingsDimensions.GlassBorderThickness
                        },
                        topAlpha = when {
                            activePreset.isChordPlayMeloFusion || activePreset.isConvxFamily -> 0.48f
                            isMelo -> 0.36f
                            isLiquidGlass -> 0.56f
                            else -> SettingsDimensions.GlassBorderTopAlpha
                        },
                        bottomAlpha = when {
                            activePreset.isChordPlayMeloFusion || activePreset.isConvxFamily -> 0.20f
                            isMelo -> 0.14f
                            isLiquidGlass -> 0.22f
                            else -> SettingsDimensions.GlassBorderBottomAlpha
                        },
                        topColor = if (activePreset.isConvxSeasonal || activePreset.isVinylThemeFamily || activePreset.isAudioMixFamily) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.White
                        },
                        bottomColor = when {
                            activePreset.isChordPlayMeloFusion || activePreset.isConvxFamily -> MaterialTheme.colorScheme.secondary
                            isMelo -> Color.White
                            isLiquidGlass -> Color(0xFF7CE8FF)
                            else -> Color.Black
                        },
                    )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = NavigationBarInnerPaddingHorizontal),
            contentAlignment = Alignment.CenterStart,
        ) {
            NavigationDragSelectorOverlay(gestureState.selectorState)

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationTabDragGestures(gestureState),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { screen ->
                    val selected = isSelected(screen)
                    NavigationTabItem(
                        screen = screen,
                        selected = selected,
                        pureBlack = pureBlack,
                        drawSelector = false,
                        onClick = {
                            gestureState.selectorState.onTabTap(screen, selected)
                        },
                        onDoubleClick = remember(screen, onSearchItemDoubleClick) {
                            if (screen == Screens.Search) onSearchItemDoubleClick else null
                        },
                    )
                }

                if (hasOverflow) {
                    Box(
                        modifier = Modifier
                            .padding(
                                start = NavigationBarOverflowPaddingHorizontal,
                                end = NavigationBarOverflowPaddingHorizontal,
                            )
                            .wrapContentSize(),
                    ) {
                        ToolbarOverflowMenu(
                            pureBlack = pureBlack,
                            onShuffleClick = onShuffleClick,
                            shuffleIconRes = shuffleIconRes,
                            shuffleContentDescription = shuffleContentDescription,
                            onMusicRecognitionClick = onMusicRecognitionClick,
                            musicRecognitionContentDescription = musicRecognitionContentDescription,
                            onMusicTogetherClick = onMusicTogetherClick,
                        )
                    }
                }
            }
        }
    }
}