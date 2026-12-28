package com.example.data

/**
 * Verbs 74–100 for the expanded 100-verb "Verb Combinations" catalog.
 */
internal val dailyVerbsExtraB: List<DailyVerbEntry> = listOf(
    // 74. 바꾸다 (ㅜ -> ㅝ contraction)
    DailyVerbEntry(
        id = "change", dictionary = "바꾸다", stem = "바꾸",
        nepaliMeaning = "बदल्नु", englishMeaning = "to change / exchange",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "비밀번호를", objNe = "पासवर्ड", objEn = "the password",
        neBase = "बदल्न", nePresPolite = "बदल्छु", nePresPlain = "बदल्छ",
        nePast = "बदलें", nePastPlain = "बदल्यो", neFuture = "बदल्नेछु", neFutureStem = "बदल्ने",
        neImpPolite = "बदल्नुहोस्", neImpBare = "बदल", neNegStem = "नबदल्ने",
        neGerund = "बदलिरहेको", neModPast = "बदलेको", neCond = "बदले", neBecause = "बदलेर",
        neWhile = "बदल्दै", neSuggest = "बदलौं",
        enBase = "change", enPast = "changed", enPastPart = "changed", enIng = "changing", enThird = "changes",
        passiveKo = "바뀌다", passiveNe = "बदलिनु", passiveEn = "to be changed",
        irregularNoteNe = "'꾸 + 어' मिलेर '꿔' (바꿔요, 바꿨어요) बन्छ।"
    ),
    // 75. 빌리다 (ㅣ -> ㅕ contraction)
    DailyVerbEntry(
        id = "borrow", dictionary = "빌리다", stem = "빌리",
        nepaliMeaning = "सापटी लिनु", englishMeaning = "to borrow / rent",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "우산을", objNe = "छाता", objEn = "an umbrella",
        neBase = "सापटी लिन", nePresPolite = "सापटी लिन्छु", nePresPlain = "सापटी लिन्छ",
        nePast = "सापटी लिएँ", nePastPlain = "सापटी लियो", neFuture = "सापटी लिनेछु", neFutureStem = "सापटी लिने",
        neImpPolite = "सापटी लिनुहोस्", neImpBare = "सापटी लेऊ", neNegStem = "सापटी नलिने",
        neGerund = "सापटी लिइरहेको", neModPast = "सापटी लिएको", neCond = "सापटी लिए", neBecause = "सापटी लिएर",
        neWhile = "सापटी लिँदै", neSuggest = "सापटी लिऔं",
        enBase = "borrow", enPast = "borrowed", enPastPart = "borrowed", enIng = "borrowing", enThird = "borrows",
        irregularNoteNe = "'리 + 어' मिलेर '려' (빌려요, 빌렸어요) बन्छ।"
    ),
    // 76. 갚다
    DailyVerbEntry(
        id = "repay", dictionary = "갚다", stem = "갚",
        nepaliMeaning = "ऋण तिर्नु / फिर्ता गर्नु", englishMeaning = "to repay / pay back",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.REGULAR,
        objKo = "돈을", objNe = "पैसा", objEn = "the money",
        neBase = "फिर्ता गर्न", nePresPolite = "फिर्ता गर्छु", nePresPlain = "फिर्ता गर्छ",
        nePast = "फिर्ता गरें", nePastPlain = "फिर्ता गर्यो", neFuture = "फिर्ता गर्नेछु", neFutureStem = "फिर्ता गर्ने",
        neImpPolite = "फिर्ता गर्नुहोस्", neImpBare = "फिर्ता गर", neNegStem = "फिर्ता नगर्ने",
        neGerund = "फिर्ता गरिरहेको", neModPast = "फिर्ता गरेको", neCond = "फिर्ता गरे", neBecause = "फिर्ता गरेर",
        neWhile = "फिर्ता गर्दै", neSuggest = "फिर्ता गरौं",
        enBase = "repay", enPast = "repaid", enPastPart = "repaid", enIng = "repaying", enThird = "repays"
    ),
    // 77. 계산하다
    DailyVerbEntry(
        id = "pay_bill", dictionary = "계산하다", stem = "계산하",
        nepaliMeaning = "हिसाब गर्नु / पैसा तिर्नु", englishMeaning = "to calculate / pay the bill",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "계산",
        objKo = "카드로", objNe = "कार्डले", objEn = "by card",
        neBase = "हिसाब गर्न", nePresPolite = "हिसाब गर्छु", nePresPlain = "हिसाब गर्छ",
        nePast = "हिसाब गरें", nePastPlain = "हिसाब गर्यो", neFuture = "हिसाब गर्नेछु", neFutureStem = "हिसाब गर्ने",
        neImpPolite = "हिसाब गर्नुहोस्", neImpBare = "हिसाब गर", neNegStem = "हिसाब नगर्ने",
        neGerund = "हिसाब गरिरहेको", neModPast = "हिसाब गरेको", neCond = "हिसाब गरे", neBecause = "हिसाब गरेर",
        neWhile = "हिसाब गर्दै", neSuggest = "हिसाब गरौं",
        enBase = "pay the bill", enPast = "paid the bill", enPastPart = "paid the bill", enIng = "paying the bill", enThird = "pays the bill"
    ),
    // 78. 주문하다
    DailyVerbEntry(
        id = "order", dictionary = "주문하다", stem = "주문하",
        nepaliMeaning = "अर्डर गर्नु", englishMeaning = "to order",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "주문",
        objKo = "음식을", objNe = "खाना", objEn = "food",
        neBase = "अर्डर गर्न", nePresPolite = "अर्डर गर्छु", nePresPlain = "अर्डर गर्छ",
        nePast = "अर्डर गरें", nePastPlain = "अर्डर गर्यो", neFuture = "अर्डर गर्नेछु", neFutureStem = "अर्डर गर्ने",
        neImpPolite = "अर्डर गर्नुहोस्", neImpBare = "अर्डर गर", neNegStem = "अर्डर नगर्ने",
        neGerund = "अर्डर गरिरहेको", neModPast = "अर्डर गरेको", neCond = "अर्डर गरे", neBecause = "अर्डर गरेर",
        neWhile = "अर्डर गर्दै", neSuggest = "अर्डर गरौं",
        enBase = "order", enPast = "ordered", enPastPart = "ordered", enIng = "ordering", enThird = "orders"
    ),
    // 79. 예약하다
    DailyVerbEntry(
        id = "reserve", dictionary = "예약하다", stem = "예약하",
        nepaliMeaning = "बुकिङ गर्नु", englishMeaning = "to reserve / book",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "예약",
        objKo = "식당을", objNe = "रेस्टुरेन्ट", objEn = "the restaurant",
        neBase = "बुकिङ गर्न", nePresPolite = "बुकिङ गर्छु", nePresPlain = "बुकिङ गर्छ",
        nePast = "बुकिङ गरें", nePastPlain = "बुकिङ गर्यो", neFuture = "बुकिङ गर्नेछु", neFutureStem = "बुकिङ गर्ने",
        neImpPolite = "बुकिङ गर्नुहोस्", neImpBare = "बुकिङ गर", neNegStem = "बुकिङ नगर्ने",
        neGerund = "बुकिङ गरिरहेको", neModPast = "बुकिङ गरेको", neCond = "बुकिङ गरे", neBecause = "बुकिङ गरेर",
        neWhile = "बुकिङ गर्दै", neSuggest = "बुकिङ गरौं",
        enBase = "book", enPast = "booked", enPastPart = "booked", enIng = "booking", enThird = "books"
    ),
    // 80. 출발하다
    DailyVerbEntry(
        id = "depart", dictionary = "출발하다", stem = "출발하",
        nepaliMeaning = "प्रस्थान गर्नु", englishMeaning = "to depart",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "출발",
        objKo = "지금", objNe = "अहिले", objEn = "now",
        neBase = "प्रस्थान गर्न", nePresPolite = "प्रस्थान गर्छु", nePresPlain = "प्रस्थान गर्छ",
        nePast = "प्रस्थान गरें", nePastPlain = "प्रस्थान गर्यो", neFuture = "प्रस्थान गर्नेछु", neFutureStem = "प्रस्थान गर्ने",
        neImpPolite = "प्रस्थान गर्नुहोस्", neImpBare = "प्रस्थान गर", neNegStem = "प्रस्थान नगर्ने",
        neGerund = "प्रस्थान गरिरहेको", neModPast = "प्रस्थान गरेको", neCond = "प्रस्थान गरे", neBecause = "प्रस्थान गरेर",
        neWhile = "प्रस्थान गर्दै", neSuggest = "प्रस्थान गरौं",
        enBase = "depart", enPast = "departed", enPastPart = "departed", enIng = "departing", enThird = "departs",
        allowsKeepResult = false
    ),
    // 81. 도착하다
    DailyVerbEntry(
        id = "arrive", dictionary = "도착하다", stem = "도착하",
        nepaliMeaning = "पुग्नु", englishMeaning = "to arrive",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "도착",
        objKo = "공항에", objNe = "विमानस्थलमा", objEn = "at the airport",
        neBase = "पुग्न", nePresPolite = "पुग्छु", nePresPlain = "पुग्छ",
        nePast = "पुगें", nePastPlain = "पुग्यो", neFuture = "पुग्नेछु", neFutureStem = "पुग्ने",
        neImpPolite = "पुग्नुहोस्", neImpBare = "पुग", neNegStem = "नपुग्ने",
        neGerund = "पुगिरहेको", neModPast = "पुगेको", neCond = "पुगे", neBecause = "पुगेर",
        neWhile = "पुग्दै", neSuggest = "पुगौं",
        enBase = "arrive", enPast = "arrived", enPastPart = "arrived", enIng = "arriving", enThird = "arrives",
        allowsKeepResult = false
    ),
    // 82. 타다 (ㅏ contraction)
    DailyVerbEntry(
        id = "ride", dictionary = "타다", stem = "타",
        nepaliMeaning = "चढ्नु", englishMeaning = "to ride / get on",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "버스를", objNe = "बस", objEn = "the bus",
        neBase = "चढ्न", nePresPolite = "चढ्छु", nePresPlain = "चढ्छ",
        nePast = "चढें", nePastPlain = "चढ्यो", neFuture = "चढ्नेछु", neFutureStem = "चढ्ने",
        neImpPolite = "चढ्नुहोस्", neImpBare = "चढ", neNegStem = "नचढ्ने",
        neGerund = "चढिरहेको", neModPast = "चढेको", neCond = "चढे", neBecause = "चढेर",
        neWhile = "चढ्दै", neSuggest = "चढौं",
        enBase = "ride", enPast = "rode", enPastPart = "ridden", enIng = "riding", enThird = "rides",
        causativeKo = "태우다", causativeNe = "चढाउनु", causativeEn = "to give a ride",
        irregularNoteNe = "'타 + 아' समान स्वर भएकाले एउटै '타' (타요, 탔어요) रहन्छ।"
    ),
    // 83. 내리다 (ㅣ -> ㅕ contraction)
    DailyVerbEntry(
        id = "get_off", dictionary = "내리다", stem = "내리",
        nepaliMeaning = "ओर्लनु", englishMeaning = "to get off / come down",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "지하철에서", objNe = "मेट्रोबाट", objEn = "from the subway",
        neBase = "ओर्लन", nePresPolite = "ओर्लन्छु", nePresPlain = "ओर्लन्छ",
        nePast = "ओर्लें", nePastPlain = "ओर्ल्यो", neFuture = "ओर्लनेछु", neFutureStem = "ओर्लने",
        neImpPolite = "ओर्लनुहोस्", neImpBare = "ओर्ल", neNegStem = "नओर्लने",
        neGerund = "ओर्लिरहेको", neModPast = "ओर्लेको", neCond = "ओर्ले", neBecause = "ओर्लेर",
        neWhile = "ओर्लंदै", neSuggest = "ओर्लौं",
        enBase = "get off", enPast = "got off", enPastPart = "got off", enIng = "getting off", enThird = "gets off",
        allowsKeepResult = false,
        irregularNoteNe = "'리 + 어' मिलेर '려' (내려요, 내렸어요) बन्छ।"
    ),
    // 84. 건너다 (ㅓ contraction)
    DailyVerbEntry(
        id = "cross", dictionary = "건너다", stem = "건너",
        nepaliMeaning = "पार गर्नु", englishMeaning = "to cross",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "길을", objNe = "सडक", objEn = "the street",
        neBase = "पार गर्न", nePresPolite = "पार गर्छु", nePresPlain = "पार गर्छ",
        nePast = "पार गरें", nePastPlain = "पार गर्यो", neFuture = "पार गर्नेछु", neFutureStem = "पार गर्ने",
        neImpPolite = "पार गर्नुहोस्", neImpBare = "पार गर", neNegStem = "पार नगर्ने",
        neGerund = "पार गरिरहेको", neModPast = "पार गरेको", neCond = "पार गरे", neBecause = "पार गरेर",
        neWhile = "पार गर्दै", neSuggest = "पार गरौं",
        enBase = "cross", enPast = "crossed", enPastPart = "crossed", enIng = "crossing", enThird = "crosses",
        allowsKeepResult = false,
        irregularNoteNe = "'너 + 어' समान स्वर भएकाले एउटै '너' (건너요, 건넜어요) रहन्छ।"
    ),
    // 85. 지나가다 (ㅏ contraction)
    DailyVerbEntry(
        id = "pass_by", dictionary = "지나가다", stem = "지나가",
        nepaliMeaning = "पार गरेर जानु / बित्नु", englishMeaning = "to pass by",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "은행 앞을", objNe = "बैंक अगाडि", objEn = "in front of the bank",
        neBase = "पार गरेर जान", nePresPolite = "पार गरेर जान्छु", nePresPlain = "पार गरेर जान्छ",
        nePast = "पार गरेर गएँ", nePastPlain = "पार गरेर गयो", neFuture = "पार गरेर जानेछु", neFutureStem = "पार गरेर जाने",
        neImpPolite = "पार गरेर जानुहोस्", neImpBare = "पार गरेर जा", neNegStem = "पार गरेर नजाने",
        neGerund = "पार गरेर जाँदै गरेको", neModPast = "पार गरेर गएको", neCond = "पार गरेर गए", neBecause = "पार गरेर गएर",
        neWhile = "पार गरेर जाँदै", neSuggest = "पार गरेर जाऔं",
        enBase = "pass by", enPast = "passed by", enPastPart = "passed by", enIng = "passing by", enThird = "passes by",
        allowsKeepResult = false,
        irregularNoteNe = "'가 + 아' समान स्वर भएकाले एउटै '가' (지나가요, 지나갔어요) रहन्छ।"
    ),
    // 86. 멈추다 (ㅜ -> ㅝ contraction)
    DailyVerbEntry(
        id = "stop", dictionary = "멈추다", stem = "멈추",
        nepaliMeaning = "रोक्नु / रोकिनु", englishMeaning = "to stop",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "차를", objNe = "गाडी", objEn = "the car",
        neBase = "रोक्न", nePresPolite = "रोक्छु", nePresPlain = "रोक्छ",
        nePast = "रोकें", nePastPlain = "रोक्यो", neFuture = "रोक्नेछु", neFutureStem = "रोक्ने",
        neImpPolite = "रोक्नुहोस्", neImpBare = "रोक", neNegStem = "नरोक्ने",
        neGerund = "रोकिरहेको", neModPast = "रोकेको", neCond = "रोके", neBecause = "रोकेर",
        neWhile = "रोक्दै", neSuggest = "रोकौं",
        enBase = "stop", enPast = "stopped", enPastPart = "stopped", enIng = "stopping", enThird = "stops",
        irregularNoteNe = "'추 + 어' मिलेर '춰' (멈춰요, 멈췄어요) बन्छ।"
    ),
    // 87. 세우다 (ㅜ -> ㅝ contraction)
    DailyVerbEntry(
        id = "park_or_stand", dictionary = "세우다", stem = "세우",
        nepaliMeaning = "रोक्नु / खडा गर्नु", englishMeaning = "to stop / stand upright / make",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "계획을", objNe = "योजना", objEn = "a plan",
        neBase = "खडा गर्न", nePresPolite = "खडा गर्छु", nePresPlain = "खडा गर्छ",
        nePast = "खडा गरें", nePastPlain = "खडा गर्यो", neFuture = "खडा गर्नेछु", neFutureStem = "खडा गर्ने",
        neImpPolite = "खडा गर्नुहोस्", neImpBare = "खडा गर", neNegStem = "खडा नगर्ने",
        neGerund = "खडा गरिरहेको", neModPast = "खडा गरेको", neCond = "खडा गरे", neBecause = "खडा गरेर",
        neWhile = "खडा गर्दै", neSuggest = "खडा गरौं",
        enBase = "set up", enPast = "set up", enPastPart = "set up", enIng = "setting up", enThird = "sets up",
        irregularNoteNe = "'우 + 어' मिलेर '워' (세워요, 세웠어요) बन्छ।"
    ),
    // 88. 운전하다
    DailyVerbEntry(
        id = "drive", dictionary = "운전하다", stem = "운전하",
        nepaliMeaning = "गाडी चलाउनु", englishMeaning = "to drive",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "운전",
        objKo = "차를", objNe = "गाडी", objEn = "a car",
        neBase = "गाडी चलाउन", nePresPolite = "गाडी चलाउँछु", nePresPlain = "गाडी चलाउँछ",
        nePast = "गाडी चलाएँ", nePastPlain = "गाडी चलायो", neFuture = "गाडी चलाउनेछु", neFutureStem = "गाडी चलाउने",
        neImpPolite = "गाडी चलाउनुहोस्", neImpBare = "गाडी चलाऊ", neNegStem = "गाडी नचलाउने",
        neGerund = "गाडी चलाइरहेको", neModPast = "गाडी चलाएको", neCond = "गाडी चलाए", neBecause = "गाडी चलाएर",
        neWhile = "गाडी चलाउँदै", neSuggest = "गाडी चलाऔं",
        enBase = "drive", enPast = "drove", enPastPart = "driven", enIng = "driving", enThird = "drives",
        allowsKeepResult = false
    ),
    // 89. 주차하다
    DailyVerbEntry(
        id = "park", dictionary = "주차하다", stem = "주차하",
        nepaliMeaning = "पार्किङ गर्नु", englishMeaning = "to park",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "주차",
        objKo = "여기에", objNe = "यहाँ", objEn = "here",
        neBase = "पार्किङ गर्न", nePresPolite = "पार्किङ गर्छु", nePresPlain = "पार्किङ गर्छ",
        nePast = "पार्किङ गरें", nePastPlain = "पार्किङ गर्यो", neFuture = "पार्किङ गर्नेछु", neFutureStem = "पार्किङ गर्ने",
        neImpPolite = "पार्किङ गर्नुहोस्", neImpBare = "पार्किङ गर", neNegStem = "पार्किङ नगर्ने",
        neGerund = "पार्किङ गरिरहेको", neModPast = "पार्किङ गरेको", neCond = "पार्किङ गरे", neBecause = "पार्किङ गरेर",
        neWhile = "पार्किङ गर्दै", neSuggest = "पार्किङ गरौं",
        enBase = "park", enPast = "parked", enPastPart = "parked", enIng = "parking", enThird = "parks"
    ),
    // 90. 전화하다
    DailyVerbEntry(
        id = "call_phone", dictionary = "전화하다", stem = "전화하",
        nepaliMeaning = "फोन गर्नु", englishMeaning = "to make a phone call",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "전화",
        objKo = "친구에게", objNe = "साथीलाई", objEn = "a friend",
        neBase = "फोन गर्न", nePresPolite = "फोन गर्छु", nePresPlain = "फोन गर्छ",
        nePast = "फोन गरें", nePastPlain = "फोन गर्यो", neFuture = "फोन गर्नेछु", neFutureStem = "फोन गर्ने",
        neImpPolite = "फोन गर्नुहोस्", neImpBare = "फोन गर", neNegStem = "फोन नगर्ने",
        neGerund = "फोन गरिरहेको", neModPast = "फोन गरेको", neCond = "फोन गरे", neBecause = "फोन गरेर",
        neWhile = "फोन गर्दै", neSuggest = "फोन गरौं",
        enBase = "call", enPast = "called", enPastPart = "called", enIng = "calling", enThird = "calls"
    ),
    // 91. 연락하다
    DailyVerbEntry(
        id = "contact", dictionary = "연락하다", stem = "연락하",
        nepaliMeaning = "सम्पर्क गर्नु", englishMeaning = "to contact",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "연락",
        objKo = "선생님께", objNe = "शिक्षकलाई", objEn = "the teacher",
        neBase = "सम्पर्क गर्न", nePresPolite = "सम्पर्क गर्छु", nePresPlain = "सम्पर्क गर्छ",
        nePast = "सम्पर्क गरें", nePastPlain = "सम्पर्क गर्यो", neFuture = "सम्पर्क गर्नेछु", neFutureStem = "सम्पर्क गर्ने",
        neImpPolite = "सम्पर्क गर्नुहोस्", neImpBare = "सम्पर्क गर", neNegStem = "सम्पर्क नगर्ने",
        neGerund = "सम्पर्क गरिरहेको", neModPast = "सम्पर्क गरेको", neCond = "सम्पर्क गरे", neBecause = "सम्पर्क गरेर",
        neWhile = "सम्पर्क गर्दै", neSuggest = "सम्पर्क गरौं",
        enBase = "contact", enPast = "contacted", enPastPart = "contacted", enIng = "contacting", enThird = "contacts"
    ),
    // 92. 보내다 (ㅐ contraction!)
    DailyVerbEntry(
        id = "send", dictionary = "보내다", stem = "보내",
        nepaliMeaning = "पठाउनु", englishMeaning = "to send / spend time",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "메시지를", objNe = "सन्देश", objEn = "a message",
        neBase = "पठाउन", nePresPolite = "पठाउँछु", nePresPlain = "पठाउँछ",
        nePast = "पठाएँ", nePastPlain = "पठायो", neFuture = "पठाउनेछु", neFutureStem = "पठाउने",
        neImpPolite = "पठाउनुहोस्", neImpBare = "पठाऊ", neNegStem = "नपठाउने",
        neGerund = "पठाइरहेको", neModPast = "पठाएको", neCond = "पठाए", neBecause = "पठाएर",
        neWhile = "पठाउँदै", neSuggest = "पठाऔं",
        enBase = "send", enPast = "sent", enPastPart = "sent", enIng = "sending", enThird = "sends",
        irregularNoteNe = "'내 + 어' समान स्वर भएकाले एउटै '내' (보내요, 보냈어요) रहन्छ।"
    ),
    // 93. 초대하다
    DailyVerbEntry(
        id = "invite", dictionary = "초대하다", stem = "초대하",
        nepaliMeaning = "निमन्त्रणा गर्नु", englishMeaning = "to invite",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "초대",
        objKo = "친구를", objNe = "साथीलाई", objEn = "a friend",
        neBase = "निमन्त्रणा गर्न", nePresPolite = "निमन्त्रणा गर्छु", nePresPlain = "निमन्त्रणा गर्छ",
        nePast = "निमन्त्रणा गरें", nePastPlain = "निमन्त्रणा गर्यो", neFuture = "निमन्त्रणा गर्नेछु", neFutureStem = "निमन्त्रणा गर्ने",
        neImpPolite = "निमन्त्रणा गर्नुहोस्", neImpBare = "निमन्त्रणा गर", neNegStem = "निमन्त्रणा नगर्ने",
        neGerund = "निमन्त्रणा गरिरहेको", neModPast = "निमन्त्रणा गरेको", neCond = "निमन्त्रणा गरे", neBecause = "निमन्त्रणा गरेर",
        neWhile = "निमन्त्रणा गर्दै", neSuggest = "निमन्त्रणा गरौं",
        enBase = "invite", enPast = "invited", enPastPart = "invited", enIng = "inviting", enThird = "invites"
    ),
    // 94. 취소하다
    DailyVerbEntry(
        id = "cancel", dictionary = "취소하다", stem = "취소하",
        nepaliMeaning = "रद्द गर्नु", englishMeaning = "to cancel",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "취소",
        objKo = "예약을", objNe = "बुकिङ", objEn = "the reservation",
        neBase = "रद्द गर्न", nePresPolite = "रद्द गर्छु", nePresPlain = "रद्द गर्छ",
        nePast = "रद्द गरें", nePastPlain = "रद्द गर्यो", neFuture = "रद्द गर्नेछु", neFutureStem = "रद्द गर्ने",
        neImpPolite = "रद्द गर्नुहोस्", neImpBare = "रद्द गर", neNegStem = "रद्द नगर्ने",
        neGerund = "रद्द गरिरहेको", neModPast = "रद्द गरेको", neCond = "रद्द गरे", neBecause = "रद्द गरेर",
        neWhile = "रद्द गर्दै", neSuggest = "रद्द गरौं",
        enBase = "cancel", enPast = "canceled", enPastPart = "canceled", enIng = "canceling", enThird = "cancels"
    ),
    // 95. 신청하다
    DailyVerbEntry(
        id = "apply", dictionary = "신청하다", stem = "신청하",
        nepaliMeaning = "आवेदन गर्नु", englishMeaning = "to apply",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "신청",
        objKo = "수업을", objNe = "कक्षा", objEn = "for the class",
        neBase = "आवेदन गर्न", nePresPolite = "आवेदन गर्छु", nePresPlain = "आवेदन गर्छ",
        nePast = "आवेदन गरें", nePastPlain = "आवेदन गर्यो", neFuture = "आवेदन गर्नेछु", neFutureStem = "आवेदन गर्ने",
        neImpPolite = "आवेदन गर्नुहोस्", neImpBare = "आवेदन गर", neNegStem = "आवेदन नगर्ने",
        neGerund = "आवेदन गरिरहेको", neModPast = "आवेदन गरेको", neCond = "आवेदन गरे", neBecause = "आवेदन गरेर",
        neWhile = "आवेदन गर्दै", neSuggest = "आवेदन गरौं",
        enBase = "apply", enPast = "applied", enPastPart = "applied", enIng = "applying", enThird = "applies"
    ),
    // 96. 확인하다
    DailyVerbEntry(
        id = "check", dictionary = "확인하다", stem = "확인하",
        nepaliMeaning = "जाँच गर्नु / निश्चित गर्नु", englishMeaning = "to check / confirm",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "확인",
        objKo = "이메일을", objNe = "इमेल", objEn = "the email",
        neBase = "जाँच गर्न", nePresPolite = "जाँच गर्छु", nePresPlain = "जाँच गर्छ",
        nePast = "जाँच गरें", nePastPlain = "जाँच गर्यो", neFuture = "जाँच गर्नेछु", neFutureStem = "जाँच गर्ने",
        neImpPolite = "जाँच गर्नुहोस्", neImpBare = "जाँच गर", neNegStem = "जाँच नगर्ने",
        neGerund = "जाँच गरिरहेको", neModPast = "जाँच गरेको", neCond = "जाँच गरे", neBecause = "जाँच गरेर",
        neWhile = "जाँच गर्दै", neSuggest = "जाँच गरौं",
        enBase = "check", enPast = "checked", enPastPart = "checked", enIng = "checking", enThird = "checks"
    ),
    // 97. 준비하다
    DailyVerbEntry(
        id = "prepare", dictionary = "준비하다", stem = "준비하",
        nepaliMeaning = "तयारी गर्नु", englishMeaning = "to prepare",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "준비",
        objKo = "시험을", objNe = "परीक्षा", objEn = "for the exam",
        neBase = "तयारी गर्न", nePresPolite = "तयारी गर्छु", nePresPlain = "तयारी गर्छ",
        nePast = "तयारी गरें", nePastPlain = "तयारी गर्यो", neFuture = "तयारी गर्नेछु", neFutureStem = "तयारी गर्ने",
        neImpPolite = "तयारी गर्नुहोस्", neImpBare = "तयारी गर", neNegStem = "तयारी नगर्ने",
        neGerund = "तयारी गरिरहेको", neModPast = "तयारी गरेको", neCond = "तयारी गरे", neBecause = "तयारी गरेर",
        neWhile = "तयारी गर्दै", neSuggest = "तयारी गरौं",
        enBase = "prepare", enPast = "prepared", enPastPart = "prepared", enIng = "preparing", enThird = "prepares"
    ),
    // 98. 끝내다 (ㅐ contraction!)
    DailyVerbEntry(
        id = "finish", dictionary = "끝내다", stem = "끝내",
        nepaliMeaning = "सक्नु / समाप्त गर्नु", englishMeaning = "to finish",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.VOWEL_CONTRACT,
        objKo = "숙제를", objNe = "गृहकार्य", objEn = "the homework",
        neBase = "सक्न", nePresPolite = "सक्छु", nePresPlain = "सक्छ",
        nePast = "सकें", nePastPlain = "सक्यो", neFuture = "सक्नेछु", neFutureStem = "सक्ने",
        neImpPolite = "सक्नुहोस्", neImpBare = "सक", neNegStem = "नसक्ने",
        neGerund = "सकिरहेको", neModPast = "सकेको", neCond = "सके", neBecause = "सकेर",
        neWhile = "सक्दै", neSuggest = "सकौं",
        enBase = "finish", enPast = "finished", enPastPart = "finished", enIng = "finishing", enThird = "finishes",
        irregularNoteNe = "'내 + 어' समान स्वर भएकाले एउटै '내' (끝내요, 끝냈어요) रहन्छ।"
    ),
    // 99. 설명하다
    DailyVerbEntry(
        id = "explain", dictionary = "설명하다", stem = "설명하",
        nepaliMeaning = "व्याख्या गर्नु", englishMeaning = "to explain",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "설명",
        objKo = "문법을", objNe = "व्याकरण", objEn = "the grammar",
        neBase = "व्याख्या गर्न", nePresPolite = "व्याख्या गर्छु", nePresPlain = "व्याख्या गर्छ",
        nePast = "व्याख्या गरें", nePastPlain = "व्याख्या गर्यो", neFuture = "व्याख्या गर्नेछु", neFutureStem = "व्याख्या गर्ने",
        neImpPolite = "व्याख्या गर्नुहोस्", neImpBare = "व्याख्या गर", neNegStem = "व्याख्या नगर्ने",
        neGerund = "व्याख्या गरिरहेको", neModPast = "व्याख्या गरेको", neCond = "व्याख्या गरे", neBecause = "व्याख्या गरेर",
        neWhile = "व्याख्या गर्दै", neSuggest = "व्याख्या गरौं",
        enBase = "explain", enPast = "explained", enPastPart = "explained", enIng = "explaining", enThird = "explains"
    ),
    // 100. 사용하다
    DailyVerbEntry(
        id = "use", dictionary = "사용하다", stem = "사용하",
        nepaliMeaning = "प्रयोग गर्नु", englishMeaning = "to use",
        wordClass = VerbWordClass.VERB, irregularType = VerbIrregularType.HADA,
        separablePrefix = "사용",
        objKo = "컴퓨터를", objNe = "कम्प्युटर", objEn = "a computer",
        neBase = "प्रयोग गर्न", nePresPolite = "प्रयोग गर्छु", nePresPlain = "प्रयोग गर्छ",
        nePast = "प्रयोग गरें", nePastPlain = "प्रयोग गर्यो", neFuture = "प्रयोग गर्नेछु", neFutureStem = "प्रयोग गर्ने",
        neImpPolite = "प्रयोग गर्नुहोस्", neImpBare = "प्रयोग गर", neNegStem = "प्रयोग नगर्ने",
        neGerund = "प्रयोग गरिरहेको", neModPast = "प्रयोग गरेको", neCond = "प्रयोग गरे", neBecause = "प्रयोग गरेर",
        neWhile = "प्रयोग गर्दै", neSuggest = "प्रयोग गरौं",
        enBase = "use", enPast = "used", enPastPart = "used", enIng = "using", enThird = "uses"
    )
)
