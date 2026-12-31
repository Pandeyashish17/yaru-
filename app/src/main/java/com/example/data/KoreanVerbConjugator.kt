package com.example.data

import com.example.model.GrammarItem

/**
 * Generates ALL grammatically valid combinations for any [DailyVerbEntry]
 * against all 185 patterns loaded from `verb_grammar.json`.
 *
 * Uses [HangulMorphology] for true Hangul syllable rules (regular + ㄷ, ㅂ, 르, ㅅ,
 * ㅎ, ㄹ-drop, ㅡ-drop, vowel contraction, and 하다 verbs).
 */
object KoreanVerbConjugator {

    /**
     * Indices in `verb_grammar.json` that represent the ~115 most-used everyday
     * grammar patterns powering the expanded single-flow Verb Practice deck.
     */
    val highFrequencyGrammarIndices: Set<Int> = setOf(
        0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19,
        20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37,
        38, 39, 40, 42, 43, 44, 45, 46, 47, 48, 51, 52, 53, 55, 56, 57, 58, 60,
        61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 72, 73, 74, 75, 76, 78, 79, 80,
        82, 83, 84, 86, 87, 88, 90, 91, 92, 93, 94, 95, 96, 97, 98, 99, 101, 102,
        103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 117, 118,
        119, 120, 121, 122, 123, 124, 125, 127, 128, 129, 130, 132, 133, 134, 136,
        138, 139, 140, 141, 144, 147, 148, 149, 150, 151, 152, 153,
        156, 157, 159, 160, 161, 162, 163, 164, 165, 166, 167, 168, 171, 173, 175,
        176, 177, 178, 180, 181, 184, 185, 186
    )

    /**
     * Maps each grammar pattern string in `verb_grammar.json` to its stable conjugation
     * rule ID (matching the original 156-entry template table) so insertions/removals in
     * `verb_grammar.json` never misalign conjugation rules.
     */
    private val legacyRuleIndexByPattern: Map<String, Int> = mapOf(
        "V/A + 아요/어요/해요" to 0, "V/A + ㅂ니다/습니다" to 1, "V/A + ㅂ니까/습니까?" to 2,
        "V/A + 아/어 (반말)" to 3, "V/A + (느)ㄴ다/다 (해라체)" to 4, "V/A + 았/었어요" to 5,
        "V/A + 았/었습니다" to 6, "V/A + 았/었어 / 았/었다" to 7, "V/A + (으)ㄹ 거예요" to 8,
        "V + (으)ㄹ게요" to 9, "V/A + 겠다" to 10, "V/A + (으)ㄹ 것입니다" to 11,
        "V + 고 있다" to 12, "V + 는 중이다" to 13, "V + 아/어 있다" to 14,
        "V/A + (으)세요" to 15, "V/A + (으)시" to 16, "V + 아/어 주세요" to 17,
        "V + 아/어 주다 / 드리다" to 18, "V/A + (으)ㄹ까요?" to 19, "V + (으)ㅂ시다" to 20,
        "V + 지 말다" to 21, "V + 는 게 어때요?" to 22, "V/A + (으)ㄴ/는 것이 좋다" to 23,
        "V + 도록 하다" to 24, "V/A + (으)ㄹ 수 있다" to 25, "V/A + (으)ㄹ 수 없다" to 26,
        "V/A + (으)ㄹ 수밖에 없다" to 27, "V/A + 아/어도 되다" to 28, "V/A + (으)면 되다" to 29,
        "V/A + (으)면 안 되다" to 30, "V/A + 아/어야 하다" to 31, "V/A + 지 않다" to 32,
        "V + 지 못하다" to 33, "안 / 못 + V (짧은 부정)" to 34, "V/A + (으)ㄹ 줄 알다" to 35,
        "V/A + (으)ㄹ 줄 모르다" to 36, "V/A + 아/어야겠다" to 37, "V + 기(가) 쉽다/어렵다" to 38,
        "V/A + 아/어야지요 / 아/어야죠" to 39, "V/A + 게 하다" to 40, "V/A + 이/히/리/기/우/추 (사동사)" to 41,
        "V + 고 싶다" to 42, "V + (으)ㄹ래요" to 43, "V + (으)려고 하다" to 44,
        "V + 기로 하다" to 45, "V/A + (으)면 좋겠다" to 46, "V + 고 싶어하다" to 47,
        "V + (으)ㄹ까 하다" to 48, "V/A + (으)ㄹ까 말까" to 49, "V + (으)려던 참이다" to 50,
        "V/A + 아/어서" to 51, "V/A + (으)니까" to 52, "V/A + 기 때문에" to 53,
        "V/A + (으)니까요" to 55, "V + 아/어 가지고" to 56, "V + 느라(고)" to 57,
        "V + 는 바람에" to 58, "V/A + 아/어서 그런지" to 59, "V/A + (으)ㄹ까 봐(서)" to 60,
        "V/A + (으)ㄹ 테니(까)" to 61, "V + 고 나서" to 62, "V + (으)ㄴ 후에" to 63,
        "V + 기 전에" to 64, "V/A + (으)ㄹ 때" to 65, "V/A + (으)면서" to 66,
        "V + 자마자" to 67, "V + 는 동안" to 68, "V + 는 김에" to 69,
        "V + 기 시작하다" to 70, "V + 기 끝내다" to 71, "V + (으)ㄴ 지" to 72,
        "V + (으)ㄴ 다음에" to 73, "V + 았/었다가" to 74, "V + 다가" to 75,
        "V + 는 대로" to 76, "V + 고서" to 77, "V/A + 고" to 78,
        "V/A + 거나" to 79, "V/A + (으)며" to 80, "V/A + 든지" to 81,
        "V/A + 지만" to 82, "V/A + (으)ㄴ/는데" to 83, "V/A + 아/어도" to 84,
        "V/A + 아/어 봤자" to 85, "V/A + (으)면서도" to 86, "V/A + 기는 하지만" to 87,
        "V/A + (으)ㄴ/는데도" to 88, "V/A + 더라도" to 89, "V/A + (으)면" to 90,
        "V + (으)려면" to 91, "V/A + 아/어야" to 92, "V/A + (느)ㄴ/다면" to 93,
        "V/A + (으)ㄹ수록" to 94, "V/A + 거든(요)" to 95, "V + (으)러" to 96,
        "V + (으)려고" to 97, "V + 기 위해(서)" to 98, "V/A + 도록" to 99,
        "V + 고자" to 100, "V + 아/어 보다" to 101, "V + (으)ㄴ 적이 있다/없다" to 102,
        "V + 아/어 놓다/두다" to 103, "V + 아/어 버리다" to 104, "V + 곤 하다" to 105,
        "V + 아/어 가다 / 아/어 오다" to 106, "V/A + 기도 하다" to 107, "V + (으)ㄹ 뻔했다" to 108,
        "V + (으)ㄹ 걸 그랬다" to 109, "V + (으)ㄴ 채로" to 110, "V/A + (으)ㄴ/는/(으)ㄹ 것 같다" to 111,
        "V/A + (으)ㄴ/는 편이다" to 112, "A + 아/어 보이다" to 113, "V/A + (으)ㄴ가/나 보다" to 114,
        "V/A + (으)ㄴ/는 모양이다" to 115, "V/A + (으)ㄴ/는 듯하다" to 116, "V + (으)ㄹ 만하다" to 117,
        "V/A + (으)ㄹ걸요" to 118, "V/A + (으)ㄹ 텐데" to 119, "V/A + (으)ㄹ 줄 알았다" to 120,
        "V/A + (으)ㄴ/는 척하다" to 121, "V/A + 다고 하다" to 122, "V + (으)라고 하다" to 123,
        "V + 자고 하다" to 124, "V/A + 냐고 하다" to 125, "V/A + 대요/래요/재요/냬요" to 126,
        "V/A + (으)ㄴ/는지" to 127, "V/A + (으)ㄴ/는지 알다/모르다" to 128, "V/A + (으)ㄴ/는 (관형형)" to 129,
        "V/A + (으)ㄴ/는 것" to 130, "A + 게" to 132, "A + 아/어지다" to 133,
        "V + 게 되다" to 134, "V + 이/히/리/기 (피동사)" to 135, "A + 아/어하다" to 136,
        "V/A + 하여" to 137, "V/A + (으)ㄴ/는데요" to 138, "V/A + 지요 / 죠" to 139,
        "V/A + 잖아요" to 140, "V/A + (는)구나 / (는)군요" to 141, "V/A + 기는요" to 142,
        "V/A + 더니" to 143, "V/A + 던" to 144, "V/A + 더군요" to 145,
        "V/A + 다시피" to 146, "V/A + (으)ㄴ/는 대신에" to 147, "V/A + (으)ㄹ 뿐만 아니라" to 148,
        "V/A + (으)ㄴ/는 데다가" to 149, "V/A + (으)ㄹ 정도로" to 150, "V/A + (으)ㄹ 뿐이다" to 151,
        "V + 고 있었다" to 152, "V/A + 았/었었다" to 153, "V + 고 있을 것이다" to 154,
        "V/A + 았/었을 것이다" to 155,
        // Extended nuance & conversational patterns (all 185 verb_grammar.json entries)
        "V/A + 나요? / (으)ㄴ가요?" to 156, "V/A + (으)ㄹ 리가 없다" to 157,
        "V + (으)ㄹ까 봐요" to 158, "V/A + (으)ㄹ까 싶다" to 159,
        "V/A + 길래" to 160, "V/A + (으)ㄴ/는 덕분에" to 161,
        "V/A + (으)ㄴ/는 탓에" to 162, "V/A + (으)ㄹ 때마다" to 163,
        "V + 다 보면" to 164, "V + 다 보니" to 165,
        "V/A + 고요" to 166, "V/A + 았/었어야 했는데" to 167,
        "V/A + (으)ㄴ/는 거 아니에요?" to 168, "V + 아/어 달라고 하다" to 169,
        "V + 아/어 주라고 하다" to 170, "V/A + 다면서(요)?" to 171,
        "V/A + 다지(요)?" to 172, "V/A + (으)ㄴ/는걸요" to 173,
        "V/A + 고말고(요)" to 174, "V/A + 다니까(요)" to 175,
        "V/A + 단 말이에요" to 176, "V/A + 네요" to 177,
        "V/A + 겠네요" to 178, "V/A + 다니" to 179,
        "V + 아/어라" to 180, "V/A + 아/어 죽겠다" to 181,
        "V/A + 지 뭐예요" to 182, "V + (으)ㄹ라" to 183,
        "V/A + 더라고(요)" to 184, "V/A + 던데(요)" to 185,
        "V/A + 기 마련이다" to 186
    )

    fun buildAllCombinations(
        verb: DailyVerbEntry,
        verbGrammarItems: List<GrammarItem>
    ): List<VerbGrammarCombination> {
        return verbGrammarItems.mapIndexedNotNull { index, item ->
            buildOne(verb, index, item)
        }
    }

    fun buildOne(
        verb: DailyVerbEntry,
        grammarIndex: Int,
        grammarItem: GrammarItem
    ): VerbGrammarCombination? {
        val stem = verb.stem
        val isVerb = !verb.isAdjective
        val isAdj = verb.isAdjective
        val ao = HangulMorphology.attachAoEo(verb)
        val past = HangulMorphology.attachPastStem(verb)
        val futL = HangulMorphology.attachFutureLStem(verb)
        val modN = HangulMorphology.attachNStem(verb)
        val modPres = HangulMorphology.attachPresentModifier(verb)
        val neunde = HangulMorphology.attachNeundeStem(verb)
        val neunji = HangulMorphology.attachNeunjiStem(verb)
        val plain = HangulMorphology.attachPlainNda(verb)
        val pattern = grammarItem.koreanWord
        val ruleIndex = legacyRuleIndexByPattern[pattern] ?: return null
        val isHighFreq = ruleIndex in highFrequencyGrammarIndices

        // Helper for concise combination construction
        fun make(
            combinedKo: String,
            ne: String,
            en: String,
            steps: List<String>,
            whyNe: String,
            detailNe: String,
            irregular: Boolean,
            examples: List<VerbCombinationExample>
        ): VerbGrammarCombination {
            val extraIrreg = if (irregular && verb.irregularNoteNe.isNotBlank() && !whyNe.contains(verb.irregularType.labelKo)) {
                " (${verb.irregularNoteNe})"
            } else ""
            return VerbGrammarCombination(
                verb = verb,
                grammarIndex = grammarIndex,
                grammarItemId = grammarItem.id,
                grammarPattern = pattern,
                combinedKo = combinedKo,
                nepaliMeaning = ne,
                englishMeaning = en,
                transformationSteps = steps,
                whyRuleNe = whyNe + extraIrreg,
                detailedExplanationNe = detailNe,
                isIrregularChange = irregular,
                isHighFrequency = isHighFreq,
                examples = examples
            )
        }

        // Standard subject/object phrase prefix for natural examples
        val ctxKo = if (isAdj) "${verb.subjKo} ${verb.objKo}" else verb.objKo
        val exSubjKo = if (isAdj) verb.objKo else verb.subjKo
        val exSubjNe = if (isAdj) verb.objNe else verb.subjNe
        val exSubjEn = if (isAdj) verb.objEn.replaceFirstChar { it.uppercase() } else verb.subjEn
        val objKo = if (isAdj) "" else "${verb.objKo} "
        val objNe = if (isAdj) "" else "${verb.objNe} "
        val objEn = if (isAdj) "" else " ${verb.objEn}"
        val shortBaseEn = verb.enBase
        val objTailEn = if (isAdj) "" else " ${verb.objEn}"

        fun stdExamples(form: String, neEnd: String, enEnd: String): List<VerbCombinationExample> {
            return if (isAdj) {
                listOf(
                    VerbCombinationExample("${verb.objKo} $form", "${verb.objNe} $neEnd", "${verb.objEn.replaceFirstChar { it.uppercase() }} $enEnd"),
                    VerbCombinationExample("${verb.timeKo} ${verb.objKo} $form", "${verb.timeNe} ${verb.objNe} $neEnd", "${verb.timeEn.replaceFirstChar { it.uppercase() }}, ${verb.objEn} $enEnd"),
                    VerbCombinationExample("정말 $form", "साँच्चै $neEnd", "It really $enEnd")
                )
            } else {
                listOf(
                    VerbCombinationExample("${verb.subjKo} $objKo$form", "${verb.subjNe} $objNe$neEnd", "${verb.subjEn} $enEnd"),
                    VerbCombinationExample("${verb.timeKo} $objKo$form", "${verb.timeNe} $objNe$neEnd", "${verb.timeEn.replaceFirstChar { it.uppercase() }}, I $enEnd"),
                    VerbCombinationExample("매일 $objKo$form", "हरेक दिन $objNe$neEnd", "I $enEnd every day")
                )
            }
        }

        // Strict sentence helper for grammar endings with punctuation
        fun ex(ko: String, ne: String, en: String) = VerbCombinationExample(ko, ne, en)

        return when (ruleIndex) {
            // 0. V/A + 아요/어요/해요
            0 -> {
                val form = "${ao.form}요"
                make(
                    form, verb.nePresPolite, if (isAdj) "to $shortBaseEn (polite)" else "I $shortBaseEn (polite)",
                    ao.steps + "$form (विनम्र '-요' जोडियो)",
                    ao.whyRuleNe + " अन्त्यमा विनम्र प्रत्यय '-요' जोडिन्छ।",
                    "'${verb.dictionary}' (${verb.nepaliMeaning}) को दैनिक विनम्र वर्तमान रूप '$form' हो। साथीभाइ बाहेक सबैसँग आरामले प्रयोग गर्न सकिन्छ।",
                    ao.isIrregularChange,
                    if (isAdj) listOf(
                        ex("${verb.objKo} $form.", "${verb.objNe} ${verb.nePresPolite}।", "${verb.objEn.replaceFirstChar { it.uppercase() }} ${verb.enThird}."),
                        ex("오늘 ${verb.objKo} 많이 $form.", "आज ${verb.objNe} धेरै ${verb.nePresPolite}।", "Today, ${verb.objEn} ${verb.enThird} a lot."),
                        ex("정말 $form?", "साँच्चै ${verb.nePresPolite}?", "Does it really $shortBaseEn?")
                    ) else listOf(
                        ex("${verb.subjKo} $objKo$form.", "${verb.subjNe} $objNe${verb.nePresPolite}।", "${verb.subjEn} $shortBaseEn$objTailEn."),
                        ex("매일 $objKo$form.", "हरेक दिन $objNe${verb.nePresPolite}।", "I $shortBaseEn$objTailEn every day."),
                        ex("지금 $objKo$form?", "अहिले $objNe${verb.nePresPolite}?", "Do you $shortBaseEn$objTailEn right now?")
                    )
                )
            }

            // 1. V/A + ㅂ니다/습니다
            1 -> {
                val r = HangulMorphology.attachFormalB(verb, isQuestion = false)
                make(
                    r.form, verb.nePresPolite, if (isAdj) "${verb.enThird} (formal)" else "I $shortBaseEn (formal)",
                    r.steps, r.whyRuleNe,
                    "औपचारिक प्रस्तुति, कार्यालय, वा ठूलाबडासँग सम्मानपूर्वक बोल्दा '${r.form}' प्रयोग गरिन्छ।",
                    r.isIrregularChange,
                    if (isAdj) listOf(
                        ex("${verb.objKo} ${r.form}.", "${verb.objNe} ${verb.nePresPolite}।", "${verb.objEn.replaceFirstChar { it.uppercase() }} ${verb.enThird}."),
                        ex("오늘은 ${verb.objKo} 정말 ${r.form}.", "आज ${verb.objNe} साँच्चै ${verb.nePresPolite}।", "Today ${verb.objEn} really ${verb.enThird}.")
                    ) else listOf(
                        ex("${verb.subjKo} $objKo${r.form}.", "${verb.subjNe} $objNe${verb.nePresPolite}।", "${verb.subjEn} $shortBaseEn$objTailEn."),
                        ex("매일 아침 $objKo${r.form}.", "हरेक बिहान $objNe${verb.nePresPolite}।", "I $shortBaseEn$objTailEn every morning.")
                    )
                )
            }

            // 2. V/A + ㅂ니까/습니까?
            2 -> {
                val r = HangulMorphology.attachFormalB(verb, isQuestion = true)
                make(
                    r.form, "${verb.nePresPolite}?", "Do you $shortBaseEn? (formal)",
                    r.steps, r.whyRuleNe,
                    "औपचारिक प्रश्न सोध्दा '${r.form}' प्रयोग हुन्छ। समाचार, अन्तर्वार्ता र कार्यस्थलमा अत्यधिक बोलिन्छ।",
                    r.isIrregularChange,
                    if (isAdj) listOf(
                        ex("${verb.objKo} ${r.form}", "${verb.objNe} ${verb.nePresPolite}?", "Is ${verb.objEn} ${shortBaseEn.removePrefix("be ")}?"),
                        ex("오늘도 ${verb.objKo} 많이 ${r.form}", "आज पनि ${verb.objNe} धेरै ${verb.nePresPolite}?", "Is ${verb.objEn} very ${shortBaseEn.removePrefix("be ")} today too?")
                    ) else listOf(
                        ex("지금 $objKo${r.form}", "अहिले $objNe${verb.nePresPolite}?", "Do you $shortBaseEn$objTailEn now?"),
                        ex("보통 $objKo${r.form}", "सामान्यतया $objNe${verb.nePresPolite}?", "Do you usually $shortBaseEn$objTailEn?")
                    )
                )
            }

            // 3. V/A + 아/어 (반말)
            3 -> make(
                ao.form, verb.nePresPolite, "$shortBaseEn (casual)",
                ao.steps, ao.whyRuleNe + " मिल्ने साथी वा साना भाइबहिनीसँग बोल्दा '-요' नराखी '${ao.form}' मात्र भनिन्छ।",
                "अनौपचारिक बोलचाल (반말) मा प्रयोग हुने सामान्य रूप '${ao.form}' हो। अपरिचित वा ठूला व्यक्तिसँग प्रयोग नगर्नुहोस्।",
                ao.isIrregularChange,
                if (isAdj) listOf(
                    ex("${verb.objKo} 너무 ${ao.form}.", "${verb.objNe} असाध्यै ${verb.nePresPolite}।", "${verb.objEn.replaceFirstChar { it.uppercase() }} really ${verb.enThird}."),
                    ex("오늘 좀 ${ao.form}?", "आज अलिकति ${verb.nePresPolite}?", "Is it a bit ${shortBaseEn.removePrefix("be ")} today?")
                ) else listOf(
                    ex("나 지금 $objKo${ao.form}.", "म अहिले $objNe${verb.nePresPolite}।", "I $shortBaseEn$objTailEn now."),
                    ex("너도 $objKo${ao.form}?", "तिमी पनि $objNe${verb.nePresPolite}?", "Do you also $shortBaseEn$objTailEn?")
                )
            )

            // 4. V/A + (느)ㄴ다/다 (해라체)
            4 -> make(
                plain.form, verb.nePresPlain, "$shortBaseEn (plain form)",
                plain.steps, plain.whyRuleNe,
                "किताब, डायरी, समाचार र अप्रत्यक्ष कथनमा प्रयोग हुने आधारभूत सादा रूप '${plain.form}' हो।",
                plain.isIrregularChange,
                if (isAdj) listOf(
                    ex("오늘 ${verb.objKo} ${plain.form}.", "आज ${verb.objNe} ${verb.nePresPlain}।", "Today ${verb.objEn} ${verb.enThird}."),
                    ex("생각보다 정말 ${plain.form}.", "सोचेभन्दा साँच्चै ${verb.nePresPlain}।", "It really ${verb.enThird} more than expected.")
                ) else listOf(
                    ex("나는 매일 $objKo${plain.form}.", "म हरेक दिन $objNe${verb.nePresPlain}।", "I $shortBaseEn$objTailEn every day."),
                    ex("친구가 $objKo${plain.form}.", "साथीले $objNe${verb.nePresPlain}।", "A friend ${verb.enThird}$objTailEn.")
                )
            )

            // 5. V/A + 았/었어요
            5 -> {
                val form = "${past.form}어요"
                make(
                    form, verb.nePast, verb.enPast,
                    past.steps + "$form (विनम्र '-어요' रूप)",
                    past.whyRuleNe,
                    "भइसकेको वा सकिएको काम बताउन '${form}' प्रयोग गरिन्छ। यो विनम्र भूतकालको सबैभन्दा प्रयोग हुने रूप हो।",
                    past.isIrregularChange,
                    if (isAdj) listOf(
                        ex("어제 ${verb.objKo} $form.", "हिजो ${verb.objNe} ${verb.nePast}।", "Yesterday, ${verb.objEn} ${verb.enPast}."),
                        ex("아침에는 조금 $form.", "बिहान अलिकति ${verb.nePast}।", "In the morning it ${verb.enPast} a little.")
                    ) else listOf(
                        ex("어제 $objKo$form.", "हिजो $objNe${verb.nePast}।", "I ${verb.enPast}$objTailEn yesterday."),
                        ex("아까 $objKo$form.", "केही बेर अघि $objNe${verb.nePast}।", "I ${verb.enPast}$objTailEn a little while ago.")
                    )
                )
            }

            // 6. V/A + 았/었습니다
            6 -> {
                val form = "${past.form}습니다"
                make(
                    form, verb.nePast, "${verb.enPast} (formal)",
                    past.steps + "$form (औपचारिक '-습니다' रूप)",
                    past.whyRuleNe + " अन्त्यमा औपचारिक प्रत्यय '-습니다' जोडिन्छ।",
                    "कार्यालय, रिपोर्ट वा ठूलाबडासँग भूतकालको कुरा सम्मानपूर्वक बताउँदा '${form}' प्रयोग गरिन्छ।",
                    past.isIrregularChange,
                    if (isAdj) listOf(
                        ex("어제는 ${verb.objKo} $form.", "हिजो ${verb.objNe} ${verb.nePast}।", "Yesterday ${verb.objEn} ${verb.enPast}."),
                        ex("지난주에 정말 $form.", "गत हप्ता साँच्चै ${verb.nePast}।", "Last week it really ${verb.enPast}.")
                    ) else listOf(
                        ex("어제 $objKo$form.", "हिजो $objNe${verb.nePast}।", "I ${verb.enPast}$objTailEn yesterday."),
                        ex("방금 $objKo$form.", "भर्खरै $objNe${verb.nePast}।", "I just ${verb.enPast}$objTailEn.")
                    )
                )
            }

            // 7. V/A + 았/었어 / 았/었다
            7 -> {
                val form = "${past.form}어"
                make(
                    form, verb.nePast, "${verb.enPast} (casual)",
                    past.steps + "$form (अनौपचारिक 반말 रूप)",
                    past.whyRuleNe,
                    "साथी वा सानासँग भूतकालको कुरा अनौपचारिक रूपमा गर्दा '${form}' भनिन्छ। डायरी वा लेखमा '${past.form}다' प्रयोग हुन्छ।",
                    past.isIrregularChange,
                    if (isAdj) listOf(
                        ex("어제 ${verb.objKo} 진짜 $form.", "हिजो ${verb.objNe} साँच्चै ${verb.nePast}।", "Yesterday ${verb.objEn} really ${verb.enPast}."),
                        ex("아침엔 좀 $form.", "बिहान अलिकति ${verb.nePast}।", "This morning it ${verb.enPast} a bit.")
                    ) else listOf(
                        ex("나 어제 $objKo$form.", "मैले हिजो $objNe${verb.nePast}।", "I ${verb.enPast}$objTailEn yesterday."),
                        ex("아까 이미 $form.", "केही बेर अघि नै ${verb.nePast}।", "I already ${verb.enPast} earlier.")
                    )
                )
            }

            // 8. V/A + (으)ㄹ 거예요
            8 -> {
                val form = "${futL.form} 거예요"
                make(
                    form, verb.neFuture, if (isAdj) "will $shortBaseEn" else "I will $shortBaseEn",
                    futL.steps + "$form (भविष्य प्रत्यय '거예요' जोडियो)",
                    futL.whyRuleNe,
                    "भविष्यको योजना (क्रिया) वा अनुमान (विशेषण/क्रिया) बताउँदा '$form' प्रयोग गरिन्छ।",
                    futL.isIrregularChange,
                    if (isAdj) listOf(
                        ex("내일 ${verb.objKo} $form.", "भोलि ${verb.objNe} ${verb.neFuture}।", "Tomorrow ${verb.objEn} will $shortBaseEn."),
                        ex("밤에는 더 $form.", "राति अझ ${verb.neFuture}।", "It will $shortBaseEn more at night.")
                    ) else listOf(
                        ex("내일 $objKo$form.", "भोलि $objNe${verb.neFuture}।", "I will $shortBaseEn$objTailEn tomorrow."),
                        ex("주말에 $objKo$form.", "सप्ताहान्तमा $objNe${verb.neFuture}।", "I am going to $shortBaseEn$objTailEn on the weekend.")
                    )
                )
            }

            // 9. V + (으)ㄹ게요 (action verbs only)
            9 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${futL.form}게요"
                make(
                    form, verb.neFuture, "I'll $shortBaseEn (promise)",
                    futL.steps + "$form (वाचा/निर्णय '-게요')",
                    futL.whyRuleNe + " सुन्ने मान्छेलाई वाचा वा तुरुन्त निर्णय सुनाउन '-(으)ㄹ게요' लाग्छ।",
                    "सुन्ने व्यक्तिको प्रतिक्रिया विचार गरेर म नै '$form' गर्नेछु भनी वाचा गर्दा यो रूप बोलिन्छ। कर्ता सधैं 'म (저)' हुन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("제가 $objKo$form.", "म $objNe${verb.neFuture}।", "I'll $shortBaseEn$objTailEn."),
                        ex("지금 바로 $objKo$form.", "अहिले तुरुन्तै $objNe${verb.neFuture}।", "I'll $shortBaseEn$objTailEn right now.")
                    )
                )
            }

            // 10. V/A + 겠다
            10 -> {
                val form = "${stem}겠어요"
                make(
                    form, verb.neFuture, if (isAdj) "must $shortBaseEn (guess)" else "will $shortBaseEn (intention/guess)",
                    listOf("${verb.dictionary} → $stem", "$stem + 겠어요 = $form (अनियमित हुँदैन!)"),
                    "'-겠-' व्यञ्जन 'ㄱ' बाट सुरु हुने भएकाले कुनै पनि अनियमित परिवर्तन हुँदैन, सिधै धातुमा जोडिन्छ।",
                    "बलियो इच्छा, विनम्र औपचारिकता, वा अहिलेको स्थिति देखेर अनुमान गर्दा '$form' प्रयोग हुन्छ।",
                    false,
                    if (isAdj) listOf(
                        ex("${verb.objKo} 많이 $form.", "${verb.objNe} धेरै ${verb.neFuture}।", "${verb.objEn.replaceFirstChar { it.uppercase() }} must $shortBaseEn a lot."),
                        ex("밖이 정말 $form.", "बाहिर साँच्चै ${verb.neFuture}।", "It must $shortBaseEn outside.")
                    ) else listOf(
                        ex("열심히 $objKo$form.", "मेहनतले $objNe${verb.neFuture}।", "I will $shortBaseEn$objTailEn hard."),
                        ex("지금 $objKo$form.", "अहिले $objNe${verb.neFuture}।", "I'll $shortBaseEn$objTailEn now.")
                    )
                )
            }

            // 11. V/A + (으)ㄹ 것입니다
            11 -> {
                val form = "${futL.form} 것입니다"
                make(
                    form, verb.neFuture, "will $shortBaseEn (formal)",
                    futL.steps + "$form (औपचारिक भविष्य)",
                    futL.whyRuleNe,
                    "'-(으)ㄹ 거예요' को औपचारिक/लिखित रूप '$form' हो। भाषण, रिपोर्ट र सूचनाहरूमा प्रयोग हुन्छ।",
                    futL.isIrregularChange,
                    if (isAdj) listOf(
                        ex("내일은 ${verb.objKo} $form.", "भोलि ${verb.objNe} ${verb.neFuture}।", "Tomorrow ${verb.objEn} will $shortBaseEn.")
                    ) else listOf(
                        ex("내일 $objKo$form.", "भोलि $objNe${verb.neFuture}।", "I will $shortBaseEn$objTailEn tomorrow."),
                        ex("앞으로 $objKo$form.", "अबदेखि $objNe${verb.neFuture}।", "From now on, I will $shortBaseEn$objTailEn.")
                    )
                )
            }

            // 12. V + 고 있다
            12 -> {
                if (isAdj) return null
                val form = "${stem}고 있어요"
                make(
                    form, "${verb.neGerund} छु", "am ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 고 있어요 = $form (अनियमित हुँदैन)"),
                    "'-고' व्यञ्जनबाट सुरु भएकाले धातु कहिल्यै बदलिँदैन; अहिले भइरहेको काम जनाउन '-고 있다' जोडिन्छ।",
                    "बोल्ने बेला नै चलिरहेको काम (वर्तमान अपूर्ण) बताउन '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex("지금 $objKo$form.", "अहिले $objNe${verb.neGerund} छु।", "I am ${verb.enIng}$objTailEn right now."),
                        ex("친구가 $objKo$form.", "साथी $objNe${verb.neGerund} छ।", "My friend is ${verb.enIng}$objTailEn.")
                    )
                )
            }

            // 13. V + 는 중이다
            13 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${modPres.form} 중이에요"
                make(
                    form, "${verb.neGerund} बीचमा छु", "in the middle of ${verb.enIng}",
                    modPres.steps + "$form ('중이에요' जोडियो)",
                    modPres.whyRuleNe + " काम चलिरहेको बीचको अवस्था जनाउन '중이다' राखिन्छ।",
                    "कुनै कामको बीचमा व्यस्त भएको स्पष्ट बताउन '$form' प्रयोग हुन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex("지금 $objKo$form.", "अहिले म $objNe${verb.neGerund} बीचमा छु।", "I'm in the middle of ${verb.enIng}$objTailEn."),
                        ex("죄송해요, $form.", "माफ गर्नुहोस्, म ${verb.neGerund} बीचमा छु।", "Sorry, I'm in the middle of ${verb.enIng}.")
                    )
                )
            }

            // 14. V + 아/어 있다 (only genuine state-resulting verbs!)
            14 -> {
                if (!verb.allowsPassiveState) return null
                val base = verb.passiveStateOverrideKo ?: "${ao.form} 있"
                val form = "${base}어요"
                val stateNote = if (verb.passiveStateOverrideKo != null) {
                    "'${verb.dictionary}' को कर्मवाच्य रूप (${verb.passiveKo}) सँग '-어 있다' मिलेर परिणामी अवस्था '$form' बन्छ।"
                } else {
                    ao.whyRuleNe + " काम सकिएर त्यही अवस्था कायम रहँदा '-아/어 있다' लाग्छ।"
                }
                make(
                    form, "${verb.neModPast} अवस्थामा छ", "is in the state of having ${verb.enPastPart}",
                    listOf("${verb.dictionary} → $base", "$form (कायम अवस्था)"),
                    stateNote,
                    "कुनै काम पूरा भएर अहिले पनि त्यही अवस्था रहिरहेको बेला '$form' प्रयोग गरिन्छ।",
                    ao.isIrregularChange || verb.passiveStateOverrideKo != null,
                    listOf(
                        ex("${verb.objKo} $form.", "${verb.objNe} ${verb.neModPast} अवस्थामा छ।", "It is ${verb.enPastPart} (${verb.objEn})."),
                        ex("계속 $form.", "लगातार ${verb.neModPast} अवस्थामा छ।", "It stays ${verb.enPastPart}.")
                    )
                )
            }

            // 15. V/A + (으)세요
            15 -> {
                if (!verb.allowsImperative) return null
                val hStem = HangulMorphology.attachHonorificStem(verb)
                val form = if (verb.honorificOverrideStem != null && verb.id != "ask") {
                    "${hStem.form.dropLast(1)}세요"
                } else {
                    HangulMorphology.attachEu(verb, "세요", "으세요", dropRieul = true, "विनम्र अनुरोध वा आदर जनाउन प्रयोग हुन्छ।").form
                }
                val steps = if (verb.honorificOverrideStem != null && verb.id != "ask") {
                    hStem.steps + "परिणाम: $form"
                } else {
                    HangulMorphology.attachEu(verb, "세요", "으세요", dropRieul = true, "विनम्र अनुरोध").steps
                }
                make(
                    form, verb.neImpPolite, "please $shortBaseEn",
                    steps, hStem.whyRuleNe,
                    "अरूलाई विनम्र अनुरोध गर्दा वा ठूलाबडाको सम्मानजनक क्रिया बनाउँदा '$form' प्रयोग गरिन्छ।",
                    hStem.isIrregularChange,
                    listOf(
                        ex("여기 $objKo$form.", "यहाँ $objNe${verb.neImpPolite}।", "Please $shortBaseEn$objTailEn here."),
                        ex("천천히 $form.", "बिस्तारै ${verb.neImpPolite}।", "Please $shortBaseEn slowly.")
                    )
                )
            }

            // 16. V/A + (으)시
            16 -> {
                val h = HangulMorphology.attachHonorificStem(verb)
                val form = "${h.form}다"
                val polite = if (h.form.endsWith("시")) "${h.form.dropLast(1)}세요" else "${h.form}어요"
                make(
                    form, "${verb.neBase} (आदरार्थी)", "$shortBaseEn (honorific)",
                    h.steps + "शब्दकोश रूप: $form / विनम्र: $polite",
                    h.whyRuleNe,
                    "आमाबुबा, शिक्षक, प्रबन्धक वा ठूला व्यक्तिको बारेमा बोल्दा सम्मान देखाउन '${h.form}' थपिन्छ।",
                    h.isIrregularChange,
                    if (isAdj) listOf(
                        ex("선생님께서는 ${verb.objKo} $polite.", "शिक्षकज्यूलाई ${verb.objNe} ${verb.nePresPolite} (आदरार्थी)।", "The teacher feels $shortBaseEn."),
                        ex("할머니께서는 요즘 $polite.", "हजुरआमा आजभोलि (आदरार्थी) हुनुहुन्छ।", "Grandmother is $shortBaseEn these days.")
                    ) else listOf(
                        ex("선생님께서 $objKo$polite.", "शिक्षकज्यूले $objNe${verb.nePresPlain} (आदरार्थी)।", "The teacher ${verb.enThird}$objTailEn."),
                        ex("부모님께서 $objKo${h.form.dropLast(1)}셨어요.", "आमाबुबाले $objNe${verb.nePastPlain} (आदरार्थी)।", "My parents ${verb.enPast}$objTailEn.")
                    )
                )
            }

            // 17. V + 아/어 주세요
            17 -> {
                if (isAdj || !verb.allowsBenefactive) return null
                val form = "${ao.form} 주세요"
                make(
                    form, "${verb.neImpBare}इदिनुहोस्", "please $shortBaseEn for me",
                    ao.steps + "$form ('주세요' जोडियो)",
                    ao.whyRuleNe + " मेरो लागि गरिदिनुहोस् भन्न '주세요' राखिन्छ।",
                    "कुनै काम आफूलाई सहयोग हुने गरी विनम्र रूपमा गरिदिन अनुरोध गर्दा '$form' भनिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("$objKo$form.", "$objNe${verb.neImpBare}इदिनुहोस्।", "Please $shortBaseEn$objTailEn for me."),
                        ex("잠깐만 $form.", "एकछिन ${verb.neImpBare}इदिनुहोस्।", "Please $shortBaseEn for a moment.")
                    )
                )
            }

            // 18. V + 아/어 주다 / 드리다
            18 -> {
                if (isAdj || !verb.allowsBenefactive) return null
                val form = "${ao.form} 주다"
                make(
                    form, "अरूको लागि ${verb.neBase} दिनु", "to $shortBaseEn for someone",
                    ao.steps + "$form ('주다' = सहकर्मी/सानालाई, '드리다' = ठूलालाई)",
                    ao.whyRuleNe + " काम अरूको हितमा गरिएको जनाउन '주다/드리다' जोडिन्छ।",
                    "सामान्यतया अरूको लागि काम गरिदिँदा '$form' र ठूला व्यक्तिलाई गरिदिँदा '${ao.form} 드리다' प्रयोग हुन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("친구가 $objKo${ao.form} 줬어요.", "साथीले मेरो लागि $objNe${verb.nePastPlain}।", "My friend ${verb.enPast}$objTailEn for me."),
                        ex("제가 $objKo${ao.form} 드릴게요.", "म तपाईंको लागि $objNe${verb.neFuture}।", "I will $shortBaseEn$objTailEn for you.")
                    )
                )
            }

            // 19. V/A + (으)ㄹ까요?
            19 -> {
                val form = "${futL.form}까요?"
                val ne = if (isAdj) "${verb.neFutureStem} होला?" else "${verb.neSuggest} कि?"
                val en = if (isAdj) "I wonder if it will $shortBaseEn?" else "shall we $shortBaseEn?"
                make(
                    form, ne, en,
                    futL.steps + "$form (प्रस्ताव/अनुमान प्रश्न)",
                    futL.whyRuleNe,
                    if (isAdj) "अनुमान वा मनको जिज्ञासा सोध्दा '$form' प्रयोग हुन्छ।" else "सँगै काम गरौं कि भनी प्रस्ताव राख्न वा राय सोध्न '$form' भनिन्छ।",
                    futL.isIrregularChange,
                    if (isAdj) listOf(
                        ex("내일 ${verb.objKo} $form", "भोलि ${verb.objNe} $ne", en),
                        ex("밖이 $form", "बाहिर ${verb.neFutureStem} होला?", "I wonder if it's $shortBaseEn outside?")
                    ) else listOf(
                        ex("같이 $objKo$form", "सँगै $objNe$ne", "Shall we $shortBaseEn$objTailEn together?"),
                        ex("지금 $form", "अहिले $ne", "Shall we $shortBaseEn now?")
                    )
                )
            }

            // 20. V + (으)ㅂ시다
            20 -> {
                if (isAdj || !verb.allowsImperative) return null
                val r = HangulMorphology.attachBsida(verb)
                make(
                    r.form, "${verb.neSuggest} (औपचारिक)", "let's $shortBaseEn (formal)",
                    r.steps, r.whyRuleNe,
                    "सहकर्मी वा समूहलाई सँगै कुनै काम गर्न औपचारिक सुझाव दिँदा '${r.form}' प्रयोग गरिन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex("함께 $objKo${r.form}.", "सँगै $objNe${verb.neSuggest}।", "Let's $shortBaseEn$objTailEn together."),
                        ex("지금부터 ${r.form}.", "अहिलेदेखि ${verb.neSuggest}।", "Let's $shortBaseEn from now.")
                    )
                )
            }

            // 21. V + 지 말다
            21 -> {
                if (isAdj || !verb.allowsImperative) return null
                val form = "${stem}지 마세요"
                make(
                    form, "न${verb.neImpPolite}", "please do not $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 지 마세요 = $form (अनियमित हुँदैन)"),
                    "'-지' व्यञ्जन 'ㅈ' बाट सुरु हुने भएकाले धातु बदलिँदैन; निषेध गर्न '지 말다' → '지 마세요' प्रयोग हुन्छ।",
                    "कसैलाई कुनै काम नगर्न विनम्र मनाही गर्दा '$form' भनिन्छ।",
                    false,
                    listOf(
                        ex("여기서는 $objKo$form.", "यहाँ ${objNe}न${verb.neImpPolite}।", "Please don't $shortBaseEn$objTailEn here."),
                        ex("오늘은 $form.", "आज न${verb.neImpPolite}।", "Please don't $shortBaseEn today.")
                    )
                )
            }

            // 22. V + 는 게 어때요?
            22 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${modPres.form} 게 어때요?"
                make(
                    form, "${verb.neFutureStem} कस्तो होला?", "how about ${verb.enIng}?",
                    modPres.steps + "$form ('게 어때요?' = कस्तो होला?)",
                    modPres.whyRuleNe,
                    "सुन्ने व्यक्तिलाई नरम सुझाव वा विकल्प दिँदा '$form' प्रयोग गरिन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex("$objKo$form", "$objNe${verb.neFutureStem} कस्तो होला?", "How about ${verb.enIng}$objTailEn?"),
                        ex("오늘은 조금 $form", "आज अलिकति ${verb.neFutureStem} कस्तो होला?", "How about ${verb.enIng} a little today?")
                    )
                )
            }

            // 23. V/A + (으)ㄴ/는 것이 좋다
            23 -> {
                val form = "${modPres.form} 것이 좋아요"
                make(
                    form, "${verb.neBase} राम्रो हुन्छ", "it is good to $shortBaseEn",
                    modPres.steps + "$form (सल्लाह रूप)",
                    modPres.whyRuleNe,
                    "स्वास्थ्य, नियम वा राम्रो बानीको लागि सल्लाह दिँदा '$form' भनिन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex("$objKo$form.", "$objNe${verb.neBase} राम्रो हुन्छ।", "It is good to $shortBaseEn$objTailEn."),
                        ex("꾸준히 $form.", "नियमित ${verb.neBase} राम्रो हुन्छ।", "It is good to $shortBaseEn consistently.")
                    )
                )
            }

            // 24. V + 도록 하다
            24 -> {
                if (isAdj || !verb.allowsImperative) return null
                val form = "${stem}도록 하세요"
                make(
                    form, "${verb.neFutureStem} गरी गर्नुहोस्", "make sure to $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 도록 하세요 = $form"),
                    "'-도록' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "कुनै काम पक्का पूरा गर्न निर्देशन वा आफैंलाई प्रतिबद्धता जनाउँदा '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("내일까지 $objKo$form.", "भोलिसम्म $objNe${verb.neFutureStem} गरी गर्नुहोस्।", "Make sure to $shortBaseEn$objTailEn by tomorrow."),
                        ex("앞으로 ${stem}도록 할게요.", "अबदेखि ${verb.neFutureStem} गरी गर्नेछु।", "I'll make sure to $shortBaseEn from now on.")
                    )
                )
            }

            // 25. V/A + (으)ㄹ 수 있다
            25 -> {
                if (isAdj) return null
                val form = "${futL.form} 수 있어요"
                make(
                    form, "${verb.neBase} सक्छु", "can $shortBaseEn",
                    futL.steps + "$form ('수 있다' = क्षमता/सम्भावना)",
                    futL.whyRuleNe,
                    "कुनै काम गर्ने क्षमता वा परिस्थितिगत सम्भावना छ भन्न '$form' भनिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("저는 $objKo$form.", "म $objNe${verb.neBase} सक्छु।", "I can $shortBaseEn$objTailEn."),
                        ex("여기서 $form.", "यहाँ ${verb.neBase} सकिन्छ।", "You can $shortBaseEn here.")
                    )
                )
            }

            // 26. V/A + (으)ㄹ 수 없다
            26 -> {
                if (isAdj) return null
                val form = "${futL.form} 수 없어요"
                make(
                    form, "${verb.neBase} सक्दिनँ", "cannot $shortBaseEn",
                    futL.steps + "$form ('수 없다' = असम्भव)",
                    futL.whyRuleNe,
                    "कुनै काम गर्न नसक्ने अवस्था वा असम्भव परिस्थिति जनाउन '$form' प्रयोग हुन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("오늘은 $objKo$form.", "आज म $objNe${verb.neBase} सक्दिनँ।", "I can't $shortBaseEn$objTailEn today."),
                        ex("지금은 $form.", "अहिले ${verb.neBase} सकिँदैन।", "I cannot $shortBaseEn right now.")
                    )
                )
            }

            // 27. V/A + (으)ㄹ 수밖에 없다
            27 -> {
                val form = "${futL.form} 수밖에 없어요"
                make(
                    form, "${verb.neBase} बाध्य छु / अर्को उपाय छैन", "have no choice but to $shortBaseEn",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "अर्को कुनै विकल्प नै नभएकाले यसो गर्नैपर्छ/हुनैपर्छ भन्ने अर्थमा '$form' बोलिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("상황이 그래서 $form.", "स्थिति त्यस्तो भएकाले ${verb.neBase} अर्को उपाय छैन।", "Given the situation, I have no choice but to $shortBaseEn."),
                        ex("어쩔 수 없이 $objKo$form.", "उपाय नभएर $objNe${verb.neBase} बाध्य छु।", "I can't help but $shortBaseEn$objTailEn.")
                    )
                )
            }

            // 28. V/A + 아/어도 되다
            28 -> {
                val form = "${ao.form}도 돼요"
                make(
                    form, "${verb.neCond} पनि हुन्छ", "it's okay to $shortBaseEn",
                    ao.steps + "$form ('도 되다' = अनुमति)",
                    ao.whyRuleNe,
                    "अनुमति माग्न वा कुनै काम गर्दा फरक पर्दैन भन्न '$form' प्रयोग गरिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("여기 $objKo$form?", "यहाँ $objNe${verb.neCond} पनि हुन्छ?", "May I $shortBaseEn$objTailEn here?"),
                        ex("네, $form.", "हजुर, ${verb.neCond} पनि हुन्छ।", "Yes, it's okay to $shortBaseEn.")
                    )
                )
            }

            // 29. V/A + (으)면 되다
            29 -> {
                val r = HangulMorphology.attachEu(verb, "면 돼요", "으면 돼요", dropRieul = false, "पर्याप्त शर्त")
                make(
                    r.form, "${verb.neCond} पुग्छ / हुन्छ", "all you need to do is $shortBaseEn",
                    r.steps, r.whyRuleNe,
                    "त्यति मात्र गरे पुग्छ वा पर्याप्त हुन्छ भन्न '${r.form}' प्रयोग गरिन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex("$objKo${r.form}.", "$objNe${verb.neCond} हुन्छ।", "It's enough to $shortBaseEn$objTailEn."),
                        ex("간단하게 ${r.form}.", "सजिलै ${verb.neCond} पुग्छ।", "You just need to $shortBaseEn simply.")
                    )
                )
            }

            // 30. V/A + (으)면 안 되다
            30 -> {
                val r = HangulMorphology.attachEu(verb, "면 안 돼요", "으면 안 돼요", dropRieul = false, "निषेध")
                make(
                    r.form, "${verb.neCond} हुँदैन", "must not $shortBaseEn",
                    r.steps, r.whyRuleNe,
                    "नियम वा सुरक्षाका कारण कुनै काम गर्नै हुँदैन भन्न '${r.form}' भनिन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex("여기서는 $objKo${r.form}.", "यहाँ $objNe${verb.neCond} हुँदैन।", "You must not $shortBaseEn$objTailEn here."),
                        ex("지금 ${r.form}.", "अहिले ${verb.neCond} हुँदैन।", "It must not $shortBaseEn right now.")
                    )
                )
            }

            // 31. V/A + 아/어야 하다
            31 -> {
                val form = "${ao.form}야 해요"
                make(
                    form, "${verb.neBase}ै पर्छ", "must / have to $shortBaseEn",
                    ao.steps + "$form ('야 하다' = दायित्व)",
                    ao.whyRuleNe,
                    "अनिवार्य कर्तव्य वा आवश्यकता बताउँदा '$form' प्रयोग गरिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("오늘 $objKo$form.", "आज $objNe${verb.neBase}ै पर्छ।", "I have to $shortBaseEn$objTailEn today."),
                        ex("꼭 $form.", "पक्कै ${verb.neBase}ै पर्छ।", "You really must $shortBaseEn.")
                    )
                )
            }

            // 32. V/A + 지 않다
            32 -> {
                val form = "${stem}지 않아요"
                make(
                    form, "${verb.neNegStem} / होइन", "do not $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 지 않아요 = $form (अनियमित हुँदैन)"),
                    "'-지' व्यञ्जनबाट सुरु हुने भएकाले धातु कहिल्यै बदलिँदैन; यो लामो नकारात्मक रूप हो।",
                    "आफ्नो इच्छा वा सामान्य तथ्य नकार्न '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form." else "오늘은 $objKo$form.", if (isAdj) "${verb.objNe} ${verb.neNegStem}।" else "आज म $objNe${verb.neNegStem}।", if (isAdj) "${verb.objEn.replaceFirstChar { it.uppercase() }} doesn't $shortBaseEn." else "I don't $shortBaseEn$objTailEn today."),
                        ex("전혀 $form.", "बिल्कुलै ${verb.neNegStem}।", "Not at all.")
                    )
                )
            }

            // 33. V + 지 못하다
            33 -> {
                if (isAdj) return null
                val form = "${stem}지 못해요"
                make(
                    form, "${verb.neBase} सक्दिनँ / सकिनँ", "unable to $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 지 못해요 = $form"),
                    "'-지' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "चाहँदा चाहँदै पनि परिस्थिति वा क्षमताको कमीले गर्न नसक्दा '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("바빠서 $objKo$form.", "व्यस्त भएकाले $objNe${verb.neBase} सक्दिनँ।", "I'm busy, so I can't $shortBaseEn$objTailEn."),
                        ex("아직 $form.", "अझै ${verb.neBase} सकिनँ।", "I haven't been able to $shortBaseEn yet.")
                    )
                )
            }

            // 34. 안 / 못 + V (짧은 부정)
            34 -> {
                val form = HangulMorphology.attachShortNegPolite(verb, "안")
                val sepNote = if (verb.separablePrefix != null) {
                    "'${verb.separablePrefix} + 하다' संयुक्त क्रिया भएकाले '안' सधैं '해요' को ठीक अगाडि बस्छ ('$form', '안 공부해요' हुँदैन)।"
                } else {
                    "सामान्य छोटो नकारात्मकमा '안' क्रिया/विशेषणको ठीक अगाडि बस्छ। असमर्थता जनाउन '못' राखिन्छ।"
                }
                make(
                    form, "${verb.neNegStem}", "don't $shortBaseEn (short negation)",
                    listOf("${verb.dictionary} → ${ao.form}요", "अगाडि '안' राख्ने: $form"),
                    sepNote,
                    "दैनिक बोलचालमा सबैभन्दा धेरै प्रयोग हुने छोटो नकारात्मक रूप '$form' हो।",
                    ao.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "오늘은 $form." else "저는 $objKo$form.", if (isAdj) "आज ${verb.neNegStem}।" else "म $objNe${verb.neNegStem}।", if (isAdj) "Today it doesn't $shortBaseEn." else "I don't $shortBaseEn$objTailEn."),
                        ex("보통은 $form.", "सामान्यतया ${verb.neNegStem}।", "Usually I don't $shortBaseEn.")
                    )
                )
            }

            // 35. V/A + (으)ㄹ 줄 알다
            35 -> {
                if (isAdj) return null
                val form = "${futL.form} 줄 알아요"
                make(
                    form, "${verb.neBase} जान्दछु", "know how to $shortBaseEn",
                    futL.steps + "$form ('줄 알다' = सीप थाहा हुनु)",
                    futL.whyRuleNe,
                    "कुनै काम गर्ने तरिका वा सीप मलाई आउँछ भन्न '$form' भनिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("저는 $objKo$form.", "मलाई $objNe${verb.neBase} आउँछ।", "I know how to $shortBaseEn$objTailEn."),
                        ex("혼자서도 $form.", "एक्लै पनि ${verb.neBase} जान्दछु।", "I know how to $shortBaseEn by myself.")
                    )
                )
            }

            // 36. V/A + (으)ㄹ 줄 모르다
            36 -> {
                if (isAdj) return null
                val form = "${futL.form} 줄 몰라요"
                make(
                    form, "${verb.neBase} जान्दिनँ", "don't know how to $shortBaseEn",
                    futL.steps + "$form ('줄 몰라요' = सीप नआउनु)",
                    futL.whyRuleNe,
                    "कुनै काम गर्ने तरिका थाहा नहुँदा वा नसिकेको बेला '$form' प्रयोग हुन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("아직 $objKo$form.", "अझै $objNe${verb.neBase} जान्दिनँ।", "I don't know how to $shortBaseEn$objTailEn yet."),
                        ex("저는 잘 $form.", "मलाई राम्ररी ${verb.neBase} आउँदैन।", "I don't really know how to $shortBaseEn.")
                    )
                )
            }

            // 37. V/A + 아/어야겠다
            37 -> {
                val form = "${ao.form}야겠어요"
                make(
                    form, "${verb.neBase}ुपर्ला", "should / need to $shortBaseEn",
                    ao.steps + "$form (व्यक्तिगत निर्णय '-야겠다')",
                    ao.whyRuleNe,
                    "आफ्नै मनमा 'अब यसो गर्नुपर्ला' भनी आवश्यकता महसुस गर्दा '$form' भनिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("이제 $objKo$form.", "अब $objNe${verb.neBase}ुपर्ला।", "I should $shortBaseEn$objTailEn now."),
                        ex("오늘 안에 $form.", "आजै ${verb.neBase}ुपर्ला।", "I'd better $shortBaseEn today.")
                    )
                )
            }

            // 38. V + 기(가) 쉽다/어렵다
            38 -> {
                if (isAdj) return null
                val form = "${stem}기 쉬워요"
                make(
                    form, "${verb.neBase} सजिलो छ", "easy to $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 기 쉬워요 = $form (गाह्रो भन्न '${stem}기 어려워요')"),
                    "'-기' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "कुनै काम गर्न सजिलो ('${stem}기 쉬워요') वा गाह्रो ('${stem}기 어려워요') छ भन्न यो संरचना प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("$objKo$form.", "$objNe${verb.neBase} सजिलो छ।", "It is easy to $shortBaseEn$objTailEn."),
                        ex("처음에는 ${stem}기 어려워요.", "सुरुमा ${verb.neBase} गाह्रो हुन्छ।", "At first, it's hard to $shortBaseEn.")
                    )
                )
            }

            // 39. V/A + 아/어야지요 / 아/어야죠
            39 -> {
                val form = "${ao.form}야죠"
                make(
                    form, "${verb.neBase}ै पर्छ नि", "of course one should $shortBaseEn",
                    ao.steps + "$form (स्वाभाविक दायित्व)",
                    ao.whyRuleNe,
                    "स्वाभाविक रूपमा पक्कै गर्नैपर्छ/हुनैपर्छ भनी सहमति खोज्दा '$form' बोलिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("당연히 $objKo$form.", "पक्कै पनि $objNe${verb.neBase}ै पर्छ नि।", "Of course you should $shortBaseEn$objTailEn."),
                        ex("건강을 위해 $form.", "स्वास्थ्यको लागि ${verb.neBase}ै पर्छ नि।", "For your health, you really should $shortBaseEn.")
                    )
                )
            }

            // 40. V/A + 게 하다
            40 -> {
                val form = "${stem}게 하다"
                make(
                    form, "${verb.neBase} लगाउनु / दिनु", "to make/let someone $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 게 하다 = $form"),
                    "'-게' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "अरू कसैलाई त्यो काम गर्न लगाउनु वा अनुमति दिनु (प्रेरणार्थक) जनाउन '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("선생님이 $objKo${stem}게 했어요.", "शिक्षकले $objNe${verb.neBase} लगाउनुभयो।", "The teacher made us $shortBaseEn$objTailEn."),
                        ex("편하게 ${stem}게 해 주세요.", "आरामसँग ${verb.neBase} दिनुहोस्।", "Please let me $shortBaseEn comfortably.")
                    )
                )
            }

            // 41. V/A + 이/히/리/기/우/추 (사동사) — verified lexical causatives only!
            41 -> {
                val cKo = verb.causativeKo ?: return null
                val cNe = verb.causativeNe ?: return null
                val cEn = verb.causativeEn ?: return null
                make(
                    cKo, cNe, cEn,
                    listOf("${verb.dictionary} (मूल क्रिया)", "निश्चित प्रेरणार्थक क्रिया (사동사): $cKo"),
                    "यो शब्दकोशमा स्थिर भएको प्रेरणार्थक (causative) रूप हो; सबै क्रियामा यो प्रत्यय एउटै हुँदैन।",
                    "अरूलाई '${verb.nepaliMeaning}' काम गराउनु वा पार्नु भन्ने अर्थमा '$cKo' ($cNe) प्रयोग गरिन्छ।",
                    true,
                    listOf(
                        ex("가족을 위해 $cKo.", "परिवारको लागि $cNe।", "I try $cEn for my family."),
                        ex("친구를 $cKo 싶어요.", "साथीलाई $cNe मन छ।", "I want $cEn my friend.")
                    )
                )
            }

            // 42. V + 고 싶다
            42 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${stem}고 싶어요"
                make(
                    form, "${verb.neBase} मन छ", "want to $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 고 싶어요 = $form (अनियमित हुँदैन)"),
                    "'-고' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन; सबै क्रियामा सिधै जोडिन्छ।",
                    "आफ्नो इच्छा वा मनको चाहना बताउँदा '$form' प्रयोग हुन्छ (तेस्रो पुरुषको लागि '${stem}고 싶어해요')।",
                    false,
                    listOf(
                        ex("오늘 $objKo$form.", "आज $objNe${verb.neBase} मन छ।", "I want to $shortBaseEn$objTailEn today."),
                        ex("정말 $form.", "साँच्चै ${verb.neBase} मन छ।", "I really want to $shortBaseEn.")
                    )
                )
            }

            // 43. V + (으)ㄹ래요
            43 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${futL.form}래요"
                make(
                    form, "${verb.neBase} चाहनुहुन्छ? / ${verb.neFuture}", "would you like to $shortBaseEn?",
                    futL.steps + "$form (इच्छा सोध्ने/बताउने)",
                    futL.whyRuleNe,
                    "साथी वा नजिकको मान्छेसँग 'गर्ने हो?' भनी इच्छा सोध्न वा 'म गर्नेछु' भन्न '$form' प्रयोग गरिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("같이 $objKo$form?", "सँगै $objNe${verb.neBase} चाहनुहुन्छ?", "Do you want to $shortBaseEn$objTailEn together?"),
                        ex("저는 지금 $form.", "म अहिले ${verb.neFuture}।", "I'd like to $shortBaseEn now.")
                    )
                )
            }

            // 44. V + (으)려고 하다
            44 -> {
                if (isAdj || verb.id == "not_know") return null
                val r = HangulMorphology.attachEu(verb, "려고 해요", "으려고 해요", dropRieul = false, "योजना वा विचार")
                make(
                    r.form, "${verb.neFutureStem} विचार छ", "plan to $shortBaseEn",
                    r.steps, r.whyRuleNe,
                    "आफ्नो योजना वा इरादा बताउँदा '${r.form}' प्रयोग गरिन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex("이번 주말에 $objKo${r.form}.", "यो सप्ताहान्तमा $objNe${verb.neFutureStem} विचार छ।", "I plan to $shortBaseEn$objTailEn this weekend."),
                        ex("곧 ${r.form}.", "चाँडै ${verb.neFutureStem} विचार छ।", "I intend to $shortBaseEn soon.")
                    )
                )
            }

            // 45. V + 기로 하다
            45 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${stem}기로 했어요"
                make(
                    form, "${verb.neFutureStem} निर्णय गरें", "decided to $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 기로 했어요 = $form"),
                    "'-기' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "आफैंले वा अरूसँग सल्लाह गरेर निर्णय गरिसकेको बेला '$form' बोलिन्छ।",
                    false,
                    listOf(
                        ex("오늘부터 $objKo$form.", "आजदेखि $objNe${verb.neFutureStem} निर्णय गरें।", "I decided to $shortBaseEn$objTailEn from today."),
                        ex("친구랑 같이 $form.", "साथीसँग सँगै ${verb.neFutureStem} निर्णय गरें।", "We decided to $shortBaseEn together.")
                    )
                )
            }

            // 46. V/A + (으)면 좋겠다
            46 -> {
                val r = HangulMorphology.attachEu(verb, "면 좋겠어요", "으면 좋겠어요", dropRieul = false, "आशा वा कामना")
                make(
                    r.form, "${verb.neCond} हुन्थ्यो", "I wish/hope ${if (isAdj) "it's $shortBaseEn" else "I could $shortBaseEn"}",
                    r.steps, r.whyRuleNe,
                    "मनको आशा, कामना वा इच्छा नरम रूपमा व्यक्त गर्दा '${r.form}' प्रयोग गरिन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "내일은 ${verb.objKo} ${r.form}." else "빨리 $objKo${r.form}.", if (isAdj) "भोलि ${verb.objNe} ${verb.neCond} हुन्थ्यो।" else "चाँडै $objNe${verb.neCond} हुन्थ्यो।", if (isAdj) "I hope ${verb.objEn} will $shortBaseEn tomorrow." else "I hope I can $shortBaseEn$objTailEn soon."),
                        ex("잘 ${r.form}.", "राम्ररी ${verb.neCond} हुन्थ्यो।", "I wish it would $shortBaseEn well.")
                    )
                )
            }

            // 47. V + 고 싶어하다
            47 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${stem}고 싶어해요"
                make(
                    form, "${verb.neBase} चाहनुहुन्छ (तेस्रो पुरुष)", "he/she wants to $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 고 싶어해요 = $form"),
                    "अरू व्यक्तिको इच्छा बताउँदा '-고 싶다' नभई '-고 싶어하다' प्रयोग गरिन्छ।",
                    "तेस्रो व्यक्ति (ऊ, साथी, भाइ) को मनको चाहना जनाउन '$form' भनिन्छ।",
                    false,
                    listOf(
                        ex("친구가 $objKo$form.", "साथी $objNe${verb.neBase} चाहन्छ।", "My friend wants to $shortBaseEn$objTailEn."),
                        ex("동생도 많이 $form.", "भाइ पनि धेरै ${verb.neBase} चाहन्छ।", "My younger sibling also wants to $shortBaseEn.")
                    )
                )
            }

            // 48. V + (으)ㄹ까 하다
            48 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${futL.form}까 해요"
                make(
                    form, "${verb.neFutureStem} कि भन्ने सोच्दैछु", "thinking of ${verb.enIng}",
                    futL.steps + "$form (अनिश्चित विचार)",
                    futL.whyRuleNe,
                    "अझै पक्का नभएको तर मनमा सोचिरहेको योजना बताउन '$form' भनिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("내일 $objKo$form.", "भोलि $objNe${verb.neFutureStem} कि भन्ने सोच्दैछु।", "I'm thinking of ${verb.enIng}$objTailEn tomorrow."),
                        ex("조금 더 $form.", "अलिकति अझ ${verb.neFutureStem} कि सोच्दैछु।", "I'm thinking of ${verb.enIng} a bit more.")
                    )
                )
            }

            // 49. V + (으)ㄹ까 말까
            49 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${futL.form}까 말까 해요"
                make(
                    form, "${verb.neSuggest} कि न${verb.neSuggest} भन्ने दोधार छ", "hesitating whether to $shortBaseEn",
                    futL.steps + "$form (दोधार)",
                    futL.whyRuleNe,
                    "गरूँ कि नगरूँ भन्ने द्विविधा वा दोधारमा पर्दा '$form' प्रयोग हुन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("$objKo$form.", "$objNe${verb.neSuggest} कि न${verb.neSuggest} दोधारमा छु।", "I'm hesitating whether to $shortBaseEn$objTailEn."),
                        ex("아직도 $form.", "अझै पनि दोधारमा छु।", "I'm still unsure whether to $shortBaseEn.")
                    )
                )
            }

            // 50. V + (으)려던 참이다
            50 -> {
                if (isAdj || verb.id == "not_know") return null
                val r = HangulMorphology.attachEu(verb, "려던 참이에요", "으려던 참이에요", dropRieul = false, "ठ्याक्कै गर्न लागेको")
                make(
                    r.form, "${verb.neBase}ै लागेको थिएँ", "was just about to $shortBaseEn",
                    r.steps, r.whyRuleNe,
                    "ठ्याक्कै त्यही काम सुरु गर्न लागेको बेला अरू केही भइदियो भने '${r.form}' प्रयोग हुन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex("마침 $objKo${r.form}.", "ठ्याक्कै $objNe${verb.neBase}ै लागेको थिएँ।", "I was just about to $shortBaseEn$objTailEn."),
                        ex("지금 막 ${r.form}.", "अहिले भर्खरै ${verb.neBase}ै लागेको थिएँ।", "I was just about to $shortBaseEn.")
                    )
                )
            }

            // 51. V/A + 아/어서
            51 -> {
                val form = "${ao.form}서"
                make(
                    form, verb.neBecause, "because / so $shortBaseEn",
                    ao.steps + "$form (कारण वा क्रम '-서')",
                    ao.whyRuleNe,
                    "स्वाभाविक कारण (त्यसैले) वा क्रमबद्ध काम (गरेर अनि) जोड्न '$form' प्रयोग गरिन्छ।",
                    ao.isIrregularChange,
                    if (isAdj) listOf(
                        ex("${verb.objKo} $form 옷을 챙겼어요.", "${verb.objNe} ${verb.neBecause} लुगा तयार गरें।", "Because ${verb.objEn} ${verb.enThird}, I packed clothes."),
                        ex("너무 $form 힘들었어요.", "धेरै ${verb.neBecause} गाह्रो भयो।", "It was hard because it ${verb.enPast}.")
                    ) else listOf(
                        ex("$objKo$form 기분이 좋아요.", "$objNe${verb.neBecause} खुसी लाग्यो।", "I feel good because I ${verb.enPast}$objTailEn."),
                        ex("일찍 $form 쉬었어요.", "चाँडै ${verb.neBecause} आराम गरें।", "I ${verb.enPast} early and rested.")
                    )
                )
            }

            // 52. V/A + (으)니까
            52 -> {
                val r = HangulMorphology.attachEu(verb, "니까", "으니까", dropRieul = true, "कारण + सुझाव/आदेश")
                make(
                    r.form, "${verb.neModPast}ले / हुनाले", "since / because $shortBaseEn",
                    r.steps, r.whyRuleNe,
                    "कारण दिएर सुझाव, आदेश वा प्रश्न राख्दा '-(으)니까' प्रयोग गरिन्छ ('-아/어서' सँग आदेश/सुझाव मिल्दैन)।",
                    r.isIrregularChange,
                    if (isAdj) listOf(
                        ex("${verb.objKo} ${r.form} 조심하세요.", "${verb.objNe} ${verb.neBecause} होसियार हुनुहोस्।", "Since ${verb.objEn} ${verb.enThird}, please be careful."),
                        ex("많이 ${r.form} 준비하세요.", "धेरै ${verb.neBecause} तयारी गर्नुहोस्।", "Since it ${verb.enThird}, get ready.")
                    ) else listOf(
                        ex("시간이 없으니 $objKo${r.form} 빨리 가요.", "समय नभएकोले $objNe${verb.neBecause} चाँडै जाऔं।", "Since I $shortBaseEn$objTailEn, let's hurry."),
                        ex("제가 ${r.form} 걱정 마세요.", "म ${verb.nePresPlain}ले चिन्ता नगर्नुहोस्।", "Since I $shortBaseEn, don't worry.")
                    )
                )
            }

            // 53. V/A + 기 때문에
            53 -> {
                val form = "${stem}기 때문에"
                make(
                    form, "${verb.neModPast} कारणले", "because of ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 기 때문에 = $form"),
                    "'-기' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "कारणलाई स्पष्ट र औपचारिक रूपमा देखाउन '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 힘들어요." else "$objKo$form 바빠요.", if (isAdj) "${verb.objNe} ${verb.neModPast} कारणले गाह्रो छ।" else "$objNe${verb.neModPast} कारणले व्यस्त छु।", "Because of ${verb.enIng}$objTailEn, it's tough."),
                        ex("$form 늦었어요.", "${verb.neModPast} कारणले ढिलो भयो।", "I was late because of ${verb.enIng}.")
                    )
                )
            }

            // 54. N + (이)라서 / (이)니까 — NOUN ONLY, skip!
            54 -> null

            // 55. V/A + (으)니까요
            55 -> {
                val r = HangulMorphology.attachEu(verb, "니까요", "으니까요", dropRieul = true, "वाक्य अन्त्य कारण")
                make(
                    r.form, "किनभने ${verb.nePresPolite} नि", "because $shortBaseEn, you know",
                    r.steps, r.whyRuleNe,
                    "पहिलेको भनाइको कारण वाक्यको अन्त्यमा नरम ढंगले बताउन '${r.form}' बोलिन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} 정말 ${r.form}." else "제가 $objKo${r.form}.", if (isAdj) "किनभने ${verb.objNe} साँच्चै ${verb.nePresPolite} नि।" else "किनभने म $objNe${verb.nePresPolite} नि।", "Because it really ${verb.enThird}."),
                        ex("다 이유가 있어요, ${r.form}.", "सबैको कारण छ, किनभने ${verb.nePresPolite} नि।", "There's a reason—because $shortBaseEn.")
                    )
                )
            }

            // 56. V + 아/어 가지고
            56 -> {
                if (isAdj) return null
                val form = "${ao.form} 가지고"
                make(
                    form, "${verb.neBecause} अनि", "after ${verb.enIng} / and then",
                    ao.steps + "$form (बोलचाल रूप)",
                    ao.whyRuleNe,
                    "बोलचालमा '-아/어서' कै अर्थमा कामको क्रम वा कारण देखाउन '$form' भनिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("$objKo$form 바로 갔어요.", "$objNe${verb.neBecause} अनि तुरुन्तै गएँ।", "I ${verb.enPast}$objTailEn and went right away."),
                        ex("미리 $form 편해요.", "पहिले नै ${verb.neBecause} सजिलो छ।", "It's convenient after ${verb.enIng} ahead.")
                    )
                )
            }

            // 57. V + 느라(고)
            57 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${stem}느라고"
                make(
                    form, "${verb.neWhile} गर्दा", "because of being busy ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 느라고 = $form"),
                    "'-느라고' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "कुनै काममा व्यस्त भएर अर्को काम गर्न नसकेको वा नराम्रो परिणाम भएको बताउँदा '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("$objKo$form 연락을 못 했어요.", "$objNe${verb.neWhile} गर्दा सम्पर्क गर्न सकिनँ।", "I couldn't contact you because I was ${verb.enIng}$objTailEn."),
                        ex("$form 늦었어요.", "${verb.neWhile} गर्दा ढिलो भयो।", "I was late from ${verb.enIng}.")
                    )
                )
            }

            // 58. V + 는 바람에
            58 -> {
                if (isAdj) return null
                val form = "${modPres.form} 바람에"
                make(
                    form, "${verb.neModPast} कारणले (अचानक)", "because of unexpectedly ${verb.enIng}",
                    modPres.steps + "$form",
                    modPres.whyRuleNe,
                    "अचानक वा नसोचेको कारणले नकारात्मक परिणाम आउँदा '$form' प्रयोग हुन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex("갑자기 $objKo$form 늦었어요.", "अचानक $objNe${verb.neModPast} कारणले ढिलो भयो।", "Because of unexpectedly ${verb.enIng}$objTailEn, I was late."),
                        ex("$form 계획이 바뀌었어요.", "${verb.neModPast} कारणले योजना बदलियो।", "Plans changed due to ${verb.enIng}.")
                    )
                )
            }

            // 59. V/A + 아/어서 그런지
            59 -> {
                val form = "${ao.form}서 그런지"
                make(
                    form, "${verb.neBecause} हो कि", "maybe because $shortBaseEn",
                    ao.steps + "$form",
                    ao.whyRuleNe,
                    "निश्चित थाहा नभएको कारण अनुमान गर्दै 'यसो भएर हो कि' भन्न '$form' बोलिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 피곤해요." else "$objKo$form 졸려요.", if (isAdj) "${verb.objNe} ${verb.neBecause} हो कि थकाइ लागेको छ।" else "$objNe${verb.neBecause} हो कि निद्रा लाग्यो।", "Maybe because of ${verb.enIng}, I feel tired."),
                        ex("$form 기분이 이상해요.", "${verb.neBecause} हो कि अलि अनौठो लाग्यो।", "Maybe because of that, it feels strange.")
                    )
                )
            }

            // 60. V/A + (으)ㄹ까 봐(서)
            60 -> {
                val form = "${futL.form}까 봐"
                make(
                    form, "${verb.neFutureStem} हो कि भनेर (डर)", "worried that $shortBaseEn",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "कुनै नराम्रो होला कि भन्ने डर वा चिन्ताले पहिले नै सावधानी अपनाउँदा '$form' प्रयोग हुन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 겉옷을 챙겼어요." else "늦게 $form 서둘렀어요.", if (isAdj) "${verb.objNe} ${verb.neFutureStem} हो कि भनेर ज्याकेट लिएँ।" else "ढिलो ${verb.neFutureStem} हो कि भनेर हतार गरें।", "Worried it might $shortBaseEn, I prepared ahead."),
                        ex("$form 걱정돼요.", "${verb.neFutureStem} हो कि भनेर चिन्ता लाग्यो।", "I'm worried it might $shortBaseEn.")
                    )
                )
            }

            // 61. V/A + (으)ㄹ 테니(까)
            61 -> {
                val form = "${futL.form} 테니까"
                make(
                    form, "${verb.neFuture} त्यसैले", "since it will / I'll $shortBaseEn",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "भविष्यको अनुमान वा आफ्नो वाचा आधार मानेर अर्को सुझाव दिँदा '$form' प्रयोग गरिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 따뜻하게 입으세요." else "제가 $objKo$form 기다리세요.", if (isAdj) "${verb.objNe} ${verb.neFuture}, त्यसैले न्यानो लगाउनुहोस्।" else "म $objNe${verb.neFuture}, त्यसैले पर्खनुहोस्।", "Since it will $shortBaseEn, please be ready."),
                        ex("금방 $form 걱정 마세요.", "तुरुन्तै ${verb.neFuture}, चिन्ता नगर्नुहोस्।", "It'll $shortBaseEn soon, so don't worry.")
                    )
                )
            }

            // 62. V + 고 나서
            62 -> {
                if (isAdj) return null
                val form = "${stem}고 나서"
                make(
                    form, "${verb.neBecause} अनि / सकेपछि", "after finishing ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 고 나서 = $form"),
                    "'-고' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "पहिलो काम पूर्ण रूपमा सिध्याएपछि मात्र दोस्रो काम गर्दा '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex("$objKo$form 바로 갔어요.", "$objNe${verb.neBecause} सकेपछि तुरुन्तै गएँ।", "After ${verb.enIng}$objTailEn, I went right away."),
                        ex("천천히 $form 얘기해요.", "बिस्तारै ${verb.neBecause} अनि कुरा गरौं।", "Let's talk after ${verb.enIng}.")
                    )
                )
            }

            // 63. V + (으)ㄴ 후에
            63 -> {
                if (isAdj) return null
                val form = "${modN.form} 후에"
                make(
                    form, "${verb.neModPast} पछि", "after ${verb.enIng}",
                    modN.steps + "$form ('후에' = पछि)",
                    modN.whyRuleNe,
                    "कुनै काम सकिएपछिको समय जनाउन '$form' प्रयोग गरिन्छ।",
                    modN.isIrregularChange,
                    listOf(
                        ex("$objKo$form 쉬었어요.", "$objNe${verb.neModPast} पछि आराम गरें।", "I rested after ${verb.enIng}$objTailEn."),
                        ex("10분 $form 전화할게요.", "१० मिनेट पछि फोन गर्नेछु।", "I'll call after ${verb.enIng}.")
                    )
                )
            }

            // 64. V + 기 전에
            64 -> {
                if (isAdj) return null
                val form = "${stem}기 전에"
                make(
                    form, "${verb.neBase} अगाडि", "before ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 기 전에 = $form"),
                    "'-기' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "कुनै काम सुरु हुनुभन्दा पहिले गरिने काम बताउँदा '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("$objKo$form 손을 씻어요.", "$objNe${verb.neBase} अगाडि हात धुन्छु।", "Before ${verb.enIng}$objTailEn, I wash my hands."),
                        ex("출발 $form 확인하세요.", "${verb.neBase} अगाडि जाँच गर्नुहोस्।", "Check before ${verb.enIng}.")
                    )
                )
            }

            // 65. V/A + (으)ㄹ 때
            65 -> {
                val form = "${futL.form} 때"
                make(
                    form, "${verb.neFutureStem} बेलामा", "when $shortBaseEn",
                    futL.steps + "$form ('때' = समय/बेला)",
                    futL.whyRuleNe,
                    "कुनै काम हुने वा त्यस्तो अवस्था भएको बेला जनाउन '$form' प्रयोग गरिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 차를 마셔요." else "$objKo$form 음악을 들어요.", if (isAdj) "${verb.objNe} ${verb.neFutureStem} बेला चिया पिउँछु।" else "$objNe${verb.neFutureStem} बेला संगीत सुन्छु।", "When I $shortBaseEn$objTailEn, I enjoy it calmly."),
                        ex("시간이 있을 때 $form 좋아요.", "समय हुँदा ${verb.neFutureStem} बेला राम्रो हुन्छ।", "It's nice when $shortBaseEn.")
                    )
                )
            }

            // 66. V/A + (으)면서
            66 -> {
                val r = HangulMorphology.attachEu(verb, "면서", "으면서", dropRieul = false, "एकै साथ दुई काम")
                make(
                    r.form, "${verb.neWhile}", "while ${verb.enIng}",
                    r.steps, r.whyRuleNe,
                    "एउटै व्यक्तिले एकै समयमा दुई काम गर्दा (जस्तै हिँड्दै संगीत सुन्नु) '${r.form}' प्रयोग हुन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex("$objKo${r.form} 이야기해요.", "$objNe${verb.neWhile} कुराकानी गर्छु।", "I talk while ${verb.enIng}$objTailEn."),
                        ex("웃으면서 ${r.form} 편해요.", "हाँस्दै ${verb.neWhile} सजिलो हुन्छ।", "It's nice while ${verb.enIng}.")
                    )
                )
            }

            // 67. V + 자마자
            67 -> {
                if (isAdj) return null
                val form = "${stem}자마자"
                make(
                    form, "${verb.neBase}साथ / बित्तिकै", "as soon as I $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 자마자 = $form"),
                    "'-자마자' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "एउटा काम हुनेबित्तिकै तुरुन्त अर्को काम भयो भन्न '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex("$objKo$form 연락했어요.", "$objNe${verb.neBase}बित्तिकै सम्पर्क गरें।", "I contacted you as soon as I ${verb.enPast}$objTailEn."),
                        ex("$form 바로 쉬었어요.", "${verb.neBase}बित्तिकै तुरुन्तै आराम गरें।", "As soon as I ${verb.enPast}, I rested right away.")
                    )
                )
            }

            // 68. V + 는 동안
            68 -> {
                if (isAdj) return null
                val form = "${modPres.form} 동안"
                make(
                    form, "${verb.neGerund} अवधिभर", "while / during ${verb.enIng}",
                    modPres.steps + "$form ('동안' = अवधि)",
                    modPres.whyRuleNe,
                    "कुनै काम चलिरहने पूरा समयावधि जनाउन '$form' प्रयोग गरिन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex("$objKo$form 기다렸어요.", "$objNe${verb.neGerund} अवधिभर पर्खें।", "I waited while ${verb.enIng}$objTailEn."),
                        ex("제가 $form 연락해 주세요.", "म ${verb.neGerund} बेलामा सम्पर्क गर्नुहोस्।", "Please call during my ${verb.enIng}.")
                    )
                )
            }

            // 69. V + 는 김에
            69 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${modPres.form} 김에"
                make(
                    form, "${verb.neModPast} मौकामा / सँगसँगै", "while I'm at it (${verb.enIng})",
                    modPres.steps + "$form",
                    modPres.whyRuleNe,
                    "एउटा काम गरिरहेकै मौका छोपेर अर्को काम पनि सँगै गर्दा '$form' बोलिन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex("$objKo$form 친구도 만났어요.", "$objNe${verb.neModPast} मौकामा साथीलाई पनि भेटें।", "While ${verb.enIng}$objTailEn, I also met a friend."),
                        ex("나온 김에 $form 좋아요.", "निस्केकै मौकामा ${verb.neBase} राम्रो हुन्छ।", "Since we're here, might as well $shortBaseEn.")
                    )
                )
            }

            // 70. V + 기 시작하다
            70 -> {
                if (isAdj) return null
                val form = "${stem}기 시작했어요"
                make(
                    form, "${verb.neBase} सुरु गरें", "started ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 기 시작했어요 = $form"),
                    "'-기' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "कुनै काम सुरु भयो वा सुरु गरें भन्न '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex("오늘부터 $objKo$form.", "आजदेखि $objNe${verb.neBase} सुरु गरें।", "I started ${verb.enIng}$objTailEn today."),
                        ex("벌써 $form.", "पहिले नै ${verb.neBase} सुरु गरिसकें।", "I already started ${verb.enIng}.")
                    )
                )
            }

            // 71. V + 기 끝내다
            71 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${stem}기를 끝냈어요"
                make(
                    form, "${verb.neBase} सिध्याएँ", "finished ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 기(를) 끝냈어요 = $form"),
                    "'-기' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन; बोलचालमा वस्तु कण '를' सहित '${stem}기를 끝냈어요' अझ प्राकृतिक हुन्छ।",
                    "कुनै काम पूरा गरी सिध्याएँ भन्न '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex("방금 $objKo$form.", "भर्खरै $objNe${verb.neBase} सिध्याएँ।", "I just finished ${verb.enIng}$objTailEn."),
                        ex("다 $form.", "सबै ${verb.neBase} सिध्याएँ।", "I finished ${verb.enIng} it all.")
                    )
                )
            }

            // 72. V + (으)ㄴ 지
            72 -> {
                if (isAdj) return null
                val form = "${modN.form} 지"
                make(
                    form, "${verb.neModPast} (समय भयो)", "since ${verb.enIng}",
                    modN.steps + "$form ('지 ~ 되다')",
                    modN.whyRuleNe,
                    "कुनै काम गरेको कति समय बित्यो भन्न '$form + समय + 됐어요' संरचना प्रयोग हुन्छ।",
                    modN.isIrregularChange,
                    listOf(
                        ex("$objKo$form 1년 됐어요.", "$objNe${verb.neModPast} १ वर्ष भयो।", "It's been a year since I ${verb.enPast}$objTailEn."),
                        ex("$form 오래됐어요.", "${verb.neModPast} धेरै भयो।", "It's been a long time since I ${verb.enPast}.")
                    )
                )
            }

            // 73. V + (으)ㄴ 다음에
            73 -> {
                if (isAdj) return null
                val form = "${modN.form} 다음에"
                make(
                    form, "${verb.neModPast} पछि / त्यसपछि", "after ${verb.enIng} (next)",
                    modN.steps + "$form",
                    modN.whyRuleNe,
                    "एउटा काम गरिसकेपछि अर्को कदम चाल्दा '$form' प्रयोग गरिन्छ।",
                    modN.isIrregularChange,
                    listOf(
                        ex("$objKo$form 정리했어요.", "$objNe${verb.neModPast} पछि मिलाएर राखें।", "After ${verb.enIng}$objTailEn, I organized it."),
                        ex("먼저 $form 연락해요.", "पहिले ${verb.neModPast} पछि सम्पर्क गरौं।", "Let's contact after ${verb.enIng} first.")
                    )
                )
            }

            // 74. V + 았/었다가
            74 -> {
                if (isAdj) return null
                val form = "${past.form}다가"
                make(
                    form, "${verb.neBecause} अनि (अर्को अवस्था)", "did it and then (shifted)",
                    past.steps + "$form",
                    past.whyRuleNe,
                    "एउटा काम पूरा भएपछि ठीक उल्टो वा अर्को काममा सर्दा '$form' प्रयोग हुन्छ।",
                    past.isIrregularChange,
                    listOf(
                        ex("$objKo$form 다시 돌아왔어요.", "$objNe${verb.neBecause} अनि फेरि फर्कें।", "I ${verb.enPast}$objTailEn and then came back."),
                        ex("잠깐 $form 나왔어요.", "एकछिन ${verb.neBecause} अनि बाहिर निस्कें।", "I ${verb.enPast} briefly and then left.")
                    )
                )
            }

            // 75. V + 다가
            75 -> {
                if (isAdj) return null
                val form = "${stem}다가"
                make(
                    form, "${verb.neWhile} गर्दागर्दै", "while ${verb.enIng} (interrupted)",
                    listOf("${verb.dictionary} → $stem", "$stem + 다가 = $form"),
                    "'-다가' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "एउटा काम गर्दागर्दै रोकेर अर्को काम वा घटना हुँदा '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("$objKo$form 전화를 받았어요.", "$objNe${verb.neWhile} गर्दागर्दै फोन उठाएँ।", "While ${verb.enIng}$objTailEn, I answered the phone."),
                        ex("중간에 $form 멈췄어요.", "बीचमा ${verb.neWhile} गर्दागर्दै रोकें।", "I stopped halfway while ${verb.enIng}.")
                    )
                )
            }

            // 76. V + 는 대로
            76 -> {
                if (isAdj) return null
                val form = "${modPres.form} 대로"
                make(
                    form, "${verb.neModPast} अनुसार / हुनेबित्तिकै", "as / as soon as $shortBaseEn",
                    modPres.steps + "$form",
                    modPres.whyRuleNe,
                    "कुनै कुरा गरे अनुसार वा हुनेबित्तिकै अर्को काम गर्न '$form' प्रयोग गरिन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex("$objKo$form 알려 주세요.", "$objNe${verb.neModPast} अनुसार/बित्तिकै जानकारी दिनुहोस्।", "Please let me know as soon as you $shortBaseEn$objTailEn."),
                        ex("들은 대로 $form 돼요.", "भने अनुसार ${verb.neCond} हुन्छ।", "Just do it as you $shortBaseEn.")
                    )
                )
            }

            // 77. V + 고서
            77 -> {
                if (isAdj) return null
                val form = "${stem}고서"
                make(
                    form, "${verb.neBecause} (क्रमिक/लिखित)", "after ${verb.enIng} (formal)",
                    listOf("${verb.dictionary} → $stem", "$stem + 고서 = $form"),
                    "'-고서' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "'-고 나서' जस्तै, अलि लिखित वा जोड दिँदै क्रमबद्ध काम बताउन '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("$objKo$form 바로 떠났어요.", "$objNe${verb.neBecause} अनि तुरुन्तै हिँडें।", "After ${verb.enIng}$objTailEn, I left immediately."),
                        ex("다 $form 기분이 편했어요.", "सबै ${verb.neBecause} ढुक्क भयो।", "After ${verb.enIng} all of it, I felt relieved.")
                    )
                )
            }

            // 78. V/A + 고
            78 -> {
                val form = "${stem}고"
                make(
                    form, "${verb.neBase} र / अनि", "$shortBaseEn and...",
                    listOf("${verb.dictionary} → $stem", "$stem + 고 = $form (अनियमित हुँदैन)"),
                    "'-고' व्यञ्जनबाट सुरु हुने भएकाले कुनै पनि धातु परिवर्तन हुँदैन।",
                    "दुई क्रिया, विशेषण वा तथ्यलाई 'र / अनि' भनी जोड्दा '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 바람도 불어요." else "$objKo$form 쉬었어요.", if (isAdj) "${verb.objNe} ${verb.nePresPlain} र हावा पनि चलेको छ।" else "$objNe${verb.neBecause} अनि आराम गरें।", "It ${verb.enThird} and more follows."),
                        ex("조용히 $form 정리했어요.", "शान्तसँग ${verb.neBecause} र मिलाएँ।", "I ${verb.enPast} and cleaned up.")
                    )
                )
            }

            // 79. V/A + 거나
            79 -> {
                val form = "${stem}거나"
                make(
                    form, "${verb.neBase} वा", "or $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 거나 = $form (अनियमित हुँदैन)"),
                    "'-거나' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "दुई विकल्पमध्ये एक ('वा') भन्न '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 습할 때 조심하세요." else "$objKo$form 산책해요.", if (isAdj) "${verb.objNe} ${verb.nePresPlain} वा ओसिलो हुँदा होसियार हुनुहोस्।" else "$objNe${verb.nePresPolite} वा घुम्न जान्छु।", "I $shortBaseEn$objTailEn or do something else."),
                        ex("주말에 보통 $form 쉬어요.", "सप्ताहान्तमा प्रायः ${verb.nePresPolite} वा आराम गर्छु।", "On weekends I usually $shortBaseEn or rest.")
                    )
                )
            }

            // 80. V/A + (으)며
            80 -> {
                val r = HangulMorphology.attachEu(verb, "며", "으며", dropRieul = false, "औपचारिक 'र'")
                make(
                    r.form, "${verb.neBase} र (औपचारिक)", "$shortBaseEn and (written)",
                    r.steps, r.whyRuleNe,
                    "'-고' वा '-(으)면서' को औपचारिक/लिखित रूप '${r.form}' हो। समाचार र निबन्धमा प्रयोग हुन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} ${r.form} 맑습니다." else "$objKo${r.form} 대화했습니다.", if (isAdj) "${verb.objNe} ${verb.nePresPlain} र सफा छ।" else "$objNe${verb.neWhile} कुराकानी गरियो।", "It ${verb.enThird} and continues formally."),
                        ex("모두가 웃으며 ${r.form}.", "सबैजना हाँस्दै ${verb.nePresPlain}।", "Everyone smiles and ${verb.enThird}.")
                    )
                )
            }

            // 81. V/A + 든지
            81 -> {
                val form = "${stem}든지"
                make(
                    form, "${verb.neCond} पनि / जे भए पनि", "whether $shortBaseEn or not",
                    listOf("${verb.dictionary} → $stem", "$stem + 든지 = $form"),
                    "'-든지' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "जुन विकल्प रोजे पनि फरक नपर्ने भाव जनाउन '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex("$form 상관없어요.", "${verb.neCond} पनि केही फरक पर्दैन।", "It doesn't matter whether you $shortBaseEn."),
                        ex("언제든지 $form 좋아요.", "जहिले ${verb.neCond} पनि राम्रो हुन्छ।", "Anytime you $shortBaseEn is fine.")
                    )
                )
            }

            // 82. V/A + 지만
            82 -> {
                val form = "${stem}지만"
                make(
                    form, "${verb.nePresPlain} तर", "$shortBaseEn, but",
                    listOf("${verb.dictionary} → $stem", "$stem + 지만 = $form (अनियमित हुँदैन)"),
                    "'-지만' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "दुई विपरीत कुरा ('तर / यद्यपि') जोड्न '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 괜찮아요." else "$objKo$form 아직 부족해요.", if (isAdj) "${verb.objNe} ${verb.nePresPlain}, तर ठीकै छ।" else "$objNe${verb.nePresPolite}, तर अझै अपुग छ।", "It ${verb.enThird}, but it's okay."),
                        ex("조금 $form 노력할게요.", "अलिकति ${verb.nePresPlain}, तर प्रयास गर्नेछु।", "Although it ${verb.enThird}, I'll try.")
                    )
                )
            }

            // 83. V/A + (으)ㄴ/는데
            83 -> {
                val form = neunde.form
                make(
                    form, "${verb.nePresPolite}, अनि/तर...", "$shortBaseEn, and/but (background)",
                    neunde.steps, neunde.whyRuleNe,
                    "पृष्ठभूमि बताउन, नरम विरोध देखाउन वा अर्को प्रश्न/सुझाव जोड्ने पुलको रूपमा '$form' प्रयोग हुन्छ।",
                    neunde.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 같이 갈까요?" else "$objKo$form 어때요?", if (isAdj) "${verb.objNe} ${verb.nePresPlain}, सँगै जाऔं कि?" else "म $objNe${verb.nePresPolite}, कस्तो छ?", "It ${verb.enThird}—shall we go?"),
                        ex("잠깐 $form 괜찮아요?", "एकछिन ${verb.nePresPolite}, ठीक छ?", "It ${verb.enThird}; is that okay?")
                    )
                )
            }

            // 84. V/A + 아/어도
            84 -> {
                val form = "${ao.form}도"
                make(
                    form, "${verb.neCond} पनि", "even if $shortBaseEn",
                    ao.steps + "$form",
                    ao.whyRuleNe,
                    "यसो गरे पनि वा भए पनि परिणाम बदलिँदैन भन्न '$form' प्रयोग गरिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 가야 해요." else "열심히 $form 시간이 걸려요.", if (isAdj) "${verb.objNe} ${verb.neCond} पनि जानै पर्छ।" else "मेहनतले ${verb.neCond} पनि समय लाग्छ।", "Even if ${verb.enThird}, I still must go."),
                        ex("다시 $form 같아요.", "फेरि ${verb.neCond} पनि उस्तै हो।", "Even if I $shortBaseEn again, it's the same.")
                    )
                )
            }

            // 85. V/A + 아/어 봤자
            85 -> {
                val form = "${ao.form} 봤자"
                make(
                    form, "${verb.neCond} पनि फाइदा छैन", "even if you try to $shortBaseEn",
                    ao.steps + "$form",
                    ao.whyRuleNe,
                    "प्रयास गरे पनि खासै फरक वा फाइदा हुँदैन भन्ने भाव जनाउन '$form' प्रयोग हुन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("지금 $form 소용없어요.", "अहिले ${verb.neCond} पनि फाइदा छैन।", "Even if you $shortBaseEn now, it's no use."),
                        ex("많이 $form 다 똑같아요.", "धेरै ${verb.neCond} पनि सबै उस्तै छ।", "Even if you $shortBaseEn a lot, it won't change.")
                    )
                )
            }

            // 86. V/A + (으)면서도
            86 -> {
                val r = HangulMorphology.attachEu(verb, "면서도", "으면서도", dropRieul = false, "यसो गर्दै पनि")
                make(
                    r.form, "${verb.neWhile} पनि / भएर पनि", "even while ${verb.enIng}",
                    r.steps, r.whyRuleNe,
                    "एउटा काम गरिरहँदा वा थाहा पाउँदा पाउँदै पनि विपरीत कुरा गर्दा '${r.form}' प्रयोग हुन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} ${r.form} 좋아요." else "$objKo${r.form} 실수했어요.", if (isAdj) "${verb.objNe} ${verb.neCond} पनि राम्रो लाग्छ।" else "$objNe${verb.neWhile} पनि गल्ती भयो।", "Even while ${verb.enIng}, the opposite happened."),
                        ex("힘들지만 ${r.form} 웃었어요.", "गाह्रो भए पनि ${verb.neWhile} हाँसें।", "Even while ${verb.enIng}, I smiled.")
                    )
                )
            }

            // 87. V/A + 기는 하지만
            87 -> {
                val form = "${stem}기는 하지만"
                make(
                    form, "${verb.neBase} त ${verb.nePresPlain}, तर", "it's true that $shortBaseEn, but",
                    listOf("${verb.dictionary} → $stem", "$stem + 기는 하지만 = $form"),
                    "'-기' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "पहिलो कुरा स्वीकार गर्दै 'तर...' भनी अर्को पक्ष थप्दा '$form' भनिन्छ।",
                    false,
                    listOf(
                        ex("$objKo$form 조금 힘들어요.", "$objNe${verb.neBase} त ${verb.nePresPolite}, तर अलि गाह्रो छ।", "I do $shortBaseEn$objTailEn, though it's a bit hard."),
                        ex("사실 $form 괜찮아요.", "वास्तवमा ${verb.nePresPlain} तर ठीकै छ।", "True, it ${verb.enThird}, but it's fine.")
                    )
                )
            }

            // 88. V/A + (으)ㄴ/는데도
            88 -> {
                val form = "${neunde.form}도"
                make(
                    form, "${verb.neModPast} भएता पनि", "despite the fact that $shortBaseEn",
                    neunde.steps + "$form",
                    neunde.whyRuleNe,
                    "पहिलेको अवस्थाको बाबजुद अचम्मलाग्दो विपरीत परिणाम हुँदा '$form' प्रयोग गरिन्छ।",
                    neunde.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 사람들이 많아요." else "매일 $objKo$form 아직 어려워요.", if (isAdj) "${verb.objNe} ${verb.nePresPlain} भए पनि मान्छे धेरै छन्।" else "हरेक दिन $objNe${verb.nePresPlain} भए पनि अझै गाह्रो छ।", "Despite ${verb.enIng}, things turn out differently."),
                        ex("그렇게 $form 포기하지 않았어요.", "त्यस्तो भएता पनि हार मानिनँ।", "Even though it ${verb.enPast}, I didn't give up.")
                    )
                )
            }

            // 89. V/A + 더라도
            89 -> {
                val form = "${stem}더라도"
                make(
                    form, "${verb.neCond} ता पनि (बलियो)", "even if (hypothetically) $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 더라도 = $form"),
                    "'-더라도' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "कल्पना गरिएको कडा अवस्थामा पनि परिणाम उही रहन्छ भन्न '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "내일 ${verb.objKo} $form 출발할 거예요." else "힘들고 $form 끝까지 할 거예요.", if (isAdj) "भोलि ${verb.objNe} ${verb.neCond} पनि जानेछु।" else "गाह्रो भए पनि ${verb.neCond} छोड्दिनँ।", "Even if ${verb.enThird}, I'll still push through."),
                        ex("설령 $form 괜찮아요.", "कथम्कदाचित् ${verb.neCond} पनि ठीकै छ।", "Even supposing it ${verb.enThird}, it's okay.")
                    )
                )
            }

            // 90. V/A + (으)면
            90 -> {
                val r = HangulMorphology.attachEu(verb, "면", "으면", dropRieul = false, "शर्त 'भने'")
                make(
                    r.form, "${verb.neCond} भने", "if / when $shortBaseEn",
                    r.steps, r.whyRuleNe,
                    "कुनै शर्त वा सामान्य नियम ('यसो भएमा/गरेमा') बताउँदा '${r.form}' प्रयोग गरिन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} ${r.form} 옷을 더 입어요." else "$objKo${r.form} 기분이 좋아요.", if (isAdj) "${verb.objNe} ${verb.neCond} भने अझ लुगा लगाउँछु।" else "$objNe${verb.neCond} भने खुसी लाग्छ।", "If ${verb.enThird}, the result follows."),
                        ex("시간이 있어서 ${r.form} 좋아요.", "समय भएर ${verb.neCond} भने राम्रो हुन्छ।", "It's good if you $shortBaseEn.")
                    )
                )
            }

            // 91. V + (으)려면
            91 -> {
                if (isAdj || verb.id == "not_know") return null
                val r = HangulMorphology.attachEu(verb, "려면", "으려면", dropRieul = false, "चाहेमा/गर्ने भएमा")
                make(
                    r.form, "${verb.neBase} चाहेमा / गर्ने भएमा", "if you want to $shortBaseEn",
                    r.steps, r.whyRuleNe,
                    "कुनै लक्ष्य पूरा गर्न चाहने भए पहिले यो गर्नुपर्छ भन्न '${r.form}' प्रयोग हुन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex("$objKo${r.form} 일찍 가야 해요.", "$objNe${verb.neBase} चाहेमा चाँडै जानुपर्छ।", "If you want to $shortBaseEn$objTailEn, you must go early."),
                        ex("잘 ${r.form} 연습하세요.", "राम्ररी ${verb.neBase} चाहेमा अभ्यास गर्नुहोस्।", "Practice if you intend to $shortBaseEn well.")
                    )
                )
            }

            // 92. V/A + 아/어야
            92 -> {
                val form = "${ao.form}야"
                make(
                    form, "${verb.neCond} मात्र", "only if $shortBaseEn",
                    ao.steps + "$form",
                    ao.whyRuleNe,
                    "यसो गरे/भए मात्र अर्को कुरा सम्भव हुन्छ भन्ने अनिवार्य शर्त जनाउन '$form' प्रयोग हुन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("$objKo$form 다음 단계로 가요.", "$objNe${verb.neCond} मात्र अर्को चरणमा जान्छौं।", "Only if we $shortBaseEn$objTailEn do we move on."),
                        ex("직접 $form 알아요.", "आफैं ${verb.neCond} मात्र थाहा हुन्छ।", "You only know if you $shortBaseEn yourself.")
                    )
                )
            }

            // 93. V/A + (느)ㄴ/다면
            93 -> {
                val r = HangulMorphology.attachDamyeon(verb)
                make(
                    r.form, "${verb.neCond} भने (कल्पना)", "if (hypothetically) $shortBaseEn",
                    r.steps, r.whyRuleNe,
                    "काल्पनिक वा कम सम्भावना भएको शर्त ('यदि त्यसो भए/गरे') व्यक्त गर्न '${r.form}' प्रयोग गरिन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} ${r.form} 집에서 쉴 거예요." else "시간이 있어서 ${r.form} 좋겠어요.", if (isAdj) "यदि ${verb.objNe} ${verb.neCond} भने घरमै आराम गर्छु।" else "यदि $objNe${verb.neCond} भने राम्रो हुन्थ्यो।", "If hypothetically $shortBaseEn, that would follow."),
                        ex("만약 ${r.form} 어떨까요?", "यदि ${verb.neCond} भने कस्तो होला?", "What if $shortBaseEn?")
                    )
                )
            }

            // 94. V/A + (으)ㄹ수록
            94 -> {
                val form = "${futL.form}수록"
                make(
                    form, "जति ${verb.nePresPlain}, त्यति...", "the more $shortBaseEn, the more...",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "एउटा कुरा जति बढ्छ अर्को परिणाम पनि त्यति नै बढ्छ भन्न '$form' प्रयोग हुन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 더 조심해야 돼요." else "$objKo$form 더 재미있어요.", if (isAdj) "${verb.objNe} जति ${verb.nePresPlain}, त्यति होसियार हुनुपर्छ।" else "$objNe जति ${verb.nePresPlain}, त्यति रमाइलो हुन्छ।", "The more $shortBaseEn, the more it grows."),
                        ex("자꾸 $form 익숙해져요.", "जति पटक ${verb.nePresPlain}, त्यति बानी पर्छ।", "The more you $shortBaseEn, the more natural it feels.")
                    )
                )
            }

            // 95. V/A + 거든
            95 -> {
                val form = "${stem}거든요"
                make(
                    form, "किनकि ${verb.nePresPolite} नि", "you see, $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 거든요 = $form"),
                    "'-거든요' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "दैनिक कुराकानीमा सुन्नेलाई थाहा नभएको कारण वा पृष्ठभूमि नरम रूपमा बताउन '$form' बोलिन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "오늘 ${verb.objKo} $form." else "제가 자주 $objKo$form.", if (isAdj) "किनकि आज ${verb.objNe} ${verb.nePresPolite} नि।" else "किनकि म प्रायः $objNe${verb.nePresPolite} नि।", "You see, I often $shortBaseEn$objTailEn."),
                        ex("사실 $form.", "वास्तवमा ${verb.nePresPolite} नि।", "Actually, $shortBaseEn, you see.")
                    )
                )
            }

            // 96. V + (으)러
            96 -> {
                if (isAdj || verb.id == "not_know") return null
                val r = HangulMorphology.attachEu(verb, "러", "으러", dropRieul = false, "उद्देश्य + जानु/आउनु")
                make(
                    r.form, "${verb.neBase}को लागि (जानु/आउनु)", "in order to $shortBaseEn (go/come)",
                    r.steps, r.whyRuleNe,
                    "'가다 / 오다 / 다니다' जस्ता आवतजावत क्रियासँग उद्देश्य बताउन '${r.form}' मात्र प्रयोग हुन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex("$objKo${r.form} 갔어요.", "$objNe${verb.neBase} गएँ।", "I went in order to $shortBaseEn$objTailEn."),
                        ex("지금 ${r.form} 와요.", "अहिले ${verb.neBase} आउँदैछु।", "I'm coming to $shortBaseEn right now.")
                    )
                )
            }

            // 97. V + (으)려고
            97 -> {
                if (isAdj || verb.id == "not_know") return null
                val r = HangulMorphology.attachEu(verb, "려고", "으려고", dropRieul = false, "उद्देश्य")
                make(
                    r.form, "${verb.neBase} भनेर / लागि", "in order to $shortBaseEn",
                    r.steps, r.whyRuleNe,
                    "कुनै पनि क्रियासँग उद्देश्य बताउँदा '${r.form}' प्रयोग गरिन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex("$objKo${r.form} 준비했어요.", "$objNe${verb.neBase} तयारी गरें।", "I prepared in order to $shortBaseEn$objTailEn."),
                        ex("잘 ${r.form} 노력해요.", "राम्ररी ${verb.neBase} मेहनत गर्छु।", "I try hard in order to $shortBaseEn well.")
                    )
                )
            }

            // 98. V + 기 위해(서)
            98 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${stem}기 위해서"
                make(
                    form, "${verb.neBase}को लागि", "for the sake of ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 기 위해서 = $form"),
                    "'-기' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "अलि औपचारिक र स्पष्ट उद्देश्य बताउँदा '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex("$objKo$form 열심히 해요.", "$objNe${verb.neBase}को लागि मेहनत गर्छु।", "I work hard in order to $shortBaseEn$objTailEn."),
                        ex("건강을 위해 $form 노력 중이에요.", "${verb.neBase}को लागि प्रयास गर्दैछु।", "I'm trying hard for ${verb.enIng}.")
                    )
                )
            }

            // 99. V/A + 도록
            99 -> {
                val form = "${stem}도록"
                make(
                    form, "${verb.neFutureStem} गरी / ताकि", "so that $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 도록 = $form"),
                    "'-도록' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "त्यस्तो परिणाम होस् भनी उद्देश्य वा सीमा बताउँदा '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 잘 준비했어요." else "잘 $form 천천히 설명했어요.", if (isAdj) "${verb.objNe} ${verb.neFutureStem} गरी राम्रोसँग तयार गरें।" else "राम्ररी ${verb.neFutureStem} गरी बिस्तारै समझाएँ।", "I prepared so that it would $shortBaseEn."),
                        ex("잊지 $form 메모했어요.", "राम्ररी ${verb.neFutureStem} गरी नोट गरें।", "I took notes so I could $shortBaseEn.")
                    )
                )
            }

            // 100. V + 고자
            100 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${stem}고자"
                make(
                    form, "${verb.neBase} उद्देश्यले (औपचारिक)", "in order to $shortBaseEn (formal)",
                    listOf("${verb.dictionary} → $stem", "$stem + 고자 = $form"),
                    "'-고자' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "अत्यन्त औपचारिक भाषण वा लिखित प्रतिवेदनमा उद्देश्य जनाउन '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("$objKo$form 이 자리에 왔습니다.", "$objNe${verb.neBase} उद्देश्यले यहाँ आएको छु।", "I came here in order to $shortBaseEn$objTailEn."),
                        ex("최선을 다해 $form 합니다.", "पूर्ण प्रयासका साथ ${verb.neBase} चाहन्छु।", "I intend to $shortBaseEn earnestly.")
                    )
                )
            }

            // 101. V + 아/어 보다
            101 -> {
                if (isAdj) return null
                val form = "${ao.form} 봐요"
                make(
                    form, "${verb.neBecause} हेर्नुहोस् / प्रयास गर्नु", "try ${verb.enIng}",
                    ao.steps + "$form ('보다' = अनुभव/प्रयास)",
                    ao.whyRuleNe,
                    "नयाँ अनुभव प्रयास गरी हेर्न वा विनम्र सुझाव दिन '$form' प्रयोग गरिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("한번 $objKo$form.", "एकपटक $objNe${verb.neBecause} हेर्नुहोस्।", "Try ${verb.enIng}$objTailEn once."),
                        ex("어제 $objKo${ao.form} 봤어요.", "हिजो $objNe${verb.neBecause} हेरें।", "I tried ${verb.enIng}$objTailEn yesterday.")
                    )
                )
            }

            // 102. V + (으)ㄴ 적이 있다/없다
            102 -> {
                if (isAdj) return null
                val form = "${modN.form} 적이 있어요"
                make(
                    form, "${verb.neModPast} अनुभव छ", "have ${verb.enPastPart} before",
                    modN.steps + "$form ('적이 없다' = अनुभव छैन)",
                    modN.whyRuleNe,
                    "जीवनमा पहिले त्यस्तो अनुभव भएको छ ('${modN.form} 적이 있어요') वा छैन ('없어요') भन्न प्रयोग हुन्छ।",
                    modN.isIrregularChange,
                    listOf(
                        ex("한국에서 $objKo$form.", "कोरियामा $objNe${verb.neModPast} अनुभव छ।", "I have ${verb.enPastPart}$objTailEn in Korea before."),
                        ex("아직 $objKo${modN.form} 적이 없어요.", "अझै $objNe${verb.neModPast} अनुभव छैन।", "I haven't ${verb.enPastPart}$objTailEn yet.")
                    )
                )
            }

            // 103. V + 아/어 놓다/두다
            103 -> {
                if (isAdj || !verb.allowsKeepResult) return null
                val form = "${ao.form} 놓다"
                make(
                    form, "${verb.neBecause} राख्नु", "$shortBaseEn in advance & keep",
                    ao.steps + "$form ('두다' पनि यही अर्थमा)",
                    ao.whyRuleNe,
                    "पहिले नै काम गरेर त्यो अवस्था सुरक्षित वा तयार राख्दा '$form' प्रयोग हुन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("미리 $objKo${ao.form} 놨어요.", "पहिले नै $objNe${verb.neBecause} राखें।", "I already ${verb.enPast}$objTailEn in advance."),
                        ex("내일을 위해 ${ao.form} 두세요.", "भोलिको लागि ${verb.neBecause} राख्नुहोस्।", "Please $shortBaseEn and leave it ready for tomorrow.")
                    )
                )
            }

            // 104. V + 아/어 버리다
            104 -> {
                if (isAdj) return null
                val form = "${ao.form} 버렸어요"
                make(
                    form, "${verb.neBecause} सिध्याएँ / सकिहालें", "ended up ${verb.enIng} completely",
                    ao.steps + "$form (पूर्ण समाप्ति/पछुतो)",
                    ao.whyRuleNe,
                    "कुनै काम पूरै सकिएको, हलुका महसुस भएको, वा नचाहँदा पनि भइहालेको भावमा '$form' बोलिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("다 $objKo$form.", "सबै $objNe${verb.neBecause} सिध्याएँ।", "I completely ${verb.enPast}$objTailEn."),
                        ex("깜빡하고 $form.", "भुलेर ${verb.neBecause} हालें।", "I accidentally ended up ${verb.enIng}.")
                    )
                )
            }

            // 105. V + 곤 하다
            105 -> {
                if (isAdj) return null
                val form = "${stem}곤 해요"
                make(
                    form, "कहिलेकाहीँ ${verb.nePresPolite}", "tend to / often $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 곤 해요 = $form"),
                    "'-곤' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "कहिलेकाहीँ वा बानीको रूपमा दोहोरिने काम बताउँदा '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex("주말마다 $objKo$form.", "हरेक सप्ताहान्तमा $objNe${verb.nePresPolite}।", "I often $shortBaseEn$objTailEn on weekends."),
                        ex("가끔 $form.", "कहिलेकाहीँ ${verb.nePresPolite}।", "I $shortBaseEn from time to time.")
                    )
                )
            }

            // 106. V + 아/어 가다 / 아/어 오다
            106 -> {
                if (isAdj) return null
                val form = "${ao.form} 가다"
                make(
                    form, "${verb.neWhile} जानु / अगाडि बढ्नु", "continue ${verb.enIng} onward",
                    ao.steps + "$form ('오다' = विगतदेखि अहिलेसम्म)",
                    ao.whyRuleNe,
                    "अहिलेदेखि भविष्यतिर लगातार काम अगाडि बढ्दा '${ao.form} 가다' र विगतदेखि अहिलेसम्म चल्दा '${ao.form} 오다' भनिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("앞으로도 $objKo${ao.form} 갈게요.", "अब पनि $objNe${verb.neWhile} जानेछु।", "I'll keep ${verb.enIng}$objTailEn going forward."),
                        ex("지금까지 잘 ${ao.form} 왔어요.", "अहिलेसम्म राम्ररी ${verb.neWhile} आएँ।", "I've kept ${verb.enIng} well so far.")
                    )
                )
            }

            // 107. V/A + 기도 하다
            107 -> {
                val form = "${stem}기도 해요"
                make(
                    form, "${verb.neBase} पनि गर्छु / हुन्छ", "also $shortBaseEn (sometimes)",
                    listOf("${verb.dictionary} → $stem", "$stem + 기도 해요 = $form"),
                    "'-기' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "अरू कुरासँगै कहिलेकाहीँ यो पनि हुन्छ/गर्छु भन्न '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "밤에는 ${verb.objKo} $form." else "가끔 $objKo$form.", if (isAdj) "राति ${verb.objNe} ${verb.nePresPlain} पनि हुन्छ।" else "कहिलेकाहीँ $objNe${verb.nePresPolite} पनि।", "It also ${verb.enThird} sometimes."),
                        ex("그럴 때 $form.", "त्यस्तो बेला ${verb.nePresPolite} पनि।", "At times, I also $shortBaseEn.")
                    )
                )
            }

            // 108. V + (으)ㄹ 뻔했다
            108 -> {
                if (isAdj) return null
                val form = "${futL.form} 뻔했어요"
                make(
                    form, "झण्डै ${verb.nePast}", "almost ${verb.enPast}",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "झण्डै त्यस्तो भइहालेको थियो तर भाग्यले जोगियो भन्न '$form' बोलिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("실수로 $objKo$form.", "गल्तीले झण्डै $objNe${verb.nePast}।", "I almost ${verb.enPast}$objTailEn by mistake."),
                        ex("진짜 큰일 날 뻔— $form.", "साँच्चै झण्डै ${verb.nePast}।", "I really almost ${verb.enPast}.")
                    )
                )
            }

            // 109. V + (으)ㄹ 걸 그랬다
            109 -> {
                if (isAdj) return null
                val form = "${futL.form} 걸 그랬어요"
                make(
                    form, "${verb.neBase} पर्ने थियो (पछुतो)", "I should have ${verb.enPastPart}",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "पहिले नगरेको वा नगर्नु पर्ने कुरा गरेकाले पछुतो लाग्दा '$form' बोलिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("미리 $objKo$form.", "पहिले नै $objNe${verb.neBase} पर्ने थियो।", "I should have ${verb.enPastPart}$objTailEn earlier."),
                        ex("그때 그냥 $form.", "त्यसबेला बरु ${verb.neBase} पर्ने थियो।", "I should have just ${verb.enPastPart} back then.")
                    )
                )
            }

            // 110. V + (으)ㄴ 채로
            110 -> {
                if (isAdj) return null
                val form = "${modN.form} 채로"
                make(
                    form, "${verb.neModPast} अवस्थामै", "while still ${verb.enPastPart}",
                    modN.steps + "$form",
                    modN.whyRuleNe,
                    "एउटा कामको अवस्था नहटाईकनै अर्को काम गर्दा '$form' प्रयोग हुन्छ।",
                    modN.isIrregularChange,
                    listOf(
                        ex("$objKo$form 잠들었어요.", "$objNe${verb.neModPast} अवस्थामै निदाएँ।", "I fell asleep while still ${verb.enPastPart}$objTailEn."),
                        ex("그대로 $form 있었어요.", "जस्ताको तस्तै ${verb.neModPast} अवस्थामै थिएँ।", "It stayed just as it was.")
                    )
                )
            }

            // 111. V/A + (으)ㄴ/는/(으)ㄹ 것 같다
            111 -> {
                val form = "${modPres.form} 것 같아요"
                make(
                    form, "${verb.nePresPlain} जस्तो लाग्छ", "it seems to $shortBaseEn / I think",
                    modPres.steps + "$form (भूत: ${modN.form} 것 같아요, भविष्य: ${futL.form} 것 같아요)",
                    modPres.whyRuleNe,
                    "आफ्नो नरम विचार वा अनुमान बताउँदा कोरियनमा सबैभन्दा बढी प्रयोग हुने संरचना '$form' हो।",
                    modPres.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "오늘 ${verb.objKo} $form." else "지금 $objKo$form.", if (isAdj) "आज ${verb.objNe} ${verb.nePresPlain} जस्तो छ।" else "अहिले $objNe${verb.nePresPlain} जस्तो छ।", "I think it ${verb.enThird}."),
                        ex("내일은 ${futL.form} 것 같아요.", "भोलि ${verb.neFuture} जस्तो लाग्छ।", "I think it will $shortBaseEn tomorrow.")
                    )
                )
            }

            // 112. V/A + (으)ㄴ/는 편이다
            112 -> {
                val form = "${modPres.form} 편이에요"
                make(
                    form, "प्रायः ${verb.nePresPolite} / त्यस्तो खालको", "tend to $shortBaseEn",
                    modPres.steps + "$form",
                    modPres.whyRuleNe,
                    "कुनै कुरा स्पष्ट हो भन्नुको सट्टा 'त्यो पक्षतिर पर्छ / प्रायः यस्तै हुन्छ' भन्न '$form' प्रयोग गरिन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "이 지역은 ${verb.objKo} $form." else "저는 자주 $objKo$form.", if (isAdj) "यो ठाउँमा ${verb.objNe} ${verb.nePresPlain} खालको छ।" else "म प्रायः $objNe${verb.neFutureStem} खालको छु।", "It tends to $shortBaseEn."),
                        ex("요즘 자주 $form.", "आजभोलि प्रायः ${verb.nePresPolite}।", "Generally it's on the $shortBaseEn side.")
                    )
                )
            }

            // 113. A + 아/어 보이다 (adjectives only!)
            113 -> {
                if (isVerb) return null
                val form = "${ao.form} 보여요"
                make(
                    form, "${verb.neBase.removeSuffix(" हुन")} देखिन्छ", "looks $shortBaseEn",
                    ao.steps + "$form ('보이다' = देखिनु)",
                    ao.whyRuleNe,
                    "हेरेर वा अनुहार/वातावरण देखेर 'यस्तो देखिन्छ' भन्न विशेषणमा '$form' लगाइन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("${verb.objKo} 정말 $form.", "${verb.objNe} साँच्चै ${verb.neBase.removeSuffix(" हुन")} देखिन्छ।", "${verb.objEn.replaceFirstChar { it.uppercase() }} really looks ${shortBaseEn.removePrefix("be ")}."),
                        ex("오늘은 좀 $form.", "आज अलि ${verb.neBase.removeSuffix(" हुन")} देखिन्छ।", "It looks a bit ${shortBaseEn.removePrefix("be ")} today.")
                    )
                )
            }

            // 114. V/A + (으)ㄴ가/나 보다
            114 -> {
                val form = if (isAdj) "${modN.form}가 봐요" else "${stem}나 봐요"
                make(
                    form, "${verb.nePresPlain} जस्तो छ (देखेर)", "I guess $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "अनुमान रूप: $form"),
                    if (isAdj) "विशेषणमा '-(으)ㄴ가 보다' जोडिन्छ।" else "क्रियामा '-나 보다' जोडिन्छ।",
                    "कुनै संकेत देखेर वा सुनेर 'यस्तो रहेछ जस्तो छ' भनी अनुमान गर्दा '$form' भनिन्छ।",
                    isAdj && modN.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} 많이 $form." else "친구가 지금 $objKo$form.", if (isAdj) "${verb.objNe} धेरै ${verb.nePresPlain} जस्तो छ।" else "साथी अहिले $objNe${verb.nePresPlain} जस्तो छ।", "I guess it ${verb.enThird}."),
                        ex("밖을 보니 $form.", "बाहिर हेर्दा ${verb.nePresPlain} जस्तो छ।", "Seeing that, I guess it ${verb.enThird}.")
                    )
                )
            }

            // 115. V/A + (으)ㄴ/는 모양이다
            115 -> {
                val form = "${modPres.form} 모양이에요"
                make(
                    form, "${verb.nePresPlain} रहेछ जस्तो लाग्छ", "it appears that $shortBaseEn",
                    modPres.steps + "$form",
                    modPres.whyRuleNe,
                    "देखेको वा सुनेको प्रमाणका आधारमा अनुमान सुनाउँदा '$form' प्रयोग हुन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form." else "$objKo$form.", "${verb.objNe} ${verb.nePresPlain} जस्तो देखिन्छ।", "It appears that it ${verb.enThird}."),
                        ex("아직 $form.", "अझै ${verb.nePresPlain} जस्तो छ।", "It seems to still $shortBaseEn.")
                    )
                )
            }

            // 116. V/A + (으)ㄴ/는 듯하다
            116 -> {
                val form = "${modPres.form} 듯해요"
                make(
                    form, "${verb.nePresPlain} झैं लाग्छ", "it seems as if $shortBaseEn",
                    modPres.steps + "$form",
                    modPres.whyRuleNe,
                    "'-것 같다' भन्दा अलि साहित्यिक वा शिष्ट ढंगले अनुमान जनाउन '$form' प्रयोग हुन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form." else "$objKo$form.", "${verb.nePresPlain} झैं लाग्छ।", "It seems to $shortBaseEn."),
                        ex("조금씩 $form.", "बिस्तारै ${verb.nePresPlain} झैं छ।", "Little by little it seems to $shortBaseEn.")
                    )
                )
            }

            // 117. V + (으)ㄹ 만하다
            117 -> {
                if (isAdj || verb.id == "not_know") return null
                val form = "${futL.form} 만해요"
                make(
                    form, "${verb.neBase} लायक छ", "worth ${verb.enIng}",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "अरूलाई सिफारिस गर्न लायक वा गर्न योग्य काम बताउन '$form' प्रयोग गरिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("$objKo$form.", "$objNe${verb.neBase} लायक छ।", "It's worth ${verb.enIng}$objTailEn."),
                        ex("꼭 한번 $form.", "एकपटक पक्कै ${verb.neBase} लायक छ।", "It's definitely worth ${verb.enIng} once.")
                    )
                )
            }

            // 118. V/A + (으)ㄹ걸요
            118 -> {
                val form = "${futL.form}걸요"
                make(
                    form, "${verb.neFuture} होला नि", "probably $shortBaseEn",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "अर्को व्यक्तिको विचार भन्दा अलि फरक वा नरम अनुमान दिँदा '$form' बोलिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "내일은 ${verb.objKo} $form." else "지금쯤 $objKo$form.", if (isAdj) "भोलि ${verb.objNe} ${verb.neFuture} होला नि।" else "अहिलेसम्म $objNe${verb.neFuture} होला नि।", "It'll probably $shortBaseEn."),
                        ex("생각보다 $form.", "सोचेभन्दा ${verb.neFuture} होला नि।", "It probably will $shortBaseEn more than you think.")
                    )
                )
            }

            // 119. V/A + (으)ㄹ 텐데
            119 -> {
                val form = "${futL.form} 텐데"
                make(
                    form, "${verb.neFuture} होला, तर...", "it's probably $shortBaseEn, so...",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "कुनै कुरा पक्कै त्यस्तो होला भन्ने अनुमानसँगै चिन्ता वा सुझाव जोड्दा '$form' प्रयोग हुन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 괜찮을까요?" else "바빠서 $form 도와드릴까요?", if (isAdj) "${verb.objNe} ${verb.neFuture} होला, ठीक हुन्छ कि?" else "${verb.neFuture} होला, सहयोग गरौं कि?", "It will probably $shortBaseEn—is that okay?"),
                        ex("많이 $form 조심하세요.", "धेरै ${verb.neFuture} होला, होसियार हुनुहोस्।", "It'll likely $shortBaseEn, so take care.")
                    )
                )
            }

            // 120. V/A + (으)ㄹ 줄 알았다
            120 -> {
                val form = "${futL.form} 줄 알았어요"
                make(
                    form, "${verb.neFuture} सोचेको थिएँ", "I thought it would $shortBaseEn",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "मैले त्यस्तो होला/गर्ला भनी सोचेको थिएँ तर वास्तवमा त्यस्तो भएन भन्न '$form' बोलिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "오늘 ${verb.objKo} $form." else "벌써 $objKo$form.", if (isAdj) "आज ${verb.objNe} ${verb.neFuture} सोचेको थिएँ।" else "पहिले नै $objNe${verb.neFuture} सोचेको थिएँ।", "I thought it would $shortBaseEn."),
                        ex("금방 $form.", "तुरुन्तै ${verb.neFuture} सोचेको थिएँ।", "I expected it to $shortBaseEn right away.")
                    )
                )
            }

            // 121. V/A + (으)ㄴ/는 척하다
            121 -> {
                val form = "${modPres.form} 척해요"
                make(
                    form, "${verb.neFutureStem} नाटक गर्छ", "pretends to $shortBaseEn",
                    modPres.steps + "$form",
                    modPres.whyRuleNe,
                    "वास्तवमा त्यस्तो नभए पनि भएको वा गरेको बहाना/नाटक गर्दा '$form' प्रयोग हुन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex("$objKo$form.", "$objNe${verb.neFutureStem} नाटक गर्छ।", "He pretends to $shortBaseEn$objTailEn."),
                        ex("일부러 $form.", "जानीजानी ${verb.neFutureStem} नाटक गर्छ।", "She intentionally pretends to $shortBaseEn.")
                    )
                )
            }

            // 122. V/A + 다고 하다
            122 -> {
                val r = HangulMorphology.attachDago(verb)
                make(
                    r.form, "${verb.nePresPlain} भनेर भन्छ", "says that $shortBaseEn",
                    r.steps, r.whyRuleNe,
                    "अरूले भनेको सामान्य कथन सुनाउँदा (अप्रत्यक्ष कथन) '${r.form}' प्रयोग गरिन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "뉴스에서 ${verb.objKo} ${r.form}." else "친구가 $objKo${r.form}.", if (isAdj) "समाचारमा ${verb.objNe} ${verb.nePresPlain} भन्छ।" else "साथीले $objNe${verb.nePresPlain} भन्छ।", "They say that it ${verb.enThird}."),
                        ex("다들 ${plain.form}고 해요.", "सबैले ${verb.nePresPlain} भनेर भन्छन्।", "Everyone says that it ${verb.enThird}.")
                    )
                )
            }

            // 123. V + (으)라고 하다
            123 -> {
                if (isAdj || !verb.allowsImperative) return null
                val r = HangulMorphology.attachEu(verb, "라고 해요", "으라고 해요", dropRieul = false, "आदेश उद्धरण")
                make(
                    r.form, "${verb.neImpPolite} भनेर भन्नुभयो", "told someone to $shortBaseEn",
                    r.steps, r.whyRuleNe,
                    "कसैको आदेश वा अनुरोध अरूलाई सुनाउँदा '${r.form}' प्रयोग गरिन्छ।",
                    r.isIrregularChange,
                    listOf(
                        ex("선생님이 $objKo${r.form}.", "शिक्षकले $objNe${verb.neImpPolite} भनेर भन्नुभयो।", "The teacher told us to $shortBaseEn$objTailEn."),
                        ex("빨리 ${r.form}.", "चाँडै ${verb.neImpPolite} भनेर भन्नुभयो।", "They told me to $shortBaseEn quickly.")
                    )
                )
            }

            // 124. V + 자고 하다
            124 -> {
                if (isAdj || !verb.allowsImperative) return null
                val form = "${stem}자고 해요"
                make(
                    form, "${verb.neSuggest} भनेर भन्छ", "suggests we $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 자고 해요 = $form"),
                    "'-자고' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "कसैले 'सँगै गरौं' भनी राखेको प्रस्ताव अरूलाई सुनाउँदा '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("친구가 $objKo$form.", "साथीले $objNe${verb.neSuggest} भनेर भन्छ।", "My friend suggests we $shortBaseEn$objTailEn."),
                        ex("같이 $form.", "सँगै ${verb.neSuggest} भनेर भन्नुभयो।", "They suggested we $shortBaseEn together.")
                    )
                )
            }

            // 125. V/A + 냐고 하다
            125 -> {
                val form = "${stem}냐고 해요"
                make(
                    form, "${verb.nePresPlain}? भनेर सोध्छ", "asks if $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 냐고 해요 = $form"),
                    "'-냐고' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन (विशेषणमा '-(으)냐고' पनि हुन्छ)।",
                    "अरूले सोधेको प्रश्न उद्धरण गरेर सुनाउँदा '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form." else "$objKo$form.", if (isAdj) "${verb.objNe} ${verb.nePresPlain}? भनेर सोध्नुहुन्छ।" else "$objNe${verb.nePresPlain}? भनेर सोध्नुहुन्छ।", "They ask if it ${verb.enThird}."),
                        ex("언제 $form.", "कहिले ${verb.nePresPlain}? भनेर सोध्नुहुन्छ।", "They ask when you $shortBaseEn.")
                    )
                )
            }

            // 126. V/A + 대요/래요/재요/냬요
            126 -> {
                val form = "${plain.form.dropLast(1)}대요"
                make(
                    form, "${verb.nePresPlain} रे", "I heard $shortBaseEn",
                    plain.steps + "बोलचाल छोटो रूप: $form ('다고 해요' → '대요')",
                    "'-다고 해요' लाई बोलचालमा छोट्याएर '$form' बनाइन्छ (आदेशमा '-(으)래요', प्रस्तावमा '-재요', प्रश्नमा '-냬요')।",
                    "साथीभाइसँग सुनेको कुरा छोटकरीमा '...रे' भनी सुनाउन '$form' एकदम धेरै बोलिन्छ।",
                    plain.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "오늘 ${verb.objKo} $form." else "친구가 $objKo$form.", if (isAdj) "आज ${verb.objNe} ${verb.nePresPlain} रे।" else "साथीले $objNe${verb.nePresPlain} रे।", "I heard it ${verb.enThird}."),
                        ex("정말 $form.", "साँच्चै ${verb.nePresPlain} रे।", "Apparently it really ${verb.enThird}.")
                    )
                )
            }

            // 127. V/A + (으)ㄴ/는지
            127 -> {
                val form = neunji.form
                make(
                    form, "${verb.nePresPlain} कि (हैन)", "whether $shortBaseEn",
                    neunji.steps, neunji.whyRuleNe,
                    "वाक्यभित्र अप्रत्यक्ष प्रश्न ('...कि होइन / के गर्छ') राख्न '$form' प्रयोग गरिन्छ।",
                    neunji.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "오늘 ${verb.objKo} $form 궁금해요." else "언제 $objKo$form 궁금해요.", if (isAdj) "आज ${verb.objNe} ${verb.nePresPlain} कि भन्ने जिज्ञासा छ।" else "कहिले $objNe${verb.nePresPlain} भन्ने जिज्ञासा छ।", "I wonder whether it ${verb.enThird}."),
                        ex("잘 $form 보세요.", "राम्ररी ${verb.nePresPlain} कि हेर्नुहोस्।", "Check if it ${verb.enThird} well.")
                    )
                )
            }

            // 128. V/A + (으)ㄴ/는지 알다/모르다
            128 -> {
                val form = "${neunji.form} 몰라요"
                make(
                    form, "${verb.nePresPlain} कि थाहा छैन", "don't know if $shortBaseEn",
                    neunji.steps + "$form",
                    neunji.whyRuleNe,
                    "कुनै कुरा हुन्छ/छ कि छैन मलाई थाहा छ ('알아요') वा थाहा छैन ('몰라요') भन्न प्रयोग हुन्छ।",
                    neunji.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "내일 ${verb.objKo} $form." else "누가 $objKo$form.", if (isAdj) "भोलि ${verb.objNe} ${verb.nePresPlain} कि थाहा छैन।" else "कसले $objNe${verb.nePresPlain} थाहा छैन।", "I don't know if it ${verb.enThird}."),
                        ex("${neunji.form} 아세요?", "${verb.nePresPlain} कि थाहा छ?", "Do you know whether it ${verb.enThird}?")
                    )
                )
            }

            // 129. V/A + (으)ㄴ/는 (관형형)
            129 -> {
                val form = modPres.form
                val ne = if (isAdj) verb.neModPast else verb.neFutureStem
                val en = if (isAdj) "that is ${shortBaseEn.removePrefix("be ")}" else "that ${verb.enThird} / ${verb.enIng}"
                make(
                    form, ne, en,
                    modPres.steps, modPres.whyRuleNe,
                    "नामको ठीक अगाडि राखेर नामको विशेषता बताउने विशेषण रूप (modifier) '$form' हो।",
                    modPres.isIrregularChange,
                    if (isAdj) listOf(
                        ex("$form 날씨가 계속돼요.", "$ne मौसम जारी छ।", "${shortBaseEn.removePrefix("be ").replaceFirstChar { it.uppercase() }} weather continues."),
                        ex("오늘처럼 $form 날", "आजजस्तो $ne दिन", "A $shortBaseEn day like today")
                    ) else listOf(
                        ex("$form 사람", "$ne मान्छे", "The person who ${verb.enThird}"),
                        ex("매일 $objKo$form 시간", "हरेक दिन $objNe$ne समय", "Time spent ${verb.enIng}$objTailEn daily")
                    )
                )
            }

            // 130. V/A + (으)ㄴ/는 것
            130 -> {
                val form = "${modPres.form} 것"
                make(
                    form, "${verb.neBase} कुरा / काम", "the act of ${verb.enIng}",
                    modPres.steps + "$form ('것' → बोलचालमा '거')",
                    modPres.whyRuleNe,
                    "क्रिया/विशेषणलाई नाम ('गर्ने कुरा') बनाएर वाक्यको कर्ता वा कर्म बनाउँदा '$form' प्रयोग गरिन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${form}은 싫어요." else "$objKo${form}을 좋아해요.", if (isAdj) "${verb.neBase} कुरा मलाई मन पर्दैन।" else "$objNe${verb.neBase} कुरा मन पर्छ।", if (isAdj) "I dislike ${verb.enIng}." else "I like ${verb.enIng}$objTailEn."),
                        ex("${form}이 아주 중요해요.", "${verb.neBase} कुरा धेरै महत्त्वपूर्ण छ।", "The act of ${verb.enIng} is very important.")
                    )
                )
            }

            // 131. N + 에 대해(서) — NOUN ONLY, skip!
            131 -> null

            // 132. A + 게 (adjectives only — adverbial form!)
            132 -> {
                if (isVerb) return null
                val form = "${stem}게"
                make(
                    form, "${verb.neBase.removeSuffix(" हुन")} गरी", "in a ${shortBaseEn.removePrefix("be ")} way (-ly)",
                    listOf("${verb.dictionary} → $stem", "$stem + 게 = $form (अनियमित हुँदैन)"),
                    "'-게' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन। विशेषणलाई क्रियाविशेषण (adverb) बनाउँछ।",
                    "कुनै काम कसरी गर्ने भनी बताउन विशेषणमा '$form' जोडेर क्रियाविशेषण बनाइन्छ।",
                    false,
                    listOf(
                        ex("$form 입으세요.", "${verb.neBase.removeSuffix(" हुन")} गरी लगाउनुहोस्।", "Please dress for it."),
                        ex("$form 설명해 주세요.", "${verb.neBase.removeSuffix(" हुन")} गरी बुझाइदिनुहोस्।", "Please explain it ${shortBaseEn.removePrefix("be ")}ly.")
                    )
                )
            }

            // 133. A + 아/어지다 (adjectives + recover!)
            133 -> {
                if (isVerb && verb.id != "recover") return null
                val form = "${ao.form}져요"
                make(
                    form, "${verb.neBase.removeSuffix(" हुन")} हुँदै गयो", "becomes ${shortBaseEn.removePrefix("be ")}",
                    ao.steps + "$form ('지다' = अवस्था परिवर्तन)",
                    ao.whyRuleNe,
                    "पहिलेको भन्दा अवस्था विस्तारै बदलिएर त्यस्तो हुँदै जाँदा '$form' प्रयोग गरिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("${verb.objKo} 점점 $form.", "${verb.objNe} बिस्तारै ${verb.neBase.removeSuffix(" हुन")} हुँदै गएको छ।", "${verb.objEn.replaceFirstChar { it.uppercase() }} is getting ${shortBaseEn.removePrefix("be ")}."),
                        ex("갑자기 ${ao.form}졌어요.", "अचानक ${verb.nePast}।", "It suddenly became ${shortBaseEn.removePrefix("be ")}.")
                    )
                )
            }

            // 134. V + 게 되다
            134 -> {
                if (isAdj) return null
                val form = "${stem}게 됐어요"
                make(
                    form, "${verb.neFutureStem} भयो (परिस्थितिले)", "came to / ended up ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 게 됐어요 = $form"),
                    "'-게' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "आफ्नो इच्छाभन्दा पनि परिस्थिति वा अरूको कारणले यसो हुने भयो भन्न '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex("한국에서 $objKo$form.", "कोरियामा $objNe${verb.neFutureStem} भयो।", "I ended up ${verb.enIng}$objTailEn in Korea."),
                        ex("자연스럽게 $form.", "स्वाभाविक रूपमा ${verb.neFutureStem} भयो।", "I naturally came to $shortBaseEn.")
                    )
                )
            }

            // 135. V + 이/히/리/기 (피동사) — verified lexical passives only!
            135 -> {
                val pKo = verb.passiveKo ?: return null
                val pNe = verb.passiveNe ?: return null
                val pEn = verb.passiveEn ?: return null
                make(
                    pKo, pNe, pEn,
                    listOf("${verb.dictionary} (मूल क्रिया)", "निश्चित कर्मवाच्य क्रिया (피동사): $pKo"),
                    "यो शब्दकोशमा स्थिर भएको कर्मवाच्य (passive) रूप हो; सबै क्रियामा यो प्रत्यय एउटै हुँदैन।",
                    "कर्मावाच्य — काम गर्ने मान्छे भन्दा काम प्राप्त गर्ने वस्तुलाई जोड दिँदा '$pKo' ($pNe) प्रयोग हुन्छ।",
                    true,
                    listOf(
                        ex("이곳에서 $pKo.", "यहाँ $pNe।", "Here it tends $pEn."),
                        ex("아까 $pKo.", "अघि $pNe।", "It happened $pEn earlier.")
                    )
                )
            }

            // 136. A + 아/어하다 (adjectives only!)
            136 -> {
                if (isVerb) return null
                val form = "${ao.form}해요"
                make(
                    form, "${verb.neBase.removeSuffix(" हुन")} महसुस गर्छ", "feels ${shortBaseEn.removePrefix("be ")} (3rd person)",
                    ao.steps + "$form ('하다' → तेस्रो पुरुष भावना)",
                    ao.whyRuleNe,
                    "अरू व्यक्तिको अनुभूति बताउँदा विशेषणमा सिधै नभनी '-아/어하다' जोडेर क्रिया बनाइन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("친구가 많이 $form.", "साथीलाई धेरै ${verb.neBase.removeSuffix(" हुन")} महसुस हुन्छ।", "My friend feels very ${shortBaseEn.removePrefix("be ")}."),
                        ex("아이들이 $form.", "बच्चाहरूलाई ${verb.neBase.removeSuffix(" हुन")} लाग्छ।", "The children feel ${shortBaseEn.removePrefix("be ")}.")
                    )
                )
            }

            // 137. V/A + 하여 (formal literary form of 하다 verbs only!)
            137 -> {
                if (verb.irregularType != VerbIrregularType.HADA) return null
                val form = "${stem.dropLast(1)}하여"
                make(
                    form, "${verb.neBecause} (औपचारिक लेखन)", "by ${verb.enIng} (formal written)",
                    listOf("${verb.dictionary} → $stem", "하 + 여 = 하여 → $form"),
                    "'하다' क्रियाको पुरानो/औपचारिक लिखित रूप '하여' हो (बोलचालमा '해')।",
                    "समाचार, सरकारी सूचना, रिपोर्ट र औपचारिक पत्रमा '해' को सट्टा '$form' लेखिन्छ।",
                    false,
                    listOf(
                        ex("열심히 $form 좋은 결과를 얻었습니다.", "मेहनतले ${verb.neBecause} राम्रो नतिजा प्राप्त भयो।", "By ${verb.enIng} hard, good results followed."),
                        ex("$objKo$form 진행합니다.", "$objNe${verb.neBecause} अगाडि बढाइन्छ।", "We proceed by ${verb.enIng}$objTailEn.")
                    )
                )
            }

            // 138. V/A + (으)ㄴ/는데요
            138 -> {
                val form = "${neunde.form}요"
                make(
                    form, "${verb.nePresPolite} नि / ...छ नि", "$shortBaseEn, actually / you see",
                    neunde.steps + "$form",
                    neunde.whyRuleNe,
                    "वाक्यको अन्त्यमा नरम भाव, आश्चर्य वा सुन्नेको प्रतिक्रिया पर्खने संकेत दिन '$form' बोलिन्छ।",
                    neunde.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "오늘 ${verb.objKo} $form." else "지금 $objKo$form.", if (isAdj) "आज ${verb.objNe} ${verb.nePresPolite} नि।" else "अहिले $objNe${verb.nePresPolite} नि।", "Actually, it ${verb.enThird}."),
                        ex("생각보다 $form.", "सोचेभन्दा ${verb.nePresPolite} नि।", "It ${verb.enThird} more than expected.")
                    )
                )
            }

            // 139. V/A + 지요 / 죠
            139 -> {
                val form = "${stem}죠"
                make(
                    form, "${verb.nePresPolite} हैन? / हो नि?", "$shortBaseEn, right?",
                    listOf("${verb.dictionary} → $stem", "$stem + 지요 → छोटो रूप: $form"),
                    "'-지요/죠' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "सुन्ने व्यक्तिसँग सहमति वा पुष्टि खोज्दा '...हैन?' को भावमा '$form' बोलिन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form?" else "자주 $objKo$form?", if (isAdj) "${verb.objNe} ${verb.nePresPolite}, हैन?" else "प्रायः $objNe${verb.nePresPolite}, हैन?", "It ${verb.enThird}, right?"),
                        ex("그럼요, $form.", "पक्कै पनि, ${verb.nePresPolite} नि।", "Of course, right?")
                    )
                )
            }

            // 140. V/A + 잖아요
            140 -> {
                val form = "${stem}잖아요"
                make(
                    form, "${verb.nePresPolite} नि, थाहा छ", "you know $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 잖아요 = $form"),
                    "'-잖아요' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "सुन्नेलाई पहिले नै थाहा भएको कुरा सम्झाउँदा '$form' बोलिन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "요즘 ${verb.objKo} $form." else "제가 매일 $objKo$form.", if (isAdj) "आजभोलि ${verb.objNe} ${verb.nePresPolite} नि, थाहा छ।" else "म हरेक दिन $objNe${verb.nePresPolite} नि, थाहा छ।", "You know it ${verb.enThird}."),
                        ex("원래 $form.", "पहिले नै ${verb.nePresPolite} नि।", "As you know, it ${verb.enThird}.")
                    )
                )
            }

            // 141. V/A + (는)구나 / (는)군요
            141 -> {
                val form = if (isAdj) "${stem}군요" else "${modPres.form}군요"
                make(
                    form, "${verb.nePresPlain} पो रहेछ!", "oh, I see it ${verb.enThird}!",
                    if (isAdj) listOf("${verb.dictionary} → $stem", "$stem + 군요 = $form") else modPres.steps + "$form",
                    if (isAdj) "विशेषणमा सिधै '-군요' जोडिन्छ।" else "क्रियामा '-는군요' (ㄹ-लोप हुन्छ) जोडिन्छ।",
                    "नयाँ कुरा भर्खरै थाहा पाएर छक्क पर्दा वा महसुस गर्दा '$form' भनिन्छ।",
                    !isAdj && modPres.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "아, ${verb.objKo} $form!" else "아, $objKo$form!", "ओहो, ${verb.objNe} ${verb.nePresPlain} पो रहेछ!", "Oh, I see it ${verb.enThird}!"),
                        ex("정말 $form!", "साँच्चै ${verb.nePresPlain} रहेछ!", "Oh, it really ${verb.enThird}!")
                    )
                )
            }

            // 142. V/A + 기는요
            142 -> {
                val form = "${stem}기는요"
                make(
                    form, "कहाँ ${verb.neBase}, होइन नि", "not at all (polite denial)",
                    listOf("${verb.dictionary} → $stem", "$stem + 기는요 = $form"),
                    "'-기는요' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "कसैको प्रशंसा वा भनाइलाई विनम्र रूपमा 'कहाँ हुनु, त्यस्तो होइन' भन्दा '$form' बोलिन्छ।",
                    false,
                    listOf(
                        ex("아이고, $form.", "अरे, कहाँ हुनु, त्यस्तो होइन।", "Oh no, not at all."),
                        ex("$form, 아직 멀었어요.", "कहाँ हुनु, अझै टाढा छ।", "Not at all, I still have far to go.")
                    )
                )
            }

            // 143. V/A + 더니
            143 -> {
                val form = "${stem}더니"
                make(
                    form, "${verb.nePastPlain}, अनि/तर...", "I noticed $shortBaseEn, and then...",
                    listOf("${verb.dictionary} → $stem", "$stem + 더니 = $form"),
                    "'-더니' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "आफैंले पहिले देखेको/अनुभव गरेको कुराबाट अर्को परिवर्तन आउँदा '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "아침에 ${verb.objKo} $form 지금은 괜찮네요." else "친구가 $objKo$form 쉬었어요.", "बिहान ${verb.nePastPlain}, अनि अहिले ठीक छ।", "I saw it ${verb.enPast}, and then it changed."),
                        ex("잠시 $form 멈췄어요.", "एकछिन ${verb.nePastPlain} अनि रोकियो।", "It ${verb.enPast} briefly and then stopped.")
                    )
                )
            }

            // 144. V/A + 던
            144 -> {
                val form = "${stem}던"
                make(
                    form, "${verb.neModPast} (पहिले)", "used to $shortBaseEn / was ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 던 = $form"),
                    "'-던' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "विगतमा दोहोरिरहने बानी वा अधुरो रहेको काम सम्झेर नामको विशेषता बताउन '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("자주 $objKo$form 곳이에요.", "प्रायः $objNe${verb.neModPast} ठाउँ हो।", "It's a place where I used to $shortBaseEn$objTailEn."),
                        ex("어릴 때 $form 기억이 나요.", "बाल्यकालमा ${verb.neModPast} याद आउँछ।", "I remember when I used to $shortBaseEn.")
                    )
                )
            }

            // 145. V/A + 더군요
            145 -> {
                val form = "${stem}더군요"
                make(
                    form, "${verb.nePastPlain} रहेछ (अनुभव)", "I noticed it ${verb.enPast}!",
                    listOf("${verb.dictionary} → $stem", "$stem + 더군요 = $form"),
                    "'-더군요' व्यञ्जनबाट सुरु भएकाले धातु बदलिँदैन।",
                    "आफैंले पहिले प्रत्यक्ष देखेको वा भोगेको अनुभव सम्झेर विस्मय व्यक्त गर्दा '$form' भनिन्छ।",
                    false,
                    listOf(
                        ex(if (isAdj) "직접 가 보니 ${verb.objKo} $form." else "직접 해 보니 잘 $form.", "आफैं अनुभव गर्दा ${verb.nePastPlain} रहेछ।", "When I experienced it, it really ${verb.enPast}!"),
                        ex("정말 $form.", "साँच्चै ${verb.nePastPlain} रहेछ।", "I noticed it really ${verb.enPast}!")
                    )
                )
            }

            // 146. V/A + 다시피
            146 -> {
                val form = "${stem}다시피"
                make(
                    form, "${verb.neModPast} जस्तै", "as you can see / almost $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 다시피 = $form"),
                    "'-다시피' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "'तपाईंलाई थाहा भएझैं' वा 'लगभग त्यस्तै गरी' भन्न '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex("보시다시피, $form 같아요.", "तपाईंले देख्नुभएझैं ${verb.neModPast} जस्तै छ।", "As you see, it's practically ${verb.enPastPart}."),
                        ex("매일 $form 살아요.", "हरेक दिन ${verb.neModPast} जस्तै बिताउँछु।", "I practically $shortBaseEn every day.")
                    )
                )
            }

            // 147. V/A + (으)ㄴ/는 대신에
            147 -> {
                val form = "${modPres.form} 대신에"
                make(
                    form, "${verb.neBase}को सट्टामा", "instead of ${verb.enIng}",
                    modPres.steps + "$form",
                    modPres.whyRuleNe,
                    "एउटा कामको सट्टा अर्को काम छान्दा वा बदलामा गर्दा '$form' प्रयोग हुन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex("$objKo$form 다른 걸 했어요.", "$objNe${verb.neBase}को सट्टामा अर्को गरें।", "Instead of ${verb.enIng}$objTailEn, I did something else."),
                        ex("조금 $form 시간을 아꼈어요.", "बरु ${verb.neBase}को सट्टामा समय बचाएँ।", "I saved time instead of ${verb.enIng}.")
                    )
                )
            }

            // 148. V/A + (으)ㄹ 뿐만 아니라
            148 -> {
                val form = "${futL.form} 뿐만 아니라"
                make(
                    form, "${verb.neBase} मात्र होइन", "not only $shortBaseEn, but also",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "एक मात्र होइन, अझ अर्को पनि गुण वा काम थप्दा '$form' प्रयोग हुन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 바람도 강해요." else "$objKo$form 잘 정리도 해요.", "त्यो मात्र होइन, अझ अरू पनि छ।", "Not only does it $shortBaseEn, there's more."),
                        ex("혼자 $form 같이도 해요.", "एक्लै मात्र होइन, सँगै पनि गर्छु।", "Not only alone, also together.")
                    )
                )
            }

            // 149. V/A + (으)ㄴ/는 데다가
            149 -> {
                val form = "${modPres.form} 데다가"
                make(
                    form, "${verb.neBase}का साथै", "in addition to ${verb.enIng}",
                    modPres.steps + "$form",
                    modPres.whyRuleNe,
                    "एउटै प्रकृतिको अर्को सकारात्मक वा नकारात्मक कुरा थप्दा '$form' प्रयोग गरिन्छ।",
                    modPres.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "${verb.objKo} $form 시간도 없어요." else "$objKo$form 운동도 해요.", "${verb.neBase}का साथै अरू पनि थपिन्छ।", "On top of ${verb.enIng}, there's even more."),
                        ex("자주 $form 재미도 있어요.", "प्रायः ${verb.neBase}का साथै रमाइलो पनि छ।", "In addition to ${verb.enIng}, it's fun.")
                    )
                )
            }

            // 150. V/A + (으)ㄹ 정도로
            150 -> {
                val form = "${futL.form} 정도로"
                make(
                    form, "${verb.neFutureStem} हदसम्म", "to the extent that $shortBaseEn",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "कुनै कुरा कति धेरै वा गम्भीर छ भन्ने हद देखाउन '$form' प्रयोग गरिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex(if (isAdj) "정말 $form 많이 변했어요." else "지칠 $form 열심히 했어요.", "${verb.neFutureStem} हदसम्म भयो।", "To the extent that it ${verb.enThird}."),
                        ex("모두 놀랄 $form.", "सबै छक्क पर्ने हदसम्म।", "So much that it'll $shortBaseEn.")
                    )
                )
            }

            // 151. V/A + (으)ㄹ 뿐이다
            151 -> {
                val form = "${futL.form} 뿐이에요"
                make(
                    form, "${verb.nePresPolite} मात्र हो", "only $shortBaseEn; nothing more",
                    futL.steps + "$form",
                    futL.whyRuleNe,
                    "यत्ति मात्र हो, अरू केही होइन भन्ने सीमित भाव देखाउन '$form' प्रयोग गरिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("저는 그냥 $objKo$form.", "म त खाली $objNe${verb.nePresPolite} मात्र हो।", "I'm just ${verb.enIng}$objTailEn, that's all."),
                        ex("조금 $form.", "अलिकति ${verb.nePresPlain} मात्र हो।", "It's just ${verb.enIng}, nothing more.")
                    )
                )
            }

            // 152. V + 고 있었다
            152 -> {
                if (isAdj) return null
                val form = "${stem}고 있었어요"
                make(
                    form, "${verb.neGerund} थिएँ", "was ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 고 있었어요 = $form"),
                    "'-고' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "विगतको कुनै निश्चित समयमा काम चलिरहेको थियो (भूत अपूर्ण) भन्न '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("어제 그 시간에 $objKo$form.", "हिजो त्यतिबेला $objNe${verb.neGerund} थिएँ।", "I was ${verb.enIng}$objTailEn at that time yesterday."),
                        ex("전화가 왔을 때 $form.", "फोन आउँदा ${verb.neGerund} थिएँ।", "I was ${verb.enIng} when you called.")
                    )
                )
            }

            // 153. V/A + 았/었었다
            153 -> {
                val form = "${past.form}었어요"
                make(
                    form, "${verb.neModPast} थियो (पहिले)", "had ${verb.enPastPart}",
                    past.steps + "$form (पूर्ण भूतकाल — अहिले अवस्था बदलिएको)",
                    past.whyRuleNe + " '었' थपिँदा पहिले त्यस्तो थियो तर अहिले बदलिएको भाव आउँछ।",
                    "विगतमा भएको तर अहिले सकिइसकेको/बदलिसकेको घटना बताउँदा '$form' प्रयोग हुन्छ।",
                    past.isIrregularChange,
                    listOf(
                        ex("예전에 $objKo$form.", "पहिले $objNe${verb.neModPast} थिएँ।", "I had ${verb.enPastPart}$objTailEn in the past."),
                        ex("작년에는 정말 $form.", "गत वर्ष साँच्चै ${verb.neModPast} थियो।", "Last year it really had ${verb.enPastPart}.")
                    )
                )
            }

            // 154. V + 고 있을 것이다
            154 -> {
                if (isAdj) return null
                val form = "${stem}고 있을 거예요"
                make(
                    form, "${verb.neGerund} हुनेछु", "will be ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 고 있을 거예요 = $form"),
                    "'-고' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "भविष्यको कुनै निश्चित बेला काम चलिरहेको हुनेछ (भविष्य अपूर्ण) भन्न '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex("내일 이맘때 $objKo$form.", "भोलि यही बेला $objNe${verb.neGerund} हुनेछु।", "This time tomorrow, I'll be ${verb.enIng}$objTailEn."),
                        ex("그때쯤이면 $form.", "त्यतिबेलासम्म ${verb.neGerund} हुनेछु।", "By then I'll be ${verb.enIng}.")
                    )
                )
            }

            // 155. V/A + 았/었을 것이다
            155 -> {
                val form = "${past.form}을 거예요"
                make(
                    form, "${verb.neModPast} हुनेछ / होला", "will have ${verb.enPastPart} / must have",
                    past.steps + "$form (भूत अनुमान / भविष्य पूर्ण)",
                    past.whyRuleNe,
                    "पहिले नै भइसक्यो होला भन्ने अनुमान वा भविष्यमा भइसकेको हुनेछ भन्न '$form' प्रयोग गरिन्छ।",
                    past.isIrregularChange,
                    listOf(
                        ex("이미 $objKo$form.", "पहिले नै $objNe${verb.neModPast} होला।", "It must have already ${verb.enPastPart}."),
                        ex("내일 저녁이면 $form.", "भोलि साँझसम्म ${verb.neModPast} हुनेछ।", "By tomorrow evening, it'll have ${verb.enPastPart}.")
                    )
                )
            }

            // 156. V/A + 나요? / (으)ㄴ가요?
            156 -> {
                val isItdaEopda = stem.endsWith("있") || stem.endsWith("없")
                val stemNoRieul = if (HangulMorphology.isRieulEnding(stem)) {
                    HangulMorphology.replaceLastJong(stem, 0)
                } else stem
                val useNayo = isVerb || isItdaEopda
                val form = if (useNayo) "${stemNoRieul}나요?" else "${modN.form}가요?"
                val steps = if (useNayo) {
                    if (stemNoRieul != stem) {
                        listOf("${verb.dictionary} → $stem", "ㄹ लोप ('ㄴ' अगाडि): $stem → $stemNoRieul", "$stemNoRieul + 나요? = $form")
                    } else {
                        listOf("${verb.dictionary} → $stem", "$stem + 나요? = $form")
                    }
                } else {
                    modN.steps + "$form ('-(으)ㄴ가요?' जोडियो)"
                }
                val irreg = if (useNayo) stemNoRieul != stem else modN.isIrregularChange
                make(
                    form, "${verb.nePresPolite} र? / कि?", "is/does it $shortBaseEn? (gentle)",
                    steps,
                    if (useNayo) "क्रिया वा 있다/없다 मा नरम प्रश्न सोध्न '-나요?' जोडिन्छ।" else modN.whyRuleNe + " विशेषणमा नरम प्रश्न सोध्न '-(으)ㄴ가요?' लाग्छ।",
                    "सिधा '-아/어요?' भन्दा अलि नरम र विनम्र भएर प्रश्न सोध्न '$form' प्रयोग गरिन्छ।",
                    irreg,
                    if (isAdj) listOf(
                        ex("${verb.objKo} $form", "${verb.objNe} ${verb.nePresPolite} र?", "Is ${verb.objEn} ${shortBaseEn.removePrefix("be ")}?"),
                        ex("오늘 많이 $form", "आज धेरै ${verb.nePresPolite} कि?", "Is it very ${shortBaseEn.removePrefix("be ")} today?")
                    ) else listOf(
                        ex("지금 $objKo$form", "अहिले $objNe${verb.nePresPolite} र?", "Do you $shortBaseEn$objTailEn now?"),
                        ex("보통 여기서 $form", "सामान्यतया यहाँ ${verb.nePresPolite} कि?", "Do you usually $shortBaseEn here?")
                    )
                )
            }

            // 157. V/A + (으)ㄹ 리가 없다
            157 -> {
                val form = "${futL.form} 리가 없어요"
                make(
                    form, "${verb.neFutureStem} कुरै हुँदैन / हुनै सक्दैन", "there's no way that $shortBaseEn",
                    futL.steps + "$form ('리가 없다' = सम्भव नै छैन)",
                    futL.whyRuleNe + " 'हुनै सक्दैन' भन्ने बलियो अस्वीकृति देखाउन '-(으)ㄹ 리가 없다' लाग्छ।",
                    "कुनै कुरा हुनै सक्दैन वा असम्भव छ भनी जोड दिएर भन्दा '$form' प्रयोग गरिन्छ।",
                    futL.isIrregularChange,
                    if (isAdj) listOf(
                        ex("${verb.objKo} $form.", "${verb.objNe} ${verb.neFutureStem} कुरै हुँदैन।", "There's no way ${verb.objEn} ${verb.enThird}."),
                        ex("설마 그렇게 $form.", "कतै त्यस्तो ${verb.neFutureStem} कुरै हुँदैन।", "No way it's that $shortBaseEn.")
                    ) else listOf(
                        ex("그 사람이 $objKo$form.", "उहाँले $objNe${verb.neFutureStem} कुरै हुँदैन।", "There's no way they'll $shortBaseEn$objTailEn."),
                        ex("절대 $form.", "बिल्कुलै ${verb.neFutureStem} सम्भावना छैन।", "There's no way I'll $shortBaseEn.")
                    )
                )
            }

            // 158. V + (으)ㄹ까 봐요
            158 -> {
                if (isAdj) return null
                val form = "${futL.form}까 봐요"
                make(
                    form, "${verb.neFutureStem} कि भन्ने डर छ / लाग्यो", "I'm afraid / thinking I might $shortBaseEn",
                    futL.steps + "$form ('-(으)ㄹ까 봐요' = होला कि भनेर चिन्ता/योजना)",
                    futL.whyRuleNe,
                    "कुनै कुरा होला कि भन्ने हल्का चिन्ता वा योजना सुनाउँदा '$form' प्रयोग गरिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("곧 $objKo$form.", "अब छिट्टै $objNe${verb.neFutureStem} कि जस्तो छ।", "I think I might $shortBaseEn$objTailEn soon."),
                        ex("혹시나 해서 $form.", "कतै होला कि भनेर ${verb.neFutureStem} लाग्यो।", "I'm worried it might $shortBaseEn.")
                    )
                )
            }

            // 159. V/A + (으)ㄹ까 싶다
            159 -> {
                val form = "${futL.form}까 싶어요"
                make(
                    form, "${verb.neFutureStem} कि भन्ने लाग्छ", "I wonder if / I'm thinking of ${verb.enIng}",
                    futL.steps + "$form ('-(으)ㄹ까 싶어요' = मनको सोच/अनुमान)",
                    futL.whyRuleNe,
                    "नरम तरिकाले आफ्नो सोच, अनुमान वा मनको विचार पोख्दा '$form' प्रयोग गरिन्छ।",
                    futL.isIrregularChange,
                    if (isAdj) listOf(
                        ex("오늘 ${verb.objKo} $form.", "आज ${verb.objNe} ${verb.neFutureStem} कि जस्तो लाग्छ।", "I wonder if ${verb.objEn} will $shortBaseEn today."),
                        ex("좀 $form.", "अलिकति ${verb.neFutureStem} कि भन्ने लाग्छ।", "I feel like it might $shortBaseEn.")
                    ) else listOf(
                        ex("내일 $objKo$form.", "भोलि $objNe${verb.neFutureStem} कि भन्ने सोचेको छु।", "I'm thinking of ${verb.enIng}$objTailEn tomorrow."),
                        ex("한번 $form.", "एकचोटि ${verb.neFutureStem} कि जस्तो लाग्यो।", "I'm thinking I might $shortBaseEn once.")
                    )
                )
            }

            // 160. V/A + 길래
            160 -> {
                val form = "${stem}길래"
                make(
                    form, "${verb.nePresPlain} देखेर / भएकाले", "since I noticed $shortBaseEn, (so...)",
                    listOf("${verb.dictionary} → $stem", "$stem + 길래 = $form (अनियमित हुँदैन!)"),
                    "'-길래' व्यञ्जन 'ㄱ' बाट सुरु हुने भएकाले धातु बदलिँदैन (ㄹ पनि झर्दैन)।",
                    "आफूले प्रत्यक्ष देखेको वा थाहा पाएको कारणले आफूले अर्को काम गरेको बताउँदा '$form' प्रयोग हुन्छ।",
                    false,
                    if (isAdj) listOf(
                        ex("${verb.objKo} $form 준비했어요.", "${verb.objNe} ${verb.nePresPlain} देखेर तयारी गरेँ।", "Since ${verb.objEn} ${verb.enPast}, I prepared."),
                        ex("많이 $form 그냥 갔어요.", "धेरै ${verb.nePresPlain} देखेर त्यसै गएँ।", "It seemed $shortBaseEn, so I just went.")
                    ) else listOf(
                        ex("친구가 $objKo$form 저도 따라 했어요.", "साथीले $objNe${verb.neGerund} देखेर मैले पनि गरेँ।", "Since my friend was ${verb.enIng}$objTailEn, I did too."),
                        ex("계속 $form 물어봤어요.", "लगातार ${verb.neGerund} देखेर सोधेँ।", "Since you kept ${verb.enIng}, I asked.")
                    )
                )
            }

            // 161. V/A + (으)ㄴ/는 덕분에
            161 -> {
                val form = "${modPres.form} 덕분에"
                make(
                    form, "${verb.neBase} को कारणले (राम्रो नतिजा)", "thanks to ${verb.enIng}",
                    modPres.steps + "$form ('덕분에' = सकारात्मक कारण)",
                    modPres.whyRuleNe + " राम्रो नतिजाको कारण बताउँदा '덕분에' प्रयोग हुन्छ।",
                    "कुनै काम वा गुणको कारण राम्रो नतिजा आयो भन्न '$form' प्रयोग गरिन्छ।",
                    modPres.isIrregularChange,
                    if (isAdj) listOf(
                        ex("${verb.objKo} $form 잘 끝났어요.", "${verb.objNe} ${verb.neBase} कारणले राम्ररी सकियो।", "Thanks to ${verb.objEn} being so, it ended well."),
                        ex("다행히 $form 편했어요.", "धन्न ${verb.neBase} कारणले सजिलो भयो।", "Thankfully it was comfortable.")
                    ) else listOf(
                        ex("매일 $objKo$form 늘었어요.", "हरेक दिन $objNe${verb.neBase} कारणले सुधार भयो।", "Thanks to ${verb.enIng}$objTailEn every day, I improved."),
                        ex("미리 $form 문제없었어요.", "पहिले नै ${verb.neBase} कारणले समस्या भएन।", "Thanks to ${verb.enIng} in advance, no problem.")
                    )
                )
            }

            // 162. V/A + (으)ㄴ/는 탓에
            162 -> {
                val form = "${modPres.form} 탓에"
                make(
                    form, "${verb.neBase} को कारणले (नराम्रो नतिजा)", "because of ${verb.enIng} (blame/bad result)",
                    modPres.steps + "$form ('탓에' = नकारात्मक कारण)",
                    modPres.whyRuleNe + " नराम्रो नतिजाको कारण बताउँदा '탓에' प्रयोग हुन्छ।",
                    "कुनै नकारात्मक परिणाम आउनुको कारण दोष देखाउँदै बताउँदा '$form' प्रयोग हुन्छ।",
                    modPres.isIrregularChange,
                    if (isAdj) listOf(
                        ex("${verb.objKo} $form 늦었어요.", "${verb.objNe} ${verb.neBase} कारणले ढिलो भयो।", "Because ${verb.objEn} was so, I was late."),
                        ex("너무 $form 힘들었어요.", "धेरै ${verb.neBase} कारणले गाह्रो भयो।", "It was hard because it was so $shortBaseEn.")
                    ) else listOf(
                        ex("자주 $objKo$form 실수했어요.", "धेरै $objNe${verb.neBase} कारणले गल्ती भयो।", "Because of ${verb.enIng}$objTailEn too often, I messed up."),
                        ex("갑자기 $form 계획이 바뀌었어요.", "अचानक ${verb.neBase} कारणले योजना बदलियो।", "Plans changed because of ${verb.enIng}.")
                    )
                )
            }

            // 163. V/A + (으)ㄹ 때마다
            163 -> {
                val form = "${futL.form} 때마다"
                make(
                    form, "हरेक पटक ${verb.neBase} बेला / हुँदा", "every time $shortBaseEn / whenever",
                    futL.steps + "$form ('때마다' = हरेक पटक)",
                    futL.whyRuleNe + " '때마다' ले दोहोरिने समय जनाउँछ।",
                    "जहिले-जहिले यो काम हुन्छ वा अवस्था दोहोरिन्छ भन्न '$form' प्रयोग गरिन्छ।",
                    futL.isIrregularChange,
                    if (isAdj) listOf(
                        ex("${verb.objKo} $form 생각이 나요.", "${verb.objNe} ${verb.neBase} हरेक पटक याद आउँछ।", "Whenever ${verb.objEn} ${verb.enThird}, I remember."),
                        ex("조금 $form 쉬어요.", "अलिकति ${verb.neBase} बेला आराम गर्छु।", "Every time it's $shortBaseEn, I rest.")
                    ) else listOf(
                        ex("$objKo$form 기분이 좋아요.", "$objNe${verb.neBase} हरेक पटक मन खुसी हुन्छ।", "Every time I $shortBaseEn$objTailEn, I feel good."),
                        ex("여기에 와서 $form 반가워요.", "यहाँ आएर ${verb.neBase} बेला खुसी लाग्छ।", "Whenever I $shortBaseEn here, I'm glad.")
                    )
                )
            }

            // 164. V + 다 보면
            164 -> {
                if (isAdj) return null
                val form = "${stem}다 보면"
                make(
                    form, "${verb.neGerund} गयो भने (बिस्तारै)", "if you keep ${verb.enIng}",
                    listOf("${verb.dictionary} → $stem", "$stem + 다 보면 = $form (अनियमित हुँदैन)"),
                    "'-다' व्यञ्जन 'ㄷ' बाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "एउटै काम लगातार गर्दै जाँदा अन्ततः यस्तो नतिजा आउँछ भन्न '$form' प्रयोग हुन्छ।",
                    false,
                    listOf(
                        ex("계속 $objKo$form 익숙해져요.", "लगातार $objNe${verb.neGerund} गयो भने बानी पर्छ।", "If you keep ${verb.enIng}$objTailEn, you'll get used to it."),
                        ex("매일 $form 잘하게 돼요.", "हरेक दिन ${verb.neGerund} गयो भने सिपालु भइन्छ।", "If you keep ${verb.enIng} daily, you'll get good at it.")
                    )
                )
            }

            // 165. V + 다 보니
            165 -> {
                if (isAdj) return null
                val form = "${stem}다 보니"
                make(
                    form, "${verb.neGerund} जाँदा (... भइछ)", "after ${verb.enIng} for a while, (I found)",
                    listOf("${verb.dictionary} → $stem", "$stem + 다 보니 = $form (अनियमित हुँदैन)"),
                    "'-다' व्यञ्जन 'ㄷ' बाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "काम गर्दै जाँदा पछि थाहा भएको अनुभव वा नतिजा सुनाउँदा '$form' प्रयोग गरिन्छ।",
                    false,
                    listOf(
                        ex("열심히 $objKo$form 시간이 다 갔어요.", "मेहनतले $objNe${verb.neGerund} जाँदा समय बितेछ।", "While ${verb.enIng}$objTailEn hard, time flew by."),
                        ex("계속 $form 재미있어졌어요.", "लगातार ${verb.neGerund} जाँदा रमाइलो लाग्दै गयो।", "After ${verb.enIng} for a while, it became fun.")
                    )
                )
            }

            // 166. V/A + 고요
            166 -> {
                val form = "${stem}고요"
                make(
                    form, "अनि ${verb.nePresPolite} पनि / र ... नि", "and also $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 고요 = $form (अनियमित हुँदैन)"),
                    "'-고' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन (ㄹ पनि झर्दैन)।",
                    "आफ्नो कुरा थप्दा वा अघिल्लो वाक्यमा 'अनि यो पनि...' भनी विनम्रतापूर्वक जोड्दा '$form' बोलिन्छ।",
                    false,
                    if (isAdj) listOf(
                        ex("분위기도 좋고 ${verb.objKo} $form.", "वातावरण राम्रो छ अनि ${verb.objNe} पनि ${verb.nePresPolite}।", "The mood is nice and ${verb.objEn} ${verb.enThird} too."),
                        ex("게다가 정말 $form.", "त्यसमाथि साँच्चै ${verb.nePresPolite} नि।", "And it really ${verb.enThird} as well.")
                    ) else listOf(
                        ex("저는 $objKo$form.", "अनि म $objNe${verb.nePresPolite} पनि।", "And I $shortBaseEn$objTailEn as well."),
                        ex("내일도 $form.", "भोलि पनि ${verb.nePresPolite} नि।", "And I'll $shortBaseEn tomorrow too.")
                    )
                )
            }

            // 167. V/A + 았/었어야 했는데
            167 -> {
                val form = "${ao.form}야 했는데"
                make(
                    form, "${verb.neBase} पथ्र्यो नि (पछुतो)", "should have ${verb.enPastPart}",
                    ao.steps + "$form ('았/었어야 했는데' = विगतको पछुतो)",
                    ao.whyRuleNe + " नगरेको वा नभएको कामप्रति पछुतो देखाउँदा '았/었어야 했는데' जोडिन्छ।",
                    "पहिले नै यस्तो गर्नुपर्थ्यो तर भएन भन्ने पछुतो व्यक्त गर्दा '$form' भनिन्छ।",
                    ao.isIrregularChange,
                    if (isAdj) listOf(
                        ex("조금 더 $form.", "अलिकति अझ ${verb.neBase} पथ्र्यो नि।", "It should have been a bit more $shortBaseEn."),
                        ex("그때 ${verb.objKo} $form.", "त्यतिबेला ${verb.objNe} ${verb.neBase} पथ्र्यो नि।", "${verb.objEn.replaceFirstChar { it.uppercase() }} should have been so then.")
                    ) else listOf(
                        ex("미리 $objKo$form.", "पहिले नै $objNe${verb.neBase} पथ्र्यो नि।", "I should have ${verb.enPastPart}$objTailEn in advance."),
                        ex("어제 $form.", "हिजो ${verb.neBase} पथ्र्यो नि।", "I should have ${verb.enPastPart} yesterday.")
                    )
                )
            }

            // 168. V/A + (으)ㄴ/는 거 아니에요?
            168 -> {
                val form = "${modPres.form} 거 아니에요?"
                make(
                    form, "${verb.nePresPolite} होइन र?", "isn't it that $shortBaseEn?",
                    modPres.steps + "$form ('거 아니에요?' = नरम शङ्का/अनुमान)",
                    modPres.whyRuleNe,
                    "होला कि वा होइन र भनी नरम शङ्का/पक्का गर्ने प्रश्न सोध्दा '$form' प्रयोग गरिन्छ।",
                    modPres.isIrregularChange,
                    if (isAdj) listOf(
                        ex("${verb.objKo} 너무 $form", "${verb.objNe} धेरै ${verb.nePresPolite} होइन र?", "Isn't ${verb.objEn} too ${shortBaseEn.removePrefix("be ")}?"),
                        ex("좀 $form", "अलिकति ${verb.nePresPolite} होइन र?", "Isn't it a bit ${shortBaseEn.removePrefix("be ")}?")
                    ) else listOf(
                        ex("지금 $objKo$form", "अहिले $objNe${verb.neGerund} होइन र?", "Aren't you ${verb.enIng}$objTailEn right now?"),
                        ex("너무 자주 $form", "धेरै पटक ${verb.nePresPolite} होइन र?", "Aren't you ${verb.enIng} too often?")
                    )
                )
            }

            // 169. V + 아/어 달라고 하다
            169 -> {
                if (isAdj || !verb.allowsBenefactive) return null
                val form = "${ao.form} 달라고 해요"
                make(
                    form, "मेरो लागि ${verb.neImpBare}इदेऊ भन्नु", "ask someone to $shortBaseEn for me",
                    ao.steps + "$form ('달라고 하다' = आफ्नै लागि अनुरोध उद्धरण)",
                    ao.whyRuleNe + " अनुरोध गर्ने व्यक्ति आफैँ (कर्ता) हुँदा '달라고 하다' प्रयोग हुन्छ।",
                    "अरू कसैलाई 'मेरो लागि यो गरिदेऊ' भनी अनुरोध गरेको कुरा सुनाउँदा '$form' भनिन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("친구가 저에게 $objKo$form.", "साथीले मलाई $objNe${verb.neImpBare}इदेऊ भन्यो।", "My friend asked me to $shortBaseEn$objTailEn for them."),
                        ex("제발 $form.", "कृपया ${verb.neImpBare}इदेऊ भन्यो।", "They asked to please $shortBaseEn for them.")
                    )
                )
            }

            // 170. V + 아/어 주라고 하다
            170 -> {
                if (isAdj || !verb.allowsBenefactive) return null
                val form = "${ao.form} 주라고 해요"
                make(
                    form, "अरूको लागि ${verb.neImpBare}इदेऊ भन्नु", "tell someone to $shortBaseEn for someone else",
                    ao.steps + "$form ('주라고 하다' = तेस्रो व्यक्तिका लागि अनुरोध उद्धरण)",
                    ao.whyRuleNe + " काम अरू तेस्रो व्यक्तिका लागि गर्न भन्दा '주라고 하다' लाग्छ।",
                    "अरू कोही (तेस्रो व्यक्ति) का लागि यो काम गरिदेऊ भनेर अह्राएको कुरा बताउँदा '$form' प्रयोग हुन्छ।",
                    ao.isIrregularChange,
                    listOf(
                        ex("어머니가 동생에게 $objKo$form.", "आमाले भाइलाई $objNe${verb.neImpBare}इदेऊ भन्नुभयो।", "Mom told my brother to $shortBaseEn$objTailEn for someone."),
                        ex("조금만 $form.", "अलिकति ${verb.neImpBare}इदेऊ भन्नुभयो।", "They told us to $shortBaseEn a little for them.")
                    )
                )
            }

            // 171. V/A + 다면서(요)?
            171 -> {
                val plainBase = plain.form.dropLast(1)
                val form = "${plainBase}다면서요?"
                make(
                    form, "${verb.nePresPlain} भन्ने सुनेँ, हो?", "I heard $shortBaseEn, is that true?",
                    plain.steps + "$form ('다면서요?' = सुनेको कुरा पक्का गर्न)",
                    plain.whyRuleNe + " सुनेको कुरा साँचो हो कि भनी सोध्दा '-다면서요?' जोडिन्छ।",
                    "अरूबाट सुनेको वा थाहा पाएको कुरा पक्का गर्न सोध्दा '$form' बोलिन्छ।",
                    plain.isIrregularChange,
                    if (isAdj) listOf(
                        ex("요즘 ${verb.objKo} $form", "आजभोलि ${verb.objNe} ${verb.nePresPlain} भन्ने सुनेँ, हो?", "I heard ${verb.objEn} ${verb.enThird} these days, right?"),
                        ex("정말 $form", "साँच्चै ${verb.nePresPlain} रे, हो?", "I heard it really ${verb.enThird}, true?")
                    ) else listOf(
                        ex("내일 $objKo$form", "भोलि $objNe${verb.nePresPlain} भन्ने सुनेँ, हो?", "I heard you $shortBaseEn$objTailEn tomorrow, right?"),
                        ex("자주 $form", "प्रायः ${verb.nePresPlain} रे, हो?", "I heard you $shortBaseEn often, right?")
                    )
                )
            }

            // 172. V/A + 다지(요)?
            172 -> {
                val plainBase = plain.form.dropLast(1)
                val form = "${plainBase}다지요?"
                make(
                    form, "${verb.nePresPlain} भन्छन् नि, होइन?", "they say $shortBaseEn, don't they?",
                    plain.steps + "$form ('다지요?' = सुनेको हल्ला/कुरा पक्का गर्न)",
                    plain.whyRuleNe + " अरूले भनेको कुरा सम्झिएर पुष्टि गर्दा '-다지요?' लाग्छ।",
                    "'... रे नि, होइन?' भनी सुनेको कुरा दोस्रो व्यक्तिसँग पक्का गर्दा '$form' भनिन्छ।",
                    plain.isIrregularChange,
                    if (isAdj) listOf(
                        ex("거기 ${verb.objKo} $form", "त्यहाँ ${verb.objNe} ${verb.nePresPlain} भन्छन् नि, होइन?", "They say ${verb.objEn} ${verb.enThird} there, right?"),
                        ex("꽤 $form", "राम्रै ${verb.nePresPlain} भन्छन् नि?", "They say it's quite $shortBaseEn, right?")
                    ) else listOf(
                        ex("매일 $objKo$form", "हरेक दिन $objNe${verb.nePresPlain} भन्छन् नि, होइन?", "They say you $shortBaseEn$objTailEn daily, right?"),
                        ex("이제 $form", "अब ${verb.nePresPlain} रे नि?", "They say you $shortBaseEn now, right?")
                    )
                )
            }

            // 173. V/A + (으)ㄴ/는걸요
            173 -> {
                val form = "${modPres.form}걸요"
                make(
                    form, "तर ${verb.nePresPolite} पो त / रहेछ", "actually it $shortBaseEn (soft contrast)",
                    modPres.steps + "$form ('-(으)ㄴ/는걸요' = नरम असहमति/आश्चर्य)",
                    modPres.whyRuleNe,
                    "सुन्ने व्यक्तिको विचारभन्दा फरक वास्तविकता नरम रूपमा बताउँदा वा हल्का अचम्म मान्दा '$form' प्रयोग हुन्छ।",
                    modPres.isIrregularChange,
                    if (isAdj) listOf(
                        ex("아니에요, ${verb.objKo} $form.", "होइन नि, ${verb.objNe} ${verb.nePresPolite} पो त।", "Actually, ${verb.objEn} ${verb.enThird}."),
                        ex("생각보다 $form.", "सोचेभन्दा ${verb.nePresPolite} पो रहेछ।", "Actually it's more $shortBaseEn than expected.")
                    ) else listOf(
                        ex("저도 $objKo$form.", "म पनि $objNe${verb.nePresPolite} नि।", "Actually I $shortBaseEn$objTailEn too."),
                        ex("이미 잘 $form.", "पहिले नै राम्ररी ${verb.nePresPolite} नि।", "Actually I already $shortBaseEn well.")
                    )
                )
            }

            // 174. V/A + 고말고(요)
            174 -> {
                val form = "${stem}고말고요"
                make(
                    form, "अवश्य ${verb.nePresPolite}! / किन नहुनु!", "of course $shortBaseEn!",
                    listOf("${verb.dictionary} → $stem", "$stem + 고말고요 = $form (अनियमित हुँदैन)"),
                    "'-고' व्यञ्जनबाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "एकदमै निश्चित भएर 'पक्का / अवश्य!' भनी बलियो सहमति जनाउँदा '$form' भनिन्छ।",
                    false,
                    if (isAdj) listOf(
                        ex("그럼요, ${verb.objKo} $form!", "किन नहुनु, ${verb.objNe} अवश्य ${verb.nePresPolite}!", "Of course ${verb.objEn} ${verb.enThird}!"),
                        ex("당연히 $form!", "पक्का नि, ${verb.nePresPolite}!", "Naturally it $shortBaseEn!")
                    ) else listOf(
                        ex("그럼요, $objKo$form!", "अवश्य, $objNe${verb.nePresPolite} नि!", "Of course I'll $shortBaseEn$objTailEn!"),
                        ex("꼭 $form!", "पक्का ${verb.nePresPolite} नि!", "Of course I will $shortBaseEn!")
                    )
                )
            }

            // 175. V/A + 다니까(요)
            175 -> {
                val plainBase = plain.form.dropLast(1)
                val form = "${plainBase}다니까요"
                make(
                    form, "भनेको त, ${verb.nePresPolite} क्या", "I'm telling you, $shortBaseEn!",
                    plain.steps + "$form ('다니까요' = जोड दिएर दोहोर्‍याउनु)",
                    plain.whyRuleNe + " आफ्नो कुरा दोहोर्‍याएर पक्का गर्न '-다니까요' प्रयोग हुन्छ।",
                    "अर्को व्यक्तिले नसुने वा नपत्याएको जस्तो लाग्दा 'भनेको त, ... क्या!' भनी जोड दिँदा '$form' बोलिन्छ।",
                    plain.isIrregularChange,
                    if (isAdj) listOf(
                        ex("진짜 ${verb.objKo} $form.", "साँच्चै भनेको, ${verb.objNe} ${verb.nePresPolite} क्या।", "I'm telling you, ${verb.objEn} really ${verb.enThird}!"),
                        ex("괜찮지 않고 $form.", "ठिक छैन, ${verb.nePresPolite} क्या।", "I told you, it really ${verb.enThird}!")
                    ) else listOf(
                        ex("내일 $objKo$form.", "भोलि $objNe${verb.nePresPolite} भनेको त!", "I'm telling you, I'll $shortBaseEn$objTailEn tomorrow!"),
                        ex("제가 $form.", "मैले ${verb.nePresPolite} भनेको नि!", "I told you I'll $shortBaseEn!")
                    )
                )
            }

            // 176. V/A + 단 말이에요
            176 -> {
                val plainBase = plain.form.dropLast(1)
                val form = "${plainBase}단 말이에요"
                make(
                    form, "कुरा के भने ${verb.nePresPolite} क्या", "I mean it, $shortBaseEn!",
                    plain.steps + "$form ('단 말이에요' = भावपूर्ण जोड)",
                    plain.whyRuleNe + " भावनासहित आफ्नो कुरा बुझाउन '-단 말이에요' प्रयोग हुन्छ।",
                    "अलि झिँझो मानेर वा भावनासहित 'मेरो मतलब यो हो क्या!' भन्न '$form' प्रयोग गरिन्छ।",
                    plain.isIrregularChange,
                    if (isAdj) listOf(
                        ex("오늘 ${verb.objKo} 정말 $form.", "आज ${verb.objNe} साँच्चै ${verb.nePresPolite} क्या।", "I mean it, ${verb.objEn} really ${verb.enThird} today!"),
                        ex("너무 $form.", "साह्रै ${verb.nePresPolite} क्या!", "I'm saying it's really $shortBaseEn!")
                    ) else listOf(
                        ex("저도 $objKo$form.", "म पनि $objNe${verb.nePresPolite} क्या।", "I mean, I $shortBaseEn$objTailEn too!"),
                        ex("지금 당장 $form.", "अहिले तुरुन्तै ${verb.nePresPolite} क्या!", "I mean right now I need to $shortBaseEn!")
                    )
                )
            }

            // 177. V/A + 네요
            177 -> {
                val stemNoRieul = if (HangulMorphology.isRieulEnding(stem)) {
                    HangulMorphology.replaceLastJong(stem, 0)
                } else stem
                val form = "${stemNoRieul}네요"
                val irreg = stemNoRieul != stem
                val steps = if (irreg) {
                    listOf("${verb.dictionary} → $stem", "ㄹ लोप ('ㄴ' अगाडि): $stem → $stemNoRieul", "$stemNoRieul + 네요 = $form")
                } else {
                    listOf("${verb.dictionary} → $stem", "$stem + 네요 = $form")
                }
                make(
                    form, "ओहो, ${verb.nePresPlain} रहेछ!", "oh, it $shortBaseEn! (reaction)",
                    steps,
                    if (irreg) "ㄹ-अन्त शब्दमा 'ㄴ' बाट सुरु हुने '-네요' अगाडि 'ㄹ' हट्छ।" else "'-네요' मा ㅂ/ㄷ/ㅅ अनियमित हुँदैन; सिधै धातुमा जोडिन्छ।",
                    "आँखाले देखेर वा सुनेर तुरुन्तै लागेको अचम्म वा प्रतिक्रिया जनाउन '$form' प्रयोग गरिन्छ।",
                    irreg,
                    if (isAdj) listOf(
                        ex("와, ${verb.objKo} 정말 $form!", "ओहो, ${verb.objNe} साँच्चै ${verb.nePresPlain} रहेछ!", "Wow, ${verb.objEn} really ${verb.enThird}!"),
                        ex("오늘 꽤 $form.", "आज राम्रै ${verb.nePresPlain} रहेछ।", "It's quite $shortBaseEn today.")
                    ) else listOf(
                        ex("벌써 $objKo$form!", "अहिले नै $objNe${verb.neGerund} रहेछ!", "Oh, you're already ${verb.enIng}$objTailEn!"),
                        ex("정말 열심히 $form.", "साँच्चै मेहनतले ${verb.neGerund} रहेछ।", "Oh, you really $shortBaseEn hard.")
                    )
                )
            }

            // 178. V/A + 겠네요
            178 -> {
                val form = "${stem}겠네요"
                make(
                    form, "${verb.neFutureStem} होला नि / रहेछ", "that must $shortBaseEn!",
                    listOf("${verb.dictionary} → $stem", "$stem + 겠네요 = $form (अनियमित हुँदैन)"),
                    "'-겠-' व्यञ्जन 'ㄱ' बाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "अरूको कुरा सुनेर सहानुभूति वा अनुमान व्यक्त गर्दा '$form' भनिन्छ।",
                    false,
                    if (isAdj) listOf(
                        ex("정말 ${verb.objKo} $form.", "साँच्चै ${verb.objNe} ${verb.neFutureStem} होला नि।", "${verb.objEn.replaceFirstChar { it.uppercase() }} must $shortBaseEn!"),
                        ex("많이 $form.", "धेरै ${verb.neFutureStem} होला है।", "That must be very $shortBaseEn.")
                    ) else listOf(
                        ex("내일 $objKo$form.", "भोलि $objNe${verb.neFutureStem} रहेछ है।", "Looks like you'll $shortBaseEn$objTailEn tomorrow!"),
                        ex("금방 $form.", "छिट्टै ${verb.neFutureStem} होला नि।", "It looks like it'll $shortBaseEn soon.")
                    )
                )
            }

            // 179. V/A + 다니
            179 -> {
                val base = if (isAdj) stem else plain.form.dropLast(1)
                val form = "${base}다니"
                make(
                    form, "${verb.nePresPlain} भन्ने पनि हुन्छ!", "I can't believe $shortBaseEn!",
                    if (isAdj) listOf("${verb.dictionary} → $stem", "$stem + 다니 = $form")
                    else plain.steps + "$form ('-(느)ㄴ다니' = अचम्म/पत्यार नलाग्नु)",
                    "देखेको वा सुनेको कुरा पत्याउनै गाह्रो लाग्दा अचम्म, खुसी वा दुःख व्यक्त गर्न '$form' प्रयोग हुन्छ।",
                    "विशेषणमा धातु + '다니' र क्रियामा '-(느)ㄴ다니' जोडिन्छ।",
                    if (isAdj) false else plain.isIrregularChange,
                    if (isAdj) listOf(
                        ex("${verb.objKo} 이렇게 $form!", "${verb.objNe} यति ${verb.nePresPlain} होला भन्ने पत्यारै लागेन!", "I can't believe ${verb.objEn} is this $shortBaseEn!"),
                        ex("정말 $form 놀라워요.", "साँच्चै ${verb.nePresPlain} रे, अचम्म लाग्यो।", "It's surprising that it's so $shortBaseEn.")
                    ) else listOf(
                        ex("벌써 $objKo$form!", "अहिले नै $objNe${verb.nePresPlain} रे, अचम्म!", "I can't believe you $shortBaseEn$objTailEn already!"),
                        ex("혼자 $form 대단해요.", "एक्लै ${verb.nePresPlain} रे, गजब छ।", "It's amazing that you $shortBaseEn alone.")
                    )
                )
            }

            // 180. V + 아/어라
            180 -> {
                if (isAdj || !verb.allowsImperative) return null
                val form = "${ao.form}라"
                make(
                    form, "${verb.neImpBare} (अनौपचारिक आदेश)", "$shortBaseEn! (casual command)",
                    ao.steps + "$form ('-아/어라' = 반말 आदेश)",
                    ao.whyRuleNe + " साना भाइबहिनी वा मिल्ने साथीलाई आदेश दिँदा '-아/어라' लाग्छ।",
                    "अनौपचारिक भाषामा 'गर / जाऊ' भनी आदेश दिँदा '$form' प्रयोग हुन्छ। ठूला व्यक्तिसँग प्रयोग नगर्नुहोस्।",
                    ao.isIrregularChange,
                    listOf(
                        ex("빨리 $objKo$form!", "छिटो $objNe${verb.neImpBare}!", "Hurry and $shortBaseEn$objTailEn!"),
                        ex("조심해서 $form.", "होसियार भएर ${verb.neImpBare}।", "Be careful and $shortBaseEn.")
                    )
                )
            }

            // 181. V/A + 아/어 죽겠다
            181 -> {
                val form = "${ao.form} 죽겠어요"
                make(
                    form, "साह्रै ${verb.nePresPolite} / ... ले मर्नै लागेँ", "so $shortBaseEn I could die",
                    ao.steps + "$form ('아/어 죽겠다' = अति नै तीव्र भावना)",
                    ao.whyRuleNe + " भावना वा अवस्था एकदमै धेरै भएको देखाउन '-아/어 죽겠다' बोलिन्छ।",
                    "बोलचालमा 'एकदमै धेरै!' भन्ने जोरदार भाव देखाउन '$form' प्रयोग गरिन्छ।",
                    ao.isIrregularChange,
                    if (isAdj) listOf(
                        ex("오늘 ${verb.objKo} $form!", "आज ${verb.objNe} साह्रै ${verb.nePresPolite}!", "Today ${verb.objEn} is so $shortBaseEn I could die!"),
                        ex("정말 $form.", "साँच्चै सहनै गाह्रो हुने गरी ${verb.nePresPolite}।", "It's unbearably $shortBaseEn.")
                    ) else listOf(
                        ex("$objKo$form!", "$objNe${verb.neBase} मन लागेर मर्नै लागेँ!", "I'm dying to $shortBaseEn$objTailEn!"),
                        ex("요즘 너무 $form.", "आजभोलि साह्रै ${verb.nePresPolite}।", "Lately it's so $shortBaseEn I could die.")
                    )
                )
            }

            // 182. V/A + 지 뭐예요
            182 -> {
                val form = "${stem}지 뭐예요"
                make(
                    form, "के भन्नु, ${verb.nePresPolite} पो त", "can you believe it, $shortBaseEn!",
                    listOf("${verb.dictionary} → $stem", "$stem + 지 뭐예요 = $form (अनियमित हुँदैन)"),
                    "'-지' व्यञ्जन 'ㅈ' बाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "के भन्नु, अनौठो वा अलमल पार्ने कुरा भयो भनेर सुनाउँदा '$form' बोलिन्छ।",
                    false,
                    if (isAdj) listOf(
                        ex("글쎄 ${verb.objKo} $form.", "के भन्नु, ${verb.objNe} पो भयो त।", "Well, you won't believe it, ${verb.objEn} ${verb.enThird}!"),
                        ex("갑자기 $form.", "अचानक त्यस्तो पो भयो त।", "Suddenly it just ${verb.enThird}!")
                    ) else listOf(
                        ex("실수로 $objKo$form.", "गल्तीले $objNe${verb.nePresPolite} पो त।", "Can you believe I accidentally $shortBaseEn$objTailEn!"),
                        ex("결국 $form.", "अन्त्यमा त ${verb.nePresPolite} पो त।", "In the end, it just happened!")
                    )
                )
            }

            // 183. V + (으)ㄹ라
            183 -> {
                if (isAdj) return null
                val form = "${futL.form}라"
                make(
                    form, "होस गर, ${verb.neFutureStem} नि", "careful, or you might $shortBaseEn",
                    futL.steps + "$form ('-(으)ㄹ라' = चेतावनी/चिन्ता)",
                    futL.whyRuleNe + " नराम्रो कुरा होला भन्ने चिन्ता देखाउँदै सचेत गराउन '-(으)ㄹ라' प्रयोग हुन्छ।",
                    "नजिकको मान्छे वा बच्चालाई 'होस गर, ... होला नि!' भनेर चेतावनी दिँदा '$form' बोलिन्छ।",
                    futL.isIrregularChange,
                    listOf(
                        ex("조심해, $objKo$form!", "होस गर, $objNe${verb.neFutureStem} नि!", "Careful, or you might $shortBaseEn$objTailEn!"),
                        ex("그렇게 하면 $form.", "त्यसो गर्‍यौ भने ${verb.neFutureStem} नि।", "Watch out, you might $shortBaseEn.")
                    )
                )
            }

            // 184. V/A + 더라고(요)
            184 -> {
                val form = "${stem}더라고요"
                make(
                    form, "मैले त ${verb.nePresPlain} देखेँ / पाएँ", "I found/saw that it $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 더라고요 = $form (अनियमित हुँदैन)"),
                    "'-더-' व्यञ्जन 'ㄷ' बाट सुरु हुने भएकाले धातु बदलिँदैन (ㄹ पनि झर्दैन)।",
                    "आफैँले प्रत्यक्ष देखेर वा अनुभव गरेर थाहा पाएको कुरा अरूलाई सुनाउँदा '$form' प्रयोग गरिन्छ।",
                    false,
                    if (isAdj) listOf(
                        ex("직접 보니 ${verb.objKo} $form.", "आफैँले हेर्दा ${verb.objNe} ${verb.nePresPlain} पाएँ।", "I saw firsthand that ${verb.objEn} ${verb.enThird}."),
                        ex("생각보다 $form.", "सोचेभन्दा ${verb.nePresPlain} रहेछ।", "I found it to be more $shortBaseEn than expected.")
                    ) else listOf(
                        ex("친구가 $objKo$form.", "साथीले $objNe${verb.neGerund} मैले देखेँ।", "I saw my friend ${verb.enIng}$objTailEn."),
                        ex("사람들이 많이 $form.", "मानिसहरूले धेरै ${verb.neGerund} पाएँ।", "I noticed lots of people $shortBaseEn.")
                    )
                )
            }

            // 185. V/A + 던데(요)
            185 -> {
                val form = "${stem}던데요"
                make(
                    form, "मैले देखेँ ${verb.nePresPlain} थियो त", "I noticed it $shortBaseEn (what do you think?)",
                    listOf("${verb.dictionary} → $stem", "$stem + 던데요 = $form (अनियमित हुँदैन)"),
                    "'-던-' व्यञ्जन 'ㄷ' बाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "आफैँले पहिले देखेको/अनुभव गरेको कुरा बताएर सुन्नेको प्रतिक्रिया खोज्दा '$form' बोलिन्छ।",
                    false,
                    if (isAdj) listOf(
                        ex("어제 ${verb.objKo} $form.", "हिजो ${verb.objNe} ${verb.nePastPlain} थियो त।", "Yesterday I noticed ${verb.objEn} ${verb.enPast}."),
                        ex("여기가 꽤 $form.", "यहाँ राम्रै ${verb.nePastPlain} थियो त।", "I noticed it was quite $shortBaseEn here.")
                    ) else listOf(
                        ex("아까 $objKo$form.", "केही बेर अघि $objNe${verb.neGerund} थियो त।", "Earlier I saw someone ${verb.enIng}$objTailEn."),
                        ex("자주 $form.", "प्रायः ${verb.neGerund} देखियो त।", "I noticed it happening often.")
                    )
                )
            }

            // 186. V/A + 기 마련이다
            186 -> {
                val form = "${stem}기 마련이에요"
                make(
                    form, "${verb.neBase} स्वाभाविकै हो", "it is natural to $shortBaseEn",
                    listOf("${verb.dictionary} → $stem", "$stem + 기 마련이에요 = $form (अनियमित हुँदैन)"),
                    "'-기' व्यञ्जन 'ㄱ' बाट सुरु हुने भएकाले धातु बदलिँदैन।",
                    "जीवनमा स्वाभाविक रूपमा हुने वा सबैलाई लागू हुने सामान्य नियम बताउँदा '$form' प्रयोग गरिन्छ।",
                    false,
                    if (isAdj) listOf(
                        ex("처음엔 ${verb.objKo} $form.", "सुरुमा ${verb.objNe} ${verb.neBase} स्वाभाविकै हो।", "At first, it's natural for ${verb.objEn} to $shortBaseEn."),
                        ex("누구나 $form.", "जोकोहीलाई ${verb.neBase} स्वाभाविक हो।", "It's natural for it to $shortBaseEn.")
                    ) else listOf(
                        ex("시간이 지나면 $objKo$form.", "समय बित्दै जाँदा $objNe${verb.neBase} स्वाभाविक हो।", "Over time, it's natural to $shortBaseEn$objTailEn."),
                        ex("사람은 누구나 $form.", "मान्छेले जोकोहीले ${verb.neBase} स्वाभाविक हो।", "It's only natural for people to $shortBaseEn.")
                    )
                )
            }

            else -> null
        }
    }
}
