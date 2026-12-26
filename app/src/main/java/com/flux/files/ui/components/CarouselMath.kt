package com.flux.files.ui.components

import kotlin.math.abs
import kotlin.math.sin

// The outgoing card leaves room for the next peek. Expand the final folder to the edge.
internal fun cardWidth(total: Float, distance: Float, last: Boolean): Float {
    val peek = minOf(60f, total / 3f)
    val active = if (last) total else total - peek
    return when {
        distance <= 0 -> active * (1f + distance).coerceIn(0f, 1f)
        distance <= 1 -> active * (1f - distance) + peek * distance
        else -> peek * (2f - distance).coerceAtLeast(0f)
    }
}

internal fun indicatorWidth(position: Float) = 64f + 16f * abs(sin(position * Math.PI)).toFloat()

internal fun underIndicator(position: Float, index: Int, slot: Float): Boolean {
    val delta = abs(position - index)
    return delta < .5f && delta * slot < indicatorWidth(position) / 2
}
