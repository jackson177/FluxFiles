package com.flux.files.ui.screens

import com.flux.files.ui.components.FluxLoading
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.flux.files.ui.components.FluxSearchBar
import com.flux.files.ui.components.FluxText
import com.flux.files.ui.components.GroupedFileRow
import com.flux.files.ui.components.kindBadgeColor
import com.flux.files.ui.components.kindIcon
import com.flux.files.ui.components.rememberAsyncThumbnail
import com.flux.files.ui.theme.Bg
import com.flux.files.ui.theme.Ink
import com.flux.files.ui.theme.Muted
import com.flux.files.ui.theme.OnPri
import com.flux.files.ui.theme.Pri
import com.flux.files.ui.theme.Surf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CategoryFilesScreen(
    typeKey: String,
    onClose: () -> Unit,
    onOpenFilter: () -> Unit,
    onAskAiOrganize: (List<String>) -> Unit,
    onFileClick: (FileItem) -> Unit,
    onFileMore: (FileItem) -> Unit,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var allItems by remember { mutableStateOf<List<FileItem>>(emptyList()) }
    var dupGroups by remember { mutableStateOf<List<List<FileItem>>>(emptyList()) }

    val isDuplicates = typeKey == "Duplicates"
    val isMediaGridCapable = typeKey in setOf("Images", "Videos", "DCIM", "Screenshots")

    BackHandler(onBack = onClose)

    val index = FileRepo.index
    val order = FileRepo.sortOrder
    val ascending = FileRepo.sortAscending
    LaunchedEffect(typeKey, FileRepo.dataVersion, order, ascending, index) {
        loading = true
        if (isDuplicates) {
            dupGroups = withContext(Dispatchers.IO) { FileRepo.findDuplicates() }
        } else {
            allItems = withContext(Dispatchers.IO) { index.results(typeKey, order, ascending) }
        }
        loading = false
    }

    val filtered = remember(allItems, query) {
        if (query.isBlank()) allItems else allItems.filter { it.name.contains(query, ignoreCase = true) }
    }
    val totalBytes = remember(filtered) { filtered.sumOf { it.size } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(62.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Ink)
            }
            Column(modifier = Modifier.weight(1f)) {
                FluxText(typeKey, size = 22, weight = FontWeight.ExtraBold)
                FluxText(
                    if (isDuplicates) {
                        val extra = dupGroups.sumOf { g -> g.drop(1).sumOf { it.size } }
                        "${dupGroups.size} groups · ${FileRepo.formatSize(extra)} reclaimable"
                    } else {
                        "${filtered.size} files · ${FileRepo.formatSize(totalBytes)}"
                    },
                    size = 12,
                    color = Muted,
                )
            }
            if (!isDuplicates && filtered.isNotEmpty()) {
                IconButton(onClick = { onAskAiOrganize(filtered.map { it.name }) }) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "Ask AI to organize", tint = Pri)
                }
            }
            if (isMediaGridCapable || !isDuplicates) {
                IconButton(onClick = {
                    FileRepo.gridView = !FileRepo.gridView
                    FileRepo.savePrefs()
                }) {
                    Icon(
                        imageVector = if (FileRepo.gridView) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                        contentDescription = "Toggle layout",
                        tint = Ink,
                    )
                }
            }
        }

        if (!isDuplicates) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                FluxSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    onFilterClick = onOpenFilter,
                    placeholder = "Search $typeKey",
                )
            }
        }

        when {
            loading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    FluxLoading()
                    Spacer(Modifier.height(12.dp))
                    FluxText(
                        if (isDuplicates) "Scanning for duplicate files…" else "Scanning all $typeKey on device…",
                        size = 14,
                        color = Muted,
                    )
                }
            }
            isDuplicates -> {
                if (dupGroups.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.FolderOff, contentDescription = null, tint = Muted, modifier = Modifier.size(44.dp))
                            FluxText("No duplicate files found", color = Muted)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(dupGroups) { gIdx, group ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Surf)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FluxText(
                                    "Duplicate group ${gIdx + 1} · ${FileRepo.formatSize(group.first().size)} each",
                                    size = 13,
                                    color = Pri,
                                    weight = FontWeight.Bold,
                                )
                                group.forEachIndexed { idx, item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable { onFileClick(item) },
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            FluxText(item.name, size = 14, weight = FontWeight.Bold)
                                            FluxText(item.path, size = 11, color = Muted)
                                        }
                                        if (idx > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF4A2A2D))
                                                    .clickable {
                                                        scope.launch {
                                                            val ok = withContext(Dispatchers.IO) { FileRepo.moveToBin(item) }
                                                            if (ok) {
                                                                Toast.makeText(ctx, "Moved duplicate to Bin", Toast.LENGTH_SHORT).show()
                                                                dupGroups = withContext(Dispatchers.IO) { FileRepo.findDuplicates() }
                                                            }
                                                        }
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                            ) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete copy", tint = Color(0xFFFFB4AB), modifier = Modifier.size(16.dp))
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(Pri)
                                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                            ) {
                                                FluxText("Keep", size = 11, color = OnPri, weight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            filtered.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.FolderOff, contentDescription = null, tint = Muted, modifier = Modifier.size(44.dp))
                        FluxText("No matching files found", color = Muted)
                    }
                }
            }
            FileRepo.gridView && isMediaGridCapable -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(filtered, key = { it.path }) { item ->
                        val thumb = rememberAsyncThumbnail(if (item.kind == FileKind.IMAGE) item.path else null)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Surf)
                                .clickable { onFileClick(item) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (thumb != null) {
                                Image(
                                    bitmap = thumb.asImageBitmap(),
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    imageVector = kindIcon(item.kind),
                                    contentDescription = item.name,
                                    tint = kindBadgeColor(item.kind),
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    itemsIndexed(filtered, key = { _, it -> it.path }) { idx, item ->
                        GroupedFileRow(
                            item = item,
                            index = idx,
                            totalCount = filtered.size,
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
