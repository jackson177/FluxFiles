package com.flux.files

import com.flux.files.ui.components.*
import org.junit.Assert.*
import org.junit.Test

class MotionTest {
    @Test fun noGapOrOverflowDuringSwipe() {
        for (total in listOf(150f, 320f, 392f, 700f)) {
            for (count in 1..5) {
                for (step in 0..(count - 1) * 100) {
                    val widths = (0 until count).map { cardWidth(total, it - step / 100f, it == count - 1) }
                    assertTrue(widths.all { it >= 0 })
                    assertEquals(total, widths.sum(), .001f)
                }
            }
        }
    }

    @Test fun lastAndSingleCardFillRow() {
        assertEquals(360f, cardWidth(360f, 0f, true), 0f)
        assertEquals(60f, cardWidth(360f, 1f, true), 0f)
        assertEquals(300f, cardWidth(360f, 0f, false), 0f)
    }

    @Test fun tabFillFollowsPill() {
        for (slot in listOf(72f, 96f, 130f)) {
            for (step in 0..300) {
                val position = step / 100f
                assertTrue((0..3).count { underIndicator(position, it, slot) } <= 1)
            }
        }
        assertTrue(underIndicator(2f, 2, 96f))
        assertFalse(underIndicator(1.51f, 2, 96f))
    }
}
