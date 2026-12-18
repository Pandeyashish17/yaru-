package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.BookMeaningsDataLoader
import com.example.data.LibraryBook
import com.example.data.LibraryBooksRepository
import java.io.File

object PdfShareUtils {

    /**
     * Share PDF file via standard Android share sheet (e.g. Gmail, WhatsApp, Telegram, Drive, Bluetooth).
     */
    fun sharePdf(context: Context, chapterNumber: Int, chapterTitle: String) {
        val file = BookMeaningsDataLoader.getLocalPdfFile(context, chapterNumber)
        if (!file.exists() || file.length() < 100) {
            Toast.makeText(context, "Please download Chapter $chapterNumber first to share", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val contentUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "Chapter $chapterNumber $chapterTitle PDF")
                putExtra(Intent.EXTRA_TEXT, "Here is Chapter $chapterNumber ($chapterTitle) Korean Textbook PDF.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Share Chapter $chapterNumber PDF via")
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error sharing PDF: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Share direct clickable download/view link for a textbook chapter PDF.
     */
    fun shareChapterPdfLink(context: Context, chapterNumber: Int, chapterTitle: String) {
        val chapter = BookMeaningsDataLoader.chapters.firstOrNull { it.chapterNumber == chapterNumber }
        val url = chapter?.pdfRawUrl?.trim().orEmpty()
        if (url.isBlank()) {
            Toast.makeText(context, "Chapter link not available", Toast.LENGTH_SHORT).show()
            return
        }
        shareBookLink(context, "Chapter $chapterNumber - $chapterTitle", url)
    }

    /**
     * Share direct link to a library PDF or EPUB so recipients can tap the link to open it directly.
     */
    fun shareBookLink(context: Context, title: String, url: String) {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank()) {
            Toast.makeText(context, "Book link not available", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "$title\n$cleanUrl")
            }
            val chooser = Intent.createChooser(shareIntent, "Share book link via")
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "Error sharing link: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Share downloaded library book file (PDF or EPUB) via FileProvider, or fall back to direct link if not offline yet.
     */
    fun shareBookFile(context: Context, book: LibraryBook) {
        val file = LibraryBooksRepository.findLocalBookFile(context, book.id, book)
        if (file == null || !file.exists() || file.length() <= 256L) {
            shareBookLink(context, book.title, book.url)
            return
        }
        shareOfflineBookFile(
            context = context,
            title = book.title,
            url = book.url,
            file = file,
            isEpub = LibraryBooksRepository.isFileEpub(file, book)
        )
    }

    fun shareOfflineBookFile(
        context: Context,
        title: String,
        url: String,
        file: File,
        isEpub: Boolean
    ) {
        if (!file.exists() || file.length() <= 256L) {
            if (url.isNotBlank()) {
                shareBookLink(context, title, url)
            } else {
                Toast.makeText(context, "Offline book file not found", Toast.LENGTH_SHORT).show()
            }
            return
        }
        try {
            val contentUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val mimeType = if (isEpub) "application/epub+zip" else "application/pdf"
            val extLabel = if (isEpub) "EPUB" else "PDF"
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                if (url.isNotBlank()) {
                    putExtra(Intent.EXTRA_TEXT, "$title ($extLabel)\n$url")
                } else {
                    putExtra(Intent.EXTRA_TEXT, "$title ($extLabel)")
                }
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share $extLabel via")
            context.startActivity(chooser)
        } catch (e: Exception) {
            if (url.isNotBlank()) {
                shareBookLink(context, title, url)
            } else {
                Toast.makeText(context, "Error sharing file: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Open or upload PDF directly in Google Drive app / Drive viewer, with graceful fallback to standard PDF viewers or browser.
     */
    fun openInGoogleDrive(context: Context, chapterNumber: Int, chapterTitle: String) {
        val file = BookMeaningsDataLoader.getLocalPdfFile(context, chapterNumber)
        val chapter = BookMeaningsDataLoader.chapters.firstOrNull { it.chapterNumber == chapterNumber }

        if (file.exists() && file.length() >= 100) {
            try {
                val contentUri: Uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )

                // 1. Try targeting Google Drive app directly
                val driveIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(contentUri, "application/pdf")
                    setPackage("com.google.android.apps.docs")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                if (driveIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(driveIntent)
                    return
                }

                // 2. Try generic ACTION_VIEW for PDF readers (Drive PDF Viewer, Adobe, etc.)
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(contentUri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(viewIntent, "Open PDF with Drive / PDF Viewer")
                context.startActivity(chooser)
                return
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // 3. Fallback if not downloaded or failed: Open online PDF directly in browser / Google Drive web viewer
        chapter?.let { ch ->
            try {
                val googleDocsViewerUrl = "https://docs.google.com/viewer?url=" + Uri.encode(ch.pdfRawUrl)
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(googleDocsViewerUrl))
                context.startActivity(browserIntent)
            } catch (e: Exception) {
                Toast.makeText(context, "Could not open in Drive viewer.", Toast.LENGTH_SHORT).show()
            }
        } ?: run {
            Toast.makeText(context, "Chapter PDF not available", Toast.LENGTH_SHORT).show()
        }
    }
}
