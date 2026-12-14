/*
 * Noctyra Music v1.16.0 (2026) — Unified Multi-Engine DJ Studio Panes
 * Combines:
 * 1. ChordPlay `AutomixStudioSheet` Dual-Waveform Outgoing × Incoming Cue & Envelope Planner
 * 2. Auris `Automix V2` (Beat-Lock + Entrance Rescore + Vocal-Gate) + `Flow ∞` + `Sing` Vocal Reducer
 * 3. ConvX Live Performance FX Rack (Resonant LPF/HPF Sweep, Sub-Bass Shelf, Echo Tail, Stereo Width, Vinyl Crackle)
 * Licensed under GPL-3.0
 */

package moe.rukamori.archivetune.ui.screens.noctyra

import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.audiodsp.NoctyraLiveAudioDspBus
import moe.rukamori.archivetune.constants.HideAiMusicEnabledKey
import moe.rukamori.archivetune.playback.PlayerConnection
import moe.rukamori.archivetune.ui.main.LocalDatabase
import moe.rukamori.archivetune.utils.rememberPreference
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

// ============================================================================
// 1. CHORDPLAY `AutomixStudioSheet` DUAL-WAVEFORM TRANSITION PLANNER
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "📐 ChordPlay · Automix Studio Planner",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                )
                Text(
                    text = "Dual-Waveform Cue-Out / Cue-In & Equal-Power Crossfade Envelope",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(primary.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text("${overlapSec.roundToInt()}s Mix", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = primary)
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

            // Shaded overlap region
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

                // Outgoing Deck A upper waveform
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

                // Incoming Deck B lower waveform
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

            // Equal-power S-curve overlay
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

        Text("Outgoing Cue-Out Point: −${cueOutSec.roundToInt()}s before end", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                        "Auditioning transition (−${cueOutSec.roundToInt()}s cue-out)!",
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
            Text("▶ Audition Cue-Out Transition Now", fontWeight = FontWeight.Bold)
        }
    }
}

// ============================================================================
// 2. AURIS AUTOMIX V2 + `FLOW ∞` + `SING` VOCAL REDUCER CONSOLE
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
        Text(
            text = "🌊 Auris · Automix V2, Flow ∞ & Sing DSP",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
        )
        Text(
            text = "Beat-Locked Crossfade · Vocal-Gate Anti-Clash · Endless Flow Mix · Karaoke Sing",
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // 1-Tap Auris Flow ∞ Mood Launchers
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            AurisFlowMood.entries.forEach { mood ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .clickable {
                            scope.launch {
                                launchAurisFlowMix(database, playerConnection, mood, hideAi, context)
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Text(mood.label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accent)
                }
            }
        }

        // Auris Sing Real-Time Vocal Suppression Fader
        Text(
            text = "🎤 Auris Sing Lead Vocal Reducer: ${(dsp.vocalSuppression * 100).roundToInt()}%",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
        )
        Slider(
            value = dsp.vocalSuppression,
            onValueChange = { NoctyraLiveAudioDspBus.setVocalSuppression(it) },
            valueRange = 0f..1f,
        )

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Vocal-Gate Mid-Band Ducking", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Prevents two singers clashing during track transitions", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = dsp.aurisVocalGateOnMix,
                onCheckedChange = { NoctyraLiveAudioDspBus.setAurisVocalGateOnMix(it) },
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("🛡️ ChordPlay Hide AI Music Strict Skip", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Filters AI-generated tracks from Flow & DJ mixes", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = hideAi, onCheckedChange = onHideAi)
        }
    }
}

// ============================================================================
// 3. CONVX LIVE DJ PERFORMANCE FX RACK (REAL-TIME EXOPLAYER DSP)
// ============================================================================

@Composable
fun ConvxLiveDjPerformanceFxCard(
    modifier: Modifier = Modifier,
) {
    val dsp by NoctyraLiveAudioDspBus.state.collectAsState()
    val accent = MaterialTheme.colorScheme.primary

    val filterReadout = when {
        dsp.manualFilterKnob < -0.04f -> "LPF Underwater · ${NoctyraLiveAudioDspBus.manualLowPassHz().roundToInt()} Hz"
        dsp.manualFilterKnob > 0.04f -> "HPF Club Riser · ${NoctyraLiveAudioDspBus.manualHighPassHz().roundToInt()} Hz"
        else -> "Bypass · 20 Hz – 20 kHz Flat"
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🎛️ ConvX · Live DJ Filter & Ambience Rack",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                )
                Text(
                    text = filterReadout,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = accent,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.10f))
                    .clickable { NoctyraLiveAudioDspBus.resetAll() }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text("Reset FX", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Text("DJ Resonant Filter Sweep (LPF ← Center → HPF)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = dsp.manualFilterKnob,
            onValueChange = { NoctyraLiveAudioDspBus.setManualFilterKnob(it) },
            valueRange = -1f..1f,
        )

        Text("Sub-Bass Punch (200 Hz Shelf): ${if (dsp.manualBassBoostDb >= 0) "+" else ""}${"%.1f".format(dsp.manualBassBoostDb)} dB", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = dsp.manualBassBoostDb,
            onValueChange = { NoctyraLiveAudioDspBus.setManualBassBoostDb(it) },
            valueRange = -12f..10f,
        )

        Text("SimpMusic × ConvX Echo-Out Tail Send: ${(dsp.manualEchoSend * 100).roundToInt()}%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = dsp.manualEchoSend,
            onValueChange = { NoctyraLiveAudioDspBus.setManualEchoSend(it) },
            valueRange = 0f..0.85f,
        )

        Text("💿 33⅓ RPM Vinyl Dust Crackle Ambience: ${(dsp.vinylCrackleLevel * 100).roundToInt()}%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = dsp.vinylCrackleLevel,
            onValueChange = { NoctyraLiveAudioDspBus.setVinylCrackleLevel(it) },
            valueRange = 0f..1f,
        )
    }
}
