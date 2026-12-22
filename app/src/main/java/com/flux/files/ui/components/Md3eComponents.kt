package com.flux.files.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flux.files.R
import com.flux.files.data.CollectionCard
import com.flux.files.data.FileItem
import com.flux.files.data.FileKind
import com.flux.files.data.FileRepo
import com.flux.files.data.StorageStats
import com.flux.files.ui.theme.Figtree
import com.flux.files.ui.theme.Ink
import com.flux.files.ui.theme.Muted
import com.flux.files.ui.theme.NavBg
import com.flux.files.ui.theme.OnPri
import com.flux.files.ui.theme.OnPriBox
import com.flux.files.ui.theme.OnSecBox
import com.flux.files.ui.theme.Outline
import com.flux.files.ui.theme.Pri
import com.flux.files.ui.theme.PriBox
import com.flux.files.ui.theme.SecBox
import com.flux.files.ui.theme.Surf
import com.flux.files.ui.theme.SurfHigh
import com.flux.files.ui.theme.SurfHighest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun FluxText(
    text: String,
    size: Int = 15,
    color: Color = Ink,
    weight: FontWeight = FontWeight.SemiBold,
    maxLines: Int = 1,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = color,
        fontFamily = Figtree,
        fontSize = size.sp,
        fontWeight = weight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun FluxFilesHeader(
    title: String = "flux files",
    onIconClick: () -> Unit,
    onProfileClick: () -> Unit,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onIconClick),
            contentAlignment = Alignment.Center,
        ) {
            if (FileRepo.themedHeaderIcon) {
                Icon(
                    painter = painterResource(R.drawable.ic_header_themed),
                    contentDescription = "Flux Files icon",
                    tint = Pri,
                    modifier = Modifier.size(30.dp),
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.ic_header_unthemed),
                    contentDescription = "Flux Files icon",
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        FluxText(
            text = title,
            size = 28,
            weight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f),
        )
        if (trailingAction != null) {
            trailingAction()
        }
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(SecBox)
                .border(2.dp, Pri, CircleShape)
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center,
        ) {
            FluxText(
                text = FileRepo.profileInitials,
                size = 16,
                color = OnSecBox,
                weight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
fun FluxSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onSearchAction: () -> Unit = {},
    placeholder: String = "Search files",
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(Surf)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Left pill search button matching outer curve (24dp) and softer inner curve (12dp)
        Box(
            modifier = Modifier
                .width(60.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 12.dp, bottomEnd = 12.dp))
                .background(Pri)
                .clickable(onClick = onSearchAction),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Search, contentDescription = "Search", tint = OnPri, modifier = Modifier.size(24.dp))
        }
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (query.isEmpty()) {
                FluxText(placeholder, size = 17, color = Muted, weight = FontWeight.SemiBold)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                cursorBrush = SolidColor(Pri),
                textStyle = TextStyle(
                    fontFamily = Figtree,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Ink,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = Muted)
            }
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onFilterClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Tune, contentDescription = "Filters", tint = Ink, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
fun ConnectedSegments(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Surf)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        labels.forEachIndexed { i, label ->
            val active = i == selectedIndex
            val flex by animateFloatAsState(
                targetValue = if (active) 1.28f else 1f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                label = "segFlex",
            )
            val cornerStart by animateDpAsState(
                targetValue = if (active || i == 0) 24.dp else 8.dp,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium),
                label = "segCS",
            )
            val cornerEnd by animateDpAsState(
                targetValue = if (active || i == labels.lastIndex) 24.dp else 8.dp,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium),
                label = "segCE",
            )
            val bg by animateColorAsState(if (active) Pri else SurfHighest, tween(220), label = "segBg")
            val fg by animateColorAsState(if (active) OnPri else Ink, tween(220), label = "segFg")
            Box(
                modifier = Modifier
                    .weight(flex)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = cornerStart, bottomStart = cornerStart, topEnd = cornerEnd, bottomEnd = cornerEnd))
                    .background(bg)
                    .clickable { onSelect(i) },
                contentAlignment = Alignment.Center,
            ) {
                FluxText(label, size = 14, color = fg, weight = if (active) FontWeight.Bold else FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun HeroCarousel(
    cards: List<CollectionCard>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onOpen: (CollectionCard) -> Unit,
) {
    if (cards.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, cards.lastIndex)
    val nextIndex = (safeIndex + 1) % cards.size
    var dragAccum by remember { mutableFloatStateOf(0f) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .pointerInput(cards.size, safeIndex) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragAccum = 0f },
                        onHorizontalDrag = { _, delta -> dragAccum += delta },
                        onDragEnd = {
                            if (dragAccum < -60f) onSelect((safeIndex + 1) % cards.size)
                            else if (dragAccum > 60f) onSelect((safeIndex - 1 + cards.size) % cards.size)
                            dragAccum = 0f
                        },
                    )
                },
        ) {
            val totalW = maxWidth
            val gap = if (cards.size > 1) 10.dp else 0.dp
            val peekTarget = if (cards.size > 1) 60.dp else 0.dp
            Row(modifier = Modifier.fillMaxSize()) {
                cards.forEachIndexed { i, card ->
                    val isActive = i == safeIndex
                    val isNext = cards.size > 1 && i == nextIndex
                    val targetW = when {
                        isActive -> totalW - peekTarget - gap
                        isNext -> peekTarget
                        else -> 0.dp
                    }
                    val animW by animateDpAsState(
                        targetValue = targetW,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                        label = "cardW",
                    )
                    val animR by animateDpAsState(
                        targetValue = if (isNext) 30.dp else 32.dp,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
                        label = "cardR",
                    )
                    val textAlpha by animateFloatAsState(
                        targetValue = if (isActive) 1f else 0f,
                        animationSpec = tween(220),
                        label = "cardA",
                    )
                    if (animW > 2.dp) {
                        CollectionCardView(
                            card = card,
                            modifier = Modifier
                                .width(animW)
                                .fillMaxHeight()
                                .padding(end = if (isActive && cards.size > 1) gap else 0.dp),
                            corner = animR,
                            contentAlpha = textAlpha,
                            onClick = { if (isActive) onOpen(card) else onSelect(i) },
                        )
                    }
                }
            }
        }
        if (cards.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                cards.indices.forEach { i ->
                    val active = i == safeIndex
                    val w by animateDpAsState(
                        targetValue = if (active) 24.dp else 6.dp,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                        label = "dotW",
                    )
                    val c by animateColorAsState(if (active) Pri else Outline, tween(200), label = "dotC")
                    Box(
                        modifier = Modifier
                            .width(w)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(c)
                            .clickable { onSelect(i) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionCardView(
    card: CollectionCard,
    modifier: Modifier,
    corner: Dp,
    contentAlpha: Float,
    onClick: () -> Unit,
) {
    val thumb = rememberAsyncThumbnail(card.previewPath)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(Color(card.containerColor))
            .clickable(onClick = onClick),
    ) {
        if (thumb != null) {
            Image(
                bitmap = thumb.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.52f),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC0D1117)),
                        )
                    ),
            )
        }
        Box(
            modifier = Modifier
                .padding(top = 18.dp, start = 14.dp)
                .size(32.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Color(card.accentColor)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = kindIcon(card.kind),
                contentDescription = null,
                tint = Color(0xFF1A1D21),
                modifier = Modifier.size(18.dp),
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = 18.dp, end = 16.dp)
                .alpha(contentAlpha),
        ) {
            FluxText(card.title, size = 24, color = Color.White, weight = FontWeight.ExtraBold)
            FluxText(card.subtitle, size = 13, color = Color(0xFFE0E5EC), weight = FontWeight.Medium)
        }
    }
}

@Composable
fun WavyStorageCard(
    stats: StorageStats,
    autoClean: Boolean,
    cleanedLabel: String,
    isCleaned: Boolean,
    onAutoCleanChange: (Boolean) -> Unit,
    onCleanClick: () -> Unit,
) {
    val usedLabel = "${FileRepo.formatStorageGB(stats.usedBytes)} of ${FileRepo.formatStorageGB(stats.totalBytes)} GB used"
    val animFrac by animateFloatAsState(
        targetValue = stats.fraction.coerceIn(0.08f, 0.96f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "storageFrac",
    )
    val btnCorner by animateDpAsState(if (isCleaned) 12.dp else 20.dp, spring(0.7f, 400f), label = "cleanR")

    val inf = rememberInfiniteTransition(label = "wave")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "wavePhase",
    )
    val waveColor = OnPriBox
    val trackColor = OnPriBox.copy(alpha = 0.28f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(PriBox)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FluxText(usedLabel, size = 16, color = OnPriBox, weight = FontWeight.Bold)
                FluxText("${FileRepo.formatSize(stats.freeBytes)} free", size = 12, color = OnPriBox.copy(alpha = 0.78f), weight = FontWeight.Medium)
            }
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(btnCorner))
                    .background(Pri)
                    .clickable(onClick = onCleanClick)
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                FluxText(cleanedLabel, size = 14, color = OnPri, weight = FontWeight.Bold)
            }
        }
        // MD3E animated wavy progress indicator
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp),
        ) {
            val midY = size.height / 2f
            val splitX = size.width * animFrac
            val gap = 8.dp.toPx()
            val path = Path()
            val amp = 3.6.dp.toPx()
            val freq = 0.14f
            var x = 2f
            path.moveTo(x, midY + sin(x * freq + phase) * amp)
            while (x < splitX) {
                path.lineTo(x, midY + sin(x * freq + phase) * amp)
                x += 3f
            }
            drawPath(
                path = path,
                color = waveColor,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
            )
            if (splitX + gap < size.width) {
                drawLine(
                    color = trackColor,
                    start = Offset(splitX + gap, midY),
                    end = Offset(size.width - 2f, midY),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            FluxText("Auto-clean junk files", size = 14, color = OnPriBox.copy(alpha = 0.88f), weight = FontWeight.Medium)
            Md3eSwitch(checked = autoClean, onCheckedChange = onAutoCleanChange)
        }
    }
}

@Composable
fun Md3eSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val trackColor by animateColorAsState(if (checked) Pri else SurfHigh, tween(200), label = "swTrack")
    val borderColor by animateColorAsState(if (checked) Pri else Outline, tween(200), label = "swBorder")
    val thumbColor by animateColorAsState(if (checked) OnPri else Outline, tween(200), label = "swThumb")
    val iconColor by animateColorAsState(if (checked) Pri else SurfHigh, tween(200), label = "swIcon")
    val thumbSize by animateDpAsState(
        targetValue = when {
            pressed -> 28.dp
            checked -> 24.dp
            else -> 16.dp
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "swSize",
    )
    val thumbOffset by animateDpAsState(
        targetValue = when {
            checked && pressed -> 22.dp
            checked -> 24.dp
            pressed -> 2.dp
            else -> 6.dp
        },
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium),
        label = "swOff",
    )

    Box(
        modifier = Modifier
            .width(52.dp)
            .height(32.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(2.dp, borderColor, CircleShape)
            .clickable(interactionSource = interaction, indication = null) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .clip(CircleShape)
                .background(thumbColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
fun GroupedFileRow(
    item: FileItem,
    index: Int,
    totalCount: Int,
    isStarred: Boolean,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onToggleStar: () -> Unit,
    onMoreClick: () -> Unit,
) {
    val topR = if (index == 0) 24.dp else 8.dp
    val botR = if (index == totalCount - 1) 24.dp else 8.dp
    val bg by animateColorAsState(if (isSelected) SecBox else Surf, tween(180), label = "rowBg")
    val thumb = if (item.kind == FileKind.IMAGE) rememberAsyncThumbnail(item.path) else null
    val badgeColor = kindBadgeColor(item.kind)
    val meta = remember(item.path, item.size, item.lastModified, item.childCount) {
        if (item.isDirectory) {
            "${item.childCount} items · ${formatShortDate(item.lastModified)}"
        } else {
            "${FileRepo.formatSize(item.size)} · ${formatShortDate(item.lastModified)}"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(RoundedCornerShape(topStart = topR, topEnd = topR, bottomStart = botR, bottomEnd = botR))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(badgeColor),
            contentAlignment = Alignment.Center,
        ) {
            if (thumb != null) {
                Image(
                    bitmap = thumb.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = kindIcon(item.kind),
                    contentDescription = null,
                    tint = Color(0xFF1A1D21),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            FluxText(item.name, size = 15, color = Ink, weight = FontWeight.Bold)
            FluxText(meta, size = 12, color = Muted, weight = FontWeight.Medium)
        }
        IconButton(onClick = onToggleStar, modifier = Modifier.size(36.dp)) {
            Icon(
                imageVector = if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = if (isStarred) "Unstar" else "Star",
                tint = if (isStarred) Color(0xFFFFD580) else Muted,
                modifier = Modifier.size(20.dp),
            )
        }
        IconButton(onClick = onMoreClick, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Rounded.MoreVert, contentDescription = "More actions", tint = Muted, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun FluxNavBar(
    selectedTab: Int,
    onSelect: (Int) -> Unit,
) {
    val tabs = listOf(
        Triple("Home", Icons.Outlined.Home, Icons.Rounded.Home),
        Triple("Browse", Icons.Outlined.Folder, Icons.Rounded.Folder),
        Triple("Starred", Icons.Outlined.StarOutline, Icons.Rounded.Star),
        Triple("Bin", Icons.Outlined.Delete, Icons.Rounded.Delete),
    )
    Surface(
        color = NavBg,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(74.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { i, (label, outlineIcon, filledIcon) ->
                val active = i == selectedTab
                val scaleX by animateFloatAsState(
                    targetValue = if (active) 1f else 0.25f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                    label = "pillSX",
                )
                val alpha by animateFloatAsState(if (active) 1f else 0f, tween(180), label = "pillA")
                val tint by animateColorAsState(if (active) OnSecBox else Muted, tween(200), label = "navTint")
                val labelColor by animateColorAsState(if (active) Ink else Muted, tween(200), label = "navTxt")

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(i) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier.width(62.dp).height(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    this.scaleX = scaleX
                                    this.alpha = alpha
                                }
                                .clip(CircleShape)
                                .background(SecBox),
                        )
                        Icon(
                            imageVector = if (active) filledIcon else outlineIcon,
                            contentDescription = label,
                            tint = tint,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    FluxText(label, size = 12, color = labelColor, weight = if (active) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun ExpandableFab(
    expanded: Boolean,
    menuOpen: Boolean,
    onToggleMenu: () -> Unit,
    onNewFolder: () -> Unit,
    onNewFile: () -> Unit,
    onImportFile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rot by animateFloatAsState(
        targetValue = if (menuOpen) 45f else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "fabRot",
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AnimatedVisibility(
            visible = menuOpen,
            enter = fadeIn(tween(180)) + expandVertically(spring(0.75f, 400f)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(160)),
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FabActionPill("Import file", Icons.Rounded.UploadFile) {
                    onToggleMenu()
                    onImportFile()
                }
                FabActionPill("New text file", Icons.Rounded.NoteAdd) {
                    onToggleMenu()
                    onNewFile()
                }
                FabActionPill("New folder", Icons.Rounded.CreateNewFolder) {
                    onToggleMenu()
                    onNewFolder()
                }
            }
        }
        val fabW by animateDpAsState(
            targetValue = if (expanded || menuOpen) 142.dp else 56.dp,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
            label = "fabW",
        )
        Row(
            modifier = Modifier
                .width(fabW)
                .height(56.dp)
                .shadow(6.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .background(Pri)
                .clickable(onClick = onToggleMenu)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "New",
                tint = OnPri,
                modifier = Modifier.size(24.dp).rotate(rot),
            )
            if (expanded || menuOpen) {
                FluxText("New file", size = 15, color = OnPri, weight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FabActionPill(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(48.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(PriBox)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = OnPriBox, modifier = Modifier.size(20.dp))
        FluxText(label, size = 14, color = OnPriBox, weight = FontWeight.Bold)
    }
}

@Composable
fun rememberAsyncThumbnail(path: String?): Bitmap? {
    var bmp by remember(path) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(path) {
        bmp = if (path == null) null else withContext(Dispatchers.IO) { FileRepo.loadThumbnail(path) }
    }
    return bmp
}

fun kindIcon(kind: FileKind): ImageVector = when (kind) {
    FileKind.FOLDER -> Icons.Rounded.Folder
    FileKind.IMAGE -> Icons.Rounded.Image
    FileKind.VIDEO -> Icons.Rounded.Videocam
    FileKind.AUDIO -> Icons.Rounded.AudioFile
    FileKind.PDF -> Icons.Rounded.PictureAsPdf
    FileKind.DOC -> Icons.Rounded.Description
    FileKind.ARCHIVE -> Icons.Rounded.Archive
    FileKind.APK -> Icons.Rounded.Android
    FileKind.CODE -> Icons.Rounded.Code
    FileKind.OTHER -> Icons.Rounded.InsertDriveFile
}

fun kindBadgeColor(kind: FileKind): Color = when (kind) {
    FileKind.FOLDER -> Color(0xFFB7D0FA)
    FileKind.IMAGE -> Color(0xFFB5E892)
    FileKind.VIDEO -> Color(0xFFFFB3C6)
    FileKind.AUDIO -> Color(0xFFD9C2FF)
    FileKind.PDF -> Color(0xFFFFD580)
    FileKind.DOC -> Color(0xFFB7D0FA)
    FileKind.ARCHIVE -> Color(0xFFFFC99F)
    FileKind.APK -> Color(0xFFA8E6CF)
    FileKind.CODE -> Color(0xFF9EE4F5)
    FileKind.OTHER -> Color(0xFFD0D5DD)
}

fun formatShortDate(millis: Long): String {
    if (millis <= 0L) return ""
    return SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(millis))
}
