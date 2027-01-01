package com.example.data

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.InputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Explicit lifecycle status for every searchable dataset managed by [AppIndexManager].
 * A dataset is never marked [INDEXED] until its persistent index is completely built and verified.
 */
enum class DatasetIndexStatus {
    NOT_INDEXED,
    INDEXING,
    PARTIALLY_INDEXED,
    INDEXED,
    OUTDATED,
    FAILED,
    CORRUPTED,
    UNAVAILABLE
}

enum class IndexGroup {
    DICTIONARY,
    DEEP_SEARCH
}

/**
 * Authoritative descriptor for a searchable dataset registered in [AppIndexManager].
 */
data class SearchDatasetDescriptor(
    val id: String,
    val displayName: String,
    val group: IndexGroup,
    val schemaVersion: String,
    val requiredForDeepSearch: Boolean,
    val assetPaths: List<String> = emptyList(),
    val assetDirPrefixes: List<String> = emptyList(),
    val usesCompiledCatalog: Boolean = false
)

/**
 * Persisted status snapshot of a single dataset.
 */
data class DatasetIndexRecord(
    val descriptor: SearchDatasetDescriptor,
    val status: DatasetIndexStatus,
    val sourceFingerprint: String = "",
    val docCount: Int = 0,
    val updatedAtMs: Long = 0L,
    val lastError: String? = null
)

/**
 * Unified observable state across both the Korean Dictionary database and the Deep Search database.
 */
data class OverallIndexSnapshot(
    val overallPercent: Int = 0,
    val activeLabel: String = "Checking indexes",
    val completedDatasets: Int = 0,
    val totalDatasets: Int = AppIndexManager.allDescriptors.size,
    val failedDatasetsCount: Int = 0,
    val isDictionaryReady: Boolean = false,
    val isDeepSearchReady: Boolean = false,
    val isIndexing: Boolean = false,
    val lastError: String? = null,
    val datasets: Map<String, DatasetIndexRecord> = emptyMap()
) {
    val isAllReady: Boolean get() = isDictionaryReady && isDeepSearchReady && failedDatasetsCount == 0
}

/**
 * Central app-wide indexing manager coordinating ALL searchable datasets across:
 * 1. The isolated offline Korean Dictionary SQLite DB (`yaru_literate_dict_v1.db`)
 * 2. The persistent Deep Search SQLite DB (`global_search_index.db`) with per-dataset
 *    `dataset_registry`, FTS4 inverted/prefix index, Choseong B-tree index, and character
 *    n-gram inverted index.
 *
 * Guarantees:
 * - Single coordinated registry of every searchable dataset in Yaru.
 * - Independent dictionary usability even while Deep Search datasets are still building.
 * - Per-dataset fingerprinting and incremental rebuilding (unchanged datasets are skipped).
 * - Atomic single-flight coordination with safe interruption recovery and corruption detection.
 */
object AppIndexManager {

    const val SCHEMA_VERSION = "1"
    const val DATASET_DICTIONARY = "dictionary"

    /**
     * Complete registry of every searchable dataset in the application.
     * Audio and image binaries are never indexed — only searchable text, transcripts, and metadata.
     */
    val allDescriptors: List<SearchDatasetDescriptor> = listOf(
        // 1. Isolated Korean Dictionary (49,849 entries)
        SearchDatasetDescriptor(
            id = DATASET_DICTIONARY,
            displayName = "Korean Dictionary",
            group = IndexGroup.DICTIONARY,
            schemaVersion = LiterateDictionaryRepository.SCHEMA_VERSION,
            requiredForDeepSearch = false,
            assetPaths = listOf(LiterateDictionaryRepository.ASSET_FILE)
        ),

        // 2. Core large textbook & library datasets in global_search_index.db
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_PDF,
            displayName = "EPS-TOPIK Textbook",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("epstopik_index.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_CULTURE,
            displayName = "Culture & Information",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("culture_info_index.json"),
            assetDirPrefixes = listOf("culture")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_SENTENCE,
            displayName = "Sentence Library",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("sentence_library.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_PHRASE,
            displayName = "Korean Phrases",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetDirPrefixes = listOf("phrases")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_BOOK_WORD,
            displayName = "Book Vocabulary",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetDirPrefixes = listOf("book_meanings")
        ),

        // 3. All additional JSON & text study datasets (now persistently indexed!)
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_GRAMMAR,
            displayName = "Grammar Patterns",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/noun_grammar.json", "grammar/verb_grammar.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_SURVIVAL,
            displayName = "Survival Korean",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetDirPrefixes = listOf("survival")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_LISTENING,
            displayName = "Listening Transcripts",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("listening_conversations.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_CONVERSATION,
            displayName = "Conversations",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("conversation_collections.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_RELATED_WORDS,
            displayName = "Related Words",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("gwange_related_words.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_PROVERB,
            displayName = "Proverbs & Idioms",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/korean_proverbs.txt", "grammar/korean_idioms.txt")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_EVERYDAY,
            displayName = "Everyday Words",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("words/everyday_words.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_ANTONYM,
            displayName = "Antonyms",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("words/antonyms.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_SYNONYM,
            displayName = "Synonyms",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("words/synonyms.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_HOMONYM,
            displayName = "Homonyms",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("words/homonyms.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_MULTI_MEANING,
            displayName = "Multiple Meanings",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("words/multi_meanings.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_EXT_VERB,
            displayName = "Extended Verbs",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("words/verbs.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_ADVERB,
            displayName = "Adverbs",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/adverbs.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_CONNECTOR,
            displayName = "Connectors",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/connectors.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_TEXTING,
            displayName = "Texting Shorthand",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/texting_shorthand.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_SPEECH_LEVEL,
            displayName = "Speech Levels",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/speech_levels.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_SHORTENED,
            displayName = "Shortened Words",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/shortened_words.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_HANJA,
            displayName = "Hanja Roots",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/hanja_roots.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_SPACING,
            displayName = "Spacing Rules",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/spacing_rules.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_NOUN_MOD,
            displayName = "Noun Modifying",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/noun_modifying.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_DEMONSTRATIVE,
            displayName = "Demonstratives & Questions",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/demonstratives_questions.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_LOANWORD,
            displayName = "Loanwords & Konglish",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/loanwords_konglish.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_DIALOGUE,
            displayName = "Dialogues & Passages",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf("grammar/dialogues_passages.json")
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_GUIDES,
            displayName = "Grammar Guides",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = true,
            assetPaths = listOf(
                "grammar/address_terms_guide.txt",
                "grammar/auxiliary_verbs_guide.txt",
                "grammar/confusing_grammar_guide.txt",
                "grammar/honorifics_guide.txt",
                "grammar/indirect_speech_guide.txt",
                "grammar/mimetic_idioms_guide.txt",
                "grammar/negation_guide.txt",
                "grammar/nuance_endings_guide.txt",
                "grammar/particles_guide.txt",
                "grammar/passive_causative_guide.txt",
                "grammar/questions_guide.txt",
                "grammar/spoken_fillers_guide.txt",
                "grammar/tense_guide.txt"
            )
        ),
        SearchDatasetDescriptor(
            id = PersistentSearchIndex.SRC_BUILTIN_CATALOGS,
            displayName = "Core Reference Catalogs",
            group = IndexGroup.DEEP_SEARCH,
            schemaVersion = PersistentSearchIndex.INDEX_SCHEMA_VERSION,
            requiredForDeepSearch = false,
            usesCompiledCatalog = true
        )
    )

    val descriptorById: Map<String, SearchDatasetDescriptor> =
        allDescriptors.associateBy { it.id }

    private val _state = MutableStateFlow(OverallIndexSnapshot())
    val state: StateFlow<OverallIndexSnapshot> = _state.asStateFlow()

    private val managerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val buildMutex = Mutex()
    private val lock = Any()
    private val recordsMap = ConcurrentHashMap<String, DatasetIndexRecord>()
    private val datasetFingerprintCache = ConcurrentHashMap<String, String>()

    @Volatile
    private var activeJob: Deferred<Boolean>? = null

    @Volatile
    private var activeDbKey: String? = null

    internal val coordinatedRunCount = AtomicInteger(0)

    private fun dbKey(context: Context): String =
        "${context.applicationContext.getDatabasePath("global_search_index.db").absolutePath}|" +
            context.applicationContext.getDatabasePath(LiterateDictionaryRepository.DB_NAME).absolutePath

    /**
     * Checks lightweight metadata across both persistent databases without triggering rebuilds.
     * Used at startup so already-indexed installations skip WorkManager entirely.
     */
    fun isAllReadyFast(context: Context): Boolean {
        val appCtx = context.applicationContext
        val dictReady = LiterateDictionaryRepository.isReadyInMemory() ||
            LiterateDictionaryRepository.isCachedOnDisk(appCtx)
        val deepReady = PersistentSearchIndex.isIndexBuilt(appCtx)
        return dictReady && deepReady
    }

    fun isDeepSearchReadyFast(context: Context): Boolean =
        PersistentSearchIndex.isIndexBuilt(context.applicationContext)

    fun isDictionaryReadyFast(context: Context): Boolean {
        val appCtx = context.applicationContext
        return LiterateDictionaryRepository.isReadyInMemory() ||
            LiterateDictionaryRepository.isCachedOnDisk(appCtx)
    }

    fun getDatasetStatus(context: Context, datasetId: String): DatasetIndexStatus {
        val appCtx = context.applicationContext
        if (datasetId == DATASET_DICTIONARY) {
            return when (LiterateDictionaryRepository.indexState.value) {
                is LiterateDictionaryRepository.IndexState.Ready -> DatasetIndexStatus.INDEXED
                is LiterateDictionaryRepository.IndexState.Building -> DatasetIndexStatus.INDEXING
                is LiterateDictionaryRepository.IndexState.Error -> DatasetIndexStatus.CORRUPTED
                LiterateDictionaryRepository.IndexState.Idle -> {
                    if (LiterateDictionaryRepository.isCachedOnDisk(appCtx)) {
                        DatasetIndexStatus.INDEXED
                    } else {
                        DatasetIndexStatus.NOT_INDEXED
                    }
                }
            }
        }
        return PersistentSearchIndex.getDatasetStatus(appCtx, datasetId)
    }

    fun getDatasetRecord(context: Context, datasetId: String): DatasetIndexRecord? {
        val desc = descriptorById[datasetId] ?: return null
        recordsMap[datasetId]?.let { return it }
        val status = getDatasetStatus(context, datasetId)
        val count = if (datasetId == DATASET_DICTIONARY) {
            (LiterateDictionaryRepository.indexState.value as? LiterateDictionaryRepository.IndexState.Ready)?.entryCount ?: 0
        } else {
            PersistentSearchIndex.getPersistedSourceCount(context, datasetId)
        }
        return DatasetIndexRecord(descriptor = desc, status = status, docCount = count)
    }

    /**
     * Computes a deterministic SHA-256 fingerprint scoped ONLY to a single dataset's assets.
     * Changing one dataset file (e.g., `grammar/speech_levels.json`) invalidates ONLY that dataset,
     * leaving every other dataset untouched.
     */
    fun computeDatasetFingerprint(
        context: Context,
        descriptor: SearchDatasetDescriptor,
        forceRecompute: Boolean = false
    ): String {
        val appCtx = context.applicationContext
        if (!forceRecompute) {
            datasetFingerprintCache[descriptor.id]?.let { return it }
        }
        val fp = if (descriptor.usesCompiledCatalog) {
            "${descriptor.schemaVersion}_compiled_${com.example.BuildConfig.VERSION_CODE}_${descriptor.id}"
        } else {
            val paths = ArrayList<String>(descriptor.assetPaths)
            for (dir in descriptor.assetDirPrefixes) {
                val children = runCatching { appCtx.assets.list(dir) }.getOrNull() ?: continue
                for (child in children) {
                    if (child.endsWith(".json", ignoreCase = true) ||
                        child.endsWith(".txt", ignoreCase = true) ||
                        child.endsWith(".gzbin", ignoreCase = true)
                    ) {
                        paths.add("$dir/$child")
                    }
                }
            }
            paths.sort()
            computeSha256(
                schemaVersion = descriptor.schemaVersion,
                paths = paths,
                openStream = { p -> runCatching { appCtx.assets.open(p) }.getOrNull() }
            )
        }
        if (!forceRecompute) {
            datasetFingerprintCache[descriptor.id] = fp
        }
        return fp
    }

    internal fun computeSha256(
        schemaVersion: String,
        paths: List<String>,
        openStream: (String) -> InputStream?
    ): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(schemaVersion.toByteArray(Charsets.UTF_8))
        digest.update(0.toByte())
        val buf = ByteArray(16 * 1024)
        for (p in paths.sorted()) {
            digest.update(p.toByteArray(Charsets.UTF_8))
            digest.update(0.toByte())
            val stream = openStream(p)
            if (stream == null) {
                digest.update("MISSING".toByteArray(Charsets.UTF_8))
                digest.update(0.toByte())
            } else {
                stream.use { input ->
                    var read = input.read(buf)
                    while (read >= 0) {
                        if (read > 0) digest.update(buf, 0, read)
                        read = input.read(buf)
                    }
                }
                digest.update(0.toByte())
            }
        }
        return "${schemaVersion}_${digest.digest().joinToString("") { "%02x".format(it) }}"
    }

    /**
     * Starts or reuses the single coordinated background indexing job covering both
     * the Dictionary database and every Deep Search dataset.
     */
    fun startCoordinatedIndexing(context: Context): Deferred<Boolean> {
        val appCtx = context.applicationContext
        val key = dbKey(appCtx)
        val existing = activeJob
        if (existing != null && activeDbKey == key && existing.isActive) {
            return existing
        }
        if (isAllReadyFast(appCtx)) {
            refreshSnapshotFromDisk(appCtx, isIndexing = false)
            return managerScope.async { true }.also {
                activeJob = it
                activeDbKey = key
            }
        }
        return synchronized(lock) {
            val rechecked = activeJob
            if (rechecked != null && activeDbKey == key && rechecked.isActive) {
                return@synchronized rechecked
            }
            val deferred = managerScope.async {
                ensureAllIndexed(appCtx)
            }
            activeJob = deferred
            activeDbKey = key
            deferred
        }
    }

    /**
     * Executes coordinated indexing for both databases sequentially/safely to avoid I/O thrashing:
     * 1. Opens/validates existing cached databases immediately (zero rebuild if valid).
     * 2. Rebuilds only missing/outdated/corrupted Deep Search datasets incrementally.
     * 3. Ensures the isolated Korean Dictionary DB is built & validated atomically.
     */
    suspend fun ensureAllIndexed(
        context: Context,
        onProgress: ((percent: Int, label: String, processed: Int, total: Int) -> Unit)? = null
    ): Boolean = buildMutex.withLock {
        val appCtx = context.applicationContext
        coordinatedRunCount.incrementAndGet()
        val totalDatasets = allDescriptors.size
        var dictOk = LiterateDictionaryRepository.tryOpenCachedIfExists(appCtx)
        var deepOk = PersistentSearchIndex.isIndexBuilt(appCtx)

        if (dictOk && deepOk) {
            refreshSnapshotFromDisk(appCtx, isIndexing = false)
            onProgress?.invoke(100, "Ready", totalDatasets, totalDatasets)
            return@withLock true
        }

        _state.value = _state.value.copy(
            isIndexing = true,
            isDictionaryReady = dictOk,
            isDeepSearchReady = deepOk,
            activeLabel = if (!deepOk) "Preparing search indexes" else "Preparing Korean dictionary",
            lastError = null
        )

        try {
            // Phase 1: Deep Search persistent SQLite index (0% -> 45% when dict also needs build, else 0% -> 100%)
            val dictWeight = if (dictOk) 0 else 55
            val deepWeight = 100 - dictWeight

            if (!deepOk) {
                deepOk = PersistentSearchIndex.ensureBuilt(appCtx) { dsIdx, dsTotal, dsName ->
                    val frac = if (dsTotal > 0) dsIdx.toFloat() / dsTotal.toFloat() else 0f
                    val pct = (frac * deepWeight).toInt().coerceIn(0, deepWeight.coerceAtLeast(1))
                    _state.value = _state.value.copy(
                        overallPercent = pct,
                        activeLabel = "Indexing $dsName",
                        completedDatasets = dsIdx + (if (dictOk) 1 else 0),
                        totalDatasets = totalDatasets,
                        isDictionaryReady = dictOk,
                        isDeepSearchReady = false,
                        isIndexing = true
                    )
                    onProgress?.invoke(pct, "Indexing $dsName", dsIdx, dsTotal)
                }
                if (deepOk) {
                    _state.value = _state.value.copy(isDeepSearchReady = true)
                }
            }

            // Phase 2: Isolated Korean Dictionary DB (45% -> 100%)
            if (!dictOk) {
                val basePct = deepWeight
                dictOk = LiterateDictionaryRepository.ensureReady(appCtx) { count, total, dictPct, phase ->
                    val combinedPct = (basePct + (dictPct * dictWeight) / 100).coerceIn(0, 99)
                    _state.value = _state.value.copy(
                        overallPercent = combinedPct,
                        activeLabel = phase,
                        completedDatasets = (if (deepOk) totalDatasets - 1 else 0),
                        totalDatasets = totalDatasets,
                        isDictionaryReady = false,
                        isDeepSearchReady = deepOk,
                        isIndexing = true
                    )
                    onProgress?.invoke(combinedPct, "$phase (${"%,d".format(count)} / ${"%,d".format(total)})", count, total)
                }
            }

            refreshSnapshotFromDisk(appCtx, isIndexing = false)
            if (dictOk && deepOk) {
                onProgress?.invoke(100, "All search indexes ready", totalDatasets, totalDatasets)
            }
            dictOk && deepOk
        } catch (e: CancellationException) {
            refreshSnapshotFromDisk(appCtx, isIndexing = false)
            throw e
        } catch (t: Throwable) {
            refreshSnapshotFromDisk(appCtx, isIndexing = false)
            _state.value = _state.value.copy(
                isIndexing = false,
                isDictionaryReady = LiterateDictionaryRepository.isReadyInMemory() ||
                    LiterateDictionaryRepository.isCachedOnDisk(appCtx),
                isDeepSearchReady = PersistentSearchIndex.isIndexBuilt(appCtx),
                lastError = t.message ?: "Indexing failed"
            )
            false
        }
    }

    /**
     * Retries only datasets whose status is FAILED, CORRUPTED, PARTIALLY_INDEXED, OUTDATED, or NOT_INDEXED
     * without rebuilding already healthy INDEXED datasets.
     */
    suspend fun retryFailedDatasets(context: Context): Boolean = buildMutex.withLock {
        val appCtx = context.applicationContext
        val persisted = PersistentSearchIndex.readAllDatasetRecords(appCtx)
        val targets = allDescriptors.filter { desc ->
            if (desc.group != IndexGroup.DEEP_SEARCH) return@filter false
            val rec = persisted[desc.id]
            val status = rec?.status ?: DatasetIndexStatus.NOT_INDEXED
            status == DatasetIndexStatus.FAILED ||
                status == DatasetIndexStatus.CORRUPTED ||
                status == DatasetIndexStatus.PARTIALLY_INDEXED ||
                status == DatasetIndexStatus.OUTDATED ||
                status == DatasetIndexStatus.NOT_INDEXED ||
                status == DatasetIndexStatus.UNAVAILABLE
        }
        var allOk = true
        for (desc in targets) {
            val ok = PersistentSearchIndex.rebuildSingleDataset(appCtx, desc.id)
            if (!ok) allOk = false
        }
        refreshSnapshotFromDisk(appCtx, isIndexing = false)
        allOk
    }

    internal fun updateDatasetRecord(
        datasetId: String,
        status: DatasetIndexStatus,
        fingerprint: String = "",
        docCount: Int = 0,
        lastError: String? = null
    ) {
        val desc = descriptorById[datasetId] ?: return
        recordsMap[datasetId] = DatasetIndexRecord(
            descriptor = desc,
            status = status,
            sourceFingerprint = fingerprint,
            docCount = docCount,
            updatedAtMs = System.currentTimeMillis(),
            lastError = lastError
        )
    }

    fun refreshSnapshotFromDisk(context: Context, isIndexing: Boolean = false) {
        val appCtx = context.applicationContext
        val dictReady = LiterateDictionaryRepository.isReadyInMemory() ||
            LiterateDictionaryRepository.isCachedOnDisk(appCtx)
        val deepReady = PersistentSearchIndex.isIndexBuilt(appCtx)
        val dictStatus = when {
            dictReady -> DatasetIndexStatus.INDEXED
            LiterateDictionaryRepository.isBuilding() -> DatasetIndexStatus.INDEXING
            LiterateDictionaryRepository.indexState.value is LiterateDictionaryRepository.IndexState.Error ->
                DatasetIndexStatus.CORRUPTED
            else -> DatasetIndexStatus.NOT_INDEXED
        }
        val dictCount = (LiterateDictionaryRepository.indexState.value as? LiterateDictionaryRepository.IndexState.Ready)
            ?.entryCount ?: 0
        updateDatasetRecord(DATASET_DICTIONARY, dictStatus, docCount = dictCount)

        val persistedRecords = PersistentSearchIndex.readAllDatasetRecords(appCtx)
        for ((id, rec) in persistedRecords) {
            updateDatasetRecord(
                datasetId = id,
                status = rec.status,
                fingerprint = rec.sourceFingerprint,
                docCount = rec.docCount,
                lastError = rec.lastError
            )
        }

        val failedRecords = allDescriptors.mapNotNull { desc ->
            val rec = recordsMap[desc.id] ?: return@mapNotNull null
            if (rec.status == DatasetIndexStatus.FAILED ||
                rec.status == DatasetIndexStatus.CORRUPTED ||
                rec.status == DatasetIndexStatus.UNAVAILABLE ||
                rec.status == DatasetIndexStatus.PARTIALLY_INDEXED
            ) rec else null
        }
        val failedCount = failedRecords.size
        val firstFailureMessage = failedRecords.firstOrNull { !it.lastError.isNullOrBlank() }
            ?.let { "${it.descriptor.displayName}: ${it.lastError}" }
            ?: failedRecords.firstOrNull()?.let { "${it.descriptor.displayName} (${it.status.name})" }

        val completed = allDescriptors.count { desc ->
            recordsMap[desc.id]?.status == DatasetIndexStatus.INDEXED ||
                (desc.id == DATASET_DICTIONARY && dictReady)
        }
        val total = allDescriptors.size
        val pct = if (dictReady && deepReady && failedCount == 0) 100 else ((completed * 100) / total.coerceAtLeast(1)).coerceIn(0, 99)

        _state.value = OverallIndexSnapshot(
            overallPercent = pct,
            activeLabel = when {
                isIndexing -> _state.value.activeLabel
                dictReady && deepReady && failedCount == 0 -> "Ready"
                failedCount > 0 -> "$failedCount dataset(s) need attention"
                else -> "Waiting to index"
            },
            completedDatasets = completed,
            totalDatasets = total,
            failedDatasetsCount = failedCount,
            isDictionaryReady = dictReady,
            isDeepSearchReady = deepReady,
            isIndexing = isIndexing,
            lastError = firstFailureMessage ?: if (dictReady && deepReady) null else _state.value.lastError,
            datasets = HashMap(recordsMap)
        )
    }

    /**
     * Resets in-memory coordinator state while keeping all persistent SQLite databases intact on disk.
     * Used by restart/persistence tests.
     */
    fun resetMemoryStateKeepDisk() {
        synchronized(lock) {
            activeJob?.cancel()
            activeJob = null
            activeDbKey = null
        }
        recordsMap.clear()
        datasetFingerprintCache.clear()
        _state.value = OverallIndexSnapshot()
    }
}
