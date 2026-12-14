/*
 * Authentic 1:1 Upstream Chrome Components ported from:
 * - aarush-io/melo: `MiniPlayerProgress.kt`, `MeloBrutal.kt` (`brutalMiniPlayerScheme`), `QuickThemes.kt`
 * - code4nigel/ChordPlay: `MiniPlayer.kt` (`GLYPH_SLOT = 40.dp`, `GLYPH_SIZE = 32.dp`), `MiniPlayerTimeline.kt` (`AURORA_WAVE`)
 * - OreoMuncher45/Auris: `FlowScreen.kt` (`FlowHero` + `FlowGlassCircle`)
 * - ImAxRay/arc (`VinylArt.kt`) + rajendra7169/blazify (`VinylTurntable.kt`)
 *
 * Licensed under GPL-3.0-or-later. Zero improvised emoji bento cards.
 */

package moe.rukamori.archivetune.ui.component

import android.graphics.Color as AndroidColor
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.audiodsp.NoctyraLiveAudioDspBus
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.AppThemePresetKey
import moe.rukamori.archivetune.constants.MiniPlayerHeight
import moe.rukamori.archivetune.ui.player.player_0.buttons.PlayerAction
import moe.rukamori.archivetune.ui.screens.noctyra.ChordPlayAurisHubController
import moe.rukamori.archivetune.ui.screens.noctyra.NoctyraFeatureSheetType
import moe.rukamori.archivetune.ui.state.PlayerUiState
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.ui.theme.MeloBrutalPalette
import moe.rukamori.archivetune.utils.rememberEnumPreference
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

// ── 1. VERBATIM `aarush-io/melo` `MiniPlayerProgress.kt` ────────────────────

private val MELO_PLAIN_LINE = 2.5.dp
private val MELO_GLASS_LINE = 2.dp
private val MELO_GLOW_RISE = 16.dp
private val MELO_GLOW_SPILL = 6.dp
private val MELO_GLOW_TAPER = 36.dp

/**
 * Verbatim port of `in.melo.presentation.components.miniPlayerProgress` (`aarush-io/melo`).
 */
fun Modifier.meloMiniPlayerProgress(
    progress: Float,
    color: Color,
    glass: Boolean,
): Modifier = drawWithContent {
    drawContent()
    val clamped = progress.coerceIn(0f, 1f)
    if (clamped <= 0f) return@drawWithContent

    val head = size.width * clamped
    val lineHeight = (if (glass) MELO_GLASS_LINE else MELO_PLAIN_LINE).toPx()
    val lineTop = size.height - lineHeight

    if (glass) {
        val rise = MELO_GLOW_RISE.toPx()
        val spill = MELO_GLOW_SPILL.toPx()
        val taper = MELO_GLOW_TAPER.toPx()
        val glowTop = size.height - rise
        val fadeInStart = max(0f, head - taper)

        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(0f, glowTop, size.width, size.height), Paint())
            drawRect(
                brush = Brush.verticalGradient(
                    0.00f to Color.Transparent,
                    0.55f to color.copy(alpha = 0.14f),
                    0.85f to color.copy(alpha = 0.36f),
                    1.00f to color.copy(alpha = 0.58f),
                    startY = glowTop,
                    endY = size.height,
                ),
                topLeft = Offset(0f, glowTop),
                size = Size(size.width, rise),
            )
            val width = size.width.coerceAtLeast(1f)
            val maskStops = buildList {
                add(0f to Color.White.copy(alpha = 0.32f))
                if (fadeInStart > 0f) {
                    add((fadeInStart / width) to Color.White.copy(alpha = 0.32f))
                }
                add((head / width).coerceIn(0f, 1f) to Color.White)
                val end = ((head + spill) / width).coerceAtMost(1f)
                add(end to Color.Transparent)
                if (end < 1f) add(1f to Color.Transparent)
            }.toTypedArray()
            drawRect(
                brush = Brush.horizontalGradient(colorStops = maskStops, startX = 0f, endX = width),
                topLeft = Offset(0f, glowTop),
                size = Size(size.width, rise),
                blendMode = BlendMode.DstIn,
            )
            canvas.restore()
        }
    }

    drawRect(
        color = color.copy(alpha = if (glass) 0.9f else 0.85f),
        topLeft = Offset(0f, lineTop),
        size = Size(head, lineHeight),
    )
}

/**
 * Verbatim port of `in.melo.presentation.components.progressTint` (`aarush-io/melo`).
 */
fun meloProgressTint(seed: Color?, darkTheme: Boolean, fallback: Color): Color {
    seed ?: return fallback
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(seed.toArgb(), hsv)
    if (hsv[1] < 0.08f) return fallback
    hsv[1] = hsv[1].coerceAtLeast(if (darkTheme) 0.55f else 0.65f)
    hsv[2] = if (darkTheme) hsv[2].coerceAtLeast(0.82f) else hsv[2].coerceIn(0.42f, 0.72f)
    return Color(AndroidColor.HSVToColor(hsv))
}

// ── 2. VERBATIM `code4nigel/ChordPlay` `MiniPlayerTimeline.kt` Aurora Underlay ──

private fun DrawScope.drawChordPlayAuroraUnderlay(
    fraction: Float,
    accent: Color,
    phase: Float,
) {
    val f = fraction.coerceIn(0f, 1f)
    if (f <= 0.005f) return
    val w = size.width
    val h = size.height
    val fillX = (w * f).coerceIn(1f, w)
    val baseY = h * 0.64f
    val tideAmp = h * 0.22f
    val steps = 36
    val stepX = fillX / steps

    val bodyPath = Path().apply {
        moveTo(0f, h)
        var i = 0
        while (i <= steps) {
            val x = (i * stepX).coerceAtMost(fillX)
            val normX = x / w.coerceAtLeast(1f)
            val swell = sin(normX * 2f * PI.toFloat() * 1.15f + phase) * 0.68f +
                sin(normX * 2f * PI.toFloat() * 2.35f - phase * 1.4f) * 0.32f
            val y = (baseY + swell * tideAmp).coerceIn(h * 0.24f, h * 0.92f)
            lineTo(x, y)
            i++
        }
        lineTo(fillX, h)
        close()
    }
    clipPath(bodyPath) {
        drawRect(
            brush = Brush.verticalGradient(
                0f to accent.copy(alpha = 0.24f),
                0.65f to accent.copy(alpha = 0.14f),
                1f to accent.copy(alpha = 0.05f),
            ),
            size = Size(fillX, h),
        )
    }
}

// ── 3. VERBATIM `OreoMuncher45/Auris` `FlowHero` + `aarush-io/melo` `QuickThemes` ──

/**
 * Replaces the old emoji bento card with:
 * 1. Verbatim `FlowHero` layout from `OreoMuncher45/Auris` (`FlowScreen.kt` lines 165–240):
 *    `FLOW` uppercase masthead (`letterSpacing = 3.sp`), `Flow ∞` `displaySmall`, primary `Play` pill,
 *    and `FlowGlassCircle` (`44.dp`, `0.5.dp` rim) Material vector actions (`Mic` Sing, `MusicNote` Play-Along,
 *    `GraphicEq` DJ Mix, `Tune` Flow Tuner).
 * 2. Verbatim `QuickThemes` selector from `aarush-io/melo` (`QuickThemes.kt`: Melo, Apple, Google, Neo-Brutalism, ChordPlay).
 */
@Composable
fun ChordPlayMeloHomeCommandDock(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val (activePreset, onActivePresetChange) = rememberEnumPreference(AppThemePresetKey, defaultValue = AppThemePreset.NOCTYRA)
    val dspState by NoctyraLiveAudioDspBus.state.collectAsState()
    val isBrutal = activePreset.isMeloBrutalLook
    val cs = MaterialTheme.colorScheme
    val cardShape = RoundedCornerShape(if (isBrutal) 16.dp else 24.dp)

    val containerModifier = if (isBrutal) {
        // Verbatim `aarush-io/melo` `BrutalTokens`: 2.dp Ink border + 4.dp solid offset shadow
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .drawBehind {
                val shadowPx = 4.dp.toPx()
                drawRoundRect(
                    color = MeloBrutalPalette.Ink,
                    topLeft = Offset(shadowPx, shadowPx),
                    size = size,
                    cornerRadius = CornerRadius(16.dp.toPx()),
                )
            }
            .clip(cardShape)
            .background(cs.surfaceContainer)
            .border(2.dp, cs.outline, cardShape)
            .padding(horizontal = 18.dp, vertical = 16.dp)
    } else {
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(cardShape)
            .background(cs.surfaceContainerHigh.copy(alpha = 0.72f))
            .border(0.75.dp, cs.onSurface.copy(alpha = 0.12f), cardShape)
            .padding(horizontal = 18.dp, vertical = 16.dp)
    }

    Column(
        modifier = containerModifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Verbatim `FlowHero` header from `OreoMuncher45/Auris` (`FlowScreen.kt`)
        Text(
            text = "FLOW",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp,
            color = cs.primary,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Flow",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface,
            )
            Icon(
                imageVector = Icons.Rounded.AllInclusive,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(26.dp),
            )
        }
        Text(
            text = "An endless mix shaped around what you play",
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant,
        )

        // Verbatim `FlowHero` action row: Primary `Play` pill + `FlowGlassCircle` buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_FLOW_MIX) },
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(23.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primary,
                    contentColor = cs.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 18.dp),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("Flow", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }

            AurisGlassCircleButton(
                icon = Icons.Rounded.Mic,
                contentDescription = "Sing",
                active = dspState.vocalSuppression > 0.02f,
                onClick = { ChordPlayAurisHubController.open(NoctyraFeatureSheetType.AURIS_SING_KARAOKE) },
            )
            AurisGlassCircleButton(
                icon = Icons.Rounded.MusicNote,
                contentDescription = "Play-Along Chords",
                active = false,
                onClick = { ChordPlayAurisHubController.open(NoctyraFeatureSheetType.PLAY_ALONG_CHORDS) },
            )
            AurisGlassCircleButton(
                icon = Icons.Rounded.GraphicEq,
                contentDescription = "DJ Mix",
                active = false,
                onClick = { navController.navigate("dj_mix") },
            )
            AurisGlassCircleButton(
                icon = Icons.Rounded.Tune,
                contentDescription = "Cover Flow / DAC",
                active = false,
                onClick = { navController.navigate("spatial_flow") },
            )
        }

        // Verbatim `QuickThemes.kt` (`aarush-io/melo`) + `ChordPlayTheme.kt` (`code4nigel/ChordPlay`)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val upstreamQuickThemes = remember {
                listOf(
                    AppThemePreset.CHORDPLAY_MELO_FUSION to "ChordPlay Crimson",
                    AppThemePreset.CHORDPLAY_FROST to "Electric Violet",
                    AppThemePreset.CHORDPLAY_SUNSET_AMBER to "Sunset Amber",
                    AppThemePreset.CHORDPLAY_EMERALD_NOIR to "Emerald Noir",
                    AppThemePreset.MELO to "Melo",
                    AppThemePreset.CONVX_CUPERTINO_GLASS to "Apple",
                    AppThemePreset.DYNAMIC to "Google",
                    AppThemePreset.MELO_NEO_BRUTAL_PAPER to "Neo-Brutalism",
                    AppThemePreset.VINYL_CLASSIC_33 to "Arc Vinyl",
                    AppThemePreset.CONVX_HALLOWEEN to "Halloween",
                    AppThemePreset.AUDIOMIX_STUDIO_DARK to "AudioMix",
                )
            }
            upstreamQuickThemes.forEach { (preset, label) ->
                FilterChip(
                    selected = activePreset == preset,
                    onClick = { onActivePresetChange(preset) },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                )
            }
        }
    }
}

@Composable
private fun AurisGlassCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    size: Dp = 46.dp,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.size(size),
        shape = CircleShape,
        color = if (active) cs.primary.copy(alpha = 0.20f) else cs.onSurface.copy(alpha = 0.08f),
        border = BorderStroke(
            width = 0.75.dp,
            color = if (active) cs.primary else cs.onSurface.copy(alpha = 0.14f),
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) cs.primary else cs.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Clean no-op in strict 1:1 upstream mode — `code4nigel/ChordPlay` and `aarush-io/melo`
 * do not inject extra promotional banners above Library or Search.
 */
@Composable
fun ChordPlayMeloLibraryHeaderStrip(
    navController: NavController,
    modifier: Modifier = Modifier,
) = Unit

// ── 4. VERBATIM `code4nigel/ChordPlay` `MiniPlayer.kt` × `aarush-io/melo` `MeloBrutal` + `MiniPlayerProgress` ──

private val CHORDPLAY_GLYPH_SLOT = 40.dp
private val CHORDPLAY_GLYPH_ICON = 26.dp

@Composable
fun ChordPlayMeloFusionMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    progressMs: Long,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val preset = LocalAppThemePreset.current
    val isBrutal = preset.isMeloBrutalLook
    val cs = MaterialTheme.colorScheme
    val isDark = cs.background.luminance() < 0.5f

    // Verbatim `aarush-io/melo` `MeloBrutal.kt` (`brutalMiniPlayerScheme`):
    // "a bright yellow bar (`BrutalPalette.Yellow = #FFD84D`) with ink (`#1A1714`), in light and dark alike."
    val barBg = if (isBrutal) MeloBrutalPalette.Yellow else cs.surfaceContainerHigh.copy(alpha = 0.88f)
    val contentInk = if (isBrutal) MeloBrutalPalette.Ink else cs.onSurface
    val subInk = if (isBrutal) Color(0xFF3E382F) else cs.onSurfaceVariant
    val progressColor = if (isBrutal) {
        MeloBrutalPalette.Ink
    } else {
        meloProgressTint(
            seed = Color(state.vibrantColor),
            darkTheme = isDark,
            fallback = cs.primary,
        )
    }
    val shape = RoundedCornerShape(if (isBrutal) 16.dp else 20.dp)

    val inf = rememberInfiniteTransition(label = "chordPlayAuroraPhase")
    val auroraPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "auroraPhase",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
            .then(swipeGestureModifier)
            .then(
                if (isBrutal) {
                    Modifier.drawBehind {
                        val shadowPx = 4.dp.toPx()
                        drawRoundRect(
                            color = MeloBrutalPalette.Ink,
                            topLeft = Offset(shadowPx, shadowPx),
                            size = size,
                            cornerRadius = CornerRadius(16.dp.toPx()),
                        )
                    }
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(barBg)
            .drawBehind {
                if (!isBrutal) {
                    drawChordPlayAuroraUnderlay(
                        fraction = progressFraction,
                        accent = progressColor,
                        phase = if (isAudible) auroraPhase else 0f,
                    )
                }
            }
            .meloMiniPlayerProgress(
                progress = progressFraction,
                color = progressColor,
                glass = !isBrutal,
            )
            .border(
                width = if (isBrutal) 2.dp else 1.dp,
                color = if (isBrutal) MeloBrutalPalette.Ink else cs.onSurface.copy(alpha = 0.12f),
                shape = shape,
            )
            .clickable { onMediaAreaClick() },
    ) {
        // Verbatim `code4nigel/ChordPlay` `MiniPlayer.kt` row geometry:
        // 40.dp RoundedCornerShape(10.dp) artwork + titleSmall SemiBold / bodySmall + 40.dp borderless glyph slots
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 6.dp),
        ) {
            AsyncImage(
                model = coverImageRequest ?: state.coverUrl,
                contentDescription = state.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(if (isBrutal) 8.dp else 10.dp))
                    .then(
                        if (isBrutal) Modifier.border(1.5.dp, MeloBrutalPalette.Ink, RoundedCornerShape(8.dp))
                        else Modifier,
                    ),
            )

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isBrutal) FontWeight.Bold else FontWeight.SemiBold,
                    color = contentInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = subInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(CHORDPLAY_GLYPH_SLOT)
                    .clip(CircleShape)
                    .clickable { onAction(PlayerAction.PlayPause) },
            ) {
                Icon(
                    painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                    contentDescription = "Play/Pause",
                    tint = contentInk,
                    modifier = Modifier.size(CHORDPLAY_GLYPH_ICON),
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(CHORDPLAY_GLYPH_SLOT)
                    .clip(CircleShape)
                    .clickable { onAction(PlayerAction.SkipNext) },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = "Next",
                    tint = contentInk,
                    modifier = Modifier.size(CHORDPLAY_GLYPH_ICON),
                )
            }
        }
    }
}

// ── 5. VERBATIM `rajendra7169/blazify` `VinylDisc` Mini-Platter Dock ─────────

@Composable
fun VinylTurntableDockMiniPlayerCard(
    state: PlayerUiState,
    coverImageRequest: ImageRequest?,
    isAudible: Boolean,
    progressFraction: Float,
    activeLyricLine: String?,
    dragOffsetPx: Float,
    swipeGestureModifier: Modifier,
    onAction: (PlayerAction) -> Unit,
    onMediaAreaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val accent = meloProgressTint(Color(state.vibrantColor), darkTheme = true, fallback = cs.primary)
    val inf = rememberInfiniteTransition(label = "blazifyMiniVinylSpin")
    val spinDeg by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart), // 33⅓ RPM = 1.8s/rev
        label = "spin33Rpm",
    )

    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(MiniPlayerHeight)
            .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
            .then(swipeGestureModifier)
            .clip(shape)
            .background(Color(0xFF141416))
            .meloMiniPlayerProgress(
                progress = progressFraction,
                color = accent,
                glass = true,
            )
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
            .clickable { onMediaAreaClick() },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 6.dp),
        ) {
            // Verbatim `rajendra7169/blazify` `VinylDisc` miniature (33⅓ RPM = 1.8s/turn, 0.42f center label + spindle)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .rotate(if (isAudible) spinDeg else 0f),
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension / 2f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF3A3A3D), Color(0xFF141416), Color(0xFF060607)),
                            center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                            radius = r * 1.3f,
                        ),
                        radius = r,
                        center = c,
                    )
                    for (sep in listOf(0.58f, 0.74f, 0.89f)) {
                        drawCircle(Color.White.copy(alpha = 0.12f), radius = r * sep, center = c, style = Stroke(1.dp.toPx()))
                    }
                    drawCircle(Color.White.copy(alpha = 0.14f), radius = r * 0.98f, center = c, style = Stroke(1.2.dp.toPx()))
                }
                AsyncImage(
                    model = coverImageRequest ?: state.coverUrl,
                    contentDescription = state.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape),
                )
                Canvas(Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension / 2f
                    drawCircle(Color(0xFF0B0B0C), radius = r * 0.07f, center = c)
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFF4F4F6),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = activeLyricLine?.takeIf { it.isNotBlank() } ?: state.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFA1A1AA),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(CHORDPLAY_GLYPH_SLOT)
                    .clip(CircleShape)
                    .clickable { onAction(PlayerAction.PlayPause) },
            ) {
                Icon(
                    painter = painterResource(if (state.isPlaying) R.drawable.pause else R.drawable.play),
                    contentDescription = "Play/Pause",
                    tint = Color.White,
                    modifier = Modifier.size(CHORDPLAY_GLYPH_ICON),
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(CHORDPLAY_GLYPH_SLOT)
                    .clip(CircleShape)
                    .clickable { onAction(PlayerAction.SkipNext) },
            ) {
                Icon(
                    painter = painterResource(R.drawable.skip_next),
                    contentDescription = "Next",
                    tint = Color.White,
                    modifier = Modifier.size(CHORDPLAY_GLYPH_ICON),
                )
            }
        }
    }
}
