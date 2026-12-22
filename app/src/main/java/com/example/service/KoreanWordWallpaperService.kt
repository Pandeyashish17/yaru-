package com.example.service

import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.example.data.WallpaperChangeInterval
import com.example.data.WallpaperRepository
import com.example.data.WallpaperWordEntry
import com.example.util.WallpaperBitmapRenderer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Offline Live Wallpaper that automatically rotates to a new random Korean word
 * (excluding idioms and proverbs) with Nepali and English meanings whenever the user
 * returns to the home screen / unlocks or when the selected interval elapses.
 */
class KoreanWordWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = KoreanWordEngine()

    inner class KoreanWordEngine : Engine() {

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        @Volatile
        private var surfaceWidth: Int = 0

        @Volatile
        private var surfaceHeight: Int = 0

        @Volatile
        private var lastRenderedVersion: Long = -1L

        @Volatile
        private var lastHiddenAtMs: Long = 0L

        @Volatile
        private var isFirstShow: Boolean = true

        @Volatile
        private var isDrawing: Boolean = false

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            val frame = holder.surfaceFrame
            surfaceWidth = frame.width().coerceAtLeast(resources.displayMetrics.widthPixels)
            surfaceHeight = frame.height().coerceAtLeast(resources.displayMetrics.heightPixels)
            renderIfNeeded(forceNewWord = false, forceRedraw = true)
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceWidth = width
            surfaceHeight = height
            renderIfNeeded(forceNewWord = false, forceRedraw = true)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            if (!visible) {
                lastHiddenAtMs = System.currentTimeMillis()
                return
            }

            val context = applicationContext
            val now = System.currentTimeMillis()
            val interval = WallpaperRepository.getChangeInterval(context)
            val settingsVersion = WallpaperRepository.getSettingsVersion(context)
            val settingsChanged = settingsVersion != lastRenderedVersion
            val lastChangeMs = WallpaperRepository.getLastChangeTimeMs(context)
            val hiddenDurationMs = if (lastHiddenAtMs > 0L) now - lastHiddenAtMs else Long.MAX_VALUE

            val shouldRotateWord = when {
                isFirstShow -> {
                    isFirstShow = false
                    true
                }
                interval == WallpaperChangeInterval.ON_HOME -> {
                    // Rotate every time the user comes back after leaving the wallpaper for >= 1.5s
                    hiddenDurationMs >= 1_500L || (now - lastChangeMs) >= interval.minElapsedMs
                }
                else -> {
                    (now - lastChangeMs) >= interval.minElapsedMs
                }
            }

            if (shouldRotateWord || settingsChanged) {
                renderIfNeeded(
                    forceNewWord = shouldRotateWord,
                    forceRedraw = settingsChanged || shouldRotateWord
                )
            }
        }

        override fun onDestroy() {
            super.onDestroy()
            scope.cancel()
        }

        private fun renderIfNeeded(forceNewWord: Boolean, forceRedraw: Boolean) {
            if (isDrawing) return
            val w = surfaceWidth.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels
            val h = surfaceHeight.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels
            if (w <= 0 || h <= 0) return

            isDrawing = true
            scope.launch {
                try {
                    val context = applicationContext
                    val theme = WallpaperRepository.getSelectedTheme(context)
                    val font = WallpaperRepository.getSelectedFont(context)
                    val source = WallpaperRepository.getSelectedSource(context)
                    val showEnglish = WallpaperRepository.getShowEnglish(context)
                    val showNepali = WallpaperRepository.getShowNepali(context)
                    val showExample = WallpaperRepository.getShowExample(context)
                    val version = WallpaperRepository.getSettingsVersion(context)
                    val existing = WallpaperRepository.getLastEntry(context)

                    val entry: WallpaperWordEntry = if (!forceNewWord && existing != null) {
                        existing
                    } else {
                        val picked = WallpaperRepository.getRandomEntry(
                            context = context,
                            filter = source,
                            excludeKorean = existing?.korean
                        ) ?: existing ?: return@launch
                        WallpaperRepository.saveLastEntry(context, picked)
                        picked
                    }

                    if (!forceRedraw && !forceNewWord && version == lastRenderedVersion) {
                        return@launch
                    }

                    val bitmap = WallpaperBitmapRenderer.renderWallpaperBitmap(
                        context = context,
                        theme = theme,
                        fontOption = font,
                        entry = entry,
                        widthPx = w,
                        heightPx = h,
                        showEnglish = showEnglish,
                        showNepali = showNepali,
                        showExample = showExample
                    )
                    try {
                        val holder = surfaceHolder
                        val canvas = try {
                            holder.lockCanvas()
                        } catch (_: Throwable) {
                            null
                        }
                        if (canvas != null) {
                            try {
                                canvas.drawBitmap(bitmap, 0f, 0f, null)
                                lastRenderedVersion = version
                            } finally {
                                runCatching { holder.unlockCanvasAndPost(canvas) }
                            }
                        }
                    } finally {
                        bitmap.recycle()
                    }
                } finally {
                    isDrawing = false
                }
            }
        }
    }
}
