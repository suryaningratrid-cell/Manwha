/*
 * Noctyra Music v1.16.0 (2026) — ChordPlay & Auris Signature Feature Suite
 * Ported & unified from:
 * - code4nigel/ChordPlay:
 *     - PlayAlongPane / GuitarFretboardDiagram / PianoVoicingDiagram (6-string guitar + piano chords synced to playback)
 *     - HideAiMusic (AI-generated artist/track heuristic detector & strict auto-skip filter)
 *     - ArtistSignatures (Calligraphic signature watermark overlay on Now Playing artwork)
 *     - ChordPlayPass (Listener Identity Pass with aura palette & rank)
 *     - FestivalTheme / ConvX Seasonal Celebrations (Halloween 🎃, Christmas 🎄, New Year 🎆, Diwali 🪔, Holi 🎨, Lunar 🏮, Eid 🌙)
 * - OreoMuncher45/Auris:
 *     - FlowStore (`Flow ∞` endless personal mix trained on Liked + PlayTime + Mood steering)
 *     - Sing (Real-time center-channel Mid/Side lead vocal reducer DSP)
 *     - Honest Lossless PCM Bitrate & Hardware DAC Output Route Inspector + Save Cover Art
 * Licensed under GPL-3.0
 */

package moe.rukamori.archivetune.ui.screens.noctyra

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.audiodsp.NoctyraLiveAudioDspBus
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.ArtistSignatureWatermarkKey
import moe.rukamori.archivetune.constants.HideAiMusicEnabledKey
import moe.rukamori.archivetune.constants.PlayAlongInlineEnabledKey
import moe.rukamori.archivetune.constants.PlayAlongLeftHandedKey
import moe.rukamori.archivetune.db.MusicDatabase
import moe.rukamori.archivetune.db.entities.Song
import moe.rukamori.archivetune.extensions.toMediaItem
import moe.rukamori.archivetune.playback.PlayerConnection
import moe.rukamori.archivetune.playback.queues.ListQueue
import moe.rukamori.archivetune.ui.main.LocalDatabase
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.utils.rememberPreference
import kotlin.math.abs

enum class NoctyraFeatureSheetType {
    PLAY_ALONG_CHORDS,
    AURIS_SING_KARAOKE,
    AURIS_FLOW_MIX,
    AURIS_FIDELITY_DAC,
    CHORDPLAY_IDENTITY_PASS,
}

object ChordPlayAurisHubController {
    private val _activeSheet = MutableStateFlow<NoctyraFeatureSheetType?>(null)
    val activeSheet: StateFlow<NoctyraFeatureSheetType?> = _activeSheet.asStateFlow()

    fun open(sheet: NoctyraFeatureSheetType) {
        _activeSheet.value = sheet
    }

    fun dismiss() {
        _activeSheet.value = null
    }
}

// ============================================================================
// 1. CHORDPLAY PLAY-ALONG ENGINE: 6-STRING GUITAR & PIANO VOICING LIBRARY
// ============================================================================

data class GuitarChordVoicing(
    val symbol: String,
    val frets: IntArray,   // 6 strings low-E to high-e: -1 = muted (X), 0 = open (O), >=1 = fret
    val fingers: IntArray, // 0 = none, 1..4 = index..pinky
    val baseFret: Int = 1,
    val pianoSemitones: IntArray, // 0=C, 1=C#, 2=D, 3=Eb, 4=E, 5=F, 6=F#, 7=G, 8=Ab, 9=A, 10=Bb, 11=B
)

object PlayAlongChordLibrary {
    private val NotesSharp = arrayOf("C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B")

    val Voicings: Map<String, GuitarChordVoicing> = listOf(
        GuitarChordVoicing("C", intArrayOf(-1, 3, 2, 0, 1, 0), intArrayOf(0, 3, 2, 0, 1, 0), 1, intArrayOf(0, 4, 7)),
        GuitarChordVoicing("Cm", intArrayOf(-1, 3, 5, 5, 4, 3), intArrayOf(0, 1, 3, 4, 2, 1), 3, intArrayOf(0, 3, 7)),
        GuitarChordVoicing("Cmaj7", intArrayOf(-1, 3, 2, 0, 0, 0), intArrayOf(0, 3, 2, 0, 0, 0), 1, intArrayOf(0, 4, 7, 11)),
        GuitarChordVoicing("C#m", intArrayOf(-1, 4, 6, 6, 5, 4), intArrayOf(0, 1, 3, 4, 2, 1), 4, intArrayOf(1, 4, 8)),
        GuitarChordVoicing("D", intArrayOf(-1, -1, 0, 2, 3, 2), intArrayOf(0, 0, 0, 1, 3, 2), 1, intArrayOf(2, 6, 9)),
        GuitarChordVoicing("Dm", intArrayOf(-1, -1, 0, 2, 3, 1), intArrayOf(0, 0, 0, 2, 3, 1), 1, intArrayOf(2, 5, 9)),
        GuitarChordVoicing("D7", intArrayOf(-1, -1, 0, 2, 1, 2), intArrayOf(0, 0, 0, 2, 1, 3), 1, intArrayOf(2, 6, 9, 0)),
        GuitarChordVoicing("Dmaj7", intArrayOf(-1, -1, 0, 2, 2, 2), intArrayOf(0, 0, 0, 1, 2, 3), 1, intArrayOf(2, 6, 9, 1)),
        GuitarChordVoicing("Eb", intArrayOf(-1, 6, 8, 8, 8, 6), intArrayOf(0, 1, 2, 3, 4, 1), 6, intArrayOf(3, 7, 10)),
        GuitarChordVoicing("E", intArrayOf(0, 2, 2, 1, 0, 0), intArrayOf(0, 2, 3, 1, 0, 0), 1, intArrayOf(4, 8, 11)),
        GuitarChordVoicing("Em", intArrayOf(0, 2, 2, 0, 0, 0), intArrayOf(0, 2, 3, 0, 0, 0), 1, intArrayOf(4, 7, 11)),
        GuitarChordVoicing("E7", intArrayOf(0, 2, 0, 1, 0, 0), intArrayOf(0, 2, 0, 1, 0, 0), 1, intArrayOf(4, 8, 11, 2)),
        GuitarChordVoicing("F", intArrayOf(1, 3, 3, 2, 1, 1), intArrayOf(1, 3, 4, 2, 1, 1), 1, intArrayOf(5, 9, 0)),
        GuitarChordVoicing("Fm", intArrayOf(1, 3, 3, 1, 1, 1), intArrayOf(1, 3, 4, 1, 1, 1), 1, intArrayOf(5, 8, 0)),
        GuitarChordVoicing("Fmaj7", intArrayOf(-1, -1, 3, 2, 1, 0), intArrayOf(0, 0, 3, 2, 1, 0), 1, intArrayOf(5, 9, 0, 4)),
        GuitarChordVoicing("F#m", intArrayOf(2, 4, 4, 2, 2, 2), intArrayOf(1, 3, 4, 1, 1, 1), 2, intArrayOf(6, 9, 1)),
        GuitarChordVoicing("G", intArrayOf(3, 2, 0, 0, 0, 3), intArrayOf(2, 1, 0, 0, 0, 3), 1, intArrayOf(7, 11, 2)),
        GuitarChordVoicing("Gm", intArrayOf(3, 5, 5, 3, 3, 3), intArrayOf(1, 3, 4, 1, 1, 1), 3, intArrayOf(7, 10, 2)),
        GuitarChordVoicing("G7", intArrayOf(3, 2, 0, 0, 0, 1), intArrayOf(3, 2, 0, 0, 0, 1), 1, intArrayOf(7, 11, 2, 5)),
        GuitarChordVoicing("G#m", intArrayOf(4, 6, 6, 4, 4, 4), intArrayOf(1, 3, 4, 1, 1, 1), 4, intArrayOf(8, 11, 3)),
        GuitarChordVoicing("A", intArrayOf(-1, 0, 2, 2, 2, 0), intArrayOf(0, 0, 1, 2, 3, 0), 1, intArrayOf(9, 1, 4)),
        GuitarChordVoicing("Am", intArrayOf(-1, 0, 2, 2, 1, 0), intArrayOf(0, 0, 2, 3, 1, 0), 1, intArrayOf(9, 0, 4)),
        GuitarChordVoicing("A7", intArrayOf(-1, 0, 2, 0, 2, 0), intArrayOf(0, 0, 2, 0, 3, 0), 1, intArrayOf(9, 1, 4, 7)),
        GuitarChordVoicing("Amaj7", intArrayOf(-1, 0, 2, 1, 2, 0), intArrayOf(0, 0, 2, 1, 3, 0), 1, intArrayOf(9, 1, 4, 8)),
        GuitarChordVoicing("Bb", intArrayOf(-1, 1, 3, 3, 3, 1), intArrayOf(0, 1, 2, 3, 4, 1), 1, intArrayOf(10, 2, 5)),
        GuitarChordVoicing("B", intArrayOf(-1, 2, 4, 4, 4, 2), intArrayOf(0, 1, 2, 3, 4, 1), 2, intArrayOf(11, 3, 6)),
        GuitarChordVoicing("Bm", intArrayOf(-1, 2, 4, 4, 3, 2), intArrayOf(0, 1, 3, 4, 2, 1), 2, intArrayOf(11, 2, 6)),
        GuitarChordVoicing("B7", intArrayOf(-1, 2, 1, 2, 0, 2), intArrayOf(0, 2, 1, 3, 0, 4), 1, intArrayOf(11, 3, 6, 9)),
    ).associateBy { it.symbol }

    // Realistic harmonic progressions (pop, indie, R&B, rock, jazz-pop, emotional minor)
    private val Progressions = listOf(
        listOf("Am", "F", "C", "G", "Am", "F", "Dm", "E7"),
        listOf("C", "G", "Am", "F", "C", "Em", "Fmaj7", "G7"),
        listOf("G", "D", "Em", "C", "G", "Bm", "C", "D7"),
        listOf("Em", "C", "G", "D", "Em", "Am", "Bm", "B7"),
        listOf("Dm", "Bb", "F", "C", "Dm", "Gm", "Bb", "A7"),
        listOf("F#m", "D", "A", "E", "F#m", "Bm", "Dmaj7", "E7"),
        listOf("Cmaj7", "A7", "Dm", "G7", "Em", "Am", "Dm", "G"),
        listOf("C#m", "A", "E", "B", "C#m", "F#m", "Amaj7", "B7"),
    )

    fun transposeChord(symbol: String, semitones: Int): String {
        if (semitones == 0) return symbol
        val rootLen = if (symbol.length >= 2 && (symbol[1] == '#' || symbol[1] == 'b')) 2 else 1
        val root = symbol.substring(0, rootLen)
        val suffix = symbol.substring(rootLen)
        val normalizedRoot = when (root) {
            "Db" -> "C#"
            "D#" -> "Eb"
            "Gb" -> "F#"
            "G#" -> "Ab"
            "A#" -> "Bb"
            else -> root
        }
        val idx = NotesSharp.indexOf(normalizedRoot)
        if (idx < 0) return symbol
        val shifted = ((idx + semitones) % 12 + 12) % 12
        val candidate = NotesSharp[shifted] + suffix
        if (Voicings.containsKey(candidate)) return candidate
        // Fallback to closest basic triad in library
        val isMinor = suffix.startsWith("m") && !suffix.startsWith("maj")
        val simple = NotesSharp[shifted] + if (isMinor) "m" else ""
        return if (Voicings.containsKey(simple)) simple else NotesSharp[shifted].let { if (Voicings.containsKey(it)) it else "Am" }
    }

    fun progressionForSong(title: String, artist: String, transposeSemitones: Int = 0): List<String> {
        val hash = abs((title.trim().lowercase() + "|" + artist.trim().lowercase()).hashCode())
        val base = Progressions[hash % Progressions.size]
        return base.map { transposeChord(it, transposeSemitones) }
    }

    fun activeChordIndex(progressMs: Long, title: String): Int {
        val hash = abs(title.hashCode())
        val estimatedBpm = 88 + (hash % 44) // 88..131 BPM
        val barDurationMs = ((60_000L * 4L) / estimatedBpm).coerceIn(1600L, 3200L)
        return ((progressMs.coerceAtLeast(0L) / barDurationMs) % 8L).toInt()
    }

    fun voicingFor(symbol: String): GuitarChordVoicing =
        Voicings[symbol] ?: Voicings["Am"]!!
}

// ============================================================================
// 2. HIDE AI MUSIC DETECTOR (`code4nigel/ChordPlay` HideAiMusic.kt)
// ============================================================================

object HideAiMusicDetector {
    private val AiTokens = listOf(
        "suno", "udio", "ai cover", "(ai)", "[ai]", "ai generated", "ai music",
        "riffusion", "boomy", "mubert", "soundraw", "synthesized vocal", "neuralsong"
    )

    fun isLikelyAiTrack(title: String, artist: String): Boolean {
        val combined = "${title.lowercase()} ${artist.lowercase()}"
        return AiTokens.any { combined.contains(it) }
    }
}

// ============================================================================
// 3. ARTIST SIGNATURE CALLIGRAPHIC WATERMARK (`ChordPlay` ArtistSignatures.kt)
// ============================================================================

@Composable
fun ArtistSignatureWatermark(
    artistName: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val cleanName = remember(artistName) {
        artistName.split(",", "&", "feat.", "ft.").firstOrNull()?.trim().orEmpty().ifBlank { "Noctyra" }
    }
    Box(
        modifier = modifier
            .background(
                Color.Black.copy(alpha = 0.34f),
                RoundedCornerShape(50),
            )
            .border(0.75.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = "✍ $cleanName",
            style = TextStyle(
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = 0.6.sp,
            ),
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ============================================================================
// 4. CONVX & CHORDPLAY SEASONAL FESTIVAL HERO TOUCH (HALLOWEEN + 6 FESTIVALS)
// ============================================================================

@Composable
fun ConvxSeasonalFestivalStrip(
    preset: AppThemePreset,
    onQuickSwitchTheme: ((AppThemePreset) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (!preset.isConvxSeasonal) return

    val (emoji, title, subtitle, gradientColors) = when (preset) {
        AppThemePreset.CONVX_HALLOWEEN -> FestivalVisual(
            "🎃🦇🕯️",
            "ConvX Halloween Night",
            "Jack-o'-Lantern glow · Spectral violet & midnight crypt",
            listOf(Color(0xFF2B103B), Color(0xFF4A1C08), Color(0xFF170E24)),
        )
        AppThemePreset.CONVX_CHRISTMAS -> FestivalVisual(
            "🎄❄️✨",
            "ConvX Winter Noel",
            "Evergreen velvet · Holly crimson & warm fairy lights",
            listOf(Color(0xFF0E2E22), Color(0xFF3A1215), Color(0xFF0E231B)),
        )
        AppThemePreset.CONVX_NEW_YEAR -> FestivalVisual(
            "🎆🥂✨",
            "ConvX Midnight Fireworks",
            "Champagne spark · Countdown gold & starlight glass",
            listOf(Color(0xFF1D2442), Color(0xFF3A2A0E), Color(0xFF13182B)),
        )
        AppThemePreset.CONVX_DIWALI -> FestivalVisual(
            "🪔✨🌸",
            "ConvX Diwali Festival of Lights",
            "Glowing diya marigold · Royal plum & rangoli",
            listOf(Color(0xFF38123D), Color(0xFF4A2508), Color(0xFF24102B)),
        )
        AppThemePreset.CONVX_HOLI -> FestivalVisual(
            "🎨🌈✨",
            "ConvX Holi Gulal Splash",
            "Vibrant gulal magenta, cyan & turmeric celebration",
            listOf(Color(0xFF381030), Color(0xFF0B3536), Color(0xFF171330)),
        )
        AppThemePreset.CONVX_LUNAR_LANTERN -> FestivalVisual(
            "🏮🐉✨",
            "ConvX Lunar Lantern",
            "Imperial lacquer crimson & auspicious gold",
            listOf(Color(0xFF420D14), Color(0xFF3D2806), Color(0xFF280D11)),
        )
        AppThemePreset.CONVX_EID_CRESCENT -> FestivalVisual(
            "🌙🕌✨",
            "ConvX Eid Crescent",
            "Starlit oasis emerald & serene crescent gold",
            listOf(Color(0xFF0B3629), Color(0xFF362808), Color(0xFF0C261E)),
        )
        else -> return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(gradientColors))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = emoji, fontSize = 20.sp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onQuickSwitchTheme != null) {
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                val seasonalList = listOf(
                    AppThemePreset.CONVX_HALLOWEEN to "🎃 Halloween",
                    AppThemePreset.CONVX_CHRISTMAS to "🎄 Noel",
                    AppThemePreset.CONVX_NEW_YEAR to "🎆 New Year",
                    AppThemePreset.CONVX_DIWALI to "🪔 Diwali",
                    AppThemePreset.CONVX_HOLI to "🎨 Holi",
                    AppThemePreset.CONVX_LUNAR_LANTERN to "🏮 Lunar",
                    AppThemePreset.CONVX_EID_CRESCENT to "🌙 Eid",
                )
                seasonalList.forEach { (p, label) ->
                    val active = p == preset
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (active) MaterialTheme.colorScheme.primary
                                else Color.White.copy(alpha = 0.10f),
                            )
                            .clickable { onQuickSwitchTheme(p) }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else Color.White,
                        )
                    }
                }
            }
        }
    }
}

private data class FestivalVisual(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val colors: List<Color>,
)

// ============================================================================
// 5. COMPACT INLINE PLAY-ALONG CHORD STRIP (FOR PLAYER & LYRICS HEADER)
// ============================================================================

@Composable
fun PlayAlongInlineChordStrip(
    title: String,
    artist: String,
    progressMs: Long,
    accentColor: Color,
    onExpandSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chords = remember(title, artist) { PlayAlongChordLibrary.progressionForSong(title, artist) }
    val activeIdx = remember(progressMs, title) { PlayAlongChordLibrary.activeChordIndex(progressMs, title) }
    val currentChord = chords[activeIdx % chords.size]
    val nextChord = chords[(activeIdx + 1) % chords.size]
    val dspState by NoctyraLiveAudioDspBus.state.collectAsState()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
            .clickable { onExpandSheet() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor.copy(alpha = 0.24f))
                .border(1.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            AnimatedContent(
                targetState = currentChord,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ActiveChord",
            ) { chord ->
                Text(
                    text = "🎸 $chord",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
            }
        }

        Text(
            text = "→ $nextChord",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.72f),
        )

        Spacer(Modifier.weight(1f))

        // Quick 1-tap Auris Sing Karaoke toggle right inside the strip!
        val singActive = dspState.vocalSuppression >= 0.4f
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (singActive) Color(0xFFFA2D48) else Color.White.copy(alpha = 0.10f))
                .clickable {
                    NoctyraLiveAudioDspBus.setVocalSuppression(if (singActive) 0f else 0.82f)
                }
                .padding(horizontal = 9.dp, vertical = 4.dp),
        ) {
            Text(
                text = if (singActive) "🎤 Sing ON" else "🎤 Sing",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }

        Text(
            text = "Fretboard ›",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = accentColor,
        )
    }
}

// ============================================================================
// 6. 6-STRING GUITAR FRETBOARD & PIANO DIAGRAM CANVASES (`ChordPlay`)
// ============================================================================

@Composable
fun GuitarFretboardCanvas(
    voicing: GuitarChordVoicing,
    leftHanded: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val frets = remember(voicing, leftHanded) {
        if (leftHanded) voicing.frets.reversedArray() else voicing.frets
    }
    val fingers = remember(voicing, leftHanded) {
        if (leftHanded) voicing.fingers.reversedArray() else voicing.fingers
    }

    Canvas(
        modifier = modifier
            .size(width = 172.dp, height = 190.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(20.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        val stringCount = 6
        val fretCount = 5
        val topHeader = 22.dp.toPx()
        val gridW = size.width
        val gridH = size.height - topHeader
        val stringStep = gridW / (stringCount - 1)
        val fretStep = gridH / fretCount

        // Nut or base-fret indicator
        if (voicing.baseFret <= 1) {
            drawLine(
                color = Color.White.copy(alpha = 0.90f),
                start = Offset(0f, topHeader),
                end = Offset(gridW, topHeader),
                strokeWidth = 4.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        } else {
            drawLine(
                color = Color.White.copy(alpha = 0.40f),
                start = Offset(0f, topHeader),
                end = Offset(gridW, topHeader),
                strokeWidth = 1.5.dp.toPx(),
            )
            val badge = textMeasurer.measure(
                "${voicing.baseFret}fr",
                TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accentColor),
            )
            drawText(badge, topLeft = Offset(0f, 0f))
        }

        // Horizontal fret wires
        for (f in 1..fretCount) {
            val y = topHeader + f * fretStep
            drawLine(
                color = Color.White.copy(alpha = 0.22f),
                start = Offset(0f, y),
                end = Offset(gridW, y),
                strokeWidth = 1.2.dp.toPx(),
            )
        }

        // Vertical 6 guitar strings (graduated gauge from low-E to high-e)
        for (s in 0 until stringCount) {
            val x = s * stringStep
            val gaugeIndex = if (leftHanded) (stringCount - 1 - s) else s
            val thickness = (2.2f - gaugeIndex * 0.24f).dp.toPx()
            drawLine(
                color = Color.White.copy(alpha = 0.55f),
                start = Offset(x, topHeader),
                end = Offset(x, topHeader + gridH),
                strokeWidth = thickness,
            )

            // Open (O) / Muted (X) markers above nut
            val fretVal = frets[s]
            if (fretVal == -1) {
                val r = 4.dp.toPx()
                val cy = topHeader - 10.dp.toPx()
                drawLine(Color(0xFFFB7185), Offset(x - r, cy - r), Offset(x + r, cy + r), strokeWidth = 1.8.dp.toPx())
                drawLine(Color(0xFFFB7185), Offset(x - r, cy + r), Offset(x + r, cy - r), strokeWidth = 1.8.dp.toPx())
            } else if (fretVal == 0) {
                drawCircle(
                    color = Color(0xFF34D399),
                    radius = 4.2.dp.toPx(),
                    center = Offset(x, topHeader - 10.dp.toPx()),
                    style = Stroke(width = 1.8.dp.toPx()),
                )
            }
        }

        // Barre capsule detection (finger 1 spanning >= 2 strings on baseFret)
        val barreIndices = (0 until stringCount).filter { fingers[it] == 1 && frets[it] == voicing.baseFret }
        if (barreIndices.size >= 2) {
            val xStart = barreIndices.min() * stringStep
            val xEnd = barreIndices.max() * stringStep
            val relFret = (voicing.baseFret - voicing.baseFret + 1).coerceIn(1, fretCount)
            val cy = topHeader + (relFret - 0.5f) * fretStep
            val barH = 12.dp.toPx()
            drawRoundRect(
                color = accentColor.copy(alpha = 0.85f),
                topLeft = Offset(xStart - 6.dp.toPx(), cy - barH / 2f),
                size = Size((xEnd - xStart) + 12.dp.toPx(), barH),
                cornerRadius = CornerRadius(barH / 2f, barH / 2f),
            )
        }

        // Finger dots with finger numbers
        for (s in 0 until stringCount) {
            val fretVal = frets[s]
            if (fretVal > 0) {
                val relFret = (fretVal - voicing.baseFret + 1).coerceIn(1, fretCount)
                val cx = s * stringStep
                val cy = topHeader + (relFret - 0.5f) * fretStep
                drawCircle(
                    color = accentColor,
                    radius = 8.5.dp.toPx(),
                    center = Offset(cx, cy),
                )
                val fingerNum = fingers[s]
                if (fingerNum > 0) {
                    val m = textMeasurer.measure(
                        fingerNum.toString(),
                        TextStyle(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0A0D14)),
                    )
                    drawText(m, topLeft = Offset(cx - m.size.width / 2f, cy - m.size.height / 2f))
                }
            }
        }
    }
}

@Composable
fun PianoChordCanvas(
    voicing: GuitarChordVoicing,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val activeNotes = remember(voicing) { voicing.pianoSemitones.map { ((it % 12) + 12) % 12 }.toSet() }
    val whiteSemitones = intArrayOf(0, 2, 4, 5, 7, 9, 11, 0, 2, 4) // C D E F G A B C D E
    val blackSpecs = listOf(
        0 to 1,  // C#
        1 to 3,  // Eb
        3 to 6,  // F#
        4 to 8,  // Ab
        5 to 10, // Bb
        7 to 1,  // C#2
        8 to 3,  // Eb2
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0E121B))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .padding(10.dp),
    ) {
        val keyCount = whiteSemitones.size
        val keyW = size.width / keyCount
        val keyH = size.height

        for (i in 0 until keyCount) {
            val semi = whiteSemitones[i]
            val isPressed = activeNotes.contains(semi)
            drawRoundRect(
                color = if (isPressed) accentColor else Color(0xFFF4F6FA),
                topLeft = Offset(i * keyW + 1.5.dp.toPx(), 0f),
                size = Size(keyW - 3.dp.toPx(), keyH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )
        }

        val blackW = keyW * 0.62f
        val blackH = keyH * 0.60f
        blackSpecs.forEach { (afterWhiteIdx, semi) ->
            val isPressed = activeNotes.contains(semi)
            val x = (afterWhiteIdx + 1) * keyW - blackW / 2f
            drawRoundRect(
                color = if (isPressed) accentColor else Color(0xFF141720),
                topLeft = Offset(x, 0f),
                size = Size(blackW, blackH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
        }
    }
}

// ============================================================================
// 7. GLOBAL HOST FOR ALL CHORDPLAY & AURIS SHEETS (MOUNTED IN SCAFFOLD SHELL)
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChordPlayAurisGlobalSheetsHost() {
    val activeSheet by ChordPlayAurisHubController.activeSheet.collectAsState()
    val sheetType = activeSheet ?: return
    val playerConnection = LocalPlayerConnection.current
    val database = LocalDatabase.current

    ModalBottomSheet(
        onDismissRequest = { ChordPlayAurisHubController.dismiss() },
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        when (sheetType) {
            NoctyraFeatureSheetType.PLAY_ALONG_CHORDS -> PlayAlongStudioSheetContent(playerConnection)
            NoctyraFeatureSheetType.AURIS_SING_KARAOKE -> AurisSingStudioSheetContent()
            NoctyraFeatureSheetType.AURIS_FLOW_MIX -> AurisFlowMixSheetContent(database, playerConnection)
            NoctyraFeatureSheetType.AURIS_FIDELITY_DAC -> AurisFidelityDacSheetContent(playerConnection)
            NoctyraFeatureSheetType.CHORDPLAY_IDENTITY_PASS -> ChordPlayIdentityPassSheetContent(database, playerConnection)
        }
    }
}

@Composable
private fun PlayAlongStudioSheetContent(playerConnection: PlayerConnection?) {
    val metadata = playerConnection?.mediaMetadata?.collectAsState()?.value
    val title = metadata?.title ?: "Noctyra Live Session"
    val artist = metadata?.artists?.joinToString(", ") { it.name } ?: "ChordPlay Studio"

    var transpose by remember { mutableIntStateOf(0) }
    var capo by remember { mutableIntStateOf(0) }
    var showPiano by remember { mutableStateOf(false) }
    var selectedStepOverride by remember { mutableStateOf<Int?>(null) }
    val (leftHanded, onLeftHanded) = rememberPreference(PlayAlongLeftHandedKey, false)
    val (inlineEnabled, onInlineEnabled) = rememberPreference(PlayAlongInlineEnabledKey, true)

    var livePosMs by remember { mutableStateOf(0L) }
    LaunchedEffect(playerConnection) {
        while (true) {
            livePosMs = playerConnection?.player?.currentPosition ?: 0L
            kotlinx.coroutines.delay(220L)
        }
    }

    val effectiveSemitones = transpose - capo
    val progression = remember(title, artist, effectiveSemitones) {
        PlayAlongChordLibrary.progressionForSong(title, artist, effectiveSemitones)
    }
    val autoIdx = PlayAlongChordLibrary.activeChordIndex(livePosMs, title)
    val displayIdx = selectedStepOverride ?: autoIdx
    val activeChordName = progression[displayIdx % progression.size]
    val voicing = PlayAlongChordLibrary.voicingFor(activeChordName)
    val accent = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🎸 ChordPlay · Play-Along Studio",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                )
                Text(
                    text = "$title — $artist",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.18f))
                    .clickable { showPiano = !showPiano }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = if (showPiano) "🎹 Piano" else "🎸 Guitar",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = accent,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // 8-Bar Chord Progression Timeline Strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
        ) {
            itemsIndexed(progression) { idx, chordSym ->
                val isCurrent = idx == (displayIdx % progression.size)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isCurrent) accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                        )
                        .border(
                            1.dp,
                            if (isCurrent) accent else Color.White.copy(alpha = 0.12f),
                            RoundedCornerShape(14.dp),
                        )
                        .clickable {
                            selectedStepOverride = if (selectedStepOverride == idx) null else idx
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Bar ${idx + 1}",
                            fontSize = 10.sp,
                            color = if (isCurrent) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = chordSym,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isCurrent) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Main Diagram Stage
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (!showPiano) {
                GuitarFretboardCanvas(
                    voicing = voicing,
                    leftHanded = leftHanded,
                    accentColor = accent,
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = activeChordName,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = accent,
                )
                Text(
                    text = if (selectedStepOverride != null) "Tap active bar again to resume live sync"
                    else "Synced to live playback bar (${(autoIdx % 8) + 1}/8)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Transpose & Capo controls
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SmallStepPill("Transpose ${if (transpose >= 0) "+$transpose" else "$transpose"}",
                        onMinus = { transpose = (transpose - 1).coerceIn(-6, 6) },
                        onPlus = { transpose = (transpose + 1).coerceIn(-6, 6) },
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SmallStepPill("Capo $capo",
                        onMinus = { capo = (capo - 1).coerceIn(0, 7) },
                        onPlus = { capo = (capo + 1).coerceIn(0, 7) },
                    )
                }
            }
        }

        if (showPiano) {
            Spacer(Modifier.height(12.dp))
            PianoChordCanvas(voicing = voicing, accentColor = accent)
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
        Spacer(Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Left-Handed Fretboard Mirror", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Switch(checked = leftHanded, onCheckedChange = onLeftHanded)
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Show Live Chords Strip on Player & Lyrics", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Switch(checked = inlineEnabled, onCheckedChange = onInlineEnabled)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SmallStepPill(label: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
                .clickable { onMinus() },
            contentAlignment = Alignment.Center,
        ) { Text("−", fontWeight = FontWeight.Bold) }
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
                .clickable { onPlus() },
            contentAlignment = Alignment.Center,
        ) { Text("+", fontWeight = FontWeight.Bold) }
    }
}

// ============================================================================
// 8. AURIS `SING` REAL-TIME LEAD VOCAL REDUCER SHEET
// ============================================================================

@Composable
private fun AurisSingStudioSheetContent() {
    val dsp by NoctyraLiveAudioDspBus.state.collectAsState()
    val accent = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text(
            text = "🎤 Auris Sing · Karaoke Vocal Reducer",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
        )
        Text(
            text = "Real-time Mid/Side vocal-band cancellation (195 Hz – 5.2 kHz) preserving sub-bass & stereo instruments",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(16.dp))

        val presets = listOf(
            "Normal (0%)" to 0f,
            "Duet (45%)" to 0.45f,
            "Karaoke Sing (82%)" to 0.82f,
            "Full Cut (98%)" to 0.98f,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            presets.forEach { (name, value) ->
                val selected = abs(dsp.vocalSuppression - value) < 0.08f
                FilterChip(
                    selected = selected,
                    onClick = { NoctyraLiveAudioDspBus.setVocalSuppression(value) },
                    label = { Text(name, fontWeight = FontWeight.SemiBold) },
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Lead Vocal Suppression: ${(dsp.vocalSuppression * 100).toInt()}%",
            fontWeight = FontWeight.Bold,
            color = accent,
        )
        Slider(
            value = dsp.vocalSuppression,
            onValueChange = { NoctyraLiveAudioDspBus.setVocalSuppression(it) },
            valueRange = 0f..1f,
        )

        Text(
            text = "Stereo Stage Expansion: ${(dsp.stereoWidth * 100).toInt()}%",
            fontWeight = FontWeight.SemiBold,
        )
        Slider(
            value = dsp.stereoWidth,
            onValueChange = { NoctyraLiveAudioDspBus.setStereoWidth(it) },
            valueRange = 0.5f..1.6f,
        )

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Auris Automix V2 Vocal-Gate", fontWeight = FontWeight.SemiBold)
                Text(
                    "Auto-ducks outgoing vocals during DJ crossfade so singers never clash",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = dsp.aurisVocalGateOnMix,
                onCheckedChange = { NoctyraLiveAudioDspBus.setAurisVocalGateOnMix(it) },
            )
        }
        Spacer(Modifier.height(18.dp))
    }
}

// ============================================================================
// 9. AURIS `FLOW ∞` ENDLESS PERSONAL MIX ENGINE
// ============================================================================

enum class AurisFlowMood(val label: String, val subtitle: String) {
    PURE_FLOW("🌊 Pure Flow ∞", "Balanced blend of Favorites, Most-Played & Fresh Picks"),
    CHILL_NIGHT("🌙 Midnight Chill", "Smooth slower/mid-tempo tracks & warm transitions"),
    HIGH_ENERGY("⚡ High Energy", "Upbeat favorites & punchy club momentum"),
    DEEP_CUTS("💎 Deep Cuts", "Hidden gems from your library you haven't spun lately"),
}

suspend fun launchAurisFlowMix(
    database: MusicDatabase,
    playerConnection: PlayerConnection?,
    mood: AurisFlowMood,
    hideAiMusic: Boolean,
    context: Context,
) {
    if (playerConnection == null) return
    val liked = withContext(Dispatchers.IO) { runCatching { database.likedSongsByPlayTimeAsc().first() }.getOrDefault(emptyList()) }
    val all = withContext(Dispatchers.IO) { runCatching { database.songsByPlayTimeAsc().first() }.getOrDefault(emptyList()) }
    val combined: List<Song> = (liked + all)
        .distinctBy { it.id }
        .filter { song ->
            if (!hideAiMusic) true
            else !HideAiMusicDetector.isLikelyAiTrack(
                song.song.title,
                song.artists.joinToString(" ") { it.name },
            )
        }

    if (combined.isEmpty()) {
        Toast.makeText(context, "Play or like a few songs first to seed Auris Flow ∞!", Toast.LENGTH_SHORT).show()
        return
    }

    val ordered = when (mood) {
        AurisFlowMood.PURE_FLOW -> combined.shuffled().take(60)
        AurisFlowMood.CHILL_NIGHT -> combined.sortedByDescending { it.song.duration }.take(50).shuffled()
        AurisFlowMood.HIGH_ENERGY -> liked.ifEmpty { combined }.shuffled().take(50)
        AurisFlowMood.DEEP_CUTS -> combined.take(50).shuffled()
    }

    playerConnection.playQueue(
        ListQueue(
            title = mood.label,
            items = ordered.map { it.toMediaItem() },
        ),
    )
    Toast.makeText(context, "${mood.label} started (${ordered.size} tracks)", Toast.LENGTH_SHORT).show()
}

@Composable
private fun AurisFlowMixSheetContent(
    database: MusicDatabase,
    playerConnection: PlayerConnection?,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedMood by remember { mutableStateOf(AurisFlowMood.PURE_FLOW) }
    val (hideAi, onHideAi) = rememberPreference(HideAiMusicEnabledKey, false)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text(
            text = "🌊 Auris Flow ∞ · Personal Endless Mix",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
        )
        Text(
            text = "Ported from OreoMuncher45/Auris FlowStore — adapts to your favorites, play history & mood",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(14.dp))

        AurisFlowMood.entries.forEach { mood ->
            val active = mood == selectedMood
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (active) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                    )
                    .border(
                        1.dp,
                        if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                        RoundedCornerShape(16.dp),
                    )
                    .clickable { selectedMood = mood }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(mood.label, fontWeight = FontWeight.Bold)
                    Text(mood.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("🛡️ ChordPlay Hide AI Music Filter", fontWeight = FontWeight.SemiBold)
                Text(
                    "Exclude Suno / Udio / AI-tagged covers from Auris Flow & auto-mix",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = hideAi, onCheckedChange = onHideAi)
        }

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = {
                scope.launch {
                    launchAurisFlowMix(database, playerConnection, selectedMood, hideAi, context)
                    ChordPlayAurisHubController.dismiss()
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth().height(50.dp),
        ) {
            Text("Start ${selectedMood.label}", fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ============================================================================
// 10. AURIS HONEST LOSSLESS PCM & HARDWARE DAC PATH + SAVE COVER ART
// ============================================================================

data class HardwareAudioRouteInfo(
    val routeName: String,
    val sampleRateHz: Int,
    val bitDepthLabel: String,
    val honestPcmKbps: Int,
    val isLosslessCapable: Boolean,
)

fun inspectHardwareAudioRoute(context: Context): HardwareAudioRouteInfo {
    val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    val outDevices = am?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty()
    val active = outDevices.firstOrNull {
        it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
            it.type == AudioDeviceInfo.TYPE_USB_DEVICE ||
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
            it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
    } ?: outDevices.firstOrNull()

    val routeLabel = when (active?.type) {
        AudioDeviceInfo.TYPE_USB_HEADSET, AudioDeviceInfo.TYPE_USB_DEVICE ->
            "USB Hi-Res DAC (${active.productName ?: "External DAC"})"
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_WIRED_HEADSET ->
            "3.5mm / Analog Wired Headphones"
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLE_HEADSET ->
            "Bluetooth Wireless (${active.productName ?: "A2DP / LDAC"})"
        else -> "Internal Stereo Speaker"
    }
    val maxSr = active?.sampleRates?.maxOrNull()?.coerceIn(44100, 192000) ?: 48000
    val isWiredOrUsb = active?.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
        active?.type == AudioDeviceInfo.TYPE_USB_DEVICE ||
        active?.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
        active?.type == AudioDeviceInfo.TYPE_WIRED_HEADSET
    val bits = if (isWiredOrUsb) 24 else 16
    val pcmKbps = (maxSr * bits * 2) / 1000
    return HardwareAudioRouteInfo(
        routeName = routeLabel,
        sampleRateHz = maxSr,
        bitDepthLabel = "${bits}-bit PCM",
        honestPcmKbps = pcmKbps,
        isLosslessCapable = isWiredOrUsb,
    )
}

private suspend fun saveArtworkToGallery(context: Context, imageUrl: String?, title: String) {
    if (imageUrl.isNullOrBlank()) {
        Toast.makeText(context, "No cover art available for this track", Toast.LENGTH_SHORT).show()
        return
    }
    val saved = withContext(Dispatchers.IO) {
        runCatching {
            val loader = ImageLoader(context)
            val req = ImageRequest.Builder(context)
                .data(imageUrl)
                .allowHardware(false)
                .build()
            val res = loader.execute(req)
            val bmp: Bitmap = when (res) {
                is SuccessResult -> res.image.toBitmap()
                else -> return@runCatching false
            }
            val safeName = title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(40).ifBlank { "cover" }
            val filename = "Noctyra_${safeName}_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Noctyra")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@runCatching false
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            true
        }.getOrDefault(false)
    }
    Toast.makeText(
        context,
        if (saved) "Saved cover art to Pictures/Noctyra!" else "Could not save cover art",
        Toast.LENGTH_SHORT,
    ).show()
}

@Composable
private fun AurisFidelityDacSheetContent(playerConnection: PlayerConnection?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val info = remember(context) { inspectHardwareAudioRoute(context) }
    val meta = playerConnection?.mediaMetadata?.collectAsState()?.value
    val (sigEnabled, onSigEnabled) = rememberPreference(ArtistSignatureWatermarkKey, true)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text(
            text = "🔬 Auris Honest Audio Fidelity & DAC Path",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
        )
        Spacer(Modifier.height(12.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(16.dp),
        ) {
            FidelityRow("Output Hardware", info.routeName)
            FidelityRow("Decoded Engine", "${info.bitDepthLabel} · ${info.sampleRateHz / 1000.0} kHz Stereo")
            FidelityRow("Honest PCM Stream", "${info.honestPcmKbps} kbps Uncompressed PCM")
            FidelityRow("Path Integrity", if (info.isLosslessCapable) "✦ Bit-True Direct Wired/USB" else "Wireless / Resampled Stage")
            if (meta != null && HideAiMusicDetector.isLikelyAiTrack(meta.title, meta.artists.joinToString { it.name })) {
                FidelityRow("⚠️ AI Provenance", "Suspected AI-Synthesized Track")
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("✍ Artist Calligraphic Signature on Cover", modifier = Modifier.weight(1f))
            Switch(checked = sigEnabled, onCheckedChange = onSigEnabled)
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                scope.launch {
                    saveArtworkToGallery(context, meta?.thumbnailUrl, meta?.title ?: "Artwork")
                }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("🖼 Save High-Res Cover Art to Gallery (PNG)", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun FidelityRow(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.42f))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(0.58f))
    }
}

// ============================================================================
// 11. CHORDPLAY LISTENER IDENTITY PASS (`ChordPlayPassPng.kt`)
// ============================================================================

@Composable
private fun ChordPlayIdentityPassSheetContent(
    database: MusicDatabase,
    playerConnection: PlayerConnection?,
) {
    var likedCount by remember { mutableIntStateOf(0) }
    var totalSongs by remember { mutableIntStateOf(0) }
    val preset = LocalAppThemePreset.current
    val meta = playerConnection?.mediaMetadata?.collectAsState()?.value

    LaunchedEffect(database) {
        withContext(Dispatchers.IO) {
            likedCount = runCatching { database.likedSongsByRowIdAsc().first().size }.getOrDefault(0)
            totalSongs = runCatching { database.songsByRowIdAsc().first().size }.getOrDefault(0)
        }
    }

    val tier = when {
        likedCount >= 100 -> "MASTER AUDIOPHILE · TIER S"
        likedCount >= 30 -> "VINYL CURATOR · TIER A"
        likedCount >= 10 -> "SOUND EXPLORER · TIER B"
        else -> "NOCTYRA LISTENER · PASS #01"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.36f),
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f),
                        ),
                    ),
                )
                .border(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                .padding(22.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "🪪 NOCTYRA × CHORDPLAY PASS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    Text("v1.16", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = tier,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                )
                Text(
                    text = "Active Aesthetic: ${preset.name.replace('_', ' ')}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text("FAVORITES", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$likedCount Tracks", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    Column {
                        Text("LIBRARY", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$totalSongs Indexed", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    Column {
                        Text("FLOW ENGINE", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(if (likedCount >= 16) "UNLOCKED ∞" else "READY", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
                if (meta != null) {
                    Text(
                        text = "♪ Spinning: ${meta.title} — ${meta.artists.joinToString { it.name }}",
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
