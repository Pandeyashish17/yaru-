package com.example

import android.app.Application
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppSheetDragHandle
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.LongPressSaveTip
import com.example.ui.components.NavSessionState
import com.example.ui.components.computeDepthScrollMetrics
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.KoreanGrammarTheme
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
class MotionAndUiPolishTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        NavSessionState.clearAll()
        app.getSharedPreferences("yaru_ui_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        NavSessionState.clearAll()
    }

    @Test
    fun depthScrollMetrics_keepTopItemsCrispAndGentleMidScroll() {
        val topMetrics = computeDepthScrollMetrics(
            itemCenterY = 80f,
            viewportHeight = 1000f,
            firstVisibleItemIndex = 0,
            firstVisibleItemScrollOffset = 0,
            canScrollForward = true,
            lastVisibleItemIndex = 6,
            lastVisibleItemBottom = 1400,
            totalItemsCount = 20,
            maxContentBottom = 1000f
        )
        assertEquals(1f, topMetrics.scale, 0.001f)
        assertEquals(1f, topMetrics.alpha, 0.001f)

        val midCenterMetrics = computeDepthScrollMetrics(
            itemCenterY = 460f,
            viewportHeight = 1000f,
            firstVisibleItemIndex = 4,
            firstVisibleItemScrollOffset = 120,
            canScrollForward = true,
            lastVisibleItemIndex = 10,
            lastVisibleItemBottom = 1400,
            totalItemsCount = 20,
            maxContentBottom = 1000f
        )
        assertTrue(midCenterMetrics.scale > 1.0f && midCenterMetrics.scale <= 1.03f)
        assertEquals(1f, midCenterMetrics.alpha, 0.001f)

        val midEdgeMetrics = computeDepthScrollMetrics(
            itemCenterY = 20f,
            viewportHeight = 1000f,
            firstVisibleItemIndex = 4,
            firstVisibleItemScrollOffset = 120,
            canScrollForward = true,
            lastVisibleItemIndex = 10,
            lastVisibleItemBottom = 1400,
            totalItemsCount = 20,
            maxContentBottom = 1000f
        )
        assertTrue("Expected crisp minScale >= 0.90f, got ${midEdgeMetrics.scale}", midEdgeMetrics.scale >= 0.90f)
        assertTrue("Expected readable minAlpha >= 0.64f, got ${midEdgeMetrics.alpha}", midEdgeMetrics.alpha >= 0.64f)
    }

    @Test
    fun motionModifiersAndTip_renderInNormalAndReducedMotion() {
        composeRule.setContent {
            KoreanGrammarTheme {
                Column(modifier = Modifier.fillMaxSize()) {
                    CompositionLocalProvider(LocalReduceMotion provides false) {
                        val listState = rememberLazyListState()
                        val interaction = remember { MutableInteractionSource() }
                        AppSheetDragHandle(modifier = Modifier.testTag("sheet_handle_normal"))
                        LongPressSaveTip(modifier = Modifier.testTag("save_tip_normal"))
                        LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
                            items(5, key = { "n_$it" }) { idx ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .depthScrollEffect(listState, "n_$idx")
                                        .pressScale(interaction)
                                        .clickable(interactionSource = interaction, indication = null) {}
                                        .padding(8.dp)
                                ) {
                                    Text("Normal $idx")
                                }
                            }
                        }
                    }
                    CompositionLocalProvider(LocalReduceMotion provides true) {
                        val listState = rememberLazyListState()
                        val interaction = remember { MutableInteractionSource() }
                        AppSheetDragHandle(modifier = Modifier.testTag("sheet_handle_reduced"))
                        LongPressSaveTip(modifier = Modifier.testTag("save_tip_reduced"))
                        LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
                            items(5, key = { "r_$it" }) { idx ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .depthScrollEffect(listState, "r_$idx")
                                        .pressScale(interaction)
                                        .clickable(interactionSource = interaction, indication = null) {}
                                        .padding(8.dp)
                                ) {
                                    Text("Reduced $idx")
                                }
                            }
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Normal 0").assertIsDisplayed()
        composeRule.onNodeWithText("Reduced 0").assertIsDisplayed()
        composeRule.onNodeWithTag("save_tip_normal").assertIsDisplayed()
        composeRule.onNodeWithTag("save_tip_reduced").assertIsDisplayed()
    }

    @Test
    fun homeQuickMenuFab_opensAndClosesUnderNormalMotion() {
        val vm = GrammarViewModel(app)
        composeRule.setContent {
            KoreanGrammarTheme {
                CompositionLocalProvider(LocalReduceMotion provides false) {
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
                        onNavigateToSearch = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_fab_books_library").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quick_dock_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("home_fab_books_library").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_quick_dock_panel").assertDoesNotExist()

        composeRule.onNodeWithTag("home_study_list").performScrollToIndex(6)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_fab_books_library").assertIsDisplayed()
    }
}
