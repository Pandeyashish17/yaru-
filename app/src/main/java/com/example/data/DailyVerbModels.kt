package com.example.data

enum class VerbWordClass(val labelKo: String, val labelNe: String, val labelEn: String) {
    VERB("동사", "क्रिया", "Verb"),
    ADJECTIVE("형용사", "विशेषण", "Adjective")
}

enum class VerbIrregularType(
    val labelKo: String,
    val labelNe: String,
    val shortBadge: String,
    val summaryNe: String
) {
    REGULAR(
        labelKo = "규칙",
        labelNe = "नियमित",
        shortBadge = "Regular",
        summaryNe = "धातु परिवर्तन हुँदैन। 받침 र स्वर अनुसार नियमित प्रत्यय जोडिन्छ।"
    ),
    HADA(
        labelKo = "하다",
        labelNe = "하다 क्रिया",
        shortBadge = "하다",
        summaryNe = "'하' मा '-아요/어요' जोड्दा सधैं '해' (औपचारिक लेखनमा '하여') बन्छ।"
    ),
    VOWEL_CONTRACT(
        labelKo = "모음 축약",
        labelNe = "स्वर संकुचन",
        shortBadge = "Vowel",
        summaryNe = "धातुको अन्तिम स्वर र '-아/어' मिलेर छोटो स्वर बन्छ (जस्तै 오+아→와, 우+어→워, 이+어→여)।"
    ),
    EU_DROP(
        labelKo = "ㅡ 탈락",
        labelNe = "ㅡ लोप",
        shortBadge = "ㅡ drop",
        summaryNe = "'-아/어' आउँदा धातुको अन्तिम 'ㅡ' झर्छ (जस्तै 쓰 + 어요 → 써요)।"
    ),
    D_IRREGULAR(
        labelKo = "ㄷ 불규칙",
        labelNe = "ㄷ अनियमित",
        shortBadge = "ㄷ irreg.",
        summaryNe = "स्वरबाट सुरु हुने प्रत्यय आउँदा 'ㄷ' बदलियर 'ㄹ' हुन्छ (व्यञ्जन अगाडि 'ㄷ' नै रहन्छ)।"
    ),
    B_IRREGULAR(
        labelKo = "ㅂ 불규칙",
        labelNe = "ㅂ अनियमित",
        shortBadge = "ㅂ irreg.",
        summaryNe = "स्वर प्रत्यय आउँदा 'ㅂ' झरेर '우' (र '돕다' मा '오') बन्छ; व्यञ्जन अगाडि 'ㅂ' नै रहन्छ।"
    ),
    RU_IRREGULAR(
        labelKo = "르 불규칙",
        labelNe = "르 अनियमित",
        shortBadge = "르 irreg.",
        summaryNe = "'-아/어' आउँदा '르' झरेर अघिल्लो अक्षरमा 'ㄹ' थपिन्छ र '라/러' बन्छ।"
    ),
    S_IRREGULAR(
        labelKo = "ㅅ 불규칙",
        labelNe = "ㅅ अनियमित",
        shortBadge = "ㅅ irreg.",
        summaryNe = "स्वर प्रत्यय आउँदा 'ㅅ' झर्छ (तर स्वर जोडिँदैन: 나아요, 지어요); व्यञ्जन अगाडि 'ㅅ' रहन्छ।"
    ),
    H_IRREGULAR(
        labelKo = "ㅎ 불규칙",
        labelNe = "ㅎ अनियमित",
        shortBadge = "ㅎ irreg.",
        summaryNe = "स्वर प्रत्यय आउँदा 'ㅎ' झर्छ र स्वर संकुचन हुन्छ (जस्तै 그렇+아요→그래요)।"
    ),
    RIEUL_ENDING(
        labelKo = "ㄹ 탈락",
        labelNe = "ㄹ लोप",
        shortBadge = "ㄹ drop",
        summaryNe = "'ㄴ, ㅂ, ㅅ, (으)ㄹ, (으)ㄴ, (으)세요' अगाडि 'ㄹ' हट्छ; तर '-(으)면, -(으)면서, -(으)려고' मा 'ㄹ' रहन्छ।"
    )
}

/**
 * Expandable descriptor for any daily-life Korean verb or adjective.
 * To add more verbs later, simply append a new entry to [DailyVerbCatalog.verbs].
 */
data class DailyVerbEntry(
    val id: String,
    val dictionary: String,
    val stem: String,
    val nepaliMeaning: String,
    val englishMeaning: String,
    val wordClass: VerbWordClass,
    val irregularType: VerbIrregularType,
    // Natural context phrase pieces for realistic Korean/Nepali/English examples
    val objKo: String,
    val objNe: String,
    val objEn: String,
    val subjKo: String = "저는",
    val subjNe: String = "म",
    val subjEn: String = "I",
    val timeKo: String = "오늘",
    val timeNe: String = "आज",
    val timeEn: String = "today",
    // Natural Nepali morphology slots so every grammar combination reads accurately
    val neBase: String,          // root for infinitive/desire ("खान", "सुन्न", "चिसो हुन")
    val nePresPolite: String,    // "खान्छु", "सुन्छु", "चिसो छ"
    val nePresPlain: String,     // "खान्छ", "सुन्छ", "चिसो छ"
    val nePast: String,          // "खाएँ", "सुनें", "चिसो भयो"
    val nePastPlain: String,     // "खायो", "सुन्यो", "चिसो थियो"
    val neFuture: String,        // "खानेछु", "सुन्नेछु", "चिसो हुनेछ"
    val neFutureStem: String,    // "खाने", "सुन्ने", "चिसो हुने"
    val neImpPolite: String,     // "खानुहोस्", "सुन्नुहोस्"
    val neImpBare: String,       // "खा", "सुन"
    val neNegStem: String,       // "नखाने", "नसुन्ने", "चिसो नहुने"
    val neGerund: String,        // "खाइरहेको", "सुनिरहेको"
    val neModPast: String,       // "खाएको", "सुनेको", "चिसो भएको"
    val neCond: String,          // "खाए", "सुने", "चिसो भए"
    val neBecause: String,       // "खाएर", "सुनेर", "चिसो भएर"
    val neWhile: String,         // "खाँदै", "सुन्दै"
    val neSuggest: String,       // "खाऔं", "सुनौं"
    // Short English base for natural example/meaning composition
    val enBase: String,          // "eat", "listen", "be cold"
    val enPast: String,          // "ate", "listened", "was cold"
    val enPastPart: String,      // "eaten", "listened", "been cold"
    val enIng: String,           // "eating", "listening", "being cold"
    val enThird: String,         // "eats", "listens", "is cold"
    // Special Korean lexical properties
    val bUsesOHarmony: Boolean = false,           // true only for 돕다 (도와) & 곱다 (고와)
    val separablePrefix: String? = null,          // e.g. "공부" for 공부하다 -> 공부 안 하다
    val honorificOverrideStem: String? = null,    // e.g. "드시" for 먹다/마시다, "주무시" for 자다
    val honorificNoteNe: String? = null,
    val allowsPassiveState: Boolean = false,      // true only when 아/어 있다 expresses persisting state
    val passiveStateOverrideKo: String? = null,   // e.g. "열려 있" for 열다, "닫혀 있" for 닫다
    val allowsBenefactive: Boolean = true,        // false when 아/어 주다/주세요 is unnatural
    val allowsImperative: Boolean = true,         // false when commands like -지 마세요 are unnatural
    val allowsKeepResult: Boolean = true,         // false when 아/어 놓다/두다 is unnatural
    val passiveKo: String? = null,                // verified real lexical passive (피동사)
    val passiveNe: String? = null,
    val passiveEn: String? = null,
    val causativeKo: String? = null,              // verified real lexical causative (사동사)
    val causativeNe: String? = null,
    val causativeEn: String? = null,
    val irregularNoteNe: String = ""
) {
    val isAdjective: Boolean get() = wordClass == VerbWordClass.ADJECTIVE
    val isIrregular: Boolean get() = irregularType != VerbIrregularType.REGULAR &&
        irregularType != VerbIrregularType.HADA
}

data class VerbCombinationExample(
    val korean: String,
    val nepali: String,
    val english: String
)

data class VerbGrammarCombination(
    val verb: DailyVerbEntry,
    val grammarIndex: Int,
    val grammarItemId: String,
    val grammarPattern: String,
    val combinedKo: String,
    val nepaliMeaning: String,
    val englishMeaning: String,
    val transformationSteps: List<String>,
    val whyRuleNe: String,
    val detailedExplanationNe: String,
    val isIrregularChange: Boolean,
    val isHighFrequency: Boolean,
    val examples: List<VerbCombinationExample>
) {
    val id: String get() = "${verb.id}_g$grammarIndex"
}

/**
 * Practice card used by the single-flow Verb Practice screen,
 * powered by all 100 daily verbs × the most-used patterns from verb_grammar.json.
 */
data class VerbPracticeQuestion(
    val id: String,
    val verb: DailyVerbEntry,
    val grammarIndex: Int,
    val grammarPattern: String,
    val targetMeaningNe: String,
    val englishHint: String,
    val answerKo: String,
    val exampleKo: String,
    val exampleNe: String,
    val exampleEn: String,
    val ruleTipNe: String,
    val options: List<String>,
    val correctIndex: Int
)
