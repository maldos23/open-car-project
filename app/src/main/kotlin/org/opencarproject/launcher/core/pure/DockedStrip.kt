package org.opencarproject.launcher.core.pure

/** How much of the bottom of the display to keep free for a docked strip, and where the strip goes. */
object DockedStrip {

    /**
     * Without system buttons Android 10 insets many apps by the reserved area twice, so half of the
     * strip's height is enough. With them apps end at the buttons, which move up by exactly the
     * reserved area: only the whole height leaves room for the strip below them.
     */
    fun reserve(height: Int, buttons: Boolean): Int = if (buttons) height else height / 2

    /**
     * Whether the system's buttons are on screen, given the [gap] between the end of the area for
     * apps and the end of the display. A gap that is exactly a reservation holds no buttons, and
     * one taller than the strip and a bar of [maxBar] is a keyboard.
     */
    fun hasButtons(gap: Int, height: Int, maxBar: Int): Boolean =
        gap > 0 && gap != reserve(height, false) && gap != height && gap <= height + maxBar
}
