package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.HideImage
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppBrandingStore
import com.example.data.AppLogoOption
import com.example.data.SplashIconMode
import com.example.data.SplashIconOption
import com.example.data.SplashSceneOption
import com.example.data.WallpaperCategory
import com.example.data.WallpaperRepository
import com.example.data.WallpaperThemes
import com.example.ui.components.WallpaperBackground
import com.example.ui.components.pressScale
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed class SplashSceneGridItem {
    data object UploadGallery : SplashSceneGridItem()
    data class Scene(val scene: SplashSceneOption) : SplashSceneGridItem()
}

@Composable
fun LogoAndSplashScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(context) { AppBrandingStore.init(context) }

    val selectedLogoId by AppBrandingStore.selectedLogoId.collectAsStateWithLifecycle()
    val selectedSceneId by AppBrandingStore.selectedSplashSceneId.collectAsStateWithLifecycle()
    val selectedIconId by AppBrandingStore.selectedSplashIconId.collectAsStateWithLifecycle()

    var showFullPreview by remember { mutableStateOf(false) }
    var selectedSceneCategory by remember { mutableStateOf(WallpaperCategory.ALL) }
    var hasCustomPhoto by remember { mutableStateOf(WallpaperRepository.hasCustomBackground(context)) }
    var customBgVersion by remember { mutableLongStateOf(WallpaperRepository.getCustomBackgroundVersion(context)) }
    var isImportingPhoto by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isImportingPhoto = true
        scope.launch {
            val saved = withContext(Dispatchers.IO) {
                WallpaperRepository.saveCustomBackgroundFromUri(
                    context = context,
                    uri = uri,
                    selectWallpaperTheme = false
                )
            }
            isImportingPhoto = false
            if (saved) {
                hasCustomPhoto = true
                customBgVersion = WallpaperRepository.getCustomBackgroundVersion(context)
                AppBrandingStore.selectSplashScene(context, WallpaperThemes.CUSTOM_THEME_ID)
                Toast.makeText(context, "Splash background photo updated", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Could not load that image. Please try another.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun launchGalleryPicker() {
        if (!isImportingPhoto) {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }

    BackHandler(enabled = showFullPreview) { showFullPreview = false }
    BackHandler(enabled = !showFullPreview) { onBackClick() }

    val activeLogo = AppBrandingStore.logoById(selectedLogoId)
    val activeScene = remember(selectedSceneId, customBgVersion, hasCustomPhoto) {
        AppBrandingStore.resolveScene(context, selectedSceneId)
    }
    val activeSplashLogo = AppBrandingStore.resolveSplashLogo(selectedLogoId, selectedIconId)
    val ext = LocalExtendedColors.current

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding()
        ) {
            MinimalOthersTopBar(
                title = "Logo & Splash",
                onBackClick = onBackClick,
                backTestTag = "logo_splash_back_btn"
            )

            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                val contentWidth = maxWidth.coerceAtMost(760.dp)
                val logoColumns = if (contentWidth >= 560.dp) 6 else 4
                val sceneColumns = if (contentWidth >= 560.dp) 4 else 3

                val sceneItems = remember(selectedSceneCategory, hasCustomPhoto, customBgVersion) {
                    buildList<SplashSceneGridItem> {
                        if (selectedSceneCategory == WallpaperCategory.ALL ||
                            selectedSceneCategory == WallpaperCategory.PHOTOS
                        ) {
                            add(SplashSceneGridItem.UploadGallery)
                            if (hasCustomPhoto) {
                                add(
                                    SplashSceneGridItem.Scene(
                                        AppBrandingStore.resolveScene(context, WallpaperThemes.CUSTOM_THEME_ID)
                                    )
                                )
                            }
                        }
                        val filtered = if (selectedSceneCategory == WallpaperCategory.ALL) {
                            AppBrandingStore.splashSceneOptions
                        } else {
                            AppBrandingStore.splashSceneOptions.filter { it.category == selectedSceneCategory }
                        }
                        filtered.forEach { add(SplashSceneGridItem.Scene(it)) }
                    }
                }
                val sceneRows = remember(sceneItems, sceneColumns) {
                    sceneItems.chunked(sceneColumns)
                }
                val totalStyleCount = AppBrandingStore.splashSceneOptions.size + if (hasCustomPhoto) 1 else 0

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .testTag("logo_splash_scroll_list"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Live Combined Preview Card
                    item(key = "preview_card") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MinimalBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Mini live splash preview frame
                                MiniSplashPreviewCard(
                                    scene = activeScene,
                                    customBgVersion = customBgVersion,
                                    splashLogo = activeSplashLogo,
                                    isMinimalTheme = activeScene.id == "minimal_theme",
                                    isDarkTheme = ext.isDark,
                                    modifier = Modifier
                                        .width(86.dp)
                                        .height(142.dp)
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AppLogoBadge(
                                            logo = activeLogo,
                                            size = 44.dp,
                                            cornerRadius = 11.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = activeLogo.title,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Splash: ${activeScene.title}",
                                                fontSize = 12.sp,
                                                color = MinimalTextMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Home-screen icon updates a few seconds after choosing a logo.",
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                        color = MinimalTextMuted
                                    )

                                    Button(
                                        onClick = { showFullPreview = true },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("preview_splash_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Preview Splash",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "spacer_after_preview") {
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    // Section 1: App Logos (18 real switchable launcher icons)
                    item(key = "section_app_logos") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeading(
                                title = "App Logo",
                                countLabel = "${AppBrandingStore.logoOptions.size} icons"
                            )
                            val rows = remember(logoColumns) {
                                AppBrandingStore.logoOptions.chunked(logoColumns)
                            }
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEach { option ->
                                        LogoGridTile(
                                            option = option,
                                            selected = option.id == selectedLogoId,
                                            onClick = {
                                                AppBrandingStore.selectLogo(context, option.id)
                                                Toast.makeText(
                                                    context,
                                                    "App logo set to ${option.title}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(logoColumns - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    item(key = "spacer_after_logos") {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Section 2: Splash Screen Center Icon (20 options)
                    item(key = "section_splash_icons") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeading(
                                title = "Splash Screen Icon",
                                countLabel = "${AppBrandingStore.splashIconOptions.size} options"
                            )
                            val rows = remember(logoColumns) {
                                AppBrandingStore.splashIconOptions.chunked(logoColumns)
                            }
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEach { iconOpt ->
                                        SplashIconGridTile(
                                            option = iconOpt,
                                            activeLogo = activeLogo,
                                            selected = iconOpt.id == selectedIconId,
                                            onClick = {
                                                AppBrandingStore.selectSplashIcon(context, iconOpt.id)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(logoColumns - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    item(key = "spacer_after_icons") {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Section 3: Splash Screen Background (Signature scenes + All 40 Wallpapers + My Photo)
                    item(key = "section_splash_scenes_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Splash Background",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$totalStyleCount styles & wallpapers",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MinimalTextMuted
                                )
                            }
                            TextButton(
                                onClick = { launchGalleryPicker() },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("splash_gallery_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (hasCustomPhoto) "Change photo" else "From gallery",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    item(key = "section_splash_scenes_cats") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(WallpaperCategory.entries, key = { it.name }) { cat ->
                                val isCatSelected = cat == selectedSceneCategory
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = if (isCatSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (isCatSelected) MaterialTheme.colorScheme.primary else MinimalBorder
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(100.dp))
                                        .clickable { selectedSceneCategory = cat }
                                        .testTag("splash_scene_cat_${cat.name.lowercase()}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    ) {
                                        Text(
                                            text = cat.label,
                                            fontSize = 13.sp,
                                            fontWeight = if (isCatSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (isCatSelected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(
                        items = sceneRows,
                        key = { row ->
                            row.joinToString("_") { item ->
                                when (item) {
                                    SplashSceneGridItem.UploadGallery -> "upload"
                                    is SplashSceneGridItem.Scene -> item.scene.id
                                }
                            }
                        }
                    ) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { gridItem ->
                                when (gridItem) {
                                    SplashSceneGridItem.UploadGallery -> SplashGalleryUploadTile(
                                        isLoading = isImportingPhoto,
                                        onClick = { launchGalleryPicker() },
                                        modifier = Modifier.weight(1f)
                                    )
                                    is SplashSceneGridItem.Scene -> SplashSceneTile(
                                        scene = gridItem.scene,
                                        customBgVersion = customBgVersion,
                                        selected = gridItem.scene.id == selectedSceneId,
                                        onClick = {
                                            AppBrandingStore.selectSplashScene(context, gridItem.scene.id)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            repeat(sceneColumns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    item(key = "bottom_pad") {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        // Full-screen interactive splash preview overlay
        AnimatedVisibility(
            visible = showFullPreview,
            enter = fadeIn(tween(220)) + scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f)
            ),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.96f, animationSpec = tween(180))
        ) {
            SplashScreen(
                onFinishSplash = { showFullPreview = false },
                durationMs = 1350L,
                previewLogoId = selectedLogoId,
                previewSceneId = selectedSceneId,
                previewIconId = selectedIconId,
                modifier = Modifier.clickable { showFullPreview = false }
            )
        }
    }
}

@Composable
private fun SectionHeading(
    title: String,
    countLabel: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = countLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MinimalTextMuted
        )
    }
}

@Composable
private fun LogoGridTile(
    option: AppLogoOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileInteraction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MinimalBorder
        ),
        modifier = modifier
            .pressScale(tileInteraction, pressedScale = 0.955f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = tileInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("logo_option_${option.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                AppLogoBadge(
                    logo = option,
                    size = 50.dp,
                    cornerRadius = 13.dp
                )
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
            Text(
                text = option.title,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SplashIconGridTile(
    option: SplashIconOption,
    activeLogo: AppLogoOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileInteraction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MinimalBorder
        ),
        modifier = modifier
            .pressScale(tileInteraction, pressedScale = 0.955f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = tileInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("splash_icon_option_${option.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                when (option.mode) {
                    SplashIconMode.MATCH_LOGO -> {
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Link,
                                    contentDescription = "Match app logo",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                    SplashIconMode.NONE -> {
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.HideImage,
                                    contentDescription = "No splash icon",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                    SplashIconMode.FIXED_LOGO -> {
                        val logo = AppBrandingStore.logoById(option.logoId ?: activeLogo.id)
                        AppLogoBadge(
                            logo = logo,
                            size = 46.dp,
                            cornerRadius = 12.dp
                        )
                    }
                }
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
            Text(
                text = option.title,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SplashGalleryUploadTile(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileInteraction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = modifier
            .pressScale(tileInteraction, pressedScale = 0.955f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = tileInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("splash_scene_upload_gallery")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = "Choose photo from gallery",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Text(
                text = "Upload Photo",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun SplashSceneTile(
    scene: SplashSceneOption,
    customBgVersion: Long,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileInteraction = remember { MutableInteractionSource() }
    val wpTheme = scene.wallpaperTheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MinimalBorder
        ),
        modifier = modifier
            .pressScale(tileInteraction, pressedScale = 0.955f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = tileInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("splash_scene_option_${scene.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.1f)
                    .background(scene.bgColor)
            ) {
                if (wpTheme != null) {
                    WallpaperBackground(
                        theme = wpTheme,
                        customBgVersion = customBgVersion,
                        thumbnailMode = true,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    scene.bgImageRes?.let { resId ->
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = scene.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.24f))
                        )
                    }
                }
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(20.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
            Text(
                text = scene.title,
                fontSize = 11.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun MiniSplashPreviewCard(
    scene: SplashSceneOption,
    customBgVersion: Long,
    splashLogo: AppLogoOption?,
    isMinimalTheme: Boolean,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val wpTheme = scene.wallpaperTheme
    val bg = if (isMinimalTheme) MaterialTheme.colorScheme.background else scene.bgColor
    val isLight = when {
        isMinimalTheme -> !isDarkTheme
        wpTheme != null -> wpTheme.isDarkText
        scene.id == "cream_paper" -> true
        else -> false
    }
    val barColor = when {
        isMinimalTheme -> MaterialTheme.colorScheme.primary
        wpTheme != null -> wpTheme.composeTextColor
        else -> scene.accentColor
    }
    val trackColor = if (isLight) {
        Color.Black.copy(alpha = 0.16f)
    } else {
        Color.White.copy(alpha = 0.24f)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (wpTheme != null) {
                WallpaperBackground(
                    theme = wpTheme,
                    customBgVersion = customBgVersion,
                    thumbnailMode = true,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                scene.bgImageRes?.let { resId ->
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.34f))
                    )
                }
            }
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (splashLogo != null) {
                    AppLogoBadge(
                        logo = splashLogo,
                        size = 38.dp,
                        cornerRadius = 10.dp
                    )
                }
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(trackColor)
                ) {
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(barColor)
                    )
                }
            }
        }
    }
}
