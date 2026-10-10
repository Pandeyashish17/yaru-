package com.example.data

import com.example.model.BatchimConsonantGroup
import com.example.model.BatchimRule
import com.example.model.BatchimWord

object BatchimData {

    val rules: List<BatchimRule> = listOf(
        // Rule 1: शब्दको सुरुमा ㄱ, ㄷ, ㅈ, ㅂ
        BatchimRule(
            id = "rule_1",
            ruleNumber = 1,
            title = "शब्दको सुरुमा ㄱ, ㄷ, ㅈ, ㅂ आउँदा उच्चारण",
            summary = "ㄱ → ख जस्तो, ㄷ → थ जस्तो, ㅂ → फ जस्तो, ㅈ → छ जस्तो",
            fullExplanation = "कोरियाली भाषामा ㄱ, ㄷ, ㅈ, ㅂ यी चारवटा व्यञ्जन शब्दको सुरुमा आउँदा तिनको उच्चारण नेपालीमा क्रमशः ख, थ, फ, छ सँग मिल्दोजुल्दो हुन्छ।\n\n• ㄱ → ख जस्तो\n• ㄷ → थ जस्तो\n• ㅂ → फ जस्तो\n• ㅈ → छ जस्तो",
            notes = "ध्यान दिनुहोस्: यो नियम विशेष गरी शब्दको सुरुमा यी व्यञ्जन आउँदा लागू हुन्छ। कोरियालीका यी ध्वनिहरू नेपालीका ध्वनिसँग पूर्ण रूपमा समान हुँदैनन्। त्यसैले माथिका उदाहरणहरू उच्चारण बुझ्नका लागि नजिकका तुलना मात्र हुन्।\n\nशब्दको बीचमा वा अन्य ध्वनिको छेउमा आउँदा यी अक्षरहरूको उच्चारण फरक सुनिन सक्छ। साथै, कोरियालीमा ㄱ, ㄷ, ㅈ, ㅂ का कडा उच्चारण भएका रूपहरू क्रमशः ㅋ, ㅌ, ㅊ, ㅍ हुन्। यी जोडीहरूबीचको मुख्य भिन्नता उच्चारण गर्दा निस्कने हावाको मात्रा हो।",
            soundMappings = listOf(
                Pair("ㄱ", "ख जस्तो"),
                Pair("ㄷ", "थ जस्तो"),
                Pair("ㅂ", "फ जस्तो"),
                Pair("ㅈ", "छ जस्तो")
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
                        BatchimWord("다리미", "iron (clothes)", "आइरन"),
                        BatchimWord("다시", "again", "फेरि"),
                        BatchimWord("다음", "next", "अर्को"),
                        BatchimWord("달", "moon / month", "चन्द्रमा / महिना"),
                        BatchimWord("달리다", "to run", "दौडनु"),
                        BatchimWord("담배", "cigarette", "चुरोट"),
                        BatchimWord("대화", "conversation", "कुराकानी"),
                        BatchimWord("도토리", "acorn", "बाँझको फल"),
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
                        BatchimWord("배추", "napa cabbage", "बन्दागोभी"),
                        BatchimWord("버스", "bus", "बस"),
                        BatchimWord("벌", "bee", "मौरी"),
                        BatchimWord("봄", "spring", "वसन्त ऋतु"),
                        BatchimWord("부모님", "parents", "आमाबुबा"),
                        BatchimWord("부엌", "kitchen", "भान्सा"),
                        BatchimWord("비", "rain", "पानी / वर्षा"),
                        BatchimWord("비누", "soap", "साबुन"),
                        BatchimWord("비행기", "airplane", "हवाईजहाज"),
                        BatchimWord("불", "fire", "आगो"),
                        BatchimWord("불고기", "bulgogi (marinated beef)", "पोलेको मासु"),
                        BatchimWord("비밀", "secret", "रहस्य"),
                        BatchimWord("복도", "hallway", "दालान / गल्ली"),
                        BatchimWord("부탁", "request / favor", "अनुरोध")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅈ",
                    nepaliSound = "छ जस्तो",
                    words = listOf(
                        BatchimWord("자다", "To sleep", "सुत्नु"),
                        BatchimWord("자주", "Often", "प्रायः"),
                        BatchimWord("자리", "Seat / Place", "ठाउँ / आसन"),
                        BatchimWord("자라", "To grow", "बढ्नु"),
                        BatchimWord("자자", "Let's sleep", "सुतौँ"),
                        BatchimWord("저기", "Over there", "त्यहाँ / उतापट्टि"),
                        BatchimWord("저자", "Author", "लेखक"),
                        BatchimWord("저희", "We / Us (polite)", "हामी (आदरार्थी)"),
                        BatchimWord("조개", "Shellfish", "शङ्खेकिरा / समुद्री शङ्खे जीव"),
                        BatchimWord("조리", "Cooking / Preparation", "पकाउने काम"),
                        BatchimWord("조카", "Niece / Nephew", "भतिजा / भतिजी / भान्जा / भान्जी"),
                        BatchimWord("조조", "Early morning (literary)", "बिहान सबेरै"),
                        BatchimWord("주다", "To give", "दिनु"),
                        BatchimWord("주로", "Mainly / Mostly", "मुख्य रूपमा / प्रायः"),
                        BatchimWord("주사", "Injection", "सुई लगाउने काम"),
                        BatchimWord("주제", "Topic / Subject", "विषय"),
                        BatchimWord("주의", "Caution / Attention", "सावधानी / ध्यान"),
                        BatchimWord("지구", "Earth", "पृथ्वी"),
                        BatchimWord("지도", "Map", "नक्सा"),
                        BatchimWord("지우개", "Eraser", "मेट्ने रबर"),
                        BatchimWord("자아", "Ego / Self", "अहम् / आफ्नो व्यक्तित्व"),
                        BatchimWord("자녀", "Children", "छोराछोरी"),
                        BatchimWord("자유", "Freedom", "स्वतन्त्रता"),
                        BatchimWord("자매", "Sisters", "दिदीबहिनी"),
                        BatchimWord("제자", "Disciple / Student", "शिष्य"),
                        BatchimWord("제로", "Zero", "शून्य"),
                        BatchimWord("조화", "Harmony", "सद्भाव / मेलमिलाप"),
                        BatchimWord("주위", "Surroundings", "वरपर / आसपास"),
                        BatchimWord("지지", "Support", "समर्थन")
                    )
                )
            )
        ),

        // Rule 2: 7 आधारभूत 받침 ध्वनिहरू (Single Rule with 7 categories)
        BatchimRule(
            id = "rule_2",
            ruleNumber = 2,
            title = "आधारभूत ७ वटा 받침 ध्वनिहरू",
            summary = "ㄱ(क्), ㄷ(त्), ㅂ(प्), ㅇ(ङ्), ㄹ(ल्), ㄴ(न्), ㅁ(म्)",
            fullExplanation = "कोरियाली भाषामा शब्दको अन्त्यमा (받침 मा) जुनसुकै व्यञ्जन आए पनि, ती सबै केवल यी ७ वटा आधारभूत ध्वनिहरूमा उच्चारण हुन्छन्।",
            notes = "",
            soundMappings = listOf(
                Pair("ㄱ/ㄲ/ㅋ", "क्"),
                Pair("ㄷ/ㅌ/ㅅ/ㅆ/ㅈ/ㅊ", "त्"),
                Pair("ㅂ/ㅍ", "प्"),
                Pair("ㅇ", "ङ्"),
                Pair("ㄹ", "ल्"),
                Pair("ㄴ", "न्"),
                Pair("ㅁ", "म्")
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "ㄱ / ㄲ / ㅋ (क्)",
                    nepaliSound = "क्",
                    explanation = "सिलेबलको अन्त्यमा 받침 को रूपमा ㄱ, ㄲ, वा ㅋ आउँदा, यी तीनवटैको उच्चारण ㄱ (क्) हुन्छ।",
                    words = listOf(
                        BatchimWord("국", "soup / broth", "झोल / सुप"),
                        BatchimWord("책", "book", "किताब"),
                        BatchimWord("부엌", "kitchen", "भान्सा"),
                        BatchimWord("밖", "outside", "बाहिर"),
                        BatchimWord("약", "medicine", "औषधि"),
                        BatchimWord("역", "station", "स्टेशन"),
                        BatchimWord("벽", "wall", "भित्ता"),
                        BatchimWord("목", "neck / throat", "घाँटी"),
                        BatchimWord("턱", "chin", "चिउँडो"),
                        BatchimWord("떡", "rice cake", "चामलको केक"),
                        BatchimWord("박", "gourd", "लौका"),
                        BatchimWord("복", "luck / fortune", "भाग्य"),
                        BatchimWord("속", "inside", "भित्र"),
                        BatchimWord("욕", "insult / curse", "गाली"),
                        BatchimWord("가격", "price", "मूल्य / भाउ"),
                        BatchimWord("자격", "qualification", "योग्यता"),
                        BatchimWord("과학", "science", "विज्ञान"),
                        BatchimWord("수학", "mathematics", "गणित"),
                        BatchimWord("의학", "medical science", "चिकित्सा विज्ञान"),
                        BatchimWord("교복", "school uniform", "विद्यालयको पोसाक")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㄷ / ㅌ / ㅅ / ㅆ / ㅈ / ㅊ (त्)",
                    nepaliSound = "त्",
                    explanation = "सिलेबलको अन्त्यमा 받침 को रूपमा ㄷ, ㅌ, ㅅ, ㅆ, ㅈ, वा ㅊ आउँदा, यी सबैको उच्चारण ㄷ (त्) हुन्छ।",
                    words = listOf(
                        BatchimWord("곧", "soon / shortly", "चाँडै"),
                        BatchimWord("겉", "outside / outer surface", "बाहिरी भाग"),
                        BatchimWord("끝", "end", "अन्त्य"),
                        BatchimWord("밭", "field", "खेत"),
                        BatchimWord("팥", "red bean", "रातो सिमी"),
                        BatchimWord("솥", "pot / cauldron", "ठूलो भाँडो"),
                        BatchimWord("밑", "bottom / underneath", "तल / मुनि"),
                        BatchimWord("옷", "clothes", "लुगा"),
                        BatchimWord("맛", "taste / flavor", "स्वाद"),
                        BatchimWord("곳", "place", "ठाउँ"),
                        BatchimWord("뜻", "meaning / intention", "अर्थ / आशय"),
                        BatchimWord("못", "nail", "काँटी"),
                        BatchimWord("빗", "comb", "काइँयो"),
                        BatchimWord("붓", "writing brush", "लेख्ने ब्रस"),
                        BatchimWord("낫", "sickle", "हँसिया"),
                        BatchimWord("벗", "friend / companion", "साथी"),
                        BatchimWord("낮", "daytime", "दिनको समय"),
                        BatchimWord("빚", "debt", "ऋण"),
                        BatchimWord("젖", "breast / breast milk", "स्तन / आमाको दूध"),
                        BatchimWord("꽃", "flower", "फूल"),
                        BatchimWord("빛", "light", "प्रकाश"),
                        BatchimWord("덫", "trap", "पासो")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅂ / ㅍ (प्)",
                    nepaliSound = "प्",
                    explanation = "सिलेबलको अन्त्यमा 받침 को रूपमा ㅂ वा ㅍ आउँदा, दुवैको उच्चारण ㅂ (प्) हुन्छ।",
                    words = listOf(
                        BatchimWord("밥", "rice / meal", "भात / खाना"),
                        BatchimWord("입", "mouth", "मुख"),
                        BatchimWord("집", "house / home", "घर"),
                        BatchimWord("컵", "cup", "कप"),
                        BatchimWord("앞", "front", "अगाडि"),
                        BatchimWord("옆", "side / beside", "छेउ"),
                        BatchimWord("숲", "forest", "जंगल"),
                        BatchimWord("잎", "leaf", "पात"),
                        BatchimWord("답", "answer", "उत्तर"),
                        BatchimWord("법", "law / method", "कानुन / तरिका"),
                        BatchimWord("십", "ten", "दस"),
                        BatchimWord("급", "level / grade", "स्तर / श्रेणी"),
                        BatchimWord("합", "sum / total", "योग / जम्मा"),
                        BatchimWord("업", "business / industry", "व्यवसाय / उद्योग")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅇ (ङ्)",
                    nepaliSound = "ङ्",
                    explanation = "सिलेबलको अन्त्यमा 받침 को रूपमा ㅇ आउँदा, यसको उच्चारण ㅇ (ङ्) हुन्छ।",
                    words = listOf(
                        BatchimWord("강", "river", "नदी"),
                        BatchimWord("방", "room", "कोठा"),
                        BatchimWord("공", "ball", "बल"),
                        BatchimWord("콩", "bean", "सिमी"),
                        BatchimWord("빵", "bread", "रोटी / ब्रेड"),
                        BatchimWord("땅", "land / ground", "जमिन"),
                        BatchimWord("병", "bottle", "बोतल"),
                        BatchimWord("창", "window", "झ्याल"),
                        BatchimWord("상", "table / award / prize", "टेबल / पुरस्कार"),
                        BatchimWord("장", "sheet / page / chapter", "पाना / अध्याय"),
                        BatchimWord("양", "sheep / amount", "भेडा / मात्रा"),
                        BatchimWord("왕", "king", "राजा"),
                        BatchimWord("형", "older brother (for a male)", "दाइ"),
                        BatchimWord("생", "student / life", "विद्यार्थी / जीवन"),
                        BatchimWord("성", "surname / castle", "थर / किल्ला"),
                        BatchimWord("송", "pine tree", "सल्लाको रूख"),
                        BatchimWord("종", "bell", "घण्टी"),
                        BatchimWord("중", "middle / among", "बीच / मध्य"),
                        BatchimWord("청", "blue-green / request", "नीलो-हरियो / अनुरोध"),
                        BatchimWord("총", "total / gun", "जम्मा / बन्दुक"),
                        BatchimWord("통", "container / barrel", "भाँडो / कन्टेनर"),
                        BatchimWord("동", "east / neighborhood / building", "पूर्व / टोल / भवन"),
                        BatchimWord("홍", "red", "रातो"),
                        BatchimWord("항", "port / harbor", "बन्दरगाह")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㄹ (ल्)",
                    nepaliSound = "ल्",
                    explanation = "सिलेबलको अन्त्यमा 받침 को रूपमा ㄹ आउँदा, यसको उच्चारण ㄹ (ल्) हुन्छ।",
                    words = listOf(
                        BatchimWord("말", "words / speech", "शब्द / कुरा"),
                        BatchimWord("발", "foot", "खुट्टा"),
                        BatchimWord("달", "moon", "चन्द्रमा"),
                        BatchimWord("길", "road / way", "बाटो"),
                        BatchimWord("물", "water", "पानी"),
                        BatchimWord("불", "fire", "आगो"),
                        BatchimWord("술", "alcohol / liquor", "मदिरा"),
                        BatchimWord("칼", "knife", "चक्कु"),
                        BatchimWord("팔", "arm", "हात"),
                        BatchimWord("별", "star", "तारा"),
                        BatchimWord("철", "iron", "फलाम"),
                        BatchimWord("돌", "stone", "ढुङ्गा"),
                        BatchimWord("솔", "pine tree", "सल्लाको रूख"),
                        BatchimWord("꿀", "honey", "मह"),
                        BatchimWord("쌀", "rice", "चामल"),
                        BatchimWord("딸", "daughter", "छोरी")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㄴ (न्)",
                    nepaliSound = "न्",
                    explanation = "सिलेबलको अन्त्यमा 받침 को रूपमा ㄴ आउँदा, यसको उच्चारण ㄴ (न्) हुन्छ।",
                    words = listOf(
                        BatchimWord("산", "mountain", "पहाड"),
                        BatchimWord("손", "hand", "हात"),
                        BatchimWord("눈", "eye / snow", "आँखा / हिउँ"),
                        BatchimWord("문", "door", "ढोका"),
                        BatchimWord("돈", "money", "पैसा"),
                        BatchimWord("반", "class / half", "कक्षा / आधा"),
                        BatchimWord("잔", "cup / glass", "कप / गिलास"),
                        BatchimWord("전", "before / former", "अघि / पूर्व"),
                        BatchimWord("선", "line", "रेखा"),
                        BatchimWord("간", "liver / between", "कलेजो / बीच"),
                        BatchimWord("단", "stage / unit", "चरण / एकाइ"),
                        BatchimWord("분", "minute / person", "मिनेट / व्यक्ति"),
                        BatchimWord("신", "god / deity", "देवता"),
                        BatchimWord("진", "truth / real", "सत्य / वास्तविक"),
                        BatchimWord("친", "close / friendly", "घनिष्ठ / मिल्ने"),
                        BatchimWord("천", "thousand", "हजार"),
                        BatchimWord("년", "year", "वर्ष")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅁ (म्)",
                    nepaliSound = "म्",
                    explanation = "सिलेबलको अन्त्यमा 받침 को रूपमा ㅁ आउँदा, यसको उच्चारण ㅁ (म्) हुन्छ।",
                    words = listOf(
                        BatchimWord("밤", "night", "रात"),
                        BatchimWord("감", "persimmon", "हलुवाबेद"),
                        BatchimWord("곰", "bear", "भालु"),
                        BatchimWord("김", "seaweed", "समुद्री साग"),
                        BatchimWord("금", "gold", "सुन"),
                        BatchimWord("꿈", "dream", "सपना"),
                        BatchimWord("봄", "spring", "वसन्त"),
                        BatchimWord("섬", "island", "टापु"),
                        BatchimWord("솜", "cotton", "कपास"),
                        BatchimWord("몸", "body", "शरीर"),
                        BatchimWord("마음", "heart / mind", "मन"),
                        BatchimWord("이름", "name", "नाम"),
                        BatchimWord("사람", "person", "व्यक्ति / मान्छे"),
                        BatchimWord("바람", "wind", "हावा"),
                        BatchimWord("구름", "cloud", "बादल"),
                        BatchimWord("처음", "first / beginning", "पहिलोपटक / सुरुवात"),
                        BatchimWord("여름", "summer", "गर्मी याम")
                    )
                )
            )
        ),

        // Rule 3: 연음 — 받침 अर्को अक्षरमा जोडिने (Liaison)
        BatchimRule(
            id = "rule_3",
            ruleNumber = 3,
            title = "연음 — 받침 अर्को अक्षरमा जोडिने",
            summary = "받침 + ㅇ (स्वर) आउँदा 받침 पछिल्लो अक्षरमा सर्छ",
            fullExplanation = "받침 भएको अक्षरपछि ㅇ बाट सुरु हुने स्वरयुक्त अक्षर आएमा, 받침 को आवाज प्रायः पछिल्लो अक्षरमा सर्छ।\n\nउदाहरणका लागि: '먹어요' लेखिए तापनि पढ्दा [머거요] (म-ग-यो) उच्चारण गरिन्छ।",
            notes = "यो नियम कोरियाली भाषामा सबैभन्दा धेरै प्रयोग हुने प्राकृतिक उच्चारण नियम हो। ㅇ अक्षर जब अक्षरको सुरुमा आउँछ, यसको आफ्नै कुनै आवाज हुँदैन (silent हुन्छ), त्यसैले अघिल्लो 받침 त्यहाँ सरेर उच्चारण हुन्छ।",
            soundMappings = listOf(
                Pair("받침 + ㅇ", "पछिल्लो अक्षरमा सर्ने")
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "연음 उदाहरणहरू",
                    nepaliSound = "पछिल्लो अक्षरमा सर्ने",
                    words = listOf(
                        BatchimWord("먹어요 → [머거요]", "to eat", "खानु"),
                        BatchimWord("읽어요 → [일거요]", "to read", "पढ्नु"),
                        BatchimWord("집에 → [지베]", "at/to home", "घरमा / घरतिर"),
                        BatchimWord("한국어 → [한구거]", "Korean language", "कोरियाली भाषा"),
                        BatchimWord("책을 → [채글]", "book (object)", "किताबलाई"),
                        BatchimWord("밥을 → [바블]", "rice/meal (object)", "भातलाई / खानालाई"),
                        BatchimWord("옷이 → [오시]", "clothes (subject)", "लुगा"),
                        BatchimWord("꽃이 → [꼬치]", "flower (subject)", "फूल"),
                        BatchimWord("문을 → [무늘]", "door (object)", "ढोकालाई"),
                        BatchimWord("물이 → [무리]", "water (subject)", "पानी"),
                        BatchimWord("길을 → [기를]", "road (object)", "बाटोलाई"),
                        BatchimWord("사람이 → [사라미]", "person (subject)", "व्यक्ति"),
                        BatchimWord("음악을 → [으마글]", "music (object)", "सङ्गीतलाई"),
                        BatchimWord("이름이 → [이르미]", "name (subject)", "नाम"),
                        BatchimWord("발음이 → [바르미]", "pronunciation (subject)", "उच्चारण"),
                        BatchimWord("마음을 → [마으믈]", "heart/mind (object)", "मनलाई")
                    )
                )
            )
        ),

        // Rule 4: ㅎ सम्बन्धी उच्चारण परिवर्तन (ㅎ हराउने र हावायुक्त बन्ने)
        BatchimRule(
            id = "rule_4",
            ruleNumber = 4,
            title = "ㅎ सम्बन्धी उच्चारण परिवर्तन",
            summary = "ㅎ 탈락 (ㅎ हराउने) र ㅎ + ㄱ/ㄷ/ㅂ/ㅈ → ㅋ/ㅌ/ㅍ/ㅊ (हावायुक्त बन्ने)",
            fullExplanation = "कोरियाली भाषामा ㅎ सँग सम्बन्धित दुई मुख्य उच्चारण परिवर्तन हुन्छन्:\n\n1. ㅎ 탈락 (ㅎ हराउने): केही शब्दमा ㅎ पछि स्वर आएमा ㅎ को आवाज हराउँछ। विशेष गरी क्रियाको रूप परिवर्तन हुँदा यस्तो हुन्छ।\n\n2. ㅎ + ㄱ/ㄷ/ㅂ/ㅈ → हावायुक्त व्यञ्जन बन्ने: ㅎ र ㄱ, ㄷ, ㅂ वा ㅈ नजिकै आउँदा दुवैको आवाज मिलेर क्रमशः ㅋ, ㅌ, ㅍ वा ㅊ जस्तो सुनिन सक्छ।",
            notes = "ㅎ 탈락 मा: 좋아요 [조아요], 많아요 [마나요]\nमहाप्राणीकरण (격음화) मा: 놓고 [노코], 좋다 [조타], 입학 [이팍]",
            soundMappings = listOf(
                Pair("ㅎ + स्वर", "ㅎ हराउने (탈락)"),
                Pair("ㅎ + ㄱ/ㄷ/ㅂ/ㅈ", "ㅋ/ㅌ/ㅍ/ㅊ (महाप्राण)")
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "ㅎ 탈락 (ㅎ हराउने)",
                    nepaliSound = "ㅎ को आवाज हराउँछ",
                    words = listOf(
                        BatchimWord("좋아요 → [조아요]", "to be good / to like", "राम्रो हुनु / मन पराउनु"),
                        BatchimWord("놓아요 → [노아요]", "to put/place", "राख्नु"),
                        BatchimWord("낳아요 → [나아요]", "to give birth", "जन्म दिनु"),
                        BatchimWord("좋아 → [조아]", "good / like", "राम्रो / मन पराउनु"),
                        BatchimWord("놓아 → [노아]", "put/place", "राख"),
                        BatchimWord("낳아 → [나아]", "give birth", "जन्म देऊ"),
                        BatchimWord("많아요 → [마나요]", "to be many/much", "धेरै हुनु"),
                        BatchimWord("싫어요 → [시러요]", "to dislike", "मन नपर्नु"),
                        BatchimWord("싫어 → [시러]", "dislike", "मन पर्दैन"),
                        BatchimWord("쌓아요 → [싸아요]", "to pile up", "थुपार्नु")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "ㅎ + ㄱ/ㄷ/ㅂ/ㅈ → ㅋ/ㅌ/ㅍ/ㅊ",
                    nepaliSound = "हावायुक्त व्यञ्जन बन्ने",
                    words = listOf(
                        BatchimWord("놓고 → [노코]", "put and", "राखेर"),
                        BatchimWord("좋고 → [조코]", "good and", "राम्रो र"),
                        BatchimWord("좋다 → [조타]", "to be good", "राम्रो हुनु"),
                        BatchimWord("파랗다 → [파라타]", "to be blue", "नीलो हुनु"),
                        BatchimWord("파랗고 → [파라코]", "blue and", "नीलो र"),
                        BatchimWord("어떻게 → [어떠케]", "how", "कसरी"),
                        BatchimWord("막히다 → [마키다]", "to be blocked", "अवरुद्ध हुनु"),
                        BatchimWord("읽히다 → [일키다]", "to be read", "पढिनु"),
                        BatchimWord("역할 → [여칼]", "role", "भूमिका"),
                        BatchimWord("입학 → [이팍]", "school admission", "भर्ना"),
                        BatchimWord("입학하다 → [이파카다]", "to enter a school", "विद्यालयमा भर्ना हुनु"),
                        BatchimWord("잡히다 → [자피다]", "to be caught", "समातिनु"),
                        BatchimWord("맞히다 → [마치다]", "to get right / guess correctly", "सही उत्तर दिनु"),
                        BatchimWord("꽂히다 → [꼬치다]", "to be stuck in", "गाडिनु"),
                        BatchimWord("못하다 → [모타다]", "to be unable to do", "गर्न नसक्नु"),
                        BatchimWord("맏형 → [마텽]", "eldest brother", "जेठो दाजु")
                    )
                )
            )
        ),

        // Rule 5: 구개음화 — ㄷ/ㅌ + 이 → ㅈ/ㅊ (Palatalization)
        BatchimRule(
            id = "rule_5",
            ruleNumber = 5,
            title = "구개음화 — ㄷ/ㅌ + 이 → ㅈ/ㅊ",
            summary = "ㄷ + 이 → [지], ㅌ + 이 → [치]",
            fullExplanation = "ㄷ 받침 पछि 이 वा त्यससँग सम्बन्धित स्वर-संयोजन आउँदा ㅈ जस्तो सुनिन्छ।\nㅌ 받침 आएमा ㅊ जस्तो सुनिन्छ।\n\nउदाहरणका लागि: '같이' लेखिए पनि [가치] (गा-छि) र '굳이' लेखिए पनि [구지] (गु-जि) उच्चारण गरिन्छ।",
            notes = "यो तालव्य ध्वनि (Palatalization) को नियम हो। जिब्रोको स्थिति तालु नजिक पुगेर यो उच्चारण स्वाभाविक बन्छ।",
            soundMappings = listOf(
                Pair("ㄷ + 이", "[지]"),
                Pair("ㅌ + 이", "[치]")
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "구개음화 उदाहरणहरू",
                    nepaliSound = "ㅈ / ㅊ ध्वनि बन्ने",
                    words = listOf(
                        BatchimWord("굳이 → [구지]", "insistently / unnecessarily", "जिद्दी गरेर / अनावश्यक रूपमा"),
                        BatchimWord("맏이 → [마지]", "eldest child", "जेठो सन्तान"),
                        BatchimWord("해돋이 → [해도지]", "sunrise", "सूर्योदय"),
                        BatchimWord("같이 → [가치]", "together / like", "सँगै / जस्तै"),
                        BatchimWord("밭이 → [바치]", "field (subject)", "खेत"),
                        BatchimWord("붙이다 → [부치다]", "to attach", "टाँस्नु"),
                        BatchimWord("끝이 → [끄치]", "end (subject)", "अन्त्य"),
                        BatchimWord("밑이 → [미치]", "bottom (subject)", "तलको भाग"),
                        BatchimWord("낱낱이 → [난ना치]", "individually / one by one", "एक-एक गरी")
                    )
                )
            )
        ),

        // Rule 6: 겹받침 — दोहोरो 받침
        BatchimRule(
            id = "rule_6",
            ruleNumber = 6,
            title = "겹받침 — दोहोरो 받침 नियम",
            summary = "ㄻ, ㄿ, ㄺ मा पछाडिको; अन्यमा प्रायः अगाडिको; स्वर आउँदा दुवै छुट्टिने",
            fullExplanation = "겹받침 भनेको एउटै कोरियाली अक्षरको तल दुईवटा व्यञ्जन हुनु हो। शब्दको अन्त्यमा वा अर्को व्यञ्जन आउँदा सामान्यतया एउटा व्यञ्जनको आवाज मात्र सुनिन्छ।\n\nमुख्य नियम:\n1. ㄻ, ㄿ र ㄺ मा सामान्यतया पछाडिको 받침 उच्चारण हुन्छ।\n2. अन्य धेरै 겹받침 मा अगाडिको 받침 उच्चारण हुन्छ।\n3. 겹받침 पछि स्वर आएमा: पछिल्लो अक्षर स्वरबाट सुरु भएमा प्रायः एउटा 받침 अघिल्लो अक्षरमा रहन्छ र अर्को पछिल्लो अक्षरमा जोडिन्छ।",
            notes = "अपवाद: ㄺ पछि ㄱ आएमा केही शब्दमा अगाडिको ㄹ उच्चारण हुन्छ (जस्तै: 읽고 → [일꼬], 읽기 → [일끼])।",
            soundMappings = listOf(
                Pair("ㄻ, ㄿ, ㄺ", "पछाडिको 받침"),
                Pair("अन्य 겹받침", "अगाडिको 받침"),
                Pair("겹받침 + स्वर", "दुवै छुट्ने")
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "पछाडिको उच्चारण (ㄻ, ㄿ, ㄺ)",
                    nepaliSound = "पछाडिको ध्वनि आउने",
                    words = listOf(
                        BatchimWord("삶 → [삼]", "life", "जीवन"),
                        BatchimWord("젊다 → [점따]", "to be young", "जवान हुनु"),
                        BatchimWord("젊고 → [점꼬]", "young and", "जवान र"),
                        BatchimWord("읊다 → [읍따]", "to recite", "वाचन गर्नु"),
                        BatchimWord("읊고 → [읍꼬]", "recite and", "वाचन गरेर"),
                        BatchimWord("읽다 → [익따]", "to read", "पढ्नु"),
                        BatchimWord("맑다 → [막따]", "to be clear", "सफा हुनु"),
                        BatchimWord("늙다 → [늑따]", "to grow old", "बूढो हुनु"),
                        BatchimWord("읽고 → [일꼬]", "read and (अपवाद)", "पढेर"),
                        BatchimWord("읽기 → [일끼]", "reading (अपवाद)", "पढ्ने काम")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "अगाडिको उच्चारण (अन्य 겹받침)",
                    nepaliSound = "अगाडिको ध्वनि आउने",
                    words = listOf(
                        BatchimWord("몫 → [목]", "share/portion", "हिस्सा"),
                        BatchimWord("앉다 → [안따]", "to sit", "बस्नु"),
                        BatchimWord("앉고 → [안꼬]", "sit and", "बसेर / बस्छ र"),
                        BatchimWord("많다 → [만타]", "to be many/much", "धेरै हुनु"),
                        BatchimWord("많고 → [만코]", "many and", "धेरै र"),
                        BatchimWord("넓다 → [널따]", "to be wide", "फराकिलो हुनु"),
                        BatchimWord("넓고 → [널꼬]", "wide and", "फराकिलो र"),
                        BatchimWord("핥다 → [할따]", "to lick", "चाट्नु"),
                        BatchimWord("잃다 → [일타]", "to lose", "गुमाउनु"),
                        BatchimWord("끊다 → [끈타]", "to cut off/stop", "काट्नु / रोक्नु"),
                        BatchimWord("값 → [갑]", "price/value", "मूल्य"),
                        BatchimWord("없다 → [업따]", "to not exist / not have", "नहुनु"),
                        BatchimWord("밟다 → [밥따]", "to step on", "टेक्नु"),
                        BatchimWord("외곬 → [외골]", "single-mindedness / one track", "एउटै बाटोमा लाग्ने स्वभाव")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "겹받침 पछि स्वर आउँदा",
                    nepaliSound = "एउटा अघि, अर्को पछि",
                    words = listOf(
                        BatchimWord("닭이 → [달기]", "chicken (subject)", "कुखुरा"),
                        BatchimWord("읽어요 → [일거요]", "to read", "पढ्नु"),
                        BatchimWord("흙으로 → [흘그로]", "with/by soil", "माटोले / माटोद्वारा"),
                        BatchimWord("앉아요 → [안자요]", "to sit", "बस्नु"),
                        BatchimWord("앉으니까 → [안즈니까]", "because (someone) sits", "बसेकाले"),
                        BatchimWord("넓어요 → [널버요]", "to be wide", "फराकिलो हुनु"),
                        BatchimWord("짧아요 → [짤바요]", "to be short", "छोटो हुनु"),
                        BatchimWord("삶은 → [살믄]", "life (topic)", "जीवन"),
                        BatchimWord("없어요 → [업써요]", "there isn't / don't have", "छैन"),
                        BatchimWord("값이 → [갑씨]", "price/value (subject)", "मूल्य")
                    )
                )
            )
        ),

        // Rule 7: 된소리되기 — क्, त्, प् पछि कडा व्यञ्जन (Tensification)
        BatchimRule(
            id = "rule_7",
            ruleNumber = 7,
            title = "된소리되기 — क्, त्, प् पछि कडा व्यञ्जन",
            summary = "क्/त्/प् + ㄱ, ㄷ, ㅂ, ㅈ → ㄲ, ㄸ, ㅃ, ㅉ",
            fullExplanation = "अघिल्लो 받침 को अन्तिम आवाज क्, त् वा प् हुँदा त्यसपछि ㄱ, ㄷ, ㅂ वा ㅈ आएमा पछिल्लो व्यञ्जन क्रमशः ㄲ, ㄸ, ㅃ वा ㅉ जस्तो कडा भएर उच्चारण हुन्छ।\n\n1. क् (ㄱ, ㄲ, ㅋ समूह) पछि कडा हुने\n2. त् (ㄷ, ㅌ, ㅊ, ㅈ समूह) पछि कडा हुने\n3. प् (ㅂ, ㅍ समूह) पछि कडा हुने",
            notes = "यो नियमले शब्दलाई स्पष्ट र दृढ बनाउँछ। जस्तै '학교' लेखे पनि उच्चारण [학꾜] (हाक्-क्यो) हुन्छ।",
            soundMappings = listOf(
                Pair("क् + व्यञ्जन", "कडा (ㄲ, ㄸ, ㅃ, ㅉ)"),
                Pair("त् + व्यञ्जन", "कडा (ㄲ, ㄸ, ㅃ, ㅉ)"),
                Pair("प् + व्यञ्जन", "कडा (ㄲ, ㄸ, ㅃ, ㅉ)")
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "क् पछि कडा व्यञ्जन",
                    nepaliSound = "ㄲ, ㄸ, ㅃ, ㅉ",
                    words = listOf(
                        BatchimWord("학교 → [학꾜]", "school", "विद्यालय"),
                        BatchimWord("식당 → [식땅]", "restaurant/dining hall", "रेस्टुरेन्ट / भोजनालय"),
                        BatchimWord("숙제 → [숙쩨]", "homework", "गृहकार्य"),
                        BatchimWord("국밥 → [국빱]", "rice soup", "भातको झोल"),
                        BatchimWord("부엌도 → [부억또]", "kitchen, too", "भान्सा पनि"),
                        BatchimWord("밖도 → [박또]", "outside, too", "बाहिर पनि"),
                        BatchimWord("책상 → [책쌍]", "desk", "लेख्ने टेबल"),
                        BatchimWord("국수 → [국쑤]", "noodles", "चाउचाउ"),
                        BatchimWord("먹고 → [먹꼬]", "eat and", "खाएर / खान्छ र"),
                        BatchimWord("깎다 → [깍따]", "to cut/shave", "काट्नु")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "त् पछि कडा व्यञ्जन",
                    nepaliSound = "ㄲ, ㄸ, ㅃ, ㅉ",
                    words = listOf(
                        BatchimWord("숟가락 → [숟까락]", "spoon", "चम्चा"),
                        BatchimWord("듣기 → [듣끼]", "listening", "सुन्ने अभ्यास"),
                        BatchimWord("있다 → [읻따]", "to exist / have", "हुनु / सँग हुनु"),
                        BatchimWord("낮잠 → [낟짬]", "nap", "छोटो निद्रा"),
                        BatchimWord("꽃다발 → [꼳따발]", "bouquet", "फूलको गुच्छा"),
                        BatchimWord("옷고름 → [옫꼬름]", "clothing tie", "लुगाको तुना"),
                        BatchimWord("믿다 → [믿따]", "to believe/trust", "विश्वास गर्नु"),
                        BatchimWord("받다 → [받따]", "to receive", "पाउनु"),
                        BatchimWord("묻고 → [묻꼬]", "ask and", "सोधेर / सोध्छ र"),
                        BatchimWord("끝까지 → [끋까지]", "until the end", "अन्त्यसम्म")
                    )
                ),
                BatchimConsonantGroup(
                    consonant = "प् पछि कडा व्यञ्जन",
                    nepaliSound = "ㄲ, ㄸ, ㅃ, ㅉ",
                    words = listOf(
                        BatchimWord("옆집 → [엽찝]", "neighboring house", "छिमेकीको घर"),
                        BatchimWord("덮밥 → [덥빱]", "rice topped with food", "माथि परिकार राखिएको भात"),
                        BatchimWord("입구 → [입꾸]", "entrance", "प्रवेशद्वार"),
                        BatchimWord("합격 → [합껵]", "passing an exam", "उत्तीर्ण हुनु"),
                        BatchimWord("잡지 → [잡찌]", "magazine", "पत्रिका"),
                        BatchimWord("집들이 → [집뜨리]", "housewarming party", "नयाँ घरको भोज"),
                        BatchimWord("밥상 → [밥쌍]", "dining table", "खाने टेबल"),
                        BatchimWord("접시 → [접씨]", "plate/dish", "थाल"),
                        BatchimWord("값지다 → [갑찌다]", "to be valuable", "मूल्यवान् हुनु"),
                        BatchimWord("국밥집 → [국빱찝]", "rice-soup restaurant", "भातको झोल पाइने रेस्टुरेन्ट")
                    )
                )
            )
        ),

        // Rule 8: ㄹ 받침 पछि कडा व्यञ्जन
        BatchimRule(
            id = "rule_8",
            ruleNumber = 8,
            title = "ㄹ 받침 पछि कडा व्यञ्जन",
            summary = "केही शब्दमा ㄹ + ㄱ, ㄷ, ㅂ, ㅈ → कडा आवाज",
            fullExplanation = "केही शब्दमा ㄹ 받침 पछि ㄱ, ㄷ, ㅂ वा ㅈ आएमा पछिल्लो व्यञ्जन कडा भएर उच्चारण हुन्छ। यो सबै शब्दमा लागू हुँदैन, तर धेरै प्रचलित शब्दहरूमा यो नियम देखिन्छ।",
            notes = "उदाहरण: 발바닥 → [발빠닥], 갈등 → [갈뜽], 글자 → [글짜]",
            soundMappings = listOf(
                Pair("ㄹ + ㄱ/ㄷ/ㅂ/ㅈ", "कडा उच्चारण (ㄲ/ㄸ/ㅃ/ㅉ)")
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "ㄹ पछि कडा व्यञ्जन उदाहरणहरू",
                    nepaliSound = "कडा ध्वनि",
                    words = listOf(
                        BatchimWord("발바닥 → [발빠닥]", "sole of the foot", "पैतालाको तल"),
                        BatchimWord("결과 → [결꽈]", "result", "नतिजा"),
                        BatchimWord("발달 → [발딸]", "development", "विकास"),
                        BatchimWord("술병 → [술뼝]", "bottle of alcohol", "रक्सीको बोतल"),
                        BatchimWord("글자 → [글짜]", "letter/character", "अक्षर"),
                        BatchimWord("갈등 → [갈뜽]", "conflict", "द्वन्द्व"),
                        BatchimWord("불교 → [불꾜]", "Buddhism", "बौद्ध धर्म"),
                        BatchimWord("물가 → [물까]", "prices/cost of living", "बजारभाउ"),
                        BatchimWord("발전 → [발쩐]", "development/progress", "प्रगति"),
                        BatchimWord("절도 → [절또]", "theft", "चोरी")
                    )
                )
            )
        ),

        // Rule 9: 비음화 (1) — क् + ㄴ/ㅁ → ㅇ
        BatchimRule(
            id = "rule_9",
            ruleNumber = 9,
            title = "비음화 (१) — क् + ㄴ/ㅁ → ㅇ",
            summary = "क् (ㄱ, ㄲ, ㅋ) + ㄴ/ㅁ आउँदा अघिल्लो क् → ㅇ (ङ्) बन्छ",
            fullExplanation = "क् जस्तो सुनिने 받침 पछि ㄴ वा ㅁ आएमा अघिल्लो 받침 को आवाज ㅇ जस्तो नाकबाट निस्कने आवाजमा बदलिन्छ।\n\nउदाहरणका लागि: '국물' लेखिए पनि पढ्दा [궁물] (गुङ-मुल) र '작년' लेखिए पनि [장년] (जाङ-न्यन) उच्चारण गरिन्छ।",
            notes = "यो नासिक्यीकरण (Nasalization) को पहिलो नियम हो। यसले बोल्दा जिब्रो र मुखको चाललाई निकै सहज बनाउँछ।",
            soundMappings = listOf(
                Pair("क् + ㄴ/ㅁ", "अघिल्लो क् → ㅇ (ङ्)")
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "क् + ㄴ/ㅁ → ㅇ उदाहरणहरू",
                    nepaliSound = "ㅇ (ङ्) मा परिवर्तन",
                    words = listOf(
                        BatchimWord("국물 → [궁물]", "soup/broth", "झोल"),
                        BatchimWord("백만 → [뱅만]", "one million", "दस लाख"),
                        BatchimWord("작년 → [장년]", "last year", "गत वर्ष"),
                        BatchimWord("학년 → [항년]", "school year/grade", "कक्षा"),
                        BatchimWord("박물관 → [방물관]", "museum", "सङ्ग्रहालय"),
                        BatchimWord("닦는 → [당는]", "cleaning/wiping", "पुछ्दै"),
                        BatchimWord("막내 → [망내]", "youngest child", "कान्छो सन्तान"),
                        BatchimWord("깎는 → [깡는]", "cutting/shaving", "काट्दै"),
                        BatchimWord("먹는 → [멍는]", "eating", "खाँदै"),
                        BatchimWord("한국말 → [한궁말]", "Korean speech", "कोरियाली भाषा"),
                        BatchimWord("국문 → [궁문]", "Korean writing", "कोरियाली लेखन"),
                        BatchimWord("식물 → [싱물]", "plant", "वनस्पति"),
                        BatchimWord("찍는 → [찡는]", "taking a picture", "फोटो खिच्दै"),
                        BatchimWord("부엌만 → [부엉만]", "kitchen only", "भान्सा मात्र")
                    )
                )
            )
        ),

        // Rule 10: 비음화 (2) — त् + ㄴ/ㅁ → ㄴ
        BatchimRule(
            id = "rule_10",
            ruleNumber = 10,
            title = "비음화 (२) — त् + ㄴ/ㅁ → ㄴ",
            summary = "त् (ㄷ, ㅌ, ㅅ, ㅆ, ㅈ, ㅊ) + ㄴ/ㅁ आउँदा अघिल्लो त् → ㄴ (न्) बन्छ",
            fullExplanation = "त् जस्तो सुनिने 받침 पछि ㄴ वा ㅁ आएमा अघिल्लो 받침 को आवाज ㄴ जस्तो हुन्छ।\n\nउदाहरणका लागि: '끝내다' लेखिए पनि पढ्दा [끈내다] (क्न-नै-दा) र '맞는' लेखिए पनि [만는] (मान-ने) उच्चारण हुन्छ।",
            notes = "त् वर्गका सबै व्यञ्जन (ㄷ, ㅌ, ㅅ, ㅆ, ㅈ, ㅊ) पछाडि ㄴ वा ㅁ आउनासाथ यो नियम स्वतः लागू हुन्छ।",
            soundMappings = listOf(
                Pair("त् + ㄴ/ㅁ", "अघिल्लो त् → ㄴ (न्)")
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "त् + ㄴ/ㅁ → ㄴ उदाहरणहरू",
                    nepaliSound = "ㄴ (न्) मा परिवर्तन",
                    words = listOf(
                        BatchimWord("웃는 → [운는]", "smiling/laughing", "हाँस्दै"),
                        BatchimWord("맞는 → [만는]", "correct / fitting", "सही / मिल्ने"),
                        BatchimWord("있는 → [인는]", "existing / having", "भएको"),
                        BatchimWord("맛만 → [만만]", "taste only", "स्वाद मात्र"),
                        BatchimWord("끝내다 → [끈내다]", "to finish", "समाप्त गर्नु"),
                        BatchimWord("꽃나무 → [꼰나무]", "flowering tree", "फूल्ने रूख"),
                        BatchimWord("닫는 → [단는]", "closing", "बन्द गर्दै"),
                        BatchimWord("걷는 → [건는]", "walking", "हिँड्दै"),
                        BatchimWord("받는 → [반는]", "receiving", "प्राप्त गर्दै"),
                        BatchimWord("믿는 → [민는]", "believing", "विश्वास गर्दै"),
                        BatchimWord("씻는 → [씬는]", "washing", "धुँदै"),
                        BatchimWord("쫓는 → [쫀는]", "chasing", "खेदाउँदै"),
                        BatchimWord("옷만 → [온만]", "clothes only", "लुगा मात्र"),
                        BatchimWord("밭만 → [반만]", "field only", "खेत मात्र")
                    )
                )
            )
        ),

        // Rule 11: 비음화 (3) — प् + ㄴ/ㅁ → ㅁ
        BatchimRule(
            id = "rule_11",
            ruleNumber = 11,
            title = "비음화 (३) — प् + ㄴ/ㅁ → ㅁ",
            summary = "प् (ㅂ, ㅍ) + ㄴ/ㅁ आउँदा अघिल्लो प् → ㅁ (म्) बन्छ",
            fullExplanation = "प् जस्तो सुनिने 받침 पछि ㄴ वा ㅁ आएमा अघिल्लो 받침 को आवाज ㅁ जस्तो नाकबाट निस्कने आवाजमा बदलिन्छ।\n\nसबैभन्दा सामान्य उदाहरण: '입니다' लेखिए तापनि पढ्दा [임니다] (इम-नि-दा) र '감사합니다' लेखिए पनि [감사함니다] (खाम-सा-हाम-नि-दा) उच्चारण गरिन्छ।",
            notes = "कोरियाली भाषामा 'ㅂ니다' अन्त्य हुने सबै औपचारिक वाक्यहरूमा यो नियम लागू हुन्छ।",
            soundMappings = listOf(
                Pair("प् + ㄴ/ㅁ", "अघिल्लो प् → ㅁ (म्)")
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "प् + ㄴ/ㅁ → ㅁ उदाहरणहरू",
                    nepaliSound = "ㅁ (म्) मा परिवर्तन",
                    words = listOf(
                        BatchimWord("입니다 → [임니다]", "is/am/are (formal)", "हो / हुनुहुन्छ (औपचारिक)"),
                        BatchimWord("감사합니다 → [감사함니다]", "thank you", "धन्यवाद"),
                        BatchimWord("밥맛 → [밤맏]", "taste of rice/food", "भातको स्वाद"),
                        BatchimWord("앞날 → [암날]", "future days", "आउने दिनहरू"),
                        BatchimWord("앞문 → [암문]", "front door", "अगाडिको ढोका"),
                        BatchimWord("집만 → [짐만]", "house only", "घर मात्र"),
                        BatchimWord("잡는 → [잠는]", "catching/holding", "समात्दै"),
                        BatchimWord("씹는 → [씸는]", "chewing", "चपाउँदै"),
                        BatchimWord("없는 → [엄는]", "not existing / not having", "नभएको"),
                        BatchimWord("덮는 → [덤는]", "covering", "छोप्दै"),
                        BatchimWord("숲만 → [숨만]", "forest only", "वन मात्र"),
                        BatchimWord("입만 → [임만]", "mouth only", "मुख मात्र"),
                        BatchimWord("밥물 → [밤물]", "rice water", "भातको माड")
                    )
                )
            )
        ),

        // Rule 12: 유음화 — ㄴ + ㄹ वा ㄹ + ㄴ → ㄹㄹ
        BatchimRule(
            id = "rule_12",
            ruleNumber = 12,
            title = "유음화 — ㄴ + ㄹ वा ㄹ + ㄴ → ㄹㄹ",
            summary = "ㄴ र ㄹ सँगै आउँदा दुवै 'ㄹㄹ' (ल्ल) जस्तो उच्चारण हुन्छ",
            fullExplanation = "ㄴ र ㄹ सँगसँगै आउँदा धेरै अवस्थामा दुवैको उच्चारण ㄹㄹ जस्तो हुन्छ।\n\nउदाहरणका लागि: '난로' लेखिए तापनि [날로] (नाल-लो) र '일년' लेखिए तापनि [일련] (इल-ल्यन) उच्चारण गरिन्छ।",
            notes = "यो तरल ध्वनीकरण (Lateralization) नियम हो। जिब्रो एकै ठाउँबाट सजिलै बग्ने गरी 'ल्ल' उच्चारण बन्छ।",
            soundMappings = listOf(
                Pair("ㄴ + ㄹ", "[ㄹㄹ]"),
                Pair("ㄹ + ㄴ", "[ㄹㄹ]")
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "유음화 उदाहरणहरू",
                    nepaliSound = "[ㄹㄹ] मा परिवर्तन",
                    words = listOf(
                        BatchimWord("난로 → [날로]", "heater", "हिटर"),
                        BatchimWord("근로자 → [글로자]", "worker/laborer", "श्रमिक"),
                        BatchimWord("관리하다 → [괄리하다]", "to manage", "व्यवस्थापन गर्नु"),
                        BatchimWord("연락 → [열락]", "contact", "सम्पर्क"),
                        BatchimWord("일년 → [일련]", "one year", "एक वर्ष"),
                        BatchimWord("편리 → [펼리]", "convenience", "सुविधा"),
                        BatchimWord("설날 → [설랄]", "Lunar New Year", "कोरियाली चन्द्र नयाँ वर्ष"),
                        BatchimWord("오늘날 → [오늘랄]", "nowadays", "आजकल"),
                        BatchimWord("신라 → [실라]", "Silla (ancient Korean kingdom)", "सिल्ला राज्य"),
                        BatchimWord("진리 → [질리]", "truth", "सत्य"),
                        BatchimWord("권리 → [궐리]", "right/entitlement", "अधिकार"),
                        BatchimWord("논리 → [놀리]", "logic", "तर्क"),
                        BatchimWord("천리 → [철리]", "a thousand ri (old distance unit)", "पुरानो दूरीको एकाइ"),
                        BatchimWord("물난리 → [물랄리]", "flood trouble", "बाढीको समस्या"),
                        BatchimWord("칼날 → [칼랄]", "blade", "धार")
                    )
                )
            )
        ),

        // Rule 13: ㄹ → ㄴ — केही 한자어 मा ㄹ को परिवर्तन
        BatchimRule(
            id = "rule_13",
            ruleNumber = 13,
            title = "ㄹ → ㄴ — केही 한자어 मा ㄹ को परिवर्तन",
            summary = "ㅇ/ㅁ + ㄹ आउँदा पछिल्लो ㄹ → ㄴ बन्छ",
            fullExplanation = "केही 한자어 (चिनियाँ मूलका कोरियाली शब्दहरू) मा ㄹ को अगाडि ㅇ वा ㅁ जस्ता नासिक्य 받침 आएमा ㄹ को आवाज ㄴ जस्तो हुन्छ।\nㄱ वा ㅂ समूहको 받침सँग सम्बन्धित केही शब्दमा अघिल्लो 받침 पनि नासिक्य हुन्छ र पछाडिको ㄹ पनि ㄴ बन्छ। यो परिवर्तन निश्चित शब्द र शब्द-संयोजनमा मात्र लागू हुन्छ।",
            notes = "उदाहरण: 종료 [종뇨], 음료수 [음뇨수], 국립 [궁닙], 독립 [동닙]",
            soundMappings = listOf(
                Pair("ㅇ/ㅁ + ㄹ", "[ㅇ/ㅁ + ㄴ]"),
                Pair("ㄱ/ㅂ + ㄹ", "[ㅇ/ㅁ + ㄴ]")
            ),
            consonantGroups = listOf(
                BatchimConsonantGroup(
                    consonant = "한자어 मा ㄹ → ㄴ उदाहरणहरू",
                    nepaliSound = "ㄴ मा परिवर्तन",
                    words = listOf(
                        BatchimWord("종료 → [종뇨]", "termination/end", "समाप्ति"),
                        BatchimWord("정리하다 → [정니하다]", "to organize/arrange", "मिलाउनु / व्यवस्थित गर्नु"),
                        BatchimWord("대통령 → [대통녕]", "president", "राष्ट्रपति"),
                        BatchimWord("능력 → [능녁]", "ability", "क्षमता"),
                        BatchimWord("음료수 → [음뇨수]", "beverage", "पेय पदार्थ"),
                        BatchimWord("보험료 → [보험뇨]", "insurance premium", "बीमा शुल्क"),
                        BatchimWord("음력 → [음녁]", "lunar calendar", "चन्द्र पात्रो"),
                        BatchimWord("심리 → [심니]", "psychology/mentality", "मनोविज्ञान / मानसिक अवस्था"),
                        BatchimWord("국립 → [궁닙]", "national (institution)", "राष्ट्रिय"),
                        BatchimWord("격려 → [경녀]", "encouragement", "प्रोत्साहन"),
                        BatchimWord("식량 → [싱냥]", "food supplies", "खाद्यान्न"),
                        BatchimWord("독립 → [동닙]", "independence", "स्वतन्त्रता"),
                        BatchimWord("확률 → [황뉼]", "probability", "सम्भाव्यता")
                    )
                )
            )
        )
    )

    fun getRuleById(id: String): BatchimRule? {
        return rules.find { it.id == id } ?: rules.firstOrNull()
    }
}
