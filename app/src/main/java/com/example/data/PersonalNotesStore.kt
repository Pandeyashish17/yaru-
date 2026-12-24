package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

/**
 * Offline-first personal notes store keyed by study item ID
 * (e.g. "grammar:123", "sentence:s_0001", "confusing:3").
 */
object PersonalNotesStore {
    private const val PREF_KEY = "yaru_personal_notes_v1"

    private val _notes = MutableStateFlow<Map<String, String>>(emptyMap())
    val notes: StateFlow<Map<String, String>> = _notes.asStateFlow()

    @Volatile
    private var loaded = false

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val raw = StudyProgressStore.getString(context.applicationContext, PREF_KEY, "")
            val parsed = mutableMapOf<String, String>()
            if (raw.isNotBlank()) {
                try {
                    val obj = JSONObject(raw)
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val v = obj.optString(k).trim()
                        if (v.isNotEmpty()) parsed[k] = v
                    }
                } catch (_: Exception) {
                }
            }
            _notes.value = parsed
            loaded = true
        }
    }

    fun getNote(context: Context, key: String): String {
        ensureLoaded(context)
        return _notes.value[key].orEmpty()
    }

    fun saveNote(context: Context, key: String, text: String) {
        ensureLoaded(context)
        val trimmed = text.trim()
        val updated = _notes.value.toMutableMap()
        if (trimmed.isEmpty()) {
            updated.remove(key)
        } else {
            updated[key] = trimmed
        }
        _notes.value = updated
        persist(context.applicationContext, updated)
    }

    private fun persist(context: Context, map: Map<String, String>) {
        try {
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k, v) }
            StudyProgressStore.putString(context, PREF_KEY, obj.toString())
        } catch (_: Exception) {
        }
    }
}
