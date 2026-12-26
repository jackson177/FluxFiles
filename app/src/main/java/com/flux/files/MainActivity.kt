package com.flux.files

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.platform.LocalConfiguration
import com.flux.files.ui.components.BusyBanner
import com.flux.files.ui.components.FluxBottomBar
import com.flux.files.ui.components.FluxFabMenu
import com.flux.files.ui.components.FluxNavRail
import com.flux.files.ui.components.SelectionToolbar
import com.flux.files.ui.components.PopInVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.flux.files.data.AiHelper
import com.flux.files.data.FileItem
import com.flux.files.data.FileRepo
import com.flux.files.data.RootOps
import com.flux.files.data.ZipOps
import com.flux.files.ui.components.FileActionsSheet
import com.flux.files.ui.components.FileInfoDialog
import com.flux.files.ui.components.FilterSortSheet
import com.flux.files.ui.components.FluxAiSheet
import com.flux.files.ui.components.SettingsSheet
import com.flux.files.ui.components.TextInputDialog
import com.flux.files.ui.screens.BinScreen
import com.flux.files.ui.screens.BrowseScreen
import com.flux.files.ui.screens.CategoryFilesScreen
import com.flux.files.ui.screens.HomeScreen
import com.flux.files.ui.screens.NativeFileViewer
import com.flux.files.ui.screens.StarredScreen
import com.flux.files.ui.screens.canOpenNatively
import com.flux.files.ui.theme.Bg
import com.flux.files.ui.theme.FluxFilesTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : ComponentActivity() {
    private var resumeSignal = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (android.os.Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        FileRepo.init(this)
        setContent {
            FluxFilesTheme {
                FluxFilesRoot(resumeSignal.intValue)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumeSignal.intValue++
    }
}

@Composable
private fun FluxFilesRoot(resumeTick: Int) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    val pager = rememberPagerState { 4 }
    val selectedTab = pager.currentPage
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    fun navigate(index: Int) {
        focus.clearFocus()
        scope.launch { pager.animateScrollToPage(index, animationSpec = spring(.87f, 420f)) }
    }
    var searchQuery by remember { mutableStateOf("") }
    var currentDir by remember { mutableStateOf(FileRepo.rootDir) }
    var isRootMode by remember { mutableStateOf(false) }
    var hasPermission by remember { mutableStateOf(FileRepo.hasStoragePermission(ctx)) }

    var fabMenuOpen by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showFilter by remember { mutableStateOf(false) }
    var showNewFolder by remember { mutableStateOf(false) }
    var showNewFile by remember { mutableStateOf(false) }

    var viewerItem by remember { mutableStateOf<FileItem?>(null) }
    var activeCategory by remember { mutableStateOf<String?>(null) }
    var aiRequest by remember { mutableStateOf<Pair<String, String>?>(null) }
    var actionItem by remember { mutableStateOf<FileItem?>(null) }
    var renameItem by remember { mutableStateOf<FileItem?>(null) }
    var chmodItem by remember { mutableStateOf<FileItem?>(null) }
    var compressItem by remember { mutableStateOf<FileItem?>(null) }
    var infoItem by remember { mutableStateOf<FileItem?>(null) }
    var visibleItems by remember { mutableStateOf<List<FileItem>>(emptyList()) }

    // Multi-select (Browse tab) with the Expressive floating toolbar
    val selected = remember { mutableStateMapOf<String, FileItem>() }
    var zipSelection by remember { mutableStateOf(false) }
    val selecting = selected.isNotEmpty()
    LaunchedEffect(selectedTab, currentDir.absolutePath, FileRepo.m3eSelection) { selected.clear() }

    // Runs a long file operation off the main thread while showing the progress banner
    val runBusy: (String, suspend () -> Unit) -> Unit = { label, block ->
        scope.launch {
            FileRepo.busyLabel = label
            try { block() } finally { FileRepo.busyLabel = null }
        }
    }

    val homeState = rememberLazyListState()
    val browseState = rememberLazyListState()
    val starredState = rememberLazyListState()
    val binState = rememberLazyListState()

    val activeListState = when (selectedTab) {
        0 -> homeState
        1 -> browseState
        2 -> starredState
        else -> binState
    }
    val fabExpanded by remember(activeListState) {
        derivedStateOf { !activeListState.canScrollBackward || !activeListState.lastScrolledForward }
    }

    val refreshAll: () -> Unit = {
        scope.launch {
            withContext(Dispatchers.IO) { FileRepo.refreshHome(ctx) }
        }
    }

    LaunchedEffect(resumeTick, FileRepo.showHidden) {
        hasPermission = FileRepo.hasStoragePermission(ctx)
        if (FileRepo.rootEnabled && !FileRepo.rootGranted) {
            FileRepo.rootGranted = withContext(Dispatchers.IO) { RootOps.checkRoot() }
        }
        refreshAll()
    }

    val legacyPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        hasPermission = FileRepo.hasStoragePermission(ctx)
        refreshAll()
    }

    val allFilesLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        hasPermission = FileRepo.hasStoragePermission(ctx)
        refreshAll()
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val target = if (selectedTab == 1) currentDir else File(FileRepo.rootDir, "Download").apply { mkdirs() }
            scope.launch {
                val ok = withContext(Dispatchers.IO) { FileRepo.importUri(ctx, uri, target) }
                Toast.makeText(ctx, if (ok) "Imported into ${target.name}" else "Import failed", Toast.LENGTH_SHORT).show()
                refreshAll()
            }
        }
    }

    val requestStoragePermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val intent = Intent(
                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:${ctx.packageName}"),
                )
                allFilesLauncher.launch(intent)
            } catch (_: Exception) {
                allFilesLauncher.launch(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
        } else {
            legacyPermLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                )
            )
        }
    }

    val onFileClick: (FileItem) -> Unit = { item ->
        if (item.isDirectory) {
            currentDir = item.file
            navigate(1)
        } else if (isRootMode || canOpenNatively(item)) {
            viewerItem = item
        } else {
            FileRepo.openFile(ctx, item)
        }
    }

    val activeRootPath = if (isRootMode) "/" else FileRepo.rootDir.absolutePath
    BackHandler(enabled = viewerItem == null && activeCategory == null && (selecting || fabMenuOpen || (selectedTab == 1 && currentDir.absolutePath != activeRootPath))) {
        if (selecting) {
            selected.clear()
        } else if (fabMenuOpen) {
            fabMenuOpen = false
        } else if (selectedTab == 1 && currentDir.parentFile != null) {
            currentDir = currentDir.parentFile!!
        }
    }

    val useRail = FileRepo.m3eNavRail && LocalConfiguration.current.screenWidthDp >= 600
    val selectTab: (Int) -> Unit = {
        fabMenuOpen = false
        navigate(it)
    }

    Row(modifier = Modifier.fillMaxSize().background(Bg)) {
        if (useRail) {
            FluxNavRail(selectedTab = selectedTab, onSelect = selectTab)
        }
        Column(modifier = Modifier.weight(1f).fillMaxHeight().statusBarsPadding()) {
            Box(modifier = Modifier.weight(1f)) {
                HorizontalPager(state = pager, modifier = Modifier.fillMaxSize(),
                    userScrollEnabled = !selecting && !fabMenuOpen && viewerItem == null && activeCategory == null,
                    verticalAlignment = androidx.compose.ui.Alignment.Top) { tab ->
                    Box(Modifier.fillMaxSize().graphicsLayer {
                        val distance = kotlin.math.abs(pager.getOffsetDistanceInPages(tab)).coerceIn(0f, 1f)
                        alpha = 1f - distance * .42f
                        scaleX = 1f - distance * .03f
                        scaleY = scaleX
                    }) {
                    when (tab) {
                        0 -> HomeScreen(
                            listState = homeState,
                            hasPermission = hasPermission,
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            onRequestPermission = requestStoragePermission,
                            onOpenSettings = { showSettings = true },
                            onOpenFilter = { showFilter = true },
                            onOpenCollectionPath = { path ->
                                if (path == "/" && FileRepo.rootEnabled && FileRepo.rootGranted) {
                                    isRootMode = true
                                    currentDir = File("/")
                                } else {
                                    isRootMode = false
                                    val dir = File(path)
                                    if (dir.exists()) currentDir = dir
                                }
                                navigate(1)
                            },
                            onOpenCategory = { key -> activeCategory = key },
                            onAskAiOrganize = { names ->
                                aiRequest = "Smart organize suggestions" to AiHelper.organizePrompt(names)
                            },
                            onFileClick = onFileClick,
                            onFileMore = { actionItem = it },
                        )
                        1 -> BrowseScreen(
                            currentDir = currentDir,
                            isRootMode = isRootMode,
                            onToggleRootMode = { enable ->
                                isRootMode = enable
                                currentDir = if (enable) File("/") else FileRepo.rootDir
                            },
                            listState = browseState,
                            hasPermission = hasPermission,
                            onNavigate = { currentDir = it },
                            onRequestPermission = requestStoragePermission,
                            onOpenSettings = { showSettings = true },
                            onFileClick = { item ->
                                if (selecting) {
                                    if (selected.containsKey(item.path)) selected.remove(item.path) else selected[item.path] = item
                                } else {
                                    onFileClick(item)
                                }
                            },
                            onFileLongClick = { item ->
                                if (FileRepo.m3eSelection) {
                                    if (selected.containsKey(item.path)) selected.remove(item.path) else selected[item.path] = item
                                } else {
                                    actionItem = item
                                }
                            },
                            selectedPaths = selected.keys,
                            onItemsLoaded = { visibleItems = it },
                            onFileMore = { actionItem = it },
                            onPasted = refreshAll,
                            runBusy = runBusy,
                        )
                        2 -> StarredScreen(
                            listState = starredState,
                            onOpenSettings = { showSettings = true },
                            onFileClick = onFileClick,
                            onFileMore = { actionItem = it },
                        )
                        else -> BinScreen(
                            listState = binState,
                            onOpenSettings = { showSettings = true },
                            onChanged = refreshAll,
                        )
                    }
                }

                }
                if (selectedTab != 3 && !selecting) {
                    FluxFabMenu(
                        visible = true,
                        expanded = fabExpanded,
                        menuOpen = fabMenuOpen,
                        onToggleMenu = { fabMenuOpen = !fabMenuOpen },
                        onNewFolder = {
                            if (!hasPermission) requestStoragePermission() else showNewFolder = true
                        },
                        onNewFile = {
                            if (!hasPermission) requestStoragePermission() else showNewFile = true
                        },
                        onImportFile = {
                            if (!hasPermission) requestStoragePermission() else importLauncher.launch(arrayOf("*/*"))
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 14.dp),
                    )
                }

                PopInVisibility(
                    visible = selecting,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                ) {
                    val rootActive = isRootMode && selectedTab == 1
                    SelectionToolbar(
                        count = selected.size,
                        onClose = { selected.clear() },
                        onSelectAll = {
                            if (selected.size == visibleItems.size) selected.clear()
                            else visibleItems.forEach { selected[it.path] = it }
                        },
                        onCopy = {
                            FileRepo.clipboardPaths.clear()
                            FileRepo.clipboardPaths.addAll(selected.keys)
                            FileRepo.clipboardIsMove = false
                            Toast.makeText(ctx, "${selected.size} item(s) ready to paste", Toast.LENGTH_SHORT).show()
                            selected.clear()
                        },
                        onMove = {
                            FileRepo.clipboardPaths.clear()
                            FileRepo.clipboardPaths.addAll(selected.keys)
                            FileRepo.clipboardIsMove = true
                            Toast.makeText(ctx, "${selected.size} item(s) ready to move. Open a folder and tap Paste.", Toast.LENGTH_SHORT).show()
                            selected.clear()
                        },
                        onShare = { FileRepo.shareFiles(ctx, selected.values.toList()) },
                        onZip = { zipSelection = true },
                        onDelete = {
                            val items = selected.values.toList()
                            selected.clear()
                            runBusy("Moving ${items.size} item(s) to Bin…") {
                                val n = withContext(Dispatchers.IO) {
                                    items.count { if (rootActive) RootOps.delete(it.path) else FileRepo.moveToBin(it) }
                                }
                                FileRepo.dataVersion++
                                refreshAll()
                                Toast.makeText(ctx, if (rootActive) "Deleted $n item(s)" else "Moved $n item(s) to Bin", Toast.LENGTH_SHORT).show()
                            }
                        },
                    )
                }

                BusyBanner(
                    label = FileRepo.busyLabel,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = if (selecting) 140.dp else 84.dp),
                )
            }
            if (!useRail) {
                FluxBottomBar(pager = pager, onSelect = selectTab)
            }
        }
    }

    if (zipSelection) {
        val items = selected.values.toList()
        TextInputDialog(
            title = "Compress ${items.size} item(s)",
            initialValue = "${currentDir.name.ifBlank { "archive" }}.zip",
            placeholder = "archive.zip",
            confirmLabel = "Compress",
            onDismiss = { zipSelection = false },
            onConfirm = { rawName ->
                val zipName = if (rawName.lowercase().endsWith(".zip")) rawName else "$rawName.zip"
                val destZip = File(currentDir, zipName)
                zipSelection = false
                selected.clear()
                runBusy("Compressing to $zipName…") {
                    val ok = withContext(Dispatchers.IO) { ZipOps.compress(items.map { it.file }, destZip) }
                    FileRepo.dataVersion++
                    refreshAll()
                    Toast.makeText(ctx, if (ok) "Created $zipName" else "Compression failed", Toast.LENGTH_SHORT).show()
                }
            },
        )
    }

    activeCategory?.let { catKey ->
        CategoryFilesScreen(
            typeKey = catKey,
            onClose = { activeCategory = null },
            onOpenFilter = { showFilter = true },
            onAskAiOrganize = { names ->
                aiRequest = "Organize $catKey" to AiHelper.organizePrompt(names)
            },
            onFileClick = onFileClick,
            onFileMore = { actionItem = it },
        )
    }

    viewerItem?.let { item ->
        NativeFileViewer(
            item = item,
            isRootMode = isRootMode && selectedTab == 1,
            onClose = { viewerItem = null },
            onChanged = {
                FileRepo.dataVersion++
                refreshAll()
            },
        )
    }

    aiRequest?.let { (title, prompt) ->
        FluxAiSheet(
            title = title,
            prompt = prompt,
            onOpenSettings = { showSettings = true },
            onDismiss = { aiRequest = null },
        )
    }

    actionItem?.let { item ->
        val rootActive = isRootMode && selectedTab == 1
        FileActionsSheet(
            item = item,
            isStarred = FileRepo.isStarred(item.path),
            isRootMode = rootActive,
            onDismiss = { actionItem = null },
            onOpen = { onFileClick(item) },
            onShare = { FileRepo.shareFile(ctx, item) },
            onStar = { FileRepo.toggleStar(item.path) },
            onRename = { renameItem = item },
            onCopy = {
                FileRepo.clipboardPaths.clear()
                FileRepo.clipboardPaths.add(item.path)
                FileRepo.clipboardIsMove = false
                Toast.makeText(ctx, "Copied. Open Browse and tap Paste.", Toast.LENGTH_SHORT).show()
            },
            onMove = {
                FileRepo.clipboardPaths.clear()
                FileRepo.clipboardPaths.add(item.path)
                FileRepo.clipboardIsMove = true
                Toast.makeText(ctx, "Ready to move. Open Browse and tap Paste.", Toast.LENGTH_SHORT).show()
            },
            onCompress = { compressItem = item },
            onAskAi = if (!item.isDirectory && item.extension in setOf("txt", "md", "json", "xml", "log", "csv", "kt", "java", "py", "js", "html", "css", "sh", "prop", "cfg", "yml", "yaml")) {
                {
                    scope.launch {
                        val content = withContext(Dispatchers.IO) {
                            if (rootActive) RootOps.readText(item.path)
                            else runCatching { item.file.readText() }.getOrNull()
                        } ?: ""
                        aiRequest = "AI summary · ${item.name}" to AiHelper.summarizePrompt(item.name, content)
                    }
                }
            } else null,
            onExtract = {
                runBusy("Extracting ${item.name}…") {
                    val dest = File(item.file.parentFile, item.file.nameWithoutExtension)
                    val count = withContext(Dispatchers.IO) {
                        runCatching { ZipOps.extractAll(item.file, dest) }.getOrDefault(0)
                    }
                    FileRepo.dataVersion++
                    refreshAll()
                    Toast.makeText(ctx, "Extracted $count files to ${dest.name}/", Toast.LENGTH_SHORT).show()
                }
            },
            onChmod = { chmodItem = item },
            onCopyPath = { FileRepo.copyPath(ctx, item.path) },
            onInfo = { infoItem = item },
            onTrash = {
                if (rootActive) {
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { RootOps.delete(item.path) }
                        FileRepo.dataVersion++
                        Toast.makeText(ctx, if (ok) "Deleted (root)" else "Root delete failed", Toast.LENGTH_SHORT).show()
                    }
                } else if (FileRepo.moveToBin(item)) {
                    Toast.makeText(ctx, "Moved to Bin", Toast.LENGTH_SHORT).show()
                    refreshAll()
                } else {
                    Toast.makeText(ctx, "Couldn't move to Bin", Toast.LENGTH_SHORT).show()
                }
            },
        )
    }

    compressItem?.let { item ->
        TextInputDialog(
            title = "Compress to ZIP",
            initialValue = "${item.file.nameWithoutExtension}.zip",
            placeholder = "archive.zip",
            confirmLabel = "Compress",
            onDismiss = { compressItem = null },
            onConfirm = { rawName ->
                val zipName = if (rawName.lowercase().endsWith(".zip")) rawName else "$rawName.zip"
                val destZip = File(item.file.parentFile ?: FileRepo.rootDir, zipName)
                runBusy("Compressing to $zipName…") {
                    val ok = withContext(Dispatchers.IO) { ZipOps.compress(listOf(item.file), destZip) }
                    FileRepo.dataVersion++
                    refreshAll()
                    Toast.makeText(ctx, if (ok) "Created $zipName" else "Compression failed", Toast.LENGTH_SHORT).show()
                }
                compressItem = null
            },
        )
    }

    chmodItem?.let { item ->
        TextInputDialog(
            title = "Permissions (chmod)",
            initialValue = "644",
            placeholder = "e.g. 755 or 644",
            confirmLabel = "Apply",
            onDismiss = { chmodItem = null },
            onConfirm = { mode ->
                scope.launch {
                    val ok = withContext(Dispatchers.IO) { RootOps.chmod(item.path, mode.trim()) }
                    Toast.makeText(ctx, if (ok) "Updated permissions to $mode" else "chmod failed", Toast.LENGTH_SHORT).show()
                    FileRepo.dataVersion++
                }
                chmodItem = null
            },
        )
    }

    renameItem?.let { item ->
        val rootActive = isRootMode && selectedTab == 1
        TextInputDialog(
            title = "Rename",
            initialValue = item.name,
            placeholder = "New name",
            confirmLabel = "Rename",
            onDismiss = { renameItem = null },
            onConfirm = { newName ->
                if (rootActive) {
                    val parent = item.path.substringBeforeLast('/').ifEmpty { "/" }
                    val dst = if (parent == "/") "/$newName" else "$parent/$newName"
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { RootOps.move(item.path, dst) }
                        FileRepo.dataVersion++
                        Toast.makeText(ctx, if (ok) "Renamed" else "Root rename failed", Toast.LENGTH_SHORT).show()
                    }
                } else if (FileRepo.rename(item, newName)) {
                    Toast.makeText(ctx, "Renamed", Toast.LENGTH_SHORT).show()
                    refreshAll()
                } else {
                    Toast.makeText(ctx, "Rename failed", Toast.LENGTH_SHORT).show()
                }
                renameItem = null
            },
        )
    }

    infoItem?.let { item ->
        FileInfoDialog(item = item, onDismiss = { infoItem = null })
    }

    if (showNewFolder) {
        val rootActive = isRootMode && selectedTab == 1
        val target = if (selectedTab == 1) currentDir else FileRepo.rootDir
        TextInputDialog(
            title = "New folder",
            placeholder = "Folder name",
            confirmLabel = "Create",
            onDismiss = { showNewFolder = false },
            onConfirm = { name ->
                if (rootActive) {
                    val dst = if (target.absolutePath == "/") "/$name" else "${target.absolutePath}/$name"
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { RootOps.mkdir(dst) }
                        FileRepo.dataVersion++
                        Toast.makeText(ctx, if (ok) "Folder created (root)" else "Root mkdir failed", Toast.LENGTH_SHORT).show()
                    }
                } else if (FileRepo.createFolder(target, name)) {
                    Toast.makeText(ctx, "Folder created", Toast.LENGTH_SHORT).show()
                    refreshAll()
                } else {
                    Toast.makeText(ctx, "Couldn't create folder", Toast.LENGTH_SHORT).show()
                }
                showNewFolder = false
            },
        )
    }

    if (showNewFile) {
        val target = if (selectedTab == 1) currentDir else File(FileRepo.rootDir, "Documents").apply { mkdirs() }
        TextInputDialog(
            title = "New text file",
            initialValue = "note.txt",
            placeholder = "File name",
            confirmLabel = "Create",
            onDismiss = { showNewFile = false },
            onConfirm = { name ->
                if (FileRepo.createTextFile(target, name)) {
                    Toast.makeText(ctx, "Created $name", Toast.LENGTH_SHORT).show()
                    refreshAll()
                } else {
                    Toast.makeText(ctx, "Couldn't create file", Toast.LENGTH_SHORT).show()
                }
                showNewFile = false
            },
        )
    }

    if (showFilter) {
        FilterSortSheet(onDismiss = { showFilter = false }, onChanged = refreshAll)
    }

    if (showSettings) {
        SettingsSheet(
            hasPermission = hasPermission,
            onRequestPermission = requestStoragePermission,
            onDismiss = { showSettings = false },
        )
    }
}
