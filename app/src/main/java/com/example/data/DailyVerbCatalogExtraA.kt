package com.example.data

/**
 * Verbs 46–73 for the expanded 100-verb "Verb Combinations" catalog.
 * Duplicates from the requested list (열다, 닫다, 고르다) are replaced by
 * high-frequency everyday verbs: 찾다, 잊다, 쉬다.
 */
internal val dailyVerbsExtraA: List<DailyVerbEntry> = listOf(
    // 46. 씻다 (regular ㅅ!)
    DailyVerbEntry(
        id = "wash", dictionary = "씻다", stem = "씻",
        nepaliMeaning = "धुनु / नुहाउनु", englishMeaning = "to wash",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "손을", objNe = "हात", objEn = "my hands",
        neBase = "धुन", nePresPolite = "धुन्छु", nePresPlain = "धुन्छ",
        nePast = "धोएँ", nePastPlain = "धोयो", neFuture = "धुनेछु", neFutureStem = "धुने",
        neImpPolite = "धुनुहोस्", neImpBare = "धोऊ", neNegStem = "नधुने",
        neGerund = "धोइरहेको", neModPast = "धोएको", neCond = "धोए", neBecause = "धोएर",
        neWhile = "धुँदै", neSuggest = "धोऔं",
        enBase = "wash", enPast = "washed", enPastPart = "washed", enIng = "washing", enThird = "washes",
        causativeKo = "씻기다", causativeNe = "नुहाइदिनु", causativeEn = "to bathe / wash someone",
        irregularNoteNe = "'씻다' नियमित ㅅ क्रिया हो — 'ㅅ' कहिल्यै झर्दैन (씻어요, 씻으세요, 씻으면)।"
    ),
    // 47. 샤워하다
    DailyVerbEntry(
        id = "shower", dictionary = "샤워하다", stem = "샤워하",
        nepaliMeaning = "सावर गर्नु", englishMeaning = "to take a shower",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "샤워",
        objKo = "아침에", objNe = "बिहान", objEn = "in the morning",
        neBase = "सावर गर्न", nePresPolite = "सावर गर्छु", nePresPlain = "सावर गर्छ",
        nePast = "सावर गरें", nePastPlain = "सावर गर्यो", neFuture = "सावर गर्नेछु", neFutureStem = "सावर गर्ने",
        neImpPolite = "सावर गर्नुहोस्", neImpBare = "सावर गर", neNegStem = "सावर नगर्ने",
        neGerund = "सावर गरिरहेको", neModPast = "सावर गरेको", neCond = "सावर गरे", neBecause = "सावर गरेर",
        neWhile = "सावर गर्दै", neSuggest = "सावर गरौं",
        enBase = "take a shower", enPast = "took a shower", enPastPart = "taken a shower", enIng = "taking a shower", enThird = "takes a shower",
        allowsKeepResult = false
    ),
    // 48. 세수하다
    DailyVerbEntry(
        id = "wash_face", dictionary = "세수하다", stem = "세수하",
        nepaliMeaning = "मुख धुनु", englishMeaning = "to wash one's face",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "세수",
        objKo = "찬물로", objNe = "चिसो पानीले", objEn = "with cold water",
        neBase = "मुख धुन", nePresPolite = "मुख धुन्छु", nePresPlain = "मुख धुन्छ",
        nePast = "मुख धोएँ", nePastPlain = "मुख धोयो", neFuture = "मुख धुनेछु", neFutureStem = "मुख धुने",
        neImpPolite = "मुख धुनुहोस्", neImpBare = "मुख धोऊ", neNegStem = "मुख नधुने",
        neGerund = "मुख धोइरहेको", neModPast = "मुख धोएको", neCond = "मुख धोए", neBecause = "मुख धोएर",
        neWhile = "मुख धुँदै", neSuggest = "मुख धोऔं",
        enBase = "wash my face", enPast = "washed my face", enPastPart = "washed my face", enIng = "washing my face", enThird = "washes his face",
        allowsKeepResult = false
    ),
    // 49. 양치하다
    DailyVerbEntry(
        id = "brush_teeth", dictionary = "양치하다", stem = "양치하",
        nepaliMeaning = "दाँत माझ्नु", englishMeaning = "to brush teeth",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "양치",
        objKo = "식사 후에", objNe = "खाना पछि", objEn = "after meals",
        neBase = "दाँत माझ्न", nePresPolite = "दाँत माझ्छु", nePresPlain = "दाँत माझ्छ",
        nePast = "दाँत माझें", nePastPlain = "दाँत माझ्यो", neFuture = "दाँत माझ्नेछु", neFutureStem = "दाँत माझ्ने",
        neImpPolite = "दाँत माझ्नुहोस्", neImpBare = "दाँत माझ", neNegStem = "दाँत नमाझ्ने",
        neGerund = "दाँत माझिरहेको", neModPast = "दाँत माझेको", neCond = "दाँत माझे", neBecause = "दाँत माझेर",
        neWhile = "दाँत माझ्दै", neSuggest = "दाँत माझौं",
        enBase = "brush my teeth", enPast = "brushed my teeth", enPastPart = "brushed my teeth", enIng = "brushing my teeth", enThird = "brushes teeth",
        allowsKeepResult = false
    ),
    // 50. 입다
    DailyVerbEntry(
        id = "wear_clothes", dictionary = "입다", stem = "입",
        nepaliMeaning = "लुगा लगाउनु", englishMeaning = "to wear / put on clothes",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "옷을", objNe = "लुगा", objEn = "clothes",
        neBase = "लुगा लगाउन", nePresPolite = "लुगा लगाउँछु", nePresPlain = "लुगा लगाउँछ",
        nePast = "लुगा लगाएँ", nePastPlain = "लुगा लगायो", neFuture = "लुगा लगाउनेछु", neFutureStem = "लुगा लगाउने",
        neImpPolite = "लुगा लगाउनुहोस्", neImpBare = "लुगा लगाऊ", neNegStem = "लुगा नलगाउने",
        neGerund = "लुगा लगाइरहेको", neModPast = "लुगा लगाएको", neCond = "लुगा लगाए", neBecause = "लुगा लगाएर",
        neWhile = "लुगा लगाउँदै", neSuggest = "लुगा लगाऔं",
        enBase = "put on", enPast = "put on", enPastPart = "put on", enIng = "putting on", enThird = "puts on",
        causativeKo = "입히다", causativeNe = "लुगा लगाइदिनु", causativeEn = "to dress someone"
    ),
    // 51. 벗다 (regular ㅅ!)
    DailyVerbEntry(
        id = "take_off", dictionary = "벗다", stem = "벗",
        nepaliMeaning = "लुगा खोल्नु", englishMeaning = "to take off clothes",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "코트를", objNe = "कोट", objEn = "the coat",
        neBase = "खोल्न", nePresPolite = "खोल्छु", nePresPlain = "खोल्छ",
        nePast = "खोलें", nePastPlain = "खोल्यो", neFuture = "खोल्नेछु", neFutureStem = "खोल्ने",
        neImpPolite = "खोल्नुहोस्", neImpBare = "खोल", neNegStem = "नखोल्ने",
        neGerund = "खोलिरहेको", neModPast = "खोलेको", neCond = "खोले", neBecause = "खोलेर",
        neWhile = "खोल्दै", neSuggest = "खोलौं",
        enBase = "take off", enPast = "took off", enPastPart = "taken off", enIng = "taking off", enThird = "takes off",
        causativeKo = "벗기다", causativeNe = "लुगा खोलिदिनु", causativeEn = "to undress someone",
        irregularNoteNe = "'벗다' नियमित ㅅ क्रिया हो — 'ㅅ' झर्दैन (벗어요, 벗으세요, 벗으면)।"
    ),
    // 52. 신다
    DailyVerbEntry(
        id = "wear_shoes", dictionary = "신다", stem = "신",
        nepaliMeaning = "जुत्ता / मोजा लगाउनु", englishMeaning = "to wear shoes / socks",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "신발을", objNe = "जुत्ता", objEn = "shoes",
        neBase = "लगाउन", nePresPolite = "लगाउँछु", nePresPlain = "लगाउँछ",
        nePast = "लगाएँ", nePastPlain = "लगायो", neFuture = "लगाउनेछु", neFutureStem = "लगाउने",
        neImpPolite = "लगाउनुहोस्", neImpBare = "लगाऊ", neNegStem = "नलगाउने",
        neGerund = "लगाइरहेको", neModPast = "लगाएको", neCond = "लगाए", neBecause = "लगाएर",
        neWhile = "लगाउँदै", neSuggest = "लगाऔं",
        enBase = "put on", enPast = "put on", enPastPart = "put on", enIng = "putting on", enThird = "puts on",
        causativeKo = "신기다", causativeNe = "जुत्ता लगाइदिनु", causativeEn = "to put shoes on someone"
    ),
    // 53. 끼다 (ㅣ -> ㅕ contraction)
    DailyVerbEntry(
        id = "wear_gloves", dictionary = "끼다", stem = "끼",
        nepaliMeaning = "औँठी / पञ्जा लगाउनु", englishMeaning = "to wear rings / gloves",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "장갑을", objNe = "पञ्जा", objEn = "gloves",
        neBase = "लगाउन", nePresPolite = "लगाउँछु", nePresPlain = "लगाउँछ",
        nePast = "लगाएँ", nePastPlain = "लगायो", neFuture = "लगाउनेछु", neFutureStem = "लगाउने",
        neImpPolite = "लगाउनुहोस्", neImpBare = "लगाऊ", neNegStem = "नलगाउने",
        neGerund = "लगाइरहेको", neModPast = "लगाएको", neCond = "लगाए", neBecause = "लगाएर",
        neWhile = "लगाउँदै", neSuggest = "लगाऔं",
        enBase = "put on", enPast = "put on", enPastPart = "put on", enIng = "putting on", enThird = "puts on",
        irregularNoteNe = "'끼 + 어' मिलेर '껴' (껴요, 꼈어요) बन्छ।"
    ),
    // 54. 빗다 (regular ㅅ!)
    DailyVerbEntry(
        id = "comb_hair", dictionary = "빗다", stem = "빗",
        nepaliMeaning = "कपाल कोर्नु", englishMeaning = "to comb hair",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "머리를", objNe = "कपाल", objEn = "my hair",
        neBase = "कोर्न", nePresPolite = "कोर्छु", nePresPlain = "कोर्छ",
        nePast = "कोरें", nePastPlain = "कोर्यो", neFuture = "कोर्नेछु", neFutureStem = "कोर्ने",
        neImpPolite = "कोर्नुहोस्", neImpBare = "कोर", neNegStem = "नकोर्ने",
        neGerund = "कोरिरहेको", neModPast = "कोरेको", neCond = "कोरे", neBecause = "कोरेर",
        neWhile = "कोर्दै", neSuggest = "कोरौं",
        enBase = "comb", enPast = "combed", enPastPart = "combed", enIng = "combing", enThird = "combs",
        irregularNoteNe = "'빗다' नियमित ㅅ क्रिया हो — 'ㅅ' झर्दैन (빗어요, 빗으세요, 빗으면)।"
    ),
    // 55. 말리다 (ㅣ -> ㅕ contraction)
    DailyVerbEntry(
        id = "dry", dictionary = "말리다", stem = "말리",
        nepaliMeaning = "सुकाउनु", englishMeaning = "to dry",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "빨래를", objNe = "लुगा", objEn = "the laundry",
        neBase = "सुकाउन", nePresPolite = "सुकाउँछु", nePresPlain = "सुकाउँछ",
        nePast = "सुकाएँ", nePastPlain = "सुकायो", neFuture = "सुकाउनेछु", neFutureStem = "सुकाउने",
        neImpPolite = "सुकाउनुहोस्", neImpBare = "सुकाऊ", neNegStem = "नसुकाउने",
        neGerund = "सुकाइरहेको", neModPast = "सुकाएको", neCond = "सुकाए", neBecause = "सुकाएर",
        neWhile = "सुकाउँदै", neSuggest = "सुकाऔं",
        enBase = "dry", enPast = "dried", enPastPart = "dried", enIng = "drying", enThird = "dries",
        irregularNoteNe = "'리 + 어' मिलेर '려' (말려요, 말렸어요) बन्छ।"
    ),
    // 56. 닦다
    DailyVerbEntry(
        id = "wipe", dictionary = "닦다", stem = "닦",
        nepaliMeaning = "पुछ्नु / सफा गर्नु", englishMeaning = "to wipe / clean",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "책상을", objNe = "टेबल", objEn = "the desk",
        neBase = "पुछ्न", nePresPolite = "पुछ्छु", nePresPlain = "पुछ्छ",
        nePast = "पुछें", nePastPlain = "पुछ्यो", neFuture = "पुछ्नेछु", neFutureStem = "पुछ्ने",
        neImpPolite = "पुछ्नुहोस्", neImpBare = "पुछ", neNegStem = "नपुछ्ने",
        neGerund = "पुछिरहेको", neModPast = "पुछेको", neCond = "पुछे", neBecause = "पुछेर",
        neWhile = "पुछ्दै", neSuggest = "पुछौं",
        enBase = "wipe", enPast = "wiped", enPastPart = "wiped", enIng = "wiping", enThird = "wipes"
    ),
    // 57. 청소하다
    DailyVerbEntry(
        id = "clean", dictionary = "청소하다", stem = "청소하",
        nepaliMeaning = "सफा गर्नु", englishMeaning = "to clean",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "청소",
        objKo = "방을", objNe = "कोठा", objEn = "the room",
        neBase = "सफा गर्न", nePresPolite = "सफा गर्छु", nePresPlain = "सफा गर्छ",
        nePast = "सफा गरें", nePastPlain = "सफा गर्यो", neFuture = "सफा गर्नेछु", neFutureStem = "सफा गर्ने",
        neImpPolite = "सफा गर्नुहोस्", neImpBare = "सफा गर", neNegStem = "सफा नगर्ने",
        neGerund = "सफा गरिरहेको", neModPast = "सफा गरेको", neCond = "सफा गरे", neBecause = "सफा गरेर",
        neWhile = "सफा गर्दै", neSuggest = "सफा गरौं",
        enBase = "clean", enPast = "cleaned", enPastPart = "cleaned", enIng = "cleaning", enThird = "cleans"
    ),
    // 58. 정리하다
    DailyVerbEntry(
        id = "organize", dictionary = "정리하다", stem = "정리하",
        nepaliMeaning = "मिलाएर राख्नु", englishMeaning = "to organize / tidy up",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "정리",
        objKo = "자료를", objNe = "कागजात", objEn = "the documents",
        neBase = "मिलाएर राख्न", nePresPolite = "मिलाएर राख्छु", nePresPlain = "मिलाएर राख्छ",
        nePast = "मिलाएर राखें", nePastPlain = "मिलाएर राख्यो", neFuture = "मिलाएर राख्नेछु", neFutureStem = "मिलाएर राख्ने",
        neImpPolite = "मिलाएर राख्नुहोस्", neImpBare = "मिलाएर राख", neNegStem = "नमिलाएर राख्ने",
        neGerund = "मिलाएर राखिरहेको", neModPast = "मिलाएर राखेको", neCond = "मिलाएर राखे", neBecause = "मिलाएर राखेर",
        neWhile = "मिलाएर राख्दै", neSuggest = "मिलाएर राखौं",
        enBase = "organize", enPast = "organized", enPastPart = "organized", enIng = "organizing", enThird = "organizes"
    ),
    // 59. 치우다 (ㅜ -> ㅝ contraction)
    DailyVerbEntry(
        id = "tidy_away", dictionary = "치우다", stem = "치우",
        nepaliMeaning = "हटाउनु / सामान मिलाउनु", englishMeaning = "to clear away / tidy up",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "상을", objNe = "टेबलको सामान", objEn = "the table",
        neBase = "हटाउन", nePresPolite = "हटाउँछु", nePresPlain = "हटाउँछ",
        nePast = "हटाएँ", nePastPlain = "हटायो", neFuture = "हटाउनेछु", neFutureStem = "हटाउने",
        neImpPolite = "हटाउनुहोस्", neImpBare = "हटाऊ", neNegStem = "नहटाउने",
        neGerund = "हटाइरहेको", neModPast = "हटाएको", neCond = "हटाए", neBecause = "हटाएर",
        neWhile = "हटाउँदै", neSuggest = "हटाऔं",
        enBase = "clear away", enPast = "cleared away", enPastPart = "cleared away", enIng = "clearing away", enThird = "clears away",
        irregularNoteNe = "'우 + 어' मिलेर '워' (치워요, 치웠어요) बन्छ।"
    ),
    // 60. 빨래하다
    DailyVerbEntry(
        id = "do_laundry", dictionary = "빨래하다", stem = "빨래하",
        nepaliMeaning = "लुगा धुनु", englishMeaning = "to do laundry",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "빨래",
        objKo = "주말에", objNe = "सप्ताहन्तमा", objEn = "on weekends",
        neBase = "लुगा धुन", nePresPolite = "लुगा धुन्छु", nePresPlain = "लुगा धुन्छ",
        nePast = "लुगा धोएँ", nePastPlain = "लुगा धोयो", neFuture = "लुगा धुनेछु", neFutureStem = "लुगा धुने",
        neImpPolite = "लुगा धुनुहोस्", neImpBare = "लुगा धोऊ", neNegStem = "लुगा नधुने",
        neGerund = "लुगा धोइरहेको", neModPast = "लुगा धोएको", neCond = "लुगा धोए", neBecause = "लुगा धोएर",
        neWhile = "लुगा धुँदै", neSuggest = "लुगा धोऔं",
        enBase = "do laundry", enPast = "did laundry", enPastPart = "done laundry", enIng = "doing laundry", enThird = "does laundry"
    ),
    // 61. 요리하다
    DailyVerbEntry(
        id = "cook", dictionary = "요리하다", stem = "요리하",
        nepaliMeaning = "खाना पकाउनु", englishMeaning = "to cook",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "요리",
        objKo = "저녁을", objNe = "रातिको खाना", objEn = "dinner",
        neBase = "पकाउन", nePresPolite = "पकाउँछु", nePresPlain = "पकाउँछ",
        nePast = "पकाएँ", nePastPlain = "पकायो", neFuture = "पकाउनेछु", neFutureStem = "पकाउने",
        neImpPolite = "पकाउनुहोस्", neImpBare = "पकाऊ", neNegStem = "नपकाउने",
        neGerund = "पकाइरहेको", neModPast = "पकाएको", neCond = "पकाए", neBecause = "पकाएर",
        neWhile = "पकाउँदै", neSuggest = "पकाऔं",
        enBase = "cook", enPast = "cooked", enPastPart = "cooked", enIng = "cooking", enThird = "cooks"
    ),
    // 62. 굽다 (ㅂ irregular, 우 harmony!)
    DailyVerbEntry(
        id = "grill", dictionary = "굽다", stem = "굽",
        nepaliMeaning = "सेक्नु / पोल्नु", englishMeaning = "to grill / bake",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.B_IRREGULAR,
        bUsesOHarmony = false,
        objKo = "고기를", objNe = "मासु", objEn = "meat",
        neBase = "सेक्न", nePresPolite = "सेक्छु", nePresPlain = "सेक्छ",
        nePast = "सेकें", nePastPlain = "सेक्यो", neFuture = "सेक्नेछु", neFutureStem = "सेक्ने",
        neImpPolite = "सेक्नुहोस्", neImpBare = "सेक", neNegStem = "नसेक्ने",
        neGerund = "सेकिरहेको", neModPast = "सेकेको", neCond = "सेके", neBecause = "सेकेर",
        neWhile = "सेक्दै", neSuggest = "सेकौं",
        enBase = "grill", enPast = "grilled", enPastPart = "grilled", enIng = "grilling", enThird = "grills",
        irregularNoteNe = "ㅂ अनियमित: स्वर प्रत्यय आउँदा 'ㅂ' झरेर '우' (구워요, 구웠어요, 구우세요, 구우면) बन्छ; व्यञ्जन अगाडि '굽' नै रहन्छ (굽습니다, 굽고)।"
    ),
    // 63. 끓이다 (ㅣ -> ㅕ contraction)
    DailyVerbEntry(
        id = "boil", dictionary = "끓이다", stem = "끓이",
        nepaliMeaning = "उमाल्नु", englishMeaning = "to boil",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "물을", objNe = "पानी", objEn = "water",
        neBase = "उमाल्न", nePresPolite = "उमाल्छु", nePresPlain = "उमाल्छ",
        nePast = "उमालें", nePastPlain = "उमाल्यो", neFuture = "उमाल्नेछु", neFutureStem = "उमाल्ने",
        neImpPolite = "उमाल्नुहोस्", neImpBare = "उमाल", neNegStem = "नउमाल्ने",
        neGerund = "उमालिरहेको", neModPast = "उमालेको", neCond = "उमाले", neBecause = "उमालेर",
        neWhile = "उमाल्दै", neSuggest = "उमालौं",
        enBase = "boil", enPast = "boiled", enPastPart = "boiled", enIng = "boiling", enThird = "boils",
        irregularNoteNe = "'이 + 어' मिलेर '여' (끓여요, 끓였어요) बन्छ।"
    ),
    // 64. 볶다
    DailyVerbEntry(
        id = "stir_fry", dictionary = "볶다", stem = "볶",
        nepaliMeaning = "भुट्नु", englishMeaning = "to stir-fry",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "채소를", objNe = "तरकारी", objEn = "vegetables",
        neBase = "भुट्न", nePresPolite = "भुट्छु", nePresPlain = "भुट्छ",
        nePast = "भुटें", nePastPlain = "भुट्यो", neFuture = "भुट्नेछु", neFutureStem = "भुट्ने",
        neImpPolite = "भुट्नुहोस्", neImpBare = "भुट", neNegStem = "नभुट्ने",
        neGerund = "भुटिरहेको", neModPast = "भुटेको", neCond = "भुटे", neBecause = "भुटेर",
        neWhile = "भुट्दै", neSuggest = "भुटौं",
        enBase = "stir-fry", enPast = "stir-fried", enPastPart = "stir-fried", enIng = "stir-frying", enThird = "stir-fries"
    ),
    // 65. 썰다 (ㄹ-ending!)
    DailyVerbEntry(
        id = "chop", dictionary = "썰다", stem = "썰",
        nepaliMeaning = "टुक्रा पार्नु / काट्नु", englishMeaning = "to chop / slice",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.RIEUL_ENDING,
        objKo = "양파를", objNe = "प्याज", objEn = "an onion",
        neBase = "टुक्रा पार्न", nePresPolite = "टुक्रा पार्छु", nePresPlain = "टुक्रा पार्छ",
        nePast = "टुक्रा पारें", nePastPlain = "टुक्रा पार्यो", neFuture = "टुक्रा पार्नेछु", neFutureStem = "टुक्रा पार्ने",
        neImpPolite = "टुक्रा पार्नुहोस्", neImpBare = "टुक्रा पार", neNegStem = "टुक्रा नपार्ने",
        neGerund = "टुक्रा पारिरहेको", neModPast = "टुक्रा पारेको", neCond = "टुक्रा पारे", neBecause = "टुक्रा पारेर",
        neWhile = "टुक्रा पार्दै", neSuggest = "टुक्रा पारौं",
        enBase = "chop", enPast = "chopped", enPastPart = "chopped", enIng = "chopping", enThird = "chops",
        irregularNoteNe = "ㄹ लोप: '써세요, 써는, 썹니다, 썬다' मा 'ㄹ' हट्छ; '썰면, 썰면서, 썰려고' मा 'ㄹ' रहन्छ।"
    ),
    // 66. 담다
    DailyVerbEntry(
        id = "put_in_bowl", dictionary = "담다", stem = "담",
        nepaliMeaning = "भाँडामा राख्नु", englishMeaning = "to put into a container",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "그릇에", objNe = "भाँडामा", objEn = "in a bowl",
        neBase = "भाँडामा राख्न", nePresPolite = "भाँडामा राख्छु", nePresPlain = "भाँडामा राख्छ",
        nePast = "भाँडामा राखें", nePastPlain = "भाँडामा राख्यो", neFuture = "भाँडामा राख्नेछु", neFutureStem = "भाँडामा राख्ने",
        neImpPolite = "भाँडामा राख्नुहोस्", neImpBare = "भाँडामा राख", neNegStem = "भाँडामा नराख्ने",
        neGerund = "भाँडामा राखिरहेको", neModPast = "भाँडामा राखेको", neCond = "भाँडामा राखे", neBecause = "भाँडामा राखेर",
        neWhile = "भाँडामा राख्दै", neSuggest = "भाँडामा राखौं",
        enBase = "put in a bowl", enPast = "put in a bowl", enPastPart = "put in a bowl", enIng = "putting in a bowl", enThird = "puts in a bowl",
        passiveKo = "담기다", passiveNe = "भाँडामा भरिनु", passiveEn = "to be put / contained"
    ),
    // 67. 꺼내다 (ㅐ contraction!)
    DailyVerbEntry(
        id = "take_out", dictionary = "꺼내다", stem = "꺼내",
        nepaliMeaning = "बाहिर निकाल्नु", englishMeaning = "to take out",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "책을", objNe = "किताब", objEn = "the book",
        neBase = "बाहिर निकाल्न", nePresPolite = "बाहिर निकाल्छु", nePresPlain = "बाहिर निकाल्छ",
        nePast = "बाहिर निकालें", nePastPlain = "बाहिर निकाल्यो", neFuture = "बाहिर निकाल्नेछु", neFutureStem = "बाहिर निकाल्ने",
        neImpPolite = "बाहिर निकाल्नुहोस्", neImpBare = "बाहिर निकाल", neNegStem = "बाहिर ननिकाल्ने",
        neGerund = "बाहिर निकालिरहेको", neModPast = "बाहिर निकालेको", neCond = "बाहिर निकाले", neBecause = "बाहिर निकालेर",
        neWhile = "बाहिर निकाल्दै", neSuggest = "बाहिर निकालौं",
        enBase = "take out", enPast = "took out", enPastPart = "taken out", enIng = "taking out", enThird = "takes out",
        irregularNoteNe = "'내 + 어' समान स्वर भएकाले एउटै '내' (꺼내요, 꺼냈어요) रहन्छ।"
    ),
    // 68. 넣다 (regular ㅎ action verb!)
    DailyVerbEntry(
        id = "put_inside", dictionary = "넣다", stem = "넣",
        nepaliMeaning = "भित्र राख्नु", englishMeaning = "to put in / insert",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "가방에", objNe = "झोलामा", objEn = "in the bag",
        neBase = "भित्र राख्न", nePresPolite = "भित्र राख्छु", nePresPlain = "भित्र राख्छ",
        nePast = "भित्र राखें", nePastPlain = "भित्र राख्यो", neFuture = "भित्र राख्नेछु", neFutureStem = "भित्र राख्ने",
        neImpPolite = "भित्र राख्नुहोस्", neImpBare = "भित्र राख", neNegStem = "भित्र नराख्ने",
        neGerund = "भित्र राखिरहेको", neModPast = "भित्र राखेको", neCond = "भित्र राखे", neBecause = "भित्र राखेर",
        neWhile = "भित्र राख्दै", neSuggest = "भित्र राखौं",
        enBase = "put inside", enPast = "put inside", enPastPart = "put inside", enIng = "putting inside", enThird = "puts inside",
        irregularNoteNe = "'넣다' नियमित ㅎ क्रिया हो — 'ㅎ' झर्दैन (넣어요, 넣었어요, 넣으세요, 넣으면)।"
    ),
    // 69. 찾다 (replacement for duplicate 열다)
    DailyVerbEntry(
        id = "find", dictionary = "찾다", stem = "찾",
        nepaliMeaning = "खोज्नु / भेट्टाउनु", englishMeaning = "to look for / find",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "열쇠를", objNe = "चाबी", objEn = "the key",
        neBase = "खोज्न", nePresPolite = "खोज्छु", nePresPlain = "खोज्छ",
        nePast = "खोजें", nePastPlain = "खोज्यो", neFuture = "खोज्नेछु", neFutureStem = "खोज्ने",
        neImpPolite = "खोज्नुहोस्", neImpBare = "खोज", neNegStem = "नखोज्ने",
        neGerund = "खोजिरहेको", neModPast = "खोजेको", neCond = "खोजे", neBecause = "खोजेर",
        neWhile = "खोज्दै", neSuggest = "खोजौं",
        enBase = "find", enPast = "found", enPastPart = "found", enIng = "finding", enThird = "finds"
    ),
    // 70. 잊다 (replacement for duplicate 닫다)
    DailyVerbEntry(
        id = "forget", dictionary = "잊다", stem = "잊",
        nepaliMeaning = "बिर्सनु", englishMeaning = "to forget",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "약속을", objNe = "वाचा", objEn = "the promise",
        neBase = "बिर्सन", nePresPolite = "बिर्सन्छु", nePresPlain = "बिर्सन्छ",
        nePast = "बिर्सें", nePastPlain = "बिर्स्यो", neFuture = "बिर्सनेछु", neFutureStem = "बिर्सने",
        neImpPolite = "बिर्सनुहोस्", neImpBare = "बिर्स", neNegStem = "नबिर्सने",
        neGerund = "बिर्सिरहेको", neModPast = "बिर्सेको", neCond = "बिर्से", neBecause = "बिर्सेर",
        neWhile = "बिर्संदै", neSuggest = "बिर्सौं",
        enBase = "forget", enPast = "forgot", enPastPart = "forgotten", enIng = "forgetting", enThird = "forgets",
        allowsKeepResult = false,
        passiveKo = "잊히다", passiveNe = "बिर्सिनु", passiveEn = "to be forgotten"
    ),
    // 71. 켜다 (ㅕ contraction!)
    DailyVerbEntry(
        id = "turn_on", dictionary = "켜다", stem = "켜",
        nepaliMeaning = "बाल्नु / अन गर्नु", englishMeaning = "to turn on",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "불을", objNe = "बत्ती", objEn = "the light",
        neBase = "बाल्न", nePresPolite = "बाल्छु", nePresPlain = "बाल्छ",
        nePast = "बालें", nePastPlain = "बाल्यो", neFuture = "बाल्नेछु", neFutureStem = "बाल्ने",
        neImpPolite = "बाल्नुहोस्", neImpBare = "बाल", neNegStem = "नबाल्ने",
        neGerund = "बालिरहेको", neModPast = "बालेको", neCond = "बाले", neBecause = "बालेर",
        neWhile = "बाल्दै", neSuggest = "बालौं",
        enBase = "turn on", enPast = "turned on", enPastPart = "turned on", enIng = "turning on", enThird = "turns on",
        passiveKo = "켜지다", passiveNe = "बलिनु / अन हुनु", passiveEn = "to be turned on",
        irregularNoteNe = "'켜 + 어' समान स्वर भएकाले एउटै '켜' (켜요, 켰어요) रहन्छ।"
    ),
    // 72. 끄다 (ㅡ drop!)
    DailyVerbEntry(
        id = "turn_off", dictionary = "끄다", stem = "끄",
        nepaliMeaning = "निभाउनु / अफ गर्नु", englishMeaning = "to turn off",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.EU_DROP,
        objKo = "불을", objNe = "बत्ती", objEn = "the light",
        neBase = "निभाउन", nePresPolite = "निभाउँछु", nePresPlain = "निभाउँछ",
        nePast = "निभाएँ", nePastPlain = "निभायो", neFuture = "निभाउनेछु", neFutureStem = "निभाउने",
        neImpPolite = "निभाउनुहोस्", neImpBare = "निभाऊ", neNegStem = "ननिभाउने",
        neGerund = "निभाइरहेको", neModPast = "निभाएको", neCond = "निभाए", neBecause = "निभाएर",
        neWhile = "निभाउँदै", neSuggest = "निभाऔं",
        enBase = "turn off", enPast = "turned off", enPastPart = "turned off", enIng = "turning off", enThird = "turns off",
        passiveKo = "꺼지다", passiveNe = "निभ्नु / अफ हुनु", passiveEn = "to be turned off",
        irregularNoteNe = "ㅡ लोप: '-아/어' आउँदा 'ㅡ' झरेर '꺼' (꺼요, 껐어요) बन्छ।"
    ),
    // 73. 쉬다 (replacement for duplicate 고르다; regular ㅟ)
    DailyVerbEntry(
        id = "rest", dictionary = "쉬다", stem = "쉬",
        nepaliMeaning = "आराम गर्नु", englishMeaning = "to rest",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "집에서", objNe = "घरमा", objEn = "at home",
        neBase = "आराम गर्न", nePresPolite = "आराम गर्छु", nePresPlain = "आराम गर्छ",
        nePast = "आराम गरें", nePastPlain = "आराम गर्यो", neFuture = "आराम गर्नेछु", neFutureStem = "आराम गर्ने",
        neImpPolite = "आराम गर्नुहोस्", neImpBare = "आराम गर", neNegStem = "आराम नगर्ने",
        neGerund = "आराम गरिरहेको", neModPast = "आराम गरेको", neCond = "आराम गरे", neBecause = "आराम गरेर",
        neWhile = "आराम गर्दै", neSuggest = "आराम गरौं",
        enBase = "rest", enPast = "rested", enPastPart = "rested", enIng = "resting", enThird = "rests",
        allowsKeepResult = false
    )
)
