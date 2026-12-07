/*
 * YumaPlayer (2026) | Original work by MuwMix / GPL-3.0 License
 */

package moe.rukamori.archivetune.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import moe.rukamori.archivetune.constants.AppThemePreset

@Immutable
data class YumaColorScheme(
    val glassBackground: Color,
    val glassBorder: Color,
    val cardBackgroundOpaque: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val rippleColor: Color,
    val chipSelectedBackground: Color,
    val chipSelectedContent: Color,
    val chipUnselectedBackground: Color,
    val chipUnselectedBorder: Color,
    val chipUnselectedContent: Color,
)

fun lightYumaColorScheme(
    colorScheme: ColorScheme
): YumaColorScheme {
    val glassBackground = Color.White.copy(alpha = 0.65f)
    val glassBorder = colorScheme.primary.copy(alpha = 0.14f)
    return YumaColorScheme(
        glassBackground = glassBackground,
        glassBorder = glassBorder,
        cardBackgroundOpaque = colorScheme.surfaceContainerLow,
        textPrimary = colorScheme.onSurface,
        textSecondary = colorScheme.onSurface.copy(alpha = 0.65f),
        rippleColor = colorScheme.onSurface.copy(alpha = 0.12f),
        chipSelectedBackground = colorScheme.primary,
        chipSelectedContent = colorScheme.onPrimary,
        chipUnselectedBackground = glassBackground,
        chipUnselectedBorder = glassBorder,
        chipUnselectedContent = colorScheme.onSurfaceVariant,
    )
}

fun darkYumaColorScheme(
    colorScheme: ColorScheme
): YumaColorScheme {
    val glassBackground = colorScheme.onSurface.copy(alpha = 0.08f) // или 0.12f, если нужно чуть плотнее
    val glassBorder = colorScheme.primary.copy(alpha = 0.10f)
    return YumaColorScheme(
        glassBackground = glassBackground,
        glassBorder = glassBorder,
        cardBackgroundOpaque = Color(0xFF1C1C1E),
        textPrimary = colorScheme.onSurface,
        textSecondary = colorScheme.onSurface.copy(alpha = 0.65f),
        rippleColor = colorScheme.onSurface.copy(alpha = 0.16f),
        chipSelectedBackground = colorScheme.primary,
        chipSelectedContent = colorScheme.onPrimary,
        chipUnselectedBackground = glassBackground,
        chipUnselectedBorder = glassBorder,
        chipUnselectedContent = colorScheme.onSurfaceVariant,
    )
}

val LocalYumaColors = staticCompositionLocalOf<YumaColorScheme> {
    error("No YumaColorScheme provided. Make sure to wrap content in YumaTheme.")
}

@Composable
fun YumaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themePreset: AppThemePreset = LocalAppThemePreset.current,
    content: @Composable () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val skinModule = LocalNoctyraSkinModule.current

    val yumaColors = remember(darkTheme, colorScheme, themePreset, skinModule) {
        val base = resolvePresetYumaColors(themePreset, darkTheme, colorScheme)
        if (skinModule == null) {
            base
        } else {
            base.copy(
                glassBackground = (skinModule.surface ?: base.cardBackgroundOpaque).copy(alpha = 0.84f),
                glassBorder = skinModule.border ?: skinModule.primary?.copy(alpha = 0.34f) ?: base.glassBorder,
                cardBackgroundOpaque = skinModule.surface ?: base.cardBackgroundOpaque,
                textPrimary = skinModule.textPrimary ?: base.textPrimary,
                chipSelectedBackground = skinModule.primary ?: base.chipSelectedBackground,
                chipSelectedContent = if ((skinModule.primary ?: base.chipSelectedBackground).luminance() > 0.55f) Color(0xFF111111) else Color.White,
            )
        }
    }

    CompositionLocalProvider(
        LocalYumaColors provides yumaColors,
        content = content
    )
}