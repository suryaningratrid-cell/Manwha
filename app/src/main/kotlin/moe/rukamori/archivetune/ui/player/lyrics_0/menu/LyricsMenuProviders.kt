/*
 * YumaPlayer (2026) | Original work by MuwMix / GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.player.lyrics_0.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.PreferredLyricsProvider
import moe.rukamori.archivetune.constants.PreferredLyricsProviderKey
import moe.rukamori.archivetune.lyrics.CandidateState
import moe.rukamori.archivetune.lyrics.LyricsCandidatesManager
import moe.rukamori.archivetune.lyrics.LyricsSyncKind
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.player.player_0.sett.SettingsMenuRow
import moe.rukamori.archivetune.ui.screens.settings.displayName
import moe.rukamori.archivetune.ui.settings.SettingsDimensions
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.LocalArchiveTuneFontFamily
import moe.rukamori.archivetune.utils.rememberPreference

@Composable
internal fun LyricsMenuProviders(
    state: PlayerUiState,
    onAction: (PlayerAction) -> Unit,
    onBack: () -> Unit
) {
    val font = LocalArchiveTuneFontFamily.current
    val playerConnection = LocalPlayerConnection.current
    val mediaMetadata by playerConnection?.mediaMetadata?.collectAsState() ?: remember { mutableStateOf(null) }

    val (currentProviderStr, setProviderStr) = rememberPreference(
        PreferredLyricsProviderKey,
        PreferredLyricsProvider.BETTER_LYRICS.name
    )

    val currentProvider = PreferredLyricsProvider.entries.find { it.name == currentProviderStr }
        ?: PreferredLyricsProvider.BETTER_LYRICS

    // Keep provider order stable while candidate checks finish. The old ranking moved rows
    // during loading, which made the choice list feel like it was jumping under the finger.
    val visibleProviders = PreferredLyricsProvider.entries
    val providerListMaxHeight = (LocalConfiguration.current.screenHeightDp * 0.55f).dp

    val songId = mediaMetadata?.id ?: state.trackUrl
    val title = mediaMetadata?.title ?: state.title
    val artist = mediaMetadata?.artists?.joinToString { it.name } ?: state.artist
    val album = mediaMetadata?.album?.title ?: state.album
    val duration = mediaMetadata?.duration ?: (state.durationMs / 1000).toInt()

    val cachedStates = LyricsCandidatesManager.getCached(songId)

    var providerStates by remember(songId) {
        mutableStateOf(
            cachedStates ?: visibleProviders.associateWith { CandidateState(isChecking = true) }
        )
    }

    LaunchedEffect(songId) {
        if (songId.isBlank() || title.isBlank()) {
            providerStates = visibleProviders.associateWith { CandidateState(isChecking = false) }
            return@LaunchedEffect
        }

        val hasCompletedCache = cachedStates?.values?.none { it.isChecking } == true
        if (hasCompletedCache) {
            return@LaunchedEffect
        }

        visibleProviders.forEach { provider ->
            launch(Dispatchers.IO) {
                val newState = LyricsCandidatesManager.checkCandidate(
                    provider = provider,
                    songId = songId,
                    title = title,
                    artist = artist,
                    album = album,
                    duration = duration,
                )

                LyricsCandidatesManager.updateCache(songId, provider, newState)

                withContext(Dispatchers.Main) {
                    providerStates = providerStates + (provider to newState)
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.lyrics_provider),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = font,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            )

            TextButton(onClick = onBack) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = font,
                )
            }
        }


        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = providerListMaxHeight),
            verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SegmentedItemGap),
        ) {
            items(visibleProviders, key = { it.name }) { provider ->
                val isSelected = currentProvider == provider
                val providerState = providerStates[provider] ?: CandidateState(isChecking = false)

                val subtitle = when {
                    isSelected -> stringResource(R.string.lyrics_provider_active)
                    providerState.isChecking -> stringResource(R.string.lyrics_provider_checking)
                    providerState.lyrics != null -> stringResource(R.string.lyrics_provider_found)
                    else -> stringResource(R.string.lyrics_provider_not_found)
                }

                SettingsMenuRow(
                    title = provider.displayName(),
                    subtitle = subtitle,
                    iconResId = if (isSelected) R.drawable.check else R.drawable.queue_music,
                    onClick = {
                        setProviderStr(provider.name)
                        val lyrics = providerState.lyrics
                        if (lyrics != null && songId.isNotBlank()) {
                            onAction(PlayerAction.ApplyLyrics(songId, lyrics))
                        } else {
                            onAction(PlayerAction.SearchLyrics)
                        }
                        onBack()
                    },
                    index = 0,
                    count = 1,
                    trailingContent = {
                        if (providerState.isChecking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        } else if (providerState.syncKind != LyricsSyncKind.NONE) {
                            val badgeLabel = when (providerState.syncKind) {
                                LyricsSyncKind.WORD -> "SYNCED"
                                LyricsSyncKind.LINE -> "LRC"
                                else -> "PLAIN"
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when (providerState.syncKind) {
                                            LyricsSyncKind.WORD -> MaterialTheme.colorScheme.primaryContainer
                                            LyricsSyncKind.LINE -> MaterialTheme.colorScheme.secondaryContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = badgeLabel,
                                    color = when (providerState.syncKind) {
                                        LyricsSyncKind.WORD -> MaterialTheme.colorScheme.onPrimaryContainer
                                        LyricsSyncKind.LINE -> MaterialTheme.colorScheme.onSecondaryContainer
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = font,
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}

