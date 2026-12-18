package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.StudyProgressStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StudyProgressStoreTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        StudyProgressStore.clearAll(context)
    }

    @Test
    fun primitiveGettersAndPuttersRoundTrip() {
        assertEquals(7, StudyProgressStore.getInt(context, "missing_int", 7))
        StudyProgressStore.putInt(context, "sb_index", 6)
        assertEquals(6, StudyProgressStore.getInt(context, "sb_index"))

        assertEquals(42L, StudyProgressStore.getLong(context, "missing_long", 42L))
        StudyProgressStore.putLong(context, "last_ts", 1734500000L)
        assertEquals(1734500000L, StudyProgressStore.getLong(context, "last_ts"))

        assertEquals(1.0f, StudyProgressStore.getFloat(context, "missing_float", 1.0f), 0.0001f)
        StudyProgressStore.putFloat(context, "epub_ratio", 0.625f)
        assertEquals(0.625f, StudyProgressStore.getFloat(context, "epub_ratio"), 0.0001f)

        assertFalse(StudyProgressStore.getBoolean(context, "missing_bool", false))
        StudyProgressStore.putBoolean(context, "quiz_done", true)
        assertTrue(StudyProgressStore.getBoolean(context, "quiz_done"))

        assertEquals("fallback", StudyProgressStore.getString(context, "missing_str", "fallback"))
        assertNull(StudyProgressStore.getStringOrNull(context, "missing_str_null"))
        StudyProgressStore.putString(context, "search_filter", "Grammar")
        assertEquals("Grammar", StudyProgressStore.getString(context, "search_filter"))
        assertEquals("Grammar", StudyProgressStore.getStringOrNull(context, "search_filter"))
    }

    @Test
    fun collectionSerializationRoundTrips() {
        val stringSet = setOf("rule_1", "rule_4", "word_9")
        StudyProgressStore.putStringSet(context, "expanded_set", stringSet)
        assertEquals(stringSet, StudyProgressStore.getStringSet(context, "expanded_set"))

        val stringList = listOf("나는", "학교에", "갑니다")
        StudyProgressStore.putStringList(context, "sb_selected_tokens", stringList)
        assertEquals(stringList, StudyProgressStore.getStringList(context, "sb_selected_tokens"))

        val intList = listOf(12, 0, 5, 9)
        StudyProgressStore.putIntList(context, "quiz_queue", intList)
        assertEquals(intList, StudyProgressStore.getIntList(context, "quiz_queue"))

        val intMap = mapOf("0" to 2, "1" to 0, "4" to 3)
        StudyProgressStore.putIntMap(context, "quiz_answers", intMap)
        assertEquals(intMap, StudyProgressStore.getIntMap(context, "quiz_answers"))
    }

    @Test
    fun scrollPositionsAndValuesPersistAndClampNegatives() {
        assertEquals(0 to 0, StudyProgressStore.getScrollPosition(context, "vocab_list"))
        StudyProgressStore.saveScrollPosition(context, "vocab_list", index = 18, offset = 144)
        assertEquals(18 to 144, StudyProgressStore.getScrollPosition(context, "vocab_list"))

        StudyProgressStore.saveScrollPosition(context, "vocab_list", index = -5, offset = -12)
        assertEquals(0 to 0, StudyProgressStore.getScrollPosition(context, "vocab_list"))

        assertEquals(0, StudyProgressStore.getScrollValue(context, "grammar_detail"))
        StudyProgressStore.saveScrollValue(context, "grammar_detail", 920)
        assertEquals(920, StudyProgressStore.getScrollValue(context, "grammar_detail"))

        StudyProgressStore.saveScrollValue(context, "grammar_detail", -100)
        assertEquals(0, StudyProgressStore.getScrollValue(context, "grammar_detail"))
    }

    @Test
    fun removeRemoveByPrefixAndClearAllWorkAsExpected() {
        StudyProgressStore.putInt(context, "quiz_q_1", 1)
        StudyProgressStore.putInt(context, "quiz_q_2", 2)
        StudyProgressStore.putInt(context, "other_key", 9)

        StudyProgressStore.remove(context, "other_key")
        assertEquals(-1, StudyProgressStore.getInt(context, "other_key", -1))

        StudyProgressStore.removeByPrefix(context, "quiz_q_")
        assertEquals(-1, StudyProgressStore.getInt(context, "quiz_q_1", -1))
        assertEquals(-1, StudyProgressStore.getInt(context, "quiz_q_2", -1))

        StudyProgressStore.putString(context, "keep_me", "yes")
        StudyProgressStore.clearAll(context)
        assertNull(StudyProgressStore.getStringOrNull(context, "keep_me"))
    }
}
