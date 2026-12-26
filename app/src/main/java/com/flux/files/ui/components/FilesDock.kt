package com.flux.files.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.flux.files.ui.theme.*

@Composable
internal fun FilesDock(pager: PagerState, tabs: List<Triple<String, ImageVector, ImageVector>>, select: (Int) -> Unit) {
    val pill = SecBox
    BoxWithConstraints(Modifier.fillMaxWidth().background(NavBg).navigationBarsPadding().padding(4.dp, 9.dp)) {
        val slot = maxWidth.value / tabs.size
        Canvas(Modifier.fillMaxWidth().height(33.dp)) {
            val pos = pager.currentPage + pager.currentPageOffsetFraction
            val center = size.width * (pos + .5f) / tabs.size
            val x = if (layoutDirection == LayoutDirection.Rtl) size.width - center else center
            val w = minOf(slot, indicatorWidth(pos)).dp.toPx()
            drawRoundRect(pill, Offset(x - w / 2, 0f), Size(w, size.height), CornerRadius(size.height / 2))
        }
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            tabs.forEachIndexed { i, (label, outline, solid) ->
                val filled by remember(pager, slot, i) {
                    derivedStateOf { underIndicator(pager.currentPage + pager.currentPageOffsetFraction, i, slot) }
                }
                val zoom by animateFloatAsState(if (filled) 1.06f else 1f, spring(.76f, 500f), label = "tab")
                Column(Modifier.weight(1f).selectable(pager.settledPage == i, role = Role.Tab,
                    interactionSource = remember { MutableInteractionSource() }, indication = null) { select(i) },
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.height(33.dp), contentAlignment = Alignment.Center) {
                        Icon(if (filled) solid else outline, null, Modifier.size(24.dp).graphicsLayer {
                            scaleX = zoom
                            scaleY = zoom
                        }, tint = if (filled) OnSecBox else Muted)
                    }
                    Spacer(Modifier.height(3.dp))
                    FluxText(label, 13, if (filled) Ink else Muted, FontWeight.Bold)
                }
            }
        }
    }
}
