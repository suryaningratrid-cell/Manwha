/*
 * Noctyra Music (2026)
 * Inspired & adapted from SpatialFlow by MythicalSHUB (Apache-2.0) & Mochy-Music (GPL-3.0)
 * Drives Noctyra's native :core:audio-dsp pipeline (SpatialAudioProcessor, EightDAudioProcessor, ReverbAudioProcessor)
 */

@file:OptIn(ExperimentalMaterial3Api::class)

package moe.rukamori.archivetune.ui.screens.noctyra

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.audiodsp.SpatialMode
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.ui.player.visualizer.rememberAudioVisualizerState
import moe.rukamori.archivetune.ui.screens.settings.components.YumaSettingsScaffold
import moe.rukamori.archivetune.ui.settings.SettingsDimensions
import moe.rukamori.archivetune.ui.theme.yumaGlassCard
import moe.rukamori.archivetune.viewmodels.AudioLabViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class SpatialFlowPreset(val label: String) {
    STUDIO("Studio Nearfield"),
    CINEMA("Cinema 360"),
    EIGHT_D_ORBIT("8D Orbit"),
    CATHEDRAL("Cathedral Hall"),
    CONCERT("Concert Arena"),
}

@Composable
fun SpatialFlowScreen(
    navController: NavController,
    viewModel: AudioLabViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val bypassed by viewModel.bypassed.collectAsStateWithLifecycle()
    val playerConnection = LocalPlayerConnection.current
    val isPlaying = playerConnection?.isPlaying?.collectAsStateWithLifecycle()?.value ?: false
    val visState = rememberAudioVisualizerState(active = isPlaying)

    var activePreset by remember { mutableStateOf<SpatialFlowPreset?>(null) }

    fun applyPreset(preset: SpatialFlowPreset) {
        activePreset = preset
        viewModel.setBypassed(false)
        when (preset) {
            SpatialFlowPreset.STUDIO -> {
                viewModel.updateSpatial {
                    it.copy(enabled = true, mode = SpatialMode.Speakers, speakerAngle = 30f, amount = 0.82f, surround = false)
                }
                viewModel.updateReverb {
                    it.copy(enabled = true, mix = 0.16f, roomSize = 0.28f, damping = 0.58f, width = 0.9f)
                }
                viewModel.updateEightD { it.copy(enabled = false) }
            }
            SpatialFlowPreset.CINEMA -> {
                viewModel.updateSpatial {
                    it.copy(enabled = true, mode = SpatialMode.Speakers, speakerAngle = 52f, amount = 1.0f, surround = true)
                }
                viewModel.updateReverb {
                    it.copy(enabled = true, mix = 0.34f, roomSize = 0.68f, damping = 0.42f, width = 1.0f, preDelayMs = 22f)
                }
                viewModel.updateEightD { it.copy(enabled = false) }
            }
            SpatialFlowPreset.EIGHT_D_ORBIT -> {
                viewModel.updateSpatial {
                    it.copy(enabled = true, mode = SpatialMode.Crossfeed, amount = 0.95f, surround = true)
                }
                viewModel.updateEightD {
                    it.copy(enabled = true, rotationSpeedHz = 0.14f, depth = 0.90f, reverbLevel = 0.42f)
                }
                viewModel.updateReverb {
                    it.copy(enabled = true, mix = 0.32f, roomSize = 0.62f, width = 1.0f)
                }
            }
            SpatialFlowPreset.CATHEDRAL -> {
                viewModel.updateSpatial {
                    it.copy(enabled = true, mode = SpatialMode.Speakers, speakerAngle = 45f, amount = 0.92f, surround = true)
                }
                viewModel.updateReverb {
                    it.copy(enabled = true, mix = 0.56f, roomSize = 0.92f, damping = 0.28f, width = 1.0f, preDelayMs = 38f)
                }
                viewModel.updateEightD { it.copy(enabled = false) }
            }
            SpatialFlowPreset.CONCERT -> {
                viewModel.updateSpatial {
                    it.copy(enabled = true, mode = SpatialMode.Speakers, speakerAngle = 60f, amount = 1.0f, surround = true)
                }
                viewModel.updateReverb {
                    it.copy(enabled = true, mix = 0.42f, roomSize = 0.78f, damping = 0.38f, width = 1.0f, preDelayMs = 26f)
                }
                viewModel.updateLoudness {
                    it.copy(enabled = true, boostDb = 3.5f, compression = 0.28f)
                }
                viewModel.updateEightD { it.copy(enabled = false) }
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "spatial_orbit")
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = ((1f / state.eightD.rotationSpeedHz.coerceAtLeast(0.04f)) * 1000f).roundToInt()
                    .coerceIn(1800, 18000),
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "orbit_angle",
    )

    YumaSettingsScaffold(
        title = { Text(stringResource(R.string.spatial_flow_title)) },
        onBackClick = { navController.navigateUp() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Interactive 3D Acoustic Radar Hero Card
            val heroShape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .yumaGlassCard(shape = heroShape)
                    .clip(heroShape),
            ) {
                val primary = MaterialTheme.colorScheme.primary
                val secondary = MaterialTheme.colorScheme.tertiary
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width * 0.5f, size.height * 0.54f)
                    val maxR = size.minDimension * 0.40f
                    val bassPulse = 1f + visState.bassEnergy * 0.18f

                    // Acoustic room rings
                    for (ring in 1..3) {
                        val r = maxR * (ring / 3f) * (0.82f + state.reverb.roomSize * 0.22f)
                        drawCircle(
                            color = primary.copy(alpha = 0.14f + (3 - ring) * 0.05f),
                            radius = r,
                            center = center,
                            style = Stroke(width = 1.3.dp.toPx()),
                        )
                    }

                    // Virtual stereo speaker cones
                    if (state.spatial.enabled) {
                        val spreadRad = (state.spatial.speakerAngle * PI / 180.0).toFloat()
                        val spkDist = maxR * (0.65f + state.spatial.amount * 0.25f)
                        val leftSpk = Offset(
                            center.x - sin(spreadRad) * spkDist,
                            center.y - cos(spreadRad) * spkDist,
                        )
                        val rightSpk = Offset(
                            center.x + sin(spreadRad) * spkDist,
                            center.y - cos(spreadRad) * spkDist,
                        )
                        drawLine(
                            color = primary.copy(alpha = 0.35f),
                            start = center,
                            end = leftSpk,
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = primary.copy(alpha = 0.35f),
                            start = center,
                            end = rightSpk,
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(color = primary, radius = 6.dp.toPx() * bassPulse, center = leftSpk)
                        drawCircle(color = primary, radius = 6.dp.toPx() * bassPulse, center = rightSpk)
                    }

                    // 8D Orbiting Sound Source Satellite
                    if (state.eightD.enabled) {
                        val orbitR = maxR * (0.45f + state.eightD.depth * 0.45f)
                        val sat = Offset(
                            center.x + cos(orbitAngle) * orbitR,
                            center.y + sin(orbitAngle) * orbitR,
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(secondary.copy(alpha = 0.65f), Color.Transparent),
                                center = sat,
                                radius = 24.dp.toPx() * bassPulse,
                            ),
                            radius = 24.dp.toPx() * bassPulse,
                            center = sat,
                        )
                        drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = sat)
                    }

                    // Listener Head Node
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(primary.copy(alpha = 0.55f), Color.Transparent),
                            center = center,
                            radius = 26.dp.toPx() * bassPulse,
                        ),
                        radius = 26.dp.toPx() * bassPulse,
                        center = center,
                    )
                    drawCircle(color = Color.White, radius = 7.dp.toPx(), center = center)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.spatial_flow_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.spatial_flow_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { viewModel.resetAllFx(); activePreset = null }) {
                        Text(stringResource(R.string.reset))
                    }
                }
            }

            // Curated SpatialFlow Presets Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SpatialFlowPreset.entries.forEach { preset ->
                    val selected = activePreset == preset && !bypassed
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                            )
                            .border(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                RoundedCornerShape(50),
                            )
                            .clickable { applyPreset(preset) }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = preset.label,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Spatial Soundstage Card
            SpatialControlCard(
                title = "3D Spatial Soundstage",
                subtitle = "Binaural crossfeed & virtual speaker projection",
                checked = state.spatial.enabled,
                onCheckedChange = { enabled ->
                    viewModel.updateSpatial { it.copy(enabled = enabled) }
                },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SpatialMode.entries.forEach { mode ->
                        val isSel = state.spatial.mode == mode
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f),
                                )
                                .clickable { viewModel.updateSpatial { it.copy(mode = mode) } }
                                .padding(vertical = 8.dp),
                        ) {
                            Text(
                                text = mode.name,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                LabeledSlider(
                    label = "Immersion Width",
                    valueText = "${(state.spatial.amount * 100).roundToInt()}%",
                    value = state.spatial.amount,
                    valueRange = 0f..1.5f,
                    onValueChange = { v -> viewModel.updateSpatial { it.copy(amount = v) } },
                )
                LabeledSlider(
                    label = "Speaker Angle",
                    valueText = "${state.spatial.speakerAngle.roundToInt()}°",
                    value = state.spatial.speakerAngle,
                    valueRange = 15f..75f,
                    onValueChange = { v -> viewModel.updateSpatial { it.copy(speakerAngle = v) } },
                )
            }

            // 8D Orbital Audio Card
            SpatialControlCard(
                title = "8D Orbital Audio",
                subtitle = "Continuous 360° head-tracked azimuth rotation",
                checked = state.eightD.enabled,
                onCheckedChange = { enabled ->
                    viewModel.updateEightD { it.copy(enabled = enabled) }
                },
            ) {
                LabeledSlider(
                    label = "Orbit Speed",
                    valueText = "${"%.2f".format(state.eightD.rotationSpeedHz)} Hz",
                    value = state.eightD.rotationSpeedHz,
                    valueRange = 0.04f..0.50f,
                    onValueChange = { v -> viewModel.updateEightD { it.copy(rotationSpeedHz = v) } },
                )
                LabeledSlider(
                    label = "Orbit Depth",
                    valueText = "${(state.eightD.depth * 100).roundToInt()}%",
                    value = state.eightD.depth,
                    valueRange = 0.1f..1f,
                    onValueChange = { v -> viewModel.updateEightD { it.copy(depth = v) } },
                )
            }

            // Acoustic Room Reverb Card
            SpatialControlCard(
                title = "Acoustic Room & Reverb",
                subtitle = "Reflections, room geometry, and stereo decay",
                checked = state.reverb.enabled,
                onCheckedChange = { enabled ->
                    viewModel.updateReverb { it.copy(enabled = enabled) }
                },
            ) {
                LabeledSlider(
                    label = "Room Size",
                    valueText = "${(state.reverb.roomSize * 100).roundToInt()}%",
                    value = state.reverb.roomSize,
                    valueRange = 0.05f..1f,
                    onValueChange = { v -> viewModel.updateReverb { it.copy(roomSize = v) } },
                )
                LabeledSlider(
                    label = "Wet / Mix",
                    valueText = "${(state.reverb.mix * 100).roundToInt()}%",
                    value = state.reverb.mix,
                    valueRange = 0f..1f,
                    onValueChange = { v -> viewModel.updateReverb { it.copy(mix = v) } },
                )
                LabeledSlider(
                    label = "High Damping",
                    valueText = "${(state.reverb.damping * 100).roundToInt()}%",
                    value = state.reverb.damping,
                    valueRange = 0f..1f,
                    onValueChange = { v -> viewModel.updateReverb { it.copy(damping = v) } },
                )
            }

            // Interactive 3D Stage Room Launcher
            Button(
                onClick = { navController.navigate("settings/audio_lab/stage") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.graphic_eq),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Open Interactive 3D Stage Room")
            }
        }
    }
}

@Composable
private fun SpatialControlCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .yumaGlassCard(shape = shape)
            .clip(shape)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
        if (checked) {
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valueText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
