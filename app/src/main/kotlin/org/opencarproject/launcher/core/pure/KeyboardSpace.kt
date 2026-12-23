package org.opencarproject.launcher.core.pure

/** Tells the on-screen keyboard from the system bars by how much of the display's height is left. */
object KeyboardSpace {

    /** Status bar, navigation bar and docked strip together take less than this; a keyboard takes more. */
    private const val MAX_BARS_SHARE = 0.3f

    /** [freePx]: height left for app content on a display [displayPx] tall. */
    fun isKeyboardOpen(displayPx: Int, freePx: Int): Boolean =
        displayPx > 0 && displayPx - freePx > displayPx * MAX_BARS_SHARE
}
