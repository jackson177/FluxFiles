package com.flux.files.data

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

data class ZipItem(
    val name: String,
    val displayName: String,
    val isDirectory: Boolean,
    val size: Long,
    val compressedSize: Long,
)

object ZipOps {
    fun listEntries(zipFile: File): List<ZipItem> {
        return try {
            ZipFile(zipFile).use { zf ->
                val result = mutableListOf<ZipItem>()
                val entries = zf.entries()
                while (entries.hasMoreElements()) {
                    val e = entries.nextElement()
                    val clean = e.name.trimEnd('/')
                    val display = clean.substringAfterLast('/')
                    result.add(
                        ZipItem(
                            name = e.name,
                            displayName = display.ifEmpty { e.name },
                            isDirectory = e.isDirectory,
                            size = e.size.coerceAtLeast(0L),
                            compressedSize = e.compressedSize.coerceAtLeast(0L),
                        )
                    )
                }
                result.sortedWith(compareBy<ZipItem> { !it.isDirectory }.thenBy { it.name.lowercase() })
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun extractAll(zipFile: File, destDir: File): Int {
        var count = 0
        val destCanonical = destDir.canonicalPath
        destDir.mkdirs()
        ZipFile(zipFile).use { zf ->
            val entries = zf.entries()
            while (entries.hasMoreElements()) {
                val e = entries.nextElement()
                val outFile = File(destDir, e.name)
                // Prevent zip-slip path traversal
                if (!outFile.canonicalPath.startsWith(destCanonical + File.separator) &&
                    outFile.canonicalPath != destCanonical
                ) continue
                if (e.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    zf.getInputStream(e).use { input ->
                        BufferedOutputStream(FileOutputStream(outFile)).use { out ->
                            input.copyTo(out)
                        }
                    }
                    count++
                }
            }
        }
        return count
    }

    fun extractSingle(zipFile: File, entryName: String, destDir: File): File? {
        return try {
            val destCanonical = destDir.canonicalPath
            destDir.mkdirs()
            ZipFile(zipFile).use { zf ->
                val e = zf.getEntry(entryName) ?: return null
                val outFile = File(destDir, e.name.trimEnd('/').substringAfterLast('/'))
                if (!outFile.canonicalPath.startsWith(destCanonical + File.separator)) return null
                zf.getInputStream(e).use { input ->
                    BufferedOutputStream(FileOutputStream(outFile)).use { out ->
                        input.copyTo(out)
                    }
                }
                outFile
            }
        } catch (_: Exception) {
            null
        }
    }

    fun compress(
        sources: List<File>,
        destZip: File,
        level: Int = Deflater.DEFAULT_COMPRESSION,
    ): Boolean {
        return try {
            ZipOutputStream(BufferedOutputStream(FileOutputStream(destZip))).use { zos ->
                zos.setLevel(level)
                for (src in sources) {
                    if (!src.exists()) continue
                    if (src.isDirectory) {
                        addFolder(zos, src, src.name)
                    } else {
                        addFile(zos, src, src.name)
                    }
                }
            }
            true
        } catch (_: Exception) {
            runCatching { destZip.delete() }
            false
        }
    }

    private fun addFolder(zos: ZipOutputStream, dir: File, basePath: String) {
        val children = dir.listFiles() ?: return
        if (children.isEmpty()) {
            zos.putNextEntry(ZipEntry("$basePath/"))
            zos.closeEntry()
            return
        }
        for (child in children) {
            val entryPath = "$basePath/${child.name}"
            if (child.isDirectory) addFolder(zos, child, entryPath)
            else addFile(zos, child, entryPath)
        }
    }

    private fun addFile(zos: ZipOutputStream, file: File, entryPath: String) {
        zos.putNextEntry(ZipEntry(entryPath))
        BufferedInputStream(FileInputStream(file)).use { input ->
            input.copyTo(zos)
        }
        zos.closeEntry()
    }
}
