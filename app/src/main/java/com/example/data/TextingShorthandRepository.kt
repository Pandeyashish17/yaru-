package com.example.data

import android.content.Context
import org.json.JSONObject

data class TextingShorthandExample(
    val korean: String,
    val english: String
)

data class TextingShorthandEntry(
    val id: String,
    val number: Int,
    val shorthand: String,
    val fullForm: String,
    val english: String,
    val nepali: String,
    val note: String = "",
    val examples: List<TextingShorthandExample> = emptyList()
) {
    val speakableText: String
        get() {
            val hasHangulSyllable: (String) -> Boolean = { s ->
                s.any { it in '\uAC00'..'\uD7A3' }
            }
            return when {
                hasHangulSyllable(shorthand) -> shorthand
                hasHangulSyllable(fullForm) -> fullForm
                else -> shorthand
            }
        }

    val hasSpeakableKoreanFullForm: Boolean
        get() = fullForm.isNotBlank() &&
            !fullForm.equals(shorthand, ignoreCase = true) &&
            fullForm.any { it in '\uAC00'..'\uD7A3' }
}

object TextingShorthandRepository {

    private const val ASSET_PATH = "grammar/texting_shorthand.json"

    @Volatile
    private var cached: List<TextingShorthandEntry>? = null

    fun loadEntries(context: Context): List<TextingShorthandEntry> {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val raw = context.assets.open(ASSET_PATH)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val root = JSONObject(raw)
            val arr = root.getJSONArray("items")
            val result = buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val exArr = obj.optJSONArray("examples")
                    val examples = buildList {
                        if (exArr != null) {
                            for (j in 0 until exArr.length()) {
                                val exObj = exArr.getJSONObject(j)
                                add(
                                    TextingShorthandExample(
                                        korean = exObj.getString("korean"),
                                        english = exObj.optString("english", "")
                                    )
                                )
                            }
                        }
                    }
                    add(
                        TextingShorthandEntry(
                            id = obj.getString("id"),
                            number = obj.getInt("number"),
                            shorthand = obj.getString("shorthand"),
                            fullForm = obj.optString("fullForm", ""),
                            english = obj.optString("english", ""),
                            nepali = obj.optString("nepali", ""),
                            note = obj.optString("note", ""),
                            examples = examples
                        )
                    )
                }
            }
            cached = result
            return result
        }
    }
}
