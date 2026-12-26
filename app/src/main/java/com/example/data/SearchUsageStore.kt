package com.example.data

import android.content.Context
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ln

enum class SearchSortMode(val label: String) {
    RELEVANCE("Best Match"),
    IMPORTANCE("Importance"),
    POPULARITY("Popularity")
}

data class UsageRecord(
    val openCount: Int,
    val lastOpenedAt: Long
)

/**
 * Persistent lightweight store for search usage frequency, recency, and sort mode.
 * Popularity/recency contributes ONLY a small bounded tie-breaker boost (0..8) in Relevance
 * mode so an unrelated popular item can NEVER outrank a genuinely more relevant match.
 */
object SearchUsageStore {

    private const val PROD_PREFS_NAME = "search_ranking_prefs_v1"
    private const val TEST_PREFS_NAME = "search_ranking_prefs_test"
    private const val KEY_USAGE_MAP = "usage_stats_json"
    private const val KEY_SORT_MODE = "sort_mode"
    private const val MAX_TRACKED_ITEMS = 600

    private val usageMap = ConcurrentHashMap<String, UsageRecord>()

    @Volatile
    private var activePrefsName: String = PROD_PREFS_NAME

    @Volatile
    private var lastAppContext: Context? = null

    @Volatile
    private var loaded = false

    @Volatile
    private var cachedSortMode: SearchSortMode = SearchSortMode.RELEVANCE

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            try {
                val appContext = context.applicationContext
                lastAppContext = appContext
                val prefs = appContext.getSharedPreferences(activePrefsName, Context.MODE_PRIVATE)
                val modeName = prefs.getString(KEY_SORT_MODE, SearchSortMode.RELEVANCE.name)
                cachedSortMode = SearchSortMode.entries.firstOrNull { it.name == modeName }
                    ?: SearchSortMode.RELEVANCE
                val raw = prefs.getString(KEY_USAGE_MAP, null)
                if (!raw.isNullOrBlank()) {
                    val obj = JSONObject(raw)
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val entry = obj.optJSONObject(k) ?: continue
                        val count = entry.optInt("c", 0)
                        val ts = entry.optLong("t", 0L)
                        if (count > 0) {
                            usageMap[k] = UsageRecord(count, ts)
                        }
                    }
                }
            } catch (_: Exception) {
            }
            loaded = true
        }
    }

    fun getSortMode(context: Context): SearchSortMode {
        ensureLoaded(context)
        return cachedSortMode
    }

    fun setSortMode(context: Context, mode: SearchSortMode) {
        ensureLoaded(context)
        cachedSortMode = mode
        try {
            val appContext = context.applicationContext
            lastAppContext = appContext
            appContext
                .getSharedPreferences(activePrefsName, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SORT_MODE, mode.name)
                .apply()
        } catch (_: Exception) {
        }
    }

    fun recordOpen(context: Context, itemKey: String, nowMs: Long = System.currentTimeMillis()) {
        if (itemKey.isBlank()) return
        ensureLoaded(context)
        val prev = usageMap[itemKey]
        usageMap[itemKey] = UsageRecord(
            openCount = (prev?.openCount ?: 0) + 1,
            lastOpenedAt = nowMs
        )
        persistAsync(context)
    }

    /**
     * Bounded tie-breaker boost in [0..8] for Relevance mode.
     * Kept deliberately smaller than relevance tier gaps (e.g., exact=140, prefix=108, boundary=86,
     * substring=72, fuzzy=10..18) so popularity NEVER pushes an unrelated item above a more relevant match.
     */
    fun tieBreakBoost(itemKey: String, nowMs: Long = System.currentTimeMillis()): Int {
        val rec = usageMap[itemKey] ?: return 0
        val freqBoost = (ln(rec.openCount.toDouble() + 1.0) * 2.5).toInt().coerceIn(0, 5)
        val ageHours = ((nowMs - rec.lastOpenedAt).coerceAtLeast(0L)) / 3_600_000.0
        val recencyBoost = when {
            ageHours < 6.0 -> 3
            ageHours < 48.0 -> 2
            ageHours < 168.0 -> 1
            else -> 0
        }
        return (freqBoost + recencyBoost).coerceIn(0, 8)
    }

    fun popularityScore(itemKey: String, nowMs: Long = System.currentTimeMillis()): Double {
        val rec = usageMap[itemKey] ?: return 0.0
        val ageDays = ((nowMs - rec.lastOpenedAt).coerceAtLeast(0L)) / 86_400_000.0
        val recencyFactor = 1.0 / (1.0 + ageDays / 7.0)
        return rec.openCount.toDouble() * (1.0 + recencyFactor)
    }

    fun openCount(itemKey: String): Int = usageMap[itemKey]?.openCount ?: 0

    fun clearForTest(context: Context, isolatedPrefsName: String = TEST_PREFS_NAME) {
        synchronized(this) {
            val appContext = context.applicationContext
            lastAppContext = appContext
            activePrefsName = isolatedPrefsName
            try {
                appContext
                    .getSharedPreferences(activePrefsName, Context.MODE_PRIVATE)
                    .edit()
                    .clear()
                    .commit()
            } catch (_: Exception) {
            }
            usageMap.clear()
            cachedSortMode = SearchSortMode.RELEVANCE
            loaded = false
        }
    }

    fun clearForTest() {
        synchronized(this) {
            activePrefsName = TEST_PREFS_NAME
            try {
                lastAppContext
                    ?.getSharedPreferences(activePrefsName, Context.MODE_PRIVATE)
                    ?.edit()
                    ?.clear()
                    ?.commit()
            } catch (_: Exception) {
            }
            usageMap.clear()
            cachedSortMode = SearchSortMode.RELEVANCE
            loaded = false
        }
    }

    /** Simulates cold process restart while retaining persisted SharedPreferences on disk. */
    fun resetMemoryForRestartTest() {
        synchronized(this) {
            usageMap.clear()
            cachedSortMode = SearchSortMode.RELEVANCE
            loaded = false
        }
    }

    private fun persistAsync(context: Context) {
        try {
            if (usageMap.size > MAX_TRACKED_ITEMS) {
                val keep = usageMap.entries
                    .sortedByDescending { it.value.lastOpenedAt }
                    .take(MAX_TRACKED_ITEMS)
                    .map { it.key to it.value }
                usageMap.clear()
                for ((k, v) in keep) usageMap[k] = v
            }
            val obj = JSONObject()
            for ((k, v) in usageMap) {
                obj.put(k, JSONObject().put("c", v.openCount).put("t", v.lastOpenedAt))
            }
            val appContext = context.applicationContext
            lastAppContext = appContext
            appContext
                .getSharedPreferences(activePrefsName, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_USAGE_MAP, obj.toString())
                .apply()
        } catch (_: Exception) {
        }
    }
}
