/*
 * Noctyra Music (2026)
 * Ported & adapted from Auris FlowScreen.kt by OreoMuncher45 (https://github.com/OreoMuncher45/Auris)
 * Licensed under GPL-3.0
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package moe.rukamori.archivetune.ui.screens.noctyra

import android.widget.Toast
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.innertube.SearchFilter
import moe.rukamori.archivetune.innertube.YouTube
import moe.rukamori.archivetune.innertube.models.SongItem
import moe.rukamori.archivetune.models.toMediaMetadata
import moe.rukamori.archivetune.playback.queues.YouTubeQueue
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.ui.screens.settings.components.YumaSettingsScaffold
import moe.rukamori.archivetune.ui.settings.SettingsDimensions
import moe.rukamori.archivetune.ui.theme.yumaGlassCard
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class FlowMood(
    val titleRes: Int,
    val accent: Color,
    val queryKeyword: String,
) {
    ENERGIZE(R.string.aura_flow_mood_energize, Color(0xFFFF4D79), "upbeat energetic"),
    CHILL(R.string.aura_flow_mood_chill, Color(0xFF4ADEDE), "chill atmospheric relax"),
    FOCUS(R.string.aura_flow_mood_focus, Color(0xFF7B61FF), "deep focus instrumental ambient"),
    WORKOUT(R.string.aura_flow_mood_workout, Color(0xFFFF8A00), "high tempo workout"),
    MELANCHOLY(R.string.aura_flow_mood_melancholy, Color(0xFF5E9BFF), "emotional late night acoustic"),
    LATE_NIGHT(R.string.aura_flow_mood_late_night, Color(0xFFB36BFF), "midnight synthwave lo-fi"),
}

private enum class FlowTunerMode(val titleRes: Int, val querySuffix: String) {
    BALANCED(R.string.default_, "mix"),
    DISCOVERY(R.string.aura_flow_tuner_discovery, "undiscovered indie gems"),
    FAMILIAR(R.string.aura_flow_tuner_familiar, "popular hits classics"),
}

private val FLOW_TUNER_GENRES = listOf(
    "Synthwave", "Indie Pop", "Alternative R&B", "Lo-Fi", "Electronic",
    "J-Pop", "K-Pop", "Rock", "Hip-Hop", "Jazz Fusion", "Dream Pop", "Classical",
)

@Composable
fun AuraFlowScreen(
    navController: NavController,
) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val scope = rememberCoroutineScope()

    var selectedMood by remember { mutableStateOf(FlowMood.CHILL) }
    var selectedTuner by remember { mutableStateOf(FlowTunerMode.BALANCED) }
    val selectedGenres = remember { mutableStateListOf<String>() }
    var isLaunching by remember { mutableStateOf(false) }

    val infinite = rememberInfiniteTransition(label = "aura_flow_orb")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "aura_phase",
    )

    fun startAuraFlow() {
        if (isLaunching) return
        isLaunching = true
        scope.launch {
            val genrePart = if (selectedGenres.isNotEmpty()) {
                selectedGenres.joinToString(" ")
            } else {
                ""
            }
            val query = listOf(selectedMood.queryKeyword, genrePart, selectedTuner.querySuffix)
                .filter { it.isNotBlank() }
                .joinToString(" ")

            val seedSong = withContext(Dispatchers.IO) {
                runCatching {
                    YouTube.search(query, SearchFilter.FILTER_SONG)
                        .getOrNull()
                        ?.items
                        ?.filterIsInstance<SongItem>()
                        ?.shuffled()
                        ?.firstOrNull()
                }.getOrNull()
            }

            isLaunching = false
            if (seedSong != null && playerConnection != null) {
                playerConnection.playQueue(
                    YouTubeQueue.radio(seedSong.toMediaMetadata()),
                )
                Toast.makeText(
                    context,
                    "Aura Flow ∞ started: ${seedSong.title}",
                    Toast.LENGTH_SHORT,
                ).show()
            } else {
                Toast.makeText(
                    context,
                    context.getString(R.string.error_unknown),
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    YumaSettingsScaffold(
        title = { Text(stringResource(R.string.aura_flow_title)) },
        onBackClick = { navController.navigateUp() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Auris Flow ∞ Hero Card with Animated Lemniscate Infinity Ribbon
            val heroShape = RoundedCornerShape(26.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .yumaGlassCard(shape = heroShape)
                    .clip(heroShape),
                contentAlignment = Alignment.Center,
            ) {
                val accent = selectedMood.accent
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.44f
                    val scale = size.width * 0.26f

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.34f),
                                accent.copy(alpha = 0.10f),
                                Color.Transparent,
                            ),
                            center = Offset(cx, cy),
                            radius = size.minDimension * 0.58f,
                        ),
                        radius = size.minDimension * 0.58f,
                        center = Offset(cx, cy),
                    )

                    // Parametric Bernoulli Lemniscate (Flow ∞)
                    val path = Path()
                    val steps = 96
                    for (i in 0..steps) {
                        val t = (i.toFloat() / steps) * (2.0 * PI).toFloat() + phase * 0.5f
                        val denom = 1f + sin(t) * sin(t)
                        val x = cx + (scale * cos(t)) / denom
                        val y = cy + (scale * 0.85f * sin(t) * cos(t)) / denom
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()

                    drawPath(
                        path = path,
                        color = accent.copy(alpha = 0.28f),
                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawPath(
                        path = path,
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.White, accent, Color.White),
                        ),
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.aura_flow_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = stringResource(R.string.aura_flow_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Mood Selector Grid
            val cardShape = RoundedCornerShape(20.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .yumaGlassCard(shape = cardShape)
                    .clip(cardShape)
                    .padding(16.dp),
            ) {
                Text(
                    text = "Select Your Aura Mood",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FlowMood.entries.forEach { mood ->
                        val selected = mood == selectedMood
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) mood.accent.copy(alpha = 0.26f)
                                    else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f),
                                )
                                .border(
                                    1.dp,
                                    if (selected) mood.accent else Color.Transparent,
                                    RoundedCornerShape(50),
                                )
                                .clickable { selectedMood = mood }
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = stringResource(mood.titleRes),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Flow Tuner (Balanced | Discovery | Familiar)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .yumaGlassCard(shape = cardShape)
                    .clip(cardShape)
                    .padding(16.dp),
            ) {
                Text(
                    text = "Flow Tuner",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FlowTunerMode.entries.forEach { tuner ->
                        val selected = tuner == selectedTuner
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) selectedMood.accent.copy(alpha = 0.25f)
                                    else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f),
                                )
                                .clickable { selectedTuner = tuner }
                                .padding(vertical = 10.dp),
                        ) {
                            Text(
                                text = stringResource(tuner.titleRes),
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Seed Genres (Optional)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FLOW_TUNER_GENRES.forEach { genre ->
                        val active = genre in selectedGenres
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                                    else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.36f),
                                )
                                .clickable {
                                    if (active) selectedGenres.remove(genre)
                                    else if (selectedGenres.size < 3) selectedGenres.add(genre)
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = genre,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Launch Flow ∞ Button
            Button(
                onClick = ::startAuraFlow,
                enabled = !isLaunching,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(bottom = 8.dp),
            ) {
                if (isLaunching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.radio),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.aura_flow_start),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
