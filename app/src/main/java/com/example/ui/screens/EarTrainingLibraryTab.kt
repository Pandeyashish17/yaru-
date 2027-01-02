package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import com.example.data.EarPairGroup
import com.example.data.EarTrainingCategory
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.AppSprings
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
internal fun EarTrainingLibraryTab(
    allGroups: List<EarPairGroup>,
    filteredGroups: List<EarPairGroup>,
    selectedCategory: EarTrainingCategory?,
    onSelectCategory: (EarTrainingCategory?) -> Unit,
    showSearch: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    expandedId: String,
    onToggleExpand: (String) -> Unit,
    listState: LazyListState,
    onSpeakWord: (String) -> Unit,
    onSpeakSlow: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalWordsCount = allGroups.sumOf { it.items.size }
    val reduceMotion = LocalReduceMotion.current

    Column(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = showSearch,
            enter = AppMotionSpecs.expandFadeIn(reduceMotion),
            exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search Korean, [spoken], English, or Nepali...", fontSize = 13.5.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MinimalBorder
                ),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("ear_library_search_input")
            )
        }

        // Single-row horizontal category filter chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "cat_all") {
                val selected = selectedCategory == null
                EarLibraryFilterChip(
                    label = "All ($totalWordsCount)",
                    selected = selected,
                    testTag = "ear_lib_cat_all",
                    onClick = { onSelectCategory(null) }
                )
            }
            items(EarTrainingCategory.entries, key = { it.id }) { cat ->
                val catWords = allGroups.filter { it.category == cat }.sumOf { it.items.size }
                val selected = selectedCategory == cat
                EarLibraryFilterChip(
                    label = "${cat.shortLabel} ($catWords)",
                    selected = selected,
                    testTag = "ear_lib_cat_${cat.id.lowercase()}",
                    onClick = { onSelectCategory(cat) }
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                if (filteredGroups.isEmpty()) {
                    item(key = "ear_lib_empty") {
                        Text(
                            text = "No matching sound pairs found.",
                            fontSize = 14.5.sp,
                            color = MinimalTextSecondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "ear_lib_empty")
                                .padding(24.dp)
                        )
                    }
                } else {
                    items(filteredGroups, key = { it.id }) { group ->
                        val isExpanded = expandedId == group.id
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, group.id)
                        ) {
                            EarGroupAccordionItem(
                                group = group,
                                isExpanded = isExpanded,
                                onToggle = { onToggleExpand(group.id) },
                                onSpeak = onSpeakWord,
                                onSpeakSlow = onSpeakSlow
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EarLibraryFilterChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val chipInteraction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MinimalBorder
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .defaultMinSize(minHeight = 36.dp)
            .pressScale(chipInteraction, pressedScale = 0.93f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = chipInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EarGroupAccordionItem(
    group: EarPairGroup,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onSpeak: (String) -> Unit,
    onSpeakSlow: (String) -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val chevronAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else AppSprings.snappyDetent,
        label = "ear_chevron"
    )
    val previewGloss = group.items.joinToString(" · ") { item ->
        val shortEn = item.english.substringBefore(";").substringBefore(",").trim()
        "${item.korean} ($shortEn)"
    }
    val speakPairText = group.items.joinToString(", ") { it.korean }
    val rowInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = "ear_${group.id}")
            .background(
                if (isExpanded) {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pressScale(rowInteraction, pressedScale = 0.955f)
                .clickable(
                    interactionSource = rowInteraction,
                    indication = LocalIndication.current,
                    onClick = onToggle
                )
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp)
                .testTag("ear_group_row_${group.id}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${group.number}. ${group.title}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    Text(
                        text = group.contrastLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MinimalTextMuted,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = previewGloss,
                    fontSize = 13.sp,
                    color = MinimalTextSecondary,
                    maxLines = if (isExpanded) 3 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeakSlow(speakPairText) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ear_group_speak_${group.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Speak contrast pair ${group.title}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .padding(end = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse ${group.title}" else "Expand ${group.title}",
                        tint = MinimalTextMuted,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(chevronAngle)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = AppMotionSpecs.expandFadeIn(reduceMotion),
            exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)

                // Ear Listening Tip Banner
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MinimalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Ear Tip · ${group.contrastLabel}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = group.tipEnglish,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = group.tipNepali,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }

                // Individual Words + Spoken + EN/NE + Full Example Sentence
                group.items.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = item.korean,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.align(Alignment.CenterVertically)
                                        )
                                        Text(
                                            text = item.spoken,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.align(Alignment.CenterVertically)
                                        )
                                        if (item.roman.isNotBlank()) {
                                            Text(
                                                text = item.roman,
                                                fontSize = 12.sp,
                                                color = MinimalTextMuted,
                                                modifier = Modifier.align(Alignment.CenterVertically)
                                            )
                                        }
                                    }
                                    Text(
                                        text = item.english,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = item.nepali,
                                        fontSize = 13.sp,
                                        color = MinimalTextSecondary
                                    )
                                }

                                IconButton(
                                    onClick = { onSpeak(item.korean) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak ${item.korean}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            if (item.exampleKo.isNotBlank()) {
                                HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.7.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onSpeak(item.exampleKo) }
                                        .padding(top = 2.dp, bottom = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = item.exampleKo,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            lineHeight = 20.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = item.exampleEn,
                                            fontSize = 12.5.sp,
                                            lineHeight = 17.sp,
                                            color = MinimalTextSecondary
                                        )
                                        Text(
                                            text = item.exampleNe,
                                            fontSize = 12.5.sp,
                                            lineHeight = 17.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                        )
                                    }

                                    IconButton(
                                        onClick = { onSpeak(item.exampleKo) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Speak example ${item.exampleKo}",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
