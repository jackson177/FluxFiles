package com.flux.files

import android.os.Environment
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.flux.files.data.FileRepo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "w392dp-h860dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FilesUiTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    private fun settle() {
        ui.mainClock.advanceTimeBy(1500)
        ui.waitForIdle()
    }

    private fun frame(label: String) {
        val bitmap = ui.runOnIdle {
            val view = ui.activity.window.decorView
            android.graphics.Bitmap.createBitmap(view.width,view.height,android.graphics.Bitmap.Config.ARGB_8888).also {
                view.draw(android.graphics.Canvas(it))
            }
        }
        val stream = java.io.ByteArrayOutputStream()
        android.graphics.Bitmap.createScaledBitmap(bitmap, 392,860,true).compress(android.graphics.Bitmap.CompressFormat.JPEG,91,stream)
        android.util.Base64.encodeToString(stream.toByteArray(),2).chunked(2900).forEach { println("frame-$label $it") }
    }

    @Test fun openNestedDocumentFromHome() {
        settle()
        org.robolectric.Shadows.shadowOf(ui.activity.application).grantPermissions(android.Manifest.permission.READ_EXTERNAL_STORAGE)
        val root = Environment.getExternalStorageDirectory()
        for (name in listOf("Projects/Trip/Itinerary.pdf","Projects/Trip/Checklist.txt","Projects/Design/Palette.zip",
            "Music/Recording.m4a","Download/Map.pdf","Download/Clock.apk","Movies/Walk.mp4")) {
            File(root,name).apply { parentFile!!.mkdirs(); writeText("demo") }
        }
        ui.runOnIdle { FileRepo.theme = 1; FileRepo.dynamic = false }
        ui.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
        ui.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED)
        ui.waitUntil(15000) { FileRepo.categoryCounts["Docs"]?.first == 3 }
        settle()
        frame("home")
        ui.onNodeWithText("Photos").assertIsDisplayed().performTouchInput { swipeLeft() }
        settle()
        ui.onAllNodesWithText("Downloads").onFirst().assertIsDisplayed()
        frame("downloads")
        ui.onAllNodesWithText("Documents").onLast().performClick()
        settle()
        ui.onNodeWithText("Itinerary.pdf").assertExists()
        frame("docs")
    }
}
