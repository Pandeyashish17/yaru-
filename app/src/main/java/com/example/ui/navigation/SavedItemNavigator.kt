package com.example.ui.navigation

import android.content.Context
import androidx.navigation.NavController
import com.example.data.SearchUsageStore
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.data.WordStudyLoader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Resolves any saved item (including legacy items saved before explicit routeKey metadata)
 * and navigates straight to its exact original screen and scroll/expand target in the app.
 */
object SavedItemNavigator {

    const val KEY_WORD_SCROLL_TARGET = "word_list_scroll_target_id"
    const val KEY_WORD_HIGHLIGHT = "word_list_highlight_id"

    private val _wordNavTrigger = MutableStateFlow(0L)
    val wordNavTrigger: StateFlow<Long> = _wordNavTrigger.asStateFlow()

    /**
     * Persists the exact vocabulary word ID so [WordListScreen] scrolls to, expands,
     * and highlights it once its category list finishes loading & sorting (survives process restart).
     */
    fun prepareWordNavigation(context: Context, wordId: String) {
        if (wordId.isBlank()) return
        StudyProgressStore.putString(context, KEY_WORD_SCROLL_TARGET, wordId)
        StudyProgressStore.putString(context, KEY_WORD_HIGHLIGHT, wordId)
        _wordNavTrigger.value += 1L
    }

    fun consumeWordNavigationTarget(context: Context): String? {
        val target = StudyProgressStore.getStringOrNull(context, KEY_WORD_SCROLL_TARGET)?.takeIf { it.isNotBlank() }
        StudyProgressStore.remove(context, KEY_WORD_SCROLL_TARGET)
        return target
    }

    fun peekWordHighlightTarget(context: Context): String? =
        StudyProgressStore.getStringOrNull(context, KEY_WORD_HIGHLIGHT)?.takeIf { it.isNotBlank() }

    fun clearWordHighlightTarget(context: Context) {
        StudyProgressStore.remove(context, KEY_WORD_HIGHLIGHT)
    }

    /**
     * Returns a target route string for a [UniversalSavedItem], or null if it is a standalone
     * custom note with no original screen. Exposed for unit testing.
     */
    fun resolveRouteForItem(item: UniversalSavedItem): String? {
        if (item.routeKey.isNotBlank()) return item.routeKey

        val id = item.id
        return when {
            id.startsWith("custom:") -> null
            id.startsWith("culture:") -> {
                val ch = id.removePrefix("culture:").substringBefore(':').toIntOrNull()
                if (ch != null) Screen.CultureInfoDetail.createRoute(ch) else Screen.CultureInfoList.route
            }
            id.startsWith("sentence:") -> {
                val sid = id.removePrefix("sentence:")
                if (sid.isNotBlank()) Screen.SentenceDetail.createRoute(sid) else Screen.SentenceLibrary.route
            }
            id.startsWith("bookpdf:") -> {
                val parts = id.removePrefix("bookpdf:").split(":")
                val ch = parts.getOrNull(0)?.toIntOrNull()
                val pg = parts.getOrNull(1)?.toIntOrNull() ?: -1
                if (ch != null) Screen.PdfViewer.createRoute(ch, pg) else Screen.BooksPdfList.route
            }
            id.startsWith("bookword:") -> Screen.BookMeanings.route
            id.startsWith("everyday:") -> Screen.EverydayWords.route
            id.startsWith("antonym") -> Screen.Antonyms.route
            id.startsWith("synonym") -> Screen.Synonyms.route
            id.startsWith("homonym:") -> Screen.Homonyms.route
            id.startsWith("multi:") -> Screen.MultiMeanings.route
            id.startsWith("verb:") -> Screen.ExtendedVerbs.route
            id.startsWith("counter:") -> Screen.KoreanCounters.route
            id.startsWith("basic:") -> {
                val cat = id.removePrefix("basic:").substringBefore(':')
                if (cat.isNotBlank() && !cat.any { it.code in 0xAC00..0xD7A3 }) {
                    Screen.BasicMeaningDetail.createRoute(cat)
                } else {
                    Screen.BasicMeanings.route
                }
            }
            id.startsWith("hangul") -> Screen.KoreanAlphabets.route
            id.startsWith("irregular:") -> {
                val cat = id.removePrefix("irregular:").substringBefore(':')
                if (cat.isNotBlank()) Screen.IrregularVerbDetail.createRoute(cat) else Screen.IrregularVerbs.route
            }
            id.startsWith("irr_verb:") -> Screen.IrregularVerbs.route
            id.startsWith("batchim:") -> {
                val rule = id.removePrefix("batchim:").substringBefore(':')
                if (rule.isNotBlank() && !rule.any { it.code in 0xAC00..0xD7A3 }) {
                    Screen.BatchimRuleDetail.createRoute(rule)
                } else {
                    Screen.BatchimRules.route
                }
            }
            id.startsWith("phrase:") -> {
                val mid = id.removePrefix("phrase:").substringBefore(':')
                if (mid.endsWith(".json")) Screen.PhrasesDetail.createRoute(mid) else Screen.PhrasesCategories.route
            }
            id.startsWith("sign:") -> Screen.SafetySigns.route
            id.startsWith("label_doc:") || id.startsWith("label_line:") -> Screen.RealLifeLabels.route
            id.startsWith("proverb:") -> Screen.Proverbs.route
            id.startsWith("texting:") -> Screen.TextingShorthand.route
            id.startsWith("helpline") -> Screen.Helplines.route
            id.startsWith("survival:") -> Screen.SurvivalGuidesList.route
            id.startsWith("study:connectors:") -> Screen.Connectors.route
            id.startsWith("study:adverbs:") -> Screen.Adverbs.route
            id.startsWith("spacing:") -> Screen.SpacingRules.route
            id.startsWith("loanword:") -> Screen.Loanwords.route
            id.startsWith("dp_line:") -> {
                val dpId = id.removePrefix("dp_line:").substringBefore(':')
                if (dpId.isNotBlank()) Screen.DialogueDetail.createRoute(dpId) else Screen.DialoguesPassages.route
            }
            id.startsWith("dp_vocab:") -> Screen.DialoguesPassages.route
            id.startsWith("hanja_word:") -> {
                val rootId = id.removePrefix("hanja_word:").substringBefore(':')
                if (rootId.isNotBlank()) Screen.HanjaRootDetail.createRoute(rootId) else Screen.HanjaRoots.route
            }
            id.startsWith("conv_line:") -> {
                val convId = id.removePrefix("conv_line:").substringBefore(':')
                if (convId.isNotBlank()) Screen.ConversationDetail.createRoute(convId) else Screen.ConversationCollections.route
            }
            id.startsWith("conv_vocab:") -> {
                val convId = id.removePrefix("conv_vocab:").substringBefore(':')
                if (convId.isNotBlank()) Screen.ConversationDetail.createRoute(convId) else Screen.ConversationCollections.route
            }
            id.startsWith("conv:") -> {
                val convId = id.removePrefix("conv:").substringBefore(':')
                if (convId.isNotBlank()) Screen.ConversationDetail.createRoute(convId) else Screen.ConversationCollections.route
            }
            id.startsWith("gwange:") -> Screen.RelatedWords.route
            id.startsWith("dict:") -> {
                val wid = id.removePrefix("dict:").toIntOrNull() ?: -1
                Screen.Dictionary.createRoute(wid)
            }
            else -> null
        }
    }

    /**
     * Navigates directly to the saved item's exact original screen, setting any needed
     * scroll/expand target keys beforehand. Returns true if navigation occurred.
     */
    fun openSavedItem(
        context: Context,
        navController: NavController,
        item: UniversalSavedItem
    ): Boolean {
        val id = item.id
        SearchUsageStore.recordOpen(context, id)

        // Prepare exact item scroll/expand targets before navigating
        when {
            id.startsWith("sign:") -> {
                val signId = id.removePrefix("sign:")
                StudyProgressStore.putString(context, "safety_sign_scroll_target_id", signId)
                StudyProgressStore.putString(context, "safety_sign_expanded_id", signId)
            }
            id.startsWith("label_doc:") -> {
                val docId = id.removePrefix("label_doc:")
                StudyProgressStore.putString(context, "real_life_label_scroll_target_id", docId)
                StudyProgressStore.putString(context, "real_life_label_expanded_id", docId)
            }
            id.startsWith("proverb:") -> {
                val pid = id.removePrefix("proverb:")
                StudyProgressStore.putString(context, "proverbs_scroll_target_id", pid)
                StudyProgressStore.putString(context, "proverbs_expanded_id", pid)
            }
            id.startsWith("texting:") -> {
                val tid = id.removePrefix("texting:")
                StudyProgressStore.putString(context, "texting_shorthand_scroll_target_id", tid)
                StudyProgressStore.putString(context, "texting_shorthand_expanded_id", tid)
            }
            id.startsWith("helpline:") -> {
                val hid = id.removePrefix("helpline:")
                StudyProgressStore.putString(context, "helpline_scroll_target_id", hid)
                StudyProgressStore.putString(context, "helpline_expanded_id", hid)
            }
            id.startsWith("study:adverbs:") -> {
                val aid = id.removePrefix("study:adverbs:")
                StudyProgressStore.putString(context, "adverbs_scroll_target_id", aid)
                StudyProgressStore.putString(context, "adverbs_expanded_id", aid)
            }
            id.startsWith("study:connectors:") -> {
                val cid = id.removePrefix("study:connectors:")
                val groupId = WordStudyLoader.findConnectorGroupIdForEntry(context, cid)
                navController.navigate(Screen.ConnectorDetail.createRoute(groupId))
                return true
            }
        }

        val route = resolveRouteForItem(item) ?: return false
        return try {
            navController.navigate(route)
            true
        } catch (_: Exception) {
            false
        }
    }
}
