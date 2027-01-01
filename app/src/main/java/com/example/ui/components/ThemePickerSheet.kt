package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeCategory
import com.example.ui.theme.AppThemeFamily
import com.example.ui.theme.AppThemePreset
import com.example.ui.theme.AppThemes
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import com.example.ui.theme.bestReadableOnColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerSheet(
    selectedThemeId: String,
    onSelectTheme: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activePreset = remember(selectedThemeId) { AppThemes.findById(selectedThemeId) }
    val ext = LocalExtendedColors.current
    var previewDark by remember(activePreset.isDark) { mutableStateOf(activePreset.isDark) }
    var selectedCategory by remember { mutableStateOf(AppThemeCategory.ALL) }
    val filteredFamilies = remember(selectedCategory) { AppThemes.filterFamilies(selectedCategory) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .then(
                        when {
                            ext.isMulticolor && ext.disableGradients -> Modifier.background(ext.accentAt(0))
                            ext.isMulticolor -> Modifier.background(
                                Brush.horizontalGradient(ext.gradientStops(0, 4))
                            )
                            else -> Modifier.background(MaterialTheme.colorScheme.outline)
                        }
                    )
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .navigationBarsPadding()
                .testTag("theme_picker_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Themes",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${activePreset.familyName} · ${if (activePreset.isDark) "Dark" else "Light"} · ${AppThemes.families.size} themes",
                        fontSize = 12.5.sp,
                        color = MinimalTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("theme_picker_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close themes",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            // Independent Light / Dark Mode Switch
            ModeSegmentedControl(
                isDarkSelected = previewDark,
                onSelectMode = { wantDark ->
                    previewDark = wantDark
                    val target = AppThemes.variantFor(selectedThemeId, wantDark)
                    onSelectTheme(target.id)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            val reduceMotion = LocalReduceMotion.current
            val haptics = rememberAppHaptics()

            // Category Filter Pills
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("theme_category_row"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(
                    items = AppThemeCategory.entries,
                    key = { it.name },
                    contentType = { "theme_category_pill" }
                ) { category ->
                    val index = AppThemeCategory.entries.indexOf(category)
                    val isSelected = selectedCategory == category
                    val count = remember(category) { AppThemes.filterFamilies(category).size }
                    val selectedBg = if (ext.isMulticolor) {
                        ext.accentAt(index, MaterialTheme.colorScheme.primary)
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                    val selectedFg = if (ext.isMulticolor) {
                        bestReadableOnColor(selectedBg)
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    }
                    val bgColor by animateColorAsState(
                        targetValue = if (isSelected) selectedBg else MaterialTheme.colorScheme.surface,
                        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else tween(160),
                        label = "cat_bg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else tween(160),
                        label = "cat_fg"
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptics(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                selectedCategory = category
                            }
                            .testTag("theme_category_${category.name.lowercase()}")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = bgColor,
                            border = if (isSelected) null else BorderStroke(
                                1.dp,
                                if (ext.isMulticolor) {
                                    ext.cardBorderFor(index, MaterialTheme.colorScheme.outline)
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)
                                }
                            )
                        ) {
                            Text(
                                text = if (category == AppThemeCategory.ALL) "${category.label} $count" else category.label,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

            // 2-column rich multicolor visual preview grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("theme_picker_grid"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = filteredFamilies,
                    key = { it.id },
                    contentType = { "theme_family_card" }
                ) { themeFamily ->
                    val preset = themeFamily.variant(previewDark)
                    val isFamilySelected = activePreset.familyId == themeFamily.id
                    ThemeFamilyPreviewCard(
                        family = themeFamily,
                        preset = preset,
                        isSelected = isFamilySelected,
                        onClick = {
                            haptics(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                            onSelectTheme(preset.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeSegmentedControl(
    isDarkSelected: Boolean,
    onSelectMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    Surface(
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.85f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ModeSegmentOption(
                label = "Light",
                icon = Icons.Rounded.LightMode,
                selected = !isDarkSelected,
                accentColor = if (ext.isMulticolor) ext.accentAt(3) else MaterialTheme.colorScheme.primary,
                onClick = { onSelectMode(false) },
                testTag = "theme_mode_light",
                modifier = Modifier.weight(1f)
            )
            ModeSegmentOption(
                label = "Dark",
                icon = Icons.Rounded.DarkMode,
                selected = isDarkSelected,
                accentColor = if (ext.isMulticolor) ext.accentAt(1) else MaterialTheme.colorScheme.primary,
                onClick = { onSelectMode(true) },
                testTag = "theme_mode_dark",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ModeSegmentOption(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val ext = LocalExtendedColors.current
    val targetBg = if (selected) accentColor else Color.Transparent
    val targetFg = when {
        !selected -> MaterialTheme.colorScheme.onSurfaceVariant
        ext.isMulticolor -> bestReadableOnColor(accentColor)
        else -> MaterialTheme.colorScheme.onPrimary
    }
    val bg by animateColorAsState(
        targetValue = targetBg,
        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else tween(160),
        label = "mode_bg"
    )
    val fg by animateColorAsState(
        targetValue = targetFg,
        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else tween(160),
        label = "mode_fg"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontSize = 13.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = fg
            )
        }
    }
}

@Composable
private fun ThemeFamilyPreviewCard(
    family: AppThemeFamily,
    preset: AppThemePreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(18.dp)
    val bgModifier = if (preset.isMulticolor && !preset.disableGradients && preset.bgGradientStart != null && preset.bgGradientEnd != null) {
        Modifier.background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    preset.bgGradientStart,
                    preset.bgGradientMid ?: preset.background,
                    preset.bgGradientEnd
                )
            ),
            shape = cardShape
        )
    } else {
        Modifier.background(preset.background, cardShape)
    }

    val borderModifier = when {
        isSelected && preset.isMulticolor && !preset.disableGradients -> Modifier.border(
            width = 2.5.dp,
            brush = Brush.linearGradient(preset.accentPalette),
            shape = cardShape
        )
        isSelected -> Modifier.border(
            width = 2.5.dp,
            color = preset.primary,
            shape = cardShape
        )
        else -> Modifier.border(
            width = 1.dp,
            color = preset.border,
            shape = cardShape
        )
    }

    val tileInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = preset.id, translationDp = 8f)
            .pressScale(tileInteraction, pressedScale = 0.962f)
            .clip(cardShape)
            .then(bgModifier)
            .then(borderModifier)
            .clickable(
                interactionSource = tileInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("theme_option_${preset.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top bar: full 6-color spectrum swatch + check badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                ) {
                    val swatches = if (preset.isMulticolor && preset.accentPalette.isNotEmpty()) {
                        preset.accentPalette
                    } else {
                        listOf(preset.primary, preset.secondary, preset.tertiary)
                    }
                    swatches.forEach { dotColor ->
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                                .border(0.6.dp, Color.Black.copy(alpha = 0.14f), CircleShape)
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(21.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) preset.primary else preset.surface)
                        .border(1.dp, if (isSelected) preset.primary else preset.border, CircleShape)
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected theme",
                            tint = preset.onPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (preset.isDark) family.light.background else family.dark.background
                                )
                        )
                    }
                }
            }

            // Miniature Home Screen preview: 3 multicolored cards showing real app look!
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val miniIndices = listOf(0, 2, 4)
                miniIndices.forEachIndexed { rowIdx, colorIdx ->
                    val isSolid = preset.solidColorfulButtons
                    val miniBg = if (preset.isMulticolor && preset.cardPalette.isNotEmpty()) {
                        preset.cardPalette[colorIdx % preset.cardPalette.size]
                    } else {
                        preset.surface
                    }
                    val miniAccent = if (preset.isMulticolor && preset.accentPalette.isNotEmpty()) {
                        preset.accentPalette[colorIdx % preset.accentPalette.size]
                    } else {
                        preset.surfaceVariant
                    }
                    val miniOnBg = if (isSolid) bestReadableOnColor(miniBg) else preset.textPrimary
                    val miniBadgeBg = if (isSolid) miniOnBg else miniAccent
                    val miniBorder = if (preset.isMulticolor && preset.accentPalette.isNotEmpty()) {
                        if (isSolid) lerp(miniBg, Color.Black, 0.16f) else lerp(preset.border, miniAccent, 0.45f)
                    } else {
                        preset.borderSubtle
                    }
                    val miniText = when {
                        isSolid -> miniBg
                        preset.isMulticolor -> bestReadableOnColor(miniAccent)
                        else -> preset.textSecondary
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(miniBg)
                            .border(0.8.dp, miniBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 4.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(miniBadgeBg)
                        ) {
                            Text(
                                text = "${rowIdx + 1}",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = miniText
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.5.dp)
                                .clip(RoundedCornerShape(2.5.dp))
                                .background(
                                    if (isSolid) miniOnBg.copy(alpha = 0.92f)
                                    else preset.textPrimary.copy(alpha = if (preset.isDark) 0.72f else 0.62f)
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 10.dp, height = 4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    when {
                                        isSolid -> miniOnBg.copy(alpha = 0.85f)
                                        preset.isMulticolor -> if (preset.isDark) lerp(miniAccent, Color.White, 0.25f) else lerp(miniAccent, Color.Black, 0.15f)
                                        else -> preset.textSecondary.copy(alpha = 0.55f)
                                    }
                                )
                        )
                    }
                }
            }

            // Name & descriptor
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = family.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = preset.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (preset.isMulticolor) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = preset.accentPalette.first().copy(alpha = if (preset.isDark) 0.26f else 0.22f)
                        ) {
                            Text(
                                text = "Multi",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (preset.isDark) {
                                    lerp(preset.accentPalette.first(), Color.White, 0.35f)
                                } else {
                                    lerp(preset.accentPalette.first(), Color.Black, 0.45f)
                                },
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = family.subtitle,
                    fontSize = 10.sp,
                    color = preset.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
