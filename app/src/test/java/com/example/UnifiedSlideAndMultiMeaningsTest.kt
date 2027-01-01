package com.example

import android.app.Application
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.ExtendedWordsDataLoader
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppNavTransitions
import com.example.ui.components.LocalReduceMotion
import com.example.ui.screens.MultiMeaningsScreen
import com.example.ui.theme.KoreanGrammarTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UnifiedSlideAndMultiMeaningsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun appNavTransitions_useSlideWhenEnabledAndNoneWhenReduced() {
        assertEquals(EnterTransition.None, AppNavTransitions.forwardEnter(reduceMotion = true))
        assertEquals(ExitTransition.None, AppNavTransitions.forwardExit(reduceMotion = true))
        assertEquals(EnterTransition.None, AppNavTransitions.popEnter(reduceMotion = true))
        assertEquals(ExitTransition.None, AppNavTransitions.popExit(reduceMotion = true))

        assertNotEquals(EnterTransition.None, AppNavTransitions.forwardEnter(reduceMotion = false))
        assertNotEquals(ExitTransition.None, AppNavTransitions.forwardExit(reduceMotion = false))
        assertNotEquals(EnterTransition.None, AppNavTransitions.popEnter(reduceMotion = false))
        assertNotEquals(ExitTransition.None, AppNavTransitions.popExit(reduceMotion = false))
    }

    @Test
    fun loadMultiMeanings_parsesRestructuredJsonWithExamplesAndNotes() {
        val list = ExtendedWordsDataLoader.loadMultiMeanings(app)
        assertEquals(239, list.size)
        assertEquals(599, list.sumOf { it.meanings.size })
        assertEquals(1205, list.sumOf { w -> w.meanings.sumOf { it.examples.size } })

        val hada = list.first { it.word == "하다" }
        assertEquals("ㅎ", hada.initialConsonant)
        assertEquals("일을 하다", hada.meanings.first().baseForm)
        assertEquals("accessories", hada.meanings[1].context)
        assertEquals("With a noun or descriptive word.", hada.meanings[3].note)
        assertTrue(hada.meanings.first().examples.isNotEmpty())

        val sijang = list.first { it.word == "시장" }
        val chairman = sijang.meanings.first { it.english == "head, chairman" }
        assertTrue(chairman.note.contains("사장"))
    }

    @Test
    fun multiMeaningsScreen_filtersAndExpandsCardToShowBaseFormAndExamples() {
        val vm = GrammarViewModel(app)
        vm.multiMeaningsList.value = ExtendedWordsDataLoader.loadMultiMeanings(app)
        composeRule.setContent {
            KoreanGrammarTheme {
                CompositionLocalProvider(LocalReduceMotion provides true) {
                    MultiMeaningsScreen(
                        viewModel = vm,
                        onNavigateToSearch = {},
                        onBackClick = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("multi_meanings_filter_4plus").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        val list = composeRule.onNodeWithTag("multi_meanings_list")
        list.performScrollToNode(hasTestTag("multi_meaning_card_하다"))
        composeRule.onNodeWithTag("multi_meaning_card_하다").assertIsDisplayed()

        composeRule.onNodeWithTag("multi_meaning_toggle_하다").performClick()
        composeRule.waitForIdle()
        list.performScrollToNode(hasText("일을 하다"))
        composeRule.onNodeWithText("일을 하다").assertIsDisplayed()
        list.performScrollToNode(hasText("저는 매일 운동을 해요."))
        composeRule.onNodeWithText("저는 매일 운동을 해요.").assertIsDisplayed()

        list.performScrollToNode(hasTestTag("multi_meaning_toggle_하다"))
        composeRule.onNodeWithTag("multi_meaning_toggle_하다").performClick()
        composeRule.waitForIdle()
    }
}
