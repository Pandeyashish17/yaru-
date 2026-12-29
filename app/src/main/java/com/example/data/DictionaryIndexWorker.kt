package com.example.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.ForegroundInfo
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Background foreground-service WorkManager worker that builds the offline SQLite/FTS4
 * Korean dictionary index once, reporting live percentage and entry count via a persistent
 * notification and WorkManager progress data.
 */
class DictionaryIndexWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun getForegroundInfo(): ForegroundInfo {
        val current = LiterateDictionaryRepository.indexState.value as? LiterateDictionaryRepository.IndexState.Building
        return createForegroundInfo(
            count = current?.progressCount ?: 0,
            total = current?.totalExpected ?: LiterateDictionaryRepository.EXPECTED_ENTRY_COUNT,
            percent = current?.progressPercent ?: 0,
            phase = current?.phase ?: "Preparing dictionary"
        )
    }

    override suspend fun doWork(): Result {
        // Fast path: valid cache already exists — finish immediately with zero rebuild.
        if (LiterateDictionaryRepository.isReadyInMemory() ||
            LiterateDictionaryRepository.tryOpenCachedIfExists(applicationContext)
        ) {
            return Result.success()
        }

        ensureNotificationChannel(applicationContext)
        runCatching {
            setForeground(
                createForegroundInfo(
                    count = 0,
                    total = LiterateDictionaryRepository.EXPECTED_ENTRY_COUNT,
                    percent = 0,
                    phase = "Preparing dictionary"
                )
            )
        }

        var lastNotifyMs = 0L
        var lastPercent = -1
        var lastPhase = ""

        return try {
            val ready = LiterateDictionaryRepository.ensureReady(applicationContext) { count, total, percent, phase ->
                val now = SystemClock.elapsedRealtime()
                val shouldEmit = percent != lastPercent ||
                    phase != lastPhase ||
                    (now - lastNotifyMs) >= NOTIFY_THROTTLE_MS
                if (shouldEmit) {
                    lastNotifyMs = now
                    lastPercent = percent
                    lastPhase = phase
                    setProgressAsync(
                        workDataOf(
                            KEY_COUNT to count,
                            KEY_TOTAL to total,
                            KEY_PERCENT to percent,
                            KEY_PHASE to phase
                        )
                    )
                    updateNotification(count, total, percent, phase)
                }
            }
            if (ready) {
                Result.success()
            } else if (runAttemptCount < MAX_RETRIES) {
                Result.retry()
            } else {
                Result.failure()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.failure()
        }
    }

    private fun updateNotification(count: Int, total: Int, percent: Int, phase: String) {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        runCatching {
            manager.notify(
                NOTIFICATION_ID,
                buildNotification(count, total, percent, phase)
            )
        }
    }

    private fun createForegroundInfo(
        count: Int,
        total: Int,
        percent: Int,
        phase: String
    ): ForegroundInfo {
        ensureNotificationChannel(applicationContext)
        val notification = buildNotification(count, total, percent, phase)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(
        count: Int,
        total: Int,
        percent: Int,
        phase: String
    ): android.app.Notification {
        val clamped = percent.coerceIn(0, 100)
        val formattedCount = "%,d".format(count)
        val formattedTotal = "%,d".format(total)
        val contentIntent = PendingIntent.getActivity(
            applicationContext,
            NOTIFICATION_ID,
            Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_study)
            .setContentTitle("Indexing Korean dictionary ($clamped%)")
            .setContentText("$formattedCount / $formattedTotal entries · $phase")
            .setProgress(100, clamped, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(contentIntent)
            .build()
    }

    companion object {
        const val UNIQUE_WORK_NAME = "yaru_literate_dict_index_v1"
        const val CHANNEL_ID = "yaru_dictionary_indexing"
        const val CHANNEL_NAME = "Dictionary Indexing"
        const val NOTIFICATION_ID = 4107

        const val KEY_COUNT = "progress_count"
        const val KEY_TOTAL = "progress_total"
        const val KEY_PERCENT = "progress_percent"
        const val KEY_PHASE = "progress_phase"

        private const val MAX_RETRIES = 3
        private const val NOTIFY_THROTTLE_MS = 250L

        fun ensureNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        CHANNEL_NAME,
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = "Shows progress while preparing the offline Korean dictionary."
                        setShowBadge(false)
                        enableVibration(false)
                        enableLights(false)
                        setSound(null, null)
                    }
                    manager.createNotificationChannel(channel)
                }
            }
        }
    }
}

/**
 * Single-flight launcher for [DictionaryIndexWorker].
 * Skips enqueuing entirely when a valid pre-built dictionary DB already exists locally.
 */
object DictionaryIndexScheduler {

    private val checkScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val checkInFlight = AtomicBoolean(false)

    /**
     * Checks locally on a background thread; if the dictionary DB is already valid on disk,
     * opens it lazily and skips WorkManager completely. Otherwise enqueues a unique foreground
     * indexing worker using [ExistingWorkPolicy.KEEP].
     */
    fun enqueueIfNeeded(context: Context, forceRetry: Boolean = false) {
        val appCtx = context.applicationContext
        if (LiterateDictionaryRepository.isReadyInMemory()) return
        if (!forceRetry && !checkInFlight.compareAndSet(false, true)) return

        checkScope.launch {
            try {
                if (LiterateDictionaryRepository.isReadyInMemory()) return@launch
                if (LiterateDictionaryRepository.tryOpenCachedIfExists(appCtx)) {
                    // Already built and valid on disk — reuse immediately, skip indexing worker.
                    return@launch
                }
                enqueueWorkerInternal(appCtx, replaceExisting = forceRetry)
            } finally {
                if (!forceRetry) {
                    checkInFlight.set(false)
                }
            }
        }
    }

    internal fun enqueueWorkerInternal(context: Context, replaceExisting: Boolean = false) {
        DictionaryIndexWorker.ensureNotificationChannel(context)
        val request = OneTimeWorkRequestBuilder<DictionaryIndexWorker>()
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10L, TimeUnit.SECONDS)
            .build()
        val policy = if (replaceExisting) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP
        runCatching {
            WorkManager.getInstance(context).enqueueUniqueWork(
                DictionaryIndexWorker.UNIQUE_WORK_NAME,
                policy,
                request
            )
        }
    }
}
