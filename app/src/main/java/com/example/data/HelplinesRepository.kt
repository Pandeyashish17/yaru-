package com.example.data

object HelplinesRepository {

    private val allEntriesCache: List<KoreanHelplineEntry> by lazy { koreanHelplinesData }

    fun getAllEntries(): List<KoreanHelplineEntry> = allEntriesCache

    fun getByCategory(category: HelplineCategory): List<KoreanHelplineEntry> {
        if (category == HelplineCategory.ALL) return allEntriesCache
        return allEntriesCache.filter { it.category == category }
    }

    fun countByCategory(category: HelplineCategory): Int {
        if (category == HelplineCategory.ALL) return allEntriesCache.size
        return allEntriesCache.count { it.category == category }
    }

    fun findById(id: String): KoreanHelplineEntry? =
        allEntriesCache.firstOrNull { it.id.equals(id, ignoreCase = true) }

    fun searchEntries(
        rawQuery: String,
        category: HelplineCategory = HelplineCategory.ALL
    ): List<KoreanHelplineEntry> {
        val base = getByCategory(category)
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return base
        val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
        return base.filter { entry ->
            val haystack = buildString {
                append(entry.id).append(' ')
                append(entry.number).append(' ')
                append(entry.titleKo).append(' ')
                append(entry.titleEn).append(' ')
                append(entry.titleNe).append(' ')
                append(entry.descKo).append(' ')
                append(entry.descEn).append(' ')
                append(entry.descNe).append(' ')
                append(entry.languages).append(' ')
                append(entry.category.label).append(' ')
                entry.scripts.forEach { s ->
                    append(s.situationKo).append(' ')
                    append(s.situationEn).append(' ')
                    append(s.situationNe).append(' ')
                    append(s.scriptKo).append(' ')
                    append(s.scriptEn).append(' ')
                    append(s.scriptNe).append(' ')
                }
            }.lowercase()
            tokens.all { token -> haystack.contains(token) }
        }
    }

    fun findMatchingScript(entry: KoreanHelplineEntry, rawQuery: String): HelplineScript? {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return entry.scripts.firstOrNull()
        return entry.scripts.firstOrNull { s ->
            s.situationKo.lowercase().contains(q) ||
                s.situationEn.lowercase().contains(q) ||
                s.situationNe.lowercase().contains(q) ||
                s.scriptKo.lowercase().contains(q) ||
                s.scriptEn.lowercase().contains(q) ||
                s.scriptNe.lowercase().contains(q)
        } ?: entry.scripts.firstOrNull()
    }
}
