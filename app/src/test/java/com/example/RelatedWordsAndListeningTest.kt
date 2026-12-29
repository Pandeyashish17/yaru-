package com.example

import android.app.Application
import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.RelatedWordFilter
import com.example.data.RelatedWordsRepository
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.navigation.SavedItemNavigator
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ListeningPracticeScreen
import com.example.ui.screens.ListeningTtsConversationScreen
import com.example.ui.screens.RelatedWordsScreen
import com.example.ui.screens.SearchScreen
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RelatedWordsAndListeningTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var context: Context

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        context = app
        StudyProgressStore.clearAll(context)
        RelatedWordsRepository.clearMemoryCacheForTest()
        context.getSharedPreferences("yaru_search_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        RelatedWordsRepository.clearMemoryCacheForTest()
        StudyProgressStore.clearAll(context)
        context.getSharedPreferences("yaru_search_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun homeScreen_removesConversationsFromFoundationsAndShowsRelatedWordsInOther() {
        val viewModel = GrammarViewModel(app)
        var relatedClicked = false

        composeRule.setContent {
            MaterialTheme {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToWords = {},
                    onNavigateToGrammar = {},
                    onNavigateToHangul = {},
                    onNavigateToBasicMeanings = {},
                    onNavigateToBatchim = {},
                    onNavigateToCounters = {},
                    onNavigateToBookMeanings = {},
                    onNavigateToBooks = {},
                    onNavigateToPhrases = {},
                    onNavigateToIrregularVerbs = {},
                    onNavigateToSaved = {},
                    onNavigateToSearch = {},
                    onNavigateToRelatedWords = { relatedClicked = true }
                )
            }
        }

        composeRule.onNodeWithTag("home_card_conversation_collections").assertDoesNotExist()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_study_list")
            .performScrollToNode(hasTestTag("home_card_related_words"))
        composeRule.onNodeWithTag("home_card_related_words").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue("Expected Related Words card to navigate", relatedClicked)
    }

    @Test
    fun relatedWordsRepository_parsesAll694AndBuildsValidQuizOptions() = runBlocking {
        val entries = RelatedWordsRepository.loadAll(context)
        assertEquals(694, entries.size)

        val collocations = RelatedWordsRepository.filterEntries(entries, RelatedWordFilter.COLLOCATIONS, "")
        val groups = RelatedWordsRepository.filterEntries(entries, RelatedWordFilter.CATEGORIES, "")
        assertTrue(collocations.isNotEmpty())
        assertTrue(groups.isNotEmpty())
        assertEquals(entries.size, collocations.size + groups.size)

        val byNum = RelatedWordsRepository.filterEntries(entries, RelatedWordFilter.ALL, "#39")
        assertTrue(byNum.any { it.number == 39 && it.correctAnswer.korean == "농업도구" })

        val sample = entries.first()
        val options = RelatedWordsRepository.generateQuizOptions(sample, entries, seed = 42L)
        assertEquals(4, options.size)
        assertEquals(4, options.map { it.korean }.distinct().size)
        assertTrue(options.any { it.korean == sample.correctAnswer.korean })

        assertEquals(
            "related_words",
            SavedItemNavigator.resolveRouteForItem(
                UniversalSavedItem(
                    id = "gwange:1",
                    sourceLabel = "관계 있는",
                    primaryKo = "풀다",
                    meaningEn = "to untie, solve, relieve"
                )
            )
        )
    }

    @Test
    fun relatedWordsScreen_studySearchAndQuizFlowWork() {
        composeRule.setContent {
            MaterialTheme {
                RelatedWordsScreen(onBackClick = {})
            }
        }

        composeRule.waitUntil(timeoutMillis = 8000L) {
            runCatching {
                composeRule.onNodeWithTag("related_words_item_1").assertExists()
                true
            }.getOrDefault(false)
        }

        // Blind mode toggle + tap to reveal
        composeRule.onNodeWithTag("related_words_blind_toggle_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("Tap to reveal connecting word & meanings")[0].assertExists()
        composeRule.onNodeWithTag("related_words_blind_toggle_btn").performClick()
        composeRule.waitForIdle()

        // Search by number / word
        composeRule.onNodeWithTag("related_words_search_input").performTextInput("농업도구")
        composeRule.waitUntil(timeoutMillis = 6000L) {
            runCatching {
                composeRule.onNodeWithTag("related_words_item_39").assertExists()
                true
            }.getOrDefault(false)
        }

        // Switch to Practice Quiz
        composeRule.onNodeWithTag("related_words_tab_quiz").performClick()
        composeRule.waitUntil(timeoutMillis = 6000L) {
            runCatching {
                composeRule.onNodeWithTag("related_quiz_option_0").assertExists()
                true
            }.getOrDefault(false)
        }

        composeRule.onNodeWithTag("related_quiz_option_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("related_quiz_next_btn").performScrollTo()
        composeRule.onNodeWithTag("related_quiz_next_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun listeningPractice_showsBottomTtsConversationsAndOpensTtsPlayer() {
        val viewModel = GrammarViewModel(app)
        var openedConvId by mutableStateOf<String?>(null)

        composeRule.setContent {
            MaterialTheme {
                val cid = openedConvId
                if (cid == null) {
                    ListeningPracticeScreen(
                        viewModel = viewModel,
                        onBackClick = {},
                        onOpenConversation = { _, _ -> },
                        onOpenTtsConversation = { openedConvId = it }
                    )
                } else {
                    ListeningTtsConversationScreen(
                        convId = cid,
                        viewModel = viewModel,
                        onBackClick = { openedConvId = null }
                    )
                }
            }
        }

        // Filter to locate conversation quickly in search
        composeRule.onNodeWithTag("listening_practice_search_input").performTextInput("처음 만나는")
        composeRule.waitUntil(timeoutMillis = 8000L) {
            runCatching {
                composeRule.onNodeWithTag("listening_tts_conversations_section").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("listening_practice_list")
            .performScrollToNode(hasTestTag("listening_tts_conv_card_conv_01"))
        composeRule.onNodeWithTag("listening_tts_conv_card_conv_01").performClick()
        composeRule.waitUntil(timeoutMillis = 8000L) {
            runCatching {
                composeRule.onNodeWithTag("listening_tts_play_btn").assertExists()
                true
            }.getOrDefault(false)
        }

        // Verify TTS player controls & dictation toggle render cleanly
        composeRule.onNodeWithTag("listening_tts_speed_0_75x").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("listening_tts_reveal_all_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("listening_tts_loop_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("listening_tts_conv_dictation_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("listening_tts_dictation_play_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun searchScreen_previousSearchesRenderInHorizontalScrollablePillsRow() {
        val viewModel = GrammarViewModel(app)
        viewModel.recordSearchQuery("hospital")
        viewModel.recordSearchQuery("culture")

        composeRule.setContent {
            MaterialTheme {
                SearchScreen(
                    viewModel = viewModel,
                    onNavigateToGrammarDetail = {},
                    onBackClick = {}
                )
            }
        }

        composeRule.onNodeWithTag("previous_searches_row").assertIsDisplayed()
        composeRule.onNodeWithTag("previous_searches_row")
            .performScrollToNode(hasTestTag("previous_search_item_hospital"))
        composeRule.onNodeWithTag("previous_search_item_culture").assertIsDisplayed()
        composeRule.onNodeWithTag("previous_search_item_hospital").assertIsDisplayed()
    }
}
