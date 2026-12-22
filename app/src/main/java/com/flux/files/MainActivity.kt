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
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import com.flux.files.data.FileItem
import com.flux.files.data.FileRepo
import com.flux.files.ui.components.ExpandableFab
import com.flux.files.ui.components.FileActionsSheet
import com.flux.files.ui.components.FileInfoDialog
import com.flux.files.ui.components.FilterSortSheet
import com.flux.files.ui.components.FluxNavBar
import com.flux.files.ui.components.SettingsSheet
import com.flux.files.ui.components.TextInputDialog
import com.flux.files.ui.screens.BinScreen
import com.flux.files.ui.screens.BrowseScreen
import com.flux.files.ui.screens.HomeScreen
import com.flux.files.ui.screens.StarredScreen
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

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var currentDir by remember { mutableStateOf(FileRepo.rootDir) }
    var hasPermission by remember { mutableStateOf(FileRepo.hasStoragePermission(ctx)) }

    var fabMenuOpen by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showFilter by remember { mutableStateOf(false) }
    var showNewFolder by remember { mutableStateOf(false) }
    var showNewFile by remember { mutableStateOf(false) }

    var actionItem by remember { mutableStateOf<FileItem?>(null) }
    var renameItem by remember { mutableStateOf<FileItem?>(null) }
    var infoItem by remember { mutableStateOf<FileItem?>(null) }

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
    // Expand FAB immediately when scrolling up, collapse immediately when scrolling down
    var fabExpanded by remember { mutableStateOf(true) }
    var prevIndex by remember(selectedTab) { mutableIntStateOf(0) }
    var prevOffset by remember(selectedTab) { mutableIntStateOf(0) }
    LaunchedEffect(activeListState, selectedTab) {
        fabExpanded = true
        prevIndex = activeListState.firstVisibleItemIndex
        prevOffset = activeListState.firstVisibleItemScrollOffset
        androidx.compose.runtime.snapshotFlow {
            activeListState.firstVisibleItemIndex to activeListState.firstVisibleItemScrollOffset
        }.collect { (idx, off) ->
            val scrollingDown = idx > prevIndex || (idx == prevIndex && off > prevOffset + 6)
            val scrollingUp = idx < prevIndex || (idx == prevIndex && off < prevOffset - 6)
            if (scrollingDown) fabExpanded = false
            else if (scrollingUp || (idx == 0 && off == 0)) fabExpanded = true
            prevIndex = idx
            prevOffset = off
        }
    }

    val refreshAll: () -> Unit = {
        scope.launch {
            withContext(Dispatchers.IO) { FileRepo.refreshHome(ctx) }
        }
    }

    LaunchedEffect(resumeTick) {
        hasPermission = FileRepo.hasStoragePermission(ctx)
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
            selectedTab = 1
        } else {
            FileRepo.openFile(ctx, item)
        }
    }

    BackHandler(enabled = fabMenuOpen || (selectedTab == 1 && currentDir.absolutePath != FileRepo.rootDir.absolutePath)) {
        if (fabMenuOpen) {
            fabMenuOpen = false
        } else if (selectedTab == 1 && currentDir.parentFile != null) {
            currentDir = currentDir.parentFile!!
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Box(modifier = Modifier.weight(1f)) {
                Crossfade(
                    targetState = selectedTab,
                    animationSpec = tween(220),
                    label = "tabFade",
                ) { tab ->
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
                                val dir = File(path)
                                if (dir.exists()) currentDir = dir
                                selectedTab = 1
                            },
                            onFileClick = onFileClick,
                            onFileMore = { actionItem = it },
                        )
                        1 -> BrowseScreen(
                            currentDir = currentDir,
                            listState = browseState,
                            hasPermission = hasPermission,
                            onNavigate = { currentDir = it },
                            onRequestPermission = requestStoragePermission,
                            onOpenSettings = { showSettings = true },
                            onFileClick = onFileClick,
                            onFileMore = { actionItem = it },
                            onPasted = refreshAll,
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

                if (selectedTab != 3) {
                    ExpandableFab(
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
            }
            FluxNavBar(
                selectedTab = selectedTab,
                onSelect = {
                    fabMenuOpen = false
                    selectedTab = it
                },
            )
        }
    }

    actionItem?.let { item ->
        FileActionsSheet(
            item = item,
            isStarred = FileRepo.isStarred(item.path),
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
            onCopyPath = { FileRepo.copyPath(ctx, item.path) },
            onInfo = { infoItem = item },
            onTrash = {
                if (FileRepo.moveToBin(item)) {
                    Toast.makeText(ctx, "Moved to Bin", Toast.LENGTH_SHORT).show()
                    refreshAll()
                } else {
                    Toast.makeText(ctx, "Couldn't move to Bin", Toast.LENGTH_SHORT).show()
                }
            },
        )
    }

    renameItem?.let { item ->
        TextInputDialog(
            title = "Rename",
            initialValue = item.name,
            placeholder = "New name",
            confirmLabel = "Rename",
            onDismiss = { renameItem = null },
            onConfirm = { newName ->
                if (FileRepo.rename(item, newName)) {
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
        val target = if (selectedTab == 1) currentDir else FileRepo.rootDir
        TextInputDialog(
            title = "New folder",
            placeholder = "Folder name",
            confirmLabel = "Create",
            onDismiss = { showNewFolder = false },
            onConfirm = { name ->
                if (FileRepo.createFolder(target, name)) {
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
