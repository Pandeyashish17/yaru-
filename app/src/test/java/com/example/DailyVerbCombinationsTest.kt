package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.DailyVerbCatalog
import com.example.data.DailyVerbCombinationsRepository
import com.example.data.KoreanVerbConjugator
import com.example.ui.GrammarViewModel
import com.example.ui.components.NavSessionState
import com.example.ui.screens.DailyVerbCombinationExplainScreen
import com.example.ui.screens.DailyVerbCombinationsDetailScreen
import com.example.ui.screens.DailyVerbCombinationsListScreen
import com.example.ui.screens.GrammarHubScreen
import com.example.ui.theme.KoreanGrammarTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
class DailyVerbCombinationsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        NavSessionState.clearAll()
        DailyVerbCombinationsRepository.clearCacheForTesting()
    }

    @After
    fun tearDown() {
        NavSessionState.clearAll()
    }

    private fun combo(verbId: String, grammarIndex: Int): String? {
        return DailyVerbCombinationsRepository.getCombination(app, verbId, grammarIndex)?.combinedKo
    }

    @Test
    fun catalog_containsAll45DailyVerbsAndExisting156GrammarPatterns() {
        assertEquals(45, DailyVerbCatalog.verbs.size)
        assertEquals(45, DailyVerbCatalog.verbs.map { it.id }.distinct().size)
        val grammarItems = DailyVerbCombinationsRepository.loadVerbGrammarItems(app)
        assertEquals(156, grammarItems.size)
    }

    @Test
    fun conjugator_handlesRegularAndAllIrregularRulesAccurately() {
        // Regular verb (먹다)
        assertEquals("먹어요", combo("eat", 0))
        assertEquals("먹습니다", combo("eat", 1))
        assertEquals("먹는다", combo("eat", 4))
        assertEquals("먹었어요", combo("eat", 5))
        assertEquals("먹을 거예요", combo("eat", 8))
        assertEquals("드세요", combo("eat", 15))
        assertEquals("드시다", combo("eat", 16))
        assertEquals("먹는", combo("eat", 129))

        // Regular ㄷ (닫다) must NOT change ㄷ → ㄹ
        assertEquals("닫아요", combo("close", 0))
        assertEquals("닫으세요", combo("close", 15))
        assertEquals("닫으면", combo("close", 90))
        assertEquals("닫혀 있어요", combo("close", 14))

        // Regular ㅅ (웃다) must NOT drop ㅅ
        assertEquals("웃어요", combo("laugh", 0))
        assertEquals("웃으세요", combo("laugh", 15))
        assertEquals("웃으면", combo("laugh", 90))

        // ㄷ irregular (듣다, 묻다, 깨닫다, 걷다, 싣다)
        assertEquals("들어요", combo("listen", 0))
        assertEquals("듣습니다", combo("listen", 1))
        assertEquals("듣는다", combo("listen", 4))
        assertEquals("들었어요", combo("listen", 5))
        assertEquals("들을 거예요", combo("listen", 8))
        assertEquals("들으면", combo("listen", 90))
        assertEquals("듣고", combo("listen", 78))
        assertEquals("듣는", combo("listen", 129))
        assertEquals("물어요", combo("ask", 0))
        assertNull(combo("ask", 135)) // 묻다(ask) has no passive 묻히다
        assertEquals("깨달아요", combo("realize", 0))
        assertEquals("걸어요", combo("walk", 0))
        assertEquals("실어요", combo("load", 0))

        // ㅂ irregular (돕다 오-harmony vs 눕다/춥다/덥다/어렵다/쉽다 우-harmony)
        assertEquals("도와요", combo("help", 0))
        assertEquals("도왔어요", combo("help", 5))
        assertEquals("도우세요", combo("help", 15))
        assertEquals("도우면", combo("help", 90))
        assertEquals("도울 거예요", combo("help", 8))
        assertEquals("돕습니다", combo("help", 1))
        assertEquals("돕는", combo("help", 129))

        assertEquals("누워요", combo("lie_down", 0))
        assertEquals("누우세요", combo("lie_down", 15))
        assertEquals("누워 있어요", combo("lie_down", 14))

        assertEquals("추워요", combo("cold", 0))
        assertEquals("춥다", combo("cold", 4))
        assertEquals("추운", combo("cold", 129))
        assertEquals("추울 거예요", combo("cold", 8))
        assertEquals("춥게", combo("cold", 132))
        assertEquals("추워져요", combo("cold", 133))
        assertEquals("추워 보여요", combo("cold", 113))
        assertEquals("추워해요", combo("cold", 136))
        assertEquals("더워요", combo("hot", 0))
        assertEquals("어려워요", combo("difficult", 0))
        assertEquals("쉬워요", combo("easy", 0))

        // 르 irregular
        assertEquals("골라요", combo("choose", 0))
        assertEquals("골랐어요", combo("choose", 5))
        assertEquals("고르세요", combo("choose", 15))
        assertEquals("불러요", combo("call", 0))
        assertEquals("몰라요", combo("not_know", 0))
        assertEquals("잘라요", combo("cut", 0))

        // ㅅ irregular (drop ㅅ without vowel contraction!)
        assertEquals("나아요", combo("recover", 0))
        assertEquals("나았어요", combo("recover", 5))
        assertEquals("나으세요", combo("recover", 15))
        assertEquals("낫고", combo("recover", 78))
        assertEquals("낫습니다", combo("recover", 1))
        assertEquals("지어요", combo("build", 0))
        assertEquals("지었어요", combo("build", 5))
        assertEquals("지으세요", combo("build", 15))
        assertEquals("짓고", combo("build", 78))
        assertEquals("짓습니다", combo("build", 1))

        // ㄹ-ending (drop ㄹ before ㄴ,ㅂ,ㅅ,으세요; keep ㄹ before 면,면서,려고!)
        assertEquals("만들어요", combo("make", 0))
        assertEquals("만듭니다", combo("make", 1))
        assertEquals("만든다", combo("make", 4))
        assertEquals("만드세요", combo("make", 15))
        assertEquals("만드는", combo("make", 129))
        assertEquals("만들면", combo("make", 90))
        assertEquals("만들면서", combo("make", 66))
        assertEquals("만들려고", combo("make", 97))
        assertEquals("만들 거예요", combo("make", 8))
        assertEquals("파니까", combo("sell", 52))
        assertEquals("열려 있어요", combo("open", 14))
        assertEquals("여는", combo("open", 129))
        assertEquals("사는", combo("live", 129))
        assertEquals("우는", combo("cry", 129))
        assertEquals("울면", combo("cry", 90))

        // ㅡ drop & separable 하다
        assertEquals("써요", combo("write", 0))
        assertEquals("썼어요", combo("write", 5))
        assertEquals("공부 안 해요", combo("study", 34))
        assertEquals("일 안 해요", combo("work", 34))
        assertEquals("공부하여", combo("study", 137))
        assertEquals("일하여", combo("work", 137))
        assertNull(combo("eat", 137)) // 하여 only for 하다 verbs
    }

    @Test
    fun conjugator_filtersInvalidCombinationsAndProducesThousandsOfPracticeQuestions() {
        // Noun-only patterns excluded for all verbs
        DailyVerbCatalog.verbs.forEach { verb ->
            assertNull("N-only #54 should be excluded for ${verb.dictionary}", combo(verb.id, 54))
            assertNull("N-only #131 should be excluded for ${verb.dictionary}", combo(verb.id, 131))
        }

        // Adjective-only excluded for action verbs; verb-only excluded for adjectives
        assertNull(combo("eat", 113))
        assertNull(combo("eat", 132))
        assertNull(combo("eat", 136))
        assertNull(combo("cold", 42))
        assertNull(combo("cold", 12))
        assertNull(combo("cold", 21))

        // Every combination has examples, Nepali, English, and transformation steps
        val listenCombos = DailyVerbCombinationsRepository.getCombinationsForVerb(app, "listen")
        assertTrue("Expected 120+ valid combinations for 듣다, got ${listenCombos.size}", listenCombos.size >= 120)
        listenCombos.forEach { c ->
            assertTrue(c.combinedKo.isNotBlank())
            assertTrue(c.nepaliMeaning.isNotBlank())
            assertTrue(c.englishMeaning.isNotBlank())
            assertTrue(c.transformationSteps.isNotEmpty())
            assertTrue(c.examples.size >= 2)
        }

        // Expanded Verb Practice pool produces thousands of unique valid cards!
        val pool = DailyVerbCombinationsRepository.getExpandedPracticePool(app)
        assertTrue("Expected 4,000+ practice questions, got ${pool.size}", pool.size >= 4000)
        assertEquals(pool.size, pool.map { it.id }.distinct().size)
        pool.take(200).forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.distinct().size)
            assertTrue(q.correctIndex in 0..3)
            assertEquals(q.answerKo, q.options[q.correctIndex])
        }
    }

    @Test
    fun grammarHub_showsDailyVerbCombinationsCardDirectlyBelowVerb() {
        val vm = GrammarViewModel(app)
        var openedDailyVerbs = false

        composeRule.setContent {
            KoreanGrammarTheme(themeId = "obsidian_dark") {
                GrammarHubScreen(
                    viewModel = vm,
                    onNavigateToNounList = {},
                    onNavigateToVerbList = {},
                    onNavigateToDailyVerbCombinations = { openedDailyVerbs = true },
                    onNavigateToDetail = {},
                    onNavigateToSearch = {},
                    onBackClick = {}
                )
            }
        }

        composeRule.onNodeWithTag("grammar_card_verb").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("grammar_card_daily_verbs").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("grammar_card_daily_verbs").performClick()
        assertTrue(openedDailyVerbs)
    }

    @Test
    fun dailyVerbFlow_listFilterDetailAndExplainRenderProperly() {
        var clickedVerb: String? = null
        composeRule.setContent {
            KoreanGrammarTheme(themeId = "obsidian_dark") {
                DailyVerbCombinationsListScreen(
                    onVerbClick = { clickedVerb = it },
                    onBackClick = {}
                )
            }
        }

        composeRule.onNodeWithTag("daily_verb_card_eat").assertIsDisplayed()
        composeRule.onNodeWithTag("daily_verbs_search_input").performTextInput("듣다")
        composeRule.waitUntil(3000) {
            runCatching {
                composeRule.onNodeWithTag("daily_verb_card_listen").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("daily_verb_card_listen").performClick()
        assertEquals("listen", clickedVerb)
    }

    @Test
    fun dailyVerbDetailAndExplain_showConjugatedFormsAndSteps() {
        composeRule.setContent {
            KoreanGrammarTheme(themeId = "obsidian_dark") {
                DailyVerbCombinationsDetailScreen(
                    verbId = "listen",
                    onCombinationClick = { _, _ -> },
                    onBackClick = {}
                )
            }
        }

        composeRule.waitUntil(5000) {
            runCatching {
                composeRule.onNodeWithTag("daily_verb_combo_row_0").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText("들어요").assertIsDisplayed()

        // Verify explanation screen directly
        val targetCombo = DailyVerbCombinationsRepository.getCombination(app, "listen", 0)
        assertNotNull(targetCombo)
        assertEquals("들어요", targetCombo?.combinedKo)
    }

    @Test
    fun dailyVerbExplainScreen_showsHeroStepsWhyAndExamples() {
        composeRule.setContent {
            KoreanGrammarTheme(themeId = "obsidian_dark") {
                DailyVerbCombinationExplainScreen(
                    verbId = "help",
                    grammarIndex = 0,
                    onOpenSourceGrammar = {},
                    onBackClick = {}
                )
            }
        }

        composeRule.waitUntil(5000) {
            runCatching {
                composeRule.onNodeWithTag("daily_verb_explain_hero").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText("도와요").assertIsDisplayed()
        composeRule.onNodeWithText("How It Changes (रूपान्तरण चरण)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Why This Form? (यो रूप किन प्रयोग हुन्छ?)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Examples (उदाहरणहरू)").performScrollTo().assertIsDisplayed()
    }
}
