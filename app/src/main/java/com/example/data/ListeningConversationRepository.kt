package com.example.data

import android.content.Context
import org.json.JSONObject

data class ConversationLine(
    val speaker: String,
    val korean: String,
    val english: String
)

object ListeningConversationRepository {

    @Volatile
    private var cachedChapters: Map<Int, Map<Int, List<ConversationLine>>>? = null

    private fun ensureLoaded(context: Context): Map<Int, Map<Int, List<ConversationLine>>> {
        cachedChapters?.let { return it }
        synchronized(this) {
            cachedChapters?.let { return it }
            val result = HashMap<Int, Map<Int, List<ConversationLine>>>(60)
            runCatching {
                val jsonText = context.applicationContext.assets
                    .open("listening_conversations.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val root = JSONObject(jsonText)
                val chaptersObj = root.optJSONObject("chapters") ?: return@runCatching
                val keys = chaptersObj.keys()
                while (keys.hasNext()) {
                    val chKey = keys.next()
                    val chNum = chKey.toIntOrNull() ?: continue
                    val chObj = chaptersObj.optJSONObject(chKey) ?: continue
                    val pageMap = HashMap<Int, List<ConversationLine>>(2)
                    for (pageNum in listOf(ListeningPracticeRepository.PAGE_FOUR, ListeningPracticeRepository.PAGE_SEVEN)) {
                        val arr = chObj.optJSONArray(pageNum.toString()) ?: continue
                        val lines = ArrayList<ConversationLine>(arr.length())
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val speaker = obj.optString("speaker").trim()
                            val korean = obj.optString("korean").trim()
                            val english = obj.optString("english").trim()
                            if (korean.isNotEmpty() || english.isNotEmpty()) {
                                lines.add(
                                    ConversationLine(
                                        speaker = speaker,
                                        korean = korean,
                                        english = english
                                    )
                                )
                            }
                        }
                        if (lines.isNotEmpty()) {
                            pageMap[pageNum] = lines
                        }
                    }
                    result[chNum] = pageMap
                }
            }.onFailure { it.printStackTrace() }
            cachedChapters = result
            return result
        }
    }

    fun getConversation(
        context: Context,
        chapterNumber: Int,
        pageNumber: Int
    ): List<ConversationLine> {
        return ensureLoaded(context)[chapterNumber]?.get(pageNumber).orEmpty()
    }

    fun getAllConversations(context: Context): Map<Int, Map<Int, List<ConversationLine>>> {
        return ensureLoaded(context)
    }
}
