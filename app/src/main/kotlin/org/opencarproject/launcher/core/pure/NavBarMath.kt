package org.opencarproject.launcher.core.pure

import org.opencarproject.launcher.core.model.NavBarAlign

/** Where the system's navigation bar is, in display pixels. */
data class NavBarBounds(val x: Int, val y: Int, val width: Int, val height: Int)

/** Geometry of the launcher's own navigation bar, which is drawn exactly over the system's. */
object NavBarMath {

    /**
     * The bar the system keeps below the area left for apps ([appBottom] on a display
     * [displayWidth] x [displayHeight]), or `null` while it is hidden.
     */
    fun bounds(displayWidth: Int, displayHeight: Int, appBottom: Int): NavBarBounds? =
        if (displayWidth <= 0 || appBottom !in 1 until displayHeight) null
        else NavBarBounds(0, appBottom, displayWidth, displayHeight - appBottom)

    /** Length each of [count] buttons takes in a bar [length] long: [wanted], or less if they don't fit. */
    fun slot(count: Int, length: Float, wanted: Float): Float = minOf(wanted, length / count.coerceAtLeast(1))

    /** Distance from the start of the bar to the start of button [index]. */
    fun offset(index: Int, count: Int, length: Float, slot: Float, align: NavBarAlign): Float {
        val free = length - slot * count
        return when (align) {
            NavBarAlign.START -> index * slot
            NavBarAlign.CENTER -> free / 2 + index * slot
            NavBarAlign.END -> free + index * slot
            // Each button in the middle of an equal share of the bar.
            NavBarAlign.SPREAD -> length / count * (index + 0.5f) - slot / 2
        }
    }
}
