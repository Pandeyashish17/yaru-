package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.UniversalSavedItem
import com.example.data.UniversalSavedStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UniversalSavedStoreTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        UniversalSavedStore.clearAll(context)
    }

    @Test
    fun toggleSave_addsAndRemovesAnyContentTypeCleanly() {
        val signItem = UniversalSavedItem(
            id = "sign:no_smoking",
            sourceLabel = "Safety Sign · Prohibition",
            primaryKo = "금연",
            meaningEn = "No Smoking",
            meaningNe = "धूम्रपान निषेध",
            speakText = "금연"
        )
        val labelLine = UniversalSavedItem(
            id = "label_line:MED-01:식후 30분",
            sourceLabel = "Label Line · MED-01",
            primaryKo = "식후 30분",
            meaningEn = "30 minutes after meals",
            meaningNe = "खाना खाएको ३० मिनेटपछि",
            speakText = "식후 30분"
        )

        assertTrue(UniversalSavedStore.toggleSave(context, signItem))
        assertTrue(UniversalSavedStore.isSaved(context, "sign:no_smoking"))

        assertTrue(UniversalSavedStore.toggleSave(context, labelLine))
        val allAfterTwo = UniversalSavedStore.getAll(context)
        assertEquals(2, allAfterTwo.size)
        // Most recently saved appears first for fresh Study Deck ordering
        assertEquals("label_line:MED-01:식후 30분", allAfterTwo.first().id)

        // Toggling again removes it
        assertFalse(UniversalSavedStore.toggleSave(context, signItem))
        assertFalse(UniversalSavedStore.isSaved(context, "sign:no_smoking"))
        assertEquals(1, UniversalSavedStore.savedItems.value.size)
    }

    @Test
    fun saveCustom_createsPersistedCardAndRemoveByIdDeletesIt() {
        val custom = UniversalSavedStore.saveCustom(
            context = context,
            primaryKo = "실수령액",
            meaningEn = "Net take-home pay",
            meaningNe = "हातमा आउने वास्तविक तलब",
            extraNote = "Pay stub line"
        )

        assertTrue(custom.id.startsWith("custom:"))
        val list = UniversalSavedStore.getAll(context)
        assertEquals(1, list.size)
        assertEquals("실수령액", list.first().primaryKo)
        assertEquals("Net take-home pay", list.first().meaningEn)
        assertEquals("हातमा आउने वास्तविक तलब", list.first().meaningNe)
        assertEquals("Pay stub line", list.first().extraNote)

        UniversalSavedStore.removeById(context, custom.id)
        assertTrue(UniversalSavedStore.getAll(context).isEmpty())
    }
}
