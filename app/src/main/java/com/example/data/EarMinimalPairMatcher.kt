package com.example.data

import kotlin.random.Random

/**
 * Computes strictly similar-sounding Hangul minimal-pair options for Ear-Training drills.
 * Prevents unrelated random words from ever appearing as distractors.
 */
internal object EarMinimalPairMatcher {

    // Hangul Unicode tables
    // cho index: 0ㄱ 1ㄲ 2ㄴ 3ㄷ 4ㄸ 5ㄹ 6ㅁ 7ㅂ 8ㅃ 9ㅅ 10ㅆ 11ㅇ 12ㅈ 13ㅉ 14ㅊ 15ㅋ 16ㅌ 17ㅍ 18ㅎ
    private val choFamilies: List<IntArray> = listOf(
        intArrayOf(0, 15, 1),    // ㄱ, ㅋ, ㄲ
        intArrayOf(3, 16, 4),    // ㄷ, ㅌ, ㄸ
        intArrayOf(7, 17, 8),    // ㅂ, ㅍ, ㅃ
        intArrayOf(9, 10),       // ㅅ, ㅆ
        intArrayOf(12, 14, 13),  // ㅈ, ㅊ, ㅉ
        intArrayOf(2, 6, 5),     // ㄴ, ㅁ, ㄹ
        intArrayOf(11, 18)       // ㅇ, ㅎ
    )

    // jung index: 0ㅏ 1ㅐ 2ㅑ 3ㅒ 4ㅓ 5ㅔ 6ㅕ 7ㅖ 8ㅗ 9ㅘ 10ㅙ 11ㅚ 12ㅛ 13ㅜ 14ㅝ 15ㅞ 16ㅟ 17ㅠ 18ㅡ 19ㅢ 20ㅣ
    private val jungFamilies: List<IntArray> = listOf(
        intArrayOf(1, 5),        // ㅐ, ㅔ
        intArrayOf(3, 7),        // ㅒ, ㅖ
        intArrayOf(10, 11, 15),  // ㅙ, ㅚ, ㅞ
        intArrayOf(4, 8),        // ㅓ, ㅗ
        intArrayOf(6, 12),       // ㅕ, ㅛ
        intArrayOf(13, 18),      // ㅜ, ㅡ
        intArrayOf(0, 4),        // ㅏ, ㅓ
        intArrayOf(9, 14),       // ㅘ, ㅝ
        intArrayOf(16, 20),      // ㅟ, ㅣ
        intArrayOf(18, 20)       // ㅡ, ㅣ
    )

    // jong index: 0none 1ㄱ 2ㄲ 3ㄳ 4ㄴ 5ㄵ 6ㄶ 7ㄷ 8ㄹ 9ㄺ 10ㄻ 11ㄼ 12ㄽ 13ㄾ 14ㄿ 15ㅀ 16ㅁ 17ㅂ 18ㅄ 19ㅅ 20ㅆ 21ㅇ 22ㅈ 23ㅊ 24ㅋ 25ㅌ 26ㅍ 27ㅎ
    private val jongFamilies: List<IntArray> = listOf(
        intArrayOf(4, 16, 21, 8),          // ㄴ, ㅁ, ㅇ, ㄹ
        intArrayOf(1, 2, 24),              // ㄱ, ㄲ, ㅋ
        intArrayOf(7, 19, 20, 22, 23, 25, 27), // ㄷ, ㅅ, ㅆ, ㅈ, ㅊ, ㅌ, ㅎ
        intArrayOf(17, 26),                // ㅂ, ㅍ
        intArrayOf(0, 4, 21)               // open vs ㄴ/ㅇ
    )

    data class Jamo(val cho: Int, val jung: Int, val jong: Int) {
        fun toChar(): Char = (0xAC00 + (cho * 21 + jung) * 28 + jong).toChar()
    }

    fun decompose(ch: Char): Jamo? {
        if (ch !in '\uAC00'..'\uD7A3') return null
        val code = ch - '\uAC00'
        return Jamo(
            cho = code / 588,
            jung = (code % 588) / 28,
            jong = code % 28
        )
    }

    private fun compactHangul(raw: String): String =
        raw.filter { it in '\uAC00'..'\uD7A3' }

    private fun inSameFamily(a: Int, b: Int, families: List<IntArray>): Boolean =
        families.any { fam -> a in fam && b in fam }

    /**
     * Lower score = closer sound.
     * - 1..2: ultra-close minimal pair (1 jamo difference inside same confusable sound family)
     * - 3..5: very similar sound (same syllable length, 1-2 jamo diff)
     * - 99+: unrelated (never use as a drill option!)
     */
    fun soundDistance(wordA: String, wordB: String): Int {
        val a = compactHangul(wordA)
        val b = compactHangul(wordB)
        if (a.isEmpty() || b.isEmpty() || a == b) return 99
        if (a.length != b.length) return 99

        var jamoDiffs = 0
        var penalty = 0
        for (i in a.indices) {
            val ja = decompose(a[i]) ?: return 99
            val jb = decompose(b[i]) ?: return 99
            if (ja.cho != jb.cho) {
                jamoDiffs++
                penalty += if (inSameFamily(ja.cho, jb.cho, choFamilies)) 1 else 4
            }
            if (ja.jung != jb.jung) {
                jamoDiffs++
                penalty += if (inSameFamily(ja.jung, jb.jung, jungFamilies)) 1 else 4
            }
            if (ja.jong != jb.jong) {
                jamoDiffs++
                penalty += if (inSameFamily(ja.jong, jb.jong, jongFamilies)) 1 else 4
            }
        }
        return if (jamoDiffs == 0 || jamoDiffs > 2) 99 else penalty
    }

    /**
     * Builds strictly close-sounding options for a real target word.
     * - First pulls ultra-close same-length words from the target's own group.
     * - Then adds exact 1-jamo real-word twins from the entire word bank (same length & confusable sound family).
     * - For SOUND_CHANGE items (or if no close real twin exists), generates spelling-trap twins of the exact same word.
     */
    fun buildCloseOptions(
        target: EarPairItem,
        group: EarPairGroup,
        allRealItems: List<EarPairItem>,
        random: Random
    ): List<EarPairItem> {
        val targetCompact = compactHangul(target.korean)

        // SOUND_CHANGE drills test actual heard pronunciation vs spelling (e.g. 국물 vs 궁물 vs 군물 vs 구물)
        if (group.category == EarTrainingCategory.SOUND_CHANGE) {
            val traps = buildSpellingTrapOptions(target, maxCount = 4, random = random)
            if (traps.size >= 2) return traps
        }

        val chosen = mutableListOf<EarPairItem>()
        chosen.add(target)

        // 1. Tight matches from the same group (same syllable length, very close sound)
        val groupTwins = group.items
            .asSequence()
            .filter { compactHangul(it.korean) != targetCompact }
            .map { it to soundDistance(target.korean, it.korean) }
            .filter { (_, dist) -> dist <= 4 }
            .sortedBy { it.second }
            .map { it.first }
            .toList()

        for (item in groupTwins) {
            if (chosen.size >= 4) break
            if (chosen.none { compactHangul(it.korean) == compactHangul(item.korean) }) {
                chosen.add(item)
            }
        }

        // 2. If fewer than 3 options, pull ONLY ultra-close real-word twins (distance <= 2, confusable sound family!)
        if (chosen.size < 3) {
            val globalTwins = allRealItems
                .asSequence()
                .filter { compactHangul(it.korean) != targetCompact }
                .map { it to soundDistance(target.korean, it.korean) }
                .filter { (_, dist) -> dist <= 2 }
                .sortedBy { it.second }
                .map { it.first }
                .shuffled(random)
                .toList()

            for (item in globalTwins) {
                if (chosen.size >= 4) break
                if (chosen.none { compactHangul(it.korean) == compactHangul(item.korean) }) {
                    chosen.add(item)
                }
            }
        }

        // 3. If still < 2 options (no real 1-jamo neighbor existed), generate exact look-alike spelling traps
        if (chosen.size < 2) {
            return buildSpellingTrapOptions(target, maxCount = 4, random = random)
        }

        // Prefer 3 or 4 options, always strictly identical-sounding
        return chosen.take(4).shuffled(random)
    }

    /**
     * Generates look-alike / sound-alike Korean spelling traps for a word (used for sound rules
     * like 국물 [궁물], 같이 [가치], 연락 [열락], or fallback when a word has no real minimal-pair twin).
     */
    fun buildSpellingTrapOptions(
        target: EarPairItem,
        maxCount: Int = 4,
        random: Random = Random.Default
    ): List<EarPairItem> {
        val base = compactHangul(target.korean)
        val candidates = linkedSetOf<String>()

        // Always include the actual spoken pronunciation if written differently (e.g. 궁물, 가치, 열락)
        val spokenClean = compactHangul(target.spoken)
        if (spokenClean.length == base.length && spokenClean != base) {
            candidates.add(spokenClean)
        }

        // Generate 1-jamo swaps within confusable families (starting from last/middle/first syllable)
        val positions = base.indices.toList().shuffled(random)
        for (pos in positions) {
            if (candidates.size >= 10) break
            val j = decompose(base[pos]) ?: continue

            // Swap batchim inside confusable family
            if (j.jong != 0) {
                for (fam in jongFamilies) {
                    if (j.jong in fam) {
                        for (altJong in fam) {
                            if (altJong == j.jong) continue
                            val swapped = base.replaceRange(pos, pos + 1, Jamo(j.cho, j.jung, altJong).toChar().toString())
                            if (swapped != base) candidates.add(swapped)
                        }
                    }
                }
            }

            // Swap initial consonant inside plain/aspirated/tense family
            for (fam in choFamilies) {
                if (j.cho in fam && fam.size <= 3) {
                    for (altCho in fam) {
                        if (altCho == j.cho) continue
                        val swapped = base.replaceRange(pos, pos + 1, Jamo(altCho, j.jung, j.jong).toChar().toString())
                        if (swapped != base) candidates.add(swapped)
                    }
                }
            }

            // Swap vowel inside confusable vowel family
            for (fam in jungFamilies) {
                if (j.jung in fam) {
                    for (altJung in fam) {
                        if (altJung == j.jung) continue
                        val swapped = base.replaceRange(pos, pos + 1, Jamo(j.cho, altJung, j.jong).toChar().toString())
                        if (swapped != base) candidates.add(swapped)
                    }
                }
            }
        }

        // Prioritize the spoken phonetic spelling FIRST (the sneakiest real ear trap!)
        val ordered = mutableListOf<String>()
        if (spokenClean.length == base.length && spokenClean != base) {
            ordered.add(spokenClean)
        }
        val rest = candidates.filter { it != spokenClean }.shuffled(random)
        ordered.addAll(rest)

        val trapItems = ordered.take((maxCount - 1).coerceAtLeast(1)).mapIndexed { idx, fakeKo ->
            EarPairItem(
                id = "${target.id}_trap_$idx",
                korean = fakeKo,
                spoken = "[$fakeKo]",
                roman = "",
                english = if (fakeKo == spokenClean) "Sounds like this, not spelled this way" else "Look-alike spelling",
                nepali = if (fakeKo == spokenClean) "यस्तै सुनिन्छ, तर लेखाइ फरक छ" else "उस्तै देखिने हिज्जे",
                exampleKo = "",
                exampleEn = "",
                exampleNe = ""
            )
        }

        return (listOf(target) + trapItems).shuffled(random)
    }

    /**
     * Quick check to prioritize groups whose items genuinely form tight minimal pairs.
     */
    fun hasTightRealPairs(group: EarPairGroup): Boolean {
        if (group.category == EarTrainingCategory.SOUND_CHANGE ||
            group.category == EarTrainingCategory.NUMBERS_DATES
        ) return true
        val items = group.items
        for (i in items.indices) {
            for (j in i + 1 until items.size) {
                if (soundDistance(items[i].korean, items[j].korean) <= 4) {
                    return true
                }
            }
        }
        return false
    }
}
