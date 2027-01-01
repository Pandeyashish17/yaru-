package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppSearchAction
import com.example.data.AppSectionSearchEntry
import com.example.ui.theme.AppThemes
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun SearchAppSectionCard(
    entry: AppSectionSearchEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    val idx = entry.colorIndex
    val iconVector = when (val action = entry.action) {
        is AppSearchAction.OpenThemePicker -> Icons.Outlined.Palette
        is AppSearchAction.SelectThemeFamily -> Icons.Outlined.Palette
        is AppSearchAction.SetThemeMode -> if (action.isDark) Icons.Outlined.DarkMode else Icons.Outlined.LightMode
        is AppSearchAction.OpenReminders -> Icons.Outlined.NotificationsActive
        is AppSearchAction.NavigateRoute -> Icons.Outlined.Apps
    }
    val previewSwatches = remember(entry.action, ext.isDark) {
        val action = entry.action
        if (action is AppSearchAction.SelectThemeFamily) {
            val preset = AppThemes.findFamily(action.familyId).variant(ext.isDark)
            if (preset.isMulticolor && preset.accentPalette.isNotEmpty()) {
                preset.accentPalette.take(5)
            } else {
                listOf(preset.background, preset.surface, preset.primary)
            }
        } else {
            emptyList()
        }
    }

    val cardInteraction = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .pressScale(cardInteraction, pressedScale = 0.982f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("search_app_section_${entry.id}"),
        shape = RoundedCornerShape(16.dp),
        color = ext.cardSurfaceFor(idx, MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (ext.isMulticolor) 1.2.dp else 1.dp,
            color = ext.cardBorderFor(idx, MinimalBorderSubtle)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = ext.circleBgFor(idx, MaterialTheme.colorScheme.surfaceVariant),
                border = if (ext.isMulticolor) {
                    BorderStroke(1.dp, ext.circleBorderFor(idx, MinimalBorderSubtle))
                } else {
                    null
                },
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        tint = ext.circleTextFor(
                            idx,
                            MaterialTheme.colorScheme.onSurface,
                            MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = entry.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ext.cardContentFor(idx, MaterialTheme.colorScheme.onSurface),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ext.cardPillBgFor(idx, MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = entry.badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.cardPillTextFor(idx, MinimalTextSecondary),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1
                        )
                    }
                }

                if (entry.subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = entry.subtitle,
                        fontSize = 12.sp,
                        color = ext.cardSecondaryContentFor(idx, MinimalTextSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (previewSwatches.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        previewSwatches.forEach { swatch ->
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open ${entry.title}",
                tint = ext.cardIconFor(idx, MinimalTextMuted),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
