package com.flux.files.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import com.flux.files.data.RootOps
import android.widget.Toast
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flux.files.data.FileItem
import com.flux.files.data.FileRepo
import com.flux.files.data.SortOrder
import com.flux.files.ui.theme.Figtree
import com.flux.files.ui.theme.Ink
import com.flux.files.ui.theme.Muted
import com.flux.files.ui.theme.OnPri
import com.flux.files.ui.theme.Pri
import com.flux.files.ui.theme.Surf
import com.flux.files.ui.theme.SurfHigh
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileActionsSheet(
    item: FileItem,
    isStarred: Boolean,
    isRootMode: Boolean = false,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onOpenExternal: () -> Unit = onOpen,
    onShare: () -> Unit,
    onStar: () -> Unit,
    onRename: () -> Unit,
    onCopy: () -> Unit,
    onMove: () -> Unit,
    onCompress: () -> Unit = {},
    onExtract: () -> Unit = {},
    onAskAi: (() -> Unit)? = null,
    onChmod: () -> Unit = {},
    onCopyPath: () -> Unit,
    onInfo: () -> Unit,
    onTrash: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Surf,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FluxText(item.name, size = 20, weight = FontWeight.ExtraBold, maxLines = 2)
            FluxText(
                buildString {
                    if (isRootMode) append("Root · ")
                    if (item.isDirectory) {
                        append(if (item.childCount >= 0) "${item.childCount} items · Folder" else "Folder")
                    } else {
                        append("${FileRepo.formatSize(item.size)} · ${item.extension.uppercase(Locale.ROOT).ifEmpty { "File" }}")
                    }
                },
                size = 13,
                color = Muted,
            )
            Spacer(Modifier.height(10.dp))
            SheetRow(if (item.isDirectory) Icons.Rounded.FolderOpen else Icons.Rounded.OpenInNew, if (item.isDirectory) "Open folder" else "Open") { onDismiss(); onOpen() }
            if (!item.isDirectory && !isRootMode) SheetRow(Icons.Rounded.Share, "Share") { onDismiss(); onShare() }
            if (!isRootMode && item.extension == "zip") SheetRow(Icons.Rounded.Unarchive, "Extract archive") { onDismiss(); onExtract() }
            if (!isRootMode) SheetRow(Icons.Rounded.Archive, "Compress to ZIP") { onDismiss(); onCompress() }
            if (onAskAi != null) SheetRow(Icons.Rounded.AutoAwesome, "Summarize with Flux AI", Pri) { onDismiss(); onAskAi() }
            SheetRow(if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarOutline, if (isStarred) "Remove from Starred" else "Add to Starred") { onDismiss(); onStar() }
            SheetRow(Icons.Rounded.DriveFileRenameOutline, "Rename") { onDismiss(); onRename() }
            SheetRow(Icons.Rounded.ContentCopy, "Copy") { onDismiss(); onCopy() }
            SheetRow(Icons.Rounded.ContentCut, "Move") { onDismiss(); onMove() }
            if (isRootMode) SheetRow(Icons.Rounded.Lock, "Permissions (chmod)") { onDismiss(); onChmod() }
            SheetRow(Icons.Rounded.Link, "Copy path") { onDismiss(); onCopyPath() }
            SheetRow(Icons.Rounded.Info, "Details") { onDismiss(); onInfo() }
            SheetRow(Icons.Rounded.Delete, if (isRootMode) "Delete (root)" else "Move to Bin", Color(0xFFFF8A80)) { onDismiss(); onTrash() }
        }
    }
}

@Composable
private fun SheetRow(icon: ImageVector, label: String, color: Color = Ink, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        FluxText(label, size = 15, color = color, weight = FontWeight.SemiBold)
    }
}

@Composable
fun TextInputDialog(
    title: String,
    initialValue: String = "",
    placeholder: String = "",
    confirmLabel: String = "Create",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var value by remember { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surf,
        title = { FluxText(title, size = 20, weight = FontWeight.ExtraBold) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                placeholder = { Text(placeholder, fontFamily = Figtree) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            FluxPrimaryButton(label = confirmLabel, onClick = { onConfirm(value) })
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { FluxText("Cancel", size = 14, color = Muted) }
        },
    )
}

@Composable
fun FileInfoDialog(item: FileItem, onDismiss: () -> Unit) {
    val dateStr = remember(item.lastModified) {
        SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault()).format(Date(item.lastModified))
    }
    var hash by remember(item.path) { mutableStateOf<String?>(null) }
    LaunchedEffect(item.path) {
        if (!item.isDirectory) {
            hash = withContext(Dispatchers.IO) { FileRepo.sha256Quick(item.file)?.take(24) }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surf,
        title = { FluxText("File details", size = 20, weight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoLine("Name", item.name)
                InfoLine("Type", if (item.isDirectory) "Folder" else item.extension.uppercase(Locale.ROOT).ifEmpty { "File" })
                InfoLine("Size", if (item.isDirectory) (if (item.childCount >= 0) "${item.childCount} items" else "Folder") else "${FileRepo.formatSize(item.size)} (${item.size} bytes)")
                InfoLine("Modified", dateStr)
                if (hash != null) InfoLine("SHA-256 (prefix)", "$hash…")
                InfoLine("Location", item.path)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { FluxText("Close", size = 14, color = Pri, weight = FontWeight.Bold) }
        },
    )
}

@Composable
private fun InfoLine(label: String, value: String) {
    Column {
        FluxText(label, size = 12, color = Muted, weight = FontWeight.Medium)
        FluxText(value, size = 14, color = Ink, weight = FontWeight.SemiBold, maxLines = 4)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSortSheet(
    onDismiss: () -> Unit,
    onChanged: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Surf,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FluxText("Sort & filters", size = 20, weight = FontWeight.ExtraBold)
            if (FileRepo.m3eButtonGroups) {
                FluxButtonGroup(
                    labels = SortOrder.entries.map { it.name.lowercase().replaceFirstChar { c -> c.uppercase() } },
                    selectedIndex = FileRepo.sortOrder.ordinal,
                    onSelect = {
                        FileRepo.sortOrder = SortOrder.entries[it]
                        FileRepo.savePrefs()
                        onChanged()
                    },
                )
            } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SortOrder.entries.forEach { order ->
                    val active = FileRepo.sortOrder == order
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(CircleShape)
                            .background(if (active) Pri else SurfHigh)
                            .clickable {
                                FileRepo.sortOrder = order
                                FileRepo.savePrefs()
                                onChanged()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        FluxText(
                            order.name.lowercase().replaceFirstChar { it.uppercase() },
                            size = 13,
                            color = if (active) OnPri else Ink,
                            weight = FontWeight.Bold,
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FluxText("Ascending order", size = 15)
                Md3eSwitch(checked = FileRepo.sortAscending) {
                    FileRepo.sortAscending = it
                    FileRepo.savePrefs()
                    onChanged()
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FluxText("Show hidden files", size = 15)
                Md3eSwitch(checked = FileRepo.showHidden) {
                    FileRepo.showHidden = it
                    FileRepo.savePrefs()
                    onChanged()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onDismiss: () -> Unit,
) {
    val themes = listOf("System", "Dark", "Light", "AMOLED")
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var initials by remember { mutableStateOf(FileRepo.profileInitials) }
    var aiKey by remember { mutableStateOf(FileRepo.aiApiKey) }
    var aiModel by remember { mutableStateOf(FileRepo.aiModel) }
    var rootChecking by remember { mutableStateOf(false) }
    var profileBmp by remember(FileRepo.profilePhotoVersion) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(FileRepo.profilePhotoVersion) {
        profileBmp = withContext(Dispatchers.IO) { FileRepo.loadProfileBitmap() }
    }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            FileRepo.saveProfilePhoto(ctx, uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Surf,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FluxText("Flux Files settings", size = 22, weight = FontWeight.ExtraBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(SurfHigh)
                        .border(2.dp, Pri, CircleShape)
                        .clickable { photoPicker.launch("image/*") },
                    contentAlignment = Alignment.Center,
                ) {
                    val bmp = profileBmp
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        FluxText(FileRepo.profileInitials, size = 20, weight = FontWeight.ExtraBold)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FluxText("Profile picture", size = 15, weight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Pri)
                                .clickable { photoPicker.launch("image/*") }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            FluxText("Choose photo", size = 12, color = OnPri, weight = FontWeight.Bold)
                        }
                        if (profileBmp != null) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(SurfHigh)
                                    .clickable { FileRepo.removeProfilePhoto() }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                FluxText("Remove", size = 12, color = Ink, weight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            FluxText("Theme", size = 14, color = Muted)
            if (FileRepo.m3eButtonGroups) {
                FluxButtonGroup(
                    labels = themes,
                    selectedIndex = FileRepo.theme,
                    onSelect = {
                        FileRepo.theme = it
                        FileRepo.savePrefs()
                    },
                )
            } else Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                themes.forEachIndexed { idx, name ->
                    val active = FileRepo.theme == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(CircleShape)
                            .background(if (active) Pri else SurfHigh)
                            .clickable {
                                FileRepo.theme = idx
                                FileRepo.savePrefs()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        FluxText(name, size = 12, color = if (active) OnPri else Ink, weight = FontWeight.Bold)
                    }
                }
            }
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        FluxText("Wallpaper colors", size = 15)
                        FluxText("Use Material You dynamic palette", size = 12, color = Muted)
                    }
                    Md3eSwitch(checked = FileRepo.dynamic) {
                        FileRepo.dynamic = it
                        FileRepo.savePrefs()
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    FluxText("Themed top icon", size = 15)
                    FluxText("Tint the header folder icon to match your theme", size = 12, color = Muted)
                }
                Md3eSwitch(checked = FileRepo.themedHeaderIcon) {
                    FileRepo.themedHeaderIcon = it
                    FileRepo.savePrefs()
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    FluxText("Show hidden files", size = 15)
                    FluxText("Display dotfiles and system folders", size = 12, color = Muted)
                }
                Md3eSwitch(checked = FileRepo.showHidden) {
                    FileRepo.showHidden = it
                    FileRepo.savePrefs()
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = Pri, modifier = Modifier.size(16.dp))
                        FluxText("Root file manager", size = 15)
                    }
                    FluxText(
                        when {
                            rootChecking -> "Checking superuser access…"
                            FileRepo.rootEnabled && FileRepo.rootGranted -> "Root granted · browse & edit /"
                            else -> "Requires a rooted device (su)"
                        },
                        size = 12,
                        color = Muted,
                    )
                }
                Md3eSwitch(checked = FileRepo.rootEnabled) { enable ->
                    if (!enable) {
                        FileRepo.rootEnabled = false
                        FileRepo.savePrefs()
                    } else {
                        scope.launch {
                            rootChecking = true
                            val ok = withContext(Dispatchers.IO) { RootOps.checkRoot() }
                            rootChecking = false
                            FileRepo.rootGranted = ok
                            FileRepo.rootEnabled = ok
                            FileRepo.savePrefs()
                            Toast.makeText(
                                ctx,
                                if (ok) "Root access granted" else "Root access denied or device not rooted",
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    }
                }
            }
            ExpressiveSettingsSection()
            OutlinedTextField(
                value = initials,
                onValueChange = {
                    val v = it.take(2).uppercase(Locale.ROOT)
                    initials = v
                    FileRepo.profileInitials = v.ifBlank { "F" }
                    FileRepo.savePrefs()
                },
                label = { Text("Profile initials", fontFamily = Figtree) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            FluxText("Flux AI (Gemini)", size = 14, color = Pri, weight = FontWeight.Bold)
            OutlinedTextField(
                value = aiKey,
                onValueChange = {
                    aiKey = it
                    FileRepo.aiApiKey = it.trim()
                    FileRepo.savePrefs()
                },
                label = { Text("Gemini API key (stored locally)", fontFamily = Figtree) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = aiModel,
                onValueChange = {
                    aiModel = it
                    FileRepo.aiModel = it.trim().ifEmpty { com.flux.files.data.AiHelper.DEFAULT_MODEL }
                    FileRepo.savePrefs()
                },
                label = { Text("Model", fontFamily = Figtree) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (!hasPermission) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(Pri)
                        .clickable { onDismiss(); onRequestPermission() },
                    contentAlignment = Alignment.Center,
                ) {
                    FluxText("Grant All Files Access", size = 14, color = OnPri, weight = FontWeight.Bold)
                }
            }
            FluxText("Flux Files ${com.flux.files.BuildConfigInfo.versionName(ctx)} · Material 3 Expressive", size = 12, color = Muted)
        }
    }
}

private data class ExpressiveOption(
    val title: String,
    val description: String,
    val get: () -> Boolean,
    val set: (Boolean) -> Unit,
)

/** Settings block where every Material 3 Expressive feature can be switched on or off. */
@Composable
private fun ExpressiveSettingsSection() {
    val options = listOf(
        ExpressiveOption("Expressive motion", "Springy, physics-based animations", { FileRepo.m3eMotion }, { FileRepo.m3eMotion = it }),
        ExpressiveOption("Emphasized type", "Bolder headings and labels", { FileRepo.m3eType }, { FileRepo.m3eType = it }),
        ExpressiveOption("Expressive navigation bar", "Slide the indicator as you swipe between tabs", { FileRepo.m3eNavBar }, { FileRepo.m3eNavBar = it }),
        ExpressiveOption("Side rail on wide screens", "Tablets, foldables and landscape", { FileRepo.m3eNavRail }, { FileRepo.m3eNavRail = it }),
        ExpressiveOption("FAB menu", "Morphing + button with a menu", { FileRepo.m3eFabMenu }, { FileRepo.m3eFabMenu = it }),
        ExpressiveOption("Multi-select toolbar", "Long-press files in Browse to select", { FileRepo.m3eSelection }, { FileRepo.m3eSelection = it }),
        ExpressiveOption("Button groups", "Connected buttons and sort split button", { FileRepo.m3eButtonGroups }, { FileRepo.m3eButtonGroups = it }),
        ExpressiveOption("Expressive shapes", "Cookie, clover and flower badges that morph", { FileRepo.m3eShapes }, { FileRepo.m3eShapes = it }),
        ExpressiveOption("Wavy progress", "Wavy bars and morphing loading indicator", { FileRepo.m3eWavy }, { FileRepo.m3eWavy = it }),
        ExpressiveOption("Large headers", "Big titles that shrink as you scroll", { FileRepo.m3eLargeHeaders }, { FileRepo.m3eLargeHeaders = it }),
        ExpressiveOption("Press animations & haptics", "Squish, shape morph and vibration on tap", { FileRepo.m3ePress }, { FileRepo.m3ePress = it }),
    )
    val allOn = options.all { it.get() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SurfHigh)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FluxText("Material 3 Expressive", size = 16, color = Pri, weight = FontWeight.ExtraBold)
                FluxText("${options.count { it.get() }} of ${options.size} features on", size = 12, color = Muted)
            }
            Md3eSwitch(checked = allOn) { FileRepo.setAllExpressive(it) }
        }
        options.forEach { opt ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    FluxText(opt.title, size = 15)
                    FluxText(opt.description, size = 12, color = Muted, maxLines = 2)
                }
                Md3eSwitch(checked = opt.get()) {
                    opt.set(it)
                    FileRepo.savePrefs()
                }
            }
        }
    }
}
