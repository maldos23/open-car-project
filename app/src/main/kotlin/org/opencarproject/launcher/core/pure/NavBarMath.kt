package org.opencarproject.launcher.core.pure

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
}
