package com.flux.files.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.compose.material3.toPath
import com.flux.files.data.FileKind
import com.flux.files.data.FileRepo
import com.flux.files.data.SortOrder
import com.flux.files.ui.theme.Ink
import com.flux.files.ui.theme.Muted
import com.flux.files.ui.theme.NavBg
import com.flux.files.ui.theme.OnPri
import com.flux.files.ui.theme.OnPriBox
import com.flux.files.ui.theme.Pri
import com.flux.files.ui.theme.PriBox
import com.flux.files.ui.theme.SurfHigh

// ---------------------------------------------------------------------------------------------
// Shapes
// ---------------------------------------------------------------------------------------------

/** Material 3 Expressive shape used for each file kind's badge. */
fun kindPolygon(kind: FileKind): RoundedPolygon = when (kind) {
    FileKind.FOLDER -> MaterialShapes.Cookie4Sided
    FileKind.IMAGE -> MaterialShapes.Flower
    FileKind.VIDEO -> MaterialShapes.Cookie6Sided
    FileKind.AUDIO -> MaterialShapes.SoftBurst
    FileKind.PDF -> MaterialShapes.Gem
    FileKind.DOC -> MaterialShapes.Pill
    FileKind.ARCHIVE -> MaterialShapes.Cookie9Sided
    FileKind.APK -> MaterialShapes.Clover4Leaf
    FileKind.CODE -> MaterialShapes.Diamond
    FileKind.OTHER -> MaterialShapes.Sunny
}

/** Shape that draws a [Morph] between two polygons at [progress] (0 = start, 1 = end). */
class MorphShape(private val morph: Morph, private val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path: Path = morph.toPath(progress = progress)
        val m = Matrix()
        m.scale(size.width, size.height)
        path.transform(m)
        return Outline.Generic(path)
    }
}

/**
 * Returns the badge shape for a polygon. With Expressive shapes on, it morphs toward a circle
 * while pressed. With the option off, it falls back to a rounded square.
 */
@Composable
fun rememberBadgeShape(
    polygon: RoundedPolygon,
    pressed: Boolean,
    fallback: Shape = RoundedCornerShape(14.dp),
): Shape {
    if (!FileRepo.m3eShapes) return fallback
    val morph = remember(polygon) { Morph(polygon, MaterialShapes.Circle) }
    val progress by animateFloatAsState(
        targetValue = if (pressed && FileRepo.m3ePress) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "badgeMorph",
    )
    return remember(morph, progress) { MorphShape(morph, progress) }
}

// ---------------------------------------------------------------------------------------------
// Press feedback
// ---------------------------------------------------------------------------------------------

/** Spring press scale used across cards and rows. Returns 1f when press animations are off. */
@Composable
fun pressScale(interaction: MutableInteractionSource, pressedScale: Float = 0.975f): Float {
    val pressed by interaction.collectIsPressedAsState()
    val s by animateFloatAsState(
        targetValue = if (pressed && FileRepo.m3ePress) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "pressScale",
    )
    return s
}

@Composable
fun rememberFluxHaptics(): (HapticFeedbackType) -> Unit {
    val h = LocalHapticFeedback.current
    return { type -> if (FileRepo.m3ePress) h.performHapticFeedback(type) }
}

// ---------------------------------------------------------------------------------------------
// Progress
// ---------------------------------------------------------------------------------------------

/** Indeterminate loading: Expressive morphing indicator, or a classic spinner when off. */
@Composable
fun FluxLoading(modifier: Modifier = Modifier, size: Dp = 48.dp, color: Color = Pri) {
    if (FileRepo.m3eWavy) {
        LoadingIndicator(modifier = modifier.size(size), color = color)
    } else {
        CircularProgressIndicator(color = color, strokeWidth = 3.dp, modifier = modifier.size(size * 0.66f))
    }
}

/** Determinate storage bar: official wavy indicator, or a flat bar when off. */
@Composable
fun FluxStorageBar(progress: Float, animating: Boolean, color: Color, trackColor: Color) {
    if (FileRepo.m3eWavy) {
        LinearWavyProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(14.dp),
            color = color,
            trackColor = trackColor,
            amplitude = { 1f },
            waveSpeed = if (animating) 24.dp else 0.dp,
        )
    } else {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = color,
            trackColor = trackColor,
        )
    }
}

/** Floating card shown while a long file operation runs. */
@Composable
fun BusyBanner(label: String?, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = label != null,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(PriBox)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (FileRepo.m3eWavy) {
                CircularWavyProgressIndicator(modifier = Modifier.size(28.dp), color = OnPriBox, trackColor = OnPriBox.copy(alpha = 0.2f))
            } else {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = OnPriBox, strokeWidth = 3.dp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FluxText(label ?: "", size = 14, color = OnPriBox, weight = FontWeight.Bold)
                if (FileRepo.m3eWavy) {
                    LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth(), color = OnPriBox, trackColor = OnPriBox.copy(alpha = 0.2f))
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = OnPriBox, trackColor = OnPriBox.copy(alpha = 0.2f))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Large collapsing header
// ---------------------------------------------------------------------------------------------

/** 0 = fully expanded large header, 1 = collapsed. Always 1 when large headers are off. */
fun headerCollapse(state: LazyListState?): Float {
    if (!FileRepo.m3eLargeHeaders) return 1f
    if (state == null) return 0f
    if (state.firstVisibleItemIndex > 0) return 1f
    return (state.firstVisibleItemScrollOffset / 220f).coerceIn(0f, 1f)
}

// ---------------------------------------------------------------------------------------------
// Connected button group
// ---------------------------------------------------------------------------------------------

/**
 * Single-select row of connected toggle buttons (MD3E button group).
 * Falls back to the original [ConnectedSegments] when button groups are turned off.
 */
@Composable
fun FluxButtonGroup(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    icons: List<ImageVector>? = null,
) {
    if (!FileRepo.m3eButtonGroups) {
        Box(modifier) { ConnectedSegments(labels = labels, selectedIndex = selectedIndex, onSelect = onSelect) }
        return
    }
    val haptic = rememberFluxHaptics()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        labels.forEachIndexed { i, label ->
            val checked = i == selectedIndex
            val weight by animateFloatAsState(
                targetValue = if (checked) 1.25f else 1f,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "groupWeight",
            )
            ToggleButton(
                checked = checked,
                onCheckedChange = {
                    haptic(HapticFeedbackType.SegmentTick)
                    onSelect(i)
                },
                modifier = Modifier
                    .weight(weight)
                    .height(48.dp)
                    .semantics { role = Role.RadioButton },
                shapes = when (i) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    labels.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.colors(
                    containerColor = SurfHigh,
                    contentColor = Ink,
                    checkedContainerColor = Pri,
                    checkedContentColor = OnPri,
                ),
            ) {
                val icon = icons?.getOrNull(i)
                if (icon != null) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                    if (label.isNotEmpty()) Box(Modifier.size(6.dp))
                }
                if (label.isNotEmpty()) {
                    Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/** Split button: leading half flips ascending/descending, trailing half opens the sort menu. */
@Composable
fun SortSplitButton(onChanged: () -> Unit, modifier: Modifier = Modifier) {
    var menuOpen by remember { mutableStateOf(false) }
    val haptic = rememberFluxHaptics()
    Box(modifier) {
        SplitButtonLayout(
            leadingButton = {
                SplitButtonDefaults.TonalLeadingButton(
                    onClick = {
                        haptic(HapticFeedbackType.ToggleOn)
                        FileRepo.sortAscending = !FileRepo.sortAscending
                        FileRepo.savePrefs()
                        onChanged()
                    },
                ) {
                    val rot by animateFloatAsState(
                        if (FileRepo.sortAscending) 180f else 0f,
                        MaterialTheme.motionScheme.defaultSpatialSpec(),
                        label = "sortArrow",
                    )
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (FileRepo.sortAscending) "Ascending" else "Descending",
                        modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = rot },
                    )
                    Box(Modifier.size(4.dp))
                    Text(FileRepo.sortOrder.label, maxLines = 1, style = MaterialTheme.typography.labelLarge)
                }
            },
            trailingButton = {
                SplitButtonDefaults.TonalTrailingButton(
                    checked = menuOpen,
                    onCheckedChange = { menuOpen = it },
                ) {
                    val rot by animateFloatAsState(
                        if (menuOpen) 180f else 0f,
                        MaterialTheme.motionScheme.defaultSpatialSpec(),
                        label = "menuArrow",
                    )
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Sort options",
                        modifier = Modifier.size(SplitButtonDefaults.TrailingIconSize).graphicsLayer { rotationZ = rot },
                    )
                }
            },
        )
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            SortOrder.entries.forEach { order ->
                DropdownMenuItem(
                    text = { Text(order.label) },
                    leadingIcon = {
                        if (FileRepo.sortOrder == order) Icon(Icons.Rounded.Check, contentDescription = null)
                    },
                    onClick = {
                        FileRepo.sortOrder = order
                        FileRepo.savePrefs()
                        menuOpen = false
                        onChanged()
                    },
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Navigation
// ---------------------------------------------------------------------------------------------

private val navTabs = listOf(
    Triple("Home", Icons.Outlined.Home, Icons.Rounded.Home),
    Triple("Browse", Icons.Outlined.Folder, Icons.Rounded.Folder),
    Triple("Starred", Icons.Outlined.StarOutline, Icons.Rounded.Star),
    Triple("Bin", Icons.Outlined.Delete, Icons.Rounded.Delete),
)

/** Bottom bar: official Expressive short navigation bar, or the original Flux bar when off. */
@Composable
fun FluxBottomBar(selectedTab: Int, onSelect: (Int) -> Unit) {
    if (!FileRepo.m3eNavBar) {
        FluxNavBar(selectedTab = selectedTab, onSelect = onSelect)
        return
    }
    val haptic = rememberFluxHaptics()
    ShortNavigationBar(containerColor = NavBg) {
        navTabs.forEachIndexed { i, (label, outline, filled) ->
            ShortNavigationBarItem(
                selected = i == selectedTab,
                onClick = {
                    haptic(HapticFeedbackType.SegmentTick)
                    onSelect(i)
                },
                icon = { Icon(if (i == selectedTab) filled else outline, contentDescription = null) },
                label = { Text(label) },
            )
        }
    }
}

/** Side rail for wide screens. */
@Composable
fun FluxNavRail(selectedTab: Int, onSelect: (Int) -> Unit, header: @Composable (() -> Unit)? = null) {
    val haptic = rememberFluxHaptics()
    WideNavigationRail(header = header) {
        navTabs.forEachIndexed { i, (label, outline, filled) ->
            WideNavigationRailItem(
                selected = i == selectedTab,
                onClick = {
                    haptic(HapticFeedbackType.SegmentTick)
                    onSelect(i)
                },
                icon = { Icon(if (i == selectedTab) filled else outline, contentDescription = null) },
                label = { Text(label) },
                railExpanded = false,
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// FAB menu
// ---------------------------------------------------------------------------------------------

/** Morphing FAB menu (MD3E). Falls back to the original [ExpandableFab] when off. */
@Composable
fun FluxFabMenu(
    visible: Boolean,
    expanded: Boolean,
    menuOpen: Boolean,
    onToggleMenu: () -> Unit,
    onNewFolder: () -> Unit,
    onNewFile: () -> Unit,
    onImportFile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!FileRepo.m3eFabMenu) {
        if (visible) {
            ExpandableFab(
                expanded = expanded,
                menuOpen = menuOpen,
                onToggleMenu = onToggleMenu,
                onNewFolder = onNewFolder,
                onNewFile = onNewFile,
                onImportFile = onImportFile,
                modifier = modifier,
            )
        }
        return
    }
    val haptic = rememberFluxHaptics()
    FloatingActionButtonMenu(
        expanded = menuOpen,
        modifier = modifier,
        button = {
            ToggleFloatingActionButton(
                checked = menuOpen,
                onCheckedChange = {
                    haptic(HapticFeedbackType.ToggleOn)
                    onToggleMenu()
                },
                modifier = Modifier.animateFloatingActionButton(
                    visible = visible || menuOpen,
                    alignment = Alignment.BottomEnd,
                ),
            ) {
                val icon = if (checkedProgress > 0.5f) Icons.Rounded.Close else Icons.Rounded.Add
                Icon(
                    icon,
                    contentDescription = if (menuOpen) "Close menu" else "New",
                    modifier = Modifier.animateIcon({ checkedProgress }),
                )
            }
        },
    ) {
        val items = listOf(
            Triple("Import file", Icons.Rounded.UploadFile, onImportFile),
            Triple("New text file", Icons.Rounded.NoteAdd, onNewFile),
            Triple("New folder", Icons.Rounded.CreateNewFolder, onNewFolder),
        )
        items.forEach { (label, icon, action) ->
            FloatingActionButtonMenuItem(
                onClick = {
                    onToggleMenu()
                    action()
                },
                icon = { Icon(icon, contentDescription = null) },
                text = { Text(label) },
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Selection floating toolbar
// ---------------------------------------------------------------------------------------------

@Composable
fun SelectionToolbar(
    count: Int,
    onClose: () -> Unit,
    onSelectAll: () -> Unit,
    onCopy: () -> Unit,
    onMove: () -> Unit,
    onShare: () -> Unit,
    onZip: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Pri)
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            FluxText("$count selected", size = 13, color = OnPri, weight = FontWeight.Bold)
        }
        Box(Modifier.size(8.dp))
        HorizontalFloatingToolbar(
            expanded = true,
            colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
            leadingContent = {
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "Clear selection") }
            },
            trailingContent = {
                IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, contentDescription = "Move to Bin") }
            },
        ) {
            IconButton(onClick = onSelectAll) { Icon(Icons.Rounded.SelectAll, contentDescription = "Select all") }
            IconButton(onClick = onCopy) { Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy") }
            IconButton(onClick = onMove) { Icon(Icons.Rounded.DriveFileMove, contentDescription = "Move") }
            IconButton(onClick = onShare) { Icon(Icons.Rounded.Share, contentDescription = "Share") }
            IconButton(onClick = onZip) { Icon(Icons.Rounded.Archive, contentDescription = "Compress to ZIP") }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Buttons
// ---------------------------------------------------------------------------------------------

/** Primary pill button. With press animations on, it morphs its corners when pressed (MD3E). */
@Composable
fun FluxPrimaryButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val haptic = rememberFluxHaptics()
    if (FileRepo.m3ePress) {
        androidx.compose.material3.Button(
            onClick = {
                haptic(HapticFeedbackType.Confirm)
                onClick()
            },
            shapes = androidx.compose.material3.ButtonDefaults.shapes(),
            enabled = enabled,
            modifier = modifier,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Pri, contentColor = OnPri),
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    } else {
        Box(
            modifier = modifier
                .clip(CircleShape)
                .background(Pri)
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            FluxText(label, size = 14, color = OnPri, weight = FontWeight.Bold)
        }
    }
}

/** Fades and springs content in/out using the active motion scheme. */
@Composable
fun PopInVisibility(visible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
            androidx.compose.animation.scaleIn(MaterialTheme.motionScheme.fastSpatialSpec(), initialScale = 0.85f),
        exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
            androidx.compose.animation.scaleOut(MaterialTheme.motionScheme.fastSpatialSpec(), targetScale = 0.85f),
    ) { content() }
}

/**
 * MD3E icon container: a solid tonal MaterialShape with a dark glyph on top.
 * On press the shape springs a quarter-turn and morphs toward a circle, while the icon stays upright.
 * With Expressive shapes off it becomes a plain rounded square.
 */
@Composable
fun ExpressiveIconBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    polygon: androidx.graphics.shapes.RoundedPolygon,
    container: androidx.compose.ui.graphics.Color,
    pressed: Boolean,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 48.dp,
    iconSize: androidx.compose.ui.unit.Dp = 24.dp,
    elevation: androidx.compose.ui.unit.Dp = 0.dp,
) {
    val shapesOn = FileRepo.m3eShapes
    val shape = rememberBadgeShape(polygon, pressed, RoundedCornerShape(size * 0.32f))
    val rotation by animateFloatAsState(
        targetValue = if (shapesOn && pressed && FileRepo.m3ePress) 90f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "badgeSpin",
    )
    val glyph = androidx.compose.ui.graphics.lerp(container, androidx.compose.ui.graphics.Color.Black, 0.78f)
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer {
                    rotationZ = rotation
                    if (elevation > 0.dp) {
                        shadowElevation = elevation.toPx()
                        this.shape = shape
                        clip = true
                    }
                }
                .clip(shape)
                .background(container),
        )
        Icon(icon, contentDescription = null, tint = glyph, modifier = Modifier.size(iconSize))
    }
}
