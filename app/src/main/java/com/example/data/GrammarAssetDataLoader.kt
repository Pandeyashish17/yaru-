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
            .sortedByDescending { computeNounImportance(it) }
        val verbItems = loadFromFile(context, "grammar/verb_grammar.json", "Verb / Adjective (क्रियासँग जोडिने)")
            .sortedByDescending { computeVerbImportance(it) }

        return nounItems + verbItems
    }

    /**
     * Scores Noun grammar patterns by frequency and importance in everyday Korean.
     * High score (1000+) = Essential everyday particles.
     * Medium score (500-900) = Very common intermediate particles.
     * Lower score = Advanced / rare / formal written particles.
     */
    private fun computeNounImportance(item: GrammarItem): Int {
        val w = item.koreanWord.trim()
        val text = "$w ${item.explanation}".lowercase()

        return when {
            // Rank 1: Essential Subject, Topic, Object, Location markers
            w.contains("은/는") -> 1000
            w.contains("이/가") -> 990
            w.contains("을/를") -> 980
            w == "에" || w.startsWith("N + 에") || w.startsWith("에 ") -> 970
            w.contains("에서") -> 960

            // Rank 2: Inclusion, Restriction, Means, Possessive
            w.contains(" 도") || w.endsWith("도") || w == "도" -> 940
            w.contains(" 만") || w.endsWith("만") || w == "만" -> 930
            w.contains("(으)로") || w.contains("으로") || w.contains("로") -> 920
            w.contains(" 의") || w.endsWith("의") || w == "의" -> 910

            // Rank 3: Target, Giving, With, Range
            w.contains("에게") || w.contains("한테") -> 890
            w.contains("과/와") || w.contains("하고") || w.contains("(이)랑") -> 880
            w.contains("부터") && w.contains("까지") -> 870
            w.contains("부터") -> 860
            w.contains("까지") -> 850
            w.contains("께") -> 840
            w.contains("에게서") || w.contains("한테서") -> 830

            // Rank 4: Comparison, Selection, Extent
            w.contains("보다") -> 800
            w.contains("처럼") || w.contains("같이") -> 790
            w.contains("(이)나") || w.contains("이나") -> 780
            w.contains("마다") -> 770
            w.contains("밖에") -> 760
            w.contains("때문에") -> 750
            w.contains("만큼") -> 740

            // Rank 5: Intermediate particles
            w.contains("덕분에") -> 680
            w.contains("대신에") || w.contains("대신") -> 660
            w.contains("동안") -> 650
            w.contains("위해") || w.contains("위하여") -> 640
            w.contains("비해") || w.contains("비해서") -> 620

            // Rank 6: Advanced & Formal markers
            w.contains("조차") -> 500
            w.contains("마저") -> 480
            w.contains("야말로") -> 460
            w.contains("(으)로서") -> 440
            w.contains("(으)로서") || w.contains("로써") -> 420
            w.contains("에다가") -> 400
            w.contains("치고") -> 380
            w.contains("따라") -> 360

            else -> 300
        }
    }

    /**
     * Scores Verb / Adjective grammar patterns by frequency and importance in everyday Korean.
     * High score (1000+) = Fundamental sentence endings and essential connectors.
     * Medium score (500-900) = Daily conversational grammar.
     * Lower score = Specialized, nuanced, or advanced written forms.
     */
    private fun computeVerbImportance(item: GrammarItem): Int {
        val w = item.koreanWord.trim()
        val text = "$w ${item.explanation}".lowercase()

        return when {
            // Rank 1: Daily Essential Endings (Polite, Formal, Past, Future)
            w.contains("아/어/여요") || w.contains("아요/어요") -> 1000
            w.contains("ㅂ/습니다") || w.contains("습니다") -> 990
            w.contains("았/었/였") || w.contains("았/었어요") -> 980
            w.contains("(으)ㄹ 거예요") || w.contains("ㄹ 거예요") -> 970
            w.contains("-(으)세요") || w.contains("세요") -> 960

            // Rank 2: Essential Conjunctions & Modals
            w == "고" || w.startsWith("고 ") || w.contains("-고") -> 950
            w.contains("지만") -> 940
            w.contains("(으)면") || w.contains("으면") -> 930
            w.contains("아/어서") || w.contains("어서") -> 920
            w.contains("(으)ㄹ 수 있다") || w.contains("수 있다/없다") -> 910
            w.contains("아/어야 하다") || w.contains("어야 하다") || w.contains("어야 되다") -> 900

            // Rank 3: Intent, Desire, Questions, Suggestions
            w.contains("고 싶다") || w.contains("고 싶어요") -> 880
            w.contains("(으)러 가다") || w.contains("러 가다/오다") -> 870
            w.contains("(으)려고 하다") || w.contains("려고 하다") -> 860
            w.contains("(으)ㄹ게요") -> 850
            w.contains("(으)ㄹ까요") -> 840
            w.contains("(으)ㅂ시다") || w.contains("자") -> 830
            w.contains("-지 마세요") || w.contains("지 말다") -> 820

            // Rank 4: Experience, Reason, Simultaneous, Background
            w.contains("아/어 보다") || w.contains("어 보다") -> 800
            w.contains("(으)ㄴ 적이 있다") || w.contains("적이 있다") -> 790
            w.contains("(으)니까") || w.contains("으니까") -> 780
            w.contains("기 때문에") -> 770
            w.contains("(으)면서") || w.contains("면서") -> 760
            w.contains("는데") || w.contains("(으)ㄴ/는데") -> 750
            w.contains("아/어도 되다") || w.contains("어도 되다") -> 740
            w.contains("(으)면 안 되다") -> 730

            // Rank 5: Sequence, Time, Habit, Plan
            w.contains("기 전에") -> 700
            w.contains("(으)ㄴ 후에") || w.contains("ㄴ 후에") -> 690
            w.contains("고 나서") -> 680
            w.contains("자마자") -> 670
            w.contains("기로 하다") -> 660
            w.contains("는 동안") -> 650
            w.contains("(으)ㄹ 때") -> 640
            w.contains("중이다") || w.contains("는 중") -> 630
            w.contains("고 있다") -> 620

            // Rank 6: Indirect speech & Advanced connectors
            w.contains("다고 하다") -> 580
            w.contains("냐고 하다") -> 560
            w.contains("자고 하다") -> 550
            w.contains("(으)라고 하다") -> 540
            w.contains("느라고") -> 520
            w.contains("바람에") -> 500
            w.contains("덕분에") -> 490
            w.contains("탓에") -> 480
            w.contains("수록") || w.contains("(으)ㄹ수록") -> 470
            w.contains("줄 알다/모르다") -> 460
            w.contains("척하다") || w.contains("체하다") -> 440
            w.contains("만 못하다") -> 420
            w.contains("아/어 버리다") -> 400

            else -> 350
        }
    }

    private fun loadFromFile(context: Context, relativePath: String, categoryName: String): List<GrammarItem> {
        val list = mutableListOf<GrammarItem>()
        try {
            val jsonString = context.assets.open(relativePath).bufferedReader().use { it.readText() }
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
