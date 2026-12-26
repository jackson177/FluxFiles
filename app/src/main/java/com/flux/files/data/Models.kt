package com.flux.files.data

import java.io.File

enum class FilterCategory(val label: String) {
    ALL("All"),
    IMAGES("Images"),
    VIDEOS("Videos"),
    DOCS("Docs"),
}

enum class SortOrder(val label: String) {
    DATE("Date modified"),
    NAME("Name"),
    SIZE("Size"),
    TYPE("Type"),
}

enum class FileKind {
    FOLDER,
    IMAGE,
    VIDEO,
    AUDIO,
    PDF,
    DOC,
    ARCHIVE,
    APK,
    CODE,
    OTHER,
}

data class FileItem(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val size: Long,
    val lastModified: Long,
    val childCount: Int = 0,
    val kind: FileKind = FileKind.OTHER,
) {
    val file: File get() = File(path)
    val extension: String get() = if (isDirectory) "" else file.extension.lowercase()
}

data class BinItem(
    val id: String,
    val originalPath: String,
    val binPath: String,
    val name: String,
    val isDirectory: Boolean,
    val size: Long,
    val deletedAt: Long,
    val kind: FileKind,
)

data class CollectionCard(
    val title: String,
    val subtitle: String,
    val category: String,
    val kind: FileKind,
    val containerColor: Long,
    val accentColor: Long,
    val previewPath: String? = null,
)

data class StorageStats(
    val usedBytes: Long,
    val totalBytes: Long,
) {
    val fraction: Float get() = if (totalBytes <= 0L) 0f else (usedBytes.toFloat() / totalBytes).coerceIn(0f, 1f)
    val freeBytes: Long get() = (totalBytes - usedBytes).coerceAtLeast(0L)
}

data class JunkReport(
    val files: List<File>,
    val totalBytes: Long,
)
