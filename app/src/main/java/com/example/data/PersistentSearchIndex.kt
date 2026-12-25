package com.example.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteStatement
import java.util.concurrent.ConcurrentHashMap

/**
 * Compact persistent search document stored inside the dedicated global_search_index.db.
 * Completely separate from korean_grammar_db so user bookmarks/quiz history are never touched.
 *
 * Indexes the heavy textbook & study datasets on disk once across app restarts:
 * - EPS-TOPIK 60-chapter textbook PDFs (epstopik_index.json)
 * - Culture & Information (60 chapters)
 * - Sentence Library (1,122 sentences)
 * Strictly excludes the separate 120-book PDF Library collection.
 */
data class PersistedSearchDoc(
    val source: String,       // "pdf" | "culture" | "sentence"
    val sourceKey: String,    // e.g. "pdf:7:8:2" | "culture:7" | "sentence:s_001"
    val title: String,
    val subtitle: String,
    val body: String,
    val choseong: String,
    val importance: Int,      // 1..100 baseline importance weight
    val extraIntA: Int = 0,   // chapterNumber for pdf/culture
    val extraIntB: Int = 0,   // pdfPageNumber for pdf
    val extraIntC: Int = 0,   // paragraphIndex for pdf
    val extraText: String = "" // english/level/book meta
)

object PersistentSearchIndex {

    private const val DB_NAME = "global_search_index.db"
    private const val DB_VERSION = 1
    private const val INDEX_SCHEMA_STAMP = "v1_pdf_culture_sentence_60ch"

    const val SRC_PDF = "pdf"
    const val SRC_CULTURE = "culture"
    const val SRC_SENTENCE = "sentence"

    private val lock = Any()

    @Volatile
    private var helper: SearchDbHelper? = null

    @Volatile
    private var helperDbPath: String? = null

    @Volatile
    private var indexReady: Boolean = false

    @Volatile
    private var readyDbPath: String? = null

    // Fast in-memory LRU-like query cache per source for repeated queries
    private val memoryCache = ConcurrentHashMap<String, List<PersistedSearchDoc>>()

    private class SearchDbHelper(context: Context) :
        SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS meta (
                    k TEXT PRIMARY KEY,
                    v TEXT NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS search_docs (
                    doc_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    source TEXT NOT NULL,
                    source_key TEXT NOT NULL,
                    title TEXT NOT NULL,
                    subtitle TEXT NOT NULL,
                    body TEXT NOT NULL,
                    title_lower TEXT NOT NULL,
                    subtitle_lower TEXT NOT NULL,
                    body_lower TEXT NOT NULL,
                    choseong TEXT NOT NULL,
                    importance INTEGER NOT NULL DEFAULT 50,
                    extra_int_a INTEGER NOT NULL DEFAULT 0,
                    extra_int_b INTEGER NOT NULL DEFAULT 0,
                    extra_int_c INTEGER NOT NULL DEFAULT 0,
                    extra_text TEXT NOT NULL DEFAULT ''
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_docs_source ON search_docs(source)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_docs_source_key ON search_docs(source, source_key)")
            db.execSQL(
                """
                CREATE VIRTUAL TABLE IF NOT EXISTS search_fts
                USING fts4(
                    content='search_docs',
                    title,
                    subtitle,
                    body,
                    tokenize=unicode61
                )
                """.trimIndent()
            )
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL("DROP TABLE IF EXISTS search_fts")
            db.execSQL("DROP TABLE IF EXISTS search_docs")
            db.execSQL("DROP TABLE IF EXISTS meta")
            onCreate(db)
        }
    }

    private fun dbPathOf(context: Context): String =
        context.applicationContext.getDatabasePath(DB_NAME).absolutePath

    private fun getHelper(context: Context): SearchDbHelper {
        val path = dbPathOf(context)
        val existing = helper
        if (existing != null && helperDbPath == path) return existing
        return synchronized(lock) {
            val rechecked = helper
            if (rechecked != null && helperDbPath == path) return@synchronized rechecked
            try {
                rechecked?.close()
            } catch (_: Exception) {
            }
            indexReady = false
            readyDbPath = null
            memoryCache.clear()
            helperDbPath = path
            SearchDbHelper(context.applicationContext).also { helper = it }
        }
    }

    private fun computeContentStamp(context: Context): String {
        val assets = context.applicationContext.assets
        fun assetLen(path: String): Long {
            return try {
                assets.openFd(path).use { it.length }
            } catch (_: Exception) {
                try {
                    assets.open(path).use { it.available().toLong() }
                } catch (_: Exception) {
                    -1L
                }
            }
        }
        return "${INDEX_SCHEMA_STAMP}_${assetLen("epstopik_index.json")}_${assetLen("culture_info_index.json")}_${assetLen("sentence_library.json")}"
    }

    /**
     * Checks whether the persistent disk index is already built for the current content fingerprint.
     * Rebuilds only when the schema version or underlying asset content changes.
     * Takes < 1 ms on normal app reopen.
     */
    fun isIndexBuilt(context: Context): Boolean {
        val path = dbPathOf(context)
        if (indexReady && readyDbPath == path) return true
        return synchronized(lock) {
            if (indexReady && readyDbPath == path) return@synchronized true
            try {
                val expectedStamp = computeContentStamp(context)
                val db = getHelper(context).readableDatabase
                db.rawQuery("SELECT v FROM meta WHERE k = 'stamp' LIMIT 1", null).use { c ->
                    if (c.moveToFirst() && c.getString(0) == expectedStamp) {
                        db.rawQuery("SELECT COUNT(*) FROM search_docs", null).use { cc ->
                            if (cc.moveToFirst() && cc.getLong(0) > 0L) {
                                readyDbPath = path
                                indexReady = true
                                return@synchronized true
                            }
                        }
                    }
                }
            } catch (_: Exception) {
            }
            false
        }
    }

    /**
     * Builds the persistent SQLite index ONCE per content version from the heavy offline JSON datasets:
     * EPS-TOPIK 60 PDFs (epstopik_index.json ONLY, never PDF files), Culture & Information (60 chapters),
     * and Sentence Library. Subsequent app launches skip this entirely and read directly from SQLite.
     */
    suspend fun ensureBuilt(context: Context): Boolean {
        if (isIndexBuilt(context)) return true
        val appCtx = context.applicationContext
        val path = dbPathOf(appCtx)
        val stamp = computeContentStamp(appCtx)

        // Load data outside DB lock
        val pdfRecords = BookPdfTextIndexRepository.loadAllParagraphs(appCtx)
        val cultureChapters = CultureInfoRepository.loadAll(appCtx)
        val sentences = SentenceLibraryRepository.loadAll(appCtx)

        return synchronized(lock) {
            if (indexReady && readyDbPath == path) return@synchronized true
            try {
                val db = getHelper(appCtx).writableDatabase
                db.beginTransaction()
                try {
                    db.execSQL("DELETE FROM search_docs")
                    db.execSQL("DELETE FROM meta")

                    val insertSql = """
                        INSERT INTO search_docs (
                            source, source_key, title, subtitle, body,
                            title_lower, subtitle_lower, body_lower, choseong,
                            importance, extra_int_a, extra_int_b, extra_int_c, extra_text
                        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """.trimIndent()
                    val stmt: SQLiteStatement = db.compileStatement(insertSql)

                    // 1. EPS-TOPIK 60 Textbook PDF paragraphs
                    val chMap = BookMeaningsDataLoader.chapters.associateBy { it.chapterNumber }
                    for (rec in pdfRecords) {
                        val ch = chMap[rec.chapterNumber]
                        val title = ch?.koreanTitle ?: "Chapter ${rec.chapterNumber}"
                        val subtitle = ch?.let { "${it.nepaliTitle} • ${it.englishTitle}" } ?: ""
                        bindDoc(
                            stmt = stmt,
                            source = SRC_PDF,
                            sourceKey = "pdf:${rec.chapterNumber}:${rec.pdfPageNumber}:${rec.paragraphIndex}",
                            title = title,
                            subtitle = subtitle,
                            body = rec.text,
                            choseong = SearchIntelligence.extractChoseong(rec.text).take(120),
                            importance = 42,
                            extraIntA = rec.chapterNumber,
                            extraIntB = rec.pdfPageNumber,
                            extraIntC = rec.paragraphIndex,
                            extraText = "${rec.printedPageNumber}|${rec.bookNumber}"
                        )
                        stmt.executeInsert()
                    }

                    // 2. Culture & Information (60 chapters)
                    for (ch in cultureChapters) {
                        val wordTerms = buildString(ch.words.size * 18) {
                            append(ch.koreanPassage)
                            if (ch.nepaliTranslation.isNotBlank()) append('\n').append(ch.nepaliTranslation)
                            if (ch.englishTranslation.isNotBlank()) append('\n').append(ch.englishTranslation)
                            for (w in ch.words) {
                                if (w.word.isNotBlank()) append(' ').append(w.word)
                                if (w.nepali.isNotBlank()) append(' ').append(w.nepali)
                                if (w.english.isNotBlank()) append(' ').append(w.english)
                                if (w.grammar.isNotBlank()) append(' ').append(w.grammar)
                            }
                        }
                        val sub = listOf(ch.titleNepali, ch.titleEnglish).filter { it.isNotBlank() }.joinToString(" • ")
                        bindDoc(
                            stmt = stmt,
                            source = SRC_CULTURE,
                            sourceKey = "culture:${ch.chapterNumber}",
                            title = ch.title.ifBlank { "Chapter ${ch.chapterNumber}" },
                            subtitle = sub,
                            body = wordTerms,
                            choseong = SearchIntelligence.extractChoseong("${ch.title} ${ch.koreanPassage}").take(160),
                            importance = 76,
                            extraIntA = ch.chapterNumber,
                            extraIntB = ch.wordCount,
                            extraIntC = 0,
                            extraText = ch.koreanPassage.take(220)
                        )
                        stmt.executeInsert()
                    }

                    // 3. Sentence Library (1,122 sentences)
                    for (s in sentences) {
                        val extraBody = buildString {
                            if (s.grammar.isNotBlank()) append(s.grammar).append(' ')
                            if (s.topic.isNotBlank()) append(s.topic).append(' ')
                            if (s.english.isNotBlank()) append(s.english).append(' ')
                            if (s.level.isNotBlank()) append(s.level)
                        }
                        bindDoc(
                            stmt = stmt,
                            source = SRC_SENTENCE,
                            sourceKey = s.id,
                            title = s.korean,
                            subtitle = s.nepali,
                            body = extraBody,
                            choseong = SearchIntelligence.extractChoseong(s.korean),
                            importance = 82,
                            extraIntA = 0,
                            extraIntB = 0,
                            extraIntC = 0,
                            extraText = "${s.english}|${s.level}|${s.grammar}"
                        )
                        stmt.executeInsert()
                    }

                    stmt.close()

                    // Rebuild FTS4 virtual index in one bulk pass
                    db.execSQL("INSERT INTO search_fts(search_fts) VALUES('rebuild')")
                    db.execSQL(
                        "INSERT OR REPLACE INTO meta(k, v) VALUES('stamp', ?)",
                        arrayOf(stamp)
                    )
                    db.setTransactionSuccessful()
                    memoryCache.clear()
                    readyDbPath = path
                    indexReady = true
                } finally {
                    db.endTransaction()
                }
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    private fun bindDoc(
        stmt: SQLiteStatement,
        source: String,
        sourceKey: String,
        title: String,
        subtitle: String,
        body: String,
        choseong: String,
        importance: Int,
        extraIntA: Int,
        extraIntB: Int,
        extraIntC: Int,
        extraText: String
    ) {
        stmt.clearBindings()
        stmt.bindString(1, source)
        stmt.bindString(2, sourceKey)
        stmt.bindString(3, title)
        stmt.bindString(4, subtitle)
        stmt.bindString(5, body)
        stmt.bindString(6, title.lowercase())
        stmt.bindString(7, subtitle.lowercase())
        stmt.bindString(8, body.lowercase())
        stmt.bindString(9, choseong)
        stmt.bindLong(10, importance.toLong())
        stmt.bindLong(11, extraIntA.toLong())
        stmt.bindLong(12, extraIntB.toLong())
        stmt.bindLong(13, extraIntC.toLong())
        stmt.bindString(14, extraText)
    }

    /**
     * Fast persistent query against SQLite (returns instantly even right after app reopen
     * without re-parsing any JSON assets).
     */
    fun querySource(
        context: Context,
        source: String,
        rawQuery: String,
        limit: Int = 80
    ): List<PersistedSearchDoc> {
        val q = rawQuery.trim()
        if (q.isEmpty()) return emptyList()
        val qLower = q.lowercase()
        val cacheKey = "$source|$qLower|$limit"
        memoryCache[cacheKey]?.let { return it }

        if (!isIndexBuilt(context)) return emptyList()

        val db = try {
            getHelper(context).readableDatabase
        } catch (_: Exception) {
            return emptyList()
        }

        val isChoseong = SearchIntelligence.isPureChoseongQuery(q)
        val qChoseong = if (isChoseong) q.replace(" ", "") else ""

        val out = ArrayList<PersistedSearchDoc>(32)
        try {
            if (isChoseong && qChoseong.isNotEmpty()) {
                val pattern = "%$qChoseong%"
                db.rawQuery(
                    """
                    SELECT source, source_key, title, subtitle, body, choseong, importance,
                           extra_int_a, extra_int_b, extra_int_c, extra_text
                    FROM search_docs
                    WHERE source = ? AND choseong LIKE ?
                    LIMIT ?
                    """.trimIndent(),
                    arrayOf(source, pattern, limit.toString())
                ).use { c ->
                    readCursorRows(c, out)
                }
            } else {
                // Step 1: Try fast FTS4 prefix query for alphanumeric tokens (handles English & space-separated Korean tokens)
                val ftsTokens = buildFtsQuery(qLower)
                if (ftsTokens != null) {
                    db.rawQuery(
                        """
                        SELECT d.source, d.source_key, d.title, d.subtitle, d.body, d.choseong, d.importance,
                               d.extra_int_a, d.extra_int_b, d.extra_int_c, d.extra_text
                        FROM search_fts f
                        JOIN search_docs d ON d.doc_id = f.docid
                        WHERE search_fts MATCH ? AND d.source = ?
                        LIMIT ?
                        """.trimIndent(),
                        arrayOf(ftsTokens, source, limit.toString())
                    ).use { c ->
                        readCursorRows(c, out)
                    }
                }
                // Step 2: Substring fallback on indexed lower columns for mid-word Korean / Devanagari / short partial matches.
                // Pure-ASCII queries >= 3 chars are already prefix-indexed by FTS4 (unicode61), so skipping full-table
                // LIKE on zero-hit ASCII typos (e.g. "aple") avoids scanning megabytes of text on disk.
                val hasNonAscii = qLower.any { it.code > 127 }
                val shouldRunLikeFallback = hasNonAscii || qLower.length <= 2 || ftsTokens == null
                if (out.isEmpty() && shouldRunLikeFallback) {
                    val escaped = qLower.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
                    val likePat = "%$escaped%"
                    db.rawQuery(
                        """
                        SELECT source, source_key, title, subtitle, body, choseong, importance,
                               extra_int_a, extra_int_b, extra_int_c, extra_text
                        FROM search_docs
                        WHERE source = ?
                          AND (title_lower LIKE ? ESCAPE '\' OR subtitle_lower LIKE ? ESCAPE '\' OR body_lower LIKE ? ESCAPE '\')
                        LIMIT ?
                        """.trimIndent(),
                        arrayOf(source, likePat, likePat, likePat, limit.toString())
                    ).use { c ->
                        readCursorRows(c, out)
                    }
                }
            }
        } catch (_: Exception) {
        }

        if (memoryCache.size > 160) memoryCache.clear()
        memoryCache[cacheKey] = out
        return out
    }

    /**
     * Loads lightweight Sentence Library summaries straight from the persistent SQLite DB
     * once built, completely avoiding parsing the 4.3 MB sentence_library.json on reopen.
     */
    fun loadSentenceSummaries(context: Context): List<SentenceLibrarySummary>? {
        if (!isIndexBuilt(context)) return null
        return try {
            val db = getHelper(context).readableDatabase
            val out = ArrayList<SentenceLibrarySummary>(1200)
            db.rawQuery(
                "SELECT source_key, title, subtitle, extra_text FROM search_docs WHERE source = ?",
                arrayOf(SRC_SENTENCE)
            ).use { c ->
                while (c.moveToNext()) {
                    val id = c.getString(0)
                    val ko = c.getString(1)
                    val ne = c.getString(2)
                    val extra = c.getString(3)
                    val p1 = extra.indexOf('|')
                    val p2 = if (p1 >= 0) extra.indexOf('|', p1 + 1) else -1
                    val en = if (p1 >= 0) extra.substring(0, p1) else extra
                    val level = if (p1 >= 0 && p2 > p1) extra.substring(p1 + 1, p2) else ""
                    val grammar = if (p2 >= 0) extra.substring(p2 + 1) else ""
                    out.add(
                        SentenceLibrarySummary(
                            id = id,
                            level = level,
                            korean = ko,
                            english = en,
                            nepali = ne,
                            grammar = grammar
                        )
                    )
                }
            }
            if (out.isEmpty()) null else out
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Simulates app process restart (clears in-memory handle & cache while preserving disk SQLite DB).
     * Used by automated tests/benchmarks to prove cross-launch persistence.
     */
    fun resetMemoryStateKeepDisk() {
        synchronized(lock) {
            try {
                helper?.close()
            } catch (_: Exception) {
            }
            helper = null
            helperDbPath = null
            indexReady = false
            readyDbPath = null
            memoryCache.clear()
        }
    }

    private fun buildFtsQuery(qLower: String): String? {
        val rawTokens = qLower.split(DeepSearchIndex.WHITESPACE_REGEX)
            .map { tok -> tok.filter { it.isLetterOrDigit() || it.code in 0xAC00..0xD7A3 } }
            .filter { it.length >= 2 }
        if (rawTokens.isEmpty()) return null
        return rawTokens.joinToString(" ") { "$it*" }
    }

    private fun readCursorRows(c: android.database.Cursor, out: MutableList<PersistedSearchDoc>) {
        while (c.moveToNext()) {
            out.add(
                PersistedSearchDoc(
                    source = c.getString(0),
                    sourceKey = c.getString(1),
                    title = c.getString(2),
                    subtitle = c.getString(3),
                    body = c.getString(4),
                    choseong = c.getString(5),
                    importance = c.getInt(6),
                    extraIntA = c.getInt(7),
                    extraIntB = c.getInt(8),
                    extraIntC = c.getInt(9),
                    extraText = c.getString(10)
                )
            )
        }
    }
}
