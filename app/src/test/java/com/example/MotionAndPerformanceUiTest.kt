package com.example

import android.app.Application
import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.ui.GrammarViewModel
import com.example.ui.components.CuteSearchLoader
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.NavSessionState
import com.example.ui.components.ThreeDotWaveLoader
import com.example.ui.components.isSystemReduceMotionEnabled
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HomeworkScreen
import com.example.ui.screens.WallpapersScreen
import com.example.ui.theme.KoreanGrammarTheme
import org.junit.After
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
class MotionAndPerformanceUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        NavSessionState.clearAll()
        app.getSharedPreferences("yaru_ui_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }

    @After
    fun tearDown() {
        NavSessionState.clearAll()
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }

    @Test
    fun systemReduceMotion_readsAnimatorDurationScale() {
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        assertTrue(isSystemReduceMotionEnabled(app))

        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        assertFalse(isSystemReduceMotionEnabled(app))
    }

    @Test
    fun navSessionState_tryMarkRevealedRunsOncePerScopeAndClearsCorrectly() {
        assertTrue(NavSessionState.tryMarkRevealed("scope_a", "card_1"))
        assertFalse(NavSessionState.tryMarkRevealed("scope_a", "card_1"))
        assertTrue(NavSessionState.tryMarkRevealed("scope_b", "card_1"))

        NavSessionState.retainOnlyScopes(setOf("scope_b"))
        assertFalse(NavSessionState.tryMarkRevealed("scope_a", "card_2"))
        assertFalse(NavSessionState.tryMarkRevealed("scope_b", "card_1"))
        assertTrue(NavSessionState.tryMarkRevealed("scope_c", "card_1"))
        assertFalse(NavSessionState.tryMarkRevealed("scope_c", "card_1"))

        NavSessionState.clearScope("scope_b")
        assertTrue(NavSessionState.tryMarkRevealed("scope_b", "card_1"))
    }

    @Test
    fun loaders_renderCleanlyUnderReducedAndNormalMotion() {
        composeRule.setContent {
            KoreanGrammarTheme {
                CompositionLocalProvider(LocalReduceMotion provides true) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        CuteSearchLoader(modifier = Modifier.weight(1f))
                        ThreeDotWaveLoader(modifier = Modifier.padding(16.dp))
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("deep_search_loader_card").assertIsDisplayed()
        composeRule.onNodeWithTag("deep_search_wave_loader").assertIsDisplayed()
        composeRule.onNodeWithTag("deep_search_wave_dot_0").assertIsDisplayed()
    }

    @Test
    fun homeScreen_topBarQuickMenuOpensClosesAndListScrollsSmoothly() {
        val vm = GrammarViewModel(app)
        composeRule.setContent {
            KoreanGrammarTheme {
                CompositionLocalProvider(LocalReduceMotion provides true) {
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
        composeRule.onNodeWithTag("home_fab_close_menu").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_study_list").performScrollToIndex(6)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_fab_books_library").assertIsDisplayed()
    }

    @Test
    fun wallpapersScreen_virtualizedGridFiltersAndScrolls() {
        composeRule.setContent {
            KoreanGrammarTheme {
                CompositionLocalProvider(LocalReduceMotion provides true) {
                    WallpapersScreen(onBackClick = {})
                }
            }
        }
        composeRule.waitForIdle()

        val grid = composeRule.onNodeWithTag("wallpapers_grid_list")
        grid.assertIsDisplayed()
        grid.performScrollToNode(hasTestTag("wallpapers_cat_pastel"))
        composeRule.onNodeWithTag("wallpapers_cat_pastel").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        grid.performScrollToIndex(1)
        composeRule.waitForIdle()
    }

    @Test
    fun homeworkScreen_rendersUnderReducedMotionWithoutCrashing() {
        composeRule.setContent {
            KoreanGrammarTheme {
                CompositionLocalProvider(LocalReduceMotion provides true) {
                    HomeworkScreen(onBackClick = {})
                }
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("homework_progress_label")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("homework_progress_label").assertIsDisplayed()
    }
}
