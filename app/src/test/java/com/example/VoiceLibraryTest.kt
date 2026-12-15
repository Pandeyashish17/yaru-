package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.VoiceLibraryRepository
import com.example.model.VoiceSourceMode
import com.example.util.MeloOnnxEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun repository_managesSingleOfflineFemaleModelSpeedAndFallbackPreferences() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = VoiceLibraryRepository(context)
        repo.deleteOfflineModel()

        assertFalse(repo.isModelDownloaded())
        assertEquals(VoiceSourceMode.OFFLINE_FEMALE, repo.getSourceMode())

        // Continuous speed clamps cleanly between 0.50x and 1.50x
        repo.setSpeakingSpeed(1.27f)
        assertEquals(1.27f, repo.getSpeakingSpeed(), 0.001f)
        repo.setSpeakingSpeed(2.5f)
        assertEquals(1.50f, repo.getSpeakingSpeed(), 0.001f)
        repo.setSpeakingSpeed(0.1f)
        assertEquals(0.50f, repo.getSpeakingSpeed(), 0.001f)

        // Switching to Phone Default Voice persists cleanly
        repo.setSourceMode(VoiceSourceMode.PHONE_DEFAULT)
        assertEquals(VoiceSourceMode.PHONE_DEFAULT, repo.getSourceMode())

        // Simulate downloaded MeloTTS-Korean INT8 model inside filesDir/korean_voices/melo_kr
        val dir = repo.modelDir()
        File(dir, MeloOnnxEngine.CONFIG_FILE_NAME).writeText("""{"data":{"sampling_rate":44100,"add_blank":true}}""")
        File(dir, MeloOnnxEngine.SYMBOLS_FILE_NAME).writeText("""{"symbol_to_id":{"_":0},"language_id_map":{"KR":4}}""")
        File(dir, MeloOnnxEngine.MODEL_FILE_NAME).writeBytes(ByteArray(21_000_000) { 1 })

        assertTrue(repo.isModelDownloaded())
        assertTrue(repo.computeModelBytesOnDisk() >= 21_000_000L)

        // Deleting model clears disk files cleanly
        repo.deleteOfflineModel()
        assertFalse(repo.isModelDownloaded())
        assertEquals(0L, repo.computeModelBytesOnDisk())
    }
}
