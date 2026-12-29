package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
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
    fun appThemes_has12Families24UniquePresetsWithMulticolorAndHighContrast() {
        val expectedFamilies = listOf(
            "obsidian",
            "creamy_vibrant",
            "color_pop",
            "candy_pop",
            "tropical_paradise",
            "aurora",
            "sunset_festival",
            "ocean_reef",
            "sakura_garden",
            "citrus_pop",
            "retro_arcade",
            "rainbow_pastel"
        )
        assertEquals(12, AppThemes.families.size)
        assertEquals(expectedFamilies, AppThemes.families.map { it.id })
        assertEquals(24, AppThemes.all.size)
        assertEquals(AppThemes.all.size, AppThemes.all.map { it.id }.distinct().size)

        // Default remains Obsidian dark paired with Porcelain light (unchanged, non-multicolor)
        val defaultDark = AppThemes.findById(AppThemes.DEFAULT_DARK_ID)
        val defaultLight = AppThemes.toggledVariant(AppThemes.DEFAULT_DARK_ID)
        assertEquals(AppThemes.DEFAULT_DARK_ID, defaultDark.id)
        assertEquals("obsidian", defaultDark.familyId)
        assertFalse("Obsidian dark must stay monochrome", defaultDark.isMulticolor)
        assertFalse("Obsidian light must stay monochrome", defaultLight.isMulticolor)
        assertEquals(AppThemes.DEFAULT_LIGHT_ID, defaultLight.id)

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
                assertEquals(preset.isMulticolor, ext.isMulticolor)

                val textBgRatio = contrastRatio(preset.textPrimary, preset.background)
                val textSurfRatio = contrastRatio(preset.textPrimary, preset.surface)
                val secSurfRatio = contrastRatio(preset.textSecondary, preset.surface)
                val btnRatio = contrastRatio(preset.onPrimary, preset.primary)

                assertTrue("${preset.id} text/bg contrast too low: $textBgRatio", textBgRatio >= 7.0f)
                assertTrue("${preset.id} text/surface contrast too low: $textSurfRatio", textSurfRatio >= 7.0f)
                assertTrue("${preset.id} textSecondary/surface contrast too low: $secSurfRatio", secSurfRatio >= 4.5f)
                assertTrue("${preset.id} onPrimary/primary contrast too low: $btnRatio", btnRatio >= 4.5f)

                if (fam.id != "obsidian") {
                    assertTrue("${preset.id} must be multicolor", preset.isMulticolor)
                    assertEquals("${preset.id} must have 6 accents", 6, preset.accentPalette.size)
                    assertEquals("${preset.id} must have 6 distinct accents", 6, preset.accentPalette.distinct().size)
                    if (fam.id == "color_pop") {
                        assertFalse("${preset.id} must have NO gradient", preset.hasGradient)
                        assertTrue("${preset.id} must disable gradients", preset.disableGradients && ext.disableGradients)
                        assertTrue("${preset.id} must use solid colorful buttons", preset.solidColorfulButtons && ext.solidColorfulButtons)
                        assertEquals(preset.accentPalette[0], ext.cardSurfaceFor(0, preset.surface))
                        assertEquals(1, ext.gradientStops(0, 6).distinct().size)
                        val solidFgRatio = contrastRatio(ext.cardContentFor(0, preset.textPrimary), ext.cardSurfaceFor(0, preset.surface))
                        assertTrue("${preset.id} solid button text contrast too low: $solidFgRatio", solidFgRatio >= 4.5f)
                    } else {
                        assertTrue("${preset.id} must have a 3-stop gradient", preset.hasGradient && ext.bgGradientMid != null)
                    }
                    assertNotEquals(
                        "${preset.id} adjacent card surfaces must differ",
                        ext.cardSurfaceFor(0, preset.surface),
                        ext.cardSurfaceFor(1, preset.surface)
                    )
                    assertNotEquals(
                        "${preset.id} card surface 1 and 2 must differ",
                        ext.cardSurfaceFor(1, preset.surface),
                        ext.cardSurfaceFor(2, preset.surface)
                    )
                    assertNotEquals(
                        "${preset.id} primary/secondary must differ",
                        preset.primary,
                        preset.secondary
                    )
                }
            }
        }

        // All 10 tinted non-obsidian light themes have uniquely tinted backgrounds (not pure white)
        val coloredLights = AppThemes.families.filter { it.id != "obsidian" && it.id != "color_pop" }.map { it.light }
        assertEquals(10, coloredLights.size)
        assertTrue(coloredLights.all { it.background != Color.White })
        assertEquals(coloredLights.size, coloredLights.map { it.background }.distinct().size)

        val creamy = AppThemes.findFamily("creamy_vibrant")
        assertTrue(creamy.light.boldSaturated)
        assertTrue(creamy.dark.boldSaturated)
        assertNotEquals(Color.White, creamy.light.background)

        val colorPop = AppThemes.findFamily("color_pop")
        assertEquals(Color.White, colorPop.light.background)
        assertEquals(Color.White, colorPop.light.surface)
        assertTrue(colorPop.light.solidColorfulButtons)
        assertTrue(colorPop.light.disableGradients)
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

        // Select Ocean Reef Dark, toggle flips to Ocean Reef Light (same family!)
        vm.selectTheme("ocean_reef_dark")
        assertEquals("ocean_reef_dark", vm.selectedThemeId.value)
        assertTrue(vm.isDarkTheme.value)

        vm.toggleTheme()
        assertEquals("ocean_reef_light", vm.selectedThemeId.value)
        assertFalse(vm.isDarkTheme.value)

        // setThemeMode switches directly to Dark variant of current family
        vm.setThemeMode(true)
        assertEquals("ocean_reef_dark", vm.selectedThemeId.value)
        assertTrue(vm.isDarkTheme.value)

        // Persists across recreation
        val recreated = GrammarViewModel(app)
        assertEquals("ocean_reef_dark", recreated.selectedThemeId.value)
        assertTrue(recreated.isDarkTheme.value)

        // Legacy theme IDs resolve gracefully to the new multicolor families
        assertEquals("rainbow_pastel_light", AppThemes.findById("lavender_mist").id)
        assertEquals("retro_arcade_dark", AppThemes.findById("tokyo_night").id)
        assertEquals("ocean_reef_dark", AppThemes.findById("ocean_dark").id)
        assertEquals("sunset_festival_light", AppThemes.findById("sunset_light").id)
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

        // Filter to Warm & Sunset and pick Sunset Festival Light
        composeRule.onNodeWithTag("theme_category_warm").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("theme_picker_grid")
            .performScrollToNode(hasTestTag("theme_option_sunset_festival_light"))
        composeRule.onNodeWithTag("theme_option_sunset_festival_light").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals("sunset_festival_light", vm.selectedThemeId.value)
        assertFalse(vm.isDarkTheme.value)

        // Flip to Dark mode — switches directly to Sunset Festival Dark!
        composeRule.onNodeWithTag("theme_mode_dark").performClick()
        composeRule.waitForIdle()
        assertEquals("sunset_festival_dark", vm.selectedThemeId.value)
        assertTrue(vm.isDarkTheme.value)
    }
}
