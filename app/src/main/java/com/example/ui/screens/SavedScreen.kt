package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SavedSortMode
import com.example.data.SearchUsageStore
import com.example.data.SmartSortStore
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.data.UniversalSavedStore
import com.example.model.GrammarItem
import com.example.model.VocabularyWord
import com.example.ui.GrammarViewModel
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.SortMenuButton
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.stripMarkdownToPlainPreview
import com.example.ui.components.subtleScrollSpring
import com.example.ui.navigation.SavedItemNavigator
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private sealed class UnifiedSavedRow {
    abstract val key: String
    abstract val title: String
    abstract val subtitle: String
    abstract val sourceLabel: String
    abstract val speakText: String
    abstract val savedAtMs: Long

    data class WordRow(
        val word: VocabularyWord,
        override val savedAtMs: Long = 0L,
        override val sourceLabel: String = "Word"
    ) : UnifiedSavedRow() {
        override val key: String = "word:${word.id}"
        override val title: String = word.koreanRaw
        override val subtitle: String = listOf(word.nepaliMeaning, word.englishMeaning)
            .filter { it.isNotBlank() }.joinToString(" · ")
        override val speakText: String = word.koreanRaw
    }

    data class GrammarRow(
        val item: GrammarItem,
        override val savedAtMs: Long = 0L
    ) : UnifiedSavedRow() {
        override val key: String = "grammar:${item.id}"
        override val title: String = item.koreanWord
        override val subtitle: String = listOf(
            item.primaryNepaliMeaning,
            item.primaryEnglishMeaning.ifBlank { stripMarkdownToPlainPreview(item.explanation, 90) }
        ).filter { it.isNotBlank() }.joinToString(" · ")
        override val sourceLabel: String = if (item.category.isNotBlank()) "Grammar · ${item.category}" else "Grammar"
        override val speakText: String = item.koreanWord
    }

    data class OtherRow(
        val saved: UniversalSavedItem
    ) : UnifiedSavedRow() {
        override val key: String = "uni:${saved.id}"
        override val title: String = saved.primaryKo
        override val subtitle: String = listOf(saved.meaningNe, saved.meaningEn)
            .filter { it.isNotBlank() }.joinToString(" · ")
        override val sourceLabel: String = saved.sourceLabel
        override val speakText: String = saved.speakText
        override val savedAtMs: Long = saved.savedAtMs
    }
}

/**
 * Simple, clean Saved list. No flashcards or flip deck — tapping any saved item
 * opens its exact original location in the app.
 */
@Composable
fun SavedScreen(
    viewModel: GrammarViewModel,
    onNavigateToGrammarDetail: (GrammarItem) -> Unit,
    onNavigateToWordCategory: (categoryId: String) -> Unit = {},
    onOpenUniversalSaved: (UniversalSavedItem) -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    LaunchedEffect(Unit) {
        viewModel.ensureGrammarLoaded()
    }

    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val appHaptics = rememberAppHaptics()
    val allWords by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val wordTimestamps by viewModel.wordBookmarkTimestamps.collectAsStateWithLifecycle()
    val allGrammar by viewModel.allItems.collectAsStateWithLifecycle()
    val universalSaved by viewModel.universalSavedItems.collectAsStateWithLifecycle()

    val savedWords = remember(allWords) { allWords.filter { it.isBookmarked } }
    val savedGrammar = remember(allGrammar) { allGrammar.filter { it.isBookmarked } }

    var selectedTab by rememberNavState("saved_selected_tab") { 0 }
    var sortMode by remember { mutableStateOf(SmartSortStore.getSavedSort(context)) }
    var showAddCustomDialog by remember { mutableStateOf(false) }

    val totalSavedCount = savedWords.size + savedGrammar.size + universalSaved.size

    val displayedRows: List<UnifiedSavedRow> by produceState(
        initialValue = emptyList(),
        selectedTab,
        sortMode,
        savedWords,
        wordTimestamps,
        savedGrammar,
        universalSaved
    ) {
        value = withContext(Dispatchers.Default) {
            val raw: List<UnifiedSavedRow> = when (selectedTab) {
                1 -> savedWords.map { UnifiedSavedRow.WordRow(it, wordTimestamps[it.id] ?: 0L) }
                2 -> savedGrammar.map {
                    UnifiedSavedRow.GrammarRow(
                        it,
                        SmartSortStore.getGrammarBookmarkTime(context, it.id, it.lastReviewedAt)
                    )
                }
                3 -> universalSaved.map { UnifiedSavedRow.OtherRow(it) }
                else -> buildList<UnifiedSavedRow>(totalSavedCount) {
                    savedWords.forEach { add(UnifiedSavedRow.WordRow(it, wordTimestamps[it.id] ?: 0L)) }
                    savedGrammar.forEach {
                        add(
                            UnifiedSavedRow.GrammarRow(
                                it,
                                SmartSortStore.getGrammarBookmarkTime(context, it.id, it.lastReviewedAt)
                            )
                        )
                    }
                    universalSaved.forEach { add(UnifiedSavedRow.OtherRow(it)) }
                }
            }
            SmartSortStore.sortSavedItems(
                items = raw,
                mode = sortMode,
                titleOf = { it.title },
                savedAtOf = { it.savedAtMs },
                sectionOrderOf = { row ->
                    when (row) {
                        is UnifiedSavedRow.WordRow -> 0
                        is UnifiedSavedRow.GrammarRow -> 1
                        is UnifiedSavedRow.OtherRow -> 2
                    }
                }
            )
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "saved_clean_list_$selectedTab",
        isReady = true,
        itemCount = displayedRows.size
    )

    val ext = LocalExtendedColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        // Minimal Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("saved_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Saved",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$totalSavedCount saved · Tap any item to open",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                SortMenuButton(
                    selected = sortMode,
                    options = SavedSortMode.entries,
                    labelOf = { it.label },
                    onSelect = { mode ->
                        sortMode = mode
                        SmartSortStore.setSavedSort(context, mode)
                    },
                    testTagPrefix = "saved"
                )
                IconButton(
                    onClick = { showAddCustomDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("saved_add_custom_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add custom saved item",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Clean filter tabs: All, Words, Grammar, Other
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            divider = { HorizontalDivider(color = MinimalBorderSubtle) },
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    if (ext.isMulticolor && ext.disableGradients) {
                        Box(
                            Modifier
                                .tabIndicatorOffset(tabPositions[selectedTab])
                                .height(3.dp)
                                .background(ext.accentAt(selectedTab))
                        )
                    } else if (ext.isMulticolor) {
                        Box(
                            Modifier
                                .tabIndicatorOffset(tabPositions[selectedTab])
                                .height(3.dp)
                                .background(Brush.horizontalGradient(ext.gradientStops(selectedTab, 2)))
                        )
                    } else {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = MaterialTheme.colorScheme.onSurface,
                            height = 2.dp
                        )
                    }
                }
            }
        ) {
            val tabLabels = listOf(
                "All ($totalSavedCount)" to "saved_tab_all",
                "Words (${savedWords.size})" to "saved_tab_words",
                "Grammar (${savedGrammar.size})" to "saved_tab_grammar",
                "Other (${universalSaved.size})" to "saved_tab_other"
            )
            tabLabels.forEachIndexed { index, (label, tag) ->
                Tab(
                    selected = selectedTab == index,
                    onClick = {
                        if (selectedTab != index) {
                            appHaptics(HapticFeedbackType.TextHandleMove)
                            selectedTab = index
                        }
                    },
                    text = {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == index) MaterialTheme.colorScheme.onSurface else MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag(tag)
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (displayedRows.isEmpty()) {
                val emptyText = when (selectedTab) {
                    1 -> "No saved words yet.\nTap the bookmark icon on any word to save it."
                    2 -> "No saved grammar yet.\nTap the bookmark icon on any grammar guide to save it."
                    3 -> "Nothing else saved yet.\nPress & hold any item across the app or tap + to add a note."
                    else -> "No saved items yet.\nTap a bookmark icon or press & hold items anywhere in the app."
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emptyText,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = MinimalTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(
                        items = displayedRows,
                        key = { _, it -> it.key },
                        contentType = { _, _ -> "saved_row" }
                    ) { index, row ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(
                                    fadeInSpec = if (reduceMotion) snap() else tween(200),
                                    fadeOutSpec = if (reduceMotion) snap() else tween(160),
                                    placementSpec = if (reduceMotion) {
                                        snap()
                                    } else {
                                        spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    }
                                )
                                .depthScrollEffect(listState, row.key)
                        ) {
                            SavedListItemRow(
                                row = row,
                                colorIndex = index,
                                onOpen = {
                                    when (row) {
                                        is UnifiedSavedRow.WordRow -> {
                                            SearchUsageStore.recordOpen(context, "vocab:${row.word.id}")
                                            SavedItemNavigator.prepareWordNavigation(context, row.word.id)
                                            onNavigateToWordCategory(row.word.categoryId)
                                        }
                                        is UnifiedSavedRow.GrammarRow -> {
                                            SearchUsageStore.recordOpen(context, "grammar:${row.item.id}")
                                            viewModel.selectItemForDetail(row.item)
                                            onNavigateToGrammarDetail(row.item)
                                        }
                                        is UnifiedSavedRow.OtherRow -> {
                                            onOpenUniversalSaved(row.saved)
                                        }
                                    }
                                },
                                onSpeak = { viewModel.speakKorean(row.speakText) },
                                onRemove = {
                                    appHaptics(HapticFeedbackType.TextHandleMove)
                                    when (row) {
                                        is UnifiedSavedRow.WordRow -> viewModel.toggleWordBookmark(row.word)
                                        is UnifiedSavedRow.GrammarRow -> viewModel.toggleBookmark(row.item)
                                        is UnifiedSavedRow.OtherRow -> UniversalSavedStore.removeById(context, row.saved.id)
                                    }
                                }
                            )
                            HorizontalDivider(color = ext.cardBorderFor(index, MinimalBorderSubtle), thickness = 0.7.dp)
                        }
                    }
                }
            }
        }
    }

    if (showAddCustomDialog) {
        AddCustomSavedDialog(
            onDismiss = { showAddCustomDialog = false },
            onSave = { ko, en, ne, note ->
                UniversalSavedStore.saveCustom(
                    context = context,
                    primaryKo = ko,
                    meaningEn = en,
                    meaningNe = ne,
                    extraNote = note
                )
                showAddCustomDialog = false
            }
        )
    }
}

@Composable
private fun SavedListItemRow(
    row: UnifiedSavedRow,
    colorIndex: Int = 0,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
    onSpeak: () -> Unit,
    onRemove: () -> Unit
) {
    val ext = LocalExtendedColors.current
    val rowInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = row.key, translationDp = 10f)
            .pressScale(rowInteraction, pressedScale = 0.985f)
            .background(ext.listRowTintFor(colorIndex, MaterialTheme.colorScheme.surface))
            .clickable(
                interactionSource = rowInteraction,
                indication = LocalIndication.current,
                onClick = onOpen
            )
            .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)
            .testTag("saved_row_${row.key}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.sourceLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ext.textAccentFor(colorIndex, MaterialTheme.colorScheme.primary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = row.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (row.subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = row.subtitle,
                    fontSize = 13.sp,
                    color = MinimalTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (row.speakText.isNotBlank()) {
            IconButton(
                onClick = onSpeak,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("saved_speak_${row.key}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen",
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .size(48.dp)
                .testTag("saved_remove_${row.key}")
        ) {
            Icon(
                imageVector = Icons.Default.Bookmark,
                contentDescription = "Remove from saved",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(19.dp)
            )
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MinimalTextMuted,
            modifier = Modifier
                .padding(end = 6.dp)
                .size(18.dp)
        )
    }
}

@Composable
private fun AddCustomSavedDialog(
    onDismiss: () -> Unit,
    onSave: (korean: String, english: String, nepali: String, note: String) -> Unit
) {
    var korean by remember { mutableStateOf("") }
    var english by remember { mutableStateOf("") }
    var nepali by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Add Saved Item", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = korean,
                    onValueChange = { korean = it },
                    label = { Text("Korean word / phrase") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text("English meaning") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nepali,
                    onValueChange = { nepali = it },
                    label = { Text("Nepali meaning (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note / example (optional)") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (korean.isNotBlank()) onSave(korean, english, nepali, note) },
                enabled = korean.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
