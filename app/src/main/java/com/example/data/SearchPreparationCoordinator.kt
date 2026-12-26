package com.example.data

import android.content.Context
import kotlinx.coroutines.Deferred

/**
 * Single app-wide search-preparation coordinator.
 *
 * Ensures startup (`MainActivity`), `SearchScreen`, and `DeepSearchEngine` share ONE
 * single-flight background preparation job instead of triggering duplicate or competing
 * index validation/rebuild work on cold launch.
 */
object SearchPreparationCoordinator {

    /**
     * Starts non-blocking persistent index warm-up on a background thread.
     * Safe to call repeatedly from startup and UI entry points; concurrent calls reuse
     * the same in-flight [Deferred].
     */
    fun startBackgroundWarmUp(context: Context): Deferred<Boolean> =
        PersistentSearchIndex.startWarmUp(context.applicationContext)

    /**
     * Suspends until the shared persistent SQLite FTS4 search index is ready.
     * Never blocks the UI thread or starts a second rebuild when one is already running.
     */
    suspend fun ensurePrepared(context: Context): Boolean =
        PersistentSearchIndex.ensureBuilt(context.applicationContext)

    /**
     * Fast non-blocking check indicating whether the persistent index is already validated
     * and ready in this process (zero asset hashing, zero table scans).
     */
    fun isReady(context: Context): Boolean =
        PersistentSearchIndex.isIndexBuilt(context.applicationContext)

    /**
     * Simulates a fresh process restart by clearing in-memory handles/caches while keeping
     * the persistent SQLite index intact on disk.
     */
    fun resetForRestartTest() {
        PersistentSearchIndex.resetMemoryStateKeepDisk()
    }
}
