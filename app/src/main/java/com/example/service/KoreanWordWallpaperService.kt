package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import androidx.core.content.ContextCompat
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
 * locks/unlocks or returns to the home screen, and syncs the lock screen when the OEM
 * keeps lock-screen wallpaper separate from third-party live wallpapers.
 */
class KoreanWordWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = KoreanWordEngine()

    inner class KoreanWordEngine : Engine() {

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        private var screenOffReceiver: BroadcastReceiver? = null

        @Volatile
        private var surfaceWidth: Int = 0

        @Volatile
        private var surfaceHeight: Int = 0

        @Volatile
        private var lastRenderedVersion: Long = -1L

        @Volatile
        private var lastDrawnKey: String = ""

        @Volatile
        private var lastSyncedLockKey: String = ""

        @Volatile
        private var lastLockSyncMs: Long = 0L

        @Volatile
        private var lastHiddenAtMs: Long = 0L

        @Volatile
        private var isFirstShow: Boolean = true

        @Volatile
        private var rotatedAtLastScreenOff: Boolean = false

        @Volatile
        private var isDrawing: Boolean = false

        @Volatile
        private var pendingForceNewWord: Boolean = false

        @Volatile
        private var pendingForceRedraw: Boolean = false

        @Volatile
        private var pendingSyncLock: Boolean = false

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            if (!isPreview) {
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        if (isPreview || intent?.action != Intent.ACTION_SCREEN_OFF) return
                        handleScreenOff()
                    }
                }
                screenOffReceiver = receiver
                runCatching {
                    ContextCompat.registerReceiver(
                        applicationContext,
                        receiver,
                        IntentFilter(Intent.ACTION_SCREEN_OFF),
                        ContextCompat.RECEIVER_NOT_EXPORTED
                    )
                }
            }
        }

        private fun handleScreenOff() {
            val context = applicationContext
            val now = System.currentTimeMillis()
            val interval = WallpaperRepository.getChangeInterval(context)
            val settingsVersion = WallpaperRepository.getSettingsVersion(context)
            val settingsChanged = settingsVersion != lastRenderedVersion
            val lastChangeMs = WallpaperRepository.getLastChangeTimeMs(context)

            val shouldRotate = interval == WallpaperChangeInterval.ON_HOME ||
                (now - lastChangeMs) >= interval.minElapsedMs

            if (shouldRotate || settingsChanged) {
                if (shouldRotate) {
                    rotatedAtLastScreenOff = true
                }
                renderIfNeeded(
                    forceNewWord = shouldRotate,
                    forceRedraw = true,
                    syncLock = true
                )
            }
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            val frame = holder.surfaceFrame
            surfaceWidth = frame.width().coerceAtLeast(resources.displayMetrics.widthPixels)
            surfaceHeight = frame.height().coerceAtLeast(resources.displayMetrics.heightPixels)
            renderIfNeeded(
                forceNewWord = false,
                forceRedraw = true,
                syncLock = !isPreview
            )
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceWidth = width
            surfaceHeight = height
            renderIfNeeded(
                forceNewWord = false,
                forceRedraw = true,
                syncLock = !isPreview
            )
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

            if (rotatedAtLastScreenOff && !isFirstShow && !settingsChanged && (now - lastChangeMs) < 120_000L) {
                rotatedAtLastScreenOff = false
                val currentWord = WallpaperRepository.getLastEntry(context)?.korean.orEmpty()
                val expectedPrefix = "${settingsVersion}_${currentWord}_"
                if (!lastDrawnKey.startsWith(expectedPrefix)) {
                    renderIfNeeded(
                        forceNewWord = false,
                        forceRedraw = true,
                        syncLock = false
                    )
                }
                return
            }
            rotatedAtLastScreenOff = false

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
                    forceRedraw = settingsChanged || shouldRotateWord,
                    syncLock = !isPreview
                )
            }
        }

        override fun onDestroy() {
            screenOffReceiver?.let { receiver ->
                runCatching { applicationContext.unregisterReceiver(receiver) }
                screenOffReceiver = null
            }
            scope.cancel()
            super.onDestroy()
        }

        private fun renderIfNeeded(
            forceNewWord: Boolean,
            forceRedraw: Boolean,
            syncLock: Boolean
        ) {
            if (isDrawing) {
                if (forceNewWord) pendingForceNewWord = true
                if (forceRedraw) pendingForceRedraw = true
                if (syncLock) pendingSyncLock = true
                return
            }
            val w = surfaceWidth.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels
            val h = surfaceHeight.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels
            if (w <= 0 || h <= 0) return

            isDrawing = true
            scope.launch {
                try {
                    val context = applicationContext
                    val theme = WallpaperRepository.getSelectedTheme(context)
                    val font = WallpaperRepository.getSelectedFont(context)
                    val fontScale = WallpaperRepository.getFontScale(context)
                    val source = WallpaperRepository.getSelectedSource(context)
                    val showEnglish = WallpaperRepository.getShowEnglish(context)
                    val showNepali = WallpaperRepository.getShowNepali(context)
                    val showExample = WallpaperRepository.getShowExample(context)
                    val version = WallpaperRepository.getSettingsVersion(context)
                    val settingsChanged = version != lastRenderedVersion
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

                    val targetDrawKey = "${version}_${entry.korean}_${w}x${h}"
                    if (!forceRedraw && !forceNewWord && !settingsChanged && lastDrawnKey == targetDrawKey) {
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
                        showExample = showExample,
                        fontScale = fontScale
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
                                lastDrawnKey = targetDrawKey
                            } finally {
                                runCatching { holder.unlockCanvasAndPost(canvas) }
                            }
                        }

                        val lockKey = "${version}_${entry.korean}"
                        val now = System.currentTimeMillis()
                        val shouldPushLock = !isPreview &&
                            syncLock &&
                            lockKey != lastSyncedLockKey &&
                            (settingsChanged || forceNewWord || (now - lastLockSyncMs) >= 1_200L) &&
                            WallpaperBitmapRenderer.shouldSyncLockScreen(context)
                        if (shouldPushLock) {
                            if (WallpaperBitmapRenderer.syncLockScreenBitmap(context, bitmap)) {
                                lastSyncedLockKey = lockKey
                                lastLockSyncMs = now
                            }
                        }
                    } finally {
                        bitmap.recycle()
                    }
                } finally {
                    isDrawing = false
                    if (pendingForceNewWord || pendingForceRedraw || pendingSyncLock) {
                        val nextNew = pendingForceNewWord
                        val nextRedraw = pendingForceRedraw
                        val nextSync = pendingSyncLock
                        pendingForceNewWord = false
                        pendingForceRedraw = false
                        pendingSyncLock = false
                        renderIfNeeded(
                            forceNewWord = nextNew,
                            forceRedraw = nextRedraw,
                            syncLock = nextSync
                        )
                    }
                }
            }
        }
    }
}
