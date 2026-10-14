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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.IrregularVerbsData
import com.example.model.BookWord
import com.example.model.Example
import com.example.model.GrammarItem
import com.example.model.IrregularVerbCategory
import com.example.model.IrregularVerbConjugation
import com.example.model.PhraseItem
import com.example.model.VocabularyWord
import com.example.ui.GrammarViewModel
import com.example.ui.components.HighlightedText
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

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
    var debouncedQuery by remember { mutableStateOf("") }
    var isDebouncing by remember { mutableStateOf(false) }
    var isDeepSearch by remember { mutableStateOf(false) }

    val allBookWordsState = remember { mutableStateOf<List<BookWord>>(emptyList()) }
    val allPhrasesState = remember { mutableStateOf<List<PhraseItem>>(emptyList()) }

    val focusRequester = remember { FocusRequester() }

    // Filter tab: 0 = All, 1 = Words, 2 = Grammar, 3 = Book Words, 4 = Phrases, 5 = Irregular
    var selectedFilterTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    // Preload Book Meanings and Phrases when Deep Search is triggered
    LaunchedEffect(isDeepSearch) {
        if (isDeepSearch) {
            withContext(Dispatchers.IO) {
                if (allBookWordsState.value.isEmpty()) {
                    allBookWordsState.value = viewModel.getAllUniqueBookWords()
                }
                if (allPhrasesState.value.isEmpty()) {
                    allPhrasesState.value = viewModel.getAllPhrases(includeBadWords = true)
                }
            }
        }
    }

    // 5-Second Debounce for query input per user specification
    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            debouncedQuery = ""
            isDebouncing = false
        } else if (trimmed == debouncedQuery) {
            isDebouncing = false
        } else {
            isDebouncing = true
            delay(5000L) // 5-second debounce
            debouncedQuery = trimmed
            isDebouncing = false
        }
    }

    // Category name lookup map
    val categoryNameMap = remember(categories) {
        categories.associate { it.id to "${it.koreanTitle} • ${it.nepaliTitle}" }
    }

    val effectiveQuery = debouncedQuery.lowercase()

    // Matching Words
    val matchingWords = remember(effectiveQuery, allWords) {
        if (effectiveQuery.isEmpty()) {
            emptyList()
        } else {
            allWords.filter { w ->
                w.koreanRaw.lowercase().contains(effectiveQuery) ||
                w.koreanWords.any { it.lowercase().contains(effectiveQuery) } ||
                w.nepaliMeaning.lowercase().contains(effectiveQuery) ||
                w.nepaliMeanings.any { it.lowercase().contains(effectiveQuery) } ||
                w.englishMeaning.lowercase().contains(effectiveQuery) ||
                w.englishMeanings.any { it.lowercase().contains(effectiveQuery) } ||
                w.notes.lowercase().contains(effectiveQuery) ||
                w.categoryId.lowercase().contains(effectiveQuery)
            }
        }
    }

    // Matching Grammar
    val matchingGrammar = remember(effectiveQuery, allGrammar) {
        if (effectiveQuery.isEmpty()) {
            emptyList()
        } else {
            allGrammar.filter { g ->
                g.koreanWord.lowercase().contains(effectiveQuery) ||
                g.primaryNepaliMeaning.lowercase().contains(effectiveQuery) ||
                g.meanings.any { it.nepaliMeaning.lowercase().contains(effectiveQuery) } ||
                g.primaryEnglishMeaning.lowercase().contains(effectiveQuery) ||
                g.meanings.any { it.englishMeaning.lowercase().contains(effectiveQuery) } ||
                g.explanation.lowercase().contains(effectiveQuery) ||
                g.category.lowercase().contains(effectiveQuery) ||
                g.examples.any { ex ->
                    ex.korean.lowercase().contains(effectiveQuery) ||
                    ex.nepali.lowercase().contains(effectiveQuery)
                }
            }
        }
    }

    // Matching Book Words (from words/new.json single file)
    val matchingBookWords = remember(effectiveQuery, allBookWordsState.value, isDeepSearch) {
        if (!isDeepSearch || effectiveQuery.isEmpty()) {
            emptyList()
        } else {
            allBookWordsState.value.filter { bw ->
                bw.korean.lowercase().contains(effectiveQuery) ||
                bw.english.lowercase().contains(effectiveQuery) ||
                bw.nepali.lowercase().contains(effectiveQuery)
            }
        }
    }

    // Matching Phrases (from all phrases json files)
    val matchingPhrases = remember(effectiveQuery, allPhrasesState.value, isDeepSearch) {
        if (!isDeepSearch || effectiveQuery.isEmpty()) {
            emptyList()
        } else {
            allPhrasesState.value.filter { p ->
                p.korean.lowercase().contains(effectiveQuery) ||
                p.english.lowercase().contains(effectiveQuery)
            }
        }
    }

    // Matching Irregular Verbs
    val irregularCategories = remember { IrregularVerbsData.CATEGORIES }
    val matchingIrregularVerbs = remember(effectiveQuery, isDeepSearch) {
        if (!isDeepSearch || effectiveQuery.isEmpty()) {
            emptyList()
        } else {
            val list = mutableListOf<Pair<IrregularVerbCategory, IrregularVerbConjugation>>()
            for (cat in irregularCategories) {
                for (v in cat.verbs) {
                    if (v.base.lowercase().contains(effectiveQuery) ||
                        v.meaning.lowercase().contains(effectiveQuery) ||
                        v.informal.lowercase().contains(effectiveQuery) ||
                        v.formal.lowercase().contains(effectiveQuery) ||
                        v.past.lowercase().contains(effectiveQuery)
                    ) {
                        list.add(cat to v)
                    }
                }
            }
            list
        }
    }

    val totalMatches = matchingWords.size + matchingGrammar.size + matchingBookWords.size + matchingPhrases.size + matchingIrregularVerbs.size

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
                                text = if (isDeepSearch) "Deep searching everything..." else "Search all words & grammar...",
                                fontSize = 13.5.sp,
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isDebouncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                if (query.isNotEmpty()) {
                                    IconButton(onClick = {
                                        query = ""
                                        debouncedQuery = ""
                                        isDebouncing = false
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Clear search",
                                            tint = MinimalTextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                debouncedQuery = query.trim()
                                isDebouncing = false
                            }
                        ),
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

                    Spacer(modifier = Modifier.width(8.dp))

                    // Deep Search Button
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDeepSearch) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (isDeepSearch) MaterialTheme.colorScheme.primary else MinimalBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                isDeepSearch = !isDeepSearch
                                debouncedQuery = query.trim()
                                isDebouncing = false
                            }
                            .height(50.dp)
                            .testTag("deep_search_toggle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.TravelExplore,
                                contentDescription = "Deep Search",
                                tint = if (isDeepSearch) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isDeepSearch) "Deep On" else "Deep",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDeepSearch) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Debounce status hint when typing
                if (isDebouncing) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "⏳ Searching in 5s... Press Enter or tap Deep for instant results",
                        fontSize = 11.sp,
                        color = MinimalTextSecondary,
                        modifier = Modifier.padding(start = 48.dp)
                    )
                }

                // Filter chips if query is not empty
                if (debouncedQuery.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 48.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterPill(
                                label = "All ($totalMatches)",
                                isSelected = selectedFilterTab == 0,
                                onClick = { selectedFilterTab = 0 }
                            )
                        }
                        item {
                            FilterPill(
                                label = "Words (${matchingWords.size})",
                                isSelected = selectedFilterTab == 1,
                                onClick = { selectedFilterTab = 1 }
                            )
                        }
                        item {
                            FilterPill(
                                label = "Grammar (${matchingGrammar.size})",
                                isSelected = selectedFilterTab == 2,
                                onClick = { selectedFilterTab = 2 }
                            )
                        }
                        if (isDeepSearch) {
                            item {
                                FilterPill(
                                    label = "Book Meanings (${matchingBookWords.size})",
                                    isSelected = selectedFilterTab == 3,
                                    onClick = { selectedFilterTab = 3 }
                                )
                            }
                            item {
                                FilterPill(
                                    label = "Phrases (${matchingPhrases.size})",
                                    isSelected = selectedFilterTab == 4,
                                    onClick = { selectedFilterTab = 4 }
                                )
                            }
                            item {
                                FilterPill(
                                    label = "Irregular (${matchingIrregularVerbs.size})",
                                    isSelected = selectedFilterTab == 5,
                                    onClick = { selectedFilterTab = 5 }
                                )
                            }
                        } else {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            isDeepSearch = true
                                            debouncedQuery = query.trim()
                                            isDebouncing = false
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "⚡ + Deep Search",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // 2. Results List or Suggestions
        if (debouncedQuery.isEmpty()) {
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
                        text = if (isDeepSearch)
                            "Deep Search Active: Searching through ${allWords.size} vocabulary words, ${allGrammar.size} grammar patterns, ~6,000 EPS-TOPIK Book Words (from words/new.json), and all 57 Phrase categories!"
                        else
                            "${allWords.size} vocabulary words across ${categories.size} categories and ${allGrammar.size} grammar patterns in Korean, Nepali, and English. (Tap 'Deep' for full book & phrases search)",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary
                    )
                }

                // Deep search callout banner if not enabled
                if (!isDeepSearch) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isDeepSearch = true
                                    debouncedQuery = query.trim()
                                    isDebouncing = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, MinimalBorderSubtle)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TravelExplore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Enable Deep Search (गहिरो खोज)",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Search through all 60 Chapters of EPS-TOPIK Book words and 57 Phrase categories in one single click.",
                                        fontSize = 11.5.sp,
                                        color = MinimalTextSecondary
                                    )
                                }
                            }
                        }
                    }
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
                                    .clickable {
                                        query = sample
                                        debouncedQuery = sample
                                        isDebouncing = false
                                    }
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
                    text = "No results for \"$debouncedQuery\"",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (!isDeepSearch)
                        "Try searching by Korean word (한글), Nepali (नेपाली), or tap Deep Search below to search all 60 book chapters and phrases."
                    else
                        "No matches found even in Deep Search. Check spelling or try a shorter keyword.",
                    fontSize = 13.sp,
                    color = MinimalTextSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                if (!isDeepSearch) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                isDeepSearch = true
                                debouncedQuery = query.trim()
                                isDebouncing = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.TravelExplore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Run Deep Search Everywhere",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        } else {
            // Display Results
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // 1. Words Section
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
                                query = debouncedQuery,
                                categoryName = categoryNameMap[word.categoryId] ?: word.categoryId,
                                onSpeak = { viewModel.speakKorean(it) },
                                onToggleBookmark = { viewModel.toggleWordBookmark(word) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }
                }

                // 2. Grammar Section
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
                                query = debouncedQuery,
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

                // 3. Book Words Section (Deep Search - words/new.json)
                if (isDeepSearch && (selectedFilterTab == 0 || selectedFilterTab == 3)) {
                    if (matchingBookWords.isNotEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "교재 단어 / BOOK MEANINGS (${matchingBookWords.size} found)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                                )
                            }
                        }

                        items(matchingBookWords, key = { "book_word_${it.id}_${it.korean}" }) { bw ->
                            SearchBookWordItem(
                                word = bw,
                                query = debouncedQuery,
                                onSpeak = { viewModel.speakKorean(it) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }
                }

                // 4. Phrases Section (Deep Search - phrases/*.json)
                if (isDeepSearch && (selectedFilterTab == 0 || selectedFilterTab == 4)) {
                    if (matchingPhrases.isNotEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "회화 및 문형 / PHRASES (${matchingPhrases.size} found)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                                )
                            }
                        }

                        items(matchingPhrases, key = { "phrase_${it.id}_${it.korean}" }) { phrase ->
                            SearchPhraseItem(
                                phrase = phrase,
                                query = debouncedQuery,
                                onSpeak = { viewModel.speakKorean(it) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }
                }

                // 5. Irregular Verbs Section (Deep Search)
                if (isDeepSearch && (selectedFilterTab == 0 || selectedFilterTab == 5)) {
                    if (matchingIrregularVerbs.isNotEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "불규칙 동사 / IRREGULAR VERBS (${matchingIrregularVerbs.size} found)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                                )
                            }
                        }

                        items(matchingIrregularVerbs, key = { "irreg_${it.first.id}_${it.second.baseVerb}" }) { (type, v) ->
                            SearchIrregularItem(
                                type = type,
                                verb = v,
                                query = debouncedQuery,
                                onSpeak = { viewModel.speakKorean(it) }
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
                        contentDescription = "Save",
                        tint = if (word.isBookmarked) MaterialTheme.colorScheme.primary else MinimalTextSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Korean Word
        HighlightedText(
            text = word.koreanRaw,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            highlightColor = SearchYellowHighlight
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Meanings Preview
        HighlightedText(
            text = "नेपाली: ${word.nepaliMeaning}",
            query = query,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            highlightColor = SearchYellowHighlight
        )

        Spacer(modifier = Modifier.height(2.dp))

        HighlightedText(
            text = "English: ${word.englishMeaning}",
            query = query,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = MinimalTextSecondary,
            highlightColor = SearchYellowHighlight
        )

        // Expanded detail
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
                if (word.notes.isNotEmpty()) {
                    Text(
                        text = "Note: ${word.notes}",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchBookWordItem(
    word: BookWord,
    query: String,
    onSpeak: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onSpeak(word.korean) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            ) {
                Text(
                    text = "📖 교재 단어 (Book Meaning #${word.id})",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            IconButton(
                onClick = { onSpeak(word.korean) },
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Listen",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        HighlightedText(
            text = word.korean,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            highlightColor = SearchYellowHighlight
        )

        Spacer(modifier = Modifier.height(4.dp))

        HighlightedText(
            text = "नेपाली: ${word.nepali}",
            query = query,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            highlightColor = SearchYellowHighlight
        )

        Spacer(modifier = Modifier.height(2.dp))

        HighlightedText(
            text = "English: ${word.english}",
            query = query,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = MinimalTextSecondary,
            highlightColor = SearchYellowHighlight
        )
    }
}

@Composable
private fun SearchPhraseItem(
    phrase: PhraseItem,
    query: String,
    onSpeak: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onSpeak(phrase.korean) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
            ) {
                Text(
                    text = "💬 회화 / 문형 (Phrase #${phrase.id})",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            IconButton(
                onClick = { onSpeak(phrase.korean) },
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Listen",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        HighlightedText(
            text = phrase.korean,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            highlightColor = SearchYellowHighlight
        )

        Spacer(modifier = Modifier.height(3.dp))

        HighlightedText(
            text = phrase.english,
            query = query,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            color = MinimalTextSecondary,
            highlightColor = SearchYellowHighlight
        )
    }
}

@Composable
private fun SearchIrregularItem(
    type: IrregularType,
    verb: IrregularVerbItem,
    query: String,
    onSpeak: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onSpeak(verb.baseVerb) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
            ) {
                Text(
                    text = "⚡ 불규칙 동사 (${type.nameKo})",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            IconButton(
                onClick = { onSpeak(verb.baseVerb) },
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Listen",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        HighlightedText(
            text = "${verb.baseVerb} ➔ ${verb.presentForm} / ${verb.pastForm}",
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            highlightColor = SearchYellowHighlight
        )

        Spacer(modifier = Modifier.height(3.dp))

        HighlightedText(
            text = "नेपाली: ${verb.meaningNepali} • English: ${verb.meaningEnglish}",
            query = query,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            highlightColor = SearchYellowHighlight
        )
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
            .clickable { onNavigateToDetail() }
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Top Meta Row: Category Badge + Actions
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
                    text = "${item.category} • ${item.topic}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = MinimalTextSecondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(item.koreanWord) },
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
                        imageVector = if (item.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (item.isBookmarked) MaterialTheme.colorScheme.primary else MinimalTextSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                }

                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = MinimalTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Detail",
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Main Korean Grammar Pattern
        HighlightedText(
            text = item.koreanWord,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            highlightColor = SearchYellowHighlight
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Primary Nepali Definition
        HighlightedText(
            text = item.primaryNepaliMeaning,
            query = query,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            highlightColor = SearchYellowHighlight
        )

        if (item.primaryEnglishMeaning.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            HighlightedText(
                text = item.primaryEnglishMeaning,
                query = query,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MinimalTextSecondary,
                highlightColor = SearchYellowHighlight
            )
        }

        // Expanded Section with details & examples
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
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "विवरण (Explanation):",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MinimalTextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            HighlightedText(
                                text = item.explanation,
                                query = query,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                highlightColor = SearchYellowHighlight
                            )
                        }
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
