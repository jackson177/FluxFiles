package com.flux.files.ui.screens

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
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flux.files.data.FileRepo
import com.flux.files.ui.components.FluxFilesHeader
import com.flux.files.ui.components.FluxText
import com.flux.files.ui.components.formatShortDate
import com.flux.files.ui.components.kindBadgeColor
import com.flux.files.ui.components.kindIcon
import com.flux.files.ui.theme.Ink
import com.flux.files.ui.theme.Muted
import com.flux.files.ui.theme.OnPri
import com.flux.files.ui.theme.Pri
import com.flux.files.ui.theme.Surf

@Composable
fun BinScreen(
    listState: LazyListState,
    onOpenSettings: () -> Unit,
    onChanged: () -> Unit,
) {
    val ctx = LocalContext.current
    val items = FileRepo.binItems.toList()
    var confirmEmpty by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        FluxFilesHeader(
            title = "bin",
            onIconClick = {
                FileRepo.themedHeaderIcon = !FileRepo.themedHeaderIcon
                FileRepo.savePrefs()
            },
            onProfileClick = onOpenSettings,
            trailingAction = {
                if (items.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF4A2A2D))
                            .clickable { confirmEmpty = true }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                    ) {
                        FluxText("Empty", size = 13, color = Color(0xFFFFB4AB), weight = FontWeight.Bold)
                    }
                }
            },
        )
        if (items.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = Muted, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(10.dp))
                FluxText("Bin is empty", size = 16, weight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                FluxText("Deleted files land here so you can restore them anytime.", size = 13, color = Muted)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                itemsIndexed(items, key = { _, it -> it.id }) { idx, b ->
                    val topR = if (idx == 0) 24.dp else 8.dp
                    val botR = if (idx == items.lastIndex) 24.dp else 8.dp
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(70.dp)
                            .clip(RoundedCornerShape(topStart = topR, topEnd = topR, bottomStart = botR, bottomEnd = botR))
                            .background(Surf)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(kindBadgeColor(b.kind)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(kindIcon(b.kind), contentDescription = null, tint = Color(0xFF1A1D21), modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            FluxText(b.name, size = 15, color = Ink, weight = FontWeight.Bold)
                            FluxText(
                                "${if (b.isDirectory) "Folder" else FileRepo.formatSize(b.size)} · Deleted ${formatShortDate(b.deletedAt)}",
                                size = 12,
                                color = Muted,
                            )
                        }
                        IconButton(onClick = {
                            if (FileRepo.restoreFromBin(b)) {
                                Toast.makeText(ctx, "Restored ${b.name}", Toast.LENGTH_SHORT).show()
                                onChanged()
                            } else {
                                Toast.makeText(ctx, "Couldn't restore file", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Icon(Icons.Rounded.RestoreFromTrash, contentDescription = "Restore", tint = Pri)
                        }
                        IconButton(onClick = {
                            FileRepo.deletePermanently(b)
                            Toast.makeText(ctx, "Deleted permanently", Toast.LENGTH_SHORT).show()
                            onChanged()
                        }) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = "Delete forever", tint = Color(0xFFFF8A80))
                        }
                    }
                }
            }
        }
    }

    if (confirmEmpty) {
        AlertDialog(
            onDismissRequest = { confirmEmpty = false },
            containerColor = Surf,
            title = { FluxText("Empty bin?", size = 20, weight = FontWeight.ExtraBold) },
            text = { FluxText("All ${items.size} item(s) will be permanently deleted.", size = 14, color = Muted, maxLines = 3) },
            confirmButton = {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Pri)
                        .clickable {
                            FileRepo.emptyBin()
                            confirmEmpty = false
                            onChanged()
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    FluxText("Empty bin", size = 14, color = OnPri, weight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmEmpty = false }) { FluxText("Cancel", size = 14, color = Muted) }
            },
        )
    }
}
