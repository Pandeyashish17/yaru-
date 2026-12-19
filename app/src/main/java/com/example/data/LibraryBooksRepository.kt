package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class LibraryBook(
    val id: String = "",
    val category: String = "",
    val title: String = "",
    val sizeLabel: String = "",
    val url: String = "",
    val coverAsset: String = "",
    val format: String = "pdf"
) {
    fun isEpub(): Boolean {
        return format.equals("epub", ignoreCase = true) ||
            url.endsWith(".epub", ignoreCase = true)
    }
}

data class QuestionsPracticeLink(
    val id: String,
    val title: String,
    val url: String
)

@JsonClass(generateAdapter = true)
internal data class LibraryBooksRoot(
    val books: List<LibraryBook> = emptyList()
)

object LibraryBooksRepository {

    val questionsPracticeLinks: List<QuestionsPracticeLink> = listOf(
        QuestionsPracticeLink(
            id = "ashish",
            title = "Ashish language institute",
            url = "https://drive.google.com/drive/folders/12C0IQZSmib9DHHr55xnWNyT1yl7QB7qJ"
        ),
        QuestionsPracticeLink(
            id = "ganada",
            title = "Ganada language institute",
            url = "https://drive.google.com/drive/folders/1269mwYyhSoGGrWAe21Favgfh3v9Ri3WB"
        ),
        QuestionsPracticeLink(
            id = "lotus",
            title = "Lotus institute",
            url = "https://drive.google.com/drive/folders/16f-oJs81osZ3Uvq60L4dfOIzgzLUr_-u"
        ),
        QuestionsPracticeLink(
            id = "sets",
            title = "Sets",
            url = "https://drive.google.com/drive/folders/17E2xcAsN9EyXJHRVVWIXvMiKWpnEIuus"
        )
    )

    @Volatile
    private var cachedBooks: List<LibraryBook>? = null

    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private val adapter by lazy { moshi.adapter(LibraryBooksRoot::class.java) }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private val coverCache = object : LruCache<String, Bitmap>(128) {}

    fun loadBooks(context: Context): List<LibraryBook> {
        cachedBooks?.let { return it }
        synchronized(this) {
            cachedBooks?.let { return it }
            val json = context.assets.open("books/library_books.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseJson(json)
            cachedBooks = parsed
            return parsed
        }
    }

    internal fun parseJson(rawJson: String): List<LibraryBook> {
        val root = adapter.fromJson(rawJson) ?: return emptyList()
        return root.books.filter { it.id.isNotBlank() && it.title.isNotBlank() && it.url.isNotBlank() }
    }

    fun loadCoverBitmap(context: Context, coverAsset: String): Bitmap? {
        if (coverAsset.isBlank()) return null
        coverCache.get(coverAsset)?.let { cached ->
            if (!cached.isRecycled) return cached
        }
        return try {
            context.assets.open(coverAsset).use { input ->
                BitmapFactory.decodeStream(input)?.also { bmp ->
                    coverCache.put(coverAsset, bmp)
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun getBooksDir(context: Context): File {
        val dir = File(context.filesDir, "library_books")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getLocalPdfFile(context: Context, bookId: String): File {
        return File(getBooksDir(context), "$bookId.pdf")
    }

    fun getLocalEpubFile(context: Context, bookId: String): File {
        return File(getBooksDir(context), "$bookId.epub")
    }

    fun getLocalBookFile(context: Context, book: LibraryBook): File {
        return if (book.isEpub()) {
            getLocalEpubFile(context, book.id)
        } else {
            getLocalPdfFile(context, book.id)
        }
    }

    fun findLocalBookFile(context: Context, bookId: String, book: LibraryBook? = null): File? {
        val preferred = if (book?.isEpub() == true) {
            listOf(getLocalEpubFile(context, bookId), getLocalPdfFile(context, bookId))
        } else {
            listOf(getLocalPdfFile(context, bookId), getLocalEpubFile(context, bookId))
        }
        return preferred.firstOrNull { it.exists() && it.length() > 256L }
    }

    fun isFileEpub(file: File, book: LibraryBook? = null): Boolean {
        if (!file.exists() || file.length() < 4L) {
            return book?.isEpub() == true
        }
        return try {
            file.inputStream().use { input ->
                val header = ByteArray(4)
                val read = input.read(header)
                if (read >= 2 && header[0] == 'P'.code.toByte() && header[1] == 'K'.code.toByte()) {
                    true
                } else if (read >= 4 &&
                    header[0] == '%'.code.toByte() &&
                    header[1] == 'P'.code.toByte() &&
                    header[2] == 'D'.code.toByte() &&
                    header[3] == 'F'.code.toByte()
                ) {
                    false
                } else {
                    file.extension.equals("epub", ignoreCase = true) || book?.isEpub() == true
                }
            }
        } catch (_: Exception) {
            file.extension.equals("epub", ignoreCase = true) || book?.isEpub() == true
        }
    }

    fun isDownloaded(context: Context, bookId: String): Boolean {
        return findLocalBookFile(context, bookId) != null
    }

    fun getDownloadedBookIds(context: Context): Set<String> {
        val dir = getBooksDir(context)
        val files = dir.listFiles() ?: return emptySet()
        return files.asSequence()
            .filter {
                it.isFile &&
                    (it.name.endsWith(".pdf") || it.name.endsWith(".epub")) &&
                    it.length() > 256L
            }
            .map { it.name.removeSuffix(".pdf").removeSuffix(".epub") }
            .toSet()
    }

    private const val READING_PREFS_NAME = "library_book_reading_prefs"
    private const val KEY_LAST_PAGE_PREFIX = "last_page_"

    private fun readingPrefs(context: Context) =
        context.applicationContext.getSharedPreferences(READING_PREFS_NAME, Context.MODE_PRIVATE)

    fun getLastReadPage(context: Context, bookId: String): Int {
        if (bookId.isBlank()) return 0
        return readingPrefs(context).getInt("$KEY_LAST_PAGE_PREFIX$bookId", 0).coerceAtLeast(0)
    }

    fun saveLastReadPage(context: Context, bookId: String, pageIndex: Int) {
        if (bookId.isBlank()) return
        readingPrefs(context).edit().putInt("$KEY_LAST_PAGE_PREFIX$bookId", pageIndex.coerceAtLeast(0)).apply()
    }

    fun clearLastReadPage(context: Context, bookId: String) {
        if (bookId.isBlank()) return
        readingPrefs(context).edit().remove("$KEY_LAST_PAGE_PREFIX$bookId").apply()
    }

    fun deleteBookPdf(context: Context, bookId: String): Boolean {
        return deleteBookFile(context, bookId)
    }

    fun deleteBookFile(context: Context, bookId: String): Boolean {
        clearLastReadPage(context, bookId)
        val pdfFile = getLocalPdfFile(context, bookId)
        val epubFile = getLocalEpubFile(context, bookId)
        val pdfOk = !pdfFile.exists() || pdfFile.delete()
        val epubOk = !epubFile.exists() || epubFile.delete()
        return pdfOk && epubOk
    }

    fun downloadBookPdf(
        context: Context,
        book: LibraryBook,
        onProgress: (Float) -> Unit
    ): Boolean {
        return downloadBookFile(context, book, onProgress)
    }

    fun downloadBookFile(
        context: Context,
        book: LibraryBook,
        onProgress: (Float) -> Unit
    ): Boolean {
        val tempFile = File(getBooksDir(context), "${book.id}.download.tmp")
        if (tempFile.exists()) tempFile.delete()

        return try {
            val request = Request.Builder()
                .url(book.url)
                .header("User-Agent", "Mozilla/5.0")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return false
                val body = response.body ?: return false
                val totalBytes = body.contentLength()
                var downloadedBytes = 0L
                var lastReportedPct = -1

                body.byteStream().use { input ->
                    tempFile.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            if (totalBytes > 0L) {
                                val pct = ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                if (pct != lastReportedPct) {
                                    lastReportedPct = pct
                                    onProgress(pct / 100f)
                                }
                            } else {
                                onProgress(-1f)
                            }
                        }
                        output.flush()
                    }
                }

                if (tempFile.length() < 256L) {
                    tempFile.delete()
                    return false
                }

                val isEpub = isFileEpub(tempFile, book)
                val destFile = if (isEpub) getLocalEpubFile(context, book.id) else getLocalPdfFile(context, book.id)
                val staleOther = if (isEpub) getLocalPdfFile(context, book.id) else getLocalEpubFile(context, book.id)
                if (staleOther.exists()) staleOther.delete()
                if (destFile.exists()) destFile.delete()

                if (!tempFile.renameTo(destFile)) {
                    tempFile.copyTo(destFile, overwrite = true)
                    tempFile.delete()
                }
                onProgress(1f)
                true
            }
        } catch (_: Exception) {
            if (tempFile.exists()) tempFile.delete()
            false
        }
    }
}
