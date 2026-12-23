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
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Screenshot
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline as ComposeOutline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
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
        var profileBmp by remember(FileRepo.profilePhotoVersion) { mutableStateOf<Bitmap?>(null) }
        LaunchedEffect(FileRepo.profilePhotoVersion) {
            profileBmp = withContext(Dispatchers.IO) { FileRepo.loadProfileBitmap() }
        }
        val profileInteraction = remember { MutableInteractionSource() }
        val profilePressed by profileInteraction.collectIsPressedAsState()
        val profileScale by animateFloatAsState(
            targetValue = if (profilePressed) 0.92f else 1f,
            animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
            label = "profileScale",
        )
        Box(
            modifier = Modifier
                .size(44.dp)
                .graphicsLayer {
                    scaleX = profileScale
                    scaleY = profileScale
                }
                .clip(CircleShape)
                .border(2.dp, Pri, CircleShape)
                .clickable(
                    interactionSource = profileInteraction,
                    indication = null,
                    onClick = onProfileClick,
                )
                .padding(5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(SecBox),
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
                    FluxText(
                        text = FileRepo.profileInitials,
                        size = 15,
                        color = OnSecBox,
                        weight = FontWeight.ExtraBold,
                    )
                }
            }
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
                targetValue = if (active) 1.22f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "segFlex",
            )
            // Keep connected MD3E shape: 24dp only on outer ends, crisp 8dp inner corners even when selected
            val cornerStart = if (i == 0) 24.dp else 8.dp
            val cornerEnd = if (i == labels.lastIndex) 24.dp else 8.dp
            val bg by animateColorAsState(
                if (active) Pri else SurfHighest,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
                label = "segBg",
            )
            val fg by animateColorAsState(
                if (active) OnPri else Ink,
                animationSpec = tween(180),
                label = "segFg",
            )
            val scale by animateFloatAsState(
                targetValue = if (active) 1f else 0.98f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
                label = "segScale",
            )
            Box(
                modifier = Modifier
                    .weight(flex)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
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
    var dragPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .pointerInput(cards.size, safeIndex) {
                    val widthPx = size.width.toFloat().coerceAtLeast(1f)
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            dragPx = 0f
                        },
                        onHorizontalDrag = { _, delta ->
                            val next = dragPx + delta
                            // Clamp at first and last card (no infinite scroll)
                            dragPx = when {
                                safeIndex == 0 && next > 0f -> next * 0.15f
                                safeIndex == cards.lastIndex && next < 0f -> next * 0.15f
                                else -> next.coerceIn(-widthPx * 0.9f, widthPx * 0.9f)
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            dragPx = 0f
                        },
                        onDragEnd = {
                            val threshold = widthPx * 0.18f
                            when {
                                dragPx < -threshold && safeIndex < cards.lastIndex -> onSelect(safeIndex + 1)
                                dragPx > threshold && safeIndex > 0 -> onSelect(safeIndex - 1)
                            }
                            isDragging = false
                            dragPx = 0f
                        },
                    )
                },
        ) {
            val totalW = maxWidth
            val gap = if (cards.size > 1) 10.dp else 0.dp
            val peekW = if (cards.size > 1) 60.dp else 0.dp
            val activeW = totalW - peekW - gap
            val swipePx = if (totalW.value > 0f) (dragPx / (totalW.value * androidx.compose.ui.platform.LocalDensity.current.density)).coerceIn(-1f, 1f) else 0f

            // Non-bouncing smooth spring when settling, immediate finger tracking while dragging
            val position by animateFloatAsState(
                targetValue = (safeIndex - swipePx).coerceIn(0f, cards.lastIndex.toFloat()),
                animationSpec = if (isDragging) spring(dampingRatio = 1f, stiffness = 5000f)
                else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "carouselPos",
            )

            Row(modifier = Modifier.fillMaxSize()) {
                cards.forEachIndexed { i, card ->
                    val dist = i - position
                    val weightFrac = when {
                        cards.size == 1 -> 1f
                        dist in -1f..0f -> (1f + dist).coerceIn(0f, 1f) // exiting left or active
                        dist in 0f..1f -> 1f // active or peeking next
                        dist in 1f..2f -> (2f - dist).coerceIn(0f, 1f) // entering as peek
                        else -> 0f
                    }
                    val cardW = when {
                        cards.size == 1 -> totalW
                        dist <= 0f -> activeW * (1f + dist).coerceIn(0f, 1f)
                        dist <= 1f -> activeW * (1f - dist) + peekW * dist
                        dist <= 2f -> peekW * (2f - dist)
                        else -> 0.dp
                    }
                    val gapAfter = if (cardW > 2.dp && i < cards.lastIndex && weightFrac > 0.05f) {
                        gap * (if (dist in -1f..1f) 1f else (2f - dist).coerceIn(0f, 1f))
                    } else 0.dp
                    val textAlpha = (1f - kotlin.math.abs(dist) * 1.45f).coerceIn(0f, 1f)
                    val corner = if (dist > 0.5f) 30.dp else 32.dp

                    if (cardW > 2.dp) {
                        CollectionCardView(
                            card = card,
                            index = i,
                            modifier = Modifier
                                .width(cardW)
                                .fillMaxHeight()
                                .padding(end = gapAfter),
                            corner = corner,
                            contentAlpha = textAlpha,
                            onClick = { if (i == safeIndex) onOpen(card) else onSelect(i) },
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
                        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
                        label = "dotW",
                    )
                    val c by animateColorAsState(if (active) Pri else Outline, tween(180), label = "dotC")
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

private fun md3eBadgeShape(index: Int): Shape = when (index % 5) {
    0 -> CloverBadgeShape(lobes = 8, depth = 0.14f)   // Camera — scalloped flower
    1 -> CloverBadgeShape(lobes = 4, depth = 0.10f)   // Downloads — soft clover
    2 -> RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 6.dp, bottomEnd = 18.dp) // Screenshots — expressive teardrop
    3 -> CloverBadgeShape(lobes = 6, depth = 0.13f)   // Movies — 6-lobe cookie
    else -> RoundedCornerShape(topStart = 16.dp, topEnd = 6.dp, bottomStart = 6.dp, bottomEnd = 16.dp) // Documents — leaf pill
}

private class CloverBadgeShape(private val lobes: Int, private val depth: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): ComposeOutline {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseR = minOf(cx, cy) * (1f - depth * 0.5f)
        val path = Path()
        val steps = 72
        for (s in 0..steps) {
            val angle = (s.toFloat() / steps) * (2f * PI.toFloat())
            val r = baseR * (1f + depth * 0.55f * cos(lobes * angle))
            val x = cx + r * cos(angle)
            val y = cy + r * sin(angle)
            if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return ComposeOutline.Generic(path)
    }
}

private fun collectionIcon(card: CollectionCard): ImageVector = when (card.title.lowercase(Locale.ROOT)) {
    "camera" -> Icons.Rounded.PhotoLibrary
    "downloads" -> Icons.Rounded.Download
    "screenshots" -> Icons.Rounded.Screenshot
    "movies", "videos" -> Icons.Rounded.Movie
    "documents" -> Icons.Rounded.Article
    else -> kindIcon(card.kind)
}

@Composable
private fun CollectionCardView(
    card: CollectionCard,
    index: Int,
    modifier: Modifier,
    corner: Dp,
    contentAlpha: Float,
    onClick: () -> Unit,
) {
    val thumb = rememberAsyncHeroBanner(card.previewPath)
    val accent = Color(card.accentColor)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(card.containerColor), Color(0xFF14161A)),
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(corner))
            .clickable(onClick = onClick),
    ) {
        if (thumb != null) {
            Image(
                bitmap = thumb.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0x330A0C10),
                                0.42f to Color(0x4D0A0C10),
                                1.0f to Color(0xE60A0C10),
                            ),
                        )
                    ),
            )
        }
        // Sleek frosted glass badge with crisp tinted icon (never harsh flat stickers)
        Box(
            modifier = Modifier
                .padding(top = 14.dp, start = 14.dp)
                .size(38.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Color(0x9912151B))
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = collectionIcon(card),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = 18.dp, end = 16.dp)
                .alpha(contentAlpha),
        ) {
            FluxText(card.title, size = 24, color = Color.White, weight = FontWeight.ExtraBold)
            FluxText(card.subtitle, size = 13, color = Color(0xFFDDE3EC), weight = FontWeight.Medium)
        }
    }
}

@Composable
fun WavyStorageCard(
    stats: StorageStats,
    autoClean: Boolean,
    cleanedLabel: String,
    isCleaned: Boolean,
    isScanning: Boolean = false,
    categoryCounts: Map<String, Pair<Int, Long>> = emptyMap(),
    onAutoCleanChange: (Boolean) -> Unit,
    onCleanClick: () -> Unit,
) {
    val usedLabel = "${FileRepo.formatStorageGB(stats.usedBytes)} of ${FileRepo.formatStorageGB(stats.totalBytes)} GB used"
    val animFrac by animateFloatAsState(
        targetValue = stats.fraction.coerceIn(0.08f, 0.96f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "storageFrac",
    )
    val btnCorner by animateDpAsState(if (isCleaned) 12.dp else 20.dp, spring(Spring.DampingRatioNoBouncy, 400f), label = "cleanR")

    val phase = if (isScanning) {
        val inf = rememberInfiniteTransition(label = "wave")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
            label = "wavePhase",
        )
        p
    } else 0f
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
        // Google MD3E wavy progress indicator: wide gentle wavelength, static unless actively scanning
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp),
        ) {
            val midY = size.height / 2f
            val splitX = size.width * animFrac
            val gap = 8.dp.toPx()
            val path = Path()
            val wavelengthPx = 38.dp.toPx()
            val amp = 2.6.dp.toPx()
            val freq = (2f * PI.toFloat()) / wavelengthPx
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
        val breakdown = remember(categoryCounts) {
            listOf(
                Triple("Images", Color(0xFFB5E892), categoryCounts["Images"]?.second ?: 0L),
                Triple("Videos", Color(0xFFFFB3C6), categoryCounts["Videos"]?.second ?: 0L),
                Triple("Audio", Color(0xFFD9C2FF), categoryCounts["Audio"]?.second ?: 0L),
                Triple("Docs", Color(0xFFFFD580), categoryCounts["Docs"]?.second ?: 0L),
                Triple("Archives", Color(0xFFFFC99F), categoryCounts["Archives"]?.second ?: 0L),
                Triple("APKs", Color(0xFFA8E6CF), categoryCounts["APKs"]?.second ?: 0L),
            ).filter { it.third > 0L }
        }
        val breakdownTotal = remember(breakdown) { breakdown.sumOf { it.third } }
        if (breakdown.isNotEmpty() && breakdownTotal > 0L) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(trackColor),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    breakdown.forEach { (_, color, bytes) ->
                        val w = (bytes.toFloat() / breakdownTotal.toFloat()).coerceAtLeast(0.03f)
                        Box(
                            modifier = Modifier
                                .weight(w)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(color),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    breakdown.take(4).forEach { (label, color, _) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(color),
                            )
                            FluxText(
                                text = label,
                                size = 11,
                                color = OnPriBox.copy(alpha = 0.80f),
                                weight = FontWeight.Medium,
                            )
                        }
                    }
                }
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
            if (item.childCount >= 0) "${item.childCount} items · ${formatShortDate(item.lastModified)}"
            else "Folder · ${formatShortDate(item.lastModified)}"
        } else {
            "${FileRepo.formatSize(item.size)} · ${formatShortDate(item.lastModified)}"
        }
    }

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "rowScale",
    )
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(topStart = topR, topEnd = topR, bottomStart = botR, bottomEnd = botR))
            .background(bg)
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.foundation.LocalIndication.current,
            ) {
                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                onClick()
            }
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
    // Official Google Material 3 NavigationBar spec:
    // 80dp height, 64x32dp active indicator pill, 24dp icon, 4dp gap, 12sp/16sp label
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    Surface(
        color = NavBg,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(80.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { i, (label, outlineIcon, filledIcon) ->
                val active = i == selectedTab
                val scaleX by animateFloatAsState(
                    targetValue = if (active) 1f else 0.0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
                    label = "pillSX",
                )
                val alpha by animateFloatAsState(
                    targetValue = if (active) 1f else 0f,
                    animationSpec = tween(160),
                    label = "pillA",
                )
                val tint by animateColorAsState(if (active) OnSecBox else Muted, tween(180), label = "navTint")
                val labelColor by animateColorAsState(if (active) Ink else Muted, tween(180), label = "navTxt")

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(top = 12.dp, bottom = 16.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                            onSelect(i)
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier.width(64.dp).height(32.dp),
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
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = label,
                        color = labelColor,
                        fontFamily = Figtree,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                    )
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

@Composable
fun rememberAsyncHeroBanner(path: String?): Bitmap? {
    var bmp by remember(path) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(path) {
        bmp = if (path == null) null else withContext(Dispatchers.IO) { FileRepo.loadHeroBanner(path) }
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
