/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.ui.screens.settings

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.AppFontPreference
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.SplashShapePreference
import moe.rukamori.archivetune.ui.component.EnumListPreference
import moe.rukamori.archivetune.ui.component.PreferenceEntry
import moe.rukamori.archivetune.ui.component.PreferenceGroup
import moe.rukamori.archivetune.ui.component.SwitchPreference
import moe.rukamori.archivetune.ui.theme.AllThemePresetDescriptors
import moe.rukamori.archivetune.ui.theme.descriptor

@Composable
fun AppearanceThemeSection(
    state: AppearanceUiState,
    actions: AppearanceUiActions,
    modifier: Modifier = Modifier,
) {
    AppearanceThemeSection(
        themePreset = state.themePreset,
        onThemePresetChange = actions.onThemePresetChange,
        dynamicTheme = state.dynamicTheme,
        onDynamicThemeChange = actions.onDynamicThemeChange,
        randomThemeOnStartup = state.randomThemeOnStartup,
        onRandomThemeOnStartupChange = actions.onRandomThemeOnStartupChange,
        onNavigatePalettePicker = actions.onNavigatePalettePicker,
        onNavigateGraphics = actions.onNavigateGraphics,
        darkMode = state.darkMode,
        onDarkModeChange = actions.onDarkModeChange,
        useDarkTheme = state.useDarkTheme,
        pureBlack = state.pureBlack,
        onPureBlackChange = actions.onPureBlackChange,
        splashOverlayEnabled = state.splashOverlayEnabled,
        onSplashOverlayEnabledChange = actions.onSplashOverlayEnabledChange,
        splashShapePreference = state.splashShapePreference,
        onSplashShapePreferenceChange = actions.onSplashShapePreferenceChange,
        onNavigateCanvas = actions.onNavigateCanvas,
        fontPreference = state.fontPreference,
        onFontPreferenceChange = actions.onFontPreferenceChange,
        customFontUri = state.customFontUri,
        customFontName = state.customFontName,
        onPickCustomFont = actions.onPickCustomFont,
        modifier = modifier,
    )
}

@Composable
fun AppearanceThemeSection(
    themePreset: AppThemePreset = AppThemePreset.NOCTYRA,
    onThemePresetChange: (AppThemePreset) -> Unit = {},
    dynamicTheme: Boolean,
    onDynamicThemeChange: (Boolean) -> Unit,
    randomThemeOnStartup: Boolean,
    onRandomThemeOnStartupChange: (Boolean) -> Unit,
    onNavigatePalettePicker: () -> Unit,
    onNavigateGraphics: () -> Unit,
    darkMode: DarkMode,
    onDarkModeChange: (DarkMode) -> Unit,
    useDarkTheme: Boolean,
    pureBlack: Boolean,
    onPureBlackChange: (Boolean) -> Unit,
    splashOverlayEnabled: Boolean,
    onSplashOverlayEnabledChange: (Boolean) -> Unit,
    splashShapePreference: SplashShapePreference,
    onSplashShapePreferenceChange: (SplashShapePreference) -> Unit,
    onNavigateCanvas: () -> Unit,
    fontPreference: AppFontPreference,
    onFontPreferenceChange: (AppFontPreference) -> Unit,
    customFontUri: String,
    customFontName: String,
    onPickCustomFont: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PreferenceGroup(
        title = stringResource(R.string.theme),
        modifier = modifier,
    ) {
        item {
            MochyThemeStudioGallery(
                selectedPreset = themePreset,
                onSelectPreset = onThemePresetChange,
            )
        }

        item {
            EnumListPreference(
                title = { Text(stringResource(R.string.noctyra_theme_preset)) },
                description = themePreset.descriptor().subtitle,
                icon = { Icon(painterResource(R.drawable.ic_palette), null, modifier = Modifier.size(24.dp)) },
                selectedValue = themePreset,
                onValueSelected = onThemePresetChange,
                valueText = { it.descriptor().title },
            )
        }

        item(visible = themePreset == AppThemePreset.DYNAMIC) {
            SwitchPreference(
                title = { Text(stringResource(R.string.enable_dynamic_theme)) },
                icon = { Icon(painterResource(R.drawable.ic_palette), null, modifier = Modifier.size(24.dp)) },
                checked = dynamicTheme,
                onCheckedChange = onDynamicThemeChange,
            )
        }

        item(visible = !dynamicTheme || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            SwitchPreference(
                title = { Text(stringResource(R.string.random_theme_on_startup)) },
                description = stringResource(R.string.random_theme_on_startup_desc),
                icon = { Icon(painterResource(R.drawable.shuffle), null, modifier = Modifier.size(24.dp)) },
                checked = randomThemeOnStartup,
                onCheckedChange = onRandomThemeOnStartupChange,
            )
        }

        item(visible = !dynamicTheme || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            PreferenceEntry(
                title = { Text(stringResource(R.string.color_palette)) },
                description = stringResource(R.string.customize_theme_colors),
                icon = { Icon(painterResource(R.drawable.format_paint), null, modifier = Modifier.size(24.dp)) },
                onClick = onNavigatePalettePicker,
                showChevron = true,
            )
        }

        item {
            DarkModeSelector(
                darkMode = darkMode,
                onDarkModeChange = onDarkModeChange,
            )
        }

        item(visible = useDarkTheme) {
            SwitchPreference(
                title = { Text(stringResource(R.string.pure_black)) },
                icon = { Icon(painterResource(R.drawable.contrast), null, modifier = Modifier.size(24.dp)) },
                checked = pureBlack,
                onCheckedChange = onPureBlackChange,
            )
        }

        item {
            PreferenceEntry(
                title = { Text(stringResource(R.string.settings_graphics_title)) },
                description = stringResource(R.string.settings_graphics_summary),
                icon = { Icon(painterResource(R.drawable.speed), null, modifier = Modifier.size(24.dp)) },
                onClick = onNavigateGraphics,
                showChevron = true,
            )
        }

        item {
            SwitchPreference(
                title = { Text(stringResource(R.string.splash_overlay_enabled)) },
                description = stringResource(R.string.splash_overlay_enabled_desc),
                icon = { Icon(painterResource(R.drawable.auto_awesome), null, modifier = Modifier.size(24.dp)) },
                checked = splashOverlayEnabled,
                onCheckedChange = onSplashOverlayEnabledChange,
            )
        }

        item(visible = splashOverlayEnabled) {
            EnumListPreference(
                title = { Text(stringResource(R.string.splash_shape_preference)) },
                description = stringResource(R.string.splash_shape_preference_desc),
                icon = { Icon(painterResource(R.drawable.bolt), null, modifier = Modifier.size(24.dp)) },
                selectedValue = splashShapePreference,
                onValueSelected = onSplashShapePreferenceChange,
                valueText = {
                    when (it) {
                        SplashShapePreference.LOGO -> stringResource(R.string.splash_shape_logo)
                        SplashShapePreference.BOLT -> stringResource(R.string.splash_shape_bolt)
                        SplashShapePreference.RANDOM -> stringResource(R.string.splash_shape_random)
                    }
                },
            )
        }

        item {
            PreferenceEntry(
                title = { Text(stringResource(R.string.archivetune_canvas)) },
                description = stringResource(R.string.canvas_settings_subtitle),
                icon = { Icon(painterResource(R.drawable.motion_photos_on), null, modifier = Modifier.size(24.dp)) },
                onClick = onNavigateCanvas,
                showChevron = true,
            )
        }

        item {
            EnumListPreference(
                title = { Text(stringResource(R.string.font_preference)) },
                description = stringResource(R.string.font_preference_desc),
                icon = { Icon(painterResource(R.drawable.text_fields), null, modifier = Modifier.size(24.dp)) },
                selectedValue = fontPreference,
                onValueSelected = onFontPreferenceChange,
                valueText = {
                    when (it) {
                        AppFontPreference.DEFAULT -> stringResource(R.string.font_preference_default)
                        AppFontPreference.SYSTEM -> stringResource(R.string.font_preference_system)
                        AppFontPreference.CUSTOM -> stringResource(R.string.font_preference_custom)
                    }
                },
            )
        }

        item(visible = fontPreference == AppFontPreference.CUSTOM) {
            val customFontDescription =
                if (customFontName.isNotBlank()) {
                    customFontName
                } else if (customFontUri.isBlank()) {
                    stringResource(R.string.custom_font_desc)
                } else {
                    customFontUri
                }
            PreferenceEntry(
                title = { Text(stringResource(R.string.custom_font)) },
                description = customFontDescription,
                icon = { Icon(painterResource(R.drawable.text_fields), null, modifier = Modifier.size(24.dp)) },
                onClick = onPickCustomFont,
            )
        }
    }
}

@Composable
fun MochyThemeStudioGallery(
    selectedPreset: AppThemePreset,
    onSelectPreset: (AppThemePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Mochy & Noctyra Theme Pack",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${AllThemePresetDescriptors.size} looks",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(AllThemePresetDescriptors, key = { it.preset.name }) { desc ->
                val isSelected = desc.preset == selectedPreset
                val cardShape =
                    when {
                        desc.preset.isTerminalLook -> RoundedCornerShape(0.dp)
                        desc.preset.isPureOutlineLook -> RoundedCornerShape(6.dp)
                        else -> RoundedCornerShape(18.dp)
                    }
                Column(
                    modifier = Modifier
                        .width(136.dp)
                        .clip(cardShape)
                        .background(desc.backgroundSwatch)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) desc.accentSwatch else desc.accentSwatch.copy(alpha = 0.25f),
                            shape = cardShape,
                        )
                        .clickable { onSelectPreset(desc.preset) }
                        .padding(11.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = desc.familyBadge,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = if (desc.preset.isTerminalLook) FontFamily.Monospace else FontFamily.Default,
                            color = desc.accentSwatch,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(if (desc.preset.isTerminalLook) RoundedCornerShape(0.dp) else CircleShape)
                                    .background(desc.accentSwatch),
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(if (desc.preset.isTerminalLook) RoundedCornerShape(0.dp) else CircleShape)
                                    .background(desc.secondarySwatch),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .clip(if (desc.preset.isTerminalLook) RoundedCornerShape(0.dp) else RoundedCornerShape(8.dp))
                            .background(desc.surfaceSwatch)
                            .border(
                                width = 1.dp,
                                color = if (desc.preset.isPureOutlineLook || desc.preset.isTerminalLook) {
                                    desc.accentSwatch.copy(alpha = 0.65f)
                                } else {
                                    Color.White.copy(alpha = 0.08f)
                                },
                                shape = if (desc.preset.isTerminalLook) RoundedCornerShape(0.dp) else RoundedCornerShape(8.dp),
                            )
                            .padding(horizontal = 7.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(if (desc.preset.isTerminalLook) RoundedCornerShape(0.dp) else CircleShape)
                                    .background(desc.accentSwatch),
                            )
                            Box(
                                modifier = Modifier
                                    .width(46.dp)
                                    .height(4.dp)
                                    .background(desc.accentSwatch.copy(alpha = 0.72f)),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = desc.title,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = if (desc.preset.isTerminalLook) FontFamily.Monospace else FontFamily.Default,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = Color(0xFFF5F5F7),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (isSelected) "Active" else "Tap to apply",
                        fontSize = 10.sp,
                        fontFamily = if (desc.preset.isTerminalLook) FontFamily.Monospace else FontFamily.Default,
                        color = if (isSelected) desc.accentSwatch else Color(0xFF9CA3AF),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
