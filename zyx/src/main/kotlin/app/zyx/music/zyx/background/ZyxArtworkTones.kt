/*
 * ZYX Music Player (2026)
 * Tones published by the host (the artwork palette extractor) for the ambient engine.
 */

package app.zyx.music.zyx.background

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ZyxArtworkTones(
    val deep: Color = Color(0xFF0B0B0F),
    val seamLeft: Color = Color(0xFF1A1430),
    val seamRight: Color = Color(0xFF3B2C6A),
    val accent: Color = Color(0xFF7C5CFF),
)

val LocalZyxArtworkTones = compositionLocalOf { ZyxArtworkTones() }
