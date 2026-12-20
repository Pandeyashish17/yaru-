package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

const val APP_UPDATE_JSON_URL =
    "https://raw.githubusercontent.com/Pandeyashish17/yaru--update/main/update.json"

private const val LEGACY_UPDATE_PREFS_NAME = "yaru_app_update_prefs"

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val updateMessage: String,
    val mandatory: Boolean = false
)

sealed class AppUpdateDialogState {
    data class Available(val info: AppUpdateInfo) : AppUpdateDialogState()
    data class Downloading(
        val info: AppUpdateInfo,
        val progress: Float?,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : AppUpdateDialogState()
    data class ReadyToInstall(
        val info: AppUpdateInfo,
        val apkFile: File,
        val needsInstallPermission: Boolean = false
    ) : AppUpdateDialogState()
    data class DownloadFailed(
        val info: AppUpdateInfo,
        val reason: String
    ) : AppUpdateDialogState()
}

object AppUpdateChecker {

    private val checkClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val downloadClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun isInternetAvailable(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Parses update JSON (`versionCode`, `versionName`, `apkUrl`, `updateMessage`, `mandatory`)
     * and returns [AppUpdateInfo] only when remote `versionCode` is strictly greater than
     * [installedVersionCode] and `apkUrl` is a valid HTTPS link.
     */
    fun parseUpdateJson(
        rawJson: String,
        installedVersionCode: Int
    ): AppUpdateInfo? {
        return try {
            val obj = JSONObject(rawJson)
            val remoteVersionCode = obj.optInt("versionCode", -1).takeIf { it > 0 }
                ?: obj.optString("versionCode", "").trim().toIntOrNull()
                ?: return null
            if (remoteVersionCode <= installedVersionCode) return null

            val apkUrl = listOf(
                obj.optString("apkUrl", ""),
                obj.optString("newapkUrl", ""),
                obj.optString("newApkUrl", "")
            ).map { it.trim() }.firstOrNull { it.isNotEmpty() }.orEmpty()
            if (!apkUrl.startsWith("https://", ignoreCase = true)) return null

            val versionName = obj.optString("versionName", "").trim()
            val message = obj.optString("updateMessage", "").trim()
                .ifEmpty { "A newer version of the app is available." }
            val mandatory = obj.optBoolean("mandatory", false)

            AppUpdateInfo(
                versionCode = remoteVersionCode,
                versionName = versionName,
                apkUrl = apkUrl,
                updateMessage = message,
                mandatory = mandatory
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Checks [updateUrl] when online, comparing its `versionCode` against the installed APK's
     * [installedVersionCode] (`BuildConfig.VERSION_CODE`). Clears any leftover cached APKs on startup.
     * All offline and network errors are handled silently by returning null.
     */
    suspend fun checkForUpdate(
        context: Context,
        updateUrl: String = APP_UPDATE_JSON_URL,
        installedVersionCode: Int = BuildConfig.VERSION_CODE
    ): AppUpdateInfo? = withContext(Dispatchers.IO) {
        clearLegacyPrefsAndCachedApks(context)
        if (!isInternetAvailable(context)) return@withContext null
        try {
            val separator = if (updateUrl.contains('?')) '&' else '?'
            val freshUrl = "$updateUrl${separator}t=${System.currentTimeMillis()}"
            val request = Request.Builder()
                .url(freshUrl)
                .header("Cache-Control", "no-cache")
                .build()
            checkClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string() ?: return@withContext null
                parseUpdateJson(body, installedVersionCode)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun clearLegacyPrefsAndCachedApks(context: Context) {
        try {
            context.applicationContext
                .getSharedPreferences(LEGACY_UPDATE_PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply()
        } catch (_: Exception) {
        }
        clearCachedApks(context)
    }

    fun clearCachedApks(context: Context) {
        try {
            val updatesDir = File(context.cacheDir, "app_updates")
            updatesDir.listFiles()?.forEach { file ->
                if (file.isFile && (file.name.endsWith(".apk") || file.name.endsWith(".part"))) {
                    file.delete()
                }
            }
        } catch (_: Exception) {
        }
    }

    /**
     * Downloads the APK from [info.apkUrl] into `cacheDir/app_updates/` while reporting
     * progress back to the caller. Cleans up partial files on error.
     */
    suspend fun downloadApk(
        context: Context,
        info: AppUpdateInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        if (!info.apkUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext Result.failure(IllegalArgumentException("Invalid download URL"))
        }

        val updatesDir = File(context.cacheDir, "app_updates").apply { mkdirs() }
        clearCachedApks(context)

        val partFile = File(updatesDir, "yaru_update_${info.versionCode}.apk.part")
        val targetFile = File(updatesDir, "yaru_update_${info.versionCode}.apk")

        try {
            val request = Request.Builder()
                .url(info.apkUrl)
                .build()
            downloadClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("Download failed (${response.code})")
                    )
                }
                val body = response.body
                    ?: return@withContext Result.failure(IllegalStateException("Empty download response"))
                val totalBytes = body.contentLength()
                var downloadedBytes = 0L
                var lastReportTime = 0L

                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            val now = System.currentTimeMillis()
                            if (now - lastReportTime >= 100L || (totalBytes > 0 && downloadedBytes >= totalBytes)) {
                                lastReportTime = now
                                onProgress(downloadedBytes, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }

                if (!partFile.exists() || partFile.length() == 0L) {
                    partFile.delete()
                    return@withContext Result.failure(IllegalStateException("Downloaded file is empty"))
                }
                if (targetFile.exists()) targetFile.delete()
                if (!partFile.renameTo(targetFile)) {
                    partFile.copyTo(targetFile, overwrite = true)
                    partFile.delete()
                }
                Result.success(targetFile)
            }
        } catch (e: Exception) {
            partFile.delete()
            Result.failure(e)
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallUnknownAppsSettings(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Launches Android's system package installer for [apkFile] via FileProvider.
     * Returns true if the installer activity was started.
     */
    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists() || apkFile.length() == 0L) return false
        return try {
            val authority = "${context.packageName}.fileprovider"
            val apkUri = FileProvider.getUriForFile(context, authority, apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}
