/*
 * ZYX Music Player (2026)
 * Background + overlay layers wired to the live player and audio bridge.
 */

package app.zyx.music.zyx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.zyx.music.ui.state.PlayerUiState
import app.zyx.music.zyx.aura.ZyxAuraContainer
import app.zyx.music.zyx.background.ZyxAmbientHost
import app.zyx.music.zyx.visualizer.ZyxNzikVisualizer
import app.zyx.music.zyx.visualizer.ZyxSpatialVisualizer
import app.zyx.music.zyx.visualizer.ZyxVisualizer
import app.zyx.music.zyx.visualizer.ZyxVisualizerStyle

/** Animated ambient background only (replaces Yuma's static gradient wash). */
@Composable
fun ZyxStageBackgroundOnly(
    state: PlayerUiState,
    audio: ZyxAudioBridge,
    modifier: Modifier = Modifier,
) {
    val onPlayer = rememberZyxAmbientOnPlayer()
    if (!onPlayer) return
    val settings = rememberZyxAmbientSettings()
    val palette = rememberZyxStagePalette(state)
    ZyxAmbientHost(
        settings = settings,
        palette = palette,
        energy = audio.energy,
        paused = state.trackUrl.isBlank(),
        modifier = modifier.fillMaxSize(),
    )
}

/** Aura rings + real-audio visualizer, above the cover art. */
@Composable
fun ZyxPlayerStageOverlay(
    state: PlayerUiState,
    audio: ZyxAudioBridge,
    modifier: Modifier = Modifier,
) {
    val palette = rememberZyxStagePalette(state)
    val aura = rememberZyxAuraConfig(palette.accent, palette.highlight)
    val visualizerOn = rememberZyxVisualizerOnPlayer()
    val visualizerConfig = rememberZyxVisualizerConfig(palette.accent, palette.highlight)
    val nzikEnabled = rememberZyxNzikEnabled()
    val nzikStyle = rememberZyxNzikStyle()
    val spatialEnabled = rememberZyxSpatialVisualizerEnabled()
    val active = state.trackUrl.isNotBlank()

    Box(modifier.fillMaxSize()) {
        if (active) {
            ZyxAuraContainer(
                config = aura,
                energy = audio.energy,
                isPlaying = state.isPlaying,
                modifier = Modifier.fillMaxSize(),
            ) {}
        }
        if (visualizerOn && active) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 120.dp, bottom = 96.dp),
                contentAlignment = when (visualizerConfig.style) {
                    ZyxVisualizerStyle.Radial, ZyxVisualizerStyle.Spectrum -> Alignment.Center
                    else -> Alignment.BottomCenter
                },
            ) {
                when {
                    // Nzik / SpatialFlow stages are full-bleed looks and take over the stage.
                    nzikEnabled -> ZyxNzikVisualizer(
                        modifier = Modifier.fillMaxSize(),
                        style = nzikStyle,
                        accent = palette.accent,
                        secondary = palette.highlight,
                        source = audio.source,
                        active = state.isPlaying,
                    )

                    spatialEnabled -> ZyxSpatialVisualizer(
                        modifier = Modifier.size(300.dp),
                        accent = palette.accent,
                        secondary = palette.highlight,
                        source = audio.source,
                        active = state.isPlaying,
                    )

                    else -> ZyxVisualizer(
                        modifier = if (visualizerConfig.style == ZyxVisualizerStyle.Radial ||
                            visualizerConfig.style == ZyxVisualizerStyle.Spectrum
                        ) {
                            Modifier.size(260.dp)
                        } else {
                            Modifier
                                .fillMaxSize()
                                .padding(horizontal = 28.dp, vertical = 10.dp)
                        },
                        config = visualizerConfig,
                        source = audio.source,
                        active = state.isPlaying,
                    )
                }
            }
        }
    }
}
