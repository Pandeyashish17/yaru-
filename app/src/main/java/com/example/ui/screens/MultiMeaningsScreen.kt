package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.UniversalSavedItem
import com.example.model.MultiMeaningExample
import com.example.model.MultiMeaningSub
import com.example.model.MultiMeaningWord
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.AppSprings
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.SavedBookmarkIconButton
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

private enum class MultiMeaningCountFilter(
    val label: String,
    val testTag: String
) {
    ALL("All", "multi_meanings_filter_all"),
    TWO("2 meanings", "multi_meanings_filter_2"),
    THREE("3 meanings", "multi_meanings_filter_3"),
    FOUR_PLUS("4+ meanings", "multi_meanings_filter_4plus");

    fun matches(count: Int): Boolean = when (this) {
        ALL -> true
        TWO -> count == 2
        THREE -> count == 3
        FOUR_PLUS -> count >= 4
    }
}

@Composable
fun MultiMeaningsScreen(
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    LaunchedEffect(Unit) { viewModel.ensureMultiMeaningsLoaded() }

    val allMulti by viewModel.multiMeaningsList.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val appHaptics = rememberAppHaptics()

    var selectedFilterName by rememberSaveable { mutableStateOf(MultiMeaningCountFilter.ALL.name) }
    val selectedFilter = remember(selectedFilterName) {
        MultiMeaningCountFilter.entries.firstOrNull { it.name == selectedFilterName }
            ?: MultiMeaningCountFilter.ALL
    }
    var expandedWord by rememberSaveable { mutableStateOf<String?>(null) }

    val filteredMulti by remember(allMulti, selectedFilter) {
        derivedStateOf {
            allMulti.filter { selectedFilter.matches(it.meanings.size) }
        }
    }

    val filterCounts by remember(allMulti) {
        derivedStateOf {
            mapOf(
                MultiMeaningCountFilter.ALL to allMulti.size,
                MultiMeaningCountFilter.TWO to allMulti.count { it.meanings.size == 2 },
                MultiMeaningCountFilter.THREE to allMulti.count { it.meanings.size == 3 },
                MultiMeaningCountFilter.FOUR_PLUS to allMulti.count { it.meanings.size >= 4 }
            )
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "multi_meanings_list",
        isReady = filteredMulti.isNotEmpty(),
        itemCount = filteredMulti.size + 1
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Clean Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 10.dp, end = 10.dp, top = 12.dp, bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = {
                                appHaptics.tap()
                                onBackClick()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("multi_meanings_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.width(2.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "다의어",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Multiple Meanings · ${filteredMulti.size} words",
                                fontSize = 12.sp,
                                color = MinimalTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                appHaptics.tap()
                                if (filteredMulti.isNotEmpty()) {
                                    val text = formatMultiMeaningsForClipboard(filteredMulti)
                                    clipboardManager.setText(AnnotatedString(text))
                                    Toast.makeText(
                                        context,
                                        "Copied ${filteredMulti.size} words",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("multi_meanings_copy_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy all multiple meanings",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                appHaptics.tap()
                                onNavigateToSearch()
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(modifier = Modifier.padding(horizontal = 6.dp)) {
                    GlobalSearchBarTrigger(
                        onClick = onNavigateToSearch,
                        placeholder = "Search multi-meanings & examples...",
                        testTag = "multi_meanings_search_trigger"
                    )
                }

                if (allMulti.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MultiMeaningCountFilter.entries.forEach { filter ->
                            val count = filterCounts[filter] ?: 0
                            if (filter != MultiMeaningCountFilter.ALL && count == 0) return@forEach
                            CountFilterPill(
                                label = filter.label,
                                count = count,
                                selected = selectedFilter == filter,
                                testTag = filter.testTag,
                                onClick = {
                                    appHaptics.tap()
                                    selectedFilterName = filter.name
                                    expandedWord = null
                                }
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (allMulti.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Loading multiple meanings...",
                    fontSize = 14.sp,
                    color = MinimalTextSecondary
                )
            }
        } else {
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
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp)
                        .testTag("multi_meanings_list"),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "multi_meanings_intro", contentType = "intro") {
                        SectionIntroCard(
                            spec = SectionIntroSpec(
                                summaryNepali = "एउटै कोरियाली शब्दको अर्थ वाक्यअनुसार फरक हुन्छ। प्रत्येक शब्दमा थिचेर प्रयोग रूप र उदाहरण वाक्यहरू हेर्नुहोस्।",
                                examples = listOf(
                                    SectionIntroExample("하다", "गर्नु · लगाउनु · खेल्नु · हुनु"),
                                    SectionIntroExample("쓰다", "लेख्नु · लगाउनु · खर्च गर्नु · तीतो हुनु")
                                ),
                                testTag = "multi_meanings_intro_card"
                            ),
                            modifier = Modifier.depthScrollEffect(listState, "multi_meanings_intro")
                        )
                    }

                    items(
                        items = filteredMulti,
                        key = { it.word },
                        contentType = { "multi_meaning_card" }
                    ) { item ->
                        val isExpanded = expandedWord == item.word
                        MultiMeaningCardItem(
                            item = item,
                            expanded = isExpanded,
                            onToggleExpand = {
                                appHaptics.tap()
                                expandedWord = if (isExpanded) null else item.word
                            },
                            onSpeak = { viewModel.speakKorean(it) },
                            modifier = Modifier.depthScrollEffect(listState, item.word)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountFilterPill(
    label: String,
    count: Int,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val ext = LocalExtendedColors.current
    val interaction = remember { MutableInteractionSource() }
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.onSurface
    } else {
        ext.cardSurfaceFor(1, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
    }
    val fgColor = if (selected) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MinimalBorderSubtle
    }

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .pressScale(interaction, pressedScale = 0.945f)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = bgColor,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, borderColor)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 12.5.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = fgColor,
                    maxLines = 1
                )
                Text(
                    text = "$count",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = fgColor.copy(alpha = 0.68f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MultiMeaningCardItem(
    item: MultiMeaningWord,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val ext = LocalExtendedColors.current
    val headerInteraction = remember { MutableInteractionSource() }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reduceMotion) snap() else AppSprings.snappyDetent,
        label = "multi_chevron_rotation"
    )

    val savedItem = remember(item) {
        UniversalSavedItem(
            id = "multi:${item.word}",
            sourceLabel = "Multiple Meanings",
            primaryKo = item.word,
            meaningEn = item.meanings.mapNotNull { m ->
                val base = m.english.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                if (m.context.isNotBlank()) "$base (${m.context})" else base
            }.joinToString(" / "),
            meaningNe = item.meanings.joinToString(" / ") { it.nepali },
            speakText = item.word
        )
    }

    val borderColor = if (expanded) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = if (ext.isDark) 0.34f else 0.28f)
    } else {
        MinimalBorderSubtle
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("multi_meaning_card_${item.word}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (expanded) 1.25.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header & compact meaning summary (tap to expand/collapse)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .pressScale(headerInteraction, pressedScale = 0.985f)
                    .clickable(
                        interactionSource = headerInteraction,
                        indication = LocalIndication.current,
                        onClick = onToggleExpand
                    )
                    .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 14.dp)
                    .testTag("multi_meaning_toggle_${item.word}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = item.word,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                        ) {
                            Text(
                                text = "${item.meanings.size}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SavedBookmarkIconButton(
                            item = savedItem,
                            testTag = "multi_bookmark_${item.word}"
                        )
                        IconButton(
                            onClick = { onSpeak(item.word) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Pronounce ${item.word}",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Box(
                            modifier = Modifier.size(34.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = if (expanded) "Collapse" else "Expand",
                                tint = MinimalTextSecondary,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer { rotationZ = chevronRotation }
                            )
                        }
                    }
                }

                // Compact scannable meanings preview when collapsed
                if (!expanded) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        item.meanings.forEachIndexed { index, sub ->
                            CompactMeaningPreviewRow(index = index + 1, sub = sub)
                        }
                    }
                }
            }

            // Expanded detailed meanings, base forms & examples
            AnimatedVisibility(
                visible = expanded,
                enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                        .testTag("multi_meaning_details_${item.word}")
                ) {
                    item.meanings.forEachIndexed { index, sub ->
                        HorizontalDivider(
                            color = MinimalBorderSubtle.copy(alpha = 0.75f),
                            thickness = 0.75.dp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        ExpandedMeaningSection(
                            index = index + 1,
                            sub = sub,
                            onSpeak = onSpeak
                        )
                        if (index < item.meanings.lastIndex) {
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactMeaningPreviewRow(
    index: Int,
    sub: MultiMeaningSub
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$index.",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MinimalTextMuted,
            modifier = Modifier.width(18.dp)
        )
        Text(
            text = sub.nepali,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (sub.english.isNotBlank()) {
            Text(
                text = " · ${sub.english}",
                fontSize = 13.sp,
                color = MinimalTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
        if (sub.context.isNotBlank()) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = sub.context,
                fontSize = 10.5.sp,
                color = MinimalTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpandedMeaningSection(
    index: Int,
    sub: MultiMeaningSub,
    onSpeak: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Meaning title row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$index",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sub.nepali,
                    fontSize = 15.5.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (sub.english.isNotBlank()) {
                        Text(
                            text = sub.english,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = MinimalTextSecondary
                        )
                    }
                    if (sub.context.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = sub.context,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }

        // Pattern / base_form chip (tappable to speak)
        if (sub.baseForm.isNotBlank()) {
            val baseInteraction = remember { MutableInteractionSource() }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier
                    .padding(start = 32.dp)
                    .minimumInteractiveComponentSize()
                    .pressScale(baseInteraction, pressedScale = 0.96f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = baseInteraction,
                        indication = LocalIndication.current,
                        onClick = { onSpeak(sub.baseForm) }
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = sub.baseForm,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Pronounce ${sub.baseForm}",
                        tint = MinimalTextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // Optional calm usage note
        if (sub.note.isNotBlank()) {
            Text(
                text = sub.note,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                fontStyle = FontStyle.Italic,
                color = MinimalTextSecondary,
                modifier = Modifier.padding(start = 32.dp)
            )
        }

        // Clean left-accented example sentences
        if (sub.examples.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 32.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                sub.examples.forEach { example ->
                    MultiMeaningExampleRow(
                        example = example,
                        onSpeak = onSpeak
                    )
                }
            }
        }
    }
}

@Composable
private fun MultiMeaningExampleRow(
    example: MultiMeaningExample,
    onSpeak: (String) -> Unit
) {
    val rowInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = rowInteraction,
                indication = LocalIndication.current,
                onClick = { if (example.korean.isNotBlank()) onSpeak(example.korean) }
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 3.dp)
                .width(2.5.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f))
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = example.korean,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (example.nepali.isNotBlank()) {
                Text(
                    text = example.nepali,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = MinimalTextSecondary
                )
            }
            if (example.english.isNotBlank()) {
                Text(
                    text = example.english,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = MinimalTextMuted
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Pronounce example",
            tint = MinimalTextMuted.copy(alpha = 0.72f),
            modifier = Modifier
                .padding(top = 2.dp, start = 6.dp)
                .size(16.dp)
        )
    }
}

internal fun formatMultiMeaningsForClipboard(words: List<MultiMeaningWord>): String {
    return words.joinToString("\n\n") { item ->
        val header = item.word
        val body = item.meanings.mapIndexed { idx, m ->
            val en = if (m.context.isNotBlank()) "${m.english} (${m.context})" else m.english
            val base = if (m.baseForm.isNotBlank()) " [${m.baseForm}]" else ""
            val note = if (m.note.isNotBlank()) "\n   Note: ${m.note}" else ""
            val examples = if (m.examples.isNotEmpty()) {
                "\n" + m.examples.joinToString("\n") { ex ->
                    "   • ${ex.korean} — ${ex.nepali} (${ex.english})"
                }
            } else {
                ""
            }
            "${idx + 1}. ${m.nepali} — $en$base$note$examples"
        }.joinToString("\n")
        "$header\n$body"
    }
}
