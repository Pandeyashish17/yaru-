package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import androidx.test.core.app.ApplicationProvider
import com.example.ui.GrammarViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.AppThemeCategory
import com.example.ui.theme.AppThemes
import com.example.ui.theme.KoreanGrammarTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.max
import kotlin.math.min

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

    private fun contrastRatio(a: Color, b: Color): Float {
        val l1 = a.luminance()
        val l2 = b.luminance()
        val bright = max(l1, l2)
        val dark = min(l1, l2)
        return (bright + 0.05f) / (dark + 0.05f)
    }

    @Test
    fun appThemes_has24Families48UniquePresetsWithHighContrast() {
        assertEquals(24, AppThemes.families.size)
        assertEquals(48, AppThemes.all.size)
        assertEquals(AppThemes.all.size, AppThemes.all.map { it.id }.distinct().size)

        // Default remains Obsidian dark paired with Porcelain light
        assertEquals(AppThemes.DEFAULT_DARK_ID, AppThemes.findById(AppThemes.DEFAULT_DARK_ID).id)
        assertEquals("obsidian", AppThemes.findById(AppThemes.DEFAULT_DARK_ID).familyId)
        assertEquals(AppThemes.DEFAULT_LIGHT_ID, AppThemes.toggledVariant(AppThemes.DEFAULT_DARK_ID).id)

        // Every category is non-empty
        AppThemeCategory.entries.forEach { category ->
            assertTrue("Category ${category.name} should not be empty", AppThemes.filterFamilies(category).isNotEmpty())
        }

        // Every family has distinct Light and Dark palettes with strong readability contrast
        AppThemes.families.forEach { fam ->
            assertFalse("${fam.id}.light must be light", fam.light.isDark)
            assertTrue("${fam.id}.dark must be dark", fam.dark.isDark)
            assertNotEquals("${fam.id} light/dark backgrounds must differ", fam.light.background, fam.dark.background)

            listOf(fam.light, fam.dark).forEach { preset ->
                val scheme = preset.toColorScheme()
                val ext = preset.toExtendedColors()
                assertEquals(preset.background, scheme.background)
                assertEquals(preset.surface, scheme.surface)
                assertEquals(preset.primary, scheme.primary)
                assertEquals(preset.isDark, ext.isDark)

                val textBgRatio = contrastRatio(preset.textPrimary, preset.background)
                val textSurfRatio = contrastRatio(preset.textPrimary, preset.surface)
                val secSurfRatio = contrastRatio(preset.textSecondary, preset.surface)
                val btnRatio = contrastRatio(preset.onPrimary, preset.primary)

                assertTrue("${preset.id} text/bg contrast too low: $textBgRatio", textBgRatio >= 7.0f)
                assertTrue("${preset.id} text/surface contrast too low: $textSurfRatio", textSurfRatio >= 7.0f)
                assertTrue("${preset.id} textSecondary/surface contrast too low: $secSurfRatio", secSurfRatio >= 4.5f)
                assertTrue("${preset.id} onPrimary/primary contrast too low: $btnRatio", btnRatio >= 4.5f)
            }
        }

        // Non-obsidian light themes have genuinely tinted backgrounds (not pure white)
        val coloredLights = AppThemes.families.filter { it.id != "obsidian" }.map { it.light }
        assertTrue(coloredLights.all { it.background != Color.White && it.surface != Color.White })
        // Every non-obsidian light background is unique
        assertEquals(coloredLights.size, coloredLights.map { it.background }.distinct().size)
        // Gradient themes are present
        assertTrue(AppThemes.families.count { it.light.hasGradient && it.dark.hasGradient } >= 4)
    }

    @Test
    fun viewModel_selectThemePersistsAndToggleSwapsSameFamilyLightDark() {
        val vm = GrammarViewModel(app)
        assertEquals(AppThemes.DEFAULT_DARK_ID, vm.selectedThemeId.value)
        assertTrue(vm.isDarkTheme.value)

        // Toggle default Obsidian <-> Porcelain
        vm.toggleTheme()
        assertEquals(AppThemes.DEFAULT_LIGHT_ID, vm.selectedThemeId.value)
        assertFalse(vm.isDarkTheme.value)

        // Select Ocean Blue Dark, toggle flips to Ocean Blue Light (same family!)
        vm.selectTheme("ocean_dark")
        assertEquals("ocean_dark", vm.selectedThemeId.value)
        assertTrue(vm.isDarkTheme.value)

        vm.toggleTheme()
        assertEquals("ocean_light", vm.selectedThemeId.value)
        assertFalse(vm.isDarkTheme.value)

        // setThemeMode switches directly to Dark variant of current family
        vm.setThemeMode(true)
        assertEquals("ocean_dark", vm.selectedThemeId.value)
        assertTrue(vm.isDarkTheme.value)

        // Persists across recreation
        val recreated = GrammarViewModel(app)
        assertEquals("ocean_dark", recreated.selectedThemeId.value)
        assertTrue(recreated.isDarkTheme.value)

        // Legacy theme IDs resolve gracefully
        assertEquals("lavender_light", AppThemes.findById("lavender_mist").id)
        assertEquals("indigo_dark", AppThemes.findById("tokyo_night").id)
    }

    @Test
    fun homeScreen_themePickerSwitchesModeAndAppliesFamily() {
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

        // Flip to Light mode inside sheet — Obsidian immediately switches to Porcelain
        composeRule.onNodeWithTag("theme_mode_light").performClick()
        composeRule.waitForIdle()
        assertEquals(AppThemes.DEFAULT_LIGHT_ID, vm.selectedThemeId.value)
        assertFalse(vm.isDarkTheme.value)

        // Filter to Warm & Sunset and pick Sunset Coral Light
        composeRule.onNodeWithTag("theme_category_warm").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("theme_picker_grid")
            .performScrollToNode(hasTestTag("theme_option_sunset_light"))
        composeRule.onNodeWithTag("theme_option_sunset_light").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals("sunset_light", vm.selectedThemeId.value)
        assertFalse(vm.isDarkTheme.value)

        // Flip to Dark mode — switches directly to Sunset Coral Dark!
        composeRule.onNodeWithTag("theme_mode_dark").performClick()
        composeRule.waitForIdle()
        assertEquals("sunset_dark", vm.selectedThemeId.value)
        assertTrue(vm.isDarkTheme.value)
    }
}
