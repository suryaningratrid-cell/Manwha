/*
 * Noctyra Music — Shared Full-Screen Lyrics Cinema HUD Controller
 * Coordinates edge-to-edge full-screen visibility across PlayerLyricsLayer, LyricsHeader,
 * LyricsContentCard, LyricsDisplayView, NetherFlowLyricsView, and ValenLyricsView.
 */

package moe.rukamori.archivetune.ui.component.lyrics

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

@Stable
class LyricsHudController(
    initialVisible: Boolean = true,
) {
    var hudVisible by mutableStateOf(initialVisible)
        private set

    var interactionEpoch by mutableIntStateOf(0)
        private set

    var keepHudPinned by mutableStateOf(false)

    fun toggleHud() {
        hudVisible = !hudVisible
        if (hudVisible) {
            interactionEpoch++
        }
    }

    fun showHudAndBump() {
        hudVisible = true
        interactionEpoch++
    }

    fun autoHideNow() {
        if (!keepHudPinned) {
            hudVisible = false
        }
    }
}

val LocalLyricsHudController = staticCompositionLocalOf<LyricsHudController?> { null }
