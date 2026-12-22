package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.WallpaperChangeInterval
import com.example.data.WallpaperFontOption
import com.example.data.WallpaperRepository
import com.example.data.WallpaperSourceFilter
import com.example.data.WallpaperTextTone
import com.example.data.WallpaperTheme
import com.example.data.WallpaperWordEntry
import com.example.ui.components.WallpaperBackground
import com.example.ui.components.englishHandwritingFontFamily
import com.example.ui.components.nepaliHandwritingFontFamily
import com.example.ui.components.wallpaperFontFamily
import kotlin.math.roundToInt

@Composable
internal fun WallpaperSettingsDialog(
    theme: WallpaperTheme,
    customBgVersion: Long,
    customTextTone: WallpaperTextTone,
    entry: WallpaperWordEntry?,
    selectedFont: WallpaperFontOption,
    fontSizePercent: Int,
    selectedSource: WallpaperSourceFilter,
    selectedInterval: WallpaperChangeInterval,
    showNepali: Boolean,
    showEnglish: Boolean,
    showExample: Boolean,
    onSelectTextTone: (WallpaperTextTone) -> Unit,
    onSelectFont: (WallpaperFontOption) -> Unit,
    onChangeFontSizePercent: (Int) -> Unit,
    onSelectSource: (WallpaperSourceFilter) -> Unit,
    onSelectInterval: (WallpaperChangeInterval) -> Unit,
    onToggleNepali: (Boolean) -> Unit,
    onToggleEnglish: (Boolean) -> Unit,
    onToggleExample: (Boolean) -> Unit,
    onBack: () -> Unit,
    onProceedToSet: () -> Unit
) {
    val fontScale = fontSizePercent / 100f
    Dialog(
        onDismissRequest = onBack,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .heightIn(max = 680.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp)
                ) {
                    Text(
                        text = "Customize Wallpaper",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = theme.name,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Scrollable settings body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Live mini preview reflecting font + size + meaning toggles immediately
                    MiniWallpaperPreview(
                        theme = theme,
                        customBgVersion = customBgVersion,
                        fontOption = selectedFont,
                        fontScale = fontScale,
                        entry = entry,
                        showNepali = showNepali,
                        showEnglish = showEnglish,
                        showExample = showExample,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .height(148.dp)
                    )

                    if (theme.isCustomGallery) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DialogSectionTitle("Text Color")
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(WallpaperTextTone.entries, key = { it.id }) { tone ->
                                    DialogPillChip(
                                        label = tone.label,
                                        selected = tone == customTextTone,
                                        testTag = "wallpapers_tone_${tone.id}",
                                        onClick = { onSelectTextTone(tone) }
                                    )
                                }
                            }
                        }
                    }

                    // Font selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DialogSectionTitle("Handwriting Font")
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(WallpaperFontOption.entries, key = { it.id }) { option ->
                                DialogFontOptionCard(
                                    option = option,
                                    selected = option == selectedFont,
                                    onClick = { onSelectFont(option) }
                                )
                            }
                        }
                    }

                    // Font size slider & steppers (default = 100%)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Korean Font Size",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (fontSizePercent == WallpaperRepository.DEFAULT_FONT_SIZE_PERCENT) {
                                        "$fontSizePercent% · Default"
                                    } else {
                                        "$fontSizePercent%"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (fontSizePercent != WallpaperRepository.DEFAULT_FONT_SIZE_PERCENT) {
                                    Surface(
                                        shape = RoundedCornerShape(100.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(100.dp))
                                            .clickable {
                                                onChangeFontSizePercent(WallpaperRepository.DEFAULT_FONT_SIZE_PERCENT)
                                            }
                                            .testTag("wallpapers_font_size_reset")
                                    ) {
                                        Text(
                                            text = "Reset",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        onChangeFontSizePercent(
                                            (fontSizePercent - 5).coerceAtLeast(WallpaperRepository.MIN_FONT_SIZE_PERCENT)
                                        )
                                    },
                                    enabled = fontSizePercent > WallpaperRepository.MIN_FONT_SIZE_PERCENT,
                                    modifier = Modifier.testTag("wallpapers_font_size_minus")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Remove,
                                        contentDescription = "Decrease font size",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Slider(
                                    value = fontSizePercent.toFloat(),
                                    onValueChange = { raw ->
                                        val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(
                                            WallpaperRepository.MIN_FONT_SIZE_PERCENT,
                                            WallpaperRepository.MAX_FONT_SIZE_PERCENT
                                        )
                                        if (snapped != fontSizePercent) {
                                            onChangeFontSizePercent(snapped)
                                        }
                                    },
                                    valueRange = WallpaperRepository.MIN_FONT_SIZE_PERCENT.toFloat()..WallpaperRepository.MAX_FONT_SIZE_PERCENT.toFloat(),
                                    steps = ((WallpaperRepository.MAX_FONT_SIZE_PERCENT - WallpaperRepository.MIN_FONT_SIZE_PERCENT) / 5) - 1,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("wallpapers_font_size_slider")
                                )
                                IconButton(
                                    onClick = {
                                        onChangeFontSizePercent(
                                            (fontSizePercent + 5).coerceAtMost(WallpaperRepository.MAX_FONT_SIZE_PERCENT)
                                        )
                                    },
                                    enabled = fontSizePercent < WallpaperRepository.MAX_FONT_SIZE_PERCENT,
                                    modifier = Modifier.testTag("wallpapers_font_size_plus")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "Increase font size",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Auto-change time period
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DialogSectionTitle("Auto-change Period")
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(WallpaperChangeInterval.entries, key = { it.id }) { interval ->
                                DialogPillChip(
                                    label = interval.label,
                                    selected = interval == selectedInterval,
                                    testTag = "wallpapers_interval_${interval.id.lowercase()}",
                                    onClick = { onSelectInterval(interval) }
                                )
                            }
                        }
                    }

                    // Word source selector (idioms & proverbs excluded)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DialogSectionTitle("Word Source")
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(WallpaperSourceFilter.entries, key = { it.id }) { filter ->
                                DialogPillChip(
                                    label = filter.label,
                                    selected = filter == selectedSource,
                                    testTag = "wallpapers_source_${filter.id.lowercase()}",
                                    onClick = { onSelectSource(filter) }
                                )
                            }
                        }
                    }

                    // Meaning visibility toggles
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            DialogToggleRow(
                                label = "Show Nepali meaning",
                                checked = showNepali,
                                testTag = "wallpapers_toggle_nepali",
                                onCheckedChange = onToggleNepali
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                            DialogToggleRow(
                                label = "Show English meaning",
                                checked = showEnglish,
                                testTag = "wallpapers_toggle_english",
                                onCheckedChange = onToggleEnglish
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                            DialogToggleRow(
                                label = "Show example",
                                subtitle = "Shown if the word has an example",
                                checked = showExample,
                                testTag = "wallpapers_toggle_example",
                                onCheckedChange = onToggleExample
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Footer navigation: Back -> Set Wallpaper
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("wallpapers_settings_back_btn")
                    ) {
                        Text("Back")
                    }
                    Button(
                        onClick = onProceedToSet,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("wallpapers_settings_set_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Wallpaper,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Set Wallpaper",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniWallpaperPreview(
    theme: WallpaperTheme,
    customBgVersion: Long,
    fontOption: WallpaperFontOption,
    fontScale: Float,
    entry: WallpaperWordEntry?,
    showNepali: Boolean,
    showEnglish: Boolean,
    showExample: Boolean,
    modifier: Modifier = Modifier
) {
    val family = remember(fontOption) { wallpaperFontFamily(fontOption) }
    val shadowColor = if (theme.isDarkText) Color.White.copy(alpha = 0.55f) else Color(0x80071222)

    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            WallpaperBackground(
                theme = theme,
                customBgVersion = customBgVersion,
                thumbnailMode = true,
                modifier = Modifier.fillMaxSize()
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = entry?.korean ?: "바다",
                    style = TextStyle(
                        fontFamily = family,
                        fontSize = (32f * fontOption.scaleFactor.coerceAtMost(1.16f) * fontScale).sp,
                        lineHeight = (38f * fontScale).sp,
                        color = theme.composeTextColor,
                        shadow = Shadow(color = shadowColor, offset = Offset(0f, 1.5f), blurRadius = 5f)
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val showNe = showNepali && !entry?.nepali.isNullOrBlank()
                val showEn = showEnglish && !entry?.english.isNullOrBlank()
                val showEx = showExample && !entry?.exampleKorean.isNullOrBlank()
                if (showNe || showEn || showEx) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .height(1.dp)
                            .background(theme.composeDividerColor)
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                }
                val useBoldMeaning = fontOption == WallpaperFontOption.SOBOKHEE_BOLD
                if (showNe) {
                    Text(
                        text = entry!!.nepali,
                        fontFamily = nepaliHandwritingFontFamily,
                        fontWeight = if (useBoldMeaning) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.5.sp,
                        lineHeight = 18.sp,
                        color = theme.composeTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (showEn) {
                    Text(
                        text = entry!!.english,
                        fontFamily = englishHandwritingFontFamily,
                        fontWeight = if (useBoldMeaning) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.5.sp,
                        lineHeight = 17.sp,
                        color = theme.composeSecondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (showEx) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = entry!!.exampleKorean,
                        fontFamily = family,
                        fontSize = (12f * fontOption.scaleFactor.coerceAtMost(1.1f) * fontScale).sp,
                        lineHeight = (15f * fontScale).sp,
                        color = theme.composeSecondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogSectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
private fun DialogFontOptionCard(
    option: WallpaperFontOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    val family = remember(option) { wallpaperFontFamily(option) }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .widthIn(min = 96.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("wallpapers_font_${option.id}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = option.koreanSample,
                fontFamily = family,
                fontSize = 24.sp * option.scaleFactor.coerceAtMost(1.16f),
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = option.label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DialogPillChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 15.dp)
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DialogToggleRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
