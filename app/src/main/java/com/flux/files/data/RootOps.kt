package com.flux.files.data

import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.Locale

data class RootEntryMeta(
    val permissions: String,
    val octal: String,
    val owner: String,
    val group: String,
)

object RootOps {
    private fun shellQuote(s: String): String = "'" + s.replace("'", "'\"'\"'") + "'"

    fun exec(command: String): Pair<Int, String> {
        return try {
            val proc = ProcessBuilder("su", "-c", command)
                .redirectErrorStream(true)
                .start()
            val out = BufferedReader(InputStreamReader(proc.inputStream)).use { it.readText() }
            val code = proc.waitFor()
            code to out
        } catch (e: Exception) {
            -1 to (e.message ?: "su failed")
        }
    }

    fun checkRoot(): Boolean {
        val (code, out) = exec("id")
        return code == 0 && out.contains("uid=0")
    }

    fun listDir(dirPath: String, showHidden: Boolean): List<FileItem> {
        val flag = if (showHidden) "-la" else "-l"
        val (code, out) = exec("ls $flag -- ${shellQuote(dirPath)}")
        if (code != 0) return emptyList()
        val items = mutableListOf<FileItem>()
        for (rawLine in out.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("total ")) continue
            // Match toybox / GNU ls -l output
            // e.g. drwxr-xr-x 2 root root 4096 2026-01-01 12:00 bin
            val parts = line.split(Regex("\\s+"), limit = 8)
            if (parts.size < 8) continue
            val perms = parts[0]
            if (perms.length < 10) continue
            val isDir = perms[0] == 'd'
            val isLink = perms[0] == 'l'
            val size = parts[4].toLongOrNull() ?: 0L
            val rawName = parts[7]
            val name = if (isLink && rawName.contains(" -> ")) {
                rawName.substringBefore(" -> ")
            } else rawName
            if (name == "." || name == "..") continue
            val fullPath = if (dirPath == "/") "/$name" else "$dirPath/$name"
            val f = File(fullPath)
            val kind = if (isDir) FileKind.FOLDER else FileRepo.classify(f)
            items.add(
                FileItem(
                    path = fullPath,
                    name = name,
                    isDirectory = isDir,
                    size = if (isDir) 0L else size,
                    lastModified = f.lastModified(),
                    childCount = -1,
                    kind = kind,
                )
            )
        }
        return items.sortedWith(
            compareBy<FileItem> { !it.isDirectory }
                .thenBy { it.name.lowercase(Locale.ROOT) }
        )
    }

    fun readText(path: String): String? {
        val (code, out) = exec("cat -- ${shellQuote(path)}")
        return if (code == 0) out else null
    }

    fun writeText(path: String, content: String, tempFile: File): Boolean {
        return try {
            tempFile.writeText(content)
            val qTemp = shellQuote(tempFile.absolutePath)
            val qPath = shellQuote(path)
            val (code, _) = exec("cat -- $qTemp > $qPath")
            tempFile.delete()
            if (code == 0) return true
            // Try remounting /system rw for legacy devices
            exec("mount -o remount,rw /system 2>/dev/null; mount -o remount,rw / 2>/dev/null")
            val (code2, _) = exec("cp -f -- $qTemp $qPath")
            code2 == 0
        } catch (_: Exception) {
            false
        }
    }

    fun copy(src: String, dst: String): Boolean {
        val (code, _) = exec("cp -r -- ${shellQuote(src)} ${shellQuote(dst)}")
        return code == 0
    }

    fun move(src: String, dst: String): Boolean {
        val (code, _) = exec("mv -- ${shellQuote(src)} ${shellQuote(dst)}")
        return code == 0
    }

    fun delete(path: String): Boolean {
        val (code, _) = exec("rm -rf -- ${shellQuote(path)}")
        return code == 0
    }

    fun mkdir(path: String): Boolean {
        val (code, _) = exec("mkdir -p -- ${shellQuote(path)}")
        return code == 0
    }

    fun chmod(path: String, mode: String): Boolean {
        if (!mode.matches(Regex("[0-7]{3,4}"))) return false
        val (code, _) = exec("chmod $mode -- ${shellQuote(path)}")
        return code == 0
    }

    fun getMeta(path: String): RootEntryMeta? {
        val (code, out) = exec("stat -c '%A %a %U %G' -- ${shellQuote(path)}")
        if (code != 0) return null
        val p = out.trim().split(Regex("\\s+"))
        return if (p.size >= 4) RootEntryMeta(p[0], p[1], p[2], p[3]) else null
    }
}
