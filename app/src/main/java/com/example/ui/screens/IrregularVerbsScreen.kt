package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IrregularVerbsData
import com.example.data.StudyProgressStore
import com.example.model.IrregularVerbCategory
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IrregularVerbsScreen(
    onSelectCategory: (String) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var isBasicsExpanded by remember {
        mutableStateOf(StudyProgressStore.getBoolean(context, "irr_basics_expanded", false))
    }
    val listState = rememberPersistentLazyListState(
        key = "irr_verbs_list_v2",
        isReady = true,
        itemCount = 5
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "불규칙 동사",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("irregular_verbs_back_btn")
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
                        onClick = onNavigateToSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("irregular_verbs_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface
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

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 780.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Concise markdown-style overview & collapsible basics
                item(key = "irr_intro") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollEffect(listState, "irr_intro")
                            .subtleScrollSpring(key = "irr_intro"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = IrregularVerbsData.OVERVIEW_PART1_DESC,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                        )

                        IrregularBasicsAccordion(
                            expanded = isBasicsExpanded,
                            onToggle = {
                                isBasicsExpanded = !isBasicsExpanded
                                StudyProgressStore.putBoolean(context, "irr_basics_expanded", isBasicsExpanded)
                            }
                        )
                    }
                }

                // Single clean table of all 7 irregular patterns (no duplication!)
                item(key = "irr_types_table") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollEffect(listState, "irr_types_table")
                            .subtleScrollSpring(key = "irr_types_table"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "7 Types · 불규칙 7가지",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${IrregularVerbsData.CATEGORIES.sumOf { it.verbs.size }} verbs · ${IrregularVerbsData.CATEGORIES.sumOf { it.exceptions.size }} notes",
                                fontSize = 11.5.sp,
                                color = MinimalTextSecondary
                            )
                        }

                        IrregularTypesCompactTable(
                            categories = IrregularVerbsData.CATEGORIES,
                            onSelectCategory = onSelectCategory
                        )
                    }
                }

                // Quick-glance trigger cheat sheet (markdown comparison matrix)
                item(key = "irr_cheat_sheet") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollEffect(listState, "irr_cheat_sheet")
                            .subtleScrollSpring(key = "irr_cheat_sheet")
                    ) {
                        IrregularQuickCheatSheet(onSelectCategory = onSelectCategory)
                    }
                }
            }
        }
    }
}

@Composable
internal fun IrregularBasicsAccordion(
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val accordionInteraction = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(accordionInteraction, pressedScale = 0.955f),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable(
                        interactionSource = accordionInteraction,
                        indication = LocalIndication.current,
                        onClick = onToggle
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("irregular_verbs_basics_card"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "3 Basic Rules · Stem · 아/어 · ㅂ/습니다",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse basic rules" else "Expand basic rules",
                    tint = MinimalTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
            ) {
                Column {
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                    IrregularVerbsData.BASICS.forEachIndexed { index, (ruleTitle, ruleDesc) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = ruleTitle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = ruleDesc,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = MinimalTextSecondary
                            )
                        }
                        if (index < IrregularVerbsData.BASICS.lastIndex) {
                            HorizontalDivider(
                                color = MinimalBorderSubtle.copy(alpha = 0.65f),
                                thickness = 1.dp,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun IrregularTypesCompactTable(
    categories: List<IrregularVerbCategory>,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    if (ext.solidColorfulButtons && ext.isMulticolor) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.forEachIndexed { index, category ->
                val symbol = category.koreanTitle.substringBefore(" ")
                val cardBg = ext.cardSurfaceFor(index, MaterialTheme.colorScheme.surface)
                val contentFg = ext.cardContentFor(index, MaterialTheme.colorScheme.onSurface)
                val subFg = ext.cardSecondaryContentFor(index, MinimalTextSecondary)
                val itemInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = { onSelectCategory(category.id) },
                    interactionSource = itemInteraction,
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, ext.cardBorderFor(index, MinimalBorderSubtle)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressScale(itemInteraction, pressedScale = 0.95f)
                        .testTag("irregular_card_${category.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 60.dp)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ext.circleBgFor(index, MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = symbol,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ext.circleTextFor(index, MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.surfaceVariant)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = category.koreanTitle,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = contentFg
                                )
                                Text(
                                    text = "· ${category.verbs.size}",
                                    fontSize = 12.sp,
                                    color = subFg
                                )
                            }
                            Text(
                                text = category.summaryRule,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                color = subFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = category.shortExample,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = contentFg.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open ${category.koreanTitle}",
                            tint = ext.cardIconFor(index, MinimalTextMuted),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        return
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle)
    ) {
        Column {
            categories.forEachIndexed { index, category ->
                val symbol = category.koreanTitle.substringBefore(" ")
                val rowInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressScale(rowInteraction, pressedScale = 0.95f)
                        .background(ext.listRowTintFor(index, MaterialTheme.colorScheme.surface))
                        .defaultMinSize(minHeight = 60.dp)
                        .clickable(
                            interactionSource = rowInteraction,
                            indication = LocalIndication.current
                        ) { onSelectCategory(category.id) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("irregular_card_${category.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (ext.isMulticolor) ext.circleBgFor(index, MaterialTheme.colorScheme.surfaceVariant) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = symbol,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (ext.isMulticolor) ext.circleTextFor(index, MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.surfaceVariant) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = category.koreanTitle,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "· ${category.verbs.size}",
                                fontSize = 12.sp,
                                color = MinimalTextMuted
                            )
                        }
                        Text(
                            text = category.summaryRule,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = category.shortExample,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open ${category.koreanTitle}",
                        tint = ext.iconAccentFor(index, MinimalTextMuted),
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (index < categories.lastIndex) {
                    HorizontalDivider(
                        color = ext.cardBorderFor(index, MinimalBorderSubtle),
                        thickness = 1.dp,
                        modifier = Modifier.padding(start = 64.dp, end = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IrregularQuickCheatSheet(
    onSelectCategory: (String) -> Unit
) {
    val rows = remember {
        listOf(
            Triple("eu", "ㅡ", "아/어 → ㅡ झर्छ"),
            Triple("rieul", "ㄹ", "ㄴ/ㅂ/ㅅ → ㄹ झर्छ"),
            Triple("digeut", "ㄷ", "स्वर → ㄷ→ㄹ"),
            Triple("bieup", "ㅂ", "स्वर → ㅂ→우 (돕/곱→오)"),
            Triple("reu", "르", "아/어 → ㄹ + 라/러"),
            Triple("hieut", "ㅎ", "아/어 → ㅎ झर्छ, ㅐ/ㅒ"),
            Triple("siot", "ㅅ", "स्वर → ㅅ झर्छ (जोडिँदैन)")
        )
    }

    val ext = LocalExtendedColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Quick Trigger Sheet",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MinimalBorderSubtle)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Type",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .width(48.dp)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                    VerticalDivider(color = MinimalBorderSubtle, thickness = 1.dp, modifier = Modifier.fillMaxHeight())
                    Text(
                        text = "Trigger → Change",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                    VerticalDivider(color = MinimalBorderSubtle, thickness = 1.dp, modifier = Modifier.fillMaxHeight())
                    Text(
                        text = "Example",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .width(88.dp)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
                HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                rows.forEachIndexed { idx, (id, symbol, triggerRule) ->
                    val example = IrregularVerbsData.getCategoryById(id)?.shortExample.orEmpty()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .background(if (idx % 2 == 1) ext.alternatingRow else MaterialTheme.colorScheme.surface)
                            .clickable { onSelectCategory(id) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = symbol,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .width(48.dp)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                        VerticalDivider(
                            color = MinimalBorderSubtle.copy(alpha = 0.7f),
                            thickness = 1.dp,
                            modifier = Modifier.fillMaxHeight()
                        )
                        Text(
                            text = triggerRule,
                            fontSize = 12.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                        VerticalDivider(
                            color = MinimalBorderSubtle.copy(alpha = 0.7f),
                            thickness = 1.dp,
                            modifier = Modifier.fillMaxHeight()
                        )
                        Text(
                            text = example.substringAfter("→ ").trim(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .width(88.dp)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                    if (idx < rows.lastIndex) {
                        HorizontalDivider(
                            color = MinimalBorderSubtle.copy(alpha = 0.7f),
                            thickness = 1.dp
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Tip: नियमित (ㅂ/습니다, -고, -지만) जस्ता व्यञ्जन प्रत्ययमा ㅡ, ㄷ, ㅂ, 르, ㅎ, ㅅ प्रायः बदलिँदैनन्; तर ㄹ चाहिँ ㄴ/ㅂ/ㅅ अगाडि झर्छ।",
            fontSize = 11.5.sp,
            lineHeight = 16.5.sp,
            color = MinimalTextMuted
        )
    }
}
