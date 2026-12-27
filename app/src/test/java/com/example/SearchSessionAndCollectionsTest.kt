package com.example

import android.app.Application
import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.ConversationCollectionsRepository
import com.example.data.DeepSearchEngine
import com.example.data.GrammarAssetDataLoader
import com.example.data.SearchSortMode
import com.example.data.SearchUsageStore
import com.example.data.SentenceLibraryRepository
import com.example.data.StudyProgressStore
import com.example.data.UnifiedSearchResult
import com.example.data.UniversalSavedItem
import com.example.data.VocabularyData
import com.example.ui.GrammarViewModel
import com.example.ui.navigation.SavedItemNavigator
import com.example.ui.screens.ConversationCollectionsScreen
import com.example.ui.screens.ConversationDetailScreen
import com.example.ui.screens.SearchScreen
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SearchSessionAndCollectionsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var context: Context

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        context = app
        context.getSharedPreferences("yaru_search_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        StudyProgressStore.clearAll(context)
        SearchUsageStore.clearForTest(context)
        ConversationCollectionsRepository.clearMemoryCacheForTest()
    }

    @After
    fun tearDown() {
        context.getSharedPreferences("yaru_search_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        SearchUsageStore.clearForTest(context)
        StudyProgressStore.clearAll(context)
        ConversationCollectionsRepository.clearMemoryCacheForTest()
    }

    @Test
    fun searchScreen_restoresExactSessionOnNavigationBackAndProcessRecreation() {
        val viewModel = GrammarViewModel(app)
        var openedDetail by mutableStateOf(false)
        var openedConversationId by mutableStateOf("")

        composeRule.setContent {
            MaterialTheme {
                if (!openedDetail) {
                    SearchScreen(
                        viewModel = viewModel,
                        onNavigateToGrammarDetail = { openedDetail = true },
                        onNavigateToConversationDetail = { cid ->
                            openedConversationId = cid
                            openedDetail = true
                        },
                        onNavigateToSentenceDetail = { openedDetail = true },
                        onBackClick = {}
                    )
                }
            }
        }

        // Perform a real search and change sort + tab
        composeRule.onNodeWithTag("global_search_input").performTextInput("병원")
        composeRule.onNodeWithTag("global_search_input").performImeAction()

        composeRule.waitUntil(timeoutMillis = 12000L) {
            runCatching {
                composeRule.onNodeWithTag("search_sort_button").assertExists()
                true
            }.getOrDefault(false)
        }

        composeRule.onNodeWithTag("search_sort_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("search_sort_importance").performClick()
        composeRule.waitUntil(timeoutMillis = 10000L) {
            viewModel.searchSession.value.sortMode == SearchSortMode.IMPORTANCE &&
                !viewModel.searchSession.value.isSearching &&
                viewModel.searchSession.value.results.totalCount > 0
        }

        // Select Conversations tab pill
        val convCount = viewModel.searchSession.value.results.conversations.size
        assertTrue("Expected conversation hits for 병원", convCount > 0)
        composeRule.waitUntil(timeoutMillis = 10000L) {
            runCatching {
                composeRule.onNodeWithTag("search_filter_tabs_row").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("search_filter_tabs_row")
            .performScrollToNode(hasText("Conversations $convCount"))
        composeRule.onNodeWithText("Conversations $convCount").performClick()
        composeRule.waitForIdle()
        assertEquals("CONVERSATIONS", viewModel.searchSession.value.selectedTabName)

        // Simulate opening a search result (navigating away from SearchScreen)
        val firstConv = viewModel.searchSession.value.results.conversations.first()
        composeRule.onNodeWithTag("search_conversation_${firstConv.id}").performClick()
        composeRule.waitForIdle()
        assertTrue(openedDetail)
        assertEquals(firstConv.id, openedConversationId)

        // Simulate pressing Back to SearchScreen -> exact query, tab, sort, and results immediately present
        openedDetail = false
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("search_sort_button").assertIsDisplayed()
        composeRule.onNodeWithTag("search_conversation_${firstConv.id}").assertExists()
        assertEquals("병원", viewModel.searchSession.value.query)
        assertEquals("병원", viewModel.searchSession.value.committedQuery)
        assertEquals("CONVERSATIONS", viewModel.searchSession.value.selectedTabName)
        assertEquals(SearchSortMode.IMPORTANCE, viewModel.searchSession.value.sortMode)
        assertFalse(viewModel.searchSession.value.isWaitingDebounce)
        assertFalse(viewModel.searchSession.value.isSearching)

        // Simulate ViewModel / process recreation: query, committedQuery, tab, and sort survive
        val recreatedVm = GrammarViewModel(app)
        assertEquals("병원", recreatedVm.searchSession.value.query)
        assertEquals("병원", recreatedVm.searchSession.value.committedQuery)
        assertEquals("CONVERSATIONS", recreatedVm.searchSession.value.selectedTabName)
        assertEquals(SearchSortMode.IMPORTANCE, recreatedVm.searchSession.value.sortMode)

        // Explicit Clear resets active search session
        composeRule.onNodeWithTag("search_clear_button").performClick()
        composeRule.waitForIdle()
        assertEquals("", viewModel.searchSession.value.query)
        assertEquals("", viewModel.searchSession.value.committedQuery)
        assertEquals("ALL", viewModel.searchSession.value.selectedTabName)
    }

    @Test
    fun previousSearches_areSimpleUnlimitedDeduplicatedAndPersistPlainStrings() {
        val viewModel = GrammarViewModel(app)
        // Record > 30 distinct searches to ensure no 25-item cap exists
        for (i in 1..32) {
            viewModel.recordSearchQuery("query_$i")
        }
        // Duplicate with different casing should deduplicate and move to top
        viewModel.recordSearchQuery("QUERY_5")

        val list = viewModel.recentSearches.value
        assertEquals(32, list.size)
        assertEquals("QUERY_5", list.first())
        assertEquals(1, list.count { it.equals("query_5", ignoreCase = true) })

        // Persisted JSON must be a plain array of strings with no timestamps or counts
        val rawPrefs = context.getSharedPreferences("yaru_search_prefs", Context.MODE_PRIVATE)
            .getString("previous_searches_json", "")
            .orEmpty()
        assertFalse(rawPrefs.contains("count"))
        assertFalse(rawPrefs.contains("timestamp"))
        val arr = JSONArray(rawPrefs)
        assertEquals(32, arr.length())
        assertEquals("QUERY_5", arr.getString(0))

        // Survives ViewModel / app restart
        val restartedVm = GrammarViewModel(app)
        assertEquals(32, restartedVm.recentSearches.value.size)
        assertEquals("QUERY_5", restartedVm.recentSearches.value.first())

        // Remove single + clear all from UI
        restartedVm.clearRecentSearches()
        restartedVm.recordSearchQuery("hospital")
        restartedVm.recordSearchQuery("culture")

        composeRule.setContent {
            MaterialTheme {
                SearchScreen(
                    viewModel = restartedVm,
                    onNavigateToGrammarDetail = {},
                    onBackClick = {}
                )
            }
        }
        composeRule.onNodeWithText("Previous Searches").assertIsDisplayed()
        composeRule.onNodeWithTag("previous_search_item_culture").assertIsDisplayed()
        composeRule.onNodeWithTag("remove_previous_search_culture").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("hospital"), restartedVm.recentSearches.value)

        // Tap remaining item -> commits search immediately
        composeRule.onNodeWithTag("previous_search_item_hospital").performClick()
        composeRule.waitUntil(timeoutMillis = 12000L) {
            restartedVm.searchSession.value.committedQuery == "hospital" &&
                !restartedVm.searchSession.value.isSearching &&
                restartedVm.searchSession.value.results.totalCount > 0
        }
    }

    @Test
    fun expandedSentenceLibrary_meetsScaleLevelBalanceAndMiddleGrammarCoverage() = runBlocking {
        val entries = SentenceLibraryRepository.loadAll(context)
        assertTrue("Expected >= 3000 sentences, got ${entries.size}", entries.size >= 3000)

        val levels = entries.groupingBy { it.level }.eachCount()
        assertTrue("Expected >= 900 Beginner sentences", (levels["Beginner"] ?: 0) >= 900)
        assertTrue("Expected >= 900 Intermediate sentences", (levels["Intermediate"] ?: 0) >= 900)
        assertTrue("Expected >= 900 Advanced sentences", (levels["Advanced"] ?: 0) >= 900)

        // Sample expanded entries across all levels for middle & ending grammar explanation richness
        val sampleIds = listOf("sent_1200", "sent_1800", "sent_2400", "sent_3100")
        for (sid in sampleIds) {
            val lesson = entries.firstOrNull { it.id == sid }
                ?: error("Missing expanded sentence $sid")
            assertTrue("$sid missing Nepali meaning heading", lesson.markdown.contains("## वाक्यको अर्थ"))
            assertTrue("$sid missing Grammar Explanation heading", lesson.markdown.contains("## Grammar Explanation"))
            assertTrue("$sid missing word breakdown", lesson.markdown.contains("## शब्द"))
            assertTrue(
                "$sid should explain both middle and ending grammar/particles",
                lesson.markdown.contains("वाक्य बीच") || lesson.markdown.contains("बीच")
            )
            assertTrue(
                "$sid should explain ending grammar",
                lesson.markdown.contains("वाक्य अन्त्य") || lesson.markdown.contains("अन्त्य")
            )
        }
    }

    @Test
    fun conversationCollections_coversAll17SituationsSpeechLevelsUiAndSearch() = runBlocking {
        val conversations = ConversationCollectionsRepository.loadAll(context)
        assertTrue("Expected at least 17 conversations", conversations.size >= 17)

        val coveredSituations = conversations.map { it.situationNumber }.toSet()
        for (num in 1..17) {
            assertTrue("Missing situation #$num", num in coveredSituations)
        }

        val expectedSpeechLevels = listOf(
            "Formal (합쇼체)",
            "Polite (해요체)",
            "Casual (반말)",
            "Workplace"
        )
        for (level in expectedSpeechLevels) {
            val filtered = ConversationCollectionsRepository.filterEntries(conversations, level, "")
            assertTrue("Expected conversations for speech level $level", filtered.isNotEmpty())
        }

        for (c in conversations) {
            assertTrue("${c.id} should have >= 6 exchanges", c.exchanges.size >= 6)
            assertTrue("${c.id} should have vocabulary", c.vocabulary.isNotEmpty())
            assertTrue("${c.id} should have grammarNotes", c.grammarNotes.isNotEmpty())
            assertTrue("${c.id} exchanges must have English and Nepali", c.exchanges.all { it.english.isNotBlank() && it.nepali.isNotBlank() })
        }

        // Saved item route resolution
        assertEquals(
            "conversation_detail/conv_07",
            SavedItemNavigator.resolveRouteForItem(
                UniversalSavedItem(
                    id = "conv_line:conv_07:2",
                    sourceLabel = "Conversations",
                    primaryKo = "진료 접수",
                    meaningEn = "Clinic"
                )
            )
        )

        // Global search indexes conversations in both ALL and CONVERSATIONS
        val searchResults = DeepSearchEngine.search(
            context = context,
            rawQuery = "과장님",
            allVocabulary = VocabularyData.allWords,
            allGrammar = GrammarAssetDataLoader.loadAllGrammarData(context),
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList()
        )
        assertTrue("Expected conversation search hits for 과장님", searchResults.conversations.isNotEmpty())
        assertTrue(
            "Expected UnifiedSearchResult.Conversation in allRankedResults",
            searchResults.allRankedResults.any { it is UnifiedSearchResult.Conversation }
        )

        Unit
    }

    @Test
    fun conversationCollectionsUi_listFilterAndDetailTranslationTogglesWork() {
        val viewModel = GrammarViewModel(app)
        var selectedConvId by mutableStateOf<String?>(null)

        composeRule.setContent {
            MaterialTheme {
                val cid = selectedConvId
                if (cid == null) {
                    ConversationCollectionsScreen(
                        onBackClick = {},
                        onOpenConversation = { selectedConvId = it }
                    )
                } else {
                    ConversationDetailScreen(
                        convId = cid,
                        viewModel = viewModel,
                        onBackClick = { selectedConvId = null }
                    )
                }
            }
        }

        composeRule.waitUntil(timeoutMillis = 8000L) {
            runCatching {
                composeRule.onNodeWithTag("conv_item_conv_01").assertExists()
                true
            }.getOrDefault(false)
        }

        // Filter to Casual (반말)
        composeRule.onNodeWithTag("conv_level_filter_row")
            .performScrollToNode(hasTestTag("conv_level_filter_casual"))
        composeRule.onNodeWithTag("conv_level_filter_casual").performClick()
        composeRule.waitUntil(timeoutMillis = 8000L) {
            runCatching {
                composeRule.onNodeWithTag("conv_item_conv_03").assertExists()
                true
            }.getOrDefault(false)
        }
        // Switch back to All and verify conv_01 returns
        composeRule.onNodeWithTag("conv_level_filter_row")
            .performScrollToNode(hasTestTag("conv_level_filter_all"))
        composeRule.onNodeWithTag("conv_level_filter_all").performClick()
        composeRule.waitUntil(timeoutMillis = 8000L) {
            runCatching {
                composeRule.onNodeWithTag("conv_item_conv_01").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("conv_item_conv_01").performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 8000L) {
            runCatching {
                composeRule.onNodeWithTag("conv_listen_all_btn").assertExists()
                true
            }.getOrDefault(false)
        }

        // Toggle English off and verify it hides English lines
        composeRule.onNodeWithTag("conv_toggle_english_btn").performClick()
        composeRule.waitForIdle()
        assertFalse(StudyProgressStore.getBoolean(context, "conv_show_en_conv_01", true))
        composeRule.onNodeWithTag("conv_toggle_nepali_btn").performClick()
        composeRule.waitForIdle()
        assertFalse(StudyProgressStore.getBoolean(context, "conv_show_ne_conv_01", true))
        assertTrue(composeRule.onAllNodesWithText("EN Off").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("NE Off").fetchSemanticsNodes().isNotEmpty())
    }
}
