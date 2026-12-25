package org.opencarproject.launcher.core.pure

import org.opencarproject.launcher.core.model.CatalogItemKind
import org.opencarproject.launcher.core.model.GridSpec
import org.opencarproject.launcher.core.model.PlacedItem

/** How long a finger must stay still on the home screen to start editing it. */
object EditHold {

    /** Longer than Android's: a slow press on a bumpy road must not start editing. */
    const val HOLD_MS = 800L

    /**
     * Hold for a finger at ([x], [y]) on a grid of [width] × [height]. The [systemTimeout] (longer
     * if chosen in Accessibility) always wins when it is above [HOLD_MS]. Over the embedded map it
     * is kept as is: that card forwards touches live, so the map's own long press would fire first.
     */
    fun millis(x: Float, y: Float, width: Int, height: Int, grid: GridSpec, items: List<PlacedItem>, systemTimeout: Long): Long {
        val column = (x * grid.columns / width.coerceAtLeast(1)).toInt()
        val row = (y * grid.rows / height.coerceAtLeast(1)).toInt()
        val overMap = items.any {
            it.kind == CatalogItemKind.EMBEDDED_MAP &&
                column in it.cell.column until it.cell.column + it.span.column &&
                row in it.cell.row until it.cell.row + it.span.row
        }
        return if (overMap) systemTimeout else maxOf(HOLD_MS, systemTimeout)
    }
}
