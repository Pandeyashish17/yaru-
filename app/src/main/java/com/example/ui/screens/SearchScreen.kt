package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchResults
import com.example.data.SearchIntelligence
import com.example.data.SearchSortMode
import com.example.data.SearchUsageStore
import com.example.data.StudyProgressStore
import com.example.data.UnifiedSearchResult
import androidx.compose.foundation.clickable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.rounded.Sort
import com.example.model.GrammarItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.CuteSearchLoader
import com.example.ui.components.LongPressSaveTip
import com.example.ui.components.SearchAddressTermsChapterCard
import com.example.ui.components.SearchAntonymCard
import com.example.ui.components.SearchAuxiliaryVerbsChapterCard
import com.example.ui.components.SearchBasicMeaningCard
import com.example.ui.components.SearchBatchimCard
import com.example.ui.components.SearchBookPdfCard
import com.example.ui.components.SearchBookWordCard
import com.example.ui.components.SearchCollocationCard
import com.example.ui.components.SearchConfusingGrammarCard
import com.example.ui.components.SearchCounterCard
import com.example.ui.components.SearchDemonstrativeCard
import com.example.ui.components.SearchDialogueCard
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
import com.example.ui.components.SearchShortenedWordCard
import com.example.ui.components.SearchSpacingRuleCard
import com.example.ui.components.SearchSpeechLevelCard
import com.example.ui.components.SearchSpokenFillersChapterCard
import com.example.ui.components.SearchStudyWordCard
import com.example.ui.components.SearchSurvivalGuideCard
import com.example.ui.components.SearchSynonymCard
import com.example.ui.components.SearchTenseChapterCard
import com.example.ui.components.SearchTextingShorthandCard
import com.example.ui.components.SearchVerbTransformerCard
import com.example.ui.components.SearchVoiceShadowingCard
import com.example.ui.components.SearchWordCard
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

private enum class DeepFilterTab(val label: String) {
    ALL("All"),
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
    COLLOCATIONS("Collocations"),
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
    SENTENCE_LIB("Sentence Lib")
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
    onNavigateToCollocationDetail: (String, Int) -> Unit = { _, _ -> },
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
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isDark = LocalExtendedColors.current.isDark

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

    var query by remember { mutableStateOf("") }
    var committedQuery by remember { mutableStateOf("") }
    var isWaitingDebounce by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf(DeepSearchResults()) }
    var selectedTab by remember { mutableStateOf(DeepFilterTab.ALL) }
    var sortMode by remember { mutableStateOf(SearchUsageStore.getSortMode(context)) }
    var showSortMenu by remember { mutableStateOf(false) }
    var isSearchFocused by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        viewModel.ensureGrammarLoaded()
        viewModel.ensureAllExtendedWordsLoaded()
        StudyProgressStore.remove(context, "search_query")
        StudyProgressStore.remove(context, "search_committed_query")
        StudyProgressStore.remove(context, "search_selected_tab")
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    // Pre-warm search indexes in background while user views discovery or types
    LaunchedEffect(
        allWords.size,
        allGrammar.size,
        everydayWords.size,
        antonyms.size,
        synonyms.size,
        homonyms.size,
        multiMeanings.size,
        extendedVerbs.size
    ) {
        try {
            DeepSearchEngine.warmUp(
                context = context,
                allVocabulary = allWords,
                allGrammar = allGrammar,
                everydayWordsInput = everydayWords,
                antonymsInput = antonyms,
                synonymsInput = synonyms,
                homonymsInput = homonyms,
                multiMeaningsInput = multiMeanings,
                extendedVerbsInput = extendedVerbs
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    // 2-second debounce before running full persistent deep search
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
            delay(2000L)
            committedQuery = trimmed
            isWaitingDebounce = false
            viewModel.recordSearchQuery(trimmed)
        }
    }

    // Execute full Deep Research across all study datasets (excluding 120-book PDF Library)
    LaunchedEffect(committedQuery, sortMode, allWords.size, allGrammar.size) {
        if (committedQuery.isBlank()) {
            isSearching = false
            results = DeepSearchResults()
            return@LaunchedEffect
        }
        isSearching = true
        try {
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
                sortMode = sortMode
            )
            results = searchOutput
        } catch (e: CancellationException) {
            throw e
        } finally {
            isSearching = false
        }
    }

    fun commitQueryImmediately(target: String, hideIme: Boolean = true) {
        val trimmed = target.trim()
        if (trimmed.isNotEmpty()) {
            query = trimmed
            isWaitingDebounce = false
            committedQuery = trimmed
            viewModel.recordSearchQuery(trimmed)
            if (hideIme) keyboardController?.hide()
        }
    }

    fun clearSearchState() {
        query = ""
        committedQuery = ""
        isWaitingDebounce = false
        isSearching = false
        results = DeepSearchResults()
        selectedTab = DeepFilterTab.ALL
        StudyProgressStore.remove(context, "search_query")
        StudyProgressStore.remove(context, "search_committed_query")
        StudyProgressStore.remove(context, "search_selected_tab")
    }

    val categoryNameMap = remember(categories) {
        categories.associate { it.id to "${it.koreanTitle} • ${it.nepaliTitle}" }
    }
    val latestWordMap = remember(allWords) { allWords.associateBy { it.id } }
    val latestGrammarMap = remember(allGrammar) { allGrammar.associateBy { it.id } }

    val availableTabs = remember(results) {
        buildList {
            add(DeepFilterTab.ALL to (results.allRankedResults.size.takeIf { it > 0 } ?: results.totalCount))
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
            if (results.confusingGrammar.isNotEmpty()) add(DeepFilterTab.CONFUSING to results.confusingGrammar.size)
            if (results.tenseChapters.isNotEmpty()) add(DeepFilterTab.TENSE to results.tenseChapters.size)
            if (results.questionChapters.isNotEmpty()) add(DeepFilterTab.QUESTIONS to results.questionChapters.size)
            if (results.particleChapters.isNotEmpty()) add(DeepFilterTab.PARTICLES to results.particleChapters.size)
            if (results.negationChapters.isNotEmpty()) add(DeepFilterTab.NEGATION to results.negationChapters.size)
            if (results.honorificChapters.isNotEmpty()) add(DeepFilterTab.HONORIFICS to results.honorificChapters.size)
            if (results.spokenFillersChapters.isNotEmpty()) add(DeepFilterTab.FILLERS to results.spokenFillersChapters.size)
            if (results.mimeticIdiomsChapters.isNotEmpty()) add(DeepFilterTab.MIMETIC to results.mimeticIdiomsChapters.size)
            if (results.indirectSpeechChapters.isNotEmpty()) add(DeepFilterTab.INDIRECT_SPEECH to results.indirectSpeechChapters.size)
            if (results.nuanceEndingsChapters.isNotEmpty()) add(DeepFilterTab.NUANCE_ENDINGS to results.nuanceEndingsChapters.size)
            if (results.auxiliaryVerbsChapters.isNotEmpty()) add(DeepFilterTab.AUXILIARY_VERBS to results.auxiliaryVerbsChapters.size)
            if (results.addressTermsChapters.isNotEmpty()) add(DeepFilterTab.ADDRESS_TERMS to results.addressTermsChapters.size)
            if (results.passiveCausativeItems.isNotEmpty()) add(DeepFilterTab.PASSIVE_CAUSATIVE to results.passiveCausativeItems.size)
            if (results.survivalGuides.isNotEmpty()) add(DeepFilterTab.SURVIVAL to results.survivalGuides.size)
            if (results.textingShorthand.isNotEmpty()) add(DeepFilterTab.TEXTING_SHORTHAND to results.textingShorthand.size)
            if (results.proverbs.isNotEmpty()) add(DeepFilterTab.PROVERBS to results.proverbs.size)
            if (results.adverbs.isNotEmpty()) add(DeepFilterTab.ADVERBS to results.adverbs.size)
            if (results.connectors.isNotEmpty()) add(DeepFilterTab.CONNECTORS to results.connectors.size)
            if (results.speechLevels.isNotEmpty()) add(DeepFilterTab.SPEECH_LEVELS to results.speechLevels.size)
            if (results.shortenedWords.isNotEmpty()) add(DeepFilterTab.SHORTENED to results.shortenedWords.size)
            if (results.hanjaRoots.isNotEmpty()) add(DeepFilterTab.HANJA to results.hanjaRoots.size)
            if (results.collocations.isNotEmpty()) add(DeepFilterTab.COLLOCATIONS to results.collocations.size)
            if (results.spacingRules.isNotEmpty()) add(DeepFilterTab.SPACING to results.spacingRules.size)
            if (results.nounModifying.isNotEmpty()) add(DeepFilterTab.NOUN_MOD to results.nounModifying.size)
            if (results.demonstratives.isNotEmpty()) add(DeepFilterTab.DEMONSTRATIVES to results.demonstratives.size)
            if (results.loanwords.isNotEmpty()) add(DeepFilterTab.LOANWORDS to results.loanwords.size)
            if (results.sentenceBuilding.isNotEmpty()) add(DeepFilterTab.SENTENCE_BUILD to results.sentenceBuilding.size)
            if (results.dialoguesPassages.isNotEmpty()) add(DeepFilterTab.DIALOGUES to results.dialoguesPassages.size)
            if (results.grammarQuiz.isNotEmpty()) add(DeepFilterTab.QUIZ to results.grammarQuiz.size)
            if (results.earTraining.isNotEmpty()) add(DeepFilterTab.EAR_TRAINING to results.earTraining.size)
            if (results.safetySigns.isNotEmpty()) add(DeepFilterTab.SAFETY_SIGNS to results.safetySigns.size)
            if (results.realLifeLabels.isNotEmpty()) add(DeepFilterTab.REAL_LIFE_LABELS to results.realLifeLabels.size)
            if (results.helplines.isNotEmpty()) add(DeepFilterTab.HELPLINES to results.helplines.size)
            if (results.verbTransformer.isNotEmpty()) add(DeepFilterTab.VERB_TRANSFORMER to results.verbTransformer.size)
            if (results.pronounUsage.isNotEmpty()) add(DeepFilterTab.PRONOUN_USAGE to results.pronounUsage.size)
            if (results.listeningConversations.isNotEmpty()) add(DeepFilterTab.LISTENING to results.listeningConversations.size)
            if (results.voiceShadowing.isNotEmpty()) add(DeepFilterTab.VOICE_SHADOWING to results.voiceShadowing.size)
            if (results.cultureInfo.isNotEmpty()) add(DeepFilterTab.CULTURE_INFO to results.cultureInfo.size)
            if (results.sentenceLibrary.isNotEmpty()) add(DeepFilterTab.SENTENCE_LIB to results.sentenceLibrary.size)
        }
    }

    LaunchedEffect(availableTabs, results.query) {
        if (results.query.isNotEmpty() && availableTabs.none { it.first == selectedTab }) {
            selectedTab = DeepFilterTab.ALL
        }
    }

    val effectiveQuery = results.query
    val trimmedQuery = query.trim()
    val isLoading = isWaitingDebounce || isSearching
    val deepResultsReadyForCurrentQuery =
        effectiveQuery.isNotEmpty() &&
            effectiveQuery.equals(trimmedQuery, ignoreCase = true) &&
            !isWaitingDebounce &&
            !isSearching

    val bodyPhase = when {
        trimmedQuery.isEmpty() -> SearchBodyPhase.DISCOVERY
        !deepResultsReadyForCurrentQuery -> SearchBodyPhase.LOADING
        results.totalCount == 0 -> SearchBodyPhase.EMPTY
        else -> SearchBodyPhase.RESULTS
    }

    val bgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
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
                    onClick = onBackClick,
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
                                onValueChange = { query = it },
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
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("search_sort_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sort,
                                contentDescription = "Sort results",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = sortMode.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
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
                                    sortMode = mode
                                    SearchUsageStore.setSortMode(context, mode)
                                    showSortMenu = false
                                },
                                modifier = Modifier.testTag("search_sort_${mode.name.lowercase()}")
                            )
                        }
                    }
                }

                LazyRow(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 6.dp, end = 16.dp, top = 2.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(availableTabs, key = { it.first.name }) { (tab, count) ->
                        SearchFilterPill(
                            label = "${tab.label} $count",
                            isSelected = selectedTab == tab,
                            onClick = {
                                selectedTab = tab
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
                    CuteSearchLoader()
                }

                SearchBodyPhase.EMPTY -> {
                    SearchEmptyResultsView(
                        query = effectiveQuery,
                        onClearQuery = { clearSearchState() }
                    )
                }

                SearchBodyPhase.RESULTS -> {
                    val activeItemCount = if (selectedTab == DeepFilterTab.ALL) {
                        results.allRankedResults.size
                    } else {
                        results.totalCount
                    }
                    val resultsListState = rememberPersistentLazyListState(
                        key = "search_results_${effectiveQuery}_${selectedTab.name}",
                        isReady = activeItemCount > 0,
                        itemCount = activeItemCount
                    )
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
                        if (selectedTab == DeepFilterTab.ALL) {
                            item(key = "hdr_all_results") {
                                SearchSectionHeader("All Results", results.allRankedResults.size)
                            }
                            items(
                                items = results.allRankedResults,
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
                                    is UnifiedSearchResult.Collocation -> SearchCollocationCard(
                                        hit = res.hit,
                                        query = effectiveQuery,
                                        onSpeak = { viewModel.speakKorean(it) },
                                        onOpen = onNavigateToCollocationDetail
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
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                                .clickable {
                                                    SearchUsageStore.recordOpen(context, "culture:${hit.chapterNumber}")
                                                    onNavigateToCultureChapter(hit.chapterNumber)
                                                }
                                                .testTag("search_culture_${hit.chapterNumber}")
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                                Text(
                                                    text = "Chapter ${hit.chapterNumber} · ${hit.title}",
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val sub = listOf(hit.titleNepali, hit.titleEnglish).filter { it.isNotBlank() }.joinToString(" · ")
                                                if (sub.isNotBlank()) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = sub,
                                                        fontSize = 12.5.sp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                if (hit.snippet.isNotBlank()) {
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = hit.snippet,
                                                        fontSize = 13.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        lineHeight = 18.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    is UnifiedSearchResult.SentenceLibrary -> {
                                        val hit = res.hit
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                                .clickable {
                                                    SearchUsageStore.recordOpen(context, "sentence:${hit.id}")
                                                    onNavigateToSentenceDetail(hit.id)
                                                }
                                                .testTag("search_sentence_${hit.id}")
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                                Text(
                                                    text = hit.korean,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (hit.nepali.isNotBlank()) {
                                                    Spacer(modifier = Modifier.height(3.dp))
                                                    Text(
                                                        text = hit.nepali,
                                                        fontSize = 13.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                        fun showSection(tab: DeepFilterTab): Boolean = selectedTab == tab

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

                        if (showSection(DeepFilterTab.COLLOCATIONS) && results.collocations.isNotEmpty()) {
                            item(key = "hdr_collocations") {
                                SearchSectionHeader("Collocations", results.collocations.size)
                            }
                            items(count = results.collocations.size, key = { "col_$it" }) { idx ->
                                SearchCollocationCard(
                                    hit = results.collocations[idx],
                                    query = effectiveQuery,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onOpen = onNavigateToCollocationDetail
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
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                        .clickable {
                                            SearchUsageStore.recordOpen(context, "culture:${hit.chapterNumber}")
                                            onNavigateToCultureChapter(hit.chapterNumber)
                                        }
                                        .testTag("search_culture_${hit.chapterNumber}")
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                        Text(
                                            text = "Chapter ${hit.chapterNumber} · ${hit.title}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val sub = listOf(hit.titleNepali, hit.titleEnglish).filter { it.isNotBlank() }.joinToString(" · ")
                                        if (sub.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = sub,
                                                fontSize = 12.5.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (hit.snippet.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = hit.snippet,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                lineHeight = 18.sp
                                            )
                                        }
                                    }
                                }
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
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                        .clickable {
                                            SearchUsageStore.recordOpen(context, "sentence:${hit.id}")
                                            onNavigateToSentenceDetail(hit.id)
                                        }
                                        .testTag("search_sentence_${hit.id}")
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                        Text(
                                            text = hit.korean,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (hit.nepali.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = hit.nepali,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                        }
                        }
                    }
                    }
                }
            }
        }
    }
    }
}
}
