package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import com.example.model.BookAudioTrack
import com.example.model.BookChapter
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class ListeningPageSpec(
    val pageNumber: Int,
    val pageIndexZeroBased: Int,
    val audioSlotOneBased: Int,
    val audioIndexZeroBased: Int,
    val koreanLabel: String
)

object ListeningPracticeRepository {

    const val PAGE_FOUR = 4
    const val PAGE_SEVEN = 7

    val pageSpecs: List<ListeningPageSpec> = listOf(
        ListeningPageSpec(
            pageNumber = PAGE_FOUR,
            pageIndexZeroBased = 3,
            audioSlotOneBased = 1,
            audioIndexZeroBased = 0,
            koreanLabel = "대화 1"
        ),
        ListeningPageSpec(
            pageNumber = PAGE_SEVEN,
            pageIndexZeroBased = 6,
            audioSlotOneBased = 3,
            audioIndexZeroBased = 2,
            koreanLabel = "대화 2"
        )
    )

    private const val FULL_TARGET_WIDTH_PX = 1240
    private const val THUMB_TARGET_WIDTH_PX = 380
    private const val FULL_JPEG_QUALITY = 86
    private const val THUMB_JPEG_QUALITY = 78
    private const val MIN_VALID_FILE_BYTES = 1024L

    // Guard PdfRenderer operations so concurrent chapter loads stay memory-safe.
    private val renderMutex = Mutex()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    // Small in-memory LRU cache (~10 MB) for smooth scrolling across 120 page thumbnails.
    private val thumbCache = object : LruCache<String, Bitmap>(10 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun specForPage(pageNumber: Int): ListeningPageSpec {
        return pageSpecs.firstOrNull { it.pageNumber == pageNumber } ?: pageSpecs.first()
    }

    fun pageKey(chapterNumber: Int, pageNumber: Int): String = "${chapterNumber}_$pageNumber"

    private fun getFullPagesDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, "listening_pages")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun getThumbsDir(context: Context): File {
        val dir = File(getFullPagesDir(context), "thumbs")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getFullPageFile(context: Context, chapterNumber: Int, pageNumber: Int): File {
        return File(getFullPagesDir(context), "ch_${chapterNumber}_p_${pageNumber}.jpg")
    }

    fun getThumbFile(context: Context, chapterNumber: Int, pageNumber: Int): File {
        return File(getThumbsDir(context), "ch_${chapterNumber}_p_${pageNumber}.jpg")
    }

    fun isPageCached(context: Context, chapterNumber: Int, pageNumber: Int): Boolean {
        val full = getFullPageFile(context, chapterNumber, pageNumber)
        return full.exists() && full.length() > MIN_VALID_FILE_BYTES
    }

    fun isChapterCached(context: Context, chapterNumber: Int): Boolean {
        return pageSpecs.all { isPageCached(context, chapterNumber, it.pageNumber) }
    }

    fun getCachedPageKeys(context: Context): Set<String> {
        val dir = getFullPagesDir(context)
        val names = dir.list()?.toHashSet() ?: return emptySet()
        val cached = HashSet<String>(120)
        for (ch in 1..60) {
            for (spec in pageSpecs) {
                val fileName = "ch_${ch}_p_${spec.pageNumber}.jpg"
                if (names.contains(fileName)) {
                    val file = File(dir, fileName)
                    if (file.length() > MIN_VALID_FILE_BYTES) {
                        cached.add(pageKey(ch, spec.pageNumber))
                    }
                }
            }
        }
        return cached
    }

    /**
     * Maps Page 4 -> Audio 1 (index 0) and Page 7 -> Audio 3 (index 2) for any chapter.
     * Note: Chapter 33 has 4 tracks [188, 189, 190, 192] (track 191 is missing),
     * so index 0 (188) and index 2 (190) still map accurately to Audio 1 and Audio 3.
     */
    fun getTrackForPage(context: Context, chapterNumber: Int, pageNumber: Int): BookAudioTrack? {
        val spec = specForPage(pageNumber)
        val chapterTracks = BookAudioRepository.getTracksForChapter(context, chapterNumber)
        return chapterTracks.getOrNull(spec.audioIndexZeroBased)
    }

    fun getAllListeningTracks(context: Context): List<BookAudioTrack> {
        val seen = HashSet<Int>(128)
        val result = ArrayList<BookAudioTrack>(120)
        for (ch in 1..60) {
            for (spec in pageSpecs) {
                val track = getTrackForPage(context, ch, spec.pageNumber)
                if (track != null && seen.add(track.trackNumber)) {
                    result.add(track)
                }
            }
        }
        return result
    }

    fun loadThumbnailBitmap(context: Context, chapterNumber: Int, pageNumber: Int): Bitmap? {
        val key = pageKey(chapterNumber, pageNumber)
        thumbCache.get(key)?.takeIf { !it.isRecycled }?.let { return it }

        val thumbFile = getThumbFile(context, chapterNumber, pageNumber)
        val sourceFile = if (thumbFile.exists() && thumbFile.length() > MIN_VALID_FILE_BYTES) {
            thumbFile
        } else {
            val fullFile = getFullPageFile(context, chapterNumber, pageNumber)
            if (fullFile.exists() && fullFile.length() > MIN_VALID_FILE_BYTES) fullFile else return null
        }

        return try {
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.RGB_565
                if (sourceFile != thumbFile) {
                    inSampleSize = 3
                }
            }
            val bmp = BitmapFactory.decodeFile(sourceFile.absolutePath, opts) ?: return null
            thumbCache.put(key, bmp)
            bmp
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun loadFullPageBitmap(context: Context, chapterNumber: Int, pageNumber: Int): Bitmap? {
        val fullFile = getFullPageFile(context, chapterNumber, pageNumber)
        if (!fullFile.exists() || fullFile.length() <= MIN_VALID_FILE_BYTES) return null
        return try {
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeFile(fullFile.absolutePath, opts)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Ensures both Page 4 and Page 7 JPEG images (plus thumbnails) are cached locally for a chapter.
     * Reuses the user's offline chapter PDF if already downloaded; otherwise downloads a temporary PDF,
     * renders only pages 4 & 7 with PdfRenderer, saves compact JPEGs, and deletes the temp PDF.
     */
    suspend fun ensureChapterPagesCached(
        context: Context,
        chapter: BookChapter,
        onStageChange: (String) -> Unit = {}
    ): Boolean {
        val appContext = context.applicationContext
        val allPresent = pageSpecs.all { spec ->
            val full = getFullPageFile(appContext, chapter.chapterNumber, spec.pageNumber)
            val thumb = getThumbFile(appContext, chapter.chapterNumber, spec.pageNumber)
            full.exists() && full.length() > MIN_VALID_FILE_BYTES &&
                thumb.exists() && thumb.length() > MIN_VALID_FILE_BYTES
        }
        if (allPresent) return true

        val existingPdf = BookMeaningsDataLoader.getLocalPdfFile(appContext, chapter.chapterNumber)
        val hasLocalPdf = existingPdf.exists() && existingPdf.length() > MIN_VALID_FILE_BYTES

        var tempPdf: File? = null
        val pdfFile = if (hasLocalPdf) {
            existingPdf
        } else {
            onStageChange("Downloading Lesson ${chapter.chapterNumber}...")
            val tmp = File(appContext.cacheDir, "listening_tmp_ch_${chapter.chapterNumber}.pdf")
            tempPdf = tmp
            val downloaded = downloadPdfToFile(chapter.pdfRawUrl, tmp)
            if (!downloaded) {
                tmp.delete()
                return false
            }
            tmp
        }

        return try {
            onStageChange("Extracting pages 4 & 7 for Lesson ${chapter.chapterNumber}...")
            renderMutex.withLock {
                renderSelectedPages(appContext, chapter.chapterNumber, pdfFile)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            tempPdf?.let { if (it.exists()) it.delete() }
        }
    }

    private fun downloadPdfToFile(url: String, destFile: File): Boolean {
        val partFile = File(destFile.parentFile, "${destFile.name}.part")
        return try {
            if (partFile.exists()) partFile.delete()
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return false
                val body = response.body ?: return false
                body.byteStream().use { input ->
                    partFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
            if (partFile.exists() && partFile.length() > MIN_VALID_FILE_BYTES) {
                if (destFile.exists()) destFile.delete()
                if (!partFile.renameTo(destFile)) {
                    partFile.copyTo(destFile, overwrite = true)
                    partFile.delete()
                }
                true
            } else {
                partFile.delete()
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            if (partFile.exists()) partFile.delete()
            false
        }
    }

    private fun renderSelectedPages(context: Context, chapterNumber: Int, pdfFile: File): Boolean {
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        var savedCount = 0
        try {
            pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(pfd)
            val totalPages = renderer.pageCount

            for (spec in pageSpecs) {
                if (spec.pageIndexZeroBased >= totalPages) continue
                val fullFile = getFullPageFile(context, chapterNumber, spec.pageNumber)
                val thumbFile = getThumbFile(context, chapterNumber, spec.pageNumber)

                val fullExists = fullFile.exists() && fullFile.length() > MIN_VALID_FILE_BYTES
                val thumbExists = thumbFile.exists() && thumbFile.length() > MIN_VALID_FILE_BYTES
                if (fullExists && thumbExists) {
                    savedCount++
                    continue
                }

                val page = renderer.openPage(spec.pageIndexZeroBased)
                val fullBitmap: Bitmap
                try {
                    val aspect = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                    val renderW = FULL_TARGET_WIDTH_PX
                    val renderH = (renderW * aspect).roundToInt().coerceAtLeast(1)
                    fullBitmap = Bitmap.createBitmap(renderW, renderH, Bitmap.Config.ARGB_8888)
                    fullBitmap.eraseColor(Color.WHITE)
                    page.render(fullBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                } finally {
                    page.close()
                }

                var thumbBitmap: Bitmap? = null
                try {
                    if (!fullExists) {
                        writeBitmapAtomically(fullBitmap, fullFile, FULL_JPEG_QUALITY)
                    }
                    if (!thumbExists) {
                        val thumbH = (THUMB_TARGET_WIDTH_PX * (fullBitmap.height.toFloat() / fullBitmap.width.toFloat()))
                            .roundToInt()
                            .coerceAtLeast(1)
                        thumbBitmap = Bitmap.createScaledBitmap(fullBitmap, THUMB_TARGET_WIDTH_PX, thumbH, true)
                        writeBitmapAtomically(thumbBitmap, thumbFile, THUMB_JPEG_QUALITY)
                        thumbCache.remove(pageKey(chapterNumber, spec.pageNumber))
                    }
                    savedCount++
                } finally {
                    thumbBitmap?.let { if (!it.isRecycled && it != fullBitmap) it.recycle() }
                    if (!fullBitmap.isRecycled) fullBitmap.recycle()
                }
            }
            return savedCount > 0
        } finally {
            runCatching { renderer?.close() }
            runCatching { pfd?.close() }
        }
    }

    private fun writeBitmapAtomically(bitmap: Bitmap, destFile: File, quality: Int) {
        val partFile = File(destFile.parentFile, "${destFile.name}.part")
        if (partFile.exists()) partFile.delete()
        partFile.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        if (destFile.exists()) destFile.delete()
        if (!partFile.renameTo(destFile)) {
            partFile.copyTo(destFile, overwrite = true)
            partFile.delete()
        }
    }

    fun clearAllCachedPages(context: Context) {
        thumbCache.evictAll()
        getFullPagesDir(context).deleteRecursively()
    }
}
