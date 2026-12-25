package com.flux.files.ui.screens

import com.flux.files.ui.components.headerCollapse
import com.flux.files.ui.components.FluxButtonGroup
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flux.files.data.FileItem
import com.flux.files.data.FileRepo
import com.flux.files.data.FilterCategory
import com.flux.files.ui.components.rememberBadgeShape
import com.flux.files.ui.components.pressScale
import com.flux.files.ui.components.FluxFilesHeader
import com.flux.files.ui.components.FluxSearchBar
import com.flux.files.ui.components.FluxText
import com.flux.files.ui.components.GroupedFileRow
import com.flux.files.ui.components.HeroCarousel
import com.flux.files.ui.components.WavyStorageCard
import com.flux.files.ui.theme.Muted
import com.flux.files.ui.theme.OnPri
import com.flux.files.ui.theme.OnPriBox
import com.flux.files.ui.theme.Pri
import com.flux.files.ui.theme.PriBox
import com.flux.files.ui.theme.Surf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(
    listState: LazyListState,
    hasPermission: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFilter: () -> Unit,
    onOpenCollectionPath: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onAskAiOrganize: (List<String>) -> Unit,
    onFileClick: (FileItem) -> Unit,
    onFileMore: (FileItem) -> Unit,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedSeg by remember { mutableIntStateOf(0) }
    var selectedCard by remember { mutableIntStateOf(0) }
    var cleanedState by remember { mutableStateOf(false) }
    var isScanning by remember { mutableStateOf(false) }
    var cleanLabel by remember { mutableStateOf("Clean up") }

    val category = FilterCategory.entries[selectedSeg]
    val filteredFiles = remember(FileRepo.recentFiles.toList(), query, selectedSeg, FileRepo.dataVersion) {
        FileRepo.recentFiles.filter { item ->
            FileRepo.matchesCategory(item, category) &&
                (query.isBlank() || item.name.contains(query, ignoreCase = true))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FluxFilesHeader(
            title = "flux files",
            collapse = headerCollapse(listState),
            onIconClick = {
                FileRepo.themedHeaderIcon = !FileRepo.themedHeaderIcon
                FileRepo.savePrefs()
            },
            onProfileClick = onOpenSettings,
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "search") {
                FluxSearchBar(
                    query = query,
                    onQueryChange = onQueryChange,
                    onFilterClick = onOpenFilter,
                )
            }
            item(key = "segments") {
                FluxButtonGroup(
                    labels = FilterCategory.entries.map { it.label },
                    selectedIndex = selectedSeg,
                    onSelect = { selectedSeg = it },
                )
            }
            if (!hasPermission) {
                item(key = "perm") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(PriBox)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = OnPriBox, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            FluxText("All files access needed", size = 15, color = OnPriBox, weight = FontWeight.Bold)
                            FluxText("Allow access to browse, organize and clean your device storage.", size = 12, color = OnPriBox.copy(alpha = 0.8f), maxLines = 2)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Pri)
                                .clickable(onClick = onRequestPermission)
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                        ) {
                            FluxText("Allow", size = 13, color = OnPri, weight = FontWeight.Bold)
                        }
                    }
                }
            }
            item(key = "hero") {
                HeroCarousel(
                    cards = FileRepo.collections.toList(),
                    selectedIndex = selectedCard,
                    onSelect = { selectedCard = it },
                    onOpen = { card -> onOpenCollectionPath(card.path) },
                )
            }
            item(key = "storage") {
                WavyStorageCard(
                    stats = FileRepo.storageStats,
                    autoClean = FileRepo.autoClean,
                    cleanedLabel = cleanLabel,
                    isCleaned = cleanedState,
                    isScanning = isScanning,
                    categoryCounts = FileRepo.categoryCounts,
                    onAutoCleanChange = {
                        FileRepo.autoClean = it
                        FileRepo.savePrefs()
                    },
                    onCleanClick = {
                        if (!hasPermission) {
                            onRequestPermission()
                            return@WavyStorageCard
                        }
                        scope.launch {
                            isScanning = true
                            cleanLabel = "Scanning…"
                            val report = withContext(Dispatchers.IO) { FileRepo.scanJunk() }
                            if (report.files.isEmpty()) {
                                cleanedState = true
                                cleanLabel = "All clean"
                                Toast.makeText(ctx, "No junk files found", Toast.LENGTH_SHORT).show()
                            } else {
                                val freed = withContext(Dispatchers.IO) { FileRepo.cleanJunk(report) }
                                FileRepo.refreshHome(ctx)
                                cleanedState = true
                                cleanLabel = "Cleaned"
                                Toast.makeText(ctx, "Freed ${FileRepo.formatSize(freed)}", Toast.LENGTH_SHORT).show()
                            }
                            isScanning = false
                        }
                    },
                )
            }
            item(key = "shortcuts") {
                val shortcuts = buildList {
                    add(Triple("Downloads", Icons.Rounded.Download, "cat:Downloads"))
                    add(Triple("DCIM", Icons.Rounded.PhotoLibrary, "cat:DCIM"))
                    add(Triple("Documents", Icons.Rounded.Description, "cat:Documents"))
                    add(Triple("Large", Icons.Rounded.Storage, "cat:Large"))
                    add(Triple("Duplicates", Icons.Rounded.FileCopy, "cat:Duplicates"))
                    add(Triple("Ask AI", Icons.Rounded.AutoAwesome, "ai:organize"))
                    add(Triple("Internal", Icons.Rounded.Smartphone, "path:${FileRepo.rootDir.absolutePath}"))
                    if (FileRepo.rootEnabled && FileRepo.rootGranted) {
                        add(Triple("Root /", Icons.Rounded.Security, "path:/"))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    shortcuts.forEach { (label, icon, target) ->
                        val isAi = target.startsWith("ai:")
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isAi) PriBox else Surf)
                                .border(
                                    width = 1.dp,
                                    color = if (isAi) Pri.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.05f),
                                    shape = CircleShape,
                                )
                                .clickable {
                                    when {
                                        target.startsWith("cat:") -> onOpenCategory(target.removePrefix("cat:"))
                                        target == "ai:organize" -> onAskAiOrganize(FileRepo.recentFiles.map { it.name })
                                        else -> onOpenCollectionPath(target.removePrefix("path:"))
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(icon, contentDescription = null, tint = if (isAi) OnPriBox else Pri, modifier = Modifier.size(16.dp))
                            FluxText(label, size = 13, color = if (isAi) OnPriBox else com.flux.files.ui.theme.Ink, weight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (FileRepo.categoryCounts.isNotEmpty()) {
                item(key = "categories") {
                    val catMeta = listOf(
                        Triple("Images", Icons.Rounded.PhotoLibrary, Color(0xFFB5E892)),
                        Triple("Videos", Icons.Rounded.Videocam, Color(0xFFFFB3C6)),
                        Triple("Audio", Icons.Rounded.AudioFile, Color(0xFFD9C2FF)),
                        Triple("Docs", Icons.Rounded.Description, Color(0xFFFFD580)),
                        Triple("Archives", Icons.Rounded.Archive, Color(0xFFFFC99F)),
                        Triple("APKs", Icons.Rounded.Android, Color(0xFFA8E6CF)),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (rowItems in catMeta.chunked(3)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowItems.forEach { (label, icon, accent) ->
                                    val stat = FileRepo.categoryCounts[label] ?: (0 to 0L)
                                    val tileInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                                    val tilePressed by tileInteraction.collectIsPressedAsState()
                                    val tileScale = pressScale(tileInteraction, 0.95f)
                                    val tileShape = rememberBadgeShape(
                                        polygon = categoryPolygons[catMeta.indexOfFirst { it.first == label }.coerceAtLeast(0) % categoryPolygons.size],
                                        pressed = tilePressed,
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .graphicsLayer {
                                                scaleX = tileScale
                                                scaleY = tileScale
                                            }
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(Surf)
                                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                                            .clickable(
                                                interactionSource = tileInteraction,
                                                indication = androidx.compose.foundation.LocalIndication.current,
                                            ) { onOpenCategory(label) }
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(if (FileRepo.m3eShapes) 44.dp else 40.dp)
                                                .clip(tileShape)
                                                .background(accent.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            FluxText(label, size = 14, weight = FontWeight.Bold)
                                            FluxText(
                                                if (stat.first == 0) "Empty" else "${stat.first} · ${FileRepo.formatSize(stat.second)}",
                                                size = 11,
                                                color = Muted,
                                                weight = FontWeight.Medium,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item(key = "recentHeader") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, start = 4.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    FluxText(
                        text = if (query.isBlank()) "Recent files" else "Results (${filteredFiles.size})",
                        size = 20,
                        weight = FontWeight.ExtraBold,
                    )
                    if (filteredFiles.isNotEmpty()) {
                        FluxText(category.label, size = 13, color = Muted)
                    }
                }
            }
            if (filteredFiles.isEmpty()) {
                item(key = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Surf)
                            .padding(vertical = 32.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.FolderOff, contentDescription = null, tint = Muted, modifier = Modifier.size(34.dp))
                        FluxText(
                            if (!hasPermission) "Grant storage access to see recent files"
                            else "No matching files found",
                            size = 14,
                            color = Muted,
                        )
                    }
                }
            } else {
                item(key = "recentGroup") {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        filteredFiles.forEachIndexed { index, item ->
                            GroupedFileRow(
                                item = item,
                                index = index,
                                totalCount = filteredFiles.size,
                                isStarred = FileRepo.isStarred(item.path),
                                onClick = { onFileClick(item) },
                                onToggleStar = { FileRepo.toggleStar(item.path) },
                                onMoreClick = { onFileMore(item) },
                            )
                        }
                    }
                }
            }
        }
    }
}

private val categoryPolygons = listOf(
    androidx.compose.material3.MaterialShapes.Flower,
    androidx.compose.material3.MaterialShapes.Cookie6Sided,
    androidx.compose.material3.MaterialShapes.SoftBurst,
    androidx.compose.material3.MaterialShapes.Pill,
    androidx.compose.material3.MaterialShapes.Cookie9Sided,
    androidx.compose.material3.MaterialShapes.Clover4Leaf,
)
