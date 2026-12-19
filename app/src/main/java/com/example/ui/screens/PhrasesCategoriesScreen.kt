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

    var selectedTab by remember {
        mutableIntStateOf(
            StudyProgressStore.getInt(context, "korean_phrases_tab", 0).coerceIn(0, 1)
        )
    }

    val lastSurvivalIdx = StudyProgressStore.getInt(context, "survival_last_cat_idx", -1)
    val resumeCategory = survivalCategories.getOrNull(lastSurvivalIdx)

    var passwordDialogCategory by remember { mutableStateOf<PhraseCategory?>(null) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val situationsListState = rememberPersistentLazyListState(
        key = "korean_phrases_situations_list",
        isReady = survivalCategories.isNotEmpty(),
        itemCount = survivalCategories.size + 1
    )
    val topicsListState = rememberPersistentLazyListState(
        key = "korean_phrases_topics_list",
        isReady = topicCategories.isNotEmpty(),
        itemCount = topicCategories.size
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
                    if (selectedTab == 0) onStartSurvivalFlashcards() else onStartAllFlashcards()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("phrases_flashcard_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Style,
                    contentDescription = if (selectedTab == 0) "Practice situation flashcards" else "Practice topic flashcards",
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

        // Clean 2-tab pill switcher: Situations (14) | Topics (57)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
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
                    val tabs = listOf(
                        "Situations (${survivalCategories.size})",
                        "Topics (${topicCategories.size})"
                    )
                    tabs.forEachIndexed { idx, label ->
                        val isSelected = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surface
                                )
                                .clickable {
                                    selectedTab = idx
                                    StudyProgressStore.putInt(context, "korean_phrases_tab", idx)
                                }
                                .testTag(if (idx == 0) "phrases_tab_situations" else "phrases_tab_topics"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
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
                    state = situationsListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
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

                    items(survivalCategories, key = { it.id }) { category ->
                        SituationCategoryRow(
                            category = category,
                            onClick = { onSelectSurvivalCategory(category.index) }
                        )
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                    }
                }
            } else {
                LazyColumn(
                    state = topicsListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    items(topicCategories, key = { it.filename }) { cat ->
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
            .padding(horizontal = 18.dp, vertical = 15.dp)
            .testTag("survival_row_${category.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MinimalBorder)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = category.badge,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = category.title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${category.subtitle} · ${category.totalItems}",
                fontSize = 12.5.sp,
                color = MinimalTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
            .padding(horizontal = 18.dp, vertical = 15.dp)
            .testTag("phrase_category_${category.filename}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = category.title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${category.itemCount} phrases",
                fontSize = 12.5.sp,
                color = MinimalTextSecondary,
                maxLines = 1
            )
        }

        if (category.isBadWords) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Password protected",
                tint = MinimalTextMuted,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(16.dp)
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MinimalTextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}
