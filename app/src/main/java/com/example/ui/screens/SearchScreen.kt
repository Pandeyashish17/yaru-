package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.Example
import com.example.model.GrammarItem
import com.example.model.VocabularyWord
import com.example.ui.GrammarViewModel
import com.example.ui.components.HighlightedText
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

private val SearchYellowHighlight = Color(0xFFFFEB3B)

@Composable
fun SearchScreen(
    viewModel: GrammarViewModel,
    onNavigateToGrammarDetail: (GrammarItem) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val allWords by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val allGrammar by viewModel.allItems.collectAsStateWithLifecycle()
    val categories = viewModel.vocabularyCategories

    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    // Filter tab: 0 = All, 1 = Words, 2 = Grammar
    var selectedFilterTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    // Category name lookup map
    val categoryNameMap = remember(categories) {
        categories.associate { it.id to "${it.koreanTitle} • ${it.nepaliTitle}" }
    }

    // Matching Words
    val matchingWords = remember(query, allWords) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            emptyList()
        } else {
            allWords.filter { w ->
                w.koreanRaw.lowercase().contains(q) ||
                w.koreanWords.any { it.lowercase().contains(q) } ||
                w.nepaliMeaning.lowercase().contains(q) ||
                w.nepaliMeanings.any { it.lowercase().contains(q) } ||
                w.englishMeaning.lowercase().contains(q) ||
                w.englishMeanings.any { it.lowercase().contains(q) } ||
                w.notes.lowercase().contains(q) ||
                w.categoryId.lowercase().contains(q)
            }
        }
    }

    // Matching Grammar
    val matchingGrammar = remember(query, allGrammar) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            emptyList()
        } else {
            allGrammar.filter { g ->
                g.koreanWord.lowercase().contains(q) ||
                g.primaryNepaliMeaning.lowercase().contains(q) ||
                g.meanings.any { it.nepaliMeaning.lowercase().contains(q) } ||
                g.primaryEnglishMeaning.lowercase().contains(q) ||
                g.meanings.any { it.englishMeaning.lowercase().contains(q) } ||
                g.explanation.lowercase().contains(q) ||
                g.category.lowercase().contains(q) ||
                g.examples.any { ex ->
                    ex.korean.lowercase().contains(q) ||
                    ex.nepali.lowercase().contains(q)
                }
            }
        }
    }

    val totalMatches = matchingWords.size + matchingGrammar.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 1. Pristine Full-Width Search Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 16.dp, start = 12.dp, end = 16.dp, bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("search_screen_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Full-width, clean Search TextField with no squishing
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(
                                text = "Search all words & grammar (सबै खोज्नुहोस्)...",
                                fontSize = 14.sp,
                                color = MinimalTextMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MinimalTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        tint = MinimalTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .focusRequester(focusRequester)
                            .testTag("global_search_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedBorderColor = MinimalBorder
                        ),
                        singleLine = true
                    )
                }

                // Filter chips if query is not empty
                if (query.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 48.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterPill(
                            label = "All ($totalMatches)",
                            isSelected = selectedFilterTab == 0,
                            onClick = { selectedFilterTab = 0 }
                        )
                        FilterPill(
                            label = "Words (${matchingWords.size})",
                            isSelected = selectedFilterTab == 1,
                            onClick = { selectedFilterTab = 1 }
                        )
                        FilterPill(
                            label = "Grammar (${matchingGrammar.size})",
                            isSelected = selectedFilterTab == 2,
                            onClick = { selectedFilterTab = 2 }
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // 2. Results List or Suggestions
        if (query.trim().isEmpty()) {
            // Initial blank state: Suggestions and overview
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Everything Searchable (सबै खोजी गर्न सकिने)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${allWords.size} vocabulary words across ${categories.size} categories and ${allGrammar.size} grammar patterns in Korean, Nepali, and English.",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary
                    )
                }

                item {
                    Text(
                        text = "Quick Search Suggestions",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MinimalTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val sampleQueries = listOf(
                        "안녕하세요", "가족", "사과", "병원", "은/는", "이/가", "기 때문에", "식당", "तरकारी", "नमस्ते", "school"
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sampleQueries) { sample ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MinimalBorderSubtle),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { query = sample }
                            ) {
                                Text(
                                    text = sample,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else if (totalMatches == 0) {
            // No results found
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 60.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No results for \"$query\"",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Try searching by Korean word (한글), Nepali meaning (नेपाली), or English.",
                    fontSize = 13.sp,
                    color = MinimalTextSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            // Display Results
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Words Section
                if (selectedFilterTab == 0 || selectedFilterTab == 1) {
                    if (matchingWords.isNotEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "단어 / WORDS (${matchingWords.size} found)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MinimalTextSecondary,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                                )
                            }
                        }

                        items(matchingWords, key = { "word_${it.id}" }) { word ->
                            SearchWordItem(
                                word = word,
                                query = query,
                                categoryName = categoryNameMap[word.categoryId] ?: word.categoryId,
                                onSpeak = { viewModel.speakKorean(it) },
                                onToggleBookmark = { viewModel.toggleWordBookmark(word) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }
                }

                // Grammar Section
                if (selectedFilterTab == 0 || selectedFilterTab == 2) {
                    if (matchingGrammar.isNotEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "문법 / GRAMMAR (${matchingGrammar.size} found)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MinimalTextSecondary,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                                )
                            }
                        }

                        items(matchingGrammar, key = { "grammar_${it.id}" }) { grammarItem ->
                            SearchGrammarItem(
                                item = grammarItem,
                                query = query,
                                onSpeak = { viewModel.speakKorean(it) },
                                onNavigateToDetail = {
                                    viewModel.selectItemForDetail(grammarItem)
                                    onNavigateToGrammarDetail(grammarItem)
                                },
                                onToggleBookmark = { viewModel.toggleBookmark(grammarItem) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun SearchWordItem(
    word: VocabularyWord,
    query: String,
    categoryName: String,
    onSpeak: (String) -> Unit,
    onToggleBookmark: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable {
                onSpeak(word.koreanRaw)
                isExpanded = !isExpanded
            }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Category Tag + Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = categoryName,
                    fontSize = 10.sp,
                    color = MinimalTextSecondary,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(word.koreanRaw) },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Listen",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(17.dp)
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = if (word.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (word.isBookmarked) MaterialTheme.colorScheme.onSurface else MinimalTextMuted,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Korean Word with Yellow Highlighting
        HighlightedText(
            text = word.koreanRaw,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            highlightColor = SearchYellowHighlight
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Nepali Meaning with Yellow Highlighting
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "नेपाली: ",
                fontSize = 12.sp,
                color = MinimalTextSecondary,
                fontWeight = FontWeight.Medium
            )
            HighlightedText(
                text = word.nepaliMeaning,
                query = query,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurface,
                highlightColor = SearchYellowHighlight
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        // English Meaning with Yellow Highlighting
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "English: ",
                fontSize = 12.sp,
                color = MinimalTextSecondary,
                fontWeight = FontWeight.Medium
            )
            HighlightedText(
                text = word.englishMeaning,
                query = query,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurface,
                highlightColor = SearchYellowHighlight
            )
        }

        // Expanded Notes or Breakdowns if present or matched
        if (word.notes.isNotEmpty() && (isExpanded || word.notes.contains(query, ignoreCase = true))) {
            Spacer(modifier = Modifier.height(4.dp))
            HighlightedText(
                text = "ℹ️ ${word.notes}",
                query = query,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MinimalTextSecondary,
                highlightColor = SearchYellowHighlight
            )
        }
    }
}

@Composable
private fun SearchGrammarItem(
    item: GrammarItem,
    query: String,
    onSpeak: (String) -> Unit,
    onNavigateToDetail: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { isExpanded = !isExpanded }
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Tag Row: Grammar Category + Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = item.category,
                    fontSize = 10.sp,
                    color = MinimalTextSecondary,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(item.koreanWord) },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Speak",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(17.dp)
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = if (item.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (item.isBookmarked) MaterialTheme.colorScheme.onSurface else MinimalTextMuted,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Pattern Title with Yellow Highlighting
        HighlightedText(
            text = item.koreanWord,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            highlightColor = SearchYellowHighlight
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Nepali Meaning with Yellow Highlighting
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "नेपाली: ",
                fontSize = 12.sp,
                color = MinimalTextSecondary,
                fontWeight = FontWeight.Medium
            )
            HighlightedText(
                text = item.primaryNepaliMeaning,
                query = query,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurface,
                highlightColor = SearchYellowHighlight
            )
        }

        if (item.primaryEnglishMeaning.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "English: ",
                    fontSize = 12.sp,
                    color = MinimalTextSecondary,
                    fontWeight = FontWeight.Medium
                )
                HighlightedText(
                    text = item.primaryEnglishMeaning,
                    query = query,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
            }
        }

        // Expanded view showing all details and examples right on the card!
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                // Explanation
                if (item.explanation.isNotEmpty()) {
                    Text(
                        text = "व्याख्या (Explanation):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MinimalTextSecondary
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    HighlightedText(
                        text = item.explanation,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 19.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        highlightColor = SearchYellowHighlight
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Topic tag if available
                if (item.topic.isNotEmpty() && item.topic != item.category) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "📌 ${item.topic}",
                            fontSize = 11.sp,
                            color = MinimalTextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // All Example Sentences
                if (item.examples.isNotEmpty()) {
                    Text(
                        text = "उदाहरणहरू (Examples):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MinimalTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.examples.forEach { ex ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        HighlightedText(
                                            text = ex.korean,
                                            query = query,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            highlightColor = SearchYellowHighlight
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        HighlightedText(
                                            text = ex.nepali,
                                            query = query,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                            color = MinimalTextSecondary,
                                            highlightColor = SearchYellowHighlight
                                        )
                                    }

                                    IconButton(
                                        onClick = { onSpeak(ex.korean) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "Listen to example",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // When collapsed, if query matched an example, show matching example preview
        if (!isExpanded) {
            val matchingExamples = item.examples.filter { ex ->
                ex.korean.contains(query, ignoreCase = true) ||
                ex.nepali.contains(query, ignoreCase = true)
            }

            if (matchingExamples.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "Found in Example Sentence:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MinimalTextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        matchingExamples.take(1).forEach { ex ->
                            HighlightedText(
                                text = ex.korean,
                                query = query,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                highlightColor = SearchYellowHighlight
                            )
                            HighlightedText(
                                text = ex.nepali,
                                query = query,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MinimalTextSecondary,
                                highlightColor = SearchYellowHighlight
                            )
                        }
                    }
                }
            }
        }
    }
}
