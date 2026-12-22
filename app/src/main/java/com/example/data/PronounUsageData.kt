package com.example.data

sealed class PronounContentBlock {
    data class Paragraph(val text: String) : PronounContentBlock()
    data class SubHeading(val text: String) : PronounContentBlock()
    data class HighlightNote(val title: String, val text: String) : PronounContentBlock()
    data class ExamplePair(
        val korean: String,
        val nepali: String,
        val label: String = "",
        val speakText: String = korean
    ) : PronounContentBlock()
    data class DialogueTurn(
        val speaker: String,
        val korean: String,
        val nepali: String
    ) : PronounContentBlock()
    data class TableBlock(
        val headers: List<String>,
        val rows: List<List<String>>
    ) : PronounContentBlock()
}

data class PronounLessonChapter(
    val number: Int,
    val titleNe: String,
    val subtitleNe: String,
    val blocks: List<PronounContentBlock>
)

object PronounUsageRepository {

    private val daily30Examples = listOf(
        "어디 가요?" to "कहाँ जानुहुन्छ?",
        "뭐 해요?" to "के गर्दै हुनुहुन्छ?",
        "밥 먹어요?" to "खाना खानुहुन्छ?",
        "커피 마셔요?" to "कफी पिउनुहुन्छ?",
        "학교에 가요." to "स्कूल जान्छु।",
        "집에 있어요." to "घरमा छु।",
        "공부해요." to "पढ्छु।",
        "일해요." to "काम गर्छु।",
        "운동해요." to "व्यायाम गर्छु।",
        "책을 읽어요." to "किताब पढ्छु।",
        "한국어를 배워요." to "कोरियन भाषा सिक्छु।",
        "영화를 봐요." to "फिल्म हेर्छु।",
        "음악을 들어요." to "संगीत सुन्छु।",
        "친구를 만나요." to "साथीलाई भेट्छु।",
        "물을 마셔요." to "पानी पिउँछु।",
        "아침을 먹었어요." to "बिहानको खाना खाएँ।",
        "어제 갔어요." to "हिजो गएँ।",
        "내일 와요." to "भोलि आउँछु।",
        "지금 자요." to "अहिले सुत्छु।",
        "아직 안 먹었어요." to "अहिलेसम्म खाएको छैन।",
        "잘 모르겠어요." to "राम्रोसँग थाहा छैन।",
        "괜찮아요." to "ठीक छ।",
        "좋아해요." to "मन पराउँछु।",
        "싫어해요." to "मन पर्दैन।",
        "기다리고 있어요." to "पर्खिरहेको छु।",
        "만나고 싶어요." to "भेट्न चाहन्छु।",
        "한국에 살아요." to "कोरियामा बस्छु।",
        "네팔에서 왔어요." to "नेपालबाट आएको हुँ।",
        "피곤해요." to "थाकेको छु।",
        "배고파요." to "भोक लागेको छ।"
    )

    val chapters: List<PronounLessonChapter> = listOf(
        PronounLessonChapter(
            number = 1,
            titleNe = "१. सबैभन्दा पहिले एउटा कुरा बुझौँ",
            subtitleNe = "नेपाली, अंग्रेजी र कोरियनमा सर्वनामको प्रयोग",
            blocks = listOf(
                PronounContentBlock.Paragraph("हामी नेपाली वा अंग्रेजी भाषामा कुरा गर्दा प्रायः आफ्नो वाक्यमा को बोलिरहेको छ, कसको बारेमा बोलिरहेको छ भन्ने कुरा स्पष्ट पार्छौँ।"),
                PronounContentBlock.SubHeading("उदाहरणका लागि:"),
                PronounContentBlock.Paragraph("म खाना खान्छु।\nतिमी स्कूल जान्छौ।\nऊ किताब पढ्छ।\nम तिमीलाई माया गर्छु।\nतिमी कहाँ जाँदै छौ?"),
                PronounContentBlock.Paragraph("यी सबै वाक्यमा हामीले म, तिमी, ऊ जस्ता शब्द प्रयोग गरेका छौँ। यी शब्दहरूलाई व्याकरणमा सर्वनाम (Pronouns) भनिन्छ।"),
                PronounContentBlock.Paragraph("तर कोरियन भाषामा एउटा रोचक कुरा छ — कोरियन भाषामा हरेक वाक्यमा म, तिमी, ऊ जस्ता सर्वनाम प्रयोग गर्नैपर्छ भन्ने हुँदैन।"),
                PronounContentBlock.HighlightNote(
                    title = "सन्दर्भ (Context) नै मुख्य आधार",
                    text = "यदि बोल्ने व्यक्तिले कसको बारेमा कुरा गरिरहेको छ भन्ने कुरा अघिल्लो कुराकानी वा अहिलेको अवस्थाबाट स्पष्ट हुन्छ भने त्यस्ता शब्दहरू हटाएर पनि वाक्य बनाउन सकिन्छ। अर्थात्, कोरियन भाषामा सर्वनामभन्दा पनि सन्दर्भ (Context) धेरै महत्त्वपूर्ण हुन्छ।"
                ),
                PronounContentBlock.ExamplePair(
                    korean = "저는 밥을 먹어요.",
                    nepali = "म खाना खान्छु। (पहिलो वाक्यमा 저는 अर्थात् 'म' प्रयोग गरिएको छ।)",
                    label = "उदाहरण १"
                ),
                PronounContentBlock.ExamplePair(
                    korean = "밥을 먹어요.",
                    nepali = "खाना खान्छु। (저는 हटाइए पनि अर्थ 'म खाना खान्छु' नै हुन सक्छ।)",
                    label = "उदाहरण २"
                ),
                PronounContentBlock.Paragraph("किनकि बोल्ने व्यक्ति को हो भन्ने कुरा कुराकानीबाट पहिले नै थाहा हुन सक्छ। त्यसैले फेरि फेरि 저는 भन्न आवश्यक हुँदैन। यही कुरा कोरियन भाषामा धेरै महत्त्वपूर्ण छ।")
            )
        ),
        PronounLessonChapter(
            number = 2,
            titleNe = "२. सर्वनाम (Pronouns) भनेको के हो?",
            subtitleNe = "नामको सट्टामा आउने शब्दहरूको परिचय",
            blocks = listOf(
                PronounContentBlock.Paragraph("कुनै व्यक्तिको नाम बारम्बार नदोहोर्याई त्यसको सट्टामा प्रयोग गरिने शब्दलाई सर्वनाम (Pronoun) भनिन्छ।"),
                PronounContentBlock.ExamplePair(
                    korean = "राम स्कूल जान्छ। → ऊ स्कूल जान्छ।",
                    nepali = "यहाँ 'ऊ' भन्ने शब्द 'राम' को सट्टामा प्रयोग गरिएको छ। (अंग्रेजीमा: Ram goes to school. → He goes to school.)",
                    speakText = ""
                ),
                PronounContentBlock.Paragraph("नेपाली र अंग्रेजीमा जस्तै कोरियनमा पनि यस्ता सर्वनामहरू छन्:\n• म = I\n• तिमी = You\n• ऊ = He / She\n• हामी = We\n• उनीहरू = They")
            )
        ),
        PronounLessonChapter(
            number = 3,
            titleNe = "३. कोरियन भाषाका सामान्य सर्वनामहरू",
            subtitleNe = "저, 나, 당신, 너, 우리 र अरू सर्वनाम तालिका",
            blocks = listOf(
                PronounContentBlock.TableBlock(
                    headers = listOf("नेपाली", "English", "Korean"),
                    rows = listOf(
                        listOf("म", "I", "저"),
                        listOf("म (अनौपचारिक)", "I", "나"),
                        listOf("तपाईं", "You", "당신"),
                        listOf("तिमी", "You", "너"),
                        listOf("हामी", "We", "우리"),
                        listOf("हामी (विनम्र)", "We", "저희"),
                        listOf("ऊ", "He / She", "그"),
                        listOf("उनी", "He / She", "그녀"),
                        listOf("उनीहरू", "They", "그들"),
                        listOf("तपाईंहरू", "You (plural)", "여러분")
                    )
                ),
                PronounContentBlock.HighlightNote(
                    title = "ध्यान दिनुहोस्",
                    text = "कोरियन भाषामा माथिका सबै सर्वनामहरू भए तापनि दैनिक कुराकानीमा ती सबैलाई अंग्रेजी वा नेपालीमा जस्तै बारम्बार प्रयोग गरिँदैन। विशेष गरी 저 (म), 너 (तिमी), 그 (ऊ) हरेक वाक्यमा राख्न आवश्यक हुँदैन। धेरैजसो अवस्थामा नाम, पद, सम्बन्ध वा परिस्थितिबाट व्यक्ति को हो भन्ने बुझिन्छ।"
                )
            )
        ),
        PronounLessonChapter(
            number = 4,
            titleNe = "४. कोरियनमा 'म' (I) किन बारम्बार भनिँदैन?",
            subtitleNe = "प्रश्न र उत्तरको स्वाभाविक सम्बन्ध",
            blocks = listOf(
                PronounContentBlock.Paragraph("मानौँ, दुई जना साथीहरू कुराकानी गरिरहेका छन्।"),
                PronounContentBlock.DialogueTurn("पहिलो साथी", "밥 먹었어요?", "खाना खानुभयो?"),
                PronounContentBlock.DialogueTurn("दोस्रो साथी", "네, 먹었어요.", "हजुर, खाएँ।"),
                PronounContentBlock.Paragraph("अंग्रेजीमा हामी 'Yes, I ate.' भन्छौँ, तर कोरियनमा '네, 먹었어요.' मा 저는 (म) प्रयोग गरिएको छैन — तैपनि अर्थ पूर्ण रूपमा बुझिन्छ।"),
                PronounContentBlock.Paragraph("किन? किनकि प्रश्न सोधिएको व्यक्तिले आफ्नो बारेमा जवाफ दिइरहेको छ भन्ने कुरा पहिले नै स्पष्ट छ। त्यसैले 저는 थप्न आवश्यक छैन।"),
                PronounContentBlock.SubHeading("अर्को उदाहरण:"),
                PronounContentBlock.DialogueTurn("Q", "어디 가요?", "कहाँ जाँदै हुनुहुन्छ?"),
                PronounContentBlock.DialogueTurn("A", "학교 가요.", "स्कूल जाँदै छु।"),
                PronounContentBlock.Paragraph("यहाँ '저는 학교 가요.' भन्न पनि सकिन्छ, तर '학교 가요.' मात्र भन्दा पनि अर्थ स्पष्ट बुझिन्छ। अर्थात्, पहिले नै स्पष्ट भएको जानकारी दोहोर्याउन आवश्यक हुँदैन।")
            )
        ),
        PronounLessonChapter(
            number = 5,
            titleNe = "५. 'तिमी' (You) किन प्रयोग गरिँदैन?",
            subtitleNe = "अपरिचित र सिनियरसँग You हटाउने नियम",
            blocks = listOf(
                PronounContentBlock.Paragraph("अंग्रेजीमा सामान्यतया 'Where are you going?' भनिन्छ — यहाँ You प्रयोग गर्नुपर्छ। तर कोरियनमा:"),
                PronounContentBlock.ExamplePair(
                    korean = "어디 가요?",
                    nepali = "तपाईं कहाँ जाँदै हुनुहुन्छ?",
                    label = "तपाईं नलेखी नै पूर्ण अर्थ"
                ),
                PronounContentBlock.Paragraph("किनकि प्रश्न जसलाई सोधिएको छ, जवाफ पनि उसैबाट आउने हो। त्यसैले 네가, 당신이 वा 너는 प्रयोग गर्न आवश्यक छैन।"),
                PronounContentBlock.ExamplePair(
                    korean = "밥 먹었어요?",
                    nepali = "खाना खानुभयो? (तपाईंले खाना खानुभयो?)"
                ),
                PronounContentBlock.ExamplePair(
                    korean = "너 밥 먹었어?",
                    nepali = "तिमीले खाना खायौ? (नजिकका साथी वा सानासँग जोड दिन मात्र)"
                ),
                PronounContentBlock.HighlightNote(
                    title = "विनम्र कुराकानीमा ध्यान दिनुहोस्",
                    text = "너 अनौपचारिक सर्वनाम हो, अनि विनम्र कुराकानीमा 당신 प्रयोग गर्नु पनि सबैभन्दा राम्रो विकल्प होइन। धेरै अवस्थामा सर्वनाम नै नदिई प्रश्न गर्नु स्वाभाविक हुन्छ।"
                )
            )
        ),
        PronounLessonChapter(
            number = 6,
            titleNe = "६. एउटै वाक्यमा 'म' र 'तिमी' दुवै हटाउन सकिन्छ!",
            subtitleNe = "वास्तविक संवादमा 너 र 나 दुवै लोप",
            blocks = listOf(
                PronounContentBlock.Paragraph("मानौँ, दुई जना साथीहरू एकअर्कासँग कुरा गर्दैछन्:"),
                PronounContentBlock.DialogueTurn("A (स्वाभाविक)", "뭐 해?", "के गर्दै छौ? (पूरा अर्थ: 너 뭐 해?)"),
                PronounContentBlock.DialogueTurn("B (स्वाभाविक)", "밥 먹어.", "खाना खाँदै छु। (पूरा अर्थ: 나 밥 먹어.)"),
                PronounContentBlock.Paragraph("वास्तविक कुराकानीमा '뭐 해? / 밥 먹어.' भन्नु धेरै स्वाभाविक हुन्छ। किनकि प्रश्न कसलाई सोधिएको हो र कसले जवाफ दिँदैछ भन्ने कुरा स्पष्ट छ — त्यसैले 너 र 나 दुवै प्रयोग गर्नुपर्दैन।"),
                PronounContentBlock.SubHeading("अर्को उदाहरण:"),
                PronounContentBlock.DialogueTurn("A", "어디 가?", "कहाँ जाँदै छौ? (너 어디 가?)"),
                PronounContentBlock.DialogueTurn("B", "집에 가.", "घर जाँदै छु। (나 집에 가.)"),
                PronounContentBlock.Paragraph("सर्वनाम नदिई पनि दुवै वाक्य पूर्ण रूपमा बुझिन्छन्।")
            )
        ),
        PronounLessonChapter(
            number = 7,
            titleNe = "७. कोरियनमा कर्ता (Subject) पनि हटाउन सकिन्छ",
            subtitleNe = "कर्ता हटाउने सीमा र स्पष्ट अर्थको नियम",
            blocks = listOf(
                PronounContentBlock.Paragraph("कर्ता (Subject) भनेको वाक्यमा काम गर्ने व्यक्ति वा वस्तु हो। जस्तै: 'म खाना खान्छु' मा 'म' कर्ता हो; 'राम किताब पढ्छ' मा 'राम' कर्ता हो।"),
                PronounContentBlock.ExamplePair(
                    korean = "저는 학교에 가요.  /  학교에 가요.",
                    nepali = "म स्कूल जान्छु। (दुवै सही छन्)",
                    speakText = "학교에 가요."
                ),
                PronounContentBlock.ExamplePair(
                    korean = "민수는 공부해요.  /  공부해요.",
                    nepali = "मिन्सु पढ्छ। (अघिल्लो कुराकानीमा मिन्सुको कुरा भइरहेको छ भने दोस्रो वाक्य पनि 'मिन्सु पढ्छ' नै हुन्छ।)",
                    speakText = "민수는 공부해요."
                ),
                PronounContentBlock.HighlightNote(
                    title = "सावधानी",
                    text = "सन्दर्भबिना '공부해요.' मात्र सुन्दा कसले पढिरहेको छ भन्ने सधैँ स्पष्ट हुँदैन। त्यसैले कर्ता हटाउन मिल्छ भन्दैमा अर्थ अस्पष्ट हुने ठाउँमा हटाउनु हुँदैन — अर्थ स्पष्ट हुनुपर्छ।"
                )
            )
        ),
        PronounLessonChapter(
            number = 8,
            titleNe = "८. प्रश्न सोध्दा पनि सर्वनाम हटाइन्छ",
            subtitleNe = "तिमी/तपाईं बिनाका दैनिक प्रश्नहरू",
            blocks = listOf(
                PronounContentBlock.Paragraph("नेपालीमा 'तिमी कहाँ बस्छौ? तिमी के खान्छौ?' भनिन्छ। कोरियनमा भने प्रश्न सुन्ने व्यक्तिले आफूलाई सोधिएको बुझ्ने भएकाले 'तपाईं' राखिँदैन:"),
                PronounContentBlock.ExamplePair("어디 살아요?", "कहाँ बस्नुहुन्छ?"),
                PronounContentBlock.ExamplePair("뭐 먹어요?", "के खानुहुन्छ?"),
                PronounContentBlock.ExamplePair("어디에서 공부해요?", "कहाँ पढ्नुहुन्छ?"),
                PronounContentBlock.ExamplePair("언제 와요?", "कहिले आउनुहुन्छ?"),
                PronounContentBlock.ExamplePair("뭐 해요?", "के गर्दै हुनुहुन्छ?"),
                PronounContentBlock.ExamplePair("이름이 뭐예요?", "नाम के हो?"),
                PronounContentBlock.ExamplePair("몇 살이에요?", "उमेर कति भयो?"),
                PronounContentBlock.ExamplePair("직업이 뭐예요?", "पेशा के हो?"),
                PronounContentBlock.ExamplePair("한국어를 공부해요?", "कोरियन भाषा पढ्नुहुन्छ?"),
                PronounContentBlock.ExamplePair("한국에 가고 싶어요?", "कोरिया जान चाहनुहुन्छ?")
            )
        ),
        PronounLessonChapter(
            number = 9,
            titleNe = "९. जवाफ दिँदा पनि सर्वनाम हटाउन सकिन्छ",
            subtitleNe = "८ वटा स्वाभाविक प्रश्नोत्तर जोडीहरू",
            blocks = listOf(
                PronounContentBlock.Paragraph("यी उदाहरणहरूमा प्रश्न र जवाफ दुवैमा कर्ता वा सर्वनाम दोहोर्याइएको छैन, तर सम्बन्धबाट अर्थ स्पष्ट हुन्छ:"),
                PronounContentBlock.DialogueTurn("Q १", "어디 가요?", "कहाँ जाँदै हुनुहुन्छ?"),
                PronounContentBlock.DialogueTurn("A १", "학교에 가요.", "स्कूल जाँदै छु।"),
                PronounContentBlock.DialogueTurn("Q २", "뭐 먹어요?", "के खानुहुन्छ?"),
                PronounContentBlock.DialogueTurn("A २", "김밥 먹어요.", "किम्बाप खान्छु।"),
                PronounContentBlock.DialogueTurn("Q ३", "한국어 공부해요?", "कोरियन भाषा पढ्नुहुन्छ?"),
                PronounContentBlock.DialogueTurn("A ३", "네, 공부해요.", "हो, पढ्छु।"),
                PronounContentBlock.DialogueTurn("Q ४", "언제 와요?", "कहिले आउनुहुन्छ?"),
                PronounContentBlock.DialogueTurn("A ४", "내일 와요.", "भोलि आउँछु।"),
                PronounContentBlock.DialogueTurn("Q ५", "어디 살아요?", "कहाँ बस्नुहुन्छ?"),
                PronounContentBlock.DialogueTurn("A ५", "네팔에 살아요.", "नेपालमा बस्छु।"),
                PronounContentBlock.DialogueTurn("Q ६", "커피 마셔요?", "कफी पिउनुहुन्छ?"),
                PronounContentBlock.DialogueTurn("A ६", "네, 마셔요.", "हो, पिउँछु।"),
                PronounContentBlock.DialogueTurn("Q ७", "지금 자요?", "अहिले सुत्नुहुन्छ?"),
                PronounContentBlock.DialogueTurn("A ७", "아니요, 안 자요.", "होइन, सुत्दिनँ।"),
                PronounContentBlock.DialogueTurn("Q ८", "학교에 있어요?", "स्कूलमा हुनुहुन्छ?"),
                PronounContentBlock.DialogueTurn("A ८", "네, 있어요.", "हो, छु।")
            )
        ),
        PronounLessonChapter(
            number = 10,
            titleNe = "१०. अघिल्लो कुराकानीबाट व्यक्ति को हो बुझिन्छ",
            subtitleNe = "सन्दर्भ (Context) र एकपटक नाम राखे पुग्ने नियम",
            blocks = listOf(
                PronounContentBlock.Paragraph("सन्दर्भ (Context) भनेको अहिलेको कुराकानी, अघिल्लो कुराकानी, व्यक्ति र परिस्थिति हेरेर कुनै कुराको अर्थ बुझ्नु हो। कोरियनमा यो अत्यन्तै महत्त्वपूर्ण छ।"),
                PronounContentBlock.DialogueTurn("A", "민수 씨는 어디에 있어요?", "मिन्सु कहाँ हुनुहुन्छ?"),
                PronounContentBlock.DialogueTurn("B", "집에 있어요.", "घरमा हुनुहुन्छ।"),
                PronounContentBlock.DialogueTurn("A", "뭐 해요?", "के गर्दै हुनुहुन्छ?"),
                PronounContentBlock.DialogueTurn("B", "공부해요.", "पढ्दै हुनुहुन्छ।"),
                PronounContentBlock.HighlightNote(
                    title = "सन्दर्भले कर्ता जोगाउँछ",
                    text = "दोस्रो र तेस्रो वाक्यमा कसको कुरा भइरहेको छ? मिन्सुको। पहिले नै मिन्सुको कुरा सुरु भइसकेकाले '민수 씨는 공부해요.' को सट्टा सिधै '공부해요.' भन्दा पनि सुन्नेले मिन्सु नै बुझ्छ।"
                )
            )
        ),
        PronounLessonChapter(
            number = 11,
            titleNe = "११. एउटै व्यक्तिको बारेमा लामो कुराकानी गर्दा",
            subtitleNe = "सुजिनको बारेमा नाम नदोहोर्याई संवाद",
            blocks = listOf(
                PronounContentBlock.Paragraph("पहिलो प्रश्नमा '수진 씨는' आएपछि त्यसपछिका सबै वाक्यमा नाम दोहोर्याउनु पर्दैन:"),
                PronounContentBlock.DialogueTurn("A", "수진 씨는 어디에 가요?", "सुजिन कहाँ जाँदै हुनुहुन्छ?"),
                PronounContentBlock.DialogueTurn("B", "학교에 가요.", "स्कूल जाँदै हुनुहुन्छ।"),
                PronounContentBlock.DialogueTurn("A", "오늘도 공부해요?", "आज पनि पढ्नुहुन्छ?"),
                PronounContentBlock.DialogueTurn("B", "네, 공부해요.", "हो, पढ्छु।"),
                PronounContentBlock.DialogueTurn("A", "몇 시에 집에 와요?", "कति बजे घर आउनुहुन्छ?"),
                PronounContentBlock.DialogueTurn("B", "오후 다섯 시에 와요.", "दिउँसो पाँच बजे आउँछु।"),
                PronounContentBlock.DialogueTurn("A", "저녁에 뭐 해요?", "बेलुका के गर्नुहुन्छ?"),
                PronounContentBlock.DialogueTurn("B", "운동해요.", "व्यायाम गर्छु।")
            )
        ),
        PronounLessonChapter(
            number = 12,
            titleNe = "१२. तर कहिलेकाहीँ सर्वनाम प्रयोग गर्नैपर्छ",
            subtitleNe = "व्यक्ति बदलिँदा वा दुई जनाको कुरा छुट्याउँदा",
            blocks = listOf(
                PronounContentBlock.Paragraph("सर्वनाम हटाउन सकिन्छ भन्दैमा कहिल्यै प्रयोग हुँदैन भन्ने होइन। कसको बारेमा कुरा हुँदैछ स्पष्ट नभएमा नाम वा सर्वनाम राख्नुपर्छ।"),
                PronounContentBlock.DialogueTurn("A", "민수 씨는 집에 있어요.", "मिन्सु घरमा हुनुहुन्छ।"),
                PronounContentBlock.DialogueTurn("B", "영희 씨는요?", "योङ्ही नि? (व्यक्ति परिवर्तन भएकाले नाम राखियो)"),
                PronounContentBlock.DialogueTurn("A", "집에 있어요.", "घरमा हुनुहुन्छ।"),
                PronounContentBlock.SubHeading("दुई वा धेरै व्यक्ति छुट्याउँदा:"),
                PronounContentBlock.ExamplePair("민수 씨는 학교에 가요.", "मिन्सु स्कूल जानुहुन्छ।"),
                PronounContentBlock.ExamplePair("영희 씨는 집에 있어요.", "योङ्ही घरमा हुनुहुन्छ।"),
                PronounContentBlock.ExamplePair("여러분은요?", "तपाईंहरू नि?")
            )
        ),
        PronounLessonChapter(
            number = 13,
            titleNe = "१३. कसैलाई जोड दिएर भन्नुपर्दा सर्वनाम प्रयोग हुन्छ",
            subtitleNe = "-는 प्रत्यय र तुलना (Emphasis)",
            blocks = listOf(
                PronounContentBlock.Paragraph("कुनै व्यक्तिलाई विशेष जोड दिन वा दुई व्यक्तिको तुलना गर्न सर्वनाम प्रयोग गरिन्छ।"),
                PronounContentBlock.ExamplePair("저는 가요.", "मचाहिँ जान्छु।"),
                PronounContentBlock.ExamplePair("나는 먹었어.", "मैले चाहिँ खाएँ।"),
                PronounContentBlock.ExamplePair("너는 왜 안 가?", "तिमीचाहिँ किन जाँदैनौ?"),
                PronounContentBlock.Paragraph("यहाँ 는 ले विषयलाई जोड दिएर प्रस्तुत गर्छ।"),
                PronounContentBlock.ExamplePair(
                    korean = "저는 한국어를 공부해요. 동생은 영어를 공부해요.",
                    nepali = "म कोरियन भाषा पढ्छु। भाइ/बहिनी अंग्रेजी पढ्छ। (दुई व्यक्तिको तुलना)"
                )
            )
        ),
        PronounLessonChapter(
            number = 14,
            titleNe = "१४. 'I' का लागि 나 र 저 किन फरक छन्?",
            subtitleNe = "अनौपचारिक 나/내가 बनाम विनम्र 저/제가",
            blocks = listOf(
                PronounContentBlock.Paragraph("कोरियनमा 'म' भन्नका लागि मुख्य रूपमा दुई शब्द छन्:\n• 나 = म (अनौपचारिक — साथी वा सानासँग)\n• 저 = म (विनम्र — सम्मानजनक कुराकानीमा)"),
                PronounContentBlock.ExamplePair("나는 학생이야.  /  저는 학생이에요.", "म विद्यार्थी हुँ।", speakText = "저는 학생이에요."),
                PronounContentBlock.ExamplePair("나는 밥 먹어.  /  저는 밥 먹어요.", "म खाना खान्छु।", speakText = "저는 밥 먹어요."),
                PronounContentBlock.SubHeading("कर्ता प्रत्यय 가 लाग्दा रूप बदलिन्छ:"),
                PronounContentBlock.Paragraph("• 나 + 가 = 내가\n• 저 + 가 = 제가"),
                PronounContentBlock.ExamplePair("내가 했어.  /  제가 했어요.", "मैले गरेको हुँ।", speakText = "제가 했어요."),
                PronounContentBlock.ExamplePair("제가 공부해요.", "मैले पढ्छु। (कसले पढ्छ स्पष्ट पार्नुपर्दा)")
            )
        ),
        PronounLessonChapter(
            number = 15,
            titleNe = "१५. 'You' का लागि 너 र 당신 किन फरक छन्?",
            subtitleNe = "너, विनम्र शून्यता, र पद/सम्बोधन शब्द",
            blocks = listOf(
                PronounContentBlock.Paragraph("• 너 = तिमी (मिल्ने साथी, परिवार वा आफूभन्दा सानासँग)\n• 당신 = तपाईं (प्रयोगमा विशेष सावधानी आवश्यक — अंग्रेजीको You जस्तो जताततै नराख्नू)"),
                PronounContentBlock.ExamplePair("너 뭐 해?  /  뭐 해요?", "तिमी के गर्दै छौ? / के गर्दै हुनुहुन्छ?", speakText = "뭐 해요?"),
                PronounContentBlock.ExamplePair("너 어디 가?  /  어디 가요?", "तिमी कहाँ जाँदै छौ? / कहाँ जाँदै हुनुहुन्छ?", speakText = "어디 가요?"),
                PronounContentBlock.ExamplePair("너 밥 먹었어?  /  밥 먹었어요?", "तिमीले खाना खायौ? / खाना खानुभयो?", speakText = "밥 먹었어요?"),
                PronounContentBlock.HighlightNote(
                    title = "सम्बोधन (पद वा सम्बन्ध)",
                    text = "कोरियनमा 'तपाईं' को सट्टा प्रायः नाम, पद वा सम्बन्ध बोलिन्छ:\n• 선생님 = शिक्षकज्यू\n• 사장님 = हाकिमज्यू / मालिकज्यू\n• 어머니 = आमाज्यू\n• 아버지 = बुबाज्यू"
                )
            )
        ),
        PronounLessonChapter(
            number = 16,
            titleNe = "१६. अंग्रेजी र कोरियनबीचको फरक",
            subtitleNe = "I/You/He बिना पनि पूर्ण वाक्य",
            blocks = listOf(
                PronounContentBlock.Paragraph("अंग्रेजीमा प्रत्येक वाक्यमा Subject चाहिन्छ (I eat rice, You eat rice, He eats rice...)। तर कोरियनमा एउटै वाक्य परिस्थितिअनुसार सबै अर्थ दिन सक्छ:"),
                PronounContentBlock.ExamplePair("밥 먹어요.", "सन्दर्भअनुसार: म खाना खान्छु / तपाईं खानुहुन्छ / ऊ खान्छ / हामी खान्छौँ।"),
                PronounContentBlock.ExamplePair("어디 가요?", "Where are you going? — कहाँ जाँदै हुनुहुन्छ?"),
                PronounContentBlock.ExamplePair("뭐 해요?", "What are you doing? — के गर्दै हुनुहुन्छ?"),
                PronounContentBlock.ExamplePair("밥 먹었어요?", "Did you eat? — खाना खानुभयो?"),
                PronounContentBlock.ExamplePair("몰라요.", "I don't know. — मलाई थाहा छैन।"),
                PronounContentBlock.ExamplePair("이해해요.", "I understand. — मैले बुझें।"),
                PronounContentBlock.ExamplePair("좋아해요.", "I like it. — मलाई मन पर्छ।")
            )
        ),
        PronounLessonChapter(
            number = 17,
            titleNe = "१७. एउटै कोरियन वाक्यका धेरै सम्भावित अर्थ",
            subtitleNe = "सन्दर्भले कसरी अर्थ निर्धारण गर्छ?",
            blocks = listOf(
                PronounContentBlock.Paragraph("सन्दर्भअनुसार एउटै छोटो क्रियाले म, तपाईं, ऊ वा उनी अर्थ दिन सक्छ:"),
                PronounContentBlock.ExamplePair("가요.", "म जान्छु / तपाईं जानुहुन्छ / ऊ जान्छ / उनी जान्छिन्"),
                PronounContentBlock.ExamplePair("먹어요.", "म खान्छु / तपाईं खानुहुन्छ / ऊ खान्छ / उनी खान्छिन्"),
                PronounContentBlock.ExamplePair("공부해요.", "म पढ्छु / तपाईं पढ्नुहुन्छ / ऊ पढ्छ / उनी पढ्छिन्"),
                PronounContentBlock.ExamplePair("좋아해요.", "म मन पराउँछु / तपाईं मन पराउनुहुन्छ / ऊ मन पराउँछ"),
                PronounContentBlock.ExamplePair("몰라요.", "मलाई थाहा छैन / तपाईंलाई थाहा छैन / उसलाई थाहा छैन"),
                PronounContentBlock.Paragraph("यसैले कोरियन सिक्दा शब्दको अर्थ मात्र होइन, वाक्य कुन परिस्थितिमा प्रयोग भएको छ भन्ने पनि बुझ्नुपर्छ।")
            )
        ),
        PronounLessonChapter(
            number = 18,
            titleNe = "१८. अंग्रेजी र कोरियनको अर्को ठूलो फरक",
            subtitleNe = "विशेषण र नाम वाक्यमा पनि कर्ता लोप",
            blocks = listOf(
                PronounContentBlock.Paragraph("अंग्रेजीमा 'I am happy / He is a student' मा Subject अनिवार्य हुन्छ। तर कोरियनमा:"),
                PronounContentBlock.ExamplePair("행복해요.", "खुसी छु। (저는 नलेखे पनि सन्दर्भबाट बुझिन्छ)"),
                PronounContentBlock.ExamplePair("학생이에요.", "विद्यार्थी हुँ।"),
                PronounContentBlock.ExamplePair("예뻐요.", "राम्री छिन् / सुन्दर छ।"),
                PronounContentBlock.SubHeading("संवादमा:"),
                PronounContentBlock.DialogueTurn("A", "오늘 기분이 어때요?", "आज कस्तो महसुस भइरहेको छ?"),
                PronounContentBlock.DialogueTurn("B", "행복해요.", "खुसी छु।"),
                PronounContentBlock.DialogueTurn("A", "수진 씨는 학생이에요?", "सुजिन विद्यार्थी हुनुहुन्छ?"),
                PronounContentBlock.DialogueTurn("B", "네, 학생이에요.", "हो, विद्यार्थी हुँ।")
            )
        ),
        PronounLessonChapter(
            number = 19,
            titleNe = "१९. कोरियनमा वस्तु (Object) पनि हटाइन्छ",
            subtitleNe = "पहिले चर्चा भइसकेको किताब र कफी नदोहोर्याउने",
            blocks = listOf(
                PronounContentBlock.Paragraph("वस्तु (Object) भनेको कामको प्रभाव पर्ने चीज हो। यदि वस्तुको कुरा पहिले नै भइसकेको छ भने त्यसलाई पनि हटाइन्छ:"),
                PronounContentBlock.DialogueTurn("A", "이 책 읽었어요?", "यो किताब पढ्नुभयो?"),
                PronounContentBlock.DialogueTurn("B", "네, 읽었어요.", "हो, पढेँ। ('책을' दोहोर्याइएको छैन)"),
                PronounContentBlock.DialogueTurn("A", "커피 마셔요?", "कफी पिउनुहुन्छ?"),
                PronounContentBlock.DialogueTurn("B", "네, 마셔요.", "हो, पिउँछु। ('커피를' दोहोर्याइएको छैन)"),
                PronounContentBlock.Paragraph("तर कर्ता वा वस्तु हटाउँदा पनि वाक्यको अर्थ स्पष्ट बुझिनुपर्छ।")
            )
        ),
        PronounLessonChapter(
            number = 20,
            titleNe = "२०. कोरियनमा नाम बारम्बार नदोहोर्याउने बानी",
            subtitleNe = "पहिलो वाक्यमा मिन्सु, त्यसपछि सर्वनाम-मुक्त प्रवाह",
            blocks = listOf(
                PronounContentBlock.Paragraph("नेपाली वा अंग्रेजीमा 'राम स्कूल गयो, रामले खाना खायो...' भन्न सकिए पनि कोरियनमा नाम एकचोटि राखे पुग्छ:"),
                PronounContentBlock.ExamplePair("민수 씨는 학교에 갔어요.", "मिन्सु स्कूल जानुभयो।"),
                PronounContentBlock.ExamplePair("밥을 먹었어요.", "खाना खानुभयो।"),
                PronounContentBlock.ExamplePair("책을 읽었어요.", "किताब पढ्नुभयो।"),
                PronounContentBlock.ExamplePair("집에 갔어요.", "घर जानुभयो।"),
                PronounContentBlock.Paragraph("यहाँ चारवटै वाक्य मिन्सुबारे छन्, तर नाम पहिलो वाक्यमा मात्रै प्रयोग गरिएको छ।")
            )
        ),
        PronounLessonChapter(
            number = 21,
            titleNe = "२१. दैनिक जीवनका ३० उदाहरण",
            subtitleNe = "सर्वनाम बिनाका ३० अति प्रयोग हुने वाक्यहरू",
            blocks = daily30Examples.mapIndexed { idx, (ko, ne) ->
                PronounContentBlock.ExamplePair(korean = ko, nepali = ne, label = "${toNepaliDigits(idx + 1)}")
            } + listOf(
                PronounContentBlock.HighlightNote(
                    title = "मुख्य कुरा",
                    text = "यी ३० वाक्यहरूको नेपाली अनुवादमा 'म' वा 'तपाईं' भए पनि कोरियन वाक्यमा 저 वा 나 प्रयोग गरिएको छैन। यही नै स्वाभाविक कोरियन बोलीचाली हो।"
                )
            )
        ),
        PronounLessonChapter(
            number = 22,
            titleNe = "२२. विद्यार्थीहरूले याद गर्नुपर्ने १० मुख्य नियम",
            subtitleNe = "सबै नियमहरूको छोटो सारांश",
            blocks = listOf(
                PronounContentBlock.Paragraph(
                    "१. कोरियनमा प्रत्येक वाक्यमा सर्वनाम राख्नुपर्दैन।\n\n" +
                        "२. कसको बारेमा कुरा भइरहेको छ स्पष्ट छ भने कर्ता (Subject) हटाउन सकिन्छ।\n\n" +
                        "३. प्रश्न सोध्दा 'तिमी' वा 'तपाईं' भन्न आवश्यक हुँदैन।\n\n" +
                        "४. जवाफ दिँदा 'म' भन्न आवश्यक हुँदैन।\n\n" +
                        "५. अघिल्लो वाक्यमा व्यक्तिको नाम आइसकेको छ भने दोहोर्याउन पर्दैन।\n\n" +
                        "६. वस्तु (Object) पनि पहिले स्पष्ट छ भने हटाउन सकिन्छ।\n\n" +
                        "७. कसैलाई जोड दिनुपरेमा सर्वनाम प्रयोग गर्न सकिन्छ।\n\n" +
                        "८. दुई वा बढी व्यक्तिहरूको कुरा हुँदा स्पष्ट पार्न नाम प्रयोग गरिन्छ।\n\n" +
                        "९. सर्वनाम हटाउँदा अर्थ अस्पष्ट भएमा नाम वा सर्वनाम राख्नुपर्छ।\n\n" +
                        "१०. कोरियनमा Context (सन्दर्भ) बुझ्नु अत्यन्तै महत्त्वपूर्ण छ।"
                )
            )
        ),
        PronounLessonChapter(
            number = 23,
            titleNe = "२३. विद्यार्थीहरूले गर्ने सामान्य गल्तीहरू",
            subtitleNe = "४ वटा मुख्य गल्ती र सुधार गर्ने उपाय",
            blocks = listOf(
                PronounContentBlock.HighlightNote(
                    title = "गल्ती १: हरेक वाक्यमा 저는 राख्नु",
                    text = "저는 밥을 먹어요. 저는 학교에 가요. 저는 공부해요. भनेर हरेकचोटि 저는 नदोहोर्याउनुहोस्। बरु 밥을 먹어요. 학교에 가요. 공부해요. भन्नु स्वाभाविक हुन्छ।"
                ),
                PronounContentBlock.HighlightNote(
                    title = "गल्ती २: हरेक प्रश्नमा 당신 राख्नु",
                    text = "당신은 어디 가요? / 당신은 뭐 해요? विनम्र कुराकानीमा अस्वाभाविक सुनिन्छ। सिधै 어디 가요? / 뭐 해요? सोध्नुहोस्।"
                ),
                PronounContentBlock.HighlightNote(
                    title = "गल्ती ३: अर्थ अस्पष्ट हुँदा पनि सर्वनाम हटाउनु",
                    text = "यदि दुई व्यक्तिको कुरा भइरहेको छ र कसको कुरा हो स्पष्ट छैन भने नाम वा सर्वनाम राख्नैपर्छ।"
                ),
                PronounContentBlock.HighlightNote(
                    title = "गल्ती ४: कोरियनमा सर्वनाम नै हुँदैन भन्ने सोच्नु",
                    text = "कोरियनमा सर्वनामहरू छन् (저, 나, 너, 우리...), तर तिनलाई प्रयोग गर्ने तरिका अंग्रेजीभन्दा फरक छ।"
                )
            )
        ),
        PronounLessonChapter(
            number = 24,
            titleNe = "२४. विद्यार्थीहरूका लागि अभ्यास (Practice)",
            subtitleNe = "पहिचान, अनुवाद र खाली ठाउँ भर्ने उत्तरसहित",
            blocks = listOf(
                PronounContentBlock.SubHeading("A. कुन वाक्यमा सर्वनाम हटाइएको छ?"),
                PronounContentBlock.ExamplePair("१. 저는 학생이에요.  vs  २. 학생이에요.", "उत्तर: वाक्य २ (학생이에요.) मा '저는' हटाइएको छ।", speakText = "학생이에요."),
                PronounContentBlock.ExamplePair("३. 저는 밥을 먹어요.  vs  ४. 밥을 먹어요.", "उत्तर: वाक्य ४ (밥을 먹어요.) मा '저는' हटाइएको छ।", speakText = "밥을 먹어요."),
                PronounContentBlock.ExamplePair("५. 너 어디 가?  vs  ६. 어디 가?", "उत्तर: वाक्य ६ (어디 가?) मा '너' हटाइएको छ।", speakText = "어디 가?"),
                PronounContentBlock.SubHeading("B. नेपालीबाट स्वाभाविक कोरियन अनुवाद (सर्वनाम बिना):"),
                PronounContentBlock.ExamplePair("어디 가요?", "१. कहाँ जाँदै हुनुहुन्छ?"),
                PronounContentBlock.ExamplePair("뭐 해요?", "२. के गर्दै हुनुहुन्छ?"),
                PronounContentBlock.ExamplePair("밥 먹었어요?", "३. खाना खानुभयो?"),
                PronounContentBlock.ExamplePair("학교에 가요.", "४. स्कूल जाँदै छु।"),
                PronounContentBlock.ExamplePair("한국어를 공부해요.", "५. कोरियन भाषा पढ्छु।"),
                PronounContentBlock.ExamplePair("집에 있어요.", "६. घरमा छु।"),
                PronounContentBlock.ExamplePair("내일 와요.", "७. भोलि आउँछु।"),
                PronounContentBlock.ExamplePair("커피 마셔요.", "८. कफी पिउँछु।"),
                PronounContentBlock.ExamplePair("영화를 봐요.", "९. फिल्म हेर्छु।"),
                PronounContentBlock.ExamplePair("책을 읽어요.", "१०. किताब पढ्छु।"),
                PronounContentBlock.SubHeading("C. खाली ठाउँ भर्नुहोस् (उत्तरसहित):"),
                PronounContentBlock.DialogueTurn("१", "A: 어디 가요?  →  B: 학교에 가요.", "उत्तर: 가요"),
                PronounContentBlock.DialogueTurn("२", "A: 뭐 해요?  →  B: 공부해요.", "उत्तर: 해요"),
                PronounContentBlock.DialogueTurn("३", "A: 밥 먹었어요?  →  B: 네, 먹었어요.", "उत्तर: 먹었어요"),
                PronounContentBlock.DialogueTurn("४", "A: 커피 마셔요?  →  B: 네, 마셔요.", "उत्तर: 마셔요"),
                PronounContentBlock.DialogueTurn("५", "A: 언제 와요?  →  B: 내일 와요.", "उत्तर: 와요")
            )
        ),
        PronounLessonChapter(
            number = 25,
            titleNe = "२५. अन्तिम निष्कर्ष (Conclusion)",
            subtitleNe = "शब्द मात्र होइन, सन्दर्भ बुझ्ने बानी",
            blocks = listOf(
                PronounContentBlock.Paragraph("कोरियन भाषामा सर्वनाम (Pronouns) र कर्ता (Subject) बारम्बार प्रयोग गर्न आवश्यक हुँदैन। किनकि बोल्ने व्यक्ति र सुन्ने व्यक्तिले कुराकानीको सन्दर्भबाट धेरै कुरा बुझ्न सक्छन्।"),
                PronounContentBlock.ExamplePair("어디 가요?  →  학교에 가요.", "कहाँ जाँदै हुनुहुन्छ? → स्कूल जाँदै छु। (तपाईं वा म नलेखी नै स्पष्ट छ)", speakText = "어디 가요? 학교에 가요."),
                PronounContentBlock.HighlightNote(
                    title = "सफल सिकाइको सूत्र",
                    text = "कोरियन सिक्दा अंग्रेजी वा नेपालीको प्रत्येक शब्दलाई जस्ताको तस्तै अनुवाद नगर्नुहोस्। पहिले परिस्थिति (Context) बुझ्नुहोस्। यही बानी बसाल्नुभयो भने अनावश्यक रूपमा 저는, 나는, 너는, 당신은 दोहोर्याउने गल्ती हट्दै जान्छ।"
                )
            )
        )
    )

    private fun toNepaliDigits(n: Int): String = n.toString().map { ch ->
        when (ch) {
            '0' -> '०'
            '1' -> '१'
            '2' -> '२'
            '3' -> '३'
            '4' -> '४'
            '5' -> '५'
            '6' -> '६'
            '7' -> '७'
            '8' -> '८'
            '9' -> '९'
            else -> ch
        }
    }.joinToString("")
}
