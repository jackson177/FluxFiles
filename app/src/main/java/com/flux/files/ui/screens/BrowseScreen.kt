package com.flux.files.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.rounded.Check
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.flux.files.ui.components.FluxButtonGroup
import com.flux.files.ui.components.FluxLoading
import com.flux.files.ui.components.SortSplitButton
import com.flux.files.ui.components.headerCollapse
import com.flux.files.ui.components.kindPolygon
import com.flux.files.ui.components.pressScale
import com.flux.files.ui.components.rememberBadgeShape
import com.flux.files.ui.components.rememberFluxHaptics
import com.flux.files.ui.theme.SecBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flux.files.data.FileItem
import com.flux.files.data.FileKind
import com.flux.files.data.FileRepo
import com.flux.files.data.RootOps
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import com.flux.files.ui.components.FluxFilesHeader
import com.flux.files.ui.components.FluxText
import com.flux.files.ui.components.GroupedFileRow
import com.flux.files.ui.components.kindBadgeColor
import com.flux.files.ui.components.kindIcon
import com.flux.files.ui.components.rememberAsyncThumbnail
import com.flux.files.ui.theme.Ink
import com.flux.files.ui.theme.Muted
import com.flux.files.ui.theme.OnPri
import com.flux.files.ui.theme.OnPriBox
import com.flux.files.ui.theme.Pri
import com.flux.files.ui.theme.PriBox
import com.flux.files.ui.theme.Surf
import java.io.File

@Composable
fun BrowseScreen(
    currentDir: File,
    isRootMode: Boolean,
    onToggleRootMode: (Boolean) -> Unit,
    listState: LazyListState,
    hasPermission: Boolean,
    onNavigate: (File) -> Unit,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onFileClick: (FileItem) -> Unit,
    onFileMore: (FileItem) -> Unit,
    onPasted: () -> Unit,
    onFileLongClick: (FileItem) -> Unit = {},
    selectedPaths: Set<String> = emptySet(),
    onItemsLoaded: (List<FileItem>) -> Unit = {},
    runBusy: (String, suspend () -> Unit) -> Unit = { _, _ -> },
) {
    val ctx = LocalContext.current
    val rootPath = if (isRootMode) "/" else FileRepo.rootDir.absolutePath
    var items by remember { mutableStateOf<List<FileItem>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(
        currentDir.absolutePath,
        isRootMode,
        FileRepo.dataVersion,
        FileRepo.showHidden,
        FileRepo.sortOrder,
        FileRepo.sortAscending,
        hasPermission,
    ) {
        if (!isRootMode && !hasPermission) {
            items = emptyList()
            loading = false
            return@LaunchedEffect
        }
        loading = true
        items = withContext(Dispatchers.IO) {
            if (isRootMode) RootOps.listDir(currentDir.absolutePath, FileRepo.showHidden)
            else FileRepo.listDirectory(currentDir)
        }
        loading = false
        onItemsLoaded(items)
    }

    val crumbs = remember(currentDir.absolutePath, isRootMode) {
        val list = mutableListOf<Pair<String, File>>()
        if (isRootMode) {
            list.add("Root /" to File("/"))
            val rel = currentDir.absolutePath.trim('/')
            if (rel.isNotEmpty()) {
                var acc = ""
                for (part in rel.split('/')) {
                    acc = "$acc/$part"
                    list.add(part to File(acc))
                }
            }
        } else {
            list.add("Internal" to FileRepo.rootDir)
            val rel = currentDir.absolutePath.removePrefix(FileRepo.rootDir.absolutePath).trim('/')
            if (rel.isNotEmpty()) {
                var acc = FileRepo.rootDir.absolutePath
                for (part in rel.split('/')) {
                    acc = "$acc/$part"
                    list.add(part to File(acc))
                }
            }
        }
        list
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FluxFilesHeader(
            title = if (isRootMode) "root /" else "browse",
            collapse = headerCollapse(listState),
            onIconClick = {
                FileRepo.themedHeaderIcon = !FileRepo.themedHeaderIcon
                FileRepo.savePrefs()
            },
            onProfileClick = onOpenSettings,
            trailingAction = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (FileRepo.rootEnabled && FileRepo.rootGranted) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isRootMode) Pri else Surf)
                                .clickable { onToggleRootMode(!isRootMode) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isRootMode) Icons.Rounded.Security else Icons.Rounded.Smartphone,
                                    contentDescription = null,
                                    tint = if (isRootMode) OnPri else Ink,
                                    modifier = Modifier.size(14.dp),
                                )
                                FluxText(if (isRootMode) "Root" else "Internal", size = 12, color = if (isRootMode) OnPri else Ink, weight = FontWeight.Bold)
                            }
                        }
                    }
                    if (!FileRepo.m3eButtonGroups) {
                        IconButton(
                            onClick = {
                                FileRepo.gridView = !FileRepo.gridView
                                FileRepo.savePrefs()
                            },
                        ) {
                            Icon(
                                imageVector = if (FileRepo.gridView) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                                contentDescription = "Switch layout",
                                tint = Ink,
                            )
                        }
                    }
                }
            },
        )
        // Breadcrumbs row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (currentDir.absolutePath != rootPath && currentDir.parentFile != null) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Surf)
                        .clickable { onNavigate(currentDir.parentFile!!) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Up", tint = Ink, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.size(4.dp))
            }
            crumbs.forEachIndexed { idx, (label, dir) ->
                val isLast = idx == crumbs.lastIndex
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isLast) Pri else Surf)
                        .clickable { onNavigate(dir) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    FluxText(label, size = 13, color = if (isLast) OnPri else Ink, weight = FontWeight.Bold)
                }
                if (!isLast) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Muted, modifier = Modifier.size(16.dp))
                }
            }
        }
        // Expressive view + sort controls: connected list/grid group and a sort split button
        if (FileRepo.m3eButtonGroups && hasPermission) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FluxButtonGroup(
                    labels = listOf("", ""),
                    icons = listOf(Icons.Rounded.ViewAgenda, Icons.Rounded.GridView),
                    selectedIndex = if (FileRepo.gridView) 1 else 0,
                    onSelect = {
                        FileRepo.gridView = it == 1
                        FileRepo.savePrefs()
                    },
                    modifier = Modifier.width(132.dp),
                )
                Spacer(Modifier.weight(1f))
                SortSplitButton(onChanged = onPasted)
            }
        }
        // Clipboard paste bar
        if (FileRepo.clipboardPaths.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(PriBox)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = OnPriBox, modifier = Modifier.size(20.dp))
                FluxText(
                    "${FileRepo.clipboardPaths.size} item(s) to ${if (FileRepo.clipboardIsMove) "move" else "copy"}",
                    size = 13,
                    color = OnPriBox,
                    weight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Pri)
                        .clickable(enabled = FileRepo.busyLabel == null) {
                            val srcList = FileRepo.clipboardPaths.toList()
                            val move = FileRepo.clipboardIsMove
                            val target = currentDir
                            val verb = if (move) "Moving" else "Copying"
                            runBusy("$verb ${srcList.size} item(s)…") {
                                if (isRootMode) {
                                    val targetPath = target.absolutePath
                                    val n = withContext(Dispatchers.IO) {
                                        srcList.count { sp ->
                                            val name = sp.substringAfterLast('/')
                                            val dst = if (targetPath == "/") "/$name" else "$targetPath/$name"
                                            if (move) RootOps.move(sp, dst) else RootOps.copy(sp, dst)
                                        }
                                    }
                                    if (move) FileRepo.clipboardPaths.clear()
                                    FileRepo.dataVersion++
                                    Toast.makeText(ctx, "Root pasted $n item(s)", Toast.LENGTH_SHORT).show()
                                } else {
                                    val n = withContext(Dispatchers.IO) { FileRepo.pasteClipboard(target) }
                                    Toast.makeText(ctx, "Pasted $n item(s)", Toast.LENGTH_SHORT).show()
                                }
                                onPasted()
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    FluxText("Paste", size = 13, color = OnPri, weight = FontWeight.Bold)
                }
                IconButton(onClick = { FileRepo.clipboardPaths.clear() }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cancel", tint = OnPriBox, modifier = Modifier.size(18.dp))
                }
            }
        }

        if (!hasPermission) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = Muted, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                FluxText("Allow All Files Access to browse folders", size = 16, weight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Pri)
                        .clickable(onClick = onRequestPermission)
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                ) {
                    FluxText("Grant permission", size = 14, color = OnPri, weight = FontWeight.Bold)
                }
            }
        } else if (loading && items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                FluxLoading()
            }
        } else if (items.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = Muted, modifier = Modifier.size(44.dp))
                Spacer(Modifier.height(8.dp))
                FluxText("This folder is empty", size = 15, color = Muted)
            }
        } else if (FileRepo.gridView) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items, key = { it.path }) { item ->
                    val thumb = if (item.kind == FileKind.IMAGE) rememberAsyncThumbnail(item.path) else null
                    val isSel = item.path in selectedPaths
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val scale = pressScale(interaction, 0.95f)
                    val haptics = rememberFluxHaptics()
                    val tileShape = rememberBadgeShape(kindPolygon(item.kind), pressed || isSel)
                    Column(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSel) SecBox else Surf)
                            .combinedClickable(
                                interactionSource = interaction,
                                indication = LocalIndication.current,
                                onLongClick = {
                                    haptics(HapticFeedbackType.LongPress)
                                    onFileLongClick(item)
                                },
                            ) { onFileClick(item) }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(if (thumb != null && !isSel) RoundedCornerShape(14.dp) else tileShape)
                                .background(if (isSel) Pri else kindBadgeColor(item.kind)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSel) {
                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = OnPri, modifier = Modifier.size(30.dp))
                            } else if (thumb != null) {
                                Image(
                                    bitmap = thumb.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(kindIcon(item.kind), contentDescription = null, tint = Color(0xFF1A1D21), modifier = Modifier.size(30.dp))
                            }
                        }
                        FluxText(item.name, size = 12, weight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                itemsIndexed(items, key = { _, item -> item.path }) { idx, item ->
                    GroupedFileRow(
                        item = item,
                        index = idx,
                        totalCount = items.size,
                        isStarred = FileRepo.isStarred(item.path),
                        isSelected = item.path in selectedPaths,
                        onClick = { onFileClick(item) },
                        onLongClick = { onFileLongClick(item) },
                        onToggleStar = { FileRepo.toggleStar(item.path) },
                        onMoreClick = { onFileMore(item) },
                    )
                }
            }
        }
    }
}
