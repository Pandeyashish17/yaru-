package com.example.data

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteStatement
import com.example.BuildConfig
import com.example.model.BookWord
import com.example.model.PhraseItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Compact persistent search document stored inside the dedicated global_search_index.db.
 * Completely separate from korean_grammar_db so user bookmarks/quiz history are never touched.
 *
 * Indexes the heavy textbook & study datasets on disk once across app restarts:
 * - EPS-TOPIK 60-chapter textbook JSON index (`epstopik_index.json` ONLY — never scans PDF files)
 * - Culture & Information (60 chapters from `culture/ch_1.json..ch_60.json`)
 * - Sentence Library (`sentence_library.json`)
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
    val extraIntB: Int = 0,   // pdfPageNumber for pdf / wordCount for culture
    val extraIntC: Int = 0,   // paragraphIndex for pdf
    val extraText: String = "", // printedPage|bookNumber for pdf; english|level|grammar|topic for sentence
    val titleLower: String = title.lowercase(),
    val subtitleLower: String = subtitle.lowercase(),
    val bodyLower: String = body.lowercase()
)

/**
 * Streaming rebuild source hooks (used internally and by unit tests to simulate
 * partial, empty, or failing rebuilds without modifying APK assets).
 */
internal interface SearchRebuildSources {
    fun streamPdfRecords(onRecord: (BookPdfParagraphRecord) -> Unit): Int
    fun streamCultureChapters(onChapter: (CultureInfoChapter) -> Unit): Int
    fun streamSentences(onEntry: (SentenceLibraryEntry) -> Unit): Int
    fun streamPhrases(onPhrase: (filename: String, title: String, phrase: PhraseItem) -> Unit): Int = 0
    fun streamBookWords(onWord: (word: BookWord, chapters: List<BookChapterRef>) -> Unit): Int = 0
}

object PersistentSearchIndex {

    private const val DB_NAME = "global_search_index.db"
    private const val DB_VERSION = 3
    const val INDEX_SCHEMA_VERSION = "INDEX_SCHEMA_VERSION_5"

    const val SRC_PDF = "pdf"
    const val SRC_CULTURE = "culture"
    const val SRC_SENTENCE = "sentence"
    const val SRC_PHRASE = "phrase"
    const val SRC_BOOK_WORD = "book_word"

    private const val META_STAMP_KEY = "stamp"
    private const val META_SCHEMA_KEY = "schema_version"
    private const val META_DOC_COUNT_KEY = "doc_count"
    private const val META_SRC_STAMP_PREFIX = "src_stamp_"
    private const val META_SRC_COUNT_PREFIX = "src_count_"
    private const val MAX_MEMORY_CACHE_ENTRIES = 160

    private val SEARCHABLE_ASSET_DIRS = arrayOf(
        "culture",
        "grammar",
        "phrases",
        "survival",
        "words",
        "book_meanings"
    )

    private val SEARCHABLE_ROOT_FILES = arrayOf(
        "epstopik_index.json",
        "culture_info_index.json",
        "sentence_library.json",
        "listening_conversations.json",
        "conversation_collections.json"
    )

    private val dbLock = Any()
    private val rebuildMutex = Mutex()
    private val warmUpLock = Any()
    private val warmUpScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var warmUpDeferred: Deferred<Boolean>? = null

    @Volatile
    private var warmUpDbPath: String? = null

    // Diagnostics counters used by tests and performance measurements
    internal val warmUpStartCount = AtomicInteger(0)
    internal val rebuildExecutionCount = AtomicInteger(0)

    @Volatile
    private var helper: SearchDbHelper? = null

    @Volatile
    private var helperDbPath: String? = null

    @Volatile
    private var indexReady: Boolean = false

    @Volatile
    private var readyDbPath: String? = null

    @Volatile
    private var cachedFingerprint: String? = null

    @Volatile
    private var cachedFingerprintAssetsHash: Int = 0

    // Bounded in-memory cache per source for repeated queries within the same session
    private val memoryCache = ConcurrentHashMap<String, List<PersistedSearchDoc>>()

    // Cached per-source doc counts loaded from `meta` (avoids COUNT(*) table scans)
    private val sourceCountCache = ConcurrentHashMap<String, Int>()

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
                    extra_text TEXT NOT NULL DEFAULT '',
                    UNIQUE(source, source_key)
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_docs_source ON search_docs(source)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_docs_source_key ON search_docs(source, source_key)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_docs_source_title_lower ON search_docs(source, title_lower)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_docs_source_subtitle_lower ON search_docs(source, subtitle_lower)")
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
        return synchronized(dbLock) {
            val rechecked = helper
            if (rechecked != null && helperDbPath == path) return@synchronized rechecked
            try {
                rechecked?.close()
            } catch (_: Exception) {
            }
            indexReady = false
            readyDbPath = null
            memoryCache.clear()
            sourceCountCache.clear()
            helperDbPath = path
            SearchDbHelper(context.applicationContext).also { helper = it }
        }
    }

    /**
     * Returns a sorted list of all searchable asset paths (excluding the 120-book PDF Library).
     */
    fun listSearchableAssetPaths(context: Context): List<String> {
        val assets = context.applicationContext.assets
        val paths = ArrayList<String>(220)
        for (rootFile in SEARCHABLE_ROOT_FILES) {
            paths.add(rootFile)
        }
        for (dir in SEARCHABLE_ASSET_DIRS) {
            val children = try {
                assets.list(dir)
            } catch (_: Exception) {
                null
            } ?: continue
            for (child in children) {
                // Exclude any PDF binaries if ever placed in assets; keep only JSON/text indexes
                if (child.endsWith(".json", ignoreCase = true) || child.endsWith(".txt", ignoreCase = true)) {
                    paths.add("$dir/$child")
                }
            }
        }
        paths.sort()
        return paths
    }

    /**
     * Fast O(1) expected stamp backed by the build-time SHA-256 fingerprint generated in Gradle.
     * Avoids reading and hashing ~12MB of assets on every cold process start while still
     * invalidating automatically whenever any searchable asset or schema version changes.
     */
    fun getBuildTimeStamp(): String {
        val fp = BuildConfig.SEARCH_ASSETS_FINGERPRINT
        return if (fp.isNotBlank()) "${INDEX_SCHEMA_VERSION}_${fp}" else ""
    }

    /**
     * Computes a deterministic SHA-256 content fingerprint over schema version + relative paths
     * + exact byte contents of every searchable asset. Used for tests/verification or as fallback
     * only if the build-time fingerprint is blank.
     */
    fun computeContentFingerprint(
        context: Context,
        forceRecompute: Boolean = false
    ): String {
        if (!forceRecompute) {
            val buildStamp = getBuildTimeStamp()
            if (buildStamp.isNotEmpty()) return buildStamp
        }
        val appCtx = context.applicationContext
        val ctxHash = System.identityHashCode(appCtx.assets)
        if (!forceRecompute) {
            val cached = cachedFingerprint
            if (cached != null && cachedFingerprintAssetsHash == ctxHash) return cached
        }
        val paths = listSearchableAssetPaths(appCtx)
        val fp = computeSha256FingerprintFromStreams(
            schemaVersion = INDEX_SCHEMA_VERSION,
            paths = paths,
            openStream = { path ->
                try {
                    appCtx.assets.open(path)
                } catch (_: Exception) {
                    null
                }
            }
        )
        if (!forceRecompute) {
            cachedFingerprint = fp
            cachedFingerprintAssetsHash = ctxHash
        }
        return fp
    }

    /**
     * Pure SHA-256 stream fingerprinter exposed for unit testing same-size edits and
     * single-chapter invalidation across all 60 Culture chapters.
     */
    internal fun computeSha256FingerprintFromStreams(
        schemaVersion: String = INDEX_SCHEMA_VERSION,
        paths: List<String>,
        openStream: (String) -> InputStream?
    ): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(schemaVersion.toByteArray(Charsets.UTF_8))
        digest.update(0.toByte())
        val buffer = ByteArray(16 * 1024)
        for (path in paths.sorted()) {
            digest.update(path.toByteArray(Charsets.UTF_8))
            digest.update(0.toByte())
            val stream = openStream(path)
            if (stream == null) {
                digest.update("MISSING".toByteArray(Charsets.UTF_8))
                digest.update(0.toByte())
            } else {
                stream.use { input ->
                    var read = input.read(buffer)
                    while (read >= 0) {
                        if (read > 0) digest.update(buffer, 0, read)
                        read = input.read(buffer)
                    }
                }
                digest.update(0.toByte())
            }
        }
        val hashBytes = digest.digest()
        val hex = StringBuilder(hashBytes.size * 2)
        for (b in hashBytes) {
            val v = b.toInt() and 0xFF
            hex.append(HEX_CHARS[v ushr 4])
            hex.append(HEX_CHARS[v and 0x0F])
        }
        return "${schemaVersion}_${hex}"
    }

    private val HEX_CHARS = charArrayOf(
        '0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
        'a', 'b', 'c', 'd', 'e', 'f'
    )

    /**
     * Checks whether the persistent disk index matches the current build-time SHA-256 stamp
     * and schema version. Reads only lightweight `meta` rows (no full-table COUNT(*) scan).
     */
    fun isIndexBuilt(context: Context): Boolean {
        val path = dbPathOf(context)
        if (indexReady && readyDbPath == path) return true
        return synchronized(dbLock) {
            if (indexReady && readyDbPath == path) return@synchronized true
            try {
                val expectedStamp = getBuildTimeStamp().ifEmpty { computeContentFingerprint(context) }
                val db = getHelper(context).readableDatabase
                var storedStamp: String? = null
                var storedDocCount = 0L
                db.rawQuery(
                    "SELECT k, v FROM meta WHERE k IN (?, ?)",
                    arrayOf(META_STAMP_KEY, META_DOC_COUNT_KEY)
                ).use { c ->
                    while (c.moveToNext()) {
                        when (c.getString(0)) {
                            META_STAMP_KEY -> storedStamp = c.getString(1)
                            META_DOC_COUNT_KEY -> storedDocCount = c.getString(1).toLongOrNull() ?: 0L
                        }
                    }
                }
                if (storedStamp == expectedStamp && storedDocCount > 0L) {
                    db.rawQuery(
                        "SELECT k, v FROM meta WHERE k LIKE ?",
                        arrayOf("$META_SRC_COUNT_PREFIX%")
                    ).use { c ->
                        while (c.moveToNext()) {
                            val src = c.getString(0).removePrefix(META_SRC_COUNT_PREFIX)
                            val cnt = c.getString(1).toIntOrNull() ?: 0
                            sourceCountCache[src] = cnt
                        }
                    }
                    readyDbPath = path
                    indexReady = true
                    return@synchronized true
                }
            } catch (_: Exception) {
            }
            false
        }
    }

    /**
     * O(1) check whether a specific source (e.g. [SRC_PHRASE], [SRC_BOOK_WORD]) is already
     * populated in the validated persistent SQLite index. Never performs a table scan.
     */
    internal fun hasPersistedSource(context: Context, source: String): Boolean {
        if (!isIndexBuilt(context)) return false
        val cached = sourceCountCache[source]
        if (cached != null) return cached > 0
        return try {
            val db = getHelper(context).readableDatabase
            val cnt = db.rawQuery(
                "SELECT v FROM meta WHERE k = ? LIMIT 1",
                arrayOf("$META_SRC_COUNT_PREFIX$source")
            ).use { c ->
                if (c.moveToFirst()) c.getString(0).toIntOrNull() ?: 0 else 0
            }
            sourceCountCache[source] = cnt
            cnt > 0
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Reads cached document count for a persisted source from `meta`.
     */
    internal fun getPersistedSourceCount(context: Context, source: String): Int {
        if (!hasPersistedSource(context, source)) return 0
        return sourceCountCache[source] ?: 0
    }

    /**
     * Reads the currently stored stamp from SQLite (null if unbuilt). Used by tests.
     */
    internal fun getStoredStamp(context: Context): String? {
        return try {
            val db = getHelper(context).readableDatabase
            db.rawQuery("SELECT v FROM meta WHERE k = ? LIMIT 1", arrayOf(META_STAMP_KEY)).use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Counts indexed documents for a source (or all sources when [source] is null).
     */
    internal fun countDocuments(context: Context, source: String? = null): Long {
        return try {
            val db = getHelper(context).readableDatabase
            val cursor = if (source == null) {
                db.rawQuery("SELECT COUNT(*) FROM search_docs", null)
            } else {
                db.rawQuery("SELECT COUNT(*) FROM search_docs WHERE source = ?", arrayOf(source))
            }
            cursor.use { c -> if (c.moveToFirst()) c.getLong(0) else 0L }
        } catch (_: Exception) {
            0L
        }
    }

    /**
     * Starts a non-blocking single-flight background warm-up job on [Dispatchers.IO].
     * Concurrent startup calls and searches share the same [Deferred] so the index is never
     * validated or rebuilt twice in parallel.
     */
    fun startWarmUp(context: Context): Deferred<Boolean> {
        val appCtx = context.applicationContext
        val path = dbPathOf(appCtx)
        val existing = warmUpDeferred
        if (existing != null && warmUpDbPath == path && (existing.isActive || (indexReady && readyDbPath == path))) {
            return existing
        }
        return synchronized(warmUpLock) {
            val rechecked = warmUpDeferred
            if (rechecked != null && warmUpDbPath == path && (rechecked.isActive || (indexReady && readyDbPath == path))) {
                return@synchronized rechecked
            }
            warmUpStartCount.incrementAndGet()
            val deferred = warmUpScope.async {
                if (isIndexBuilt(appCtx)) return@async true
                val stamp = try {
                    getBuildTimeStamp().ifEmpty { computeContentFingerprint(appCtx) }
                } catch (_: Exception) {
                    return@async false
                }
                val sources = object : SearchRebuildSources {
                    override fun streamPdfRecords(onRecord: (BookPdfParagraphRecord) -> Unit): Int =
                        BookPdfTextIndexRepository.forEachParagraph(appCtx, onRecord)

                    override fun streamCultureChapters(onChapter: (CultureInfoChapter) -> Unit): Int =
                        CultureInfoRepository.forEachChapter(appCtx, onChapter)

                    override fun streamSentences(onEntry: (SentenceLibraryEntry) -> Unit): Int =
                        SentenceLibraryRepository.forEachEntry(appCtx, onEntry)

                    override fun streamPhrases(onPhrase: (String, String, PhraseItem) -> Unit): Int {
                        var count = 0
                        for (cat in PhrasesDataLoader.getCategories(appCtx)) {
                            if (cat.isBadWords) continue
                            val items = PhrasesDataLoader.getPhrasesForCategory(appCtx, cat.filename)
                            for (p in items) {
                                onPhrase(cat.filename, cat.title, p)
                                count++
                            }
                        }
                        return count
                    }

                    override fun streamBookWords(onWord: (BookWord, List<BookChapterRef>) -> Unit): Int {
                        val chaptersByNum = BookMeaningsDataLoader.chapters.associateBy { it.chapterNumber }
                        val refsByKey = LinkedHashMap<String, Pair<BookWord, MutableList<BookChapterRef>>>(8192)
                        for (chNum in 1..60) {
                            val title = chaptersByNum[chNum]?.koreanTitle ?: "Chapter $chNum"
                            val ref = BookChapterRef(chNum, title)
                            val words = BookMeaningsDataLoader.loadChapterWords(appCtx, chNum)
                            for (w in words) {
                                val kr = w.korean.trim()
                                val en = w.english.trim()
                                if (kr.isEmpty()) continue
                                val key = "$kr|$en"
                                val existing = refsByKey[key]
                                if (existing == null) {
                                    refsByKey[key] = w to mutableListOf(ref)
                                } else if (existing.second.none { it.chapterNumber == chNum }) {
                                    existing.second.add(ref)
                                }
                            }
                        }
                        for (w in BookMeaningsDataLoader.loadAllUniqueBookWords(appCtx)) {
                            val kr = w.korean.trim()
                            val en = w.english.trim()
                            if (kr.isEmpty()) continue
                            val key = "$kr|$en"
                            if (!refsByKey.containsKey(key)) {
                                refsByKey[key] = w to mutableListOf()
                            }
                        }
                        for ((word, refs) in refsByKey.values) {
                            onWord(word, refs)
                        }
                        return refsByKey.size
                    }
                }
                rebuildInternal(appCtx, stamp, sources, forceRebuild = false)
            }
            warmUpDbPath = path
            warmUpDeferred = deferred
            deferred
        }
    }

    /**
     * Awaits the shared single-flight persistent SQLite index warm-up job.
     * Multiple concurrent callers coalesce onto ONE check/rebuild without duplicating work.
     */
    suspend fun ensureBuilt(context: Context): Boolean {
        if (isIndexBuilt(context)) return true
        return startWarmUp(context).await()
    }

    /**
     * Internal transactional rebuild entry point used by [ensureBuilt] and failure-preservation tests.
     */
    internal suspend fun rebuildFromSources(
        context: Context,
        stamp: String,
        sources: SearchRebuildSources
    ): Boolean = withContext(Dispatchers.IO) {
        rebuildInternal(context.applicationContext, stamp, sources, forceRebuild = true)
    }

    private suspend fun rebuildInternal(
        appCtx: Context,
        stamp: String,
        sources: SearchRebuildSources,
        forceRebuild: Boolean
    ): Boolean = rebuildMutex.withLock {
        val path = dbPathOf(appCtx)
        if (!forceRebuild && isIndexBuilt(appCtx)) return@withLock true

        val db = try {
            getHelper(appCtx).writableDatabase
        } catch (_: Exception) {
            return@withLock false
        }

        val chMap = BookMeaningsDataLoader.chapters.associateBy { it.chapterNumber }

        return@withLock synchronized(dbLock) {
            if (!forceRebuild && indexReady && readyDbPath == path) return@synchronized true
            rebuildExecutionCount.incrementAndGet()
            var txStarted = false
            try {
                db.beginTransaction()
                txStarted = true

                // Read existing per-source stamps so incremental upgrades only rebuild stale sources.
                val existingMeta = HashMap<String, String>(16)
                if (!forceRebuild) {
                    db.rawQuery("SELECT k, v FROM meta", null).use { c ->
                        while (c.moveToNext()) {
                            existingMeta[c.getString(0)] = c.getString(1)
                        }
                    }
                }
                fun needsSourceRebuild(src: String): Boolean {
                    if (forceRebuild) return true
                    val prevStamp = existingMeta["$META_SRC_STAMP_PREFIX$src"]
                    val prevCount = existingMeta["$META_SRC_COUNT_PREFIX$src"]?.toIntOrNull() ?: 0
                    return prevStamp != stamp || prevCount <= 0
                }

                val rebuildPdf = needsSourceRebuild(SRC_PDF)
                val rebuildCulture = needsSourceRebuild(SRC_CULTURE)
                val rebuildSentence = needsSourceRebuild(SRC_SENTENCE)
                val rebuildPhrase = needsSourceRebuild(SRC_PHRASE)
                val rebuildBookWord = needsSourceRebuild(SRC_BOOK_WORD)

                var pdfCount = existingMeta["$META_SRC_COUNT_PREFIX$SRC_PDF"]?.toIntOrNull() ?: 0
                var cultureCount = existingMeta["$META_SRC_COUNT_PREFIX$SRC_CULTURE"]?.toIntOrNull() ?: 0
                var sentenceCount = existingMeta["$META_SRC_COUNT_PREFIX$SRC_SENTENCE"]?.toIntOrNull() ?: 0
                var phraseCount = existingMeta["$META_SRC_COUNT_PREFIX$SRC_PHRASE"]?.toIntOrNull() ?: 0
                var bookWordCount = existingMeta["$META_SRC_COUNT_PREFIX$SRC_BOOK_WORD"]?.toIntOrNull() ?: 0

                if (forceRebuild) {
                    db.execSQL("DELETE FROM search_docs")
                    db.execSQL("DELETE FROM meta")
                }

                val insertSql = """
                    INSERT OR REPLACE INTO search_docs (
                        source, source_key, title, subtitle, body,
                        title_lower, subtitle_lower, body_lower, choseong,
                        importance, extra_int_a, extra_int_b, extra_int_c, extra_text
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent()
                val stmt: SQLiteStatement = db.compileStatement(insertSql)

                var anyUpdated = forceRebuild
                try {
                    if (rebuildPdf) {
                        anyUpdated = true
                        if (!forceRebuild) db.execSQL("DELETE FROM search_docs WHERE source = ?", arrayOf(SRC_PDF))
                        pdfCount = sources.streamPdfRecords { rec ->
                            if (rec.chapterNumber <= 0 || rec.pdfPageNumber <= 0 || rec.text.isBlank()) return@streamPdfRecords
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
                    }

                    if (rebuildCulture) {
                        anyUpdated = true
                        if (!forceRebuild) db.execSQL("DELETE FROM search_docs WHERE source = ?", arrayOf(SRC_CULTURE))
                        cultureCount = sources.streamCultureChapters { ch ->
                            if (ch.chapterNumber <= 0) return@streamCultureChapters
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
                    }

                    if (rebuildSentence) {
                        anyUpdated = true
                        if (!forceRebuild) db.execSQL("DELETE FROM search_docs WHERE source = ?", arrayOf(SRC_SENTENCE))
                        sentenceCount = sources.streamSentences { s ->
                            if (s.id.isBlank() || s.korean.isBlank()) return@streamSentences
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
                                extraText = "${s.english}|${s.level}|${s.grammar}|${s.topic}"
                            )
                            stmt.executeInsert()
                        }
                    }

                    // 4. Stream Phrases (never index parent category title!)
                    if (rebuildPhrase) {
                        if (!forceRebuild) db.execSQL("DELETE FROM search_docs WHERE source = ?", arrayOf(SRC_PHRASE))
                        phraseCount = sources.streamPhrases { filename, title, p ->
                            if (p.korean.isBlank()) return@streamPhrases
                            anyUpdated = true
                            bindDoc(
                                stmt = stmt,
                                source = SRC_PHRASE,
                                sourceKey = "phr:$filename:${p.id}",
                                title = p.korean,
                                subtitle = p.english,
                                body = "",
                                choseong = SearchIntelligence.extractChoseong(p.korean),
                                importance = 74,
                                extraIntA = p.id,
                                extraIntB = 0,
                                extraIntC = 0,
                                extraText = "$filename\t$title\t${p.nepali}"
                            )
                            stmt.executeInsert()
                        }
                    }

                    // 5. Stream Book Vocabulary words (unique across 60 chapters + master list)
                    if (rebuildBookWord) {
                        if (!forceRebuild) db.execSQL("DELETE FROM search_docs WHERE source = ?", arrayOf(SRC_BOOK_WORD))
                        bookWordCount = sources.streamBookWords { w, refs ->
                            if (w.korean.isBlank()) return@streamBookWords
                            anyUpdated = true
                            val sub = listOf(w.english, w.nepali).filter { it.isNotBlank() }.joinToString(" • ")
                            val refsEncoded = refs.joinToString(";;") { "${it.chapterNumber ?: 0}::${it.chapterTitle}" }
                            val firstCh = refs.firstOrNull()?.chapterNumber ?: 0
                            bindDoc(
                                stmt = stmt,
                                source = SRC_BOOK_WORD,
                                sourceKey = "bw:${w.korean.trim()}|${w.english.trim()}",
                                title = w.korean,
                                subtitle = sub,
                                body = "",
                                choseong = SearchIntelligence.extractChoseong(w.korean),
                                importance = 84,
                                extraIntA = firstCh,
                                extraIntB = w.id,
                                extraIntC = refs.size,
                                extraText = "${w.english}\t${w.nepali}\t$refsEncoded"
                            )
                            stmt.executeInsert()
                        }
                    }
                } finally {
                    stmt.close()
                }

                // Refuse to commit an incomplete/empty rebuild of core sources so previous valid index is preserved.
                if (pdfCount <= 0 || cultureCount <= 0 || sentenceCount <= 0) {
                    return@synchronized false
                }

                if (anyUpdated) {
                    db.execSQL("INSERT INTO search_fts(search_fts) VALUES('rebuild')")
                }
                val totalDocCount = (pdfCount + cultureCount + sentenceCount + phraseCount + bookWordCount).toLong()
                db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf(META_SCHEMA_KEY, INDEX_SCHEMA_VERSION))
                db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf(META_STAMP_KEY, stamp))
                db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf(META_DOC_COUNT_KEY, totalDocCount.toString()))
                db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf("$META_SRC_STAMP_PREFIX$SRC_PDF", stamp))
                db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf("$META_SRC_COUNT_PREFIX$SRC_PDF", pdfCount.toString()))
                db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf("$META_SRC_STAMP_PREFIX$SRC_CULTURE", stamp))
                db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf("$META_SRC_COUNT_PREFIX$SRC_CULTURE", cultureCount.toString()))
                db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf("$META_SRC_STAMP_PREFIX$SRC_SENTENCE", stamp))
                db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf("$META_SRC_COUNT_PREFIX$SRC_SENTENCE", sentenceCount.toString()))
                if (phraseCount > 0) {
                    db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf("$META_SRC_STAMP_PREFIX$SRC_PHRASE", stamp))
                    db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf("$META_SRC_COUNT_PREFIX$SRC_PHRASE", phraseCount.toString()))
                }
                if (bookWordCount > 0) {
                    db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf("$META_SRC_STAMP_PREFIX$SRC_BOOK_WORD", stamp))
                    db.execSQL("INSERT OR REPLACE INTO meta(k, v) VALUES(?, ?)", arrayOf("$META_SRC_COUNT_PREFIX$SRC_BOOK_WORD", bookWordCount.toString()))
                }
                db.setTransactionSuccessful()
                memoryCache.clear()
                sourceCountCache.clear()
                sourceCountCache[SRC_PDF] = pdfCount
                sourceCountCache[SRC_CULTURE] = cultureCount
                sourceCountCache[SRC_SENTENCE] = sentenceCount
                sourceCountCache[SRC_PHRASE] = phraseCount
                sourceCountCache[SRC_BOOK_WORD] = bookWordCount
                readyDbPath = path
                indexReady = true
                true
            } catch (_: Exception) {
                false
            } finally {
                if (txStarted) {
                    try {
                        db.endTransaction()
                    } catch (_: Exception) {
                    }
                }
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
     * Dedicated single PDF search path querying ONLY the persistent SQLite index populated
     * from `epstopik_index.json`. Never reads or extracts from PDF files and has no in-memory
     * duplicate PDF cache fallback.
     * Supports Korean, English, Nepali, partial matches, pure choseong, incomplete Hangul Jamo,
     * and fuzzy typo fallback via parameterized SQLite candidate queries.
     */
    internal fun searchTextbookJson(
        context: Context,
        plan: SearchQueryPlan,
        limit: Int = 120
    ): List<PersistedSearchDoc> = searchSourceWithFallback(context, SRC_PDF, plan, limit)

    /**
     * Shared parameterized SQLite search path supporting Korean, English, Nepali, partial matches,
     * pure choseong, incomplete Hangul Jamo, and fuzzy typo fallback across any persisted source.
     */
    internal fun searchSourceWithFallback(
        context: Context,
        source: String,
        plan: SearchQueryPlan,
        limit: Int = 120
    ): List<PersistedSearchDoc> {
        val q = plan.qRaw
        if (q.isEmpty()) return emptyList()
        if (!hasPersistedSource(context, source)) return emptyList()

        // Direct path for standard queries (FTS4 + parameterized LIKE + choseong)
        if (!plan.hasIncompleteJamo) {
            val direct = querySource(context, source, q, limit = limit)
            if (direct.isNotEmpty()) return direct
        }

        val db = try {
            getHelper(context).readableDatabase
        } catch (_: Exception) {
            return emptyList()
        }

        val seenKeys = HashSet<String>(64)
        val out = ArrayList<PersistedSearchDoc>(32)

        try {
            // Incomplete Hangul Jamo (e.g. "동티ㅁ", "동티모ㄹ"): narrow directly in SQLite via choseong column
            if (plan.hasIncompleteJamo) {
                val reqCho = plan.qJamoChoseong
                val cursor = if (reqCho.isNotEmpty()) {
                    db.rawQuery(
                        """
                        SELECT source, source_key, title, subtitle, body, choseong, importance,
                               extra_int_a, extra_int_b, extra_int_c, extra_text,
                               title_lower, subtitle_lower, body_lower
                        FROM search_docs
                        WHERE source = ? AND choseong LIKE ? ESCAPE '\'
                        LIMIT ?
                        """.trimIndent(),
                        arrayOf(source, "%${escapeLike(reqCho)}%", (limit * 2).toString())
                    )
                } else {
                    return emptyList()
                }
                cursor.use { c ->
                    readCursorRowsUnique(c, out, seenKeys)
                }
                return out
            }

            // Fuzzy typo fallback in SQLite using short token prefixes (e.g. "East Timro" -> "%eas%", "%tim%")
            if (plan.allowEditFuzzy && plan.tokens.isNotEmpty()) {
                val prefixPatterns = plan.tokens.mapNotNull { tok ->
                    when {
                        tok.length >= 4 -> tok.substring(0, 3)
                        tok.length == 3 -> tok.substring(0, 2)
                        else -> null
                    }
                }.distinct().take(3)

                if (prefixPatterns.isNotEmpty()) {
                    val whereClause = prefixPatterns.joinToString(" AND ") {
                        "(title_lower LIKE ? ESCAPE '\\' OR subtitle_lower LIKE ? ESCAPE '\\' OR body_lower LIKE ? ESCAPE '\\')"
                    }
                    val args = ArrayList<String>(2 + prefixPatterns.size * 3)
                    args.add(source)
                    for (pat in prefixPatterns) {
                        val likePat = "%${escapeLike(pat)}%"
                        args.add(likePat)
                        args.add(likePat)
                        args.add(likePat)
                    }
                    args.add((limit * 2).toString())
                    db.rawQuery(
                        """
                        SELECT source, source_key, title, subtitle, body, choseong, importance,
                               extra_int_a, extra_int_b, extra_int_c, extra_text,
                               title_lower, subtitle_lower, body_lower
                        FROM search_docs
                        WHERE source = ? AND $whereClause
                        LIMIT ?
                        """.trimIndent(),
                        args.toTypedArray()
                    ).use { c ->
                        readCursorRowsUnique(c, out, seenKeys)
                    }
                }
            }
        } catch (_: Exception) {
        }
        return out
    }

    /**
     * Fast parameterized query against the persistent SQLite index with deduplication
     * by `source_key` and bounded in-memory query cache.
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

        val candidateLimit = (limit * 4).coerceAtLeast(360)
        val out = ArrayList<PersistedSearchDoc>(48)
        val seenKeys = HashSet<String>(48)
        try {
            if (isChoseong && qChoseong.isNotEmpty()) {
                val pattern = "%${escapeLike(qChoseong)}%"
                db.rawQuery(
                    """
                    SELECT source, source_key, title, subtitle, body, choseong, importance,
                           extra_int_a, extra_int_b, extra_int_c, extra_text,
                           title_lower, subtitle_lower, body_lower
                    FROM search_docs
                    WHERE source = ? AND choseong LIKE ? ESCAPE '\'
                    LIMIT ?
                    """.trimIndent(),
                    arrayOf(source, pattern, candidateLimit.toString())
                ).use { c ->
                    readCursorRowsUnique(c, out, seenKeys)
                }
            } else {
                // Step 0: Prioritize exact title / subtitle / sentence-English matches so early SQLite LIMIT
                // never drops exact matches beneath weaker FTS4 partial hits.
                val qNorm = SearchTextMatcher.normalizeGeneral(qLower).ifEmpty { qLower }
                val escapedQ = escapeLike(qLower)
                val escapedNorm = escapeLike(qNorm)
                db.rawQuery(
                    """
                    SELECT source, source_key, title, subtitle, body, choseong, importance,
                           extra_int_a, extra_int_b, extra_int_c, extra_text,
                           title_lower, subtitle_lower, body_lower
                    FROM search_docs
                    WHERE source = ?
                      AND (
                        title_lower = ?
                        OR subtitle_lower = ?
                        OR title_lower = ?
                        OR subtitle_lower = ?
                        OR LOWER(extra_text) LIKE ? ESCAPE '\'
                        OR LOWER(extra_text) LIKE ? ESCAPE '\'
                        OR LOWER(extra_text) LIKE ? ESCAPE '\'
                        OR subtitle_lower LIKE ? ESCAPE '\'
                        OR subtitle_lower LIKE ? ESCAPE '\'
                      )
                    LIMIT 100
                    """.trimIndent(),
                    arrayOf(
                        source,
                        qLower,
                        qLower,
                        qNorm,
                        qNorm,
                        "$escapedQ|%",
                        "$escapedQ\t%",
                        "%\t$escapedQ\t%",
                        "$escapedQ •%",
                        "%• $escapedNorm"
                    )
                ).use { c ->
                    readCursorRowsUnique(c, out, seenKeys)
                }

                // Step 1: Fast FTS4 prefix query with wider candidate pool for relevance ranking in Kotlin
                val ftsTokens = buildFtsQuery(qLower)
                val remaining = (candidateLimit - out.size).coerceAtLeast(120)
                if (ftsTokens != null) {
                    db.rawQuery(
                        """
                        SELECT d.source, d.source_key, d.title, d.subtitle, d.body, d.choseong, d.importance,
                               d.extra_int_a, d.extra_int_b, d.extra_int_c, d.extra_text,
                               d.title_lower, d.subtitle_lower, d.body_lower
                        FROM search_fts f
                        JOIN search_docs d ON d.doc_id = f.docid
                        WHERE search_fts MATCH ? AND d.source = ?
                        LIMIT ?
                        """.trimIndent(),
                        arrayOf(ftsTokens, source, remaining.toString())
                    ).use { c ->
                        readCursorRowsUnique(c, out, seenKeys)
                    }
                }
                // Step 2: Parameterized substring fallback on pre-lowercased columns (also handles punctuation swaps like 은/는 <-> 은 는)
                val hasNonAscii = qLower.any { it.code > 127 }
                val qNormTokens = qNorm.split(DeepSearchIndex.WHITESPACE_REGEX)
                    .filter { it.isNotBlank() }
                    .distinct()
                val hasPunctVariation = qNorm != qLower
                val shouldRunLikeFallback = hasNonAscii || qLower.length <= 2 || ftsTokens == null || hasPunctVariation || out.size < 16
                if (shouldRunLikeFallback && out.size < candidateLimit) {
                    val likePat = "%$escapedQ%"
                    val likeNormPat = "%$escapedNorm%"
                    val likeLimit = (candidateLimit - out.size).coerceAtLeast(60)
                    val whereParts = mutableListOf(
                        "(title_lower LIKE ? ESCAPE '\\' OR subtitle_lower LIKE ? ESCAPE '\\' OR body_lower LIKE ? ESCAPE '\\')"
                    )
                    val args = mutableListOf(source, likePat, likePat, likePat)
                    if (hasPunctVariation && escapedNorm.isNotEmpty()) {
                        whereParts.add("(title_lower LIKE ? ESCAPE '\\' OR subtitle_lower LIKE ? ESCAPE '\\' OR body_lower LIKE ? ESCAPE '\\')")
                        args.add(likeNormPat)
                        args.add(likeNormPat)
                        args.add(likeNormPat)
                    }
                    if (hasPunctVariation && qNormTokens.size in 2..4) {
                        val allTitle = qNormTokens.joinToString(" AND ") { "title_lower LIKE ? ESCAPE '\\'" }
                        val allSub = qNormTokens.joinToString(" AND ") { "subtitle_lower LIKE ? ESCAPE '\\'" }
                        val allBody = qNormTokens.joinToString(" AND ") { "body_lower LIKE ? ESCAPE '\\'" }
                        whereParts.add("(($allTitle) OR ($allSub) OR ($allBody))")
                        repeat(3) {
                            for (tok in qNormTokens) args.add("%${escapeLike(tok)}%")
                        }
                    }
                    args.add(likeLimit.toString())
                    db.rawQuery(
                        """
                        SELECT source, source_key, title, subtitle, body, choseong, importance,
                               extra_int_a, extra_int_b, extra_int_c, extra_text,
                               title_lower, subtitle_lower, body_lower
                        FROM search_docs
                        WHERE source = ?
                          AND (${whereParts.joinToString(" OR ")})
                        LIMIT ?
                        """.trimIndent(),
                        args.toTypedArray()
                    ).use { c ->
                        readCursorRowsUnique(c, out, seenKeys)
                    }
                }
            }
        } catch (_: Exception) {
        }

        if (memoryCache.size >= MAX_MEMORY_CACHE_ENTRIES) memoryCache.clear()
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
                "SELECT source_key, title, subtitle, extra_text FROM search_docs WHERE source = ? ORDER BY doc_id ASC",
                arrayOf(SRC_SENTENCE)
            ).use { c ->
                while (c.moveToNext()) {
                    val id = c.getString(0)
                    val ko = c.getString(1)
                    val ne = c.getString(2)
                    val extra = c.getString(3)
                    val p1 = extra.indexOf('|')
                    val p2 = if (p1 >= 0) extra.indexOf('|', p1 + 1) else -1
                    val p3 = if (p2 >= 0) extra.indexOf('|', p2 + 1) else -1
                    val en = if (p1 >= 0) extra.substring(0, p1) else extra
                    val level = if (p1 >= 0 && p2 > p1) extra.substring(p1 + 1, p2) else ""
                    val grammar = when {
                        p2 >= 0 && p3 > p2 -> extra.substring(p2 + 1, p3)
                        p2 >= 0 -> extra.substring(p2 + 1)
                        else -> ""
                    }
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
     * Simulates app process restart (clears in-memory handle & caches while preserving disk SQLite DB).
     * Used by automated tests/benchmarks to prove cross-launch persistence.
     */
    fun resetMemoryStateKeepDisk() {
        synchronized(warmUpLock) {
            warmUpDeferred?.cancel()
            warmUpDeferred = null
            warmUpDbPath = null
        }
        synchronized(dbLock) {
            try {
                helper?.close()
            } catch (_: Exception) {
            }
            helper = null
            helperDbPath = null
            indexReady = false
            readyDbPath = null
            cachedFingerprint = null
            cachedFingerprintAssetsHash = 0
            memoryCache.clear()
            sourceCountCache.clear()
        }
    }

    private fun escapeLike(raw: String): String =
        raw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")

    private fun buildFtsQuery(qLower: String): String? {
        val norm = SearchTextMatcher.normalizeGeneral(qLower).ifEmpty { qLower }
        val rawTokens = norm.split(DeepSearchIndex.WHITESPACE_REGEX)
            .map { tok ->
                tok.filter { ch ->
                    val code = ch.code
                    ch.isLetterOrDigit() ||
                        code in 0xAC00..0xD7A3 ||
                        code in 0x3131..0x3163 ||
                        (code in 0x0900..0x097F && ch != '।' && ch != '॥')
                }
            }
            .filter { it.length >= 2 }
        if (rawTokens.isEmpty()) return null
        return rawTokens.joinToString(" ") { "$it*" }
    }

    private fun readCursorRowsUnique(
        c: Cursor,
        out: MutableList<PersistedSearchDoc>,
        seenKeys: MutableSet<String>
    ) {
        while (c.moveToNext()) {
            val source = c.getString(0)
            val sourceKey = c.getString(1)
            val dedupeKey = "$source:$sourceKey"
            if (!seenKeys.add(dedupeKey)) continue
            val title = c.getString(2)
            val subtitle = c.getString(3)
            val body = c.getString(4)
            out.add(
                PersistedSearchDoc(
                    source = source,
                    sourceKey = sourceKey,
                    title = title,
                    subtitle = subtitle,
                    body = body,
                    choseong = c.getString(5),
                    importance = c.getInt(6),
                    extraIntA = c.getInt(7),
                    extraIntB = c.getInt(8),
                    extraIntC = c.getInt(9),
                    extraText = c.getString(10),
                    titleLower = if (c.columnCount > 11) c.getString(11) else title.lowercase(),
                    subtitleLower = if (c.columnCount > 12) c.getString(12) else subtitle.lowercase(),
                    bodyLower = if (c.columnCount > 13) c.getString(13) else body.lowercase()
                )
            )
        }
    }
}
