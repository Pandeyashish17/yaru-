package com.example.data

import android.content.Context
import com.example.model.GrammarItem
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

/**
 * Single source of truth connecting the 100 daily-life verbs ([DailyVerbCatalog])
 * directly to the EXISTING 156 verb grammar patterns loaded from `verb_grammar.json`
 * via [GrammarAssetDataLoader] — zero duplicate grammar database.
 */
object DailyVerbCombinationsRepository {

    @Volatile
    private var cachedVerbGrammarItems: List<GrammarItem>? = null

    private val perVerbCache = ConcurrentHashMap<String, List<VerbGrammarCombination>>()

    @Volatile
    private var cachedPracticePool: List<VerbPracticeQuestion>? = null

    fun loadVerbGrammarItems(context: Context): List<GrammarItem> {
        cachedVerbGrammarItems?.let { return it }
        return synchronized(this) {
            cachedVerbGrammarItems ?: GrammarAssetDataLoader
                .loadAllGrammarData(context)
                .filter { !it.category.contains("Noun") }
                .also { cachedVerbGrammarItems = it }
        }
    }

    fun getCombinationsForVerb(
        context: Context,
        verbId: String
    ): List<VerbGrammarCombination> {
        perVerbCache[verbId]?.let { return it }
        val verb = DailyVerbCatalog.byId(verbId) ?: return emptyList()
        val grammarItems = loadVerbGrammarItems(context)
        return KoreanVerbConjugator
            .buildAllCombinations(verb, grammarItems)
            .also { perVerbCache[verbId] = it }
    }

    fun getCombination(
        context: Context,
        verbId: String,
        grammarIndex: Int
    ): VerbGrammarCombination? {
        return getCombinationsForVerb(context, verbId)
            .firstOrNull { it.grammarIndex == grammarIndex }
    }

    fun getSourceGrammarItem(
        context: Context,
        grammarItemId: String
    ): GrammarItem? {
        return loadVerbGrammarItems(context).firstOrNull { it.id == grammarItemId }
    }

    /**
     * Returns ALL high-frequency verb-grammar combinations across all 100 daily verbs
     * and the ~115–130 most-used patterns from `verb_grammar.json` (10,000+ unique items!).
     */
    fun getExpandedPracticePool(context: Context): List<VerbPracticeQuestion> {
        cachedPracticePool?.let { return it }
        return synchronized(this) {
            cachedPracticePool ?: run {
                val grammarItems = loadVerbGrammarItems(context)
                buildPracticePool(DailyVerbCatalog.verbs, grammarItems)
                    .also { cachedPracticePool = it }
            }
        }
    }

    /**
     * Pure helper (easy to unit-test directly) that transforms any list of verbs +
     * grammar items into thousands of distinct Nepali → Korean multiple-choice cards.
     * Every distractor is a distinct, grammatically valid Korean form of the SAME verb.
     */
    fun buildPracticePool(
        verbs: List<DailyVerbEntry>,
        verbGrammarItems: List<GrammarItem>
    ): List<VerbPracticeQuestion> {
        val pool = mutableListOf<VerbPracticeQuestion>()

        verbs.forEach { verb ->
            val allValid = KoreanVerbConjugator
                .buildAllCombinations(verb, verbGrammarItems)
                .filter { it.isHighFrequency }

            if (allValid.size < 4) return@forEach

            // Keep unique Korean surfaces for distractor generation
            val distinctBySurface = allValid.groupBy { it.combinedKo }

            allValid.forEach { combo ->
                val distractorPool = distinctBySurface.keys
                    .filter { it != combo.combinedKo }
                if (distractorPool.size < 3) return@forEach

                val rng = Random(combo.id.hashCode())
                val distractors = distractorPool.shuffled(rng).take(3)
                val options = (listOf(combo.combinedKo) + distractors).shuffled(rng)
                val firstEx = combo.examples.firstOrNull()

                pool += VerbPracticeQuestion(
                    id = combo.id,
                    verb = verb,
                    grammarIndex = combo.grammarIndex,
                    grammarPattern = combo.grammarPattern,
                    targetMeaningNe = combo.nepaliMeaning,
                    englishHint = combo.englishMeaning,
                    answerKo = combo.combinedKo,
                    exampleKo = firstEx?.korean ?: "${verb.objKo} ${combo.combinedKo}",
                    exampleNe = firstEx?.nepali ?: combo.nepaliMeaning,
                    exampleEn = firstEx?.english ?: combo.englishMeaning,
                    ruleTipNe = combo.whyRuleNe,
                    options = options,
                    correctIndex = options.indexOf(combo.combinedKo)
                )
            }
        }

        return pool
    }

    /**
     * Builds a shuffled round (default 15 cards) from the full 10,000+ practice pool.
     * Optionally prioritizes a deep-linked verb/grammar from Global Search as Card #1.
     */
    fun buildPracticeRound(
        pool: List<VerbPracticeQuestion>,
        seed: Int = 0,
        roundSize: Int = 15,
        priorityVerbDict: String? = null,
        priorityGrammarIndex: Int? = null
    ): List<VerbPracticeQuestion> {
        if (pool.isEmpty()) return emptyList()
        val count = roundSize.coerceIn(1, pool.size)
        val shuffled = pool.shuffled(Random(seed * 97 + 13))

        val priorityCard = if (!priorityVerbDict.isNullOrBlank()) {
            if (priorityGrammarIndex != null) {
                shuffled.firstOrNull {
                    it.verb.dictionary == priorityVerbDict && it.grammarIndex == priorityGrammarIndex
                }
            } else {
                shuffled.firstOrNull { it.verb.dictionary == priorityVerbDict }
            } ?: shuffled.firstOrNull { it.verb.dictionary == priorityVerbDict }
        } else {
            null
        }

        return if (priorityCard != null) {
            listOf(priorityCard) + shuffled.filter { it.id != priorityCard.id }.take(count - 1)
        } else {
            shuffled.take(count)
        }
    }

    fun clearCacheForTesting() {
        cachedVerbGrammarItems = null
        perVerbCache.clear()
        cachedPracticePool = null
    }
}
