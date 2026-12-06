/*
 * ZYX Music Player (2026)
 * Stage layers (ambient background, aura, visualizer) used by the Now Playing sheet.
 */

package app.zyx.music.zyx

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import app.zyx.music.zyx.background.LocalZyxArtworkTones
import app.zyx.music.zyx.background.ZyxAmbientPalette
import app.zyx.music.ui.state.PlayerUiState

@Composable
fun rememberZyxStagePalette(state: PlayerUiState): ZyxAmbientPalette {
    val tones = LocalZyxArtworkTones.current
    val gradient = remember(state.gradientColor) { Color(state.gradientColor) }
    val vibrant = remember(state.vibrantColor) { Color(state.vibrantColor) }
    val muted = remember(state.darkMutedColor) { Color(state.darkMutedColor) }
    return remember(state.trackUrl, gradient, vibrant, muted, tones) {
        if (state.trackUrl.isBlank()) {
            ZyxAmbientPalette.Night
        } else {
            ZyxAmbientPalette(
                deep = Color(
                    red = muted.red * 0.45f + ZyxAmbientPalette.Night.deep.red * 0.55f,
                    green = muted.green * 0.45f + ZyxAmbientPalette.Night.deep.green * 0.55f,
                    blue = muted.blue * 0.45f + ZyxAmbientPalette.Night.deep.blue * 0.55f,
                ),
                mid = gradient,
                accent = if (vibrant == Color.White) tones.accent else vibrant,
                highlight = tones.accent,
            )
        }
    }
}

/**
 * Palette for the Home tab: follows the active theme colours (the scheme is already derived from
 * the artwork palette when dynamic colour is on), so Home matches the rest of the app.
 */
@Composable
fun rememberZyxHomePalette(): ZyxAmbientPalette {
    val scheme = androidx.compose.material3.MaterialTheme.colorScheme
    return remember(scheme.primary, scheme.tertiary, scheme.surface) {
        ZyxAmbientPalette(
            deep = scheme.surface,
            mid = scheme.surfaceContainer,
            accent = scheme.primary,
            highlight = scheme.tertiary,
        )
    }
}

internal fun Color.lighten(k: Float): Color = Color(
    red = (red + (1f - red) * k).coerceIn(0f, 1f),
    green = (green + (1f - green) * k).coerceIn(0f, 1f),
    blue = (blue + (1f - blue) * k).coerceIn(0f, 1f),
    alpha = alpha,
)
