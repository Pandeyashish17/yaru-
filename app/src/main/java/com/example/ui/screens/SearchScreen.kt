package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppSearchAction
import com.example.data.AppSectionSearchCatalog
import com.example.data.AppSectionSearchEntry
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchResults
import com.example.data.LiterateDictEntry
import com.example.data.LiterateDictionaryRepository
import com.example.data.SearchIntelligence
import com.example.data.SearchPreparationCoordinator
import com.example.data.SearchSortMode
import com.example.data.SearchUsageStore
import com.example.data.StudyProgressStore
import com.example.data.UnifiedSearchResult
import androidx.compose.foundation.clickable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.automirrored.rounded.Sort
import com.example.model.GrammarItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.LongPressSaveTip
import com.example.ui.components.ThreeDotWaveLoader
import com.example.ui.components.SearchAppSectionCard
import com.example.ui.components.StudyRemindersDialog
import com.example.ui.components.ThemePickerSheet
import com.example.ui.theme.AppThemes
import com.example.util.StudyReminderScheduler
import com.example.ui.components.SearchAddressTermsChapterCard
import com.example.ui.components.SearchAntonymCard
import com.example.ui.components.SearchAuxiliaryVerbsChapterCard
import com.example.ui.components.SearchBasicMeaningCard
import com.example.ui.components.SearchBatchimCard
import com.example.ui.components.SearchBookPdfCard
import com.example.ui.components.SearchBookWordCard
import com.example.ui.components.SearchConfusingGrammarCard
import com.example.ui.components.SearchConversationCard
import com.example.ui.components.SearchCounterCard
import com.example.ui.components.SearchCultureInfoCard
import com.example.ui.components.SearchDemonstrativeCard
import com.example.ui.components.SearchDialogueCard
import com.example.ui.components.SearchDictionaryCard
import com.example.ui.components.SearchDiscoveryContent
import com.example.ui.components.SearchEarTrainingCard
import com.example.ui.components.SearchEmptyResultsView
import com.example.ui.components.SearchEverydayWordCard
import com.example.ui.components.SearchExtendedVerbCard
import com.example.ui.components.SearchFilterPill
import com.example.ui.components.SearchGrammarCard
import com.example.ui.components.SearchGrammarQuizCard
import com.example.ui.components.SearchHangulCard
import com.example.ui.components.SearchHanjaRootCard
import com.example.ui.components.SearchHelplineCard
import com.example.ui.components.SearchHomonymCard
import com.example.ui.components.SearchHonorificChapterCard
import com.example.ui.components.SearchIndirectSpeechChapterCard
import com.example.ui.components.SearchIrregularCard
import com.example.ui.components.SearchListeningConversationCard
import com.example.ui.components.SearchLoanwordCard
import com.example.ui.components.SearchMimeticIdiomsChapterCard
import com.example.ui.components.SearchMultiMeaningCard
import com.example.ui.components.SearchNegationChapterCard
import com.example.ui.components.SearchNounModifyingCard
import com.example.ui.components.SearchNuanceEndingsChapterCard
import com.example.ui.components.SearchParticleChapterCard
import com.example.ui.components.SearchPassiveCausativeCard
import com.example.ui.components.SearchPhraseCard
import com.example.ui.components.SearchPronounUsageCard
import com.example.ui.components.SearchProverbCard
import com.example.ui.components.SearchQuestionChapterCard
import com.example.ui.components.SearchRealLifeLabelCard
import com.example.ui.components.SearchSafetySignCard
import com.example.ui.components.SearchSectionHeader
import com.example.ui.components.SearchSentenceBuildingCard
import com.example.ui.components.SearchSentenceLibraryCard
import com.example.ui.components.SearchShortenedWordCard
import com.example.ui.components.SearchSpacingRuleCard
import com.example.ui.components.SearchSpeechLevelCard
import com.example.ui.components.SearchSpokenFillersChapterCard
import com.example.ui.components.SearchStudyWordCard
import com.example.ui.components.SearchSurvivalGuideCard
import com.example.ui.components.SearchSynonymCard
import com.example.ui.components.SearchTenseChapterCard
import com.example.ui.components.SearchTextingShorthandCard
import com.example.ui.components.SearchRelatedWordCard
import com.example.ui.components.SearchVerbCombinationCard
import com.example.ui.components.SearchVerbTransformerCard
import com.example.ui.components.SearchVoiceShadowingCard
import com.example.ui.components.SearchWordCard
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private enum class DeepFilterTab(val label: String) {
    ALL("All"),
    DICTIONARY("Dictionary"),
    SECTIONS("Sections"),
    PRACTICE("Practice"),
    GENERATED("Generated"),
    VOCAB("Words"),
    GRAMMAR("Grammar"),
    BOOK_WORDS("Book Words"),
    BOOK_PDFS("Book"),
    PHRASES("Phrases"),
    IRREGULAR("Irregular"),
    COUNTERS("Counters"),
    BATCHIM("Batchim"),
    EVERYDAY("Everyday"),
    ANTONYMS("Antonyms"),
    SYNONYMS("Synonyms"),
    HOMONYMS("Homonyms"),
    MULTI_MEANINGS("Multi-Meaning"),
    EXT_VERBS("Verbs"),
    BASIC("Basics"),
    HANGUL("Hangul"),
    CONFUSING("Confusing"),
    TENSE("Tense"),
    QUESTIONS("Questions"),
    PARTICLES("Particles"),
    NEGATION("Negation"),
    HONORIFICS("Honorifics"),
    FILLERS("Fillers"),
    MIMETIC("Mimetic"),
    INDIRECT_SPEECH("Indirect"),
    NUANCE_ENDINGS("Nuance"),
    AUXILIARY_VERBS("Auxiliary"),
    ADDRESS_TERMS("Address"),
    PASSIVE_CAUSATIVE("Passive"),
    SURVIVAL("Situations"),
    TEXTING_SHORTHAND("Texting"),
    PROVERBS("Proverbs"),
    ADVERBS("Adverbs"),
    CONNECTORS("Connectors"),
    SPEECH_LEVELS("Speech"),
    SHORTENED("Shortened"),
    HANJA("Hanja"),
    SPACING("Spacing"),
    NOUN_MOD("Modifiers"),
    DEMONSTRATIVES("Demonstratives"),
    LOANWORDS("Loanwords"),
    SENTENCE_BUILD("Sentences"),
    DIALOGUES("Dialogues"),
    QUIZ("Quiz"),
    EAR_TRAINING("Ear"),
    SAFETY_SIGNS("Signs"),
    REAL_LIFE_LABELS("Labels"),
    HELPLINES("Helplines"),
    VERB_TRANSFORMER("Conjugation"),
    PRONOUN_USAGE("Pronouns"),
    LISTENING("Listening"),
    VOICE_SHADOWING("Shadowing"),
    CULTURE_INFO("Culture"),
    SENTENCE_LIB("Sentence Lib"),
    CONVERSATIONS("Conversations"),
    VERB_COMBINATIONS("Verb Combos"),
    RELATED_WORDS("Related Words")
}

private enum class SearchBodyPhase {
    DISCOVERY,
    LOADING,
    EMPTY,
    RESULTS
}

@Composable
fun SearchScreen(
    viewModel: GrammarViewModel,
    onNavigateToGrammarDetail: (GrammarItem) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToChapterMeanings: (Int) -> Unit = {},
    onNavigateToPdfViewer: (Int) -> Unit = {},
    onNavigateToPdfViewerPage: (Int, Int?) -> Unit = { ch, _ -> onNavigateToPdfViewer(ch) },
    onNavigateToIrregularDetail: (String) -> Unit = {},
    onNavigateToBatchimDetail: (String) -> Unit = {},
    onNavigateToBasicMeaningDetail: (String) -> Unit = {},
    onNavigateToCounters: () -> Unit = {},
    onNavigateToConfusingDetail: (Int) -> Unit = {},
    onNavigateToTenseDetail: (Int) -> Unit = {},
    onNavigateToQuestionsDetail: (Int) -> Unit = {},
    onNavigateToParticlesDetail: (Int) -> Unit = {},
    onNavigateToNegationDetail: (Int) -> Unit = {},
    onNavigateToHonorificsDetail: (Int) -> Unit = {},
    onNavigateToSpokenFillersDetail: (Int) -> Unit = {},
    onNavigateToMimeticIdiomsDetail: (Int) -> Unit = {},
    onNavigateToIndirectSpeechDetail: (Int) -> Unit = {},
    onNavigateToNuanceEndingsDetail: (Int) -> Unit = {},
    onNavigateToAuxiliaryVerbsDetail: (Int) -> Unit = {},
    onNavigateToAddressTermsDetail: (Int) -> Unit = {},
    onNavigateToPassiveCausativeDetail: (Int) -> Unit = {},
    onNavigateToSurvivalGuideDetail: (Int) -> Unit = {},
    onNavigateToTextingShorthand: (String) -> Unit = {},
    onNavigateToProverb: (String) -> Unit = {},
    onNavigateToAdverbDetail: (String) -> Unit = {},
    onNavigateToConnectorDetail: (String) -> Unit = {},
    onNavigateToSpeechLevelDetail: (String, Int) -> Unit = { _, _ -> },
    onNavigateToShortenedDetail: (String, Int) -> Unit = { _, _ -> },
    onNavigateToHanjaDetail: (String) -> Unit = {},
    onNavigateToSpacingRule: (Int) -> Unit = {},
    onNavigateToNounModifying: (Int) -> Unit = {},
    onNavigateToDemonstratives: (Int) -> Unit = {},
    onNavigateToLoanwords: (String) -> Unit = {},
    onNavigateToSentenceBuilding: (Int) -> Unit = {},
    onNavigateToDialogueDetail: (String) -> Unit = {},
    onNavigateToGrammarQuiz: (Int) -> Unit = {},
    onNavigateToEarTraining: (String) -> Unit = {},
    onNavigateToSafetySign: (String) -> Unit = {},
    onNavigateToRealLifeLabel: (String) -> Unit = {},
    onNavigateToHelpline: (String) -> Unit = {},
    onNavigateToVerbTransformer: (Int, String) -> Unit = { _, _ -> },
    onNavigateToPronounUsageDetail: (Int) -> Unit = {},
    onNavigateToListeningConversation: (Int, Int) -> Unit = { _, _ -> },
    onNavigateToVoiceShadowing: (String) -> Unit = {},
    onNavigateToCultureChapter: (Int) -> Unit = {},
    onNavigateToSentenceDetail: (String) -> Unit = {},
    onNavigateToConversationDetail: (String) -> Unit = {},
    onNavigateToVerbCombination: (String, Int) -> Unit = { _, _ -> },
    onNavigateToRelatedWords: (Int) -> Unit = {},
    onNavigateToDictionaryEntry: (Int) -> Unit = {},
    onOpenAppRoute: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.clearSearchSession()
        onBackClick()
    }

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isDark = LocalExtendedColors.current.isDark
    val selectedThemeId by viewModel.selectedThemeId.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    var showThemeSheet by remember { mutableStateOf(false) }
    var showRemindersDialog by remember { mutableStateOf(false) }
    var remindersEnabled by remember { mutableStateOf(StudyReminderScheduler.isEnabled(context)) }
    var dailyLessonsEnabled by remember { mutableStateOf(StudyReminderScheduler.isDailyLessonsEnabled(context)) }
    var remindersPerDay by remember { mutableStateOf(StudyReminderScheduler.getRemindersPerDay(context)) }
    var hasNotificationPermission by remember {
        mutableStateOf(StudyReminderScheduler.hasNotificationPermission(context))
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted || StudyReminderScheduler.hasNotificationPermission(context)
        if (granted) {
            StudyReminderScheduler.scheduleAll(context)
        }
    }

    val allWords by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val allGrammar by viewModel.allItems.collectAsStateWithLifecycle()
    val everydayWords by viewModel.everydayWordsList.collectAsStateWithLifecycle()
    val antonyms by viewModel.antonymsList.collectAsStateWithLifecycle()
    val synonyms by viewModel.synonymsList.collectAsStateWithLifecycle()
    val homonyms by viewModel.homonymsList.collectAsStateWithLifecycle()
    val multiMeanings by viewModel.multiMeaningsList.collectAsStateWithLifecycle()
    val extendedVerbs by viewModel.verbsList.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val session by viewModel.searchSession.collectAsStateWithLifecycle()
    val categories = viewModel.vocabularyCategories

    val savedWords = remember(allWords) { allWords.filter { it.isBookmarked } }
    val savedGrammar = remember(allGrammar) { allGrammar.filter { it.isBookmarked } }

    var suggestionSeed by remember {
        mutableIntStateOf(
            StudyProgressStore.getInt(context, "search_suggestion_seed", (System.currentTimeMillis() / 60000L).toInt())
        )
    }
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

    val query = session.query
    val committedQuery = session.committedQuery
    val isWaitingDebounce = session.isWaitingDebounce
    val isSearching = session.isSearching
    val results = session.results
    val selectedTab = remember(session.selectedTabName) {
        DeepFilterTab.entries.firstOrNull { it.name == session.selectedTabName } ?: DeepFilterTab.ALL
    }
    val sortMode = session.sortMode
    var showSortMenu by remember { mutableStateOf(false) }
    var isSearchFocused by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        viewModel.ensureGrammarLoaded()
        viewModel.ensureAllExtendedWordsLoaded()
        if (session.query.isBlank() && session.committedQuery.isBlank()) {
            try {
                focusRequester.requestFocus()
            } catch (_: Exception) {
            }
        }
    }

    // Share the single app-wide search preparation job instead of restarting on every list load
    LaunchedEffect(Unit) {
        SearchPreparationCoordinator.startBackgroundWarmUp(context)
    }

    val dictIndexState by LiterateDictionaryRepository.indexState.collectAsStateWithLifecycle()
    val searchGenerationRef = remember { java.util.concurrent.atomic.AtomicInteger(0) }
    val dictGenerationRef = remember { java.util.concurrent.atomic.AtomicInteger(0) }

    // Short debounce before running full progressive deep search (dictionary stays instant & independent)
    LaunchedEffect(query) {
        val trimmed = query.trim()
        searchGenerationRef.incrementAndGet()
        if (trimmed.isEmpty()) {
            if (committedQuery.isNotEmpty() || results.query.isNotEmpty()) {
                viewModel.commitSearchQuery("")
                viewModel.updateSearchResults(DeepSearchResults(), sortMode, allWords.size, allGrammar.size)
                viewModel.updateSearchTab(DeepFilterTab.ALL.name)
            }
            viewModel.setSearchWaitingDebounce(false)
            viewModel.setSearchSearching(false)
        } else if (trimmed == committedQuery) {
            viewModel.setSearchWaitingDebounce(false)
        } else {
            viewModel.setSearchWaitingDebounce(true)
            delay(280L)
            viewModel.commitSearchQuery(trimmed)
            viewModel.recordSearchQuery(trimmed)
        }
    }

    // Execute progressive Deep Search across all study datasets unless fresh results for this exact state exist
    LaunchedEffect(committedQuery, sortMode, allWords.size, allGrammar.size) {
        val myGen = searchGenerationRef.incrementAndGet()
        val myQuery = committedQuery.trim()
        if (myQuery.isBlank()) {
            viewModel.setSearchSearching(false)
            if (results.query.isNotEmpty()) {
                viewModel.updateSearchResults(DeepSearchResults(), sortMode, allWords.size, allGrammar.size)
            }
            return@LaunchedEffect
        }
        val currentSession = viewModel.searchSession.value
        val alreadyFresh =
            !currentSession.isSearching &&
                currentSession.results.query.equals(myQuery, ignoreCase = true) &&
                currentSession.resultsSortMode == sortMode &&
                currentSession.resultsWordCount == allWords.size &&
                currentSession.resultsGrammarCount == allGrammar.size
        if (alreadyFresh) {
            viewModel.setSearchSearching(false)
            return@LaunchedEffect
        }
        viewModel.setSearchSearching(true)
        try {
            val searchOutput = DeepSearchEngine.search(
                context = context,
                rawQuery = myQuery,
                allVocabulary = allWords,
                allGrammar = allGrammar,
                everydayWordsInput = everydayWords,
                antonymsInput = antonyms,
                synonymsInput = synonyms,
                homonymsInput = homonyms,
                multiMeaningsInput = multiMeanings,
                extendedVerbsInput = extendedVerbs,
                sortMode = sortMode,
                onPartialResult = { partial ->
                    if (isActive &&
                        searchGenerationRef.get() == myGen &&
                        partial.query.equals(myQuery, ignoreCase = true) &&
                        viewModel.searchSession.value.committedQuery.equals(myQuery, ignoreCase = true)
                    ) {
                        viewModel.updatePartialSearchResults(partial, sortMode, allWords.size, allGrammar.size)
                    }
                }
            )
            if (isActive &&
                searchGenerationRef.get() == myGen &&
                viewModel.searchSession.value.committedQuery.equals(myQuery, ignoreCase = true)
            ) {
                viewModel.updateSearchResults(searchOutput, sortMode, allWords.size, allGrammar.size)
            }
        } catch (e: CancellationException) {
            if (searchGenerationRef.get() == myGen) {
                viewModel.setSearchSearching(false)
            }
            throw e
        }
    }

    fun commitQueryImmediately(target: String, hideIme: Boolean = true) {
        val trimmed = target.trim()
        if (trimmed.isNotEmpty()) {
            viewModel.updateSearchQuery(trimmed)
            viewModel.commitSearchQuery(trimmed)
            viewModel.recordSearchQuery(trimmed)
            if (hideIme) keyboardController?.hide()
        }
    }

    fun clearSearchState() {
        viewModel.clearSearchSession()
    }

    val categoryNameMap = remember(categories) {
        categories.associate { it.id to "${it.koreanTitle} • ${it.nepaliTitle}" }
    }
    val latestWordMap = remember(allWords) { allWords.associateBy { it.id } }
    val latestGrammarMap = remember(allGrammar) { allGrammar.associateBy { it.id } }

    val appSectionMatches = remember(query) {
        AppSectionSearchCatalog.search(query)
    }

    // Independent, non-blocking offline dictionary search (does not modify, wait on, or delay DeepSearchEngine)
    var dictionaryMatches by remember { mutableStateOf<List<LiterateDictEntry>>(emptyList()) }
    var dictionaryQueryResolved by remember { mutableStateOf("") }
    LaunchedEffect(query, dictIndexState is LiterateDictionaryRepository.IndexState.Ready) {
        val myDictGen = dictGenerationRef.incrementAndGet()
        val trimmedDict = query.trim()
        if (trimmedDict.isEmpty()) {
            dictionaryMatches = emptyList()
            dictionaryQueryResolved = ""
            return@LaunchedEffect
        }
        // Instant in-memory hit if index is already open; otherwise opens cached DB without waiting for cold build
        val debounceMs = if (LiterateDictionaryRepository.isReadyInMemory()) 60L else 120L
        delay(debounceMs)
        val hits = LiterateDictionaryRepository.searchIfCachedOrReady(context, trimmedDict, limit = 25)
        if (isActive && dictGenerationRef.get() == myDictGen && query.trim().equals(trimmedDict, ignoreCase = true)) {
            dictionaryMatches = hits
            dictionaryQueryResolved = trimmedDict
        }
    }

    fun handleAppSectionClick(entry: AppSectionSearchEntry) {
        keyboardController?.hide()
        when (val action = entry.action) {
            is AppSearchAction.NavigateRoute -> onOpenAppRoute(action.route)
            is AppSearchAction.OpenThemePicker -> showThemeSheet = true
            is AppSearchAction.SelectThemeFamily -> {
                val target = AppThemes.findFamily(action.familyId).variant(isDarkTheme)
                viewModel.selectTheme(target.id)
                Toast.makeText(context, "Theme: ${target.name}", Toast.LENGTH_SHORT).show()
            }
            is AppSearchAction.SetThemeMode -> {
                viewModel.setThemeMode(action.isDark)
                Toast.makeText(
                    context,
                    if (action.isDark) "Dark mode enabled" else "Light mode enabled",
                    Toast.LENGTH_SHORT
                ).show()
            }
            is AppSearchAction.OpenReminders -> {
                hasNotificationPermission = StudyReminderScheduler.hasNotificationPermission(context)
                showRemindersDialog = true
            }
        }
    }

    val effectiveQuery = results.query
    val trimmedQuery = query.trim()
    val deepResultsMatchCurrentQuery =
        effectiveQuery.isNotEmpty() &&
            effectiveQuery.equals(trimmedQuery, ignoreCase = true)
    val deepResultsReadyForCurrentQuery =
        deepResultsMatchCurrentQuery &&
            !isWaitingDebounce &&
            !isSearching
    val isLoading = trimmedQuery.isNotEmpty() && !deepResultsReadyForCurrentQuery
    val displayResults = if (deepResultsMatchCurrentQuery) results else DeepSearchResults()

    val activeDictMatches = remember(dictionaryMatches, dictionaryQueryResolved, trimmedQuery) {
        if (trimmedQuery.isNotEmpty() && dictionaryQueryResolved.equals(trimmedQuery, ignoreCase = true)) {
            dictionaryMatches
        } else {
            emptyList()
        }
    }

    val availableTabs = remember(displayResults, appSectionMatches, activeDictMatches) {
        buildList {
            if (displayResults.allRankedResults.isNotEmpty() ||
                appSectionMatches.isNotEmpty() ||
                activeDictMatches.isNotEmpty() ||
                (displayResults.practiceRankedResults.isEmpty() && displayResults.generatedRankedResults.isEmpty())
            ) {
                add(DeepFilterTab.ALL to (displayResults.allRankedResults.size + appSectionMatches.size + activeDictMatches.size))
            }
            if (activeDictMatches.isNotEmpty()) {
                add(DeepFilterTab.DICTIONARY to activeDictMatches.size)
            }
            if (appSectionMatches.isNotEmpty()) {
                add(DeepFilterTab.SECTIONS to appSectionMatches.size)
            }
            if (displayResults.practiceRankedResults.isNotEmpty()) {
                add(DeepFilterTab.PRACTICE to displayResults.practiceRankedResults.size)
            }
            if (displayResults.generatedRankedResults.isNotEmpty()) {
                add(DeepFilterTab.GENERATED to displayResults.generatedRankedResults.size)
            }
            if (displayResults.vocabularyWords.isNotEmpty()) add(DeepFilterTab.VOCAB to displayResults.vocabularyWords.size)
            if (displayResults.grammarItems.isNotEmpty()) add(DeepFilterTab.GRAMMAR to displayResults.grammarItems.size)
            if (displayResults.bookWords.isNotEmpty()) add(DeepFilterTab.BOOK_WORDS to displayResults.bookWords.size)
            if (displayResults.bookPdfs.isNotEmpty()) add(DeepFilterTab.BOOK_PDFS to displayResults.bookPdfs.size)
            if (displayResults.phrases.isNotEmpty()) add(DeepFilterTab.PHRASES to displayResults.phrases.size)
            if (displayResults.irregularVerbs.isNotEmpty()) add(DeepFilterTab.IRREGULAR to displayResults.irregularVerbs.size)
            if (displayResults.counters.isNotEmpty()) add(DeepFilterTab.COUNTERS to displayResults.counters.size)
            if (displayResults.batchim.isNotEmpty()) add(DeepFilterTab.BATCHIM to displayResults.batchim.size)
            if (displayResults.everydayWords.isNotEmpty()) add(DeepFilterTab.EVERYDAY to displayResults.everydayWords.size)
            if (displayResults.antonyms.isNotEmpty()) add(DeepFilterTab.ANTONYMS to displayResults.antonyms.size)
            if (displayResults.synonyms.isNotEmpty()) add(DeepFilterTab.SYNONYMS to displayResults.synonyms.size)
            if (displayResults.homonyms.isNotEmpty()) add(DeepFilterTab.HOMONYMS to displayResults.homonyms.size)
            if (displayResults.multiMeanings.isNotEmpty()) add(DeepFilterTab.MULTI_MEANINGS to displayResults.multiMeanings.size)
            if (displayResults.extendedVerbs.isNotEmpty()) add(DeepFilterTab.EXT_VERBS to displayResults.extendedVerbs.size)
            if (displayResults.basicMeanings.isNotEmpty()) add(DeepFilterTab.BASIC to displayResults.basicMeanings.size)
            if (displayResults.hangul.isNotEmpty()) add(DeepFilterTab.HANGUL to displayResults.hangul.size)
            if (displayResults.confusingGrammar.isNotEmpty()) add(DeepFilterTab.CONFUSING to displayResults.confusingGrammar.size)
            if (displayResults.tenseChapters.isNotEmpty()) add(DeepFilterTab.TENSE to displayResults.tenseChapters.size)
            if (displayResults.questionChapters.isNotEmpty()) add(DeepFilterTab.QUESTIONS to displayResults.questionChapters.size)
            if (displayResults.particleChapters.isNotEmpty()) add(DeepFilterTab.PARTICLES to displayResults.particleChapters.size)
            if (displayResults.negationChapters.isNotEmpty()) add(DeepFilterTab.NEGATION to displayResults.negationChapters.size)
            if (displayResults.honorificChapters.isNotEmpty()) add(DeepFilterTab.HONORIFICS to displayResults.honorificChapters.size)
            if (displayResults.spokenFillersChapters.isNotEmpty()) add(DeepFilterTab.FILLERS to displayResults.spokenFillersChapters.size)
            if (displayResults.mimeticIdiomsChapters.isNotEmpty()) add(DeepFilterTab.MIMETIC to displayResults.mimeticIdiomsChapters.size)
            if (displayResults.indirectSpeechChapters.isNotEmpty()) add(DeepFilterTab.INDIRECT_SPEECH to displayResults.indirectSpeechChapters.size)
            if (displayResults.nuanceEndingsChapters.isNotEmpty()) add(DeepFilterTab.NUANCE_ENDINGS to displayResults.nuanceEndingsChapters.size)
            if (displayResults.auxiliaryVerbsChapters.isNotEmpty()) add(DeepFilterTab.AUXILIARY_VERBS to displayResults.auxiliaryVerbsChapters.size)
            if (displayResults.addressTermsChapters.isNotEmpty()) add(DeepFilterTab.ADDRESS_TERMS to displayResults.addressTermsChapters.size)
            if (displayResults.passiveCausativeItems.isNotEmpty()) add(DeepFilterTab.PASSIVE_CAUSATIVE to displayResults.passiveCausativeItems.size)
            if (displayResults.survivalGuides.isNotEmpty()) add(DeepFilterTab.SURVIVAL to displayResults.survivalGuides.size)
            if (displayResults.textingShorthand.isNotEmpty()) add(DeepFilterTab.TEXTING_SHORTHAND to displayResults.textingShorthand.size)
            if (displayResults.proverbs.isNotEmpty()) add(DeepFilterTab.PROVERBS to displayResults.proverbs.size)
            if (displayResults.adverbs.isNotEmpty()) add(DeepFilterTab.ADVERBS to displayResults.adverbs.size)
            if (displayResults.connectors.isNotEmpty()) add(DeepFilterTab.CONNECTORS to displayResults.connectors.size)
            if (displayResults.speechLevels.isNotEmpty()) add(DeepFilterTab.SPEECH_LEVELS to displayResults.speechLevels.size)
            if (displayResults.shortenedWords.isNotEmpty()) add(DeepFilterTab.SHORTENED to displayResults.shortenedWords.size)
            if (displayResults.hanjaRoots.isNotEmpty()) add(DeepFilterTab.HANJA to displayResults.hanjaRoots.size)
            if (displayResults.spacingRules.isNotEmpty()) add(DeepFilterTab.SPACING to displayResults.spacingRules.size)
            if (displayResults.nounModifying.isNotEmpty()) add(DeepFilterTab.NOUN_MOD to displayResults.nounModifying.size)
            if (displayResults.demonstratives.isNotEmpty()) add(DeepFilterTab.DEMONSTRATIVES to displayResults.demonstratives.size)
            if (displayResults.loanwords.isNotEmpty()) add(DeepFilterTab.LOANWORDS to displayResults.loanwords.size)
            if (displayResults.sentenceBuilding.isNotEmpty()) add(DeepFilterTab.SENTENCE_BUILD to displayResults.sentenceBuilding.size)
            if (displayResults.dialoguesPassages.isNotEmpty()) add(DeepFilterTab.DIALOGUES to displayResults.dialoguesPassages.size)
            if (displayResults.grammarQuiz.isNotEmpty()) add(DeepFilterTab.QUIZ to displayResults.grammarQuiz.size)
            if (displayResults.earTraining.isNotEmpty()) add(DeepFilterTab.EAR_TRAINING to displayResults.earTraining.size)
            if (displayResults.safetySigns.isNotEmpty()) add(DeepFilterTab.SAFETY_SIGNS to displayResults.safetySigns.size)
            if (displayResults.realLifeLabels.isNotEmpty()) add(DeepFilterTab.REAL_LIFE_LABELS to displayResults.realLifeLabels.size)
            if (displayResults.helplines.isNotEmpty()) add(DeepFilterTab.HELPLINES to displayResults.helplines.size)
            if (displayResults.verbTransformer.isNotEmpty()) add(DeepFilterTab.VERB_TRANSFORMER to displayResults.verbTransformer.size)
            if (displayResults.pronounUsage.isNotEmpty()) add(DeepFilterTab.PRONOUN_USAGE to displayResults.pronounUsage.size)
            if (displayResults.listeningConversations.isNotEmpty()) add(DeepFilterTab.LISTENING to displayResults.listeningConversations.size)
            if (displayResults.voiceShadowing.isNotEmpty()) add(DeepFilterTab.VOICE_SHADOWING to displayResults.voiceShadowing.size)
            if (displayResults.cultureInfo.isNotEmpty()) add(DeepFilterTab.CULTURE_INFO to displayResults.cultureInfo.size)
            if (displayResults.sentenceLibrary.isNotEmpty()) add(DeepFilterTab.SENTENCE_LIB to displayResults.sentenceLibrary.size)
            if (displayResults.conversations.isNotEmpty()) add(DeepFilterTab.CONVERSATIONS to displayResults.conversations.size)
            if (displayResults.verbCombinations.isNotEmpty()) add(DeepFilterTab.VERB_COMBINATIONS to displayResults.verbCombinations.size)
            if (displayResults.relatedWords.isNotEmpty()) add(DeepFilterTab.RELATED_WORDS to displayResults.relatedWords.size)
        }
    }

    LaunchedEffect(availableTabs, trimmedQuery) {
        if (trimmedQuery.isNotEmpty() && availableTabs.none { it.first == selectedTab }) {
            viewModel.updateSearchTab((availableTabs.firstOrNull()?.first ?: DeepFilterTab.ALL).name)
        }
    }

    val bodyPhase = when {
        trimmedQuery.isEmpty() -> SearchBodyPhase.DISCOVERY
        activeDictMatches.isNotEmpty() || appSectionMatches.isNotEmpty() || displayResults.totalCount > 0 -> SearchBodyPhase.RESULTS
        isLoading -> SearchBodyPhase.LOADING
        else -> SearchBodyPhase.EMPTY
    }

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
        // 1. Minimal Single-Row Search Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 14.dp, top = 6.dp, bottom = 4.dp)
        ) {
            val searchCapsuleShape = RoundedCornerShape(24.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = {
                        viewModel.clearSearchSession()
                        onBackClick()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("search_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                Surface(
                    shape = searchCapsuleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.85f else 0.95f),
                    border = BorderStroke(
                        width = if (isSearchFocused || isLoading) 1.dp else 0.75.dp,
                        color = if (isSearchFocused || isLoading) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                        } else {
                            MinimalBorderSubtle
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 46.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search icon",
                            tint = if (isSearchFocused || isLoading) MaterialTheme.colorScheme.primary else MinimalTextMuted,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.search_placeholder),
                                    fontSize = 14.sp,
                                    color = MinimalTextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { viewModel.updateSearchQuery(it) },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        commitQueryImmediately(query, hideIme = true)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                                    .onFocusChanged { isSearchFocused = it.isFocused }
                                    .testTag("global_search_input")
                            )
                        }

                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { clearSearchState() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("search_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = MinimalTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (bodyPhase == SearchBodyPhase.DISCOVERY) {
                LongPressSaveTip(
                    modifier = Modifier.padding(start = 8.dp, top = 6.dp)
                )
            }
        }

        // 2. Minimal Filter Chip Strip + Sort Selector (only shown when results are ready)
        AnimatedVisibility(
            visible = bodyPhase == SearchBodyPhase.RESULTS,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(100))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.padding(start = 12.dp)) {
                    Surface(
                        onClick = { showSortMenu = true },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("search_sort_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Sort,
                                contentDescription = "Sort: ${sortMode.label}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        SearchSortMode.entries.forEach { mode ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = mode.label,
                                        fontWeight = if (mode == sortMode) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    viewModel.updateSearchSortMode(mode)
                                    showSortMenu = false
                                },
                                modifier = Modifier.testTag("search_sort_${mode.name.lowercase()}")
                            )
                        }
                    }
                }

                LazyRow(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_filter_tabs_row"),
                    contentPadding = PaddingValues(start = 6.dp, end = 16.dp, top = 2.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(availableTabs, key = { it.first.name }) { (tab, count) ->
                        SearchFilterPill(
                            label = "${tab.label} $count",
                            isSelected = selectedTab == tab,
                            onClick = {
                                viewModel.updateSearchTab(tab.name)
                            }
                        )
                    }
                }
            }
        }

        // 3. Main Content Body: Discovery <-> Minimal Loader <-> Empty <-> All Results
        AnimatedContent(
            targetState = bodyPhase,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 24 })
                    .togetherWith(fadeOut(tween(140)))
            },
            label = "search_body_phase",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { phase ->
            when (phase) {
                SearchBodyPhase.DISCOVERY -> {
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
                        onShuffleSuggestions = {
                            suggestionSeed += 1
                            StudyProgressStore.putInt(context, "search_suggestion_seed", suggestionSeed)
                        },
                        onSpeak = { viewModel.speakKorean(it) },
                        onOpenGrammarDetail = { item ->
                            viewModel.selectItemForDetail(item)
                            onNavigateToGrammarDetail(item)
                        },
                        onToggleGrammarBookmark = { viewModel.toggleBookmark(it) },
                        onToggleWordBookmark = { viewModel.toggleWordBookmark(it) }
                    )
                }

                SearchBodyPhase.LOADING -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 24.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        ThreeDotWaveLoader(
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }

                SearchBodyPhase.EMPTY -> {
                    SearchEmptyResultsView(
                        query = effectiveQuery,
                        onClearQuery = { clearSearchState() }
                    )
                }

                SearchBodyPhase.RESULTS -> {
                    val isUnifiedTab = selectedTab == DeepFilterTab.ALL ||
                        selectedTab == DeepFilterTab.PRACTICE ||
                        selectedTab == DeepFilterTab.GENERATED
                    val activeUnifiedResults = when (selectedTab) {
                        DeepFilterTab.PRACTICE -> displayResults.practiceRankedResults
                        DeepFilterTab.GENERATED -> displayResults.generatedRankedResults
                        else -> displayResults.allRankedResults
                    }
                    val listQueryKey = trimmedQuery
                    val resultsListState = remember(listQueryKey, selectedTab.name, sortMode) {
                        val matchesSession =
                            session.scrollQuery.equals(listQueryKey, ignoreCase = true) &&
                                session.scrollTabName == selectedTab.name
                        LazyListState(
                            firstVisibleItemIndex = if (matchesSession) session.scrollIndex else 0,
                            firstVisibleItemScrollOffset = if (matchesSession) session.scrollOffset else 0
                        )
                    }
                    LaunchedEffect(resultsListState, listQueryKey, selectedTab.name) {
                        snapshotFlow {
                            resultsListState.firstVisibleItemIndex to resultsListState.firstVisibleItemScrollOffset
                        }.collect { (idx, off) ->
                            viewModel.updateSearchScroll(listQueryKey, selectedTab.name, idx, off)
                        }
                    }
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                    LazyColumn(
                        state = resultsListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp),
                        contentPadding = PaddingValues(top = 2.dp, bottom = 80.dp)
                    ) {
                        if (isUnifiedTab) {
                            if (selectedTab == DeepFilterTab.ALL && activeDictMatches.isNotEmpty()) {
                                val topDict = activeDictMatches.take(5)
                                item(key = "hdr_dictionary_top") {
                                    SearchSectionHeader("Dictionary", activeDictMatches.size)
                                }
                                itemsIndexed(
                                    items = topDict,
                                    key = { _, entry -> "dict_top_${entry.id}" },
                                    contentType = { _, _ -> "dictionary_entry" }
                                ) { idx, entry ->
                                    SearchDictionaryCard(
                                        entry = entry,
                                        colorIndex = idx,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onClick = {
                                            keyboardController?.hide()
                                            onNavigateToDictionaryEntry(entry.id)
                                        }
                                    )
                                }
                                if (activeDictMatches.size > topDict.size) {
                                    item(key = "dict_see_all_btn") {
                                        Text(
                                            text = "See all ${activeDictMatches.size} dictionary results →",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { viewModel.updateSearchTab(DeepFilterTab.DICTIONARY.name) }
                                                .padding(horizontal = 20.dp, vertical = 10.dp)
                                                .testTag("search_dict_see_all")
                                        )
                                    }
                                }
                            }
                            if (selectedTab == DeepFilterTab.ALL && isLoading) {
                                item(key = "deep_search_wave_loader_item", contentType = "wave_loader") {
                                    ThreeDotWaveLoader(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp)
                                    )
                                }
                            }
                            if (selectedTab == DeepFilterTab.ALL && appSectionMatches.isNotEmpty()) {
                                item(key = "hdr_app_sections") {
                                    SearchSectionHeader("Sections & Buttons", appSectionMatches.size)
                                }
                                items(
                                    items = appSectionMatches,
                                    key = { "app_sec_${it.id}" },
                                    contentType = { "app_section" }
                                ) { entry ->
                                    SearchAppSectionCard(
                                        entry = entry,
                                        onClick = { handleAppSectionClick(entry) }
                                    )
                                }
                            }
                            if (activeUnifiedResults.isNotEmpty()) {
                                item(
                                    key = when (selectedTab) {
                                        DeepFilterTab.PRACTICE -> "hdr_practice_results"
                                        DeepFilterTab.GENERATED -> "hdr_generated_results"
                                        else -> "hdr_all_results"
                                    }
                                ) {
                                    SearchSectionHeader(
                                        when (selectedTab) {
                                            DeepFilterTab.PRACTICE -> "Practice Activities"
                                            DeepFilterTab.GENERATED -> "Generated Results"
                                            else -> "All Results"
                                        },
                                        activeUnifiedResults.size
                                    )
                                }
                            }
                            items(
                                items = activeUnifiedResults,
                                key = { it.stableKey },
                                contentType = { it.sectionTag }
                            ) { res ->
                                when (res) {
                                    is UnifiedSearchResult.Vocab -> {
                                        val liveWord = latestWordMap[res.word.id] ?: res.word
                                        SearchWordCard(
                                            word = liveWord,
                                            query = effectiveQuery,
                                            categoryName = categoryNameMap[liveWord.categoryId] ?: liveWord.categoryId,
                                            matchSnippet = res.matchSnippet ?: results.vocabMatchSnippets[liveWord.id],
                                            onSpeak = { viewModel.speakKorean(it) },
                                            onToggleBookmark = { viewModel.toggleWordBookmark(liveWord) }
                                        )
                                    }
                                    is UnifiedSearchResult.Grammar -> {
                                        val liveItem = latestGrammarMap[res.item.id] ?: res.item
                                        SearchGrammarCard(
                                            item = liveItem,
                                            query = effectiveQuery,
                                            matchSnippet = res.matchSnippet ?: results.grammarMatchSnippets[liveItem.id],
                                            onSpeak = { viewModel.speakKorean(it) },
                                            onNavigateToDetail = {
                                                SearchUsageStore.recordOpen(context, "grammar:${liveItem.id}")
                                                viewModel.selectItemForDetail(liveItem)
                                                onNavigateToGrammarDetail(liveItem)
                                            },
                                            onToggleBookmark = { viewModel.toggleBookmark(liveItem) }
                                        )
                                    }
                                    is UnifiedSearchResult.BookWord -> SearchBookWordCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpenChapter = onNavigateToChapterMeanings
                                    )
                                    is UnifiedSearchResult.BookPdf -> SearchBookPdfCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onOpenPdf = onNavigateToPdfViewer,
                                        onOpenChapterMeanings = onNavigateToChapterMeanings,
                                        onOpenPdfPage = onNavigateToPdfViewerPage
                                    )
                                    is UnifiedSearchResult.Phrase -> SearchPhraseCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) }
                                    )
                                    is UnifiedSearchResult.Irregular -> SearchIrregularCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpenDetail = onNavigateToIrregularDetail
                                    )
                                    is UnifiedSearchResult.Counter -> SearchCounterCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpenCounters = onNavigateToCounters
                                    )
                                    is UnifiedSearchResult.Batchim -> SearchBatchimCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpenRule = onNavigateToBatchimDetail
                                    )
                                    is UnifiedSearchResult.Everyday -> SearchEverydayWordCard(
                                        word = res.word,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) }
                                    )
                                    is UnifiedSearchResult.Antonym -> SearchAntonymCard(
                                        pair = res.pair,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) }
                                    )
                                    is UnifiedSearchResult.Synonym -> SearchSynonymCard(
                                        group = res.group,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) }
                                    )
                                    is UnifiedSearchResult.Homonym -> SearchHomonymCard(
                                        group = res.group,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) }
                                    )
                                    is UnifiedSearchResult.MultiMeaning -> SearchMultiMeaningCard(
                                        item = res.item,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) }
                                    )
                                    is UnifiedSearchResult.ExtVerb -> SearchExtendedVerbCard(
                                        verb = res.verb,
                                        query = effectiveQuery,
                                        matchSnippet = res.matchSnippet ?: results.extendedVerbMatchSnippets["${res.verb.korean}|${res.verb.english}"],
                                        onSpeak = { viewModel.speakKorean(it) }
                                    )
                                    is UnifiedSearchResult.BasicMeaning -> SearchBasicMeaningCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpenDetail = onNavigateToBasicMeaningDetail
                                    )
                                    is UnifiedSearchResult.Hangul -> SearchHangulCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) }
                                    )
                                    is UnifiedSearchResult.ConfusingGrammar -> SearchConfusingGrammarCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onOpen = onNavigateToConfusingDetail
                                    )
                                    is UnifiedSearchResult.Tense -> SearchTenseChapterCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onOpen = onNavigateToTenseDetail
                                    )
                                    is UnifiedSearchResult.Question -> SearchQuestionChapterCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onOpen = onNavigateToQuestionsDetail
                                    )
                                    is UnifiedSearchResult.Particle -> SearchParticleChapterCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onOpen = onNavigateToParticlesDetail
                                    )
                                    is UnifiedSearchResult.Negation -> SearchNegationChapterCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onOpen = onNavigateToNegationDetail
                                    )
                                    is UnifiedSearchResult.Honorific -> SearchHonorificChapterCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onOpen = onNavigateToHonorificsDetail
                                    )
                                    is UnifiedSearchResult.SpokenFillers -> SearchSpokenFillersChapterCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToSpokenFillersDetail
                                    )
                                    is UnifiedSearchResult.Mimetic -> SearchMimeticIdiomsChapterCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToMimeticIdiomsDetail
                                    )
                                    is UnifiedSearchResult.IndirectSpeech -> SearchIndirectSpeechChapterCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onOpen = onNavigateToIndirectSpeechDetail
                                    )
                                    is UnifiedSearchResult.Nuance -> SearchNuanceEndingsChapterCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onOpen = onNavigateToNuanceEndingsDetail
                                    )
                                    is UnifiedSearchResult.Auxiliary -> SearchAuxiliaryVerbsChapterCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onOpen = onNavigateToAuxiliaryVerbsDetail
                                    )
                                    is UnifiedSearchResult.AddressTerms -> SearchAddressTermsChapterCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onOpen = onNavigateToAddressTermsDetail
                                    )
                                    is UnifiedSearchResult.PassiveCausative -> SearchPassiveCausativeCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToPassiveCausativeDetail
                                    )
                                    is UnifiedSearchResult.Survival -> SearchSurvivalGuideCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToSurvivalGuideDetail
                                    )
                                    is UnifiedSearchResult.Texting -> SearchTextingShorthandCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToTextingShorthand
                                    )
                                    is UnifiedSearchResult.Proverb -> SearchProverbCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToProverb
                                    )
                                    is UnifiedSearchResult.Adverb -> SearchStudyWordCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToAdverbDetail
                                    )
                                    is UnifiedSearchResult.Connector -> SearchStudyWordCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToConnectorDetail
                                    )
                                    is UnifiedSearchResult.SpeechLevel -> SearchSpeechLevelCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToSpeechLevelDetail
                                    )
                                    is UnifiedSearchResult.Shortened -> SearchShortenedWordCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToShortenedDetail
                                    )
                                    is UnifiedSearchResult.Hanja -> SearchHanjaRootCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToHanjaDetail
                                    )
                                    is UnifiedSearchResult.SpacingRule -> SearchSpacingRuleCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToSpacingRule
                                    )
                                    is UnifiedSearchResult.NounMod -> SearchNounModifyingCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToNounModifying
                                    )
                                    is UnifiedSearchResult.Demonstrative -> SearchDemonstrativeCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToDemonstratives
                                    )
                                    is UnifiedSearchResult.Loanword -> SearchLoanwordCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToLoanwords
                                    )
                                    is UnifiedSearchResult.SentenceBuilding -> SearchSentenceBuildingCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToSentenceBuilding
                                    )
                                    is UnifiedSearchResult.Dialogue -> SearchDialogueCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToDialogueDetail
                                    )
                                    is UnifiedSearchResult.GrammarQuiz -> SearchGrammarQuizCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToGrammarQuiz
                                    )
                                    is UnifiedSearchResult.EarTraining -> SearchEarTrainingCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToEarTraining
                                    )
                                    is UnifiedSearchResult.SafetySign -> SearchSafetySignCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToSafetySign
                                    )
                                    is UnifiedSearchResult.RealLifeLabel -> SearchRealLifeLabelCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToRealLifeLabel
                                    )
                                    is UnifiedSearchResult.Helpline -> SearchHelplineCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToHelpline
                                    )
                                    is UnifiedSearchResult.VerbTransformer -> SearchVerbTransformerCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToVerbTransformer
                                    )
                                    is UnifiedSearchResult.PronounUsage -> SearchPronounUsageCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onOpen = onNavigateToPronounUsageDetail
                                    )
                                    is UnifiedSearchResult.Listening -> SearchListeningConversationCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToListeningConversation
                                    )
                                    is UnifiedSearchResult.VoiceShadowing -> SearchVoiceShadowingCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToVoiceShadowing
                                    )
                                    is UnifiedSearchResult.CultureInfo -> {
                                        val hit = res.hit
                                        SearchCultureInfoCard(
                                            hit = hit,
                                            query = effectiveQuery,
                                            onOpen = { chNum ->
                                                SearchUsageStore.recordOpen(context, "culture:$chNum")
                                                onNavigateToCultureChapter(chNum)
                                            }
                                        )
                                    }
                                    is UnifiedSearchResult.SentenceLibrary -> {
                                        val hit = res.hit
                                        SearchSentenceLibraryCard(
                                            hit = hit,
                                            query = effectiveQuery,
                                            onOpen = { sid ->
                                                SearchUsageStore.recordOpen(context, "sentence:$sid")
                                                onNavigateToSentenceDetail(sid)
                                            }
                                        )
                                    }
                                    is UnifiedSearchResult.Conversation -> {
                                        val hit = res.hit
                                        SearchConversationCard(
                                            hit = hit,
                                            query = effectiveQuery,
                                            onOpen = { cid ->
                                                SearchUsageStore.recordOpen(context, "conv:$cid")
                                                onNavigateToConversationDetail(cid)
                                            }
                                        )
                                    }
                                    is UnifiedSearchResult.VerbCombination -> {
                                        val hit = res.hit
                                        SearchVerbCombinationCard(
                                            hit = hit,
                                            query = effectiveQuery,
                                            onSpeak = { viewModel.speakKorean(it) },
                                            onOpen = { verbId, gIdx ->
                                                SearchUsageStore.recordOpen(context, "vcombo:${verbId}_$gIdx")
                                                onNavigateToVerbCombination(verbId, gIdx)
                                            }
                                        )
                                    }
                                    is UnifiedSearchResult.RelatedWord -> {
                                        val hit = res.hit
                                        SearchRelatedWordCard(
                                            hit = hit,
                                            query = effectiveQuery,
                                            onSpeak = { viewModel.speakKorean(it) },
                                            onOpen = { entryNumber ->
                                                SearchUsageStore.recordOpen(context, "related:$entryNumber")
                                                onNavigateToRelatedWords(entryNumber)
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                        fun showSection(tab: DeepFilterTab): Boolean = selectedTab == tab

                        if (showSection(DeepFilterTab.DICTIONARY) && activeDictMatches.isNotEmpty()) {
                            item(key = "hdr_dictionary_tab") {
                                SearchSectionHeader("Dictionary", activeDictMatches.size)
                            }
                            itemsIndexed(
                                items = activeDictMatches,
                                key = { _, entry -> "dict_tab_${entry.id}" },
                                contentType = { _, _ -> "dictionary_entry" }
                            ) { idx, entry ->
                                SearchDictionaryCard(
                                    entry = entry,
                                    colorIndex = idx,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onClick = {
                                        keyboardController?.hide()
                                        onNavigateToDictionaryEntry(entry.id)
                                    }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.SECTIONS) && appSectionMatches.isNotEmpty()) {
                            item(key = "hdr_app_sections_tab") {
                                SearchSectionHeader("Sections & Buttons", appSectionMatches.size)
                            }
                            items(
                                items = appSectionMatches,
                                key = { "app_sec_tab_${it.id}" },
                                contentType = { "app_section" }
                            ) { entry ->
                                SearchAppSectionCard(
                                    entry = entry,
                                    onClick = { handleAppSectionClick(entry) }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.VOCAB) && results.vocabularyWords.isNotEmpty()) {
                            item(key = "hdr_vocab") {
                                SearchSectionHeader("Words", results.vocabularyWords.size)
                            }
                            items(results.vocabularyWords, key = { "voc_${it.id}" }) { word ->
                                val liveWord = latestWordMap[word.id] ?: word
                                SearchWordCard(
                                    word = liveWord,
                                    query = effectiveQuery,
                                    categoryName = categoryNameMap[liveWord.categoryId] ?: liveWord.categoryId,
                                    matchSnippet = results.vocabMatchSnippets[liveWord.id],
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onToggleBookmark = { viewModel.toggleWordBookmark(liveWord) }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.GRAMMAR) && results.grammarItems.isNotEmpty()) {
                            item(key = "hdr_grammar") {
                                SearchSectionHeader("Grammar", results.grammarItems.size)
                            }
                            items(results.grammarItems, key = { "grm_${it.id}" }) { item ->
                                val liveItem = latestGrammarMap[item.id] ?: item
                                SearchGrammarCard(
                                    item = liveItem,
                                    query = effectiveQuery,
                                    matchSnippet = results.grammarMatchSnippets[liveItem.id],
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onNavigateToDetail = {
                                        SearchUsageStore.recordOpen(context, "grammar:${liveItem.id}")
                                        viewModel.selectItemForDetail(liveItem)
                                        onNavigateToGrammarDetail(liveItem)
                                    },
                                    onToggleBookmark = { viewModel.toggleBookmark(liveItem) }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.BOOK_WORDS) && results.bookWords.isNotEmpty()) {
                            item(key = "hdr_book_words") {
                                SearchSectionHeader("Book Words", results.bookWords.size)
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
                            }
                        }

                        if (showSection(DeepFilterTab.BOOK_PDFS) && results.bookPdfs.isNotEmpty()) {
                            item(key = "hdr_book_pdfs") {
                                SearchSectionHeader("Book", results.bookPdfs.size)
                            }
                            itemsIndexed(
                                results.bookPdfs,
                                key = { idx, hit -> "pdf_${hit.chapter.chapterNumber}_${hit.pageNumber ?: 0}_${hit.paragraphIndex}_$idx" }
                            ) { _, hit ->
                                SearchBookPdfCard(
                                    hit = hit,
                                    query = effectiveQuery,
                                    onOpenPdf = onNavigateToPdfViewer,
                                    onOpenChapterMeanings = onNavigateToChapterMeanings,
                                    onOpenPdfPage = onNavigateToPdfViewerPage
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.PHRASES) && results.phrases.isNotEmpty()) {
                            item(key = "hdr_phrases") {
                                SearchSectionHeader("Phrases", results.phrases.size)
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
                            }
                        }

                        if (showSection(DeepFilterTab.IRREGULAR) && results.irregularVerbs.isNotEmpty()) {
                            item(key = "hdr_irregular") {
                                SearchSectionHeader("Irregular Verbs", results.irregularVerbs.size)
                            }
                            items(count = results.irregularVerbs.size, key = { "irr_$it" }) { idx ->
                                SearchIrregularCard(
                                    hit = results.irregularVerbs[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpenDetail = onNavigateToIrregularDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.COUNTERS) && results.counters.isNotEmpty()) {
                            item(key = "hdr_counters") {
                                SearchSectionHeader("Counters", results.counters.size)
                            }
                            items(count = results.counters.size, key = { "cnt_$it" }) { idx ->
                                SearchCounterCard(
                                    hit = results.counters[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpenCounters = onNavigateToCounters
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.BATCHIM) && results.batchim.isNotEmpty()) {
                            item(key = "hdr_batchim") {
                                SearchSectionHeader("Batchim", results.batchim.size)
                            }
                            items(count = results.batchim.size, key = { "bat_$it" }) { idx ->
                                SearchBatchimCard(
                                    hit = results.batchim[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpenRule = onNavigateToBatchimDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.EVERYDAY) && results.everydayWords.isNotEmpty()) {
                            item(key = "hdr_everyday") {
                                SearchSectionHeader("Everyday Words", results.everydayWords.size)
                            }
                            items(results.everydayWords, key = { "ev_${it.id}_${it.korean}" }) { w ->
                                SearchEverydayWordCard(
                                    word = w,
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.ANTONYMS) && results.antonyms.isNotEmpty()) {
                            item(key = "hdr_antonyms") {
                                SearchSectionHeader("Antonyms", results.antonyms.size)
                            }
                            items(results.antonyms, key = { "ant_${it.id}_${it.firstWord}" }) { pair ->
                                SearchAntonymCard(pair = pair, query = effectiveQuery, onSpeak = { viewModel.speakKorean(it) })
                            }
                        }

                        if (showSection(DeepFilterTab.SYNONYMS) && results.synonyms.isNotEmpty()) {
                            item(key = "hdr_synonyms") {
                                SearchSectionHeader("Synonyms", results.synonyms.size)
                            }
                            items(results.synonyms, key = { "syn_${it.id}_${it.english}" }) { group ->
                                SearchSynonymCard(group = group, query = effectiveQuery, onSpeak = { viewModel.speakKorean(it) })
                            }
                        }

                        if (showSection(DeepFilterTab.HOMONYMS) && results.homonyms.isNotEmpty()) {
                            item(key = "hdr_homonyms") {
                                SearchSectionHeader("Homonyms", results.homonyms.size)
                            }
                            items(count = results.homonyms.size, key = { "hom_$it" }) { idx ->
                                SearchHomonymCard(
                                    group = results.homonyms[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.MULTI_MEANINGS) && results.multiMeanings.isNotEmpty()) {
                            item(key = "hdr_multi") {
                                SearchSectionHeader("Multi-Meaning", results.multiMeanings.size)
                            }
                            items(count = results.multiMeanings.size, key = { "mul_$it" }) { idx ->
                                SearchMultiMeaningCard(
                                    item = results.multiMeanings[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.EXT_VERBS) && results.extendedVerbs.isNotEmpty()) {
                            item(key = "hdr_ext_verbs") {
                                SearchSectionHeader("Verbs", results.extendedVerbs.size)
                            }
                            items(count = results.extendedVerbs.size, key = { "evb_$it" }) { idx ->
                                val verb = results.extendedVerbs[idx]
                                SearchExtendedVerbCard(
                                    verb = verb,
                                    query = effectiveQuery,
                                    matchSnippet = results.extendedVerbMatchSnippets["${verb.korean}|${verb.english}"],
                                    onSpeak = { viewModel.speakKorean(it) }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.BASIC) && results.basicMeanings.isNotEmpty()) {
                            item(key = "hdr_basic") {
                                SearchSectionHeader("Basics", results.basicMeanings.size)
                            }
                            items(count = results.basicMeanings.size, key = { "bas_$it" }) { idx ->
                                SearchBasicMeaningCard(
                                    hit = results.basicMeanings[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpenDetail = onNavigateToBasicMeaningDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.HANGUL) && results.hangul.isNotEmpty()) {
                            item(key = "hdr_hangul") {
                                SearchSectionHeader("Hangul", results.hangul.size)
                            }
                            items(count = results.hangul.size, key = { "hng_$it" }) { idx ->
                                SearchHangulCard(
                                    hit = results.hangul[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.CONFUSING) && results.confusingGrammar.isNotEmpty()) {
                            item(key = "hdr_confusing") {
                                SearchSectionHeader("Confusing Grammar Guide", results.confusingGrammar.size)
                            }
                            items(count = results.confusingGrammar.size, key = { "cfg_$it" }) { idx ->
                                SearchConfusingGrammarCard(
                                    hit = results.confusingGrammar[idx],
                                    query = effectiveQuery,
                                    onOpen = onNavigateToConfusingDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.TENSE) && results.tenseChapters.isNotEmpty()) {
                            item(key = "hdr_tense") {
                                SearchSectionHeader("Tense", results.tenseChapters.size)
                            }
                            items(count = results.tenseChapters.size, key = { "tns_$it" }) { idx ->
                                SearchTenseChapterCard(
                                    hit = results.tenseChapters[idx],
                                    query = effectiveQuery,
                                    onOpen = onNavigateToTenseDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.QUESTIONS) && results.questionChapters.isNotEmpty()) {
                            item(key = "hdr_questions") {
                                SearchSectionHeader("Questions", results.questionChapters.size)
                            }
                            items(count = results.questionChapters.size, key = { "qst_$it" }) { idx ->
                                SearchQuestionChapterCard(
                                    hit = results.questionChapters[idx],
                                    query = effectiveQuery,
                                    onOpen = onNavigateToQuestionsDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.PARTICLES) && results.particleChapters.isNotEmpty()) {
                            item(key = "hdr_particles") {
                                SearchSectionHeader("Particles", results.particleChapters.size)
                            }
                            items(count = results.particleChapters.size, key = { "prt_$it" }) { idx ->
                                SearchParticleChapterCard(
                                    hit = results.particleChapters[idx],
                                    query = effectiveQuery,
                                    onOpen = onNavigateToParticlesDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.NEGATION) && results.negationChapters.isNotEmpty()) {
                            item(key = "hdr_negation") {
                                SearchSectionHeader("Negation", results.negationChapters.size)
                            }
                            items(count = results.negationChapters.size, key = { "neg_$it" }) { idx ->
                                SearchNegationChapterCard(
                                    hit = results.negationChapters[idx],
                                    query = effectiveQuery,
                                    onOpen = onNavigateToNegationDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.HONORIFICS) && results.honorificChapters.isNotEmpty()) {
                            item(key = "hdr_honorifics") {
                                SearchSectionHeader("Honorifics", results.honorificChapters.size)
                            }
                            items(count = results.honorificChapters.size, key = { "hon_$it" }) { idx ->
                                SearchHonorificChapterCard(
                                    hit = results.honorificChapters[idx],
                                    query = effectiveQuery,
                                    onOpen = onNavigateToHonorificsDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.FILLERS) && results.spokenFillersChapters.isNotEmpty()) {
                            item(key = "hdr_spoken_fillers") {
                                SearchSectionHeader("Fillers", results.spokenFillersChapters.size)
                            }
                            items(count = results.spokenFillersChapters.size, key = { "spk_$it" }) { idx ->
                                SearchSpokenFillersChapterCard(
                                    hit = results.spokenFillersChapters[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToSpokenFillersDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.MIMETIC) && results.mimeticIdiomsChapters.isNotEmpty()) {
                            item(key = "hdr_mimetic_idioms") {
                                SearchSectionHeader("Mimetic & Idioms", results.mimeticIdiomsChapters.size)
                            }
                            items(count = results.mimeticIdiomsChapters.size, key = { "mim_$it" }) { idx ->
                                SearchMimeticIdiomsChapterCard(
                                    hit = results.mimeticIdiomsChapters[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToMimeticIdiomsDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.INDIRECT_SPEECH) && results.indirectSpeechChapters.isNotEmpty()) {
                            item(key = "hdr_indirect_speech") {
                                SearchSectionHeader("Indirect Speech", results.indirectSpeechChapters.size)
                            }
                            items(count = results.indirectSpeechChapters.size, key = { "ind_$it" }) { idx ->
                                SearchIndirectSpeechChapterCard(
                                    hit = results.indirectSpeechChapters[idx],
                                    query = effectiveQuery,
                                    onOpen = onNavigateToIndirectSpeechDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.NUANCE_ENDINGS) && results.nuanceEndingsChapters.isNotEmpty()) {
                            item(key = "hdr_nuance_endings") {
                                SearchSectionHeader("Nuance Endings", results.nuanceEndingsChapters.size)
                            }
                            items(count = results.nuanceEndingsChapters.size, key = { "nue_$it" }) { idx ->
                                SearchNuanceEndingsChapterCard(
                                    hit = results.nuanceEndingsChapters[idx],
                                    query = effectiveQuery,
                                    onOpen = onNavigateToNuanceEndingsDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.AUXILIARY_VERBS) && results.auxiliaryVerbsChapters.isNotEmpty()) {
                            item(key = "hdr_auxiliary_verbs") {
                                SearchSectionHeader("Auxiliary Verbs", results.auxiliaryVerbsChapters.size)
                            }
                            items(count = results.auxiliaryVerbsChapters.size, key = { "aux_$it" }) { idx ->
                                SearchAuxiliaryVerbsChapterCard(
                                    hit = results.auxiliaryVerbsChapters[idx],
                                    query = effectiveQuery,
                                    onOpen = onNavigateToAuxiliaryVerbsDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.ADDRESS_TERMS) && results.addressTermsChapters.isNotEmpty()) {
                            item(key = "hdr_address_terms") {
                                SearchSectionHeader("Address Terms", results.addressTermsChapters.size)
                            }
                            items(count = results.addressTermsChapters.size, key = { "adr_$it" }) { idx ->
                                SearchAddressTermsChapterCard(
                                    hit = results.addressTermsChapters[idx],
                                    query = effectiveQuery,
                                    onOpen = onNavigateToAddressTermsDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.PASSIVE_CAUSATIVE) && results.passiveCausativeItems.isNotEmpty()) {
                            item(key = "hdr_passive_causative") {
                                SearchSectionHeader("Passive & Causative", results.passiveCausativeItems.size)
                            }
                            items(count = results.passiveCausativeItems.size, key = { "pc_$it" }) { idx ->
                                SearchPassiveCausativeCard(
                                    hit = results.passiveCausativeItems[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToPassiveCausativeDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.SURVIVAL) && results.survivalGuides.isNotEmpty()) {
                            item(key = "hdr_survival") {
                                SearchSectionHeader("Situations", results.survivalGuides.size)
                            }
                            items(count = results.survivalGuides.size, key = { "sv_$it" }) { idx ->
                                SearchSurvivalGuideCard(
                                    hit = results.survivalGuides[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToSurvivalGuideDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.TEXTING_SHORTHAND) && results.textingShorthand.isNotEmpty()) {
                            item(key = "hdr_texting_shorthand") {
                                SearchSectionHeader("Texting", results.textingShorthand.size)
                            }
                            items(count = results.textingShorthand.size, key = { "ts_$it" }) { idx ->
                                SearchTextingShorthandCard(
                                    hit = results.textingShorthand[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToTextingShorthand
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.PROVERBS) && results.proverbs.isNotEmpty()) {
                            item(key = "hdr_proverbs") {
                                SearchSectionHeader("Proverbs", results.proverbs.size)
                            }
                            items(count = results.proverbs.size, key = { "prv_$it" }) { idx ->
                                SearchProverbCard(
                                    hit = results.proverbs[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToProverb
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.ADVERBS) && results.adverbs.isNotEmpty()) {
                            item(key = "hdr_adverbs") {
                                SearchSectionHeader("Adverbs", results.adverbs.size)
                            }
                            items(count = results.adverbs.size, key = { "adv_$it" }) { idx ->
                                SearchStudyWordCard(
                                    hit = results.adverbs[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToAdverbDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.CONNECTORS) && results.connectors.isNotEmpty()) {
                            item(key = "hdr_connectors") {
                                SearchSectionHeader("Connectors", results.connectors.size)
                            }
                            items(count = results.connectors.size, key = { "con_$it" }) { idx ->
                                SearchStudyWordCard(
                                    hit = results.connectors[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToConnectorDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.SPEECH_LEVELS) && results.speechLevels.isNotEmpty()) {
                            item(key = "hdr_speech_levels") {
                                SearchSectionHeader("Speech Levels", results.speechLevels.size)
                            }
                            items(count = results.speechLevels.size, key = { "spl_$it" }) { idx ->
                                SearchSpeechLevelCard(
                                    hit = results.speechLevels[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToSpeechLevelDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.SHORTENED) && results.shortenedWords.isNotEmpty()) {
                            item(key = "hdr_shortened") {
                                SearchSectionHeader("Shortened", results.shortenedWords.size)
                            }
                            items(count = results.shortenedWords.size, key = { "shr_$it" }) { idx ->
                                SearchShortenedWordCard(
                                    hit = results.shortenedWords[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToShortenedDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.HANJA) && results.hanjaRoots.isNotEmpty()) {
                            item(key = "hdr_hanja") {
                                SearchSectionHeader("Hanja", results.hanjaRoots.size)
                            }
                            items(count = results.hanjaRoots.size, key = { "hnj_$it" }) { idx ->
                                SearchHanjaRootCard(
                                    hit = results.hanjaRoots[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToHanjaDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.SPACING) && results.spacingRules.isNotEmpty()) {
                            item(key = "hdr_spacing") {
                                SearchSectionHeader("Spacing Rules", results.spacingRules.size)
                            }
                            items(count = results.spacingRules.size, key = { "spc_$it" }) { idx ->
                                SearchSpacingRuleCard(
                                    hit = results.spacingRules[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToSpacingRule
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.NOUN_MOD) && results.nounModifying.isNotEmpty()) {
                            item(key = "hdr_noun_mod") {
                                SearchSectionHeader("Noun Modifiers", results.nounModifying.size)
                            }
                            items(count = results.nounModifying.size, key = { "nmd_$it" }) { idx ->
                                SearchNounModifyingCard(
                                    hit = results.nounModifying[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToNounModifying
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.DEMONSTRATIVES) && results.demonstratives.isNotEmpty()) {
                            item(key = "hdr_demonstratives") {
                                SearchSectionHeader("Demonstratives", results.demonstratives.size)
                            }
                            items(count = results.demonstratives.size, key = { "dem_$it" }) { idx ->
                                SearchDemonstrativeCard(
                                    hit = results.demonstratives[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToDemonstratives
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.LOANWORDS) && results.loanwords.isNotEmpty()) {
                            item(key = "hdr_loanwords") {
                                SearchSectionHeader("Loanwords", results.loanwords.size)
                            }
                            items(count = results.loanwords.size, key = { "lnw_$it" }) { idx ->
                                SearchLoanwordCard(
                                    hit = results.loanwords[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToLoanwords
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.SENTENCE_BUILD) && results.sentenceBuilding.isNotEmpty()) {
                            item(key = "hdr_sentence_build") {
                                SearchSectionHeader("Sentences", results.sentenceBuilding.size)
                            }
                            items(count = results.sentenceBuilding.size, key = { "sbd_$it" }) { idx ->
                                SearchSentenceBuildingCard(
                                    hit = results.sentenceBuilding[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToSentenceBuilding
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.DIALOGUES) && results.dialoguesPassages.isNotEmpty()) {
                            item(key = "hdr_dialogues") {
                                SearchSectionHeader("Dialogues", results.dialoguesPassages.size)
                            }
                            items(count = results.dialoguesPassages.size, key = { "dlg_$it" }) { idx ->
                                SearchDialogueCard(
                                    hit = results.dialoguesPassages[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToDialogueDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.QUIZ) && results.grammarQuiz.isNotEmpty()) {
                            item(key = "hdr_quiz") {
                                SearchSectionHeader("Quiz", results.grammarQuiz.size)
                            }
                            items(count = results.grammarQuiz.size, key = { "qiz_$it" }) { idx ->
                                SearchGrammarQuizCard(
                                    hit = results.grammarQuiz[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToGrammarQuiz
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.EAR_TRAINING) && results.earTraining.isNotEmpty()) {
                            item(key = "hdr_ear_training") {
                                SearchSectionHeader("Ear Training", results.earTraining.size)
                            }
                            items(count = results.earTraining.size, key = { "ear_$it" }) { idx ->
                                SearchEarTrainingCard(
                                    hit = results.earTraining[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToEarTraining
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.SAFETY_SIGNS) && results.safetySigns.isNotEmpty()) {
                            item(key = "hdr_safety_signs") {
                                SearchSectionHeader("Safety Signs", results.safetySigns.size)
                            }
                            items(count = results.safetySigns.size, key = { "sign_${results.safetySigns[it].sign.id}" }) { idx ->
                                SearchSafetySignCard(
                                    hit = results.safetySigns[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToSafetySign
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.REAL_LIFE_LABELS) && results.realLifeLabels.isNotEmpty()) {
                            item(key = "hdr_real_life_labels") {
                                SearchSectionHeader("Labels", results.realLifeLabels.size)
                            }
                            items(count = results.realLifeLabels.size, key = { "lbl_${results.realLifeLabels[it].document.id}" }) { idx ->
                                SearchRealLifeLabelCard(
                                    hit = results.realLifeLabels[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToRealLifeLabel
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.HELPLINES) && results.helplines.isNotEmpty()) {
                            item(key = "hdr_helplines") {
                                SearchSectionHeader("Helplines", results.helplines.size)
                            }
                            items(count = results.helplines.size, key = { "hlp_${results.helplines[it].entry.id}" }) { idx ->
                                SearchHelplineCard(
                                    hit = results.helplines[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToHelpline
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.VERB_TRANSFORMER) && results.verbTransformer.isNotEmpty()) {
                            item(key = "hdr_verb_transformer") {
                                SearchSectionHeader("Conjugation", results.verbTransformer.size)
                            }
                            items(count = results.verbTransformer.size, key = { "vtr_${results.verbTransformer[it].verb.id}" }) { idx ->
                                SearchVerbTransformerCard(
                                    hit = results.verbTransformer[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToVerbTransformer
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.PRONOUN_USAGE) && results.pronounUsage.isNotEmpty()) {
                            item(key = "hdr_pronoun_usage") {
                                SearchSectionHeader("Pronouns", results.pronounUsage.size)
                            }
                            items(count = results.pronounUsage.size, key = { "prn_${results.pronounUsage[it].chapter.number}" }) { idx ->
                                SearchPronounUsageCard(
                                    hit = results.pronounUsage[idx],
                                    query = effectiveQuery,
                                    onOpen = onNavigateToPronounUsageDetail
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.LISTENING) && results.listeningConversations.isNotEmpty()) {
                            item(key = "hdr_listening_convs") {
                                SearchSectionHeader("Listening", results.listeningConversations.size)
                            }
                            items(
                                count = results.listeningConversations.size,
                                key = { "lst_${results.listeningConversations[it].chapterNumber}_${results.listeningConversations[it].pageNumber}" }
                            ) { idx ->
                                SearchListeningConversationCard(
                                    hit = results.listeningConversations[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToListeningConversation
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.VOICE_SHADOWING) && results.voiceShadowing.isNotEmpty()) {
                            item(key = "hdr_voice_shadowing") {
                                SearchSectionHeader("Shadowing", results.voiceShadowing.size)
                            }
                            items(
                                count = results.voiceShadowing.size,
                                key = { "vsh_${results.voiceShadowing[it].passage.id}" }
                            ) { idx ->
                                SearchVoiceShadowingCard(
                                    hit = results.voiceShadowing[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToVoiceShadowing
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.CULTURE_INFO) && results.cultureInfo.isNotEmpty()) {
                            item(key = "hdr_culture_info") {
                                SearchSectionHeader("Culture & Information", results.cultureInfo.size)
                            }
                            items(
                                items = results.cultureInfo,
                                key = { "cult_${it.chapterNumber}" }
                            ) { hit ->
                                SearchCultureInfoCard(
                                    hit = hit,
                                    query = effectiveQuery,
                                    onOpen = { chNum ->
                                        SearchUsageStore.recordOpen(context, "culture:$chNum")
                                        onNavigateToCultureChapter(chNum)
                                    }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.SENTENCE_LIB) && results.sentenceLibrary.isNotEmpty()) {
                            item(key = "hdr_sentence_lib") {
                                SearchSectionHeader("Sentence Library", results.sentenceLibrary.size)
                            }
                            items(
                                items = results.sentenceLibrary,
                                key = { "slib_${it.id}" }
                            ) { hit ->
                                SearchSentenceLibraryCard(
                                    hit = hit,
                                    query = effectiveQuery,
                                    onOpen = { sid ->
                                        SearchUsageStore.recordOpen(context, "sentence:$sid")
                                        onNavigateToSentenceDetail(sid)
                                    }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.CONVERSATIONS) && results.conversations.isNotEmpty()) {
                            item(key = "hdr_conversations") {
                                SearchSectionHeader("Conversations", results.conversations.size)
                            }
                            items(
                                items = results.conversations,
                                key = { "conv_${it.id}" }
                            ) { hit ->
                                SearchConversationCard(
                                    hit = hit,
                                    query = effectiveQuery,
                                    onOpen = { cid ->
                                        SearchUsageStore.recordOpen(context, "conv:$cid")
                                        onNavigateToConversationDetail(cid)
                                    }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.VERB_COMBINATIONS) && results.verbCombinations.isNotEmpty()) {
                            item(key = "hdr_verb_combinations") {
                                SearchSectionHeader("Verb Combinations", results.verbCombinations.size)
                            }
                            items(
                                items = results.verbCombinations,
                                key = { "vc_${it.verbId}_g${it.grammarIndex}" }
                            ) { hit ->
                                SearchVerbCombinationCard(
                                    hit = hit,
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = { verbId, gIdx ->
                                        SearchUsageStore.recordOpen(context, "vcombo:${verbId}_$gIdx")
                                        onNavigateToVerbCombination(verbId, gIdx)
                                    }
                                )
                            }
                        }

                        if (showSection(DeepFilterTab.RELATED_WORDS) && results.relatedWords.isNotEmpty()) {
                            item(key = "hdr_related_words") {
                                SearchSectionHeader("Related Words (관계 있는)", results.relatedWords.size)
                            }
                            items(
                                items = results.relatedWords,
                                key = { "rel_${it.entry.number}" }
                            ) { hit ->
                                SearchRelatedWordCard(
                                    hit = hit,
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = { entryNumber ->
                                        SearchUsageStore.recordOpen(context, "related:$entryNumber")
                                        onNavigateToRelatedWords(entryNumber)
                                    }
                                )
                            }
                        }
                    }
                    }
                }
            }
        }
    }

    if (showRemindersDialog) {
        StudyRemindersDialog(
            enabled = remindersEnabled,
            perDay = remindersPerDay,
            hasPermission = hasNotificationPermission,
            dailyLessonsEnabled = dailyLessonsEnabled,
            onToggleEnabled = { next ->
                remindersEnabled = next
                StudyReminderScheduler.setEnabled(context, next)
            },
            onToggleDailyLessons = { next ->
                dailyLessonsEnabled = next
                StudyReminderScheduler.setDailyLessonsEnabled(context, next)
            },
            onRequestPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    StudyReminderScheduler.markPermissionPrompted(context)
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    hasNotificationPermission = StudyReminderScheduler.hasNotificationPermission(context)
                }
            },
            onDismiss = { showRemindersDialog = false }
        )
    }

    if (showThemeSheet) {
        ThemePickerSheet(
            selectedThemeId = selectedThemeId,
            onSelectTheme = { themeId -> viewModel.selectTheme(themeId) },
            onDismiss = { showThemeSheet = false }
        )
    }
    }
}
}
