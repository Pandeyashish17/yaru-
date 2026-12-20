package com.example

import com.example.util.AppUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppUpdateCheckerTest {

    @Test
    fun parseUpdateJson_returnsInfoWhenRemoteVersionIsNewer() {
        val json = """
            {
              "versionCode": 5,
              "versionName": "1.4",
              "updateMessage": "Added 268 safety signs and voice shadowing improvements.",
              "newapkUrl": "https://github.com/Pandeyashish17/yaru--update/releases/download/v1.4/app.apk"
            }
        """.trimIndent()

        val info = AppUpdateChecker.parseUpdateJson(json, installedVersionCode = 1)
        assertNotNull(info)
        assertEquals(5, info!!.versionCode)
        assertEquals("1.4", info.versionName)
        assertEquals("Added 268 safety signs and voice shadowing improvements.", info.updateMessage)
        assertEquals(
            "https://github.com/Pandeyashish17/yaru--update/releases/download/v1.4/app.apk",
            info.newApkUrl
        )
    }

    @Test
    fun parseUpdateJson_returnsNullWhenSameOrOlderVersion() {
        val json = """
            {
              "versionCode": 2,
              "updateMessage": "Same version",
              "newapkUrl": "https://example.com/app.apk"
            }
        """.trimIndent()

        assertNull(AppUpdateChecker.parseUpdateJson(json, installedVersionCode = 2))
        assertNull(AppUpdateChecker.parseUpdateJson(json, installedVersionCode = 3))
    }

    @Test
    fun parseUpdateJson_acceptsNumericStringVersionCodeAndRejectsInvalidUrls() {
        val stringVersionJson = """
            {
              "versionCode": "3",
              "updateMessage": "Bug fixes",
              "newapkUrl": "https://example.com/update.apk"
            }
        """.trimIndent()
        val parsed = AppUpdateChecker.parseUpdateJson(stringVersionJson, installedVersionCode = 1)
        assertNotNull(parsed)
        assertEquals(3, parsed!!.versionCode)

        val httpJson = """
            {
              "versionCode": 9,
              "updateMessage": "Insecure link",
              "newapkUrl": "http://example.com/update.apk"
            }
        """.trimIndent()
        assertNull(AppUpdateChecker.parseUpdateJson(httpJson, installedVersionCode = 1))

        assertNull(AppUpdateChecker.parseUpdateJson("{not valid json", installedVersionCode = 1))
        assertNull(AppUpdateChecker.parseUpdateJson("{}", installedVersionCode = 1))
    }

    @Test
    fun parseUpdateJson_supportsApkUrlKeyAndMandatoryFlag() {
        val json = """
            {
              "versionCode": 6,
              "versionName": "1.5",
              "apkUrl": "https://example.com/yaru-1.5.apk",
              "updateMessage": "New version available!",
              "mandatory": true
            }
        """.trimIndent()
        val parsed = AppUpdateChecker.parseUpdateJson(json, installedVersionCode = 1)
        assertNotNull(parsed)
        assertEquals(6, parsed!!.versionCode)
        assertEquals("https://example.com/yaru-1.5.apk", parsed.newApkUrl)
        assertEquals(true, parsed.mandatory)

        val placeholderJson = """
            {
              "versionCode": 6,
              "versionName": "1.5",
              "apkUrl": "YOUR_APK_DOWNLOAD_LINK",
              "updateMessage": "New version available!",
              "mandatory": false
            }
        """.trimIndent()
        assertNull(AppUpdateChecker.parseUpdateJson(placeholderJson, installedVersionCode = 1))
    }
}
