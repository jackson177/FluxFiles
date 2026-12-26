package com.flux.files

import com.flux.files.data.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.nio.file.Files

class StorageIndexTest {
    @get:Rule val folder = TemporaryFolder()
    private fun put(name: String) = File(folder.root, name).apply {
        parentFile!!.mkdirs()
        writeText("data")
    }

    @Test fun sharedVolumesAndNestedCategories() {
        put("local/Messenger/Albums/holiday.JPG")
        put("sd/Android/media/chat/received/clip.MP4")
        put("sd/Books/Downloads/Notes/file.PDF")
        put("sd/Backup/Screen Shots/1.png")
        put("local/Misc/Screenshot_104.png")
        put("local/Podcasts/news.opus")
        put("sd/Old/projects.zip")
        put("local/Packages/app.apk")
        val local = File(folder.root,"local")
        val index = StorageIndex.scan(listOf(local, File(folder.root,"sd"),local),false)
        assertEquals(3 to 12L, index.totals["Images"])
        assertEquals(2 to 8L, index.totals["Screenshots"])
        for (key in listOf("Downloads","Videos","Audio","Docs","Archives","APKs"))
            assertEquals(1 to 4L, index.totals[key])
        assertEquals(8,index.recent.size)
        assertEquals("clip.MP4", index.results("Videos",SortOrder.DATE,false).single().name)
    }

    @Test fun ignoresPrivateTrashAndLinks() {
        put("Android/data/app/demo.jpg")
        put("Android/obb/app/demo.jpg")
        put("Backup/.Trash/demo.jpg")
        put(".hidden/secret.jpg")
        put("Pictures/.trashed-987654-photo.jpg")
        val file = put("Visible/image.jpg")
        Files.createSymbolicLink(folder.root.toPath().resolve("alias.jpg"), file.toPath())
        Files.createSymbolicLink(file.parentFile.toPath().resolve("loop"), folder.root.toPath())
        assertEquals(1, StorageIndex.scan(listOf(folder.root),false).recent.size)
        assertEquals(2, StorageIndex.scan(listOf(folder.root),true).recent.size)
    }

    @Test fun resultsNotCappedAndRefreshRemovesDeletedFiles() {
        repeat(4002) { put("Nested/Notes/$it.txt") }
        val first = StorageIndex.scan(listOf(folder.root),false)
        assertEquals(4002,first.results("Docs",SortOrder.NAME,true).size)
        assertEquals(40,first.recent.size)
        File(folder.root,"Nested/Notes/22.txt").delete()
        val second = StorageIndex.scan(listOf(folder.root),false)
        assertEquals(4001 to 16004L,second.totals["Docs"])
    }
}
