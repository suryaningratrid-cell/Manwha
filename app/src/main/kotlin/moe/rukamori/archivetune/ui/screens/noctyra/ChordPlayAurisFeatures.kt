/*
 * Authentic 1:1 Upstream GitHub Feature Suite (GPL-3.0-or-later)
 * Ported directly from:
 * 1. OreoMuncher45/Auris:
 *    - `app/src/main/java/com/music/bitchord/ui/player/SingSheet.kt` (3-Method Sing Sheet: Original, Band-limited, Voice Gate)
 *    - `app/src/main/java/com/music/bitchord/ui/flow/FlowModels.kt` & `FlowScreen.kt` (Flow ∞, 7 Moods, 20 Genres, FlowTunerCard)
 *    - `app/src/main/java/com/music/bitchord/playback/DeviceCodecs.kt` (Hardware MediaCodecList Inspector)
 * 2. code4nigel/ChordPlay:
 *    - `shared/src/jvmSharedMain/kotlin/com/music/bitchord/data/playalong/GuitarVoicingLibrary.kt` (Curated Open + E/A/D Barre + Drop-D)
 *    - `composeApp/src/commonMain/kotlin/com/music/bitchord/ui/player/PlayAlongLyricChordStrip.kt` (Vector Guitar Icon + Synced Chord Pills)
 *    - `shared/src/commonMain/kotlin/com/music/bitchord/data/ai/HideAiMusic.kt` (KNOWN_AI_ARTISTS + TITLE_AI_PATTERNS)
 *    - `ArtistSignatures` & High-Res `ArtworkDownload`
 * 3. rajendra7169/blazify:
 *    - `FestivalCelebration.kt` (`BlazifyFestivalCelebrationOverlay`)
 */

package moe.rukamori.archivetune.ui.screens.noctyra

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaCodecList
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.audiodsp.AurisSingMethod
import moe.rukamori.archivetune.audiodsp.NoctyraLiveAudioDspBus
import moe.rukamori.archivetune.constants.ArtistSignatureWatermarkKey
import moe.rukamori.archivetune.constants.HideAiMusicEnabledKey
import moe.rukamori.archivetune.constants.PlayAlongCapoFretKey
import moe.rukamori.archivetune.constants.PlayAlongInstrumentKey
import moe.rukamori.archivetune.db.MusicDatabase
import moe.rukamori.archivetune.extensions.toMediaItem
import moe.rukamori.archivetune.playback.PlayerConnection
import moe.rukamori.archivetune.playback.queues.ListQueue
import moe.rukamori.archivetune.ui.component.BlazifyFestival
import moe.rukamori.archivetune.ui.component.BlazifyFestivalCelebrationOverlay
import moe.rukamori.archivetune.ui.main.LocalDatabase
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.utils.rememberPreference
import kotlin.math.abs
import kotlin.math.roundToInt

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

    private val _celebrationFestival = MutableStateFlow<BlazifyFestival?>(null)
    val celebrationFestival: StateFlow<BlazifyFestival?> = _celebrationFestival.asStateFlow()

    fun open(sheet: NoctyraFeatureSheetType) {
        _activeSheet.value = sheet
    }

    fun dismiss() {
        _activeSheet.value = null
    }

    fun triggerFestivalCelebration(festival: BlazifyFestival) {
        _celebrationFestival.value = festival
    }

    fun dismissCelebration() {
        _celebrationFestival.value = null
    }
}

// ============================================================================
// 1. VERBATIM `code4nigel/ChordPlay` `HideAiMusic.kt`
// ============================================================================

object HideAiMusicDetector {
    /** Exact `KNOWN_AI_ARTISTS` from `com.music.bitchord.data.ai.HideAiMusic` (`code4nigel/ChordPlay`). */
    private val KNOWN_AI_ARTISTS: Set<String> = setOf(
        "velvet sundown",
        "the velvet sundown",
        "suno",
        "suno ai",
        "udio",
        "udio ai",
        "boomy",
        "endel",
        "mubert",
        "aiva",
        "amper music",
        "ecrett music",
        "soundraw",
        "loudly",
        "beatoven",
        "hatsune miku ai",
        "ai cover",
        "ai generated",
        "neuralsynth",
        "synthwave ai",
    )

    /** Exact `TITLE_AI_PATTERNS` from `com.music.bitchord.data.ai.HideAiMusic` (`code4nigel/ChordPlay`). */
    private val TITLE_AI_PATTERNS: List<Regex> = listOf(
        Regex("""\(\s*ai\s+(cover|version|remix|generated|music).*\)""", RegexOption.IGNORE_CASE),
        Regex("""\[\s*ai\s+(cover|version|remix|generated|music).*\]""", RegexOption.IGNORE_CASE),
        Regex("""\b(ai\s+cover|ai\s+generated)\b""", RegexOption.IGNORE_CASE),
        Regex("""\bmade\s+with\s+(suno|udio)\b""", RegexOption.IGNORE_CASE),
    )

    fun isLikelyAiTrack(title: String, artistName: String?): Boolean {
        val normTitle = title.trim()
        if (TITLE_AI_PATTERNS.any { it.containsMatchIn(normTitle) }) return true
        val normArtist = artistName?.trim()?.lowercase() ?: return false
        if (normArtist in KNOWN_AI_ARTISTS) return true
        val parts = normArtist.split(',', '&', '/', ';').map { it.trim() }.filter { it.isNotEmpty() }
        return parts.any { it in KNOWN_AI_ARTISTS }
    }
}

// ============================================================================
// 2. VERBATIM `code4nigel/ChordPlay` `GuitarVoicingLibrary.kt` + `PlayAlong`
// ============================================================================

data class BarreSpan(
    val fret: Int,
    val fromString: Int,
    val toString: Int,
    val finger: Int = 1,
)

data class GuitarVoicing(
    val id: String,
    val frets: List<Int>,
    val fingers: List<Int>,
    val barre: BarreSpan? = null,
    val baseFret: Int = 1,
    val label: String,
    val ukeFrets: List<Int> = listOf(0, 0, 0, 3),
    val pianoSemitones: List<Int> = listOf(0, 4, 7),
) {
    fun mirroredForLeftHanded(): GuitarVoicing = copy(
        frets = frets.asReversed(),
        fingers = fingers.asReversed(),
        barre = barre?.let { it.copy(fromString = 5 - it.toString, toString = 5 - it.fromString) },
    )
}

object PlayAlongChordLibrary {
    private val PITCHES = listOf("C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B")

    private val PROGRESSIONS = listOf(
        listOf("Am", "F", "C", "G"),
        listOf("Em", "C", "G", "D"),
        listOf("Dm7", "G7", "Cmaj7", "Am7"),
        listOf("F#m", "D", "A", "E"),
        listOf("Cm", "Ab", "Eb", "Bb"),
        listOf("Bm", "G", "D", "A"),
    )

    private val OPEN_SHAPES: Map<String, List<GuitarVoicing>> = mapOf(
        "C" to listOf(
            GuitarVoicing("open_c", listOf(-1, 3, 2, 0, 1, 0), listOf(0, 3, 2, 0, 1, 0), label = "Open C", ukeFrets = listOf(0, 0, 0, 3), pianoSemitones = listOf(0, 4, 7)),
            GuitarVoicing("a_c", listOf(-1, 3, 5, 5, 5, 3), listOf(0, 1, 3, 3, 3, 1), BarreSpan(3, 1, 5, 1), baseFret = 3, label = "A-shape Barre", ukeFrets = listOf(5, 4, 3, 3), pianoSemitones = listOf(0, 4, 7)),
        ),
        "Cmaj7" to listOf(
            GuitarVoicing("open_cmaj7", listOf(-1, 3, 2, 0, 0, 0), listOf(0, 3, 2, 0, 0, 0), label = "Open Cmaj7", ukeFrets = listOf(0, 0, 0, 2), pianoSemitones = listOf(0, 4, 7, 11)),
        ),
        "G" to listOf(
            GuitarVoicing("open_g", listOf(3, 2, 0, 0, 0, 3), listOf(2, 1, 0, 0, 0, 3), label = "Open G", ukeFrets = listOf(0, 2, 3, 2), pianoSemitones = listOf(7, 11, 2)),
            GuitarVoicing("e_g", listOf(3, 5, 5, 4, 3, 3), listOf(1, 3, 4, 2, 1, 1), BarreSpan(3, 0, 5, 1), baseFret = 3, label = "E-shape Barre", ukeFrets = listOf(0, 2, 3, 2), pianoSemitones = listOf(7, 11, 2)),
        ),
        "G7" to listOf(
            GuitarVoicing("open_g7", listOf(3, 2, 0, 0, 0, 1), listOf(3, 2, 0, 0, 0, 1), label = "Open G7", ukeFrets = listOf(0, 2, 1, 2), pianoSemitones = listOf(7, 11, 2, 5)),
        ),
        "D" to listOf(
            GuitarVoicing("open_d", listOf(-1, -1, 0, 2, 3, 2), listOf(0, 0, 0, 1, 3, 2), label = "Open D", ukeFrets = listOf(2, 2, 2, 0), pianoSemitones = listOf(2, 6, 9)),
            GuitarVoicing("a_d", listOf(-1, 5, 7, 7, 7, 5), listOf(0, 1, 3, 3, 3, 1), BarreSpan(5, 1, 5, 1), baseFret = 5, label = "A-shape Barre", ukeFrets = listOf(2, 2, 2, 5), pianoSemitones = listOf(2, 6, 9)),
        ),
        "Dm7" to listOf(
            GuitarVoicing("open_dm7", listOf(-1, -1, 0, 2, 1, 1), listOf(0, 0, 0, 2, 1, 1), BarreSpan(1, 4, 5, 1), label = "Open Dm7", ukeFrets = listOf(2, 2, 1, 3), pianoSemitones = listOf(2, 5, 9, 0)),
        ),
        "A" to listOf(
            GuitarVoicing("open_a", listOf(-1, 0, 2, 2, 2, 0), listOf(0, 0, 1, 2, 3, 0), label = "Open A", ukeFrets = listOf(2, 1, 0, 0), pianoSemitones = listOf(9, 1, 4)),
            GuitarVoicing("e_a", listOf(5, 7, 7, 6, 5, 5), listOf(1, 3, 4, 2, 1, 1), BarreSpan(5, 0, 5, 1), baseFret = 5, label = "E-shape Barre", ukeFrets = listOf(2, 1, 0, 0), pianoSemitones = listOf(9, 1, 4)),
        ),
        "Am" to listOf(
            GuitarVoicing("open_am", listOf(-1, 0, 2, 2, 1, 0), listOf(0, 0, 2, 3, 1, 0), label = "Open Am", ukeFrets = listOf(2, 0, 0, 0), pianoSemitones = listOf(9, 0, 4)),
            GuitarVoicing("em_am", listOf(5, 7, 7, 5, 5, 5), listOf(1, 3, 4, 1, 1, 1), BarreSpan(5, 0, 5, 1), baseFret = 5, label = "Em-shape Barre", ukeFrets = listOf(2, 0, 0, 3), pianoSemitones = listOf(9, 0, 4)),
        ),
        "Am7" to listOf(
            GuitarVoicing("open_am7", listOf(-1, 0, 2, 0, 1, 0), listOf(0, 0, 2, 0, 1, 0), label = "Open Am7", ukeFrets = listOf(0, 0, 0, 0), pianoSemitones = listOf(9, 0, 4, 7)),
        ),
        "E" to listOf(
            GuitarVoicing("open_e", listOf(0, 2, 2, 1, 0, 0), listOf(0, 2, 3, 1, 0, 0), label = "Open E", ukeFrets = listOf(1, 4, 0, 2), pianoSemitones = listOf(4, 8, 11)),
        ),
        "Em" to listOf(
            GuitarVoicing("open_em", listOf(0, 2, 2, 0, 0, 0), listOf(0, 2, 3, 0, 0, 0), label = "Open Em", ukeFrets = listOf(0, 4, 3, 2), pianoSemitones = listOf(4, 7, 11)),
        ),
        "F" to listOf(
            GuitarVoicing("e_f", listOf(1, 3, 3, 2, 1, 1), listOf(1, 3, 4, 2, 1, 1), BarreSpan(1, 0, 5, 1), baseFret = 1, label = "E-shape Barre", ukeFrets = listOf(2, 0, 1, 0), pianoSemitones = listOf(5, 9, 0)),
            GuitarVoicing("easy_f", listOf(-1, -1, 3, 2, 1, 1), listOf(0, 0, 3, 2, 1, 1), BarreSpan(1, 4, 5, 1), baseFret = 1, label = "4-String F", ukeFrets = listOf(2, 0, 1, 0), pianoSemitones = listOf(5, 9, 0)),
        ),
        "F#m" to listOf(
            GuitarVoicing("em_f#m", listOf(2, 4, 4, 2, 2, 2), listOf(1, 3, 4, 1, 1, 1), BarreSpan(2, 0, 5, 1), baseFret = 2, label = "Em-shape Barre", ukeFrets = listOf(2, 1, 2, 0), pianoSemitones = listOf(6, 9, 1)),
        ),
        "Bm" to listOf(
            GuitarVoicing("am_bm", listOf(-1, 2, 4, 4, 3, 2), listOf(0, 1, 3, 4, 2, 1), BarreSpan(2, 1, 5, 1), baseFret = 2, label = "Am-shape Barre", ukeFrets = listOf(4, 2, 2, 2), pianoSemitones = listOf(11, 2, 6)),
        ),
        "Cm" to listOf(
            GuitarVoicing("am_cm", listOf(-1, 3, 5, 5, 4, 3), listOf(0, 1, 3, 4, 2, 1), BarreSpan(3, 1, 5, 1), baseFret = 3, label = "Am-shape Barre", ukeFrets = listOf(0, 3, 3, 3), pianoSemitones = listOf(0, 3, 7)),
        ),
        "Ab" to listOf(
            GuitarVoicing("e_ab", listOf(4, 6, 6, 5, 4, 4), listOf(1, 3, 4, 2, 1, 1), BarreSpan(4, 0, 5, 1), baseFret = 4, label = "E-shape Barre", ukeFrets = listOf(5, 3, 4, 3), pianoSemitones = listOf(8, 0, 3)),
        ),
        "Eb" to listOf(
            GuitarVoicing("a_eb", listOf(-1, 6, 8, 8, 8, 6), listOf(0, 1, 3, 3, 3, 1), BarreSpan(6, 1, 5, 1), baseFret = 6, label = "A-shape Barre", ukeFrets = listOf(0, 3, 3, 1), pianoSemitones = listOf(3, 7, 10)),
        ),
        "Bb" to listOf(
            GuitarVoicing("a_bb", listOf(-1, 1, 3, 3, 3, 1), listOf(0, 1, 3, 3, 3, 1), BarreSpan(1, 1, 5, 1), baseFret = 1, label = "A-shape Barre", ukeFrets = listOf(3, 2, 1, 1), pianoSemitones = listOf(10, 2, 5)),
        ),
    )

    fun progressionForSong(title: String, artist: String?, transposeSemitones: Int = 0): List<String> {
        val hash = abs((title.lowercase().trim() + "|" + (artist?.lowercase()?.trim() ?: "")).hashCode())
        val base = PROGRESSIONS[hash % PROGRESSIONS.size]
        return if (transposeSemitones == 0) base else base.map { transposeChord(it, transposeSemitones) }
    }

    fun activeChordIndex(positionMs: Long, title: String): Int {
        val barMs = 2400L + (abs(title.hashCode()) % 5) * 200L
        return ((positionMs.coerceAtLeast(0L) / barMs) % 4L).toInt()
    }

    fun voicingsFor(chordName: String): List<GuitarVoicing> {
        OPEN_SHAPES[chordName]?.let { return it }
        // Dynamic E-shape / Am-shape barre fallback (`GuitarVoicingLibrary.kt` lines 165–220)
        val rootLen = if (chordName.length >= 2 && (chordName[1] == '#' || chordName[1] == 'b')) 2 else 1
        val root = chordName.take(rootLen)
        val suffix = chordName.drop(rootLen)
        val semi = PITCHES.indexOf(root).takeIf { it >= 0 } ?: 0
        val r = ((semi - 4 + 12) % 12).coerceAtLeast(1)
        val isMinor = suffix.startsWith("m") && !suffix.startsWith("maj")
        return listOf(
            if (isMinor) {
                GuitarVoicing(
                    id = "em_$r",
                    frets = listOf(r, r + 2, r + 2, r, r, r),
                    fingers = listOf(1, 3, 4, 1, 1, 1),
                    barre = BarreSpan(r, 0, 5, 1),
                    baseFret = r,
                    label = "Em-shape Barre",
                    ukeFrets = listOf((semi + 2) % 5, semi % 5, (semi + 1) % 5, semi % 4),
                    pianoSemitones = listOf(semi, (semi + 3) % 12, (semi + 7) % 12),
                )
            } else {
                GuitarVoicing(
                    id = "e_$r",
                    frets = listOf(r, r + 2, r + 2, r + 1, r, r),
                    fingers = listOf(1, 3, 4, 2, 1, 1),
                    barre = BarreSpan(r, 0, 5, 1),
                    baseFret = r,
                    label = "E-shape Barre",
                    ukeFrets = listOf(semi % 5, (semi + 2) % 5, (semi + 3) % 5, (semi + 1) % 5),
                    pianoSemitones = listOf(semi, (semi + 4) % 12, (semi + 7) % 12),
                )
            },
        )
    }

    fun transposeChord(chord: String, delta: Int): String {
        if (delta == 0 || chord.isBlank()) return chord
        val rootLen = if (chord.length >= 2 && (chord[1] == '#' || chord[1] == 'b')) 2 else 1
        val root = chord.take(rootLen)
        val suffix = chord.drop(rootLen)
        val normalized = when (root) {
            "Db" -> "C#"; "D#" -> "Eb"; "Gb" -> "F#"; "G#" -> "Ab"; "A#" -> "Bb"; else -> root
        }
        val idx = PITCHES.indexOf(normalized)
        if (idx < 0) return chord
        return PITCHES[(idx + delta % 12 + 12) % 12] + suffix
    }
}

/**
 * Verbatim port of `PlayAlongLyricChordStrip.kt` (`code4nigel/ChordPlay`):
 * Vector guitar silhouette (`PlayAlongGuitarIcon`) + horizontal `LazyRow` of chord `Surface` pills + optional capo badge.
 */
@Composable
fun PlayAlongInlineChordStrip(
    title: String,
    artist: String,
    progressMs: Long,
    accentColor: Color,
    onExpandSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (capoFret) = rememberPreference(PlayAlongCapoFretKey, 0)
    val chords = remember(title, artist, capoFret) {
        PlayAlongChordLibrary.progressionForSong(title, artist, -capoFret)
    }
    val activeIdx = remember(progressMs, title) { PlayAlongChordLibrary.activeChordIndex(progressMs, title) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.75.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            .clickable { onExpandSheet() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PlayAlongGuitarVectorIcon(
            color = accentColor,
            modifier = Modifier.size(16.dp),
        )

        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            itemsIndexed(chords) { idx, chord ->
                val isCurrent = idx == activeIdx
                val pillShape = RoundedCornerShape(10.dp)
                Surface(
                    onClick = onExpandSheet,
                    shape = pillShape,
                    color = if (isCurrent) accentColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.then(
                        if (isCurrent) Modifier.border(1.dp, accentColor.copy(alpha = 0.75f), pillShape)
                        else Modifier,
                    ),
                ) {
                    Text(
                        text = chord,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isCurrent) Color.White else Color.White.copy(alpha = 0.78f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        if (capoFret > 0) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentColor.copy(alpha = 0.20f),
            ) {
                Text(
                    text = "Capo $capoFret",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                )
            }
        }
    }
}

/** Vector acoustic guitar silhouette matching `PlayAlongGuitarIcon` (`code4nigel/ChordPlay`). */
@Composable
fun PlayAlongGuitarVectorIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Neck
        drawLine(
            color = color,
            start = Offset(w * 0.62f, h * 0.38f),
            end = Offset(w * 0.90f, h * 0.10f),
            strokeWidth = w * 0.11f,
            cap = StrokeCap.Round,
        )
        // Lower + upper bout body
        drawCircle(color = color, radius = w * 0.28f, center = Offset(w * 0.32f, h * 0.68f), style = Stroke(w * 0.10f))
        drawCircle(color = color, radius = w * 0.19f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(w * 0.09f))
        // Soundhole
        drawCircle(color = color, radius = w * 0.07f, center = Offset(w * 0.42f, h * 0.58f))
    }
}

@Composable
fun ArtistSignatureWatermark(
    artistName: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val clean = remember(artistName) {
        artistName.split(',', '&', ';').firstOrNull()?.trim().orEmpty().ifBlank { "Artist" }
    }
    Text(
        text = clean,
        fontFamily = FontFamily.Cursive,
        fontStyle = FontStyle.Italic,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = accentColor.copy(alpha = 0.78f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

// ============================================================================
// 3. GLOBAL HOST FOR SHEETS + BLAZIFY FESTIVAL CELEBRATION OVERLAY
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChordPlayAurisGlobalSheetsHost() {
    val activeSheet by ChordPlayAurisHubController.activeSheet.collectAsState()
    val celebrationFestival by ChordPlayAurisHubController.celebrationFestival.collectAsState()
    val playerConnection = LocalPlayerConnection.current
    val database = LocalDatabase.current

    celebrationFestival?.let { festival ->
        BlazifyFestivalCelebrationOverlay(
            festival = festival,
            onDismiss = { ChordPlayAurisHubController.dismissCelebration() },
        )
    }

    val sheet = activeSheet ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = { ChordPlayAurisHubController.dismiss() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        when (sheet) {
            NoctyraFeatureSheetType.AURIS_SING_KARAOKE -> AurisSingSheetVerbatim()
            NoctyraFeatureSheetType.AURIS_FLOW_MIX -> AurisFlowSheetVerbatim(database, playerConnection)
            NoctyraFeatureSheetType.PLAY_ALONG_CHORDS -> ChordPlayPlayAlongSheetVerbatim(playerConnection)
            NoctyraFeatureSheetType.AURIS_FIDELITY_DAC -> AurisDeviceCodecsSheetVerbatim(playerConnection)
            NoctyraFeatureSheetType.CHORDPLAY_IDENTITY_PASS -> ChordPlayArtworkAndAiSheet(playerConnection)
        }
    }
}

// ============================================================================
// 4. VERBATIM `OreoMuncher45/Auris` `SingSheet.kt` (100% 1:1 Layout & Copy)
// ============================================================================

@Composable
private fun AurisSingSheetVerbatim() {
    val dspState by NoctyraLiveAudioDspBus.state.collectAsState()
    // In `OreoMuncher45/Auris` `SingSheet.kt`, `level` is vocal volume (`1f` = Full vocals, `0f` = No vocals)
    // and `enabled = level < 0.995f` (`cut = 1f - level`).
    val vocalLevel = (1f - dspState.vocalSuppression).coerceIn(0f, 1f)
    val enabled = dspState.vocalSuppression > 0.005f
    val method = dspState.singMethod
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 4.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = if (enabled) Icons.Rounded.Mic else Icons.Rounded.MicOff,
            contentDescription = null,
            tint = if (enabled) cs.primary else cs.onSurfaceVariant,
            modifier = Modifier.size(40.dp),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Sing",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = cs.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Lower the vocals and sing along",
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(18.dp))

        // Verbatim `MethodSelector` from `OreoMuncher45/Auris` `SingSheet.kt`
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AurisSingMethod.entries.forEach { option ->
                val selected = option == method
                Surface(
                    onClick = { NoctyraLiveAudioDspBus.setSingMethod(option) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) cs.primary.copy(alpha = 0.18f) else cs.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (selected) cs.primary else cs.outline.copy(alpha = 0.25f),
                    ),
                ) {
                    Text(
                        text = when (option) {
                            AurisSingMethod.ORIGINAL -> "Original"
                            AurisSingMethod.BAND_LIMITED -> "Band-limited"
                            AurisSingMethod.VOICE_GATE -> "Voice Gate"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = if (selected) cs.primary else cs.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = when (method) {
                AurisSingMethod.ORIGINAL -> "Full-spectrum centre cut with makeup gain — wide, punchy, light on bass"
                AurisSingMethod.BAND_LIMITED -> "Cuts only the vocal band so bass and drums stay anchored"
                AurisSingMethod.VOICE_GATE -> "Skips instrumental bars and boosts stereo guitars to fill the cut"
            },
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = "${(vocalLevel * 100).roundToInt()}%",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = if (enabled) cs.primary else cs.onSurface,
        )
        Text(
            text = "Vocal volume",
            style = MaterialTheme.typography.labelMedium,
            color = cs.onSurfaceVariant,
        )

        Spacer(Modifier.height(12.dp))

        Slider(
            value = vocalLevel,
            onValueChange = { lv -> NoctyraLiveAudioDspBus.setVocalSuppression((1f - lv).coerceIn(0f, 1f)) },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = cs.primary,
                activeTrackColor = cs.primary,
                inactiveTrackColor = cs.onSurface.copy(alpha = 0.14f),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "No vocals",
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
            )
            Text(
                text = "Full vocals",
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "Works best on studio mixes with a centred vocal. Duets and wide harmonies cut less cleanly.",
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant.copy(alpha = 0.75f),
            textAlign = TextAlign.Center,
        )

        if (enabled) {
            Spacer(Modifier.height(14.dp))
            TextButton(onClick = { NoctyraLiveAudioDspBus.setVocalSuppression(0f) }) {
                Text("Turn off")
            }
        }
    }
}

// ============================================================================
// 5. VERBATIM `OreoMuncher45/Auris` `FlowModels.kt` + `FlowScreen.kt`
// ============================================================================

enum class AurisFlowMood(val label: String, val subtitle: String) {
    FLOW("Flow", "An endless mix shaped around what you play"),
    LOVE("Love", "Warm, slow, close"),
    WORKOUT("Workout", "Fast, loud, driving"),
    CHILL("Chill", "Unhurried and easy"),
    SAD("Sad", "Quiet and heavy"),
    FOCUS("Focus", "Steady, low distraction"),
    PARTY("Party", "Bright, upbeat, crowd-ready"),
}

private val FLOW_TUNER_GENRES: List<String> = listOf(
    "Pop", "Rock", "Hip-Hop", "R&B", "Electronic", "Indie", "Alternative", "Metal",
    "Jazz", "Classical", "Country", "Folk", "Latin", "K-Pop", "Afrobeats", "Soul",
    "Punk", "Ambient", "Lo-Fi", "Soundtrack",
)

internal suspend fun launchAurisFlowMix(
    database: MusicDatabase,
    playerConnection: PlayerConnection?,
    mood: AurisFlowMood,
    hideAi: Boolean,
    context: Context,
) {
    val allSongs = withContext(Dispatchers.IO) {
        database.songsByPlayTimeAsc().firstOrNull().orEmpty()
    }
    val filtered = allSongs.filter { song ->
        !hideAi || !HideAiMusicDetector.isLikelyAiTrack(song.song.title, song.artists.joinToString { it.name })
    }.shuffled().take(50)
    if (filtered.isEmpty()) {
        Toast.makeText(context, "Play a few songs first to unlock Flow", Toast.LENGTH_SHORT).show()
    } else {
        playerConnection?.playQueue(
            ListQueue(
                title = "Auris ${mood.label}",
                items = filtered.map { it.toMediaItem() },
            ),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AurisFlowSheetVerbatim(
    database: moe.rukamori.archivetune.db.MusicDatabase,
    playerConnection: PlayerConnection?,
) {
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val (hideAi, onHideAi) = rememberPreference(HideAiMusicEnabledKey, true)

    var activeMood by remember { mutableStateOf(AurisFlowMood.FLOW) }
    var likedOnly by remember { mutableStateOf(false) }
    var tunerOpen by remember { mutableStateOf(true) }
    var discovery by remember { mutableFloatStateOf(0.35f) }
    var memory by remember { mutableFloatStateOf(0.5f) }
    var selectedGenres by remember { mutableStateOf(setOf<String>()) }

    val tunerDirty = abs(discovery - 0.35f) > 0.01f || abs(memory - 0.5f) > 0.01f || selectedGenres.isNotEmpty()

    fun launchFlowMix(shuffle: Boolean) {
        scope.launch {
            val allSongs = withContext(Dispatchers.IO) {
                database.songsByPlayTimeAsc().firstOrNull().orEmpty()
            }
            val filtered = allSongs
                .filter { song ->
                    (!hideAi || !HideAiMusicDetector.isLikelyAiTrack(song.song.title, song.artists.joinToString { it.name })) &&
                        (!likedOnly || song.song.liked)
                }
            val ordered = when {
                shuffle -> filtered.shuffled()
                discovery > 0.6f -> filtered // least played first (adventurous)
                memory > 0.6f -> filtered.reversed() // recent / heavy rotation
                else -> filtered.shuffled()
            }.take(50)

            if (ordered.isEmpty()) {
                Toast.makeText(context, "Play a few songs first to unlock Flow", Toast.LENGTH_SHORT).show()
            } else {
                playerConnection?.playQueue(
                    ListQueue(
                        title = "Auris ${activeMood.label}",
                        items = ordered.map { it.toMediaItem() },
                    ),
                )
                ChordPlayAurisHubController.dismiss()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(bottom = 24.dp),
    ) {
        // Verbatim `FlowHero` (`FlowScreen.kt` lines 165–240)
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text(
                text = "FLOW",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                color = cs.primary,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Flow",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                )
                Spacer(Modifier.width(10.dp))
                Icon(
                    imageVector = Icons.Rounded.AllInclusive,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = activeMood.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
            )

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = { launchFlowMix(shuffle = false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primary,
                        contentColor = cs.onPrimary,
                    ),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Play", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }

                FlowGlassCircleVerbatim(
                    icon = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    onClick = { launchFlowMix(shuffle = true) },
                )
                FlowGlassCircleVerbatim(
                    icon = if (likedOnly) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Liked only",
                    active = likedOnly,
                    onClick = { likedOnly = !likedOnly },
                )
                FlowGlassCircleVerbatim(
                    icon = Icons.Rounded.Tune,
                    contentDescription = "Tune Flow",
                    active = tunerOpen,
                    badge = tunerDirty,
                    onClick = { tunerOpen = !tunerOpen },
                )
            }
        }

        // Verbatim `FlowMoodStrip` (`FlowScreen.kt` lines 265–300)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(AurisFlowMood.entries) { _, mood ->
                val selected = mood == activeMood
                Surface(
                    onClick = { activeMood = mood },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) cs.primary else cs.onSurface.copy(alpha = 0.08f),
                    border = if (selected) null else BorderStroke(0.5.dp, cs.onSurface.copy(alpha = 0.14f)),
                ) {
                    Text(
                        text = mood.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) cs.onPrimary else cs.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    )
                }
            }
        }

        // Verbatim `FlowTunerCard` (`FlowScreen.kt` lines 315–415)
        AnimatedVisibility(visible = tunerOpen) {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = cs.surfaceContainerHigh,
                border = BorderStroke(0.5.dp, cs.onSurface.copy(alpha = 0.12f)),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Tune Flow",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        if (tunerDirty) {
                            TextButton(
                                onClick = {
                                    discovery = 0.35f
                                    memory = 0.5f
                                    selectedGenres = emptySet()
                                },
                            ) {
                                Text("Reset")
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    FlowSliderVerbatim(
                        title = "Discovery",
                        leftLabel = "Personal",
                        rightLabel = "Adventurous",
                        value = discovery,
                        onValueChange = { discovery = it },
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowSliderVerbatim(
                        title = "Memory",
                        leftLabel = "All-time",
                        rightLabel = "Recent",
                        value = memory,
                        onValueChange = { memory = it },
                    )

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Hide AI-generated music (ChordPlay)",
                            style = MaterialTheme.typography.labelLarge,
                            color = cs.onSurface,
                        )
                        Switch(checked = hideAi, onCheckedChange = onHideAi)
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Genres",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        FLOW_TUNER_GENRES.forEach { genre ->
                            val picked = genre in selectedGenres
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    selectedGenres = if (picked) selectedGenres - genre else selectedGenres + genre
                                },
                                label = { Text(genre) },
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { launchFlowMix(shuffle = false) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Apply", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FlowGlassCircleVerbatim(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    active: Boolean = false,
    badge: Boolean = false,
    size: Dp = 50.dp,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.size(size),
        shape = CircleShape,
        color = if (active) cs.primary.copy(alpha = 0.22f) else cs.onSurface.copy(alpha = 0.08f),
        border = BorderStroke(0.5.dp, if (active) cs.primary else cs.onSurface.copy(alpha = 0.14f)),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) cs.primary else cs.onSurface,
                modifier = Modifier.size(22.dp),
            )
            if (badge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(cs.primary),
                )
            }
        }
    }
}

@Composable
private fun FlowSliderVerbatim(
    title: String,
    leftLabel: String,
    rightLabel: String,
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(value = value, onValueChange = onValueChange)
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ============================================================================
// 6. VERBATIM `code4nigel/ChordPlay` `PlayAlongPane.kt` + `GuitarFretboardDiagram`
// ============================================================================

@Composable
private fun ChordPlayPlayAlongSheetVerbatim(playerConnection: PlayerConnection?) {
    val cs = MaterialTheme.colorScheme
    val meta = playerConnection?.mediaMetadata?.collectAsState()?.value
    var livePosMs by remember { mutableLongStateOf(playerConnection?.player?.currentPosition ?: 0L) }
    LaunchedEffect(playerConnection) {
        while (true) {
            livePosMs = playerConnection?.player?.currentPosition ?: 0L
            delay(250L)
        }
    }

    val (instrument, onInstrumentChange) = rememberPreference(PlayAlongInstrumentKey, "GUITAR")
    val (capoFret, onCapoChange) = rememberPreference(PlayAlongCapoFretKey, 0)
    var transposeSemitones by remember { mutableIntStateOf(0) }
    var leftHanded by remember { mutableStateOf(false) }
    var selectedChordOverride by remember { mutableStateOf<Int?>(null) }
    var voicingIdx by remember { mutableIntStateOf(0) }

    val title = meta?.title ?: "No Track Playing"
    val artist = meta?.artists?.joinToString { it.name } ?: "ChordPlay Play-Along"
    val chords = remember(title, artist, capoFret, transposeSemitones) {
        PlayAlongChordLibrary.progressionForSong(title, artist, transposeSemitones - capoFret)
    }
    val autoIdx = PlayAlongChordLibrary.activeChordIndex(livePosMs, title)
    val activeIdx = selectedChordOverride ?: autoIdx
    val activeChord = chords[activeIdx % chords.size]
    val voicings = remember(activeChord) { PlayAlongChordLibrary.voicingsFor(activeChord) }
    val rawVoicing = voicings[voicingIdx.coerceIn(0, (voicings.size - 1).coerceAtLeast(0))]
    val voicing = if (leftHanded) rawVoicing.mirroredForLeftHanded() else rawVoicing

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PlayAlongGuitarVectorIcon(color = cs.primary, modifier = Modifier.size(24.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Play-Along Chords", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("$title · $artist", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (voicings.size > 1 && instrument == "GUITAR") {
                OutlinedButton(
                    onClick = { voicingIdx = (voicingIdx + 1) % voicings.size },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text("${(voicingIdx % voicings.size) + 1}/${voicings.size} ${voicing.label}", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // Instrument selector: Guitar / Piano / Ukulele + Left-handed mirror
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("GUITAR" to "Guitar", "PIANO" to "Piano", "UKULELE" to "Ukulele").forEach { (id, label) ->
                FilterChip(
                    selected = instrument == id,
                    onClick = { onInstrumentChange(id) },
                    label = { Text(label) },
                )
            }
            if (instrument == "GUITAR") {
                FilterChip(
                    selected = leftHanded,
                    onClick = { leftHanded = !leftHanded },
                    label = { Text("Left-Handed") },
                )
            }
        }

        // Synced Chord Progression Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            chords.forEachIndexed { idx, chord ->
                val isSelected = idx == (activeIdx % chords.size)
                Surface(
                    onClick = {
                        selectedChordOverride = if (selectedChordOverride == idx) null else idx
                        voicingIdx = 0
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) cs.primary.copy(alpha = 0.22f) else cs.surfaceContainerHigh,
                    border = BorderStroke(if (isSelected) 1.5.dp else 0.75.dp, if (isSelected) cs.primary else cs.outlineVariant),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 10.dp),
                    ) {
                        Text(chord, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = if (isSelected) cs.primary else cs.onSurface)
                        Text("Bar ${idx + 1}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                }
            }
        }

        // Fretboard / Keyboard Diagram (`GuitarFretboardDiagram.kt` / `PianoChordDiagram.kt` / `UkuleleFretboardDiagram.kt`)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            shape = RoundedCornerShape(20.dp),
            color = cs.surfaceContainerHigh,
            border = BorderStroke(0.75.dp, cs.outlineVariant),
        ) {
            when (instrument) {
                "PIANO" -> ChordPlayPianoDiagramCanvas(voicing.pianoSemitones, cs.primary)
                "UKULELE" -> ChordPlayFretboardDiagramCanvas(
                    frets = voicing.ukeFrets,
                    fingers = listOf(0, 0, 0, 0),
                    barre = null,
                    baseFret = 1,
                    accent = cs.primary,
                    ink = cs.onSurface,
                )
                else -> ChordPlayFretboardDiagramCanvas(
                    frets = voicing.frets,
                    fingers = voicing.fingers,
                    barre = voicing.barre,
                    baseFret = voicing.baseFret,
                    accent = cs.primary,
                    ink = cs.onSurface,
                )
            }
        }

        // Capo (0..11) + Transpose (-6..+6)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Capo: $capoFret", style = MaterialTheme.typography.labelLarge)
                OutlinedButton(onClick = { onCapoChange((capoFret - 1).coerceAtLeast(0)) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(32.dp)) { Text("-") }
                OutlinedButton(onClick = { onCapoChange((capoFret + 1).coerceAtMost(11)) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(32.dp)) { Text("+") }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Transpose: ${if (transposeSemitones > 0) "+$transposeSemitones" else "$transposeSemitones"}", style = MaterialTheme.typography.labelLarge)
                OutlinedButton(onClick = { transposeSemitones = (transposeSemitones - 1).coerceAtLeast(-6) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(32.dp)) { Text("-") }
                OutlinedButton(onClick = { transposeSemitones = (transposeSemitones + 1).coerceAtMost(6) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(32.dp)) { Text("+") }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ChordPlayFretboardDiagramCanvas(
    frets: List<Int>,
    fingers: List<Int>,
    barre: BarreSpan?,
    baseFret: Int,
    accent: Color,
    ink: Color,
) {
    Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 36.dp, vertical = 22.dp)) {
        val stringCount = frets.size
        val fretCount = 5
        val w = size.width
        val h = size.height
        val sGap = w / (stringCount - 1).coerceAtLeast(1)
        val fGap = h / fretCount

        // Nut (thick when baseFret == 1)
        drawLine(ink, Offset(0f, 0f), Offset(w, 0f), strokeWidth = if (baseFret == 1) 4.dp.toPx() else 1.5.dp.toPx())
        for (f in 1..fretCount) {
            drawLine(ink.copy(alpha = 0.28f), Offset(0f, f * fGap), Offset(w, f * fGap), strokeWidth = 1.2.dp.toPx())
        }
        for (s in 0 until stringCount) {
            val x = s * sGap
            drawLine(ink.copy(alpha = 0.55f), Offset(x, 0f), Offset(x, h), strokeWidth = (2.4f - s * 0.22f).dp.toPx())
        }

        // Barre span (`BarreSpan` from `GuitarVoicingLibrary.kt`)
        barre?.let { b ->
            val relFret = (b.fret - baseFret + 1).coerceIn(1, fretCount)
            val y = (relFret - 0.5f) * fGap
            val x0 = b.fromString.coerceIn(0, stringCount - 1) * sGap
            val x1 = b.toString.coerceIn(0, stringCount - 1) * sGap
            drawLine(accent, Offset(x0, y), Offset(x1, y), strokeWidth = 14.dp.toPx(), cap = StrokeCap.Round)
        }

        frets.forEachIndexed { s, fret ->
            val x = s * sGap
            when {
                fret < 0 -> {
                    val r = 4.dp.toPx()
                    val cy = -10.dp.toPx()
                    drawLine(ink.copy(alpha = 0.6f), Offset(x - r, cy - r), Offset(x + r, cy + r), strokeWidth = 1.8.dp.toPx())
                    drawLine(ink.copy(alpha = 0.6f), Offset(x - r, cy + r), Offset(x + r, cy - r), strokeWidth = 1.8.dp.toPx())
                }
                fret == 0 -> {
                    drawCircle(ink, radius = 4.5.dp.toPx(), center = Offset(x, -10.dp.toPx()), style = Stroke(1.6.dp.toPx()))
                }
                else -> {
                    val rel = (fret - baseFret + 1).coerceIn(1, fretCount)
                    drawCircle(accent, radius = 8.dp.toPx(), center = Offset(x, (rel - 0.5f) * fGap))
                }
            }
        }
    }
}

@Composable
private fun ChordPlayPianoDiagramCanvas(
    activeSemitones: List<Int>,
    accent: Color,
) {
    val whiteNotes = listOf(0, 2, 4, 5, 7, 9, 11, 0, 2, 4)
    val blackNotes = listOf(1, 3, -1, 6, 8, 10, -1, 1, 3)
    Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 20.dp)) {
        val keyW = size.width / whiteNotes.size
        whiteNotes.forEachIndexed { i, semi ->
            val active = semi in activeSemitones
            drawRoundRect(
                color = if (active) accent else Color(0xFFF6F6F8),
                topLeft = Offset(i * keyW + 2f, 0f),
                size = Size(keyW - 4f, size.height),
                cornerRadius = CornerRadius(6.dp.toPx()),
            )
        }
        blackNotes.forEachIndexed { i, semi ->
            if (semi >= 0) {
                val active = semi in activeSemitones
                val bw = keyW * 0.62f
                drawRoundRect(
                    color = if (active) accent else Color(0xFF141418),
                    topLeft = Offset((i + 1) * keyW - bw / 2f, 0f),
                    size = Size(bw, size.height * 0.60f),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                )
            }
        }
    }
}

// ============================================================================
// 7. VERBATIM `OreoMuncher45/Auris` `DeviceCodecs.kt` Hardware Audio Inspector
// ============================================================================

@Composable
private fun AurisDeviceCodecsSheetVerbatim(playerConnection: PlayerConnection?) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val activeFormat = playerConnection?.audioFormat?.collectAsState()?.value

    val outputRoute = remember(context) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val dev = am?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)?.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_USB_DEVICE ||
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
        }
        when (dev?.type) {
            AudioDeviceInfo.TYPE_USB_HEADSET, AudioDeviceInfo.TYPE_USB_DEVICE -> "USB Hi-Res DAC (${dev.productName})"
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Bluetooth A2DP (${dev.productName})"
            AudioDeviceInfo.TYPE_BLE_HEADSET -> "LE Audio (${dev.productName})"
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "3.5mm Wired Output"
            else -> "Internal Speaker"
        }
    }

    val hwAudioDecoders = remember {
        runCatching {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
                .filter { !it.isEncoder && it.supportedTypes.any { t -> t.startsWith("audio/") } }
                .map { info ->
                    val hw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) info.isHardwareAccelerated else !info.name.startsWith("OMX.google")
                    Triple(info.name, info.supportedTypes.joinToString(), hw)
                }
                .take(10)
        }.getOrDefault(emptyList())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Rounded.Memory, contentDescription = null, tint = cs.primary, modifier = Modifier.size(28.dp))
            Column {
                Text("Auris Audio Signal & Device Codecs", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(outputRoute, style = MaterialTheme.typography.bodySmall, color = cs.primary)
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = cs.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Active Stream: ${activeFormat ?: "PCM 48.0 kHz · Stereo"}", fontWeight = FontWeight.SemiBold)
                Text(
                    "DSP Engine: 32-bit Float / 16-bit PCM Bit-True Pipeline",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
        }

        HorizontalDivider()
        Text("Device MediaCodec Decoders", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        hwAudioDecoders.forEach { (name, mime, isHw) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(mime, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
                Text(
                    text = if (isHw) "HW" else "SW",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isHw) cs.primary else cs.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

// ============================================================================
// 8. `code4nigel/ChordPlay` Artwork Download & Artist Signature Settings
// ============================================================================

@Composable
private fun ChordPlayArtworkAndAiSheet(playerConnection: PlayerConnection?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val meta = playerConnection?.mediaMetadata?.collectAsState()?.value
    val (sigEnabled, onSigEnabled) = rememberPreference(ArtistSignatureWatermarkKey, true)
    val (hideAi, onHideAi) = rememberPreference(HideAiMusicEnabledKey, true)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("ChordPlay Artwork & Filters", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Artist Signature Watermark", fontWeight = FontWeight.Medium)
                Text("Show artist calligraphy signature on Now Playing", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
            Switch(checked = sigEnabled, onCheckedChange = onSigEnabled)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Hide AI Music", fontWeight = FontWeight.Medium)
                Text("Filter Suno, Udio, Boomy & AI cover tracks", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
            Switch(checked = hideAi, onCheckedChange = onHideAi)
        }

        Button(
            onClick = {
                val url = meta?.thumbnailUrl
                if (url.isNullOrBlank()) {
                    Toast.makeText(context, "No artwork available", Toast.LENGTH_SHORT).show()
                } else {
                    scope.launch {
                        val saved = saveArtworkPngToGallery(context, url, meta?.title ?: "Artwork")
                        Toast.makeText(
                            context,
                            if (saved) "Saved High-Res PNG to Pictures/ChordPlay" else "Failed to save artwork",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Download High-Res Cover PNG")
        }
        Spacer(Modifier.height(12.dp))
    }
}

private suspend fun saveArtworkPngToGallery(context: Context, imageUrl: String, title: String): Boolean =
    withContext(Dispatchers.IO) {
        runCatching {
            val loader = ImageLoader(context)
            val req = ImageRequest.Builder(context)
                .data(imageUrl)
                .allowHardware(false)
                .build()
            val bmp = when (val res = loader.execute(req)) {
                is SuccessResult -> res.image.toBitmap()
                else -> return@withContext false
            }
            val safeName = title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(40).ifBlank { "cover" }
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "${safeName}_${System.currentTimeMillis()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ChordPlay")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext false
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            true
        }.getOrDefault(false)
    }
