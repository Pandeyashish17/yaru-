package com.example.data

object SafetySignsRepository {

    private val allSignsCache: List<SafetySign> by lazy {
        val combined = buildList {
            addAll(prohibitionSignsData)
            addAll(warningSignsData)
            addAll(mandatorySignsData)
            addAll(emergencySignsData)
            addAll(fireSafetySignsData)
            addAll(trafficSignsData)
            addAll(publicSignsData)
            addAll(carePackagingSignsData)
        }
        combined.mapIndexed { idx, sign -> sign.copy(number = idx + 1) }
    }

    fun getAllSigns(): List<SafetySign> = allSignsCache

    fun getByCategory(category: SafetySignCategory): List<SafetySign> {
        if (category == SafetySignCategory.ALL) return allSignsCache
        return allSignsCache.filter { it.category == category }
    }

    fun countByCategory(category: SafetySignCategory): Int {
        if (category == SafetySignCategory.ALL) return allSignsCache.size
        return allSignsCache.count { it.category == category }
    }

    fun findById(id: String): SafetySign? =
        allSignsCache.firstOrNull { it.id.equals(id, ignoreCase = true) }

    fun searchSigns(
        rawQuery: String,
        category: SafetySignCategory = SafetySignCategory.ALL
    ): List<SafetySign> {
        val base = getByCategory(category)
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return base
        val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
        return base.filter { sign ->
            val haystack = buildString {
                append(sign.id).append(' ')
                append(sign.shortKo).append(' ')
                append(sign.shortEn).append(' ')
                append(sign.shortNe).append(' ')
                append(sign.descKo).append(' ')
                append(sign.descEn).append(' ')
                append(sign.descNe).append(' ')
                append(sign.badgeText).append(' ')
                append(sign.category.label).append(' ')
                append(sign.category.koreanLabel).append(' ')
                append(sign.category.nepaliLabel)
            }.lowercase()
            tokens.all { token -> haystack.contains(token) }
        }
    }
}
