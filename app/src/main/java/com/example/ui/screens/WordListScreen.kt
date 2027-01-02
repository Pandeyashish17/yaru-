package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import android.widget.Toast
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import com.example.model.VocabularyWord
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SmartSortStore
import com.example.data.StudyProgressStore
import com.example.data.VocabSortMode
import com.example.ui.GrammarViewModel
import com.example.ui.components.MinimalWordItem
import com.example.ui.components.SortMenuButton
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.navigation.SavedItemNavigator
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private data class SortedWordsState(
    val words: List<VocabularyWord>,
    val isSettled: Boolean
)

@Composable
fun WordListScreen(
    categoryId: String,
    viewModel: GrammarViewModel,
    onNavigateToFlashcards: (String) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val allWords by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val category = viewModel.vocabularyCategories.firstOrNull { it.id == categoryId }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val appHaptics = rememberAppHaptics()

    var sortMode by remember { mutableStateOf(SmartSortStore.getVocabSort(context)) }

    val rawCategoryWords = remember(allWords, categoryId) {
        allWords.filter { it.categoryId == categoryId }
    }

    val sortedState by produceState(
        initialValue = SortedWordsState(
            words = rawCategoryWords,
            isSettled = sortMode == VocabSortMode.ORIGINAL
        ),
        rawCategoryWords,
        sortMode
    ) {
        if (sortMode == VocabSortMode.ORIGINAL) {
            value = SortedWordsState(rawCategoryWords, isSettled = true)
        } else {
            value = value.copy(isSettled = false)
            val sorted = withContext(Dispatchers.Default) {
                SmartSortStore.sortVocabulary(rawCategoryWords, sortMode)
            }
            value = SortedWordsState(sorted, isSettled = true)
        }
    }
    val categoryWords = sortedState.words

    // By default, show meanings is ENABLED per user requirement
    var showAllMeanings by remember(categoryId) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "word_show_all_$categoryId", true))
    }
    var collapsedItemIds by remember(categoryId) {
        mutableStateOf(StudyProgressStore.getStringSet(context, "word_collapsed_$categoryId"))
    }
    var highlightedWordId by remember(categoryId) {
        mutableStateOf<String?>(null)
    }
    val navTrigger by SavedItemNavigator.wordNavTrigger.collectAsStateWithLifecycle()
    var hasPendingTarget by remember(categoryId) {
        mutableStateOf(
            SavedItemNavigator.peekWordHighlightTarget(context) != null ||
                StudyProgressStore.getStringOrNull(context, SavedItemNavigator.KEY_WORD_SCROLL_TARGET) != null
        )
    }
    LaunchedEffect(categoryId, navTrigger) {
        StudyProgressStore.saveLastVisitedSection(context, "vocabulary", categoryId)
        if (SavedItemNavigator.peekWordHighlightTarget(context) != null ||
            StudyProgressStore.getStringOrNull(context, SavedItemNavigator.KEY_WORD_SCROLL_TARGET) != null
        ) {
            hasPendingTarget = true
        }
    }
    val listState = rememberPersistentLazyListState(
        key = "word_list_$categoryId",
        isReady = sortedState.isSettled && categoryWords.isNotEmpty() && !hasPendingTarget,
        itemCount = 1 + categoryWords.size
    )

    // Exact saved-item navigation: wait until loaded & sorted, find by stable ID, auto-scroll (+1 header), expand & highlight
    LaunchedEffect(categoryId, sortedState.isSettled, navTrigger, sortedState.words.size) {
        if (!sortedState.isSettled || sortedState.words.isEmpty()) return@LaunchedEffect
        val pendingId = SavedItemNavigator.peekWordHighlightTarget(context)
            ?: StudyProgressStore.getStringOrNull(context, SavedItemNavigator.KEY_WORD_SCROLL_TARGET)
        if (pendingId == null) {
            hasPendingTarget = false
            return@LaunchedEffect
        }
        val targetIndex = sortedState.words.indexOfFirst { it.id == pendingId }
        if (targetIndex < 0) {
            hasPendingTarget = false
            return@LaunchedEffect
        }

        // Ensure the target word is expanded regardless of global showAllMeanings state
        val updatedCollapsed = if (showAllMeanings) {
            collapsedItemIds - pendingId
        } else {
            collapsedItemIds + pendingId
        }
        if (updatedCollapsed != collapsedItemIds) {
            collapsedItemIds = updatedCollapsed
            StudyProgressStore.putStringSet(context, "word_collapsed_$categoryId", updatedCollapsed)
        }

        highlightedWordId = pendingId
        // +1 accounts for the Flashcard Mode header item at index 0
        val lazyTargetIndex = targetIndex + 1
        // Wait until LazyColumn has measured the settled list before scrolling (prevents clamping to 0)
        var layoutWaitFrames = 0
        while (listState.layoutInfo.totalItemsCount <= lazyTargetIndex && layoutWaitFrames < 20) {
            withFrameNanos { }
            layoutWaitFrames++
        }
        listState.scrollToItem(lazyTargetIndex)
        withFrameNanos { }
        // Confirm the target item is actually placed in the viewport before consuming the pending target
        var settleRetries = 0
        while (listState.layoutInfo.visibleItemsInfo.none { it.index == lazyTargetIndex } && settleRetries < 5) {
            listState.scrollToItem(lazyTargetIndex)
            withFrameNanos { }
            settleRetries++
        }
        SavedItemNavigator.consumeWordNavigationTarget(context)
        SavedItemNavigator.clearWordHighlightTarget(context)
        hasPendingTarget = false
    }

    LaunchedEffect(highlightedWordId) {
        val current = highlightedWordId ?: return@LaunchedEffect
        delay(2600L)
        if (highlightedWordId == current) {
            highlightedWordId = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Single, Clean Top Bar (White background, black text, no second row)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("word_list_back_btn")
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
                            text = category?.koreanTitle ?: "Words",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${categoryWords.size} words",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Top Right Action Buttons: Speed + Copy All + Search + Toggle Meanings
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Copy all words button
                    IconButton(
                        onClick = {
                            if (categoryWords.isNotEmpty()) {
                                val text = formatWordsForClipboard(categoryWords)
                                clipboardManager.setText(AnnotatedString(text))
                                Toast.makeText(
                                    context,
                                    "Copied ${categoryWords.size} words!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("word_list_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy all words in this category",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Persistent smart sort selector
                    SortMenuButton(
                        selected = sortMode,
                        options = VocabSortMode.entries,
                        labelOf = { it.label },
                        onSelect = { mode ->
                            sortMode = mode
                            SmartSortStore.setVocabSort(context, mode)
                        },
                        testTagPrefix = "vocab",
                        compactIconOnly = true
                    )

                    // Search icon button -> opens separate global search page
                    IconButton(
                        onClick = onNavigateToSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("word_list_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Toggle Meanings Button
                    IconButton(
                        onClick = {
                            showAllMeanings = !showAllMeanings
                            collapsedItemIds = emptySet()
                            highlightedWordId = null
                            StudyProgressStore.putBoolean(context, "word_show_all_$categoryId", showAllMeanings)
                            StudyProgressStore.putStringSet(context, "word_collapsed_$categoryId", emptySet())
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("word_list_toggle_meanings")
                    ) {
                        Icon(
                            imageVector = if (showAllMeanings) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (showAllMeanings) "Hide all meanings" else "Show all meanings",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // Word List with Flashcard Banner Card at Top
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Flashcard Mode Card with proper card icon
            item(key = "word_list_flashcard_header", contentType = "flashcard_header") {
                val cardInteraction = remember { MutableInteractionSource() }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollEffect(listState, "word_list_flashcard_header")
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .pressScale(cardInteraction, pressedScale = 0.978f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = cardInteraction,
                            indication = LocalIndication.current
                        ) {
                            appHaptics(HapticFeedbackType.TextHandleMove)
                            onNavigateToFlashcards(categoryId)
                        }
                        .testTag("start_flashcards_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Style,
                                        contentDescription = "Flashcard",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Flashcard Mode (फ्ल्यासकार्ड)",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Guess & practice ${categoryWords.size} words in this category",
                                    fontSize = 12.sp,
                                    color = MinimalTextSecondary
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MinimalTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
            }

            if (categoryWords.isEmpty()) {
                item(key = "word_list_empty", contentType = "empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No words found in this category",
                            fontSize = 14.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }
            } else {
                items(
                    items = categoryWords,
                    key = { it.id },
                    contentType = { "vocab_word" }
                ) { word ->
                    val isExpanded = if (showAllMeanings) {
                        !collapsedItemIds.contains(word.id)
                    } else {
                        collapsedItemIds.contains(word.id)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollEffect(listState, word.id)
                    ) {
                        MinimalWordItem(
                            word = word,
                            isExpanded = isExpanded,
                            isHighlighted = (highlightedWordId == word.id),
                            onToggleExpand = {
                                if (highlightedWordId == word.id || highlightedWordId != null) {
                                    highlightedWordId = null
                                }
                                val updated = if (collapsedItemIds.contains(word.id)) {
                                    collapsedItemIds - word.id
                                } else {
                                    collapsedItemIds + word.id
                                }
                                collapsedItemIds = updated
                                StudyProgressStore.putStringSet(context, "word_collapsed_$categoryId", updated)
                            },
                            onSpeak = { viewModel.speakKorean(it) },
                            onToggleBookmark = { viewModel.toggleWordBookmark(it) }
                        )
                        HorizontalDivider(
                            color = MinimalBorderSubtle,
                            thickness = 1.dp
                        )
                    }
                }
            }
        }
        }
    }
}

internal fun formatWordsForClipboard(words: List<VocabularyWord>): String {
    data class MergedEntry(
        val korean: String,
        val englishMeanings: MutableList<String> = mutableListOf(),
        val nepaliMeanings: MutableList<String> = mutableListOf()
    )

    val mergedByKorean = linkedMapOf<String, MergedEntry>()

    for (word in words) {
        val koreanLabel = word.koreanWords
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .joinToString(" / ")
            .ifBlank { word.koreanRaw.trim() }

        if (koreanLabel.isBlank()) continue

        val entry = mergedByKorean.getOrPut(koreanLabel) { MergedEntry(korean = koreanLabel) }

        val englishParts = (word.englishMeanings.ifEmpty { listOf(word.englishMeaning) })
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        for (eng in englishParts) {
            if (entry.englishMeanings.none { it.equals(eng, ignoreCase = true) }) {
                entry.englishMeanings.add(eng)
            }
        }

        val nepaliParts = (word.nepaliMeanings.ifEmpty { listOf(word.nepaliMeaning) })
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        for (nep in nepaliParts) {
            if (entry.nepaliMeanings.none { it == nep }) {
                entry.nepaliMeanings.add(nep)
            }
        }
    }

    return mergedByKorean.values.joinToString("\n") { entry ->
        val englishText = entry.englishMeanings.joinToString(" / ")
        val nepaliText = entry.nepaliMeanings.joinToString(" / ")
        listOf(entry.korean, englishText, nepaliText)
            .filter { it.isNotEmpty() }
            .joinToString(" - ")
    }
}

