package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.VoiceLibraryRepository
import com.example.model.VoiceGender
import com.example.model.VoiceQualityMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VoiceLibraryTest {

    @Test
    fun repository_catalogPreferencesAndOfflineStorageManagementWorkInsideFilesDir() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = VoiceLibraryRepository(context)
        repo.deleteAllOfflineAssets()

        val females = repo.voiceCatalog.filter { it.gender == VoiceGender.FEMALE }
        val males = repo.voiceCatalog.filter { it.gender == VoiceGender.MALE }
        assertTrue(females.size >= 5)
        assertTrue(males.size >= 5)
        assertTrue(repo.voiceCatalog.map { it.id }.distinct().size == repo.voiceCatalog.size)

        // Speed & quality preferences persist cleanly
        repo.setSpeakingSpeed(1.1f)
        repo.setQualityMode(VoiceQualityMode.STUDIO)
        assertEquals(1.1f, repo.getSpeakingSpeed(), 0.001f)
        assertEquals(VoiceQualityMode.STUDIO, repo.getQualityMode())

        // Simulate engine + 2 downloaded voices inside filesDir
        val engDir = repo.engineDir()
        val requiredFiles = listOf(
            "tts.json" to 150,
            "unicode_indexer.json" to 12000,
            "duration_predictor.onnx" to 250000,
            "text_encoder.onnx" to 1200000,
            "vector_estimator.onnx" to 5200000,
            "vocoder.onnx" to 10500000
        )
        requiredFiles.forEach { (name, minSize) ->
            File(engDir, name).writeBytes(ByteArray(minSize) { 1 })
        }
        assertTrue(repo.isEngineDownloaded())

        val firstVoice = females.first()
        val secondVoice = males.first()
        val validJson = """{"style_ttl":{"dims":[1,1,2],"data":[[[1,2]]]},"style_dp":{"dims":[1,1,2],"data":[[[3,4]]]}}""" + " ".repeat(1100)
        repo.getVoiceStyleFile(firstVoice.id).writeText(validJson)
        repo.getVoiceStyleFile(secondVoice.id).writeText(validJson)

        assertTrue(repo.isVoiceDownloaded(firstVoice.id))
        assertTrue(repo.isVoiceDownloaded(secondVoice.id))

        repo.setActiveVoiceId(secondVoice.id)
        assertEquals(secondVoice.id, repo.getActiveVoiceId())

        val info = repo.computeStorageInfo()
        assertTrue(info.isEngineDownloaded)
        assertEquals(2, info.downloadedVoiceCount)
        assertTrue(info.totalBytes > 17_000_000L)

        // Deleting active voice switches cleanly to remaining downloaded voice
        assertTrue(repo.deleteVoice(secondVoice.id))
        assertFalse(repo.isVoiceDownloaded(secondVoice.id))
        assertEquals(firstVoice.id, repo.getActiveVoiceId())

        // Delete all clears engine & styles
        repo.deleteAllOfflineAssets()
        assertFalse(repo.isEngineDownloaded())
        assertTrue(repo.getDownloadedVoiceIds().isEmpty())
        assertNull(repo.getActiveVoiceId())
        assertNotNull(repo.voiceCatalog.firstOrNull())
    }
}
