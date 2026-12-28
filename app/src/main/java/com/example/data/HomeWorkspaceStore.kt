package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class RecentActivityEntry(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val routeKey: String,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Offline-first store powering Home's minimal Continue, Pinned, and Recent sections.
 * Zero daily statistics or streak tracking.
 */
object HomeWorkspaceStore {
    private const val KEY_PINNED = "yaru_home_pinned_ids_v1"
    private const val KEY_RECENT = "yaru_home_recent_v1"
    private const val MAX_PINNED = 6
    private const val MAX_RECENT = 6

    private val _pinnedIds = MutableStateFlow<List<String>>(emptyList())
    val pinnedIds: StateFlow<List<String>> = _pinnedIds.asStateFlow()

    private val _recentEntries = MutableStateFlow<List<RecentActivityEntry>>(emptyList())
    val recentEntries: StateFlow<List<RecentActivityEntry>> = _recentEntries.asStateFlow()

    @Volatile
    private var loaded = false

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val appCtx = context.applicationContext
            val rawPinned = StudyProgressStore.getString(appCtx, KEY_PINNED, "")
            val pinned = mutableListOf<String>()
            if (rawPinned.isNotBlank()) {
                try {
                    val arr = JSONArray(rawPinned)
                    for (i in 0 until arr.length()) {
                        val id = arr.optString(i).trim()
                        if (id.isNotEmpty() && !id.contains("smart_review") && id !in pinned) pinned.add(id)
                    }
                } catch (_: Exception) {
                }
            }
            val rawRecent = StudyProgressStore.getString(appCtx, KEY_RECENT, "")
            val recent = mutableListOf<RecentActivityEntry>()
            if (rawRecent.isNotBlank()) {
                try {
                    val arr = JSONArray(rawRecent)
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optString("id").trim()
                        val title = obj.optString("t").trim()
                        val route = obj.optString("r").trim()
                        if (id.isNotEmpty() && title.isNotEmpty() && route.isNotEmpty() &&
                            !route.contains("smart_review") && !id.contains("smart_review")
                        ) {
                            recent.add(
                                RecentActivityEntry(
                                    id = id,
                                    title = title,
                                    subtitle = obj.optString("s"),
                                    routeKey = route,
                                    timestamp = obj.optLong("ts", 0L)
                                )
                            )
                        }
                    }
                } catch (_: Exception) {
                }
            }
            // Clear any leftover persisted queue from the removed feature
            StudyProgressStore.putString(appCtx, "yaru_smart_review_v1", "")
            _pinnedIds.value = pinned.take(MAX_PINNED)
            _recentEntries.value = recent.take(MAX_RECENT)
            loaded = true
        }
    }

    fun togglePin(context: Context, moduleId: String) {
        ensureLoaded(context)
        val current = _pinnedIds.value.toMutableList()
        if (moduleId in current) {
            current.remove(moduleId)
        } else {
            if (current.size >= MAX_PINNED) {
                current.removeAt(current.lastIndex)
            }
            current.add(0, moduleId)
        }
        _pinnedIds.value = current
        try {
            val arr = JSONArray()
            current.forEach { arr.put(it) }
            StudyProgressStore.putString(context.applicationContext, KEY_PINNED, arr.toString())
        } catch (_: Exception) {
        }
    }

    fun recordActivity(
        context: Context,
        id: String,
        title: String,
        subtitle: String = "",
        routeKey: String
    ) {
        if (id.isBlank() || title.isBlank() || routeKey.isBlank()) return
        ensureLoaded(context)
        val updated = (listOf(
            RecentActivityEntry(
                id = id,
                title = title,
                subtitle = subtitle,
                routeKey = routeKey,
                timestamp = System.currentTimeMillis()
            )
        ) + _recentEntries.value.filterNot { it.id == id }).take(MAX_RECENT)
        _recentEntries.value = updated
        try {
            val arr = JSONArray()
            updated.forEach { entry ->
                arr.put(
                    JSONObject()
                        .put("id", entry.id)
                        .put("t", entry.title)
                        .put("s", entry.subtitle)
                        .put("r", entry.routeKey)
                        .put("ts", entry.timestamp)
                )
            }
            StudyProgressStore.putString(context.applicationContext, KEY_RECENT, arr.toString())
        } catch (_: Exception) {
        }
    }
}
