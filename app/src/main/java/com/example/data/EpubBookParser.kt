package com.example.data

import org.w3c.dom.Element
import org.w3c.dom.Node
import org.w3c.dom.NodeList
import java.io.ByteArrayInputStream
import java.io.File
import java.net.URLDecoder
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

data class EpubChapter(
    val index: Int,
    val title: String,
    val zipEntryPath: String
)

data class EpubDocument(
    val bookTitle: String,
    val chapters: List<EpubChapter>,
    val mimeByPath: Map<String, String>
)

class EpubSession internal constructor(
    private val zipFile: ZipFile,
    val document: EpubDocument
) {
    private val lock = Any()
    private val lowerEntryNameMap: Map<String, String> by lazy {
        val map = HashMap<String, String>()
        val entries = zipFile.entries()
        while (entries.hasMoreElements()) {
            val name = entries.nextElement().name
            map[name.lowercase(Locale.ROOT)] = name
        }
        map
    }

    fun readBytes(zipEntryPath: String): ByteArray? {
        val clean = EpubBookParser.decodeZipPath(zipEntryPath)
        synchronized(lock) {
            val entry: ZipEntry = zipFile.getEntry(clean)
                ?: lowerEntryNameMap[clean.lowercase(Locale.ROOT)]?.let { zipFile.getEntry(it) }
                ?: return null
            return zipFile.getInputStream(entry).use { it.readBytes() }
        }
    }

    fun mimeTypeFor(zipEntryPath: String): String {
        val clean = EpubBookParser.decodeZipPath(zipEntryPath)
        document.mimeByPath[clean]?.let { return it }
        document.mimeByPath.entries.firstOrNull {
            it.key.equals(clean, ignoreCase = true)
        }?.let { return it.value }

        return when (clean.substringAfterLast('.', "").lowercase(Locale.ROOT)) {
            "xhtml" -> "application/xhtml+xml"
            "html", "htm" -> "text/html"
            "css" -> "text/css"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            "svg" -> "image/svg+xml"
            "ttf" -> "font/ttf"
            "otf" -> "font/otf"
            "woff" -> "font/woff"
            "woff2" -> "font/woff2"
            "js" -> "application/javascript"
            else -> "application/octet-stream"
        }
    }

    fun close() {
        synchronized(lock) {
            try {
                zipFile.close()
            } catch (_: Exception) {
            }
        }
    }
}

object EpubBookParser {

    fun openSession(file: File): EpubSession {
        val zipFile = ZipFile(file)
        return try {
            val document = parseZip(zipFile)
            if (document.chapters.isEmpty()) {
                zipFile.close()
                throw IllegalStateException("No readable chapters found inside EPUB.")
            }
            EpubSession(zipFile, document)
        } catch (e: Exception) {
            try {
                zipFile.close()
            } catch (_: Exception) {
            }
            throw e
        }
    }

    internal fun parseZip(zipFile: ZipFile): EpubDocument {
        fun readEntry(path: String): ByteArray? {
            val exact = zipFile.getEntry(path)
            if (exact != null) return zipFile.getInputStream(exact).use { it.readBytes() }
            val entries = zipFile.entries()
            while (entries.hasMoreElements()) {
                val e = entries.nextElement()
                if (e.name.equals(path, ignoreCase = true)) {
                    return zipFile.getInputStream(e).use { it.readBytes() }
                }
            }
            return null
        }

        val containerBytes = readEntry("META-INF/container.xml")
        var opfPath = containerBytes?.let { parseContainerOpfPath(it) }
        if (opfPath.isNullOrBlank()) {
            val entries = zipFile.entries()
            while (entries.hasMoreElements()) {
                val name = entries.nextElement().name
                if (name.endsWith(".opf", ignoreCase = true)) {
                    opfPath = name
                    break
                }
            }
        }
        val safeOpfPath = opfPath ?: throw IllegalStateException("Invalid EPUB: missing OPF package.")
        val opfBytes = readEntry(safeOpfPath)
            ?: throw IllegalStateException("Invalid EPUB: package file $safeOpfPath not found.")

        val opfDir = safeOpfPath.substringBeforeLast('/', "")
        val parsedOpf = parseOpf(opfBytes, opfDir)

        val tocTitles = mutableMapOf<String, String>()
        parsedOpf.ncxPath?.let { ncxPath ->
            val ncxDir = ncxPath.substringBeforeLast('/', "")
            readEntry(ncxPath)?.let { ncxBytes ->
                tocTitles.putAll(parseNcxTitles(ncxBytes, ncxDir))
            }
        }
        if (tocTitles.isEmpty()) {
            parsedOpf.navPath?.let { navPath ->
                val navDir = navPath.substringBeforeLast('/', "")
                readEntry(navPath)?.let { navBytes ->
                    tocTitles.putAll(parseNavTitles(navBytes, navDir))
                }
            }
        }

        val chapters = parsedOpf.spinePaths.mapIndexed { index, entryPath ->
            val fallbackTitle = cleanFilenameTitle(entryPath, index)
            val resolvedTitle = tocTitles[entryPath]
                ?: tocTitles.entries.firstOrNull { it.key.equals(entryPath, ignoreCase = true) }?.value
                ?: fallbackTitle
            EpubChapter(
                index = index,
                title = resolvedTitle,
                zipEntryPath = entryPath
            )
        }

        return EpubDocument(
            bookTitle = parsedOpf.title,
            chapters = chapters,
            mimeByPath = parsedOpf.mimeByPath
        )
    }

    internal data class ParsedOpf(
        val title: String,
        val spinePaths: List<String>,
        val mimeByPath: Map<String, String>,
        val ncxPath: String?,
        val navPath: String?
    )

    internal fun parseContainerOpfPath(containerXml: ByteArray): String? {
        return try {
            val doc = parseXmlDocument(containerXml) ?: return null
            val elements = doc.getElementsByTagName("*").asElements()
            for (elem in elements) {
                if (elem.tagName.localXmlName() == "rootfile") {
                    val path = elem.getAttribute("full-path")
                    if (path.isNotBlank()) return decodeZipPath(path)
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    internal fun parseOpf(opfXml: ByteArray, opfDir: String): ParsedOpf {
        val doc = parseXmlDocument(opfXml)
            ?: throw IllegalStateException("Invalid EPUB: unable to parse OPF XML.")
        var title = ""
        val manifestPathById = linkedMapOf<String, String>()
        val manifestMimeById = linkedMapOf<String, String>()
        val mimeByPath = linkedMapOf<String, String>()
        val spineIds = mutableListOf<String>()
        var spineTocAttr: String? = null
        var ncxPath: String? = null
        var navPath: String? = null

        val elements = doc.getElementsByTagName("*").asElements()
        for (elem in elements) {
            when (elem.tagName.localXmlName()) {
                "title" -> {
                    val t = elem.textContent?.trim().orEmpty()
                    if (title.isBlank() && t.isNotBlank()) title = t
                }
                "item" -> {
                    val id = elem.getAttribute("id")
                    val href = elem.getAttribute("href")
                    val mediaType = elem.getAttribute("media-type")
                    val properties = elem.getAttribute("properties")
                    if (id.isNotBlank() && href.isNotBlank()) {
                        val resolved = resolveZipPath(opfDir, href)
                        manifestPathById[id] = resolved
                        manifestMimeById[id] = mediaType
                        if (mediaType.isNotBlank()) {
                            mimeByPath[resolved] = mediaType
                        }
                        if (mediaType == "application/x-dtbncx+xml") {
                            ncxPath = resolved
                        }
                        if (properties.split(' ').any { it == "nav" }) {
                            navPath = resolved
                        }
                    }
                }
                "spine" -> {
                    val toc = elem.getAttribute("toc")
                    if (toc.isNotBlank()) spineTocAttr = toc
                }
                "itemref" -> {
                    val idref = elem.getAttribute("idref")
                    if (idref.isNotBlank()) spineIds.add(idref)
                }
            }
        }

        if (ncxPath == null && !spineTocAttr.isNullOrBlank()) {
            ncxPath = manifestPathById[spineTocAttr]
        }

        val spinePaths = spineIds.mapNotNull { id ->
            val path = manifestPathById[id] ?: return@mapNotNull null
            val mime = manifestMimeById[id].orEmpty().lowercase(Locale.ROOT)
            val isHtml = mime.contains("html") ||
                mime.contains("xhtml") ||
                path.endsWith(".html", ignoreCase = true) ||
                path.endsWith(".xhtml", ignoreCase = true) ||
                path.endsWith(".htm", ignoreCase = true)
            if (isHtml) path else null
        }

        return ParsedOpf(
            title = title,
            spinePaths = spinePaths,
            mimeByPath = mimeByPath,
            ncxPath = ncxPath,
            navPath = navPath
        )
    }

    internal fun parseNcxTitles(ncxXml: ByteArray, ncxDir: String): Map<String, String> {
        val result = linkedMapOf<String, String>()
        return try {
            val doc = parseXmlDocument(ncxXml) ?: return result
            val navPoints = doc.getElementsByTagName("*").asElements()
                .filter { it.tagName.localXmlName() == "navPoint" }
            for (point in navPoints) {
                val children = point.childNodes
                var label = ""
                var src = ""
                for (i in 0 until children.length) {
                    val child = children.item(i) as? Element ?: continue
                    when (child.tagName.localXmlName()) {
                        "navLabel" -> {
                            val t = child.getElementsByTagName("*").asElements()
                                .firstOrNull { it.tagName.localXmlName() == "text" }
                                ?.textContent?.trim().orEmpty()
                            if (t.isNotBlank()) label = t
                        }
                        "content" -> {
                            val s = child.getAttribute("src").substringBefore('#')
                            if (s.isNotBlank()) src = s
                        }
                    }
                }
                if (label.isNotBlank() && src.isNotBlank()) {
                    val resolved = resolveZipPath(ncxDir, src)
                    result.putIfAbsent(resolved, label)
                }
            }
            result
        } catch (_: Exception) {
            result
        }
    }

    internal fun parseNavTitles(navXml: ByteArray, navDir: String): Map<String, String> {
        val result = linkedMapOf<String, String>()
        return try {
            val doc = parseXmlDocument(navXml) ?: return result
            val navs = doc.getElementsByTagName("*").asElements()
                .filter { it.tagName.localXmlName() == "nav" }
            for (nav in navs) {
                val links = nav.getElementsByTagName("*").asElements()
                    .filter { it.tagName.localXmlName() == "a" }
                for (a in links) {
                    val href = a.getAttribute("href").substringBefore('#')
                    val label = a.textContent?.trim().orEmpty()
                    if (href.isNotBlank() && label.isNotBlank()) {
                        val resolved = resolveZipPath(navDir, href)
                        result.putIfAbsent(resolved, label)
                    }
                }
            }
            result
        } catch (_: Exception) {
            result
        }
    }

    internal fun resolveZipPath(baseDir: String, relativeHref: String): String {
        val decodedHref = decodeZipPath(relativeHref).substringBefore('#').substringBefore('?')
        val combined = if (baseDir.isBlank() || decodedHref.startsWith("/")) {
            decodedHref.trimStart('/')
        } else {
            "${baseDir.trimEnd('/')}/$decodedHref"
        }
        val stack = ArrayDeque<String>()
        for (segment in combined.split('/')) {
            when (segment) {
                "", "." -> Unit
                ".." -> if (stack.isNotEmpty()) stack.removeLast()
                else -> stack.addLast(segment)
            }
        }
        return stack.joinToString("/")
    }

    internal fun decodeZipPath(raw: String): String {
        return try {
            URLDecoder.decode(raw, "UTF-8")
        } catch (_: Exception) {
            raw
        }.trimStart('/')
    }

    private fun cleanFilenameTitle(entryPath: String, index: Int): String {
        val base = entryPath.substringAfterLast('/').substringBeforeLast('.')
        return if (base.equals("titlepage", ignoreCase = true) ||
            base.equals("cover", ignoreCase = true)
        ) {
            "Cover"
        } else {
            "Section ${index + 1}"
        }
    }

    private fun String.localXmlName(): String = substringAfterLast(':')

    private fun NodeList.asElements(): List<Element> {
        val out = ArrayList<Element>(length)
        for (i in 0 until length) {
            val node = item(i)
            if (node.nodeType == Node.ELEMENT_NODE && node is Element) {
                out.add(node)
            }
        }
        return out
    }

    private fun parseXmlDocument(bytes: ByteArray): org.w3c.dom.Document? {
        val text = bytes.toString(Charsets.UTF_8)
            .removePrefix("\uFEFF")
            .trimStart()
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            isValidating = false
            runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
            runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
            runCatching { setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false) }
        }
        return runCatching {
            factory.newDocumentBuilder().parse(ByteArrayInputStream(text.toByteArray(Charsets.UTF_8)))
        }.getOrNull()
    }
}
