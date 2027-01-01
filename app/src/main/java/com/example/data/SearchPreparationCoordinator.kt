package com.example.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import java.util.concurrent.atomic.AtomicInteger

/**
 * Single app-wide search-preparation coordinator.
 *
 * Ensures startup (`MainActivity`), `SearchScreen`, and `DeepSearchEngine` share ONE
 * single-flight background preparation job that warms up:
 * 1. The persistent disk-backed SQLite FTS4 index (`PersistentSearchIndex`)
 * 2. Usage/popularity ranking metadata (`SearchUsageStore`)
 * 3. All reusable in-memory search indexes (`DeepSearchEngine.warmUpAllReusableIndexes`)
 *
 * Duplicate or competing warm-up requests reuse the active or completed [Deferred].
 */
object SearchPreparationCoordinator {

    private val lock = Any()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var fullWarmUpDeferred: Deferred<Boolean>? = null

    @Volatile
    private var warmUpDbPath: String? = null

    @Volatile
    private var inMemoryReady: Boolean = false

    internal val warmUpStartCount = AtomicInteger(0)

    private fun dbPathOf(context: Context): String =
        context.applicationContext.getDatabasePath("global_search_index.db").absolutePath

    /**
     * Starts non-blocking single-flight background warm-up for BOTH the persistent SQLite index
     * and all reusable in-memory search indexes. Safe to call repeatedly across startup and UI.
     */
    fun startBackgroundWarmUp(context: Context): Deferred<Boolean> {
        val appCtx = context.applicationContext
        val path = dbPathOf(appCtx)
        val existing = fullWarmUpDeferred
        if (existing != null && warmUpDbPath == path && (existing.isActive || (inMemoryReady && PersistentSearchIndex.isIndexBuilt(appCtx)))) {
            return existing
        }
        return synchronized(lock) {
            val rechecked = fullWarmUpDeferred
            if (rechecked != null && warmUpDbPath == path && (rechecked.isActive || (inMemoryReady && PersistentSearchIndex.isIndexBuilt(appCtx)))) {
                return@synchronized rechecked
            }
            warmUpStartCount.incrementAndGet()
            val deferred = scope.async {
                AppIndexManager.refreshSnapshotFromDisk(appCtx, isIndexing = !PersistentSearchIndex.isIndexBuilt(appCtx))
                val sqliteOk = PersistentSearchIndex.ensureBuilt(appCtx)
                AppIndexManager.refreshSnapshotFromDisk(appCtx, isIndexing = false)
                SearchUsageStore.ensureLoaded(appCtx)
                try {
                    DeepSearchEngine.warmUpAllReusableIndexes(appCtx)
                    inMemoryReady = DeepSearchEngine.areCoreInMemoryIndexesWarm()
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (_: Exception) {
                    inMemoryReady = false
                }
                sqliteOk
            }
            warmUpDbPath = path
            fullWarmUpDeferred = deferred
            deferred
        }
    }

    /**
     * Ensures the shared persistent SQLite FTS4 search index is ready while guaranteeing
     * the single-flight full background warm-up is running (without blocking search on
     * unrelated in-memory indexes if a user submits immediately after launch).
     */
    suspend fun ensurePrepared(context: Context): Boolean {
        val appCtx = context.applicationContext
        if (PersistentSearchIndex.isIndexBuilt(appCtx)) {
            AppIndexManager.refreshSnapshotFromDisk(appCtx, isIndexing = false)
            startBackgroundWarmUp(appCtx)
            return true
        }
        startBackgroundWarmUp(appCtx)
        return PersistentSearchIndex.ensureBuilt(appCtx).also {
            AppIndexManager.refreshSnapshotFromDisk(appCtx, isIndexing = false)
        }
    }

    /**
     * Awaits completion of BOTH the persistent SQLite index and all reusable in-memory indexes.
     */
    suspend fun awaitFullWarmUp(context: Context): Boolean =
        startBackgroundWarmUp(context.applicationContext).await()

    /**
     * Fast non-blocking check indicating whether the persistent index is already validated
     * and ready in this process (zero asset hashing, zero table scans).
     */
    fun isReady(context: Context): Boolean =
        PersistentSearchIndex.isIndexBuilt(context.applicationContext)

    /**
     * Returns true once all core reusable in-memory search indexes have completed warm-up.
     */
    fun isInMemoryWarmUpComplete(): Boolean =
        inMemoryReady && DeepSearchEngine.areCoreInMemoryIndexesWarm()

    /**
     * Simulates a fresh process restart by clearing coordinator/in-memory handles while keeping
     * the persistent SQLite index intact on disk.
     */
    fun resetForRestartTest() {
        synchronized(lock) {
            fullWarmUpDeferred?.cancel()
            fullWarmUpDeferred = null
            warmUpDbPath = null
            inMemoryReady = false
        }
        AppIndexManager.resetMemoryStateKeepDisk()
        PersistentSearchIndex.resetMemoryStateKeepDisk()
    }
}
