package org.opencarproject.launcher.core.pure

import org.opencarproject.launcher.core.model.NavBarAlign
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sign

/** Where the system's navigation bar is, in display pixels. */
data class NavBarBounds(val x: Int, val y: Int, val width: Int, val height: Int)

/** Geometry of the launcher's own navigation bar, which is drawn exactly over the system's. */
object NavBarMath {

    /**
     * The bar the system keeps out of the area left for apps ([left], [right], [bottom]) on a display
     * [displayWidth] x [displayHeight]: at the bottom, or on a side as small screens do in
     * landscape. `null` while it is hidden.
     */
    fun bounds(displayWidth: Int, displayHeight: Int, left: Int, right: Int, bottom: Int): NavBarBounds? = when {
        displayWidth <= 0 || displayHeight <= 0 || right <= left || bottom <= 0 -> null
        bottom < displayHeight -> NavBarBounds(0, bottom, displayWidth, displayHeight - bottom)
        right < displayWidth -> NavBarBounds(right, 0, displayWidth - right, displayHeight)
        left > 0 -> NavBarBounds(0, 0, left, displayHeight)
        else -> null
    }

    /**
     * End of the display area the system's bar can use when [reserved] px at the bottom are kept for
     * the docked climate bar: apps then stop at [appBottom], above both. The reservation may not
     * have been applied (it needs root), which shows in there being no room for a bar of [barHeight].
     */
    fun usableBottom(displayHeight: Int, appBottom: Int, reserved: Int, barHeight: Int): Int {
        val gap = displayHeight - appBottom
        val applied = reserved > 0 && (gap == reserved || gap >= reserved + barHeight)
        return if (applied) displayHeight - reserved else displayHeight
    }

    /**
     * Whether what is missing at the bottom ([gap]) is more than a bar of [barHeight] ([fallback] if
     * unknown): a keyboard, or the strip shown with a hardware one. The buttons must never cover it.
     */
    fun hasKeyboard(gap: Int, barHeight: Int, fallback: Int): Boolean =
        gap > (if (barHeight > 0) barHeight * 3 / 2 else fallback)

    /** How far the buttons follow a finger that moved [distance]: less and less, never past [limit]. */
    fun rubberBand(distance: Float, limit: Float): Float =
        if (limit <= 0f) 0f else sign(distance) * limit * (1f - exp(-abs(distance) / limit))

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
