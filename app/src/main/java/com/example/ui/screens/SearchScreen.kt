package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchResults
import com.example.data.InstantSearchSnapshot
import com.example.data.SearchIntelligence
import com.example.model.GrammarItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.LiveInstantSearchContent
import com.example.ui.components.SearchAntonymCard
import com.example.ui.components.SearchBasicMeaningCard
import com.example.ui.components.SearchBatchimCard
import com.example.ui.components.SearchBookPdfCard
import com.example.ui.components.SearchBookWordCard
import com.example.ui.components.SearchCounterCard
import com.example.ui.components.SearchDiscoveryContent
import com.example.ui.components.SearchEverydayWordCard
import com.example.ui.components.SearchExtendedVerbCard
import com.example.ui.components.SearchFilterPill
import com.example.ui.components.SearchGrammarCard
import com.example.ui.components.SearchHangulCard
import com.example.ui.components.SearchHomonymCard
import com.example.ui.components.SearchIrregularCard
import com.example.ui.components.SearchMultiMeaningCard
import com.example.ui.components.SearchPhraseCard
import com.example.ui.components.SearchSectionHeader
import com.example.ui.components.SearchSynonymCard
import com.example.ui.components.SearchWordCard
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private enum class DeepFilterTab(val label: String) {
    ALL("All"),
    VOCAB("Words"),
    GRAMMAR("Grammar"),
    BOOK_WORDS("Book Meanings"),
    BOOK_PDFS("Book PDFs"),
    PHRASES("Phrases"),
    IRREGULAR("Irregular Verbs"),
    COUNTERS("Counters"),
    BATCHIM("Batchim"),
    EVERYDAY("Everyday"),
    ANTONYMS("Antonyms"),
    SYNONYMS("Synonyms"),
    HOMONYMS("Homonyms"),
    MULTI_MEANINGS("Multi-Meaning"),
    EXT_VERBS("Ext. Verbs"),
    BASIC("Basic Meanings"),
    HANGUL("Hangul")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    viewModel: GrammarViewModel,
    onNavigateToGrammarDetail: (GrammarItem) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToChapterMeanings: (Int) -> Unit = {},
    onNavigateToPdfViewer: (Int) -> Unit = {},
    onNavigateToIrregularDetail: (String) -> Unit = {},
    onNavigateToBatchimDetail: (String) -> Unit = {},
    onNavigateToBasicMeaningDetail: (String) -> Unit = {},
    onNavigateToCounters: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val allWords by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val allGrammar by viewModel.allItems.collectAsStateWithLifecycle()
    val everydayWords by viewModel.everydayWordsList.collectAsStateWithLifecycle()
    val antonyms by viewModel.antonymsList.collectAsStateWithLifecycle()
    val synonyms by viewModel.synonymsList.collectAsStateWithLifecycle()
    val homonyms by viewModel.homonymsList.collectAsStateWithLifecycle()
    val multiMeanings by viewModel.multiMeaningsList.collectAsStateWithLifecycle()
    val extendedVerbs by viewModel.verbsList.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val categories = viewModel.vocabularyCategories

    val savedWords = remember(allWords) { allWords.filter { it.isBookmarked } }
    val savedGrammar = remember(allGrammar) { allGrammar.filter { it.isBookmarked } }

    var suggestionSeed by remember { mutableIntStateOf((System.currentTimeMillis() / 60000L).toInt()) }
    val dynamicSuggestions = remember(
        allWords,
        allGrammar,
        everydayWords,
        extendedVerbs,
        recentSearches,
        suggestionSeed
    ) {
        SearchIntelligence.buildDynamicSuggestions(
            allVocabulary = allWords,
            allGrammar = allGrammar,
            everydayWords = everydayWords,
            extendedVerbs = extendedVerbs,
            recentSearches = recentSearches,
            seed = suggestionSeed,
            limit = 12
        )
    }

    var query by remember { mutableStateOf("") }
    var committedQuery by remember { mutableStateOf("") }
    var isWaitingDebounce by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    var progressMessage by remember { mutableStateOf("Preparing deep research...") }
    var results by remember { mutableStateOf(DeepSearchResults()) }
    var instantSnapshot by remember { mutableStateOf(InstantSearchSnapshot()) }
    var selectedTab by remember { mutableStateOf(DeepFilterTab.ALL) }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    // Immediate algorithmic live matching while user types (no waiting 3 seconds!)
    LaunchedEffect(
        query,
        allWords,
        allGrammar,
        everydayWords,
        antonyms,
        synonyms,
        extendedVerbs,
        recentSearches
    ) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            instantSnapshot = InstantSearchSnapshot()
        } else {
            instantSnapshot = withContext(Dispatchers.Default) {
                SearchIntelligence.computeInstantMatches(
                    rawQuery = trimmed,
                    allVocabulary = allWords,
                    allGrammar = allGrammar,
                    everydayWords = everydayWords,
                    antonyms = antonyms,
                    synonyms = synonyms,
                    extendedVerbs = extendedVerbs,
                    recentSearches = recentSearches
                )
            }
        }
    }

    // 3-Second Debounce for full multi-file JSON & PDF Deep Research
    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            committedQuery = ""
            isWaitingDebounce = false
            isSearching = false
            results = DeepSearchResults()
            selectedTab = DeepFilterTab.ALL
        } else if (trimmed == committedQuery) {
            isWaitingDebounce = false
        } else {
            isWaitingDebounce = true
            delay(3000L)
            committedQuery = trimmed
            isWaitingDebounce = false
        }
    }

    // Execute full Deep Research across every JSON file, PDF, dataset & catalog when committedQuery changes
    LaunchedEffect(committedQuery, allWords.size, allGrammar.size) {
        if (committedQuery.isBlank()) {
            isSearching = false
            results = DeepSearchResults()
            return@LaunchedEffect
        }
        viewModel.recordSearchQuery(committedQuery)
        isSearching = true
        progressMessage = "Starting deep research across every JSON & PDF..."
        val searchOutput = DeepSearchEngine.search(
            context = context,
            rawQuery = committedQuery,
            allVocabulary = allWords,
            allGrammar = allGrammar,
            everydayWordsInput = everydayWords,
            antonymsInput = antonyms,
            synonymsInput = synonyms,
            homonymsInput = homonyms,
            multiMeaningsInput = multiMeanings,
            extendedVerbsInput = extendedVerbs,
            onProgress = { stage -> progressMessage = stage }
        )
        results = searchOutput
        isSearching = false
    }

    fun commitQueryImmediately(target: String, hideIme: Boolean = true) {
        val trimmed = target.trim()
        if (trimmed.isNotEmpty()) {
            query = trimmed
            isWaitingDebounce = false
            committedQuery = trimmed
            if (hideIme) keyboardController?.hide()
        }
    }

    val categoryNameMap = remember(categories) {
        categories.associate { it.id to "${it.koreanTitle} • ${it.nepaliTitle}" }
    }

    val availableTabs = remember(results) {
        buildList {
            add(DeepFilterTab.ALL to results.totalCount)
            if (results.vocabularyWords.isNotEmpty()) add(DeepFilterTab.VOCAB to results.vocabularyWords.size)
            if (results.grammarItems.isNotEmpty()) add(DeepFilterTab.GRAMMAR to results.grammarItems.size)
            if (results.bookWords.isNotEmpty()) add(DeepFilterTab.BOOK_WORDS to results.bookWords.size)
            if (results.bookPdfs.isNotEmpty()) add(DeepFilterTab.BOOK_PDFS to results.bookPdfs.size)
            if (results.phrases.isNotEmpty()) add(DeepFilterTab.PHRASES to results.phrases.size)
            if (results.irregularVerbs.isNotEmpty()) add(DeepFilterTab.IRREGULAR to results.irregularVerbs.size)
            if (results.counters.isNotEmpty()) add(DeepFilterTab.COUNTERS to results.counters.size)
            if (results.batchim.isNotEmpty()) add(DeepFilterTab.BATCHIM to results.batchim.size)
            if (results.everydayWords.isNotEmpty()) add(DeepFilterTab.EVERYDAY to results.everydayWords.size)
            if (results.antonyms.isNotEmpty()) add(DeepFilterTab.ANTONYMS to results.antonyms.size)
            if (results.synonyms.isNotEmpty()) add(DeepFilterTab.SYNONYMS to results.synonyms.size)
            if (results.homonyms.isNotEmpty()) add(DeepFilterTab.HOMONYMS to results.homonyms.size)
            if (results.multiMeanings.isNotEmpty()) add(DeepFilterTab.MULTI_MEANINGS to results.multiMeanings.size)
            if (results.extendedVerbs.isNotEmpty()) add(DeepFilterTab.EXT_VERBS to results.extendedVerbs.size)
            if (results.basicMeanings.isNotEmpty()) add(DeepFilterTab.BASIC to results.basicMeanings.size)
            if (results.hangul.isNotEmpty()) add(DeepFilterTab.HANGUL to results.hangul.size)
        }
    }

    LaunchedEffect(availableTabs) {
        if (availableTabs.none { it.first == selectedTab }) {
            selectedTab = DeepFilterTab.ALL
        }
    }

    val effectiveQuery = results.query
    val isLoading = isWaitingDebounce || isSearching
    val trimmedQuery = query.trim()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top Header + Single Global Search Input
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("search_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            text = "Search Korean, 초성 (ㄱㅅ), Nepali, English...",
                            fontSize = 13.5.sp,
                            color = MinimalTextMuted,
                            maxLines = 1
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .padding(end = 2.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        query = ""
                                        committedQuery = ""
                                        isWaitingDebounce = false
                                        isSearching = false
                                        results = DeepSearchResults()
                                        instantSnapshot = InstantSearchSnapshot()
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("search_clear_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        tint = MinimalTextMuted
                                    )
                                }
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            commitQueryImmediately(query, hideIme = true)
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MinimalBorder,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .testTag("global_search_input")
                )
            }

            // Live Search Intelligence Status Strip (visible whenever user has typed text)
            if (trimmedQuery.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (instantSnapshot.detectedScript.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = instantSnapshot.detectedScript,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = when {
                                isSearching -> progressMessage
                                isWaitingDebounce -> {
                                    val instantCount = instantSnapshot.topMatches.size
                                    val savedCount = instantSnapshot.savedMatches.size
                                    "$instantCount instant ($savedCount saved) • full scan in 3s"
                                }
                                effectiveQuery.equals(trimmedQuery, ignoreCase = true) -> {
                                    "${results.totalCount} deep matches across ${results.scannedSourcesCount} sources"
                                }
                                else -> "${instantSnapshot.topMatches.size} instant hits"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = if (isLoading) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isLoading) MaterialTheme.colorScheme.onSurface else MinimalTextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle)

        // Loader Banner while waiting 3s debounce OR deep-searching PDFs & JSONs
        if (isLoading && trimmedQuery.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ),
                border = BorderStroke(1.dp, MinimalBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("deep_search_loader_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isSearching) "Deep Research in Progress…" else "Instant preview ready • Full scan in 3s",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isSearching) progressMessage else "Scanning PDFs, 60 books & 56 phrase JSONs soon",
                                    fontSize = 11.sp,
                                    color = MinimalTextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                        if (isWaitingDebounce && !isSearching) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { commitQueryImmediately(query, hideIme = false) }
                                    .testTag("scan_now_button")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Scan Now",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Wrapped Result Filter Pills (zero horizontal clipping!) shown once Deep Search results arrive
        val deepResultsReadyForCurrentQuery =
            effectiveQuery.isNotEmpty() &&
                effectiveQuery.equals(trimmedQuery, ignoreCase = true) &&
                !isSearching &&
                results.totalCount > 0

        if (deepResultsReadyForCurrentQuery) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableTabs.forEach { (tab, count) ->
                    SearchFilterPill(
                        label = "${tab.label} ($count)",
                        isSelected = selectedTab == tab,
                        onClick = { selectedTab = tab }
                    )
                }
            }
            HorizontalDivider(color = MinimalBorderSubtle)
        }

        // Main Content Body
        when {
            trimmedQuery.isEmpty() -> {
                SearchDiscoveryContent(
                    recentSearches = recentSearches,
                    savedGrammar = savedGrammar,
                    savedWords = savedWords,
                    dynamicSuggestions = dynamicSuggestions,
                    totalVocabularyCount = allWords.size,
                    totalGrammarCount = allGrammar.size,
                    onQuickSelect = { suggestion ->
                        commitQueryImmediately(suggestion, hideIme = true)
                    },
                    onRemoveRecent = { viewModel.removeRecentSearch(it) },
                    onClearRecent = { viewModel.clearRecentSearches() },
                    onShuffleSuggestions = { suggestionSeed += 1 },
                    onSpeak = { viewModel.speakKorean(it) },
                    onOpenGrammarDetail = { item ->
                        viewModel.recordSearchQuery(item.koreanWord)
                        viewModel.selectItemForDetail(item)
                        onNavigateToGrammarDetail(item)
                    },
                    onToggleGrammarBookmark = { viewModel.toggleBookmark(it) },
                    onToggleWordBookmark = { viewModel.toggleWordBookmark(it) }
                )
            }

            // Show live instant algorithmic matches immediately while typing / waiting 3s / scanning
            !deepResultsReadyForCurrentQuery && (isLoading || !effectiveQuery.equals(trimmedQuery, ignoreCase = true)) -> {
                LiveInstantSearchContent(
                    snapshot = instantSnapshot,
                    onSelectQuery = { selected ->
                        commitQueryImmediately(selected, hideIme = true)
                    },
                    onSpeak = { viewModel.speakKorean(it) },
                    onOpenGrammarDetail = { item ->
                        viewModel.recordSearchQuery(trimmedQuery)
                        viewModel.selectItemForDetail(item)
                        onNavigateToGrammarDetail(item)
                    }
                )
            }

            effectiveQuery.isNotEmpty() && !isLoading && results.totalCount == 0 -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MinimalTextMuted,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No matches for \"$effectiveQuery\"",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Searched ${results.scannedSourcesCount} datasets (all words, 60 books, downloaded PDFs, grammar, 56 phrase JSONs, irregular verbs, counters, batchim, basic meanings & Hangul).",
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center,
                            color = MinimalTextSecondary
                        )
                    }
                }
            }

            effectiveQuery.isNotEmpty() -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    fun showSection(tab: DeepFilterTab): Boolean =
                        selectedTab == DeepFilterTab.ALL || selectedTab == tab

                    if (showSection(DeepFilterTab.VOCAB) && results.vocabularyWords.isNotEmpty()) {
                        item(key = "hdr_vocab") {
                            SearchSectionHeader("📚 Vocabulary Words (शब्दार्थ)", results.vocabularyWords.size)
                        }
                        items(results.vocabularyWords, key = { "voc_${it.id}" }) { word ->
                            SearchWordCard(
                                word = word,
                                query = effectiveQuery,
                                categoryName = categoryNameMap[word.categoryId] ?: word.categoryId,
                                onSpeak = { viewModel.speakKorean(it) },
                                onToggleBookmark = { viewModel.toggleWordBookmark(word) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.GRAMMAR) && results.grammarItems.isNotEmpty()) {
                        item(key = "hdr_grammar") {
                            SearchSectionHeader("📐 Grammar Patterns (व्याकरण)", results.grammarItems.size)
                        }
                        items(results.grammarItems, key = { "grm_${it.id}" }) { item ->
                            SearchGrammarCard(
                                item = item,
                                query = effectiveQuery,
                                onSpeak = { viewModel.speakKorean(it) },
                                onNavigateToDetail = {
                                    viewModel.selectItemForDetail(item)
                                    onNavigateToGrammarDetail(item)
                                },
                                onToggleBookmark = { viewModel.toggleBookmark(item) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.BOOK_WORDS) && results.bookWords.isNotEmpty()) {
                        item(key = "hdr_book_words") {
                            SearchSectionHeader("📖 Book Meanings (1–60 Chapters & Master List)", results.bookWords.size)
                        }
                        items(
                            results.bookWords,
                            key = { "bw_${it.chapterNumber ?: 0}_${it.word.id}_${it.word.korean}_${it.word.english}" }
                        ) { hit ->
                            SearchBookWordCard(
                                hit = hit,
                                query = effectiveQuery,
                                onSpeak = { viewModel.speakKorean(it) },
                                onOpenChapter = onNavigateToChapterMeanings
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.BOOK_PDFS) && results.bookPdfs.isNotEmpty()) {
                        item(key = "hdr_book_pdfs") {
                            SearchSectionHeader("📄 Book PDFs & Chapter Content", results.bookPdfs.size)
                        }
                        items(
                            results.bookPdfs,
                            key = { "pdf_${it.chapter.chapterNumber}_${it.pageNumber ?: 0}" }
                        ) { hit ->
                            SearchBookPdfCard(
                                hit = hit,
                                query = effectiveQuery,
                                onOpenPdf = onNavigateToPdfViewer,
                                onOpenChapterMeanings = onNavigateToChapterMeanings
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.PHRASES) && results.phrases.isNotEmpty()) {
                        item(key = "hdr_phrases") {
                            SearchSectionHeader("💬 Everyday Phrases (दैनिक संवाद)", results.phrases.size)
                        }
                        items(
                            results.phrases,
                            key = { "phr_${it.categoryFilename}_${it.phrase.id}" }
                        ) { hit ->
                            SearchPhraseCard(
                                hit = hit,
                                query = effectiveQuery,
                                onSpeak = { viewModel.speakKorean(it) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.IRREGULAR) && results.irregularVerbs.isNotEmpty()) {
                        item(key = "hdr_irregular") {
                            SearchSectionHeader("⚡ Irregular Verbs & Rules (불규칙 동사)", results.irregularVerbs.size)
                        }
                        items(
                            results.irregularVerbs.indices.toList(),
                            key = { "irr_$it" }
                        ) { idx ->
                            SearchIrregularCard(
                                hit = results.irregularVerbs[idx],
                                query = effectiveQuery,
                                onSpeak = { viewModel.speakKorean(it) },
                                onOpenDetail = onNavigateToIrregularDetail
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.COUNTERS) && results.counters.isNotEmpty()) {
                        item(key = "hdr_counters") {
                            SearchSectionHeader("🔢 Korean Counters (단위 명사)", results.counters.size)
                        }
                        items(
                            results.counters.indices.toList(),
                            key = { "cnt_$it" }
                        ) { idx ->
                            SearchCounterCard(
                                hit = results.counters[idx],
                                query = effectiveQuery,
                                onSpeak = { viewModel.speakKorean(it) },
                                onOpenCounters = onNavigateToCounters
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.BATCHIM) && results.batchim.isNotEmpty()) {
                        item(key = "hdr_batchim") {
                            SearchSectionHeader("🔤 Batchim Rules & Words (받침)", results.batchim.size)
                        }
                        items(
                            results.batchim.indices.toList(),
                            key = { "bat_$it" }
                        ) { idx ->
                            SearchBatchimCard(
                                hit = results.batchim[idx],
                                query = effectiveQuery,
                                onSpeak = { viewModel.speakKorean(it) },
                                onOpenRule = onNavigateToBatchimDetail
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.EVERYDAY) && results.everydayWords.isNotEmpty()) {
                        item(key = "hdr_everyday") {
                            SearchSectionHeader("⭐ Everyday Words (दैनिक शब्द)", results.everydayWords.size)
                        }
                        items(results.everydayWords, key = { "ev_${it.id}_${it.korean}" }) { w ->
                            SearchEverydayWordCard(
                                word = w,
                                query = effectiveQuery,
                                onSpeak = { viewModel.speakKorean(it) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.ANTONYMS) && results.antonyms.isNotEmpty()) {
                        item(key = "hdr_antonyms") {
                            SearchSectionHeader("↔ Antonyms (반대말)", results.antonyms.size)
                        }
                        items(results.antonyms, key = { "ant_${it.id}_${it.firstWord}" }) { pair ->
                            SearchAntonymCard(pair = pair, query = effectiveQuery, onSpeak = { viewModel.speakKorean(it) })
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.SYNONYMS) && results.synonyms.isNotEmpty()) {
                        item(key = "hdr_synonyms") {
                            SearchSectionHeader("≈ Synonyms (동의어)", results.synonyms.size)
                        }
                        items(results.synonyms, key = { "syn_${it.id}_${it.english}" }) { group ->
                            SearchSynonymCard(group = group, query = effectiveQuery, onSpeak = { viewModel.speakKorean(it) })
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.HOMONYMS) && results.homonyms.isNotEmpty()) {
                        item(key = "hdr_homonyms") {
                            SearchSectionHeader("🔊 Homonyms (동음이의어)", results.homonyms.size)
                        }
                        items(
                            results.homonyms.indices.toList(),
                            key = { "hom_$it" }
                        ) { idx ->
                            SearchHomonymCard(
                                group = results.homonyms[idx],
                                query = effectiveQuery,
                                onSpeak = { viewModel.speakKorean(it) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.MULTI_MEANINGS) && results.multiMeanings.isNotEmpty()) {
                        item(key = "hdr_multi") {
                            SearchSectionHeader("🎯 Multiple Meanings (다의어)", results.multiMeanings.size)
                        }
                        items(
                            results.multiMeanings.indices.toList(),
                            key = { "mul_$it" }
                        ) { idx ->
                            SearchMultiMeaningCard(
                                item = results.multiMeanings[idx],
                                query = effectiveQuery,
                                onSpeak = { viewModel.speakKorean(it) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.EXT_VERBS) && results.extendedVerbs.isNotEmpty()) {
                        item(key = "hdr_ext_verbs") {
                            SearchSectionHeader("🏃 Verb Catalog (동사)", results.extendedVerbs.size)
                        }
                        items(
                            results.extendedVerbs.indices.toList(),
                            key = { "evb_$it" }
                        ) { idx ->
                            SearchExtendedVerbCard(
                                verb = results.extendedVerbs[idx],
                                query = effectiveQuery,
                                onSpeak = { viewModel.speakKorean(it) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.BASIC) && results.basicMeanings.isNotEmpty()) {
                        item(key = "hdr_basic") {
                            SearchSectionHeader("📅 Days, Numbers, Months & Time", results.basicMeanings.size)
                        }
                        items(
                            results.basicMeanings.indices.toList(),
                            key = { "bas_$it" }
                        ) { idx ->
                            SearchBasicMeaningCard(
                                hit = results.basicMeanings[idx],
                                query = effectiveQuery,
                                onSpeak = { viewModel.speakKorean(it) },
                                onOpenDetail = onNavigateToBasicMeaningDetail
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }

                    if (showSection(DeepFilterTab.HANGUL) && results.hangul.isNotEmpty()) {
                        item(key = "hdr_hangul") {
                            SearchSectionHeader("🔤 Hangul Alphabets & Syllables (한글)", results.hangul.size)
                        }
                        items(
                            results.hangul.indices.toList(),
                            key = { "hng_$it" }
                        ) { idx ->
                            SearchHangulCard(
                                hit = results.hangul[idx],
                                query = effectiveQuery,
                                onSpeak = { viewModel.speakKorean(it) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle)
                        }
                    }
                }
            }
        }
    }
}
