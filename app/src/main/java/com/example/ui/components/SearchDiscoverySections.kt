package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DynamicSuggestion
import com.example.data.DynamicSuggestionSource
import com.example.data.InstantHitType
import com.example.data.InstantSearchHit
import com.example.data.InstantSearchSnapshot
import com.example.data.SearchHistoryEntry
import com.example.model.GrammarItem
import com.example.model.VocabularyWord
import com.example.ui.theme.LocalExtendedColors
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
    recentSearches: List<SearchHistoryEntry>,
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
    var savedFilter by remember { mutableStateOf(SavedFilterMode.ALL) }
    val totalSaved = savedGrammar.size + savedWords.size

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Compact Overview Banner
        item(key = "discovery_overview") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MinimalBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Smart Search & Saved Library",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Type Korean, Hangul initials (초성), Nepali, or English • $totalSaved saved • $totalGrammarCount grammar • $totalVocabularyCount words",
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }
            }
        }

        // 2. Recent Searches (Wrapped list — no horizontal scrolling!)
        if (recentSearches.isNotEmpty()) {
            item(key = "recent_header") {
                SectionTitleRow(
                    title = "Recent Searches (खोज इतिहास)",
                    count = recentSearches.size,
                    actionLabel = "Clear all",
                    onActionClick = onClearRecent,
                    actionTestTag = "clear_recent_searches_button"
                )
            }

            item(key = "recent_flow_list") {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recentSearches.forEach { entry ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MinimalBorder),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onQuickSelect(entry.query) }
                                .testTag("recent_search_${entry.query}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = MinimalTextMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = entry.query,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (entry.searchCount > 1) {
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "×${entry.searchCount}",
                                        fontSize = 10.5.sp,
                                        color = MinimalTextMuted
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveRecent(entry.query) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove ${entry.query}",
                                        tint = MinimalTextMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Saved Words & Grammar Section
        item(key = "saved_header") {
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionTitleRow(
                    title = "Your Saved Items (बचत गरिएका)",
                    count = totalSaved
                )
                if (savedGrammar.isNotEmpty() && savedWords.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                                onClick = { savedFilter = mode }
                            )
                        }
                    }
                }
            }
        }

        if (totalSaved == 0) {
            item(key = "saved_empty_hint") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MinimalBorderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            tint = MinimalTextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "No saved words or grammar yet. Tap the bookmark icon on any word or grammar rule to access it quickly here.",
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }
            }
        } else {
            val showGrammar = savedFilter == SavedFilterMode.ALL || savedFilter == SavedFilterMode.GRAMMAR
            val showWords = savedFilter == SavedFilterMode.ALL || savedFilter == SavedFilterMode.WORDS

            if (showGrammar && savedGrammar.isNotEmpty()) {
                items(savedGrammar, key = { "saved_grm_${it.id}" }) { item ->
                    SavedDiscoveryRow(
                        badge = "Saved Grammar",
                        koreanText = item.koreanWord,
                        meaningText = listOf(item.primaryEnglishMeaning, item.primaryNepaliMeaning)
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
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
                        badge = "Saved Word",
                        koreanText = word.koreanRaw,
                        meaningText = "${word.englishMeaning} • ${word.nepaliMeaning}",
                        onRowClick = { onQuickSelect(word.primaryKoreanWord) },
                        onSpeak = { onSpeak(word.koreanRaw) },
                        onToggleBookmark = { onToggleWordBookmark(word) },
                        testTag = "saved_word_${word.id}"
                    )
                }
            }
        }

        // 4. Dynamic Suggestions (All shown cleanly in a vertical list — no horizontal scrolling!)
        item(key = "suggestions_header") {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Dynamic Suggestions (सुझावहरू)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Generated from your study status, searches & vocabulary",
                        fontSize = 11.5.sp,
                        color = MinimalTextSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MinimalBorder),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onShuffleSuggestions)
                        .testTag("search_shuffle_suggestions")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Shuffle suggestions",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Shuffle",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        itemsIndexed(
            dynamicSuggestions,
            key = { index, item -> "dyn_${index}_${item.query}" }
        ) { index, suggestion ->
            DynamicSuggestionListRow(
                indexNumber = index + 1,
                suggestion = suggestion,
                onSelect = { onQuickSelect(suggestion.query) },
                onSpeak = { onSpeak(suggestion.query) }
            )
        }

        item(key = "discovery_bottom_spacer") {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveInstantSearchContent(
    snapshot: InstantSearchSnapshot,
    onSelectQuery: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onOpenGrammarDetail: (GrammarItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Live Autocomplete Completions (FlowRow, zero horizontal clipping)
        if (snapshot.completions.isNotEmpty()) {
            item(key = "live_completions_header") {
                Text(
                    text = "Smart Completions",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MinimalTextSecondary
                )
            }
            item(key = "live_completions_flow") {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    snapshot.completions.forEach { comp ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MinimalBorder),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectQuery(comp.query) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = comp.query,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = comp.badge,
                                    fontSize = 10.sp,
                                    color = MinimalTextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Saved Matches First (If any saved items match the active query)
        if (snapshot.savedMatches.isNotEmpty()) {
            item(key = "live_saved_header") {
                SectionTitleRow(
                    title = "Matching Your Saved Items",
                    count = snapshot.savedMatches.size
                )
            }
            items(snapshot.savedMatches, key = { "live_sav_${it.id}" }) { hit ->
                InstantSearchHitRow(
                    hit = hit,
                    query = snapshot.query,
                    onSpeak = { onSpeak(hit.queryToCommit) },
                    onClick = {
                        if (hit.grammarItem != null) {
                            onOpenGrammarDetail(hit.grammarItem)
                        } else {
                            onSelectQuery(hit.queryToCommit)
                        }
                    }
                )
            }
        }

        // 3. Top Instant Algorithmic Matches
        if (snapshot.topMatches.isNotEmpty()) {
            item(key = "live_top_header") {
                SectionTitleRow(
                    title = "Instant Ranked Matches",
                    count = snapshot.topMatches.size
                )
            }
            items(snapshot.topMatches, key = { "live_top_${it.id}" }) { hit ->
                InstantSearchHitRow(
                    hit = hit,
                    query = snapshot.query,
                    onSpeak = { onSpeak(hit.queryToCommit) },
                    onClick = {
                        if (hit.grammarItem != null) {
                            onOpenGrammarDetail(hit.grammarItem)
                        } else {
                            onSelectQuery(hit.queryToCommit)
                        }
                    }
                )
            }
        } else {
            item(key = "live_no_instant_hits") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MinimalBorderSubtle)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "No quick match for \"${snapshot.query}\"",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Deep research will still check all 60 books, downloaded PDFs, 56 phrase files, counters, batchim rules & Hangul charts.",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }
            }
        }

        item(key = "live_bottom_spacer") {
            Spacer(modifier = Modifier.height(24.dp))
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
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "$count",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MinimalTextSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .let { mod -> if (actionTestTag != null) mod.testTag(actionTestTag) else mod }
            )
        }
    }
}

@Composable
private fun SavedDiscoveryRow(
    badge: String,
    koreanText: String,
    meaningText: String,
    onRowClick: () -> Unit,
    onSpeak: () -> Unit,
    onToggleBookmark: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onRowClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MinimalTextSecondary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = koreanText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (meaningText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = meaningText,
                        fontSize = 12.5.sp,
                        color = MinimalTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onSpeak,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Listen to $koreanText",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = "Remove bookmark for $koreanText",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun DynamicSuggestionListRow(
    indexNumber: Int,
    suggestion: DynamicSuggestion,
    onSelect: () -> Unit,
    onSpeak: () -> Unit
) {
    val extended = LocalExtendedColors.current
    val badgeBg = when (suggestion.source) {
        DynamicSuggestionSource.LEARNING -> extended.noteBannerBg
        DynamicSuggestionSource.SAVED -> extended.downloadedGreenBg
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeText = when (suggestion.source) {
        DynamicSuggestionSource.LEARNING -> extended.learningAmber
        DynamicSuggestionSource.SAVED -> extended.masteredGreen
        else -> MinimalTextSecondary
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
            .testTag("search_suggestion_${suggestion.query}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$indexNumber",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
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
                        text = suggestion.query,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = suggestion.badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (suggestion.meaningHint.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = suggestion.meaningHint,
                        fontSize = 12.sp,
                        color = MinimalTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onSpeak,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Pronounce ${suggestion.query}",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MinimalTextMuted,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(16.dp)
            )
        }
    }
}

@Composable
private fun InstantSearchHitRow(
    hit: InstantSearchHit,
    query: String,
    onSpeak: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (hit.isSaved) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else MinimalBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = hit.type.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = hit.matchReason,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = MinimalTextSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                HighlightedText(
                    text = hit.titleKorean,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                if (hit.subtitleMeaning.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    HighlightedText(
                        text = hit.subtitleMeaning,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight
                    )
                }
            }
            IconButton(
                onClick = onSpeak,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Listen to ${hit.titleKorean}",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
