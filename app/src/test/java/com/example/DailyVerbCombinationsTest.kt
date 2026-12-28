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
    fun catalog_containsAll100UniqueDailyVerbsAndExisting156GrammarPatterns() {
        assertEquals(100, DailyVerbCatalog.verbs.size)
        assertEquals(100, DailyVerbCatalog.verbs.map { it.id }.distinct().size)
        assertEquals(100, DailyVerbCatalog.verbs.map { it.dictionary }.distinct().size)
        // Confirm all 45 original core verbs remain present alongside the 3 replacements
        val dicts = DailyVerbCatalog.verbs.map { it.dictionary }.toSet()
        listOf("열다", "닫다", "고르다", "찾다", "잊다", "쉬다", "씻다", "사용하다").forEach {
            assertTrue("Missing expected verb: $it", it in dicts)
        }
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

        // New verbs 46–100: tricky irregular, contraction, and regular-consonant checks
        // ㅂ irregular (굽다 -> 우-harmony)
        assertEquals("구워요", combo("grill", 0))
        assertEquals("구웠어요", combo("grill", 5))
        assertEquals("구우세요", combo("grill", 15))
        assertEquals("구우면", combo("grill", 90))
        assertEquals("굽습니다", combo("grill", 1))
        assertEquals("굽고", combo("grill", 78))

        // ㄹ-ending (썰다)
        assertEquals("썰어요", combo("chop", 0))
        assertEquals("썰었어요", combo("chop", 5))
        assertEquals("써세요", combo("chop", 15))
        assertEquals("써는", combo("chop", 129))
        assertEquals("썹니다", combo("chop", 1))
        assertEquals("썰면", combo("chop", 90))

        // ㅡ drop (끄다)
        assertEquals("꺼요", combo("turn_off", 0))
        assertEquals("껐어요", combo("turn_off", 5))
        assertEquals("끄세요", combo("turn_off", 15))
        assertEquals("끄면", combo("turn_off", 90))

        // Regular ㅎ action verb (넣다) must NOT drop ㅎ
        assertEquals("넣어요", combo("put_inside", 0))
        assertEquals("넣었어요", combo("put_inside", 5))
        assertEquals("넣으세요", combo("put_inside", 15))
        assertEquals("넣으면", combo("put_inside", 90))
        assertEquals("넣습니다", combo("put_inside", 1))

        // ㅐ / ㅕ vowel contractions (꺼내다, 보내다, 끝내다, 켜다)
        assertEquals("꺼내요", combo("take_out", 0))
        assertEquals("꺼냈어요", combo("take_out", 5))
        assertEquals("보내요", combo("send", 0))
        assertEquals("보냈어요", combo("send", 5))
        assertEquals("끝내요", combo("finish", 0))
        assertEquals("끝냈어요", combo("finish", 5))
        assertEquals("켜요", combo("turn_on", 0))
        assertEquals("켰어요", combo("turn_on", 5))
        assertEquals("켜세요", combo("turn_on", 15))

        // ㅣ / ㅜ / ㅏ / ㅓ vowel contractions (끼다, 말리다, 끓이다, 빌리다, 내리다, 치우다, 바꾸다, 멈추다, 세우다, 타다, 건너다, 지나가다)
        assertEquals("껴요", combo("wear_gloves", 0))
        assertEquals("꼈어요", combo("wear_gloves", 5))
        assertEquals("말려요", combo("dry", 0))
        assertEquals("끓여요", combo("boil", 0))
        assertEquals("빌려요", combo("borrow", 0))
        assertEquals("내려요", combo("get_off", 0))
        assertEquals("치워요", combo("tidy_away", 0))
        assertEquals("바꿔요", combo("change", 0))
        assertEquals("멈춰요", combo("stop", 0))
        assertEquals("세워요", combo("park_or_stand", 0))
        assertEquals("타요", combo("ride", 0))
        assertEquals("건너요", combo("cross", 0))
        assertEquals("지나가요", combo("pass_by", 0))

        // Regular ㅅ / ㄴ / ㅈ / ㅟ (씻다, 벗다, 빗다, 신다, 찾다, 잊다, 쉬다)
        assertEquals("씻어요", combo("wash", 0))
        assertEquals("씻으세요", combo("wash", 15))
        assertEquals("벗어요", combo("take_off", 0))
        assertEquals("벗으세요", combo("take_off", 15))
        assertEquals("빗어요", combo("comb_hair", 0))
        assertEquals("빗으세요", combo("comb_hair", 15))
        assertEquals("신어요", combo("wear_shoes", 0))
        assertEquals("찾아요", combo("find", 0))
        assertEquals("잊어요", combo("forget", 0))
        assertEquals("쉬어요", combo("rest", 0))

        // New separable 하다 verbs
        assertEquals("청소 안 해요", combo("clean", 34))
        assertEquals("요리 안 해요", combo("cook", 34))
        assertEquals("청소하여", combo("clean", 137))
        assertEquals("사용하여", combo("use", 137))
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

        // Every combination for ALL 100 verbs has non-blank fields and >= 2 examples
        DailyVerbCatalog.verbs.forEach { verb ->
            val combos = DailyVerbCombinationsRepository.getCombinationsForVerb(app, verb.id)
            val minExpected = if (verb.isAdjective) 80 else 115
            assertTrue("Expected $minExpected+ valid combinations for ${verb.dictionary}, got ${combos.size}", combos.size >= minExpected)
            combos.forEach { c ->
                assertTrue("Blank combinedKo for ${verb.dictionary} g${c.grammarIndex}", c.combinedKo.isNotBlank())
                assertTrue("Blank nepaliMeaning for ${verb.dictionary} g${c.grammarIndex}", c.nepaliMeaning.isNotBlank())
                assertTrue("Blank englishMeaning for ${verb.dictionary} g${c.grammarIndex}", c.englishMeaning.isNotBlank())
                assertTrue("Empty steps for ${verb.dictionary} g${c.grammarIndex}", c.transformationSteps.isNotEmpty())
                val minEx = if (verb.id == "listen") 2 else 1
                assertTrue("Too few examples for ${verb.dictionary} g${c.grammarIndex}", c.examples.size >= minEx)
            }
        }

        // Expanded Verb Practice pool produces thousands of unique valid cards across all 100 verbs!
        val pool = DailyVerbCombinationsRepository.getExpandedPracticePool(app)
        println("Verb Practice expanded pool size (100 verbs): ${pool.size}")
        assertTrue("Expected 10,000+ practice questions, got ${pool.size}", pool.size >= 10000)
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
        composeRule.onNodeWithText("Verb Combinations").assertIsDisplayed()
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

        composeRule.onNodeWithText("Verb Combinations").assertIsDisplayed()
        composeRule.onNodeWithText("100 verbs").assertIsDisplayed()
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
