package com.example.util

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.withTranslation
import com.example.data.WallpaperFontOption
import com.example.data.WallpaperTheme
import com.example.data.WallpaperWordEntry
import com.example.service.KoreanWordWallpaperService

object WallpaperBitmapRenderer {

    fun renderWallpaperBitmap(
        context: Context,
        theme: WallpaperTheme,
        fontOption: WallpaperFontOption,
        entry: WallpaperWordEntry,
        widthPx: Int,
        heightPx: Int,
        showEnglish: Boolean = true,
        showNepali: Boolean = true,
        showExample: Boolean = false,
        fontScale: Float = 1.0f
    ): Bitmap {
        val safeW = widthPx.coerceIn(720, 1440)
        val safeH = heightPx.coerceIn(1280, 3200)
        val safeScale = fontScale.coerceIn(0.65f, 1.50f)
        val bitmap = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Background image (custom gallery photo, bundled drawable, or serene vertical gradient)
        val imageRes = theme.imageRes
        when {
            theme.isCustomGallery -> {
                val customFile = com.example.data.WallpaperRepository.getCustomBackgroundFile(context)
                val decoded = if (customFile.exists() && customFile.length() > 1024L) {
                    decodeSampledFile(customFile.absolutePath, safeW, safeH)
                } else null
                if (decoded != null) {
                    drawCenterCrop(canvas, decoded, safeW, safeH)
                    decoded.recycle()
                } else {
                    drawGradientBackground(canvas, theme, safeW, safeH)
                }
            }
            imageRes != null -> {
                val decoded = decodeSampledResource(context, imageRes, safeW, safeH)
                if (decoded != null) {
                    drawCenterCrop(canvas, decoded, safeW, safeH)
                    decoded.recycle()
                } else {
                    drawGradientBackground(canvas, theme, safeW, safeH)
                }
            }
            else -> {
                drawGradientBackground(canvas, theme, safeW, safeH)
            }
        }

        // 2. Soft drifting cloud wisps for gradient themes
        if (theme.drawClouds) {
            drawSoftClouds(canvas, theme, safeW.toFloat(), safeH.toFloat())
        }

        // 3. Subtle tint overlay for calm readability
        if ((theme.overlayColor ushr 24) > 0L) {
            val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.overlayColor.toInt()
                style = Paint.Style.FILL
            }
            canvas.drawRect(0f, 0f, safeW.toFloat(), safeH.toFloat(), overlayPaint)
        }

        // 4. Typography setup (bundled Korean handwriting font + clean system fallback)
        val handwritingTypeface = runCatching {
            ResourcesCompat.getFont(context, fontOption.fontRes)
        }.getOrNull() ?: Typeface.DEFAULT

        val textAreaWidth = (safeW * 0.80f).toInt().coerceAtLeast(300)
        val baseShadowColor = if (theme.isDarkText) 0x55FFFFFF.toInt() else 0x80071222.toInt()

        val koreanLength = entry.korean.length
        val baseKoreanSizeSp = when {
            koreanLength <= 3 -> 96f
            koreanLength <= 6 -> 80f
            koreanLength <= 10 -> 64f
            koreanLength <= 18 -> 50f
            koreanLength <= 28 -> 40f
            else -> 33f
        }
        val koreanTextSize = (baseKoreanSizeSp * (safeW / 412f) * fontOption.scaleFactor * safeScale)
            .coerceAtLeast(24f)
            .coerceAtMost(safeW * 0.42f)

        val koreanPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor.toInt()
            textSize = koreanTextSize
            typeface = handwritingTypeface
            setShadowLayer(if (theme.isDarkText) 12f else 18f, 0f, 3f, baseShadowColor)
        }

        val koreanLayout = StaticLayout.Builder
            .obtain(entry.korean, 0, entry.korean.length, koreanPaint, textAreaWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(4f, 1.08f)
            .setIncludePad(false)
            .build()

        val nepaliText = if (showNepali && entry.nepali.isNotBlank()) entry.nepali else ""
        val englishText = if (showEnglish && entry.english.isNotBlank()) entry.english else ""

        val useBoldMeaning = fontOption == WallpaperFontOption.SOBOKHEE_BOLD
        val nepaliTypeface = runCatching {
            ResourcesCompat.getFont(
                context,
                if (useBoldMeaning) com.example.R.font.kalam_bold else com.example.R.font.kalam
            )
        }.getOrNull() ?: Typeface.DEFAULT

        val englishTypeface = runCatching {
            ResourcesCompat.getFont(
                context,
                if (useBoldMeaning) com.example.R.font.caveat_bold else com.example.R.font.caveat_regular
            )
        }.getOrNull() ?: Typeface.DEFAULT

        val nepaliPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor.toInt()
            textSize = (23f * (safeW / 412f)).coerceIn(22f, 115f)
            typeface = nepaliTypeface
            setShadowLayer(if (theme.isDarkText) 8f else 12f, 0f, 2f, baseShadowColor)
        }

        val englishPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.secondaryTextColor.toInt()
            textSize = (22f * (safeW / 412f)).coerceIn(20f, 108f)
            typeface = englishTypeface
            setShadowLayer(if (theme.isDarkText) 8f else 12f, 0f, 2f, baseShadowColor)
        }

        val nepaliLayout = if (nepaliText.isNotEmpty()) {
            StaticLayout.Builder
                .obtain(nepaliText, 0, nepaliText.length, nepaliPaint, textAreaWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(6f, 1.18f)
                .setIncludePad(false)
                .build()
        } else null

        val englishLayout = if (englishText.isNotEmpty()) {
            StaticLayout.Builder
                .obtain(englishText, 0, englishText.length, englishPaint, textAreaWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(6f, 1.18f)
                .setIncludePad(false)
                .build()
        } else null

        val exampleKoText = if (showExample && entry.exampleKorean.isNotBlank()) entry.exampleKorean else ""
        val exampleNeText = if (showExample && showNepali && entry.exampleKorean.isNotBlank() && entry.exampleNepali.isNotBlank()) {
            entry.exampleNepali
        } else ""

        val exampleKoPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.secondaryTextColor.toInt()
            textSize = (17.5f * (safeW / 412f) * fontOption.scaleFactor.coerceAtMost(1.12f) * safeScale).coerceIn(18f, 88f)
            typeface = handwritingTypeface
            setShadowLayer(if (theme.isDarkText) 7f else 11f, 0f, 1.5f, baseShadowColor)
        }

        val exampleNePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.secondaryTextColor.toInt()
            alpha = 215
            textSize = (15.5f * (safeW / 412f)).coerceIn(16f, 78f)
            typeface = nepaliTypeface
            setShadowLayer(if (theme.isDarkText) 6f else 10f, 0f, 1.5f, baseShadowColor)
        }

        val exampleKoLayout = if (exampleKoText.isNotEmpty()) {
            StaticLayout.Builder
                .obtain(exampleKoText, 0, exampleKoText.length, exampleKoPaint, textAreaWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(5f, 1.15f)
                .setIncludePad(false)
                .build()
        } else null

        val exampleNeLayout = if (exampleNeText.isNotEmpty()) {
            StaticLayout.Builder
                .obtain(exampleNeText, 0, exampleNeText.length, exampleNePaint, textAreaWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(4f, 1.15f)
                .setIncludePad(false)
                .build()
        } else null

        val dividerSpacing = safeH * 0.022f
        val betweenMeanings = safeH * 0.014f
        val exampleTopGap = safeH * 0.024f
        val hasMeanings = nepaliLayout != null || englishLayout != null
        val hasExample = exampleKoLayout != null

        val totalBlockHeight = koreanLayout.height +
            (if (hasMeanings || hasExample) dividerSpacing * 2f + 2f else 0f) +
            (nepaliLayout?.height ?: 0) +
            (if (nepaliLayout != null && englishLayout != null) betweenMeanings else 0f) +
            (englishLayout?.height ?: 0) +
            (if (hasExample && hasMeanings) exampleTopGap else 0f) +
            (exampleKoLayout?.height ?: 0) +
            (if (exampleKoLayout != null && exampleNeLayout != null) betweenMeanings * 0.6f else 0f) +
            (exampleNeLayout?.height ?: 0)

        // Position slightly above center so it sits peacefully in the open sky / upper horizon
        val startX = (safeW - textAreaWidth) / 2f
        val maxTopY = (safeH * 0.88f - totalBlockHeight).coerceAtLeast(safeH * 0.10f).coerceAtMost(safeH * 0.60f)
        var cursorY = (safeH * 0.42f - totalBlockHeight / 2f).coerceIn(safeH * 0.10f, maxTopY)

        canvas.withTranslation(startX, cursorY) {
            koreanLayout.draw(this)
        }
        cursorY += koreanLayout.height

        if (hasMeanings || hasExample) {
            cursorY += dividerSpacing
            val lineHalfWidth = (safeW * 0.09f).coerceIn(48f, 120f)
            val centerX = safeW / 2f
            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.dividerColor.toInt()
                strokeWidth = (safeW / 400f).coerceAtLeast(2f)
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawLine(centerX - lineHalfWidth, cursorY, centerX + lineHalfWidth, cursorY, dividerPaint)
            cursorY += dividerSpacing

            if (nepaliLayout != null) {
                canvas.withTranslation(startX, cursorY) {
                    nepaliLayout.draw(this)
                }
                cursorY += nepaliLayout.height
            }
            if (nepaliLayout != null && englishLayout != null) {
                cursorY += betweenMeanings
            }
            if (englishLayout != null) {
                canvas.withTranslation(startX, cursorY) {
                    englishLayout.draw(this)
                }
                cursorY += englishLayout.height
            }
            if (exampleKoLayout != null) {
                if (hasMeanings) {
                    cursorY += exampleTopGap
                }
                canvas.withTranslation(startX, cursorY) {
                    exampleKoLayout.draw(this)
                }
                cursorY += exampleKoLayout.height
                if (exampleNeLayout != null) {
                    cursorY += betweenMeanings * 0.6f
                    canvas.withTranslation(startX, cursorY) {
                        exampleNeLayout.draw(this)
                    }
                }
            }
        }

        return bitmap
    }

    fun isOurLiveWallpaperActive(context: Context): Boolean = runCatching {
        val appContext = context.applicationContext
        val manager = WallpaperManager.getInstance(appContext)
        val expectedPackage = appContext.packageName
        val expectedService = KoreanWordWallpaperService::class.java.name
        val systemInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            manager.getWallpaperInfo(WallpaperManager.FLAG_SYSTEM)
        } else {
            @Suppress("DEPRECATION")
            manager.wallpaperInfo
        }
        val systemMatches = systemInfo?.packageName == expectedPackage &&
            systemInfo.serviceName == expectedService
        val lockMatches = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val lockInfo = manager.getWallpaperInfo(WallpaperManager.FLAG_LOCK)
            lockInfo?.packageName == expectedPackage && lockInfo.serviceName == expectedService
        } else {
            false
        }
        systemMatches || lockMatches
    }.getOrDefault(false)

    fun shouldSyncLockScreen(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        return runCatching {
            val appContext = context.applicationContext
            val manager = WallpaperManager.getInstance(appContext)
            if (!manager.isSetWallpaperAllowed) return false
            val expectedPackage = appContext.packageName
            val expectedService = KoreanWordWallpaperService::class.java.name

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val lockInfo = manager.getWallpaperInfo(WallpaperManager.FLAG_LOCK)
                val lockRunsOurLiveService = lockInfo?.packageName == expectedPackage &&
                    lockInfo.serviceName == expectedService
                !lockRunsOurLiveService
            } else {
                // On OEM skins (MIUI/HyperOS, ColorOS, Funtouch, OxygenOS) third-party live
                // wallpapers usually run on Home only, or Android has a separate lock wallpaper ID.
                if (isOemLockRestricted()) return true
                val hasSeparateLockWallpaper = manager.getWallpaperId(WallpaperManager.FLAG_LOCK) >= 0
                hasSeparateLockWallpaper
            }
        }.getOrDefault(false)
    }

    fun syncLockScreenBitmap(context: Context, bitmap: Bitmap): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        return runCatching {
            val appContext = context.applicationContext
            val manager = WallpaperManager.getInstance(appContext)
            if (!manager.isSetWallpaperAllowed) return false
            manager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
            true
        }.getOrDefault(false)
    }

    private fun isOemLockRestricted(): Boolean {
        val brand = "${Build.MANUFACTURER} ${Build.BRAND}".lowercase()
        return brand.contains("xiaomi") ||
            brand.contains("redmi") ||
            brand.contains("poco") ||
            brand.contains("oppo") ||
            brand.contains("realme") ||
            brand.contains("oneplus") ||
            brand.contains("vivo") ||
            brand.contains("iqoo")
    }

    fun openLiveWallpaperPicker(context: Context): Result<Unit> = runCatching {
        val directIntent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(context, KoreanWordWallpaperService::class.java)
            )
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        try {
            context.startActivity(directIntent)
        } catch (_: Exception) {
            val fallback = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(fallback)
        }
    }

    private fun drawGradientBackground(
        canvas: Canvas,
        theme: WallpaperTheme,
        width: Int,
        height: Int
    ) {
        val colors = if (theme.gradientColors.size >= 2) {
            theme.gradientColors.map { it.toInt() }.toIntArray()
        } else {
            intArrayOf(0xFFBBD9F2.toInt(), 0xFFDCEBF8.toInt(), 0xFFF2F7FC.toInt())
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width * 0.25f, height.toFloat(),
                colors,
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }

    private fun drawSoftClouds(
        canvas: Canvas,
        theme: WallpaperTheme,
        width: Float,
        height: Float
    ) {
        val cloudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.cloudColor.toInt()
            style = Paint.Style.FILL
        }
        val clouds = listOf(
            RectF(-width * 0.2f, height * 0.08f, width * 0.72f, height * 0.26f),
            RectF(width * 0.35f, height * 0.14f, width * 1.25f, height * 0.32f),
            RectF(-width * 0.25f, height * 0.62f, width * 0.85f, height * 0.82f),
            RectF(width * 0.22f, height * 0.70f, width * 1.28f, height * 0.94f),
            RectF(-width * 0.10f, height * 0.78f, width * 1.10f, height * 1.05f)
        )
        clouds.forEach { oval -> canvas.drawOval(oval, cloudPaint) }
    }

    private fun drawCenterCrop(
        canvas: Canvas,
        bitmap: Bitmap,
        destWidth: Int,
        destHeight: Int
    ) {
        val srcW = bitmap.width.toFloat()
        val srcH = bitmap.height.toFloat()
        val scale = maxOf(destWidth / srcW, destHeight / srcH)
        val drawnW = srcW * scale
        val drawnH = srcH * scale
        val left = (destWidth - drawnW) / 2f
        val top = (destHeight - drawnH) / 2f
        val dst = RectF(left, top, left + drawnW, top + drawnH)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        canvas.drawBitmap(bitmap, null, dst, paint)
    }

    private fun decodeSampledResource(
        context: Context,
        resId: Int,
        reqWidth: Int,
        reqHeight: Int
    ): Bitmap? {
        return runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, opts)
            var inSampleSize = 1
            if (opts.outHeight > reqHeight || opts.outWidth > reqWidth) {
                val halfH = opts.outHeight / 2
                val halfW = opts.outWidth / 2
                while ((halfH / inSampleSize) >= reqHeight && (halfW / inSampleSize) >= reqWidth) {
                    inSampleSize *= 2
                }
            }
            val decodeOpts = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeResource(context.resources, resId, decodeOpts)
        }.getOrNull()
    }

    private fun decodeSampledFile(
        path: String,
        reqWidth: Int,
        reqHeight: Int
    ): Bitmap? {
        return runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, opts)
            var inSampleSize = 1
            if (opts.outHeight > reqHeight || opts.outWidth > reqWidth) {
                val halfH = opts.outHeight / 2
                val halfW = opts.outWidth / 2
                while ((halfH / inSampleSize) >= reqHeight && (halfW / inSampleSize) >= reqWidth) {
                    inSampleSize *= 2
                }
            }
            val decodeOpts = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(path, decodeOpts)
        }.getOrNull()
    }
}
