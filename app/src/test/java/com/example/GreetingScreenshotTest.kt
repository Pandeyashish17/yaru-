package com.example

import com.example.data.VocabularyData
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VocabularyDataTest {

  @Test
  fun testVocabularyDataLoaded() {
    assertTrue(VocabularyData.categories.isNotEmpty())
    assertTrue(VocabularyData.allWords.isNotEmpty())
    assertTrue(VocabularyData.categories.any { it.id == "transportation" })
    assertTrue(VocabularyData.categories.any { it.id == "occupations" })
  }
}

