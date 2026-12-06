/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package moe.rukamori.archivetune.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.LyricsAnimationMode
import moe.rukamori.archivetune.constants.LyricsAnimationModeKey
import moe.rukamori.archivetune.constants.MiniPlayerSyncedLyricsKey
import moe.rukamori.archivetune.constants.NetherFlowSubEffect
import moe.rukamori.archivetune.constants.NetherFlowSubEffectKey
import moe.rukamori.archivetune.ui.component.DefaultDialog
import moe.rukamori.archivetune.ui.component.EnumListPreference
import moe.rukamori.archivetune.ui.component.PreferenceEntry
import moe.rukamori.archivetune.ui.component.PreferenceGroup
import moe.rukamori.archivetune.ui.component.SwitchPreference
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

@Composable
internal fun LyricsTextSizeDialog(
    initialTextSize: Float,
    onDismiss: () -> Unit,
    onConfirm: (Float) -> Unit,
) {
    var tempTextSize by remember { mutableFloatStateOf(initialTextSize) }

    DefaultDialog(
        onDismiss = {
            tempTextSize = initialTextSize
            onDismiss()
        },
        buttons = {
            TextButton(
                onClick = { tempTextSize = LyricsContract.RESET_TEXT_SIZE },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(R.string.reset))
            }

            Spacer(modifier = Modifier.weight(1f))

            TextButton(
                onClick = {
                    tempTextSize = initialTextSize
                    onDismiss()
                },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(android.R.string.cancel))
            }
            TextButton(
                onClick = {
                    onConfirm(tempTextSize)
                },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(android.R.string.ok))
            }
        },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = stringResource(R.string.lyrics_text_size),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            Text(
                text = "${tempTextSize.roundToInt()} sp",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            Slider(
                value = tempTextSize,
                onValueChange = { tempTextSize = it },
                valueRange = 16f..36f,
                steps = 19,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
internal fun LyricsLineSpacingDialog(
    initialLineSpacing: Float,
    onDismiss: () -> Unit,
    onConfirm: (Float) -> Unit,
) {
    var tempLineSpacing by remember { mutableFloatStateOf(initialLineSpacing) }

    DefaultDialog(
        onDismiss = {
            tempLineSpacing = initialLineSpacing
            onDismiss()
        },
        buttons = {
            TextButton(
                onClick = { tempLineSpacing = LyricsContract.RESET_LINE_SPACING },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(R.string.reset))
            }

            Spacer(modifier = Modifier.weight(1f))

            TextButton(
                onClick = {
                    tempLineSpacing = initialLineSpacing
                    onDismiss()
                },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(android.R.string.cancel))
            }
            TextButton(
                onClick = {
                    onConfirm(tempLineSpacing)
                },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(android.R.string.ok))
            }
        },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = stringResource(R.string.lyrics_line_spacing),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            Text(
                text = "${String.format("%.1f", tempLineSpacing)}x",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            Slider(
                value = tempLineSpacing,
                onValueChange = { tempLineSpacing = it },
                valueRange = 1.0f..2.0f,
                steps = 19,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
internal fun LyricsDisplaySection(
    lyricsClick: Boolean,
    onLyricsClickChange: (Boolean) -> Unit,
    lyricsScroll: Boolean,
    onLyricsScrollChange: (Boolean) -> Unit,
    lyricsLineBlur: Boolean,
    onLyricsLineBlurChange: (Boolean) -> Unit,
    lyricsTextSize: Float,
    lyricsLineSpacing: Float,
    onOpenTextSizeDialog: () -> Unit,
    onOpenLineSpacingDialog: () -> Unit,
) {
    PreferenceGroup(title = stringResource(R.string.display)) {
        item {
            val (lyricsMode, onLyricsModeChange) = rememberEnumPreference(
                LyricsAnimationModeKey,
                defaultValue = LyricsAnimationMode.AETHER,
            )
            EnumListPreference(
                title = { Text(stringResource(R.string.lyrics_animation_mode_title)) },
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                selectedValue = lyricsMode,
                onValueSelected = onLyricsModeChange,
                valueText = { mode ->
                    when (mode) {
                        LyricsAnimationMode.STANDARD -> stringResource(R.string.lyrics_mode_standard)
                        LyricsAnimationMode.NETHER_FLOW -> stringResource(R.string.lyrics_mode_netherflow)
                        LyricsAnimationMode.AETHER -> stringResource(R.string.lyrics_mode_aether)
                    }
                },
            )
        }

        item {
            val (subEffect, onSubEffectChange) = rememberEnumPreference(
                NetherFlowSubEffectKey,
                defaultValue = NetherFlowSubEffect.WALL,
            )
            EnumListPreference(
                title = { Text(stringResource(R.string.netherflow_sub_effect_title)) },
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                selectedValue = subEffect,
                onValueSelected = onSubEffectChange,
                valueText = { mode ->
                    when (mode) {
                        NetherFlowSubEffect.WALL -> "3D Poster Wall (Default)"
                        NetherFlowSubEffect.TOWER -> "Editorial Poster Tower"
                        NetherFlowSubEffect.LENS -> "Optical Magnifier Lens"
                        NetherFlowSubEffect.POP -> "Poster Stage Pop + Song Map"
                        NetherFlowSubEffect.NEON_SWEEP -> "Legacy Neon Sweep"
                        NetherFlowSubEffect.WAVE_BOB -> "Legacy Wave Bob"
                        NetherFlowSubEffect.SHATTER_SHARDS -> "Legacy Shatter"
                    }
                },
            )
        }

        item {
            val (miniLyrics, onMiniLyricsChange) = rememberPreference(
                MiniPlayerSyncedLyricsKey,
                defaultValue = true,
            )
            SwitchPreference(
                title = { Text(stringResource(R.string.mini_player_synced_lyrics)) },
                description = stringResource(R.string.mini_player_synced_lyrics_desc),
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                checked = miniLyrics,
                onCheckedChange = onMiniLyricsChange,
            )
        }

        item {
            SwitchPreference(
                title = { Text(stringResource(R.string.lyrics_click_change)) },
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                checked = lyricsClick,
                onCheckedChange = onLyricsClickChange,
            )
        }

        item {
            SwitchPreference(
                title = { Text(stringResource(R.string.lyrics_auto_scroll)) },
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                checked = lyricsScroll,
                onCheckedChange = onLyricsScrollChange,
            )
        }

        item {
            SwitchPreference(
                title = { Text(stringResource(R.string.lyrics_line_blur)) },
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                checked = lyricsLineBlur,
                onCheckedChange = onLyricsLineBlurChange,
            )
        }

        item {
            PreferenceEntry(
                title = { Text(stringResource(R.string.lyrics_text_size)) },
                description = "${lyricsTextSize.roundToInt()} sp",
                icon = { Icon(painterResource(R.drawable.text_fields), null) },
                onClick = onOpenTextSizeDialog,
            )
        }

        item {
            PreferenceEntry(
                title = { Text(stringResource(R.string.lyrics_line_spacing)) },
                description = "${String.format("%.1f", lyricsLineSpacing)}x",
                icon = { Icon(painterResource(R.drawable.text_fields), null) },
                onClick = onOpenLineSpacingDialog,
            )
        }
    }
}
