package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppBrandingStore
import com.example.data.WallpaperThemes
import com.example.ui.GrammarViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LogoAndSplashScreen
import com.example.ui.screens.SplashScreen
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
class SplashWallpaperAndQuickDockTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("app_branding_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        app.getSharedPreferences("yaru_ui_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        app.getSharedPreferences("app_branding_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        app.getSharedPreferences("yaru_ui_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun appBrandingStore_exposesAllWallpaperThemesForSplash() {
        val sceneIds = AppBrandingStore.splashSceneOptions.map { it.id }.toSet()
        WallpaperThemes.all.forEach { wp ->
            assertTrue("Missing wallpaper ${wp.id} in splash scenes", wp.id in sceneIds)
        }
    }

    @Test
    fun logoAndSplashScreen_allowsFilteringAndSelectingWallpapers() {
        composeRule.setContent {
            KoreanGrammarTheme {
                LogoAndSplashScreen(onBackClick = {})
            }
        }

        val list = composeRule.onNodeWithTag("logo_splash_scroll_list")
        list.performScrollToNode(hasTestTag("splash_scene_cat_pastel"))
        composeRule.onNodeWithTag("splash_scene_cat_pastel").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        list.performScrollToNode(hasTestTag("splash_scene_option_cotton_sky"))
        composeRule.onNodeWithTag("splash_scene_option_cotton_sky").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertEquals("cotton_sky", AppBrandingStore.selectedSplashSceneId.value)
    }

    @Test
    fun splashScreen_rendersWallpaperThemeWithoutCrashing() {
        composeRule.setContent {
            KoreanGrammarTheme {
                SplashScreen(
                    onFinishSplash = {},
                    durationMs = 400L,
                    previewSceneId = "ocean_clouds"
                )
            }
        }

        composeRule.onNodeWithTag("splash_screen_root").assertIsDisplayed()
    }

    @Test
    fun homeScreen_bottomQuickDockOpensShowsAllActionsAndCloses() {
        val vm = GrammarViewModel(app)
        composeRule.setContent {
            KoreanGrammarTheme {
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

        composeRule.onNodeWithTag("home_fab_books_library").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_quick_dock_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("home_fab_option_logo_splash").assertIsDisplayed()
        composeRule.onNodeWithTag("home_fab_option_themes").assertIsDisplayed()
        composeRule.onNodeWithTag("home_fab_option_wallpapers").assertIsDisplayed()
        composeRule.onNodeWithTag("home_fab_option_saved").assertIsDisplayed()
        composeRule.onNodeWithTag("home_fab_option_notifications").assertIsDisplayed()

        composeRule.onNodeWithTag("home_fab_close_menu").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_fab_books_library").assertIsDisplayed()
    }
}
