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
 * Offline-first store powering Home's Recent Opens section.
 * Zero daily statistics or streak tracking.
 */
object HomeWorkspaceStore {
    private const val KEY_RECENT = "yaru_home_recent_v1"
    private const val KEY_PINNED_CARDS = "yaru_home_pinned_cards_v2"
    private const val MAX_RECENT = 6

    private val _recentEntries = MutableStateFlow<List<RecentActivityEntry>>(emptyList())
    val recentEntries: StateFlow<List<RecentActivityEntry>> = _recentEntries.asStateFlow()

    private val _pinnedCardTags = MutableStateFlow<List<String>>(emptyList())
    val pinnedCardTags: StateFlow<List<String>> = _pinnedCardTags.asStateFlow()

    @Volatile
    private var loaded = false

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val appCtx = context.applicationContext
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

            val rawPinned = StudyProgressStore.getString(appCtx, KEY_PINNED_CARDS, "")
            val pinned = mutableListOf<String>()
            if (rawPinned.isNotBlank()) {
                try {
                    val arr = JSONArray(rawPinned)
                    for (i in 0 until arr.length()) {
                        val tag = arr.optString(i).trim()
                        if (tag.isNotEmpty() && tag !in pinned) {
                            pinned.add(tag)
                        }
                    }
                } catch (_: Exception) {
                }
            }

            // Clear leftover persisted state from removed features
            StudyProgressStore.putString(appCtx, "yaru_smart_review_v1", "")
            StudyProgressStore.putString(appCtx, "yaru_home_pinned_ids_v1", "")
            _recentEntries.value = recent.take(MAX_RECENT)
            _pinnedCardTags.value = pinned
            loaded = true
        }
    }

    /**
     * Toggles a Home module card pin.
     * Newly pinned cards are prepended so they appear at the very top (below Recent Opens).
     * Unpinning removes the card so it returns to its original category position.
     * Returns true if the card is now pinned, false if unpinned.
     */
    fun togglePinCard(context: Context, cardTag: String): Boolean {
        if (cardTag.isBlank()) return false
        ensureLoaded(context)
        val current = _pinnedCardTags.value
        val nowPinned = cardTag !in current
        val updated = if (nowPinned) {
            listOf(cardTag) + current
        } else {
            current.filterNot { it == cardTag }
        }
        _pinnedCardTags.value = updated
        try {
            val arr = JSONArray()
            updated.forEach { arr.put(it) }
            StudyProgressStore.putString(context.applicationContext, KEY_PINNED_CARDS, arr.toString())
        } catch (_: Exception) {
        }
        return nowPinned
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
