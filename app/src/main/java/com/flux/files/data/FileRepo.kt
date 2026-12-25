package com.flux.files.data

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.OpenableColumns
import android.util.LruCache
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID

object FileRepo {
    private lateinit var app: Context
    private lateinit var prefs: SharedPreferences

    // Appearance & prefs
    var theme by mutableIntStateOf(0) // 0 System, 1 Dark, 2 Light, 3 AMOLED
    var dynamic by mutableStateOf(true)
    var themedHeaderIcon by mutableStateOf(false)
    var autoClean by mutableStateOf(true)
    var showHidden by mutableStateOf(false)
    var gridView by mutableStateOf(false)
    var rootEnabled by mutableStateOf(false)
    var rootGranted by mutableStateOf(false)
    var aiApiKey by mutableStateOf("")
    var aiModel by mutableStateOf(AiHelper.DEFAULT_MODEL)
    var profileInitials by mutableStateOf("F")
    var profilePhotoVersion by mutableIntStateOf(0)
    var sortOrder by mutableStateOf(SortOrder.DATE)
    var sortAscending by mutableStateOf(false)

    // ---- Material 3 Expressive options (each one can be turned off in Settings)
    var m3eMotion by mutableStateOf(true)        // Expressive spring motion scheme
    var m3eType by mutableStateOf(true)          // Emphasized, bolder typography
    var m3eNavBar by mutableStateOf(true)        // Official Expressive bottom bar
    var m3eNavRail by mutableStateOf(true)       // Side rail on tablets / foldables
    var m3eFabMenu by mutableStateOf(true)       // Morphing FAB menu
    var m3eSelection by mutableStateOf(true)     // Multi-select with floating toolbar
    var m3eButtonGroups by mutableStateOf(true)  // Connected button groups + split button
    var m3eShapes by mutableStateOf(true)        // Material shapes + shape morphing
    var m3eWavy by mutableStateOf(true)          // Wavy progress + loading indicator
    var m3eLargeHeaders by mutableStateOf(true)  // Collapsing large headers
    var m3ePress by mutableStateOf(true)         // Press animations + haptics

    fun setAllExpressive(on: Boolean) {
        m3eMotion = on; m3eType = on; m3eNavBar = on; m3eNavRail = on; m3eFabMenu = on
        m3eSelection = on; m3eButtonGroups = on; m3eShapes = on; m3eWavy = on
        m3eLargeHeaders = on; m3ePress = on
        savePrefs()
    }

    /** Label shown while a long file operation (copy, move, zip, extract) is running. */
    var busyLabel by mutableStateOf<String?>(null)

    // Stateful lists
    val starredPaths = mutableStateListOf<String>()
    val binItems = mutableStateListOf<BinItem>()
    val recentFiles = mutableStateListOf<FileItem>()
    val collections = mutableStateListOf<CollectionCard>()

    var storageStats by mutableStateOf(StorageStats(0L, 1L))
        private set

    var categoryCounts by mutableStateOf<Map<String, Pair<Int, Long>>>(emptyMap())
        private set

    var clipboardPaths = mutableStateListOf<String>()
    var clipboardIsMove by mutableStateOf(false)

    var lastJunkFreed by mutableStateOf<Long?>(null)
    var isScanning by mutableStateOf(false)
    var dataVersion by mutableIntStateOf(0)

    private val thumbCache = object : LruCache<String, Bitmap>(32 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }
    private val heroCache = object : LruCache<String, Bitmap>(48 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    private val binDir: File get() = File(app.filesDir, "flux_bin").apply { mkdirs() }
    val rootDir: File get() = Environment.getExternalStorageDirectory()
    val profilePhotoFile: File get() = File(app.filesDir, "profile.jpg")

    fun saveProfilePhoto(ctx: Context, uri: Uri): Boolean {
        return try {
            ctx.contentResolver.openInputStream(uri)?.use { input ->
                val raw = BitmapFactory.decodeStream(input) ?: return false
                val side = minOf(raw.width, raw.height)
                val x = (raw.width - side) / 2
                val y = (raw.height - side) / 2
                val square = Bitmap.createBitmap(raw, x, y, side, side)
                val scaled = Bitmap.createScaledBitmap(square, 256, 256, true)
                FileOutputStream(profilePhotoFile).use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
            }
            profilePhotoVersion++
            true
        } catch (_: Exception) {
            false
        }
    }

    fun removeProfilePhoto() {
        runCatching { profilePhotoFile.delete() }
        profilePhotoVersion++
    }

    fun loadProfileBitmap(): Bitmap? {
        return if (profilePhotoFile.exists()) {
            runCatching { BitmapFactory.decodeFile(profilePhotoFile.absolutePath) }.getOrNull()
        } else null
    }

    fun init(ctx: Context) {
        if (::prefs.isInitialized) return
        app = ctx.applicationContext
        prefs = app.getSharedPreferences("flux_files", Context.MODE_PRIVATE)
        theme = prefs.getInt("theme", 0)
        dynamic = prefs.getBoolean("dynamic", true)
        themedHeaderIcon = prefs.getBoolean("themedHeaderIcon", false)
        autoClean = prefs.getBoolean("autoClean", true)
        showHidden = prefs.getBoolean("showHidden", false)
        gridView = prefs.getBoolean("gridView", false)
        rootEnabled = prefs.getBoolean("rootEnabled", false)
        aiApiKey = prefs.getString("aiApiKey", "") ?: ""
        aiModel = prefs.getString("aiModel", AiHelper.DEFAULT_MODEL) ?: AiHelper.DEFAULT_MODEL
        profileInitials = prefs.getString("profileInitials", "F") ?: "F"
        sortOrder = SortOrder.entries.getOrElse(prefs.getInt("sortOrder", 0)) { SortOrder.DATE }
        sortAscending = prefs.getBoolean("sortAscending", false)
        m3eMotion = prefs.getBoolean("m3eMotion", true)
        m3eType = prefs.getBoolean("m3eType", true)
        m3eNavBar = prefs.getBoolean("m3eNavBar", true)
        m3eNavRail = prefs.getBoolean("m3eNavRail", true)
        m3eFabMenu = prefs.getBoolean("m3eFabMenu", true)
        m3eSelection = prefs.getBoolean("m3eSelection", true)
        m3eButtonGroups = prefs.getBoolean("m3eButtonGroups", true)
        m3eShapes = prefs.getBoolean("m3eShapes", true)
        m3eWavy = prefs.getBoolean("m3eWavy", true)
        m3eLargeHeaders = prefs.getBoolean("m3eLargeHeaders", true)
        m3ePress = prefs.getBoolean("m3ePress", true)
        loadStarred()
        loadBin()
        refreshStorage()
    }

    fun savePrefs() {
        prefs.edit()
            .putInt("theme", theme)
            .putBoolean("dynamic", dynamic)
            .putBoolean("themedHeaderIcon", themedHeaderIcon)
            .putBoolean("autoClean", autoClean)
            .putBoolean("showHidden", showHidden)
            .putBoolean("gridView", gridView)
            .putBoolean("rootEnabled", rootEnabled)
            .putString("aiApiKey", aiApiKey.trim())
            .putString("aiModel", aiModel.trim().ifEmpty { AiHelper.DEFAULT_MODEL })
            .putString("profileInitials", profileInitials.ifBlank { "F" }.take(2).uppercase(Locale.ROOT))
            .putInt("sortOrder", sortOrder.ordinal)
            .putBoolean("sortAscending", sortAscending)
            .putBoolean("m3eMotion", m3eMotion)
            .putBoolean("m3eType", m3eType)
            .putBoolean("m3eNavBar", m3eNavBar)
            .putBoolean("m3eNavRail", m3eNavRail)
            .putBoolean("m3eFabMenu", m3eFabMenu)
            .putBoolean("m3eSelection", m3eSelection)
            .putBoolean("m3eButtonGroups", m3eButtonGroups)
            .putBoolean("m3eShapes", m3eShapes)
            .putBoolean("m3eWavy", m3eWavy)
            .putBoolean("m3eLargeHeaders", m3eLargeHeaders)
            .putBoolean("m3ePress", m3ePress)
            .apply()
    }

    fun hasStoragePermission(ctx: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ctx.checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        }
    }

    fun refreshStorage() {
        try {
            val stat = StatFs(rootDir.path)
            val total = stat.totalBytes
            val free = stat.availableBytes
            storageStats = StorageStats((total - free).coerceAtLeast(0L), total.coerceAtLeast(1L))
        } catch (_: Exception) {
            storageStats = StorageStats(0L, 1L)
        }
    }

    fun refreshHome(ctx: Context) {
        refreshStorage()
        if (!hasStoragePermission(ctx)) {
            recentFiles.clear()
            collections.clear()
            buildFallbackCollections()
            return
        }
        val candidates = listOf(
            Triple("Camera", File(rootDir, "DCIM/Camera"), FileKind.IMAGE to (0xFF27402CL to 0xFFB5E892L)),
            Triple("Downloads", File(rootDir, "Download"), FileKind.DOC to (0xFF453D28L to 0xFFFFD580L)),
            Triple("Screenshots", File(rootDir, "Pictures/Screenshots"), FileKind.IMAGE to (0xFF253046L to 0xFFB7D0FAL)),
            Triple("Movies", File(rootDir, "Movies"), FileKind.VIDEO to (0xFF4A2F38L to 0xFFFFB3C6L)),
            Triple("Documents", File(rootDir, "Documents"), FileKind.PDF to (0xFF3A3148L to 0xFFD9C2FFL)),
        )
        val builtCollections = mutableListOf<CollectionCard>()
        val gathered = mutableListOf<File>()

        for ((title, dir, meta) in candidates) {
            if (!dir.exists() || !dir.isDirectory) continue
            val children = dir.listFiles()?.filter { showHidden || !it.name.startsWith(".") } ?: emptyList()
            val filesOnly = children.filter { it.isFile }
            gathered.addAll(filesOnly.sortedByDescending { it.lastModified() }.take(30))
            val preview = filesOnly
                .filter { classify(it) == FileKind.IMAGE }
                .maxByOrNull { it.lastModified() }
                ?.absolutePath
            val count = children.size
            val totalSize = filesOnly.sumOf { it.length() }
            val sub = if (count == 0) "Empty folder" else "$count items · ${formatSize(totalSize)}"
            builtCollections.add(
                CollectionCard(
                    title = title,
                    subtitle = sub,
                    path = dir.absolutePath,
                    kind = meta.first,
                    containerColor = meta.second.first,
                    accentColor = meta.second.second,
                    previewPath = preview,
                )
            )
        }
        // Also scan top-level Pictures / Music if few files found
        for (extra in listOf("Pictures", "Music")) {
            val d = File(rootDir, extra)
            if (d.exists() && d.isDirectory) {
                d.listFiles()?.filter { it.isFile && (showHidden || !it.name.startsWith(".")) }
                    ?.sortedByDescending { it.lastModified() }
                    ?.take(20)
                    ?.let { gathered.addAll(it) }
            }
        }
        val items = gathered
            .distinctBy { it.absolutePath }
            .sortedByDescending { it.lastModified() }
            .take(40)
            .map { toFileItem(it) }

        recentFiles.clear()
        recentFiles.addAll(items)
        val counts = mutableMapOf<String, Pair<Int, Long>>()
        fun bump(key: String, size: Long) {
            val prev = counts[key] ?: (0 to 0L)
            counts[key] = (prev.first + 1) to (prev.second + size)
        }
        val scanDirs = listOf("DCIM/Camera", "Pictures", "Pictures/Screenshots", "Download", "Movies", "Documents", "Music")
        for (rel in scanDirs) {
            val d = File(rootDir, rel)
            if (!d.exists() || !d.isDirectory) continue
            d.listFiles()?.forEach { f ->
                if (f.isFile && (showHidden || !f.name.startsWith("."))) {
                    when (classify(f)) {
                        FileKind.IMAGE -> bump("Images", f.length())
                        FileKind.VIDEO -> bump("Videos", f.length())
                        FileKind.AUDIO -> bump("Audio", f.length())
                        FileKind.PDF, FileKind.DOC, FileKind.CODE -> bump("Docs", f.length())
                        FileKind.ARCHIVE -> bump("Archives", f.length())
                        FileKind.APK -> bump("APKs", f.length())
                        else -> {}
                    }
                }
            }
        }
        categoryCounts = counts
        collections.clear()
        if (builtCollections.isNotEmpty()) {
            collections.addAll(builtCollections)
        } else {
            buildFallbackCollections()
        }
    }

    private fun buildFallbackCollections() {
        collections.addAll(
            listOf(
                CollectionCard("Camera", "Photos & captures", File(rootDir, "DCIM/Camera").absolutePath, FileKind.IMAGE, 0xFF27402CL, 0xFFB5E892L),
                CollectionCard("Downloads", "Saved files & docs", File(rootDir, "Download").absolutePath, FileKind.DOC, 0xFF453D28L, 0xFFFFD580L),
                CollectionCard("Videos", "Clips & recordings", File(rootDir, "Movies").absolutePath, FileKind.VIDEO, 0xFF4A2F38L, 0xFFFFB3C6L),
            )
        )
    }

    fun listDirectory(dir: File): List<FileItem> {
        val raw = try {
            dir.listFiles()?.toList() ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
        val filtered = raw.filter { showHidden || !it.name.startsWith(".") }.map { toFileItem(it) }
        val sorted = when (sortOrder) {
            SortOrder.NAME -> filtered.sortedWith(compareBy<FileItem> { !it.isDirectory }.thenBy { it.name.lowercase(Locale.ROOT) })
            SortOrder.DATE -> filtered.sortedWith(compareBy<FileItem> { !it.isDirectory }.thenByDescending { it.lastModified })
            SortOrder.SIZE -> filtered.sortedWith(compareBy<FileItem> { !it.isDirectory }.thenByDescending { it.size })
            SortOrder.TYPE -> filtered.sortedWith(compareBy<FileItem> { !it.isDirectory }.thenBy { it.extension }.thenBy { it.name.lowercase(Locale.ROOT) })
        }
        return if (sortAscending) {
            val dirs = sorted.filter { it.isDirectory }.let { if (sortOrder == SortOrder.NAME) it else it.reversed() }
            val files = sorted.filter { !it.isDirectory }.let { if (sortOrder == SortOrder.NAME) it else it.reversed() }
            dirs + files
        } else sorted
    }

    fun toFileItem(f: File, includeChildCount: Boolean = false): FileItem {
        val isDir = f.isDirectory
        val count = if (isDir && includeChildCount) {
            try { f.list()?.size ?: 0 } catch (_: Exception) { 0 }
        } else -1
        return FileItem(
            path = f.absolutePath,
            name = f.name,
            isDirectory = isDir,
            size = if (isDir) 0L else f.length(),
            lastModified = f.lastModified(),
            childCount = count,
            kind = classify(f),
        )
    }

    fun classify(f: File): FileKind {
        if (f.isDirectory) return FileKind.FOLDER
        return when (f.extension.lowercase(Locale.ROOT)) {
            "jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif", "avif" -> FileKind.IMAGE
            "mp4", "mkv", "webm", "mov", "avi", "3gp", "m4v" -> FileKind.VIDEO
            "mp3", "m4a", "wav", "ogg", "flac", "aac", "opus" -> FileKind.AUDIO
            "pdf" -> FileKind.PDF
            "doc", "docx", "txt", "md", "rtf", "xls", "xlsx", "csv", "ppt", "pptx", "json", "xml" -> FileKind.DOC
            "zip", "rar", "7z", "tar", "gz", "bz2" -> FileKind.ARCHIVE
            "apk", "apks", "xapk" -> FileKind.APK
            "kt", "java", "py", "js", "ts", "html", "css", "c", "cpp", "rs", "go", "sh" -> FileKind.CODE
            else -> FileKind.OTHER
        }
    }

    fun matchesCategory(item: FileItem, category: FilterCategory): Boolean = when (category) {
        FilterCategory.ALL -> true
        FilterCategory.IMAGES -> item.kind == FileKind.IMAGE
        FilterCategory.VIDEOS -> item.kind == FileKind.VIDEO
        FilterCategory.DOCS -> item.kind == FileKind.PDF || item.kind == FileKind.DOC || item.kind == FileKind.CODE
    }

    fun formatSize(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.ROOT, "%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(Locale.ROOT, "%.1f MB", mb)
        val gb = mb / 1024.0
        return String.format(Locale.ROOT, "%.1f GB", gb)
    }

    fun formatStorageGB(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return if (gb >= 100) String.format(Locale.ROOT, "%.0f", gb) else String.format(Locale.ROOT, "%.1f", gb)
    }

    // ---- Starred
    fun isStarred(path: String): Boolean = starredPaths.contains(path)

    fun toggleStar(path: String) {
        if (starredPaths.contains(path)) starredPaths.remove(path) else starredPaths.add(0, path)
        saveStarred()
    }

    private fun saveStarred() {
        prefs.edit().putString("starred", JSONArray(starredPaths.toList()).toString()).apply()
    }

    private fun loadStarred() {
        starredPaths.clear()
        try {
            val arr = JSONArray(prefs.getString("starred", "[]"))
            for (i in 0 until arr.length()) starredPaths.add(arr.getString(i))
        } catch (_: Exception) {}
    }

    // ---- Bin / Trash
    fun moveToBin(item: FileItem): Boolean {
        val src = item.file
        if (!src.exists()) return false
        val id = UUID.randomUUID().toString()
        val dest = File(binDir, "${id}_${src.name}")
        return try {
            val moved = src.renameTo(dest) || run {
                src.copyRecursively(dest, overwrite = true)
                src.deleteRecursively()
            }
            if (moved) {
                binItems.add(
                    0,
                    BinItem(
                        id = id,
                        originalPath = item.path,
                        binPath = dest.absolutePath,
                        name = item.name,
                        isDirectory = item.isDirectory,
                        size = item.size,
                        deletedAt = System.currentTimeMillis(),
                        kind = item.kind,
                    )
                )
                saveBin()
                starredPaths.remove(item.path)
                saveStarred()
                dataVersion++
            }
            moved
        } catch (_: Exception) {
            false
        }
    }

    fun restoreFromBin(item: BinItem): Boolean {
        val src = File(item.binPath)
        if (!src.exists()) return false
        var dest = File(item.originalPath)
        dest.parentFile?.mkdirs()
        if (dest.exists()) {
            val base = dest.nameWithoutExtension
            val ext = dest.extension.let { if (it.isEmpty()) "" else ".$it" }
            dest = File(dest.parentFile, "${base}_restored$ext")
        }
        return try {
            val restored = src.renameTo(dest) || run {
                src.copyRecursively(dest, overwrite = true)
                src.deleteRecursively()
            }
            if (restored) {
                binItems.removeAll { it.id == item.id }
                saveBin()
                dataVersion++
            }
            restored
        } catch (_: Exception) {
            false
        }
    }

    fun deletePermanently(item: BinItem) {
        try { File(item.binPath).deleteRecursively() } catch (_: Exception) {}
        binItems.removeAll { it.id == item.id }
        saveBin()
        dataVersion++
    }

    fun emptyBin() {
        binItems.forEach { try { File(it.binPath).deleteRecursively() } catch (_: Exception) {} }
        binItems.clear()
        saveBin()
        dataVersion++
    }

    private fun saveBin() {
        val arr = JSONArray()
        for (b in binItems) {
            arr.put(
                JSONObject()
                    .put("id", b.id)
                    .put("orig", b.originalPath)
                    .put("bin", b.binPath)
                    .put("name", b.name)
                    .put("dir", b.isDirectory)
                    .put("size", b.size)
                    .put("at", b.deletedAt)
                    .put("kind", b.kind.name)
            )
        }
        prefs.edit().putString("bin", arr.toString()).apply()
    }

    private fun loadBin() {
        binItems.clear()
        try {
            val arr = JSONArray(prefs.getString("bin", "[]"))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val binFile = File(o.getString("bin"))
                if (!binFile.exists()) continue
                binItems.add(
                    BinItem(
                        id = o.getString("id"),
                        originalPath = o.getString("orig"),
                        binPath = o.getString("bin"),
                        name = o.getString("name"),
                        isDirectory = o.optBoolean("dir", false),
                        size = o.optLong("size", 0L),
                        deletedAt = o.optLong("at", 0L),
                        kind = runCatching { FileKind.valueOf(o.getString("kind")) }.getOrDefault(FileKind.OTHER),
                    )
                )
            }
        } catch (_: Exception) {}
    }

    // ---- File operations
    fun createFolder(parent: File, name: String): Boolean {
        val clean = name.trim()
        if (clean.isEmpty()) return false
        val target = File(parent, clean)
        val ok = !target.exists() && target.mkdirs()
        if (ok) dataVersion++
        return ok
    }

    fun createTextFile(parent: File, name: String, content: String = ""): Boolean {
        val clean = name.trim()
        if (clean.isEmpty()) return false
        val target = File(parent, clean)
        if (target.exists()) return false
        return try {
            target.writeText(content)
            dataVersion++
            true
        } catch (_: Exception) {
            false
        }
    }

    fun rename(item: FileItem, newName: String): Boolean {
        val clean = newName.trim()
        if (clean.isEmpty() || clean == item.name) return false
        val target = File(item.file.parentFile, clean)
        if (target.exists()) return false
        val ok = item.file.renameTo(target)
        if (ok) {
            val idx = starredPaths.indexOf(item.path)
            if (idx >= 0) {
                starredPaths[idx] = target.absolutePath
                saveStarred()
            }
            dataVersion++
        }
        return ok
    }

    fun pasteClipboard(targetDir: File): Int {
        var count = 0
        for (srcPath in clipboardPaths.toList()) {
            val src = File(srcPath)
            if (!src.exists()) continue
            var dest = File(targetDir, src.name)
            if (dest.exists()) {
                val base = dest.nameWithoutExtension
                val ext = dest.extension.let { if (it.isEmpty()) "" else ".$it" }
                dest = File(targetDir, "${base}_copy$ext")
            }
            try {
                val ok = if (clipboardIsMove) {
                    src.renameTo(dest) || run { src.copyRecursively(dest, overwrite = true); src.deleteRecursively() }
                } else {
                    src.copyRecursively(dest, overwrite = true)
                }
                if (ok) count++
            } catch (_: Exception) {}
        }
        if (clipboardIsMove) clipboardPaths.clear()
        dataVersion++
        return count
    }

    fun importUri(ctx: Context, uri: Uri, targetDir: File): Boolean {
        return try {
            var name = "imported_file"
            ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) name = c.getString(0) ?: name
            }
            var dest = File(targetDir, name)
            if (dest.exists()) {
                dest = File(targetDir, "${dest.nameWithoutExtension}_${System.currentTimeMillis() % 1000}.${dest.extension}")
            }
            ctx.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            }
            dataVersion++
            true
        } catch (_: Exception) {
            false
        }
    }

    // ---- Junk cleaner (safe: .tmp, .log, .cache, empty files in Download/.thumbnails)
    fun scanJunk(): JunkReport {
        val found = mutableListOf<File>()
        val targets = listOf(
            File(rootDir, "Download"),
            File(rootDir, "DCIM/.thumbnails"),
            File(rootDir, "Pictures/.thumbnails"),
            app.cacheDir,
        )
        for (dir in targets) {
            if (!dir.exists()) continue
            val isThumb = dir.name == ".thumbnails" || dir == app.cacheDir
            dir.listFiles()?.forEach { f ->
                if (f.isFile) {
                    val ext = f.extension.lowercase(Locale.ROOT)
                    if (isThumb || ext in setOf("tmp", "temp", "log", "bak") || f.length() == 0L) {
                        found.add(f)
                    }
                }
            }
        }
        return JunkReport(found, found.sumOf { it.length() })
    }

    fun cleanJunk(report: JunkReport): Long {
        var freed = 0L
        for (f in report.files) {
            val len = f.length()
            if (runCatching { f.delete() }.getOrDefault(false)) freed += len
        }
        lastJunkFreed = freed
        refreshStorage()
        dataVersion++
        return freed
    }

    // ---- External open / share / clipboard
    fun mimeFor(file: File): String {
        val ext = file.extension.lowercase(Locale.ROOT)
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
    }

    fun openFile(ctx: Context, item: FileItem) {
        if (item.isDirectory) return
        try {
            val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", item.file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeFor(item.file))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            ctx.startActivity(Intent.createChooser(intent, "Open ${item.name}"))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(ctx, "No app available to open this file", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(ctx, "Couldn't open file", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareFile(ctx: Context, item: FileItem) {
        try {
            val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", item.file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeFor(item.file)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            ctx.startActivity(Intent.createChooser(intent, "Share ${item.name}"))
        } catch (_: Exception) {
            Toast.makeText(ctx, "Couldn't share file", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareFiles(ctx: Context, items: List<FileItem>) {
        val files = items.filter { !it.isDirectory }
        if (files.isEmpty()) {
            Toast.makeText(ctx, "Select files to share (folders can't be shared)", Toast.LENGTH_SHORT).show()
            return
        }
        if (files.size == 1) {
            shareFile(ctx, files.first())
            return
        }
        try {
            val uris = ArrayList<Uri>(files.map {
                FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", it.file)
            })
            val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "*/*"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            ctx.startActivity(Intent.createChooser(intent, "Share ${files.size} files"))
        } catch (_: Exception) {
            Toast.makeText(ctx, "Couldn't share files", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyPath(ctx: Context, path: String) {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Path", path))
        Toast.makeText(ctx, "Path copied", Toast.LENGTH_SHORT).show()
    }

    // ---- Full-device recursive scan for native Category views
    fun scanAllByType(typeKey: String): List<FileItem> {
        val result = mutableListOf<File>()
        val targetRoot = when (typeKey) {
            "Downloads" -> File(rootDir, "Download")
            "DCIM" -> File(rootDir, "DCIM")
            "Documents" -> File(rootDir, "Documents")
            else -> rootDir
        }
        val stack = ArrayDeque<File>()
        stack.add(targetRoot)
        val skipNames = setOf("Android", ".thumbnails", ".trashed", "lost+found")
        while (stack.isNotEmpty() && result.size < 4000) {
            val dir = stack.removeLast()
            val list = try { dir.listFiles() } catch (_: Exception) { null } ?: continue
            for (f in list) {
                val n = f.name
                if (!showHidden && n.startsWith(".")) continue
                if (f.isDirectory) {
                    if (n in skipNames && typeKey !in setOf("Downloads", "DCIM", "Documents")) continue
                    stack.add(f)
                } else {
                    val match = when (typeKey) {
                        "Images" -> classify(f) == FileKind.IMAGE
                        "Videos" -> classify(f) == FileKind.VIDEO
                        "Audio" -> classify(f) == FileKind.AUDIO
                        "Docs" -> classify(f) in setOf(FileKind.PDF, FileKind.DOC, FileKind.CODE)
                        "Archives" -> classify(f) == FileKind.ARCHIVE
                        "APKs" -> classify(f) == FileKind.APK
                        "Large" -> f.length() >= 50L * 1024L * 1024L
                        "Downloads", "DCIM", "Documents" -> true
                        else -> true
                    }
                    if (match) result.add(f)
                }
            }
        }
        val items = result.map { toFileItem(it) }
        return when (typeKey) {
            "Large" -> items.sortedByDescending { it.size }
            else -> when (sortOrder) {
                SortOrder.NAME -> items.sortedBy { it.name.lowercase(Locale.ROOT) }
                SortOrder.SIZE -> items.sortedByDescending { it.size }
                SortOrder.TYPE -> items.sortedBy { it.extension }
                SortOrder.DATE -> items.sortedByDescending { it.lastModified }
            }
        }
    }

    fun findDuplicates(): List<List<FileItem>> {
        val bySize = mutableMapOf<Long, MutableList<File>>()
        val stack = ArrayDeque<File>()
        stack.add(rootDir)
        val skipNames = setOf("Android", ".thumbnails", "lost+found")
        while (stack.isNotEmpty()) {
            val dir = stack.removeLast()
            val list = try { dir.listFiles() } catch (_: Exception) { null } ?: continue
            for (f in list) {
                if (f.name.startsWith(".")) continue
                if (f.isDirectory) {
                    if (f.name !in skipNames) stack.add(f)
                } else if (f.length() > 16 * 1024L) { // Skip tiny files
                    bySize.getOrPut(f.length()) { mutableListOf() }.add(f)
                }
            }
        }
        val dupGroups = mutableListOf<List<FileItem>>()
        for ((_, files) in bySize) {
            if (files.size < 2) continue
            val byHash = mutableMapOf<String, MutableList<File>>()
            for (f in files) {
                val h = sha256Quick(f) ?: continue
                byHash.getOrPut(h) { mutableListOf() }.add(f)
            }
            for ((_, group) in byHash) {
                if (group.size >= 2) {
                    dupGroups.add(group.sortedBy { it.lastModified() }.map { toFileItem(it) })
                }
            }
        }
        return dupGroups.sortedByDescending { g -> g.firstOrNull()?.size ?: 0L }
    }

    fun sha256Quick(file: File): String? {
        return try {
            val md = java.security.MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buf = ByteArray(16 * 1024)
                var read = 0
                var total = 0L
                while (input.read(buf).also { read = it } != -1 && total < 2L * 1024L * 1024L) {
                    md.update(buf, 0, read)
                    total += read
                }
            }
            md.digest().joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            null
        }
    }

    fun loadThumbnail(path: String): Bitmap? {
        thumbCache.get(path)?.let { return it }
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 260) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(path, opts)?.also { thumbCache.put(path, it) }
        } catch (_: Exception) {
            null
        }
    }

    fun loadHeroBanner(path: String): Bitmap? {
        heroCache.get(path)?.let { return it }
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1080) sample *= 2
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(path, opts)?.also { heroCache.put(path, it) }
        } catch (_: Exception) {
            null
        }
    }
}
