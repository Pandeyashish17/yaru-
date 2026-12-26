package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

object StudyProgressStore {

    private const val PREFS_NAME = "yaru_study_progress"

    @Volatile
    private var cachedPrefs: SharedPreferences? = null

    private fun prefs(context: Context): SharedPreferences {
        cachedPrefs?.let { return it }
        return synchronized(this) {
            cachedPrefs ?: context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .also { cachedPrefs = it }
        }
    }

    fun getInt(context: Context, key: String, default: Int = 0): Int =
        prefs(context).getInt(key, default)

    fun putInt(context: Context, key: String, value: Int) {
        prefs(context).edit().putInt(key, value).apply()
    }

    fun getLong(context: Context, key: String, default: Long = 0L): Long =
        prefs(context).getLong(key, default)

    fun putLong(context: Context, key: String, value: Long) {
        prefs(context).edit().putLong(key, value).apply()
    }

    fun getFloat(context: Context, key: String, default: Float = 0f): Float =
        prefs(context).getFloat(key, default)

    fun putFloat(context: Context, key: String, value: Float) {
        prefs(context).edit().putFloat(key, value).apply()
    }

    fun getBoolean(context: Context, key: String, default: Boolean = false): Boolean =
        prefs(context).getBoolean(key, default)

    fun putBoolean(context: Context, key: String, value: Boolean) {
        prefs(context).edit().putBoolean(key, value).apply()
    }

    fun getString(context: Context, key: String, default: String = ""): String =
        prefs(context).getString(key, default) ?: default

    fun getStringOrNull(context: Context, key: String): String? =
        prefs(context).getString(key, null)

    fun putString(context: Context, key: String, value: String) {
        prefs(context).edit().putString(key, value).apply()
    }

    fun remove(context: Context, key: String) {
        prefs(context).edit().remove(key).apply()
    }

    fun removeByPrefix(context: Context, prefix: String) {
        val p = prefs(context)
        val keys = p.all.keys.filter { it.startsWith(prefix) }
        if (keys.isEmpty()) return
        val editor = p.edit()
        keys.forEach { editor.remove(it) }
        editor.apply()
    }

    fun clearAll(context: Context) {
        prefs(context).edit().clear().apply()
    }

    fun getStringSet(context: Context, key: String): Set<String> {
        val raw = prefs(context).getString(key, null) ?: return emptySet()
        return try {
            val arr = JSONArray(raw)
            buildSet(arr.length()) {
                for (i in 0 until arr.length()) {
                    add(arr.optString(i))
                }
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun putStringSet(context: Context, key: String, values: Set<String>) {
        val arr = JSONArray()
        for (v in values) arr.put(v)
        prefs(context).edit().putString(key, arr.toString()).apply()
    }

    fun getStringList(context: Context, key: String): List<String> {
        val raw = prefs(context).getString(key, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    add(arr.optString(i))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun putStringList(context: Context, key: String, values: List<String>) {
        val arr = JSONArray()
        for (v in values) arr.put(v)
        prefs(context).edit().putString(key, arr.toString()).apply()
    }

    fun getIntList(context: Context, key: String): List<Int> {
        val raw = prefs(context).getString(key, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    add(arr.optInt(i))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun putIntList(context: Context, key: String, values: List<Int>) {
        val arr = JSONArray()
        for (v in values) arr.put(v)
        prefs(context).edit().putString(key, arr.toString()).apply()
    }

    fun getIntMap(context: Context, key: String): Map<String, Int> {
        val raw = prefs(context).getString(key, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = LinkedHashMap<String, Int>(obj.length())
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                result[k] = obj.optInt(k)
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun putIntMap(context: Context, key: String, values: Map<String, Int>) {
        val obj = JSONObject()
        for ((k, v) in values) {
            obj.put(k, v)
        }
        prefs(context).edit().putString(key, obj.toString()).apply()
    }

    fun saveScrollPosition(context: Context, key: String, index: Int, offset: Int) {
        prefs(context).edit()
            .putInt("scroll_${key}_idx", index.coerceAtLeast(0))
            .putInt("scroll_${key}_off", offset.coerceAtLeast(0))
            .apply()
    }

    fun getScrollPosition(context: Context, key: String): Pair<Int, Int> {
        val p = prefs(context)
        val idx = p.getInt("scroll_${key}_idx", 0).coerceAtLeast(0)
        val off = p.getInt("scroll_${key}_off", 0).coerceAtLeast(0)
        return idx to off
    }

    fun saveScrollValue(context: Context, key: String, value: Int) {
        prefs(context).edit()
            .putInt("scrollval_$key", value.coerceAtLeast(0))
            .apply()
    }

    fun getScrollValue(context: Context, key: String): Int =
        prefs(context).getInt("scrollval_$key", 0).coerceAtLeast(0)

    fun saveLastVisitedSection(context: Context, scope: String, sectionId: String) {
        val cleanScope = scope.trim()
        val cleanSection = sectionId.trim()
        if (cleanScope.isEmpty() || cleanSection.isEmpty()) return
        prefs(context).edit()
            .putString("last_section_$cleanScope", cleanSection)
            .apply()
    }

    fun getLastVisitedSection(context: Context, scope: String): String? {
        val cleanScope = scope.trim()
        if (cleanScope.isEmpty()) return null
        return prefs(context).getString("last_section_$cleanScope", null)?.takeIf { it.isNotBlank() }
    }

    fun clearLastVisitedSection(context: Context, scope: String) {
        val cleanScope = scope.trim()
        if (cleanScope.isEmpty()) return
        prefs(context).edit()
            .remove("last_section_$cleanScope")
            .apply()
    }
}
