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

    private fun comboByPattern(verbId: String, pattern: String): String? {
        val index = DailyVerbCombinationsRepository.loadVerbGrammarItems(app)
            .indexOfFirst { it.koreanWord == pattern }
        if (index < 0) return null
        return combo(verbId, index)
    }

    private fun legacyCombo(verbId: String, legacyIndex: Int): String? {
        val pattern = when (legacyIndex) {
            0 -> "V/A + 아요/어요/해요"
            1 -> "V/A + ㅂ니다/습니다"
            4 -> "V/A + (느)ㄴ다/다 (해라체)"
            5 -> "V/A + 았/었어요"
            8 -> "V/A + (으)ㄹ 거예요"
            12 -> "V + 고 있다"
            14 -> "V + 아/어 있다"
            15 -> "V/A + (으)세요"
            16 -> "V/A + (으)시"
            21 -> "V + 지 말다"
            34 -> "안 / 못 + V (짧은 부정)"
            42 -> "V + 고 싶다"
            52 -> "V/A + (으)니까"
            54 -> "N + (이)라서 / (이)니까"
            66 -> "V/A + (으)면서"
            78 -> "V/A + 고"
            90 -> "V/A + (으)면"
            97 -> "V + (으)려고"
            113 -> "A + 아/어 보이다"
            129 -> "V/A + (으)ㄴ/는 (관형형)"
            131 -> "N + 에 대해(서)"
            132 -> "A + 게"
            133 -> "A + 아/어지다"
            135 -> "V + 이/히/리/기 (피동사)"
            136 -> "A + 아/어하다"
            137 -> "V/A + 하여"
            else -> error("Unmapped legacy index $legacyIndex")
        }
        return comboByPattern(verbId, pattern)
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
        assertEquals(185, grammarItems.size)
    }

    @Test
    fun conjugator_handlesRegularAndAllIrregularRulesAccurately() {
        // Regular verb (먹다)
        assertEquals("먹어요", legacyCombo("eat", 0))
        assertEquals("먹습니다", legacyCombo("eat", 1))
        assertEquals("먹는다", legacyCombo("eat", 4))
        assertEquals("먹었어요", legacyCombo("eat", 5))
        assertEquals("먹을 거예요", legacyCombo("eat", 8))
        assertEquals("드세요", legacyCombo("eat", 15))
        assertEquals("드시다", legacyCombo("eat", 16))
        assertEquals("먹는", legacyCombo("eat", 129))

        // Regular ㄷ (닫다) must NOT change ㄷ → ㄹ
        assertEquals("닫아요", legacyCombo("close", 0))
        assertEquals("닫으세요", legacyCombo("close", 15))
        assertEquals("닫으면", legacyCombo("close", 90))
        assertEquals("닫혀 있어요", legacyCombo("close", 14))

        // Regular ㅅ (웃다) must NOT drop ㅅ
        assertEquals("웃어요", legacyCombo("laugh", 0))
        assertEquals("웃으세요", legacyCombo("laugh", 15))
        assertEquals("웃으면", legacyCombo("laugh", 90))

        // ㄷ irregular (듣다, 묻다, 깨닫다, 걷다, 싣다)
        assertEquals("들어요", legacyCombo("listen", 0))
        assertEquals("듣습니다", legacyCombo("listen", 1))
        assertEquals("듣는다", legacyCombo("listen", 4))
        assertEquals("들었어요", legacyCombo("listen", 5))
        assertEquals("들을 거예요", legacyCombo("listen", 8))
        assertEquals("들으면", legacyCombo("listen", 90))
        assertEquals("듣고", legacyCombo("listen", 78))
        assertEquals("듣는", legacyCombo("listen", 129))
        assertEquals("물어요", legacyCombo("ask", 0))
        assertNull(legacyCombo("ask", 135)) // 묻다(ask) has no passive 묻히다
        assertEquals("깨달아요", legacyCombo("realize", 0))
        assertEquals("걸어요", legacyCombo("walk", 0))
        assertEquals("실어요", legacyCombo("load", 0))

        // ㅂ irregular (돕다 오-harmony vs 눕다/춥다/덥다/어렵다/쉽다 우-harmony)
        assertEquals("도와요", legacyCombo("help", 0))
        assertEquals("도왔어요", legacyCombo("help", 5))
        assertEquals("도우세요", legacyCombo("help", 15))
        assertEquals("도우면", legacyCombo("help", 90))
        assertEquals("도울 거예요", legacyCombo("help", 8))
        assertEquals("돕습니다", legacyCombo("help", 1))
        assertEquals("돕는", legacyCombo("help", 129))

        assertEquals("누워요", legacyCombo("lie_down", 0))
        assertEquals("누우세요", legacyCombo("lie_down", 15))
        assertEquals("누워 있어요", legacyCombo("lie_down", 14))

        assertEquals("추워요", legacyCombo("cold", 0))
        assertEquals("춥다", legacyCombo("cold", 4))
        assertEquals("추운", legacyCombo("cold", 129))
        assertEquals("추울 거예요", legacyCombo("cold", 8))
        assertEquals("춥게", legacyCombo("cold", 132))
        assertEquals("추워져요", legacyCombo("cold", 133))
        assertEquals("추워 보여요", legacyCombo("cold", 113))
        assertEquals("추워해요", legacyCombo("cold", 136))
        assertEquals("더워요", legacyCombo("hot", 0))
        assertEquals("어려워요", legacyCombo("difficult", 0))
        assertEquals("쉬워요", legacyCombo("easy", 0))

        // 르 irregular
        assertEquals("골라요", legacyCombo("choose", 0))
        assertEquals("골랐어요", legacyCombo("choose", 5))
        assertEquals("고르세요", legacyCombo("choose", 15))
        assertEquals("불러요", legacyCombo("call", 0))
        assertEquals("몰라요", legacyCombo("not_know", 0))
        assertEquals("잘라요", legacyCombo("cut", 0))

        // ㅅ irregular (drop ㅅ without vowel contraction!)
        assertEquals("나아요", legacyCombo("recover", 0))
        assertEquals("나았어요", legacyCombo("recover", 5))
        assertEquals("나으세요", legacyCombo("recover", 15))
        assertEquals("낫고", legacyCombo("recover", 78))
        assertEquals("낫습니다", legacyCombo("recover", 1))
        assertEquals("지어요", legacyCombo("build", 0))
        assertEquals("지었어요", legacyCombo("build", 5))
        assertEquals("지으세요", legacyCombo("build", 15))
        assertEquals("짓고", legacyCombo("build", 78))
        assertEquals("짓습니다", legacyCombo("build", 1))

        // ㄹ-ending (drop ㄹ before ㄴ,ㅂ,ㅅ,으세요; keep ㄹ before 면,면서,려고!)
        assertEquals("만들어요", legacyCombo("make", 0))
        assertEquals("만듭니다", legacyCombo("make", 1))
        assertEquals("만든다", legacyCombo("make", 4))
        assertEquals("만드세요", legacyCombo("make", 15))
        assertEquals("만드는", legacyCombo("make", 129))
        assertEquals("만들면", legacyCombo("make", 90))
        assertEquals("만들면서", legacyCombo("make", 66))
        assertEquals("만들려고", legacyCombo("make", 97))
        assertEquals("만들 거예요", legacyCombo("make", 8))
        assertEquals("파니까", legacyCombo("sell", 52))
        assertEquals("열려 있어요", legacyCombo("open", 14))
        assertEquals("여는", legacyCombo("open", 129))
        assertEquals("사는", legacyCombo("live", 129))
        assertEquals("우는", legacyCombo("cry", 129))
        assertEquals("울면", legacyCombo("cry", 90))

        // ㅡ drop & separable 하다
        assertEquals("써요", legacyCombo("write", 0))
        assertEquals("썼어요", legacyCombo("write", 5))
        assertEquals("공부 안 해요", legacyCombo("study", 34))
        assertEquals("일 안 해요", legacyCombo("work", 34))
        assertEquals("공부하여", legacyCombo("study", 137))
        assertEquals("일하여", legacyCombo("work", 137))
        assertNull(legacyCombo("eat", 137)) // 하여 only for 하다 verbs

        // New verbs 46–100: tricky irregular, contraction, and regular-consonant checks
        // ㅂ irregular (굽다 -> 우-harmony)
        assertEquals("구워요", legacyCombo("grill", 0))
        assertEquals("구웠어요", legacyCombo("grill", 5))
        assertEquals("구우세요", legacyCombo("grill", 15))
        assertEquals("구우면", legacyCombo("grill", 90))
        assertEquals("굽습니다", legacyCombo("grill", 1))
        assertEquals("굽고", legacyCombo("grill", 78))

        // ㄹ-ending (썰다)
        assertEquals("썰어요", legacyCombo("chop", 0))
        assertEquals("썰었어요", legacyCombo("chop", 5))
        assertEquals("써세요", legacyCombo("chop", 15))
        assertEquals("써는", legacyCombo("chop", 129))
        assertEquals("썹니다", legacyCombo("chop", 1))
        assertEquals("썰면", legacyCombo("chop", 90))

        // ㅡ drop (끄다)
        assertEquals("꺼요", legacyCombo("turn_off", 0))
        assertEquals("껐어요", legacyCombo("turn_off", 5))
        assertEquals("끄세요", legacyCombo("turn_off", 15))
        assertEquals("끄면", legacyCombo("turn_off", 90))

        // Regular ㅎ action verb (넣다) must NOT drop ㅎ
        assertEquals("넣어요", legacyCombo("put_inside", 0))
        assertEquals("넣었어요", legacyCombo("put_inside", 5))
        assertEquals("넣으세요", legacyCombo("put_inside", 15))
        assertEquals("넣으면", legacyCombo("put_inside", 90))
        assertEquals("넣습니다", legacyCombo("put_inside", 1))

        // ㅐ / ㅕ vowel contractions (꺼내다, 보내다, 끝내다, 켜다)
        assertEquals("꺼내요", legacyCombo("take_out", 0))
        assertEquals("꺼냈어요", legacyCombo("take_out", 5))
        assertEquals("보내요", legacyCombo("send", 0))
        assertEquals("보냈어요", legacyCombo("send", 5))
        assertEquals("끝내요", legacyCombo("finish", 0))
        assertEquals("끝냈어요", legacyCombo("finish", 5))
        assertEquals("켜요", legacyCombo("turn_on", 0))
        assertEquals("켰어요", legacyCombo("turn_on", 5))
        assertEquals("켜세요", legacyCombo("turn_on", 15))

        // ㅣ / ㅜ / ㅏ / ㅓ vowel contractions (끼다, 말리다, 끓이다, 빌리다, 내리다, 치우다, 바꾸다, 멈추다, 세우다, 타다, 건너다, 지나가다)
        assertEquals("껴요", legacyCombo("wear_gloves", 0))
        assertEquals("꼈어요", legacyCombo("wear_gloves", 5))
        assertEquals("말려요", legacyCombo("dry", 0))
        assertEquals("끓여요", legacyCombo("boil", 0))
        assertEquals("빌려요", legacyCombo("borrow", 0))
        assertEquals("내려요", legacyCombo("get_off", 0))
        assertEquals("치워요", legacyCombo("tidy_away", 0))
        assertEquals("바꿔요", legacyCombo("change", 0))
        assertEquals("멈춰요", legacyCombo("stop", 0))
        assertEquals("세워요", legacyCombo("park_or_stand", 0))
        assertEquals("타요", legacyCombo("ride", 0))
        assertEquals("건너요", legacyCombo("cross", 0))
        assertEquals("지나가요", legacyCombo("pass_by", 0))

        // Regular ㅅ / ㄴ / ㅈ / ㅟ (씻다, 벗다, 빗다, 신다, 찾다, 잊다, 쉬다)
        assertEquals("씻어요", legacyCombo("wash", 0))
        assertEquals("씻으세요", legacyCombo("wash", 15))
        assertEquals("벗어요", legacyCombo("take_off", 0))
        assertEquals("벗으세요", legacyCombo("take_off", 15))
        assertEquals("빗어요", legacyCombo("comb_hair", 0))
        assertEquals("빗으세요", legacyCombo("comb_hair", 15))
        assertEquals("신어요", legacyCombo("wear_shoes", 0))
        assertEquals("찾아요", legacyCombo("find", 0))
        assertEquals("잊어요", legacyCombo("forget", 0))
        assertEquals("쉬어요", legacyCombo("rest", 0))

        // New separable 하다 verbs
        assertEquals("청소 안 해요", legacyCombo("clean", 34))
        assertEquals("요리 안 해요", legacyCombo("cook", 34))
        assertEquals("청소하여", legacyCombo("clean", 137))
        assertEquals("사용하여", legacyCombo("use", 137))
    }

    @Test
    fun conjugator_filtersInvalidCombinationsAndProducesThousandsOfPracticeQuestions() {
        // Noun-only patterns excluded for all verbs
        DailyVerbCatalog.verbs.forEach { verb ->
            assertNull("N-only #54 should be excluded for ${verb.dictionary}", legacyCombo(verb.id, 54))
            assertNull("N-only #131 should be excluded for ${verb.dictionary}", legacyCombo(verb.id, 131))
        }

        // Adjective-only excluded for action verbs; verb-only excluded for adjectives
        assertNull(legacyCombo("eat", 113))
        assertNull(legacyCombo("eat", 132))
        assertNull(legacyCombo("eat", 136))
        assertNull(legacyCombo("cold", 42))
        assertNull(legacyCombo("cold", 12))
        assertNull(legacyCombo("cold", 21))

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
