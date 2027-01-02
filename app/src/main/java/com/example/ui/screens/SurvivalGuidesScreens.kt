package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudyProgressStore
import com.example.data.SurvivalGuideCategory
import com.example.data.SurvivalGuidesRepository
import com.example.data.SurvivalPhrase
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun SurvivalGuidesListScreen(
    onSelectCategory: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val categories = remember { SurvivalGuidesRepository.loadCategories(context) }
    val lastIdx = StudyProgressStore.getInt(context, "survival_last_cat_idx", -1)
    val resumeCategory = categories.getOrNull(lastIdx)
    val listState = rememberPersistentLazyListState(
        key = "survival_guides_list",
        isReady = true,
        itemCount = categories.size + 1
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Real-Life Survival Guides",
            onBackClick = onBackClick,
            backTestTag = "survival_back_btn"
        ) {
            IconButton(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("survival_search_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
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
                if (resumeCategory != null) {
                    item(key = "survival_resume") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "survival_resume")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectCategory(resumeCategory.index) }
                                    .testTag("survival_resume_btn")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Continue · ${resumeCategory.badge}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = resumeCategory.title,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 20.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Continue reading",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                items(categories, key = { it.id }) { category ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollEffect(listState, category.id)
                    ) {
                        SurvivalCategoryRow(
                            category = category,
                            onClick = { onSelectCategory(category.index) }
                        )
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SurvivalCategoryRow(
    category: SurvivalGuideCategory,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp)
            .testTag("survival_row_${category.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MinimalBorder)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Text(
                    text = category.badge,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = category.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (category.subtitle.isNotBlank()) {
                Text(
                    text = category.subtitle,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = MinimalTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MinimalTextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun SurvivalGuideDetailScreen(
    initialCategoryIndex: Int,
    viewModel: GrammarViewModel,
    onOpenFlashcard: (Int) -> Unit = {},
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val categories = remember { SurvivalGuidesRepository.loadCategories(context) }

    var currentIndex by rememberSaveable(initialCategoryIndex) {
        mutableIntStateOf(initialCategoryIndex.coerceIn(0, (categories.size - 1).coerceAtLeast(0)))
    }
    val safeIndex = currentIndex.coerceIn(0, (categories.size - 1).coerceAtLeast(0))
    val category = categories[safeIndex]

    var selectedScenarioId by rememberSaveable(category.id) { mutableStateOf("ALL") }
    var filterQuery by rememberSaveable(category.id) { mutableStateOf("") }
    var showFilterBox by rememberSaveable(category.id) { mutableStateOf(false) }

    LaunchedEffect(safeIndex) {
        StudyProgressStore.putInt(context, "survival_last_cat_idx", safeIndex)
    }

    val visibleScenarios = remember(category, selectedScenarioId, filterQuery) {
        val q = filterQuery.trim().lowercase()
        category.scenarios
            .filter { selectedScenarioId == "ALL" || it.id == selectedScenarioId }
            .mapNotNull { scen ->
                val matchedItems = if (q.isEmpty()) {
                    scen.items
                } else {
                    scen.items.filter {
                        it.korean.lowercase().contains(q) ||
                            it.nepali.lowercase().contains(q) ||
                            it.english.lowercase().contains(q) ||
                            it.role.lowercase().contains(q)
                    }
                }
                if (matchedItems.isEmpty()) null else scen.copy(items = matchedItems)
            }
    }

    val visibleCount = remember(visibleScenarios) { visibleScenarios.sumOf { it.items.size } }
    val listState = rememberPersistentLazyListState(
        key = "survival_detail_${category.id}_$selectedScenarioId",
        isReady = true,
        itemCount = visibleCount + visibleScenarios.size
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = category.title,
            onBackClick = onBackClick,
            backTestTag = "survival_detail_back_btn"
        ) {
            IconButton(
                onClick = { onOpenFlashcard(safeIndex) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("survival_flashcard_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Style,
                    contentDescription = "Practice flashcards",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = {
                    showFilterBox = !showFilterBox
                    if (!showFilterBox) filterQuery = ""
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("survival_filter_toggle_btn")
            ) {
                Icon(
                    imageVector = if (showFilterBox) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = if (showFilterBox) "Close filter" else "Filter phrases",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (showFilterBox) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                OutlinedTextField(
                    value = filterQuery,
                    onValueChange = { filterQuery = it },
                    placeholder = { Text("Filter in ${category.title}...", fontSize = 13.5.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MinimalBorder
                    ),
                    trailingIcon = {
                        if (filterQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { filterQuery = "" },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear filter",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("survival_filter_input")
                )
            }
        }

        // Clean horizontal mini-scenario filter chips
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedScenarioId == "ALL",
                    onClick = { selectedScenarioId = "ALL" },
                    label = { Text("All", fontSize = 12.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("survival_chip_all")
                )
                category.scenarios.forEach { scen ->
                    FilterChip(
                        selected = selectedScenarioId == scen.id,
                        onClick = { selectedScenarioId = scen.id },
                        label = {
                            Text(
                                text = scen.title.substringBefore(" ("),
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("survival_chip_${scen.id}")
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (visibleScenarios.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching phrases found.",
                        fontSize = 14.5.sp,
                        color = MinimalTextSecondary
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    visibleScenarios.forEach { scenario ->
                        item(key = "hdr_${scenario.id}") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "hdr_${scenario.id}")
                                    .padding(top = 6.dp, bottom = 2.dp)
                            ) {
                                Text(
                                    text = scenario.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (scenario.nepaliTitle.isNotBlank()) {
                                    Text(
                                        text = scenario.nepaliTitle,
                                        fontSize = 12.5.sp,
                                        color = MinimalTextSecondary
                                    )
                                }
                            }
                        }

                        items(scenario.items, key = { it.id }) { phrase ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, phrase.id)
                            ) {
                                SurvivalPhraseCard(
                                    phrase = phrase,
                                    onSpeak = { viewModel.speakKorean(phrase.korean) },
                                    onCopy = {
                                        clipboardManager.setText(
                                            AnnotatedString("${phrase.korean}\n${phrase.nepali} (${phrase.english})")
                                        )
                                        Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }
                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SurvivalPhraseCard(
    phrase: SurvivalPhrase,
    onSpeak: () -> Unit,
    onCopy: () -> Unit
) {
    val roleLabel = when (phrase.role.uppercase()) {
        "STAFF" -> "THEY SAY"
        "SIGN" -> "SIGN"
        "INFO" -> "TERM"
        else -> "YOU SAY"
    }
    val onQuickSave = rememberQuickSaveHandler()

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .quickSaveClickable(
                onClick = onSpeak,
                onLongClick = {
                    onQuickSave(
                        UniversalSavedItem(
                            id = "survival:${phrase.id}",
                            sourceLabel = "Survival Guide ($roleLabel)",
                            primaryKo = phrase.korean,
                            meaningEn = phrase.english,
                            meaningNe = phrase.nepali,
                            extraNote = phrase.tip,
                            speakText = phrase.korean
                        )
                    )
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 2.dp, top = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = roleLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (phrase.role.equals("YOU", ignoreCase = true)) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MinimalTextMuted
                    }
                )

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Listen to ${phrase.korean}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy phrase",
                        tint = MinimalTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = phrase.korean,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 23.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (phrase.nepali.isNotBlank()) {
                    Text(
                        text = phrase.nepali,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        color = MinimalTextSecondary
                    )
                }

                if (phrase.english.isNotBlank()) {
                    Text(
                        text = phrase.english,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = MinimalTextMuted
                    )
                }

                if (phrase.tip.isNotBlank()) {
                    Text(
                        text = phrase.tip,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MinimalTextMuted
                    )
                }
            }
        }
    }
}
