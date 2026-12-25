package com.flux.files.ui.screens

import com.flux.files.ui.components.headerCollapse
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flux.files.data.FileItem
import com.flux.files.data.FileRepo
import com.flux.files.ui.components.FluxFilesHeader
import com.flux.files.ui.components.FluxText
import com.flux.files.ui.components.GroupedFileRow
import com.flux.files.ui.theme.Muted
import com.flux.files.ui.theme.Surf
import java.io.File

@Composable
fun StarredScreen(
    listState: LazyListState,
    onOpenSettings: () -> Unit,
    onFileClick: (FileItem) -> Unit,
    onFileMore: (FileItem) -> Unit,
) {
    val starredItems = remember(FileRepo.starredPaths.toList(), FileRepo.dataVersion) {
        FileRepo.starredPaths.mapNotNull { path ->
            val f = File(path)
            if (f.exists()) FileRepo.toFileItem(f) else null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FluxFilesHeader(
            title = "starred",
            collapse = headerCollapse(listState),
            onIconClick = {
                FileRepo.themedHeaderIcon = !FileRepo.themedHeaderIcon
                FileRepo.savePrefs()
            },
            onProfileClick = onOpenSettings,
        )
        if (starredItems.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.StarOutline, contentDescription = null, tint = Muted, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(10.dp))
                FluxText("No starred files yet", size = 16, weight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                FluxText("Tap the star on any file or folder for quick access.", size = 13, color = Muted)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                itemsIndexed(starredItems, key = { _, it -> it.path }) { idx, item ->
                    GroupedFileRow(
                        item = item,
                        index = idx,
                        totalCount = starredItems.size,
                        isStarred = true,
                        onClick = { onFileClick(item) },
                        onToggleStar = { FileRepo.toggleStar(item.path) },
                        onMoreClick = { onFileMore(item) },
                    )
                }
            }
        }
    }
}
