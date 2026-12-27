package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.DailyVerbCombinationsRepository
import com.example.data.StudyProgressStore
import com.example.data.VerbEndingType
import com.example.data.VerbTransformerRepository
import com.example.ui.components.NavSessionState
import com.example.ui.screens.VerbTransformerScreen
import com.example.ui.theme.KoreanGrammarTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VerbPracticeFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        NavSessionState.clearAll()
        StudyProgressStore.remove(app, "verb_transformer_target_idx")
        StudyProgressStore.remove(app, "verb_transformer_target_ending")
    }

    @After
    fun tearDown() {
        NavSessionState.clearAll()
        StudyProgressStore.remove(app, "verb_transformer_target_idx")
        StudyProgressStore.remove(app, "verb_transformer_target_ending")
    }

    @Test
    fun expandedPracticeRound_draws15UniqueCardsFromThousandsOfCombinations() {
        val pool = DailyVerbCombinationsRepository.getExpandedPracticePool(app)
        assertTrue("Pool should contain 4,000+ cards, got ${pool.size}", pool.size >= 4000)

        val roundA = DailyVerbCombinationsRepository.buildPracticeRound(pool, seed = 0, roundSize = 15)
        val roundB = DailyVerbCombinationsRepository.buildPracticeRound(pool, seed = 1, roundSize = 15)

        assertEquals(15, roundA.size)
        assertEquals(15, roundA.map { it.id }.distinct().size)
        assertNotEquals(roundA.map { it.id }, roundB.map { it.id })

        roundA.forEach { card ->
            assertEquals(4, card.options.size)
            assertEquals(4, card.options.distinct().size)
            assertTrue(card.correctIndex in 0..3)
            assertEquals(card.answerKo, card.options[card.correctIndex])
        }
    }

    @Test
    fun verbTransformerScreen_hasNoModePickersOrReferenceTabAndSupportsFullRound() {
        composeRule.setContent {
            KoreanGrammarTheme(themeId = "obsidian_dark") {
                VerbTransformerScreen(onBackClick = {})
            }
        }

        composeRule.waitUntil(5000) {
            runCatching {
                composeRule.onNodeWithTag("verb_prompt_card").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        // Verify zero mode pickers or reference page tabs remain
        listOf("रूपान्तरण", "सबै", "अर्थ", "रूप बनाउनु", "सुनेर").forEach { removedLabel ->
            assertTrue(
                "Removed label '$removedLabel' should not appear in VerbTransformerScreen",
                composeRule.onAllNodesWithText(removedLabel, substring = false).fetchSemanticsNodes().isEmpty()
            )
        }

        // Directly on card 1 with Skip button visible
        composeRule.onNodeWithTag("verb_skip_btn").assertIsDisplayed()

        // Answer card 1 -> feedback card + score badge + Next button appear
        composeRule.onNodeWithTag("verb_option_0").performClick()
        composeRule.onNodeWithTag("verb_feedback_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("verb_score_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("verb_next_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("verb_next_btn").performClick()

        // Skip remaining 14 cards to reach round summary
        repeat(14) {
            composeRule.onNodeWithTag("verb_skip_btn").performClick()
        }

        composeRule.onNodeWithTag("verb_round_summary").assertIsDisplayed()
        composeRule.onNodeWithTag("verb_practice_again_btn").assertIsDisplayed()

        // Start a fresh round
        composeRule.onNodeWithTag("verb_practice_again_btn").performClick()
        composeRule.onNodeWithTag("verb_prompt_card").assertIsDisplayed()
        composeRule.onNodeWithTag("verb_skip_btn").assertIsDisplayed()
        composeRule.onNodeWithText("1 / 15").assertIsDisplayed()
    }

    @Test
    fun verbTransformerScreen_consumesDeepLinkTargetAndShowsItFirst() {
        val targetIdx = VerbTransformerRepository.verbs.indexOfFirst { it.id == "listen" }
        val targetVerb = VerbTransformerRepository.verbs[targetIdx]
        StudyProgressStore.putInt(app, "verb_transformer_target_idx", targetIdx)
        StudyProgressStore.putString(app, "verb_transformer_target_ending", VerbEndingType.FUTURE.name)

        composeRule.setContent {
            KoreanGrammarTheme(themeId = "obsidian_dark") {
                VerbTransformerScreen(onBackClick = {})
            }
        }

        composeRule.waitUntil(5000) {
            runCatching {
                composeRule.onNodeWithText(targetVerb.dictionary).assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        assertEquals(-1, StudyProgressStore.getInt(app, "verb_transformer_target_idx", -1))
        assertNull(StudyProgressStore.getStringOrNull(app, "verb_transformer_target_ending"))
    }
}
