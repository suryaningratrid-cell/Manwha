/*
 * Noctyra Music (2026) — Dynamic Island settings.
 * GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.screens.settings.island

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import moe.rukamori.archivetune.constants.NoctyraIslandKaraokeKey
import moe.rukamori.archivetune.constants.NoctyraIslandLyricsKey
import moe.rukamori.archivetune.constants.NoctyraIslandMode
import moe.rukamori.archivetune.constants.NoctyraIslandModeKey
import moe.rukamori.archivetune.constants.NoctyraIslandVideoKey
import moe.rukamori.archivetune.ui.island.NoctyraIslandBridge
import moe.rukamori.archivetune.ui.screens.settings.components.YumaSettingsScaffold
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

@Composable
fun DynamicIslandSettings(navController: NavController) {
    val context = LocalContext.current
    val (mode, setMode) = rememberEnumPreference(NoctyraIslandModeKey, defaultValue = NoctyraIslandMode.IN_APP)
    val (video, setVideo) = rememberPreference(NoctyraIslandVideoKey, defaultValue = true)
    val (lyrics, setLyrics) = rememberPreference(NoctyraIslandLyricsKey, defaultValue = true)
    val (karaoke, setKaraoke) = rememberPreference(NoctyraIslandKaraokeKey, defaultValue = true)
    val canOverlay = remember(mode) { NoctyraIslandBridge.canDrawOverlays(context) }

    YumaSettingsScaffold(
        title = { Text("Dynamic Island") },
        onBackClick = { navController.navigateUp() },
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text(
                "Liquid-glass island with synced lyrics, playback controls and the track's canvas video " +
                    "playing inside it. Tap to expand, double-tap to open the player, long-press for quick settings, " +
                    "drag to move.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            Text("Where to show", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NoctyraIslandMode.entries.forEach { m ->
                    FilterChip(
                        selected = m == mode,
                        onClick = {
                            if (m == NoctyraIslandMode.SYSTEM_WIDE && !NoctyraIslandBridge.canDrawOverlays(context)) {
                                runCatching { context.startActivity(NoctyraIslandBridge.overlayPermissionIntent(context)) }
                            }
                            setMode(m)
                            NoctyraIslandBridge.applyMode(context, m)
                        },
                        label = {
                            Text(
                                when (m) {
                                    NoctyraIslandMode.OFF -> "Off"
                                    NoctyraIslandMode.IN_APP -> "In app"
                                    NoctyraIslandMode.SYSTEM_WIDE -> "Everywhere"
                                },
                            )
                        },
                    )
                }
            }
            if (mode == NoctyraIslandMode.SYSTEM_WIDE && !canOverlay) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Allow \"Display over other apps\" so the island can float over the home screen and other apps. " +
                        "Tap here to open the permission screen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.clickable {
                        runCatching { context.startActivity(NoctyraIslandBridge.overlayPermissionIntent(context)) }
                    },
                )
            }
            Spacer(Modifier.height(16.dp))
            ToggleRow("Play video in the island", "Uses the same canvas videos as the full player", video, setVideo)
            ToggleRow("Synced lyrics", "Show the current lyric line in the island", lyrics, setLyrics)
            ToggleRow("Karaoke sweep", "Word / syllable-timed highlight when available", karaoke, setKaraoke)
            Spacer(Modifier.height(24.dp))
            Text(
                "Credits: BitChord Dynamic Island (Kushagra Singh), HyperIsland (1812z), " +
                    "sampple-korea/dynamicisland, YouPlay Crystal Liquid Glass (Sayan201). GPL-3.0.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
