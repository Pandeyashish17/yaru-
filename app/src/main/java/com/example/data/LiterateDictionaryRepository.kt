package com.example.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteStatement
import android.os.Process
import android.util.JsonReader
import android.util.JsonToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.atomic.AtomicInteger
import java.util.zip.GZIPInputStream
import kotlin.random.Random

/**
 * Single entry from the bundled offline Korean dictionary (~49,849 entries).
 */
data class LiterateDictEntry(
    val id: Int,
    val word: String,
    val pronunciation: String,
    val definition: String,
    val krdictDefinition: String,
    val pos: String,
    val level: Int?,
    val nikl: String,
    val nrank: Int?,
    val hom: Int?,
    val formsRaw: String,
    val origin: String,
    val originKind: String,
    val grammar: Boolean,
    val grammarPoint: String,
    val glossSource: String,
    val custom: Boolean,
    val see: String,
    val krdictId: String
) {
    val formsList: List<String>
        get() = if (formsRaw.isBlank()) emptyList() else formsRaw.split('\n').filter { it.isNotBlank() }

    val posLabel: String
        get() = when (pos.lowercase()) {
            "n" -> "Noun"
            "n-bound" -> "Bound Noun"
            "n-pr" -> "Proper Noun"
            "v" -> "Verb"
            "v-aux" -> "Aux Verb"
            "adj" -> "Adjective"
            "adj-aux" -> "Aux Adj"
            "adv" -> "Adverb"
            "det" -> "Determiner"
            "prt" -> "Particle"
            "pron" -> "Pronoun"
            "num" -> "Number"
            "int" -> "Interjection"
            "ending" -> "Ending"
            "affix" -> "Affix"
            else -> pos.replaceFirstChar { it.uppercase() }
        }

    val levelLabel: String?
        get() = when {
            nikl.isNotBlank() -> when (nikl.uppercase()) {
                "A" -> "Beginner (A)"
                "B" -> "Intermediate (B)"
                "C" -> "Advanced (C)"
                else -> "NIKL $nikl"
            }
            level != null -> when (level) {
                1 -> "Basic"
                2 -> "Intermediate"
                3 -> "Advanced"
                else -> "Level $level"
            }
            else -> null
        }

    val hasDistinctPronunciation: Boolean
        get() = pronunciation.isNotBlank() && pronunciation != word

    val shortDefinition: String
        get() = definition.ifBlank { krdictDefinition }

    val speakText: String
        get() = word.trim()
}

/**
 * Isolated, read-only SQLite + FTS4 offline Korean dictionary repository.
 *
 * Performance & isolation guarantees:
 * - Lives in its own database file ([DB_NAME]), never touching existing user data/settings/DBs.
 * - Lazily stream-decompresses `literate_korean_dictionary.json.gz` once on [Dispatchers.IO]
 *   with [JsonReader] inside a single transaction (~1-2 MB peak heap).
 * - Atomic build via `.tmp` file + metadata verification so interrupted builds never corrupt cache.
 * - Subsequent launches validate cached `dict_meta` (`version` + `entry_count`) and skip rebuilding.
 * - Queries use B-tree prefix range scans for Korean and FTS4 prefix matching for English,
 *   returning in a few milliseconds without scanning all 49,849 entries.
 */
object LiterateDictionaryRepository {

    const val ASSET_FILE = "literate_korean_dictionary.json.gzbin"
    const val DB_NAME = "yaru_literate_dict_v1.db"
    const val SCHEMA_VERSION = "2"
    private const val META_SCHEMA = "schema_version"
    private const val META_VERSION = "dict_version"
    private const val META_COUNT = "entry_count"
    private const val META_ASSET_FP = "asset_fingerprint"
    const val EXPECTED_ENTRY_COUNT = 49849
    private const val FALLBACK_EXPECTED_COUNT = EXPECTED_ENTRY_COUNT

    sealed class IndexState {
        data object Idle : IndexState()
        data class Building(
            val progressCount: Int = 0,
            val totalExpected: Int = EXPECTED_ENTRY_COUNT,
            val progressPercent: Int = 0,
            val phase: String = "Indexing dictionary entries"
        ) : IndexState()
        data class Ready(val entryCount: Int, val version: String) : IndexState()
        data class Error(val message: String) : IndexState()
    }

    private val _indexState = MutableStateFlow<IndexState>(IndexState.Idle)
    val indexState: StateFlow<IndexState> = _indexState.asStateFlow()

    private val initMutex = Mutex()
    private val dbLock = Any()

    @Volatile
    private var openDb: SQLiteDatabase? = null

    @Volatile
    private var cachedEntryCount: Int = 0

    @Volatile
    private var cachedVersion: String = ""

    /** Exposed for unit tests to verify caching avoids repeated rebuilds. */
    val rebuildCount = AtomicInteger(0)

    /** Returns true if a valid built cache DB is already open in memory. */
    fun isReadyInMemory(): Boolean = openDb?.isOpen == true && cachedEntryCount > 0

    /** Returns true while a build is actively running. */
    fun isBuilding(): Boolean = _indexState.value is IndexState.Building

    /**
     * Checks disk cache without triggering decompression/build. Safe to call on [Dispatchers.IO].
     */
    fun isCachedOnDisk(context: Context): Boolean {
        if (isReadyInMemory()) return true
        val dbFile = context.applicationContext.getDatabasePath(DB_NAME)
        if (!dbFile.exists() || dbFile.length() < 100_000L) return false
        return tryOpenValidated(dbFile)?.let { (db, _, _) ->
            runCatching { db.close() }
            true
        } ?: false
    }

    /**
     * Fast non-building open helper: reuses an already-valid DB on disk immediately without
     * ever starting decompression/indexing or waiting on an in-flight build mutex.
     */
    suspend fun tryOpenCachedIfExists(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (isReadyInMemory()) return@withContext true
        val dbFile = context.applicationContext.getDatabasePath(DB_NAME)
        if (!dbFile.exists() || dbFile.length() < 100_000L) return@withContext false
        val validated = tryOpenValidated(dbFile) ?: return@withContext false
        var shouldCloseDuplicate = false
        synchronized(dbLock) {
            if (isReadyInMemory()) {
                shouldCloseDuplicate = true
            } else {
                openDb = validated.first
                cachedEntryCount = validated.second
                cachedVersion = validated.third
            }
        }
        if (shouldCloseDuplicate) {
            runCatching { validated.first.close() }
        }
        _indexState.value = IndexState.Ready(cachedEntryCount, cachedVersion)
        true
    }

    /**
     * Ensures the offline SQLite/FTS4 dictionary index is built (once) and opened.
     * Safe for concurrent callers; guarantees single-flight atomic builds and cleans up
     * partial `.tmp` files on interruption, cancellation, or error.
     */
    suspend fun ensureReady(
        context: Context,
        onProgress: ((count: Int, total: Int, percent: Int, phase: String) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        if (isReadyInMemory()) {
            val count = cachedEntryCount
            onProgress?.invoke(count, count, 100, "Ready")
            return@withContext true
        }

        val appContext = context.applicationContext
        // Fast check without waiting on a build mutex when a valid DB already sits on disk
        if (tryOpenCachedIfExists(appContext)) {
            val count = cachedEntryCount
            onProgress?.invoke(count, count, 100, "Ready")
            return@withContext true
        }

        initMutex.withLock {
            if (isReadyInMemory()) {
                val count = cachedEntryCount
                onProgress?.invoke(count, count, 100, "Ready")
                return@withLock true
            }

            val dbFile = appContext.getDatabasePath(DB_NAME)
            dbFile.parentFile?.mkdirs()

            // Re-check disk inside lock in case another caller just finished building
            tryOpenValidated(dbFile)?.let { (db, count, version) ->
                synchronized(dbLock) {
                    openDb = db
                    cachedEntryCount = count
                    cachedVersion = version
                }
                _indexState.value = IndexState.Ready(count, version)
                onProgress?.invoke(count, count, 100, "Ready")
                return@withLock true
            }

            // Cold path: build atomically into a temp DB file and rename on success
            val tmpFile = File(dbFile.parentFile, "$DB_NAME.tmp")
            cleanupDbFiles(tmpFile)
            emitBuildProgress(0, EXPECTED_ENTRY_COUNT, 0, "Preparing dictionary", onProgress)

            val prevPriority = runCatching { Process.getThreadPriority(Process.myTid()) }.getOrNull()
            try {
                // Keep background indexing low priority so typing, scrolling, and interactive searches stay responsive
                runCatching { Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND) }

                val (builtCount, builtVersion) = buildDatabaseAtomically(appContext, tmpFile, onProgress)
                currentCoroutineContext().ensureActive()

                if (builtCount <= 0) {
                    cleanupDbFiles(tmpFile)
                    _indexState.value = IndexState.Error("Dictionary asset contained no entries.")
                    return@withLock false
                }

                // Close any old invalid handle before replacing file
                closeInternal()
                cleanupDbFiles(dbFile)
                if (!tmpFile.renameTo(dbFile)) {
                    tmpFile.copyTo(dbFile, overwrite = true)
                    cleanupDbFiles(tmpFile)
                }

                val validated = tryOpenValidated(dbFile)
                    ?: run {
                        cleanupDbFiles(dbFile)
                        _indexState.value = IndexState.Error("Failed to validate dictionary index.")
                        return@withLock false
                    }

                synchronized(dbLock) {
                    openDb = validated.first
                    cachedEntryCount = validated.second
                    cachedVersion = validated.third
                }
                rebuildCount.incrementAndGet()
                _indexState.value = IndexState.Ready(validated.second, validated.third)
                onProgress?.invoke(validated.second, validated.second, 100, "Ready")
                true
            } catch (e: CancellationException) {
                cleanupDbFiles(tmpFile)
                if (!isReadyInMemory()) {
                    _indexState.value = IndexState.Idle
                }
                throw e
            } catch (t: Throwable) {
                cleanupDbFiles(tmpFile)
                if (!isReadyInMemory()) {
                    _indexState.value = IndexState.Error(t.message ?: "Failed to prepare dictionary.")
                }
                false
            } finally {
                if (prevPriority != null) {
                    runCatching { Process.setThreadPriority(prevPriority) }
                }
            }
        }
    }

    private fun emitBuildProgress(
        count: Int,
        total: Int,
        percent: Int,
        phase: String,
        onProgress: ((count: Int, total: Int, percent: Int, phase: String) -> Unit)?
    ) {
        val clamped = percent.coerceIn(0, 99)
        _indexState.value = IndexState.Building(
            progressCount = count,
            totalExpected = total,
            progressPercent = clamped,
            phase = phase
        )
        onProgress?.invoke(count, total, clamped, phase)
    }

    /**
     * O(1) random word lookup using contiguous IDs 1..entryCount.
     */
    suspend fun getRandomEntry(
        context: Context,
        excludeId: Int = -1
    ): LiterateDictEntry? = withContext(Dispatchers.IO) {
        if (!ensureReady(context)) return@withContext null
        val db = openDb ?: return@withContext null
        val count = cachedEntryCount
        if (count <= 0) return@withContext null

        var id = Random.nextInt(1, count + 1)
        if (count > 1 && id == excludeId) {
            id = if (id >= count) 1 else id + 1
        }
        queryById(db, id) ?: queryFirstEntry(db)
    }

    /**
     * Fetches a shuffled batch of [limit] distinct random dictionary entries using O(limit) PK lookups.
     */
    suspend fun getRandomEntries(
        context: Context,
        limit: Int = 15,
        excludeIds: Set<Int> = emptySet()
    ): List<LiterateDictEntry> = withContext(Dispatchers.IO) {
        if (limit <= 0) return@withContext emptyList()
        if (!ensureReady(context)) return@withContext emptyList()
        val db = openDb ?: return@withContext emptyList()
        val total = cachedEntryCount
        if (total <= 0) return@withContext emptyList()

        val target = limit.coerceAtMost(total)
        val effectiveExclude = if (total - excludeIds.size >= target) excludeIds else emptySet()
        val pickedIds = LinkedHashSet<Int>(target * 2)
        var attempts = 0
        val maxAttempts = target * 10
        while (pickedIds.size < target && attempts < maxAttempts) {
            attempts++
            val candidate = Random.nextInt(1, total + 1)
            if (candidate !in effectiveExclude) {
                pickedIds.add(candidate)
            }
        }
        if (pickedIds.size < target) {
            val offset = Random.nextInt(1, total + 1)
            for (i in 0 until total) {
                if (pickedIds.size >= target) break
                val id = ((offset + i - 1) % total) + 1
                if (id !in effectiveExclude) pickedIds.add(id)
            }
        }
        if (pickedIds.isEmpty()) return@withContext emptyList()

        val placeholders = pickedIds.joinToString(",") { "?" }
        val args = pickedIds.map { it.toString() }.toTypedArray()
        val byId = HashMap<Int, LiterateDictEntry>(pickedIds.size * 2)
        val sql = "$SELECT_COLUMNS FROM dict_entries WHERE id IN ($placeholders)"
        db.rawQuery(sql, args).use { cursor ->
            while (cursor.moveToNext()) {
                val entry = readCursor(cursor)
                byId[entry.id] = entry
            }
        }
        val result = pickedIds.mapNotNull { byId[it] }.toMutableList()
        if (result.size < target) {
            val need = (target - result.size) + effectiveExclude.size
            val fallbackSql = "$SELECT_COLUMNS FROM dict_entries ORDER BY RANDOM() LIMIT $need"
            val seenIds = result.mapTo(HashSet()) { it.id }
            val skippedExcluded = mutableListOf<LiterateDictEntry>()
            db.rawQuery(fallbackSql, null).use { cursor ->
                while (cursor.moveToNext() && result.size < target) {
                    val entry = readCursor(cursor)
                    if (entry.id in seenIds) continue
                    if (entry.id in effectiveExclude) {
                        skippedExcluded.add(entry)
                    } else {
                        seenIds.add(entry.id)
                        result.add(entry)
                    }
                }
            }
            for (entry in skippedExcluded) {
                if (result.size >= target) break
                if (seenIds.add(entry.id)) result.add(entry)
            }
        }
        result
    }

    suspend fun getEntryById(
        context: Context,
        id: Int
    ): LiterateDictEntry? = withContext(Dispatchers.IO) {
        if (id <= 0) return@withContext null
        if (!ensureReady(context)) return@withContext null
        val db = openDb ?: return@withContext null
        queryById(db, id)
    }

    /**
     * Fast Korean & English dictionary search using B-tree prefix range scans and FTS4.
     * Results are ranked: exact headword -> exact pronunciation/form -> Korean prefix ->
     * high-frequency (lower nrank) -> lower level -> shorter word.
     */
    suspend fun search(
        context: Context,
        rawQuery: String,
        limit: Int = 40
    ): List<LiterateDictEntry> = withContext(Dispatchers.IO) {
        val q = rawQuery.trim()
        if (q.isEmpty() || limit <= 0) return@withContext emptyList()
        if (!isReadyInMemory() && !ensureReady(context)) return@withContext emptyList()
        val db = openDb ?: return@withContext emptyList()
        searchInDb(db, q, limit)
    }

    /**
     * Non-blocking dictionary search for interactive surfaces like Deep Search:
     * returns matches instantly if cached in memory or on disk, without triggering or waiting
     * for a cold background build.
     */
    suspend fun searchIfCachedOrReady(
        context: Context,
        rawQuery: String,
        limit: Int = 25
    ): List<LiterateDictEntry> = withContext(Dispatchers.IO) {
        val q = rawQuery.trim()
        if (q.isEmpty() || limit <= 0) return@withContext emptyList()
        if (!isReadyInMemory()) {
            if (!tryOpenCachedIfExists(context)) return@withContext emptyList()
        }
        val db = openDb ?: return@withContext emptyList()
        if (!db.isOpen) return@withContext emptyList()
        searchInDb(db, q, limit)
    }

    /**
     * Searches only if the dictionary DB is already open in memory (zero wait/build latency).
     */
    fun searchIfReady(rawQuery: String, limit: Int = 25): List<LiterateDictEntry> {
        val db = openDb ?: return emptyList()
        if (!db.isOpen) return emptyList()
        val q = rawQuery.trim()
        if (q.isEmpty() || limit <= 0) return emptyList()
        return searchInDb(db, q, limit)
    }

    private fun searchInDb(
        db: SQLiteDatabase,
        query: String,
        limit: Int
    ): List<LiterateDictEntry> {
        val results = LinkedHashMap<Int, LiterateDictEntry>(limit * 2)
        val hasHangul = query.any { isHangulChar(it) }
        val isPureChoseong = MultilingualTextNormalizer.isPureChoseong(query)
        val qLower = query.lowercase()

        if (isPureChoseong) {
            val qCho = query.replace(" ", "")
            val upper = MultilingualTextNormalizer.nextPrefixBound(qCho)
            if (upper != null) {
                queryRows(
                    db = db,
                    sql = "$SELECT_COLUMNS FROM dict_entries WHERE choseong >= ? AND choseong < ? ORDER BY nrank IS NULL, nrank ASC, level IS NULL, level ASC, length(word) ASC, id ASC LIMIT ?",
                    args = arrayOf(qCho, upper, limit.toString()),
                    into = results,
                    maxTotal = limit
                )
            }
        } else if (hasHangul) {
            // 1. Exact headword match via idx_dict_word B-tree index
            queryRows(
                db = db,
                sql = "$SELECT_COLUMNS FROM dict_entries WHERE word = ? ORDER BY nrank IS NULL, nrank ASC, level IS NULL, level ASC, id ASC LIMIT ?",
                args = arrayOf(query, limit.toString()),
                into = results
            )

            // 2. Prefix range scan on idx_dict_word B-tree index
            if (results.size < limit) {
                val upper = nextPrefixBound(query)
                val remaining = limit - results.size
                if (upper != null) {
                    queryRows(
                        db = db,
                        sql = "$SELECT_COLUMNS FROM dict_entries WHERE word >= ? AND word < ? ORDER BY nrank IS NULL, nrank ASC, level IS NULL, level ASC, length(word) ASC, id ASC LIMIT ?",
                        args = arrayOf(query, upper, (remaining + results.size).toString()),
                        into = results,
                        maxTotal = limit
                    )
                }
            }

            // 3. FTS4 token/prefix match across word, pron, forms, definition
            if (results.size < limit) {
                val ftsQuery = buildFtsPrefixQuery(query)
                if (ftsQuery != null) {
                    queryFtsRows(db, ftsQuery, limit, results)
                }
            }
        } else {
            // English / Hanja / Romanized query via FTS4 prefix index
            val ftsQuery = buildFtsPrefixQuery(qLower)
            if (ftsQuery != null) {
                queryFtsRows(db, ftsQuery, limit * 2, results)
            }

            // For exact short queries (e.g. "go", "cat", "water"), also check exact/prefix Korean-free word/origin
            if (results.isEmpty() && qLower.length >= 2) {
                val upper = nextPrefixBound(query)
                if (upper != null) {
                    queryRows(
                        db = db,
                        sql = "$SELECT_COLUMNS FROM dict_entries WHERE word >= ? AND word < ? ORDER BY nrank IS NULL, nrank ASC, level IS NULL, level ASC LIMIT ?",
                        args = arrayOf(query, upper, limit.toString()),
                        into = results,
                        maxTotal = limit
                    )
                }
            }
        }

        // Re-rank compact candidate set (at most ~80 rows) cleanly in memory
        val sorted = results.values.sortedWith(
            compareBy<LiterateDictEntry>(
                { matchRankScore(it, query, qLower, hasHangul) },
                { it.nrank ?: Int.MAX_VALUE },
                { it.level ?: Int.MAX_VALUE },
                { it.word.length },
                { it.id }
            )
        )
        return if (sorted.size > limit) sorted.subList(0, limit) else sorted
    }

    private fun matchRankScore(
        entry: LiterateDictEntry,
        rawQuery: String,
        qLower: String,
        hasHangul: Boolean
    ): Int {
        if (hasHangul) {
            return when {
                entry.word == rawQuery -> 0
                entry.pronunciation == rawQuery -> 1
                entry.word.startsWith(rawQuery) -> 2
                entry.formsRaw.contains(rawQuery) -> 3
                entry.pronunciation.startsWith(rawQuery) -> 4
                else -> 5
            }
        }
        val defLower = entry.definition.lowercase()
        val firstGloss = defLower.substringBefore(';').substringBefore(',').trim()
        val strippedGloss = firstGloss.removePrefix("to ").removePrefix("a ").removePrefix("an ").removePrefix("the ").trim()
        return when {
            entry.origin == rawQuery -> 0
            firstGloss == qLower || strippedGloss == qLower -> 1
            defLower.contains(";$qLower") || defLower.contains("; $qLower") || defLower.contains("; to $qLower") -> 2
            strippedGloss.startsWith(qLower) || firstGloss.startsWith(qLower) -> 3
            defLower.contains(Regex("\\b${Regex.escape(qLower)}\\b")) -> 4
            else -> 5
        }
    }

    private fun queryFtsRows(
        db: SQLiteDatabase,
        ftsQuery: String,
        fetchLimit: Int,
        into: LinkedHashMap<Int, LiterateDictEntry>
    ) {
        try {
            db.rawQuery(
                """
                SELECT e.id, e.word, e.pron, e.definition, e.krdict_def, e.pos, e.level, e.nikl, e.nrank,
                       e.hom, e.forms, e.origin, e.origin_kind, e.grammar, e.grammar_point,
                       e.gloss_source, e.custom, e.see, e.krdict_id
                FROM dict_fts f
                JOIN dict_entries e ON e.id = f.docid
                WHERE dict_fts MATCH ?
                ORDER BY e.nrank IS NULL, e.nrank ASC, e.level IS NULL, e.level ASC, length(e.word) ASC
                LIMIT ?
                """.trimIndent(),
                arrayOf(ftsQuery, fetchLimit.toString())
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    val entry = readCursor(cursor)
                    if (!into.containsKey(entry.id)) {
                        into[entry.id] = entry
                    }
                }
            }
        } catch (_: Exception) {
            // Gracefully ignore malformed FTS queries
        }
    }

    private fun queryRows(
        db: SQLiteDatabase,
        sql: String,
        args: Array<String>,
        into: LinkedHashMap<Int, LiterateDictEntry>,
        maxTotal: Int = Int.MAX_VALUE
    ) {
        db.rawQuery(sql, args).use { cursor ->
            while (cursor.moveToNext()) {
                if (into.size >= maxTotal) break
                val entry = readCursor(cursor)
                if (!into.containsKey(entry.id)) {
                    into[entry.id] = entry
                }
            }
        }
    }

    private fun queryById(db: SQLiteDatabase, id: Int): LiterateDictEntry? {
        db.rawQuery(
            "$SELECT_COLUMNS FROM dict_entries WHERE id = ? LIMIT 1",
            arrayOf(id.toString())
        ).use { cursor ->
            return if (cursor.moveToFirst()) readCursor(cursor) else null
        }
    }

    private fun queryFirstEntry(db: SQLiteDatabase): LiterateDictEntry? {
        db.rawQuery(
            "$SELECT_COLUMNS FROM dict_entries ORDER BY id ASC LIMIT 1",
            null
        ).use { cursor ->
            return if (cursor.moveToFirst()) readCursor(cursor) else null
        }
    }

    private fun readCursor(c: android.database.Cursor): LiterateDictEntry = LiterateDictEntry(
        id = c.getInt(0),
        word = c.getString(1).orEmpty(),
        pronunciation = c.getString(2).orEmpty(),
        definition = c.getString(3).orEmpty(),
        krdictDefinition = c.getString(4).orEmpty(),
        pos = c.getString(5).orEmpty(),
        level = if (c.isNull(6)) null else c.getInt(6),
        nikl = c.getString(7).orEmpty(),
        nrank = if (c.isNull(8)) null else c.getInt(8),
        hom = if (c.isNull(9)) null else c.getInt(9),
        formsRaw = c.getString(10).orEmpty(),
        origin = c.getString(11).orEmpty(),
        originKind = c.getString(12).orEmpty(),
        grammar = c.getInt(13) != 0,
        grammarPoint = c.getString(14).orEmpty(),
        glossSource = c.getString(15).orEmpty(),
        custom = c.getInt(16) != 0,
        see = c.getString(17).orEmpty(),
        krdictId = c.getString(18).orEmpty()
    )

    private suspend fun buildDatabaseAtomically(
        context: Context,
        tmpFile: File,
        onProgress: ((count: Int, total: Int, percent: Int, phase: String) -> Unit)? = null
    ): Pair<Int, String> {
        val db = SQLiteDatabase.openOrCreateDatabase(tmpFile, null)
        var inserted = 0
        var dictVersion = ""
        try {
            runCatching { db.rawQuery("PRAGMA journal_mode = OFF", null).use { it.moveToFirst() } }
            runCatching { db.rawQuery("PRAGMA synchronous = OFF", null).use { it.moveToFirst() } }
            runCatching { db.rawQuery("PRAGMA temp_store = MEMORY", null).use { it.moveToFirst() } }
            db.execSQL(
                """
                CREATE TABLE dict_meta (
                    key TEXT PRIMARY KEY,
                    value TEXT NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE dict_entries (
                    id INTEGER PRIMARY KEY,
                    word TEXT NOT NULL,
                    pron TEXT NOT NULL,
                    definition TEXT NOT NULL,
                    krdict_def TEXT NOT NULL,
                    pos TEXT NOT NULL,
                    level INTEGER,
                    nikl TEXT NOT NULL,
                    nrank INTEGER,
                    hom INTEGER,
                    forms TEXT NOT NULL,
                    origin TEXT NOT NULL,
                    origin_kind TEXT NOT NULL,
                    grammar INTEGER NOT NULL,
                    grammar_point TEXT NOT NULL,
                    gloss_source TEXT NOT NULL,
                    custom INTEGER NOT NULL,
                    see TEXT NOT NULL,
                    krdict_id TEXT NOT NULL,
                    choseong TEXT NOT NULL DEFAULT ''
                )
                """.trimIndent()
            )

            val insertStmt: SQLiteStatement = db.compileStatement(
                """
                INSERT INTO dict_entries(
                    id, word, pron, definition, krdict_def, pos, level, nikl, nrank,
                    hom, forms, origin, origin_kind, grammar, grammar_point,
                    gloss_source, custom, see, krdict_id, choseong
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent()
            )

            db.beginTransaction()
            try {
                context.assets.open(ASSET_FILE).use { raw ->
                    GZIPInputStream(BufferedInputStream(raw, 32 * 1024), 32 * 1024).use { gz ->
                        JsonReader(InputStreamReader(gz, Charsets.UTF_8)).use { reader ->
                            reader.beginObject()
                            while (reader.hasNext()) {
                                when (reader.nextName()) {
                                    "meta" -> {
                                        reader.beginObject()
                                        while (reader.hasNext()) {
                                            when (reader.nextName()) {
                                                "version" -> dictVersion = readStringSafe(reader)
                                                else -> reader.skipValue()
                                            }
                                        }
                                        reader.endObject()
                                    }
                                    "words" -> {
                                        reader.beginObject()
                                        while (reader.hasNext()) {
                                            val keyId = reader.nextName().toIntOrNull()
                                            if (keyId == null) {
                                                reader.skipValue()
                                                continue
                                            }
                                            parseAndInsertWord(reader, keyId, insertStmt)
                                            inserted++
                                            if ((inserted and 511) == 0) {
                                                currentCoroutineContext().ensureActive()
                                                val parsePercent = ((inserted.toLong() * 84L) / EXPECTED_ENTRY_COUNT.toLong())
                                                    .toInt()
                                                    .coerceIn(0, 84)
                                                emitBuildProgress(
                                                    count = inserted,
                                                    total = EXPECTED_ENTRY_COUNT,
                                                    percent = parsePercent,
                                                    phase = "Indexing dictionary entries",
                                                    onProgress = onProgress
                                                )
                                            }
                                        }
                                        reader.endObject()
                                    }
                                    else -> reader.skipValue()
                                }
                            }
                            reader.endObject()
                        }
                    }
                }
                insertStmt.close()
                currentCoroutineContext().ensureActive()

                val totalEntries = maxOf(inserted, EXPECTED_ENTRY_COUNT)
                emitBuildProgress(inserted, totalEntries, 86, "Optimizing Korean index", onProgress)

                // Create B-tree indexes for O(log N) Korean prefix, Choseong, & frequency ranking
                db.execSQL("CREATE INDEX idx_dict_word ON dict_entries(word)")
                db.execSQL("CREATE INDEX idx_dict_choseong ON dict_entries(choseong)")
                db.execSQL("CREATE INDEX idx_dict_rank ON dict_entries(nrank, level)")
                currentCoroutineContext().ensureActive()

                emitBuildProgress(inserted, totalEntries, 92, "Building full-text search index", onProgress)

                // Create and populate content-synced FTS4 table for fast English & Korean token/prefix search
                db.execSQL(
                    """
                    CREATE VIRTUAL TABLE dict_fts USING fts4(
                        content='dict_entries',
                        word,
                        pron,
                        definition,
                        krdict_def,
                        forms,
                        origin,
                        tokenize=unicode61
                    )
                    """.trimIndent()
                )
                db.execSQL("INSERT INTO dict_fts(dict_fts) VALUES('rebuild')")
                currentCoroutineContext().ensureActive()

                emitBuildProgress(inserted, inserted, 98, "Finalizing dictionary", onProgress)

                // Store cache metadata
                val metaStmt = db.compileStatement("INSERT OR REPLACE INTO dict_meta(key, value) VALUES(?, ?)")
                metaStmt.bindString(1, META_SCHEMA)
                metaStmt.bindString(2, SCHEMA_VERSION)
                metaStmt.executeInsert()

                metaStmt.clearBindings()
                metaStmt.bindString(1, META_VERSION)
                metaStmt.bindString(2, dictVersion)
                metaStmt.executeInsert()

                metaStmt.clearBindings()
                metaStmt.bindString(1, META_COUNT)
                metaStmt.bindString(2, inserted.toString())
                metaStmt.executeInsert()

                val assetSize = runCatching {
                    context.assets.openFd(ASSET_FILE).use { it.length.toString() }
                }.getOrDefault(dictVersion)
                metaStmt.clearBindings()
                metaStmt.bindString(1, META_ASSET_FP)
                metaStmt.bindString(2, "${SCHEMA_VERSION}_$assetSize")
                metaStmt.executeInsert()
                metaStmt.close()

                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        } finally {
            db.close()
        }
        return inserted to dictVersion
    }

    private fun parseAndInsertWord(
        reader: JsonReader,
        id: Int,
        stmt: SQLiteStatement
    ) {
        var word = ""
        var pron = ""
        var definition = ""
        var krdictDef = ""
        var pos = ""
        var level: Long? = null
        var nikl = ""
        var nrank: Long? = null
        var hom: Long? = null
        val forms = StringBuilder()
        var origin = ""
        var originKind = ""
        var grammar = 0L
        var grammarPoint = ""
        var glossSource = ""
        var custom = 0L
        var see = ""
        var krdictId = ""

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "simplified" -> word = readStringSafe(reader)
                "pinyin" -> pron = readStringSafe(reader)
                "definition" -> definition = readStringSafe(reader)
                "krdictDefinition" -> krdictDef = readStringSafe(reader)
                "pos" -> pos = readStringSafe(reader)
                "level" -> level = readLongOrNull(reader)
                "nikl" -> nikl = readStringSafe(reader)
                "nrank" -> nrank = readLongOrNull(reader)
                "hom" -> hom = readLongOrNull(reader)
                "forms" -> {
                    if (reader.peek() == JsonToken.BEGIN_ARRAY) {
                        reader.beginArray()
                        while (reader.hasNext()) {
                            val f = readStringSafe(reader)
                            if (f.isNotBlank()) {
                                if (forms.isNotEmpty()) forms.append('\n')
                                forms.append(f)
                            }
                        }
                        reader.endArray()
                    } else {
                        reader.skipValue()
                    }
                }
                "origin" -> origin = readStringSafe(reader)
                "originKind" -> originKind = readStringSafe(reader)
                "grammar" -> grammar = if (readBoolSafe(reader)) 1L else 0L
                "grammarPoint" -> grammarPoint = readStringSafe(reader)
                "glossSource" -> glossSource = readStringSafe(reader)
                "custom" -> custom = if (readBoolSafe(reader)) 1L else 0L
                "see" -> see = readStringOrArraySummary(reader)
                "krdict" -> krdictId = readStringSafe(reader)
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        stmt.clearBindings()
        stmt.bindLong(1, id.toLong())
        stmt.bindString(2, word)
        stmt.bindString(3, pron)
        stmt.bindString(4, definition)
        stmt.bindString(5, krdictDef)
        stmt.bindString(6, pos)
        if (level != null) stmt.bindLong(7, level) else stmt.bindNull(7)
        stmt.bindString(8, nikl)
        if (nrank != null) stmt.bindLong(9, nrank) else stmt.bindNull(9)
        if (hom != null) stmt.bindLong(10, hom) else stmt.bindNull(10)
        stmt.bindString(11, forms.toString())
        stmt.bindString(12, origin)
        stmt.bindString(13, originKind)
        stmt.bindLong(14, grammar)
        stmt.bindString(15, grammarPoint)
        stmt.bindString(16, glossSource)
        stmt.bindLong(17, custom)
        stmt.bindString(18, see)
        stmt.bindString(19, krdictId)
        stmt.bindString(20, MultilingualTextNormalizer.extractChoseong(word))
        stmt.executeInsert()
    }

    private fun readStringSafe(reader: JsonReader): String = when (reader.peek()) {
        JsonToken.STRING -> reader.nextString()
        JsonToken.NUMBER -> reader.nextString()
        JsonToken.BOOLEAN -> reader.nextBoolean().toString()
        JsonToken.NULL -> {
            reader.nextNull()
            ""
        }
        else -> {
            reader.skipValue()
            ""
        }
    }

    private fun readLongOrNull(reader: JsonReader): Long? = when (reader.peek()) {
        JsonToken.NUMBER -> reader.nextLong()
        JsonToken.STRING -> reader.nextString().toLongOrNull()
        JsonToken.NULL -> {
            reader.nextNull()
            null
        }
        else -> {
            reader.skipValue()
            null
        }
    }

    private fun readBoolSafe(reader: JsonReader): Boolean = when (reader.peek()) {
        JsonToken.BOOLEAN -> reader.nextBoolean()
        JsonToken.NUMBER -> reader.nextInt() != 0
        JsonToken.STRING -> reader.nextString().equals("true", ignoreCase = true)
        JsonToken.NULL -> {
            reader.nextNull()
            false
        }
        else -> {
            reader.skipValue()
            false
        }
    }

    private fun readStringOrArraySummary(reader: JsonReader): String = when (reader.peek()) {
        JsonToken.STRING, JsonToken.NUMBER -> reader.nextString()
        JsonToken.BEGIN_ARRAY -> {
            val sb = StringBuilder()
            reader.beginArray()
            while (reader.hasNext()) {
                val item = readStringSafe(reader)
                if (item.isNotBlank()) {
                    if (sb.isNotEmpty()) sb.append(", ")
                    sb.append(item)
                }
            }
            reader.endArray()
            sb.toString()
        }
        JsonToken.NULL -> {
            reader.nextNull()
            ""
        }
        else -> {
            reader.skipValue()
            ""
        }
    }

    private fun tryOpenValidated(dbFile: File): Triple<SQLiteDatabase, Int, String>? {
        if (!dbFile.exists() || dbFile.length() < 100_000L) return null
        return try {
            val db = SQLiteDatabase.openDatabase(
                dbFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
            var schema = ""
            var version = ""
            var count = 0
            db.rawQuery("SELECT key, value FROM dict_meta", null).use { cursor ->
                while (cursor.moveToNext()) {
                    when (cursor.getString(0)) {
                        META_SCHEMA -> schema = cursor.getString(1).orEmpty()
                        META_VERSION -> version = cursor.getString(1).orEmpty()
                        META_COUNT -> count = cursor.getString(1)?.toIntOrNull() ?: 0
                    }
                }
            }
            val tablesReadable = if (schema == SCHEMA_VERSION && count >= FALLBACK_EXPECTED_COUNT) {
                val hasEntry = db.rawQuery("SELECT choseong FROM dict_entries LIMIT 1", null).use { it.moveToFirst() }
                val hasFts = db.rawQuery("SELECT 1 FROM dict_fts LIMIT 1", null).use { it.moveToFirst() }
                hasEntry && hasFts
            } else {
                false
            }
            if (tablesReadable) {
                Triple(db, count, version)
            } else {
                db.close()
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun cleanupDbFiles(file: File) {
        runCatching { file.delete() }
        runCatching { File("${file.absolutePath}-journal").delete() }
        runCatching { File("${file.absolutePath}-wal").delete() }
        runCatching { File("${file.absolutePath}-shm").delete() }
    }

    private fun isHangulChar(ch: Char): Boolean {
        val code = ch.code
        return code in 0xAC00..0xD7A3 || code in 0x3131..0x318E || code in 0x1100..0x11FF
    }

    private fun nextPrefixBound(prefix: String): String? {
        if (prefix.isEmpty()) return null
        val last = prefix.last()
        if (last.code >= 0xFFFF) return null
        return prefix.dropLast(1) + (last + 1)
    }

    internal fun buildFtsPrefixQuery(raw: String): String? {
        val tokens = raw
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        if (tokens.isEmpty()) return null
        return tokens.joinToString(" ") { "$it*" }
    }

    fun closeInternal() {
        synchronized(dbLock) {
            runCatching { openDb?.close() }
            openDb = null
            cachedEntryCount = 0
            cachedVersion = ""
        }
    }

    /** Test helper to simulate cold process restart while keeping DB on disk. */
    internal fun resetInMemoryForTest() {
        closeInternal()
        _indexState.value = IndexState.Idle
    }

    private const val SELECT_COLUMNS =
        "SELECT id, word, pron, definition, krdict_def, pos, level, nikl, nrank, hom, forms, origin, origin_kind, grammar, grammar_point, gloss_source, custom, see, krdict_id"
}
