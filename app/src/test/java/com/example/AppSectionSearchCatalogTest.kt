package com.example

import com.example.data.AppSearchAction
import com.example.data.AppSectionSearchCatalog
import com.example.ui.theme.AppThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSectionSearchCatalogTest {

    @Test
    fun allEntriesHaveUniqueIdsAndNonBlankText() {
        val entries = AppSectionSearchCatalog.allEntries
        assertTrue(entries.size >= 60)

        val ids = entries.map { it.id }
        assertEquals("Duplicate catalog entry IDs found", ids.size, ids.toSet().size)

        entries.forEach { entry ->
            assertTrue("Blank title for ${entry.id}", entry.title.isNotBlank())
            assertTrue("Blank subtitle for ${entry.id}", entry.subtitle.isNotBlank())
            assertTrue("Empty keywords for ${entry.id}", entry.keywords.isNotEmpty())
        }
    }

    @Test
    fun blankQueryReturnsNoResults() {
        assertTrue(AppSectionSearchCatalog.search("").isEmpty())
        assertTrue(AppSectionSearchCatalog.search("   ").isEmpty())
    }

    @Test
    fun irregularVerbsQueryReturnsIrregularVerbsCardFirst() {
        val hits = AppSectionSearchCatalog.search("irregular verbs")
        assertTrue(hits.isNotEmpty())
        assertEquals("irregular_verbs", hits.first().id)
        assertEquals("Irregular Verbs (불규칙 동사)", hits.first().title)
    }

    @Test
    fun adverbQueryMatchesAdverbsCardFirst() {
        val hits = AppSectionSearchCatalog.search("adverb")
        assertTrue(hits.isNotEmpty())
        assertEquals("adverbs", hits.first().id)
        assertEquals("Adverbs (부사)", hits.first().title)
    }

    @Test
    fun themeQueryShowsThemeButtonAndThemeEntries() {
        val hits = AppSectionSearchCatalog.search("theme", limit = 20)
        assertTrue(hits.isNotEmpty())
        assertEquals("action_themes", hits.first().id)
        assertTrue(hits.first().action is AppSearchAction.OpenThemePicker)

        val ids = hits.map { it.id }.toSet()
        assertTrue(ids.contains("theme_obsidian"))
        assertTrue(ids.contains("theme_creamy_vibrant"))
        assertTrue(ids.contains("theme_candy_pop"))
    }

    @Test
    fun darkAndLightModeQueriesReturnModeToggleActions() {
        val darkHits = AppSectionSearchCatalog.search("dark mode")
        assertTrue(darkHits.isNotEmpty())
        assertEquals("action_dark_mode", darkHits.first().id)
        assertEquals(AppSearchAction.SetThemeMode(isDark = true), darkHits.first().action)

        val lightHits = AppSectionSearchCatalog.search("light mode")
        assertTrue(lightHits.isNotEmpty())
        assertEquals("action_light_mode", lightHits.first().id)
        assertEquals(AppSearchAction.SetThemeMode(isDark = false), lightHits.first().action)
    }

    @Test
    fun appButtonsAndKeySectionsAreSearchable() {
        assertEquals("action_notifications", AppSectionSearchCatalog.search("notification").first().id)
        assertEquals("action_notifications", AppSectionSearchCatalog.search("reminder").first().id)
        assertEquals("action_wallpapers", AppSectionSearchCatalog.search("wallpaper").first().id)
        assertEquals("action_saved", AppSectionSearchCatalog.search("saved").first().id)
        assertEquals("grammar_cheat_sheet", AppSectionSearchCatalog.search("cheat sheet").first().id)
        assertEquals("daily_homework", AppSectionSearchCatalog.search("homework").first().id)
        assertEquals("verb_combinations", AppSectionSearchCatalog.search("verb combinations").first().id)
        assertEquals("books_library", AppSectionSearchCatalog.search("books library").first().id)
        assertEquals("synonyms", AppSectionSearchCatalog.search("비슷한말").first().id)
        assertEquals("antonyms", AppSectionSearchCatalog.search("반대말").first().id)
    }

    @Test
    fun allThemeFamiliesAreSearchableByName() {
        assertEquals(11, AppThemes.families.size)
        AppThemes.families.forEach { family ->
            val hits = AppSectionSearchCatalog.search(family.name, limit = 15)
            val match = hits.firstOrNull {
                it.action == AppSearchAction.SelectThemeFamily(family.id)
            }
            assertFalse("Theme family ${family.name} was not searchable", match == null)
        }
    }

    @Test
    fun smartReviewIsCompletelyRemovedFromSearchCatalog() {
        assertTrue(AppSectionSearchCatalog.search("smart review").isEmpty())
        assertTrue(AppSectionSearchCatalog.search("spaced repetition").isEmpty())
        assertTrue(AppSectionSearchCatalog.allEntries.none { it.id == "smart_review" })
    }
}
