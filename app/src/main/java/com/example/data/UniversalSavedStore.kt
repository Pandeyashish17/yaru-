package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class UniversalSavedItem(
    val id: String,
    val sourceLabel: String,
    val primaryKo: String,
    val meaningEn: String,
    val meaningNe: String = "",
    val extraNote: String = "",
    val speakText: String = primaryKo,
    val savedAtMs: Long = System.currentTimeMillis(),
    val routeKey: String = "",
    val targetId: String = ""
)

object UniversalSavedStore {

    private const val PREFS_NAME = "yaru_universal_saved"
    private const val KEY_ITEMS_JSON = "items_json"

    private val lock = Any()

    @Volatile
    private var initialized = false

    private val _savedItems = MutableStateFlow<List<UniversalSavedItem>>(emptyList())
    val savedItems: StateFlow<List<UniversalSavedItem>> = _savedItems.asStateFlow()

    fun init(context: Context) {
        ensureLoaded(context)
    }

    private fun ensureLoaded(context: Context) {
        if (initialized) return
        synchronized(lock) {
            if (initialized) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_ITEMS_JSON, null)
            val parsed = parseJson(raw)
            _savedItems.value = parsed
            initialized = true
        }
    }

    fun getAll(context: Context): List<UniversalSavedItem> {
        ensureLoaded(context)
        return _savedItems.value
    }

    fun isSaved(context: Context, id: String): Boolean {
        ensureLoaded(context)
        return _savedItems.value.any { it.id == id }
    }

    fun toggleSave(context: Context, item: UniversalSavedItem): Boolean {
        ensureLoaded(context)
        synchronized(lock) {
            val current = _savedItems.value
            val exists = current.any { it.id == item.id }
            val next = if (exists) {
                current.filterNot { it.id == item.id }
            } else {
                listOf(item.copy(savedAtMs = System.currentTimeMillis())) + current
            }
            persist(context, next)
            _savedItems.value = next
            return !exists
        }
    }

    fun save(context: Context, item: UniversalSavedItem) {
        ensureLoaded(context)
        synchronized(lock) {
            val current = _savedItems.value
            val filtered = current.filterNot { it.id == item.id }
            val next = listOf(item.copy(savedAtMs = System.currentTimeMillis())) + filtered
            persist(context, next)
            _savedItems.value = next
        }
    }

    fun saveCustom(
        context: Context,
        primaryKo: String,
        meaningEn: String,
        meaningNe: String = "",
        extraNote: String = "",
        sourceLabel: String = "Custom Note"
    ): UniversalSavedItem {
        val item = UniversalSavedItem(
            id = "custom:${UUID.randomUUID()}",
            sourceLabel = sourceLabel,
            primaryKo = primaryKo.trim(),
            meaningEn = meaningEn.trim(),
            meaningNe = meaningNe.trim(),
            extraNote = extraNote.trim(),
            speakText = primaryKo.trim(),
            savedAtMs = System.currentTimeMillis()
        )
        save(context, item)
        return item
    }

    fun removeById(context: Context, id: String) {
        ensureLoaded(context)
        synchronized(lock) {
            val current = _savedItems.value
            val next = current.filterNot { it.id == id }
            if (next.size != current.size) {
                persist(context, next)
                _savedItems.value = next
            }
        }
    }

    fun clearAll(context: Context) {
        synchronized(lock) {
            initialized = true
            _savedItems.value = emptyList()
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_ITEMS_JSON)
                .apply()
        }
    }

    private fun persist(context: Context, items: List<UniversalSavedItem>) {
        val arr = JSONArray()
        for (item in items) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("sourceLabel", item.sourceLabel)
            obj.put("primaryKo", item.primaryKo)
            obj.put("meaningEn", item.meaningEn)
            obj.put("meaningNe", item.meaningNe)
            obj.put("extraNote", item.extraNote)
            obj.put("speakText", item.speakText)
            obj.put("savedAtMs", item.savedAtMs)
            if (item.routeKey.isNotEmpty()) obj.put("routeKey", item.routeKey)
            if (item.targetId.isNotEmpty()) obj.put("targetId", item.targetId)
            arr.put(obj)
        }
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ITEMS_JSON, arr.toString())
            .apply()
    }

    private fun parseJson(raw: String?): List<UniversalSavedItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val ko = obj.optString("primaryKo").trim()
                    if (id.isEmpty() || ko.isEmpty()) continue
                    add(
                        UniversalSavedItem(
                            id = id,
                            sourceLabel = obj.optString("sourceLabel", "Saved").ifBlank { "Saved" },
                            primaryKo = ko,
                            meaningEn = obj.optString("meaningEn", ""),
                            meaningNe = obj.optString("meaningNe", ""),
                            extraNote = obj.optString("extraNote", ""),
                            speakText = obj.optString("speakText", ko).ifBlank { ko },
                            savedAtMs = obj.optLong("savedAtMs", 0L),
                            routeKey = obj.optString("routeKey", ""),
                            targetId = obj.optString("targetId", "")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
