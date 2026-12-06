/*
 * ZYX Mini Player (2026)
 * An elevated, glassy mini player ported from the layout language of henrywizzrd/zyx's
 * ZyxDock/MiniPlayer (MIT) and Mochy NYX's compact bar, adapted to ZYX's identity and driven
 * purely by caller-provided state + callbacks, so the host keeps owning playback.
 */

package app.zyx.music.zyx.miniplayer

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Data the mini player needs. [artwork] may be null; the cover then becomes a gradient orb.
 */
@Immutable
data class ZyxMiniPlayerState(
    val title: String,
    val artist: String,
    val isPlaying: Boolean,
    val progressFraction: Float,
    val accent: Color = Color(0xFF7C5CFF),
    val secondary: Color = Color(0xFF4DE1FF),
    val isLiked: Boolean = false,
    val artwork: (@Composable () -> Unit)? = null,
)

/**
 * A glass capsule mini player. Swipe left/right to skip; tap to expand (handled by caller).
 * Buttons are drawn as vector-free glyphs so the module stays dependency-light.
 */
@Composable
fun ZyxMiniPlayer(
    state: ZyxMiniPlayerState,
    onExpand: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1f else 0.985f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 380f),
        label = "zyxMiniScale",
    )
    var dragOffset by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .graphicsLayer {
                translationX = dragOffset
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragOffset > 120f) onPrevious()
                        if (dragOffset < -120f) onNext()
                        dragOffset = 0f
                    },
                    onDragCancel = { dragOffset = 0f },
                ) { _, drag ->
                    dragOffset = (dragOffset + drag).coerceIn(-260f, 260f)
                }
            }
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        state.accent.copy(alpha = 0.30f),
                        state.secondary.copy(alpha = 0.18f),
                        Color.Black.copy(alpha = 0.55f),
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.04f))
                ),
                shape = RoundedCornerShape(26.dp),
            ),
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp)
                    .pointerInput(Unit) { detectTapGesturesSimple(onExpand) },
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(state.accent, state.secondary)
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val art = state.artwork
                    if (art != null) {
                        Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp))) { art() }
                    } else {
                        Text(
                            text = state.title.take(1).uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = state.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = state.artist,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.alpha(0.85f),
                    )
                }
                Spacer(Modifier.width(6.dp))
                MiniGlyphButton(onClick = onPrevious, glyph = MiniGlyph.Previous)
                MiniGlyphButton(onClick = onTogglePlay, glyph = if (state.isPlaying) MiniGlyph.Pause else MiniGlyph.Play, emphasized = true, accent = state.accent)
                MiniGlyphButton(onClick = onNext, glyph = MiniGlyph.Next)
            }
            LinearProgressIndicator(
                progress = { state.progressFraction.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = state.secondary,
                trackColor = Color.White.copy(alpha = 0.08f),
            )
        }
    }
}

/** Tiny drawn glyph buttons (no icon dependency, scales with the capsule). */
enum class MiniGlyph { Play, Pause, Next, Previous }

@Composable
private fun MiniGlyphButton(
    onClick: () -> Unit,
    glyph: MiniGlyph,
    emphasized: Boolean = false,
    accent: Color = Color.White,
) {
    Box(
        modifier = Modifier
            .size(if (emphasized) 40.dp else 34.dp)
            .clip(CircleShape)
            .background(if (emphasized) accent.copy(alpha = 0.30f) else Color.Transparent)
            .pointerInput(glyph) { detectTapGesturesSimple(onClick) },
        contentAlignment = Alignment.Center,
    ) {
        MiniGlyphCanvas(glyph, if (emphasized) Color.White else Color.White.copy(alpha = 0.75f))
    }
}

private fun androidx.compose.ui.input.pointer.PointerInputScope.detectTapGesturesSimple(onTap: () -> Unit) {
    androidx.compose.foundation.gestures.detectTapGestures { onTap() }
}

@Composable
private fun MiniGlyphCanvas(glyph: MiniGlyph, tint: Color) {
    androidx.compose.foundation.Canvas(Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        when (glyph) {
            MiniGlyph.Play -> {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.30f, h * 0.18f)
                    lineTo(w * 0.82f, h * 0.5f)
                    lineTo(w * 0.30f, h * 0.82f)
                    close()
                }
                drawPath(path, tint)
            }

            MiniGlyph.Pause -> {
                drawRoundRect(tint, topLeft = androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.2f), size = androidx.compose.ui.geometry.Size(w * 0.15f, h * 0.6f))
                drawRoundRect(tint, topLeft = androidx.compose.ui.geometry.Offset(w * 0.57f, h * 0.2f), size = androidx.compose.ui.geometry.Size(w * 0.15f, h * 0.6f))
            }

            MiniGlyph.Next -> {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.2f, h * 0.2f)
                    lineTo(w * 0.62f, h * 0.5f)
                    lineTo(w * 0.2f, h * 0.8f)
                    close()
                }
                drawPath(path, tint)
                drawRoundRect(tint, topLeft = androidx.compose.ui.geometry.Offset(w * 0.68f, h * 0.2f), size = androidx.compose.ui.geometry.Size(w * 0.12f, h * 0.6f))
            }

            MiniGlyph.Previous -> {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.8f, h * 0.2f)
                    lineTo(w * 0.38f, h * 0.5f)
                    lineTo(w * 0.8f, h * 0.8f)
                    close()
                }
                drawPath(path, tint)
                drawRoundRect(tint, topLeft = androidx.compose.ui.geometry.Offset(w * 0.2f, h * 0.2f), size = androidx.compose.ui.geometry.Size(w * 0.12f, h * 0.6f))
            }
        }
    }
}

/** Optional expand affordance (a small grabber) shown above the capsule when collapsed. */
@Composable
fun ZyxMiniPlayerGrabber(modifier: Modifier = Modifier, tint: Color = Color.White.copy(alpha = 0.35f)) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .width(36.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(tint)
        )
    }
}
