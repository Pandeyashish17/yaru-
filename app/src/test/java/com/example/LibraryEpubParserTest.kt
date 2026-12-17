package com.example

import com.example.data.EpubBookParser
import com.example.data.LibraryBooksRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class LibraryEpubParserTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun openSession_parsesOpfSpineNcxAndReadsResources() {
        val epubFile = File(tempFolder.root, "sample.epub")
        ZipOutputStream(FileOutputStream(epubFile)).use { zos ->
            fun addEntry(name: String, content: String) {
                zos.putNextEntry(ZipEntry(name))
                zos.write(content.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }

            addEntry("mimetype", "application/epub+zip")
            addEntry(
                "META-INF/container.xml",
                """
                <?xml version="1.0"?>
                <container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
                  <rootfiles>
                    <rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/>
                  </rootfiles>
                </container>
                """.trimIndent()
            )
            addEntry(
                "OEBPS/content.opf",
                """
                <?xml version="1.0" encoding="utf-8"?>
                <package xmlns="http://www.idpf.org/2007/opf" version="2.0">
                  <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">
                    <dc:title>Sample Korean EPUB</dc:title>
                  </metadata>
                  <manifest>
                    <item id="ncx" href="toc.ncx" media-type="application/x-dtbncx+xml"/>
                    <item id="ch1" href="Text/chapter1.xhtml" media-type="application/xhtml+xml"/>
                    <item id="ch2" href="Text/chapter2.xhtml" media-type="application/xhtml+xml"/>
                    <item id="css" href="Styles/style.css" media-type="text/css"/>
                  </manifest>
                  <spine toc="ncx">
                    <itemref idref="ch1"/>
                    <itemref idref="ch2"/>
                  </spine>
                </package>
                """.trimIndent()
            )
            addEntry(
                "OEBPS/toc.ncx",
                """
                <?xml version="1.0" encoding="utf-8"?>
                <ncx xmlns="http://www.daisy.org/z3986/2005/ncx/" version="2005-1">
                  <navMap>
                    <navPoint id="np-1" playOrder="1">
                      <navLabel><text>Lesson 1: 안녕하세요</text></navLabel>
                      <content src="Text/chapter1.xhtml#top"/>
                    </navPoint>
                    <navPoint id="np-2" playOrder="2">
                      <navLabel><text>Lesson 2: 감사합니다</text></navLabel>
                      <content src="Text/chapter2.xhtml"/>
                    </navPoint>
                  </navMap>
                </ncx>
                """.trimIndent()
            )
            addEntry("OEBPS/Text/chapter1.xhtml", "<html><body><h1>안녕하세요</h1></body></html>")
            addEntry("OEBPS/Text/chapter2.xhtml", "<html><body><h1>감사합니다</h1></body></html>")
            addEntry("OEBPS/Styles/style.css", "body { color: #222; }")
        }

        assertTrue(LibraryBooksRepository.isFileEpub(epubFile))

        val session = EpubBookParser.openSession(epubFile)
        try {
            assertEquals("Sample Korean EPUB", session.document.bookTitle)
            assertEquals(2, session.document.chapters.size)
            assertEquals("Lesson 1: 안녕하세요", session.document.chapters[0].title)
            assertEquals("OEBPS/Text/chapter1.xhtml", session.document.chapters[0].zipEntryPath)
            assertEquals("Lesson 2: 감사합니다", session.document.chapters[1].title)
            assertEquals("text/css", session.mimeTypeFor("OEBPS/Styles/style.css"))
            assertTrue(session.readBytes("OEBPS/Text/chapter1.xhtml")?.toString(Charsets.UTF_8)?.contains("안녕하세요") == true)
        } finally {
            session.close()
        }
    }

    @Test
    fun isFileEpub_detectsPdfMagicBytesAsFalse() {
        val pdfFile = File(tempFolder.root, "sample.pdf")
        pdfFile.writeBytes("%PDF-1.4\n%fake-pdf-content".toByteArray(Charsets.US_ASCII))
        assertFalse(LibraryBooksRepository.isFileEpub(pdfFile))
    }

    @Test
    fun resolveZipPath_normalizesParentDirectorySegments() {
        assertEquals(
            "OEBPS/Images/cover.jpg",
            EpubBookParser.resolveZipPath("OEBPS/Text", "../Images/cover.jpg#anchor")
        )
    }
}
