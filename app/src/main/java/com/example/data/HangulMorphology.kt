package com.example.data

/**
 * Pure Hangul Jamo decomposition/composition helpers and linguistically accurate
 * Korean verb/adjective stem attachment rules (regular + all major irregulars).
 */
internal data class MorphResult(
    val form: String,
    val steps: List<String>,
    val isIrregularChange: Boolean,
    val whyRuleNe: String
)

internal object HangulMorphology {

    private const val HANGUL_BASE = 0xAC00
    private const val HANGUL_END = 0xD7A3
    private const val JUNG_COUNT = 21
    private const val JONG_COUNT = 28

    // Jongsung indices (Unicode Hangul Syllables)
    private const val JONG_NONE = 0
    private const val JONG_NIEUN = 4      // ㄴ
    private const val JONG_DIGEUT = 7     // ㄷ
    private const val JONG_RIEUL = 8      // ㄹ
    private const val JONG_BIEUP = 17     // ㅂ
    private const val JONG_SIOT = 19      // ㅅ
    private const val JONG_SSANGSIOT = 20 // ㅆ
    private const val JONG_HIEUT = 27     // ㅎ

    // Jungsung indices
    private const val JUNG_A = 0     // ㅏ
    private const val JUNG_AE = 1    // ㅐ
    private const val JUNG_YA = 2    // ㅑ
    private const val JUNG_EO = 4    // ㅓ
    private const val JUNG_E = 5     // ㅔ
    private const val JUNG_YEO = 6   // ㅕ
    private const val JUNG_O = 8     // ㅗ
    private const val JUNG_WA = 9    // ㅘ
    private const val JUNG_U = 13    // ㅜ
    private const val JUNG_WEO = 14  // ㅝ
    private const val JUNG_EU = 18   // ㅡ
    private const val JUNG_I = 20    // ㅣ

    // Chosung indices
    private const val CHO_RIEUL = 5

    data class Jamo(val cho: Int, val jung: Int, val jong: Int)

    fun decompose(ch: Char): Jamo? {
        val code = ch.code
        if (code !in HANGUL_BASE..HANGUL_END) return null
        val offset = code - HANGUL_BASE
        val jong = offset % JONG_COUNT
        val jung = (offset / JONG_COUNT) % JUNG_COUNT
        val cho = offset / (JUNG_COUNT * JONG_COUNT)
        return Jamo(cho, jung, jong)
    }

    fun compose(cho: Int, jung: Int, jong: Int = JONG_NONE): Char {
        val code = HANGUL_BASE + (cho * JUNG_COUNT + jung) * JONG_COUNT + jong
        return code.toChar()
    }

    fun hasBatchim(text: String): Boolean {
        val last = text.lastOrNull() ?: return false
        return (decompose(last)?.jong ?: 0) != JONG_NONE
    }

    fun isRieulEnding(text: String): Boolean {
        val last = text.lastOrNull() ?: return false
        return decompose(last)?.jong == JONG_RIEUL
    }

    fun endsWithBrightVowel(stem: String): Boolean {
        val j = stem.lastOrNull()?.let(::decompose) ?: return false
        return j.jung == JUNG_A || j.jung == JUNG_O || j.jung == JUNG_YA || j.jung == JUNG_WA
    }

    fun replaceLastJong(stem: String, newJong: Int): String {
        if (stem.isEmpty()) return stem
        val j = decompose(stem.last()) ?: return stem
        return stem.dropLast(1) + compose(j.cho, j.jung, newJong)
    }

    fun replaceLastVowel(stem: String, newJung: Int, newJong: Int = JONG_NONE): String {
        if (stem.isEmpty()) return stem
        val j = decompose(stem.last()) ?: return stem
        return stem.dropLast(1) + compose(j.cho, newJung, newJong)
    }

    /**
     * Attaches the core `-아/어` (infinitive / connective) form accurately across all
     * regular verbs, vowel contractions, ㅡ-drop, 하다, ㄷ/ㅂ/르/ㅅ/ㅎ irregulars, and ㄹ stems.
     */
    fun attachAoEo(verb: DailyVerbEntry): MorphResult {
        val stem = verb.stem
        val last = stem.last()
        val j = decompose(last) ?: return MorphResult(
            form = "${stem}어",
            steps = listOf("${verb.dictionary} → $stem", "$stem + 어 = ${stem}어"),
            isIrregularChange = false,
            whyRuleNe = "धातुको पछाडि '-아/어' जोडिन्छ।"
        )

        return when (verb.irregularType) {
            VerbIrregularType.HADA -> {
                val form = stem.dropLast(1) + "해"
                MorphResult(
                    form = form,
                    steps = listOf(
                        "${verb.dictionary} (मूल रूप)",
                        "$stem (धातु)",
                        "하 + 여/어 → 해 (विशेष नियम)",
                        "परिणाम: $form"
                    ),
                    isIrregularChange = false,
                    whyRuleNe = "'하다' मा '-아요/어요' आउँदा सधैं '해' बन्छ (औपचारिक लेखनमा '하여')।"
                )
            }

            VerbIrregularType.D_IRREGULAR -> {
                val changedStem = replaceLastJong(stem, JONG_RIEUL)
                val bright = endsWithBrightVowel(stem)
                val suffix = if (bright) "아" else "어"
                val form = changedStem + suffix
                MorphResult(
                    form = form,
                    steps = listOf(
                        "${verb.dictionary} (मूल रूप)",
                        "$stem (धातु)",
                        "ㄷ → ㄹ अनियमित परिवर्तन: $stem → $changedStem",
                        "$changedStem + $suffix = $form"
                    ),
                    isIrregularChange = true,
                    whyRuleNe = "ㄷ अनियमित क्रिया भएकाले स्वर (-아/어) अगाडि 'ㄷ' बदलियर 'ㄹ' हुन्छ; त्यसपछि स्वर मिलान (${if (bright) "ㅏ/ㅗ → आ" else "अरू स्वर → 어"}) हुन्छ।"
                )
            }

            VerbIrregularType.B_IRREGULAR -> {
                val stripped = replaceLastJong(stem, JONG_NONE)
                val form = if (verb.bUsesOHarmony) "${stripped}와" else "${stripped}워"
                val harmonyNote = if (verb.bUsesOHarmony) {
                    "ㅂ → 오 + 아 → 와 (विशेष नियम: '돕다' मात्र '도와')"
                } else {
                    "ㅂ → 우 + 어 → 워"
                }
                MorphResult(
                    form = form,
                    steps = listOf(
                        "${verb.dictionary} (मूल रूप)",
                        "$stem (धातु)",
                        "ㅂ लोप: $stem → $stripped",
                        "$harmonyNote → $form"
                    ),
                    isIrregularChange = true,
                    whyRuleNe = if (verb.bUsesOHarmony) {
                        "ㅂ अनियमित मध्ये '돕다' मा 'ㅂ' झरेर '오' बन्छ र '-아' सँग मिलेर '도와' हुन्छ।"
                    } else {
                        "ㅂ अनियमित भएकाले स्वर प्रत्यय अगाडि 'ㅂ' झरेर '우' हुन्छ र '-어' सँग मिलेर '워' बन्छ।"
                    }
                )
            }

            VerbIrregularType.RU_IRREGULAR -> {
                val prefix = stem.dropLast(1)
                val prevJ = prefix.lastOrNull()?.let(::decompose)
                val prevWithRieul = if (prefix.isNotEmpty()) replaceLastJong(prefix, JONG_RIEUL) else ""
                val bright = prevJ != null && (prevJ.jung == JUNG_A || prevJ.jung == JUNG_O)
                val tail = if (bright) "라" else "러"
                val form = prevWithRieul + tail
                MorphResult(
                    form = form,
                    steps = listOf(
                        "${verb.dictionary} (मूल रूप)",
                        "$stem (धातु)",
                        "'르' हटाई अघिल्लो अक्षरमा 'ㄹ' थप्नु: $prefix → $prevWithRieul",
                        "स्वर मिलान (${if (bright) "ㅏ/ㅗ → 라" else "अरू → 러"}): $form"
                    ),
                    isIrregularChange = true,
                    whyRuleNe = "르 अनियमित क्रियामा '-아/어' आउँदा '르' झरेर अघिल्लो अक्षरमा 'ㄹ' थपिन्छ र अघिल्लो स्वर अनुसार '라' वा '러' बन्छ।"
                )
            }

            VerbIrregularType.S_IRREGULAR -> {
                val stripped = replaceLastJong(stem, JONG_NONE)
                val bright = endsWithBrightVowel(stem)
                val suffix = if (bright) "아" else "어"
                val form = stripped + suffix
                MorphResult(
                    form = form,
                    steps = listOf(
                        "${verb.dictionary} (मूल रूप)",
                        "$stem (धातु)",
                        "ㅅ लोप: $stem → $stripped (स्वर मिल्दैन!)",
                        "$stripped + $suffix = $form"
                    ),
                    isIrregularChange = true,
                    whyRuleNe = "ㅅ अनियमित भएकाले स्वर प्रत्यय अगाडि 'ㅅ' झर्छ, तर झरेपछि दुई स्वर कहिल्यै जोडिँदैनन् ($form)।"
                )
            }

            VerbIrregularType.H_IRREGULAR -> {
                val form = if (j.jung == JUNG_YA) {
                    replaceLastVowel(stem, JUNG_AE)
                } else {
                    replaceLastVowel(stem, JUNG_AE)
                }
                MorphResult(
                    form = form,
                    steps = listOf(
                        "${verb.dictionary} (मूल रूप)",
                        "$stem (धातु)",
                        "ㅎ लोप + स्वर संकुचन → $form"
                    ),
                    isIrregularChange = true,
                    whyRuleNe = "ㅎ अनियमित भएकाले स्वर प्रत्यय आउँदा 'ㅎ' झर्छ र स्वर संकुचन हुन्छ।"
                )
            }

            VerbIrregularType.EU_DROP -> {
                val prefix = stem.dropLast(1)
                val prevJ = prefix.lastOrNull()?.let(::decompose)
                val bright = prevJ != null && (prevJ.jung == JUNG_A || prevJ.jung == JUNG_O)
                val suffix = if (bright) '아' else '어'
                val form = prefix + compose(j.cho, if (bright) JUNG_A else JUNG_EO)
                MorphResult(
                    form = form,
                    steps = listOf(
                        "${verb.dictionary} (मूल रूप)",
                        "$stem (धातु)",
                        "'ㅡ' लोप + '$suffix' जोड्नु → $form"
                    ),
                    isIrregularChange = true,
                    whyRuleNe = "'-아/어' स्वर आउँदा धातुको अन्तिम 'ㅡ' झर्छ र त्यसको ठाउँमा अघिल्लो स्वर अनुसार 'ㅏ' वा 'ㅓ' बस्छ।"
                )
            }

            VerbIrregularType.VOWEL_CONTRACT -> {
                val (form, note) = when (j.jung) {
                    JUNG_A -> stem to "'ㅏ + 아' समान स्वर भएकाले एउटै 'ㅏ' रहन्छ।"
                    JUNG_EO -> stem to "'ㅓ + 어' समान स्वर भएकाले एउटै 'ㅓ' रहन्छ।"
                    JUNG_AE -> stem to "'ㅐ + 어' समान स्वर भएकाले एउटै 'ㅐ' रहन्छ।"
                    JUNG_E -> stem to "'ㅔ + 어' समान स्वर भएकाले एउटै 'ㅔ' रहन्छ।"
                    JUNG_YEO -> stem to "'ㅕ + 어' समान स्वर भएकाले एउटै 'ㅕ' रहन्छ।"
                    JUNG_O -> replaceLastVowel(stem, JUNG_WA) to "'ㅗ + 아' मिलेर 'ㅘ' बन्छ।"
                    JUNG_U -> replaceLastVowel(stem, JUNG_WEO) to "'ㅜ + 어' मिलेर 'ㅝ' बन्छ।"
                    JUNG_I -> replaceLastVowel(stem, JUNG_YEO) to "'ㅣ + 어' मिलेर 'ㅕ' बन्छ।"
                    else -> {
                        val bright = endsWithBrightVowel(stem)
                        val s = if (bright) "아" else "어"
                        (stem + s) to "धातुको स्वर अनुसार '$s' जोडिन्छ।"
                    }
                }
                MorphResult(
                    form = form,
                    steps = listOf(
                        "${verb.dictionary} (मूल रूप)",
                        "$stem (धातु)",
                        "$stem + ${if (endsWithBrightVowel(stem)) "아" else "어"} → $form"
                    ),
                    isIrregularChange = false,
                    whyRuleNe = note
                )
            }

            VerbIrregularType.REGULAR, VerbIrregularType.RIEUL_ENDING -> {
                val bright = endsWithBrightVowel(stem)
                val suffix = if (bright) "아" else "어"
                val form = stem + suffix
                MorphResult(
                    form = form,
                    steps = listOf(
                        "${verb.dictionary} (मूल रूप)",
                        "$stem (धातु)",
                        "$stem + $suffix = $form"
                    ),
                    isIrregularChange = false,
                    whyRuleNe = if (bright) {
                        "धातुको अन्तिम स्वर ㅏ/ㅗ भएकाले '-아' जोडिन्छ ($form)।"
                    } else {
                        "धातुको अन्तिम स्वर ㅏ/ㅗ बाहेकको भएकाले '-어' जोडिन्छ ($form)।"
                    }
                )
            }
        }
    }

    /**
     * Attaches the past marker `-았/었/했` (stem only, without final ending).
     */
    fun attachPastStem(verb: DailyVerbEntry): MorphResult {
        val ao = attachAoEo(verb)
        val pastForm = replaceLastJong(ao.form, JONG_SSANGSIOT)
        return MorphResult(
            form = pastForm,
            steps = ao.steps + listOf("भूतकाल प्रत्यय 'ㅆ' थप्नु: ${ao.form} → $pastForm"),
            isIrregularChange = ao.isIrregularChange,
            whyRuleNe = ao.whyRuleNe + " त्यसपछि अन्त्यको अक्षरको तल 'ㅆ' 받침 राखेर भूतकाल धातु '$pastForm' बनाइन्छ।"
        )
    }

    /**
     * Attaches an `(으)`-initial suffix such as `-(으)면`, `-(으)면서`, `-(으)려고`, `-(으)러`,
     * `-(으)니까`, `-(으)세요`, `-(으)시`, `-(으)ㄹ`, `-(으)ㄴ`.
     *
     * Accurately models Korean `ㄹ` retention vs `ㄹ` drop:
     * - [dropRieul] = true for `-(으)시`, `-(으)세요`, `-(으)니까/니`, `-(으)ㄴ`, `-(으)ㄹ`
     * - [dropRieul] = false for `-(으)면`, `-(으)면서`, `-(으)려고`, `-(으)러`, `-(으)ㄹ수록` (except ㄹ attaches directly without 으!)
     */
    fun attachEu(
        verb: DailyVerbEntry,
        afterVowel: String,
        afterConsonant: String,
        dropRieul: Boolean,
        ruleDescNe: String
    ): MorphResult {
        val stem = verb.stem
        val hasB = hasBatchim(stem)
        val isR = isRieulEnding(stem)

        return when {
            verb.irregularType == VerbIrregularType.D_IRREGULAR -> {
                val changed = replaceLastJong(stem, JONG_RIEUL)
                val form = changed + afterConsonant
                MorphResult(
                    form = form,
                    steps = listOf("${verb.dictionary} → $stem", "ㄷ → ㄹ: $stem → $changed", "$changed + $afterConsonant = $form"),
                    isIrregularChange = true,
                    whyRuleNe = "ㄷ अनियमित भएकाले '으' स्वर अगाडि 'ㄷ' बदलियर 'ㄹ' हुन्छ, र 받침 भएकाले '$afterConsonant' जोडिन्छ।"
                )
            }
            verb.irregularType == VerbIrregularType.B_IRREGULAR -> {
                val stripped = replaceLastJong(stem, JONG_NONE)
                val changed = "${stripped}우"
                val form = changed + afterVowel
                MorphResult(
                    form = form,
                    steps = listOf("${verb.dictionary} → $stem", "ㅂ → 우: $stem → $changed", "$changed + $afterVowel = $form"),
                    isIrregularChange = true,
                    whyRuleNe = "ㅂ अनियमित भएकाले '-(으)' अगाडि 'ㅂ' झरेर '우' हुन्छ; स्वरमा टुंगिएकाले '으' नराखी '$afterVowel' जोडिन्छ।"
                )
            }
            verb.irregularType == VerbIrregularType.S_IRREGULAR -> {
                val stripped = replaceLastJong(stem, JONG_NONE)
                val form = stripped + afterConsonant
                MorphResult(
                    form = form,
                    steps = listOf("${verb.dictionary} → $stem", "ㅅ लोप: $stem → $stripped", "$stripped + $afterConsonant = $form"),
                    isIrregularChange = true,
                    whyRuleNe = "ㅅ अनियमित भएकाले '-(으)' अगाडि 'ㅅ' झर्छ, तर मूल 받침को कारणले '$afterConsonant' (으 सहित) नै जोडिन्छ।"
                )
            }
            isR -> {
                val base = if (dropRieul) replaceLastJong(stem, JONG_NONE) else stem
                val form = base + afterVowel
                val step = if (dropRieul) "ㄹ लोप: $stem → $base" else "'ㄹ' 받침 यथावत रहन्छ (으 थपिँदैन)"
                MorphResult(
                    form = form,
                    steps = listOf("${verb.dictionary} → $stem", step, "$base + $afterVowel = $form"),
                    isIrregularChange = dropRieul,
                    whyRuleNe = if (dropRieul) {
                        "ㄹ-अन्त क्रियामा '$afterVowel' अगाडि 'ㄹ' हट्छ र '$form' बन्छ।"
                    } else {
                        "ㄹ-अन्त क्रियामा '으' नराखी सिधै '$afterVowel' जोडिन्छ ($form)।"
                    }
                )
            }
            hasB -> {
                val form = stem + afterConsonant
                MorphResult(
                    form = form,
                    steps = listOf("${verb.dictionary} → $stem (받침 छ)", "$stem + $afterConsonant = $form"),
                    isIrregularChange = false,
                    whyRuleNe = "धातुको अन्त्यमा 받침 भएकाले '$afterConsonant' जोडिन्छ। $ruleDescNe"
                )
            }
            else -> {
                val form = stem + afterVowel
                MorphResult(
                    form = form,
                    steps = listOf("${verb.dictionary} → $stem (받침 छैन)", "$stem + $afterVowel = $form"),
                    isIrregularChange = false,
                    whyRuleNe = "धातुको अन्त्यमा 받침 नभएकाले '으' नराखी सिधै '$afterVowel' जोडिन्छ। $ruleDescNe"
                )
            }
        }
    }

    /**
     * Attaches `-(으)ㄹ` modifier stem (e.g. `먹을`, `갈`, `들`, `도울`, `누울`, `나을`, `만들`).
     */
    fun attachFutureLStem(verb: DailyVerbEntry): MorphResult {
        val stem = verb.stem
        return when {
            verb.irregularType == VerbIrregularType.D_IRREGULAR -> {
                val changed = replaceLastJong(stem, JONG_RIEUL)
                val form = "${changed}을"
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem", "ㄷ → ㄹ: $stem → $changed", "$changed + 을 = $form"),
                    true,
                    "ㄷ अनियमित भएकाले '으' अगाडि 'ㄷ' → 'ㄹ' भई '-을' जोडिन्छ।"
                )
            }
            verb.irregularType == VerbIrregularType.B_IRREGULAR -> {
                val stripped = replaceLastJong(stem, JONG_NONE)
                val form = stripped + compose(11 /* ㅇ */, JUNG_U, JONG_RIEUL) // 울
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem", "ㅂ → 우: $stem → ${stripped}우", "${stripped}우 + ㄹ = $form"),
                    true,
                    "ㅂ अनियमित भएकाले 'ㅂ' झरेर '우' हुन्छ र तल 'ㄹ' जोडिन्छ ($form)।"
                )
            }
            verb.irregularType == VerbIrregularType.S_IRREGULAR -> {
                val stripped = replaceLastJong(stem, JONG_NONE)
                val form = "${stripped}을"
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem", "ㅅ लोप: $stem → $stripped", "$stripped + 을 = $form"),
                    true,
                    "ㅅ अनियमित भएकाले 'ㅅ' झर्छ र '을' जोडिन्छ ($form)।"
                )
            }
            isRieulEnding(stem) -> MorphResult(
                stem,
                listOf("${verb.dictionary} → $stem", "पहिले नै 'ㄹ' भएकाले फेरि 'ㄹ' थपिँदैन → $stem"),
                false,
                "धातुको अन्त्यमा पहिले नै 'ㄹ' 받침 भएकाले सिधै यही रूप रहन्छ ($stem)।"
            )
            hasBatchim(stem) -> MorphResult(
                "${stem}을",
                listOf("${verb.dictionary} → $stem (받침 छ)", "$stem + 을 = ${stem}을"),
                false,
                "धातुमा 받침 भएकाले '-을' जोडिन्छ।"
            )
            else -> {
                val form = replaceLastJong(stem, JONG_RIEUL)
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem (받침 छैन)", "$stem + ㄹ = $form"),
                    false,
                    "धातुमा 받침 नभएकाले अन्तिम अक्षरको तल 'ㄹ' थपिन्छ।"
                )
            }
        }
    }

    /**
     * Attaches `-(으)ㄴ` modifier/past stem (e.g. `먹은`, `간`, `들은`, `추운`, `나은`, `만든`).
     */
    fun attachNStem(verb: DailyVerbEntry): MorphResult {
        val stem = verb.stem
        return when {
            verb.irregularType == VerbIrregularType.D_IRREGULAR -> {
                val changed = replaceLastJong(stem, JONG_RIEUL)
                val form = "${changed}은"
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem", "ㄷ → ㄹ: $stem → $changed", "$changed + 은 = $form"),
                    true,
                    "ㄷ अनियमित भएकाले '은' अगाडि 'ㄷ' बदलियर 'ㄹ' हुन्छ।"
                )
            }
            verb.irregularType == VerbIrregularType.B_IRREGULAR -> {
                val stripped = replaceLastJong(stem, JONG_NONE)
                val form = stripped + compose(11 /* ㅇ */, JUNG_U, JONG_NIEUN) // 운
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem", "ㅂ → 우: $stem → ${stripped}우", "${stripped}우 + ㄴ = $form"),
                    true,
                    "ㅂ अनियमित भएकाले 'ㅂ' झरेर '우' हुन्छ र तल 'ㄴ' जोडिन्छ ($form)।"
                )
            }
            verb.irregularType == VerbIrregularType.S_IRREGULAR -> {
                val stripped = replaceLastJong(stem, JONG_NONE)
                val form = "${stripped}은"
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem", "ㅅ लोप: $stem → $stripped", "$stripped + 은 = $form"),
                    true,
                    "ㅅ अनियमित भएकाले 'ㅅ' झर्छ र '은' जोडिन्छ ($form)।"
                )
            }
            isRieulEnding(stem) -> {
                val form = replaceLastJong(stem, JONG_NIEUN)
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem", "ㄹ लोप + ㄴ: $stem → $form"),
                    true,
                    "ㄹ-अन्त क्रियामा 'ㄴ' अगाडि 'ㄹ' हट्छ र 'ㄴ' बस्छ ($form)।"
                )
            }
            hasBatchim(stem) -> MorphResult(
                "${stem}은",
                listOf("${verb.dictionary} → $stem (받침 छ)", "$stem + 은 = ${stem}은"),
                false,
                "धातुमा 받침 भएकाले '-은' जोडिन्छ।"
            )
            else -> {
                val form = replaceLastJong(stem, JONG_NIEUN)
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem (받침 छैन)", "$stem + ㄴ = $form"),
                    false,
                    "धातुमा 받침 नभएकाले अन्तिम अक्षरको तल 'ㄴ' थपिन्छ।"
                )
            }
        }
    }

    /**
     * Attaches `ㅂ니다/습니다` or `ㅂ니까/습니까?` (formal polite ending).
     */
    fun attachFormalB(verb: DailyVerbEntry, isQuestion: Boolean): MorphResult {
        val stem = verb.stem
        val afterVowel = if (isQuestion) "니까?" else "니다"
        val afterConsonant = if (isQuestion) "습니까?" else "습니다"
        return when {
            isRieulEnding(stem) -> {
                val form = replaceLastJong(stem, JONG_BIEUP) + afterVowel
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem", "ㄹ लोप + ㅂ: $stem → ${replaceLastJong(stem, JONG_BIEUP)}", "परिणाम: $form"),
                    true,
                    "ㄹ-अन्त क्रियामा 'ㅂ' अगाडि 'ㄹ' हटेर 'ㅂ$afterVowel' जोडिन्छ।"
                )
            }
            hasBatchim(stem) -> MorphResult(
                stem + afterConsonant,
                listOf("${verb.dictionary} → $stem (받침 छ)", "$stem + $afterConsonant = ${stem + afterConsonant}"),
                false,
                "받침 भएको धातुमा औपचारिक रूप '-$afterConsonant' जोडिन्छ।"
            )
            else -> {
                val form = replaceLastJong(stem, JONG_BIEUP) + afterVowel
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem (받침 छैन)", "$stem + ㅂ$afterVowel = $form"),
                    false,
                    "받침 नभएको धातुमा 'ㅂ' तल राखेर '-$afterVowel' जोडिन्छ।"
                )
            }
        }
    }

    /**
     * Attaches plain form `-(느)ㄴ다/다` (해라체).
     * - Adjectives: stem + 다 (춥다, 어렵다)
     * - Verbs with batchim (non-ㄹ): stem + 는다 (먹는다, 듣는다, 짓는다)
     * - Verbs with ㄹ: ㄹ drops + ㄴ다 (만든다, 산다)
     * - Verbs without batchim: stem + ㄴ다 (간다, 본다, 공부한다)
     */
    fun attachPlainNda(verb: DailyVerbEntry): MorphResult {
        val stem = verb.stem
        return when {
            verb.isAdjective -> MorphResult(
                "${stem}다",
                listOf("${verb.dictionary} (विशेषण)", "विशेषणमा '다' नै plain रूप हुन्छ → ${stem}다"),
                false,
                "विशेषणको सादा रूप (해라체) मा '-ㄴ다/는다' थपिँदैन, सिधै '-다' रहन्छ।"
            )
            isRieulEnding(stem) -> {
                val form = replaceLastJong(stem, JONG_NIEUN) + "다"
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem", "ㄹ लोप + ㄴ다 → $form"),
                    true,
                    "ㄹ-अन्त क्रियामा 'ㄴ다' अगाडि 'ㄹ' हट्छ र 'ㄴ' बस्छ।"
                )
            }
            hasBatchim(stem) -> MorphResult(
                "${stem}는다",
                listOf("${verb.dictionary} → $stem (받침 छ क्रिया)", "$stem + 는다 = ${stem}는다"),
                false,
                "받침 भएको क्रियामा सादा वर्तमान रूप '-는다' जोडिन्छ।"
            )
            else -> {
                val form = replaceLastJong(stem, JONG_NIEUN) + "다"
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem (받침 छैन क्रिया)", "$stem + ㄴ다 = $form"),
                    false,
                    "받침 नभएको क्रियामा 'ㄴ' तल राखेर '-ㄴ다' जोडिन्छ।"
                )
            }
        }
    }

    /**
     * Attaches `-(으)ㄴ/는` present modifier (verbs take `는` with ㄹ drop; adjectives take `-(으)ㄴ`).
     */
    fun attachPresentModifier(verb: DailyVerbEntry): MorphResult {
        if (verb.isAdjective) return attachNStem(verb)
        val stem = verb.stem
        return if (isRieulEnding(stem)) {
            val dropped = replaceLastJong(stem, JONG_NONE)
            MorphResult(
                "${dropped}는",
                listOf("${verb.dictionary} → $stem", "ㄹ लोप ('ㄴ' अगाडि): $stem → $dropped", "$dropped + 는 = ${dropped}는"),
                true,
                "क्रियाको वर्तमान विशेषण रूप '-는' अगाडि 'ㄹ' हट्छ (${dropped}는)।"
            )
        } else {
            MorphResult(
                "${stem}는",
                listOf("${verb.dictionary} → $stem", "$stem + 는 = ${stem}는"),
                false,
                "क्रियामा वर्तमान विशेषण रूप बनाउन सिधै '-는' जोडिन्छ (ㄷ/ㅂ/ㅅ अनियमित हुँदैन)।"
            )
        }
    }

    /**
     * Attaches `-(으)ㄴ/는데` (verbs: `는데`, adjectives: `-(으)ㄴ데`).
     */
    fun attachNeundeStem(verb: DailyVerbEntry): MorphResult {
        return if (verb.isAdjective) {
            val n = attachNStem(verb)
            MorphResult(
                "${n.form}데",
                n.steps + listOf("${n.form} + 데 = ${n.form}데"),
                n.isIrregularChange,
                "विशेषण भएकाले '-(으)ㄴ데' लाग्छ। ${n.whyRuleNe}"
            )
        } else {
            val m = attachPresentModifier(verb)
            MorphResult(
                "${m.form}데",
                m.steps + listOf("${m.form} + 데 = ${m.form}데"),
                m.isIrregularChange,
                "क्रिया भएकाले '-는데' लाग्छ (${m.form}데)।"
            )
        }
    }

    /**
     * Attaches `-(으)ㄴ/는지` (verbs: `는지`, adjectives: `-(으)ㄴ지`).
     */
    fun attachNeunjiStem(verb: DailyVerbEntry): MorphResult {
        return if (verb.isAdjective) {
            val n = attachNStem(verb)
            MorphResult(
                "${n.form}지",
                n.steps + listOf("${n.form} + 지 = ${n.form}지"),
                n.isIrregularChange,
                "विशेषणमा '-(으)ㄴ지' जोडिन्छ। ${n.whyRuleNe}"
            )
        } else {
            val m = attachPresentModifier(verb)
            MorphResult(
                "${m.form}지",
                m.steps + listOf("${m.form} + 지 = ${m.form}지"),
                m.isIrregularChange,
                "क्रियामा '-는지' जोडिन्छ (${m.form}지)।"
            )
        }
    }

    /**
     * Attaches `-(으)ㅂ시다` (formal suggestion "Let's ~").
     */
    fun attachBsida(verb: DailyVerbEntry): MorphResult {
        val stem = verb.stem
        return when {
            verb.irregularType == VerbIrregularType.D_IRREGULAR -> {
                val changed = replaceLastJong(stem, JONG_RIEUL)
                MorphResult(
                    "${changed}읍시다",
                    listOf("${verb.dictionary} → $stem", "ㄷ → ㄹ: $stem → $changed", "$changed + 읍시다 = ${changed}읍시다"),
                    true,
                    "ㄷ अनियमित क्रिया भएकाले '읍시다' अगाडि 'ㄷ' बदलियर 'ㄹ' हुन्छ।"
                )
            }
            verb.irregularType == VerbIrregularType.B_IRREGULAR -> {
                val stripped = replaceLastJong(stem, JONG_NONE)
                MorphResult(
                    "${stripped}웁시다",
                    listOf("${verb.dictionary} → $stem", "ㅂ → 우: $stem → ${stripped}우", "${stripped}우 + ㅂ시다 = ${stripped}웁시다"),
                    true,
                    "ㅂ अनियमित क्रियामा 'ㅂ' झरेर '우' हुन्छ र 'ㅂ시다' जोडिन्छ।"
                )
            }
            verb.irregularType == VerbIrregularType.S_IRREGULAR -> {
                val stripped = replaceLastJong(stem, JONG_NONE)
                MorphResult(
                    "${stripped}읍시다",
                    listOf("${verb.dictionary} → $stem", "ㅅ लोप: $stem → $stripped", "$stripped + 읍시다 = ${stripped}읍시다"),
                    true,
                    "ㅅ अनियमित क्रियामा 'ㅅ' झरेर '읍시다' जोडिन्छ।"
                )
            }
            isRieulEnding(stem) -> {
                val form = replaceLastJong(stem, JONG_BIEUP) + "시다"
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem", "ㄹ लोप + ㅂ시다 → $form"),
                    true,
                    "ㄹ-अन्त क्रियामा 'ㅂ' अगाडि 'ㄹ' हट्छ र '-ㅂ시다' जोडिन्छ।"
                )
            }
            hasBatchim(stem) -> MorphResult(
                "${stem}읍시다",
                listOf("${verb.dictionary} → $stem (받침 छ)", "$stem + 읍시다 = ${stem}읍시다"),
                false,
                "받침 भएको क्रियामा '-읍시다' जोडिन्छ।"
            )
            else -> {
                val form = replaceLastJong(stem, JONG_BIEUP) + "시다"
                MorphResult(
                    form,
                    listOf("${verb.dictionary} → $stem (받침 छैन)", "$stem + ㅂ시다 = $form"),
                    false,
                    "받침 नभएको क्रियामा 'ㅂ' तल राखेर '-ㅂ시다' जोडिन्छ।"
                )
            }
        }
    }

    /**
     * Attaches `-(느)ㄴ/다면` (plain hypothetical conditional).
     */
    fun attachDamyeon(verb: DailyVerbEntry): MorphResult {
        val plain = attachPlainNda(verb)
        val form = plain.form.dropLast(1) + "다면"
        return MorphResult(
            form = form,
            steps = plain.steps + listOf("${plain.form} → $form"),
            isIrregularChange = plain.isIrregularChange,
            whyRuleNe = if (verb.isAdjective) {
                "विशेषणमा सिधै '-다면' जोडिन्छ।"
            } else {
                "क्रियामा सादा रूप '${plain.form}' बाट '-ㄴ다면 / -는다면' बनाइन्छ।"
            }
        )
    }

    /**
     * Attaches declarative reported speech `-(느)ㄴ/다고 하다`.
     */
    fun attachDago(verb: DailyVerbEntry): MorphResult {
        val plain = attachPlainNda(verb)
        val form = plain.form + "고 하다"
        return MorphResult(
            form = form,
            steps = plain.steps + listOf("${plain.form} + 고 하다 = $form"),
            isIrregularChange = plain.isIrregularChange,
            whyRuleNe = "प्रत्यक्ष वाक्यांशको सादा रूप '${plain.form}' मा '-고 하다' जोडेर अप्रत्यक्ष कथन बनाइन्छ।"
        )
    }

    /**
     * Attaches `안 / 못` short negation, placing the negator before `하다` for separable
     * noun+하다 verbs (e.g. `공부 안 하다`, NOT `안 공부하다`).
     */
    fun attachShortNeg(verb: DailyVerbEntry, negator: String = "안"): String {
        val sep = verb.separablePrefix
        return if (sep != null) {
            val tail = verb.dictionary.removePrefix(sep)
            "$sep $negator $tail"
        } else {
            "$negator ${verb.dictionary}"
        }
    }

    fun attachShortNegPolite(verb: DailyVerbEntry, negator: String = "안"): String {
        val polite = "${attachAoEo(verb).form}요"
        val sep = verb.separablePrefix
        return if (sep != null) {
            val tail = polite.removePrefix(sep)
            "$sep $negator $tail"
        } else {
            "$negator $polite"
        }
    }

    /**
     * Attaches `-(으)시` honorific stem, using real Korean lexical honorifics where required
     * (e.g., `먹다/마시다 → 드시`, `자다 → 주무시`, `묻다 → 여쭈`).
     */
    fun attachHonorificStem(verb: DailyVerbEntry): MorphResult {
        val override = verb.honorificOverrideStem
        return if (override != null && verb.id != "ask") {
            MorphResult(
                form = override,
                steps = listOf(
                    "${verb.dictionary} (मूल रूप)",
                    "विशेष आदरार्थी रूप: ${override}다 (धातु: $override)"
                ),
                isIrregularChange = true,
                whyRuleNe = verb.honorificNoteNe ?: "'${verb.dictionary}' को विशेष आदरार्थी क्रिया '${override}다' प्रयोग हुन्छ।"
            )
        } else {
            val res = attachEu(
                verb = verb,
                afterVowel = "시",
                afterConsonant = "으시",
                dropRieul = true,
                ruleDescNe = "कर्ताप्रति आदर देखाउन धातुमा '-(으)시' जोडिन्छ।"
            )
            if (verb.honorificNoteNe != null) {
                res.copy(whyRuleNe = "${res.whyRuleNe} (${verb.honorificNoteNe})")
            } else {
                res
            }
        }
    }
}
