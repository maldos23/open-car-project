package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Test
import org.opencarproject.launcher.core.model.CatalogItemKind
import org.opencarproject.launcher.core.model.Cell
import org.opencarproject.launcher.core.model.GridSpec
import org.opencarproject.launcher.core.model.PlacedItem

class EditHoldTest {
    private val grid = GridSpec(columns = 12, rows = 4)

    /** Rows 1-2 and columns 6-11 of a 1200 x 400 px grid: x 600..1199, y 100..299. */
    private val map = PlacedItem(
        id = "map",
        kind = CatalogItemKind.EMBEDDED_MAP,
        componentKey = "builtin/embedded_map",
        cell = Cell(1, 6),
        span = Cell(2, 6),
        title = "Map",
        packageName = "pkg",
    )

    private fun hold(x: Float, y: Float, system: Long = 400) = EditHold.millis(x, y, 1200, 400, grid, listOf(map), system)

    @Test
    fun outsideTheMap_isLongerThanAndroids() = assertEquals(EditHold.HOLD_MS, hold(100f, 150f))

    @Test
    fun overTheMap_keepsTheSystemTimeout() {
        assertEquals(400L, hold(600f, 100f))
        assertEquals(400L, hold(1199f, 299f))
    }

    @Test
    fun justOutsideTheMap_isTheLongHold() {
        assertEquals(EditHold.HOLD_MS, hold(599f, 100f))
        assertEquals(EditHold.HOLD_MS, hold(600f, 300f))
    }

    @Test
    fun aLongerAccessibilityTimeout_wins() = assertEquals(1500L, hold(100f, 150f, system = 1500))
}
