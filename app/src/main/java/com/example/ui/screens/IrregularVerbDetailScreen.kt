package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IrregularVerbsData
import com.example.data.UniversalSavedItem
import com.example.model.IrregularException
import com.example.model.IrregularVerbCategory
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.KoreanTTS

private data class MdTableColumn(
    val header: String,
    val width: Dp
)

private data class MdTableCell(
    val text: String,
    val bold: Boolean = false,
    val muted: Boolean = false,
    val speakText: String? = null
)

private data class MdTableRow(
    val cells: List<MdTableCell>,
    val saveItem: UniversalSavedItem? = null,
    val rowSpeakText: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IrregularVerbDetailScreen(
    typeId: String,
    onNavigateToSearch: () -> Unit = {},
    onBackClick: () -> Unit
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val tts = remember { KoreanTTS(context) }
    DisposableEffect(Unit) {
        onDispose { tts.shutdown() }
    }

    var selectedTypeId by remember(typeId) { mutableStateOf(typeId) }
    val category = remember(selectedTypeId) {
        IrregularVerbsData.getCategoryById(selectedTypeId) ?: IrregularVerbsData.CATEGORIES.first()
    }

    val clipboardManager = LocalClipboardManager.current
    val chipRowState = rememberLazyListState()
    LaunchedEffect(selectedTypeId) {
        val idx = IrregularVerbsData.CATEGORIES.indexOfFirst { it.id == selectedTypeId }
        if (idx >= 0) chipRowState.animateScrollToItem(idx)
    }

    val listState = rememberPersistentLazyListState(
        key = "irr_detail_md_${category.id}",
        isReady = true,
        itemCount = 5
    )

    val verbColumns = remember {
        listOf(
            MdTableColumn("Base", 86.dp),
            MdTableColumn("Meaning", 162.dp),
            MdTableColumn("해요", 102.dp),
            MdTableColumn("합니다", 104.dp),
            MdTableColumn("해서", 96.dp),
            MdTableColumn("했어요", 102.dp),
            MdTableColumn("(으)ㄹ 거예요", 118.dp)
        )
    }
    val verbRows = remember(category) {
        category.verbs.map { v ->
            MdTableRow(
                cells = listOf(
                    MdTableCell(text = v.base, bold = true, speakText = v.base),
                    MdTableCell(text = v.meaning, muted = true),
                    MdTableCell(text = v.informal, bold = true, speakText = v.informal),
                    MdTableCell(text = v.formal, speakText = v.formal),
                    MdTableCell(text = v.cause, speakText = v.cause),
                    MdTableCell(text = v.past, speakText = v.past),
                    MdTableCell(text = v.future, speakText = v.future)
                ),
                saveItem = UniversalSavedItem(
                    id = "irr_verb:${v.base}",
                    sourceLabel = "Irregular Verb",
                    primaryKo = v.base,
                    meaningEn = "",
                    meaningNe = v.meaning,
                    extraNote = "${v.informal} · ${v.past} · ${v.future}",
                    speakText = v.base
                ),
                rowSpeakText = v.base
            )
        }
    }

    val exceptionColumns = remember {
        listOf(
            MdTableColumn("Base", 86.dp),
            MdTableColumn("Form", 96.dp),
            MdTableColumn("Meaning", 142.dp),
            MdTableColumn("Note", 280.dp)
        )
    }
    val exceptionRows = remember(category) {
        category.exceptions.map { ex: IrregularException ->
            MdTableRow(
                cells = listOf(
                    MdTableCell(text = ex.base, bold = true, speakText = ex.base),
                    MdTableCell(text = "→ ${ex.informal}", bold = true, speakText = ex.informal),
                    MdTableCell(text = ex.meaning, muted = true),
                    MdTableCell(text = ex.note, muted = true)
                ),
                rowSpeakText = ex.base
            )
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = category.koreanTitle,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = category.nepaliTitle,
                            fontSize = 11.5.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("irregular_detail_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val text = formatIrregularCategoryForClipboard(category)
                            clipboardManager.setText(AnnotatedString(text))
                            Toast.makeText(context, "Copied markdown table!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("copy_irregular_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy verbs",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = { tts.speak(category.koreanTitle) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("tts_type_title_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Pronounce Korean title",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

            // Quick-switch pill strip for all 7 irregular patterns
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface
            ) {
                LazyRow(
                    state = chipRowState,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(IrregularVerbsData.CATEGORIES, key = { it.id }) { item ->
                        val selected = item.id == category.id
                        val symbol = item.koreanTitle.substringBefore(" ")
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                )
                                .clickable { selectedTypeId = item.id }
                                .padding(horizontal = 14.dp)
                                .testTag("irregular_switch_${item.id}")
                        ) {
                            Text(
                                text = symbol,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 960.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Compact markdown rule document
                item(key = "md_rule_${category.id}") {
                    Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "md_rule_${category.id}")) {
                        IrregularMarkdownRuleSection(
                            category = category,
                            onSpeak = { tts.speak(it) }
                        )
                    }
                }

                // 2. Conjugation markdown table with horizontal scrollbar
                item(key = "verb_table_${category.id}") {
                    Column(
                        modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "verb_table_${category.id}"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Conjugation (${category.verbs.size})",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Swipe ↔ · tap word to hear",
                                fontSize = 11.sp,
                                color = MinimalTextMuted
                            )
                        }

                        GlobalSearchBarTrigger(
                            onClick = onNavigateToSearch,
                            placeholder = "Search all irregular verbs & grammar...",
                            testTag = "irregular_verbs_search_input"
                        )

                        SimpleMarkdownScrollTable(
                            columns = verbColumns,
                            rows = verbRows,
                            onSpeak = { tts.speak(it) },
                            testTag = "irregular_verb_md_table_${category.id}"
                        )
                    }
                }

                // 3. Exceptions markdown table
                if (category.exceptions.isNotEmpty()) {
                    item(key = "exceptions_${category.id}") {
                        Column(
                            modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "exceptions_${category.id}"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Exceptions (${category.exceptions.size})",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            SimpleMarkdownScrollTable(
                                columns = exceptionColumns,
                                rows = exceptionRows,
                                onSpeak = { tts.speak(it) },
                                testTag = "irregular_exception_md_table_${category.id}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleMarkdownScrollTable(
    columns: List<MdTableColumn>,
    rows: List<MdTableRow>,
    onSpeak: (String) -> Unit,
    testTag: String
) {
    val ext = LocalExtendedColors.current
    val hScroll = rememberScrollState()
    val onQuickSave = rememberQuickSaveHandler()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Scrollable grid with crisp markdown borders
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(hScroll)
            ) {
                Column {
                    // Header row
                    Row(
                        modifier = Modifier
                            .height(IntrinsicSize.Min)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        columns.forEachIndexed { cIdx, col ->
                            Box(
                                modifier = Modifier
                                    .width(col.width)
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = col.header,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (cIdx < columns.lastIndex) {
                                VerticalDivider(
                                    color = MinimalBorderSubtle,
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxHeight()
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                    // Compact single-line data rows
                    rows.forEachIndexed { rIdx, row ->
                        val rowBg = if (rIdx % 2 == 1) {
                            ext.alternatingRow
                        } else {
                            MaterialTheme.colorScheme.surface
                        }

                        Row(
                            modifier = Modifier
                                .height(IntrinsicSize.Min)
                                .background(rowBg)
                                .then(
                                    if (row.saveItem != null) {
                                        Modifier.quickSaveClickable(
                                            onClick = { row.rowSpeakText?.let(onSpeak) },
                                            onLongClick = { onQuickSave(row.saveItem) }
                                        )
                                    } else {
                                        Modifier
                                    }
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            columns.forEachIndexed { cIdx, col ->
                                val cell = row.cells.getOrNull(cIdx) ?: MdTableCell("")
                                Box(
                                    modifier = Modifier
                                        .width(col.width)
                                        .fillMaxHeight()
                                        .then(
                                            if (!cell.speakText.isNullOrBlank()) {
                                                Modifier.clickable { onSpeak(cell.speakText) }
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = cell.text,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (cell.bold) FontWeight.Bold else FontWeight.Normal,
                                        color = if (cell.muted) {
                                            MinimalTextSecondary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (cIdx < columns.lastIndex) {
                                    VerticalDivider(
                                        color = MinimalBorderSubtle.copy(alpha = 0.7f),
                                        thickness = 1.dp,
                                        modifier = Modifier.fillMaxHeight()
                                    )
                                }
                            }
                        }

                        if (rIdx < rows.lastIndex) {
                            HorizontalDivider(
                                color = MinimalBorderSubtle.copy(alpha = 0.7f),
                                thickness = 1.dp
                            )
                        }
                    }
                }
            }

            // Visible horizontal scroll bar indicator when table overflows horizontally
            if (hScroll.maxValue > 0) {
                HorizontalDivider(color = MinimalBorderSubtle.copy(alpha = 0.6f), thickness = 1.dp)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    val trackWidth = maxWidth
                    val totalContent = (hScroll.viewportSize + hScroll.maxValue).coerceAtLeast(1)
                    val thumbFraction = (hScroll.viewportSize.toFloat() / totalContent.toFloat())
                        .coerceIn(0.18f, 1f)
                    val thumbWidth = trackWidth * thumbFraction
                    val maxOffset = (trackWidth - thumbWidth).coerceAtLeast(0.dp)
                    val scrollFraction = (hScroll.value.toFloat() / hScroll.maxValue.toFloat())
                        .coerceIn(0f, 1f)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(x = maxOffset * scrollFraction)
                                .width(thumbWidth)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(2.dp))
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IrregularMarkdownRuleSection(
    category: IrregularVerbCategory,
    onSpeak: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left-accented markdown blockquote summary
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .clickable { onSpeak(category.shortExample.substringAfter("→ ").trim()) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = category.summaryRule,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = category.shortExample,
                    fontSize = 12.sp,
                    color = MinimalTextSecondary
                )
            }
        }

        Text(
            text = category.fullRuleNepali,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
        )

        if (category.whenChanges.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "When it changes",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                category.whenChanges.forEach { line ->
                    Text(
                        text = "• $line",
                        fontSize = 12.sp,
                        lineHeight = 17.5.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                    )
                }
            }
        }

        if (category.whenNotChanges.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "When it stays regular",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MinimalTextSecondary
                )
                category.whenNotChanges.forEach { line ->
                    Text(
                        text = "• $line",
                        fontSize = 12.sp,
                        lineHeight = 17.5.sp,
                        color = MinimalTextSecondary
                    )
                }
            }
        }

        if (category.steps.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Steps",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                category.steps.forEach { step ->
                    Text(
                        text = step,
                        fontSize = 12.sp,
                        lineHeight = 17.5.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                    )
                }
            }
        }

        if (category.examplesExplained.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Examples",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                category.examplesExplained.forEach { ex ->
                    Text(
                        text = "• $ex",
                        fontSize = 12.sp,
                        lineHeight = 17.5.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .clickable {
                                val head = ex.substringBefore(":").substringBefore("(").trim()
                                if (head.isNotEmpty()) onSpeak(head)
                            }
                            .padding(vertical = 1.dp)
                    )
                }
            }
        }

        if (category.notes.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Notes",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MinimalTextSecondary
                )
                category.notes.forEach { note ->
                    Text(
                        text = "– $note",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MinimalTextMuted
                    )
                }
            }
        }
    }
}

private fun formatIrregularCategoryForClipboard(category: IrregularVerbCategory): String {
    val sb = StringBuilder()
    sb.append("# ${category.koreanTitle} — ${category.nepaliTitle}\n")
    sb.append("${category.summaryRule}\n\n")
    sb.append("${category.fullRuleNepali}\n\n")
    if (category.whenChanges.isNotEmpty()) {
        sb.append("## Changes\n")
        category.whenChanges.forEach { sb.append("- $it\n") }
        sb.append("\n")
    }
    if (category.whenNotChanges.isNotEmpty()) {
        sb.append("## Stays Regular\n")
        category.whenNotChanges.forEach { sb.append("- $it\n") }
        sb.append("\n")
    }
    sb.append("## Verbs\n")
    sb.append("| Base | Meaning | 해요 | 합니다 | 해서 | 했어요 | (으)ㄹ 거예요 |\n")
    sb.append("|---|---|---|---|---|---|---|\n")
    category.verbs.forEach { v ->
        sb.append("| ${v.base} | ${v.meaning} | ${v.informal} | ${v.formal} | ${v.cause} | ${v.past} | ${v.future} |\n")
    }
    if (category.exceptions.isNotEmpty()) {
        sb.append("\n## Exceptions\n")
        category.exceptions.forEach { ex ->
            sb.append("- **${ex.base}** (${ex.meaning}) → ${ex.informal} — ${ex.note}\n")
        }
    }
    return sb.toString().trimEnd()
}
