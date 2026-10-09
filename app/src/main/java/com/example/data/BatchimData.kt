package com.example.data

import com.example.model.BatchimConsonantGroup
import com.example.model.BatchimRule
import com.example.model.BatchimWord

object BatchimData {

    val rules: List<BatchimRule> = listOf(
        BatchimRule(
            id = "rule_1",
            ruleNumber = 1,
            title = "शब्दको सुरुमा ㄱ, ㄷ, ㅈ, ㅂ आउँदा उच्चारण",
            summary = "ㄱ → ख जस्तो, ㄷ → थ जस्तो, ㅂ → फ जस्तो, ㅈ → छ जस्तो",
            fullExplanation = "कोरियाली भाषामा ㄱ, ㄷ, ㅈ, ㅂ यी चारवटा व्यञ्जन शब्दको सुरुमा आउँदा तिनको उच्चारण नेपालीमा क्रमशः ख, थ, फ, छ सँग मिल्दोजुल्दो हुन्छ।\n\n• ㄱ → ख जस्तो\n• ㄷ → थ जस्तो\n• ㅂ → फ जस्तो\n• ㅈ → छ जस्तो",
            notes = "ध्यान दिनुहोस्: यो नियम विशेष गरी शब्दको सुरुमा यी व्यञ्जन आउँदा लागू हुन्छ। कोरियालीका यी ध्वनिहरू नेपालीका ध्वनिसँग पूर्ण रूपमा समान हुँदैनन्। त्यसैले माथिका उदाहरणहरू उच्चारण बुझ्नका लागि नजिकका तुलना मात्र हुन्।\n\nशब्दको बीचमा वा अन्य ध्वनिको छेउमा आउँदा यी अक्षरहरूको उच्चारण फरक सुनिन सक्छ। साथै, कोरियालीमा ㄱ, ㄷ, ㅈ, ㅂ का कडा उच्चारण भएका रूपहरू क्रमशः ㅋ, ㅌ, ㅊ, ㅍ हुन्। यी जोडीहरूबीचको मुख्य भिन्नता उच्चारण गर्दा निस्कने हावाको मात्रा हो।",
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "ㄱ",
                    nepaliSound = "ख जस्तो",
                    words = listOf(
                        BatchimWord("가구", "furniture", "फर्निचर"),
                        BatchimWord("가게", "store / shop", "पसल"),
                        BatchimWord("가수", "singer", "गायक"),
                        BatchimWord("가위", "scissors", "कैंची"),
                        BatchimWord("가지", "eggplant / kind", "भान्टा / प्रकार"),
                        BatchimWord("가요", "song / popular music", "गीत / लोकप्रिय संगीत"),
                        BatchimWord("거기", "there", "त्यहाँ"),
                        BatchimWord("거리", "street / distance", "सडक / दूरी"),
                        BatchimWord("겨우", "barely", "बल्लतल्ल"),
                        BatchimWord("고기", "meat", "मासु"),
                        BatchimWord("고구마", "sweet potato", "सखरखण्ड"),
                        BatchimWord("고래", "whale", "ह्वेल"),
                        BatchimWord("고리", "ring / loop", "घेरा / फन्दा"),
                        BatchimWord("고모", "paternal aunt", "फुपू"),
                        BatchimWord("고무", "rubber", "रबर"),
                        BatchimWord("고추", "chili pepper", "खुर्सानी"),
                        BatchimWord("과자", "snack", "खाजा"),
                        BatchimWord("구두", "dress shoes", "जुत्ता"),
                        BatchimWord("구름", "cloud", "बादल"),
                        BatchimWord("구이", "grilled food", "सेकुवा / ग्रिल गरिएको खाना"),
                        BatchimWord("구조", "structure / rescue", "संरचना / उद्धार"),
                        BatchimWord("귀", "ear", "कान"),
                        BatchimWord("귀가", "returning home", "घर फर्किने काम"),
                        BatchimWord("귀여워", "cute", "प्यारो"),
                        BatchimWord("그네", "swing", "पिङ"),
                        BatchimWord("그리다", "to draw", "चित्र कोर्नु"),
                        BatchimWord("기계", "machine", "मेसिन"),
                        BatchimWord("기구", "equipment / apparatus", "उपकरण"),
                        BatchimWord("기다리다", "to wait", "पर्खनु"),
                        BatchimWord("기러기", "wild goose", "जङ्गली हाँस"),
                        BatchimWord("기부", "donation", "दान"),
                        BatchimWord("기분", "mood / feeling", "मनस्थिति"),
                        BatchimWord("기차", "train", "रेल"),
                        BatchimWord("기초", "foundation / basics", "आधार"),
                        BatchimWord("기회", "opportunity", "अवसर"),
                        BatchimWord("기호", "symbol / preference", "प्रतीक / रुचि")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㄷ",
                    nepaliSound = "थ जस्तो",
                    words = listOf(
                        BatchimWord("다리", "leg / bridge", "खुट्टा / पुल"),
                        BatchimWord("다리미", "iron", "इस्त्री"),
                        BatchimWord("다시", "again", "फेरि"),
                        BatchimWord("다이어트", "diet", "डाइट"),
                        BatchimWord("다이아", "diamond", "हिरा"),
                        BatchimWord("대기", "waiting / atmosphere", "प्रतीक्षा / वायुमण्डल"),
                        BatchimWord("대리", "deputy / substitute", "प्रतिनिधि / विकल्प"),
                        BatchimWord("대화", "conversation / dialogue", "कुराकानी"),
                        BatchimWord("더위", "heat / hot weather", "गर्मी"),
                        BatchimWord("도서관", "library", "पुस्तकालय"),
                        BatchimWord("도시", "city", "शहर"),
                        BatchimWord("도착", "arrival", "आगमन"),
                        BatchimWord("돈", "money", "पैसा"),
                        BatchimWord("동생", "younger sibling", "भाइ / बहिनी"),
                        BatchimWord("두부", "tofu", "तोफु"),
                        BatchimWord("드라이버", "screwdriver", "पेचकस"),
                        BatchimWord("등산", "hiking / climbing", "पदयात्रा / हिमाल चढ्नु"),
                        BatchimWord("달력", "calendar", "क्यालेन्डर"),
                        BatchimWord("담배", "cigarette", "चुरोट"),
                        BatchimWord("대답", "answer / reply", "जवाफ"),
                        BatchimWord("도로", "road", "सडक"),
                        BatchimWord("도움", "help / assistance", "मद्दत"),
                        BatchimWord("독서", "reading", "अध्ययन"),
                        BatchimWord("동물", "animal", "जनावर"),
                        BatchimWord("돼지고기", "pork", "सुँगुरको मासु"),
                        BatchimWord("드라마", "drama", "नाटक"),
                        BatchimWord("듣다", "to listen", "सुन्नु"),
                        BatchimWord("다녀오다", "to go and come back", "गएर आउनु"),
                        BatchimWord("달리기", "running", "दौड"),
                        BatchimWord("당근", "carrot", "गाजर")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅂ",
                    nepaliSound = "फ जस्तो",
                    words = listOf(
                        BatchimWord("바구니", "basket", "टोकरी"),
                        BatchimWord("바람", "wind", "हावा"),
                        BatchimWord("바지", "pants / trousers", "पाइन्ट"),
                        BatchimWord("박수", "applause", "ताली"),
                        BatchimWord("반찬", "side dishes", "परिकार / तरकारी"),
                        BatchimWord("발", "foot", "खुट्टा"),
                        BatchimWord("밥", "rice / meal", "भात / खाना"),
                        BatchimWord("방", "room", "कोठा"),
                        BatchimWord("배", "ship / pear / stomach", "जहाज / नासपाती / पेट"),
                        BatchimWord("배우", "actor", "अभिनेता"),
                        BatchimWord("배추", "napa cabbage", "चिनियाँ बन्दा"),
                        BatchimWord("버스", "bus", "बस"),
                        BatchimWord("번역", "translation", "अनुवाद"),
                        BatchimWord("병원", "hospital", "अस्पताल"),
                        BatchimWord("보통", "usually / normal", "सामान्यतया"),
                        BatchimWord("볼펜", "ballpoint pen", "बलपेन"),
                        BatchimWord("봄", "spring", "वसन्त ऋतु"),
                        BatchimWord("부모님", "parents", "आमाबुबा"),
                        BatchimWord("부엌", "kitchen", "भान्छा"),
                        BatchimWord("비", "rain", "पानी / वर्षा"),
                        BatchimWord("비누", "soap", "साबुन"),
                        BatchimWord("비행기", "airplane", "हवाइजहाज"),
                        BatchimWord("불", "fire / light", "आगो / बत्ती"),
                        BatchimWord("불고기", "bulgogi", "पोलेको मासु"),
                        BatchimWord("비밀", "secret", "गोप्य"),
                        BatchimWord("바다", "sea / ocean", "समुद्र"),
                        BatchimWord("바보", "fool", "मूर्ख"),
                        BatchimWord("반지", "ring", "औँठी"),
                        BatchimWord("복도", "hallway / corridor", "गल्ली"),
                        BatchimWord("부탁", "request / favor", "अनुरोध")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅈ",
                    nepaliSound = "छ जस्तो",
                    words = listOf(
                        BatchimWord("자다", "to sleep", "सुत्नु"),
                        BatchimWord("자동차", "car", "गाडी / कार"),
                        BatchimWord("자전거", "bicycle", "साइकल"),
                        BatchimWord("잡지", "magazine", "पत्रिका"),
                        BatchimWord("장갑", "gloves", "पञ्जा"),
                        BatchimWord("장소", "place", "ठाउँ"),
                        BatchimWord("재미", "fun / interest", "रमाइलो"),
                        BatchimWord("저", "I / me (polite)", "म"),
                        BatchimWord("저녁", "evening / dinner", "साँझ / बेलुकाको खाना"),
                        BatchimWord("전화", "telephone", "फोन"),
                        BatchimWord("점심", "lunch", "दिउँसोको खाना"),
                        BatchimWord("지도", "map", "नक्सा"),
                        BatchimWord("지갑", "wallet", "वालेट / पर्स"),
                        BatchimWord("지하철", "subway", "सबवे / मेट्रो रेल"),
                        BatchimWord("질문", "question", "प्रश्न"),
                        BatchimWord("집", "house / home", "घर"),
                        BatchimWord("주말", "weekend", "सप्ताहन्त"),
                        BatchimWord("주소", "address", "ठेगाना"),
                        BatchimWord("주인", "owner", "मालिक"),
                        BatchimWord("줄", "rope / line", "डोरी / लाइन"),
                        BatchimWord("중학교", "middle school", "माध्यमिक विद्यालय"),
                        BatchimWord("지우개", "eraser", "मेट्ने रबर"),
                        BatchimWord("자주", "often", "प्रायः"),
                        BatchimWord("작년", "last year", "गत वर्ष"),
                        BatchimWord("잠깐", "a moment", "एकछिन"),
                        BatchimWord("직업", "occupation / job", "पेशा"),
                        BatchimWord("작다", "to be small", "सानो हुनु"),
                        BatchimWord("좋다", "to be good / like", "राम्रो हुनु / मन पर्नु"),
                        BatchimWord("지금", "now", "अहिले"),
                        BatchimWord("주스", "juice", "जुस")
                    )
                )
            ),
            isReady = true
        ),
        BatchimRule(
            id = "rule_2",
            ruleNumber = 2,
            title = "받침 (Final Consonants) का ७ आधारभूत उच्चारणहरू",
            summary = "ㄱ, ㄴ, ㄷ, ㄹ, ㅁ, ㅂ, ㅇ ध्वनिको नियम",
            fullExplanation = "कोरियाली भाषामा २७ वटा सम्भावित व्यञ्जन भए पनि शब्दको अन्तिममा (받침) आउँदा केवल ७ वटा प्रतिनिधि आवाज (ㄱ, ㄴ, ㄷ, ㄹ, ㅁ, ㅂ, ㅇ) मा मात्र उच्चारण गरिन्छ।",
            notes = "यो नियम आगामी भागमा थपिनेछ।",
            consonantGroups = emptyList(),
            isReady = false
        ),
        BatchimRule(
            id = "rule_3",
            ruleNumber = 3,
            title = "연음 법칙 (Liaison - स्वरसँग जोडिँदा उच्चारण नियम)",
            summary = "받침 पछि स्वर आएमा 받침 माथि सर्ने नियम",
            fullExplanation = "जब 받침 भएको शब्दको पछाडि ㅇ बाट सुरु हुने स्वर आउँछ, तब त्यो 받침 पछाडिको स्वरसँग मिलेर उच्चारण हुन्छ।",
            notes = "यो नियम आगामी भागमा थपिनेछ।",
            consonantGroups = emptyList(),
            isReady = false
        ),
        BatchimRule(
            id = "rule_4",
            ruleNumber = 4,
            title = "비음화 (Nasalization - अनुनासिक उच्चारण नियम)",
            summary = "ㄱ, ㄷ, ㅂ पछि ㅁ, ㄴ आउँदा ㅇ, ㄴ, ㅁ बन्ने नियम",
            fullExplanation = "받침 ㄱ, ㄷ, ㅂ पछाडि अनुनासिक ध्वनि (ㅁ, ㄴ) आएमा क्रमशः ㅇ, ㄴ, ㅁ मा उच्चारण परिवर्तन हुन्छ।",
            notes = "यो नियम आगामी भागमा थपिनेछ।",
            consonantGroups = emptyList(),
            isReady = false
        ),
        BatchimRule(
            id = "rule_5",
            ruleNumber = 5,
            title = "유음화 (Lateralization - तरल ध्वनि नियम)",
            summary = "ㄴ + ㄹ वा ㄹ + ㄴ दुवै ㄹ बन्ने नियम",
            fullExplanation = "ㄴ र ㄹ सँगै आउँदा दुवैलाई 'ㄹ' (ल) जस्तै उच्चारण गरिन्छ।",
            notes = "यो नियम आगामी भागमा थपिनेछ।",
            consonantGroups = emptyList(),
            isReady = false
        ),
        BatchimRule(
            id = "rule_6",
            ruleNumber = 6,
            title = "격음화 (Aspiration - कडा महाप्राण उच्चारण नियम)",
            summary = "ㅎ सँग ㄱ, ㄷ, ㅂ, ㅈ मिल्दा ㅋ, ㅌ, ㅍ, ㅊ बन्ने नियम",
            fullExplanation = "जब ㅎ ध्वनि र अल्पप्राण व्यञ्जन (ㄱ, ㄷ, ㅂ, ㅈ) एकसाथ आउँछन्, ती महाप्राण (ㅋ, ㅌ, ㅍ, ㅊ) मा परिणत हुन्छन्।",
            notes = "यो नियम आगामी भागमा थपिनेछ।",
            consonantGroups = emptyList(),
            isReady = false
        ),
        BatchimRule(
            id = "rule_7",
            ruleNumber = 7,
            title = "경음화 (Tensification - कडा आवाज बन्ने नियम)",
            summary = "ㄱ, ㄷ, ㅂ पछि ㄱ, ㄷ, ㅂ, ㅅ, ㅈ आउँदा ㄲ, ㄸ, ㅃ, ㅆ, ㅉ बन्ने नियम",
            fullExplanation = "받침 ㄱ, ㄷ, ㅂ पछाडि आउने साधारण व्यञ्जनहरू कडा (Tense) ध्वनिमा उच्चारण हुन्छन्।",
            notes = "यो नियम आगामी भागमा थपिनेछ।",
            consonantGroups = emptyList(),
            isReady = false
        ),
        BatchimRule(
            id = "rule_8",
            ruleNumber = 8,
            title = "구개음화 (Palatalization - तालव्य उच्चारण नियम)",
            summary = "ㄷ, ㅌ + 이 → ㅈ, ㅊ बन्ने नियम",
            fullExplanation = "जब 받침 ㄷ, ㅌ पछाडि '이' स्वर आउँछ, तब तिनीहरूको उच्चारण क्रमशः ㅈ र ㅊ मा परिवर्तन हुन्छ।",
            notes = "यो नियम आगामी भागमा थपिनेछ।",
            consonantGroups = emptyList(),
            isReady = false
        ),
        BatchimRule(
            id = "rule_9",
            ruleNumber = 9,
            title = "ㅎ 탈락 (ㅎ लोप हुने वा झर्ने नियम)",
            summary = "받침 ㅎ पछि स्वर आएमा ㅎ को उच्चारण नहुने नियम",
            fullExplanation = "जब 받침 ㅎ पछाडि स्वर (ㅇ बाट सुरु हुने प्रत्यय) आउँछ, तब ㅎ उच्चारण नगरी छाडिन्छ।",
            notes = "यो नियम आगामी भागमा थपिनेछ।",
            consonantGroups = emptyList(),
            isReady = false
        )
    )

    fun getRuleById(id: String): BatchimRule? {
        return rules.find { it.id == id } ?: rules.firstOrNull()
    }
}
