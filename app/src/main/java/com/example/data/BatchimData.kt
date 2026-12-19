package com.example.data

import com.example.model.BatchimConsonantGroup
import com.example.model.BatchimRule
import com.example.model.BatchimWord

object BatchimData {

    val rules: List<BatchimRule> = listOf(
        // 1. Initial Consonants (ㄱ, ㄷ, ㅂ, ㅈ)
        BatchimRule(
            id = "rule_1",
            ruleNumber = 1,
            koreanBadge = "초성",
            title = "Initial Consonants (ㄱ, ㄷ, ㅂ, ㅈ)",
            nepaliTitle = "शब्दको सुरुमा ㄱ, ㄷ, ㅂ, ㅈ को उच्चारण",
            summary = "ㄱ→ख · ㄷ→थ · ㅂ→फ · ㅈ→छ (word start)",
            formula = "शब्दको सुरुमा: ㄱ → ख, ㄷ → थ, ㅂ → फ, ㅈ → छ",
            fullExplanation = "कोरियाली भाषामा ㄱ, ㄷ, ㅂ, ㅈ यी चार व्यञ्जन शब्दको सुरुमा आउँदा नेपालीको क्रमशः ख, थ, फ, छ सँग मिल्दोजुल्दो सुनिन्छन्। शब्दको बीचमा आउँदा भने यिनीहरू हल्का ग, द, ब, ज जस्ता सुनिन्छन्।",
            englishExplanation = "At the start of a word, plain ㄱ, ㄷ, ㅂ, and ㅈ carry a light puff of air (close to ख, थ, फ, छ). Inside a word between vowels, they soften to g, d, b, j.",
            notes = "यी तुलना बुझ्न सजिलो बनाउनका लागि मात्र हुन्; ㅋ, ㅌ, ㅍ, ㅊ जति कडा सास फाल्नु पर्दैन।",
            soundMappings = listOf(
                "ㄱ" to "ख जस्तो",
                "ㄷ" to "थ जस्तो",
                "ㅂ" to "फ जस्तो",
                "ㅈ" to "छ जस्तो"
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "ㄱ",
                    nepaliSound = "ख जस्तो",
                    words = listOf(
                        BatchimWord("가구", "furniture", "फर्निचर"),
                        BatchimWord("가게", "store / shop", "पसल"),
                        BatchimWord("가수", "singer", "गायक"),
                        BatchimWord("가위", "scissors", "कैंची"),
                        BatchimWord("고기", "meat", "मासु"),
                        BatchimWord("고구마", "sweet potato", "सखरखण्ड"),
                        BatchimWord("고추", "chili pepper", "खुर्सानी"),
                        BatchimWord("과자", "snack", "खाजा"),
                        BatchimWord("구두", "dress shoes", "जुत्ता"),
                        BatchimWord("구름", "cloud", "बादल"),
                        BatchimWord("기차", "train", "रेल"),
                        BatchimWord("기회", "opportunity", "अवसर")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㄷ",
                    nepaliSound = "थ जस्तो",
                    words = listOf(
                        BatchimWord("다리", "leg / bridge", "खुट्टा / पुल"),
                        BatchimWord("다시", "again", "फेरि"),
                        BatchimWord("다음", "next", "अर्को"),
                        BatchimWord("달", "moon / month", "चन्द्रमा / महिना"),
                        BatchimWord("달리다", "to run", "दौडनु"),
                        BatchimWord("담배", "cigarette", "चुरोट"),
                        BatchimWord("대화", "conversation", "कुराकानी"),
                        BatchimWord("도시", "city", "सहर"),
                        BatchimWord("도서관", "library", "पुस्तकालय"),
                        BatchimWord("동생", "younger sibling", "भाइ / बहिनी"),
                        BatchimWord("두부", "tofu", "तोफु"),
                        BatchimWord("드라마", "drama", "नाटक")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅂ",
                    nepaliSound = "फ जस्तो",
                    words = listOf(
                        BatchimWord("바다", "sea / ocean", "समुद्र"),
                        BatchimWord("바나나", "banana", "केरा"),
                        BatchimWord("바지", "pants", "प्यान्ट"),
                        BatchimWord("바람", "wind", "हावा"),
                        BatchimWord("발", "foot", "खुट्टा"),
                        BatchimWord("밥", "rice / meal", "भात / खाना"),
                        BatchimWord("방", "room", "कोठा"),
                        BatchimWord("배", "boat / stomach / pear", "डुङ्गा / पेट / नासपाती"),
                        BatchimWord("버스", "bus", "बस"),
                        BatchimWord("봄", "spring", "वसन्त ऋतु"),
                        BatchimWord("부모님", "parents", "आमाबुबा"),
                        BatchimWord("비행기", "airplane", "हवाईजहाज")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅈ",
                    nepaliSound = "छ जस्तो",
                    words = listOf(
                        BatchimWord("자다", "to sleep", "सुत्नु"),
                        BatchimWord("자주", "often", "प्रायः"),
                        BatchimWord("자리", "seat / place", "ठाउँ / आसन"),
                        BatchimWord("저기", "over there", "त्यहाँ"),
                        BatchimWord("저희", "we / us (polite)", "हामी (आदरार्थी)"),
                        BatchimWord("주다", "to give", "दिनु"),
                        BatchimWord("주로", "mainly / mostly", "प्रायः / मुख्यतः"),
                        BatchimWord("주사", "injection", "सुई"),
                        BatchimWord("지구", "Earth", "पृथ्वी"),
                        BatchimWord("지도", "map", "नक्सा"),
                        BatchimWord("지우개", "eraser", "मेट्ने रबर"),
                        BatchimWord("자유", "freedom", "स्वतन्त्रता")
                    )
                )
            )
        ),

        // 2. 7 Basic Batchim Sounds
        BatchimRule(
            id = "rule_2",
            ruleNumber = 2,
            koreanBadge = "7 받침",
            title = "7 Basic Batchim Sounds",
            nepaliTitle = "आधारभूत ७ वटा 받침 ध्वनिहरू",
            summary = "ㄱ(क्) · ㄷ(त्) · ㅂ(प्) · ㅇ(ङ्) · ㄹ(ल्) · ㄴ(न्) · ㅁ(म्)",
            formula = "ㄱ·ㄲ·ㅋ→क् | ㄷ·ㅌ·ㅅ·ㅆ·ㅈ·ㅊ→त् | ㅂ·ㅍ→प् | ㅇ→ङ् | ㄹ→ल् | ㄴ→न् | ㅁ→म्",
            fullExplanation = "कोरियाली अक्षरको तल (받침 मा) जुनसुकै व्यञ्जन आए पनि, स्वतन्त्र रूपमा वा अर्को व्यञ्जनको अगाडि ती केवल ७ वटा आधारभूत ध्वनिहरूमा उच्चारण हुन्छन्।",
            englishExplanation = "When a syllable ends a word or precedes a consonant, all Korean final consonants reduce to just 7 basic sounds.",
            soundMappings = listOf(
                "ㄱ/ㄲ/ㅋ" to "क्",
                "ㄷ/ㅌ/ㅅ/ㅆ/ㅈ/ㅊ" to "त्",
                "ㅂ/ㅍ" to "प्",
                "ㅇ" to "ङ्",
                "ㄹ" to "ल्",
                "ㄴ" to "न्",
                "ㅁ" to "म्"
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "ㄱ / ㄲ / ㅋ",
                    nepaliSound = "क्",
                    explanation = "अन्त्यमा ㄱ, ㄲ, वा ㅋ आउँदा तीनवटैको आवाज ㄱ (क्) हुन्छ।",
                    words = listOf(
                        BatchimWord("국", "soup / broth", "झोल / सुप"),
                        BatchimWord("책", "book", "किताब"),
                        BatchimWord("부엌", "kitchen", "भान्सा"),
                        BatchimWord("밖", "outside", "बाहिर"),
                        BatchimWord("약", "medicine", "औषधि"),
                        BatchimWord("역", "station", "स्टेशन"),
                        BatchimWord("떡", "rice cake", "चामलको केक"),
                        BatchimWord("가격", "price", "मूल्य / भाउ")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㄷ / ㅌ / ㅅ / ㅆ / ㅈ / ㅊ",
                    nepaliSound = "त्",
                    explanation = "अन्त्यमा ㄷ, ㅌ, ㅅ, ㅆ, ㅈ, वा ㅊ आउँदा सबैको आवाज ㄷ (त्) हुन्छ।",
                    words = listOf(
                        BatchimWord("곧", "soon", "चाँडै"),
                        BatchimWord("끝", "end", "अन्त्य"),
                        BatchimWord("밭", "field", "खेत"),
                        BatchimWord("옷", "clothes", "लुगा"),
                        BatchimWord("맛", "taste / flavor", "स्वाद"),
                        BatchimWord("낮", "daytime", "दिनको समय"),
                        BatchimWord("꽃", "flower", "फूल"),
                        BatchimWord("빛", "light", "प्रकाश")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅂ / ㅍ",
                    nepaliSound = "प्",
                    explanation = "अन्त्यमा ㅂ वा ㅍ आउँदा दुवैको आवाज ㅂ (प्) हुन्छ।",
                    words = listOf(
                        BatchimWord("밥", "rice / meal", "भात / खाना"),
                        BatchimWord("입", "mouth", "मुख"),
                        BatchimWord("집", "house / home", "घर"),
                        BatchimWord("컵", "cup", "कप"),
                        BatchimWord("앞", "front", "अगाडि"),
                        BatchimWord("옆", "side / beside", "छेउ"),
                        BatchimWord("숲", "forest", "जंगल"),
                        BatchimWord("잎", "leaf", "पात")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅇ",
                    nepaliSound = "ङ्",
                    explanation = "अन्त्यमा ㅇ आउँदा आवाज ङ् हुन्छ।",
                    words = listOf(
                        BatchimWord("강", "river", "नदी"),
                        BatchimWord("방", "room", "कोठा"),
                        BatchimWord("공", "ball", "बल"),
                        BatchimWord("빵", "bread", "रोटी / ब्रेड"),
                        BatchimWord("병", "bottle", "बोतल"),
                        BatchimWord("창", "window", "झ्याल"),
                        BatchimWord("왕", "king", "राजा"),
                        BatchimWord("형", "older brother (male speaker)", "दाइ")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㄹ",
                    nepaliSound = "ल्",
                    explanation = "अन्त्यमा ㄹ आउँदा आवाज ल् हुन्छ।",
                    words = listOf(
                        BatchimWord("말", "words / speech", "शब्द / कुरा"),
                        BatchimWord("발", "foot", "खुट्टा"),
                        BatchimWord("달", "moon / month", "चन्द्रमा"),
                        BatchimWord("길", "road / way", "बाटो"),
                        BatchimWord("물", "water", "पानी"),
                        BatchimWord("불", "fire", "आगो"),
                        BatchimWord("칼", "knife", "चक्कु"),
                        BatchimWord("딸", "daughter", "छोरी")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㄴ",
                    nepaliSound = "न्",
                    explanation = "अन्त्यमा ㄴ आउँदा आवाज न् हुन्छ।",
                    words = listOf(
                        BatchimWord("산", "mountain", "पहाड"),
                        BatchimWord("손", "hand", "हात"),
                        BatchimWord("눈", "eye / snow", "आँखा / हिउँ"),
                        BatchimWord("문", "door", "ढोका"),
                        BatchimWord("돈", "money", "पैसा"),
                        BatchimWord("반", "class / half", "कक्षा / आधा"),
                        BatchimWord("분", "minute / person", "मिनेट / व्यक्ति"),
                        BatchimWord("년", "year", "वर्ष")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅁ",
                    nepaliSound = "म्",
                    explanation = "अन्त्यमा ㅁ आउँदा आवाज म् हुन्छ।",
                    words = listOf(
                        BatchimWord("밤", "night", "रात"),
                        BatchimWord("김", "seaweed", "समुद्री साग"),
                        BatchimWord("금", "gold", "सुन"),
                        BatchimWord("꿈", "dream", "सपना"),
                        BatchimWord("봄", "spring", "वसन्त"),
                        BatchimWord("몸", "body", "शरीर"),
                        BatchimWord("이름", "name", "नाम"),
                        BatchimWord("사람", "person", "व्यक्ति / मान्छे")
                    )
                )
            )
        ),

        // 3. Double Batchim (겹받침)
        BatchimRule(
            id = "rule_3",
            ruleNumber = 3,
            koreanBadge = "겹받침",
            title = "Double Batchim",
            nepaliTitle = "दोहोरो 받침 को नियम",
            summary = "삶 → [삼] · 앉다 → [안따] · 읽어요 → [일거요]",
            formula = "ㄻ·ㄿ·ㄺ → पछाडिको | अन्य → अगाडिको | + स्वर → दुवै छुट्टिने",
            fullExplanation = "एउटै अक्षरको तल दुईवटा व्यञ्जन हुँदा (겹받침) प्रायः एउटा मात्र आवाज निस्किन्छ: ㄻ, ㄿ, ㄺ मा पछाडिको व्यञ्जन र बाँकीमा अगाडिको व्यञ्जन। तर पछाडि स्वर (ㅇ) आयो भने पहिलो अक्षर त्यहीँ रहन्छ र दोस्रो स्वरसँग जोडिन्छ।",
            englishExplanation = "In double batchim, pronounce the right consonant for ㄻ, ㄿ, ㄺ and the left for most others. Before a silent ㅇ vowel, the left stays and the right shifts over.",
            notes = "अपवाद: ㄺ पछि ㄱ आएमा अगाडिको ㄹ उच्चारण हुन्छ — जस्तै: 읽고 → [일꼬], 읽기 → [일끼]।",
            soundMappings = listOf(
                "ㄻ, ㄿ, ㄺ" to "पछाडिको",
                "अन्य 겹받침" to "अगाडिको",
                "겹받침 + स्वर" to "दुवै छुट्ने"
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "पछाडिको उच्चारण (ㄻ, ㄿ, ㄺ)",
                    nepaliSound = "दायाँ व्यञ्जन",
                    words = listOf(
                        BatchimWord("삶", "life", "जीवन", "삼"),
                        BatchimWord("젊다", "to be young", "जवान हुनु", "점따"),
                        BatchimWord("읊다", "to recite", "वाचन गर्नु", "읍따"),
                        BatchimWord("읽다", "to read", "पढ्नु", "익따"),
                        BatchimWord("맑다", "to be clear", "सफा हुनु", "막따"),
                        BatchimWord("늙다", "to grow old", "बूढो हुनु", "늑따"),
                        BatchimWord("읽고", "read and", "पढेर", "일꼬", "अपवाद: ㄺ + ㄱ"),
                        BatchimWord("읽기", "reading", "पढ्ने काम", "일끼", "अपवाद: ㄺ + ㄱ")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "अगाडिको उच्चारण (अन्य 겹받침)",
                    nepaliSound = "बायाँ व्यञ्जन",
                    words = listOf(
                        BatchimWord("몫", "share / portion", "हिस्सा", "목"),
                        BatchimWord("앉다", "to sit", "बस्नु", "안따"),
                        BatchimWord("많다", "to be many", "धेरै हुनु", "만타"),
                        BatchimWord("넓다", "to be wide", "फराकिलो हुनु", "널따"),
                        BatchimWord("핥다", "to lick", "चाट्नु", "할따"),
                        BatchimWord("잃다", "to lose", "गुमाउनु", "일타"),
                        BatchimWord("끊다", "to cut off / stop", "काट्नु / रोक्नु", "끈타"),
                        BatchimWord("값", "price / value", "मूल्य", "갑"),
                        BatchimWord("없다", "to not have", "नहुनु", "업따"),
                        BatchimWord("밟다", "to step on", "टेक्नु", "밥따")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "겹받침 + स्वर (ㅇ)",
                    nepaliSound = "दुवै छुट्टिने",
                    words = listOf(
                        BatchimWord("닭이", "chicken (subject)", "कुखुरा", "달기"),
                        BatchimWord("읽어요", "to read", "पढ्छु", "일거요"),
                        BatchimWord("흙으로", "with soil", "माटोले", "흘그로"),
                        BatchimWord("앉아요", "to sit", "बस्छु", "안자요"),
                        BatchimWord("넓어요", "to be wide", "फराकिलो छ", "널버요"),
                        BatchimWord("짧아요", "to be short", "छोटो छ", "짤바요"),
                        BatchimWord("삶은", "life (topic)", "जीवन", "살믄"),
                        BatchimWord("없어요", "there isn't", "छैन", "업써요"),
                        BatchimWord("값이", "price (subject)", "मूल्य", "갑씨")
                    )
                )
            )
        ),

        // 4. Liaison (연음) — merged from Batchim rule_3 + PronunciationRules liaison
        BatchimRule(
            id = "rule_4",
            ruleNumber = 4,
            koreanBadge = "연음",
            title = "Liaison (Sound Linking)",
            nepaliTitle = "स्वर जोडिँदा आवाज सर्ने नियम",
            summary = "한국어 → [한구거] · 먹어요 → [머거요]",
            formula = "받침 + ㅇ(स्वर) → 받침 अर्को syllable मा सर्छ",
            fullExplanation = "अगाडिको अक्षरमा 받침 छ र पछाडिको अक्षर ㅇ (स्वर) बाट सुरु हुन्छ भने, त्यो 받침 सिधै अर्को अक्षरको सुरुमा सरेर उच्चारण हुन्छ। ㅇ को आफ्नै आवाज नहुने भएकाले यो नियम कोरियालीमा सबैभन्दा धेरै प्रयोग हुन्छ। (단, 받침 ㅇ हुँदा आवाज सर्दैन — जस्तै: 방에 → [방에])।",
            englishExplanation = "When a final consonant (batchim) is followed by a syllable starting with silent ㅇ + vowel, the consonant moves over to start the next syllable. Final ㅇ never shifts.",
            soundMappings = listOf("받침 + ㅇ" to "अर्को अक्षरमा सर्ने"),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "연음",
                    nepaliSound = "आवाज सर्ने",
                    words = listOf(
                        BatchimWord("한국어", "Korean language", "कोरियन भाषा", "한구거", "ㄱ → अ सँग जोडिन्छ"),
                        BatchimWord("먹어요", "I eat", "खान्छु", "머거요", "ㄱ → 어 सँग जोडिन्छ"),
                        BatchimWord("읽어요", "I read", "पढ्छु", "일거요", "ㄺ मध्ये ㄹ बस्छ, ㄱ सर्छ"),
                        BatchimWord("옷이", "clothes (subject)", "लुगा", "오시", "ㅅ → 이 सँग 시 हुन्छ"),
                        BatchimWord("꽃이", "flower (subject)", "फूल", "꼬치", "ㅊ → 이 सँग 치 हुन्छ"),
                        BatchimWord("꽃을", "flower (object)", "फूललाई", "꼬츨", "ㅊ → 을 सँग 츨 हुन्छ"),
                        BatchimWord("있어요", "there is / have", "छ / हुनुहुन्छ", "이써요", "ㅆ → 어 सँग 써 हुन्छ"),
                        BatchimWord("할아버지", "grandfather", "हजुरबुवा", "하라버지", "ㄹ → 아 सँग 라 हुन्छ"),
                        BatchimWord("집에", "at / to home", "घरमा", "지베"),
                        BatchimWord("책을", "book (object)", "किताबलाई", "채글"),
                        BatchimWord("밥을", "rice (object)", "भातलाई", "바블"),
                        BatchimWord("음악을", "music (object)", "सङ्गीतलाई", "으마글"),
                        BatchimWord("사람이", "person (subject)", "व्यक्ति", "사라미"),
                        BatchimWord("발음이", "pronunciation (subject)", "उच्चारण", "바르미")
                    )
                )
            )
        ),

        // 5. Nasalization (비음화) — merged from Batchim rules 9, 10, 11 + PronunciationRules nasalization
        BatchimRule(
            id = "rule_5",
            ruleNumber = 5,
            koreanBadge = "비음화",
            title = "Nasalization",
            nepaliTitle = "नाकबाट आवाज आउने नियम",
            summary = "국물 → [궁물] · 합니다 → [함니다]",
            formula = "ㄱ/ㄷ/ㅂ 받침 + ㄴ/ㅁ → ㅇ/ㄴ/ㅁ",
            fullExplanation = "अगाडिको 받침 ㄱ, ㄷ, वा ㅂ समूहको आवाज पछि ㄴ वा ㅁ आयो भने, त्यो 받침 क्रमशः ㅇ (ङ्), ㄴ (न्), वा ㅁ (म्) जस्तो नाकबाट निस्कने आवाजमा बदलिन्छ। यसले बोल्दा जिब्रोलाई निकै सहज बनाउँछ।",
            englishExplanation = "When stop batchim sounds (ㄱ, ㄷ, ㅂ groups) meet nasal consonants (ㄴ or ㅁ), they shift into their nasal equivalents (ㅇ, ㄴ, ㅁ) for smooth pronunciation.",
            soundMappings = listOf(
                "ㄱ + ㄴ/ㅁ" to "ㅇ (ङ्)",
                "ㄷ + ㄴ/ㅁ" to "ㄴ (न्)",
                "ㅂ + ㄴ/ㅁ" to "ㅁ (म्)"
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "ㄱ(ㄲ·ㅋ) + ㄴ/ㅁ → ㅇ",
                    nepaliSound = "क् → ङ्",
                    words = listOf(
                        BatchimWord("국물", "soup broth", "झोल / सुप", "궁물", "ㄱ + ㅁ → ㅇ + ㅁ"),
                        BatchimWord("먹는", "eating", "खाने", "멍는", "ㄱ + ㄴ → ㅇ + ㄴ"),
                        BatchimWord("국민", "citizen / people", "नागरिक / जनता", "궁민", "ㄱ + ㅁ → ㅇ + ㅁ"),
                        BatchimWord("작년", "last year", "गत वर्ष", "장년", "ㄱ + ㄴ → ㅇ + ㄴ"),
                        BatchimWord("학년", "school year", "कक्षा", "항년"),
                        BatchimWord("박물관", "museum", "सङ्ग्रहालय", "방물관"),
                        BatchimWord("한국말", "Korean speech", "कोरियाली भाषा", "한궁말"),
                        BatchimWord("식물", "plant", "वनस्पति", "싱물"),
                        BatchimWord("부엌만", "kitchen only", "भान्सा मात्र", "부엉만")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㄷ(ㅌ·ㅅ·ㅆ·ㅈ·ㅊ) + ㄴ/ㅁ → ㄴ",
                    nepaliSound = "त् → न्",
                    words = listOf(
                        BatchimWord("있는", "existing / having", "भएको / रहेको", "인는", "ㅆ(ㄷ) + ㄴ → ㄴ + ㄴ"),
                        BatchimWord("꽃말", "flower meaning", "फूलको अर्थ", "꼰말", "ㅊ(ㄷ) + ㅁ → ㄴ + ㅁ"),
                        BatchimWord("웃는", "smiling", "हाँस्दै", "운는"),
                        BatchimWord("맞는", "correct / fitting", "सही / मिल्ने", "만는"),
                        BatchimWord("끝내다", "to finish", "समाप्त गर्नु", "끈내다"),
                        BatchimWord("닫는", "closing", "बन्द गर्दै", "단는"),
                        BatchimWord("받는", "receiving", "पाउँदै", "반는"),
                        BatchimWord("옷만", "clothes only", "लुगा मात्र", "온만")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅂ(ㅍ) + ㄴ/ㅁ → ㅁ",
                    nepaliSound = "प् → म्",
                    words = listOf(
                        BatchimWord("합니다", "I do (formal)", "गर्छु (औपचारिक)", "함니다", "ㅂ + ㄴ → ㅁ + ㄴ"),
                        BatchimWord("입니다", "is / am / are (formal)", "हो (औपचारिक)", "임니다"),
                        BatchimWord("감사합니다", "thank you", "धन्यवाद", "감사함니다"),
                        BatchimWord("밥맛", "taste of food", "भातको स्वाद", "밤맏"),
                        BatchimWord("앞날", "future days", "आउने दिनहरू", "암날"),
                        BatchimWord("없는", "not having", "नभएको", "엄는"),
                        BatchimWord("잡는", "catching / holding", "समात्दै", "잠는"),
                        BatchimWord("숲만", "forest only", "वन मात्र", "숨만")
                    )
                )
            )
        ),

        // 6. Tensification (경음화 / 된소리되기) — merged from Batchim rule_7 + PronunciationRules tensification
        BatchimRule(
            id = "rule_6",
            ruleNumber = 6,
            koreanBadge = "경음화",
            title = "Tensification (Double Sounds)",
            nepaliTitle = "आवाज कडा / दोब्बर हुने नियम",
            summary = "학교 → [학꾜] · 식당 → [식땅]",
            formula = "ㄱ/ㄷ/ㅂ 받침 + ㄱ/ㄷ/ㅂ/ㅅ/ㅈ → ㄲ/ㄸ/ㅃ/ㅆ/ㅉ",
            fullExplanation = "अगाडिको अक्षरमा ㄱ, ㄷ, वा ㅂ ध्वनिको 받침 छ र पछाडि ㄱ, ㄷ, ㅂ, ㅅ, वा ㅈ आयो भने, पछाडिको अक्षर कडा (दोब्बर: ㄲ, ㄸ, ㅃ, ㅆ, ㅉ) भएर उच्चारण हुन्छ। यस्तै केही ㄴ/ㅁ क्रिया र -(으)ㄹ पछि पनि आवाज कडा हुन्छ।",
            englishExplanation = "After a stop batchim (ㄱ, ㄷ, ㅂ), following plain consonants (ㄱ, ㄷ, ㅂ, ㅅ, ㅈ) become tense/doubled (ㄲ, ㄸ, ㅃ, ㅆ, ㅉ). This also happens after -(으)ㄹ modifiers and some ㄴ/ㅁ verb stems.",
            notes = "क्रिया र -(으)ㄹ उदाहरण: 신고 → [신꼬], 할 것 → [할 껃]।",
            soundMappings = listOf(
                "ㄱ/ㄷ/ㅂ + ㄱ" to "ㄲ",
                "ㄱ/ㄷ/ㅂ + ㄷ" to "ㄸ",
                "ㄱ/ㄷ/ㅂ + ㅂ" to "ㅃ",
                "ㄱ/ㄷ/ㅂ + ㅅ/ㅈ" to "ㅆ/ㅉ"
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "ㄱ 받침 पछि कडा व्यञ्जन",
                    nepaliSound = "क् + व्यञ्जन",
                    words = listOf(
                        BatchimWord("학교", "school", "विद्यालय / स्कूल", "학꾜", "ㄱ + ㄱ → ㄲ"),
                        BatchimWord("먹다", "to eat", "खानु", "먹따", "ㄱ + ㄷ → ㄸ"),
                        BatchimWord("식당", "restaurant", "रेस्टुरेन्ट", "식땅", "ㄱ + ㄷ → ㄸ"),
                        BatchimWord("국밥", "rice soup", "भात र सुप", "국빱", "ㄱ + ㅂ → ㅃ"),
                        BatchimWord("학생", "student", "विद्यार्थी", "학쌩", "ㄱ + ㅅ → ㅆ"),
                        BatchimWord("숙제", "homework", "गृहकार्य", "숙쩨", "ㄱ + ㅈ → ㅉ"),
                        BatchimWord("책상", "desk", "लेख्ने टेबल", "책쌍"),
                        BatchimWord("국수", "noodles", "चाउचाउ", "국쑤")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㄷ 받침 पछि कडा व्यञ्जन",
                    nepaliSound = "त् + व्यञ्जन",
                    words = listOf(
                        BatchimWord("있다", "to exist / have", "हुनु", "읻따", "ㅆ(ㄷ) + ㄷ → ㄸ"),
                        BatchimWord("듣기", "listening", "सुन्ने अभ्यास", "듣끼"),
                        BatchimWord("숟가락", "spoon", "चम्चा", "숟까락"),
                        BatchimWord("낮잠", "nap", "छोटो निद्रा", "낟짬"),
                        BatchimWord("믿다", "to believe", "विश्वास गर्नु", "믿따"),
                        BatchimWord("받다", "to receive", "पाउनु", "받따")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅂ 받침 र अन्य",
                    nepaliSound = "प् + व्यञ्जन / -(으)ㄹ",
                    words = listOf(
                        BatchimWord("입구", "entrance", "प्रवेशद्वार", "입꾸"),
                        BatchimWord("합격", "passing an exam", "उत्तीर्ण हुनु", "합껵"),
                        BatchimWord("잡지", "magazine", "पत्रिका", "잡찌"),
                        BatchimWord("밥상", "dining table", "खाने टेबल", "밥쌍"),
                        BatchimWord("접시", "plate / dish", "थाल", "접씨"),
                        BatchimWord("신고", "wearing shoes", "लगाएर (जुत्ता)", "신꼬", "verb stem ㄴ + ㄱ → ㄲ"),
                        BatchimWord("할 것", "thing to do", "गर्ने कुरा", "할 껃", "-(으)ㄹ + ㄱ → ㄲ")
                    )
                )
            )
        ),

        // 7. Tense Sounds After ㄹ (from Batchim rule_8)
        BatchimRule(
            id = "rule_7",
            ruleNumber = 7,
            koreanBadge = "ㄹ 경음",
            title = "Tense Sounds After ㄹ",
            nepaliTitle = "ㄹ 받침 पछि कडा व्यञ्जन",
            summary = "발바닥 → [발빠닥] · 갈등 → [갈뜽]",
            formula = "केही शब्दमा: ㄹ + ㄱ/ㄷ/ㅂ/ㅈ → ㄲ/ㄸ/ㅃ/ㅉ",
            fullExplanation = "केही प्रचलित शब्दहरूमा (विशेष गरी संयुक्त शब्द र 한자어 मा) ㄹ 받침 पछि ㄱ, ㄷ, ㅂ, वा ㅈ आउँदा पछिल्लो व्यञ्जन कडा भएर उच्चारण हुन्छ। यो सबै शब्दमा लागू हुँदैन, त्यसैले मुख्य शब्दहरू याद राख्नु उपयोगी हुन्छ।",
            englishExplanation = "In many common compound and Sino-Korean words, consonants following final ㄹ become tense (ㄲ, ㄸ, ㅃ, ㅉ). It is word-specific rather than universal.",
            soundMappings = listOf("ㄹ + ㄱ/ㄷ/ㅂ/ㅈ" to "ㄲ/ㄸ/ㅃ/ㅉ"),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "ㄹ 경음",
                    nepaliSound = "कडा ध्वनि",
                    words = listOf(
                        BatchimWord("발바닥", "sole of the foot", "पैताला", "발빠닥"),
                        BatchimWord("결과", "result", "नतिजा", "결꽈"),
                        BatchimWord("발달", "development", "विकास", "발딸"),
                        BatchimWord("발전", "progress", "प्रगति", "발쩐"),
                        BatchimWord("글자", "letter / character", "अक्षर", "글짜"),
                        BatchimWord("갈등", "conflict", "द्वन्द्व", "갈뜽"),
                        BatchimWord("불교", "Buddhism", "बौद्ध धर्म", "불꾜"),
                        BatchimWord("물가", "cost of living / prices", "बजारभाउ", "물까"),
                        BatchimWord("술병", "bottle of alcohol", "रक्सीको बोतल", "술뼝"),
                        BatchimWord("절도", "theft", "चोरी", "절또")
                    )
                )
            )
        ),

        // 8. Palatalization (구개음화) — merged from Batchim rule_5 + PronunciationRules palatalization
        BatchimRule(
            id = "rule_8",
            ruleNumber = 8,
            koreanBadge = "구개음화",
            title = "Palatalization",
            nepaliTitle = "ㄷ/ㅌ → ㅈ/ㅊ हुने नियम",
            summary = "같이 → [가치] · 굳이 → [구지]",
            formula = "ㄷ/ㅌ 받침 + 이/히 → 지/치",
            fullExplanation = "받침 ㄷ वा ㅌ पछि व्याकरणीय प्रत्यय '이' वा '히' आयो भने, ㄷ को उच्चारण '지' र ㅌ को उच्चारण '치' हुन्छ। (ㄷ + 히 हुँदा पहिले ㅌ बनेर '치' उच्चारण हुन्छ।)",
            englishExplanation = "When final ㄷ or ㅌ is followed by the grammatical suffix 이 or 히, ㄷ becomes 지 and ㅌ becomes 치 (and ㄷ + 히 merges into 치).",
            soundMappings = listOf(
                "ㄷ + 이" to "[지]",
                "ㅌ + 이" to "[치]",
                "ㄷ + 히" to "[치]"
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "구개음화",
                    nepaliSound = "지 / 치",
                    words = listOf(
                        BatchimWord("같이", "together / like", "सँगै / जस्तै", "가치", "ㅌ + 이 → 치"),
                        BatchimWord("굳이", "insistently", "जबर्जस्ती / खासै", "구지", "ㄷ + 이 → 지"),
                        BatchimWord("해돋이", "sunrise", "सूर्योदय", "해도지", "ㄷ + 이 → 지"),
                        BatchimWord("붙이다", "to stick / attach", "टाँस्नु", "부치다", "ㅌ + 이 → 치"),
                        BatchimWord("닫히다", "to be closed", "बन्द हुनु", "다치다", "ㄷ + 히 → 치"),
                        BatchimWord("묻히다", "to be buried / coated", "दबिनु / पुरिनु", "무치다", "ㄷ + 히 → 치"),
                        BatchimWord("맏이", "eldest child", "जेठो सन्तान", "마지"),
                        BatchimWord("밭이", "field (subject)", "खेत", "바치"),
                        BatchimWord("끝이", "end (subject)", "अन्त्य", "끄치"),
                        BatchimWord("낱낱이", "one by one", "एक-एक गरी", "난나치")
                    )
                )
            )
        ),

        // 9. Aspiration (격음화) — merged from Batchim rule_4 (part 2) + PronunciationRules aspiration
        BatchimRule(
            id = "rule_9",
            ruleNumber = 9,
            koreanBadge = "격음화",
            title = "Aspiration (ㅎ Fusion)",
            nepaliTitle = "ㅎ सँग मिसिँदा कडा सास निस्किने नियम",
            summary = "축하 → [추카] · 좋다 → [조타]",
            formula = "ㄱ/ㄷ/ㅂ/ㅈ + ㅎ (वा उल्टो क्रम) → ㅋ/ㅌ/ㅍ/ㅊ",
            fullExplanation = "ㄱ, ㄷ, ㅂ, वा ㅈ आवाज ㅎ को अगाडि वा पछाडि जुध्यो भने, दुवै मिसिएर सास फालेर बोलिने (aspirated) अक्षर ㅋ, ㅌ, ㅍ, वा ㅊ बन्छन्।",
            englishExplanation = "Whenever ㄱ, ㄷ, ㅂ, or ㅈ meets ㅎ (in either order), they merge into an aspirated consonant: ㅋ, ㅌ, ㅍ, or ㅊ.",
            soundMappings = listOf(
                "ㄱ + ㅎ" to "ㅋ",
                "ㄷ + ㅎ" to "ㅌ",
                "ㅂ + ㅎ" to "ㅍ",
                "ㅈ + ㅎ" to "ㅊ"
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "격음화",
                    nepaliSound = "ㅋ / ㅌ / ㅍ / ㅊ",
                    words = listOf(
                        BatchimWord("축하", "congratulations", "बधाई", "추카", "ㄱ + ㅎ → ㅋ"),
                        BatchimWord("입학", "school admission", "भर्ना (स्कूलमा)", "이팍", "ㅂ + ㅎ → ㅍ"),
                        BatchimWord("좋다", "to be good", "राम्रो हुनु", "조타", "ㅎ + ㄷ → ㅌ"),
                        BatchimWord("많다", "to be many", "धेरै हुनु", "만타", "ㄴㅎ + ㄷ → ㄴ + ㅌ"),
                        BatchimWord("놓고", "put and", "राखेर", "노코", "ㅎ + ㄱ → ㅋ"),
                        BatchimWord("어떻게", "how", "कसरी", "어떠케", "ㅎ + ㄱ → ㅋ"),
                        BatchimWord("백화점", "department store", "डिपार्टमेन्ट स्टोर", "배콰점", "ㄱ + ㅎ → ㅋ"),
                        BatchimWord("그렇지만", "however", "तर पनि", "그러치만", "ㅎ + ㅈ → ㅊ"),
                        BatchimWord("역할", "role", "भूमिका", "여칼"),
                        BatchimWord("못하다", "cannot do", "गर्न नसक्नु", "모타다"),
                        BatchimWord("막히다", "to be blocked", "अवरुद्ध हुनु", "마키다"),
                        BatchimWord("잡히다", "to be caught", "समातिनु", "자피다")
                    )
                )
            )
        ),

        // 10. Liquidization (유음화) — merged from Batchim rule_12 + PronunciationRules liquidization
        BatchimRule(
            id = "rule_10",
            ruleNumber = 10,
            koreanBadge = "유음화",
            title = "Liquidization (ㄴ → ㄹ)",
            nepaliTitle = "ㄴ र ㄹ भेट्दा दुवै 'ल' हुने नियम",
            summary = "신라 → [실라] · 설날 → [설랄]",
            formula = "ㄴ + ㄹ वा ㄹ + ㄴ → ㄹ + ㄹ",
            fullExplanation = "अगाडिको 받침 ㄴ र पछाडिको ㄹ, अथवा 받침 ㄹ र पछाडिको ㄴ सँगसँगै भेटियो भने, दुवै अक्षर ㄹ (नरम 'ल' आवाज) मा बदलिन्छन्।",
            englishExplanation = "When ㄴ and ㄹ sit next to each other (in either order), ㄴ assimilates to ㄹ so both are pronounced as a flowing double ㄹ (ll).",
            soundMappings = listOf(
                "ㄴ + ㄹ" to "ㄹ + ㄹ",
                "ㄹ + ㄴ" to "ㄹ + ㄹ"
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "유음화",
                    nepaliSound = "ㄹㄹ (ल्ल)",
                    words = listOf(
                        BatchimWord("신라", "Silla dynasty", "सिल्ला (प्राचीन कोरिया)", "실라", "ㄴ + ㄹ → ㄹ + ㄹ"),
                        BatchimWord("설날", "Lunar New Year", "कोरियन नयाँ वर्ष", "설랄", "ㄹ + ㄴ → ㄹ + ㄹ"),
                        BatchimWord("연락", "contact", "सम्पर्क", "열락", "ㄴ + ㄹ → ㄹ + ㄹ"),
                        BatchimWord("관리", "management", "व्यवस्थापन", "괄리", "ㄴ + ㄹ → ㄹ + ㄹ"),
                        BatchimWord("천리", "a thousand ri", "हजार लि", "철리"),
                        BatchimWord("인류", "humanity", "मानवजाति", "일류"),
                        BatchimWord("난로", "heater", "हिटर", "날로"),
                        BatchimWord("근로자", "worker / laborer", "श्रमिक", "글로자"),
                        BatchimWord("편리", "convenience", "सुविधा", "펼리"),
                        BatchimWord("권리", "right / entitlement", "अधिकार", "궐리"),
                        BatchimWord("칼날", "blade", "धार", "칼랄"),
                        BatchimWord("달나라", "moon world", "चन्द्रमाको देश", "달라라")
                    )
                )
            )
        ),

        // 11. ㅎ Dropping (ㅎ 탈락) — merged from Batchim rule_4 (part 1) + PronunciationRules h_dropping
        BatchimRule(
            id = "rule_11",
            ruleNumber = 11,
            koreanBadge = "ㅎ 탈락",
            title = "ㅎ Dropping (Silent ㅎ)",
            nepaliTitle = "स्वर अघि ㅎ हराउने नियम",
            summary = "좋아 → [조아] · 많이 → [마니]",
            formula = "ㅎ(वा ㄴㅎ/ㄹㅎ) 받침 + ㅇ(स्वर) → ㅎ उच्चारण हुँदैन",
            fullExplanation = "अन्त्यमा ㅎ, ㄴㅎ, वा ㄹㅎ 받침 भएको शब्द पछि ㅇ (स्वर) बाट सुरु हुने प्रत्यय आयो भने, ㅎ को आवाज बिल्कुलै सुनिँदैन र अगाडिको ㄴ/ㄹ मात्र अर्को अक्षरमा सर्छ।",
            englishExplanation = "When a syllable ending in ㅎ (including double batchim ㄴㅎ or ㄹㅎ) is followed by a vowel starting with silent ㅇ, the ㅎ drops completely.",
            soundMappings = listOf("ㅎ + स्वर" to "ㅎ हराउँछ"),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "ㅎ 탈락",
                    nepaliSound = "ㅎ हराउने",
                    words = listOf(
                        BatchimWord("좋아", "good / I like it", "राम्रो छ / मन पर्छ", "조아", "ㅎ हराउँछ"),
                        BatchimWord("좋아요", "to be good / like", "राम्रो छ", "조아요"),
                        BatchimWord("많이", "a lot / many", "धेरै", "마니", "ㅎ हराएर ㄴ सर्छ"),
                        BatchimWord("많아요", "there are many", "धेरै छ", "마나요"),
                        BatchimWord("싫어", "I dislike it", "मन पर्दैन", "시러", "ㅎ हराएर ㄹ सर्छ"),
                        BatchimWord("괜찮아요", "it's okay", "ठीक छ / केही छैन", "괜차나요", "ㅎ हराएर ㄴ सर्छ"),
                        BatchimWord("넣어", "put inside", "हालेर / राखेर", "너어"),
                        BatchimWord("않아", "do not / is not", "छैन / गर्दिनँ", "아나"),
                        BatchimWord("놓아요", "to put / place", "राख्छु", "노아요"),
                        BatchimWord("낳아요", "to give birth", "जन्म दिनु", "나아요")
                    )
                )
            )
        ),

        // 12. Hanja ㄹ → ㄴ Shift (from Batchim rule_13)
        BatchimRule(
            id = "rule_12",
            ruleNumber = 12,
            koreanBadge = "ㄹ → ㄴ",
            title = "Hanja ㄹ → ㄴ Shift",
            nepaliTitle = "केही 한자어 मा ㄹ को ㄴ परिवर्तन",
            summary = "종료 → [종뇨] · 국립 → [궁닙]",
            formula = "ㅇ/ㅁ + ㄹ → ㅇ/ㅁ + ㄴ | ㄱ/ㅂ + ㄹ → ㅇ/ㅁ + ㄴ",
            fullExplanation = "केही 한자어 (चिनियाँ मूलका शब्द) मा ㅇ वा ㅁ 받침 पछि ㄹ आयो भने ㄹ को आवाज ㄴ बन्छ। त्यस्तै ㄱ वा ㅂ पछि ㄹ आउँदा पहिले ㄹ → ㄴ हुन्छ र त्यसपछि अघिल्लो 받침 पनि नासिक्य (ㅇ वा ㅁ) बन्छ।",
            englishExplanation = "In many Sino-Korean (Hanja) words, ㄹ after ㅇ or ㅁ becomes ㄴ. After ㄱ or ㅂ, both consonants shift into nasals (e.g., ㄱ+ㄹ → ㅇ+ㄴ, ㅂ+ㄹ → ㅁ+ㄴ).",
            soundMappings = listOf(
                "ㅇ/ㅁ + ㄹ" to "ㅇ/ㅁ + ㄴ",
                "ㄱ/ㅂ + ㄹ" to "ㅇ/ㅁ + ㄴ"
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "ㄹ → ㄴ",
                    nepaliSound = "ㄴ मा परिवर्तन",
                    words = listOf(
                        BatchimWord("종료", "end / termination", "समाप्ति", "종뇨"),
                        BatchimWord("음료수", "beverage", "पेय पदार्थ", "음뇨수"),
                        BatchimWord("정리하다", "to organize", "मिलाउनु / व्यवस्थित गर्नु", "정니하다"),
                        BatchimWord("대통령", "president", "राष्ट्रपति", "대통녕"),
                        BatchimWord("능력", "ability", "क्षमता", "능녁"),
                        BatchimWord("심리", "psychology", "मनोविज्ञान", "심니"),
                        BatchimWord("음력", "lunar calendar", "चन्द्र पात्रो", "음녁"),
                        BatchimWord("국립", "national", "राष्ट्रिय", "궁닙", "ㄱ + ㄹ → ㅇ + ㄴ"),
                        BatchimWord("독립", "independence", "स्वतन्त्रता", "동닙", "ㄱ + ㄹ → ㅇ + ㄴ"),
                        BatchimWord("식량", "food supplies", "खाद्यान्न", "싱냥", "ㄱ + ㄹ → ㅇ + ㄴ"),
                        BatchimWord("확률", "probability", "सम्भाव्यता", "황뉼", "ㄱ + ㄹ → ㅇ + ㄴ")
                    )
                )
            )
        )
    )

    fun getRuleById(id: String): BatchimRule? {
        return rules.find { it.id == id } ?: rules.firstOrNull()
    }
}
