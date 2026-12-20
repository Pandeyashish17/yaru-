package com.example

import com.example.util.AppUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppUpdateCheckerTest {

    @Test
    fun appBuildConfigIsVersion2_0_0() {
        assertEquals(2, BuildConfig.VERSION_CODE)
        assertEquals("2.0.0", BuildConfig.VERSION_NAME)
    }

    @Test
    fun sameOrLowerVersionCodeReturnsNull() {
        val sameJson = """
            {
              "versionCode": 2,
              "versionName": "2.0.0",
              "apkUrl": "https://github.com/Pandeyashish17/yaru-/releases/download/v2.0/app-debug.apk",
              "updateMessage": "Hello.. New version available!",
              "mandatory": false
            }
        """.trimIndent()

        assertNull(AppUpdateChecker.parseUpdateJson(sameJson, installedVersionCode = 2))
        assertNull(AppUpdateChecker.parseUpdateJson(sameJson, installedVersionCode = 3))
    }

    @Test
    fun higherVersionCodeTriggersUpdateDialogWithJsonFields() {
        val nextJson = """
            {
              "versionCode": 3,
              "versionName": "3.0.0",
              "apkUrl": "https://github.com/Pandeyashish17/yaru-/releases/download/v3.0/app-debug.apk",
              "updateMessage": "Version 3 is out!",
              "mandatory": true
            }
        """.trimIndent()

        val info = AppUpdateChecker.parseUpdateJson(nextJson, installedVersionCode = BuildConfig.VERSION_CODE)
        assertNotNull(info)
        assertEquals(3, info!!.versionCode)
        assertEquals("3.0.0", info.versionName)
        assertEquals(
            "https://github.com/Pandeyashish17/yaru-/releases/download/v3.0/app-debug.apk",
            info.apkUrl
        )
        assertEquals("Version 3 is out!", info.updateMessage)
        assertTrue(info.mandatory)
    }

    @Test
    fun invalidOrPlaceholderUrlsAreIgnoredSilently() {
        val placeholder = """
            {
              "versionCode": 5,
              "versionName": "5.0.0",
              "apkUrl": "YOUR_APK_DOWNLOAD_LINK",
              "updateMessage": "Broken",
              "mandatory": false
            }
        """.trimIndent()
        assertNull(AppUpdateChecker.parseUpdateJson(placeholder, installedVersionCode = 2))

        val httpOnly = """
            {
              "versionCode": 5,
              "versionName": "5.0.0",
              "apkUrl": "http://example.com/app.apk",
              "updateMessage": "Insecure",
              "mandatory": false
            }
        """.trimIndent()
        assertNull(AppUpdateChecker.parseUpdateJson(httpOnly, installedVersionCode = 2))
        assertNull(AppUpdateChecker.parseUpdateJson("{bad json", installedVersionCode = 2))
        assertFalse(AppUpdateChecker.parseUpdateJson(
            """{"versionCode": 3, "apkUrl": "https://example.com/app.apk", "updateMessage": "ok"}""",
            installedVersionCode = 2
        )!!.mandatory)
    }
}
