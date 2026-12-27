package com.example.data

import kotlin.random.Random

enum class VerbEndingType(
    val shortLabelNe: String,
    val pattern: String,
    val descNe: String,
    val ruleSummaryNe: String
) {
    BASE(
        shortLabelNe = "मूल रूप",
        pattern = "-다",
        descNe = "शब्दकोश रूप (मूल क्रिया)",
        ruleSummaryNe = "किताब र शब्दकोशमा भेटिने मूल रूप। रूपान्तरण गर्न अन्त्यको '-다' हटाएर धातु (stem) लिइन्छ।"
    ),
    PRESENT(
        shortLabelNe = "वर्तमान",
        pattern = "-아요 / 어요",
        descNe = "सामान्य वर्तमान (...छु)",
        ruleSummaryNe = "धातुको अन्तिम स्वर ㅏ वा ㅗ भए '-아요', अरू स्वर भए '-어요', र '하다' भए '해요' बन्छ।"
    ),
    PAST(
        shortLabelNe = "भूतकाल",
        pattern = "-았어요 / 었어요",
        descNe = "भइसकेको काम (...एँ)",
        ruleSummaryNe = "वर्तमान जस्तै स्वर मिलाएर '-ㅆ어요' जोड्दा भूतकाल (गरिसकें / गरें) बन्छ।"
    ),
    FUTURE(
        shortLabelNe = "भविष्य",
        pattern = "-(으)ㄹ 거예요",
        descNe = "गर्ने योजना (...नेछु)",
        ruleSummaryNe = "स्वर वा ㄹ मा टुंगिने धातुमा '-ㄹ 거예요' र व्यञ्जन (받침) मा '-을 거예요' जोडिन्छ।"
    ),
    WANT(
        shortLabelNe = "मन छ",
        pattern = "-고 싶어요",
        descNe = "इच्छा (...न मन छ)",
        ruleSummaryNe = "धातुको पछाडि सिधै '-고 싶어요' जोडिन्छ; यसमा स्वर परिवर्तन हुँदैन।"
    ),
    PLEASE(
        shortLabelNe = "आग्रह",
        pattern = "-(으)세요",
        descNe = "विनम्र अनुरोध (...नुहोस्)",
        ruleSummaryNe = "स्वर पछाडि '-세요' र व्यञ्जन पछाडि '-으세요' लाग्छ (ㄹ धातु भए ㄹ हट्छ, जस्तै 알다 → 아세요)।"
    ),
    DONT(
        shortLabelNe = "नगर्नुहोस्",
        pattern = "-지 마세요",
        descNe = "मनाही / रोक्ने (...ननुहोस्)",
        ruleSummaryNe = "कुनै पनि धातुको पछाडि सिधै '-지 마세요' जोड्दा 'नगर्नुहोस्' भन्ने अर्थ दिन्छ।"
    ),
    CAN(
        shortLabelNe = "सक्छु",
        pattern = "-(으)ㄹ 수 있어요",
        descNe = "क्षमता (...न सक्छु)",
        ruleSummaryNe = "स्वर वा ㄹ पछाडि '-ㄹ 수 있어요' र व्यञ्जन पछाडि '-을 수 있어요' जोडिन्छ।"
    ),
    CANT(
        shortLabelNe = "सक्दिनँ",
        pattern = "못 + क्रिया",
        descNe = "असमर्थ (...न सक्दिनँ)",
        ruleSummaryNe = "वर्तमान क्रियाको ठीक अगाडि '못' राखिन्छ ('하다' क्रियामा '해요' को अगाडि '못' आउँछ: 일 못 해요)।"
    ),
    SHALL_WE(
        shortLabelNe = "गरौं कि?",
        pattern = "-(으)ㄹ까요?",
        descNe = "सँगै गर्ने प्रस्ताव (...औं कि?)",
        ruleSummaryNe = "सुन्ने मान्छेलाई सँगै काम गर्न सोध्दा वा प्रस्ताव राख्दा '-(으)ㄹ까요?' प्रयोग हुन्छ।"
    )
}

data class VerbFormDisplay(
    val fullForm: String,
    val nepali: String,
    val exampleKo: String,
    val exampleNe: String,
    val grammarNoteNe: String
)

data class BeginnerVerbEntry(
    val id: String,
    val dictionary: String,
    val stem: String,
    val baseMeaningNe: String,
    val presentKo: String,
    val pastKo: String,
    val futureKo: String,
    val wantKo: String,
    val pleaseKo: String,
    val dontKo: String,
    val canKo: String,
    val cantKo: String,
    val shallWeKo: String,
    val nePresent: String,
    val nePast: String,
    val neFuture: String,
    val neWant: String,
    val nePlease: String,
    val neDont: String,
    val neCan: String,
    val neCant: String,
    val neShallWe: String,
    val contextObjectKo: String,
    val contextObjectNe: String,
    val specialNoteNe: String = ""
) {
    fun formFor(ending: VerbEndingType): VerbFormDisplay {
        val objPrefix = if (contextObjectKo.isNotBlank()) "$contextObjectKo " else ""
        val objNe = if (contextObjectNe.isNotBlank()) "$contextObjectNe " else ""

        return when (ending) {
            VerbEndingType.BASE -> VerbFormDisplay(
                fullForm = dictionary,
                nepali = baseMeaningNe,
                exampleKo = dictionary,
                exampleNe = "मूल क्रिया: $baseMeaningNe",
                grammarNoteNe = if (specialNoteNe.isNotBlank()) specialNoteNe else "नियमित धातु: '$stem'"
            )
            VerbEndingType.PRESENT -> VerbFormDisplay(
                fullForm = presentKo,
                nepali = "$nePresent (तपाईंले प्रश्नमा सोधे: ...नुहुन्छ?)",
                exampleKo = "${objPrefix}$presentKo.",
                exampleNe = "$objNe$nePresent।",
                grammarNoteNe = if (specialNoteNe.isNotBlank()) specialNoteNe else "दैनिक सामान्य वर्तमान रूप।"
            )
            VerbEndingType.PAST -> VerbFormDisplay(
                fullForm = pastKo,
                nepali = nePast,
                exampleKo = "어제 ${objPrefix}$pastKo.",
                exampleNe = "हिजो $objNe$nePast।",
                grammarNoteNe = if (specialNoteNe.isNotBlank()) specialNoteNe else "काम भइसकेको भूतकाल रूप।"
            )
            VerbEndingType.FUTURE -> VerbFormDisplay(
                fullForm = futureKo,
                nepali = neFuture,
                exampleKo = "내일 ${objPrefix}$futureKo.",
                exampleNe = "भोलि $objNe$neFuture।",
                grammarNoteNe = if (specialNoteNe.isNotBlank()) specialNoteNe else "भविष्यको योजना वा अनुमान।"
            )
            VerbEndingType.WANT -> VerbFormDisplay(
                fullForm = wantKo,
                nepali = neWant,
                exampleKo = "${objPrefix}$wantKo.",
                exampleNe = "$objNe$neWant।",
                grammarNoteNe = "धातु '$stem' मा सिधै '-고 싶어요' जोडिन्छ।"
            )
            VerbEndingType.PLEASE -> VerbFormDisplay(
                fullForm = pleaseKo,
                nepali = "कृपया $nePlease",
                exampleKo = "${objPrefix}$pleaseKo.",
                exampleNe = "कृपया $objNe$nePlease।",
                grammarNoteNe = if (specialNoteNe.isNotBlank()) specialNoteNe else "सुन्ने मान्छे ('तपाईं') लाई विनम्र अनुरोध।"
            )
            VerbEndingType.DONT -> VerbFormDisplay(
                fullForm = dontKo,
                nepali = "कृपया $neDont",
                exampleKo = "${objPrefix}$dontKo.",
                exampleNe = "कृपया $objNe$neDont।",
                grammarNoteNe = "धातु '$stem' मा सिधै '-지 마세요' जोडिन्छ।"
            )
            VerbEndingType.CAN -> VerbFormDisplay(
                fullForm = canKo,
                nepali = neCan,
                exampleKo = "${objPrefix}$canKo.",
                exampleNe = "$objNe$neCan।",
                grammarNoteNe = if (specialNoteNe.isNotBlank()) specialNoteNe else "क्षमता वा सम्भावना जनाउने रूप।"
            )
            VerbEndingType.CANT -> VerbFormDisplay(
                fullForm = cantKo,
                nepali = neCant,
                exampleKo = "${objPrefix}$cantKo.",
                exampleNe = "$objNe$neCant।",
                grammarNoteNe = "'못' क्रियाको अगाडि बसी असमर्थता जनाउँछ।"
            )
            VerbEndingType.SHALL_WE -> VerbFormDisplay(
                fullForm = shallWeKo,
                nepali = neShallWe,
                exampleKo = "같이 ${objPrefix}$shallWeKo",
                exampleNe = "सँगै $objNe$neShallWe",
                grammarNoteNe = "हामी दुवै सँगै गर्ने प्रस्ताव ('कि?')।"
            )
        }
    }

    fun shortMeaningNe(ending: VerbEndingType): String = when (ending) {
        VerbEndingType.BASE -> baseMeaningNe
        VerbEndingType.PRESENT -> nePresent
        VerbEndingType.PAST -> nePast
        VerbEndingType.FUTURE -> neFuture
        VerbEndingType.WANT -> neWant
        VerbEndingType.PLEASE -> nePlease
        VerbEndingType.DONT -> neDont
        VerbEndingType.CAN -> neCan
        VerbEndingType.CANT -> neCant
        VerbEndingType.SHALL_WE -> neShallWe
    }
}

enum class VerbExerciseMode(val labelNe: String) {
    DECODE("अर्थ छान्नुहोस्"),
    TRANSFORM("रूप बनाउनुहोस्"),
    LISTEN("सुनेर छान्नुहोस्")
}

data class VerbExercise(
    val id: String,
    val mode: VerbExerciseMode,
    val promptMain: String,
    val promptSubNe: String,
    val speakText: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationNe: String
)

data class VerbTransformCard(
    val id: String,
    val verb: BeginnerVerbEntry,
    val ending: VerbEndingType,
    val targetMeaningNe: String,
    val answerKo: String,
    val exampleKo: String,
    val exampleNe: String,
    val ruleTipNe: String,
    val options: List<String>,
    val correctIndex: Int
)

object VerbTransformerRepository {

    val verbs: List<BeginnerVerbEntry> = listOf(
        BeginnerVerbEntry(
            id = "eat", dictionary = "먹다", stem = "먹", baseMeaningNe = "खानु",
            presentKo = "먹어요", pastKo = "먹었어요", futureKo = "먹을 거예요", wantKo = "먹고 싶어요",
            pleaseKo = "먹으세요", dontKo = "먹지 마세요", canKo = "먹을 수 있어요", cantKo = "못 먹어요", shallWeKo = "먹을까요?",
            nePresent = "खान्छु", nePast = "खाएँ", neFuture = "खानेछु", neWant = "खान मन छ",
            nePlease = "खानुहोस्", neDont = "नखानुहोस्", neCan = "खान सक्छु", neCant = "खान सक्दिनँ", neShallWe = "खाऔं कि?",
            contextObjectKo = "밥", contextObjectNe = "भात"
        ),
        BeginnerVerbEntry(
            id = "go", dictionary = "가다", stem = "가", baseMeaningNe = "जानु",
            presentKo = "가요", pastKo = "갔어요", futureKo = "갈 거예요", wantKo = "가고 싶어요",
            pleaseKo = "가세요", dontKo = "가지 마세요", canKo = "갈 수 있어요", cantKo = "못 가요", shallWeKo = "갈까요?",
            nePresent = "जान्छु", nePast = "गएँ", neFuture = "जानेछु", neWant = "जान मन छ",
            nePlease = "जानुहोस्", neDont = "नजानुहोस्", neCan = "जान सक्छु", neCant = "जान सक्दिनँ", neShallWe = "जाऔं कि?",
            contextObjectKo = "집에", contextObjectNe = "घर",
            specialNoteNe = "'가 + 아요' मिलेर '가요' र भूतकालमा '갔어요' बन्छ।"
        ),
        BeginnerVerbEntry(
            id = "come", dictionary = "오다", stem = "오", baseMeaningNe = "आउनु",
            presentKo = "와요", pastKo = "왔어요", futureKo = "올 거예요", wantKo = "오고 싶어요",
            pleaseKo = "오세요", dontKo = "오지 마세요", canKo = "올 수 있어요", cantKo = "못 와요", shallWeKo = "올까요?",
            nePresent = "आउँछु", nePast = "आएँ", neFuture = "आउनेछु", neWant = "आउन मन छ",
            nePlease = "आउनुहोस्", neDont = "नआउनुहोस्", neCan = "आउन सक्छु", neCant = "आउन सक्दिनँ", neShallWe = "आऔं कि?",
            contextObjectKo = "여기에", contextObjectNe = "यहाँ",
            specialNoteNe = "'오 + 아요' मिसिएर '와요' र भूतकालमा '왔어요' बन्छ।"
        ),
        BeginnerVerbEntry(
            id = "drink", dictionary = "마시다", stem = "마시", baseMeaningNe = "पिउनु",
            presentKo = "마셔요", pastKo = "마셨어요", futureKo = "마실 거예요", wantKo = "마시고 싶어요",
            pleaseKo = "마시세요", dontKo = "마시지 마세요", canKo = "마실 수 있어요", cantKo = "못 마셔요", shallWeKo = "마실까요?",
            nePresent = "पिउँछु", nePast = "पिएँ", neFuture = "पिउनेछु", neWant = "पिउन मन छ",
            nePlease = "पिउनुहोस्", neDont = "नपिउनुहोस्", neCan = "पिउन सक्छु", neCant = "पिउन सक्दिनँ", neShallWe = "पिऔं कि?",
            contextObjectKo = "물", contextObjectNe = "पानी",
            specialNoteNe = "'시 + 어요' मिलेर '셔요' (마셔요 / 마셨어요) बन्छ।"
        ),
        BeginnerVerbEntry(
            id = "watch", dictionary = "보다", stem = "보", baseMeaningNe = "हेर्नु",
            presentKo = "봐요", pastKo = "봤어요", futureKo = "볼 거예요", wantKo = "보고 싶어요",
            pleaseKo = "보세요", dontKo = "보지 마세요", canKo = "볼 수 있어요", cantKo = "못 봐요", shallWeKo = "볼까요?",
            nePresent = "हेर्छु", nePast = "हेरें", neFuture = "हेर्नेछु", neWant = "हेर्न मन छ",
            nePlease = "हेर्नुहोस्", neDont = "नहेर्नुहोस्", neCan = "हेर्न सक्छु", neCant = "हेर्न सक्दिनँ", neShallWe = "हेरौं कि?",
            contextObjectKo = "영화", contextObjectNe = "फिल्म",
            specialNoteNe = "'보 + 아요' मिसिएर '봐요' (भूतकाल: 봤어요) बन्छ।"
        ),
        BeginnerVerbEntry(
            id = "do", dictionary = "하다", stem = "하", baseMeaningNe = "गर्नु",
            presentKo = "해요", pastKo = "했어요", futureKo = "할 거예요", wantKo = "하고 싶어요",
            pleaseKo = "하세요", dontKo = "하지 마세요", canKo = "할 수 있어요", cantKo = "못 해요", shallWeKo = "할까요?",
            nePresent = "गर्छु", nePast = "गरें", neFuture = "गर्नेछु", neWant = "गर्न मन छ",
            nePlease = "गर्नुहोस्", neDont = "नगर्नुहोस्", neCan = "गर्न सक्छु", neCant = "गर्न सक्दिनँ", neShallWe = "गरौं कि?",
            contextObjectKo = "운동", contextObjectNe = "व्यायाम",
            specialNoteNe = "'하다' सधैं वर्तमानमा '해요' र भूतकालमा '했어요' हुन्छ।"
        ),
        BeginnerVerbEntry(
            id = "buy", dictionary = "사다", stem = "사", baseMeaningNe = "किन्नु",
            presentKo = "사요", pastKo = "샀어요", futureKo = "살 거예요", wantKo = "사고 싶어요",
            pleaseKo = "사세요", dontKo = "사지 마세요", canKo = "살 수 있어요", cantKo = "못 사요", shallWeKo = "살까요?",
            nePresent = "किन्छु", nePast = "किनें", neFuture = "किन्नेछु", neWant = "किन्न मन छ",
            nePlease = "किन्नुहोस्", neDont = "नकिन्नुहोस्", neCan = "किन्न सक्छु", neCant = "किन्न सक्दिनँ", neShallWe = "किनौं कि?",
            contextObjectKo = "빵", contextObjectNe = "रोटी"
        ),
        BeginnerVerbEntry(
            id = "give", dictionary = "주다", stem = "주", baseMeaningNe = "दिनु",
            presentKo = "줘요", pastKo = "줬어요", futureKo = "줄 거예요", wantKo = "주고 싶어요",
            pleaseKo = "주세요", dontKo = "주지 마세요", canKo = "줄 수 있어요", cantKo = "못 줘요", shallWeKo = "줄까요?",
            nePresent = "दिन्छु", nePast = "दिएँ", neFuture = "दिनेछु", neWant = "दिन मन छ",
            nePlease = "दिनुहोस्", neDont = "नदिनुहोस्", neCan = "दिन सक्छु", neCant = "दिन सक्दिनँ", neShallWe = "दिऔं कि?",
            contextObjectKo = "선물", contextObjectNe = "उपहार",
            specialNoteNe = "'주 + 어요' मिलेर '줘요' र भूतकालमा '줬어요' बन्छ। '주세요' = कृपया दिनुहोस्।"
        ),
        BeginnerVerbEntry(
            id = "sleep", dictionary = "자다", stem = "자", baseMeaningNe = "सुत्नु",
            presentKo = "자요", pastKo = "잤어요", futureKo = "잘 거예요", wantKo = "자고 싶어요",
            pleaseKo = "자세요", dontKo = "자지 마세요", canKo = "잘 수 있어요", cantKo = "못 자요", shallWeKo = "잘까요?",
            nePresent = "सुत्छु", nePast = "सुतें", neFuture = "सुत्नेछु", neWant = "सुत्न मन छ",
            nePlease = "सुत्नुहोस्", neDont = "नसुत्नुहोस्", neCan = "सुत्न सक्छु", neCant = "सुत्न सक्दिनँ", neShallWe = "सुतौं कि?",
            contextObjectKo = "일찍", contextObjectNe = "चाँडै"
        ),
        BeginnerVerbEntry(
            id = "read", dictionary = "읽다", stem = "읽", baseMeaningNe = "पढ्नु",
            presentKo = "읽어요", pastKo = "읽었어요", futureKo = "읽을 거예요", wantKo = "읽고 싶어요",
            pleaseKo = "읽으세요", dontKo = "읽지 마세요", canKo = "읽을 수 있어요", cantKo = "못 읽어요", shallWeKo = "읽을까요?",
            nePresent = "पढ्छु", nePast = "पढें", neFuture = "पढ्नेछु", neWant = "पढ्न मन छ",
            nePlease = "पढ्नुहोस्", neDont = "नपढ्नुहोस्", neCan = "पढ्न सक्छु", neCant = "पढ्न सक्दिनँ", neShallWe = "पढौं कि?",
            contextObjectKo = "책", contextObjectNe = "किताब"
        ),
        BeginnerVerbEntry(
            id = "meet", dictionary = "만나다", stem = "만나", baseMeaningNe = "भेट्नु",
            presentKo = "만나요", pastKo = "만났어요", futureKo = "만날 거예요", wantKo = "만나고 싶어요",
            pleaseKo = "만나세요", dontKo = "만나지 마세요", canKo = "만날 수 있어요", cantKo = "못 만나요", shallWeKo = "만날까요?",
            nePresent = "भेट्छु", nePast = "भेटें", neFuture = "भेट्नेछु", neWant = "भेट्न मन छ",
            nePlease = "भेट्नुहोस्", neDont = "नभेट्नुहोस्", neCan = "भेट्न सक्छु", neCant = "भेट्न सक्दिनँ", neShallWe = "भेटौं कि?",
            contextObjectKo = "친구를", contextObjectNe = "साथीलाई"
        ),
        BeginnerVerbEntry(
            id = "learn", dictionary = "배우다", stem = "배우", baseMeaningNe = "सिक्नु",
            presentKo = "배워요", pastKo = "배웠어요", futureKo = "배울 거예요", wantKo = "배우고 싶어요",
            pleaseKo = "배우세요", dontKo = "배우지 마세요", canKo = "배울 수 있어요", cantKo = "못 배워요", shallWeKo = "배울까요?",
            nePresent = "सिक्छु", nePast = "सिकें", neFuture = "सिक्नेछु", neWant = "सिक्न मन छ",
            nePlease = "सिक्नुहोस्", neDont = "नसिक्नुहोस्", neCan = "सिक्न सक्छु", neCant = "सिक्न सक्दिनँ", neShallWe = "सिकौं कि?",
            contextObjectKo = "한국어를", contextObjectNe = "कोरियन भाषा",
            specialNoteNe = "'우 + 어요' मिलेर '워요' (배워요 / 배웠어요) बन्छ।"
        ),
        BeginnerVerbEntry(
            id = "work", dictionary = "일하다", stem = "일하", baseMeaningNe = "काम गर्नु",
            presentKo = "일해요", pastKo = "일했어요", futureKo = "일할 거예요", wantKo = "일하고 싶어요",
            pleaseKo = "일하세요", dontKo = "일하지 마세요", canKo = "일할 수 있어요", cantKo = "일 못 해요", shallWeKo = "일할까요?",
            nePresent = "काम गर्छु", nePast = "काम गरें", neFuture = "काम गर्नेछु", neWant = "काम गर्न मन छ",
            nePlease = "काम गर्नुहोस्", neDont = "काम नगर्नुहोस्", neCan = "काम गर्न सक्छु", neCant = "काम गर्न सक्दिनँ", neShallWe = "काम गरौं कि?",
            contextObjectKo = "공장에서", contextObjectNe = "कारखानामा",
            specialNoteNe = "'नाम + 하다' क्रियामा '못' सधैं '해요' को अगाडि आउँछ: 일 못 해요।"
        ),
        BeginnerVerbEntry(
            id = "know", dictionary = "알다", stem = "알", baseMeaningNe = "थाहा हुनु",
            presentKo = "알아요", pastKo = "알았어요", futureKo = "알 거예요", wantKo = "알고 싶어요",
            pleaseKo = "아세요", dontKo = "알지 마세요", canKo = "알 수 있어요", cantKo = "잘 몰라요", shallWeKo = "알까요?",
            nePresent = "थाहा छ", nePast = "थाहा पाएँ", neFuture = "थाहा हुनेछ", neWant = "जान्न मन छ",
            nePlease = "थाहा पाउनुहोस्", neDont = "नबुझ्नुहोस्", neCan = "थाहा पाउन सक्छु", neCant = "राम्ररी थाहा छैन", neShallWe = "थाहा पाऔं कि?",
            contextObjectKo = "한국어", contextObjectNe = "कोरियन",
            specialNoteNe = "ㄹ-अनियमित: '-세요' र '-(으)ㄹ' को अगाडि ㄹ को व्यवहार विशेष हुन्छ (아세요 / 알 거예요)।"
        ),
        BeginnerVerbEntry(
            id = "write", dictionary = "쓰다", stem = "쓰", baseMeaningNe = "लेख्नु",
            presentKo = "써요", pastKo = "썼어요", futureKo = "쓸 거예요", wantKo = "쓰고 싶어요",
            pleaseKo = "쓰세요", dontKo = "쓰지 마세요", canKo = "쓸 수 있어요", cantKo = "못 써요", shallWeKo = "쓸까요?",
            nePresent = "लेख्छु", nePast = "लेखें", neFuture = "लेख्नेछु", neWant = "लेख्न मन छ",
            nePlease = "लेख्नुहोस्", neDont = "नलेख्नुहोस्", neCan = "लेख्न सक्छु", neCant = "लेख्न सक्दिनँ", neShallWe = "लेखौं कि?",
            contextObjectKo = "이름을", contextObjectNe = "नाम",
            specialNoteNe = "ㅡ-अनियमित: '-어요' अगाडि 'ㅡ' झर्छ (쓰 + 어요 → 써요 / 썼어요)।"
        ),
        BeginnerVerbEntry(
            id = "like", dictionary = "좋아하다", stem = "좋아하", baseMeaningNe = "मन पराउनु",
            presentKo = "좋아해요", pastKo = "좋아했어요", futureKo = "좋아할 거예요", wantKo = "좋아하고 싶어요",
            pleaseKo = "좋아하세요", dontKo = "좋아하지 마세요", canKo = "좋아할 수 있어요", cantKo = "못 좋아해요", shallWeKo = "좋아할까요?",
            nePresent = "मन पराउँछु", nePast = "मन पराएँ", neFuture = "मन पराउनेछु", neWant = "मन पराउन मन छ",
            nePlease = "मन पराउनुहोस्", neDont = "मन नपराउनुहोस्", neCan = "मन पराउन सक्छु", neCant = "मन पराउन सक्दिनँ", neShallWe = "मन पराऔं कि?",
            contextObjectKo = "한국 음식을", contextObjectNe = "कोरियन खाना"
        ),
        BeginnerVerbEntry(
            id = "listen", dictionary = "듣다", stem = "듣", baseMeaningNe = "सुन्नु",
            presentKo = "들어요", pastKo = "들었어요", futureKo = "들을 거예요", wantKo = "듣고 싶어요",
            pleaseKo = "들으세요", dontKo = "듣지 마세요", canKo = "들을 수 있어요", cantKo = "못 들어요", shallWeKo = "들을까요?",
            nePresent = "सुन्छु", nePast = "सुनें", neFuture = "सुन्नेछु", neWant = "सुन्न मन छ",
            nePlease = "सुन्नुहोस्", neDont = "नसुन्नुहोस्", neCan = "सुन्न सक्छु", neCant = "सुन्न सक्दिनँ", neShallWe = "सुनौं कि?",
            contextObjectKo = "음악을", contextObjectNe = "संगीत",
            specialNoteNe = "ㄷ-अनियमित: स्वर प्रत्यय आउँदा 'ㄷ' बदलियर 'ㄹ' हुन्छ (들어요, 들었어요, 들을 거예요, 들으세요)।"
        ),
        BeginnerVerbEntry(
            id = "walk", dictionary = "걷다", stem = "걷", baseMeaningNe = "हिँड्नु",
            presentKo = "걸어요", pastKo = "걸었어요", futureKo = "걸을 거예요", wantKo = "걷고 싶어요",
            pleaseKo = "걸으세요", dontKo = "걷지 마세요", canKo = "걸을 수 있어요", cantKo = "못 걸어요", shallWeKo = "걸을까요?",
            nePresent = "हिँड्छु", nePast = "हिँडें", neFuture = "हिँड्नेछु", neWant = "हिँड्न मन छ",
            nePlease = "हिँड्नुहोस्", neDont = "नहिँड्नुहोस्", neCan = "हिँड्न सक्छु", neCant = "हिँड्न सक्दिनँ", neShallWe = "हिँडौं कि?",
            contextObjectKo = "공원에서", contextObjectNe = "पार्कमा",
            specialNoteNe = "ㄷ-अनियमित: स्वर प्रत्यय आउँदा 'ㄷ' → 'ㄹ' हुन्छ (걸어요, 걸었어요, 걸으세요)।"
        ),
        BeginnerVerbEntry(
            id = "live", dictionary = "살다", stem = "살", baseMeaningNe = "बस्नु",
            presentKo = "살아요", pastKo = "살았어요", futureKo = "살 거예요", wantKo = "살고 싶어요",
            pleaseKo = "사세요", dontKo = "살지 마세요", canKo = "살 수 있어요", cantKo = "못 살아요", shallWeKo = "살까요?",
            nePresent = "बस्छु", nePast = "बसें", neFuture = "बस्नेछु", neWant = "बस्न मन छ",
            nePlease = "बस्नुहोस्", neDont = "नबस्नुहोस्", neCan = "बस्न सक्छु", neCant = "बस्न सक्दिनँ", neShallWe = "बसौं कि?",
            contextObjectKo = "한국에서", contextObjectNe = "कोरियामा",
            specialNoteNe = "ㄹ-अनियमित: '-세요' अगाडि ㄹ हराउँछ (사세요) र '-ㄹ 거예요' सँग मिल्छ (살 거예요)।"
        ),
        BeginnerVerbEntry(
            id = "wait", dictionary = "기다리다", stem = "기다리", baseMeaningNe = "पर्खनु",
            presentKo = "기다려요", pastKo = "기다렸어요", futureKo = "기다릴 거예요", wantKo = "기다리고 싶어요",
            pleaseKo = "기다리세요", dontKo = "기다리지 마세요", canKo = "기다릴 수 있어요", cantKo = "못 기다려요", shallWeKo = "기다릴까요?",
            nePresent = "पर्खन्छु", nePast = "पर्खें", neFuture = "पर्खनेछु", neWant = "पर्खिन मन छ",
            nePlease = "पर्खनुहोस्", neDont = "नपर्खनुहोस्", neCan = "पर्खिन सक्छु", neCant = "पर्खिन सक्दिनँ", neShallWe = "पर्खौं कि?",
            contextObjectKo = "잠깐", contextObjectNe = "एकछिन",
            specialNoteNe = "'리 + 어요' मिसिएर '려요' (기다려요 / 기다렸어요) बन्छ।"
        )
    )

    val activePracticeEndings: List<VerbEndingType> = listOf(
        VerbEndingType.PRESENT,
        VerbEndingType.PAST,
        VerbEndingType.FUTURE,
        VerbEndingType.WANT,
        VerbEndingType.PLEASE,
        VerbEndingType.DONT,
        VerbEndingType.CAN,
        VerbEndingType.CANT,
        VerbEndingType.SHALL_WE
    )

    /**
     * Generates a focused single-flow round of verb conjugation cards (default 15 per round).
     * Each card gives the base verb + target Nepali meaning and 4 distinct Korean forms
     * of the same verb to choose from—no mode selection required.
     */
    fun buildSingleFlowRound(
        seed: Int = 0,
        roundSize: Int = 15,
        priorityVerbIndex: Int? = null,
        priorityEnding: VerbEndingType? = null
    ): List<VerbTransformCard> {
        val pool = mutableListOf<VerbTransformCard>()
        var seq = 1

        verbs.forEach { verb ->
            activePracticeEndings.forEach { ending ->
                val form = verb.formFor(ending)
                val otherForms = activePracticeEndings
                    .filter { it != ending }
                    .map { verb.formFor(it).fullForm }
                    .filter { it != form.fullForm }
                    .distinct()
                    .shuffled(Random(seed * 31 + seq * 17))

                val distractors = otherForms.take(3)
                val options = (listOf(form.fullForm) + distractors)
                    .shuffled(Random(seed * 53 + seq * 13))

                pool += VerbTransformCard(
                    id = "${verb.id}_${ending.name}",
                    verb = verb,
                    ending = ending,
                    targetMeaningNe = verb.shortMeaningNe(ending),
                    answerKo = form.fullForm,
                    exampleKo = form.exampleKo,
                    exampleNe = form.exampleNe,
                    ruleTipNe = verb.specialNoteNe.ifBlank { ending.ruleSummaryNe },
                    options = options,
                    correctIndex = options.indexOf(form.fullForm)
                )
                seq++
            }
        }

        val targetCount = roundSize.coerceIn(1, pool.size)
        val shuffled = pool.shuffled(Random(seed * 97 + 1))

        val priorityVerb = priorityVerbIndex
            ?.takeIf { it in verbs.indices }
            ?.let { verbs[it] }

        val priorityCard = if (priorityVerb != null) {
            if (priorityEnding != null && priorityEnding in activePracticeEndings) {
                shuffled.firstOrNull { it.verb.id == priorityVerb.id && it.ending == priorityEnding }
            } else {
                shuffled.firstOrNull { it.verb.id == priorityVerb.id }
            }
        } else {
            null
        }

        return if (priorityCard != null) {
            listOf(priorityCard) + shuffled.filter { it.id != priorityCard.id }.take(targetCount - 1)
        } else {
            shuffled.take(targetCount)
        }
    }

    /**
     * Generates 1,080+ verified interactive Verb Transformer drills entirely in Nepali:
     * 20 verbs × 9 active endings × 3 modes × 2 context variants (isolated verb & short real phrase) = 1,080 exercises!
     */
    fun buildPracticeDeck(): List<VerbExercise> {
        val list = mutableListOf<VerbExercise>()
        val activeEndings = activePracticeEndings

        var seq = 1
        verbs.forEachIndexed { vIdx, verb ->
            activeEndings.forEachIndexed { eIdx, targetEnding ->
                val form = verb.formFor(targetEnding)
                val otherEndings = activeEndings.filter { it != targetEnding }

                // Variant 1 & 2 for Decode: (a) bare conjugated verb, (b) inside short object phrase
                listOf(false, true).forEach { withContext ->
                    val promptKo = if (withContext && verb.contextObjectKo.isNotBlank()) {
                        "${verb.contextObjectKo} ${form.fullForm}"
                    } else {
                        form.fullForm
                    }
                    val distractors = listOf(
                        otherEndings[(vIdx + eIdx + 1) % otherEndings.size],
                        otherEndings[(vIdx + eIdx + 4) % otherEndings.size],
                        otherEndings[(vIdx + eIdx + 7) % otherEndings.size]
                    )
                    val optionEndings = (listOf(targetEnding) + distractors).shuffled(Random(seq * 17))
                    list += VerbExercise(
                        id = "vt_dec_${seq++}",
                        mode = VerbExerciseMode.DECODE,
                        promptMain = promptKo,
                        promptSubNe = "मूल क्रिया: ${verb.dictionary} (${verb.baseMeaningNe})",
                        speakText = promptKo,
                        options = optionEndings.map { end ->
                            if (withContext && verb.contextObjectNe.isNotBlank()) {
                                "${verb.contextObjectNe} ${verb.shortMeaningNe(end)}"
                            } else {
                                verb.shortMeaningNe(end)
                            }
                        },
                        correctIndex = optionEndings.indexOf(targetEnding),
                        explanationNe = "${verb.dictionary} + ${targetEnding.pattern} → ${form.fullForm} (${verb.shortMeaningNe(targetEnding)})। ${form.grammarNoteNe}"
                    )
                }

                // Variant 1 & 2 for Build/Transform: (a) Nepali meaning -> Korean verb, (b) Ending pattern -> Korean verb
                listOf(false, true).forEach { byPatternHint ->
                    val distractors = listOf(
                        otherEndings[(vIdx * 2 + eIdx + 2) % otherEndings.size],
                        otherEndings[(vIdx * 2 + eIdx + 5) % otherEndings.size],
                        otherEndings[(vIdx * 2 + eIdx + 6) % otherEndings.size]
                    )
                    val optionForms = (listOf(form.fullForm) + distractors.map { verb.formFor(it).fullForm })
                        .distinct()
                        .shuffled(Random(seq * 23))
                    val targetSub = if (byPatternHint) {
                        "प्रत्यय: ${targetEnding.pattern} (${targetEnding.shortLabelNe})"
                    } else {
                        "अर्थ: '${verb.shortMeaningNe(targetEnding)}' बनाउन कुन रूप ठीक हुन्छ?"
                    }
                    list += VerbExercise(
                        id = "vt_bld_${seq++}",
                        mode = VerbExerciseMode.TRANSFORM,
                        promptMain = "${verb.dictionary} → ${verb.shortMeaningNe(targetEnding)}",
                        promptSubNe = targetSub,
                        speakText = form.fullForm,
                        options = optionForms,
                        correctIndex = optionForms.indexOf(form.fullForm),
                        explanationNe = "${verb.dictionary} (${verb.baseMeaningNe}) मा ${targetEnding.pattern} जोड्दा '${form.fullForm}' बन्छ। ${form.grammarNoteNe}"
                    )
                }

                // Variant 1 & 2 for Listen & Pick
                listOf(false, true).forEach { withContext ->
                    val speakKo = if (withContext && verb.contextObjectKo.isNotBlank()) {
                        "${verb.contextObjectKo} ${form.fullForm}"
                    } else {
                        form.fullForm
                    }
                    val distractors = listOf(
                        otherEndings[(vIdx + eIdx * 2 + 1) % otherEndings.size],
                        otherEndings[(vIdx + eIdx * 2 + 3) % otherEndings.size],
                        otherEndings[(vIdx + eIdx * 2 + 6) % otherEndings.size]
                    )
                    val optionEndings = (listOf(targetEnding) + distractors).shuffled(Random(seq * 29))
                    list += VerbExercise(
                        id = "vt_lis_${seq++}",
                        mode = VerbExerciseMode.LISTEN,
                        promptMain = "स्पिकर थिचेर सुन्नुहोस्",
                        promptSubNe = "क्रिया: ${verb.dictionary} (${verb.baseMeaningNe}) — सुनेको रूप र अर्थ छान्नुहोस्",
                        speakText = speakKo,
                        options = optionEndings.map { end ->
                            val f = verb.formFor(end)
                            "${f.fullForm} — ${verb.shortMeaningNe(end)}"
                        },
                        correctIndex = optionEndings.indexOf(targetEnding),
                        explanationNe = "बजेको आवाज: $speakKo (${verb.shortMeaningNe(targetEnding)})"
                    )
                }
            }
        }

        return list.shuffled(Random(20261223))
    }
}
