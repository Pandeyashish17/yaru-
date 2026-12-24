package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

enum class ReviewRating {
    AGAIN,
    GOOD,
    EASY
}

data class SmartReviewItem(
    val id: String,
    val type: String, // "vocab", "grammar", "sentence", "dictation"
    val korean: String,
    val answer: String,
    val secondary: String = "",
    val wrongCount: Int = 0,
    val repetition: Int = 0,
    val intervalDays: Int = 0,
    val ease: Float = 2.5f,
    val nextReviewAt: Long = 0L,
    val lastReviewedAt: Long = 0L
)

/**
 * Offline-first SM-2-lite spaced repetition queue.
 * Automatically surfaces missed or forgotten items first. No daily stats or streaks.
 */
object SmartReviewStore {
    private const val PREF_KEY = "yaru_smart_review_v1"
    private const val MAX_ITEMS = 600
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    private val _items = MutableStateFlow<List<SmartReviewItem>>(emptyList())
    val items: StateFlow<List<SmartReviewItem>> = _items.asStateFlow()

    @Volatile
    private var loaded = false

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val raw = StudyProgressStore.getString(context.applicationContext, PREF_KEY, "")
            val parsed = mutableListOf<SmartReviewItem>()
            if (raw.isNotBlank()) {
                try {
                    val arr = JSONArray(raw)
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optString("id").trim()
                        val ko = obj.optString("ko").trim()
                        if (id.isEmpty() || ko.isEmpty()) continue
                        parsed.add(
                            SmartReviewItem(
                                id = id,
                                type = obj.optString("type", "vocab"),
                                korean = ko,
                                answer = obj.optString("ans"),
                                secondary = obj.optString("sec"),
                                wrongCount = obj.optInt("wrong", 0),
                                repetition = obj.optInt("rep", 0),
                                intervalDays = obj.optInt("intv", 0),
                                ease = obj.optDouble("ease", 2.5).toFloat().coerceIn(1.3f, 3.0f),
                                nextReviewAt = obj.optLong("due", 0L),
                                lastReviewedAt = obj.optLong("last", 0L)
                            )
                        )
                    }
                } catch (_: Exception) {
                }
            }
            _items.value = parsed
            loaded = true
        }
    }

    fun recordResult(
        context: Context,
        id: String,
        type: String,
        korean: String,
        answer: String,
        rating: ReviewRating,
        secondary: String = ""
    ) {
        val cleanKo = korean.trim()
        if (id.isBlank() || cleanKo.isEmpty()) return
        ensureLoaded(context)
        val now = System.currentTimeMillis()
        val current = _items.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.id == id }
        val prev = if (existingIdx >= 0) current[existingIdx] else SmartReviewItem(
            id = id,
            type = type,
            korean = cleanKo,
            answer = answer.trim(),
            secondary = secondary.trim()
        )

        val updated = when (rating) {
            ReviewRating.AGAIN -> prev.copy(
                type = type,
                korean = cleanKo,
                answer = answer.trim().ifBlank { prev.answer },
                secondary = secondary.trim().ifBlank { prev.secondary },
                wrongCount = prev.wrongCount + 1,
                repetition = 0,
                intervalDays = 0,
                ease = (prev.ease - 0.2f).coerceAtLeast(1.3f),
                nextReviewAt = now + (10L * 60L * 1000L), // return soon (10 min)
                lastReviewedAt = now
            )
            ReviewRating.GOOD -> {
                val nextRep = prev.repetition + 1
                val nextIntv = when (nextRep) {
                    1 -> 1
                    2 -> 3
                    else -> ((prev.intervalDays.coerceAtLeast(1)) * prev.ease).toInt().coerceIn(1, 90)
                }
                prev.copy(
                    type = type,
                    korean = cleanKo,
                    answer = answer.trim().ifBlank { prev.answer },
                    secondary = secondary.trim().ifBlank { prev.secondary },
                    repetition = nextRep,
                    intervalDays = nextIntv,
                    nextReviewAt = now + nextIntv * DAY_MS,
                    lastReviewedAt = now
                )
            }
            ReviewRating.EASY -> {
                val nextRep = prev.repetition + 1
                val nextIntv = when (nextRep) {
                    1 -> 4
                    2 -> 7
                    else -> ((prev.intervalDays.coerceAtLeast(2)) * (prev.ease + 0.2f)).toInt().coerceIn(4, 180)
                }
                prev.copy(
                    type = type,
                    korean = cleanKo,
                    answer = answer.trim().ifBlank { prev.answer },
                    secondary = secondary.trim().ifBlank { prev.secondary },
                    repetition = nextRep,
                    intervalDays = nextIntv,
                    ease = (prev.ease + 0.15f).coerceAtMost(3.0f),
                    nextReviewAt = now + nextIntv * DAY_MS,
                    lastReviewedAt = now
                )
            }
        }

        if (existingIdx >= 0) {
            current[existingIdx] = updated
        } else {
            current.add(0, updated)
        }
        val capped = if (current.size > MAX_ITEMS) {
            current.sortedWith(
                compareByDescending<SmartReviewItem> { it.wrongCount }
                    .thenBy { it.nextReviewAt }
            ).take(MAX_ITEMS)
        } else {
            current
        }
        _items.value = capped
        persist(context.applicationContext, capped)
    }

    fun ensureQueued(
        context: Context,
        id: String,
        type: String,
        korean: String,
        answer: String,
        secondary: String = ""
    ) {
        val cleanKo = korean.trim()
        if (id.isBlank() || cleanKo.isEmpty()) return
        ensureLoaded(context)
        if (_items.value.any { it.id == id }) return
        val updated = (listOf(
            SmartReviewItem(
                id = id,
                type = type,
                korean = cleanKo,
                answer = answer.trim(),
                secondary = secondary.trim(),
                nextReviewAt = 0L
            )
        ) + _items.value).take(MAX_ITEMS)
        _items.value = updated
        persist(context.applicationContext, updated)
    }

    fun removeItem(context: Context, id: String) {
        ensureLoaded(context)
        val updated = _items.value.filterNot { it.id == id }
        _items.value = updated
        persist(context.applicationContext, updated)
    }

    fun dueItems(all: List<SmartReviewItem>, now: Long = System.currentTimeMillis()): List<SmartReviewItem> {
        val due = all.filter { it.nextReviewAt <= now }
            .sortedWith(
                compareByDescending<SmartReviewItem> { it.wrongCount }
                    .thenBy { it.nextReviewAt }
            )
        return due
    }

    private fun persist(context: Context, list: List<SmartReviewItem>) {
        try {
            val arr = JSONArray()
            list.forEach { item ->
                arr.put(
                    JSONObject()
                        .put("id", item.id)
                        .put("type", item.type)
                        .put("ko", item.korean)
                        .put("ans", item.answer)
                        .put("sec", item.secondary)
                        .put("wrong", item.wrongCount)
                        .put("rep", item.repetition)
                        .put("intv", item.intervalDays)
                        .put("ease", item.ease.toDouble())
                        .put("due", item.nextReviewAt)
                        .put("last", item.lastReviewedAt)
                )
            }
            StudyProgressStore.putString(context, PREF_KEY, arr.toString())
        } catch (_: Exception) {
        }
    }
}
