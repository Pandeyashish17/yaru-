package com.example.data

data class HangulConsonant(
    val char: String,
    val nameKorean: String,
    val nameEnglish: String,
    val soundEnglish: String,
    val soundNepali: String,
    val isDouble: Boolean,
    val unicodeInitialIndex: Int,
    val engPrefix: String,
    val nepBase: String,
    val nepHalf: String
) {
    val pronunciationSyllable: String
        get() = when (char) {
            "ㄱ" -> "그"
            "ㄴ" -> "느"
            "ㄷ" -> "드"
            "ㄹ" -> "르"
            "ㅁ" -> "므"
            "ㅂ" -> "브"
            "ㅅ" -> "스"
            "ㅇ" -> "으"
            "ㅈ" -> "즈"
            "ㅊ" -> "츠"
            "ㅋ" -> "크"
            "ㅌ" -> "트"
            "ㅍ" -> "프"
            "ㅎ" -> "흐"
            "ㄲ" -> "끄"
            "ㄸ" -> "뜨"
            "ㅃ" -> "쁘"
            "ㅆ" -> "쓰"
            "ㅉ" -> "쯔"
            else -> char
        }
}

data class HangulVowel(
    val char: String,
    val soundEnglish: String,
    val soundNepali: String,
    val isCombined: Boolean,
    val unicodeVowelIndex: Int,
    val formation: String
)

data class HangulSyllableCombination(
    val consonantChar: String,
    val vowelChar: String,
    val syllable: String,
    val englishPronunciation: String,
    val nepaliPronunciation: String,
    val formation: String,
    val isCombinedVowel: Boolean
)

object HangulAlphabetData {

    // 19 Consonants (14 Basic + 5 Double)
    val CONSONANTS = listOf(
        HangulConsonant("ㄱ", "기역", "Giyeok", "g / k", "ग / क", false, 0, "g", "ग", "ग्"),
        HangulConsonant("ㄴ", "니은", "Nieun", "n", "न", false, 2, "n", "न", "न्"),
        HangulConsonant("ㄷ", "디귿", "Digeut", "d / t", "द / त", false, 3, "d", "द", "द्"),
        HangulConsonant("ㄹ", "리을", "Rieul", "r / l", "र / ल", false, 5, "r", "र", "र्"),
        HangulConsonant("ㅁ", "미음", "Mieum", "m", "म", false, 6, "m", "म", "म्"),
        HangulConsonant("ㅂ", "비읍", "Bieup", "b / p", "ब / प", false, 7, "b", "ब", "ब्"),
        HangulConsonant("ㅅ", "시옷", "Siot", "s", "स", false, 9, "s", "स", "स्"),
        HangulConsonant("ㅇ", "이응", "Ieung", "silent / ng", "मौन (Silent)", false, 11, "", "", ""),
        HangulConsonant("ㅈ", "지읒", "Jieut", "j / ch", "ज / च", false, 12, "j", "ज", "ज्"),
        HangulConsonant("ㅊ", "치읓", "Chieut", "ch", "छ", false, 14, "ch", "छ", "छ्"),
        HangulConsonant("ㅋ", "키읔", "Kieuk", "k", "ख", false, 15, "k", "ख", "ख्"),
        HangulConsonant("ㅌ", "티읕", "Tieut", "t", "थ", false, 16, "t", "थ", "थ्"),
        HangulConsonant("ㅍ", "피읖", "Pieup", "p", "फ", false, 17, "p", "फ", "फ्"),
        HangulConsonant("ㅎ", "히읗", "Hieut", "h", "ह", false, 18, "h", "ह", "ह्"),
        HangulConsonant("ㄲ", "쌍기역", "Ssanggiyeok", "kk", "क", true, 1, "kk", "क", "क्"),
        HangulConsonant("ㄸ", "쌍디귿", "Ssangdigeut", "tt", "त", true, 4, "tt", "त", "त्"),
        HangulConsonant("ㅃ", "쌍비읍", "Ssangbieup", "pp", "प", true, 8, "pp", "प", "प्"),
        HangulConsonant("ㅆ", "쌍시옷", "Ssangsiot", "ss", "स", true, 10, "ss", "स", "स्"),
        HangulConsonant("ㅉ", "쌍지읒", "Ssangjieut", "jj", "च", true, 13, "jj", "च", "च्")
    )

    // 10 Basic Vowels
    val BASIC_VOWELS = listOf(
        HangulVowel("ㅏ", "a", "आ", false, 0, "मूल ठाडो स्वर (Vertical vowel)"),
        HangulVowel("ㅑ", "ya", "या", false, 2, "ㅏ मा दुई धर्का"),
        HangulVowel("ㅓ", "eo", "अ-जस्तो", false, 4, "बायाँ फर्केको ठाडो स्वर"),
        HangulVowel("ㅕ", "yeo", "यअ-जस्तो", false, 6, "ㅓ मा दुई धर्का"),
        HangulVowel("ㅗ", "o", "ओ", false, 8, "माथितिर फर्केको तेर्सो स्वर"),
        HangulVowel("ㅛ", "yo", "यो", false, 12, "ㅗ मा दुई धर्का"),
        HangulVowel("ㅜ", "u", "उ", false, 13, "तलतिर फर्केको तेर्सो स्वर"),
        HangulVowel("ㅠ", "yu", "यु", false, 17, "ㅜ मा दुई धर्का"),
        HangulVowel("ㅡ", "eu", "उ (approximate)", false, 18, "तेर्सो धर्को स्वर (Flat vowel)"),
        HangulVowel("ㅣ", "i", "इ", false, 20, "ठाडो धर्को स्वर (Vertical vowel)")
    )

    // 11 Combined Vowels
    val COMBINED_VOWELS = listOf(
        HangulVowel("ㅐ", "ae", "ए-जस्तो", true, 1, "ㅏ + ㅣ = ㅐ"),
        HangulVowel("ㅒ", "yae", "ये-जस्तो", true, 3, "ㅑ + ㅣ = ㅒ"),
        HangulVowel("ㅔ", "e", "ए", true, 5, "ㅓ + ㅣ = ㅔ"),
        HangulVowel("ㅖ", "ye", "ये-जस्तो", true, 7, "ㅕ + ㅣ = ㅖ"),
        HangulVowel("ㅘ", "wa", "वा", true, 9, "ㅗ + ㅏ = ㅘ"),
        HangulVowel("ㅙ", "wae", "वे-जस्तो", true, 10, "ㅗ + ㅐ = ㅙ"),
        HangulVowel("ㅚ", "oe", "ओए-जस्तो", true, 11, "ㅗ + ㅣ = ㅚ"),
        HangulVowel("ㅝ", "wo", "व-जस्तो", true, 14, "ㅜ + ㅓ = ㅝ"),
        HangulVowel("ㅞ", "we", "वे-जस्तो", true, 15, "ㅜ + ㅔ = ㅞ"),
        HangulVowel("ㅟ", "wi", "वि", true, 16, "ㅜ + ㅣ = ㅟ"),
        HangulVowel("ㅢ", "ui", "उइ-जस्तो", true, 19, "ㅡ + ㅣ = ㅢ")
    )

    val ALL_VOWELS: List<HangulVowel> by lazy {
        BASIC_VOWELS + COMBINED_VOWELS
    }

    /**
     * Compute Unicode Hangul Syllable character:
     * Syllable = 0xAC00 + (initialIndex * 21 + vowelIndex) * 28
     */
    fun getSyllableChar(initialIndex: Int, vowelIndex: Int): String {
        val codePoint = 0xAC00 + (initialIndex * 21 + vowelIndex) * 28
        return codePoint.toChar().toString()
    }

    /**
     * Build all 399 combinations (19 consonants x 21 vowels).
     */
    val ALL_COMBINATIONS: List<HangulSyllableCombination> by lazy {
        val list = mutableListOf<HangulSyllableCombination>()
        for (c in CONSONANTS) {
            // First 10 basic vowels
            for (v in BASIC_VOWELS) {
                list.add(createCombination(c, v))
            }
            // Next 11 combined vowels
            for (v in COMBINED_VOWELS) {
                list.add(createCombination(c, v))
            }
        }
        list
    }

    /**
     * Get combinations grouped by consonant.
     */
    fun getCombinationsForConsonant(consonantChar: String): Pair<List<HangulSyllableCombination>, List<HangulSyllableCombination>> {
        val c = CONSONANTS.firstOrNull { it.char == consonantChar } ?: CONSONANTS.first()
        val basicList = BASIC_VOWELS.map { v -> createCombination(c, v) }
        val combinedList = COMBINED_VOWELS.map { v -> createCombination(c, v) }
        return Pair(basicList, combinedList)
    }

    private fun createCombination(c: HangulConsonant, v: HangulVowel): HangulSyllableCombination {
        val syllable = getSyllableChar(c.unicodeInitialIndex, v.unicodeVowelIndex)
        val formation = "${c.char} + ${v.char}"

        val engPron: String
        val nepPron: String

        if (c.char == "ㅇ") {
            // Silent initial ㅇ: purely vowel sound
            when (v.char) {
                "ㅏ" -> { engPron = "a"; nepPron = "आ" }
                "ㅑ" -> { engPron = "ya"; nepPron = "या" }
                "ㅓ" -> { engPron = "eo"; nepPron = "अ-जस्तो" }
                "ㅕ" -> { engPron = "yeo"; nepPron = "यअ-जस्तो" }
                "ㅗ" -> { engPron = "o"; nepPron = "ओ" }
                "ㅛ" -> { engPron = "yo"; nepPron = "यो" }
                "ㅜ" -> { engPron = "u"; nepPron = "उ" }
                "ㅠ" -> { engPron = "yu"; nepPron = "यु" }
                "ㅡ" -> { engPron = "eu"; nepPron = "उ (approximate)" }
                "ㅣ" -> { engPron = "i"; nepPron = "इ" }

                "ㅐ" -> { engPron = "ae"; nepPron = "ए-जस्तो" }
                "ㅒ" -> { engPron = "yae"; nepPron = "ये-जस्तो" }
                "ㅔ" -> { engPron = "e"; nepPron = "ए" }
                "ㅖ" -> { engPron = "ye"; nepPron = "ये-जस्तो" }
                "ㅘ" -> { engPron = "wa"; nepPron = "वा" }
                "ㅙ" -> { engPron = "wae"; nepPron = "वे-जस्तो" }
                "ㅚ" -> { engPron = "oe"; nepPron = "ओए-जस्तो" }
                "ㅝ" -> { engPron = "wo"; nepPron = "व-जस्तो" }
                "ㅞ" -> { engPron = "we"; nepPron = "वे-जस्तो" }
                "ㅟ" -> { engPron = "wi"; nepPron = "वि" }
                "ㅢ" -> { engPron = "ui"; nepPron = "उइ-जस्तो" }
                else -> { engPron = v.soundEnglish; nepPron = v.soundNepali }
            }
        } else {
            val ep = c.engPrefix
            val nb = c.nepBase
            val nh = c.nepHalf

            when (v.char) {
                // Table A: Basic Vowels
                "ㅏ" -> {
                    engPron = "${ep}a"
                    nepPron = "$nb" + "ा"
                }
                "ㅑ" -> {
                    engPron = "${ep}ya"
                    nepPron = if (c.char == "ㄹ") "र्‍या" else "$nh" + "या"
                }
                "ㅓ" -> {
                    engPron = "${ep}eo"
                    nepPron = "$nb" + "अ-जस्तो"
                }
                "ㅕ" -> {
                    engPron = "${ep}yeo"
                    nepPron = if (c.char == "ㄹ") "र्यअ-जस्तो" else "$nh" + "यअ-जस्तो"
                }
                "ㅗ" -> {
                    engPron = "${ep}o"
                    nepPron = "$nb" + "ो"
                }
                "ㅛ" -> {
                    engPron = "${ep}yo"
                    nepPron = if (c.char == "ㄹ") "र्यो" else "$nh" + "यो"
                }
                "ㅜ" -> {
                    engPron = "${ep}u"
                    nepPron = "$nb" + "ु"
                }
                "ㅠ" -> {
                    engPron = "${ep}yu"
                    nepPron = if (c.char == "ㄹ") "र्यु" else "$nh" + "यु"
                }
                "ㅡ" -> {
                    engPron = "${ep}eu"
                    nepPron = "$nb" + "ु (approximate)"
                }
                "ㅣ" -> {
                    engPron = "${ep}i"
                    nepPron = "$nb" + "ि"
                }

                // Table B: Combined Vowels
                "ㅐ" -> {
                    engPron = "${ep}ae"
                    nepPron = "$nb" + "े-जस्तो"
                }
                "ㅒ" -> {
                    engPron = "${ep}yae"
                    nepPron = if (c.char == "ㄹ") "र्ये-जस्तो" else "$nh" + "ये-जस्तो"
                }
                "ㅔ" -> {
                    engPron = "${ep}e"
                    nepPron = "$nb" + "े"
                }
                "ㅖ" -> {
                    engPron = "${ep}ye"
                    nepPron = if (c.char == "ㄹ") "र्ये-जस्तो" else "$nh" + "ये-जस्तो"
                }
                "ㅘ" -> {
                    engPron = "${ep}wa"
                    nepPron = if (c.char == "ㄹ") "र्वा" else "$nh" + "वा"
                }
                "ㅙ" -> {
                    engPron = "${ep}wae"
                    nepPron = if (c.char == "ㄹ") "र्वे-जस्तो" else "$nh" + "वे-जस्तो"
                }
                "ㅚ" -> {
                    engPron = "${ep}oe"
                    nepPron = "$nb" + "ोए-जस्तो"
                }
                "ㅝ" -> {
                    engPron = "${ep}wo"
                    nepPron = if (c.char == "ㄹ") "र्वअ-जस्तो" else "$nh" + "वअ-जस्तो"
                }
                "ㅞ" -> {
                    engPron = "${ep}we"
                    nepPron = if (c.char == "ㄹ") "र्वे-जस्तो" else "$nh" + "वे-जस्तो"
                }
                "ㅟ" -> {
                    engPron = "${ep}wi"
                    nepPron = if (c.char == "ㄹ") "र्वि" else "$nh" + "वि"
                }
                "ㅢ" -> {
                    engPron = "${ep}eui"
                    nepPron = "$nb" + "ुइ-जस्तो"
                }
                else -> {
                    engPron = "$ep${v.soundEnglish}"
                    nepPron = "$nb${v.soundNepali}"
                }
            }
        }

        return HangulSyllableCombination(
            consonantChar = c.char,
            vowelChar = v.char,
            syllable = syllable,
            englishPronunciation = engPron,
            nepaliPronunciation = nepPron,
            formation = formation,
            isCombinedVowel = v.isCombined
        )
    }
}
