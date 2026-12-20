package com.example.data

import android.content.Context
import com.example.data.KoreanParticles.eulReul
import com.example.data.KoreanParticles.eunNeun
import com.example.data.KoreanParticles.euro
import com.example.data.KoreanParticles.iGa
import com.example.data.KoreanParticles.ieyo
import com.example.data.KoreanParticles.imnida
import com.example.data.KoreanParticles.iran
import com.example.data.KoreanParticles.waGwa
import kotlin.random.Random

/**
 * Generates 2,600+ big, multi-sentence Korean shadowing passages deterministically in memory.
 * Zero network calls, instant loading, rich coverage across 50 countries, self-introductions,
 * EPS-TOPIK workplace, daily life, food, travel, shopping, health, weather, culture, hobbies & goals.
 */
object ShadowingPassagesRepository {

    private const val KEY_PRACTICED_IDS = "voice_shadowing_practiced_ids"
    private const val KEY_LAST_PASSAGE_ID = "voice_shadowing_last_id"
    private const val KEY_TOTAL_SHADOW_COUNT = "voice_shadowing_total_runs"

    private val passagesCache: List<ShadowingPassage> by lazy { buildAllPassages() }

    private val byCategory: Map<ShadowingCategory, List<ShadowingPassage>> by lazy {
        val map = LinkedHashMap<ShadowingCategory, List<ShadowingPassage>>()
        map[ShadowingCategory.ALL] = passagesCache
        for (cat in ShadowingCategory.entries) {
            if (cat != ShadowingCategory.ALL) {
                map[cat] = passagesCache.filter { it.category == cat }
            }
        }
        map
    }

    fun getAllPassages(): List<ShadowingPassage> = passagesCache

    fun getTotalCount(): Int = passagesCache.size

    fun getByCategory(category: ShadowingCategory): List<ShadowingPassage> =
        byCategory[category] ?: passagesCache

    fun getPassageById(id: String): ShadowingPassage? =
        passagesCache.firstOrNull { it.id == id }

    fun getRandomPassage(
        category: ShadowingCategory = ShadowingCategory.ALL,
        excludeId: String? = null,
        random: Random = Random.Default
    ): ShadowingPassage {
        val pool = getByCategory(category)
        if (pool.isEmpty()) return passagesCache.first()
        if (pool.size == 1) return pool.first()
        var candidate = pool[random.nextInt(pool.size)]
        if (excludeId != null && candidate.id == excludeId) {
            val nextIdx = (pool.indexOf(candidate) + 1 + random.nextInt(pool.size - 1)) % pool.size
            candidate = pool[nextIdx]
        }
        return candidate
    }

    fun searchPassages(
        query: String,
        category: ShadowingCategory = ShadowingCategory.ALL
    ): List<ShadowingPassage> {
        val pool = getByCategory(category)
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return pool
        return pool.filter { p ->
            p.title.lowercase().contains(trimmed) ||
                (p.countryTag?.lowercase()?.contains(trimmed) == true) ||
                p.korean.lowercase().contains(trimmed) ||
                p.english.lowercase().contains(trimmed) ||
                p.nepali.lowercase().contains(trimmed) ||
                p.category.label.lowercase().contains(trimmed)
        }
    }

    fun getPracticedIds(context: Context): Set<String> =
        StudyProgressStore.getStringSet(context, KEY_PRACTICED_IDS)

    fun markPracticed(context: Context, passageId: String): Set<String> {
        val updated = getPracticedIds(context) + passageId
        StudyProgressStore.putStringSet(context, KEY_PRACTICED_IDS, updated)
        val total = StudyProgressStore.getInt(context, KEY_TOTAL_SHADOW_COUNT, 0) + 1
        StudyProgressStore.putInt(context, KEY_TOTAL_SHADOW_COUNT, total)
        return updated
    }

    fun saveLastPassageId(context: Context, passageId: String) {
        StudyProgressStore.putString(context, KEY_LAST_PASSAGE_ID, passageId)
    }

    fun getLastPassageId(context: Context): String? =
        StudyProgressStore.getStringOrNull(context, KEY_LAST_PASSAGE_ID)

    private fun buildAllPassages(): List<ShadowingPassage> {
        val list = ArrayList<ShadowingPassage>(2700)
        var num = 1

        // 1. 50 Countries x 18 big perspectives = 900 passages
        for (c in ShadowingCountriesData.countries) {
            val templates = buildCountryPassages(c)
            for ((idx, block) in templates.withIndex()) {
                list += ShadowingPassage(
                    id = "country_${c.code.lowercase()}_${idx + 1}",
                    number = num++,
                    category = ShadowingCategory.COUNTRIES,
                    title = block.title,
                    countryTag = "${c.en} (${c.ko})",
                    difficulty = block.difficulty,
                    korean = block.korean,
                    english = block.english,
                    nepali = block.nepali
                )
            }
        }

        // 2. Self-Introductions: 300 big passages (12 names x 5 roles x 5 variations = 300)
        num = appendIntroductionPassages(list, num)

        // 3. Workplace & EPS-TOPIK: 200 big passages (10 workplaces x 20 themes)
        num = appendWorkplacePassages(list, num)

        // 4. Daily Life: 160 big passages (8 times x 10 activities x 2 tones)
        num = appendDailyLifePassages(list, num)

        // 5. Food & Dining: 160 big passages (10 foods x 8 places x 2 styles)
        num = appendFoodPassages(list, num)

        // 6. Travel & Directions: 160 big passages (10 places x 8 modes x 2 angles)
        num = appendTravelPassages(list, num)

        // 7. Shopping & Money: 120 big passages (10 items x 6 situations x 2 tones)
        num = appendShoppingPassages(list, num)

        // 8. Health & Hospital: 120 big passages (10 topics x 12 templates)
        num = appendHealthPassages(list, num)

        // 9. Weather & Seasons: 120 big passages (8 seasons x 15 angles)
        num = appendWeatherPassages(list, num)

        // 10. Culture & Etiquette: 120 big passages (10 topics x 12 angles)
        num = appendCulturePassages(list, num)

        // 11. Hobbies & Sports: 120 big passages (10 hobbies x 12 angles)
        num = appendHobbyPassages(list, num)

        // 12. Goals & Dreams: 120 big passages (10 goals x 12 angles)
        appendGoalPassages(list, num)

        return list
    }

    private fun buildCountryPassages(c: CountryProfile): List<ShadowingScenarioBlock> {
        val ko = c.ko
        val cap = c.capitalKo
        val lm = c.landmarkKo
        val fd = c.foodKo
        val cl = c.climateKo
        val cu = c.cultureKo

        return listOf(
            ShadowingScenarioBlock(
                title = "${c.en} — Warm Introduction",
                difficulty = "Beginner",
                korean = "안녕하세요! 오늘은 여러분께 ${eulReul(ko)} 소개해 드리고 싶어요. ${ko}의 수도는 ${cap}이며, 역사와 현대가 자연스럽게 어우러진 도시예요. 처음 방문하시면 유명한 ${eulReul(lm)} 꼭 직접 보시길 추천해요. 여행 중에 현지인들이 즐겨 먹는 ${eulReul(fd)} 드셔 보시면 ${ko}의 매력을 훨씬 잘 느끼실 수 있을 거예요. 그리고 ${eunNeun(ko)} ${iGa(cu)} 살아 있어서 누구나 금방 마음이 편안해지는 곳이에요.",
                english = "Hello! Today I want to introduce ${c.en} to you. The capital of ${c.en} is ${c.capitalEn}, a city where history and modern life blend naturally. If it is your first visit, I highly recommend seeing famous ${c.landmarkEn} in person. Trying local favorite ${c.foodEn} during your trip will help you feel the charm of ${c.en} even more. Also, ${c.en} has a living ${c.cultureEn}, so anyone quickly feels at ease there.",
                nepali = "नमस्ते! आज म तपाईंहरूलाई ${c.ne} को परिचय दिन चाहन्छु। ${c.ne} को राजधानी ${c.capitalNe} हो, जहाँ इतिहास र आधुनिक जीवन सुन्दर ढंगले मिसिएको छ। पहिलोपटक जाँदा प्रसिद्ध ${c.landmarkNe} अवश्य हेर्न सुझाव दिन्छु। यात्रामा स्थानीयको मनपर्ने ${c.foodNe} चाख्नुभयो भने ${c.ne} को आकर्षण अझ राम्ररी बुझ्नुहुनेछ। साथै यहाँ ${c.cultureNe} भएकाले जोकोही छिट्टै सहज महसुस गर्छन्।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Morning in ${c.capitalEn}",
                difficulty = "Intermediate",
                korean = "${cap}의 아침은 정말 활기차고 기분 좋은 에너지로 시작돼요. 거리에는 출근하는 사람들과 따뜻한 차나 커피를 준비하는 가게들이 가득하거든요. 저는 이 도시에 갈 때마다 ${lm} 근처를 천천히 산책하면서 사진 찍는 시간을 가장 좋아해요. 아침부터 ${eunNeun(cl)} 기분을 상쾌하게 만들어 주고, 어디를 걸어도 풍경이 영화처럼 아름다워요. 점심때가 되면 가까운 식당에 들어가 갓 만든 ${eulReul(fd)} 주문해 여유롭게 즐깁니다.",
                english = "Morning in ${c.capitalEn} begins with energetic and uplifting vibes. The streets fill with commuters and shops preparing warm tea or coffee. Whenever I visit this city, my favorite moment is walking slowly near ${c.landmarkEn} and taking photos. The ${c.climateEn} refreshes your mood right from the morning, and every street looks like a movie scene. At lunchtime, I step into a nearby diner and enjoy freshly made ${c.foodEn}.",
                nepali = "${c.capitalNe} को बिहान निकै ऊर्जावान र रमाइलो माहोलमा सुरु हुन्छ। सडकमा काममा जाने मानिसहरू र तातो चिया-कफी बनाउने पसलहरूको चहलपहल हुन्छ। म यो सहरमा जाँदा ${c.landmarkNe} नजिक बिस्तारै हिँड्दै फोटो खिच्न सबैभन्दा मन पराउँछु। बिहानैदेखिको ${c.climateNe} ले मन ताजा बनाउँछ र जताततै सुन्दर दृश्य देखिन्छ। दिउँसो नजिकैको रेस्टुरेन्टमा पसेर ताजा ${c.foodNe} आनन्दसँग खान्छु।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Food Tour Story",
                difficulty = "Beginner",
                korean = "여행에서 가장 오래 기억에 남는 것은 역시 맛있는 음식이잖아요. ${ko}에 가시면 무엇보다 먼저 현지 시장에 들러 ${eulReul(fd)} 꼭 맛보세요. 향긋한 냄새와 따뜻한 정성이 담긴 한 그릇을 먹으면 하루의 피로가 눈 녹듯 사라져요. 현지 친구와 함께 식사하면 음식 이름뿐만 아니라 ${iran(ko)} 나라의 역사와 이야기도 배울 수 있어요. 맛있는 식사 뒤에 ${cap} 골목을 걸으면 정말 완벽한 하루가 완성됩니다.",
                english = "The longest-lasting memory of any trip is always delicious food. If you visit ${c.en}, stop by a local market first and be sure to try ${c.foodEn}. One warm bowl filled with rich aroma and care melts away a whole day's fatigue. Eating together with local friends lets you learn not only food names but also the history and stories of ${c.en}. Walking through the alleys of ${c.capitalEn} after a great meal completes a perfect day.",
                nepali = "यात्रामा सबैभन्दा लामो समय सम्झनामा रहने कुरा स्वादिलो खाना हो। ${c.ne} जानुभयो भने सुरुमै स्थानीय बजारमा गएर ${c.foodNe} अवश्य चाख्नुहोस्। सुगन्धित र मायाले बनाएको एक कचौरा खानाले दिनभरको थकान मेटाइदिन्छ। स्थानीय साथीसँग खाँदा खानाको नाम मात्र नभई ${c.ne} को इतिहास र कथा पनि सिकिन्छ। मिठो खानापछि ${c.capitalNe} का गल्ली घुम्दा दिन एकदमै पूर्ण हुन्छ।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Hosting a Korean Friend",
                difficulty = "Intermediate",
                korean = "만약 한국 친구가 ${euro(ko)} 놀러 온다면 저는 아주 알찬 일정을 준비할 거예요. 첫날에는 ${cap} 시내를 함께 돌아다니면서 ${eulReul(lm)} 구경하고 기념사진을 많이 찍을 거예요. 저녁에는 제가 제일 좋아하는 식당으로 데려가 정통 ${eulReul(fd)} 소개해 주려고 해요. 친구가 낯설어하지 않도록 ${ko}의 ${iGa(cu)} 어떤 의미인지 쉽게 설명해 주고 싶어요. 돌아가는 날에는 꼭 다시 오고 싶다고 말할 만큼 행복한 추억을 만들어 주고 싶습니다.",
                english = "If a Korean friend comes to visit ${c.en}, I will prepare a rich itinerary. On the first day, we will explore ${c.capitalEn}, visit ${c.landmarkEn}, and take plenty of souvenir photos. In the evening, I plan to take them to my favorite restaurant to introduce authentic ${c.foodEn}. I want to explain the meaning behind ${c.en}'s ${c.cultureEn} simply so they feel completely comfortable. By the day they leave, I hope to give them memories so happy they promise to return.",
                nepali = "यदि कोरियन साथी ${c.ne} घुम्न आउनुभयो भने म रमाइलो योजना बनाउनेछु। पहिलो दिन ${c.capitalNe} घुमेर ${c.landmarkNe} हेर्ने र धेरै फोटो खिच्नेछौं। साँझ मेरो मनपर्ने रेस्टुरेन्टमा लगेर असली ${c.foodNe} चखाउनेछु। साथीलाई असहज नहोस् भनेर ${c.ne} को ${c.cultureNe} बारे सजिलो गरी बुझाइदिनेछु। फर्किने बेला फेरि आउने मन लाग्ने गरी मिठा सम्झना दिन चाहन्छु।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Weather & Packing Guide",
                difficulty = "Intermediate",
                korean = "${euro(ko)} 여행을 떠나기 전에 날씨와 옷차림을 미리 확인하는 것이 아주 중요해요. ${eunNeun(ko)} 기본적으로 ${iGa(cl)} 특징이기 때문에 계절에 맞는 준비물이 필요하거든요. 가벼운 겉옷과 편한 운동화를 챙기면 ${lm} 주변을 오래 걸어도 발이 아프지 않아요. 날씨가 맑은 날에는 ${cap} 전망대에 올라가 탁 트인 하늘을 감상해 보세요. 준비를 잘하고 떠나면 어떤 날씨가 와도 여행의 즐거움이 두 배가 될 거예요.",
                english = "Before flying to ${c.en}, checking the weather and packing smartly is really important. Since ${c.en} is known for ${c.climateEn}, you need gear matched to the season. Packing a light jacket and comfortable sneakers lets you walk around ${c.landmarkEn} all day without sore feet. On a clear day, go up to a viewpoint in ${c.capitalEn} and admire the wide open sky. When you prepare well, any weather makes the trip twice as fun.",
                nepali = "${c.ne} यात्रा गर्नुअघि मौसम र लुगाफाटाको तयारी गर्नु निकै महत्वपूर्ण हुन्छ। ${c.ne} मा ${c.climateNe} हुने भएकाले ऋतुअनुसारको सामान चाहिन्छ। हल्का ज्याकेट र सजिलो जुत्ता राख्दा ${c.landmarkNe} वरिपरि लामो समय हिँड्दा पनि खुट्टा दुख्दैन। सफा मौसममा ${c.capitalNe} को अग्लो ठाउँबाट खुला आकाशको दृश्य हेर्नुहोस्। राम्रो तयारी गरे जस्तोसुकै मौसममा पनि यात्रा झन् रमाइलो हुन्छ।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Cultural Respect & Etiquette",
                difficulty = "Upper",
                korean = "새로운 나라를 깊이 이해하려면 그곳의 예절과 마음을 먼저 존중해야 해요. ${ko}에서는 특히 ${eulReul(cu)} 중요하게 생각하는 분들이 아주 많습니다. 처음 ${euro(cap)} 가시는 분들도 밝게 웃으며 인사를 건네시면 현지 사람들이 무척 반가워해요. 작은 행동 하나에도 상대방을 배려하는 태도를 담으면 언어의 장벽이 훨씬 낮아지거든요. 서로의 다름을 배우며 존중하는 경험이야말로 ${ko} 여행이 주는 가장 큰 선물입니다.",
                english = "To deeply understand a new country, you should first respect its etiquette and heart. In ${c.en}, many people especially cherish ${c.cultureEn}. Even first-time visitors to ${c.capitalEn} are greeted warmly when they offer a bright smile and polite hello. Putting consideration into small actions lowers the language barrier dramatically. Learning to respect our differences is the greatest gift a journey to ${c.en} gives you.",
                nepali = "नयाँ देशलाई गहिराइमा बुझ्न त्यहाँको शिष्टाचार र भावनाको सम्मान गर्नुपर्छ। ${c.ne} मा धेरैजसो मानिसले ${c.cultureNe} लाई विशेष महत्व दिन्छन्। पहिलोपटक ${c.capitalNe} पुग्नेहरूले पनि मुस्कुराएर अभिवादन गर्दा स्थानीयहरू निकै खुशी हुन्छन्। सानो व्यवहारमा पनि आदर देखाउँदा भाषाको दूरी कम हुन्छ। एकअर्काको भिन्नता सिकेर सम्मान गर्नु नै ${c.ne} यात्राको सबैभन्दा ठूलो उपहार हो।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Landmark Memory",
                difficulty = "Intermediate",
                korean = "어린 시절부터 사진으로만 보았던 ${eulReul(lm)} 드디어 직접 보았을 때 정말 감동적이었어요. 화면 속 모습보다 훨씬 웅장하고 생생한 분위기가 눈앞에 펼쳐졌거든요. 저는 한참 동안 자리에 서서 ${ko} 사람들이 지켜 온 오랜 시간과 노력을 떠올려 보았어요. 바람은 시원했고, 주변에서 들리는 웃음소리 덕분에 마음이 따뜻해졌어요. 언젠가 가족과 다시 ${cap}에 와서 이 아름다운 순간을 함께 나누고 싶어요.",
                english = "When I finally saw ${c.landmarkEn} in person after only seeing photos as a child, I was truly moved. The atmosphere was far grander and more alive than on any screen. I stood quietly for a long time reflecting on the years and effort preserved by the people of ${c.en}. The breeze felt cool, and the laughter around me warmed my heart. Someday I hope to return to ${c.capitalEn} with my family and share this beautiful moment.",
                nepali = "बाल्यकालदेखि फोटोमा मात्र देखेको ${c.landmarkNe} प्रत्यक्ष देख्दा म निकै भावुक भएँ। स्क्रिनमा भन्दा वास्तविक दृश्य धेरै भव्य र जीवन्त थियो। म धेरैबेर उभिएर ${c.ne} का मानिसहरूले जोगाएको समय र मिहिनेत सम्झिरहें। शीतल हावा र वरपरको हाँसोले मेरो मन न्यानो भयो। कुनै दिन परिवारसँग फेरि ${c.capitalNe} आएर यो सुन्दर क्षण बाँड्न चाहन्छु।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Weekend Escape Plan",
                difficulty = "Beginner",
                korean = "이번 주말에 짧은 여행을 갈 수 있다면 저는 망설이지 않고 ${eulReul(ko)} 고를 거예요. 바쁜 일상에서 잠깐 벗어나 ${iGa(cl)} 펼쳐진 곳에서 숨을 크게 쉬고 싶거든요. 오전에는 ${cap}의 조용한 카페에서 책을 읽고, 오후에는 ${eulReul(lm)} 둘러볼 생각이에요. 저녁에는 현지 사람처럼 시장에 앉아 김이 모락모락 나는 ${eulReul(fd)} 먹을 거예요. 그렇게 주말을 보내고 돌아오면 다음 주에도 힘차게 일할 에너지가 가득 생길 것 같아요.",
                english = "If I could take a quick weekend trip, I would choose ${c.en} without hesitation. I want to step away from busy days and take a deep breath amid ${c.climateEn}. In the morning I will read at a quiet cafe in ${c.capitalEn}, and in the afternoon I will explore ${c.landmarkEn}. For dinner I will sit in a market like a local and enjoy steaming ${c.foodEn}. Returning from a weekend like that would recharge all my energy for the week ahead.",
                nepali = "यो सप्ताहान्तमा छोटो यात्रा गर्न पाए म बिना हिचकिचाहट ${c.ne} रोज्नेछु। व्यस्त दिनचर्याबाट टाढा रहेर ${c.climateNe} को बीचमा लामो सास फेर्न मन छ। बिहान ${c.capitalNe} को शान्त क्याफेमा किताब पढेर दिउँसो ${c.landmarkNe} घुम्नेछु। बेलुका स्थानीयजस्तै बजारमा बसेर तातो ${c.foodNe} खानेछु। यस्तो सप्ताहान्त बिताएर फर्किंदा अर्को हप्ताका लागि पूरा ऊर्जा मिल्नेछ।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Comparing with Korea",
                difficulty = "Upper",
                korean = "한국에서 생활하다 보면 문득 ${waGwa(ko)} 닮은 점과 다른 점이 동시에 떠올라요. 두 나라 모두 가족을 소중히 여기고 손님에게 따뜻한 식사를 대접하려는 마음이 아주 비슷하거든요. 다만 날씨와 풍경을 보면 ${eunNeun(ko)} ${iGa(cl)} 뚜렷해서 한국과는 또 다른 매력이 느껴져요. 한국의 김치찌개도 좋지만, 가끔은 고향에서 먹던 ${iGa(fd)} 진하게 그리워질 때도 있어요. 두 문화를 모두 경험할 수 있어서 제 시야가 훨씬 넓어졌다고 생각합니다.",
                english = "While living in Korea, I often notice both similarities and differences with ${c.en}. Both countries treasure family and love welcoming guests with warm meals. Looking at nature and weather, however, ${c.en}'s ${c.climateEn} brings a distinct charm different from Korea. I love Korean kimchi stew, yet sometimes I deeply miss the taste of ${c.foodEn} back home. Experiencing both cultures has widened my perspective tremendously.",
                nepali = "कोरियामा बस्दा मलाई ${c.ne} सँग मिल्दाजुल्दा र फरक कुराहरू दुवै याद आउँछन्। दुवै देशमा परिवारको महत्व र अतिथिलाई न्यानो खाना खुवाउने भावना उस्तै छ। तर मौसम र दृश्य हेर्दा ${c.ne} को ${c.climateNe} ले कोरियाभन्दा फरक आकर्षण दिन्छ। कोरियाको किम्ची चिगे पनि मन पर्छ, तर कहिलेकाहीँ ${c.foodNe} को याद निकै आउँछ। दुवै संस्कृति अनुभव गर्न पाउँदा मेरो दृष्टिकोण फराकिलो भएको छ।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Street Life & Market",
                difficulty = "Intermediate",
                korean = "어느 나라든 진짜 분위기를 느끼려면 ${cap} 같은 도시의 재래시장에 가 봐야 해요. ${ko} 시장에는 알록달록한 과일과 수공예품, 그리고 웃으면서 흥정하는 사람들의 소리가 가득해요. 골목 모퉁이에서 갓 만들어 주는 ${eulReul(fd)} 한 입 먹으면 세상이 다 행복해 보여요. 물건을 사지 않아도 상인들이 먼저 인사를 건네 주어서 ${ko} 특유의 정을 느낄 수 있어요. 천천히 시장 한 바퀴를 도는 것만으로도 훌륭한 문화 여행이 됩니다.",
                english = "In any country, to feel the real atmosphere you should visit a traditional market in a city like ${c.capitalEn}. Markets in ${c.en} burst with colorful fruit, handmade crafts, and cheerful bargaining voices. One bite of freshly made ${c.foodEn} from a corner stall makes the whole world feel joyful. Even if you only browse, vendors greet you warmly, showing ${c.en}'s genuine kindness. A slow stroll around the market alone is a wonderful cultural journey.",
                nepali = "जुनसुकै देशको वास्तविक रौनक बुझ्न ${c.capitalNe} जस्तो सहरको परम्परागत बजार जानुपर्छ। ${c.ne} को बजारमा रङ्गीन फलफूल, हस्तकला र हँसिला व्यापारीको आवाज गुन्जिन्छ। कुनाको पसलबाट ताजा ${c.foodNe} चाख्दा मनै खुशी हुन्छ। सामान नकिने पनि व्यापारीहरूले न्यानो अभिवादन गर्दा ${c.ne} को आत्मीयता महसुस हुन्छ। बजारमा बिस्तारै एक फन्को मार्नु नै उत्कृष्ट सांस्कृतिक यात्रा हो।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Language & Warm Greeting",
                difficulty = "Beginner",
                korean = "여행하기 전에 ${ko}의 간단한 인사말 두세 마디를 배워 가면 정말 좋아요. 발음이 완벽하지 않아도 진심을 담아 인사를 하면 현지 사람들이 활짝 웃어 주거든요. ${eunNeun(ko)} 원래 ${iGa(cu)} 자리 잡은 곳이라 외국인도 금방 친해질 수 있어요. 식당에서 ${eulReul(fd)} 주문할 때도 먼저 감사하다고 말하면 더 따뜻한 대화가 이어져요. 작은 말 한마디가 여행의 분위기를 완전히 바꿔 놓는다는 걸 직접 느끼실 거예요.",
                english = "Learning two or three simple greetings from ${c.en} before traveling works wonders. Even if your pronunciation is imperfect, locals break into wide smiles when you speak sincerely. Because ${c.en} has a living ${c.cultureEn}, newcomers make friends easily. Saying thank you when ordering ${c.foodEn} starts even warmer conversations. You will feel firsthand how one small phrase transforms the mood of a whole trip.",
                nepali = "यात्राअघि ${c.ne} का दुई-तीन सरल अभिवादन सिके निकै राम्रो हुन्छ। उच्चारण पूर्ण नभए पनि मनदेखि बोल्दा स्थानीयहरू खुलेर मुस्कुराउँछन्। ${c.ne} मा ${c.cultureNe} भएकाले विदेशीले पनि छिट्टै साथी बनाउँछन्। रेस्टुरेन्टमा ${c.foodNe} अर्डर गर्दा धन्यवाद भन्दा कुराकानी झन् आत्मीय हुन्छ। सानो वाक्यले यात्राको माहोल पूरै बदलिदिन्छ भन्ने तपाईंले आफैं अनुभव गर्नुहुनेछ।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — History & Future",
                difficulty = "Upper",
                korean = "${eunNeun(ko)} 깊은 역사를 품으면서도 새로운 미래를 향해 꾸준히 나아가는 나라예요. ${cap}에 가면 오래된 건축물 바로 옆에 현대적인 건물과 공원이 조화롭게 서 있어요. 특히 ${eunNeun(lm)} 지난 세월의 지혜와 아름다움을 오늘날까지 전해 주는 소중한 보물이에요. 젊은 세대들도 전통 ${waGwa(fd)} ${eulReul(cu)} 사랑하며 자신들만의 방식으로 이어 가고 있어요. 그래서 ${eulReul(ko)} 알수록 과거와 현재가 함께 숨 쉬는 매력을 느끼게 됩니다.",
                english = "${c.en} is a country that carries deep history while steadily stepping toward the future. In ${c.capitalEn}, historic architecture stands harmoniously beside modern buildings and green parks. Especially ${c.landmarkEn} is a treasure passing down wisdom and beauty across generations. Younger generations also cherish traditional ${c.foodEn} and ${c.cultureEn}, carrying them forward in their own way. The more you learn about ${c.en}, the more you feel past and present breathing together.",
                nepali = "${c.ne} गहिरो इतिहास बोक्दै भविष्यतिर निरन्तर अघि बढिरहेको देश हो। ${c.capitalNe} मा पुराना वास्तुकला र आधुनिक भवनहरू सुन्दर ढंगले उभिएका छन्। विशेष गरी ${c.landmarkNe} पुस्तादेखि ज्ञान र सुन्दरता बाँड्ने अमूल्य निधि हो। युवा पुस्ताले पनि परम्परागत ${c.foodNe} र ${c.cultureNe} लाई आफ्नै तरिकाले अगाडि बढाइरहेका छन्। त्यसैले ${c.ne} लाई जति जानियो, त्यति नै अतीत र वर्तमान सँगै बाँचेको महसुस हुन्छ।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Sunset Reflections",
                difficulty = "Intermediate",
                korean = "해가 천천히 저물 때 바라본 ${cap}의 하늘은 말로 다 표현하기 어려울 만큼 아름다워요. 주황빛 노을이 ${lm} 위를 부드럽게 물들이면 거리 전체가 조용하고 평화로워집니다. 저는 그 시간에 따뜻한 음료를 손에 들고 오늘 겪은 일들을 조용히 떠올려 봐요. 친절했던 사람들과 맛있었던 ${fd}, 그리고 시원했던 ${cl} 모두 감사한 기억으로 남아요. 여행은 멀리 가는 것이 아니라 이렇게 마음을 넓히는 시간이라는 걸 배우게 돼요.",
                english = "The sunset sky over ${c.capitalEn} is almost too beautiful for words. When orange twilight gently colors ${c.landmarkEn}, the entire street grows calm and peaceful. At that hour I hold a warm drink and quietly replay the moments of the day. Kind people, tasty ${c.foodEn}, and the refreshing ${c.climateEn} all stay as grateful memories. It teaches you that travel is not just going far, but opening your heart wider.",
                nepali = "घाम बिस्तारै अस्ताउँदा देखिने ${c.capitalNe} को आकाश शब्दमा वर्णन गर्न कठिन हुन्छ। सुन्तले साँझले ${c.landmarkNe} लाई रङ्गाउँदा सारा सहर शान्त र सुन्दर बन्छ। म त्यो बेला तातो पेय हातमा लिएर दिनभरका क्षणहरू सम्झिन्छु। दयालु मानिसहरू, स्वादिलो ${c.foodNe} र शीतल ${c.climateNe} सबै मीठा सम्झना बनेर रहन्छन्। यात्राले टाढा जानु मात्र होइन, मन फराकिलो पार्न सिकाउँछ।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Study Exchange Dream",
                difficulty = "Intermediate",
                korean = "기회가 된다면 한 달 정도 ${cap}에 머물며 어학연수나 문화 교류를 해 보고 싶어요. 관광객처럼 서둘러 이동하는 대신 동네 빵집과 도서관에 매일 드나들며 천천히 살고 싶거든요. 현지 학생들과 팀을 이뤄 ${ko}의 ${eulReul(cu)} 조사하고 한국어로 발표해 보고 싶어요. 주말마다 가까운 곳을 여행하며 ${eulReul(lm)} 다시 찾고, 직접 요리도 배워 볼 거예요. 그런 시간이 쌓이면 언어 실력뿐 아니라 세상을 보는 눈도 훨씬 따뜻해질 거예요.",
                english = "If I get the chance, I would love to stay in ${c.capitalEn} for a month on a study or cultural exchange. Instead of rushing like a tourist, I want to live slowly visiting local bakeries and libraries every day. I would team up with local students to research ${c.en}'s ${c.cultureEn} and present about it in Korean. On weekends I would revisit ${c.landmarkEn} and even learn to cook local dishes myself. Time like that builds not only language skill, but a warmer way of seeing the world.",
                nepali = "मौका पाए म एक महिना ${c.capitalNe} मा बसेर अध्ययन वा सांस्कृतिक आदानप्रदान गर्न चाहन्छु। पर्यटकझैं हतार गर्नुको सट्टा स्थानीय बेकरी र पुस्तकालयमा दैनिक जाँदै बिस्तारै बाँच्न मन छ। स्थानीय विद्यार्थीसँग मिलेर ${c.ne} को ${c.cultureNe} बारे अध्ययन गरी कोरियनमा प्रस्तुति दिन चाहन्छु। सप्ताहान्तमा ${c.landmarkNe} घुम्दै स्थानीय खाना पकाउन पनि सिक्नेछु। यस्तो अनुभवले भाषा मात्र होइन, संसार हेर्ने दृष्टिकोण पनि न्यानो बनाउँछ।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Café Conversation",
                difficulty = "Beginner",
                korean = "어제 카페에서 ${ko}에서 온 친구와 두 시간 가까이 정말 재미있게 이야기를 나눴어요. 친구는 스마트폰 사진첩을 열어서 ${cap}의 거리와 ${eulReul(lm)} 자랑스럽게 보여 주었어요. 제가 ${eulReul(fd)} 좋아한다고 말하자 다음에는 직접 만드는 방법을 알려 주겠다고 약속했어요. 또 ${ko}의 ${cl} 이야기를 들으니 당장 비행기 표를 찾아보고 싶어졌어요. 세계 곳곳에 이렇게 멋진 친구와 이야기가 있다는 사실이 정말 설렙니다.",
                english = "Yesterday at a cafe I had a wonderful two-hour chat with a friend from ${c.en}. They opened their phone gallery and proudly showed me the streets of ${c.capitalEn} and ${c.landmarkEn}. When I said I love ${c.foodEn}, they promised to teach me how to make it next time. Hearing about ${c.en}'s ${c.climateEn} made me want to search for flight tickets right away. It is so exciting knowing there are amazing friends and stories all around the world.",
                nepali = "हिजो क्याफेमा ${c.ne} बाट आउनुभएको साथीसँग करिब दुई घण्टा रमाइलो कुराकानी भयो। साथीले मोबाइलमा ${c.capitalNe} का सडक र ${c.landmarkNe} का फोटो गर्वसाथ देखाउनुभयो। मलाई ${c.foodNe} मन पर्छ भन्दा अर्को पटक पकाउन सिकाउने वाचा गर्नुभयो। ${c.ne} को ${c.climateNe} बारे सुन्दा तुरुन्तै टिकट हेर्न मन लाग्यो। संसारभर यस्ता राम्रा साथी र कथाहरू छन् भन्ने सोच्दा खुशी लाग्छ।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Photography Walk",
                difficulty = "Intermediate",
                korean = "사진을 좋아하시는 분께 ${eunNeun(ko)} 카메라 셔터를 멈출 수 없는 천국 같은 곳이에요. ${cap}의 작은 골목부터 웅장한 ${lm}까지 빛과 색깔이 매 순간 새롭게 바뀌거든요. 아침에는 ${cl} 덕분에 투명하고 부드러운 사진을 담을 수 있어요. 거리에서 웃고 있는 아이들과 김이 나는 ${fd} 사진도 꼭 남겨 보세요. 나중에 집에서 앨범을 넘길 때마다 그때의 공기와 소리가 생생하게 되살아날 거예요.",
                english = "For photography lovers, ${c.en} is a paradise where you can hardly stop pressing the shutter. From tiny lanes in ${c.capitalEn} to grand ${c.landmarkEn}, light and color transform every minute. In the morning, the ${c.climateEn} lets you capture clear, soft frames. Be sure to photograph smiling children and steaming ${c.foodEn} as well. Every time you flip through the album at home, the air and sounds of that day will come right back.",
                nepali = "फोटो खिच्न मन पराउनेहरूका लागि ${c.ne} क्यामेरा थाम्न नसकिने सुन्दर ठाउँ हो। ${c.capitalNe} का साना गल्लीदेखि भव्य ${c.landmarkNe} सम्म उज्यालो र रङ हरेक पल बदलिन्छ। बिहान ${c.climateNe} ले सफा र कोमल फोटो खिच्न सजिलो हुन्छ। हाँसिरहेका बालबालिका र तातो ${c.foodNe} को फोटो पनि अवश्य खिच्नुहोस्। पछि घरमा एल्बम हेर्दा त्यो दिनको हावा र आवाज फेरि ताजा हुनेछ।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Travel Tip for Beginners",
                difficulty = "Beginner",
                korean = "처음으로 ${euro(ko)} 자유여행을 계획 중이시라면 이 세 가지 팁을 기억해 보세요. 첫째, 숙소는 이동이 편한 ${cap} 중심가에 잡으면 시간을 많이 아낄 수 있어요. 둘째, 아침 일찍 ${euro(lm)} 출발하면 여유롭고 한적하게 구경할 수 있습니다. 셋째, 현지인들이 줄 서 있는 작은 식당에서 ${eulReul(fd)} 드셔 보세요. 그리고 모르는 길은 언제든 친절하게 물어보시면 모두가 기쁘게 도와줄 거예요.",
                english = "If you are planning your first independent trip to ${c.en}, remember these three tips. First, book your stay near central ${c.capitalEn} to save lots of transit time. Second, head out early to ${c.landmarkEn} so you can enjoy it peacefully without crowds. Third, try ${c.foodEn} at small diners where locals line up. Whenever you are unsure of directions, just ask politely and people will gladly help.",
                nepali = "पहिलोपटक ${c.ne} को स्वतन्त्र यात्रा योजना बनाउँदै हुनुहुन्छ भने यी तीन टिप्स सम्झनुहोस्। पहिलो, आवतजावत सजिलो हुने ${c.capitalNe} को केन्द्रतिर बास रोज्नुहोस्। दोस्रो, बिहान सबेरै ${c.landmarkNe} जाँदा भीडबिना शान्तसँग घुम्न सकिन्छ। तेस्रो, स्थानीयको लाइन लाग्ने सानो पसलमा ${c.foodNe} खानुहोस्। बाटो नचिने विनम्रतापूर्वक सोध्नुहोस्, सबैले खुशीसाथ सघाउनेछन्।"
            ),
            ShadowingScenarioBlock(
                title = "${c.en} — Farewell at the Airport",
                difficulty = "Upper",
                korean = "공항에서 ${eulReul(ko)} 떠나는 비행기를 기다릴 때면 벌써 아쉬운 마음이 밀려와요. 며칠 동안 ${cap}의 거리를 걷고 ${eulReul(lm)} 바라보며 정말 많은 것을 배우고 느꼈거든요. 마지막 식사로 먹었던 ${iGa(fd)} 아직도 입안에 맴도는 것 같아 미소가 지어져요. 따뜻한 ${eulReul(cu)} 몸소 보여 준 모든 분들께 진심으로 감사 인사를 전하고 싶어요. 오늘의 이별은 끝이 아니라, 더 멋진 모습으로 다시 만날 새로운 약속입니다.",
                english = "Waiting at the airport to depart from ${c.en}, a wave of wistfulness already arrives. Over these days walking through ${c.capitalEn} and admiring ${c.landmarkEn}, I learned and felt so much. I smile realizing the taste of my final bowl of ${c.foodEn} still lingers. I want to thank everyone who showed me such warm ${c.cultureEn} firsthand. Today's goodbye is not an ending, but a promise to meet again even brighter.",
                nepali = "एयरपोर्टमा ${c.ne} बाट फर्किने विमान कुर्ने बेला मनमा हल्का न्यास्रोपन आउँछ। केही दिन ${c.capitalNe} का सडकमा हिँड्दै र ${c.landmarkNe} हेर्दै मैले धेरै कुरा सिकें। अन्तिम खानामा खाएको ${c.foodNe} को स्वाद सम्झेर मुस्कान आउँछ। न्यानो ${c.cultureNe} देखाउनुभएका सबैलाई हृदयदेखि धन्यवाद दिन चाहन्छु। आजको बिदाइ अन्त्य होइन, अझ राम्रो रूपमा फेरि भेट्ने वाचा हो।"
            )
        )
    }

    private fun appendIntroductionPassages(list: MutableList<ShadowingPassage>, startNum: Int): Int {
        var num = startNum
        val names = ShadowingTopicData.introNames
        val roles = ShadowingTopicData.introRoles
        val hobbies = ShadowingTopicData.introHobbies
        val goals = ShadowingTopicData.introGoals
        val countries = ShadowingCountriesData.countries

        val contexts = listOf(
            "First Day at Work" to "Beginner",
            "EPS Interview" to "Intermediate",
            "Korean Class" to "Beginner",
            "Language Cafe" to "Intermediate",
            "New Neighbor" to "Upper"
        )

        var seq = 0
        for (nIdx in names.indices) {
            for (rIdx in 0 until 5) {
                val role = roles[(nIdx + rIdx * 2) % roles.size]
                for (cIdx in contexts.indices) {
                    val name = names[nIdx]
                    val country = countries[(seq * 3 + nIdx) % countries.size]
                    val hobby = hobbies[(seq + rIdx) % hobbies.size]
                    val goal = goals[(seq + cIdx) % goals.size]
                    val (ctxTitle, diff) = contexts[cIdx]

                    val ko = when (cIdx) {
                        0 -> "안녕하세요, 처음 뵙겠습니다! 제 이름은 ${imnida(name.ko)}. 저는 ${country.ko}에서 왔고, 지금은 ${euro(role.ko)} 새롭게 시작하게 되었어요. 아직 서툰 점도 있겠지만 성실하게 배우면서 팀에 도움이 되고 싶습니다. 쉬는 날에는 주로 ${eulReul(hobby.ko)} 좋아해요. 앞으로 한국어 공부도 열심히 해서 ${iGa(goal.ko)} 제 목표예요. 잘 부탁드립니다!"
                        1 -> "안녕하십니까, 면접에 참여하게 된 ${imnida(name.ko)}. 제 고향인 ${eunNeun(country.ko)} 자연이 아름다운 곳이고, 평소 책임감이 강하다는 이야기를 자주 듣습니다. 이전부터 ${euro(role.ko)} 일할 준비를 꾸준히 해 왔어요. 스트레스를 받을 때는 ${eulReul(hobby.ko)} 하면서 마음을 다스려요. 한국에서 ${iGa(goal.ko)} 꼭 이루고 싶습니다. 기회를 주신다면 최선을 다하겠습니다!"
                        2 -> "여러분 안녕하세요! 저는 ${country.ko}에서 온 ${ieyo(name.ko)}. 지금은 ${euro(role.ko)} 지내면서 한국어를 공부하고 있어요. 한국어는 발음이 어렵지만 매일 조금씩 따라 말하니까 점점 재미있어져요. 여가 시간에는 ${eulReul(hobby.ko)} 하면서 기분 전환을 해요. 제 꿈은 ${ieyo(goal.ko)}. 우리 같이 즐겁게 공부하고 많이 대화해요!"
                        3 -> "반가워요! 오늘 처음 언어교환 모임에 온 ${ieyo(name.ko)}. 제 고향은 ${ieyo(country.ko)} — 나중에 꼭 소개해 드리고 싶어요. 평일에는 ${euro(role.ko)} 바쁘게 지내지만 주말에는 시간이 꽤 있어요. 그래서 요즘은 ${hobby.ko}에 푹 빠져 있습니다. 올해 안에 ${iGa(goal.ko)} 달성되면 정말 기쁠 것 같아요. 편하게 말 걸어 주세요!"
                        else -> "안녕하세요, 옆집에 새로 이사 온 ${imnida(name.ko)}. 원래 ${country.ko}에서 살다가 이번에 ${euro(role.ko)} 이 동네로 오게 되었어요. 동네가 조용하고 깨끗해서 첫날부터 무척 마음에 들었습니다. 시간이 나면 ${eulReul(hobby.ko)} 하면서 지내니까 혹시 마주치면 반갑게 인사해 주세요. 한국 생활에 잘 적응해서 ${iGa(goal.ko)} 꼭 이루고 싶어요. 앞으로 잘 지내면 좋겠습니다!"
                    }

                    val en = when (cIdx) {
                        0 -> "Hello, nice to meet you! My name is ${name.en}. I am from ${country.en}, and I am starting out as ${role.en}. I may still be learning some things, but I want to work sincerely and support the team. On days off I mostly enjoy ${hobby.en}. My goal is ${goal.en} while studying Korean steadily. Please take good care of me!"
                        1 -> "Hello, I am ${name.en}, honored to join this interview. My home country ${country.en} has beautiful nature, and people often say I am responsible. I have prepared steadily to work as ${role.en}. When stressed, I recharge through ${hobby.en}. In Korea, I truly want to achieve ${goal.en}. If given the chance, I will do my absolute best!"
                        2 -> "Hi everyone! I am ${name.en} from ${country.en}. Currently I am ${role.en} and studying Korean. Korean pronunciation is tricky, yet shadowing a little every day makes it more fun. In my free time I refresh myself with ${hobby.en}. My dream is ${goal.en}. Let us study joyfully and talk lots together!"
                        3 -> "Nice to meet you! I am ${name.en}, visiting this language exchange for the first time. My hometown is ${country.en} — I would love to tell you about it later. On weekdays I stay busy as ${role.en}, but weekends are open. Lately I am really into ${hobby.en}. Achieving ${goal.en} this year would make me so happy. Feel free to say hi!"
                        else -> "Hello, I am ${name.en}, your new neighbor who just moved in next door. I originally lived in ${country.en} and came to this neighborhood as ${role.en}. The area is so quiet and clean that I loved it from day one. When free, I spend time ${hobby.en}, so please say hello if we cross paths. I want to settle well in Korea and reach ${goal.en}. I look forward to being good neighbors!"
                    }

                    val ne = when (cIdx) {
                        0 -> "नमस्ते, भेटेर खुशी लाग्यो! मेरो नाम ${name.ne} हो। म ${country.ne} बाट आएको हुँ र अहिले ${role.ne} का रूपमा सुरु गर्दैछु। सुरुमा केही सिक्न बाँकी होला, तर इमानदारीसाथ टिमलाई सघाउन चाहन्छु। फुर्सदमा मलाई ${hobby.ne} मन पर्छ। मेरो लक्ष्य ${goal.ne} हो। सहयोग गर्नुहोला!"
                        1 -> "नमस्कार, म ${name.ne} हुँ। मेरो देश ${country.ne} प्राकृतिक रूपमा सुन्दर छ र मलाई जिम्मेवार व्यक्ति भनिन्छ। म ${role.ne} को कामका लागि निरन्तर तयारी गर्दैछु। तनाव हुँदा ${hobby.ne} गरेर मन शान्त पार्छु। कोरियामा ${goal.ne} पूरा गर्न चाहन्छु। मौका पाए पूरा मिहिनेत गर्नेछु!"
                        2 -> "सबैलाई नमस्ते! म ${country.ne} बाट आएको ${name.ne} हुँ। अहिले ${role.ne} हुँदै कोरियन भाषा सिक्दैछु। उच्चारण अलि गाह्रो भए पनि दैनिक अभ्यास गर्दा रमाइलो लाग्छ। फुर्सदमा ${hobby.ne} गर्छु। मेरो सपना ${goal.ne} हो। सबै मिलेर रमाइलोसँग सिकौं!"
                        3 -> "भेटेर खुशी लाग्यो! म भाषा साटासाट कार्यक्रममा पहिलोपटक आएको ${name.ne} हुँ। मेरो घर ${country.ne} हो — पछि त्यसबारे अवश्य बताउनेछु। कामका दिनमा ${role.ne} भएर व्यस्त हुन्छु तर सप्ताहान्तमा फुर्सद हुन्छ। आजभोलि मलाई ${hobby.ne} मन पर्छ। यो वर्ष ${goal.ne} पूरा भए खुशी हुनेछु!"
                        else -> "नमस्ते, म छेउको घरमा भर्खर सरेको ${name.ne} हुँ। पहिले ${country.ne} मा बस्थें, अहिले ${role.ne} भएर यहाँ आएको छु। यो टोल शान्त र सफा भएकाले पहिलो दिनमै मन पर्‍यो। फुर्सदमा ${hobby.ne} गर्छु, बाटोमा भेटिए अभिवादन गर्नुहोला। कोरियामा राम्ररी घुलमिल भएर ${goal.ne} पूरा गर्न चाहन्छु!"
                    }

                    list += ShadowingPassage(
                        id = "intro_${seq + 1}",
                        number = num++,
                        category = ShadowingCategory.INTRODUCTIONS,
                        title = "${name.en} (${country.en}) — $ctxTitle",
                        countryTag = country.en,
                        difficulty = diff,
                        korean = ko,
                        english = en,
                        nepali = ne
                    )
                    seq++
                }
            }
        }
        return num
    }

    private fun appendWorkplacePassages(list: MutableList<ShadowingPassage>, startNum: Int): Int {
        var num = startNum
        val places = ShadowingTopicData.workplaces
        val themes = ShadowingTopicData.workplaceThemes
        var seq = 0
        for (p in places) {
            for ((tIdx, t) in themes.withIndex()) {
                val diff = when (tIdx % 3) {
                    0 -> "Beginner"
                    1 -> "Intermediate"
                    else -> "Upper"
                }
                val ko = "저는 요즘 ${p.ko}에서 일하면서 매일 새로운 것을 배우고 있어요. 오늘은 특히 ${iGa(t.ko)} 가장 중요한 하루였습니다. 반장님께서 작업 전에 천천히 순서를 설명해 주셔서 실수 없이 잘 마칠 수 있었어요. 모르는 부분이 생기면 혼자 고민하지 않고 바로 옆 동료에게 정확하게 물어보는 습관을 들이고 있어요. 안전하고 기분 좋게 일한 덕분에 오늘도 보람찬 퇴근길이 되었어요."
                val en = "Lately I am working at ${p.en} and learning something new every day. Today, ${t.en} was especially the most important part of the shift. Our supervisor calmly explained the steps beforehand, so I finished accurately without mistakes. Whenever something is unclear, I make a habit of asking a coworker right away instead of guessing. Working safely and cheerfully made today's commute home truly rewarding."
                val ne = "आजभोलि म ${p.ne} मा काम गर्दै हरेक दिन नयाँ कुरा सिक्दैछु। आज विशेष गरी ${t.ne} दिनको सबैभन्दा महत्वपूर्ण काम थियो। सुपरभाइजरले सुरुमै क्रम बुझाइदिनुभएकाले बिना गल्ती राम्ररी सकें। नबुझेको कुरा अनुमान गर्नुको सट्टा सहकर्मीलाई तुरुन्त सोध्ने बानी बसाएको छु। सुरक्षित र खुशीसाथ काम गरेकाले घर फर्किंदा सन्तोष लाग्यो।"
                list += ShadowingPassage(
                    id = "work_${seq + 1}",
                    number = num++,
                    category = ShadowingCategory.WORKPLACE,
                    title = "${t.en.replaceFirstChar { it.uppercase() }} at ${p.en}",
                    difficulty = diff,
                    korean = ko,
                    english = en,
                    nepali = ne
                )
                seq++
            }
        }
        return num
    }

    private fun appendDailyLifePassages(list: MutableList<ShadowingPassage>, startNum: Int): Int {
        var num = startNum
        val times = ShadowingTopicData.dailyTimes
        val acts = ShadowingTopicData.dailyActivities
        var seq = 0
        for (time in times) {
            for (act in acts) {
                for (tone in 0..1) {
                    val ko = if (tone == 0) {
                        "${time.ko}에는 평소보다 조금 여유롭게 하루를 시작하고 싶었어요. 그래서 눈을 뜨자마자 가볍게 기지개를 켜고 따뜻한 물을 한 잔 마셨습니다. 그다음에 ${act.ko}. 작은 일이라도 미루지 않고 해내니까 마음이 훨씬 가벼워지더라고요. 이렇게 하루를 정돈하면 내일도 더 기분 좋게 맞이할 수 있을 거예요."
                    } else {
                        "여러분은 ${eulReul(time.ko)} 어떻게 보내시는 편인가요? 저는 오늘 ${act.ko}. 처음에는 조금 귀찮다고 생각했는데, 막상 시작해 보니 생각보다 금방 끝나고 기분까지 상쾌해졌어요. 바쁠수록 기본적인 생활 리듬을 지키는 게 정말 중요한 것 같아요. 이제 잠깐 쉬면서 좋아하는 음악을 한 곡 들으려고 해요."
                    }
                    val en = if (tone == 0) {
                        "On ${time.en}, I wanted to start a little more calmly than usual. So right after waking up, I stretched lightly and drank a glass of warm water. After that, I ${act.en}. Finishing small tasks without putting them off made my mind feel so much lighter. Keeping a day organized like this helps me welcome tomorrow gladly."
                    } else {
                        "How do you usually spend ${time.en}? Today I ${act.en}. At first I felt a bit lazy about it, yet once I started it finished quickly and refreshed my mood. The busier life gets, the more important simple daily rhythm becomes. Now I am going to rest a moment and listen to a favorite song."
                    }
                    val ne = if (tone == 0) {
                        "${time.ne} मा म सधैंभन्दा अलि शान्त भएर दिन सुरु गर्न चाहन्थें। उठ्नासाथ हल्का जिउ तन्काएँ र एक गिलास मनतातो पानी पिएँ। त्यसपछि मैले ${act.ne}। साना काम पनि नसाँची सिध्याउँदा मन निकै हलुका भयो। यसरी दिन व्यवस्थित बनाउँदा भोलि झन् रमाइलो हुन्छ।"
                    } else {
                        "तपाईंहरू ${time.ne} कसरी बिताउनुहुन्छ? आज मैले ${act.ne}। सुरुमा अलि अल्छी लागेको थियो, तर थालेपछि छिट्टै सकियो र मन ताजा भयो। जति व्यस्त भए पनि दैनिक तालिका मिलाउनु महत्वपूर्ण हुन्छ। अब एकछिन आराम गरेर मनपर्ने गीत सुन्छु।"
                    }
                    list += ShadowingPassage(
                        id = "daily_${seq + 1}",
                        number = num++,
                        category = ShadowingCategory.DAILY_LIFE,
                        title = "${time.en.replaceFirstChar { it.uppercase() }} Routine #${(seq % 10) + 1}",
                        difficulty = if (tone == 0) "Beginner" else "Intermediate",
                        korean = ko,
                        english = en,
                        nepali = ne
                    )
                    seq++
                }
            }
        }
        return num
    }

    private fun appendFoodPassages(list: MutableList<ShadowingPassage>, startNum: Int): Int {
        var num = startNum
        val foods = ShadowingTopicData.foods
        val places = ShadowingTopicData.foodPlaces
        var seq = 0
        for (food in foods) {
            for (place in places) {
                for (style in 0..1) {
                    val ko = if (style == 0) {
                        "오늘 저녁에는 오랜만에 ${place.ko}에 들러 ${eulReul(food.ko)} 먹었어요. 문을 열자마자 고소하고 따뜻한 냄새가 퍼져서 배가 더 고파졌거든요. 주문한 음식이 나오자마자 한 숟가락 먹어 보았는데 정말 감탄이 절로 나왔어요. 자극적이지 않으면서도 깊은 맛이 살아 있어서 마지막 한 입까지 맛있게 비웠습니다. 다음 주에는 친구도 꼭 같이 데리고 와야겠어요."
                    } else {
                        "맛있는 ${iGa(food.ko)} 생각날 때 제가 항상 떠올리는 곳이 바로 ${ieyo(place.ko)}. 가격이 부담스럽지 않은데도 재료가 신선해서 늘 사람이 많아요. 바쁜 날에 혼자 조용히 앉아 따뜻한 식사를 하면 큰 위로가 되더라고요. 친절한 사장님께서 반찬도 넉넉히 챙겨 주셔서 마음이 더욱 든든했어요. 한국에 오신다면 꼭 한 번 들러 보시길 추천드려요!"
                    }
                    val en = if (style == 0) {
                        "For dinner today, I stopped by ${place.en} for the first time in a while and had ${food.en}. The moment I opened the door, a warm savory aroma filled the room and made me even hungrier. At the very first spoonful, I could not help smiling with amazement. The flavor was deep without being harsh, so I happily finished every bite. Next week I definitely want to bring a friend along."
                    } else {
                        "Whenever I crave delicious ${food.en}, the place that comes to mind is ${place.en}. The price is gentle yet ingredients are fresh, so it is always lively. On busy days, sitting alone with a warm meal brings real comfort. The kind owner always gives generous side dishes, making my heart feel full too. If you visit Korea, I definitely recommend stopping by!"
                    }
                    val ne = if (style == 0) {
                        "आज साँझ धेरै पछि ${place.ne} मा गएर ${food.ne} खाएँ। ढोका खोल्नासाथ मिठो सुगन्ध आयो र झन् भोक लाग्यो। पहिलो चम्चा चाख्नासाथ स्वाद देखेर अचम्म लाग्यो। धेरै तिखो नभई गहिरो स्वाद भएकाले अन्त्यसम्म आनन्दले खाएँ। अर्को हप्ता साथीलाई पनि अवश्य लिएर आउनेछु।"
                    } else {
                        "स्वादिलो ${food.ne} खाने मन लाग्दा मलाई सधैं ${place.ne} याद आउँछ। मूल्य सस्तो भए पनि सामग्री ताजा हुने भएकाले सधैं भीड हुन्छ। व्यस्त दिनमा एक्लै बसेर तातो खाना खाँदा मनमा आराम मिल्छ। दयालु साहुजीले साइड डिस पनि मनग्य दिनुभयो। कोरिया आउनुभए अवश्य एकपटक जानुहोला!"
                    }
                    list += ShadowingPassage(
                        id = "food_${seq + 1}",
                        number = num++,
                        category = ShadowingCategory.FOOD,
                        title = "${food.en.replaceFirstChar { it.uppercase() }} — ${place.en}",
                        difficulty = if (style == 0) "Beginner" else "Intermediate",
                        korean = ko,
                        english = en,
                        nepali = ne
                    )
                    seq++
                }
            }
        }
        return num
    }

    private fun appendTravelPassages(list: MutableList<ShadowingPassage>, startNum: Int): Int {
        var num = startNum
        val places = ShadowingTopicData.travelPlaces
        val modes = ShadowingTopicData.travelModes
        var seq = 0
        for (place in places) {
            for (mode in modes) {
                for (angle in 0..1) {
                    val ko = if (angle == 0) {
                        "지난 주말에 저는 ${eulReul(mode.ko)} 타고 ${euro(place.ko)} 당일치기 여행을 다녀왔어요. 창밖으로 스쳐 지나가는 풍경을 바라보고 있으니까 복잡했던 생각이 말끔히 정리되더라고요. 도착하자마자 지도 앱을 보면서 유명한 골목과 전망대를 천천히 걸었습니다. 바람이 맑고 하늘이 푸르러서 어느 각도에서 찍어도 사진이 정말 예쁘게 나왔어요. 짧았지만 오래도록 기억에 남을 소중한 여행이었습니다."
                    } else {
                        "이번 휴가에는 ${eulReul(mode.ko)} 이용해서 ${euro(place.ko)} 가 보는 건 어떨까요? 이동하는 시간마저 여행의 설렘으로 가득 채울 수 있거든요. 저는 미리 시간표를 확인하고 편한 좌석을 예매해 두는 편이에요. 현지에 도착하면 서두르지 않고 현지 사람들이 추천하는 산책길부터 걸어 보세요. 일상을 떠나 새로운 풍경을 만나는 순간이 가장 큰 휴식이에요."
                    }
                    val en = if (angle == 0) {
                        "Last weekend I took ${mode.en} for a day trip to ${place.en}. Watching the scenery pass outside the window cleared all my tangled thoughts. As soon as I arrived, I checked my map and strolled slowly through famous alleys and viewpoints. With fresh wind and blue skies, every photo turned out lovely from any angle. It was short, yet a precious trip I will remember for a long time."
                    } else {
                        "How about using ${mode.en} to visit ${place.en} this holiday? Even the journey itself fills with excitement. I like checking schedules ahead and reserving a comfortable seat. Once there, avoid rushing and start with a walking trail locals recommend. Meeting new scenery away from routine is the greatest rest of all."
                    }
                    val ne = if (angle == 0) {
                        "गत सप्ताहान्तमा म ${mode.ne} चढेर ${place.ne} एकदिने यात्रा गएँ। झ्यालबाहिरको दृश्य हेर्दा मनका सबै तनाव हटे। पुग्नासाथ नक्सा हेर्दै प्रसिद्ध गल्ली र दृश्यबिन्दुतिर बिस्तारै हिँडें। सफा हावा र नीलो आकाशले हरेक फोटो सुन्दर आयो। छोटो भए पनि लामो समय सम्झिरहने यात्रा भयो।"
                    } else {
                        "यो बिदामा ${mode.ne} प्रयोग गरेर ${place.ne} जाने योजना बनाउँदा कस्तो होला? यात्राको समय पनि उत्साहले भरिन्छ। म समयतालिका पहिले हेरेर सजिलो सिट बुक गर्छु। त्यहाँ पुगेर हतार नगरी स्थानीयले सुझाव दिएको बाटो हिँड्नुहोस्। नयाँ दृश्य भेट्नु नै सबैभन्दा ठूलो आराम हो।"
                    }
                    list += ShadowingPassage(
                        id = "travel_${seq + 1}",
                        number = num++,
                        category = ShadowingCategory.TRAVEL,
                        title = "${place.en} by ${mode.en}",
                        difficulty = if (angle == 0) "Beginner" else "Intermediate",
                        korean = ko,
                        english = en,
                        nepali = ne
                    )
                    seq++
                }
            }
        }
        return num
    }

    private fun appendShoppingPassages(list: MutableList<ShadowingPassage>, startNum: Int): Int {
        var num = startNum
        val items = ShadowingTopicData.shopItems
        val sits = ShadowingTopicData.shopSituations
        var seq = 0
        for (item in items) {
            for (sit in sits) {
                for (tone in 0..1) {
                    val ko = if (tone == 0) {
                        "저기요, 실례지만 ${eulReul(item.ko)} 찾고 있는데 혹시 이 매장에도 있나요? 오늘은 특히 ${euro(sit.ko)} 때문에 조금 자세히 안내를 받고 싶어요. 가격과 품질을 비교해 보고 오래 쓸 수 있는 제품으로 고르고 싶거든요. 영수증은 나중에 필요할 수 있으니 꼭 잘 챙겨 두어야겠어요. 친절하게 도와주셔서 정말 감사합니다!"
                    } else {
                        "어제 오랜만에 쇼핑하러 나가서 마음에 쏙 드는 ${eulReul(item.ko)} 하나 샀어요. 그런데 집에 와서 보니 ${iGa(sit.ko)} 생겨서 다시 매장에 연락해 보았습니다. 다행히 직원분께서 아주 차분하고 친절하게 방법을 설명해 주셨어요. 다음부터는 계산하기 전에 조건과 옵션을 한 번 더 꼼꼼히 확인하려고 해요. 덕분에 한국어로 쇼핑하는 자신감이 한층 올라갔습니다."
                    }
                    val en = if (tone == 0) {
                        "Excuse me, I am looking for ${item.en} — do you carry it in this store? Today I would like a little detailed help because of ${sit.en}. I want to compare price and quality and choose something long-lasting. I should be sure to keep the receipt in case I need it later. Thank you so much for your kind help!"
                    } else {
                        "Yesterday I went shopping and bought ${item.en} that I really loved. Once I got home, however, I ran into ${sit.en} and contacted the store again. Fortunately, the staff calmly and kindly explained what to do. Next time I will double-check terms and options carefully before paying. Still, my confidence shopping in Korean grew even stronger."
                    }
                    val ne = if (tone == 0) {
                        "माफ गर्नुहोस्, म ${item.ne} खोज्दै छु — के यो पसलमा छ? आज विशेष गरी ${sit.ne} भएकाले अलि विस्तृत जानकारी चाहन्छु। मूल्य र गुणस्तर तुलना गरेर टिकाउ सामान छान्न चाहन्छु। पछि चाहिन सक्ने भएकाले रसिद राम्ररी राख्नुपर्छ। सहयोग गर्नुभएकोमा धेरै धन्यवाद!"
                    } else {
                        "हिजो सपिङ जाँदा मलाई एकदम मन परेको ${item.ne} किनें। तर घर आएपछि ${sit.ne} परेर पसलमा फेरि सम्पर्क गरें। भाग्यवश कर्मचारीले शान्त र विनम्र भएर उपाय बताइदिनुभयो। अर्को पटक तिर्नुअघि शर्त र विकल्प राम्ररी जाँच गर्नेछु। यसले कोरियनमा सपिङ गर्ने आत्मविश्वास बढ्यो।"
                    }
                    list += ShadowingPassage(
                        id = "shop_${seq + 1}",
                        number = num++,
                        category = ShadowingCategory.SHOPPING,
                        title = "${item.en.replaceFirstChar { it.uppercase() }} (${sit.en})",
                        difficulty = if (tone == 0) "Beginner" else "Intermediate",
                        korean = ko,
                        english = en,
                        nepali = ne
                    )
                    seq++
                }
            }
        }
        return num
    }

    private fun appendHealthPassages(list: MutableList<ShadowingPassage>, startNum: Int): Int {
        var num = startNum
        val topics = ShadowingTopicData.healthTopics
        var seq = 0
        for (t in topics) {
            for (v in 0 until 12) {
                val tip = when (v % 4) {
                    0 -> TrilingualText("따뜻한 물을 자주 마시고 무리하지 않는 것이 첫 번째예요", "drinking warm water often and avoiding overwork comes first", "मनतातो पानी पटक-पटक पिउने र धेरै थकान नलिने पहिलो उपाय हो")
                    1 -> TrilingualText("증상이 길어지면 참지 말고 가까운 병원에 가서 진료를 받으세요", "if symptoms persist, do not hold back and visit a clinic", "लक्षण लम्बिए नसही नजिकको अस्पतालमा जँचाउनुहोस्")
                    2 -> TrilingualText("충분한 수면과 가벼운 산책이 회복에 큰 도움이 됩니다", "enough sleep and light walks help recovery tremendously", "पर्याप्त निद्रा र हल्का हिँडाइले छिटो आराम दिन्छ")
                    else -> TrilingualText("약사님께 정확한 복용 시간과 주의 사항을 꼭 물어보세요", "always ask the pharmacist exact dosing times and cautions", "फार्मासिस्टलाई औषधि खाने समय र सावधानी अवश्य सोध्नुहोस्")
                }
                val diff = if (v % 3 == 0) "Beginner" else if (v % 3 == 1) "Intermediate" else "Upper"
                val ko = "건강은 매일 조금씩 챙길 때 가장 잘 지킬 수 있어요. 특히 ${t.ko}에는 몸의 신호를 놓치지 말아야 합니다. 이럴 때는 ${tip.ko}. 바쁜 일정 때문에 자신을 돌보지 못하면 결국 더 오래 쉬어야 하거든요. 오늘 하루도 건강한 습관으로 몸과 마음을 따뜻하게 챙겨 보세요."
                val en = "Health is best protected when cared for a little every day. Especially ${t.en}, you should never ignore your body's signals. At times like this, ${tip.en}. Ignoring yourself because of busy schedules only forces longer rest later. Care warmly for both body and mind with healthy habits today."
                val ne = "हरेक दिन थोरै ध्यान दिँदा स्वास्थ्य सबैभन्दा सुरक्षित रहन्छ। विशेष गरी ${t.ne} शरीरको संकेतलाई बेवास्ता गर्नु हुँदैन। यस्तो बेला ${tip.ne}। व्यस्तताले आफ्नो ख्याल नगरे पछि अझ लामो आराम गर्नुपर्छ। आज पनि स्वस्थ बानीले शरीर र मनको ख्याल राख्नुहोस्।"
                list += ShadowingPassage(
                    id = "health_${seq + 1}",
                    number = num++,
                    category = ShadowingCategory.HEALTH,
                    title = "Health Guide #${seq + 1} — ${t.en.take(36)}",
                    difficulty = diff,
                    korean = ko,
                    english = en,
                    nepali = ne
                )
                seq++
            }
        }
        return num
    }

    private fun appendWeatherPassages(list: MutableList<ShadowingPassage>, startNum: Int): Int {
        var num = startNum
        val seasons = ShadowingTopicData.weatherSeasons
        var seq = 0
        for (s in seasons) {
            for (v in 0 until 15) {
                val mood = when (v % 3) {
                    0 -> TrilingualText("괜히 기분이 설레고 산책하고 싶어집니다", "my heart feels excited and I want to take a walk", "मन उत्साहित भएर बाहिर घुम्न मन लाग्छ")
                    1 -> TrilingualText("따뜻한 차 한 잔과 함께 하루를 정리하기 참 좋아요", "it is lovely to wrap up the day with a warm cup of tea", "एक कप तातो चियासँग दिन सिध्याउन निकै राम्रो हुन्छ")
                    else -> TrilingualText("일교차에 대비해 얇은 겉옷을 챙기는 것이 현명해요", "packing a light outer layer for temperature swings is smart", "तापक्रम परिवर्तनबाट बच्न पातलो ज्याकेट राख्नु बुद्धिमानी हुन्छ")
                }
                val ko = "오늘 밖을 보니 ${ieyo(s.ko)}. 이렇게 계절이 바뀔 때마다 공기의 냄새와 하늘빛이 달라져서 참 신기해요. 이런 날씨에는 ${mood.ko}. 아침에 출근하기 전에 일기예보를 잠깐 확인해 두면 훨씬 편안한 하루를 보낼 수 있어요. 여러분이 계신 곳의 오늘은 어떤 날씨인지도 궁금하네요!"
                val en = "Looking outside today, it is ${s.en}. It is fascinating how the air and sky color shift whenever the season turns. On days like this, ${mood.en}. Checking the forecast briefly before leaving home makes the whole day much smoother. I wonder what the weather is like where you are today!"
                val ne = "आज बाहिर हेर्दा ${s.ne} रहेछ। ऋतु फेरिँदा हावाको सुगन्ध र आकाशको रङ बदलिएको देख्दा रमाइलो लाग्छ। यस्तो मौसममा ${mood.ne}। घर निस्कनुअघि मौसम पूर्वानुमान हेर्दा दिन निकै सहज हुन्छ। तपाईं भएको ठाउँमा आज कस्तो मौसम छ होला?"
                list += ShadowingPassage(
                    id = "weather_${seq + 1}",
                    number = num++,
                    category = ShadowingCategory.WEATHER,
                    title = "Weather Note #${seq + 1}",
                    difficulty = if (v % 2 == 0) "Beginner" else "Intermediate",
                    korean = ko,
                    english = en,
                    nepali = ne
                )
                seq++
            }
        }
        return num
    }

    private fun appendCulturePassages(list: MutableList<ShadowingPassage>, startNum: Int): Int {
        var num = startNum
        val topics = ShadowingTopicData.cultureTopics
        var seq = 0
        for (c in topics) {
            for (v in 0 until 12) {
                val note = when (v % 3) {
                    0 -> TrilingualText("처음에는 낯설게 느껴져도 의미를 알고 나면 정말 따뜻하게 다가와요", "even if unfamiliar at first, once you know the meaning it feels warm", "सुरुमा अनौठो लागे पनि अर्थ बुझेपछि निकै आत्मीय लाग्छ")
                    1 -> TrilingualText("이 문화는 상대방을 존중하고 배려하려는 마음에서 시작되었다고 해요", "this custom began from wanting to respect and care for others", "यो चलन अरूलाई सम्मान र ख्याल राख्ने भावनाबाट सुरु भएको हो")
                    else -> TrilingualText("한국 친구들과 대화할 때 이 점을 기억하면 훨씬 좋은 인상을 줄 수 있어요", "remembering this leaves a wonderful impression when talking with Korean friends", "कोरियन साथीहरूसँग बोल्दा यो कुरा सम्झिए राम्रो छाप पर्छ")
                }
                val ko = "한국 문화를 배우다 보면 ${iGa(c.ko)} 참 인상적이에요. ${note.ko}. 나라마다 예절이 조금씩 다르지만 사람을 아끼는 기본 마음은 어디나 비슷한 것 같아요. 직접 경험하면서 물어보면 책보다 훨씬 생생하게 이해할 수 있습니다. 이런 작은 발견이 한국어 공부를 더 즐겁게 만들어 줘요!"
                val en = "While learning Korean culture, ${c.en} really stands out. ${note.en}. Etiquette varies slightly across countries, yet the basic heart of caring for people is similar everywhere. Asking and experiencing it firsthand teaches far more vividly than textbooks. Small discoveries like this make learning Korean even more joyful!"
                val ne = "कोरियन संस्कृति सिक्दा ${c.ne} निकै प्रभावकारी लाग्छ। ${note.ne}। देशअनुसार शिष्टाचार फरक भए पनि मानिसलाई आदर गर्ने भावना उस्तै हुन्छ। आफैं अनुभव गर्दा किताबभन्दा राम्ररी बुझिन्छ। यस्ता साना खोजले कोरियन सिकाइलाई झन् रमाइलो बनाउँछ!"
                list += ShadowingPassage(
                    id = "culture_${seq + 1}",
                    number = num++,
                    category = ShadowingCategory.CULTURE,
                    title = "Culture Insight #${seq + 1}",
                    difficulty = if (v % 3 == 0) "Beginner" else if (v % 3 == 1) "Intermediate" else "Upper",
                    korean = ko,
                    english = en,
                    nepali = ne
                )
                seq++
            }
        }
        return num
    }

    private fun appendHobbyPassages(list: MutableList<ShadowingPassage>, startNum: Int): Int {
        var num = startNum
        val hobbies = ShadowingTopicData.hobbyTopics
        var seq = 0
        for (h in hobbies) {
            for (v in 0 until 12) {
                val ko = "바쁜 한 주를 보낸 뒤 저를 가장 행복하게 해 주는 취미는 ${ieyo(h.ko)}. 처음에는 잘하지 못해서 조금 부끄럽기도 했지만, 꾸준히 하다 보니 실력이 느는 재미가 있더라고요. 좋아하는 일에 온전히 집중하는 한 시간은 어떤 휴식보다 큰 에너지를 줍니다. 요즘은 같은 취미를 가진 사람들과 이야기를 나누는 것도 정말 즐거워요. 여러분도 작은 취미 하나쯤 시작해 보시면 어떨까요?"
                val en = "After a busy week, the hobby that makes me happiest is ${h.en}. At first I felt a bit shy being a beginner, yet practicing steadily made improvement so rewarding. One hour fully focused on what you love gives more energy than any rest. Lately talking with others who share this hobby is fun too. Why not start a small hobby of your own?"
                val ne = "व्यस्त हप्तापछि मलाई सबैभन्दा खुशी दिने रुचि ${h.ne} हो। सुरुमा अलि लाज लागे पनि निरन्तर अभ्यास गर्दा सुधार भएको देखेर रमाइलो लाग्यो। मनपर्ने काममा एक घण्टा ध्यान दिँदा ठूलो ऊर्जा मिल्छ। उस्तै रुचि भएका मानिससँग कुरा गर्न पनि रमाइलो हुन्छ। तपाईंले पनि एउटा सानो रुचि सुरु गर्नुभए कस्तो होला?"
                list += ShadowingPassage(
                    id = "hobby_${seq + 1}",
                    number = num++,
                    category = ShadowingCategory.HOBBIES,
                    title = "Hobby Story #${seq + 1}",
                    difficulty = if (v % 2 == 0) "Beginner" else "Intermediate",
                    korean = ko,
                    english = en,
                    nepali = ne
                )
                seq++
            }
        }
        return num
    }

    private fun appendGoalPassages(list: MutableList<ShadowingPassage>, startNum: Int): Int {
        var num = startNum
        val goals = ShadowingTopicData.goalTopics
        var seq = 0
        for (g in goals) {
            for (v in 0 until 12) {
                val ko = "요즘 제 마음속에 가장 크게 자리 잡은 다짐은 바로 ${ieyo(g.ko)}. 물론 중간에 지치거나 포기하고 싶은 순간도 가끔 찾아오겠죠. 하지만 어제보다 한 걸음만 더 나아가자는 마음으로 매일 꾸준히 실천하려고 해요. 작은 습관이 모여서 결국 큰 변화를 만든다는 것을 믿기 때문이에요. 포기하지 않고 계속 걸어가면 언젠가 웃으며 이 순간을 떠올릴 날이 꼭 올 거예요!"
                val en = "The biggest resolution in my heart right now is ${g.en}. Of course, moments of fatigue or doubt will come along the way. Still, I plan to keep showing up every day with the mindset of taking just one step farther than yesterday. I believe small habits stack together to create big change. If I keep walking without quitting, the day I look back smiling will surely come!"
                val ne = "आजभोलि मेरो मनमा सबैभन्दा ठूलो संकल्प ${g.ne} हो। पक्कै पनि बीचमा थकान वा शंकाका क्षण आउनेछन्। तर हिजोभन्दा एक कदम अघि बढ्ने सोचले दैनिक निरन्तरता दिनेछु। साना बानी मिलेर नै ठूलो परिवर्तन ल्याउँछन् भन्ने मेरो विश्वास छ। हार नमानी अघि बढिरहे एकदिन मुस्कुराउँदै सम्झने दिन अवश्य आउनेछ!"
                list += ShadowingPassage(
                    id = "goal_${seq + 1}",
                    number = num++,
                    category = ShadowingCategory.GOALS,
                    title = "Future Goal #${seq + 1}",
                    difficulty = if (v % 3 == 0) "Intermediate" else if (v % 3 == 1) "Upper" else "Beginner",
                    korean = ko,
                    english = en,
                    nepali = ne
                )
                seq++
            }
        }
        return num
    }
}
