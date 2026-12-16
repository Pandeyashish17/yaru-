package com.example.data

import java.text.NumberFormat
import java.util.Locale
import kotlin.random.Random

object KoreanTimeHelper {

    data class TimePrompt(
        val hour: Int,
        val minute: Int,
        val periodKorean: String? = null,
        val periodEnglish: String? = null
    )

    private val nativeHours = mapOf(
        1 to "한",
        2 to "두",
        3 to "세",
        4 to "네",
        5 to "다섯",
        6 to "여섯",
        7 to "일곱",
        8 to "여덟",
        9 to "아홉",
        10 to "열",
        11 to "열한",
        12 to "열두"
    )

    private val sinoDigits = arrayOf("", "일", "이", "삼", "사", "오", "육", "칠", "팔", "구")

    fun randomTime(includeAmPm: Boolean = false, random: Random = Random.Default): TimePrompt {
        val hour = random.nextInt(1, 13)
        // Mix common 5-minute intervals and exact minutes so both :00/:30 and arbitrary :17/:42 appear
        val minute = if (random.nextBoolean()) {
            listOf(0, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55).random(random)
        } else {
            random.nextInt(0, 60)
        }
        val period = if (includeAmPm) {
            if (random.nextBoolean()) "오전" to "AM" else "오후" to "PM"
        } else {
            null to null
        }
        return TimePrompt(
            hour = hour,
            minute = minute,
            periodKorean = period.first,
            periodEnglish = period.second
        )
    }

    fun formatDigital(prompt: TimePrompt): String {
        val minPadded = prompt.minute.toString().padStart(2, '0')
        val base = "${prompt.hour}:$minPadded"
        return if (prompt.periodEnglish != null) "${prompt.periodEnglish} $base" else base
    }

    fun hourToKorean(hour: Int): String {
        val h = hour.coerceIn(1, 12)
        return "${nativeHours[h]} 시"
    }

    fun minuteToKorean(minute: Int): String {
        if (minute <= 0) return ""
        val m = minute.coerceIn(1, 59)
        val tens = m / 10
        val ones = m % 10
        val tensPart = when (tens) {
            0 -> ""
            1 -> "십"
            else -> "${sinoDigits[tens]}십"
        }
        val onesPart = sinoDigits[ones]
        return "$tensPart$onesPart 분"
    }

    fun expectedAnswers(prompt: TimePrompt): List<String> {
        val prefix = if (prompt.periodKorean != null) "${prompt.periodKorean} " else ""
        val hourPart = hourToKorean(prompt.hour)
        return when (prompt.minute) {
            0 -> listOf("$prefix$hourPart", "$prefix$hourPart 정각")
            30 -> listOf("$prefix$hourPart 반", "$prefix$hourPart 삼십 분")
            else -> listOf("$prefix$hourPart ${minuteToKorean(prompt.minute)}")
        }
    }

    fun primaryAnswer(prompt: TimePrompt): String = expectedAnswers(prompt).first()

    fun matchesTimeAnswer(userInput: String, prompt: TimePrompt): Boolean {
        val normalizedInput = normalizeKoreanAnswer(userInput)
        if (normalizedInput.isEmpty()) return false
        return expectedAnswers(prompt).any { candidate ->
            normalizeKoreanAnswer(candidate) == normalizedInput
        }
    }

    internal fun normalizeKoreanAnswer(input: String): String {
        return input
            .trim()
            .replace(Regex("\\s+"), "")
            .removeSuffix(".")
            .removeSuffix("입니다")
            .removeSuffix("이에요")
            .removeSuffix("예요")
    }
}

object KoreanPriceHelper {

    enum class PriceRange(val label: String) {
        ALL("All"),
        SMALL("Under ₩10,000"),
        MEDIUM("₩10,000 – ₩99,900"),
        LARGE("₩100,000+")
    }

    private val sinoDigits = arrayOf("", "일", "이", "삼", "사", "오", "육", "칠", "팔", "구")

    fun randomPrice(range: PriceRange = PriceRange.ALL, random: Random = Random.Default): Int {
        val targetRange = if (range == PriceRange.ALL) {
            listOf(PriceRange.SMALL, PriceRange.MEDIUM, PriceRange.LARGE).random(random)
        } else {
            range
        }
        return when (targetRange) {
            PriceRange.SMALL -> {
                val hundreds = random.nextInt(1, 100) // 100..9,900
                hundreds * 100
            }
            PriceRange.MEDIUM -> {
                val step = if (random.nextBoolean()) 100 else 500
                if (step == 100) random.nextInt(100, 1000) * 100 else random.nextInt(20, 200) * 500
            }
            PriceRange.LARGE -> {
                if (random.nextInt(3) == 0) {
                    // 1,000,000 .. 2,950,000
                    random.nextInt(100, 300) * 10000
                } else {
                    // 100,000 .. 995,000
                    random.nextInt(20, 200) * 5000
                }
            }
            PriceRange.ALL -> 1500
        }
    }

    fun formatWon(amount: Int): String {
        val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount)
        return "${formatted}원"
    }

    fun priceToKorean(amount: Int): String {
        if (amount == 0) return "영 원"
        if (amount < 0) return ""

        val eok = amount / 100_000_000
        val man = (amount % 100_000_000) / 10_000
        val rest = amount % 10_000

        val parts = mutableListOf<String>()
        if (eok > 0) {
            parts.add("${fourDigitToKorean(eok)}억")
        }
        if (man > 0) {
            val manStr = if (man == 1) "" else fourDigitToKorean(man)
            parts.add("${manStr}만")
        }
        if (rest > 0) {
            parts.add(fourDigitToKorean(rest))
        }
        return "${parts.joinToString(" ")} 원"
    }

    private fun fourDigitToKorean(value: Int): String {
        val v = value.coerceIn(0, 9999)
        if (v == 0) return ""
        val thousands = v / 1000
        val hundreds = (v % 1000) / 100
        val tens = (v % 100) / 10
        val ones = v % 10

        val sb = StringBuilder()
        if (thousands > 0) {
            if (thousands != 1) sb.append(sinoDigits[thousands])
            sb.append("천")
        }
        if (hundreds > 0) {
            if (hundreds != 1) sb.append(sinoDigits[hundreds])
            sb.append("백")
        }
        if (tens > 0) {
            if (tens != 1) sb.append(sinoDigits[tens])
            sb.append("십")
        }
        if (ones > 0) {
            sb.append(sinoDigits[ones])
        }
        return sb.toString()
    }

    fun matchesPriceAnswer(userInput: String, amount: Int): Boolean {
        val normalizedInput = KoreanTimeHelper.normalizeKoreanAnswer(userInput)
        if (normalizedInput.isEmpty()) return false
        val expectedWithWon = KoreanTimeHelper.normalizeKoreanAnswer(priceToKorean(amount))
        val expectedWithoutWon = expectedWithWon.removeSuffix("원")
        return normalizedInput == expectedWithWon || normalizedInput == expectedWithoutWon
    }
}
