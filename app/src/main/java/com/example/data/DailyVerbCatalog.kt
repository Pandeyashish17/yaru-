package com.example.data

/**
 * The 100 commonly used daily-life Korean verbs and adjectives powering
 * the "Verb Combinations" section and expanded Verb Practice deck.
 *
 * Original 45 verbs are kept untouched below, followed by 55 additional
 * unique verbs in [dailyVerbsExtraA] and [dailyVerbsExtraB].
 * The conjugation engine automatically generates all valid combinations
 * against the existing 156 patterns in verb_grammar.json.
 */
object DailyVerbCatalog {

    val verbs: List<DailyVerbEntry> = listOf(
        // 1. 먹다
        DailyVerbEntry(
            id = "eat", dictionary = "먹다", stem = "먹",
            nepaliMeaning = "खानु", englishMeaning = "to eat",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
            objKo = "밥을", objNe = "भात", objEn = "rice",
            neBase = "खान", nePresPolite = "खान्छु", nePresPlain = "खान्छ",
            nePast = "खाएँ", nePastPlain = "खायो", neFuture = "खानेछु", neFutureStem = "खाने",
            neImpPolite = "खानुहोस्", neImpBare = "खा", neNegStem = "नखाने",
            neGerund = "खाइरहेको", neModPast = "खाएको", neCond = "खाए", neBecause = "खाएर",
            neWhile = "खाँदै", neSuggest = "खाऔं",
            enBase = "eat", enPast = "ate", enPastPart = "eaten", enIng = "eating", enThird = "eats",
            honorificOverrideStem = "드시",
            honorificNoteNe = "'먹다' को आदरार्थी विशेष क्रिया '드시다' हुन्छ ('잡수시다' पनि प्रयोग हुन्छ)।",
            passiveKo = "먹히다", passiveNe = "खाइनु", passiveEn = "to be eaten",
            causativeKo = "먹이다", causativeNe = "खुवाउनु", causativeEn = "to feed"
        ),
        // 2. 마시다
        DailyVerbEntry(
            id = "drink", dictionary = "마시다", stem = "마시",
            nepaliMeaning = "पिउनु", englishMeaning = "to drink",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "물을", objNe = "पानी", objEn = "water",
            neBase = "पिउन", nePresPolite = "पिउँछु", nePresPlain = "पिउँछ",
            nePast = "पिएँ", nePastPlain = "पियो", neFuture = "पिउनेछु", neFutureStem = "पिउने",
            neImpPolite = "पिउनुहोस्", neImpBare = "पिउ", neNegStem = "नपिउने",
            neGerund = "पिइरहेको", neModPast = "पिएको", neCond = "पिए", neBecause = "पिएर",
            neWhile = "पिउँदै", neSuggest = "पिऔं",
            enBase = "drink", enPast = "drank", enPastPart = "drunk", enIng = "drinking", enThird = "drinks",
            honorificOverrideStem = "드시",
            honorificNoteNe = "'마시다' को आदरार्थी विशेष क्रिया '드시다' हो।",
            irregularNoteNe = "'시 + 어' मिलेर '셔' (마셔요, 마셨어요) बन्छ।"
        ),
        // 3. 가다
        DailyVerbEntry(
            id = "go", dictionary = "가다", stem = "가",
            nepaliMeaning = "जानु", englishMeaning = "to go",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "회사에", objNe = "कम्पनीमा", objEn = "to the company",
            neBase = "जान", nePresPolite = "जान्छु", nePresPlain = "जान्छ",
            nePast = "गएँ", nePastPlain = "गयो", neFuture = "जानेछु", neFutureStem = "जाने",
            neImpPolite = "जानुहोस्", neImpBare = "जा", neNegStem = "नजाने",
            neGerund = "जाँदै गरेको", neModPast = "गएको", neCond = "गए", neBecause = "गएर",
            neWhile = "जाँदै", neSuggest = "जाऔं",
            enBase = "go", enPast = "went", enPastPart = "gone", enIng = "going", enThird = "goes",
            allowsKeepResult = false,
            irregularNoteNe = "समान स्वर '가 + 아' दोहोरिँदा एउटै '가' (가요, 갔어요) रहन्छ।"
        ),
        // 4. 오다
        DailyVerbEntry(
            id = "come", dictionary = "오다", stem = "오",
            nepaliMeaning = "आउनु", englishMeaning = "to come",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "집에", objNe = "घरमा", objEn = "home",
            neBase = "आउन", nePresPolite = "आउँछु", nePresPlain = "आउँछ",
            nePast = "आएँ", nePastPlain = "आयो", neFuture = "आउनेछु", neFutureStem = "आउने",
            neImpPolite = "आउनुहोस्", neImpBare = "आऊ", neNegStem = "नआउने",
            neGerund = "आइरहेको", neModPast = "आएको", neCond = "आए", neBecause = "आएर",
            neWhile = "आउँदै", neSuggest = "आऔं",
            enBase = "come", enPast = "came", enPastPart = "come", enIng = "coming", enThird = "comes",
            allowsKeepResult = false,
            irregularNoteNe = "'오 + 아' मिलेर '와' (와요, 왔어요) बन्छ।"
        ),
        // 5. 보다
        DailyVerbEntry(
            id = "watch", dictionary = "보다", stem = "보",
            nepaliMeaning = "हेर्नु", englishMeaning = "to see / watch",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "영화를", objNe = "फिल्म", objEn = "a movie",
            neBase = "हेर्न", nePresPolite = "हेर्छु", nePresPlain = "हेर्छ",
            nePast = "हेरें", nePastPlain = "हेर्यो", neFuture = "हेर्नेछु", neFutureStem = "हेर्ने",
            neImpPolite = "हेर्नुहोस्", neImpBare = "हेर", neNegStem = "नहेर्ने",
            neGerund = "हेरिरहेको", neModPast = "हेरेको", neCond = "हेरे", neBecause = "हेरेर",
            neWhile = "हेर्दै", neSuggest = "हेरौं",
            enBase = "watch", enPast = "watched", enPastPart = "watched", enIng = "watching", enThird = "watches",
            passiveKo = "보이다", passiveNe = "देखिनु", passiveEn = "to be seen",
            irregularNoteNe = "'보 + 아' मिलेर '봐' (봐요, 봤어요) बन्छ।"
        ),
        // 6. 듣다
        DailyVerbEntry(
            id = "listen", dictionary = "듣다", stem = "듣",
            nepaliMeaning = "सुन्नु", englishMeaning = "to listen / hear",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.D_IRREGULAR,
            objKo = "음악을", objNe = "संगीत", objEn = "music",
            neBase = "सुन्न", nePresPolite = "सुन्छु", nePresPlain = "सुन्छ",
            nePast = "सुनें", nePastPlain = "सुन्यो", neFuture = "सुन्नेछु", neFutureStem = "सुन्ने",
            neImpPolite = "सुन्नुहोस्", neImpBare = "सुन", neNegStem = "नसुन्ने",
            neGerund = "सुनिरहेको", neModPast = "सुनेको", neCond = "सुने", neBecause = "सुनेर",
            neWhile = "सुन्दै", neSuggest = "सुनौं",
            enBase = "listen to", enPast = "listened to", enPastPart = "listened to", enIng = "listening to", enThird = "listens to",
            passiveKo = "들리다", passiveNe = "सुनिनु", passiveEn = "to be heard",
            irregularNoteNe = "ㄷ अनियमित: स्वर प्रत्यय आउँदा '듣' बदलियर '들' हुन्छ (들어요, 들었어요, 들을 거예요, 들으면)।"
        ),
        // 7. 읽다
        DailyVerbEntry(
            id = "read", dictionary = "읽다", stem = "읽",
            nepaliMeaning = "पढ्नु", englishMeaning = "to read",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
            objKo = "책을", objNe = "किताब", objEn = "a book",
            neBase = "पढ्न", nePresPolite = "पढ्छु", nePresPlain = "पढ्छ",
            nePast = "पढें", nePastPlain = "पढ्यो", neFuture = "पढ्नेछु", neFutureStem = "पढ्ने",
            neImpPolite = "पढ्नुहोस्", neImpBare = "पढ", neNegStem = "नपढ्ने",
            neGerund = "पढिरहेको", neModPast = "पढेको", neCond = "पढे", neBecause = "पढेर",
            neWhile = "पढ्दै", neSuggest = "पढौं",
            enBase = "read", enPast = "read", enPastPart = "read", enIng = "reading", enThird = "reads",
            passiveKo = "읽히다", passiveNe = "पढिनु", passiveEn = "to be read",
            causativeKo = "읽히다", causativeNe = "पढाउनु", causativeEn = "to make read"
        ),
        // 8. 쓰다
        DailyVerbEntry(
            id = "write", dictionary = "쓰다", stem = "쓰",
            nepaliMeaning = "लेख्नु", englishMeaning = "to write",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.EU_DROP,
            objKo = "일기를", objNe = "डायरी", objEn = "a diary",
            neBase = "लेख्न", nePresPolite = "लेख्छु", nePresPlain = "लेख्छ",
            nePast = "लेखें", nePastPlain = "लेख्यो", neFuture = "लेख्नेछु", neFutureStem = "लेख्ने",
            neImpPolite = "लेख्नुहोस्", neImpBare = "लेख", neNegStem = "नलेख्ने",
            neGerund = "लेखिरहेको", neModPast = "लेखेको", neCond = "लेखे", neBecause = "लेखेर",
            neWhile = "लेख्दै", neSuggest = "लेखौं",
            enBase = "write", enPast = "wrote", enPastPart = "written", enIng = "writing", enThird = "writes",
            passiveKo = "쓰이다", passiveNe = "लेखिनु / प्रयोग हुनु", passiveEn = "to be written / used",
            irregularNoteNe = "ㅡ लोप: '-어' आउँदा 'ㅡ' झरेर '써' (써요, 썼어요) बन्छ।"
        ),
        // 9. 자다
        DailyVerbEntry(
            id = "sleep", dictionary = "자다", stem = "자",
            nepaliMeaning = "सुत्नु", englishMeaning = "to sleep",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "일찍", objNe = "चाँडै", objEn = "early",
            neBase = "सुत्न", nePresPolite = "सुत्छु", nePresPlain = "सुत्छ",
            nePast = "सुतें", nePastPlain = "सुत्यो", neFuture = "सुत्नेछु", neFutureStem = "सुत्ने",
            neImpPolite = "सुत्नुहोस्", neImpBare = "सुत", neNegStem = "नसुत्ने",
            neGerund = "सुतिरहेको", neModPast = "सुतेको", neCond = "सुते", neBecause = "सुतेर",
            neWhile = "सुत्दै", neSuggest = "सुतौं",
            enBase = "sleep", enPast = "slept", enPastPart = "slept", enIng = "sleeping", enThird = "sleeps",
            honorificOverrideStem = "주무시",
            honorificNoteNe = "'자다' को आदरार्थी विशेष क्रिया '주무시다' हो।",
            allowsBenefactive = false,
            allowsKeepResult = false,
            causativeKo = "재우다", causativeNe = "सुताउनु", causativeEn = "to put to sleep"
        ),
        // 10. 일어나다
        DailyVerbEntry(
            id = "wake_up", dictionary = "일어나다", stem = "일어나",
            nepaliMeaning = "उठ्नु", englishMeaning = "to wake up / get up",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "아침에", objNe = "बिहान", objEn = "in the morning",
            neBase = "उठ्न", nePresPolite = "उठ्छु", nePresPlain = "उठ्छ",
            nePast = "उठें", nePastPlain = "उठ्यो", neFuture = "उठ्नेछु", neFutureStem = "उठ्ने",
            neImpPolite = "उठ्नुहोस्", neImpBare = "उठ", neNegStem = "नउठ्ने",
            neGerund = "उठिरहेको", neModPast = "उठेको", neCond = "उठे", neBecause = "उठेर",
            neWhile = "उठ्दै", neSuggest = "उठौं",
            enBase = "wake up", enPast = "woke up", enPastPart = "woken up", enIng = "waking up", enThird = "wakes up",
            allowsKeepResult = false,
            causativeKo = "일으키다", causativeNe = "उठाउनु", causativeEn = "to raise / wake up"
        ),
        // 11. 앉다
        DailyVerbEntry(
            id = "sit", dictionary = "앉다", stem = "앉",
            nepaliMeaning = "बस्नु", englishMeaning = "to sit",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
            objKo = "의자에", objNe = "कुर्सीमा", objEn = "on the chair",
            neBase = "बस्न", nePresPolite = "बस्छु", nePresPlain = "बस्छ",
            nePast = "बसें", nePastPlain = "बस्यो", neFuture = "बस्नेछु", neFutureStem = "बस्ने",
            neImpPolite = "बस्नुहोस्", neImpBare = "बस", neNegStem = "नबस्ने",
            neGerund = "बसिरहेको", neModPast = "बसेको", neCond = "बसे", neBecause = "बसेर",
            neWhile = "बस्दै", neSuggest = "बसौं",
            enBase = "sit", enPast = "sat", enPastPart = "sat", enIng = "sitting", enThird = "sits",
            allowsPassiveState = true,
            allowsKeepResult = false,
            causativeKo = "앉히다", causativeNe = "बसाउनु", causativeEn = "to seat someone"
        ),
        // 12. 서다
        DailyVerbEntry(
            id = "stand", dictionary = "서다", stem = "서",
            nepaliMeaning = "उभिनु", englishMeaning = "to stand",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "앞에", objNe = "अगाडि", objEn = "in front",
            neBase = "उभिन", nePresPolite = "उभिन्छु", nePresPlain = "उभिन्छ",
            nePast = "उभिएँ", nePastPlain = "उभियो", neFuture = "उभिनेछु", neFutureStem = "उभिने",
            neImpPolite = "उभिनुहोस्", neImpBare = "उभि", neNegStem = "नउभिने",
            neGerund = "उभिरहेको", neModPast = "उभिएको", neCond = "उभिए", neBecause = "उभिएर",
            neWhile = "उभिँदै", neSuggest = "उभिऔं",
            enBase = "stand", enPast = "stood", enPastPart = "stood", enIng = "standing", enThird = "stands",
            allowsPassiveState = true,
            allowsKeepResult = false,
            causativeKo = "세우다", causativeNe = "उभ्याउनु / रोक्नु", causativeEn = "to stand up / park",
            irregularNoteNe = "'서 + 어' दोहोरिँदा एउटै '서' (서요, 섰어요) रहन्छ।"
        ),
        // 13. 걷다
        DailyVerbEntry(
            id = "walk", dictionary = "걷다", stem = "걷",
            nepaliMeaning = "हिँड्नु", englishMeaning = "to walk",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.D_IRREGULAR,
            objKo = "공원에서", objNe = "पार्कमा", objEn = "in the park",
            neBase = "हिँड्न", nePresPolite = "हिँड्छु", nePresPlain = "हिँड्छ",
            nePast = "हिँडें", nePastPlain = "हिँड्यो", neFuture = "हिँड्नेछु", neFutureStem = "हिँड्ने",
            neImpPolite = "हिँड्नुहोस्", neImpBare = "हिँड", neNegStem = "नहिँड्ने",
            neGerund = "हिँडिरहेको", neModPast = "हिँडेको", neCond = "हिँडे", neBecause = "हिँडेर",
            neWhile = "हिँड्दै", neSuggest = "हिँडौं",
            enBase = "walk", enPast = "walked", enPastPart = "walked", enIng = "walking", enThird = "walks",
            allowsKeepResult = false,
            irregularNoteNe = "ㄷ अनियमित: स्वर प्रत्यय आउँदा '걷' बदलियर '걸' हुन्छ (걸어요, 걸었어요, 걸을 거예요, 걸으면)।"
        ),
        // 14. 뛰다
        DailyVerbEntry(
            id = "run", dictionary = "뛰다", stem = "뛰",
            nepaliMeaning = "दौडनु", englishMeaning = "to run / jump",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
            objKo = "운동장에서", objNe = "खेलमैदानमा", objEn = "on the field",
            neBase = "दौडन", nePresPolite = "दौडन्छु", nePresPlain = "दौडन्छ",
            nePast = "दौडें", nePastPlain = "दौडियो", neFuture = "दौडनेछु", neFutureStem = "दौडने",
            neImpPolite = "दौडनुहोस्", neImpBare = "दौड", neNegStem = "नदौडने",
            neGerund = "दौडिरहेको", neModPast = "दौडेको", neCond = "दौडे", neBecause = "दौडेर",
            neWhile = "दौडँदै", neSuggest = "दौडौं",
            enBase = "run", enPast = "ran", enPastPart = "run", enIng = "running", enThird = "runs",
            allowsKeepResult = false
        ),
        // 15. 만들다
        DailyVerbEntry(
            id = "make", dictionary = "만들다", stem = "만들",
            nepaliMeaning = "बनाउनु", englishMeaning = "to make",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.RIEUL_ENDING,
            objKo = "음식을", objNe = "खाना", objEn = "food",
            neBase = "बनाउन", nePresPolite = "बनाउँछु", nePresPlain = "बनाउँछ",
            nePast = "बनाएँ", nePastPlain = "बनायो", neFuture = "बनाउनेछु", neFutureStem = "बनाउने",
            neImpPolite = "बनाउनुहोस्", neImpBare = "बनाऊ", neNegStem = "नबनाउने",
            neGerund = "बनाइरहेको", neModPast = "बनाएको", neCond = "बनाए", neBecause = "बनाएर",
            neWhile = "बनाउँदै", neSuggest = "बनाऔं",
            enBase = "make", enPast = "made", enPastPart = "made", enIng = "making", enThird = "makes",
            irregularNoteNe = "ㄹ लोप: '만드세요, 만드는, 만듭니다, 만든다' मा 'ㄹ' हट्छ; तर '만들면, 만들면서, 만들려고' मा 'ㄹ' रहन्छ।"
        ),
        // 16. 사다
        DailyVerbEntry(
            id = "buy", dictionary = "사다", stem = "사",
            nepaliMeaning = "किन्नु", englishMeaning = "to buy",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "과일을", objNe = "फलफूल", objEn = "fruit",
            neBase = "किन्न", nePresPolite = "किन्छु", nePresPlain = "किन्छ",
            nePast = "किनें", nePastPlain = "किन्यो", neFuture = "किन्नेछु", neFutureStem = "किन्ने",
            neImpPolite = "किन्नुहोस्", neImpBare = "किन", neNegStem = "नकिन्ने",
            neGerund = "किनिरहेको", neModPast = "किनेको", neCond = "किने", neBecause = "किनेर",
            neWhile = "किन्दै", neSuggest = "किनौं",
            enBase = "buy", enPast = "bought", enPastPart = "bought", enIng = "buying", enThird = "buys"
        ),
        // 17. 팔다
        DailyVerbEntry(
            id = "sell", dictionary = "팔다", stem = "팔",
            nepaliMeaning = "बेच्नु", englishMeaning = "to sell",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.RIEUL_ENDING,
            objKo = "가게에서", objNe = "पसलमा", objEn = "at the shop",
            neBase = "बेच्न", nePresPolite = "बेच्छु", nePresPlain = "बेच्छ",
            nePast = "बेचें", nePastPlain = "बेच्यो", neFuture = "बेच्नेछु", neFutureStem = "बेच्ने",
            neImpPolite = "बेच्नुहोस्", neImpBare = "बेच", neNegStem = "नबेच्ने",
            neGerund = "बेचिरहेको", neModPast = "बेचेको", neCond = "बेचे", neBecause = "बेचेर",
            neWhile = "बेच्दै", neSuggest = "बेचौं",
            enBase = "sell", enPast = "sold", enPastPart = "sold", enIng = "selling", enThird = "sells",
            passiveKo = "팔리다", passiveNe = "बिक्री हुनु", passiveEn = "to be sold",
            irregularNoteNe = "ㄹ लोप: '파세요, 파는, 팝니다, 판다' मा 'ㄹ' हट्छ; '팔면, 팔면서, 팔려고' मा 'ㄹ' रहन्छ।"
        ),
        // 18. 주다
        DailyVerbEntry(
            id = "give", dictionary = "주다", stem = "주",
            nepaliMeaning = "दिनु", englishMeaning = "to give",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "선물을", objNe = "उपहार", objEn = "a gift",
            neBase = "दिन", nePresPolite = "दिन्छु", nePresPlain = "दिन्छ",
            nePast = "दिएँ", nePastPlain = "दियो", neFuture = "दिनेछु", neFutureStem = "दिने",
            neImpPolite = "दिनुहोस्", neImpBare = "दे", neNegStem = "नदिने",
            neGerund = "दिइरहेको", neModPast = "दिएको", neCond = "दिए", neBecause = "दिएर",
            neWhile = "दिँदै", neSuggest = "दिऔं",
            enBase = "give", enPast = "gave", enPastPart = "given", enIng = "giving", enThird = "gives",
            honorificNoteNe = "उच्च आदरार्थी व्यक्तिलाई दिँदा '드리다' प्रयोग गरिन्छ।",
            irregularNoteNe = "'주 + 어' मिलेर '줘' (줘요, 줬어요) बन्छ।"
        ),
        // 19. 받다
        DailyVerbEntry(
            id = "receive", dictionary = "받다", stem = "받",
            nepaliMeaning = "पाउनु", englishMeaning = "to receive / get",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
            objKo = "월급을", objNe = "तलब", objEn = "salary",
            neBase = "पाउन", nePresPolite = "पाउँछु", nePresPlain = "पाउँछ",
            nePast = "पाएँ", nePastPlain = "पायो", neFuture = "पाउनेछु", neFutureStem = "पाउने",
            neImpPolite = "पाउनुहोस्", neImpBare = "पाऊ", neNegStem = "नपाउने",
            neGerund = "पाइरहेको", neModPast = "पाएको", neCond = "पाए", neBecause = "पाएर",
            neWhile = "पाउँदै", neSuggest = "पाऔं",
            enBase = "receive", enPast = "received", enPastPart = "received", enIng = "receiving", enThird = "receives"
        ),
        // 20. 배우다
        DailyVerbEntry(
            id = "learn", dictionary = "배우다", stem = "배우",
            nepaliMeaning = "सिक्नु", englishMeaning = "to learn",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "한국어를", objNe = "कोरियन भाषा", objEn = "Korean",
            neBase = "सिक्न", nePresPolite = "सिक्छु", nePresPlain = "सिक्छ",
            nePast = "सिकें", nePastPlain = "सिक्यो", neFuture = "सिक्नेछु", neFutureStem = "सिक्ने",
            neImpPolite = "सिक्नुहोस्", neImpBare = "सिक", neNegStem = "नसिक्ने",
            neGerund = "सिकिरहेको", neModPast = "सिकेको", neCond = "सिके", neBecause = "सिकेर",
            neWhile = "सिक्दै", neSuggest = "सिकौं",
            enBase = "learn", enPast = "learned", enPastPart = "learned", enIng = "learning", enThird = "learns",
            irregularNoteNe = "'우 + 어' मिलेर '워' (배워요, 배웠어요) बन्छ।"
        ),
        // 21. 가르치다
        DailyVerbEntry(
            id = "teach", dictionary = "가르치다", stem = "가르치",
            nepaliMeaning = "सिकाउनु", englishMeaning = "to teach",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "학생을", objNe = "विद्यार्थीलाई", objEn = "a student",
            neBase = "सिकाउन", nePresPolite = "सिकाउँछु", nePresPlain = "सिकाउँछ",
            nePast = "सिकाएँ", nePastPlain = "सिकायो", neFuture = "सिकाउनेछु", neFutureStem = "सिकाउने",
            neImpPolite = "सिकाउनुहोस्", neImpBare = "सिकाऊ", neNegStem = "नसिकाउने",
            neGerund = "सिकाइरहेको", neModPast = "सिकाएको", neCond = "सिकाए", neBecause = "सिकाएर",
            neWhile = "सिकाउँदै", neSuggest = "सिकाऔं",
            enBase = "teach", enPast = "taught", enPastPart = "taught", enIng = "teaching", enThird = "teaches",
            irregularNoteNe = "'치 + 어' मिलेर '쳐' (가르쳐요, 가르쳤어요) बन्छ।"
        ),
        // 22. 공부하다
        DailyVerbEntry(
            id = "study", dictionary = "공부하다", stem = "공부하",
            nepaliMeaning = "अध्ययन गर्नु", englishMeaning = "to study",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
            objKo = "도서관에서", objNe = "पुस्तकालयमा", objEn = "at the library",
            neBase = "अध्ययन गर्न", nePresPolite = "अध्ययन गर्छु", nePresPlain = "अध्ययन गर्छ",
            nePast = "अध्ययन गरें", nePastPlain = "अध्ययन गर्यो", neFuture = "अध्ययन गर्नेछु", neFutureStem = "अध्ययन गर्ने",
            neImpPolite = "अध्ययन गर्नुहोस्", neImpBare = "अध्ययन गर", neNegStem = "अध्ययन नगर्ने",
            neGerund = "अध्ययन गरिरहेको", neModPast = "अध्ययन गरेको", neCond = "अध्ययन गरे", neBecause = "अध्ययन गरेर",
            neWhile = "अध्ययन गर्दै", neSuggest = "अध्ययन गरौं",
            enBase = "study", enPast = "studied", enPastPart = "studied", enIng = "studying", enThird = "studies",
            separablePrefix = "공부",
            irregularNoteNe = "'하다' सधैं '해' (공부해요, 공부했어요) बन्छ; छोटो नकारात्मकमा '공부 안 해요 / 공부 못 해요' हुन्छ।"
        ),
        // 23. 일하다
        DailyVerbEntry(
            id = "work", dictionary = "일하다", stem = "일하",
            nepaliMeaning = "काम गर्नु", englishMeaning = "to work",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
            objKo = "공장에서", objNe = "कारखानामा", objEn = "at the factory",
            neBase = "काम गर्न", nePresPolite = "काम गर्छु", nePresPlain = "काम गर्छ",
            nePast = "काम गरें", nePastPlain = "काम गर्यो", neFuture = "काम गर्नेछु", neFutureStem = "काम गर्ने",
            neImpPolite = "काम गर्नुहोस्", neImpBare = "काम गर", neNegStem = "काम नगर्ने",
            neGerund = "काम गरिरहेको", neModPast = "काम गरेको", neCond = "काम गरे", neBecause = "काम गरेर",
            neWhile = "काम गर्दै", neSuggest = "काम गरौं",
            enBase = "work", enPast = "worked", enPastPart = "worked", enIng = "working", enThird = "works",
            separablePrefix = "일",
            irregularNoteNe = "'하다' सधैं '해' (일해요, 일했어요) बन्छ; छोटो नकारात्मकमा '일 안 해요 / 일 못 해요' हुन्छ।"
        ),
        // 24. 기다리다
        DailyVerbEntry(
            id = "wait", dictionary = "기다리다", stem = "기다리",
            nepaliMeaning = "पर्खनु", englishMeaning = "to wait",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "버스를", objNe = "बस", objEn = "for the bus",
            neBase = "पर्खिन", nePresPolite = "पर्खन्छु", nePresPlain = "पर्खन्छ",
            nePast = "पर्खें", nePastPlain = "पर्खियो", neFuture = "पर्खनेछु", neFutureStem = "पर्खने",
            neImpPolite = "पर्खनुहोस्", neImpBare = "पर्ख", neNegStem = "नपर्खने",
            neGerund = "पर्खिरहेको", neModPast = "पर्खेको", neCond = "पर्खे", neBecause = "पर्खेपछि",
            neWhile = "पर्खँदै", neSuggest = "पर्खौं",
            enBase = "wait", enPast = "waited", enPastPart = "waited", enIng = "waiting", enThird = "waits",
            allowsKeepResult = false,
            irregularNoteNe = "'리 + 어' मिलेर '려' (기다려요, 기다렸어요) बन्छ।"
        ),
        // 25. 만나다
        DailyVerbEntry(
            id = "meet", dictionary = "만나다", stem = "만나",
            nepaliMeaning = "भेट्नु", englishMeaning = "to meet",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
            objKo = "친구를", objNe = "साथीलाई", objEn = "a friend",
            neBase = "भेट्न", nePresPolite = "भेट्छु", nePresPlain = "भेट्छ",
            nePast = "भेटें", nePastPlain = "भेट्यो", neFuture = "भेट्नेछु", neFutureStem = "भेट्ने",
            neImpPolite = "भेट्नुहोस्", neImpBare = "भेट", neNegStem = "नभेट्ने",
            neGerund = "भेटिरहेको", neModPast = "भेटेको", neCond = "भेटे", neBecause = "भेटेर",
            neWhile = "भेट्दै", neSuggest = "भेटौं",
            enBase = "meet", enPast = "met", enPastPart = "met", enIng = "meeting", enThird = "meets",
            allowsKeepResult = false
        ),
        // 26. 묻다 (to ask — ㄷ irregular!)
        DailyVerbEntry(
            id = "ask", dictionary = "묻다", stem = "묻",
            nepaliMeaning = "सोध्नु", englishMeaning = "to ask",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.D_IRREGULAR,
            objKo = "선생님께", objNe = "शिक्षकलाई", objEn = "the teacher",
            neBase = "सोध्न", nePresPolite = "सोध्छु", nePresPlain = "सोध्छ",
            nePast = "सोधें", nePastPlain = "सोध्यो", neFuture = "सोध्नेछु", neFutureStem = "सोध्ने",
            neImpPolite = "सोध्नुहोस्", neImpBare = "सोध", neNegStem = "नसोध्ने",
            neGerund = "सोधिरहेको", neModPast = "सोधेको", neCond = "सोधे", neBecause = "सोधेर",
            neWhile = "सोध्दै", neSuggest = "सोधौं",
            enBase = "ask", enPast = "asked", enPastPart = "asked", enIng = "asking", enThird = "asks",
            honorificOverrideStem = "여쭈",
            honorificNoteNe = "'묻다 (सोध्नु)' को विनम्र रूप '여쭙다 / 여쭤보다' हुन्छ; '묻다 (गाड्नु)' नियमित क्रिया हो।",
            allowsKeepResult = false,
            irregularNoteNe = "ㄷ अनियमित (अर्थ: सोध्नु): स्वर प्रत्यय आउँदा '묻' → '물' हुन्छ (물어요, 물었어요, 물으면)।"
        ),
        // 27. 깨닫다 (ㄷ irregular!)
        DailyVerbEntry(
            id = "realize", dictionary = "깨닫다", stem = "깨닫",
            nepaliMeaning = "महसुस गर्नु", englishMeaning = "to realize",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.D_IRREGULAR,
            objKo = "사실을", objNe = "सत्य कुरा", objEn = "the truth",
            neBase = "महसुस गर्न", nePresPolite = "महसुस गर्छु", nePresPlain = "महसुस गर्छ",
            nePast = "महसुस गरें", nePastPlain = "महसुस गर्यो", neFuture = "महसुस गर्नेछु", neFutureStem = "महसुस गर्ने",
            neImpPolite = "महसुस गर्नुहोस्", neImpBare = "महसुस गर", neNegStem = "महसुस नगर्ने",
            neGerund = "महसुस गरिरहेको", neModPast = "महसुस गरेको", neCond = "महसुस गरे", neBecause = "महसुस गरेर",
            neWhile = "महसुस गर्दै", neSuggest = "महसुस गरौं",
            enBase = "realize", enPast = "realized", enPastPart = "realized", enIng = "realizing", enThird = "realizes",
            allowsBenefactive = false,
            allowsKeepResult = false,
            irregularNoteNe = "ㄷ अनियमित: स्वर प्रत्यय आउँदा '깨닫' → '깨달' हुन्छ (깨달아요, 깨달았어요, 깨달으면)।"
        ),
        // 28. 돕다 (ㅂ irregular with 오 harmony!)
        DailyVerbEntry(
            id = "help", dictionary = "돕다", stem = "돕",
            nepaliMeaning = "सहायता गर्नु", englishMeaning = "to help",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.B_IRREGULAR,
            objKo = "동료를", objNe = "सहकर्मीलाई", objEn = "a coworker",
            neBase = "सहायता गर्न", nePresPolite = "सहायता गर्छु", nePresPlain = "सहायता गर्छ",
            nePast = "सहायता गरें", nePastPlain = "सहायता गर्यो", neFuture = "सहायता गर्नेछु", neFutureStem = "सहायता गर्ने",
            neImpPolite = "सहायता गर्नुहोस्", neImpBare = "सहायता गर", neNegStem = "सहायता नगर्ने",
            neGerund = "सहायता गरिरहेको", neModPast = "सहायता गरेको", neCond = "सहायता गरे", neBecause = "सहायता गरेर",
            neWhile = "सहायता गर्दै", neSuggest = "सहायता गरौं",
            enBase = "help", enPast = "helped", enPastPart = "helped", enIng = "helping", enThird = "helps",
            bUsesOHarmony = true,
            allowsKeepResult = false,
            irregularNoteNe = "ㅂ अनियमित (विशेष 오 नियम): '-아/어' अगाडि '돕' → '도와' (도와요, 도왔어요), र '-(으)' अगाडि '도우' (도우세요, 도우면, 도울 거예요) बन्छ।"
        ),
        // 29. 눕다 (ㅂ irregular!)
        DailyVerbEntry(
            id = "lie_down", dictionary = "눕다", stem = "눕",
            nepaliMeaning = "पल्टिनु", englishMeaning = "to lie down",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.B_IRREGULAR,
            objKo = "침대에", objNe = "ओछ्यानमा", objEn = "on the bed",
            neBase = "पल्टिन", nePresPolite = "पल्टिन्छु", nePresPlain = "पल्टिन्छ",
            nePast = "पल्टिएँ", nePastPlain = "पल्टियो", neFuture = "पल्टिनेछु", neFutureStem = "पल्टिने",
            neImpPolite = "पल्टिनुहोस्", neImpBare = "पल्ट", neNegStem = "नपल्टिने",
            neGerund = "पल्टिरहेको", neModPast = "पल्टिएको", neCond = "पल्टिए", neBecause = "पल्टिएर",
            neWhile = "पल्टिँदै", neSuggest = "पल्टिऔं",
            enBase = "lie down", enPast = "lay down", enPastPart = "lain down", enIng = "lying down", enThird = "lies down",
            allowsPassiveState = true,
            allowsBenefactive = false,
            allowsKeepResult = false,
            causativeKo = "눕히다", causativeNe = "पल्टाउनु / सुताउनु", causativeEn = "to lay someone down",
            irregularNoteNe = "ㅂ अनियमित: स्वर प्रत्यय आउँदा 'ㅂ' झरेर '우' हुन्छ (누워요, 누웠어요, 누우세요, 누울 거예요)।"
        ),
        // 30. 춥다 (ADJECTIVE, ㅂ irregular!)
        DailyVerbEntry(
            id = "cold", dictionary = "춥다", stem = "춥",
            nepaliMeaning = "चिसो हुनु", englishMeaning = "to be cold",
            wordClass = VerbWordClass.ADJECTIVE, irregularType = VerbIrregularType.B_IRREGULAR,
            objKo = "날씨가", objNe = "मौसम", objEn = "the weather",
            subjKo = "오늘", subjNe = "आज", subjEn = "Today",
            neBase = "चिसो हुन", nePresPolite = "चिसो छ", nePresPlain = "चिसो छ",
            nePast = "चिसो थियो", nePastPlain = "चिसो थियो", neFuture = "चिसो हुनेछ", neFutureStem = "चिसो हुने",
            neImpPolite = "चिसो नहुनुहोस्", neImpBare = "चिसो नहोऊ", neNegStem = "चिसो नहुने",
            neGerund = "चिसो भइरहेको", neModPast = "चिसो", neCond = "चिसो भए", neBecause = "चिसो भएर",
            neWhile = "चिसो हुँदै", neSuggest = "चिसो होऔं",
            enBase = "be cold", enPast = "was cold", enPastPart = "been cold", enIng = "being cold", enThird = "is cold",
            allowsBenefactive = false,
            allowsImperative = false,
            allowsKeepResult = false,
            irregularNoteNe = "ㅂ अनियमित विशेषण: स्वर प्रत्यय आउँदा '춥' → '추우/추워' हुन्छ (추워요, 추웠어요, 추운, 추울 거예요, 추우면)।"
        ),
        // 31. 덥다 (ADJECTIVE, ㅂ irregular!)
        DailyVerbEntry(
            id = "hot", dictionary = "덥다", stem = "덥",
            nepaliMeaning = "गर्मी हुनु", englishMeaning = "to be hot",
            wordClass = VerbWordClass.ADJECTIVE, irregularType = VerbIrregularType.B_IRREGULAR,
            objKo = "날씨가", objNe = "मौसम", objEn = "the weather",
            subjKo = "오늘", subjNe = "आज", subjEn = "Today",
            neBase = "गर्मी हुन", nePresPolite = "गर्मी छ", nePresPlain = "गर्मी छ",
            nePast = "गर्मी थियो", nePastPlain = "गर्मी थियो", neFuture = "गर्मी हुनेछ", neFutureStem = "गर्मी हुने",
            neImpPolite = "गर्मी नहुनुहोस्", neImpBare = "गर्मी नहोऊ", neNegStem = "गर्मी नहुने",
            neGerund = "गर्मी भइरहेको", neModPast = "गर्मी", neCond = "गर्मी भए", neBecause = "गर्मी भएर",
            neWhile = "गर्मी हुँदै", neSuggest = "गर्मी होऔं",
            enBase = "be hot", enPast = "was hot", enPastPart = "been hot", enIng = "being hot", enThird = "is hot",
            allowsBenefactive = false,
            allowsImperative = false,
            allowsKeepResult = false,
            irregularNoteNe = "ㅂ अनियमित विशेषण: स्वर प्रत्यय आउँदा '덥' → '더우/더워' हुन्छ (더워요, 더웠어요, 더운, 더울 거예요, 더우면)।"
        ),
        // 32. 어렵다 (ADJECTIVE, ㅂ irregular!)
        DailyVerbEntry(
            id = "difficult", dictionary = "어렵다", stem = "어렵",
            nepaliMeaning = "गाह्रो हुनु", englishMeaning = "to be difficult",
            wordClass = VerbWordClass.ADJECTIVE, irregularType = VerbIrregularType.B_IRREGULAR,
            objKo = "문법이", objNe = "व्याकरण", objEn = "grammar",
            subjKo = "한국어가", subjNe = "कोरियन भाषा", subjEn = "Korean",
            neBase = "गाह्रो हुन", nePresPolite = "गाह्रो छ", nePresPlain = "गाह्रो छ",
            nePast = "गाह्रो थियो", nePastPlain = "गाह्रो थियो", neFuture = "गाह्रो हुनेछ", neFutureStem = "गाह्रो हुने",
            neImpPolite = "गाह्रो नहुनुहोस्", neImpBare = "गाह्रो नहोऊ", neNegStem = "गाह्रो नहुने",
            neGerund = "गाह्रो भइरहेको", neModPast = "गाह्रो", neCond = "गाह्रो भए", neBecause = "गाह्रो भएर",
            neWhile = "गाह्रो हुँदै", neSuggest = "गाह्रो होऔं",
            enBase = "be difficult", enPast = "was difficult", enPastPart = "been difficult", enIng = "being difficult", enThird = "is difficult",
            allowsBenefactive = false,
            allowsImperative = false,
            allowsKeepResult = false,
            irregularNoteNe = "ㅂ अनियमित विशेषण: '어렵' → '어려우/어려워' (어려워요, 어려웠어요, 어려운, 어려울 거예요, 어려우면)।"
        ),
        // 33. 쉽다 (ADJECTIVE, ㅂ irregular!)
        DailyVerbEntry(
            id = "easy", dictionary = "쉽다", stem = "쉽",
            nepaliMeaning = "सजिलो हुनु", englishMeaning = "to be easy",
            wordClass = VerbWordClass.ADJECTIVE, irregularType = VerbIrregularType.B_IRREGULAR,
            objKo = "문제가", objNe = "प्रश्न", objEn = "the problem",
            subjKo = "이 문제가", subjNe = "यो प्रश्न", subjEn = "This problem",
            neBase = "सजिलो हुन", nePresPolite = "सजिलो छ", nePresPlain = "सजिलो छ",
            nePast = "सजिलो थियो", nePastPlain = "सजिलो थियो", neFuture = "सजिलो हुनेछ", neFutureStem = "सजिलो हुने",
            neImpPolite = "सजिलो नहुनुहोस्", neImpBare = "सजिलो नहोऊ", neNegStem = "सजिलो नहुने",
            neGerund = "सजिलो भइरहेको", neModPast = "सजिलो", neCond = "सजिलो भए", neBecause = "सजिलो भएर",
            neWhile = "सजिलो हुँदै", neSuggest = "सजिलो होऔं",
            enBase = "be easy", enPast = "was easy", enPastPart = "been easy", enIng = "being easy", enThird = "is easy",
            allowsBenefactive = false,
            allowsImperative = false,
            allowsKeepResult = false,
            irregularNoteNe = "ㅂ अनियमित विशेषण: '쉽' → '쉬우/쉬워' (쉬워요, 쉬웠어요, 쉬운, 쉬울 거예요, 쉬우면)।"
        ),
        // 34. 고르다 (르 irregular!)
        DailyVerbEntry(
            id = "choose", dictionary = "고르다", stem = "고르",
            nepaliMeaning = "छान्नु", englishMeaning = "to choose",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.RU_IRREGULAR,
            objKo = "옷을", objNe = "लुगा", objEn = "clothes",
            neBase = "छान्न", nePresPolite = "छान्छु", nePresPlain = "छान्छ",
            nePast = "छानें", nePastPlain = "छान्यो", neFuture = "छान्नेछु", neFutureStem = "छान्ने",
            neImpPolite = "छान्नुहोस्", neImpBare = "छान", neNegStem = "नछान्ने",
            neGerund = "छानिरहेको", neModPast = "छानेको", neCond = "छाने", neBecause = "छानेर",
            neWhile = "छान्दै", neSuggest = "छानौं",
            enBase = "choose", enPast = "chose", enPastPart = "chosen", enIng = "choosing", enThird = "chooses",
            irregularNoteNe = "르 अनियमित: अघिल्लो स्वर 'ㅗ' भएकोले '-아' आउँदा '골라' (골라요, 골랐어요) बन्छ।"
        ),
        // 35. 부르다 (르 irregular!)
        DailyVerbEntry(
            id = "call", dictionary = "부르다", stem = "부르",
            nepaliMeaning = "बोलाउनु", englishMeaning = "to call / sing",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.RU_IRREGULAR,
            objKo = "친구를", objNe = "साथीलाई", objEn = "a friend",
            neBase = "बोलाउन", nePresPolite = "बोलाउँछु", nePresPlain = "बोलाउँछ",
            nePast = "बोलाएँ", nePastPlain = "बोलायो", neFuture = "बोलाउनेछु", neFutureStem = "बोलाउने",
            neImpPolite = "बोलाउनुहोस्", neImpBare = "बोलाऊ", neNegStem = "नबोलाउने",
            neGerund = "बोलाइरहेको", neModPast = "बोलाएको", neCond = "बोलाए", neBecause = "बोलाएर",
            neWhile = "बोलाउँदै", neSuggest = "बोलाऔं",
            enBase = "call", enPast = "called", enPastPart = "called", enIng = "calling", enThird = "calls",
            allowsKeepResult = false,
            passiveKo = "불리다", passiveNe = "बोलाइनु", passiveEn = "to be called",
            irregularNoteNe = "르 अनियमित: अघिल्लो स्वर 'ㅜ' भएकोले '-어' आउँदा '불러' (불러요, 불렀어요) बन्छ।"
        ),
        // 36. 모르다 (르 irregular!)
        DailyVerbEntry(
            id = "not_know", dictionary = "모르다", stem = "모르",
            nepaliMeaning = "थाहा नहुनु", englishMeaning = "to not know",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.RU_IRREGULAR,
            objKo = "답을", objNe = "उत्तर", objEn = "the answer",
            neBase = "थाहा नहुन", nePresPolite = "थाहा छैन", nePresPlain = "थाहा छैन",
            nePast = "थाहा थिएन", nePastPlain = "थाहा थिएन", neFuture = "थाहा हुने छैन", neFutureStem = "थाहा नहुने",
            neImpPolite = "थाहा नपाउनुहोस्", neImpBare = "थाहा नपाऊ", neNegStem = "थाहा पाउने",
            neGerund = "थाहा नभइरहेको", neModPast = "थाहा नभएको", neCond = "थाहा नभए", neBecause = "थाहा नभएर",
            neWhile = "थाहा नहुँदै", neSuggest = "थाहा नपाऔं",
            enBase = "not know", enPast = "did not know", enPastPart = "not known", enIng = "not knowing", enThird = "does not know",
            allowsBenefactive = false,
            allowsImperative = false,
            allowsKeepResult = false,
            irregularNoteNe = "르 अनियमित: अघिल्लो स्वर 'ㅗ' भएकोले '-아' आउँदा '몰라' (몰라요, 몰랐어요) बन्छ।"
        ),
        // 37. 자르다 (르 irregular!)
        DailyVerbEntry(
            id = "cut", dictionary = "자르다", stem = "자르",
            nepaliMeaning = "काट्नु", englishMeaning = "to cut",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.RU_IRREGULAR,
            objKo = "종이를", objNe = "कागज", objEn = "paper",
            neBase = "काट्न", nePresPolite = "काट्छु", nePresPlain = "काट्छ",
            nePast = "काटें", nePastPlain = "काट्यो", neFuture = "काट्नेछु", neFutureStem = "काट्ने",
            neImpPolite = "काट्नुहोस्", neImpBare = "काट", neNegStem = "नकाट्ने",
            neGerund = "काटिरहेको", neModPast = "काटेको", neCond = "काटे", neBecause = "काटेर",
            neWhile = "काट्दै", neSuggest = "काटौं",
            enBase = "cut", enPast = "cut", enPastPart = "cut", enIng = "cutting", enThird = "cuts",
            passiveKo = "잘리다", passiveNe = "काटिनु", passiveEn = "to be cut",
            irregularNoteNe = "르 अनियमित: अघिल्लो स्वर 'ㅏ' भएकोले '-아' आउँदा '잘라' (잘라요, 잘랐어요) बन्छ।"
        ),
        // 38. 살다 (ㄹ ending!)
        DailyVerbEntry(
            id = "live", dictionary = "살다", stem = "살",
            nepaliMeaning = "बस्नु / बाँच्नु", englishMeaning = "to live",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.RIEUL_ENDING,
            objKo = "한국에서", objNe = "कोरियामा", objEn = "in Korea",
            neBase = "बस्न", nePresPolite = "बस्छु", nePresPlain = "बस्छ",
            nePast = "बसें", nePastPlain = "बस्यो", neFuture = "बस्नेछु", neFutureStem = "बस्ने",
            neImpPolite = "बस्नुहोस्", neImpBare = "बस", neNegStem = "नबस्ने",
            neGerund = "बसिरहेको", neModPast = "बसेको", neCond = "बसे", neBecause = "बसेर",
            neWhile = "बस्दै", neSuggest = "बसौं",
            enBase = "live", enPast = "lived", enPastPart = "lived", enIng = "living", enThird = "lives",
            allowsPassiveState = true,
            allowsBenefactive = false,
            allowsKeepResult = false,
            causativeKo = "살리다", causativeNe = "बचाउनु / जिवित राख्नु", causativeEn = "to save a life",
            irregularNoteNe = "ㄹ लोप: '사세요, 사는, 삽니다, 산다' मा 'ㄹ' हट्छ; '살면, 살면서, 살려고' मा 'ㄹ' रहन्छ।"
        ),
        // 39. 열다 (ㄹ ending!)
        DailyVerbEntry(
            id = "open", dictionary = "열다", stem = "열",
            nepaliMeaning = "खोल्नु", englishMeaning = "to open",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.RIEUL_ENDING,
            objKo = "창문을", objNe = "झ्याल", objEn = "the window",
            neBase = "खोल्न", nePresPolite = "खोल्छु", nePresPlain = "खोल्छ",
            nePast = "खोलें", nePastPlain = "खोल्यो", neFuture = "खोल्नेछु", neFutureStem = "खोल्ने",
            neImpPolite = "खोल्नुहोस्", neImpBare = "खोल", neNegStem = "नखोल्ने",
            neGerund = "खोलिरहेको", neModPast = "खोलेको", neCond = "खोले", neBecause = "खोलेर",
            neWhile = "खोल्दै", neSuggest = "खोलौं",
            enBase = "open", enPast = "opened", enPastPart = "opened", enIng = "opening", enThird = "opens",
            allowsPassiveState = true,
            passiveStateOverrideKo = "열려 있",
            passiveKo = "열리다", passiveNe = "खुल्नु", passiveEn = "to be opened / open",
            irregularNoteNe = "ㄹ लोप: '여세요, 여는, 엽니다, 연다' मा 'ㄹ' हट्छ; '열면, 열면서, 열려고' मा 'ㄹ' रहन्छ।"
        ),
        // 40. 닫다 (REGULAR ㄷ!)
        DailyVerbEntry(
            id = "close", dictionary = "닫다", stem = "닫",
            nepaliMeaning = "बन्द गर्नु", englishMeaning = "to close",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
            objKo = "문을", objNe = "ढोका", objEn = "the door",
            neBase = "बन्द गर्न", nePresPolite = "बन्द गर्छु", nePresPlain = "बन्द गर्छ",
            nePast = "बन्द गरें", nePastPlain = "बन्द गर्यो", neFuture = "बन्द गर्नेछु", neFutureStem = "बन्द गर्ने",
            neImpPolite = "बन्द गर्नुहोस्", neImpBare = "बन्द गर", neNegStem = "बन्द नगर्ने",
            neGerund = "बन्द गरिरहेको", neModPast = "बन्द गरेको", neCond = "बन्द गरे", neBecause = "बन्द गरेर",
            neWhile = "बन्द गर्दै", neSuggest = "बन्द गरौं",
            enBase = "close", enPast = "closed", enPastPart = "closed", enIng = "closing", enThird = "closes",
            allowsPassiveState = true,
            passiveStateOverrideKo = "닫혀 있",
            passiveKo = "닫히다", passiveNe = "बन्द हुनु", passiveEn = "to be closed",
            irregularNoteNe = "'닫다' नियमित ㄷ क्रिया हो — 'ㄷ' बदलिँदैन (닫아요, 닫으세요, 닫으면)।"
        ),
        // 41. 싣다 (ㄷ irregular!)
        DailyVerbEntry(
            id = "load", dictionary = "싣다", stem = "싣",
            nepaliMeaning = "सामान लोड गर्नु", englishMeaning = "to load",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.D_IRREGULAR,
            objKo = "짐을", objNe = "सामान", objEn = "luggage",
            neBase = "लोड गर्न", nePresPolite = "लोड गर्छु", nePresPlain = "लोड गर्छ",
            nePast = "लोड गरें", nePastPlain = "लोड गर्यो", neFuture = "लोड गर्नेछु", neFutureStem = "लोड गर्ने",
            neImpPolite = "लोड गर्नुहोस्", neImpBare = "लोड गर", neNegStem = "लोड नगर्ने",
            neGerund = "लोड गरिरहेको", neModPast = "लोड गरेको", neCond = "लोड गरे", neBecause = "लोड गरेर",
            neWhile = "लोड गर्दै", neSuggest = "लोड गरौं",
            enBase = "load", enPast = "loaded", enPastPart = "loaded", enIng = "loading", enThird = "loads",
            passiveKo = "실리다", passiveNe = "लोड गरिनु / छापिनु", passiveEn = "to be loaded",
            irregularNoteNe = "ㄷ अनियमित: स्वर प्रत्यय आउँदा '싣' बदलियर '실' हुन्छ (실어요, 실었어요, 실으면, 실을 거예요)।"
        ),
        // 42. 낫다 (ㅅ irregular!)
        DailyVerbEntry(
            id = "recover", dictionary = "낫다", stem = "낫",
            nepaliMeaning = "निको हुनु", englishMeaning = "to recover / get better",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.S_IRREGULAR,
            objKo = "감기가", objNe = "रुघाखोकी", objEn = "a cold",
            subjKo = "감기가", subjNe = "रुघा", subjEn = "The cold",
            neBase = "निको हुन", nePresPolite = "निको हुन्छ", nePresPlain = "निको हुन्छ",
            nePast = "निको भयो", nePastPlain = "निको भयो", neFuture = "निको हुनेछ", neFutureStem = "निको हुने",
            neImpPolite = "निको हुनुहोस्", neImpBare = "निको होऊ", neNegStem = "निको नहुने",
            neGerund = "निको भइरहेको", neModPast = "निको भएको", neCond = "निको भए", neBecause = "निको भएर",
            neWhile = "निको हुँदै", neSuggest = "निको होऔं",
            enBase = "recover", enPast = "recovered", enPastPart = "recovered", enIng = "recovering", enThird = "recovers",
            allowsBenefactive = false,
            allowsKeepResult = false,
            irregularNoteNe = "ㅅ अनियमित: स्वर प्रत्यय आउँदा 'ㅅ' झर्छ र स्वर मिल्दैन (나아요, 나았어요, 나으세요, 나을 거예요); व्यञ्जन अगाडि '낫' रहन्छ (낫고, 낫습니다)।"
        ),
        // 43. 짓다 (ㅅ irregular!)
        DailyVerbEntry(
            id = "build", dictionary = "짓다", stem = "짓",
            nepaliMeaning = "निर्माण गर्नु", englishMeaning = "to build",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.S_IRREGULAR,
            objKo = "집을", objNe = "घर", objEn = "a house",
            neBase = "निर्माण गर्न", nePresPolite = "निर्माण गर्छु", nePresPlain = "निर्माण गर्छ",
            nePast = "निर्माण गरें", nePastPlain = "निर्माण गर्यो", neFuture = "निर्माण गर्नेछु", neFutureStem = "निर्माण गर्ने",
            neImpPolite = "निर्माण गर्नुहोस्", neImpBare = "निर्माण गर", neNegStem = "निर्माण नगर्ने",
            neGerund = "निर्माण गरिरहेको", neModPast = "निर्माण गरेको", neCond = "निर्माण गरे", neBecause = "निर्माण गरेर",
            neWhile = "निर्माण गर्दै", neSuggest = "निर्माण गरौं",
            enBase = "build", enPast = "built", enPastPart = "built", enIng = "building", enThird = "builds",
            irregularNoteNe = "ㅅ अनियमित: स्वर प्रत्यय आउँदा 'ㅅ' झर्छ र स्वर मिल्दैन (지어요, 지었어요, 지으세요, 지을 거예요); व्यञ्जन अगाडि '짓' रहन्छ (짓고, 짓습니다)।"
        ),
        // 44. 울다 (ㄹ ending!)
        DailyVerbEntry(
            id = "cry", dictionary = "울다", stem = "울",
            nepaliMeaning = "रुनु", englishMeaning = "to cry",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.RIEUL_ENDING,
            objKo = "아기가", objNe = "बच्चा", objEn = "the baby",
            neBase = "रुन", nePresPolite = "रुन्छु", nePresPlain = "रुन्छ",
            nePast = "रोएँ", nePastPlain = "रोयो", neFuture = "रुनेछु", neFutureStem = "रुने",
            neImpPolite = "रुनुहोस्", neImpBare = "रोऊ", neNegStem = "नरुने",
            neGerund = "रोइरहेको", neModPast = "रोएको", neCond = "रोए", neBecause = "रोएर",
            neWhile = "रुँदै", neSuggest = "रोऔं",
            enBase = "cry", enPast = "cried", enPastPart = "cried", enIng = "crying", enThird = "cries",
            allowsBenefactive = false,
            allowsKeepResult = false,
            causativeKo = "울리다", causativeNe = "रुवाउनु", causativeEn = "to make cry",
            irregularNoteNe = "ㄹ लोप: '우세요, 우는, 웁니다, 운다' मा 'ㄹ' हट्छ; '울면, 울면서, 울려고' मा 'ㄹ' रहन्छ।"
        ),
        // 45. 웃다 (REGULAR ㅅ!)
        DailyVerbEntry(
            id = "laugh", dictionary = "웃다", stem = "웃",
            nepaliMeaning = "हाँस्नु", englishMeaning = "to laugh / smile",
            wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
            objKo = "크게", objNe = "ठूलो स्वरले", objEn = "loudly",
            neBase = "हाँस्न", nePresPolite = "हाँस्छु", nePresPlain = "हाँस्छ",
            nePast = "हाँसें", nePastPlain = "हाँस्यो", neFuture = "हाँस्नेछु", neFutureStem = "हाँस्ने",
            neImpPolite = "हाँस्नुहोस्", neImpBare = "हाँस", neNegStem = "नहाँस्ने",
            neGerund = "हाँसिरहेको", neModPast = "हाँसेको", neCond = "हाँसे", neBecause = "हाँसेर",
            neWhile = "हाँस्दै", neSuggest = "हाँसौं",
            enBase = "laugh", enPast = "laughed", enPastPart = "laughed", enIng = "laughing", enThird = "laughs",
            allowsBenefactive = false,
            allowsKeepResult = false,
            causativeKo = "웃기다", causativeNe = "हँसाउनु", causativeEn = "to make laugh",
            irregularNoteNe = "'웃다' नियमित ㅅ क्रिया हो — 'ㅅ' कहिल्यै झर्दैन (웃어요, 웃으세요, 웃으면)।"
        )
    ) + dailyVerbsExtraA + dailyVerbsExtraB

    fun byId(id: String): DailyVerbEntry? = verbs.firstOrNull { it.id == id }
}
