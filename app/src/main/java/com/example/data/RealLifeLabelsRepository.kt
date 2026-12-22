package com.example.data

object RealLifeLabelsRepository {

    private val allDocumentsCache: List<RealLifeDocument> by lazy {
        medicineAndPayStubDocuments
    }

    fun getAllDocuments(): List<RealLifeDocument> = allDocumentsCache

    fun getByCategory(category: RealLifeLabelCategory): List<RealLifeDocument> {
        if (category == RealLifeLabelCategory.ALL) return allDocumentsCache
        return allDocumentsCache.filter { it.category == category }
    }

    fun countByCategory(category: RealLifeLabelCategory): Int {
        if (category == RealLifeLabelCategory.ALL) return allDocumentsCache.size
        return allDocumentsCache.count { it.category == category }
    }

    fun findById(id: String): RealLifeDocument? =
        allDocumentsCache.firstOrNull { it.id.equals(id, ignoreCase = true) }

    fun searchDocuments(
        rawQuery: String,
        category: RealLifeLabelCategory = RealLifeLabelCategory.ALL
    ): List<RealLifeDocument> {
        val base = getByCategory(category)
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return base
        val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
        return base.filter { doc ->
            val haystack = buildString {
                append(doc.id).append(' ')
                append(doc.titleKo).append(' ')
                append(doc.titleEn).append(' ')
                append(doc.titleNe).append(' ')
                append(doc.summaryKo).append(' ')
                append(doc.summaryEn).append(' ')
                append(doc.summaryNe).append(' ')
                append(doc.sampleHeader).append(' ')
                append(doc.category.label).append(' ')
                append(doc.category.koreanLabel).append(' ')
                doc.lines.forEach { line ->
                    append(line.code).append(' ')
                    append(line.korean).append(' ')
                    append(line.sampleValue).append(' ')
                    append(line.english).append(' ')
                    append(line.nepali).append(' ')
                    append(line.noteEn).append(' ')
                    append(line.noteNe).append(' ')
                }
            }.lowercase()
            tokens.all { token -> haystack.contains(token) }
        }
    }

    fun findMatchingLine(doc: RealLifeDocument, rawQuery: String): DocumentLine? {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return doc.lines.firstOrNull()
        return doc.lines.firstOrNull { line ->
            line.code.lowercase().contains(q) ||
                line.korean.lowercase().contains(q) ||
                line.english.lowercase().contains(q) ||
                line.nepali.lowercase().contains(q) ||
                line.sampleValue.lowercase().contains(q)
        } ?: doc.lines.firstOrNull()
    }
}
