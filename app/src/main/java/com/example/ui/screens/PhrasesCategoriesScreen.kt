package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudyProgressStore
import com.example.data.SurvivalGuideCategory
import com.example.data.SurvivalGuidesRepository
import com.example.model.PhraseCategory
import com.example.ui.GrammarViewModel
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun PhrasesCategoriesScreen(
    viewModel: GrammarViewModel,
    onSelectCategory: (String) -> Unit,
    onSelectSurvivalCategory: (Int) -> Unit = {},
    onStartAllFlashcards: () -> Unit,
    onStartSurvivalFlashcards: () -> Unit = onStartAllFlashcards,
    onNavigateToSearch: () -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val topicCategories = remember { viewModel.getPhraseCategories() }
    val survivalCategories = remember { SurvivalGuidesRepository.loadCategories(context) }

    var selectedTab by rememberNavState("phrases_selected_tab") { 0 }

    val lastSurvivalIdx = StudyProgressStore.getInt(context, "survival_last_cat_idx", -1)
    val resumeCategory = survivalCategories.getOrNull(lastSurvivalIdx)

    var passwordDialogCategory by remember { mutableStateOf<PhraseCategory?>(null) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val situationsListState = rememberPersistentLazyListState(
        key = "korean_phrases_situations_list",
        isReady = survivalCategories.isNotEmpty(),
        itemCount = survivalCategories.size + 2
    )
    val topicsListState = rememberPersistentLazyListState(
        key = "korean_phrases_topics_list",
        isReady = topicCategories.isNotEmpty(),
        itemCount = topicCategories.size + 1
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Korean Phrases",
            onBackClick = onBackClick,
            backTestTag = "phrases_back_btn"
        ) {
            IconButton(
                onClick = {
                    if (selectedTab == 0) onStartAllFlashcards() else onStartSurvivalFlashcards()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("phrases_flashcard_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Style,
                    contentDescription = if (selectedTab == 0) "Practice topic flashcards" else "Practice situation flashcards",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("phrases_search_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search Korean Phrases",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // Clean 2-tab pill switcher: Topics (left, default) | Situations (right)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MinimalBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabs = listOf("Topics", "Situations")
                    tabs.forEachIndexed { idx, label ->
                        val isSelected = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surface
                                )
                                .clickable {
                                    selectedTab = idx
                                }
                                .testTag(if (idx == 0) "phrases_tab_topics" else "phrases_tab_situations"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (selectedTab == 0) {
                LazyColumn(
                    state = topicsListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "phrases_topics_intro") {
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(topicsListState, "phrases_topics_intro")) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "अभिवादन, यात्रा, काम, स्वास्थ्य, किनमेल, भावना र दैनिक कुराकानीका विषयअनुसार (Topics) छानिएका अति उपयोगी कोरियाली वाक्यांशहरू यहाँ छन्। कुनै वाक्यमा थिचेर सही कोरियाली उच्चारण सुन्न सक्नुहुन्छ, र लामो समय थिचेर Saved मा राख्न मिल्छ।",
                                    examples = listOf(
                                        SectionIntroExample("안녕하세요 / 감사합니다", "नमस्ते / धन्यवाद (दैनिक अभिवादन — Greetings)।"),
                                        SectionIntroExample("수고하셨습니다", "धेरै मिहिनेत गर्नुभयो (काम सकेपछि सहकर्मीलाई भनिने)।"),
                                        SectionIntroExample("괜찮아요, 걱정하지 마세요.", "ठीक छ, चिन्ता नगर्नुहोस् (Reassurance)।"),
                                        SectionIntroExample("다시 한번 말씀해 주세요.", "कृपया फेरि एकपटक भन्नुहोस् (Asking to repeat)।")
                                    ),
                                    testTag = "phrases_topics_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                        }
                    }

                    items(topicCategories, key = { it.filename }) { cat ->
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(topicsListState, cat.filename)) {
                            TopicCategoryRow(
                                category = cat,
                                onClick = {
                                    if (cat.isBadWords) {
                                        passwordDialogCategory = cat
                                        passwordInput = ""
                                        passwordError = false
                                    } else {
                                        onSelectCategory(cat.filename)
                                    }
                                }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = situationsListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "phrases_situations_intro") {
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(situationsListState, "phrases_situations_intro")) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "कोरियामा बस्दा वा घुम्दा पसल, रेस्टुरेन्ट, अस्पताल, बैंक, फ्याक्ट्री, ट्याक्सी वा आपत्कालीन अवस्था (Real-life Situations) मा तुरुन्तै बोल्न मिल्ने तयार कोरियाली वाक्यहरू यहाँ छन्। कुन ठाउँमा के बोल्ने भनेर परिस्थितिअनुसार खोजेर प्रयोग गर्नुहोस्।",
                                    examples = listOf(
                                        SectionIntroExample("이거 얼마예요?", "यो कति पर्छ? (पसल / किनमेल — Shopping)।"),
                                        SectionIntroExample("여기 주문할게요.", "यहाँ अर्डर दिन्छु (रेस्टुरेन्ट — Ordering food)।"),
                                        SectionIntroExample("배가 아파요. 약을 주세요.", "पेट दुखेको छ, औषधि दिनुहोस् (अस्पताल/फार्मेसी)।"),
                                        SectionIntroExample("도와주세요! 경찰 불러 주세요.", "मद्दत गर्नुहोस्! प्रहरी बोलाउनुहोस् (आकस्मिक अवस्था)।")
                                    ),
                                    testTag = "phrases_situations_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                        }
                    }

                    if (resumeCategory != null) {
                        item(key = "survival_resume") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(situationsListState, "survival_resume")
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectSurvivalCategory(resumeCategory.index) }
                                    .testTag("survival_resume_btn")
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
                                            text = "Continue · ${resumeCategory.badge}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = resumeCategory.title,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 20.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 2,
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

                    items(survivalCategories, key = { it.id }) { category ->
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(situationsListState, category.id)) {
                            SituationCategoryRow(
                                category = category,
                                onClick = { onSelectSurvivalCategory(category.index) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                        }
                    }
                }
            }
        }
    }

    if (passwordDialogCategory != null) {
        AlertDialog(
            onDismissRequest = {
                passwordDialogCategory = null
                passwordInput = ""
                passwordError = false
            },
            title = {
                Text(
                    text = "Password",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = {
                        passwordInput = it
                        passwordError = false
                    },
                    placeholder = { Text("Password...") },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password"
                            )
                        }
                    },
                    isError = passwordError,
                    supportingText = {
                        if (passwordError) {
                            Text(
                                text = "Incorrect password!",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (passwordInput.trim() == "shibal") {
                            val catToOpen = passwordDialogCategory
                            passwordDialogCategory = null
                            passwordInput = ""
                            passwordError = false
                            if (catToOpen != null) {
                                onSelectCategory(catToOpen.filename)
                            }
                        } else {
                            passwordError = true
                        }
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        passwordDialogCategory = null
                        passwordInput = ""
                        passwordError = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SituationCategoryRow(
    category: SurvivalGuideCategory,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 20.dp)
            .testTag("survival_row_${category.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MinimalBorder)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Text(
                    text = category.badge,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = category.title,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (category.subtitle.isNotBlank()) {
                Text(
                    text = category.subtitle,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = MinimalTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MinimalTextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun TopicCategoryRow(
    category: PhraseCategory,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 22.dp)
            .testTag("phrase_category_${category.filename}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = category.title,
            fontSize = 16.5.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 22.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (category.isBadWords) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Password protected",
                tint = MinimalTextMuted,
                modifier = Modifier
                    .padding(start = 8.dp, end = 6.dp)
                    .size(16.dp)
            )
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MinimalTextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}
