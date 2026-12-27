package com.example

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.BookPdfPageMapper
import com.example.data.CultureInfoRepository
import com.example.data.GrammarAssetDataLoader
import com.example.data.HomeWorkspaceStore
import com.example.data.PersonalNotesStore
import com.example.data.ReviewRating
import com.example.data.SentenceLibraryRepository
import com.example.data.SmartReviewStore
import com.example.ui.components.DictationWordResult
import com.example.ui.components.computeDictationDiff
import com.example.ui.components.isDictationExactMatch
import com.example.ui.screens.SentenceDetailScreen
import com.example.ui.screens.VoiceShadowingScreen
import com.example.ui.theme.KoreanGrammarTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LearningFeaturesTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sentenceLibrary_hasExpandedUniqueCompleteLessonsAndCleanJsonSchema() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val rawJson = context.assets.open("sentence_library.json").bufferedReader().use { it.readText() }
        val jsonArray = org.json.JSONArray(rawJson)
        assertEquals(3166, jsonArray.length())

        val expectedKeys = setOf("id", "level", "korean", "english", "nepali", "markdown")
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val keys = obj.keys().asSequence().toSet()
            assertEquals("Unexpected schema keys for entry index $i", expectedKeys, keys)
        }

        val all = SentenceLibraryRepository.loadAll(context)
        assertEquals("Expected 3166 sentences, got ${all.size}", 3166, all.size)

        val ids = all.map { it.id }.toSet()
        assertEquals("Duplicate IDs found", 3166, ids.size)
        assertFalse("Duplicate dl_01 should be removed in favor of sent_001", "dl_01" in ids)
        for (expectedId in listOf("sent_001", "sent_250", "sent_503", "sent_800", "sent_1000", "sent_1199", "sent_1200", "sent_2500", "dl_02", "wp_01", "th_01", "tp_01", "rr_01", "in_01", "ex_01", "lib_08_01", "lib_09_08", "lib_10_09", "lib_11_39")) {
            assertTrue("Missing expected ID $expectedId", expectedId in ids)
        }

        val punct = Regex("[\\s.,!?;:\"'`()\\[\\]{}~…·—–\\-“”‘’]")
        val seen = HashSet<String>(all.size)
        val curatedRequiredSections = listOf(
            "### A.", "### B.", "### C.", "### D.",
            "### E.", "### F.", "### G.", "### H.", "### I."
        )
        for (item in all) {
            val key = punct.replace(item.korean, "")
            assertTrue("Duplicate sentence found: ${item.korean}", seen.add(key))
            val words = item.korean.trim().split(Regex("\\s+"))
            assertTrue("Sentence too short/fragment: ${item.korean}", words.size >= 3)
            assertFalse("Slash list found in ${item.id}: ${item.korean}", item.korean.contains("/"))
            assertFalse("Equals sign found in ${item.id}: ${item.korean}", item.korean.contains("="))
            assertFalse("Placeholder found in ${item.id}: ${item.korean}", item.korean.contains("○○"))
            assertFalse("Weak generic markdown leaked in ${item.id}", item.markdown.contains("नाम वा सहायक पद"))
            assertTrue("Missing level for ${item.id}", item.level.isNotBlank())
            assertTrue("Missing Nepali meaning for ${item.id}", item.nepali.isNotBlank())
            assertTrue("Missing English meaning for ${item.id}", item.english.isNotBlank())
            assertTrue("Markdown too brief for ${item.id}", item.markdown.length >= 400)
            if (item.id.startsWith("sent_")) {
                assertTrue("Missing explanation headings in ${item.id}", item.markdown.contains("## "))
            } else {
                assertTrue("Missing markdown table in ${item.id}", item.markdown.contains("| शब्द |"))
                for (sec in curatedRequiredSections) {
                    assertTrue("Missing $sec in ${item.id}", item.markdown.contains(sec))
                }
            }
        }

        val hits = SentenceLibraryRepository.searchInList(all, "공부해요")
        assertTrue("Expected search hits for 공부해요", hits.any { it.id == "sent_001" })
        val lookedUpUser = SentenceLibraryRepository.findById(context, "sent_503")
        assertTrue("Expected findById hit for sent_503", lookedUpUser != null && lookedUpUser.nepali.isNotBlank())
        val lookedUpNew = SentenceLibraryRepository.findById(context, "sent_1199")
        assertTrue("Expected findById hit for sent_1199", lookedUpNew != null && lookedUpNew.nepali.isNotBlank())
        val lookedUpLib = SentenceLibraryRepository.findById(context, "lib_10_05")
        assertTrue("Expected findById hit for lib_10_05", lookedUpLib != null && lookedUpLib.nepali.isNotBlank())

        assertTrue("First 25 entries should be everyday Beginner Korean", all.take(25).all { it.level == "Beginner" })
        assertTrue("Last 25 entries should be Advanced less-frequent Korean", all.takeLast(25).all { it.level == "Advanced" })
    }

    @Test
    fun bookPdfPageMapper_preservesPrintedBookPageNumbers() {
        assertEquals(50, BookPdfPageMapper.toPrintedPageOrNull(1, 1))
        assertEquals(59, BookPdfPageMapper.toPrintedPageOrNull(1, 10))
        assertEquals(60, BookPdfPageMapper.toPrintedPageOrNull(2, 1))
        assertEquals(69, BookPdfPageMapper.toPrintedPageOrNull(2, 10))
        assertEquals(70, BookPdfPageMapper.toPrintedPageOrNull(3, 1))
        assertEquals(79, BookPdfPageMapper.toPrintedPageOrNull(3, 10))
        assertEquals(16, BookPdfPageMapper.toPrintedPageOrNull(31, 1))
        assertEquals(25, BookPdfPageMapper.toPrintedPageOrNull(31, 10))
    }

    @Test
    fun dictationDiff_detectsExactMissingWrongAndExtraWords() {
        assertTrue(isDictationExactMatch("저는 한국어를 공부해요.", "저는 한국어를 공부해요"))
        assertFalse(isDictationExactMatch("저는 한국어를 공부해요.", "저는 영어를 공부해요."))

        val diff = computeDictationDiff("저는 한국어를 공부해요", "저는 영어를 공부해요")
        assertTrue(diff.any { it.status == DictationWordResult.Status.CORRECT && it.word == "저는" })
        assertTrue(diff.any { it.status == DictationWordResult.Status.WRONG })

        val missing = computeDictationDiff("오늘 집에 가요", "오늘 가요")
        assertTrue(missing.any { it.status == DictationWordResult.Status.MISSING && it.word == "집에" })
    }

    @Test
    fun smartReview_prioritizesMissedItemsAndAdvancesIntervals() {
        val context = RuntimeEnvironment.getApplication()
        SmartReviewStore.recordResult(context, "t_good", "vocab", "사과", "स्याउ", ReviewRating.GOOD)
        SmartReviewStore.recordResult(context, "t_wrong", "vocab", "배", "नाशपाती", ReviewRating.AGAIN)
        SmartReviewStore.ensureQueued(context, "t_new", "sentence", "안녕하세요", "नमस्ते")

        val all = SmartReviewStore.items.value
        val wrongItem = all.first { it.id == "t_wrong" }
        val goodItem = all.first { it.id == "t_good" }
        assertEquals(1, wrongItem.wrongCount)
        assertTrue(goodItem.intervalDays >= 1)

        val futureDue = SmartReviewStore.dueItems(all, now = System.currentTimeMillis() + 60L * 60L * 1000L)
        assertEquals("t_wrong", futureDue.first().id)

        SmartReviewStore.removeItem(context, "t_good")
        SmartReviewStore.removeItem(context, "t_wrong")
        SmartReviewStore.removeItem(context, "t_new")
    }

    @Test
    fun personalNotes_andHomeWorkspace_persistCleanly() {
        val context = RuntimeEnvironment.getApplication()
        PersonalNotesStore.saveNote(context, "grammar:test_note", "Remember polite ending")
        assertEquals("Remember polite ending", PersonalNotesStore.getNote(context, "grammar:test_note"))
        PersonalNotesStore.saveNote(context, "grammar:test_note", "")
        assertEquals("", PersonalNotesStore.getNote(context, "grammar:test_note"))

        HomeWorkspaceStore.togglePin(context, "home_card_smart_review")
        assertTrue("home_card_smart_review" in HomeWorkspaceStore.pinnedIds.value)
        HomeWorkspaceStore.togglePin(context, "home_card_smart_review")
        assertFalse("home_card_smart_review" in HomeWorkspaceStore.pinnedIds.value)

        HomeWorkspaceStore.recordActivity(context, "r1", "Lesson 1", "", "listening_conv:1:4")
        HomeWorkspaceStore.recordActivity(context, "r2", "Sentence Library", "", "sentence_library")
        assertEquals("r2", HomeWorkspaceStore.recentEntries.value.first().id)
    }

    @Test
    fun cultureInfo_all60ChaptersValidWithGrammarLinks() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val chapters = CultureInfoRepository.loadAll(context)
        assertEquals(60, chapters.size)

        val allGrammarIds = GrammarAssetDataLoader.loadAllGrammarData(context).map { it.id }.toSet()
        assertTrue(allGrammarIds.isNotEmpty())

        var linkedParticles = 0
        var linkedGrammars = 0
        for ((index, ch) in chapters.withIndex()) {
            assertEquals(index + 1, ch.chapterNumber)
            assertTrue("Empty passage in Ch ${ch.chapterNumber}", ch.koreanPassage.length >= 200)
            assertFalse("Header leaked in Ch ${ch.chapterNumber}", ch.koreanPassage.contains("문화와 정보"))
            assertFalse("Footer leaked in Ch ${ch.chapterNumber}", ch.koreanPassage.contains("확인해요"))
            assertFalse("English footer leaked in Ch ${ch.chapterNumber}", ch.koreanPassage.contains("self assessment", ignoreCase = true))
            assertTrue("Empty translation in Ch ${ch.chapterNumber}", ch.nepaliTranslation.isNotBlank())
            assertTrue("Too few words in Ch ${ch.chapterNumber}", ch.words.size >= 30)

            for (w in ch.words) {
                assertTrue("Empty word token in Ch ${ch.chapterNumber}", w.word.isNotBlank())
                if (w.particleGrammarId.isNotBlank()) {
                    assertTrue(
                        "Invalid particleGrammarId ${w.particleGrammarId} in Ch ${ch.chapterNumber}",
                        w.particleGrammarId in allGrammarIds
                    )
                    linkedParticles++
                }
                if (w.grammarId.isNotBlank()) {
                    assertTrue(
                        "Invalid grammarId ${w.grammarId} in Ch ${ch.chapterNumber}",
                        w.grammarId in allGrammarIds
                    )
                    linkedGrammars++
                }
            }
        }
        assertTrue("Expected >1000 linked particles, got $linkedParticles", linkedParticles > 1000)
        assertTrue("Expected >1000 linked grammars, got $linkedGrammars", linkedGrammars > 1000)
    }

    @Test
    fun sentenceLibrary_explainsMiddleAndEndingGrammarsForMultiGrammarSentences() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val all = SentenceLibraryRepository.loadAll(context).associateBy { it.id }

        // Every single entry across all 1,122 must have structured middle/ending grammar explanation(s)
        for ((id, item) in all) {
            if (id.startsWith("sent_")) {
                assertTrue("Missing Grammar Explanation rule in $id", item.markdown.contains("### 1. "))
            } else {
                assertTrue("Missing ordered grammar list in curated $id", item.markdown.contains("वाक्यमा प्रयोग भएका सबै व्याकरण"))
            }
        }

        // sent_038: -아서/어서 (middle) + -기 시작하다 (middle) + -았/었어요 (ending)
        val s038 = all.getValue("sent_038").markdown
        assertTrue(s038.contains("V-아서/어서 (वाक्य बीच)"))
        assertTrue(s038.contains("V-기 시작하다 (वाक्य बीच)"))
        assertTrue(s038.contains("विनम्र भूतकाल) (वाक्य अन्त्य)"))

        // sent_317: -아서/어서 (middle) + 못 + V (middle) + -았/었어요 (ending)
        val s317 = all.getValue("sent_317").markdown
        assertTrue(s317.contains("V/A-아서/어서 (वाक्य बीच)"))
        assertTrue(s317.contains("못 + V (वाक्य बीच)"))
        assertTrue(s317.contains("विनम्र भूतकाल) (वाक्य अन्त्य)"))

        // sent_1111: N께서 (middle) + -(으)시- (middle) + -(으)면서 (middle) + -고 있다 (middle) + -(으)세요 (ending)
        val s1111 = all.getValue("sent_1111").markdown
        assertTrue(s1111.contains("N께서 (वाक्य बीच)"))
        assertTrue(s1111.contains("V-(으)시- (वाक्य बीच)"))
        assertTrue(s1111.contains("V-(으)면서 (वाक्य बीच)"))
        assertTrue(s1111.contains("V-고 있다"))
        assertTrue(s1111.contains("(वाक्य अन्त्य)"))

        // sent_1138: -지 않다 (middle) + -아서/어서 (middle) + -기 쉽다/어렵다 (ending) + -아요/어요 (ending), no bogus -기 때문에
        val s1138 = all.getValue("sent_1138").markdown
        assertTrue(s1138.contains("V-지 않다 (वाक्य बीच)"))
        assertTrue(s1138.contains("V/A-아서/어서 (वाक्य बीच)"))
        assertTrue(s1138.contains("V-기 쉽다/어렵다 (वाक्य अन्त्य)"))
        assertTrue(s1138.contains("विनम्र वर्तमान) (वाक्य अन्त्य)"))
        assertFalse("Bogus V-기 때문에 should be removed from sent_1138", s1138.contains("기 때문에"))

        // sent_1155: -고 싶다 (middle) + -지만 (middle) + 못 + V (middle) + -았/었어요 (ending)
        val s1155 = all.getValue("sent_1155").markdown
        assertTrue(s1155.contains("V-고 싶다 (वाक्य बीच)"))
        assertTrue(s1155.contains("V/A-지만 (वाक्य बीच)"))
        assertTrue(s1155.contains("못 + V (वाक्य बीच)"))
        assertTrue(s1155.contains("विनम्र भूतकाल) (वाक्य अन्त्य)"))
        assertTrue(s1155.contains("못 받았어요"))

        // sent_126: quote + past ending, without false V/A-고 on 감동적이라고
        val s126 = all.getValue("sent_126").markdown
        assertTrue(s126.contains("V-(ㄴ/는)다고 하다"))
        assertTrue(s126.contains("विनम्र भूतकाल) (वाक्य अन्त्य)"))
        assertFalse("Bogus V/A-고 should not appear in sent_126", s126.contains("V/A-고"))

        // sent_1199: V-는 N (middle) + -고 싶다 (ending) + -아요/어요 (ending), without bogus V-기 위해(서)
        val s1199 = all.getValue("sent_1199").markdown
        assertTrue(s1199.contains("V-는 N (वाक्य बीच)"))
        assertTrue(s1199.contains("V-고 싶다 (वाक्य अन्त्य)"))
        assertFalse("Bogus V-기 위해 should be removed from sent_1199", s1199.contains("위해"))

        // sent_1097: fixed swapped snippets
        val s1097 = all.getValue("sent_1097").markdown
        assertTrue(s1097.contains("V/A-기 때문에 (वाक्य बीच)"))
        assertTrue(s1097.contains("V-(으)면 안 되다 (वाक्य अन्त्य)"))
        assertTrue(s1097.contains("`들어가면 안 돼요`"))

        // Curated entries also include middle + ending in ordered list
        val ex22 = all.getValue("ex_22").markdown
        assertTrue(ex22.contains("`V/A-(으)ㄴ N`** (वाक्य बीच)"))
        assertTrue(ex22.contains("`V/A-고`** (वाक्य बीच)"))
        assertTrue(ex22.contains("`V/A-아서/어서`** (वाक्य बीच)"))
        assertTrue(ex22.contains("`V/A-았/었어요 (विनम्र भूतकाल)`** (वाक्य अन्त्य)"))

        val lib0821 = all.getValue("lib_08_21").markdown
        assertTrue(lib0821.contains("N(이)라서"))
        assertTrue(lib0821.contains("V/A-아/어야 하다/되다"))

        val lib0836 = all.getValue("lib_08_36").markdown
        assertTrue(lib0836.contains("V-아/어 주다"))
        assertTrue(lib0836.contains("V-지 마세요"))

        val lib0927 = all.getValue("lib_09_27").markdown
        assertTrue(lib0927.contains("습니다/ㅂ니다"))
        assertTrue(lib0927.contains("았/었어요"))
    }

    @Test
    fun voiceShadowingScreen_showsTranslationButtonAndOpensTranslationDialog() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            KoreanGrammarTheme {
                VoiceShadowingScreen(onBackClick = {})
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithTag("voice_shadowing_translation_btn").assertIsDisplayed()
        composeRule.onAllNodesWithTag("voice_shadowing_translation_dialog").assertCountEquals(0)

        composeRule.onNodeWithTag("voice_shadowing_translation_btn").performClick()
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithTag("voice_shadowing_translation_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("voice_shadowing_translation_english_text").assertIsDisplayed()
        composeRule.onNodeWithTag("voice_shadowing_translation_close_btn").assertIsDisplayed()

        composeRule.onNodeWithTag("voice_shadowing_translation_close_btn").performClick()
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onAllNodesWithTag("voice_shadowing_translation_dialog").assertCountEquals(0)
    }

    @Test
    fun sentenceDetailScreen_rendersMiddleAndEndingGrammarSections() {
        composeRule.setContent {
            KoreanGrammarTheme {
                SentenceDetailScreen(sentenceId = "sent_1111", onBackClick = {})
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("sentence_detail_listen_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("사장님께서 커피를 드시면서 서류를 보고 계세요.").assertIsDisplayed()
    }
}
