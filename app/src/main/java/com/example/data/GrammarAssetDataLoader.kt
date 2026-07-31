package com.example.data

import android.content.Context
import com.example.model.Example
import com.example.model.GrammarItem
import com.example.model.Meaning
import org.json.JSONArray
import org.json.JSONObject

object GrammarAssetDataLoader {

    fun loadAllGrammarData(context: Context): List<GrammarItem> {
        val nounItems = loadFromFile(context, "grammar/noun_grammar.json", "Noun (नामसँग जोडिने)")
        val verbItems = loadFromFile(context, "grammar/verb_grammar.json", "Verb / Adjective (क्रियासँग जोडिने)")
        
        val allRaw = nounItems + verbItems
        return sortAndGroupGrammarItems(allRaw)
    }

    private data class AnnotatedItem(
        val item: GrammarItem,
        val topicName: String,
        val rankIndex: Int,
        val frequencyScore: Int
    )

    private fun sortAndGroupGrammarItems(items: List<GrammarItem>): List<GrammarItem> {
        val annotated = items.map { item ->
            val (topic, rank, freq) = analyzeTopicAndFrequency(item)
            AnnotatedItem(
                item = item.copy(topic = topic),
                topicName = topic,
                rankIndex = rank,
                frequencyScore = freq
            )
        }

        val grouped = annotated.groupBy { it.rankIndex }
        val sortedKeys = grouped.keys.sorted()

        val result = mutableListOf<GrammarItem>()

        for (rank in sortedKeys) {
            val groupItems = grouped[rank] ?: continue

            val groupNouns = groupItems.filter { it.item.category.contains("Noun") }
                .sortedByDescending { it.frequencyScore }
                .map { it.item }
                .toMutableList()

            val groupVerbs = groupItems.filter { !it.item.category.contains("Noun") }
                .sortedByDescending { it.frequencyScore }
                .map { it.item }
                .toMutableList()

            val interleavedGroup = mutableListOf<GrammarItem>()
            val maxLen = maxOf(groupNouns.size, groupVerbs.size)
            for (i in 0 until maxLen) {
                if (i < groupNouns.size) interleavedGroup.add(groupNouns[i])
                if (i < groupVerbs.size) interleavedGroup.add(groupVerbs[i])
            }

            result.addAll(interleavedGroup)
        }

        return result
    }

    private data class TopicAnalysis(val topicName: String, val rankIndex: Int, val frequencyScore: Int)

    private fun analyzeTopicAndFrequency(item: GrammarItem): TopicAnalysis {
        val w = item.koreanWord.trim()
        val cat = item.category
        val meaningsStr = item.meanings.joinToString(" ") { "${it.englishMeaning} ${it.nepaliMeaning} ${it.nepaliDefinition}" }
        val search = "$w $meaningsStr ${item.explanation}".lowercase()

        // 1. Basic Particles & Markers (कण)
        if (cat.contains("Noun") && (
                w.contains("은/는") || w.contains("이/가") || w.contains("을/를") || w.contains("의") ||
                w.contains(" 에") || w.endsWith("에") || w.contains("에서") || w.contains("에게") || w.contains("한테") ||
                w.contains("께") || w.contains("(으)로") || w.contains("과/와") || w.contains("하고") ||
                w.contains("랑") || w.contains(" 도") || w.endsWith("도") || w.contains(" 만") || w.endsWith("만") ||
                w.contains("부터") || w.contains("까지") || w.contains("마다") || w.contains("(이)나") ||
                w.contains("밖에") || w.contains("조차") || w.contains("마저") || w.contains("뿐") ||
                w.contains("으로서") || w.contains("로써") || w.contains("야말로") || w.contains("에다가") ||
                search.contains("marker") || search.contains(" particle") || search.contains("कण") || search.contains("विभक्ति")
            ) && !search.contains("कारण") && !search.contains("때문에") && !search.contains("समय") && !search.contains("तुलना")) {

            val freq = when {
                w.contains("은/는") || w.contains("이/가") || w.contains("을/를") || w.contains("의") -> 100
                w.contains("에") || w.contains("에서") || w.contains("에게") || w.contains("한테") -> 95
                w.contains("과/와") || w.contains("하고") || w.contains("도") || w.contains("만") || w.contains("부터") || w.contains("까지") -> 90
                w.contains("(으)로") || w.contains("마다") || w.contains("(이)나") || w.contains("밖에") -> 80
                else -> 60
            }
            return TopicAnalysis("Particles & Markers (कण)", 1, freq)
        }

        // 2. Cause & Reason (कारण)
        if (w.contains("아/어서") || w.contains("어서") || w.contains("으니까") || w.contains("때문에") ||
            w.contains("덕분에") || w.contains("느라고") || w.contains("바람에") || w.contains("고자") ||
            w.contains("로 인해") || search.contains("कारण") || search.contains("because") ||
            search.contains("due to") || search.contains("reason")) {

            val freq = when {
                w.contains("아/어서") || w.contains("으니까") || w.contains("때문에") -> 100
                w.contains("덕분에") || w.contains("느라고") || w.contains("바람에") -> 85
                else -> 65
            }
            return TopicAnalysis("Cause & Reason (कारण)", 2, freq)
        }

        // 3. Time & Sequence (समय)
        if (w.contains("전에") || w.contains("후에") || w == "고" || w.contains("고 나서") ||
            w.contains("면서") || w.contains("자마자") || w.contains("시작하다") || w.contains("끝내다") ||
            w.contains("때") || w.contains("동안") || (w.contains("지") && search.contains("भयो")) ||
            w.contains("았/었다가") || w.contains("중") || w.contains("내내") || w.contains("만에") ||
            w.contains("채로") || w.contains("곤 하다") || w.contains("던") || w.contains("중이다") ||
            search.contains("समय") || search.contains("अवधि") || search.contains("time") || search.contains("before") || search.contains("after")) {

            val freq = when {
                w.contains("전에") || w.contains("후에") || w == "고" || w.contains("때") || w.contains("동안") -> 100
                w.contains("고 나서") || w.contains("면서") || w.contains("자마자") -> 85
                else -> 65
            }
            return TopicAnalysis("Time & Sequence (समय)", 3, freq)
        }

        // 4. Condition & Connective (शर्त)
        if (w.contains("(으)면") || (w.contains("면") && !w.contains("라면")) || w.contains("아/어야") ||
            w.contains("더라도") || w.contains("거든") || w.contains("다면") || w.contains("(으)하려면") ||
            w.contains("면 좋겠다") || w.contains("거나") || w.contains("든지") ||
            search.contains("शर्त") || search.contains("यदि") || search.contains("if") || search.contains("condition")) {

            val freq = when {
                w.contains("(으)면") || w.contains("거나") -> 100
                w.contains("(으)하려면") || w.contains("아/어야") || w.contains("더라도") -> 85
                else -> 65
            }
            return TopicAnalysis("Condition & Connective (शर्त)", 4, freq)
        }

        // 5. Contrast & Comparison (तुलना)
        if (w.contains("지만") || w.contains("는데") || w.contains("기는 하지만") || w.contains("면서도") ||
            w.contains("보다") || w.contains("처럼") || w.contains("같이") || w.contains("만큼") ||
            w.contains("수록") || w.contains("대신") || w.contains("비해") || w.contains("달리") ||
            w.contains("불구하고") || search.contains("तुलना") || search.contains("विपरीत") ||
            search.contains("but") || search.contains("contrast") || search.contains("than")) {

            val freq = when {
                w.contains("지만") || w.contains("는데") || w.contains("보다") || w.contains("처럼") -> 100
                w.contains("만큼") || w.contains("수록") || w.contains("대신") -> 80
                else -> 60
            }
            return TopicAnalysis("Contrast & Comparison (तुल나)", 5, freq)
        }

        // 6. Intent & Desire (इच्छा/योजना)
        if (w.contains("고 싶다") || w.contains("고 싶어하다") || w.contains("려고 하다") || w.contains("려고") ||
            w.contains("러 가다") || w.contains("러 오다") || w.contains("위해") || w.contains("기로 하다") ||
            w.contains("(으)ㄹ게요") || w.contains("(으)ㄹ 거예요") || w.contains("참이다") || w.contains("까 하다") ||
            w.contains("까 봐") || search.contains("इच्छा") || search.contains("योजना") ||
            search.contains("want") || search.contains("plan") || search.contains("intent")) {

            val freq = when {
                w.contains("고 싶다") || w.contains("(으)ㄹ 거예요") || w.contains("(으)ㄹ게요") || w.contains("려고 하다") || w.contains("러 가다") -> 100
                w.contains("위해") || w.contains("기로 하다") -> 85
                else -> 65
            }
            return TopicAnalysis("Intent & Desire (इच्छा/योजना)", 6, freq)
        }

        // 7. Ability & Experience (क्षमता/अनुभव)
        if (w.contains("수 있다") || w.contains("수 없다") || w.contains("줄 알다") || w.contains("줄 모르다") ||
            w.contains("아/어 보다") || w.contains("적이 있다") || w.contains("적이 없다") || w.contains("쉽다/어렵다") ||
            search.contains("क्षमता") || search.contains("अनुभव") || search.contains("ability") || search.contains("experience")) {

            val freq = when {
                w.contains("수 있다") || w.contains("수 없다") || w.contains("아/어 보다") || w.contains("적이 있다") -> 100
                else -> 70
            }
            return TopicAnalysis("Ability & Experience (क्षमता/अनुभव)", 7, freq)
        }

        // 8. Obligation & Permission (कर्तव्य/अनुमति)
        if (w.contains("야 하다") || w.contains("야 되다") || w.contains("어도 되다") || w.contains("면 안 되다") ||
            w.contains("지 말다") || w.contains("(으)세요") || w.contains("(으)ㅂ시다") || w.contains("도록 하다") ||
            w.contains("지 않다") || w.contains("지 못하다") || search.contains("कर्तव्य") ||
            search.contains("अनुमति") || search.contains("निषेध") || search.contains("must") || search.contains("should")) {

            val freq = when {
                w.contains("야 하다") || w.contains("어도 되다") || w.contains("면 안 되다") || w.contains("(으)세요") || w.contains("지 않다") || w.contains("지 못하다") -> 100
                w.contains("지 말다") || w.contains("(으)ㅂ시다") -> 85
                else -> 65
            }
            return TopicAnalysis("Obligation & Permission (कर्तव्य/अनुमति)", 8, freq)
        }

        // 9. Progressive & State (अवस्था)
        if (w.contains("고 있다") || w.contains("아/어 있다") || w.contains("아/어지다") || w.contains("게 되다") ||
            w.contains("게 하다") || w.contains("놓다") || w.contains("두다") || w.contains("아/어 가다") ||
            search.contains("निरन्तर") || search.contains("अवस्था") || search.contains("state") || search.contains("progressive")) {

            val freq = when {
                w.contains("고 있다") || w.contains("아/어지다") || w.contains("게 되다") -> 100
                else -> 70
            }
            return TopicAnalysis("Progressive & State (अवस्था)", 9, freq)
        }

        // 10. Polite Sentences & Requests (शिष्ट वाक्य)
        if (w.contains("아요/어요") || w.contains("ㅂ니다") || w.contains("입니다") || w.contains("이에요") ||
            w.contains("아/어 주세요") || w.contains("(으)ㄹ까요") || w.contains("어때요") || w.contains("잖아요") ||
            w.contains("기는요") || w.contains("군요") || w.contains("구나") || search.contains("अनुरोध") || search.contains("polite")) {

            val freq = when {
                w.contains("아요/어요") || w.contains("ㅂ니다") || w.contains("입니다") || w.contains("아/어 주세요") -> 100
                else -> 75
            }
            return TopicAnalysis("Polite Sentences & Requests (शिष्ट वाक्य)", 10, freq)
        }

        // 11. Indirect Speech (अप्रत्यक्ष कथन)
        if (w.contains("다고 하다") || w.contains("자고 하다") || w.contains("라고 하다") || w.contains("냐고 하다") ||
            w.contains("대요") || w.contains("래요") || w.contains("재요") || w.contains("냬요") ||
            search.contains("अप्रत्यक्ष") || search.contains("quote") || search.contains("reported")) {

            return TopicAnalysis("Indirect Speech (अप्रत्यक्ष कथन)", 11, 75)
        }

        // 12. Supposition & Guess (अनुमान)
        if (w.contains("것 같다") || w.contains("보이다") || w.contains("나 보다") || w.contains("걸요") ||
            w.contains("듯하다") || w.contains("텐데") || w.contains("뻔했다") || search.contains("अनुमान") || search.contains("guess")) {

            return TopicAnalysis("Supposition & Guess (अनुमान)", 12, 75)
        }

        // Default: Particles for noun, or General Grammar for verb
        if (cat.contains("Noun")) {
            return TopicAnalysis("Particles & Markers (कण)", 1, 50)
        }
        return TopicAnalysis("General Grammar (सामान्य)", 13, 40)
    }

    private fun loadFromFile(context: Context, assetPath: String, categoryName: String): List<GrammarItem> {
        val list = mutableListOf<GrammarItem>()
        try {
            val jsonString = context.assets.open(assetPath).bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonString)
            val jsonArray = jsonObject.optJSONArray("vocabulary") ?: JSONArray()
            for (i in 0 until jsonArray.length()) {
                val itemObj = jsonArray.optJSONObject(i) ?: continue
                val item = parseItem(itemObj, categoryName, i)
                if (item != null) {
                    list.add(item)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun parseItem(obj: JSONObject, categoryName: String, index: Int): GrammarItem? {
        val koreanWord = obj.optString("korean_word", "").trim()
        if (koreanWord.isEmpty()) return null
        val explanation = obj.optString("explanation", "").trim()

        val synonyms = mutableListOf<String>()
        val synArray = obj.optJSONArray("synonyms")
        if (synArray != null) {
            for (i in 0 until synArray.length()) {
                val s = synArray.optString(i, "").trim()
                if (s.isNotEmpty()) synonyms.add(s)
            }
        }

        val antonyms = mutableListOf<String>()
        val antArray = obj.optJSONArray("antonyms")
        if (antArray != null) {
            for (i in 0 until antArray.length()) {
                val a = antArray.optString(i, "").trim()
                if (a.isNotEmpty()) antonyms.add(a)
            }
        }

        val examples = mutableListOf<Example>()
        val exArray = obj.optJSONArray("examples")
        if (exArray != null) {
            for (i in 0 until exArray.length()) {
                val exObj = exArray.optJSONObject(i) ?: continue
                val kr = exObj.optString("korean", "").trim()
                val np = exObj.optString("nepali", "").trim()
                if (kr.isNotEmpty()) {
                    examples.add(Example(korean = kr, nepali = np))
                }
            }
        }

        val meanings = mutableListOf<Meaning>()
        val mArray = obj.optJSONArray("meanings")
        if (mArray != null) {
            for (i in 0 until mArray.length()) {
                val mObj = mArray.optJSONObject(i) ?: continue
                val eng = mObj.optString("english_meaning", "").trim()
                val nepM = mObj.optString("nepali_meaning", "").trim()
                val nepD = mObj.optString("nepali_definition", "").trim()

                val relWords = mutableListOf<String>()
                val relArray = mObj.optJSONArray("related_words")
                if (relArray != null) {
                    for (j in 0 until relArray.length()) {
                        val rw = relArray.optString(j, "").trim()
                        if (rw.isNotEmpty()) relWords.add(rw)
                    }
                }

                meanings.add(
                    Meaning(
                        englishMeaning = eng,
                        nepaliMeaning = nepM,
                        nepaliDefinition = nepD,
                        relatedWords = relWords
                    )
                )
            }
        }

        val id = generateUniqueId(categoryName, koreanWord, index)

        return GrammarItem(
            id = id,
            koreanWord = koreanWord,
            category = categoryName,
            topic = categoryName,
            explanation = explanation,
            synonyms = synonyms,
            antonyms = antonyms,
            examples = examples,
            meanings = meanings
        )
    }

    private fun generateUniqueId(category: String, koreanWord: String, index: Int): String {
        val catPrefix = if (category.contains("Noun")) "noun" else "verb"
        val sanitizedWord = koreanWord.replace(Regex("[^a-zA-Z0-9가-힣]"), "_")
        return "${catPrefix}_${sanitizedWord}_$index"
    }
}
