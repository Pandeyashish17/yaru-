package com.example

import android.app.Application
import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.NavSessionState
import com.example.ui.screens.BasicMeaningsCategoriesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.WordCategoriesScreen
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OthersAndBasicMeaningsCleanupTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var context: Context

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        context = app
        StudyProgressStore.clearAll(context)
        NavSessionState.clearAll()
    }

    @After
    fun tearDown() {
        NavSessionState.clearAll()
        StudyProgressStore.clearAll(context)
    }

    @Test
    fun basicMeanings_excludesBatchimAndExtendedVocabulary() {
        val viewModel = GrammarViewModel(app)
        composeRule.setContent {
            MaterialTheme {
                BasicMeaningsCategoriesScreen(
                    viewModel = viewModel,
                    onSelectBasicMeaningCategory = {},
                    onSelectWordCategory = {},
                    onNavigateToSearch = {},
                    onBackClick = {}
                )
            }
        }
        composeRule.waitForIdle()

        val removedTags = listOf(
            "basic_category_card_batchim",
            "category_card_everyday_words",
            "category_card_antonyms",
            "category_card_synonyms",
            "category_card_verbs",
            "category_card_homonyms",
            "category_card_multi_meanings",
            "category_card_counters"
        )
        removedTags.forEach { tag ->
            composeRule.onNodeWithTag(tag).assertDoesNotExist()
        }
    }

    @Test
    fun wordCategories_excludesExtendedVocabulary() {
        val viewModel = GrammarViewModel(app)
        composeRule.setContent {
            MaterialTheme {
                WordCategoriesScreen(
                    viewModel = viewModel,
                    onSelectCategory = {},
                    onNavigateToBasicMeanings = {},
                    onNavigateToSearch = {},
                    onBackClick = {}
                )
            }
        }
        composeRule.waitForIdle()

        val removedTags = listOf(
            "category_card_everyday_words",
            "category_card_antonyms",
            "category_card_synonyms",
            "category_card_verbs",
            "category_card_homonyms",
            "category_card_multi_meanings",
            "category_card_counters"
        )
        removedTags.forEach { tag ->
            composeRule.onNodeWithTag(tag).assertDoesNotExist()
        }
    }

    @Test
    fun homeOthers_showsAndNavigatesToMovedVocabularyShortcuts() {
        val viewModel = GrammarViewModel(app)
        val clicked = mutableSetOf<String>()

        composeRule.setContent {
            MaterialTheme {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToWords = {},
                    onNavigateToGrammar = {},
                    onNavigateToHangul = {},
                    onNavigateToBasicMeanings = {},
                    onNavigateToBatchim = {},
                    onNavigateToCounters = { clicked.add("counters") },
                    onNavigateToBookMeanings = {},
                    onNavigateToBooks = {},
                    onNavigateToPhrases = {},
                    onNavigateToIrregularVerbs = {},
                    onNavigateToSaved = {},
                    onNavigateToSearch = {},
                    onNavigateToEverydayWords = { clicked.add("everyday") },
                    onNavigateToAntonyms = { clicked.add("antonyms") },
                    onNavigateToSynonyms = { clicked.add("synonyms") },
                    onNavigateToMultiMeanings = { clicked.add("multi") },
                    onNavigateToHomonyms = { clicked.add("homonyms") }
                )
            }
        }

        composeRule.onNodeWithTag("home_tab_other").performClick()
        composeRule.waitForIdle()

        val expectedCards = listOf(
            "home_card_everyday_words" to "everyday",
            "home_card_counters" to "counters",
            "home_card_antonyms" to "antonyms",
            "home_card_synonyms" to "synonyms",
            "home_card_multi_meanings" to "multi",
            "home_card_homonyms" to "homonyms"
        )

        expectedCards.forEach { (tag, key) ->
            composeRule.onNodeWithTag("home_study_list")
                .performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).assertIsDisplayed().performClick()
            composeRule.waitForIdle()
            assertTrue("Expected $tag to trigger callback", key in clicked)
        }
    }
}
