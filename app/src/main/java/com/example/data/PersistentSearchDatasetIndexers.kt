package com.example.data

import android.content.Context
import kotlinx.coroutines.CancellationException

/**
 * Callback interface used by [PersistentSearchDatasetIndexers] to stream normalized documents
 * directly into `global_search_index.db` (`search_docs` + `search_ngrams`) without holding
 * duplicate full-dataset copies in memory.
 */
internal fun interface SearchDocWriter {
    fun writeDoc(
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
        extraText: String,
        maxNgrams: Int
    )
}

/**
 * Outcome of streaming a single dataset into SQLite.
 * [partialError] is non-null when some sub-loaders failed while others succeeded.
 */
internal data class DatasetStreamResult(
    val docCount: Int,
    val partialError: String? = null
)

/**
 * Streams every non-core searchable dataset registered in [AppIndexManager] into the unified
 * persistent Deep Search SQLite database (`global_search_index.db`).
 *
 * Audio and image binaries are never indexed — only text, transcripts, labels, and metadata.
 */
internal object PersistentSearchDatasetIndexers {

    suspend fun streamDataset(
        appCtx: Context,
        datasetId: String,
        writer: SearchDocWriter
    ): DatasetStreamResult = when (datasetId) {
        PersistentSearchIndex.SRC_GRAMMAR -> DatasetStreamResult(streamGrammar(appCtx, writer))
        PersistentSearchIndex.SRC_SURVIVAL -> DatasetStreamResult(streamSurvival(appCtx, writer))
        PersistentSearchIndex.SRC_LISTENING -> DatasetStreamResult(streamListening(appCtx, writer))
        PersistentSearchIndex.SRC_CONVERSATION -> DatasetStreamResult(streamConversations(appCtx, writer))
        PersistentSearchIndex.SRC_RELATED_WORDS -> DatasetStreamResult(streamRelatedWords(appCtx, writer))
        PersistentSearchIndex.SRC_PROVERB -> DatasetStreamResult(streamProverbs(appCtx, writer))
        PersistentSearchIndex.SRC_EVERYDAY -> DatasetStreamResult(streamEveryday(appCtx, writer))
        PersistentSearchIndex.SRC_ANTONYM -> DatasetStreamResult(streamAntonyms(appCtx, writer))
        PersistentSearchIndex.SRC_SYNONYM -> DatasetStreamResult(streamSynonyms(appCtx, writer))
        PersistentSearchIndex.SRC_HOMONYM -> DatasetStreamResult(streamHomonyms(appCtx, writer))
        PersistentSearchIndex.SRC_MULTI_MEANING -> DatasetStreamResult(streamMultiMeanings(appCtx, writer))
        PersistentSearchIndex.SRC_EXT_VERB -> DatasetStreamResult(streamExtVerbs(appCtx, writer))
        PersistentSearchIndex.SRC_ADVERB -> DatasetStreamResult(streamAdverbs(appCtx, writer))
        PersistentSearchIndex.SRC_CONNECTOR -> DatasetStreamResult(streamConnectors(appCtx, writer))
        PersistentSearchIndex.SRC_TEXTING -> DatasetStreamResult(streamTexting(appCtx, writer))
        PersistentSearchIndex.SRC_SPEECH_LEVEL -> DatasetStreamResult(streamSpeechLevels(appCtx, writer))
        PersistentSearchIndex.SRC_SHORTENED -> DatasetStreamResult(streamShortened(appCtx, writer))
        PersistentSearchIndex.SRC_HANJA -> DatasetStreamResult(streamHanja(appCtx, writer))
        PersistentSearchIndex.SRC_SPACING -> DatasetStreamResult(streamSpacing(appCtx, writer))
        PersistentSearchIndex.SRC_NOUN_MOD -> DatasetStreamResult(streamNounMod(appCtx, writer))
        PersistentSearchIndex.SRC_DEMONSTRATIVE -> DatasetStreamResult(streamDemonstratives(appCtx, writer))
        PersistentSearchIndex.SRC_LOANWORD -> DatasetStreamResult(streamLoanwords(appCtx, writer))
        PersistentSearchIndex.SRC_DIALOGUE -> DatasetStreamResult(streamDialogues(appCtx, writer))
        PersistentSearchIndex.SRC_GUIDES -> streamGuides(appCtx, writer)
        PersistentSearchIndex.SRC_BUILTIN_CATALOGS -> DatasetStreamResult(streamBuiltinCatalogs(writer))
        else -> DatasetStreamResult(0)
    }

    private fun streamGrammar(appCtx: Context, writer: SearchDocWriter): Int {
        val items = GrammarAssetDataLoader.loadAllGrammarData(appCtx)
        var count = 0
        for (item in items) {
            if (item.id.isBlank() || item.koreanWord.isBlank()) continue
            val meaningsText = item.meanings.joinToString(" ") { "${it.nepaliMeaning} ${it.englishMeaning} ${it.nepaliDefinition}" }
            val exText = item.examples.joinToString(" ") { "${it.korean} ${it.nepali}" }
            val synAnt = (item.synonyms + item.antonyms + item.allRelatedWords).distinct().joinToString(" ")
            val body = buildString(256) {
                append(item.topic).append(' ')
                append(item.category).append(' ')
                append(item.explanation).append(' ')
                if (synAnt.isNotBlank()) append(synAnt).append(' ')
                append(exText)
            }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_GRAMMAR,
                sourceKey = "gr:${item.id}",
                title = item.koreanWord,
                subtitle = meaningsText,
                body = body,
                choseong = MultilingualTextNormalizer.extractChoseong("${item.koreanWord} $exText").take(120),
                importance = 92,
                extraIntA = 0,
                extraIntB = 0,
                extraIntC = 0,
                extraText = item.category,
                maxNgrams = 28
            )
            count++
        }
        return count
    }

    private fun streamSurvival(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for (cat in SurvivalGuidesRepository.loadCategories(appCtx)) {
            for (scen in cat.scenarios) {
                for (phrase in scen.items) {
                    if (phrase.korean.isBlank()) continue
                    writer.writeDoc(
                        source = PersistentSearchIndex.SRC_SURVIVAL,
                        sourceKey = "sv:${cat.id}|${phrase.korean}|${phrase.english}",
                        title = phrase.korean,
                        subtitle = "${phrase.nepali} • ${phrase.english}",
                        body = "${scen.title} ${cat.title} ${phrase.tip}",
                        choseong = MultilingualTextNormalizer.extractChoseong(phrase.korean).take(100),
                        importance = 76,
                        extraIntA = cat.index,
                        extraIntB = 0,
                        extraIntC = 0,
                        extraText = cat.id,
                        maxNgrams = 24
                    )
                    count++
                }
            }
        }
        return count
    }

    private fun streamListening(appCtx: Context, writer: SearchDocWriter): Int {
        val chaptersByNumber = BookMeaningsDataLoader.chapters.associateBy { it.chapterNumber }
        val allListening = ListeningConversationRepository.getAllConversations(appCtx)
        var count = 0
        for (chNum in allListening.keys.sorted()) {
            val pageMap = allListening[chNum] ?: continue
            val bookCh = chaptersByNumber[chNum]
            val lessonTitle = bookCh?.let { "Lesson $chNum: ${it.koreanTitle}" } ?: "Lesson $chNum"
            for (spec in ListeningPracticeRepository.pageSpecs) {
                val lines = pageMap[spec.pageNumber] ?: continue
                val body = lines.joinToString("\n") { "${it.speaker} ${it.korean} ${it.english}" }
                writer.writeDoc(
                    source = PersistentSearchIndex.SRC_LISTENING,
                    sourceKey = "lst:$chNum:${spec.pageNumber}",
                    title = "$lessonTitle ${spec.koreanLabel}",
                    subtitle = "${bookCh?.englishTitle.orEmpty()} • ${bookCh?.nepaliTitle.orEmpty()}",
                    body = body,
                    choseong = MultilingualTextNormalizer.extractChoseong("$lessonTitle $body").take(140),
                    importance = 68,
                    extraIntA = chNum,
                    extraIntB = spec.pageNumber,
                    extraIntC = lines.size,
                    extraText = spec.koreanLabel,
                    maxNgrams = 24
                )
                count++
            }
        }
        return count
    }

    private suspend fun streamConversations(appCtx: Context, writer: SearchDocWriter): Int {
        val entries = ConversationCollectionsRepository.loadAll(appCtx)
        var count = 0
        for (e in entries) {
            if (e.id.isBlank()) continue
            val body = buildString(384) {
                append(e.situationCategory).append(' ').append(e.speechLevel).append(' ').append(e.level).append(' ')
                append(e.contextNoteEnglish).append(' ').append(e.contextNoteNepali).append(' ')
                for (ex in e.exchanges) {
                    append(ex.speaker).append(' ')
                    append(ex.roleNepali).append(' ')
                    append(ex.speechLevelTag).append(' ')
                    append(ex.korean).append(' ').append(ex.english).append(' ').append(ex.nepali).append(' ')
                }
                for (v in e.vocabulary) {
                    append(v.korean).append(' ').append(v.english).append(' ').append(v.nepali).append(' ')
                    if (v.note.isNotBlank()) append(v.note).append(' ')
                }
                for (g in e.grammarNotes) {
                    append(g.pattern).append(' ').append(g.meaningEnglish).append(' ').append(g.meaningNepali).append(' ')
                    if (g.explanationNepali.isNotBlank()) append(g.explanationNepali).append(' ')
                    if (g.exampleKorean.isNotBlank()) append(g.exampleKorean).append(' ')
                    if (g.exampleNepali.isNotBlank()) append(g.exampleNepali).append(' ')
                }
            }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_CONVERSATION,
                sourceKey = "conv:${e.id}",
                title = e.titleKorean,
                subtitle = "${e.titleEnglish} • ${e.titleNepali}",
                body = body,
                choseong = MultilingualTextNormalizer.extractChoseong("${e.titleKorean} $body").take(140),
                importance = 80,
                extraIntA = e.situationNumber,
                extraIntB = e.exchanges.size,
                extraIntC = 0,
                extraText = e.situationCategory,
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private suspend fun streamRelatedWords(appCtx: Context, writer: SearchDocWriter): Int {
        val entries = RelatedWordsRepository.loadAll(appCtx)
        var count = 0
        for (e in entries) {
            if (e.number <= 0) continue
            val allClues = buildString(128) {
                for (w in e.words) {
                    append(w.korean).append(' ').append(w.english).append(' ').append(w.nepali).append(' ')
                    w.phrase?.let { append(it.korean).append(' ').append(it.english).append(' ').append(it.nepali).append(' ') }
                }
            }
            val allKo = "${e.correctAnswer.korean} ${e.words.joinToString(" ") { it.korean }}"
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_RELATED_WORDS,
                sourceKey = "rw:${e.number}",
                title = e.correctAnswer.korean,
                subtitle = "${e.correctAnswer.english} • ${e.correctAnswer.nepali}",
                body = allClues,
                choseong = MultilingualTextNormalizer.extractChoseong(allKo).take(120),
                importance = 78,
                extraIntA = 0,
                extraIntB = e.words.size,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 28
            )
            count++
        }
        return count
    }

    private fun streamProverbs(appCtx: Context, writer: SearchDocWriter): Int {
        val entries = ProverbsRepository.loadEntries(appCtx)
        var count = 0
        for (e in entries) {
            val exText = e.examples.joinToString(" ") { "${it.korean} ${it.english} ${it.nepali}" }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_PROVERB,
                sourceKey = "prv:${e.id}",
                title = e.korean,
                subtitle = "${e.englishMeaning} • ${e.nepaliMeaning}",
                body = "${e.literalMeaning} ${e.nepaliMessage} $exText",
                choseong = MultilingualTextNormalizer.extractChoseong(e.korean).take(100),
                importance = 76,
                extraIntA = e.number,
                extraIntB = 0,
                extraIntC = 0,
                extraText = e.category.name,
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private fun streamEveryday(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for (w in ExtendedWordsDataLoader.loadEverydayWords(appCtx)) {
            if (w.korean.isBlank()) continue
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_EVERYDAY,
                sourceKey = "ev:${w.id}",
                title = w.korean,
                subtitle = "${w.english} • ${w.nepali}",
                body = "",
                choseong = MultilingualTextNormalizer.extractChoseong(w.korean),
                importance = 80,
                extraIntA = w.id,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 20
            )
            count++
        }
        return count
    }

    private fun streamAntonyms(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for (p in ExtendedWordsDataLoader.loadAntonyms(appCtx)) {
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_ANTONYM,
                sourceKey = "ant:${p.id}",
                title = "${p.firstWord} ${p.secondWord}",
                subtitle = "${p.firstEnglish} ${p.secondEnglish} • ${p.firstNepali} ${p.secondNepali}",
                body = "",
                choseong = MultilingualTextNormalizer.extractChoseong("${p.firstWord} ${p.secondWord}"),
                importance = 74,
                extraIntA = p.id,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private fun streamSynonyms(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for (g in ExtendedWordsDataLoader.loadSynonyms(appCtx)) {
            val joined = g.synonyms.joinToString(" ")
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_SYNONYM,
                sourceKey = "syn:${g.id}",
                title = joined,
                subtitle = "${g.english} • ${g.nepali}",
                body = "",
                choseong = MultilingualTextNormalizer.extractChoseong(joined).take(100),
                importance = 74,
                extraIntA = g.id,
                extraIntB = g.synonyms.size,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private fun streamHomonyms(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for (g in ExtendedWordsDataLoader.loadHomonyms(appCtx)) {
            val wordsText = (listOf(g.word) + g.words).distinct().joinToString(" ")
            val meanings = g.meanings.joinToString(" ") { "${it.korean} ${it.english} ${it.nepali}" }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_HOMONYM,
                sourceKey = "hom:${g.word}",
                title = wordsText,
                subtitle = meanings,
                body = "",
                choseong = MultilingualTextNormalizer.extractChoseong(wordsText).take(80),
                importance = 72,
                extraIntA = 0,
                extraIntB = g.meanings.size,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private fun streamMultiMeanings(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for (w in ExtendedWordsDataLoader.loadMultiMeanings(appCtx)) {
            val meanings = w.meanings.joinToString(" ") { m ->
                listOf(m.english, m.nepali, m.context, m.baseForm)
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
            }
            val body = w.meanings.joinToString(" ") { m ->
                (listOfNotNull(m.note.takeIf { it.isNotBlank() }) +
                    m.examples.map { "${it.korean} ${it.english} ${it.nepali}" })
                    .joinToString(" ")
            }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_MULTI_MEANING,
                sourceKey = "mm:${w.word}",
                title = w.word,
                subtitle = meanings,
                body = body,
                choseong = MultilingualTextNormalizer.extractChoseong(w.word),
                importance = 74,
                extraIntA = 0,
                extraIntB = w.meanings.size,
                extraIntC = 0,
                extraText = w.initialConsonant,
                maxNgrams = 28
            )
            count++
        }
        return count
    }

    private fun streamExtVerbs(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for (v in ExtendedWordsDataLoader.loadVerbs(appCtx)) {
            if (v.korean.isBlank()) continue
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_EXT_VERB,
                sourceKey = "evb:${v.korean}",
                title = v.korean,
                subtitle = "${v.english} • ${v.nepali}",
                body = v.initialConsonant,
                choseong = MultilingualTextNormalizer.extractChoseong(v.korean),
                importance = 80,
                extraIntA = 0,
                extraIntB = 0,
                extraIntC = 0,
                extraText = v.initialConsonant,
                maxNgrams = 20
            )
            count++
        }
        return count
    }

    private fun streamAdverbs(appCtx: Context, writer: SearchDocWriter): Int =
        streamStudyWords(PersistentSearchIndex.SRC_ADVERB, "adv", WordStudyLoader.loadAdverbs(appCtx), writer)

    private fun streamConnectors(appCtx: Context, writer: SearchDocWriter): Int =
        streamStudyWords(PersistentSearchIndex.SRC_CONNECTOR, "con", WordStudyLoader.loadConnectors(appCtx), writer)

    private fun streamStudyWords(
        source: String,
        prefix: String,
        entries: List<StudyWordEntry>,
        writer: SearchDocWriter
    ): Int {
        var count = 0
        for ((idx, e) in entries.withIndex()) {
            val key = if (e.id.isNotBlank()) "$prefix:${e.id}" else "$prefix:$idx"
            val exText = e.examples.joinToString(" ") { "${it.korean} ${it.nepali}" }
            writer.writeDoc(
                source = source,
                sourceKey = key,
                title = e.korean,
                subtitle = e.nepaliMeaning,
                body = "${e.explanationNepali} $exText",
                choseong = MultilingualTextNormalizer.extractChoseong(e.korean),
                importance = 76,
                extraIntA = idx,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private fun streamTexting(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for (e in TextingShorthandRepository.loadEntries(appCtx)) {
            val exText = e.examples.joinToString(" ") { "${it.korean} ${it.english}" }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_TEXTING,
                sourceKey = "txt:${e.id}",
                title = "${e.shorthand} ${e.fullForm}",
                subtitle = "${e.english} • ${e.nepali}",
                body = "${e.note} $exText",
                choseong = MultilingualTextNormalizer.extractChoseong(e.fullForm),
                importance = 72,
                extraIntA = e.number,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private fun streamSpeechLevels(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for (sec in OthersContentLoader.loadSpeechLevels(appCtx)) {
            val itemsBody = sec.items.joinToString(" ") {
                val ex = it.examples.joinToString(" ") { e -> "${e.korean} ${e.nepali}" }
                "${it.label} ${it.form} ${it.nepali} ${it.situation} ${it.exampleKorean} ${it.exampleNepali} $ex"
            }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_SPEECH_LEVEL,
                sourceKey = "sl:${sec.id}",
                title = "${sec.title} ${sec.nepaliTitle}",
                subtitle = sec.ruleNepali,
                body = itemsBody,
                choseong = MultilingualTextNormalizer.extractChoseong("${sec.title} $itemsBody").take(140),
                importance = 78,
                extraIntA = sec.items.size,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 28
            )
            count++
        }
        return count
    }

    private fun streamShortened(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for (cat in OthersContentLoader.loadShortenedWords(appCtx)) {
            val itemsBody = cat.items.joinToString(" ") {
                "${it.fullForm} ${it.shortForm} ${it.nepali} ${it.exampleKorean} ${it.exampleNepali}"
            }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_SHORTENED,
                sourceKey = "sh:${cat.id}",
                title = "${cat.title} ${cat.nepaliTitle}",
                subtitle = itemsBody.take(160),
                body = itemsBody,
                choseong = MultilingualTextNormalizer.extractChoseong("${cat.title} $itemsBody").take(140),
                importance = 72,
                extraIntA = cat.items.size,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private fun streamHanja(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for (root in OthersContentLoader.loadHanjaRoots(appCtx)) {
            val wordsBody = root.words.joinToString(" ") { "${it.korean} ${it.nepali}" }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_HANJA,
                sourceKey = "hj:${root.id}",
                title = "${root.syllable} ${root.hanja}",
                subtitle = "${root.meaningEnglish} • ${root.meaningNepali}",
                body = wordsBody,
                choseong = MultilingualTextNormalizer.extractChoseong("${root.syllable} $wordsBody").take(120),
                importance = 74,
                extraIntA = root.words.size,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private fun streamSpacing(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for ((idx, rule) in OthersContentLoader.loadSpacingRules(appCtx).withIndex()) {
            val pairs = rule.pairs.joinToString(" ") { "${it.wrong} ${it.right} ${it.nepali}" }
            val ex = rule.examples.joinToString(" ") { "${it.korean} ${it.nepali}" }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_SPACING,
                sourceKey = "sp:${rule.id.ifBlank { idx.toString() }}",
                title = rule.title,
                subtitle = rule.ruleNepali,
                body = "$pairs $ex",
                choseong = MultilingualTextNormalizer.extractChoseong("${rule.title} $pairs").take(120),
                importance = 70,
                extraIntA = idx,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private fun streamNounMod(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for ((idx, pat) in OthersContentLoader.loadNounModifying(appCtx).withIndex()) {
            val tr = pat.transforms.joinToString(" ") { "${it.base} ${it.modified} ${it.nepali}" }
            val ex = pat.examples.joinToString(" ") { "${it.korean} ${it.nepali}" }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_NOUN_MOD,
                sourceKey = "nm:${pat.id.ifBlank { idx.toString() }}",
                title = "${pat.title} ${pat.subtitle}",
                subtitle = pat.ruleNepali,
                body = "$tr $ex",
                choseong = MultilingualTextNormalizer.extractChoseong("${pat.title} $tr").take(120),
                importance = 72,
                extraIntA = idx,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private fun streamDemonstratives(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for ((idx, grp) in OthersContentLoader.loadDemonstrativesQuestions(appCtx).withIndex()) {
            val items = grp.items.joinToString(" ") { "${it.korean} ${it.nepali} ${it.exampleKorean} ${it.exampleNepali}" }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_DEMONSTRATIVE,
                sourceKey = "dm:${grp.id.ifBlank { idx.toString() }}",
                title = grp.title,
                subtitle = grp.ruleNepali,
                body = items,
                choseong = MultilingualTextNormalizer.extractChoseong("${grp.title} $items").take(120),
                importance = 70,
                extraIntA = idx,
                extraIntB = grp.items.size,
                extraIntC = 0,
                extraText = "",
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private fun streamLoanwords(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for ((catIdx, cat) in OthersContentLoader.loadLoanwords(appCtx).withIndex()) {
            for ((itemIdx, item) in cat.items.withIndex()) {
                writer.writeDoc(
                    source = PersistentSearchIndex.SRC_LOANWORD,
                    sourceKey = "lw:$catIdx:$itemIdx",
                    title = "${item.korean} ${item.origin}",
                    subtitle = item.nepali,
                    body = "${item.exampleKorean} ${item.exampleNepali} ${cat.title}",
                    choseong = MultilingualTextNormalizer.extractChoseong(item.korean),
                    importance = 72,
                    extraIntA = catIdx,
                    extraIntB = itemIdx,
                    extraIntC = 0,
                    extraText = cat.id,
                    maxNgrams = 20
                )
                count++
            }
        }
        return count
    }

    private fun streamDialogues(appCtx: Context, writer: SearchDocWriter): Int {
        var count = 0
        for ((idx, entry) in OthersContentLoader.loadDialoguesPassages(appCtx).withIndex()) {
            val lines = entry.lines.joinToString(" ") { "${it.speaker} ${it.korean} ${it.nepali}" }
            val vocab = entry.keyVocab.joinToString(" ") { "${it.korean} ${it.nepali}" }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_DIALOGUE,
                sourceKey = "dlg:${entry.id.ifBlank { idx.toString() }}",
                title = entry.title,
                subtitle = entry.titleNepali,
                body = "$lines $vocab",
                choseong = MultilingualTextNormalizer.extractChoseong("${entry.title} $lines").take(140),
                importance = 74,
                extraIntA = idx,
                extraIntB = entry.lines.size,
                extraIntC = 0,
                extraText = entry.type,
                maxNgrams = 24
            )
            count++
        }
        return count
    }

    private fun streamGuides(appCtx: Context, writer: SearchDocWriter): DatasetStreamResult {
        var count = 0
        val failedTags = mutableListOf<String>()
        val guideSources: List<Pair<String, () -> List<TenseChapter>>> = listOf(
            "tense" to { TenseDataLoader.loadGuide(appCtx).chapters },
            "confusing" to { ConfusingGrammarLoader.loadGuide(appCtx).chapters },
            "questions" to { QuestionsGuideLoader.loadGuide(appCtx).chapters },
            "particles" to { ParticlesGuideLoader.loadGuide(appCtx).chapters },
            "negation" to { NegationGuideLoader.loadGuide(appCtx).chapters },
            "honorifics" to { HonorificsGuideLoader.loadGuide(appCtx).chapters },
            "indirect" to { IndirectSpeechGuideLoader.loadGuide(appCtx).chapters },
            "nuance" to { NuanceEndingsGuideLoader.loadGuide(appCtx).chapters },
            "auxiliary" to { AuxiliaryVerbsGuideLoader.loadGuide(appCtx).chapters },
            "address" to { AddressTermsGuideLoader.loadGuide(appCtx).chapters }
        )
        for ((tag, loader) in guideSources) {
            val chapters = try {
                loader()
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                failedTags.add("$tag(${t.javaClass.simpleName})")
                emptyList()
            }
            for ((idx, ch) in chapters.withIndex()) {
                writer.writeDoc(
                    source = PersistentSearchIndex.SRC_GUIDES,
                    sourceKey = "gd:$tag:$idx",
                    title = ch.title,
                    subtitle = ch.preview,
                    body = "${ch.badge} ${ch.rawText}",
                    choseong = MultilingualTextNormalizer.extractChoseong("${ch.title} ${ch.rawText}").take(140),
                    importance = 76,
                    extraIntA = idx,
                    extraIntB = 0,
                    extraIntC = 0,
                    extraText = tag,
                    maxNgrams = 24
                )
                count++
            }
        }
        val fillers = try {
            SpokenFillersGuideLoader.loadItems(appCtx)
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            failedTags.add("filler(${t.javaClass.simpleName})")
            emptyList()
        }
        for (item in fillers) {
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_GUIDES,
                sourceKey = "gd:filler:${item.id}",
                title = item.expression,
                subtitle = "${item.nepali} • ${item.english}",
                body = item.searchableText,
                choseong = MultilingualTextNormalizer.extractChoseong(item.expression),
                importance = 72,
                extraIntA = item.index,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "filler",
                maxNgrams = 20
            )
            count++
        }
        val mimetics = try {
            MimeticIdiomsGuideLoader.loadItems(appCtx)
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            failedTags.add("mimetic(${t.javaClass.simpleName})")
            emptyList()
        }
        for (item in mimetics) {
            val ex = item.examples.joinToString(" ") { "${it.korean} ${it.english} ${it.nepali}" }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_GUIDES,
                sourceKey = "gd:mimetic:${item.id}",
                title = item.expression,
                subtitle = "${item.nepali} • ${item.english}",
                body = "${item.situation} $ex",
                choseong = MultilingualTextNormalizer.extractChoseong(item.expression),
                importance = 72,
                extraIntA = item.index,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "mimetic",
                maxNgrams = 20
            )
            count++
        }
        val passives = try {
            PassiveCausativeGuideLoader.loadItems(appCtx)
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            failedTags.add("passive(${t.javaClass.simpleName})")
            emptyList()
        }
        for (item in passives) {
            val ex = item.examples.joinToString(" ") { "${it.korean} ${it.english} ${it.nepali}" }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_GUIDES,
                sourceKey = "gd:passive:${item.id}",
                title = "${item.displayTitle} ${item.baseVerb} ${item.derivedVerb}",
                subtitle = "${item.derivedNepali} • ${item.derivedEnglish}",
                body = "${item.type} ${item.baseNepali} ${item.baseEnglish} $ex",
                choseong = MultilingualTextNormalizer.extractChoseong(item.derivedVerb),
                importance = 72,
                extraIntA = item.index,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "passive",
                maxNgrams = 20
            )
            count++
        }
        val partialErr = if (failedTags.isNotEmpty()) "Failed guides: ${failedTags.joinToString(", ")}" else null
        if (count == 0 && partialErr != null) {
            throw IllegalStateException(partialErr)
        }
        return DatasetStreamResult(docCount = count, partialError = partialErr)
    }

    private fun streamBuiltinCatalogs(writer: SearchDocWriter): Int {
        var count = 0
        for ((idx, entry) in BasicMeaningsData.allSearchEntries.withIndex()) {
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_BUILTIN_CATALOGS,
                sourceKey = "cat:basic:$idx",
                title = entry.korean,
                subtitle = "${entry.english} • ${entry.nepali}",
                body = entry.sectionTitle,
                choseong = MultilingualTextNormalizer.extractChoseong(entry.korean),
                importance = 70,
                extraIntA = idx,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "basic",
                maxNgrams = 16
            )
            count++
        }
        for (sign in SafetySignsRepository.getAllSigns()) {
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_BUILTIN_CATALOGS,
                sourceKey = "cat:sign:${sign.id}",
                title = sign.shortKo,
                subtitle = "${sign.shortEn} • ${sign.shortNe}",
                body = "${sign.category.name} ${sign.badgeText} ${sign.descKo} ${sign.descNe} ${sign.descEn}",
                choseong = MultilingualTextNormalizer.extractChoseong(sign.shortKo),
                importance = 68,
                extraIntA = sign.number,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "sign",
                maxNgrams = 16
            )
            count++
        }
        for (cat in IrregularVerbsData.CATEGORIES) {
            val lessonBody = buildString(512) {
                append(cat.shortExample).append(' ')
                append(cat.fullRuleNepali).append(' ')
                if (cat.whenChanges.isNotEmpty()) append(cat.whenChanges.joinToString(" ")).append(' ')
                if (cat.whenNotChanges.isNotEmpty()) append(cat.whenNotChanges.joinToString(" ")).append(' ')
                if (cat.steps.isNotEmpty()) append(cat.steps.joinToString(" ")).append(' ')
                if (cat.examplesExplained.isNotEmpty()) append(cat.examplesExplained.joinToString(" ")).append(' ')
                if (cat.notes.isNotEmpty()) append(cat.notes.joinToString(" ")).append(' ')
                for (v in cat.verbs) {
                    append(v.base).append(' ').append(v.meaning).append(' ')
                    append(v.formal).append(' ').append(v.informal).append(' ')
                    append(v.cause).append(' ').append(v.past).append(' ').append(v.future).append(' ')
                }
                for (ex in cat.exceptions) {
                    append(ex.base).append(' ').append(ex.meaning).append(' ')
                    append(ex.informal).append(' ').append(ex.note).append(' ')
                }
            }
            val choseongSrc = buildString(128) {
                append(cat.koreanTitle)
                for (v in cat.verbs) append(' ').append(v.base)
                for (ex in cat.exceptions) append(' ').append(ex.base)
            }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_BUILTIN_CATALOGS,
                sourceKey = "cat:irreg:${cat.id}",
                title = "${cat.koreanTitle} ${cat.nepaliTitle}",
                subtitle = cat.summaryRule,
                body = lessonBody,
                choseong = MultilingualTextNormalizer.extractChoseong(choseongSrc).take(140),
                importance = 76,
                extraIntA = 0,
                extraIntB = cat.verbs.size + cat.exceptions.size,
                extraIntC = 0,
                extraText = "irregular",
                maxNgrams = 20
            )
            count++
        }
        for ((idx, counter) in CountersData.allCounters.withIndex()) {
            val exText = counter.examples.joinToString(" ") { "${it.first} ${it.second}" }
            val body = buildString(192) {
                append(counter.category).append(' ')
                append(counter.forms.joinToString(" ")).append(' ')
                if (exText.isNotBlank()) append(exText).append(' ')
                if (counter.specialNote.isNotBlank()) append(counter.specialNote)
            }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_BUILTIN_CATALOGS,
                sourceKey = "cat:counter:$idx",
                title = "${counter.unit} ${counter.title}",
                subtitle = counter.ruleDescription,
                body = body,
                choseong = MultilingualTextNormalizer.extractChoseong("${counter.unit} ${counter.title}").take(100),
                importance = 74,
                extraIntA = idx,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "counter",
                maxNgrams = 16
            )
            count++
        }
        for ((idx, ch) in PronounUsageRepository.chapters.withIndex()) {
            val body = buildString(256) {
                for (block in ch.blocks) {
                    when (block) {
                        is PronounContentBlock.Paragraph -> append(block.text).append(' ')
                        is PronounContentBlock.SubHeading -> append(block.text).append(' ')
                        is PronounContentBlock.HighlightNote -> append(block.title).append(' ').append(block.text).append(' ')
                        is PronounContentBlock.ExamplePair -> {
                            if (block.label.isNotBlank()) append(block.label).append(' ')
                            append(block.korean).append(' ').append(block.nepali).append(' ')
                        }
                        is PronounContentBlock.DialogueTurn -> {
                            append(block.speaker).append(' ').append(block.korean).append(' ').append(block.nepali).append(' ')
                        }
                        is PronounContentBlock.TableBlock -> {
                            append(block.headers.joinToString(" ")).append(' ')
                            for (row in block.rows) append(row.joinToString(" ")).append(' ')
                        }
                    }
                }
            }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_BUILTIN_CATALOGS,
                sourceKey = "cat:pronoun:$idx",
                title = ch.titleNe,
                subtitle = ch.subtitleNe,
                body = body,
                choseong = MultilingualTextNormalizer.extractChoseong("${ch.titleNe} $body").take(140),
                importance = 68,
                extraIntA = idx,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "pronoun",
                maxNgrams = 16
            )
            count++
        }
        val endings = listOf(
            VerbEndingType.PRESENT, VerbEndingType.PAST, VerbEndingType.FUTURE, VerbEndingType.WANT,
            VerbEndingType.PLEASE, VerbEndingType.DONT, VerbEndingType.CAN, VerbEndingType.CANT,
            VerbEndingType.SHALL_WE, VerbEndingType.BASE
        )
        for ((idx, v) in VerbTransformerRepository.verbs.withIndex()) {
            val body = buildString(384) {
                append(v.contextObjectKo).append(' ').append(v.contextObjectNe).append(' ')
                if (v.specialNoteNe.isNotBlank()) append(v.specialNoteNe).append(' ')
                for (ending in endings) {
                    val f = v.formFor(ending)
                    append(f.fullForm).append(' ').append(f.nepali).append(' ')
                    append(f.exampleKo).append(' ').append(f.exampleNe).append(' ')
                    if (f.grammarNoteNe.isNotBlank()) append(f.grammarNoteNe).append(' ')
                    append(ending.pattern).append(' ')
                }
            }
            writer.writeDoc(
                source = PersistentSearchIndex.SRC_BUILTIN_CATALOGS,
                sourceKey = "cat:vtrans:$idx",
                title = "${v.dictionary} ${v.stem}",
                subtitle = v.baseMeaningNe,
                body = body,
                choseong = MultilingualTextNormalizer.extractChoseong("${v.dictionary} $body").take(140),
                importance = 68,
                extraIntA = idx,
                extraIntB = 0,
                extraIntC = 0,
                extraText = "verb_transformer",
                maxNgrams = 16
            )
            count++
        }
        return count
    }
}
