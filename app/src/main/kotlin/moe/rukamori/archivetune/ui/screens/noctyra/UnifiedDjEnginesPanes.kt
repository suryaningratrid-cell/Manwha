/*
 * Noctyra Music — Authentic Quad-Engine DJ Studio Panes (GPL-3.0-or-later)
 * Combines 1:1 upstream engines:
 * 1. code4nigel/ChordPlay (`AutomixStudioSheet`) + EchoMusicApp/Echo-Music (`CrossmixStyles.kt`)
 * 2. OreoMuncher45/Auris (`Automix V2` + `FlowScreen` + 3-Method `SingEngine`)
 * 3. cosmictaserdev-creator/Convx (`DjFilterAudioProcessor` + `DjAmbiencePrograms.kt` DelayType)
 */

package moe.rukamori.archivetune.ui.screens.noctyra

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.audiodsp.AurisSingMethod
import moe.rukamori.archivetune.audiodsp.ConvxDelayType
import moe.rukamori.archivetune.audiodsp.NoctyraLiveAudioDspBus
import moe.rukamori.archivetune.constants.HideAiMusicEnabledKey
import moe.rukamori.archivetune.playback.PlayerConnection
import moe.rukamori.archivetune.ui.main.LocalDatabase
import moe.rukamori.archivetune.utils.rememberPreference
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Ported from `EchoMusicApp/Echo-Music` (`CrossmixStyles.kt` / `FxParams`).
 */
enum class EchoCrossmixStyle(
    val title: String,
    val filterKnob: Float,
    val bassDb: Float,
    val echoWet: Float,
) {
    SILK_BLEND("SilkBlend", 0f, 0f, 0f),
    BASS_SWAP("BassSwap", 0f, -6f, 0f),
    FILTER_SWEEP("FilterSweep", -0.62f, 0f, 0.14f),
    HIGH_PASS_LIFT("HighPassLift", 0.58f, -4f, 0.18f),
    DUB_THROW("DubThrow", -0.24f, 2f, 0.52f),
    HARMONIC_GLIDE("HarmonicGlide", 0f, 1.5f, 0.22f),
}

// ============================================================================
// 1. CHORDPLAY `AutomixStudioSheet` + ECHO-MUSIC `CrossmixStyles`
// ============================================================================

@Composable
fun ChordPlayAutomixWaveformCard(
    outgoingTitle: String,
    incomingTitle: String,
    overlapSec: Float,
    onOverlapChange: (Float) -> Unit,
    playerConnection: PlayerConnection?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var cueOutSec by remember { mutableFloatStateOf(8f) }
    var cueInSec by remember { mutableFloatStateOf(2f) }
    var selectedCrossmix by remember { mutableStateOf(EchoCrossmixStyle.SILK_BLEND) }
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, primary.copy(alpha = 0.28f), RoundedCornerShape(24.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ChordPlay · Automix & CrossmixStyles",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "Dual-Waveform Cue-Out / Cue-In · Equal-Power Crossfade",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = primary.copy(alpha = 0.18f),
            ) {
                Text(
                    text = "${overlapSec.roundToInt()}s Mix",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        // CrossmixStyles selector (`EchoMusicApp/Echo-Music`)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EchoCrossmixStyle.entries.forEach { style ->
                FilterChip(
                    selected = selectedCrossmix == style,
                    onClick = {
                        selectedCrossmix = style
                        NoctyraLiveAudioDspBus.setManualFilterKnob(style.filterKnob)
                        NoctyraLiveAudioDspBus.setManualBassBoostDb(style.bassDb)
                        NoctyraLiveAudioDspBus.setManualEchoSend(style.echoWet)
                    },
                    label = { Text(style.title, style = MaterialTheme.typography.labelMedium) },
                )
            }
        }

        // Dual-Waveform + Crossfade Envelope Canvas
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0A0D14))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
                .padding(10.dp),
        ) {
            val bars = 44
            val barW = size.width / bars
            val midY = size.height / 2f
            val mixStartFrac = (1f - (cueOutSec / 20f)).coerceIn(0.20f, 0.72f)
            val mixEndFrac = (mixStartFrac + (overlapSec / 24f)).coerceIn(mixStartFrac + 0.12f, 0.94f)

            drawRect(
                color = primary.copy(alpha = 0.12f),
                topLeft = Offset(size.width * mixStartFrac, 0f),
                size = Size(size.width * (mixEndFrac - mixStartFrac), size.height),
            )

            val outSeed = abs(outgoingTitle.hashCode())
            val inSeed = abs(incomingTitle.hashCode())
            for (i in 0 until bars) {
                val frac = i.toFloat() / bars
                val x = i * barW + barW * 0.18f
                val w = barW * 0.64f

                if (frac <= mixEndFrac) {
                    val env = if (frac < mixStartFrac) 1f else (1f - (frac - mixStartFrac) / (mixEndFrac - mixStartFrac)).coerceIn(0.08f, 1f)
                    val amp = (0.28f + 0.68f * abs(sin((i + outSeed % 17) * 0.63f))) * env
                    val h = (midY * 0.86f) * amp
                    drawRoundRect(
                        color = primary.copy(alpha = 0.85f),
                        topLeft = Offset(x, midY - h),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                    )
                }

                if (frac >= mixStartFrac - (cueInSec / 30f)) {
                    val env = when {
                        frac < mixStartFrac -> 0.22f
                        frac < mixEndFrac -> ((frac - mixStartFrac) / (mixEndFrac - mixStartFrac)).coerceIn(0.15f, 1f)
                        else -> 1f
                    }
                    val amp = (0.28f + 0.68f * abs(sin((i + inSeed % 23) * 0.71f))) * env
                    val h = (midY * 0.86f) * amp
                    drawRoundRect(
                        color = secondary.copy(alpha = 0.85f),
                        topLeft = Offset(x, midY + 2.dp.toPx()),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                    )
                }
            }

            val outCurve = Path().apply {
                moveTo(0f, size.height * 0.16f)
                lineTo(size.width * mixStartFrac, size.height * 0.16f)
                cubicTo(
                    size.width * ((mixStartFrac + mixEndFrac) * 0.5f),
                    size.height * 0.16f,
                    size.width * ((mixStartFrac + mixEndFrac) * 0.5f),
                    size.height * 0.88f,
                    size.width * mixEndFrac,
                    size.height * 0.88f,
                )
            }
            drawPath(outCurve, color = Color.White.copy(alpha = 0.70f), style = Stroke(width = 2.dp.toPx()))
        }

        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("OUT: $outgoingTitle", fontSize = 11.sp, color = primary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Text("IN: $incomingTitle", fontSize = 11.sp, color = secondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        }

        Text("Outgoing Cue-Out Point: -${cueOutSec.roundToInt()}s before end", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Slider(value = cueOutSec, onValueChange = { cueOutSec = it }, valueRange = 2f..18f)

        Text("Incoming Cue-In Trim: +${cueInSec.roundToInt()}s intro skip", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Slider(value = cueInSec, onValueChange = { cueInSec = it }, valueRange = 0f..14f)

        Button(
            onClick = {
                onOverlapChange(overlapSec)
                val p = playerConnection?.player
                if (p != null && p.duration > 15_000L) {
                    val jumpPos = (p.duration - (cueOutSec * 1000L).toLong()).coerceAtLeast(0L)
                    p.seekTo(jumpPos)
                    Toast.makeText(
                        context,
                        "Auditioning ${selectedCrossmix.title} (-${cueOutSec.roundToInt()}s cue-out)",
                        Toast.LENGTH_SHORT,
                    ).show()
                } else {
                    playerConnection?.player?.seekToNext()
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primary),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Audition Cue-Out Transition", fontWeight = FontWeight.SemiBold)
        }
    }
}

// ============================================================================
// 2. AURIS AUTOMIX V2 + `FLOW ∞` + 3-METHOD `SING` VOCAL ENGINE
// ============================================================================

@Composable
fun AurisAutomixV2AndFlowCard(
    playerConnection: PlayerConnection?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val database = LocalDatabase.current
    val scope = rememberCoroutineScope()
    val dsp by NoctyraLiveAudioDspBus.state.collectAsState()
    val (hideAi, onHideAi) = rememberPreference(HideAiMusicEnabledKey, false)
    val accent = MaterialTheme.colorScheme.primary

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AllInclusive, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = "Auris · Automix V2, Flow & Sing",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "Original · Band-Limited LR24 · Voice Gate Autocorrelation VAD",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Flow Mood Launchers (`FlowModels.kt`)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            AurisFlowMood.entries.forEach { mood ->
                Surface(
                    onClick = {
                        scope.launch {
                            launchAurisFlowMix(database, playerConnection, mood, hideAi, context)
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = accent.copy(alpha = 0.14f),
                    border = BorderStroke(0.75.dp, accent.copy(alpha = 0.40f)),
                ) {
                    Text(
                        text = mood.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
        }

        // 3-Method `SingMethod` selector (`OreoMuncher45/Auris`)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AurisSingMethod.entries.forEach { m ->
                val selected = dsp.singMethod == m
                Surface(
                    onClick = { NoctyraLiveAudioDspBus.setSingMethod(m) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) accent.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, if (selected) accent else Color.White.copy(alpha = 0.10f)),
                ) {
                    Text(
                        text = when (m) {
                            AurisSingMethod.ORIGINAL -> "Original"
                            AurisSingMethod.BAND_LIMITED -> "Band-limited"
                            AurisSingMethod.VOICE_GATE -> "Voice Gate"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
            }
        }

        Text(
            text = "Auris Sing Vocal Cut: ${(dsp.vocalSuppression * 100).roundToInt()}%",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Slider(
            value = dsp.vocalSuppression,
            onValueChange = { NoctyraLiveAudioDspBus.setVocalSuppression(it) },
            valueRange = 0f..1f,
        )

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Vocal-Gate Mid-Band Ducking", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Prevents two singers clashing during crossfade", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = dsp.aurisVocalGateOnMix,
                onCheckedChange = { NoctyraLiveAudioDspBus.setAurisVocalGateOnMix(it) },
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("ChordPlay Hide AI Music", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Filters Suno, Udio, Boomy & AI covers", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = hideAi, onCheckedChange = onHideAi)
        }
    }
}

// ============================================================================
// 3. CONVX `DjFilterAudioProcessor` & `DjAmbiencePrograms` LIVE RACK
// ============================================================================

@Composable
fun ConvxLiveDjPerformanceFxCard(
    modifier: Modifier = Modifier,
) {
    val dsp by NoctyraLiveAudioDspBus.state.collectAsState()
    val accent = MaterialTheme.colorScheme.primary

    val filterReadout = when {
        dsp.manualFilterKnob < -0.04f -> "LPF · ${NoctyraLiveAudioDspBus.manualLowPassHz().roundToInt()} Hz"
        dsp.manualFilterKnob > 0.04f -> "HPF · ${NoctyraLiveAudioDspBus.manualHighPassHz().roundToInt()} Hz"
        else -> "Bypass · 20 Hz - 20 kHz"
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.Tune, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ConvX · DjFilter & Ambience Programs",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "$filterReadout · Delay: ${dsp.convxDelayType.label}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = accent,
                )
            }
            Surface(
                onClick = { NoctyraLiveAudioDspBus.resetAll() },
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.08f),
            ) {
                Text(
                    text = "Reset",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        // Verbatim `ConvxDelayType` selector (`DjAmbiencePrograms.kt`)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ConvxDelayType.entries.forEach { mode ->
                FilterChip(
                    selected = dsp.convxDelayType == mode,
                    onClick = { NoctyraLiveAudioDspBus.setConvxDelayType(mode) },
                    label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                )
            }
        }

        Text("DJ Resonant Filter Sweep (LPF <- Center -> HPF)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = dsp.manualFilterKnob,
            onValueChange = { NoctyraLiveAudioDspBus.setManualFilterKnob(it) },
            valueRange = -1f..1f,
        )

        Text("Sub-Bass Shelf (200 Hz): ${if (dsp.manualBassBoostDb >= 0) "+" else ""}${"%.1f".format(dsp.manualBassBoostDb)} dB", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = dsp.manualBassBoostDb,
            onValueChange = { NoctyraLiveAudioDspBus.setManualBassBoostDb(it) },
            valueRange = -12f..10f,
        )

        Text("ConvX ${dsp.convxDelayType.label} Delay Send: ${(dsp.manualEchoSend * 100).roundToInt()}%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = dsp.manualEchoSend,
            onValueChange = { NoctyraLiveAudioDspBus.setManualEchoSend(it) },
            valueRange = 0f..0.85f,
        )

        Text("33 1/3 RPM Vinyl Dust Crackle: ${(dsp.vinylCrackleLevel * 100).roundToInt()}%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = dsp.vinylCrackleLevel,
            onValueChange = { NoctyraLiveAudioDspBus.setVinylCrackleLevel(it) },
            valueRange = 0f..1f,
        )
    }
}
