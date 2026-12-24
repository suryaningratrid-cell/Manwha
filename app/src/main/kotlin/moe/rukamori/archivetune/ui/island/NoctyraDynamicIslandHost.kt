/*
 * Noctyra Music (2026) — in-app Dynamic Island host.
 * Publishes the live player/lyrics sources to [NoctyraIslandBridge] (so the system-wide overlay can
 * mirror them) and renders the island at the top of the app while the full player is collapsed.
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.island

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.roundToInt
import moe.rukamori.archivetune.constants.NoctyraIslandMode
import moe.rukamori.archivetune.constants.NoctyraIslandModeKey
import moe.rukamori.archivetune.playback.PlayerConnection
import moe.rukamori.archivetune.ui.PlayerViewModel
import moe.rukamori.archivetune.utils.rememberEnumPreference

@Composable
fun NoctyraDynamicIslandHost(
    playerViewModel: PlayerViewModel,
    playerConnection: PlayerConnection?,
    expansionFraction: () -> Float,
    modifier: Modifier = Modifier,
) {
    val connection = playerConnection ?: return
    val context = LocalContext.current

    val source = remember(connection, playerViewModel) {
        IslandSource(
            playerProvider = { connection.service.player },
            metadata = connection.mediaMetadata,
            isPlaying = connection.isPlaying,
            uiState = playerViewModel.uiState,
            parsedLyrics = playerViewModel.parsedLyrics,
            onTogglePlay = { playerViewModel.togglePlayPause() },
            onNext = { playerViewModel.playNext() },
            onPrevious = { playerViewModel.playPrevious() },
            onSeek = { positionMs -> playerViewModel.seekTo(positionMs) },
        )
    }

    DisposableEffect(source) {
        NoctyraIslandBridge.publish(source)
        onDispose { NoctyraIslandBridge.clear(source) }
    }

    val (mode) = rememberEnumPreference(NoctyraIslandModeKey, defaultValue = NoctyraIslandMode.IN_APP)

    // Keep the system-wide overlay service in sync with the chosen mode (and re-check the overlay
    // permission every time the user returns to the app, e.g. from the permission screen).
    LaunchedEffect(mode) { NoctyraIslandBridge.applyMode(context, mode) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, mode) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) NoctyraIslandBridge.applyMode(context, mode)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val overlayMounted by NoctyraIslandBridge.overlayMounted.collectAsState()
    val metadata by connection.mediaMetadata.collectAsState()
    val playerCollapsed by remember { derivedStateOf { expansionFraction() < 0.02f } }

    val visible = metadata != null &&
        playerCollapsed &&
        when (mode) {
            NoctyraIslandMode.OFF -> false
            NoctyraIslandMode.IN_APP -> true
            // When the overlay is live it already floats above the app — avoid a duplicate island.
            NoctyraIslandMode.SYSTEM_WIDE -> !overlayMounted
        }

    var dragOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 4.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + scaleIn(spring(dampingRatio = 0.7f, stiffness = 500f), initialScale = 0.6f),
            exit = fadeOut() + scaleOut(targetScale = 0.6f),
            modifier = Modifier
                .offset { IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDrag = { change, amount ->
                            change.consume()
                            dragOffset = Offset(
                                x = dragOffset.x + amount.x,
                                y = (dragOffset.y + amount.y).coerceAtLeast(0f),
                            )
                        },
                    )
                },
        ) {
            NoctyraDynamicIsland(
                source = source,
                isSystemOverlay = false,
                onOpenFullPlayer = { NoctyraIslandBridge.requestExpandFullPlayer() },
            )
        }
    }
}
