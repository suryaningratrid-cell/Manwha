/*
 * Noctyra Music (2026)
 * Modified from YumaPlayer (MuwMix) & Mochy-Music (GPL-3.0)
 */

package moe.rukamori.archivetune.ui.player.player_0

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.coroutines.flow.StateFlow
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyle
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyleKey
import moe.rukamori.archivetune.constants.MiniPlayerSyncedLyricsKey
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

@Composable
internal fun MiniPlayerContentInternal(
    state: PlayerUiState,
    expansionFractionProvider: () -> Float,
    playbackProgress: StateFlow<Long>,
    onAction: (PlayerAction) -> Unit,
    modifier: Modifier = Modifier,
    onMediaAreaClick: () -> Unit,
    isVisible: Boolean = true,
) {
    val (designStyle) = rememberEnumPreference(
        MiniPlayerDesignStyleKey,
        defaultValue = MiniPlayerDesignStyle.NOCTYRA_CAPSULE,
    )
    val (syncedLyricsEnabled) = rememberPreference(
        MiniPlayerSyncedLyricsKey,
        defaultValue = true,
    )

    NoctyraMiniPlayer(
        state = state,
        designStyle = designStyle,
        syncedLyricsEnabled = syncedLyricsEnabled,
        expansionFractionProvider = expansionFractionProvider,
        playbackProgress = playbackProgress,
        onAction = onAction,
        onMediaAreaClick = onMediaAreaClick,
        isVisible = isVisible,
        modifier = modifier,
    )
}
