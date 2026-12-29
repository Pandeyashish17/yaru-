package com.example

import android.app.Application
import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.HomeWorkspaceStore
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.NavSessionState
import com.example.ui.screens.HomeScreen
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
class HomeScreenCategoriesTest {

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
    fun homeScreen_hasTopSectionFiveCategoriesNoSmartReviewAndContinuousNumbering() {
        val vm = GrammarViewModel(app)
        var cheatSheetClicked = false

        composeRule.setContent {
            MaterialTheme {
                HomeScreen(
                    viewModel = vm,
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
                    onNavigateToGrammarCheatSheet = { cheatSheetClicked = true }
                )
            }
        }

        HomeWorkspaceStore.recordActivity(context, "test_recent_1", "Grammar", "문법", "grammar")

        // Top section items exist, Smart Review and Continue are gone
        composeRule.onNodeWithTag("home_card_smart_review").assertDoesNotExist()
        composeRule.onNodeWithTag("home_continue_recent").assertDoesNotExist()
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasText("Recent"))
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasTestTag("home_card_hangul"))
        composeRule.onNodeWithTag("home_card_hangul").assertIsDisplayed()
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasTestTag("home_card_homework"))
        composeRule.onNodeWithTag("home_card_homework").assertIsDisplayed()
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasTestTag("home_card_grammar_cheat_sheet"))
        composeRule.onNodeWithTag("home_card_grammar_cheat_sheet").assertIsDisplayed().performClick()
        assertTrue("Expected Grammar Cheat Sheet click to navigate", cheatSheetClicked)
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasTestTag("home_card_dictionary"))
        composeRule.onNodeWithTag("home_card_dictionary").assertIsDisplayed()

        // All five categories exist in order
        val categories = listOf(
            "Essential Foundations",
            "Textbooks & Resources",
            "Practical Exercises",
            "Intermediate Grammar",
            "Vocabulary & Expressions"
        )
        categories.forEach { header ->
            composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasText(header))
        }

        // Antonyms (반대말) and Synonyms (비슷한말) appear as #41 and #42
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasText("Antonyms (반대말)"))
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasText("41"))
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasText("Synonyms (비슷한말)"))
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasText("42"))

        // Last card is #55 Korean Helplines & Scripts
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasText("55"))
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasTestTag("home_card_helplines"))

        // New section filters exist and work accurately
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasTestTag("home_tab_books"))
        composeRule.onNodeWithTag("home_tab_books").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasTestTag("home_card_books"))
        composeRule.onNodeWithTag("home_card_antonyms").assertDoesNotExist()

        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasTestTag("home_tab_vocab"))
        composeRule.onNodeWithTag("home_tab_vocab").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_study_list").performScrollToNode(hasTestTag("home_card_antonyms"))
        composeRule.onNodeWithTag("home_card_books").assertDoesNotExist()
    }
}
