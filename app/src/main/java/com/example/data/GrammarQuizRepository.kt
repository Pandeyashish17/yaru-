package com.example.data

import android.content.Context
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

@JsonClass(generateAdapter = true)
data class GrammarQuizQuestion(
    val id: String = "",
    val category: String = "noun",
    val mode: String = "blank",
    val pattern: String = "",
    val questionKorean: String = "",
    val questionNepali: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanationNepali: String = ""
)

@JsonClass(generateAdapter = true)
internal data class GrammarQuizRoot(
    val questions: List<GrammarQuizQuestion> = emptyList()
)

object GrammarQuizRepository {

    private const val PREFS_NAME = "grammar_quiz_prefs"
    private const val KEY_LAST_INDEX = "last_question_index"

    @Volatile
    private var cachedQuestions: List<GrammarQuizQuestion>? = null

    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private val adapter by lazy { moshi.adapter(GrammarQuizRoot::class.java) }

    fun loadQuestions(context: Context): List<GrammarQuizQuestion> {
        cachedQuestions?.let { return it }
        synchronized(this) {
            cachedQuestions?.let { return it }
            val json = context.assets.open("grammar/grammar_quiz.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseJson(json)
            cachedQuestions = parsed
            return parsed
        }
    }

    internal fun parseJson(rawJson: String): List<GrammarQuizQuestion> {
        val root = adapter.fromJson(rawJson) ?: return emptyList()
        return root.questions.filter { q ->
            q.id.isNotBlank() &&
                q.questionKorean.isNotBlank() &&
                q.options.size == 4 &&
                q.correctIndex in 0..3
        }
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private const val KEY_CORRECT_COUNT = "correct_count"
    private const val KEY_ATTEMPTED_COUNT = "attempted_count"

    fun getLastQuestionIndex(context: Context): Int {
        return prefs(context).getInt(KEY_LAST_INDEX, 0).coerceAtLeast(0)
    }

    fun saveLastQuestionIndex(context: Context, index: Int) {
        prefs(context).edit()
            .putInt(KEY_LAST_INDEX, index.coerceAtLeast(0))
            .apply()
    }

    fun getSelectedAnswers(context: Context): Map<String, Int> {
        return StudyProgressStore.getIntMap(context, "gq_answers")
    }

    fun saveSelectedAnswers(context: Context, answers: Map<String, Int>) {
        StudyProgressStore.putIntMap(context, "gq_answers", answers)
    }

    fun getCorrectCount(context: Context): Int = prefs(context).getInt(KEY_CORRECT_COUNT, 0).coerceAtLeast(0)

    fun getAttemptedCount(context: Context): Int = prefs(context).getInt(KEY_ATTEMPTED_COUNT, 0).coerceAtLeast(0)

    fun saveScore(context: Context, correct: Int, attempted: Int) {
        prefs(context).edit()
            .putInt(KEY_CORRECT_COUNT, correct.coerceAtLeast(0))
            .putInt(KEY_ATTEMPTED_COUNT, attempted.coerceAtLeast(0))
            .apply()
    }

    fun clearQuizProgress(context: Context) {
        prefs(context).edit()
            .putInt(KEY_LAST_INDEX, 0)
            .putInt(KEY_CORRECT_COUNT, 0)
            .putInt(KEY_ATTEMPTED_COUNT, 0)
            .apply()
        StudyProgressStore.remove(context, "gq_answers")
        StudyProgressStore.removeByPrefix(context, "scroll_grammar_quiz_")
    }
}
