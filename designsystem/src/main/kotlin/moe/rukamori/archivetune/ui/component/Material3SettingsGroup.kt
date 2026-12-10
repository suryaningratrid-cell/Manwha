/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.ui.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import moe.rukamori.archivetune.ui.theme.LocalAppThemePreset
import moe.rukamori.archivetune.ui.theme.MeloLayout
import moe.rukamori.archivetune.ui.theme.meloControlFill
import moe.rukamori.archivetune.ui.theme.meloGroupedSurface
import moe.rukamori.archivetune.ui.theme.meloLabel
import moe.rukamori.archivetune.ui.theme.meloPress
import moe.rukamori.archivetune.ui.theme.meloSecondaryLabel
import moe.rukamori.archivetune.ui.theme.meloSeparator

/**
 * A Material 3 Expressive / Authentic Melo Grouped settings group component
 * @param title The title of the settings group
 * @param items List of settings items to display
 */
@Composable
fun Material3SettingsGroup(
    title: String? = null,
    items: List<Material3SettingsItem>,
) {
    val preset = LocalAppThemePreset.current
    val isMelo = preset.isMeloLook
    val isLiquidGlass = preset.isLiquidGlassLook
    val groupShape = when {
        isMelo -> MeloLayout.GroupShape
        isLiquidGlass -> RoundedCornerShape(24.dp)
        else -> RoundedCornerShape(24.dp)
    }
    val groupContainer = when {
        isMelo -> MaterialTheme.colorScheme.meloGroupedSurface
        isLiquidGlass -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.56f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        // Section title
        title?.let {
            Text(
                text = if (isMelo) it.uppercase() else it,
                style = if (isMelo) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                color = if (isMelo) MaterialTheme.colorScheme.meloSecondaryLabel else MaterialTheme.colorScheme.primary,
                fontWeight = if (isMelo) FontWeight.SemiBold else FontWeight.Medium,
                modifier = Modifier.padding(
                    start = 16.dp,
                    bottom = if (isMelo) 6.dp else 8.dp,
                    top = 8.dp,
                ),
            )
        }

        // Settings card
        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(
                        when {
                            isMelo -> Modifier.border(
                                width = MeloLayout.Hairline,
                                color = MaterialTheme.colorScheme.meloSeparator,
                                shape = groupShape,
                            )
                            isLiquidGlass -> Modifier.border(
                                width = 0.85.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.38f),
                                shape = groupShape,
                            )
                            else -> Modifier
                        },
                    )
                    .animateContentSize(),
            shape = groupShape,
            colors =
                CardDefaults.cardColors(
                    containerColor = groupContainer,
                ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    Material3SettingsItemRow(
                        item = item,
                        showDivider = index < items.size - 1,
                        isMelo = isMelo,
                    )
                }
            }
        }
    }
}

/**
 * Individual settings item row with Material 3 / Melo iOS grouped styling
 */
@Composable
private fun Material3SettingsItemRow(
    item: Material3SettingsItem,
    showDivider: Boolean,
    isMelo: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (isMelo && item.onClick != null) {
                            Modifier.meloPress(interactionSource, pressedScale = 0.985f)
                        } else {
                            Modifier
                        },
                    )
                    .clip(if (isMelo) RoundedCornerShape(MeloLayout.CornerArtwork) else RoundedCornerShape(12.dp))
                    .then(if (item.onClick != null) Modifier.focusable() else Modifier)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        enabled = item.onClick != null,
                        onClick = { item.onClick?.invoke() },
                    ).padding(
                        horizontal = if (isMelo) 16.dp else 20.dp,
                        vertical = if (isMelo) 13.dp else 16.dp,
                    ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Icon with background
            item.icon?.let { icon ->
                val iconTileSize = if (isMelo) 34.dp else 40.dp
                val iconTileShape = if (isMelo) RoundedCornerShape(MeloLayout.CornerArtwork) else RoundedCornerShape(12.dp)
                val iconTileBg = if (isMelo) {
                    if (item.isHighlighted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)
                    else MaterialTheme.colorScheme.meloControlFill
                } else {
                    MaterialTheme.colorScheme.primary.copy(
                        alpha = if (item.isHighlighted) 0.15f else 0.1f,
                    )
                }
                val iconTint = if (isMelo) {
                    MaterialTheme.colorScheme.meloLabel
                } else if (item.isHighlighted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                }
                Box(
                    modifier =
                        Modifier
                            .size(iconTileSize)
                            .clip(iconTileShape)
                            .background(iconTileBg),
                    contentAlignment = Alignment.Center,
                ) {
                    if (item.showBadge) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.error,
                                )
                            },
                        ) {
                            Icon(
                                painter = icon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(if (isMelo) 20.dp else 24.dp),
                            )
                        }
                    } else {
                        Icon(
                            painter = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(if (isMelo) 20.dp else 24.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(if (isMelo) 12.dp else 16.dp))
            }

            // Title and description
            Column(
                modifier = Modifier.weight(1f),
            ) {
                // Title content (can be Text or custom composable)
                item.title()

                // Description if provided
                item.description?.let { desc ->
                    Spacer(modifier = Modifier.height(2.dp))
                    desc()
                }
            }

            // Trailing content
            item.trailingContent?.let { trailing ->
                Spacer(modifier = Modifier.width(8.dp))
                trailing()
            }
        }

        // Divider
        if (showDivider) {
            HorizontalDivider(
                modifier =
                    Modifier.padding(
                        start = if (item.icon != null) (if (isMelo) 62.dp else 76.dp) else (if (isMelo) 16.dp else 20.dp),
                        end = if (isMelo) 0.dp else 20.dp,
                    ),
                thickness = MeloLayout.Hairline,
                color = if (isMelo) MaterialTheme.colorScheme.meloSeparator else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
            )
        }
    }
}

/**
 * Data class for Material 3 settings item
 */
data class Material3SettingsItem(
    val icon: Painter? = null,
    val title: @Composable () -> Unit,
    val description: (@Composable () -> Unit)? = null,
    val trailingContent: (@Composable () -> Unit)? = null,
    val showBadge: Boolean = false,
    val isHighlighted: Boolean = false,
    val onClick: (() -> Unit)? = null,
)
