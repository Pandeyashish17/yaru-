package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.R
import com.example.data.WallpaperFontOption
import com.example.data.WallpaperRepository
import com.example.data.WallpaperTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun wallpaperFontFamily(option: WallpaperFontOption): FontFamily =
    FontFamily(Font(option.fontRes))

val nepaliHandwritingFontFamily: FontFamily = FontFamily(
    Font(R.font.kalam, FontWeight.Normal),
    Font(R.font.kalam_bold, FontWeight.Bold)
)

val englishHandwritingFontFamily: FontFamily = FontFamily(
    Font(R.font.caveat_regular, FontWeight.Normal),
    Font(R.font.caveat_bold, FontWeight.Bold)
)

@Composable
fun WallpaperBackground(
    theme: WallpaperTheme,
    modifier: Modifier = Modifier,
    customBgVersion: Long = 0L,
    thumbnailMode: Boolean = false
) {
    val context = LocalContext.current

    Box(modifier = modifier) {
        when {
            theme.isCustomGallery -> {
                val customBitmap by produceState<Bitmap?>(
                    initialValue = null,
                    key1 = theme.id,
                    key2 = customBgVersion,
                    key3 = thumbnailMode
                ) {
                    value = withContext(Dispatchers.IO) {
                        val file = WallpaperRepository.getCustomBackgroundFile(context)
                        if (!file.exists() || file.length() <= 1024L) return@withContext null
                        runCatching {
                            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                            BitmapFactory.decodeFile(file.absolutePath, opts)
                            val targetMax = if (thumbnailMode) 420 else 1280
                            var sample = 1
                            while ((opts.outWidth / sample) > targetMax * 2 || (opts.outHeight / sample) > targetMax * 2) {
                                sample *= 2
                            }
                            BitmapFactory.decodeFile(
                                file.absolutePath,
                                BitmapFactory.Options().apply {
                                    inSampleSize = sample
                                    inPreferredConfig = Bitmap.Config.RGB_565
                                }
                            )
                        }.getOrNull()
                    }
                }

                if (customBitmap != null) {
                    Image(
                        bitmap = customBitmap!!.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF1A2230))
                    )
                }
            }

            theme.imageRes != null -> {
                Image(
                    painter = painterResource(id = theme.imageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            else -> {
                val colors = remember(theme.id) {
                    if (theme.gradientColors.size >= 2) {
                        theme.gradientColors.map { Color(it) }
                    } else {
                        listOf(Color(0xFFBBD9F2), Color(0xFFDCEBF8), Color(0xFFF2F7FC))
                    }
                }
                val disableGradients = com.example.ui.theme.LocalExtendedColors.current.disableGradients
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (disableGradients) {
                                Modifier.background(colors.first())
                            } else {
                                Modifier.background(
                                    Brush.linearGradient(
                                        colors = colors,
                                        start = Offset.Zero,
                                        end = Offset(300f, 1600f)
                                    )
                                )
                            }
                        )
                )
            }
        }

        if (theme.drawClouds) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cloud = theme.composeCloudColor
                drawOval(
                    color = cloud,
                    topLeft = Offset(-w * 0.2f, h * 0.08f),
                    size = Size(w * 0.92f, h * 0.20f)
                )
                drawOval(
                    color = cloud,
                    topLeft = Offset(w * 0.35f, h * 0.14f),
                    size = Size(w * 0.90f, h * 0.20f)
                )
                drawOval(
                    color = cloud,
                    topLeft = Offset(-w * 0.25f, h * 0.62f),
                    size = Size(w * 1.10f, h * 0.22f)
                )
                drawOval(
                    color = cloud,
                    topLeft = Offset(w * 0.22f, h * 0.72f),
                    size = Size(w * 1.06f, h * 0.24f)
                )
            }
        }

        if ((theme.overlayColor ushr 24) > 0L) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(theme.composeOverlayColor)
            )
        }
    }
}
