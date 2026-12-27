package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import com.example.ui.GrammarViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.AppThemeCategory
import com.example.ui.theme.AppThemes
import com.example.ui.theme.KoreanGrammarTheme
import org.junit.After
import org.junit.Assert.assertEquals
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
class ThemesAndNoAudioHighlightTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("yaru_ui_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        app.getSharedPreferences("yaru_ui_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun appThemes_contains48UniqueValidPresetsAcrossAllCategories() {
        assertEquals(48, AppThemes.all.size)
        assertEquals(AppThemes.all.size, AppThemes.all.map { it.id }.distinct().size)

        AppThemeCategory.entries.forEach { category ->
            val filtered = AppThemes.filter(category)
            assertTrue("Category ${category.name} should not be empty", filtered.isNotEmpty())
        }

        AppThemes.all.forEach { preset ->
            val scheme = preset.toColorScheme()
            val ext = preset.toExtendedColors()
            assertEquals(preset.background, scheme.background)
            assertEquals(preset.primary, scheme.primary)
            assertEquals(preset.isDark, ext.isDark)
        }
    }

    @Test
    fun viewModel_selectThemePersistsAndToggleSwapsLastDarkAndLight() {
        val vm = GrammarViewModel(app)
        assertEquals(AppThemes.DEFAULT_DARK_ID, vm.selectedThemeId.value)
        assertTrue(vm.isDarkTheme.value)

        vm.selectTheme("tokyo_night")
        assertEquals("tokyo_night", vm.selectedThemeId.value)
        assertTrue(vm.isDarkTheme.value)

        vm.selectTheme("lavender_mist")
        assertEquals("lavender_mist", vm.selectedThemeId.value)
        assertFalse(vm.isDarkTheme.value)

        vm.toggleTheme()
        assertEquals("tokyo_night", vm.selectedThemeId.value)
        assertTrue(vm.isDarkTheme.value)

        val recreated = GrammarViewModel(app)
        assertEquals("tokyo_night", recreated.selectedThemeId.value)
        assertTrue(recreated.isDarkTheme.value)
    }

    @Test
    fun homeScreen_floatingMenuOpensThemePickerAndAppliesSelectedTheme() {
        val vm = GrammarViewModel(app)
        composeRule.setContent {
            KoreanGrammarTheme(themeId = vm.selectedThemeId.value) {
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

        composeRule.onNodeWithTag("home_fab_books_library").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_fab_option_themes").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("theme_picker_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_category_amoled").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("theme_picker_grid").performScrollToIndex(0)
        composeRule.onNodeWithTag("theme_option_amoled_pure").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertEquals("amoled_pure", vm.selectedThemeId.value)
        assertTrue(vm.isDarkTheme.value)
    }
}
