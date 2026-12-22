package com.flux.files.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.flux.files.data.FileItem
import com.flux.files.data.FileKind
import com.flux.files.data.FileRepo
import com.flux.files.data.RootOps
import com.flux.files.data.ZipItem
import com.flux.files.data.ZipOps
import com.flux.files.ui.components.FluxText
import com.flux.files.ui.theme.Bg
import com.flux.files.ui.theme.Ink
import com.flux.files.ui.theme.Muted
import com.flux.files.ui.theme.OnPri
import com.flux.files.ui.theme.Pri
import com.flux.files.ui.theme.Surf
import com.flux.files.ui.theme.SurfHigh
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

fun canOpenNatively(item: FileItem): Boolean {
    if (item.isDirectory) return false
    val ext = item.extension
    return when {
        item.kind == FileKind.IMAGE -> true
        item.kind == FileKind.VIDEO -> true
        item.kind == FileKind.AUDIO -> true
        item.kind == FileKind.PDF -> true
        ext == "zip" -> true
        ext in setOf(
            "txt", "md", "json", "xml", "log", "csv", "ini", "cfg", "conf", "prop",
            "kt", "java", "py", "js", "ts", "html", "css", "sh", "c", "cpp", "h",
            "rs", "go", "gradle", "kts", "yml", "yaml", "toml", "sql", "bat", "env",
        ) -> true
        else -> false
    }
}

@Composable
fun NativeFileViewer(
    item: FileItem,
    isRootMode: Boolean,
    onClose: () -> Unit,
    onChanged: () -> Unit,
) {
    val ctx = LocalContext.current
    BackHandler(onBack = onClose)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Ink)
            }
            Column(modifier = Modifier.weight(1f)) {
                FluxText(item.name, size = 16, weight = FontWeight.Bold)
                FluxText(
                    if (isRootMode) "Root · ${item.path}" else "${FileRepo.formatSize(item.size)} · ${item.extension.uppercase(Locale.ROOT).ifEmpty { "FILE" }}",
                    size = 11,
                    color = Muted,
                )
            }
            if (!isRootMode) {
                IconButton(onClick = { FileRepo.openFile(ctx, item) }) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = "Open with", tint = Ink)
                }
            }
        }

        val ext = item.extension
        when {
            item.kind == FileKind.IMAGE && !isRootMode -> ImageViewerBody(item.file)
            (item.kind == FileKind.VIDEO || item.kind == FileKind.AUDIO) && !isRootMode -> MediaPlayerBody(item.file)
            item.kind == FileKind.PDF && !isRootMode -> PdfViewerBody(item.file)
            ext == "zip" && !isRootMode -> ZipViewerBody(item.file, onChanged)
            else -> TextEditorBody(item, isRootMode, onChanged)
        }
    }
}

@Composable
private fun ImageViewerBody(file: File) {
    var bmp by remember(file.path) { mutableStateOf<Bitmap?>(null) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(file.path) {
        bmp = withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, opts)
                var sample = 1
                while (maxOf(opts.outWidth, opts.outHeight) / sample > 2048) sample *= 2
                BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
            }.getOrNull()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(1f, 5f)
                    scale = newScale
                    offset = if (newScale > 1f) offset + pan else Offset.Zero
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val b = bmp
        if (b == null) {
            CircularProgressIndicator(color = Pri)
        } else {
            Image(
                bitmap = b.asImageBitmap(),
                contentDescription = file.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y,
                    ),
            )
        }
    }
}

@Composable
private fun MediaPlayerBody(file: File) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    val controller = MediaController(ctx)
                    controller.setAnchorView(this)
                    setMediaController(controller)
                    setVideoURI(Uri.fromFile(file))
                    setOnPreparedListener { mp ->
                        mp.isLooping = false
                        start()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PdfViewerBody(file: File) {
    var pageIndex by remember { mutableIntStateOf(0) }
    var pageCount by remember { mutableIntStateOf(0) }
    var rendered by remember { mutableStateOf<Bitmap?>(null) }
    var renderer by remember { mutableStateOf<PdfRenderer?>(null) }
    var pfd by remember { mutableStateOf<ParcelFileDescriptor?>(null) }

    DisposableEffect(file.path) {
        try {
            val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val r = PdfRenderer(fd)
            pfd = fd
            renderer = r
            pageCount = r.pageCount
        } catch (_: Exception) {
            pageCount = 0
        }
        onDispose {
            runCatching { renderer?.close() }
            runCatching { pfd?.close() }
        }
    }

    LaunchedEffect(renderer, pageIndex) {
        val r = renderer ?: return@LaunchedEffect
        if (pageCount <= 0) return@LaunchedEffect
        rendered = withContext(Dispatchers.IO) {
            try {
                r.openPage(pageIndex.coerceIn(0, pageCount - 1)).use { page ->
                    val w = (page.width * 2).coerceAtMost(1800)
                    val h = (page.height * (w.toFloat() / page.width)).toInt()
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bmp
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth().background(Color(0xFF121315)),
            contentAlignment = Alignment.Center,
        ) {
            val b = rendered
            if (b != null) {
                Image(
                    bitmap = b.asImageBitmap(),
                    contentDescription = "PDF page ${pageIndex + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                )
            } else if (pageCount == 0) {
                FluxText("Unable to open PDF", color = Muted)
            } else {
                CircularProgressIndicator(color = Pri)
            }
        }
        if (pageCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surf)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(enabled = pageIndex > 0, onClick = { pageIndex-- }) {
                    Icon(Icons.AutoMirrored.Rounded.NavigateBefore, contentDescription = "Previous", tint = if (pageIndex > 0) Ink else Muted)
                }
                FluxText("Page ${pageIndex + 1} of $pageCount", size = 14, weight = FontWeight.Bold)
                IconButton(enabled = pageIndex < pageCount - 1, onClick = { pageIndex++ }) {
                    Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = "Next", tint = if (pageIndex < pageCount - 1) Ink else Muted)
                }
            }
        }
    }
}

@Composable
private fun ZipViewerBody(zipFile: File, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var entries by remember(zipFile.path) { mutableStateOf<List<ZipItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(zipFile.path) {
        loading = true
        entries = withContext(Dispatchers.IO) { ZipOps.listEntries(zipFile) }
        loading = false
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(Pri)
                    .clickable(enabled = !busy) {
                        scope.launch {
                            busy = true
                            val dest = File(zipFile.parentFile, zipFile.nameWithoutExtension)
                            val count = withContext(Dispatchers.IO) {
                                runCatching { ZipOps.extractAll(zipFile, dest) }.getOrDefault(0)
                            }
                            busy = false
                            Toast.makeText(ctx, "Extracted $count files to ${dest.name}/", Toast.LENGTH_SHORT).show()
                            onChanged()
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Unarchive, contentDescription = null, tint = OnPri, modifier = Modifier.size(18.dp))
                    FluxText(if (busy) "Extracting…" else "Extract to folder", size = 13, color = OnPri, weight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(SurfHigh)
                    .clickable(enabled = !busy) {
                        scope.launch {
                            busy = true
                            val dest = zipFile.parentFile ?: FileRepo.rootDir
                            val count = withContext(Dispatchers.IO) {
                                runCatching { ZipOps.extractAll(zipFile, dest) }.getOrDefault(0)
                            }
                            busy = false
                            Toast.makeText(ctx, "Extracted $count files here", Toast.LENGTH_SHORT).show()
                            onChanged()
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                FluxText("Extract here", size = 13, color = Ink, weight = FontWeight.Bold)
            }
        }
        FluxText(
            "${entries.size} entries in archive",
            size = 12,
            color = Muted,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        )
        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Pri)
            }
        } else if (entries.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Archive, contentDescription = null, tint = Muted, modifier = Modifier.size(44.dp))
                    FluxText("Archive is empty or unreadable", color = Muted)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                itemsIndexed(entries) { idx, e ->
                    val topR = if (idx == 0) 22.dp else 8.dp
                    val botR = if (idx == entries.lastIndex) 22.dp else 8.dp
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = topR, topEnd = topR, bottomStart = botR, bottomEnd = botR))
                            .background(Surf)
                            .clickable(enabled = !e.isDirectory) {
                                scope.launch {
                                    val out = withContext(Dispatchers.IO) {
                                        ZipOps.extractSingle(zipFile, e.name, File(ctx.cacheDir, "zip_preview"))
                                    }
                                    if (out != null) {
                                        FileRepo.openFile(ctx, FileRepo.toFileItem(out))
                                    }
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = if (e.isDirectory) Icons.Rounded.Folder else Icons.Rounded.InsertDriveFile,
                            contentDescription = null,
                            tint = if (e.isDirectory) Color(0xFFFFD580) else Pri,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            FluxText(e.displayName, size = 14, weight = FontWeight.Bold)
                            FluxText(
                                if (e.isDirectory) e.name
                                else "${FileRepo.formatSize(e.size)} · compressed ${FileRepo.formatSize(e.compressedSize)}",
                                size = 11,
                                color = Muted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TextEditorBody(item: FileItem, isRootMode: Boolean, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by remember(item.path) { mutableStateOf("") }
    var original by remember(item.path) { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(item.path, isRootMode) {
        loading = true
        errorMsg = null
        val content = withContext(Dispatchers.IO) {
            if (isRootMode) RootOps.readText(item.path)
            else runCatching {
                if (item.file.length() > 2 * 1024 * 1024L) item.file.readText().take(200_000)
                else item.file.readText()
            }.getOrNull()
        }
        if (content != null) {
            text = content
            original = content
        } else {
            errorMsg = if (isRootMode) "Root read failed for this file." else "Unable to read this file as text."
        }
        loading = false
    }

    val dirty = text != original

    Column(modifier = Modifier.fillMaxSize()) {
        if (dirty) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfHigh)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FluxText("Unsaved changes", size = 13, color = Pri, weight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Pri)
                        .clickable {
                            scope.launch {
                                val ok = withContext(Dispatchers.IO) {
                                    if (isRootMode) {
                                        RootOps.writeText(item.path, text, File(ctx.cacheDir, "root_edit.tmp"))
                                    } else {
                                        runCatching { item.file.writeText(text); true }.getOrDefault(false)
                                    }
                                }
                                if (ok) {
                                    original = text
                                    onChanged()
                                    Toast.makeText(ctx, "Saved", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(ctx, "Save failed", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Save, contentDescription = null, tint = OnPri, modifier = Modifier.size(16.dp))
                        FluxText("Save", size = 13, color = OnPri, weight = FontWeight.Bold)
                    }
                }
            }
        }
        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Pri) }
            errorMsg != null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                FluxText(errorMsg!!, color = Muted)
            }
            else -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        cursorBrush = SolidColor(Pri),
                        textStyle = TextStyle(
                            color = Ink,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                        ),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}
