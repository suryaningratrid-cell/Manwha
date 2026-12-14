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
import moe.rukamori.archivetune.constants.AetherSubMode
import moe.rukamori.archivetune.constants.AetherSubModeKey
import moe.rukamori.archivetune.constants.LyricsAnimationMode
import moe.rukamori.archivetune.constants.LyricsAnimationModeKey
import moe.rukamori.archivetune.constants.MiniPlayerSyncedLyricsKey
import moe.rukamori.archivetune.constants.NetherFlowBackdropKey
import moe.rukamori.archivetune.constants.NetherFlowEdgeStyleKey
import moe.rukamori.archivetune.constants.NetherFlowFontPairKey
import moe.rukamori.archivetune.constants.NetherFlowMoodKey
import moe.rukamori.archivetune.constants.NetherFlowSubEffect
import moe.rukamori.archivetune.constants.NetherFlowSubEffectKey
import moe.rukamori.archivetune.ui.component.DefaultDialog
import moe.rukamori.archivetune.ui.component.EnumListPreference
import moe.rukamori.archivetune.ui.component.ListPreference
import moe.rukamori.archivetune.ui.component.PreferenceEntry
import moe.rukamori.archivetune.ui.component.PreferenceGroup
import moe.rukamori.archivetune.ui.component.SwitchPreference
import moe.rukamori.archivetune.ui.component.lyrics.NetherFlowFontPairNames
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
                        LyricsAnimationMode.LIQUID_GLASS -> "✦ Liquid Glass Music"
                        LyricsAnimationMode.MELO -> "● Melo Full Lyrics"
                        LyricsAnimationMode.AETHER -> stringResource(R.string.lyrics_mode_aether)
                        LyricsAnimationMode.VALEN -> stringResource(R.string.lyrics_mode_valen)
                        LyricsAnimationMode.NETHER_FLOW -> stringResource(R.string.lyrics_mode_netherflow)
                        LyricsAnimationMode.STANDARD -> stringResource(R.string.lyrics_mode_standard)
                    }
                },
            )
        }

        item {
            val context = androidx.compose.ui.platform.LocalContext.current
            val (floatingEnabled) = rememberPreference(
                moe.rukamori.archivetune.constants.FloatingLyricsEnabledKey,
                defaultValue = false,
            )
            SwitchPreference(
                title = { Text(stringResource(R.string.floating_lyrics_enable)) },
                description = stringResource(R.string.floating_lyrics_enable_desc),
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                checked = floatingEnabled,
                onCheckedChange = { enabled ->
                    moe.rukamori.archivetune.floating.FloatingLyricsController
                        .setFloatingLyricsEnabled(context, enabled)
                },
            )
        }

        item {
            val (floatingStyle, onFloatingStyleChange) = rememberEnumPreference(
                moe.rukamori.archivetune.constants.FloatingLyricsStyleKey,
                defaultValue = moe.rukamori.archivetune.constants.FloatingLyricsStyle.MOCHY_BUBBLE,
            )
            EnumListPreference(
                title = { Text(stringResource(R.string.floating_lyrics_style)) },
                icon = { Icon(painterResource(R.drawable.ic_palette), null) },
                selectedValue = floatingStyle,
                onValueSelected = onFloatingStyleChange,
                valueText = { style ->
                    when (style) {
                        moe.rukamori.archivetune.constants.FloatingLyricsStyle.MOCHY_BUBBLE ->
                            stringResource(R.string.floating_lyrics_style_bubble)
                        moe.rukamori.archivetune.constants.FloatingLyricsStyle.CINEMA_GLASS ->
                            stringResource(R.string.floating_lyrics_style_glass)
                    }
                },
            )
        }

        item {
            val (showInApp, onShowInAppChange) = rememberPreference(
                moe.rukamori.archivetune.constants.FloatingLyricsShowInAppKey,
                defaultValue = true,
            )
            SwitchPreference(
                title = { Text(stringResource(R.string.floating_lyrics_show_in_app)) },
                description = stringResource(R.string.floating_lyrics_show_in_app_desc),
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                checked = showInApp,
                onCheckedChange = onShowInAppChange,
            )
        }

        item {
            val (touchLock, onTouchLockChange) = rememberPreference(
                moe.rukamori.archivetune.constants.FloatingLyricsTouchLockKey,
                defaultValue = false,
            )
            SwitchPreference(
                title = { Text(stringResource(R.string.floating_lyrics_touch_lock)) },
                description = stringResource(R.string.floating_lyrics_touch_lock_desc),
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                checked = touchLock,
                onCheckedChange = onTouchLockChange,
            )
        }

        item {
            val (scribbleIntensity, onScribbleIntensityChange) = rememberEnumPreference(
                moe.rukamori.archivetune.constants.ValenScribbleIntensityKey,
                defaultValue = moe.rukamori.archivetune.constants.ValenScribbleIntensity.EXPRESSIVE,
            )
            EnumListPreference(
                title = { Text(stringResource(R.string.valen_scribble_intensity)) },
                icon = { Icon(painterResource(R.drawable.auto_awesome), null) },
                selectedValue = scribbleIntensity,
                onValueSelected = onScribbleIntensityChange,
                valueText = { mode ->
                    when (mode) {
                        moe.rukamori.archivetune.constants.ValenScribbleIntensity.OFF ->
                            stringResource(R.string.valen_scribble_off)
                        moe.rukamori.archivetune.constants.ValenScribbleIntensity.SUBTLE ->
                            stringResource(R.string.valen_scribble_subtle)
                        moe.rukamori.archivetune.constants.ValenScribbleIntensity.EXPRESSIVE ->
                            stringResource(R.string.valen_scribble_expressive)
                        moe.rukamori.archivetune.constants.ValenScribbleIntensity.WILD ->
                            stringResource(R.string.valen_scribble_wild)
                    }
                },
            )
        }

        item {
            val (depthBlur, onDepthBlurChange) = rememberPreference(
                moe.rukamori.archivetune.constants.ValenDepthBlurKey,
                defaultValue = true,
            )
            SwitchPreference(
                title = { Text(stringResource(R.string.valen_depth_blur)) },
                description = stringResource(R.string.valen_depth_blur_desc),
                icon = { Icon(painterResource(R.drawable.auto_awesome), null) },
                checked = depthBlur,
                onCheckedChange = onDepthBlurChange,
            )
        }

        item {
            val (aetherSubMode, onAetherSubModeChange) = rememberEnumPreference(
                AetherSubModeKey,
                defaultValue = AetherSubMode.CONSTELLATIONS,
            )
            EnumListPreference(
                title = { Text("Aether Lyrics Sub-Mode") },
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                selectedValue = aetherSubMode,
                onValueSelected = onAetherSubModeChange,
                valueText = { mode ->
                    when (mode) {
                        AetherSubMode.CONSTELLATIONS -> "✦ Sky Constellations (Star Chart)"
                        AetherSubMode.VERSE -> "¶ Book Serif Verse (AM-Lyrics)"
                        AetherSubMode.CONTINUOUS_LINE -> "✒ Continuous Ink Line (Handwritten)"
                        AetherSubMode.VINYL -> "◎ Vinyl Turntable Stage (33⅓ RPM)"
                    }
                },
            )
        }

        item {
            val (subEffect, onSubEffectChange) = rememberEnumPreference(
                NetherFlowSubEffectKey,
                defaultValue = NetherFlowSubEffect.FLOW,
            )
            EnumListPreference(
                title = { Text(stringResource(R.string.netherflow_sub_effect_title)) },
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                selectedValue = subEffect,
                onValueSelected = onSubEffectChange,
                valueText = { mode ->
                    if (mode.is3DShape) "3D Parametric · ${mode.label}"
                    else "Poster Stage · ${mode.label}"
                },
            )
        }

        item {
            val moodOptions = listOf(
                "Auto", "Ember", "Acid", "Ultra", "Glacier", "Venom", "Midnight Drive",
                "Jade", "Solar", "Rose Quartz", "Blood Moon", "Deep Sea", "Vapor",
                "Lime Noir", "Aurora", "Neon Tokyo", "Sakura", "Inferno", "Mono",
            )
            val (mood, onMoodChange) = rememberPreference(NetherFlowMoodKey, "Auto")
            ListPreference(
                title = { Text("NetherFlow Mood Palette") },
                icon = { Icon(painterResource(R.drawable.ic_palette), null) },
                selectedValue = mood,
                values = moodOptions,
                valueText = { it },
                onValueSelected = onMoodChange,
            )
        }

        item {
            val edgeOptions = listOf("Rim", "Wave", "Bars", "Neon", "Aurora", "Spikes", "Dots", "Frame", "Ripple", "Off")
            val (edge, onEdgeChange) = rememberPreference(NetherFlowEdgeStyleKey, "Rim")
            ListPreference(
                title = { Text("NetherFlow Edge Reactive Frame") },
                icon = { Icon(painterResource(R.drawable.auto_awesome), null) },
                selectedValue = edge,
                values = edgeOptions,
                valueText = { it },
                onValueSelected = onEdgeChange,
            )
        }

        item {
            val (fontPair, onFontPairChange) = rememberPreference(NetherFlowFontPairKey, "Poster")
            ListPreference(
                title = { Text("NetherFlow Font Pair") },
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                selectedValue = fontPair,
                values = NetherFlowFontPairNames,
                valueText = { name ->
                    when (name) {
                        "Poster" -> "Poster · Anton + Instrument Serif"
                        "Vogue" -> "Vogue · Abril Fatface + Playfair"
                        "Vinyl" -> "Vinyl · Space Mono + DM Serif"
                        "Cyber" -> "Cyber · Orbitron + Chakra Petch"
                        "Arcade" -> "Arcade · Press Start 2P + VT323"
                        "Disco" -> "Disco · Unbounded + Kaushan Script"
                        "Deco" -> "Deco · Limelight + Playfair"
                        "Dot" -> "Dot · Monoton + Space Mono"
                        "Neon" -> "Neon · Tilt Neon + Yellowtail (Glow)"
                        "Groove" -> "Groove · Rubik Vinyl + Instrument Serif"
                        "Glitch" -> "Glitch · Rubik Glitch + Space Mono"
                        "Street" -> "Street · Sedgwick Ave + Permanent Marker"
                        "Cinema" -> "Cinema · Cinzel + Cormorant Garamond"
                        "Stencil" -> "Stencil · Black Ops One + Special Elite"
                        "Bubble" -> "Bubble · Bagel Fat One + Pacifico"
                        "Heavy" -> "Heavy · Climate Crisis + Libre Bodoni"
                        "Gothic" -> "Gothic · Pirata One + IM Fell English"
                        "Voxel" -> "Voxel · Nabla 3D + Space Mono"
                        "Hype" -> "Hype · Bungee Spice + Shrikhand"
                        "Glaze" -> "Glaze · Kalnia Glaze + Instrument Serif"
                        "Foil" -> "Foil · Foldit + Space Mono"
                        "Editorial" -> "Editorial · Fraunces + Fraunces Italic"
                        "Marquee" -> "Marquee · Cinzel + Poiret One (Glow)"
                        "Horror" -> "Horror · Nosifer + IM Fell English"
                        "Western" -> "Western · Sancreek + Playfair"
                        "Velvet" -> "Velvet · Playfair + Corinthia"
                        "Zine" -> "Zine · Shantell Sans + Shantell Italic"
                        "Stretch" -> "Stretch · Anybody + Anybody Italic"
                        "Candy" -> "Candy · Sour Gummy + Sour Gummy Italic"
                        "Comic" -> "Comic · Bangers + Permanent Marker"
                        "Mono" -> "Mono · Space Mono + Xanh Mono"
                        "Laser" -> "Laser · Tilt Prism + Chakra Petch (Glow)"
                        "Clean" -> "Clean · Plus Jakarta + Instrument Serif"
                        else -> name
                    }
                },
                onValueSelected = onFontPairChange,
            )
        }

        item {
            val bgOptions = listOf("Aurora", "Lava", "Plasma", "Starfield", "Tunnel", "Off")
            val (backdrop, onBackdropChange) = rememberPreference(NetherFlowBackdropKey, "Aurora")
            ListPreference(
                title = { Text("NetherFlow Backdrop Shader") },
                icon = { Icon(painterResource(R.drawable.auto_awesome), null) },
                selectedValue = backdrop,
                values = bgOptions,
                valueText = { it },
                onValueSelected = onBackdropChange,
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
