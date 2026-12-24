/*
 * Noctyra Music (2026) — Dynamic Island bridge
 * Ported & re-wired from Noctyra 1.17.0 (BitChord Dynamic Island, GPL-3.0).
 * Island concept credits: BitChord (Kushagra Singh), 1812z/HyperIsland, sampple-korea/dynamicisland.
 * GPL-3.0 License
 *
 * The in-app host (inside PlayerOverlayHost) publishes the live player/lyrics sources here, and the
 * system-wide overlay service (DynamicIslandOverlayService) consumes the very same sources, so both
 * islands always show the same track, the same synced lyric line and the same canvas video.
 */

package moe.rukamori.archivetune.ui.island

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Stable
import androidx.media3.common.Player
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import moe.rukamori.archivetune.constants.NoctyraIslandMode
import moe.rukamori.archivetune.models.MediaMetadata
import moe.rukamori.archivetune.ui.ParsedLyricsState
import moe.rukamori.archivetune.ui.state.PlayerUiState

/** Everything the island needs to render & control playback. Lives as long as MainActivity. */
@Stable
class IslandSource(
    /** Always returns the live engine player (crossfade can swap the underlying player). */
    val playerProvider: () -> Player,
    val metadata: StateFlow<MediaMetadata?>,
    val isPlaying: StateFlow<Boolean>,
    val uiState: StateFlow<PlayerUiState>,
    val parsedLyrics: StateFlow<ParsedLyricsState>,
    val onTogglePlay: () -> Unit,
    val onNext: () -> Unit,
    val onPrevious: () -> Unit,
    val onSeek: (Long) -> Unit,
)

object NoctyraIslandBridge {
    private val _source = MutableStateFlow<IslandSource?>(null)
    val source: StateFlow<IslandSource?> = _source.asStateFlow()

    private val _overlayMounted = MutableStateFlow(false)
    val overlayMounted: StateFlow<Boolean> = _overlayMounted.asStateFlow()

    private val _expandRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val expandRequests: SharedFlow<Unit> = _expandRequests.asSharedFlow()

    fun publish(source: IslandSource) {
        _source.value = source
    }

    fun clear(source: IslandSource) {
        _source.compareAndSet(source, null)
    }

    fun markOverlayMounted(mounted: Boolean) {
        _overlayMounted.value = mounted
    }

    fun requestExpandFullPlayer() {
        _expandRequests.tryEmit(Unit)
    }

    fun canDrawOverlays(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)

    fun overlayPermissionIntent(context: Context): Intent =
        Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /** Starts / stops the system-wide overlay according to [mode]. Safe to call repeatedly. */
    fun applyMode(context: Context, mode: NoctyraIslandMode) {
        val app = context.applicationContext
        val intent = Intent(app, DynamicIslandOverlayService::class.java)
        if (mode == NoctyraIslandMode.SYSTEM_WIDE && canDrawOverlays(app)) {
            runCatching { app.startService(intent) }
        } else {
            runCatching { app.stopService(intent) }
        }
    }

    fun openMainApp(context: Context) {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        runCatching { context.startActivity(launch) }
    }
}
