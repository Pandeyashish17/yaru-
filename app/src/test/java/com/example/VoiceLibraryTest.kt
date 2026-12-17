package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.VoiceLibraryRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VoiceLibraryTest {

    @Test
    fun repository_persistsPhoneTtsSpeedAndCleansUpLegacyOfflineVoices() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = VoiceLibraryRepository(context)

        // Default speed is 1.0f and clamps cleanly between 0.50x and 1.50x
        repo.setSpeakingSpeed(1.27f)
        assertEquals(1.27f, repo.getSpeakingSpeed(), 0.001f)
        repo.setSpeakingSpeed(2.5f)
        assertEquals(1.50f, repo.getSpeakingSpeed(), 0.001f)
        repo.setSpeakingSpeed(0.1f)
        assertEquals(0.50f, repo.getSpeakingSpeed(), 0.001f)

        // Legacy offline voice directory is cleaned up cleanly
        val legacyDir = File(context.filesDir, "korean_voices/melo_kr")
        legacyDir.mkdirs()
        File(legacyDir, "model.onnx").writeText("dummy")
        repo.cleanupLegacyVoiceDownloads()
        assertFalse(File(context.filesDir, "korean_voices").exists())
    }
}
