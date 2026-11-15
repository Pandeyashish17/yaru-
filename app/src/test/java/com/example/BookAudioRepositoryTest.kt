package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BookAudioRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BookAudioRepositoryTest {

    @Test
    fun all299AudioTracksLoadAcross60Chapters() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tracks = BookAudioRepository.getAllTracks(context)
        assertEquals(299, tracks.size)
        assertTrue(tracks.all { it.url.startsWith("https://") })

        val chapters = tracks.map { it.chapterNumber }.toSet()
        assertEquals(60, chapters.size)
        for (ch in 1..60) {
            assertTrue("Missing chapter $ch", chapters.contains(ch))
        }

        val ch10Tracks = BookAudioRepository.getTracksForChapter(context, 10)
        assertEquals(listOf(73, 74, 75, 76, 77), ch10Tracks.map { it.trackNumber })

        val ch33Tracks = BookAudioRepository.getTracksForChapter(context, 33)
        assertEquals(listOf(188, 189, 190, 192), ch33Tracks.map { it.trackNumber })
    }
}
