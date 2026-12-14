package moe.rukamori.archivetune.ui.player.player_0.decks

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.FullPlayerDeckStyle
import moe.rukamori.archivetune.constants.MusicVideoMaxHeightKey
import moe.rukamori.archivetune.floating.FloatingLyricsController
import moe.rukamori.archivetune.ui.haptics.rememberYumaHaptics
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.ui.player.player_0.PlayerInlineLyricsStrip
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.player.video.MusicVideoEngine
import moe.rukamori.archivetune.ui.player.video.MusicVideoSurface
import moe.rukamori.archivetune.ui.screens.noctyra.MochyConnectController
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.LocalArchiveTuneFontFamily
import moe.rukamori.archivetune.ui.theme.LocalMeloRuntimeConfig
import moe.rukamori.archivetune.ui.theme.MeloDotMatrixFontFamily
import moe.rukamori.archivetune.ui.theme.MeloPressDent
import moe.rukamori.archivetune.ui.theme.MeloScrubberVisualStyle
import moe.rukamori.archivetune.ui.theme.MeloSansFontFamily
import moe.rukamori.archivetune.ui.theme.meloPressShade
import moe.rukamori.archivetune.ui.theme.meloPressSink
import moe.rukamori.archivetune.ui.theme.rememberMeloPressDent
import moe.rukamori.archivetune.ui.theme.meloArtworkRim
import moe.rukamori.archivetune.ui.theme.meloGlassSurface
import moe.rukamori.archivetune.ui.theme.meloPress
import moe.rukamori.archivetune.utils.rememberPreference

internal fun formatExpandedDeckTime(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    return "%d:%02d".format(totalSec / 60, totalSec % 60)
}

/**
 * Shared top utility header across all custom Now Playing Decks:
 * - Collapse sheet button
 * - Song / Video pill + 1-tap `Layar Penuh` (Fullscreen MV) trigger
 * - 1-tap Floating Lyrics overlay toggle
 * - 1-tap Mochy `Sambungkan` device output & link trigger
 * - 1-tap 22-Deck Gallery switcher + More menu
 */
@Composable
internal fun DeckQuickUtilityTopBar(
    eyebrow: String,
    subtitle: String?,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    onOpenMore: () -> Unit,
    contentColor: Color = Color.White,
    accentColor: Color = Color.White,
    fontFamily: FontFamily = LocalArchiveTuneFontFamily.current,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val haptics = rememberYumaHaptics()
    val floatingSnap by FloatingLyricsController.snapshot.collectAsState()
    val floatingLyricsEnabled = floatingSnap.userEnabled || floatingSnap.enabled

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.09f))
                    .clickable {
                        haptics.click()
                        onCollapseClick()
                    },
            ) {
                Icon(
                    painter = painterResource(R.drawable.expand_more),
                    contentDescription = "Minimize",
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
            ) {
                Text(
                    text = eyebrow,
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = contentColor.copy(alpha = 0.58f),
                        fontFamily = fontFamily,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = TextStyle(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor.copy(alpha = 0.90f),
                            fontFamily = fontFamily,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(contentColor.copy(alpha = 0.09f))
                        .clickable {
                            haptics.click()
                            onOpenDeckPicker()
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_palette),
                        contentDescription = "Now Playing Decks",
                        tint = contentColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(contentColor.copy(alpha = 0.09f))
                        .clickable {
                            haptics.click()
                            onOpenMore()
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.more_vert),
                        contentDescription = "More",
                        tint = contentColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Compact Horizontally Scrollable Utility Pill Strip: Video + N-Zik Visualizer + Dynamic Island + Float Lirik + Sambungkan
        val (visType, onVisTypeChange) = moe.rukamori.archivetune.utils.rememberEnumPreference(
            moe.rukamori.archivetune.constants.PlayerVisualizerTypeKey,
            defaultValue = moe.rukamori.archivetune.constants.NoctyraVisualizerType.M3E_AND_FANCY,
        )
        val (islandMode, onIslandModeChange) = moe.rukamori.archivetune.utils.rememberEnumPreference(
            moe.rukamori.archivetune.constants.BitChordDynamicIslandModeKey,
            defaultValue = moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.IN_APP,
        )
        var isSongCachedZeroQuota by remember(floatingSnap.songId) { mutableStateOf(false) }
        LaunchedEffect(floatingSnap.songId, playerConnection?.service) {
            val id = floatingSnap.songId
            val svc = playerConnection?.service
            if (id.isBlank() || svc == null) {
                isSongCachedZeroQuota = false
                return@LaunchedEffect
            }
            val keys = listOf(
                moe.rukamori.archivetune.playback.engine.ytStreamCacheKey(id),
                moe.rukamori.archivetune.playback.engine.flacStreamCacheKey(id),
                id,
                moe.rukamori.archivetune.playback.engine.flacCacheKey(id),
            )
            while (kotlinx.coroutines.currentCoroutineContext()[kotlinx.coroutines.Job]?.isActive != false) {
                val cachedNow = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    listOf(svc.downloadCache, svc.playerCache).any { cache ->
                        keys.any { k ->
                            val len = runCatching {
                                cache.getContentMetadata(k)
                                    .get(androidx.media3.datasource.cache.ContentMetadata.KEY_CONTENT_LENGTH, -1L)
                            }.getOrDefault(-1L)
                            len > 0L && runCatching { cache.isCached(k, 0L, len) }.getOrDefault(false)
                        }
                    }
                }
                isSongCachedZeroQuota = cachedNow
                if (cachedNow) break
                kotlinx.coroutines.delay(2500L)
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
                if (isSongCachedZeroQuota) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E).copy(alpha = 0.24f))
                            .border(0.75.dp, Color(0xFF4ADE80).copy(alpha = 0.60f), CircleShape)
                            .clickable {
                                haptics.click()
                                android.widget.Toast.makeText(
                                    context,
                                    "⚡ Lagu ini sudah 100% di Cache — bisa diputar ulang kapan saja (online/offline) tanpa kuota!",
                                    android.widget.Toast.LENGTH_SHORT,
                                ).show()
                            }
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "⚡ Cache 0 Kuota",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFBBF7D0),
                                fontFamily = fontFamily,
                            ),
                        )
                    }
                }
                // 1-tap N-Zik Visualizer Cycle Pill
                val visActive = visType != moe.rukamori.archivetune.constants.NoctyraVisualizerType.DISABLED
                val visShortLabel = when (visType) {
                    moe.rukamori.archivetune.constants.NoctyraVisualizerType.DISABLED -> "N-Zik OFF"
                    moe.rukamori.archivetune.constants.NoctyraVisualizerType.M3E_AND_FANCY -> "N-Zik M3E+Spec"
                    moe.rukamori.archivetune.constants.NoctyraVisualizerType.M3E_GEOMETRY -> "N-Zik M3E"
                    moe.rukamori.archivetune.constants.NoctyraVisualizerType.FANCY -> "N-Zik Fancy"
                    moe.rukamori.archivetune.constants.NoctyraVisualizerType.CIRCULAR -> "N-Zik Halo"
                    moe.rukamori.archivetune.constants.NoctyraVisualizerType.DOUBLESIDE_CIRCULAR -> "N-Zik DualHalo"
                    moe.rukamori.archivetune.constants.NoctyraVisualizerType.STACKED -> "N-Zik LED"
                    moe.rukamori.archivetune.constants.NoctyraVisualizerType.FULL -> "N-Zik Full"
                    moe.rukamori.archivetune.constants.NoctyraVisualizerType.ONESIDE -> "N-Zik Edge"
                    moe.rukamori.archivetune.constants.NoctyraVisualizerType.DOUBLESIDE -> "N-Zik Mirror"
                    moe.rukamori.archivetune.constants.NoctyraVisualizerType.ANALOG_WAVE -> "N-Zik Wave"
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (visActive) accentColor.copy(alpha = 0.22f)
                            else contentColor.copy(alpha = 0.08f)
                        )
                        .border(
                            0.75.dp,
                            if (visActive) accentColor.copy(alpha = 0.48f)
                            else contentColor.copy(alpha = 0.14f),
                            CircleShape,
                        )
                        .clickable {
                            haptics.click()
                            val entries = moe.rukamori.archivetune.constants.NoctyraVisualizerType.entries
                            val nextIdx = (entries.indexOf(visType) + 1) % entries.size
                            onVisTypeChange(entries[nextIdx])
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.graphic_eq),
                            contentDescription = "N-Zik Visualizer",
                            tint = if (visActive) accentColor else contentColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = visShortLabel,
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (visActive) accentColor else contentColor.copy(alpha = 0.85f),
                                fontFamily = fontFamily,
                            ),
                        )
                    }
                }

                // 1-tap BitChord Dynamic Island toggle pill
                val islandActive = islandMode != moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.OFF
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (islandActive) accentColor.copy(alpha = 0.22f)
                            else contentColor.copy(alpha = 0.08f)
                        )
                        .border(
                            0.75.dp,
                            if (islandActive) accentColor.copy(alpha = 0.45f)
                            else contentColor.copy(alpha = 0.14f),
                            CircleShape,
                        )
                        .clickable {
                            haptics.click()
                            val next = when (islandMode) {
                                moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.OFF ->
                                    moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.IN_APP
                                moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.IN_APP ->
                                    moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.SYSTEM_WIDE
                                moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.SYSTEM_WIDE ->
                                    moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.OFF
                            }
                            moe.rukamori.archivetune.floating.FloatingLyricsController.setDynamicIslandMode(context, next)
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = when (islandMode) {
                            moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.IN_APP -> "🏝 Island ON"
                            moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.SYSTEM_WIDE -> "🏝 Island Global"
                            moe.rukamori.archivetune.constants.BitChordDynamicIslandMode.OFF -> "🏝 Island OFF"
                        },
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (islandActive) accentColor else contentColor.copy(alpha = 0.82f),
                            fontFamily = fontFamily,
                        ),
                    )
                }

                // Song | Video toggle
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (videoModeEnabled) accentColor.copy(alpha = 0.22f)
                            else contentColor.copy(alpha = 0.08f)
                        )
                        .border(
                            0.75.dp,
                            if (videoModeEnabled) accentColor.copy(alpha = 0.45f)
                            else contentColor.copy(alpha = 0.14f),
                            CircleShape,
                        )
                        .clickable {
                            haptics.click()
                            val next = !videoModeEnabled
                            onVideoModeChange(next)
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            painter = painterResource(if (videoModeEnabled) R.drawable.slow_motion_video else R.drawable.music_note),
                            contentDescription = null,
                            tint = if (videoModeEnabled) accentColor else contentColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = if (videoModeEnabled) "Video ON" else "Video MV",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (videoModeEnabled) accentColor else contentColor.copy(alpha = 0.85f),
                                fontFamily = fontFamily,
                            ),
                        )
                    }
                }

                // Direct 1-tap Fullscreen Video pill (opens cinema overlay immediately!)
                if (videoModeEnabled) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.24f))
                            .border(0.75.dp, accentColor.copy(alpha = 0.55f), CircleShape)
                            .clickable {
                                haptics.click()
                                onVideoModeChange(true)
                                MusicVideoEngine.openFullscreen()
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_fullscreen),
                                contentDescription = "Layar Penuh",
                                tint = contentColor,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Layar Penuh",
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = contentColor,
                                    fontFamily = fontFamily,
                                ),
                            )
                        }
                    }
                }

                // 1-tap Floating Lyrics pill
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (floatingLyricsEnabled) accentColor.copy(alpha = 0.22f)
                            else contentColor.copy(alpha = 0.08f)
                        )
                        .border(
                            0.75.dp,
                            if (floatingLyricsEnabled) accentColor.copy(alpha = 0.45f)
                            else contentColor.copy(alpha = 0.14f),
                            CircleShape,
                        )
                        .clickable {
                            haptics.click()
                            FloatingLyricsController.toggleFloatingLyrics(context)
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.lyrics),
                            contentDescription = "Floating Lyrics",
                            tint = if (floatingLyricsEnabled) accentColor else contentColor.copy(alpha = 0.82f),
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Float Lirik",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (floatingLyricsEnabled) accentColor else contentColor.copy(alpha = 0.82f),
                                fontFamily = fontFamily,
                            ),
                        )
                    }
                }

                // 1-tap Mochy Sambungkan pill
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(contentColor.copy(alpha = 0.08f))
                        .border(0.75.dp, contentColor.copy(alpha = 0.14f), CircleShape)
                        .clickable {
                            haptics.click()
                            MochyConnectController.openSheet()
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.link),
                            contentDescription = "Sambungkan",
                            tint = contentColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Sambungkan",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = contentColor.copy(alpha = 0.85f),
                                fontFamily = fontFamily,
                            ),
                        )
                    }
                }
        }
    }
}

/**
 * Renders live inline `MusicVideoSurface` when `videoModeEnabled == true`,
 * or falls back to the deck's bespoke artwork stage when `videoModeEnabled == false`.
 */
@Composable
internal fun DeckArtworkOrVideoStage(
    videoModeEnabled: Boolean,
    coverUrl: String,
    trackId: String = "",
    title: String = "",
    artist: String = "",
    cornerRadius: Dp = 20.dp,
    modifier: Modifier = Modifier,
    artworkContent: @Composable BoxScope.() -> Unit,
) {
    val playerConnection = LocalPlayerConnection.current
    val (musicVideoMaxHeight) = rememberPreference(MusicVideoMaxHeightKey, defaultValue = 720)
    val (visType) = moe.rukamori.archivetune.utils.rememberEnumPreference(
        moe.rukamori.archivetune.constants.PlayerVisualizerTypeKey,
        defaultValue = moe.rukamori.archivetune.constants.NoctyraVisualizerType.M3E_AND_FANCY,
    )
    val isCircularHalo = visType == moe.rukamori.archivetune.constants.NoctyraVisualizerType.CIRCULAR ||
        visType == moe.rukamori.archivetune.constants.NoctyraVisualizerType.DOUBLESIDE_CIRCULAR
    val haloVisState = moe.rukamori.archivetune.ui.player.visualizer.rememberAudioVisualizerState(
        active = isCircularHalo && !videoModeEnabled,
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier,
    ) {
        if (videoModeEnabled && trackId.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(Color.Black)
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(cornerRadius)),
            ) {
                MusicVideoSurface(
                    primaryPlayer = playerConnection?.player,
                    enabled = true,
                    trackId = trackId,
                    title = title,
                    artist = artist,
                    maxHeight = musicVideoMaxHeight,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else {
            if (isCircularHalo) {
                moe.rukamori.archivetune.ui.player.visualizer.NoctyraVisualizerOverlay(
                    type = visType,
                    visualizerState = haloVisState,
                    accentColor = Color(0xFF7CE8FF),
                    secondaryColor = Color.White,
                    alphaMultiplier = 0.85f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                )
            }
            artworkContent()
        }
    }
}

/**
 * Interactive horizontal scrubber shared by custom decks (`onSeek` receives milliseconds!).
 */
@Composable
internal fun DeckInteractiveScrubber(
    progressMs: Long,
    durationMs: Long,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    activeColor: Color,
    trackColor: Color,
    timeColor: Color,
    trackHeight: Dp = 6.dp,
    showThumb: Boolean = true,
    fontFamily: FontFamily = LocalArchiveTuneFontFamily.current,
    modifier: Modifier = Modifier,
) {
    val safeDuration = durationMs.coerceAtLeast(1L)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    val liveFraction = (progressMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    val displayFraction = if (isDragging) dragFraction else liveFraction
    var widthPx by remember { mutableFloatStateOf(1f) }

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .onSizeChanged { widthPx = it.width.coerceAtLeast(1).toFloat() }
                .pointerInput(safeDuration) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / widthPx).coerceIn(0f, 1f)
                        onSeekStarted()
                        onSeek(frac * safeDuration.toFloat())
                    }
                }
                .pointerInput(safeDuration) {
                    detectDragGestures(
                        onDragStart = { start ->
                            isDragging = true
                            dragFraction = (start.x / widthPx).coerceIn(0f, 1f)
                            onSeekStarted()
                        },
                        onDragEnd = {
                            onSeek(dragFraction * safeDuration.toFloat())
                            isDragging = false
                        },
                        onDragCancel = { isDragging = false },
                        onDrag = { change, _ ->
                            change.consume()
                            dragFraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                        },
                    )
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(trackColor),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(displayFraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(activeColor),
                )
            }
            if (showThumb) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val x = (size.width * displayFraction).coerceIn(7.dp.toPx(), (size.width - 7.dp.toPx()).coerceAtLeast(7.dp.toPx()))
                    drawCircle(
                        color = activeColor,
                        radius = if (isDragging) 8.dp.toPx() else 6.dp.toPx(),
                        center = Offset(x, size.height / 2f),
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            val shownMs = if (isDragging) (dragFraction * safeDuration).toLong() else progressMs
            Text(
                text = formatExpandedDeckTime(shownMs),
                style = TextStyle(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = timeColor,
                    fontFamily = fontFamily,
                    fontFeatureSettings = "tnum",
                ),
            )
            Text(
                text = formatExpandedDeckTime(durationMs),
                style = TextStyle(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = timeColor,
                    fontFamily = fontFamily,
                    fontFeatureSettings = "tnum",
                ),
            )
        }
    }
}

/* ============================================================================
 * 5. MELO 1:1 STUDIO NOW PLAYING DECK (`aarush-io/melo` `FullPlayerContent`)
 * ============================================================================ */

@Composable
internal fun MeloStudioFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val meloConfig = LocalMeloRuntimeConfig.current
    val rawAccent = remember(state.vibrantColor) {
        val c = Color(state.vibrantColor)
        if (c.red + c.green + c.blue < 0.2f) Color(0xFF8AA4FF) else c
    }
    val secondaryBlob = remember(state.darkMutedColor) {
        val c = Color(state.darkMutedColor)
        if (c.red + c.green + c.blue < 0.08f) Color(0xFF3E2D68) else c
    }

    // 4-blob organic drift matching aarush-io/melo PlayerMeshBackdrop
    val infinite = rememberInfiniteTransition(label = "MeloMeshDrift")
    val driftPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "MeloDriftPhase",
    )

    val codecLabel = remember(state.codecInfo) {
        state.codecInfo.takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT) ?: "HI-RES STREAM"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // 4-blob organic mesh backdrop (`aarush-io/melo` PlayerMeshBackdrop)
        if (true) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .blur(64.dp),
            ) {
                val w = size.width
                val h = size.height
                val dx = cos(driftPhase) * w * 0.07f
                val dy = sin(driftPhase) * h * 0.05f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(rawAccent.copy(alpha = 0.44f), Color.Transparent),
                        center = Offset(w * 0.24f + dx, h * 0.22f + dy),
                        radius = w * 0.72f,
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.24f + dx, h * 0.22f + dy),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(secondaryBlob.copy(alpha = 0.42f), Color.Transparent),
                        center = Offset(w * 0.78f - dx, h * 0.30f + dy * 0.6f),
                        radius = w * 0.68f,
                    ),
                    radius = w * 0.68f,
                    center = Offset(w * 0.78f - dx, h * 0.30f + dy * 0.6f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(rawAccent.copy(alpha = 0.26f), Color.Transparent),
                        center = Offset(w * 0.32f - dy, h * 0.66f - dx * 0.5f),
                        radius = w * 0.64f,
                    ),
                    radius = w * 0.64f,
                    center = Offset(w * 0.32f - dy, h * 0.66f - dx * 0.5f),
                )
                drawRect(Color.Black.copy(alpha = 0.34f))
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = 14.dp),
        ) {
            // Drag pill indicator + utility bar
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .width(38.dp)
                    .height(4.5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.28f)),
            )

            DeckQuickUtilityTopBar(
                eyebrow = if (meloConfig.dotMatrixHeaders) "MELO · STUDIO" else "NOW PLAYING",
                subtitle = state.album ?: state.queueTitle,
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = Color.White,
                accentColor = Color.White,
                fontFamily = if (meloConfig.dotMatrixHeaders) MeloDotMatrixFontFamily else MeloSansFontFamily,
            )

            Spacer(modifier = Modifier.weight(0.45f))

            // Crisp Melo Artwork Rim OR Inline 16:9 Music Video Stage
            val coverScale by animateFloatAsState(
                targetValue = if (state.isPlaying) 1f else 0.93f,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
                label = "MeloArtworkScale",
            )
            DeckArtworkOrVideoStage(
                videoModeEnabled = videoModeEnabled,
                coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                cornerRadius = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 26.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .aspectRatio(1f)
                        .graphicsLayer {
                            scaleX = coverScale
                            scaleY = coverScale
                        }
                        .meloArtworkRim(RoundedCornerShape(18.dp)),
                ) {
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            if (showInlineLyrics && !videoModeEnabled) {
                Spacer(modifier = Modifier.height(10.dp))
                PlayerInlineLyricsStrip(
                    trackId = state.trackUrl,
                    playbackProgress = playbackProgress,
                    isPlaying = state.isPlaying,
                    lyricsSyncOffset = state.lyricsSyncOffset,
                    visible = showInlineLyrics,
                    onOpenLyrics = { onAction(PlayerAction.Lyrics) },
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }

            Spacer(modifier = Modifier.weight(0.55f))

            // Left-aligned Melo Title + Artist + QualityBadge + Circular Lyrics & Queue Pills
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 26.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = state.title,
                        style = TextStyle(
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp,
                            color = Color.White,
                            fontFamily = MeloSansFontFamily,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = state.artist,
                            style = TextStyle(
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.66f),
                                fontFamily = MeloSansFontFamily,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(0.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = codecLabel.take(14),
                                style = TextStyle(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontFamily = MeloSansFontFamily,
                                ),
                            )
                        }
                    }
                }

                // Lyrics circular glass button
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .meloGlassSurface(CircleShape, config = meloConfig, baseSurface = Color(0xFF1C1C1E))
                        .clickable {
                            haptics.click()
                            onAction(PlayerAction.Lyrics)
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.lyrics),
                        contentDescription = "Lyrics",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }

                // Queue circular glass button
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .meloGlassSurface(CircleShape, config = meloConfig, baseSurface = Color(0xFF1C1C1E))
                        .clickable {
                            haptics.click()
                            onOpenQueue()
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.queue_music),
                        contentDescription = "Queue",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Authentic 1:1 `MeloScrubber` (Plain / Cover Glow / Living Wave)
            MeloAuthenticScrubber(
                progressMs = progressMs,
                durationMs = state.durationMs,
                isPlaying = state.isPlaying,
                style = meloConfig.scrubberStyle,
                glowColor = rawAccent,
                onSeek = onSeek,
                onSeekStarted = onSeekStarted,
                modifier = Modifier.padding(horizontal = 26.dp),
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Melo Transport (`Prev` · `80.dp MeloPressDent Play/Pause` · `Next`)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
            ) {
                val prevDent = rememberMeloPressDent()
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .meloPressSink(prevDent, sinkScale = 0.88f)
                        .meloPressShade(prevDent)
                        .clickable(interactionSource = prevDent.interactions, indication = null) {
                            haptics.click()
                            onAction(PlayerAction.SkipPrevious)
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.skip_previous),
                        contentDescription = "Previous",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }

                val playDent = rememberMeloPressDent()
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(78.dp)
                        .meloPressSink(playDent, sinkScale = 0.90f)
                        .clip(CircleShape)
                        .background(Color.White)
                        .meloPressShade(playDent)
                        .clickable(interactionSource = playDent.interactions, indication = null) {
                            haptics.click()
                            onAction(PlayerAction.PlayPause)
                        },
                ) {
                    Icon(
                        painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                        contentDescription = "Play/Pause",
                        tint = Color.Black,
                        modifier = Modifier.size(34.dp),
                    )
                }

                val nextDent = rememberMeloPressDent()
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .meloPressSink(nextDent, sinkScale = 0.88f)
                        .meloPressShade(nextDent)
                        .clickable(interactionSource = nextDent.interactions, indication = null) {
                            haptics.click()
                            onAction(PlayerAction.SkipNext)
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.skip_next),
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 1:1 `aarush-io/melo` `BottomToggleRow`: 60.dp smooth capsule with 3 wide pill segments
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 26.dp)
                    .height(56.dp)
                    .meloGlassSurface(RoundedCornerShape(28.dp), config = meloConfig, baseSurface = Color(0xFF1C1C1E))
                    .padding(6.dp),
            ) {
                val shuffleOn = state.shuffleState != "off"
                val repeatOn = state.repeatState != "off"
                MeloBottomTogglePill(
                    iconRes = R.drawable.shuffle,
                    label = "Shuffle",
                    active = shuffleOn,
                    onClick = {
                        haptics.click()
                        onAction(PlayerAction.Shuffle)
                    },
                    modifier = Modifier.weight(1f),
                )
                MeloBottomTogglePill(
                    iconRes = if (state.repeatState == "one") R.drawable.ic_repeat_one else R.drawable.ic_repeat,
                    label = if (state.repeatState == "one") "One" else "Repeat",
                    active = repeatOn,
                    onClick = {
                        haptics.click()
                        onAction(PlayerAction.Repeat)
                    },
                    modifier = Modifier.weight(1f),
                )
                MeloBottomTogglePill(
                    iconRes = if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border,
                    label = if (state.isLiked) "Saved" else "Save",
                    active = state.isLiked,
                    onClick = {
                        haptics.click()
                        onAction(PlayerAction.ToggleLike)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MeloBottomTogglePill(
    iconRes: Int,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (active) Color.White else Color.Transparent,
        animationSpec = tween(200),
        label = "MeloToggleBg",
    )
    val fg by animateColorAsState(
        targetValue = if (active) Color.Black else Color.White.copy(alpha = 0.72f),
        animationSpec = tween(200),
        label = "MeloToggleFg",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxHeight()
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            tint = fg,
            modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                fontFamily = MeloSansFontFamily,
            ),
            maxLines = 1,
        )
    }
}

@Composable
internal fun MeloAuthenticScrubber(
    progressMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    style: MeloScrubberVisualStyle,
    glowColor: Color,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeDuration = durationMs.coerceAtLeast(1L)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    val liveFraction = (progressMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    val displayFraction = if (isDragging) dragFraction else liveFraction
    var widthPx by remember { mutableFloatStateOf(1f) }

    val barHeight by animateDpAsState(
        targetValue = if (isDragging) 13.dp else 7.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
        label = "MeloScrubberSwell",
    )
    val infinite = rememberInfiniteTransition(label = "MeloWaveScrubber")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "MeloWavePhase",
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(7.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .onSizeChanged { widthPx = it.width.coerceAtLeast(1).toFloat() }
                .pointerInput(safeDuration) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / widthPx).coerceIn(0f, 1f)
                        onSeekStarted()
                        onSeek(frac * safeDuration.toFloat())
                    }
                }
                .pointerInput(safeDuration) {
                    detectDragGestures(
                        onDragStart = { start ->
                            isDragging = true
                            dragFraction = (start.x / widthPx).coerceIn(0f, 1f)
                            onSeekStarted()
                        },
                        onDragEnd = {
                            onSeek(dragFraction * safeDuration.toFloat())
                            isDragging = false
                        },
                        onDragCancel = { isDragging = false },
                        onDrag = { change, _ ->
                            change.consume()
                            dragFraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                        },
                    )
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackH = barHeight.toPx()
                val cy = size.height / 2f
                val activeW = (size.width * displayFraction).coerceIn(0f, size.width)

                // Background capsule
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.16f),
                    topLeft = Offset(0f, cy - trackH / 2f),
                    size = Size(size.width, trackH),
                    cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
                )

                when (style) {
                    MeloScrubberVisualStyle.GLOW -> {
                        if (activeW > 2f) {
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    listOf(glowColor.copy(alpha = 0.55f), Color.White.copy(alpha = 0.70f)),
                                    startX = 0f,
                                    endX = activeW,
                                ),
                                topLeft = Offset(0f, cy - trackH * 1.15f),
                                size = Size(activeW, trackH * 2.3f),
                                cornerRadius = CornerRadius(trackH, trackH),
                                alpha = 0.35f,
                            )
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    listOf(glowColor, Color.White),
                                    startX = 0f,
                                    endX = activeW,
                                ),
                                topLeft = Offset(0f, cy - trackH / 2f),
                                size = Size(activeW, trackH),
                                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
                            )
                        }
                    }

                    MeloScrubberVisualStyle.WAVE -> {
                        if (activeW > 6f) {
                            val path = Path()
                            val amp = if (isPlaying) 4.5.dp.toPx() else 1.2.dp.toPx()
                            val wavelength = 28.dp.toPx()
                            var x = 0f
                            path.moveTo(0f, cy)
                            while (x <= activeW) {
                                val y = cy + sin((x / wavelength) * (2f * PI.toFloat()) - wavePhase) * amp
                                path.lineTo(x, y)
                                x += 3f
                            }
                            drawPath(
                                path = path,
                                color = Color.White,
                                style = Stroke(width = trackH * 0.62f, cap = StrokeCap.Round),
                            )
                        }
                    }

                    MeloScrubberVisualStyle.PLAIN -> {
                        if (activeW > 1f) {
                            drawRoundRect(
                                color = Color.White,
                                topLeft = Offset(0f, cy - trackH / 2f),
                                size = Size(activeW, trackH),
                                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
                            )
                        }
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            val shownMs = if (isDragging) (dragFraction * safeDuration).toLong() else progressMs
            val remainingMs = (safeDuration - shownMs).coerceAtLeast(0L)
            Text(
                text = formatExpandedDeckTime(shownMs),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.56f),
                    fontFamily = MeloSansFontFamily,
                    fontFeatureSettings = "tnum",
                ),
            )
            Text(
                text = "-${formatExpandedDeckTime(remainingMs)}",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.56f),
                    fontFamily = MeloSansFontFamily,
                    fontFeatureSettings = "tnum",
                ),
            )
        }
    }
}

/* ============================================================================
 * 6. BITCHORD AUDIOPHILE DUAL VU METER STUDIO DECK (`BITCHORD_STUDIO`)
 * ============================================================================ */

@Composable
internal fun BitChordStudioFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val amber = Color(0xFFFFB74D)
    val studioCyan = Color(0xFF4DD0E1)
    val infinite = rememberInfiniteTransition(label = "BitChordVu")
    val needleOsc by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1150, easing = LinearEasing)),
        label = "VuNeedle",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF14171D), Color(0xFF0A0C10))))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 16.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "BITCHORD · MASTERING CONSOLE",
                subtitle = state.codecInfo.takeIf { it.isNotBlank() } ?: "24-BIT / 96kHz PCM DIRECT",
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = Color(0xFFECEFF4),
                accentColor = amber,
                fontFamily = FontFamily.Monospace,
            )

            // Twin Warm-Backlit Analog VU Meters (L / R)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                val leftLevel = if (state.isPlaying) (0.58f + 0.28f * sin(needleOsc) + 0.08f * cos(needleOsc * 2.7f)).coerceIn(0.08f, 0.96f) else 0.06f
                val rightLevel = if (state.isPlaying) (0.55f + 0.26f * cos(needleOsc * 1.15f) + 0.10f * sin(needleOsc * 2.1f)).coerceIn(0.08f, 0.96f) else 0.06f
                AnalogVuMeterCard(channel = "CH L", level = leftLevel, modifier = Modifier.weight(1f))
                AnalogVuMeterCard(channel = "CH R", level = rightLevel, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.weight(0.5f))

            DeckArtworkOrVideoStage(
                videoModeEnabled = videoModeEnabled,
                coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                cornerRadius = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, Color(0xFF2E3440), RoundedCornerShape(14.dp)),
                ) {
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            if (showInlineLyrics && !videoModeEnabled) {
                Spacer(modifier = Modifier.height(8.dp))
                PlayerInlineLyricsStrip(
                    trackId = state.trackUrl,
                    playbackProgress = playbackProgress,
                    isPlaying = state.isPlaying,
                    lyricsSyncOffset = state.lyricsSyncOffset,
                    visible = showInlineLyrics,
                    onOpenLyrics = { onAction(PlayerAction.Lyrics) },
                    modifier = Modifier.padding(horizontal = 22.dp),
                )
            }

            Spacer(modifier = Modifier.weight(0.5f))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            ) {
                Text(
                    text = state.title,
                    style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${state.artist}  ·  BIT-PERFECT ENGINE",
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = studioCyan,
                        fontFamily = FontFamily.Monospace,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 44-Bar Waveform Scrubber
            WaveformBarsScrubber(
                progressMs = progressMs,
                durationMs = state.durationMs,
                seedKey = state.title,
                activeColor = amber,
                inactiveColor = Color.White.copy(alpha = 0.16f),
                onSeek = onSeek,
                onSeekStarted = onSeekStarted,
                modifier = Modifier.padding(horizontal = 22.dp),
            )

            Spacer(modifier = Modifier.height(14.dp))

            StandardCustomTransportRow(
                state = state,
                primaryBg = amber,
                primaryFg = Color(0xFF14171D),
                iconTint = Color.White,
                onAction = {
                    haptics.click()
                    onAction(it)
                },
                onOpenQueue = onOpenQueue,
            )
        }
    }
}

@Composable
private fun AnalogVuMeterCard(
    channel: String,
    level: Float,
    modifier: Modifier = Modifier,
) {
    val animatedLevel by animateFloatAsState(
        targetValue = level,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 320f),
        label = "VuNeedleLevel",
    )
    Box(
        modifier = modifier
            .height(78.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF2B2316), Color(0xFF1D170E))))
            .border(1.dp, Color(0xFFFFB74D).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(8.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pivot = Offset(size.width / 2f, size.height * 1.12f)
            val radius = size.height * 0.96f
            // Scale arc (-20dB .. 0dB amber, 0dB .. +3dB red peak)
            drawArc(
                color = Color(0xFFFFCC80).copy(alpha = 0.45f),
                startAngle = 212f,
                sweepAngle = 82f,
                useCenter = false,
                topLeft = Offset(pivot.x - radius, pivot.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = Color(0xFFFF5252).copy(alpha = 0.80f),
                startAngle = 296f,
                sweepAngle = 32f,
                useCenter = false,
                topLeft = Offset(pivot.x - radius, pivot.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
            )
            val angleDeg = 212f + animatedLevel * 116f
            val rad = Math.toRadians(angleDeg.toDouble())
            val tip = Offset(
                pivot.x + cos(rad).toFloat() * radius * 0.96f,
                pivot.y + sin(rad).toFloat() * radius * 0.96f,
            )
            drawLine(
                color = if (animatedLevel > 0.78f) Color(0xFFFF5252) else Color(0xFFFFD54F),
                start = pivot,
                end = tip,
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        Text(
            text = "$channel · VU",
            style = TextStyle(
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFCC80).copy(alpha = 0.80f),
                fontFamily = FontFamily.Monospace,
            ),
            modifier = Modifier.align(Alignment.TopStart),
        )
        Text(
            text = if (animatedLevel > 0.78f) "PEAK +2dB" else "-3dB",
            style = TextStyle(
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = if (animatedLevel > 0.78f) Color(0xFFFF6E6E) else Color(0xFFFFCC80).copy(alpha = 0.65f),
                fontFamily = FontFamily.Monospace,
            ),
            modifier = Modifier.align(Alignment.TopEnd),
        )
    }
}

@Composable
private fun WaveformBarsScrubber(
    progressMs: Long,
    durationMs: Long,
    seedKey: String,
    activeColor: Color,
    inactiveColor: Color,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeDuration = durationMs.coerceAtLeast(1L)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    val liveFraction = (progressMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    val frac = if (isDragging) dragFraction else liveFraction
    var widthPx by remember { mutableFloatStateOf(1f) }
    val bars = remember(seedKey) {
        val hash = seedKey.hashCode()
        List(46) { idx ->
            val v = sin(idx * 0.57f + (hash and 0xFF) * 0.1f) * 0.35f + cos(idx * 1.13f) * 0.22f + 0.52f
            v.coerceIn(0.18f, 1f)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .onSizeChanged { widthPx = it.width.coerceAtLeast(1).toFloat() }
                .pointerInput(safeDuration) {
                    detectTapGestures { offset ->
                        val f = (offset.x / widthPx).coerceIn(0f, 1f)
                        onSeekStarted()
                        onSeek(f * safeDuration.toFloat())
                    }
                }
                .pointerInput(safeDuration) {
                    detectDragGestures(
                        onDragStart = { start ->
                            isDragging = true
                            dragFraction = (start.x / widthPx).coerceIn(0f, 1f)
                            onSeekStarted()
                        },
                        onDragEnd = {
                            onSeek(dragFraction * safeDuration.toFloat())
                            isDragging = false
                        },
                        onDragCancel = { isDragging = false },
                        onDrag = { change, _ ->
                            change.consume()
                            dragFraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                        },
                    )
                },
        ) {
            val step = size.width / bars.size
            val barW = (step * 0.58f).coerceAtLeast(2f)
            bars.forEachIndexed { index, amp ->
                val barX = index * step + (step - barW) / 2f
                val barH = size.height * amp
                val passed = (index.toFloat() / bars.size.toFloat()) <= frac
                drawRoundRect(
                    color = if (passed) activeColor else inactiveColor,
                    topLeft = Offset(barX, (size.height - barH) / 2f),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                )
            }
        }
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = formatExpandedDeckTime(if (isDragging) (dragFraction * safeDuration).toLong() else progressMs),
                style = TextStyle(fontSize = 11.sp, color = Color.White.copy(alpha = 0.65f), fontFamily = FontFamily.Monospace),
            )
            Text(
                text = formatExpandedDeckTime(durationMs),
                style = TextStyle(fontSize = 11.sp, color = Color.White.copy(alpha = 0.65f), fontFamily = FontFamily.Monospace),
            )
        }
    }
}

/* ============================================================================
 * 7. LEVYRA NOCTURNE 78 BRASS LISTENING ROOM (`LEVYRA_NOCTURNE_78`)
 * ============================================================================ */

@Composable
internal fun LevyraNocturne78FullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val brass = Color(0xFFD49A46)
    val cream = Color(0xFFF3E9D7)
    val chamberBg = Brush.verticalGradient(listOf(Color(0xFF15110D), Color(0xFF08090B)))

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(chamberBg)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 18.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "NOCTURNE 78 · TUBE CHAMBER",
                subtitle = state.album ?: "CLASS A VALVE STAGE",
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = cream,
                accentColor = brass,
                fontFamily = FontFamily.Serif,
            )

            Spacer(modifier = Modifier.weight(0.45f))

            DeckArtworkOrVideoStage(
                videoModeEnabled = videoModeEnabled,
                coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                cornerRadius = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.82f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF1F1912))
                        .border(1.5.dp, brass.copy(alpha = 0.58f), RoundedCornerShape(22.dp))
                        .padding(10.dp),
                ) {
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp)),
                    )
                }
            }

            if (showInlineLyrics && !videoModeEnabled) {
                Spacer(modifier = Modifier.height(10.dp))
                PlayerInlineLyricsStrip(
                    trackId = state.trackUrl,
                    playbackProgress = playbackProgress,
                    isPlaying = state.isPlaying,
                    lyricsSyncOffset = state.lyricsSyncOffset,
                    visible = showInlineLyrics,
                    onOpenLyrics = { onAction(PlayerAction.Lyrics) },
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }

            Spacer(modifier = Modifier.weight(0.55f))

            Text(
                text = state.title,
                style = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = cream,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 26.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = state.artist,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Italic,
                    fontFamily = FontFamily.Serif,
                    color = brass,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 26.dp),
            )

            Spacer(modifier = Modifier.height(18.dp))

            DeckInteractiveScrubber(
                progressMs = progressMs,
                durationMs = state.durationMs,
                onSeek = onSeek,
                onSeekStarted = onSeekStarted,
                activeColor = brass,
                trackColor = cream.copy(alpha = 0.14f),
                timeColor = cream.copy(alpha = 0.65f),
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(horizontal = 26.dp),
            )

            Spacer(modifier = Modifier.height(16.dp))

            StandardCustomTransportRow(
                state = state,
                primaryBg = brass,
                primaryFg = Color(0xFF120E0A),
                iconTint = cream,
                onAction = onAction,
                onOpenQueue = onOpenQueue,
            )
        }
    }
}

/* ============================================================================
 * 8. MOCHY FULL-BLEED MAGAZINE POSTER DECK (`MOCHY_POSTER`)
 * ============================================================================ */

@Composable
internal fun MochyPosterFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = remember(state.vibrantColor) {
        val c = Color(state.vibrantColor)
        if (c.red + c.green + c.blue < 0.25f) Color.White else c
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // Full-bleed edge-to-edge poster cover
        AsyncImage(
            model = state.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Cinema top + bottom gradient scrims
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.66f),
                        0.32f to Color.Black.copy(alpha = 0.12f),
                        0.60f to Color.Black.copy(alpha = 0.50f),
                        1.0f to Color.Black.copy(alpha = 0.94f),
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = 18.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "MOCHY · POSTER EDITION",
                subtitle = state.album,
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = Color.White,
                accentColor = accent,
            )

            if (videoModeEnabled) {
                Spacer(modifier = Modifier.height(14.dp))
                DeckArtworkOrVideoStage(
                    videoModeEnabled = true,
                    coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                    cornerRadius = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                ) {}
            }

            Spacer(modifier = Modifier.weight(1f))

            if (showInlineLyrics) {
                PlayerInlineLyricsStrip(
                    trackId = state.trackUrl,
                    playbackProgress = playbackProgress,
                    isPlaying = state.isPlaying,
                    lyricsSyncOffset = state.lyricsSyncOffset,
                    visible = showInlineLyrics,
                    onOpenLyrics = { onAction(PlayerAction.Lyrics) },
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
            }

            // Giant Magazine Poster Typography
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            ) {
                Text(
                    text = state.title,
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.8).sp,
                        lineHeight = 36.sp,
                        color = Color.White,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.artist.uppercase(Locale.ROOT),
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.0.sp,
                        color = accent,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Floating Frosted Dock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color.Black.copy(alpha = 0.56f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
            ) {
                DeckInteractiveScrubber(
                    progressMs = progressMs,
                    durationMs = state.durationMs,
                    onSeek = onSeek,
                    onSeekStarted = onSeekStarted,
                    activeColor = Color.White,
                    trackColor = Color.White.copy(alpha = 0.22f),
                    timeColor = Color.White.copy(alpha = 0.72f),
                )
                Spacer(modifier = Modifier.height(8.dp))
                StandardCustomTransportRow(
                    state = state,
                    primaryBg = Color.White,
                    primaryFg = Color.Black,
                    iconTint = Color.White,
                    onAction = onAction,
                    onOpenQueue = onOpenQueue,
                )
            }
        }
    }
}

/* ============================================================================
 * 9. MOCHY VERTICAL TIMELINE SPINE DECK (`MOCHY_TIMELINE`)
 * ============================================================================ */

@Composable
internal fun MochyTimelineFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = remember(state.vibrantColor) {
        val c = Color(state.vibrantColor)
        if (c.red + c.green + c.blue < 0.25f) Color(0xFF7CE7FF) else c
    }
    val safeDuration = state.durationMs.coerceAtLeast(1L)
    val frac = (progressMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    var spineHeightPx by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF10131C), Color(0xFF07080D))))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(bottom = 16.dp)) {
            DeckQuickUtilityTopBar(
                eyebrow = "MOCHY · VERTICAL TIMELINE",
                subtitle = "${formatExpandedDeckTime(progressMs)} / ${formatExpandedDeckTime(state.durationMs)}",
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = Color.White,
                accentColor = accent,
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                // Interactive Vertical Progress Spine on the Left Margin!
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(46.dp)
                        .fillMaxHeight(),
                ) {
                    Text(
                        text = formatExpandedDeckTime(progressMs),
                        style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent, fontFamily = FontFamily.Monospace),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier
                            .weight(1f)
                            .width(32.dp)
                            .onSizeChanged { spineHeightPx = it.height.coerceAtLeast(1).toFloat() }
                            .pointerInput(safeDuration) {
                                detectTapGestures { offset ->
                                    val f = (offset.y / spineHeightPx).coerceIn(0f, 1f)
                                    onSeekStarted()
                                    onSeek(f * safeDuration.toFloat())
                                }
                            }
                            .pointerInput(safeDuration) {
                                detectDragGestures(
                                    onDragStart = { start ->
                                        onSeekStarted()
                                        val f = (start.y / spineHeightPx).coerceIn(0f, 1f)
                                        onSeek(f * safeDuration.toFloat())
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val f = (change.position.y / spineHeightPx).coerceIn(0f, 1f)
                                        onSeek(f * safeDuration.toFloat())
                                    },
                                )
                            },
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            drawLine(
                                color = Color.White.copy(alpha = 0.16f),
                                start = Offset(cx, 0f),
                                end = Offset(cx, size.height),
                                strokeWidth = 4.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            val y = size.height * frac
                            drawLine(
                                color = accent,
                                start = Offset(cx, 0f),
                                end = Offset(cx, y),
                                strokeWidth = 4.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawCircle(color = accent.copy(alpha = 0.32f), radius = 11.dp.toPx(), center = Offset(cx, y))
                            drawCircle(color = Color.White, radius = 6.dp.toPx(), center = Offset(cx, y))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formatExpandedDeckTime(state.durationMs),
                        style = TextStyle(fontSize = 10.sp, color = Color.White.copy(alpha = 0.52f), fontFamily = FontFamily.Monospace),
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Editorial Right Column
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    DeckArtworkOrVideoStage(
                        videoModeEnabled = videoModeEnabled,
                        coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                        cornerRadius = 22.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        AsyncImage(
                            model = state.coverUrl,
                            contentDescription = state.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(22.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp)),
                        )
                    }

                    if (showInlineLyrics) {
                        PlayerInlineLyricsStrip(
                    trackId = state.trackUrl,
                    playbackProgress = playbackProgress,
                    isPlaying = state.isPlaying,
                    lyricsSyncOffset = state.lyricsSyncOffset,
                    visible = showInlineLyrics,
                    onOpenLyrics = { onAction(PlayerAction.Lyrics) },
                )
                    }

                    Column {
                        Text(
                            text = state.title,
                            style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.artist,
                            style = TextStyle(fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = accent),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            StandardCustomTransportRow(
                state = state,
                primaryBg = accent,
                primaryFg = Color.Black,
                iconTint = Color.White,
                onAction = onAction,
                onOpenQueue = onOpenQueue,
            )
        }
    }
}

/* ============================================================================
 * 10. MOCHY LYRICS STAGE FIRST DECK (`MOCHY_LYRICS_STAGE`)
 * ============================================================================ */

@Composable
internal fun MochyLyricsStageFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = remember(state.vibrantColor) {
        val c = Color(state.vibrantColor)
        if (c.red + c.green + c.blue < 0.25f) Color(0xFF90CAF9) else c
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.28f), Color(0xFF0A0B10), Color(0xFF06070A))))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(bottom = 16.dp)) {
            DeckQuickUtilityTopBar(
                eyebrow = "MOCHY · LYRICS STAGE",
                subtitle = state.album,
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = Color.White,
                accentColor = accent,
            )

            // Compact Floating Cover + Track Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                    .padding(12.dp),
            ) {
                AsyncImage(
                    model = state.coverUrl,
                    contentDescription = state.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.title,
                        style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.artist,
                        style = TextStyle(fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.68f)),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    painter = painterResource(if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border),
                    contentDescription = "Like",
                    tint = if (state.isLiked) accent else Color.White.copy(alpha = 0.70f),
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onAction(PlayerAction.ToggleLike) },
                )
            }

            if (videoModeEnabled) {
                DeckArtworkOrVideoStage(
                    videoModeEnabled = true,
                    coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                    cornerRadius = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 6.dp),
                ) {}
            }

            // Center Stage: 5-Line Interactive Synced Karaoke Lyrics Window!
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
            ) {
                val entries = state.lyricsList
                if (entries.isEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.clickable { onAction(PlayerAction.Lyrics) },
                    ) {
                        Text(
                            text = "Tap to open or search synced lyrics",
                            style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.76f)),
                        )
                        Text(
                            text = "${state.title} — ${state.artist}",
                            style = TextStyle(fontSize = 14.sp, color = accent),
                        )
                    }
                } else {
                    val activeIdx = state.currentLineIndex.coerceIn(0, entries.lastIndex)
                    val windowRange = (activeIdx - 2)..(activeIdx + 2)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        windowRange.forEach { idx ->
                            val entry = entries.getOrNull(idx)
                            if (entry != null && entry.text.isNotBlank()) {
                                val isCurrent = idx == activeIdx
                                Text(
                                    text = entry.text,
                                    style = TextStyle(
                                        fontSize = if (isCurrent) 24.sp else 16.5.sp,
                                        fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        lineHeight = if (isCurrent) 30.sp else 22.sp,
                                        color = if (isCurrent) Color.White else Color.White.copy(alpha = 0.34f),
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSeekStarted()
                                            onSeek(entry.time.toFloat())
                                        },
                                )
                            }
                        }
                    }
                }
            }

            DeckInteractiveScrubber(
                progressMs = progressMs,
                durationMs = state.durationMs,
                onSeek = onSeek,
                onSeekStarted = onSeekStarted,
                activeColor = accent,
                trackColor = Color.White.copy(alpha = 0.16f),
                timeColor = Color.White.copy(alpha = 0.62f),
                modifier = Modifier.padding(horizontal = 24.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            StandardCustomTransportRow(
                state = state,
                primaryBg = Color.White,
                primaryFg = Color.Black,
                iconTint = Color.White,
                onAction = onAction,
                onOpenQueue = onOpenQueue,
            )
        }
    }
}

/* ============================================================================
 * 11. MOCHY BEDSIDE NIGHTSTAND CLOCK DECK (`MOCHY_BEDSIDE`)
 * ============================================================================ */

@Composable
internal fun MochyBedsideFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warmPeach = Color(0xFFFFB07C)
    var clockText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
        while (isActive) {
            val now = Date()
            clockText = timeFmt.format(now)
            dateText = dateFmt.format(now).uppercase(Locale.getDefault())
            delay(10_000L)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF040406))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(bottom = 18.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "BEDSIDE · OLED NIGHTSTAND",
                subtitle = dateText,
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = warmPeach.copy(alpha = 0.88f),
                accentColor = warmPeach,
            )

            // Large Calm Nightstand Clock
            Text(
                text = clockText,
                style = TextStyle(
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-2).sp,
                    color = warmPeach,
                    fontFeatureSettings = "tnum",
                ),
            )

            Spacer(modifier = Modifier.weight(0.45f))

            DeckArtworkOrVideoStage(
                videoModeEnabled = videoModeEnabled,
                coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                cornerRadius = 24.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 42.dp),
            ) {
                AsyncImage(
                    model = state.coverUrl,
                    contentDescription = state.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .graphicsLayer { alpha = 0.86f },
                )
            }

            Spacer(modifier = Modifier.weight(0.55f))

            Text(
                text = state.title,
                style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = warmPeach),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 26.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = state.artist,
                style = TextStyle(fontSize = 13.5.sp, color = warmPeach.copy(alpha = 0.58f)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 26.dp),
            )

            Spacer(modifier = Modifier.height(16.dp))

            DeckInteractiveScrubber(
                progressMs = progressMs,
                durationMs = state.durationMs,
                onSeek = onSeek,
                onSeekStarted = onSeekStarted,
                activeColor = warmPeach,
                trackColor = warmPeach.copy(alpha = 0.14f),
                timeColor = warmPeach.copy(alpha = 0.52f),
                trackHeight = 4.dp,
                modifier = Modifier.padding(horizontal = 28.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            StandardCustomTransportRow(
                state = state,
                primaryBg = warmPeach.copy(alpha = 0.20f),
                primaryFg = warmPeach,
                iconTint = warmPeach.copy(alpha = 0.85f),
                onAction = onAction,
                onOpenQueue = onOpenQueue,
            )
        }
    }
}

/* ============================================================================
 * 12. MOCHY BEDSIDE BENTO TILES DECK (`MOCHY_BEDSIDE_TILES`)
 * ============================================================================ */

@Composable
internal fun MochyBedsideTilesFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = remember(state.vibrantColor) {
        val c = Color(state.vibrantColor)
        if (c.red + c.green + c.blue < 0.25f) Color(0xFF9AD0EC) else c
    }
    var clockText by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        while (isActive) {
            clockText = fmt.format(Date())
            delay(10_000L)
        }
    }
    val currentLyric = remember(state.lyricsList, state.currentLineIndex) {
        state.lyricsList.getOrNull(state.currentLineIndex)?.text?.takeIf { it.isNotBlank() }
            ?: "Tap Lyrics tile for full synced lyrics"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0C10))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize().padding(bottom = 16.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "MOCHY · BENTO TILES",
                subtitle = state.album,
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = Color.White,
                accentColor = accent,
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
            ) {
                // Row 1: Cover Tile + Clock/Info Tile
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1.15f).fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF151821)),
                    ) {
                        if (videoModeEnabled) {
                            DeckArtworkOrVideoStage(
                                videoModeEnabled = true,
                                coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                                cornerRadius = 22.dp,
                                modifier = Modifier.fillMaxSize(),
                            ) {}
                        } else {
                            AsyncImage(
                                model = state.coverUrl,
                                contentDescription = state.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF151821))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                            .padding(14.dp),
                    ) {
                        Text(
                            text = clockText,
                            style = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, color = accent, fontFeatureSettings = "tnum"),
                        )
                        Column {
                            Text(
                                text = state.title,
                                style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = state.artist,
                                style = TextStyle(fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.64f)),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Row 2: Live Lyric Tile
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(20.dp))
                        .clickable { onAction(PlayerAction.Lyrics) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = currentLyric,
                        style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Row 3: Scrubber Tile
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF151821))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    DeckInteractiveScrubber(
                        progressMs = progressMs,
                        durationMs = state.durationMs,
                        onSeek = onSeek,
                        onSeekStarted = onSeekStarted,
                        activeColor = accent,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        timeColor = Color.White.copy(alpha = 0.62f),
                    )
                }

                // Row 4: 3 Oversized Tactile Transport Tiles
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(68.dp).fillMaxWidth(),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF151821))
                            .clickable { onAction(PlayerAction.SkipPrevious) },
                    ) {
                        Icon(painterResource(R.drawable.skip_previous), null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1.4f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(20.dp))
                            .background(accent)
                            .clickable { onAction(PlayerAction.PlayPause) },
                    ) {
                        Icon(
                            painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                            null,
                            tint = Color.Black,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF151821))
                            .clickable { onAction(PlayerAction.SkipNext) },
                    ) {
                        Icon(painterResource(R.drawable.skip_next), null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

/* ============================================================================
 * 13. MOCHY CRT PHOSPHOR TERMINAL DECK (`MOCHY_TERMINAL`)
 * ============================================================================ */

@Composable
internal fun MochyTerminalFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val phosphor = Color(0xFF5CFF8A)
    val safeDuration = state.durationMs.coerceAtLeast(1L)
    val frac = (progressMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    val filledBlocks = (frac * 20).toInt().coerceIn(0, 20)
    val asciiBar = "[" + "█".repeat(filledBlocks) + "░".repeat(20 - filledBlocks) + "]"
    val lyricStdout = state.lyricsList.getOrNull(state.currentLineIndex)?.text ?: "awaiting_synced_lyrics_stream..."

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF030805))
            .drawWithContent {
                drawContent()
                // Subtle CRT horizontal scanlines
                var y = 0f
                val step = 4.dp.toPx()
                while (y < size.height) {
                    drawLine(
                        color = Color.Black.copy(alpha = 0.20f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                    y += step
                }
            }
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize().padding(bottom = 18.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "TTY0://NOCTYRA/DSP_ENGINE",
                subtitle = if (state.isPlaying) "STATE=PLAYING" else "STATE=PAUSED",
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = phosphor,
                accentColor = phosphor,
                fontFamily = FontFamily.Monospace,
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .border(1.dp, phosphor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                    .padding(14.dp),
            ) {
                DeckArtworkOrVideoStage(
                    videoModeEnabled = videoModeEnabled,
                    coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                    cornerRadius = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .aspectRatio(1f)
                            .border(1.dp, phosphor, RoundedCornerShape(4.dp)),
                    )
                }

                Text(
                    text = "> TITLE : ${state.title}",
                    style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = phosphor, fontFamily = FontFamily.Monospace),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "> ARTIST: ${state.artist}",
                    style = TextStyle(fontSize = 13.sp, color = phosphor.copy(alpha = 0.80f), fontFamily = FontFamily.Monospace),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "> LYRIC : $lyricStdout",
                    style = TextStyle(fontSize = 12.5.sp, color = phosphor.copy(alpha = 0.92f), fontFamily = FontFamily.Monospace),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { onAction(PlayerAction.Lyrics) },
                )
                Text(
                    text = "$asciiBar ${(frac * 100).toInt()}%",
                    style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = phosphor, fontFamily = FontFamily.Monospace),
                )
                DeckInteractiveScrubber(
                    progressMs = progressMs,
                    durationMs = state.durationMs,
                    onSeek = onSeek,
                    onSeekStarted = onSeekStarted,
                    activeColor = phosphor,
                    trackColor = phosphor.copy(alpha = 0.18f),
                    timeColor = phosphor.copy(alpha = 0.78f),
                    fontFamily = FontFamily.Monospace,
                )
            }

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {
                listOf(
                    "[ PREV ]" to PlayerAction.SkipPrevious,
                    (if (state.isPlaying) "[ PAUSE ]" else "[ PLAY ]") to PlayerAction.PlayPause,
                    "[ NEXT ]" to PlayerAction.SkipNext,
                ).forEach { (label, act) ->
                    Box(
                        modifier = Modifier
                            .border(1.dp, phosphor, RoundedCornerShape(4.dp))
                            .background(if (act == PlayerAction.PlayPause) phosphor else Color.Transparent)
                            .clickable { onAction(act) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (act == PlayerAction.PlayPause) Color(0xFF030805) else phosphor,
                                fontFamily = FontFamily.Monospace,
                            ),
                        )
                    }
                }
            }
        }
    }
}

/* ============================================================================
 * 14. MOCHY EDITORIAL PAPER MAGAZINE SHEET (`MOCHY_PAPER`)
 * ============================================================================ */

@Composable
internal fun MochyPaperFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val paper = Color(0xFFF5F0E6)
    val ink = Color(0xFF181715)
    val vermilion = Color(0xFFC83E2B)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paper)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(bottom = 18.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "MOCHY PRESS · ARCHIVAL ISSUE",
                subtitle = state.album ?: "MONOGRAPH EDITION",
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = ink,
                accentColor = vermilion,
                fontFamily = FontFamily.Serif,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .height(1.dp)
                    .background(ink),
            )

            Spacer(modifier = Modifier.weight(0.45f))

            DeckArtworkOrVideoStage(
                videoModeEnabled = videoModeEnabled,
                coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                cornerRadius = 4.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.80f)
                        .aspectRatio(1f)
                        .background(Color.White)
                        .border(1.5.dp, ink)
                        .padding(10.dp),
                ) {
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.55f))

            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp),
            ) {
                Text(
                    text = state.title,
                    style = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Serif, color = ink),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "BY ${state.artist.uppercase(Locale.ROOT)}",
                    style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp, color = vermilion),
                    maxLines = 1,
                )
                val quote = state.lyricsList.getOrNull(state.currentLineIndex)?.text
                if (!quote.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "“$quote”",
                        style = TextStyle(fontSize = 14.sp, fontStyle = FontStyle.Italic, fontFamily = FontFamily.Serif, color = ink.copy(alpha = 0.78f)),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            DeckInteractiveScrubber(
                progressMs = progressMs,
                durationMs = state.durationMs,
                onSeek = onSeek,
                onSeekStarted = onSeekStarted,
                activeColor = ink,
                trackColor = ink.copy(alpha = 0.16f),
                timeColor = ink.copy(alpha = 0.72f),
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(horizontal = 26.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            StandardCustomTransportRow(
                state = state,
                primaryBg = ink,
                primaryFg = paper,
                iconTint = ink,
                onAction = onAction,
                onOpenQueue = onOpenQueue,
            )
        }
    }
}

/* ============================================================================
 * 15. MOCHY CAD ARCHITECTURAL WIREFRAME DECK (`MOCHY_OUTLINE`)
 * ============================================================================ */

@Composable
internal fun MochyOutlineFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wire = Color.White

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050608))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(bottom = 18.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "CAD // SPECIMEN 01",
                subtitle = "GRID 1:1 · WIREFRAME",
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = wire,
                accentColor = wire,
                fontFamily = FontFamily.Monospace,
            )

            Spacer(modifier = Modifier.weight(0.5f))

            DeckArtworkOrVideoStage(
                videoModeEnabled = videoModeEnabled,
                coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                cornerRadius = 12.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.80f)
                        .aspectRatio(1f)
                        .border(1.dp, wire, RoundedCornerShape(12.dp))
                        .padding(8.dp),
                ) {
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.5f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .border(1.dp, wire.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(14.dp),
            ) {
                Text(
                    text = state.title,
                    style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = wire, fontFamily = FontFamily.Monospace),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.artist,
                    style = TextStyle(fontSize = 12.5.sp, color = wire.copy(alpha = 0.68f), fontFamily = FontFamily.Monospace),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(12.dp))
                DeckInteractiveScrubber(
                    progressMs = progressMs,
                    durationMs = state.durationMs,
                    onSeek = onSeek,
                    onSeekStarted = onSeekStarted,
                    activeColor = wire,
                    trackColor = wire.copy(alpha = 0.18f),
                    timeColor = wire.copy(alpha = 0.72f),
                    fontFamily = FontFamily.Monospace,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            StandardCustomTransportRow(
                state = state,
                primaryBg = Color.Transparent,
                primaryFg = wire,
                primaryBorder = wire,
                iconTint = wire,
                onAction = onAction,
                onOpenQueue = onOpenQueue,
            )
        }
    }
}

/* ============================================================================
 * 16. MOCHY MIXIT CLUB DJ DECK (`MOCHY_MIXIT`)
 * ============================================================================ */

@Composable
internal fun MochyMixItFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val neonPink = Color(0xFFFF3D81)
    val neonCyan = Color(0xFF00E5FF)
    var platterDeg by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(state.isPlaying) {
        if (!state.isPlaying) return@LaunchedEffect
        var prev = withFrameNanos { it }
        while (isActive) {
            val now = withFrameNanos { it }
            val dt = ((now - prev) / 1_000_000_000f).coerceIn(0f, 0.1f)
            prev = now
            platterDeg = (platterDeg + dt * 48f) % 360f
        }
    }
    val bpmText = remember(state.trackAnalysis, state.title) {
        val est = 118 + (kotlin.math.abs(state.title.hashCode()) % 18)
        "$est.0 BPM · SYNC"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF120C1C), Color(0xFF07080F))))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(bottom = 16.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "MIXIT · CLUB DECK A",
                subtitle = bpmText,
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = Color.White,
                accentColor = neonCyan,
                fontFamily = FontFamily.Monospace,
            )

            Spacer(modifier = Modifier.weight(0.45f))

            // Illuminated Club Jog-Wheel Platter
            DeckArtworkOrVideoStage(
                videoModeEnabled = videoModeEnabled,
                coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                cornerRadius = 18.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .aspectRatio(1f),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.sweepGradient(listOf(neonCyan, neonPink, neonCyan)),
                            radius = size.minDimension / 2f,
                            style = Stroke(width = 5.dp.toPx()),
                        )
                    }
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize(0.84f)
                            .rotate(platterDeg)
                            .clip(CircleShape)
                            .border(2.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF07080F))
                            .border(2.dp, neonCyan, CircleShape),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.55f))

            Text(
                text = state.title,
                style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Text(
                text = state.artist,
                style = TextStyle(fontSize = 13.sp, color = neonCyan, fontFamily = FontFamily.Monospace),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 24.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4 Illuminated Performance Hot-Cue Pads!
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            ) {
                listOf(
                    Triple("AUTO MIX", state.isAutoMixEnabled, neonPink) to { onAction(PlayerAction.ToggleAutoMix) },
                    Triple("LYRICS", state.isLyricsVisible, neonCyan) to { onAction(PlayerAction.Lyrics) },
                    Triple("QUEUE", false, Color(0xFFFFD54F)) to onOpenQueue,
                    Triple("LINK", false, Color(0xFF69F0AE)) to { MochyConnectController.openSheet() },
                ).forEach { (meta, click) ->
                    val (label, active, padColor) = meta
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) padColor.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.06f))
                            .border(1.5.dp, padColor.copy(alpha = if (active) 0.95f else 0.45f), RoundedCornerShape(10.dp))
                            .clickable { click() },
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = padColor, fontFamily = FontFamily.Monospace),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            DeckInteractiveScrubber(
                progressMs = progressMs,
                durationMs = state.durationMs,
                onSeek = onSeek,
                onSeekStarted = onSeekStarted,
                activeColor = neonPink,
                trackColor = Color.White.copy(alpha = 0.16f),
                timeColor = Color.White.copy(alpha = 0.68f),
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(horizontal = 22.dp),
            )

            Spacer(modifier = Modifier.height(10.dp))

            StandardCustomTransportRow(
                state = state,
                primaryBg = neonCyan,
                primaryFg = Color.Black,
                iconTint = Color.White,
                onAction = onAction,
                onOpenQueue = onOpenQueue,
            )
        }
    }
}

/* ============================================================================
 * 17. ZYX LIQUID GLASS SPECULAR CRYSTAL DECK (`ZYX_LIQUID_GLASS`)
 * ============================================================================ */

@Composable
internal fun ZyxLiquidGlassFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val prismaticRim = Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = 0.65f),
            Color(0xFF80D8FF).copy(alpha = 0.42f),
            Color(0xFFEA80FC).copy(alpha = 0.42f),
            Color.White.copy(alpha = 0.20f),
        )
    )

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF080B14))) {
        AsyncImage(
            model = state.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().blur(58.dp).graphicsLayer { alpha = 0.62f },
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.36f)))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = 18.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "ZYX · LIQUID CRYSTAL GLASS",
                subtitle = state.album,
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = Color.White,
                accentColor = Color(0xFF80D8FF),
            )

            Spacer(modifier = Modifier.weight(0.5f))

            // Suspended Specular Crystal Card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White.copy(alpha = 0.13f))
                    .border(1.2.dp, prismaticRim, RoundedCornerShape(32.dp))
                    .padding(20.dp),
            ) {
                DeckArtworkOrVideoStage(
                    videoModeEnabled = videoModeEnabled,
                    coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                    cornerRadius = 22.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(22.dp)),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = state.title,
                    style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.artist,
                    style = TextStyle(fontSize = 14.sp, color = Color.White.copy(alpha = 0.76f)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (showInlineLyrics && !videoModeEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    PlayerInlineLyricsStrip(
                    trackId = state.trackUrl,
                    playbackProgress = playbackProgress,
                    isPlaying = state.isPlaying,
                    lyricsSyncOffset = state.lyricsSyncOffset,
                    visible = showInlineLyrics,
                    onOpenLyrics = { onAction(PlayerAction.Lyrics) },
                )
                }

                Spacer(modifier = Modifier.height(14.dp))

                DeckInteractiveScrubber(
                    progressMs = progressMs,
                    durationMs = state.durationMs,
                    onSeek = onSeek,
                    onSeekStarted = onSeekStarted,
                    activeColor = Color.White,
                    trackColor = Color.White.copy(alpha = 0.22f),
                    timeColor = Color.White.copy(alpha = 0.72f),
                )
            }

            Spacer(modifier = Modifier.weight(0.5f))

            StandardCustomTransportRow(
                state = state,
                primaryBg = Color.White.copy(alpha = 0.24f),
                primaryFg = Color.White,
                primaryBorder = Color.White.copy(alpha = 0.55f),
                iconTint = Color.White,
                onAction = onAction,
                onOpenQueue = onOpenQueue,
            )
        }
    }
}

/* ============================================================================
 * 18. ZYX BRUTALIST NEO-POP DECK (`ZYX_NEO_POP`)
 * ============================================================================ */

@Composable
internal fun ZyxNeoPopFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val popBg = Color(0xFFFFF4D9)
    val ink = Color(0xFF111111)
    val popYellow = Color(0xFFFFD600)
    val popCoral = Color(0xFFFF5252)
    val popMint = Color(0xFF40E0D0)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(popBg)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(bottom = 18.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "ZYX // NEO-POP BRUTAL",
                subtitle = "STEREO POP EDITION",
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = ink,
                accentColor = popCoral,
            )

            Spacer(modifier = Modifier.weight(0.45f))

            // Hard-shadow Cover Card + Tilted Sticker!
            Box(
                contentAlignment = Alignment.TopEnd,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
            ) {
                DeckArtworkOrVideoStage(
                    videoModeEnabled = videoModeEnabled,
                    coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                    cornerRadius = 16.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .aspectRatio(1f)
                            .drawBehind {
                                drawRoundRect(
                                    color = ink,
                                    topLeft = Offset(7.dp.toPx(), 7.dp.toPx()),
                                    size = size,
                                    cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                                )
                            }
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White)
                            .border(3.dp, ink, RoundedCornerShape(18.dp)),
                    ) {
                        AsyncImage(
                            model = state.coverUrl,
                            contentDescription = state.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .offset(x = (-8).dp, y = (-8).dp)
                        .rotate(7f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(popYellow)
                        .border(2.5.dp, ink, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (state.isPlaying) "NOW SPINNING!" else "PAUSED",
                        style = TextStyle(fontSize = 10.5.sp, fontWeight = FontWeight.Black, color = ink),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.55f))

            // Bold Brutalist Info Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .drawBehind {
                        drawRoundRect(
                            color = ink,
                            topLeft = Offset(5.dp.toPx(), 5.dp.toPx()),
                            size = size,
                            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                        )
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(popMint)
                    .border(2.5.dp, ink, RoundedCornerShape(16.dp))
                    .padding(14.dp),
            ) {
                Text(
                    text = state.title,
                    style = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.Black, color = ink),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = state.artist,
                    style = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = ink.copy(alpha = 0.78f)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(10.dp))
                DeckInteractiveScrubber(
                    progressMs = progressMs,
                    durationMs = state.durationMs,
                    onSeek = onSeek,
                    onSeekStarted = onSeekStarted,
                    activeColor = popCoral,
                    trackColor = Color.White,
                    timeColor = ink,
                    trackHeight = 10.dp,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StandardCustomTransportRow(
                state = state,
                primaryBg = popYellow,
                primaryFg = ink,
                primaryBorder = ink,
                iconTint = ink,
                onAction = onAction,
                onOpenQueue = onOpenQueue,
            )
        }
    }
}

/* ============================================================================
 * 19. VALEN 360° ORBITAL HALO SCRUBBER DECK (`VALEN_ORBIT`)
 * ============================================================================ */

@Composable
internal fun ValenOrbitFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = remember(state.vibrantColor) {
        val c = Color(state.vibrantColor)
        if (c.red + c.green + c.blue < 0.25f) Color(0xFFB388FF) else c
    }
    val safeDuration = state.durationMs.coerceAtLeast(1L)
    val frac = (progressMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    var boxSizePx by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.26f), Color(0xFF0A0A12), Color(0xFF050508))))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(bottom = 18.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "VALEN · 360° ORBITAL HALO",
                subtitle = "${formatExpandedDeckTime(progressMs)} · ${formatExpandedDeckTime(state.durationMs)}",
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = Color.White,
                accentColor = accent,
            )

            Spacer(modifier = Modifier.weight(0.45f))

            // 360° Touch-Draggable Orbital Ring + Levitating Circular Disc!
            DeckArtworkOrVideoStage(
                videoModeEnabled = videoModeEnabled,
                coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                cornerRadius = 20.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .aspectRatio(1f)
                        .onSizeChanged { boxSizePx = it.width.coerceAtLeast(1).toFloat() }
                        .pointerInput(safeDuration) {
                            detectDragGestures(
                                onDragStart = { onSeekStarted() },
                                onDrag = { change, _ ->
                                    val c = boxSizePx / 2f
                                    val dx = change.position.x - c
                                    val dy = change.position.y - c
                                    if (hypot(dx, dy) > c * 0.62f) {
                                        change.consume()
                                        var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                                        if (deg < 0f) deg += 360f
                                        val f = (deg / 360f).coerceIn(0f, 1f)
                                        onSeek(f * safeDuration.toFloat())
                                    }
                                },
                            )
                        },
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension * 0.46f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.12f),
                            radius = r,
                            center = center,
                            style = Stroke(width = 6.dp.toPx()),
                        )
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = frac * 360f,
                            useCenter = false,
                            topLeft = Offset(center.x - r, center.y - r),
                            size = Size(r * 2f, r * 2f),
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                        )
                        val rad = Math.toRadians((-90.0 + frac * 360.0))
                        val orb = Offset(
                            center.x + cos(rad).toFloat() * r,
                            center.y + sin(rad).toFloat() * r,
                        )
                        drawCircle(color = accent.copy(alpha = 0.38f), radius = 13.dp.toPx(), center = orb)
                        drawCircle(color = Color.White, radius = 6.5.dp.toPx(), center = orb)
                    }

                    AsyncImage(
                        model = state.coverUrl,
                        contentDescription = state.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize(0.74f)
                            .clip(CircleShape)
                            .border(1.5.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                    )
                }
            }

            if (showInlineLyrics && !videoModeEnabled) {
                Spacer(modifier = Modifier.height(8.dp))
                PlayerInlineLyricsStrip(
                    trackId = state.trackUrl,
                    playbackProgress = playbackProgress,
                    isPlaying = state.isPlaying,
                    lyricsSyncOffset = state.lyricsSyncOffset,
                    visible = showInlineLyrics,
                    onOpenLyrics = { onAction(PlayerAction.Lyrics) },
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }

            Spacer(modifier = Modifier.weight(0.55f))

            Text(
                text = state.title,
                style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = state.artist,
                style = TextStyle(fontSize = 14.sp, color = accent),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 24.dp),
            )

            Spacer(modifier = Modifier.height(18.dp))

            StandardCustomTransportRow(
                state = state,
                primaryBg = accent,
                primaryFg = Color.Black,
                iconTint = Color.White,
                onAction = onAction,
                onOpenQueue = onOpenQueue,
            )
        }
    }
}

/* ============================================================================
 * 20. RETRO WALKMAN C-90 CASSETTE TAPE DECK (`RETRO_CASSETTE`)
 * ============================================================================ */

@Composable
internal fun RetroCassetteFullDeck(
    state: PlayerUiState,
    progressMs: Long,
    playbackProgress: StateFlow<Long>,
    showInlineLyrics: Boolean,
    videoModeEnabled: Boolean,
    onVideoModeChange: (Boolean) -> Unit,
    onCollapseClick: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    onSeek: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenDeckPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tapeOrange = Color(0xFFFF6D3A)
    val shellCream = Color(0xFFF2EAD9)
    val safeDuration = state.durationMs.coerceAtLeast(1L)
    val frac = (progressMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    var reelAngle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(state.isPlaying) {
        if (!state.isPlaying) return@LaunchedEffect
        var prev = withFrameNanos { it }
        while (isActive) {
            val now = withFrameNanos { it }
            val dt = ((now - prev) / 1_000_000_000f).coerceIn(0f, 0.1f)
            prev = now
            reelAngle = (reelAngle + dt * 95f) % 360f
        }
    }
    val counterStr = "%03d".format((frac * 999).toInt().coerceIn(0, 999))

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1F2229), Color(0xFF121419))))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(bottom = 18.dp),
        ) {
            DeckQuickUtilityTopBar(
                eyebrow = "WALKMAN · TYPE II CrO2 C-90",
                subtitle = "TAPE COUNTER [$counterStr]",
                videoModeEnabled = videoModeEnabled,
                onVideoModeChange = onVideoModeChange,
                onCollapseClick = onCollapseClick,
                onOpenDeckPicker = onOpenDeckPicker,
                onOpenMore = onOpenMore,
                contentColor = shellCream,
                accentColor = tapeOrange,
                fontFamily = FontFamily.Monospace,
            )

            Spacer(modifier = Modifier.weight(0.45f))

            // Detailed C-90 Cassette Shell with Live Transferring Tape Spools!
            DeckArtworkOrVideoStage(
                videoModeEnabled = videoModeEnabled,
                coverUrl = state.coverUrl,
                trackId = state.trackUrl,
                title = state.title,
                artist = state.artist,
                cornerRadius = 18.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF2B2F38))
                        .border(2.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                ) {
                    // Striped Cassette Paper Label
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(shellCream)
                            .padding(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                AsyncImage(
                                    model = state.coverUrl,
                                    contentDescription = state.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = state.title,
                                        style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color(0xFF1A1917)),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = state.artist,
                                        style = TextStyle(fontSize = 12.sp, color = Color(0xFF5A564E)),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(tapeOrange)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = "SIDE A",
                                    style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.White, fontFamily = FontFamily.Monospace),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        // Retro tri-stripe band
                        Box(modifier = Modifier.fillMaxWidth().height(5.dp).background(tapeOrange))
                        Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(Color(0xFFFFB74D)))
                        Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(Color(0xFF26A69A)))
                        Spacer(modifier = Modifier.height(10.dp))

                        // Transparent Tape Window with Live Left/Right Spools
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF17191E))
                                .border(1.5.dp, Color(0xFF3A3F4B), RoundedCornerShape(10.dp)),
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cy = size.height / 2f
                                val leftCenter = Offset(size.width * 0.27f, cy)
                                val rightCenter = Offset(size.width * 0.73f, cy)
                                // Left reel shrinks as song plays; right reel grows!
                                val leftPackR = (38f - frac * 18f).dp.toPx()
                                val rightPackR = (20f + frac * 18f).dp.toPx()
                                val hubR = 14.dp.toPx()

                                drawCircle(color = Color(0xFF3B281E), radius = leftPackR, center = leftCenter)
                                drawCircle(color = Color(0xFF3B281E), radius = rightPackR, center = rightCenter)

                                listOf(leftCenter, rightCenter).forEach { c ->
                                    drawCircle(color = shellCream, radius = hubR, center = c)
                                    for (tooth in 0 until 6) {
                                        val a = Math.toRadians((reelAngle + tooth * 60f).toDouble())
                                        drawLine(
                                            color = Color(0xFF17191E),
                                            start = Offset(c.x + cos(a).toFloat() * (hubR * 0.45f), c.y + sin(a).toFloat() * (hubR * 0.45f)),
                                            end = Offset(c.x + cos(a).toFloat() * hubR, c.y + sin(a).toFloat() * hubR),
                                            strokeWidth = 3.dp.toPx(),
                                        )
                                    }
                                    drawCircle(color = Color(0xFF17191E), radius = hubR * 0.35f, center = c)
                                }
                            }
                        }
                    }
                }
            }

            if (showInlineLyrics && !videoModeEnabled) {
                Spacer(modifier = Modifier.height(10.dp))
                PlayerInlineLyricsStrip(
                    trackId = state.trackUrl,
                    playbackProgress = playbackProgress,
                    isPlaying = state.isPlaying,
                    lyricsSyncOffset = state.lyricsSyncOffset,
                    visible = showInlineLyrics,
                    onOpenLyrics = { onAction(PlayerAction.Lyrics) },
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }

            Spacer(modifier = Modifier.weight(0.55f))

            DeckInteractiveScrubber(
                progressMs = progressMs,
                durationMs = state.durationMs,
                onSeek = onSeek,
                onSeekStarted = onSeekStarted,
                activeColor = tapeOrange,
                trackColor = Color.White.copy(alpha = 0.14f),
                timeColor = shellCream.copy(alpha = 0.72f),
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(horizontal = 24.dp),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Tactile Mechanical Walkman Piano Keys!
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(60.dp),
            ) {
                listOf(
                    Triple(R.drawable.skip_previous, "REW", false) to { onAction(PlayerAction.SkipPrevious) },
                    Triple(if (state.isPlaying) R.drawable.pause else R.drawable.play, if (state.isPlaying) "STOP" else "PLAY", true) to { onAction(PlayerAction.PlayPause) },
                    Triple(R.drawable.skip_next, "FFWD", false) to { onAction(PlayerAction.SkipNext) },
                    Triple(R.drawable.queue_music, "TAPE", false) to onOpenQueue,
                ).forEach { (meta, click) ->
                    val (icon, label, primary) = meta
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(if (primary) 1.35f else 1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (primary) tapeOrange else Color(0xFF2B2F38))
                            .border(1.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                            .clickable { click() },
                    ) {
                        Icon(painterResource(icon), label, tint = Color.White, modifier = Modifier.size(22.dp))
                        Text(
                            text = label,
                            style = TextStyle(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.White, fontFamily = FontFamily.Monospace),
                        )
                    }
                }
            }
        }
    }
}

/* ============================================================================
 * SHARED TRANSPORT ROW FOR CUSTOM DECKS
 * ============================================================================ */

@Composable
internal fun StandardCustomTransportRow(
    state: PlayerUiState,
    primaryBg: Color,
    primaryFg: Color,
    iconTint: Color,
    primaryBorder: Color? = null,
    onAction: (PlayerAction) -> Unit,
    onOpenQueue: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.shuffle),
            contentDescription = "Shuffle",
            tint = if (state.shuffleState != "off") primaryBg.takeIf { it != Color.Transparent } ?: iconTint else iconTint.copy(alpha = 0.45f),
            modifier = Modifier
                .size(22.dp)
                .clickable { onAction(PlayerAction.Shuffle) },
        )

        Icon(
            painter = painterResource(R.drawable.skip_previous),
            contentDescription = "Previous",
            tint = iconTint,
            modifier = Modifier
                .size(34.dp)
                .clickable { onAction(PlayerAction.SkipPrevious) },
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .background(primaryBg)
                .then(
                    if (primaryBorder != null) Modifier.border(2.dp, primaryBorder, CircleShape)
                    else Modifier
                )
                .clickable { onAction(PlayerAction.PlayPause) },
        ) {
            Icon(
                painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                contentDescription = "Play/Pause",
                tint = primaryFg,
                modifier = Modifier.size(30.dp),
            )
        }

        Icon(
            painter = painterResource(R.drawable.skip_next),
            contentDescription = "Next",
            tint = iconTint,
            modifier = Modifier
                .size(34.dp)
                .clickable { onAction(PlayerAction.SkipNext) },
        )

        Icon(
            painter = painterResource(if (state.isLiked) R.drawable.favorite else R.drawable.favorite_border),
            contentDescription = "Favorite",
            tint = if (state.isLiked) Color(0xFFFF5252) else iconTint.copy(alpha = 0.65f),
            modifier = Modifier
                .size(22.dp)
                .clickable { onAction(PlayerAction.ToggleLike) },
        )
    }
}
