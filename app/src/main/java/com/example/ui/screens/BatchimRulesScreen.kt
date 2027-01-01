package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BatchimData
import com.example.data.StudyProgressStore
import com.example.model.BatchimRule
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun BatchimRulesScreen(
    onSelectRule: (String) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val rules = BatchimData.rules
    val lastRuleId = StudyProgressStore.getString(context, "batchim_last_rule_id", "")
    val resumeRule = rules.firstOrNull { it.id == lastRuleId }
    val listState = rememberPersistentLazyListState(
        key = "batchim_rules_list",
        isReady = true,
        itemCount = rules.size + 2
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Batchim Rules",
            onBackClick = onBackClick,
            backTestTag = "batchim_back_btn"
        ) {
            IconButton(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("batchim_search_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                item(key = "batchim_intro") {
                    SectionIntroCard(
                        spec = SectionIntroSpec(
                            summaryNepali = "कोरियाली अक्षरको तल झुन्डिएर आउने अन्तिम व्यञ्जन (Final Consonant) लाई Batchim (받침) भनिन्छ। लेखाइमा धेरैवटा व्यञ्जन आए पनि उच्चारण गर्दा जम्मा ७ वटा आधारभूत ध्वनि (ㄱ, ㄴ, ㄷ, ㄹ, ㅁ, ㅂ, ㅇ) मा बदलिन्छन्। साथै पछाडि स्वर वा अर्को व्यञ्जन आउँदा आवाज कसरी जोडिन्छ वा फेरिन्छ (Liaison, Nasalization, Tensification) भन्ने पूरा नियम यहाँ उदाहरणसहित छ।",
                            examples = listOf(
                                SectionIntroExample("박 / 밖 / 부엌 → [박]", "ㄱ, ㄲ, ㅋ तीनवटै batchim को अन्त्यमा 'क' उच्चारण हुन्छ।"),
                                SectionIntroExample("꽃 / 옷 / 낮 → [꼳 / 옫 / 낟]", "ㅊ, ㅅ, ㅈ अन्त्यमा आउँदा 'त/द' (ㄷ) जस्तो सुनिन्छ।"),
                                SectionIntroExample("한국어 → [한구거]", "पछाडि 'ㅇ' स्वर आए batchim माथि सरेर जोडिन्छ (Liaison)।"),
                                SectionIntroExample("먹습니다 → [먹씀니다]", "ㄱ पछि ㅅ कडा भएर र ㅂ पछि ㄴ नाकबाट 'ㅁ' सुनिन्छ (Nasalization)।")
                            ),
                            testTag = "batchim_intro_card"
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }

                if (resumeRule != null) {
                    item(key = "batchim_resume") {
                        val resumeInteraction = remember { MutableInteractionSource() }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .pressScale(resumeInteraction, pressedScale = 0.945f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(
                                    interactionSource = resumeInteraction,
                                    indication = LocalIndication.current
                                ) { onSelectRule(resumeRule.id) }
                                .testTag("batchim_resume_btn")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Continue · ${resumeRule.koreanBadge.ifBlank { "Rule ${resumeRule.ruleNumber}" }}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = resumeRule.title,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Continue reading",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                itemsIndexed(rules, key = { _, it -> it.id }) { index, rule ->
                    BatchimRuleRow(
                        rule = rule,
                        colorIndex = index,
                        onClick = { onSelectRule(rule.id) },
                        modifier = Modifier
                            .depthScrollEffect(listState, rule.id)
                            .subtleScrollSpring(key = "batchim_${rule.id}")
                    )
                    if (!(LocalExtendedColors.current.solidColorfulButtons && LocalExtendedColors.current.isMulticolor)) {
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchimRuleRow(
    rule: BatchimRule,
    colorIndex: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    val isSolid = ext.solidColorfulButtons && ext.isMulticolor
    val rowBg = if (isSolid) {
        ext.cardSurfaceFor(colorIndex, MaterialTheme.colorScheme.surface)
    } else {
        ext.listRowTintFor(colorIndex, MaterialTheme.colorScheme.surface)
    }
    val badgeBg = if (isSolid) {
        ext.circleBgFor(colorIndex, MaterialTheme.colorScheme.surfaceVariant)
    } else if (ext.isMulticolor) {
        ext.pillBgFor(colorIndex, MaterialTheme.colorScheme.surfaceVariant)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeText = if (isSolid) {
        ext.circleTextFor(colorIndex, MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.surfaceVariant)
    } else if (ext.isMulticolor) {
        ext.textAccentFor(colorIndex, MaterialTheme.colorScheme.onSurface)
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val titleColor = if (isSolid) ext.cardContentFor(colorIndex, MaterialTheme.colorScheme.onSurface) else MaterialTheme.colorScheme.onSurface
    val summaryColor = if (isSolid) ext.cardSecondaryContentFor(colorIndex, MinimalTextSecondary) else MinimalTextSecondary
    val iconColor = if (isSolid) ext.cardIconFor(colorIndex, MinimalTextMuted) else ext.iconAccentFor(colorIndex, MinimalTextMuted)

    if (isSolid) {
        val rowInteraction = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick,
            interactionSource = rowInteraction,
            shape = RoundedCornerShape(14.dp),
            color = rowBg,
            border = BorderStroke(1.dp, ext.cardBorderFor(colorIndex, MinimalBorderSubtle)),
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 5.dp)
                .pressScale(rowInteraction, pressedScale = 0.95f)
                .testTag("batchim_row_${rule.id}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg,
                    border = BorderStroke(1.dp, ext.circleBorderFor(colorIndex, MinimalBorder))
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = rule.koreanBadge.ifBlank { "${rule.ruleNumber}" },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeText
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = rule.title,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = titleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = rule.summary,
                        fontSize = 13.sp,
                        color = summaryColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        return
    }

    val rowInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(rowInteraction, pressedScale = 0.955f)
            .background(rowBg)
            .clickable(
                interactionSource = rowInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("batchim_row_${rule.id}"),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = badgeBg,
            border = BorderStroke(1.dp, ext.cardBorderFor(colorIndex, MinimalBorder))
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = rule.koreanBadge.ifBlank { "${rule.ruleNumber}" },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeText
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = rule.title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = rule.summary,
                fontSize = 13.sp,
                color = summaryColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(20.dp)
        )
    }
}
