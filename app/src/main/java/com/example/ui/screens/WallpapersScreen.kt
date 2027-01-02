package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.WallpaperCategory
import com.example.data.WallpaperFontOption
import com.example.data.WallpaperRepository
import com.example.data.WallpaperSourceFilter
import com.example.data.WallpaperTextTone
import com.example.data.WallpaperTheme
import com.example.data.WallpaperThemes
import com.example.data.WallpaperWordEntry
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.WallpaperBackground
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.englishHandwritingFontFamily
import com.example.ui.components.nepaliHandwritingFontFamily
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.rememberPersistentLazyGridState
import com.example.ui.components.wallpaperFontFamily
import com.example.util.KoreanTTS
import com.example.util.WallpaperBitmapRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed class GridTile {
    data object UploadGallery : GridTile()
    data class ThemeTile(val theme: WallpaperTheme) : GridTile()
}

@Composable
fun WallpapersScreen(
    onBackClick: () -> Unit
) {
    BackHandler(onBack = onBackClick)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appHaptics = rememberAppHaptics()
    val reduceMotion = LocalReduceMotion.current
    val tts = remember(context) { KoreanTTS(context) }

    DisposableEffect(tts) {
        onDispose { tts.shutdown() }
    }

    var selectedTheme by remember { mutableStateOf(WallpaperRepository.getSelectedTheme(context)) }
    var selectedFont by remember { mutableStateOf(WallpaperRepository.getSelectedFont(context)) }
    var fontSizePercent by remember { mutableIntStateOf(WallpaperRepository.getFontSizePercent(context)) }
    val fontScale = fontSizePercent / 100f
    var selectedSource by remember { mutableStateOf(WallpaperRepository.getSelectedSource(context)) }
    var selectedInterval by remember { mutableStateOf(WallpaperRepository.getChangeInterval(context)) }
    var selectedCategory by remember { mutableStateOf(WallpaperCategory.ALL) }
    var showEnglish by remember { mutableStateOf(WallpaperRepository.getShowEnglish(context)) }
    var showNepali by remember { mutableStateOf(WallpaperRepository.getShowNepali(context)) }
    var showExample by remember { mutableStateOf(WallpaperRepository.getShowExample(context)) }
    var customTextTone by remember { mutableStateOf(WallpaperRepository.getCustomTextTone(context)) }
    var hasCustomPhoto by remember { mutableStateOf(WallpaperRepository.hasCustomBackground(context)) }
    var customBgVersion by remember { mutableLongStateOf(WallpaperRepository.getCustomBackgroundVersion(context)) }
    var isImportingPhoto by remember { mutableStateOf(false) }

    var currentEntry by remember { mutableStateOf<WallpaperWordEntry?>(null) }
    var isLoadingWord by remember { mutableStateOf(true) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var pendingPickerReturn by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isImportingPhoto = true
        scope.launch {
            val saved = withContext(Dispatchers.IO) {
                WallpaperRepository.saveCustomBackgroundFromUri(context, uri)
            }
            isImportingPhoto = false
            if (saved) {
                hasCustomPhoto = true
                customBgVersion = WallpaperRepository.getCustomBackgroundVersion(context)
                selectedTheme = WallpaperRepository.buildCustomTheme(context)
                Toast.makeText(context, "Background photo updated", Toast.LENGTH_SHORT).show()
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

    fun loadNextWord(filter: WallpaperSourceFilter = selectedSource) {
        isLoadingWord = true
        scope.launch {
            val previousKo = currentEntry?.korean ?: WallpaperRepository.getLastEntry(context)?.korean
            val picked = withContext(Dispatchers.IO) {
                WallpaperRepository.getRandomEntry(context, filter, excludeKorean = previousKo)
            }
            if (picked != null) {
                WallpaperRepository.saveLastEntry(context, picked)
            }
            currentEntry = picked
            isLoadingWord = false
        }
    }

    LaunchedEffect(Unit) {
        loadNextWord(selectedSource)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && pendingPickerReturn) {
                pendingPickerReturn = false
                scope.launch {
                    val isActive = withContext(Dispatchers.IO) {
                        WallpaperBitmapRenderer.isOurLiveWallpaperActive(context)
                    }
                    if (isActive) {
                        val needLockSync = withContext(Dispatchers.IO) {
                            WallpaperBitmapRenderer.shouldSyncLockScreen(context)
                        }
                        if (needLockSync) {
                            val entry = currentEntry ?: withContext(Dispatchers.IO) {
                                WallpaperRepository.getLastEntry(context)
                            }
                            if (entry != null) {
                                val dm = context.resources.displayMetrics
                                val w = dm.widthPixels.coerceIn(720, 1440)
                                val h = dm.heightPixels.coerceIn(1280, 3200)
                                val themeSnap = selectedTheme
                                val fontSnap = selectedFont
                                val fontScaleSnap = fontScale
                                val enSnap = showEnglish
                                val neSnap = showNepali
                                val exSnap = showExample
                                withContext(Dispatchers.IO) {
                                    val bmp = WallpaperBitmapRenderer.renderWallpaperBitmap(
                                        context = context,
                                        theme = themeSnap,
                                        fontOption = fontSnap,
                                        entry = entry,
                                        widthPx = w,
                                        heightPx = h,
                                        showEnglish = enSnap,
                                        showNepali = neSnap,
                                        showExample = exSnap,
                                        fontScale = fontScaleSnap
                                    )
                                    try {
                                        WallpaperBitmapRenderer.syncLockScreenBitmap(context, bmp)
                                    } finally {
                                        bmp.recycle()
                                    }
                                }
                            }
                        }
                        Toast.makeText(
                            context,
                            "Auto-changing wallpaper set for Home & Lock screen",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun launchAutoChangingWallpaper() {
        showSettingsDialog = false
        currentEntry?.let { WallpaperRepository.saveLastEntry(context, it) }
        pendingPickerReturn = true
        val result = WallpaperBitmapRenderer.openLiveWallpaperPicker(context)
        if (result.isFailure) {
            pendingPickerReturn = false
            Toast.makeText(
                context,
                "Live wallpaper picker isn't available on this device.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val gridTiles = remember(selectedCategory, hasCustomPhoto, customBgVersion, customTextTone) {
        val list = ArrayList<GridTile>()
        val showGallerySlot = selectedCategory == WallpaperCategory.ALL || selectedCategory == WallpaperCategory.PHOTOS
        if (showGallerySlot) {
            if (hasCustomPhoto) {
                list.add(GridTile.ThemeTile(WallpaperRepository.buildCustomTheme(context)))
            } else {
                list.add(GridTile.UploadGallery)
            }
        }
        val filtered = when (selectedCategory) {
            WallpaperCategory.ALL -> WallpaperThemes.all
            else -> WallpaperThemes.all.filter { it.category == selectedCategory }
        }
        filtered.forEach { list.add(GridTile.ThemeTile(it)) }
        list
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MinimalOthersTopBar(
                title = "Wallpapers",
                onBackClick = onBackClick,
                backTestTag = "wallpapers_back_btn",
                trailingContent = {
                    IconButton(
                        onClick = { launchGalleryPicker() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("wallpapers_upload_top_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = "Choose photo from gallery",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = { loadNextWord() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("wallpapers_shuffle_top_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Shuffle word",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { loadNextWord() }
                                .testTag("wallpapers_next_word_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "New word",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Button(
                            onClick = { showSettingsDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("wallpapers_next_step_btn")
                        ) {
                            Text(
                                text = "Customize & Set",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val gridState = rememberPersistentLazyGridState("wallpapers_studio_grid", isReady = true)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    state = gridState,
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp)
                        .testTag("wallpapers_grid_list")
                ) {
                    item(
                        key = "wp_preview_section",
                        span = { GridItemSpan(maxLineSpan) },
                        contentType = "preview"
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(gridState, "wp_preview_section")
                                .padding(bottom = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            WallpaperStudioPreview(
                                theme = selectedTheme,
                                customBgVersion = customBgVersion,
                                fontOption = selectedFont,
                                fontScale = fontScale,
                                entry = currentEntry,
                                isLoading = isLoadingWord || isImportingPhoto,
                                showEnglish = showEnglish,
                                showNepali = showNepali,
                                showExample = showExample,
                                onTapShuffle = {
                                    appHaptics.tap()
                                    loadNextWord()
                                },
                                onSpeak = {
                                    val word = currentEntry?.korean ?: return@WallpaperStudioPreview
                                    appHaptics.tap()
                                    tts.speak(word)
                                },
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .widthIn(max = 264.dp)
                                    .fillMaxWidth()
                                    .aspectRatio(9f / 14.5f)
                            )
                        }
                    }

                    item(
                        key = "wp_backgrounds_header",
                        span = { GridItemSpan(maxLineSpan) },
                        contentType = "section_header"
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(gridState, "wp_backgrounds_header"),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Backgrounds",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                TextButton(
                                    onClick = { launchGalleryPicker() },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("wallpapers_upload_gallery_btn")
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

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(
                                    items = WallpaperCategory.entries,
                                    key = { it.name },
                                    contentType = { "wallpaper_category" }
                                ) { cat ->
                                    val isSelected = cat == selectedCategory
                                    val catInteraction = remember { MutableInteractionSource() }
                                    Surface(
                                        shape = RoundedCornerShape(100.dp),
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .pressScale(catInteraction, pressedScale = 0.95f)
                                            .clip(RoundedCornerShape(100.dp))
                                            .clickable(
                                                interactionSource = catInteraction,
                                                indication = LocalIndication.current
                                            ) {
                                                appHaptics.tap()
                                                selectedCategory = cat
                                            }
                                            .testTag("wallpapers_cat_${cat.name.lowercase()}")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        ) {
                                            Text(
                                                text = cat.label,
                                                fontSize = 13.sp,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    items(
                        items = gridTiles,
                        key = { tile ->
                            when (tile) {
                                GridTile.UploadGallery -> "wp_tile_upload"
                                is GridTile.ThemeTile -> "wp_tile_${tile.theme.id}"
                            }
                        },
                        contentType = { tile ->
                            when (tile) {
                                GridTile.UploadGallery -> "upload_tile"
                                is GridTile.ThemeTile -> "theme_tile"
                            }
                        }
                    ) { tile ->
                        when (tile) {
                            GridTile.UploadGallery -> UploadGalleryGridCard(
                                isLoading = isImportingPhoto,
                                onClick = { launchGalleryPicker() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(gridState, "wp_tile_upload")
                            )
                            is GridTile.ThemeTile -> ThemeGridCard(
                                theme = tile.theme,
                                customBgVersion = customBgVersion,
                                selected = tile.theme.id == selectedTheme.id,
                                onClick = {
                                    appHaptics.tap()
                                    selectedTheme = tile.theme
                                    WallpaperRepository.setSelectedTheme(context, tile.theme.id)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(gridState, "wp_tile_${tile.theme.id}")
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSettingsDialog) {
        WallpaperSettingsDialog(
            theme = selectedTheme,
            customBgVersion = customBgVersion,
            customTextTone = customTextTone,
            entry = currentEntry,
            selectedFont = selectedFont,
            fontSizePercent = fontSizePercent,
            selectedSource = selectedSource,
            selectedInterval = selectedInterval,
            showNepali = showNepali,
            showEnglish = showEnglish,
            showExample = showExample,
            onSelectTextTone = { tone ->
                customTextTone = tone
                WallpaperRepository.setCustomTextTone(context, tone)
                if (selectedTheme.isCustomGallery) {
                    selectedTheme = WallpaperRepository.buildCustomTheme(context)
                }
            },
            onSelectFont = { font ->
                selectedFont = font
                WallpaperRepository.setSelectedFont(context, font)
            },
            onChangeFontSizePercent = { percent ->
                fontSizePercent = percent
                WallpaperRepository.setFontSizePercent(context, percent)
            },
            onSelectSource = { filter ->
                selectedSource = filter
                WallpaperRepository.setSelectedSource(context, filter)
                loadNextWord(filter)
            },
            onSelectInterval = { interval ->
                selectedInterval = interval
                WallpaperRepository.setChangeInterval(context, interval)
            },
            onToggleNepali = { checked ->
                showNepali = checked
                WallpaperRepository.setShowNepali(context, checked)
            },
            onToggleEnglish = { checked ->
                showEnglish = checked
                WallpaperRepository.setShowEnglish(context, checked)
            },
            onToggleExample = { checked ->
                showExample = checked
                WallpaperRepository.setShowExample(context, checked)
            },
            onBack = { showSettingsDialog = false },
            onProceedToSet = { launchAutoChangingWallpaper() }
        )
    }
}

@Composable
private fun WallpaperStudioPreview(
    theme: WallpaperTheme,
    customBgVersion: Long,
    fontOption: WallpaperFontOption,
    fontScale: Float,
    entry: WallpaperWordEntry?,
    isLoading: Boolean,
    showEnglish: Boolean,
    showNepali: Boolean,
    showExample: Boolean,
    onTapShuffle: () -> Unit,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = remember(fontOption) { wallpaperFontFamily(fontOption) }
    val shadowColor = if (theme.isDarkText) Color.White.copy(alpha = 0.55f) else Color(0x80071222)
    val iconSurface = if (theme.isDarkText) Color.White.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.28f)

    val reduceMotion = LocalReduceMotion.current
    val previewInteraction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 6.dp,
        modifier = modifier
            .pressScale(previewInteraction, pressedScale = 0.98f)
            .clip(RoundedCornerShape(26.dp))
            .clickable(
                interactionSource = previewInteraction,
                indication = LocalIndication.current,
                onClick = onTapShuffle
            )
            .testTag("wallpapers_preview_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            WallpaperBackground(
                theme = theme,
                customBgVersion = customBgVersion,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 26.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading && entry == null) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = theme.composeTextColor,
                        modifier = Modifier.size(28.dp)
                    )
                } else {
                    AnimatedContent(
                        targetState = entry,
                        transitionSpec = {
                            if (reduceMotion) {
                                fadeIn(snap()) togetherWith fadeOut(snap())
                            } else {
                                fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                            }
                        },
                        label = "wallpaper_studio_word"
                    ) { word ->
                        if (word != null) {
                            val len = word.korean.length
                            val baseSize = when {
                                len <= 3 -> 48.sp
                                len <= 6 -> 40.sp
                                len <= 10 -> 33.sp
                                len <= 18 -> 27.sp
                                len <= 28 -> 22.sp
                                else -> 19.sp
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 28.dp)
                            ) {
                                Text(
                                    text = word.korean,
                                    style = TextStyle(
                                        fontFamily = fontFamily,
                                        fontSize = (baseSize.value * fontOption.scaleFactor.coerceAtMost(1.2f) * fontScale).sp,
                                        lineHeight = (baseSize.value * 1.18f * fontScale).sp,
                                        color = theme.composeTextColor,
                                        shadow = Shadow(
                                            color = shadowColor,
                                            offset = Offset(0f, 1.5f),
                                            blurRadius = 6f
                                        )
                                    ),
                                    textAlign = TextAlign.Center
                                )

                                val hasMeanings = (showNepali && word.nepali.isNotBlank()) ||
                                    (showEnglish && word.english.isNotBlank())
                                val hasExample = showExample && word.exampleKorean.isNotBlank()
                                if (hasMeanings || hasExample) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(40.dp)
                                            .height(1.dp)
                                            .background(theme.composeDividerColor)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                val useBoldMeaning = fontOption == WallpaperFontOption.SOBOKHEE_BOLD
                                if (showNepali && word.nepali.isNotBlank()) {
                                    Text(
                                        text = word.nepali,
                                        fontFamily = nepaliHandwritingFontFamily,
                                        fontWeight = if (useBoldMeaning) FontWeight.Bold else FontWeight.Normal,
                                        color = theme.composeTextColor,
                                        fontSize = 17.sp,
                                        lineHeight = 23.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                if (showEnglish && word.english.isNotBlank()) {
                                    if (showNepali && word.nepali.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                    Text(
                                        text = word.english,
                                        fontFamily = englishHandwritingFontFamily,
                                        fontWeight = if (useBoldMeaning) FontWeight.Bold else FontWeight.Normal,
                                        color = theme.composeSecondaryTextColor,
                                        fontSize = 17.sp,
                                        lineHeight = 21.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                if (hasExample) {
                                    if (hasMeanings) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }
                                    Text(
                                        text = word.exampleKorean,
                                        fontFamily = fontFamily,
                                        fontSize = (14f * fontOption.scaleFactor.coerceAtMost(1.12f) * fontScale).sp,
                                        lineHeight = (19f * fontScale).sp,
                                        color = theme.composeSecondaryTextColor,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (showNepali && word.exampleNepali.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = word.exampleNepali,
                                            fontFamily = nepaliHandwritingFontFamily,
                                            fontSize = 13.sp,
                                            lineHeight = 17.sp,
                                            color = theme.composeSecondaryTextColor.copy(alpha = 0.85f),
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (entry != null) {
                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(48.dp)
                        .testTag("wallpapers_speak_btn")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = iconSurface,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Listen to Korean word",
                                tint = theme.composeTextColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UploadGalleryGridCard(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uploadInteraction = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .pressScale(uploadInteraction, pressedScale = 0.96f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = uploadInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("wallpapers_gallery_card")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 13f)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = "Upload photo from gallery",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Upload",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "My Photo",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ThemeGridCard(
    theme: WallpaperTheme,
    customBgVersion: Long,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileInteraction = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .pressScale(tileInteraction, pressedScale = 0.96f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = tileInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("wallpapers_theme_${theme.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 13f)
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            WallpaperBackground(
                theme = theme,
                customBgVersion = customBgVersion,
                thumbnailMode = true,
                modifier = Modifier.fillMaxSize()
            )
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .size(22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = theme.name,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
