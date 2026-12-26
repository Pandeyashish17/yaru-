package com.example.data

import android.content.Context
import com.example.model.BookChapter
import com.example.model.BookWord
import org.json.JSONArray
import java.io.File
import java.net.URLEncoder

object BookMeaningsDataLoader {

    val chapters: List<BookChapter> by lazy {
        listOf(
        chapter(1, "자기소개", "Self Introduction", "परिचय", "chapter 1 자기소개.pdf"),
        chapter(2, "생활용품", "Daily Supplies", "दैनिक प्रयोगका सामानहरू", "chapter 2 생활용품.pdf"),
        chapter(3, "위치와 장소", "Location & Places", "स्थान तथा ठाउँहरू", "chapter 3 위치와 장소.pdf"),
        chapter(4, "동작과 사물", "Actions & Objects", "क्रियाकलाप तथा वस्तुहरू", "chapter 4 동작과 사물.pdf"),
        chapter(5, "날짜와 요일", "Dates & Days of the Week", "मिति तथा बारहरू", "chapter 5 날짜와 요일.pdf"),
        chapter(6, "하루 일과", "Daily Routine", "दैनिक कार्यतालिका", "chapter 6 하루 일과.pdf"),
        chapter(7, "계절과 날씨", "Seasons & Weather", "ऋतु तथा मौसम", "chapter 7 계절과 날씨.pdf"),
        chapter(8, "가족과 친구", "Family & Friends", "परिवार तथा साथीहरू", "chapter 8 가족과 친구.pdf"),
        chapter(9, "음식 주문", "Ordering Food", "खाना अर्डर गर्ने", "chapter 9 음식 주문.pdf"),
        chapter(10, "물건 구입", "Purchasing Goods", "सामान खरिद", "chapter 10 물건 구입.pdf"),
        chapter(11, "집안일", "Housework", "घरायसी काम", "chapter 11 집안일.pdf"),
        chapter(12, "대중교통", "Public Transportation", "सार्वजनिक यातायात", "chapter 12 대중교통.pdf"),
        chapter(13, "주말 활동", "Weekend Activities", "सप्ताहन्तका क्रियाकलाप", "chapter 13 주말 활동.pdf"),
        chapter(14, "길 찾기", "Finding Way / Directions", "बाटो खोज्ने", "chapter 14 길 찾기.pdf"),
        chapter(15, "옷차림", "Attire & Clothing", "पहिरन तथा कपडा", "chapter 15 옷차림.pdf"),
        chapter(16, "집 구하기", "Finding a House", "कोठा / घर खोज्ने", "chapter 16 집 구하기.pdf"),
        chapter(17, "휴가", "Vacation / Holiday", "बिदा", "chapter 17 휴가.pdf"),
        chapter(18, "취미", "Hobbies", "रुचि / सोख", "chapter 18 취미.pdf"),
        chapter(19, "요리", "Cooking", "खाना पकाउने", "chapter 19 요리.pdf"),
        chapter(20, "인터넷과 스마트폰", "Internet & Smartphone", "इन्टरनेट र स्मार्टफोन", "chapter 20 인터넷과 스마트폰.pdf"),
        chapter(21, "병원", "Hospital", "अस्पताल", "chapter 21 병원.pdf"),
        chapter(22, "약국", "Pharmacy", "औषधि पसल", "chapter 22 약국.pdf"),
        chapter(23, "우체국", "Post Office", "हुलाक कार्यालय", "chapter 23 우체국.pdf"),
        chapter(24, "은행", "Bank", "बैंक", "chapter 24 은행.pdf"),
        chapter(25, "외국인 근로자 지원 기관", "Foreign Worker Support Center", "विदेशी कामदार सहायता संस्था", "chapter 25 외국인 근로자 지원 기관.pdf"),
        chapter(26, "한국의 주거 문화와 음식 문화", "Housing & Food Culture", "आवास तथा खानपान संस्कृति", "chapter 26 한국의 주거 문화와 음식 문화.pdf"),
        chapter(27, "한국의 기념일", "Korean Anniversaries", "कोरियाका स्मृति दिवसहरू", "chapter 27 한국의 기념일.pdf"),
        chapter(28, "한국의 명절", "Korean Traditional Holidays", "कोरियाका प्रमुख चाडपर्वहरू", "chapter 28 한국의 명절.pdf"),
        chapter(29, "한국의 예절", "Korean Etiquette", "कोरियाली शिष्टाचार", "chapter 29 한국의 예절.pdf"),
        chapter(30, "한국의 대중문화", "Korean Pop Culture (Hallyu)", "कोरियाली पप संस्कृति", "chapter 30 한국의 대중문화.pdf"),
        chapter(31, "복장과 근무 태도", "Workplace Attire & Attitude", "कार्यस्थलको पोशाक र आचरण", "chapter 31 복장과 근무 태도.pdf"),
        chapter(32, "회사 시설 이용", "Using Company Facilities", "कम्पनीका सुविधाहरू प्रयोग", "chapter 32 회사 시설 이용.pdf"),
        chapter(33, "동료와의 관계", "Relationship with Colleagues", "सहकर्मीहरूसँगको सम्बन्ध", "chapter 33 동료와의 관계.pdf"),
        chapter(34, "성희롱 및 성추행 예방", "Sexual Harassment Prevention", "यौन दुर्व्यवहार रोकथाम", "chapter 34 성희롱 및 성추행 예방.pdf"),
        chapter(35, "작업장 관리", "Workplace Management", "कार्यस्थल व्यवस्थापन", "chapter 35 작업장 관리.pdf"),
        chapter(36, "출하 관리", "Shipment Management", "सामान ढुवानी / निकासी व्यवस्थापन", "chapter 36 출하 관리.pdf"),
        chapter(37, "기계 가공", "Machining / Machine Processing", "मेसिन प्रशोधन", "chapter 37 기계 가공.pdf"),
        chapter(38, "기계 조립", "Machine Assembly", "मेसिन जडान", "chapter 38 기계 조립.pdf"),
        chapter(39, "금속 가공", "Metal Working", "धातु प्रशोधन", "chapter 39 금속 가공.pdf"),
        chapter(40, "플라스틱 고무 성형", "Plastic & Rubber Molding", "प्लास्टिक तथा रबर मोल्डिङ", "chapter 40 플라스틱 고무 성형.pdf"),
        chapter(41, "섬유 제조", "Textile Manufacturing", "कपडा / धागो उत्पादन", "chapter 41 섬유 제조.pdf"),
        chapter(42, "가구 제작", "Furniture Making", "फर्निचर निर्माण", "chapter 42 가구 제작.pdf"),
        chapter(43, "건축 시공", "Building Construction", "भवन निर्माण", "chapter 43 건축 시공.pdf"),
        chapter(44, "토목 시공", "Civil Engineering Construction", "सिभिल निर्माण कार्य", "chapter 44 토목 시공.pdf"),
        chapter(45, "농작물 재배", "Crop Cultivation", "बालीनाली खेती", "chapter 45 농작물 재배.pdf"),
        chapter(46, "사육 관리", "Livestock Management", "पशुपन्छी पालन व्यवस्थापन", "chapter 46 사육 관리.pdf"),
        chapter(47, "연안 어업과 양식", "Coastal Fishing & Aquaculture", "तटीय माछा मार्ने र मत्स्यपालन", "chapter 47 연안 어업과 양식.pdf"),
        chapter(48, "선체 건조", "Shipbuilding", "पानीजहाज निर्माण", "chapter 48 선체 건조.pdf"),
        chapter(49, "광물 자원 개발 생산", "Mineral Mining & Production", "खानी उत्खनन तथा उत्पादन", "chapter 49 광물 자원 개발 생산.pdf"),
        chapter(50, "산림 자원 조성", "Forestry Resource Creation", "वन संरक्षण तथा वृक्षारोपण", "chapter 50 산림 자원 조성.pdf"),
        chapter(51, "숙박 서비스", "Accommodation Services", "होटेल तथा लज सेवा", "chapter 51 숙박 서비스.pdf"),
        chapter(52, "음식 조리", "Food Preparation", "खाना बनाउने सेवा", "chapter 52 음식 조리.pdf"),
        chapter(53, "산업 안전 및 보건 표지", "Safety & Health Signs", "सुरक्षा तथा स्वास्थ्य संकेत चिन्हहरू", "chapter 53 산업 안전 및 보건 표지.pdf"),
        chapter(54, "산업 안전 및 보건 수칙", "Safety & Health Rules", "सुरक्षा तथा स्वास्थ्य नियमहरू", "chapter 54 산업 안전 및 보건 수칙.pdf"),
        chapter(55, "산업 안전 및 위생 장비", "Safety & Sanitary Equipment", "सुरक्षा तथा सरसफाइ उपकरण", "chapter 55 산업 안전 및 위생 장비.pdf"),
        chapter(56, "산업 재해 및 응급 처치", "Industrial Accidents & First Aid", "कार्यस्थल दुर्घटना र प्राथमिक उपचार", "chapter 56 산업 재해 및 응급 처치.pdf"),
        chapter(57, "고용허가제", "Employment Permit System (EPS)", "रोजगार अनुमति प्रणाली (EPS)", "chapter 57 고용허가제.pdf"),
        chapter(58, "근로기준법", "Labor Standards Act", "श्रम मानक ऐन", "chapter 58 근로기준법.pdf"),
        chapter(59, "출입국관리법", "Immigration Control Act", "अध्यागमन नियन्त्रण ऐन", "chapter 59 출입국관리법.pdf"),
        chapter(60, "근로자 보험", "Workers Insurance", "कामदार बिमा", "chapter 60 근로자 보험.pdf")
        )
    }

    private fun chapter(
        num: Int,
        kr: String,
        en: String,
        np: String,
        fileName: String
    ): BookChapter {
        val encodedFileName = URLEncoder.encode(fileName, "UTF-8").replace("+", "%20")
        val url = "https://raw.githubusercontent.com/Pandeyashish17/kbook-pdfs-separately/main/pdf/$encodedFileName"
        return BookChapter(
            chapterNumber = num,
            koreanTitle = kr,
            englishTitle = en,
            nepaliTitle = np,
            pdfFileName = fileName,
            pdfRawUrl = url
        )
    }

    private val chapterWordsCache = java.util.concurrent.ConcurrentHashMap<Int, List<BookWord>>()

    fun loadChapterWords(context: Context, chapterNumber: Int): List<BookWord> {
        chapterWordsCache[chapterNumber]?.let { return it }
        val list = mutableListOf<BookWord>()
        try {
            val jsonString = context.applicationContext.assets
                .open("book_meanings/$chapterNumber.json")
                .bufferedReader()
                .use { it.readText() }
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optInt("id", i + 1)
                val kr = obj.optString("korean", "").trim()
                val en = obj.optString("english", "").trim()
                val np = obj.optString("nepali", "").trim()
                list.add(BookWord(id = id, korean = kr, english = en, nepali = np))
            }
            if (list.isNotEmpty()) {
                chapterWordsCache[chapterNumber] = list
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    @Volatile
    private var cachedAllUniqueWords: List<BookWord>? = null
    private val uniqueWordsLock = Any()

    fun loadAllUniqueBookWords(context: Context): List<BookWord> {
        cachedAllUniqueWords?.let { return it }
        return synchronized(uniqueWordsLock) {
            cachedAllUniqueWords?.let { return@synchronized it }
            val result = mutableListOf<BookWord>()

            // 1. Try loading from pre-compiled asset file words/new.json (fast single-file load of ~6,000 unique words)
            try {
                val jsonString = context.assets.open("words/new.json").bufferedReader().use { it.readText() }
                val array = JSONArray(jsonString)
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optInt("id", i + 1)
                    val kr = obj.optString("korean", "").trim()
                    val en = obj.optString("english", "").trim()
                    val np = obj.optString("nepali", "").trim()
                    if (kr.isNotEmpty()) {
                        result.add(BookWord(id = id, korean = kr, english = en, nepali = np))
                    }
                }
                if (result.isNotEmpty()) {
                    cachedAllUniqueWords = result
                    return@synchronized result
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

        // 2. Fallback to iterating through chapter files if new.json is missing
        val seenKorean = mutableSetOf<String>()
        var counter = 1
        for (chNum in 1..60) {
            val words = loadChapterWords(context, chNum)
            for (w in words) {
                val normalizedKey = w.korean.trim()
                if (normalizedKey.isNotEmpty() && !seenKorean.contains(normalizedKey)) {
                    seenKorean.add(normalizedKey)
                    result.add(BookWord(id = counter++, korean = w.korean, english = w.english, nepali = w.nepali))
                }
            }
        }

            cachedAllUniqueWords = result
            result
        }
    }

    fun getLocalPdfFile(context: Context, chapterNumber: Int): File {
        val pdfsDir = File(context.filesDir, "downloaded_pdfs")
        if (!pdfsDir.exists()) {
            pdfsDir.mkdirs()
        }
        return File(pdfsDir, "chapter_$chapterNumber.pdf")
    }

    fun isPdfDownloaded(context: Context, chapterNumber: Int): Boolean {
        val file = getLocalPdfFile(context, chapterNumber)
        return file.exists() && file.length() > 1024
    }

    fun getDownloadedPdfsCount(context: Context): Int {
        var count = 0
        for (ch in chapters) {
            if (isPdfDownloaded(context, ch.chapterNumber)) {
                count++
            }
        }
        return count
    }
}
