package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.util.LruCache
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Process-wide memory-bounded LRU bitmap cache for rendered PDF pages.
 * Keeps memory bounded to 1/8th of heap (clamped between 16 MB and 64 MB)
 * so scrolling across chapters or large books stays fast without OOM spikes.
 */
object PdfBitmapCache {

    private val maxCacheBytes: Int = run {
        val maxMem = Runtime.getRuntime().maxMemory().coerceAtLeast(32L * 1024L * 1024L)
        val eighth = (maxMem / 8L).toInt()
        eighth.coerceIn(16 * 1024 * 1024, 64 * 1024 * 1024)
    }

    private val cache = object : LruCache<String, Bitmap>(maxCacheBytes) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return value.allocationByteCount.coerceAtLeast(1)
        }
    }

    fun get(key: String): Bitmap? {
        val bmp = cache.get(key)
        return if (bmp != null && !bmp.isRecycled) bmp else null
    }

    fun put(key: String, bitmap: Bitmap) {
        if (!bitmap.isRecycled) {
            cache.put(key, bitmap)
        }
    }

    fun evictAll() {
        cache.evictAll()
    }

    suspend fun renderPageCached(
        cacheKey: String,
        renderer: PdfRenderer,
        mutex: Mutex,
        pageIndex: Int,
        maxWidthPx: Int = 1440
    ): Bitmap? {
        get(cacheKey)?.let { return it }
        return mutex.withLock {
            get(cacheKey)?.let { return it }
            if (pageIndex < 0 || pageIndex >= renderer.pageCount) return null
            val page = renderer.openPage(pageIndex)
            try {
                val safePageWidth = page.width.coerceAtLeast(1)
                val safePageHeight = page.height.coerceAtLeast(1)
                val scale = (maxWidthPx.toFloat() / safePageWidth.toFloat()).coerceIn(1f, 2f)
                val targetW = (safePageWidth * scale).toInt().coerceIn(1, maxWidthPx)
                val targetH = (safePageHeight * scale).toInt().coerceAtLeast(1)
                val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                put(cacheKey, bitmap)
                bitmap
            } finally {
                page.close()
            }
        }
    }
}
