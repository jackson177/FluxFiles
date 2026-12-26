package com.flux.files.data

import java.io.File
import java.io.IOException
import java.nio.file.*
import java.nio.file.attribute.BasicFileAttributes
import java.util.Locale

/** A single, immutable-by-convention snapshot shared by the home cards and result lists. */
internal class StorageIndex(
    val groups: Map<String, List<FileItem>> = emptyMap(),
    val recent: List<FileItem> = emptyList(),
) {
    val totals = groups.mapValues { (_, files) -> files.size to files.sumOf { it.size } }

    fun results(key: String, order: SortOrder, ascending: Boolean): List<FileItem> {
        val rows = groups[key].orEmpty()
        if (key == "Large") return rows.sortedByDescending { it.size }
        val sorted = when (order) {
            SortOrder.NAME -> rows.sortedBy { it.name.lowercase(Locale.ROOT) }
            SortOrder.SIZE -> rows.sortedByDescending { it.size }
            SortOrder.TYPE -> rows.sortedBy { it.extension }
            SortOrder.DATE -> rows.sortedByDescending { it.lastModified }
        }
        return if (ascending && order != SortOrder.NAME) sorted.asReversed() else sorted
    }

    companion object {
        val categories = listOf("Images", "Videos", "Audio", "Docs", "Archives", "APKs")
        private val ignored = setOf(".thumbnails", ".trash", ".trashed", "lost+found", ".recyclebin")
        private val shot = Regex("screen[ _-]?shots?", RegexOption.IGNORE_CASE)
        private val download = Regex("downloads?", RegexOption.IGNORE_CASE)

        fun scan(roots: List<File>, hidden: Boolean, cancelled: () -> Boolean = { false }): StorageIndex {
            val groups = mutableMapOf<String, MutableList<FileItem>>()
            categories.forEach { groups[it] = mutableListOf() }
            val recent = java.util.PriorityQueue<FileItem>(compareBy { it.lastModified })
            val visited = HashSet<Path>()
            for (volume in roots) {
                if (cancelled()) break
                val root = runCatching { volume.canonicalFile.toPath() }.getOrNull() ?: continue
                try {
                    // No FOLLOW_LINKS. Android/media is shared, unlike Android/data and Android/obb.
                    Files.walkFileTree(root, object : SimpleFileVisitor<Path>() {
                        override fun preVisitDirectory(dir: Path, attrs: BasicFileAttributes): FileVisitResult {
                            if (cancelled()) return FileVisitResult.TERMINATE
                            val name = dir.fileName?.toString()?.lowercase(Locale.ROOT).orEmpty()
                            if (dir != root && ((!hidden && name.startsWith('.')) || name in ignored ||
                                (dir.parent?.fileName?.toString().equals("android", true) &&
                                    (name == "data" || name == "obb")))) return FileVisitResult.SKIP_SUBTREE
                            return if (visited.add(dir)) FileVisitResult.CONTINUE else FileVisitResult.SKIP_SUBTREE
                        }

                        override fun visitFileFailed(file: Path, exc: IOException) = FileVisitResult.CONTINUE

                        override fun visitFile(path: Path, attrs: BasicFileAttributes): FileVisitResult {
                            if (cancelled()) return FileVisitResult.TERMINATE
                            val name = path.fileName.toString()
                            if (!attrs.isRegularFile || (!hidden && name.startsWith('.')) ||
                                name.startsWith(".trashed-", true) || name.startsWith(".pending-", true))
                                return FileVisitResult.CONTINUE
                            val kind = fileType(name.substringAfterLast('.', "").lowercase(Locale.ROOT))
                            val item = FileItem(path.toString(), name, false, attrs.size(),
                                attrs.lastModifiedTime().toMillis(), kind = kind)
                            fun add(key: String) { groups.getOrPut(key) { mutableListOf() }.add(item) }
                            when (kind) {
                                FileKind.IMAGE -> add("Images")
                                FileKind.VIDEO -> add("Videos")
                                FileKind.AUDIO -> add("Audio")
                                FileKind.PDF, FileKind.DOC, FileKind.CODE -> add("Docs")
                                FileKind.ARCHIVE -> add("Archives")
                                FileKind.APK -> add("APKs")
                                else -> Unit
                            }
                            val folders = root.relativize(path.parent)
                            if (kind == FileKind.IMAGE && (shot.containsMatchIn(name) || folders.any { shot.matches(it.toString()) }))
                                add("Screenshots")
                            if (folders.any { download.matches(it.toString()) }) add("Downloads")
                            if (folders.any { it.toString().equals("DCIM", true) }) add("DCIM")
                            if (item.size >= 50L * 1024 * 1024) add("Large")
                            recent.add(item)
                            if (recent.size > 40) recent.poll()
                            return FileVisitResult.CONTINUE
                        }
                    })
                } catch (_: IOException) {
                    // A removable volume can disappear mid-scan.
                } catch (_: SecurityException) {
                    // Storage access can change while a scan is running.
                }
            }
            return StorageIndex(groups, recent.sortedByDescending { it.lastModified })
        }
    }
}

internal fun fileType(extension: String): FileKind = when (extension) {
    "jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif", "avif", "jxl", "tif", "tiff", "dng" -> FileKind.IMAGE
    "mp4", "mkv", "webm", "mov", "avi", "3gp", "m4v", "mpeg", "mpg", "flv", "wmv", "m2ts" -> FileKind.VIDEO
    "mp3", "m4a", "wav", "ogg", "flac", "aac", "opus", "amr", "aiff", "wma" -> FileKind.AUDIO
    "pdf" -> FileKind.PDF
    "doc", "docx", "txt", "md", "rtf", "xls", "xlsx", "csv", "ppt", "pptx", "json", "xml", "odt", "ods", "odp", "epub" -> FileKind.DOC
    "zip", "rar", "7z", "tar", "gz", "bz2", "xz", "tgz" -> FileKind.ARCHIVE
    "apk", "apks", "xapk" -> FileKind.APK
    "kt", "java", "py", "js", "ts", "html", "css", "c", "cpp", "rs", "go", "sh" -> FileKind.CODE
    else -> FileKind.OTHER
}
