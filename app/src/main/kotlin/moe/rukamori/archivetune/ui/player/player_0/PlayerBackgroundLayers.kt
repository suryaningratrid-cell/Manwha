/*
 * YumaPlayer (2026) | Original work by MuwMix
 * https://github.com/MuwMx/YumaPlayer
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.ui.player.player_0

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import kotlin.math.abs
import moe.rukamori.archivetune.constants.HomeBackgroundStyle
import moe.rukamori.archivetune.constants.MusicVideoMaxHeightKey
import moe.rukamori.archivetune.constants.MusicVideoModeEnabledKey
import moe.rukamori.archivetune.constants.NoctyraVisualizerType
import moe.rukamori.archivetune.constants.NowPlayingAmbientSceneKey
import moe.rukamori.archivetune.constants.PlayerVisualizerTypeKey
import moe.rukamori.archivetune.home.effects.LocalHomeBackgroundStyle
import moe.rukamori.archivetune.home.effects.ZyxAmbientBackground
import moe.rukamori.archivetune.ui.component.LikeBurstState
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.ui.player.ambient.AmbientBackdrop
import moe.rukamori.archivetune.ui.player.ambient.FollowPicture
import moe.rukamori.archivetune.ui.player.ambient.rememberAmbientColors
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.player.video.MusicVideoSurface
import moe.rukamori.archivetune.ui.player.visualizer.NoctyraVisualizerOverlay
import moe.rukamori.archivetune.ui.player.visualizer.rememberAudioVisualizerState
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.ui.theme.MeloPalette
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

@Composable
fun PlayerBackgroundLayers(
    state: PlayerUiState,
    modifier: Modifier = Modifier,
    canvasState: PlayerCanvasState = rememberPlayerCanvasState(state.trackUrl, state.title, state.artist),
    gradientColor: Color = Color(state.gradientColor),
    expansionFractionProvider: () -> Float = { 1f },
    lyricsFractionProvider: () -> Float = { if (state.isLyricsVisible) 1f else 0f },
    queueFractionProvider: () -> Float = { 0f },
    onColorsExtracted: (vibrant: Int, darkMuted: Int, gradient: Int) -> Unit = { _, _, _ -> },
    likeBurst: LikeBurstState? = null,
    onAction: (PlayerAction) -> Unit = {},
) {
    val currentState by rememberUpdatedState(state)
    val currentCanvasState by rememberUpdatedState(canvasState)
    val currentExpansionProvider by rememberUpdatedState(expansionFractionProvider)
    val currentLyricsProvider by rememberUpdatedState(lyricsFractionProvider)
    val currentQueueProvider by rememberUpdatedState(queueFractionProvider)

    val blurOverlayAlpha by animateFloatAsState(
        targetValue = if (state.isBlurBackgroundEnabled) 1f else 0f,
        animationSpec = tween(500),
        label = "BlurOverlayTransition"
    )

    val isOverlayVisible by remember {
        derivedStateOf {
            currentState.isLyricsVisible || currentLyricsProvider() > 0.5f
        }
    }

    val isLayerOnScreen by remember {
        derivedStateOf { currentExpansionProvider() > 0.005f }
    }

    val needsBlur by remember {
        derivedStateOf {
            (currentState.isBlurBackgroundEnabled || blurOverlayAlpha > 0.005f) && isLayerOnScreen
        }
    }

    val immersiveTransitionAlpha by animateFloatAsState(
        targetValue = if (state.isImmersiveEnabled && !isOverlayVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "ImmersiveThemeTransition"
    )

    val carousel = LocalSongCarousel.current
    val currentCoverUrl by rememberUpdatedState(state.coverUrl)
    val targetUrl by remember(carousel) {
        derivedStateOf {
            val closestSlot = carousel?.slots?.minByOrNull { abs(carousel.offsetOf(it)) }
            closestSlot?.artworkUri?.trim()?.takeIf(String::isNotBlank)
                ?: currentCoverUrl.trim().takeIf(String::isNotBlank)
        }
    }
    val nextTargetUrl by remember(carousel) {
        derivedStateOf {
            carousel?.slots
                ?.firstOrNull { it.step == carousel.step + 1 }
                ?.artworkUri
                ?.trim()
                ?.takeIf(String::isNotBlank)
        }
    }

    key(state.trackUrl) {
        PlayerPaletteExtractor(
            targetUrl = targetUrl,
            trackUrl = state.trackUrl,
            nextUrl = nextTargetUrl,
            onColorsExtracted = onColorsExtracted
        )
    }

    val themePreset = LocalAppThemePreset.current
    val isDarkBackdrop = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val effectiveGradientColor = remember(gradientColor, themePreset, isDarkBackdrop) {
        when {
            themePreset.isMeloLook -> MeloPalette.playerBackdropFromSeed(gradientColor, isDarkBackdrop)
            themePreset.isTerminalLook -> Color(0xFF030804)
            themePreset.isPureOutlineLook -> Color.Black
            else -> gradientColor
        }
    }

    val animatedBgColor by animateColorAsState(
        targetValue = effectiveGradientColor,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "VibrantGradientColor"
    )

    val glowTransition by animateFloatAsState(
        targetValue = if (state.isAlbumCoverGlowEnabled) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "GlowInvertedBackgroundTransition"
    )

    val ambientColors = rememberAmbientColors()
    FollowPicture(colors = ambientColors, url = targetUrl.takeIf { state.isLiveBackgroundEnabled })

    var backgroundRootCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF080808))
            .onGloballyPositioned { backgroundRootCoordinates = it }
    ) {
        if (!state.isLiveBackgroundEnabled) {
            PlayerGradientBackdrop(
                carousel = carousel,
                animatedBgColor = animatedBgColor,
                glowTransition = glowTransition
            )
        }

        if (state.isLiveBackgroundEnabled) {
            AmbientBackdrop(
                colors = ambientColors,
                modifier = Modifier.fillMaxSize(),
                running = isLayerOnScreen,
            )
            if (glowTransition > 0.01f) {
                Spacer(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithCache {
                            val currentGlow = glowTransition
                            val glowScrim = Brush.verticalGradient(
                                0.0f to Color(0xFF080808).copy(alpha = 0.85f * currentGlow),
                                0.45f to Color(0xFF080808).copy(alpha = 0.65f * currentGlow),
                                0.85f to Color.Transparent,
                                startY = 0f,
                                endY = size.height,
                            )
                            onDrawBehind {
                                drawRect(brush = glowScrim)
                            }
                        }
                )
            }
        }

        val shouldRenderHeavyBackground by remember {
            derivedStateOf { currentExpansionProvider() > 0.05f }
        }

        if (!shouldRenderHeavyBackground) {
            return@Box
        }

        PlayerBlurBackdrop(
            carousel = carousel,
            targetUrl = targetUrl,
            needsBlur = needsBlur,
            blurOverlayAlpha = blurOverlayAlpha
        )

        val (nowPlayingAmbientScene) = rememberEnumPreference(
            NowPlayingAmbientSceneKey,
            defaultValue = HomeBackgroundStyle.OFF,
        )
        val homeAmbient = LocalHomeBackgroundStyle.current
        val inheritedZyxScene = remember(nowPlayingAmbientScene, homeAmbient.style) {
            if (nowPlayingAmbientScene != HomeBackgroundStyle.OFF) {
                nowPlayingAmbientScene
            } else if (
                homeAmbient.style in setOf(
                    HomeBackgroundStyle.AURORA,
                    HomeBackgroundStyle.STARRY_METEOR,
                    HomeBackgroundStyle.ZYX_STARRY,
                    HomeBackgroundStyle.SMOKE_NEBULA,
                    HomeBackgroundStyle.SAKURA,
                    HomeBackgroundStyle.AUTUMN_LEAVES,
                    HomeBackgroundStyle.OCEAN_RIPPLE,
                    HomeBackgroundStyle.ZYX_COFFEE,
                    HomeBackgroundStyle.ZYX_SNOW,
                    HomeBackgroundStyle.RAIN_NEON,
                )
            ) {
                homeAmbient.style
            } else {
                HomeBackgroundStyle.OFF
            }
        }
        if (inheritedZyxScene != HomeBackgroundStyle.OFF) {
            ZyxAmbientBackground(
                style = inheritedZyxScene,
                brightness = if (nowPlayingAmbientScene != HomeBackgroundStyle.OFF) 0.92f else (0.76f * homeAmbient.brightness),
                isVisible = isLayerOnScreen,
                tintOverride = Color(state.vibrantColor),
                modifier = Modifier.fillMaxSize(),
            )
        }

        val (visualizerType) = rememberEnumPreference(
            PlayerVisualizerTypeKey,
            defaultValue = NoctyraVisualizerType.M3E_AND_FANCY,
        )
        val hasM3eGeometry = visualizerType == NoctyraVisualizerType.M3E_GEOMETRY ||
            visualizerType == NoctyraVisualizerType.M3E_AND_FANCY
        val isBackdropVisualizer = visualizerType != NoctyraVisualizerType.DISABLED &&
            visualizerType != NoctyraVisualizerType.CIRCULAR &&
            visualizerType != NoctyraVisualizerType.DOUBLESIDE_CIRCULAR
        val backdropVisState = rememberAudioVisualizerState(
            active = isBackdropVisualizer && isLayerOnScreen && state.isPlaying,
        )

        if (hasM3eGeometry) {
            moe.rukamori.archivetune.ui.player.visualizer.NzikAnimatedM3EBackground(
                vibrantColor = Color(state.vibrantColor),
                darkMutedColor = animatedBgColor,
                gradientColor = Color(state.gradientColor),
                trackKey = state.trackUrl.ifEmpty { state.title },
                isPlaying = state.isPlaying,
                isVisible = isLayerOnScreen,
                visualizerState = backdropVisState,
                alphaMultiplier = currentExpansionProvider().coerceIn(0f, 1f),
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (isBackdropVisualizer && visualizerType != NoctyraVisualizerType.M3E_GEOMETRY) {
            NoctyraVisualizerOverlay(
                type = visualizerType,
                visualizerState = backdropVisState,
                accentColor = Color(state.vibrantColor),
                secondaryColor = animatedBgColor,
                alphaMultiplier = 0.62f * currentExpansionProvider().coerceIn(0f, 1f),
                modifier = Modifier.fillMaxSize(),
            )
        }

        val isCanvasActive by remember {
            derivedStateOf {
                currentCanvasState.isCanvasEnabled &&
                        currentCanvasState.artwork != null &&
                        currentExpansionProvider() > 0.05f
            }
        }

        val queueArtworkFade by remember {
            derivedStateOf {
                (1f - (currentQueueProvider() - 0.45f) / (0.85f - 0.45f)).coerceIn(0f, 1f)
            }
        }

        if (carousel != null && carousel.slots.isNotEmpty()) {
            PlayerImmersiveCoverCarousel(
                carousel = carousel,
                state = state,
                canvasState = canvasState,
                immersiveTransitionAlpha = immersiveTransitionAlpha,
                queueArtworkFade = queueArtworkFade,
                isCanvasActive = isCanvasActive,
                lyricsFractionProvider = lyricsFractionProvider,
                queueFractionProvider = queueFractionProvider,
                backgroundRootCoordinates = backgroundRootCoordinates,
                modifier = Modifier.align(Alignment.TopCenter),
                likeBurst = likeBurst,
                onAction = onAction
            )
        } else {
            val painters = rememberPlayerBackgroundPainters(
                targetUrl = targetUrl,
                needsBlur = needsBlur
            )
            var isCanvasReady by remember(state.trackUrl) { mutableStateOf(false) }

            val painter = painters.currentClearPainter
            if (painter != null && !(isCanvasActive && isCanvasReady)) {
                Image(
                    painter = painter,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.75f)
                        .align(Alignment.TopCenter)
                        .artworkBottomFade(immersiveTransitionAlpha * queueArtworkFade),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter
                )
            }

            if (isCanvasActive) {
                PlayerCanvasArtworkHost(
                    state = state,
                    canvasState = canvasState,
                    immersiveTransitionAlpha = immersiveTransitionAlpha * queueArtworkFade,
                    lyricsFractionProvider = lyricsFractionProvider,
                    queueFractionProvider = queueFractionProvider,
                    onReadyChange = { isCanvasReady = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.75f)
                        .align(Alignment.TopCenter)
                        .artworkBottomFade(immersiveTransitionAlpha * queueArtworkFade)
                )
            }

            val (musicVideoEnabled) = rememberPreference(MusicVideoModeEnabledKey, defaultValue = false)
            val (musicVideoMaxHeight) = rememberPreference(MusicVideoMaxHeightKey, defaultValue = 720)
            val (deckPref) = rememberEnumPreference(
                moe.rukamori.archivetune.constants.FullPlayerDeckStyleKey,
                defaultValue = moe.rukamori.archivetune.constants.FullPlayerDeckStyle.AUTO_THEME,
            )
            val effectiveDeck = moe.rukamori.archivetune.ui.player.player_0.decks.resolveEffectiveFullPlayerDeck(
                deckPref,
                LocalAppThemePreset.current,
            )
            val playerConn = LocalPlayerConnection.current
            if (effectiveDeck == moe.rukamori.archivetune.constants.FullPlayerDeckStyle.NOCTYRA_DEFAULT &&
                musicVideoEnabled &&
                state.isImmersiveEnabled &&
                state.trackUrl.isNotBlank()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.75f)
                        .align(Alignment.TopCenter)
                        .artworkBottomFade(immersiveTransitionAlpha * queueArtworkFade),
                ) {
                    MusicVideoSurface(
                        primaryPlayer = playerConn?.player,
                        enabled = true,
                        trackId = state.trackUrl,
                        title = state.title,
                        artist = state.artist,
                        maxHeight = musicVideoMaxHeight,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}
