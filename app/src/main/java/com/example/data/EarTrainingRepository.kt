package com.example.data

import android.content.Context
import org.json.JSONObject
import kotlin.random.Random

enum class EarTrainingCategory(
    val id: String,
    val label: String,
    val shortLabel: String
) {
    PLAIN_ASP_TENSE("PLAIN_ASP_TENSE", "Consonants (달 / 탈 / 딸)", "Consonants"),
    VOWEL_CONTRAST("VOWEL_CONTRAST", "Vowels (ㅐ/ㅔ · ㅓ/ㅗ · ㅜ/ㅡ)", "Vowels"),
    BATCHIM_FINAL("BATCHIM_FINAL", "Batchim Finals (ㄴ / ㅇ / ㅁ / ㄹ)", "Batchim"),
    SOUND_CHANGE("SOUND_CHANGE", "Sound Rules ([궁물] · [가치] · [열락])", "Sound Rules"),
    SIMILAR_WORDS("SIMILAR_WORDS", "Similar-Sounding Words (유사 발음)", "Similar Words"),
    NUMBERS_DATES("NUMBERS_DATES", "Numbers, Dates & Times (숫자 · 날짜)", "Numbers & Dates");

    companion object {
        fun fromId(raw: String): EarTrainingCategory =
            entries.firstOrNull { it.id == raw } ?: SIMILAR_WORDS
    }
}

enum class EarDrillFilter(val label: String, val badge: String) {
    ALL("All", "Mixed"),
    CONSONANTS("Consonants", "달/탈/딸"),
    VOWELS("Vowels", "ㅐ/ㅔ"),
    BATCHIM_SOUND("Batchim", "ㄴ/ㅇ/ㅁ"),
    NUMBERS_DATES("Numbers", "숫자"),
    DICTATION("Type", "받아쓰기")
}

data class EarPairItem(
    val id: String,
    val korean: String,
    val spoken: String,
    val roman: String,
    val english: String,
    val nepali: String,
    val exampleKo: String,
    val exampleEn: String,
    val exampleNe: String
)

data class EarPairGroup(
    val id: String,
    val number: Int,
    val category: EarTrainingCategory,
    val contrastLabel: String,
    val title: String,
    val tipEnglish: String,
    val tipNepali: String,
    val items: List<EarPairItem>
)

data class EarDrillQuestion(
    val id: String,
    val category: EarTrainingCategory,
    val promptTypeLabel: String,
    val isDictationInput: Boolean,
    val listenWordKorean: String,
    val listenSentenceKorean: String,
    val targetItem: EarPairItem,
    val options: List<EarPairItem>,
    val correctOptionIndex: Int,
    val tipEnglish: String,
    val tipNepali: String
)

object EarTrainingRepository {

    private const val ASSET_PATH = "grammar/ear_training_data.json"

    @Volatile
    private var cachedGroups: List<EarPairGroup>? = null

    fun loadGroups(context: Context): List<EarPairGroup> {
        cachedGroups?.let { return it }
        synchronized(this) {
            cachedGroups?.let { return it }
            val loaded = parseJson(context)
            cachedGroups = loaded
            return loaded
        }
    }

    fun totalWordCount(context: Context): Int = loadGroups(context).sumOf { it.items.size }

    fun matchesDictationInput(userInput: String, target: EarPairItem): Boolean {
        val normInput = normalizeForDictation(userInput)
        if (normInput.isEmpty()) return false
        val normKorean = normalizeForDictation(target.korean)
        val normSpoken = normalizeForDictation(
            target.spoken.removePrefix("[").removeSuffix("]")
        )
        return normInput == normKorean || (normSpoken.isNotEmpty() && normInput == normSpoken)
    }

    fun normalizeForDictation(raw: String): String {
        return raw.trim()
            .replace(Regex("[\\s.,?!~\"'()\\[\\]·/]"), "")
            .lowercase()
    }

    fun buildDrillQueue(
        context: Context,
        filter: EarDrillFilter,
        count: Int = 25,
        random: Random = Random.Default
    ): List<EarDrillQuestion> {
        val allGroups = loadGroups(context)
        if (allGroups.isEmpty()) return emptyList()

        val rawEligible = when (filter) {
            EarDrillFilter.ALL -> allGroups
            EarDrillFilter.CONSONANTS -> allGroups.filter { it.category == EarTrainingCategory.PLAIN_ASP_TENSE }
            EarDrillFilter.VOWELS -> allGroups.filter { it.category == EarTrainingCategory.VOWEL_CONTRAST }
            EarDrillFilter.BATCHIM_SOUND -> allGroups.filter {
                it.category == EarTrainingCategory.BATCHIM_FINAL || it.category == EarTrainingCategory.SOUND_CHANGE
            }
            EarDrillFilter.NUMBERS_DATES -> allGroups.filter { it.category == EarTrainingCategory.NUMBERS_DATES }
            EarDrillFilter.DICTATION -> allGroups
        }.ifEmpty { allGroups }

        // Prefer groups with genuine tight minimal pairs (never show mismatched unrelated words)
        val tightEligible = rawEligible.filter { EarMinimalPairMatcher.hasTightRealPairs(it) }
            .ifEmpty { rawEligible }
        val allRealItems = allGroups.flatMap { it.items }.distinctBy { it.korean }

        val questions = mutableListOf<EarDrillQuestion>()
        val shuffledGroups = tightEligible.shuffled(random)

        for (i in 0 until count) {
            val shouldInjectDynamicNumber = (filter == EarDrillFilter.NUMBERS_DATES && i % 2 == 0) ||
                (filter == EarDrillFilter.ALL && i % 6 == 4) ||
                (filter == EarDrillFilter.DICTATION && i % 7 == 5)

            if (shouldInjectDynamicNumber) {
                questions.add(
                    generateDynamicNumberDrill(
                        index = i,
                        isDictationInput = (filter == EarDrillFilter.DICTATION),
                        random = random
                    )
                )
                continue
            }

            val group = shuffledGroups[i % shuffledGroups.size]
            val target = if (group.category == EarTrainingCategory.SOUND_CHANGE ||
                group.category == EarTrainingCategory.NUMBERS_DATES
            ) {
                group.items.random(random)
            } else {
                // Pick a target word that actually has close minimal-pair neighbors in this group
                val tightlyPaired = group.items.filter { a ->
                    group.items.any { b ->
                        b.korean != a.korean && EarMinimalPairMatcher.soundDistance(a.korean, b.korean) <= 4
                    }
                }
                (tightlyPaired.ifEmpty { group.items }).random(random)
            }
            val isDictation = filter == EarDrillFilter.DICTATION

            if (isDictation) {
                questions.add(
                    EarDrillQuestion(
                        id = "drill_${filter.name}_${i}_${target.id}",
                        category = group.category,
                        promptTypeLabel = group.contrastLabel.ifBlank { group.category.shortLabel },
                        isDictationInput = true,
                        listenWordKorean = target.korean,
                        listenSentenceKorean = target.exampleKo,
                        targetItem = target,
                        options = emptyList(),
                        correctOptionIndex = -1,
                        tipEnglish = group.tipEnglish,
                        tipNepali = group.tipNepali
                    )
                )
            } else {
                val closeOptions = EarMinimalPairMatcher.buildCloseOptions(
                    target = target,
                    group = group,
                    allRealItems = allRealItems,
                    random = random
                )
                val correctIdx = closeOptions.indexOfFirst { it.id == target.id || it.korean == target.korean }
                    .coerceAtLeast(0)

                questions.add(
                    EarDrillQuestion(
                        id = "drill_${filter.name}_${i}_${target.id}",
                        category = group.category,
                        promptTypeLabel = group.contrastLabel.ifBlank { group.category.shortLabel },
                        isDictationInput = false,
                        listenWordKorean = target.korean,
                        listenSentenceKorean = target.exampleKo,
                        targetItem = target,
                        options = closeOptions,
                        correctOptionIndex = correctIdx,
                        tipEnglish = group.tipEnglish,
                        tipNepali = group.tipNepali
                    )
                )
            }
        }
        return questions
    }

    fun generateDynamicNumberDrill(
        index: Int,
        isDictationInput: Boolean = false,
        random: Random = Random.Default
    ): EarDrillQuestion {
        val kind = index % 4
        return when (kind) {
            0 -> buildDynamicDateDrill(index, isDictationInput, random)
            1 -> buildDynamicTimeDrill(index, isDictationInput, random)
            2 -> buildDynamicPriceDrill(index, isDictationInput, random)
            else -> buildDynamicFloorRoomDrill(index, isDictationInput, random)
        }
    }

    private val sinoMonthNames = mapOf(
        1 to "일월", 2 to "이월", 3 to "삼월", 4 to "사월",
        5 to "오월", 6 to "유월", 7 to "칠월", 8 to "팔월",
        9 to "구월", 10 to "시월", 11 to "십일월", 12 to "십이월"
    )
    private val englishMonthNames = mapOf(
        1 to "January", 2 to "February", 3 to "March", 4 to "April",
        5 to "May", 6 to "June", 7 to "July", 8 to "August",
        9 to "September", 10 to "October", 11 to "November", 12 to "December"
    )
    private val sinoTens = arrayOf("", "십", "이십", "삼십")
    private val sinoOnes = arrayOf("", "일", "이", "삼", "사", "오", "육", "칠", "팔", "구")

    private fun dayToSino(day: Int): String {
        val d = day.coerceIn(1, 31)
        return "${sinoTens[d / 10]}${sinoOnes[d % 10]} 일"
    }

    private fun buildDynamicDateDrill(index: Int, isDictation: Boolean, random: Random): EarDrillQuestion {
        val trapMonths = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12)
        val trapDays = listOf(1, 2, 3, 4, 6, 10, 12, 13, 14, 16, 21, 24, 26, 30)
        val m = trapMonths.random(random)
        val d = trapDays.random(random)
        val mStr = sinoMonthNames.getValue(m)
        val dStr = dayToSino(d)
        val targetKo = "$mStr $dStr"
        val eng = "${englishMonthNames[m]} $d (${m}월 ${d}일)"
        val nep = "${englishMonthNames[m]} $d तारिख (${m} महिना ${d} दिन)"
        val target = EarPairItem(
            id = "dyn_date_$index",
            korean = targetKo,
            spoken = "[${targetKo.replace("십육", "심뉵")}]",
            roman = "$m/$d",
            english = eng,
            nepali = nep,
            exampleKo = "시험 날짜는 $targetKo 오전 아홉 시예요.",
            exampleEn = "The exam date is ${englishMonthNames[m]} $d at 9:00 AM.",
            exampleNe = "परीक्षाको मिति ${englishMonthNames[m]} $d तारिख बिहान ९ बजे हो।"
        )

        val altPairs = mutableListOf(target)
        val candidatePairs = listOf(
            (if (m == 6) 5 else if (m == 10) 9 else if (m == 3) 4 else 6) to d,
            m to (if (d == 16) 26 else if (d == 13) 30 else if (d == 14) 24 else if (d == 12) 21 else (d % 28) + 1),
            (if (m == 1) 2 else if (m == 7) 8 else 10) to d
        )
        for ((am, ad) in candidatePairs) {
            val amStr = sinoMonthNames.getValue(am)
            val adStr = dayToSino(ad)
            val aKo = "$amStr $adStr"
            if (altPairs.none { it.korean == aKo }) {
                altPairs.add(
                    EarPairItem(
                        id = "dyn_date_alt_${am}_$ad",
                        korean = aKo,
                        spoken = "[$aKo]",
                        roman = "$am/$ad",
                        english = "${englishMonthNames[am]} $ad (${am}월 ${ad}일)",
                        nepali = "${englishMonthNames[am]} $ad तारिख",
                        exampleKo = "$aKo",
                        exampleEn = "",
                        exampleNe = ""
                    )
                )
            }
        }

        val options = altPairs.shuffled(random)
        return EarDrillQuestion(
            id = "dyn_date_q_$index",
            category = EarTrainingCategory.NUMBERS_DATES,
            promptTypeLabel = if (isDictation) "Dictation · Date (날짜 받아쓰기)" else "Fast Date Trap (유월/시월 · 십육 [심뉵])",
            isDictationInput = isDictation,
            listenWordKorean = targetKo,
            listenSentenceKorean = target.exampleKo,
            targetItem = target,
            options = options,
            correctOptionIndex = options.indexOfFirst { it.korean == targetKo }.coerceAtLeast(0),
            tipEnglish = "Watch for 6월 [유월], 10월 [시월], and 16 [심뉵] / 26 [이심뉵] sound shifts.",
            tipNepali = "६ महिना '유월', १० महिना '시월' र १६ '십육 [सिम्न्युक]' उच्चारणमा विशेष ध्यान दिनुहोस्।"
        )
    }

    private fun buildDynamicTimeDrill(index: Int, isDictation: Boolean, random: Random): EarDrillQuestion {
        val prompt = KoreanTimeHelper.randomTime(includeAmPm = true, random = random)
        val ko = KoreanTimeHelper.primaryAnswer(prompt)
        val dig = KoreanTimeHelper.formatDigital(prompt)
        val target = EarPairItem(
            id = "dyn_time_$index",
            korean = ko,
            spoken = "[$ko]",
            roman = dig,
            english = dig,
            nepali = "$dig बजे",
            exampleKo = "$ko 정류장에서 출발하는 버스를 타세요.",
            exampleEn = "Take the bus departing from the stop at $dig.",
            exampleNe = "$dig बजे बस स्टपबाट छुट्ने बस चढ्नुहोस्।"
        )

        val altTimes = listOf(
            prompt.copy(hour = if (prompt.hour == 3) 4 else if (prompt.hour == 2) 1 else ((prompt.hour % 12) + 1)),
            prompt.copy(minute = if (prompt.minute == 30) 15 else if (prompt.minute == 15) 50 else 30),
            prompt.copy(periodKorean = if (prompt.periodKorean == "오전") "오후" else "오전", periodEnglish = if (prompt.periodEnglish == "AM") "PM" else "AM")
        )
        val optionsList = mutableListOf(target)
        altTimes.forEachIndexed { idx, alt ->
            val altKo = KoreanTimeHelper.primaryAnswer(alt)
            val altDig = KoreanTimeHelper.formatDigital(alt)
            if (optionsList.none { it.korean == altKo }) {
                optionsList.add(
                    EarPairItem(
                        id = "dyn_time_alt_${index}_$idx",
                        korean = altKo,
                        spoken = "[$altKo]",
                        roman = altDig,
                        english = altDig,
                        nepali = "$altDig बजे",
                        exampleKo = altKo,
                        exampleEn = "",
                        exampleNe = ""
                    )
                )
            }
        }
        val shuffled = optionsList.shuffled(random)
        return EarDrillQuestion(
            id = "dyn_time_q_$index",
            category = EarTrainingCategory.NUMBERS_DATES,
            promptTypeLabel = if (isDictation) "Dictation · Time (시간 받아쓰기)" else "Fast Time Trap (오전/오후 · 시/분)",
            isDictationInput = isDictation,
            listenWordKorean = ko,
            listenSentenceKorean = target.exampleKo,
            targetItem = target,
            options = shuffled,
            correctOptionIndex = shuffled.indexOfFirst { it.korean == ko }.coerceAtLeast(0),
            tipEnglish = "Hours use Native Korean (한/두/세/네 시), while minutes use Sino-Korean (십/이십/삼십 분).",
            tipNepali = "घण्टामा नेटिभ नम्बर (한/두/세/네 시) र मिनेटमा सिनो नम्बर (십/이십/삼십 분) प्रयोग हुन्छ।"
        )
    }

    private fun buildDynamicPriceDrill(index: Int, isDictation: Boolean, random: Random): EarDrillQuestion {
        val amounts = listOf(1500, 2500, 3500, 4500, 7500, 12000, 15000, 20000, 25000, 35000, 50000, 120000, 150000)
        val amount = amounts.random(random)
        val ko = KoreanPriceHelper.priceToKorean(amount)
        val formatted = KoreanPriceHelper.formatWon(amount)
        val target = EarPairItem(
            id = "dyn_price_$index",
            korean = ko,
            spoken = "[$ko]",
            roman = formatted,
            english = "$formatted ($ko)",
            nepali = "$formatted ($ko)",
            exampleKo = "전부 합쳐서 $ko 나왔습니다.",
            exampleEn = "Altogether it came to $formatted.",
            exampleNe = "सबै जोडेर जम्मा $formatted भयो।"
        )

        val confusable = when (amount) {
            1500 -> listOf(15000, 2500, 5500)
            2500 -> listOf(25000, 1500, 3500)
            15000 -> listOf(1500, 50000, 150000)
            20000 -> listOf(2000, 200000, 12000)
            120000 -> listOf(12000, 20000, 150000)
            else -> listOf(
                if (amount >= 10000) amount / 10 else amount * 10,
                amount + 10000,
                if (amount > 2000) amount - 1000 else amount + 2000
            )
        }
        val opts = mutableListOf(target)
        confusable.forEachIndexed { idx, a ->
            val aKo = KoreanPriceHelper.priceToKorean(a)
            val aFmt = KoreanPriceHelper.formatWon(a)
            if (opts.none { it.korean == aKo }) {
                opts.add(
                    EarPairItem(
                        id = "dyn_price_alt_${index}_$idx",
                        korean = aKo,
                        spoken = "[$aKo]",
                        roman = aFmt,
                        english = aFmt,
                        nepali = aFmt,
                        exampleKo = aKo,
                        exampleEn = "",
                        exampleNe = ""
                    )
                )
            }
        }
        val shuffled = opts.shuffled(random)
        return EarDrillQuestion(
            id = "dyn_price_q_$index",
            category = EarTrainingCategory.NUMBERS_DATES,
            promptTypeLabel = if (isDictation) "Dictation · Price (가격 받아쓰기)" else "Fast Price Trap (천 원 vs 만 원 vs 십만 원)",
            isDictationInput = isDictation,
            listenWordKorean = ko,
            listenSentenceKorean = target.exampleKo,
            targetItem = target,
            options = shuffled,
            correctOptionIndex = shuffled.indexOfFirst { it.korean == ko }.coerceAtLeast(0),
            tipEnglish = "Listen carefully for 천 (1,000) vs 만 (10,000) vs 십만 (100,000) — one syllable multiplies by 10x.",
            tipNepali = "천 (हजार), 만 (दश हजार), र 십만 (एक लाख) ध्यान दिएर सुन्नुहोस् — एउटा अक्षरले १० गुणा फरक पार्छ।"
        )
    }

    private fun buildDynamicFloorRoomDrill(index: Int, isDictation: Boolean, random: Random): EarDrillQuestion {
        val floorPairs = listOf(
            Triple("일층", "1st floor", "पहिलो तल्ला"),
            Triple("이층", "2nd floor", "दोस्रो तल्ला"),
            Triple("삼층", "3rd floor", "तेस्रो तल्ला"),
            Triple("사층", "4th floor", "चौथो तल्ला")
        )
        val roomPairs = listOf(
            Triple("삼백육호", "Room 306", "कोठा ३०६"),
            Triple("삼백십육호", "Room 316", "कोठा ३१६"),
            Triple("이백육호", "Room 206", "कोठा २०६"),
            Triple("사백육호", "Room 406", "कोठा ४०६")
        )
        val family = if (random.nextBoolean()) floorPairs else roomPairs
        val picked = family.random(random)
        val target = EarPairItem(
            id = "dyn_room_$index",
            korean = picked.first,
            spoken = "[${picked.first.replace("십육", "심뉵")}]",
            roman = picked.second,
            english = picked.second,
            nepali = picked.third,
            exampleKo = "안내 데스크는 ${picked.first} 엘리베이터 옆에 있어요.",
            exampleEn = "The information desk is next to the elevator at ${picked.second}.",
            exampleNe = "सूचना डेस्क ${picked.third} को लिफ्ट छेउमा छ।"
        )
        val others = family.filter { it.first != picked.first }
        val opts = (listOf(target) + others.mapIndexed { idx, p ->
            EarPairItem(
                id = "dyn_room_alt_${index}_$idx",
                korean = p.first,
                spoken = "[${p.first}]",
                roman = p.second,
                english = p.second,
                nepali = p.third,
                exampleKo = p.first,
                exampleEn = "",
                exampleNe = ""
            )
        }).shuffled(random)
        return EarDrillQuestion(
            id = "dyn_room_q_$index",
            category = EarTrainingCategory.NUMBERS_DATES,
            promptTypeLabel = if (isDictation) "Dictation · Floor / Room" else "Floor & Room Numbers (층 · 호)",
            isDictationInput = isDictation,
            listenWordKorean = picked.first,
            listenSentenceKorean = target.exampleKo,
            targetItem = target,
            options = opts,
            correctOptionIndex = opts.indexOfFirst { it.korean == picked.first }.coerceAtLeast(0),
            tipEnglish = "Distinguish 일/이 (1/2) and 삼/사 (3/4) clearly before 층 (floor) and 호 (room).",
            tipNepali = "층 (तल्ला) र 호 (कोठा) अघि 일/이 (१/२) र 삼/사 (३/४) प्रष्ट छुट्याएर सुन्नुहोस्।"
        )
    }

    private fun parseJson(context: Context): List<EarPairGroup> {
        return try {
            val raw = context.assets.open(ASSET_PATH).bufferedReader().use { it.readText() }
            val root = JSONObject(raw)
            val arr = root.optJSONArray("groups") ?: return emptyList()
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val itemsArr = obj.optJSONArray("items") ?: continue
                    val items = buildList(itemsArr.length()) {
                        for (j in 0 until itemsArr.length()) {
                            val it = itemsArr.optJSONObject(j) ?: continue
                            val korean = it.optString("korean", "").trim()
                            if (korean.isEmpty()) continue
                            add(
                                EarPairItem(
                                    id = it.optString("id", "${obj.optString("id")}_$j"),
                                    korean = korean,
                                    spoken = it.optString("spoken", "[$korean]").trim(),
                                    roman = it.optString("roman", "").trim(),
                                    english = it.optString("english", "").trim(),
                                    nepali = it.optString("nepali", "").trim(),
                                    exampleKo = it.optString("exampleKo", "").trim(),
                                    exampleEn = it.optString("exampleEn", "").trim(),
                                    exampleNe = it.optString("exampleNe", "").trim()
                                )
                            )
                        }
                    }
                    if (items.isEmpty()) continue
                    add(
                        EarPairGroup(
                            id = obj.optString("id", "ear_$i"),
                            number = obj.optInt("number", i + 1),
                            category = EarTrainingCategory.fromId(obj.optString("category", "")),
                            contrastLabel = obj.optString("contrastLabel", "").trim(),
                            title = obj.optString("title", "").trim(),
                            tipEnglish = obj.optString("tipEnglish", "").trim(),
                            tipNepali = obj.optString("tipNepali", "").trim(),
                            items = items
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
