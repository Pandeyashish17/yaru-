package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.BookMeaningsDataLoader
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
