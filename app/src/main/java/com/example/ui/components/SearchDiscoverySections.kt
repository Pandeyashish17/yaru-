package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.platform.LocalContext
import com.example.data.StudyProgressStore
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DynamicSuggestion
import com.example.model.GrammarItem
import com.example.model.VocabularyWord
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

private enum class SavedFilterMode(val label: String) {
    ALL("All"),
    GRAMMAR("Grammar"),
    WORDS("Words")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchDiscoveryContent(
    recentSearches: List<String>,
    savedGrammar: List<GrammarItem>,
    savedWords: List<VocabularyWord>,
    dynamicSuggestions: List<DynamicSuggestion>,
    totalVocabularyCount: Int,
    totalGrammarCount: Int,
    onQuickSelect: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onShuffleSuggestions: () -> Unit,
    onSpeak: (String) -> Unit,
    onOpenGrammarDetail: (GrammarItem) -> Unit,
    onToggleGrammarBookmark: (GrammarItem) -> Unit,
    onToggleWordBookmark: (VocabularyWord) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var savedFilter by remember {
        val raw = StudyProgressStore.getString(context, "search_saved_filter", SavedFilterMode.ALL.name)
        mutableStateOf(SavedFilterMode.entries.firstOrNull { it.name == raw } ?: SavedFilterMode.ALL)
    }
    var shuffleTapCount by remember { mutableIntStateOf(0) }
    val shuffleRotation by animateFloatAsState(
        targetValue = shuffleTapCount * 360f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "shuffle_spin"
    )

    val totalSaved = savedGrammar.size + savedWords.size
    val bentoSuggestions = remember(dynamicSuggestions) { dynamicSuggestions.take(2) }
    val listSuggestions = remember(dynamicSuggestions) { dynamicSuggestions.drop(2) }
    val estimatedCount = recentSearches.size + totalSaved + dynamicSuggestions.size + 4
    val discoveryListState = rememberPersistentLazyListState(
        key = "search_discovery",
        isReady = true,
        itemCount = estimatedCount
    )

    LazyColumn(
        state = discoveryListState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Simple Previous Searches (horizontal scrollable pills, persistent, deduplicated, unlimited)
        if (recentSearches.isNotEmpty()) {
            item(key = "previous_searches_header") {
                SectionTitleRow(
                    title = "Previous Searches",
                    count = recentSearches.size,
                    actionLabel = "Clear",
                    onActionClick = onClearRecent,
                    actionTestTag = "clear_previous_searches"
                )
            }
            item(key = "previous_searches_pills_row") {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("previous_searches_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(
                        items = recentSearches,
                        key = { q -> "prev_search_${q.lowercase()}" }
                    ) { prevQuery ->
                        PreviousSearchPill(
                            query = prevQuery,
                            onSelect = { onQuickSelect(prevQuery) },
                            onRemove = { onRemoveRecent(prevQuery) }
                        )
                    }
                }
            }
        }

        // 2. Saved Items (only shown when user has saved items)
        if (totalSaved > 0) {
            item(key = "saved_header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionTitleRow(
                        title = "Saved",
                        count = totalSaved
                    )
                    if (savedGrammar.isNotEmpty() && savedWords.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SavedFilterMode.entries.forEach { mode ->
                                val count = when (mode) {
                                    SavedFilterMode.ALL -> totalSaved
                                    SavedFilterMode.GRAMMAR -> savedGrammar.size
                                    SavedFilterMode.WORDS -> savedWords.size
                                }
                                SearchFilterPill(
                                    label = "${mode.label} ($count)",
                                    isSelected = savedFilter == mode,
                                    onClick = {
                                        savedFilter = mode
                                        StudyProgressStore.putString(context, "search_saved_filter", mode.name)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            val showGrammar = savedFilter == SavedFilterMode.ALL || savedFilter == SavedFilterMode.GRAMMAR
            val showWords = savedFilter == SavedFilterMode.ALL || savedFilter == SavedFilterMode.WORDS

            if (showGrammar && savedGrammar.isNotEmpty()) {
                items(savedGrammar, key = { "saved_grm_${it.id}" }) { item ->
                    SavedDiscoveryRow(
                        koreanText = item.koreanWord,
                        meaningText = listOf(item.primaryEnglishMeaning, item.primaryNepaliMeaning)
                            .filter { it.isNotBlank() }
                            .joinToString(" · "),
                        onRowClick = { onOpenGrammarDetail(item) },
                        onSpeak = { onSpeak(item.koreanWord) },
                        onToggleBookmark = { onToggleGrammarBookmark(item) },
                        testTag = "saved_grammar_${item.id}"
                    )
                }
            }

            if (showWords && savedWords.isNotEmpty()) {
                items(savedWords, key = { "saved_voc_${it.id}" }) { word ->
                    SavedDiscoveryRow(
                        koreanText = word.koreanRaw,
                        meaningText = "${word.englishMeaning} · ${word.nepaliMeaning}",
                        onRowClick = { onQuickSelect(word.primaryKoreanWord) },
                        onSpeak = { onSpeak(word.koreanRaw) },
                        onToggleBookmark = { onToggleWordBookmark(word) },
                        testTag = "saved_word_${word.id}"
                    )
                }
            }
        }

        // 3. Suggestions Header + Shuffle
        item(key = "suggestions_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Suggestions",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MinimalBorderSubtle),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            shuffleTapCount += 1
                            onShuffleSuggestions()
                        }
                        .testTag("search_shuffle_suggestions")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Shuffle suggestions",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .size(16.dp)
                                .rotate(shuffleRotation)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Shuffle",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 4. Clean 2-Column Bento Cards (no tag pills)
        if (bentoSuggestions.isNotEmpty()) {
            item(key = "suggestions_bento_pair") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    bentoSuggestions.forEach { suggestion ->
                        BentoSuggestionCard(
                            suggestion = suggestion,
                            onSelect = { onQuickSelect(suggestion.query) },
                            onSpeak = { onSpeak(suggestion.query) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    if (bentoSuggestions.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 5. Clean Tagless Suggestion Cards
        items(
            listSuggestions,
            key = { item -> "dyn_${item.source.name}_${item.query}" }
        ) { suggestion ->
            CleanSuggestionCard(
                suggestion = suggestion,
                onSelect = { onQuickSelect(suggestion.query) },
                onSpeak = { onSpeak(suggestion.query) }
            )
        }
    }
}

@Composable
private fun BentoSuggestionCard(
    suggestion: DynamicSuggestion,
    onSelect: () -> Unit,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect)
            .testTag("search_suggestion_${suggestion.query}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = suggestion.query,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 8.dp)
                )
                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Pronounce ${suggestion.query}",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (suggestion.meaningHint.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = suggestion.meaningHint,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MinimalTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun CleanSuggestionCard(
    suggestion: DynamicSuggestion,
    onSelect: () -> Unit,
    onSpeak: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag("search_suggestion_${suggestion.query}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = suggestion.query,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (suggestion.meaningHint.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = suggestion.meaningHint,
                        fontSize = 12.5.sp,
                        color = MinimalTextSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onSpeak,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Pronounce ${suggestion.query}",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MinimalTextMuted,
                modifier = Modifier
                    .padding(top = 15.dp, end = 6.dp)
                    .size(16.dp)
            )
        }
    }
}

@Composable
private fun SectionTitleRow(
    title: String,
    count: Int,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTestTag: String? = null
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
            Text(
                text = title,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$count",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MinimalTextMuted
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MinimalTextSecondary,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .let { mod -> if (actionTestTag != null) mod.testTag(actionTestTag) else mod }
            )
        }
    }
}

@Composable
private fun SavedDiscoveryRow(
    koreanText: String,
    meaningText: String,
    onRowClick: () -> Unit,
    onSpeak: () -> Unit,
    onToggleBookmark: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onRowClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = koreanText,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (meaningText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = meaningText,
                        fontSize = 12.5.sp,
                        color = MinimalTextSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onSpeak,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen to $koreanText",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = "Remove bookmark for $koreanText",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun PreviousSearchPill(
    query: String,
    onSelect: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = Modifier.clip(RoundedCornerShape(50))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clickable(onClick = onSelect)
                    .padding(start = 14.dp, end = 6.dp)
                    .testTag("previous_search_item_$query"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = query,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 220.dp)
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("remove_previous_search_$query")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove $query from previous searches",
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
