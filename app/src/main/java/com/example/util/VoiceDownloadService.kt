package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Foreground dataSync Service that downloads the ~53 MB offline Korean female voice model
 * in the background and updates an Android notification with live progress and final status
 * ("Korean voice downloaded" or failure).
 */
class VoiceDownloadService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var downloadJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL_DOWNLOAD -> {
                downloadJob?.cancel()
                KoreanVoiceRuntime.cancelDownloadInternal()
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START_DOWNLOAD, null -> {
                ensureNotificationChannel()
                startForegroundCompat(buildProgressNotification(0))
                if (downloadJob?.isActive != true) {
                    launchDownload()
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun launchDownload() {
        KoreanVoiceRuntime.init(applicationContext)
        KoreanVoiceRuntime.onBackgroundDownloadStarted()

        var lastNotifiedPct = -1
        downloadJob = serviceScope.launch {
            try {
                val result = KoreanVoiceRuntime.executeModelDownload { progress, downloadedBytes, totalBytes ->
                    val pct = (progress * 100f).toInt().coerceIn(0, 100)
                    if (pct != lastNotifiedPct && (pct % 2 == 0 || pct == 100)) {
                        lastNotifiedPct = pct
                        updateProgressNotification(pct, downloadedBytes, totalBytes)
                    }
                }
                result.fold(
                    onSuccess = {
                        KoreanVoiceRuntime.onBackgroundDownloadSucceeded()
                        stopForegroundCompat()
                        postCompletionNotification(
                            title = "Korean voice downloaded",
                            text = "Offline female Korean voice is ready to use."
                        )
                    },
                    onFailure = { err ->
                        KoreanVoiceRuntime.onBackgroundDownloadFailed(err)
                        stopForegroundCompat()
                        postCompletionNotification(
                            title = "Voice download failed",
                            text = err.localizedMessage ?: "Check your internet connection and try again."
                        )
                    }
                )
            } catch (_: CancellationException) {
                KoreanVoiceRuntime.onBackgroundDownloadCancelled()
                stopForegroundCompat()
            } finally {
                stopSelf()
            }
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.voice_download_notification_channel),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Shows progress and completion status for offline Korean voice downloads."
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    private fun openAppPendingIntent(): PendingIntent {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun cancelPendingIntent(): PendingIntent {
        val cancelIntent = Intent(this, VoiceDownloadService::class.java).apply {
            action = ACTION_CANCEL_DOWNLOAD
        }
        return PendingIntent.getService(
            this,
            1,
            cancelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildProgressNotification(
        pct: Int,
        downloadedBytes: Long = 0L,
        totalBytes: Long = 0L
    ) = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.stat_sys_download)
        .setContentTitle("Downloading Korean voice")
        .setContentText(
            if (totalBytes > 0L) {
                "$pct% · ${KoreanTextNormalizer.formatBytesReadable(downloadedBytes)} / ${KoreanTextNormalizer.formatBytesReadable(totalBytes)}"
            } else {
                "Preparing download (~53 MB)…"
            }
        )
        .setProgress(100, pct, totalBytes <= 0L)
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setContentIntent(openAppPendingIntent())
        .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", cancelPendingIntent())
        .build()

    private fun updateProgressNotification(pct: Int, downloadedBytes: Long, totalBytes: Long) {
        try {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            nm.notify(PROGRESS_NOTIFICATION_ID, buildProgressNotification(pct, downloadedBytes, totalBytes))
        } catch (_: SecurityException) {
        }
    }

    private fun postCompletionNotification(title: String, text: String) {
        try {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            val notif = NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle(title)
                .setContentText(text)
                .setAutoCancel(true)
                .setContentIntent(openAppPendingIntent())
                .build()
            nm.notify(COMPLETION_NOTIFICATION_ID, notif)
        } catch (_: SecurityException) {
        }
    }

    private fun startForegroundCompat(notification: android.app.Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                PROGRESS_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(PROGRESS_NOTIFICATION_ID, notification)
        }
    }

    private fun stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        private const val CHANNEL_ID = "yaru_voice_download_channel"
        private const val PROGRESS_NOTIFICATION_ID = 2001
        private const val COMPLETION_NOTIFICATION_ID = 2002

        const val ACTION_START_DOWNLOAD = "com.example.action.START_VOICE_DOWNLOAD"
        const val ACTION_CANCEL_DOWNLOAD = "com.example.action.CANCEL_VOICE_DOWNLOAD"

        fun start(context: Context) {
            val intent = Intent(context, VoiceDownloadService::class.java).apply {
                action = ACTION_START_DOWNLOAD
            }
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        }

        fun cancel(context: Context) {
            val intent = Intent(context, VoiceDownloadService::class.java).apply {
                action = ACTION_CANCEL_DOWNLOAD
            }
            context.startService(intent)
        }
    }
}
