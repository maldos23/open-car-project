package org.opencarproject.launcher.core.pure

import kotlin.math.roundToInt

/** Decisions of the startup animation that don't need Android. */
object StartupMath {
    /** A process created this soon after power-on was started by the boot, not by an update or a crash. */
    private const val BOOT_WINDOW_MS = 120_000L

    fun isBoot(elapsedSinceBootMs: Long): Boolean = elapsedSinceBootMs in 0..BOOT_WINDOW_MS

    /** Largest size with the content's proportions that fits the screen; the screen itself if either is unknown. */
    fun fitInside(contentW: Int, contentH: Int, screenW: Int, screenH: Int): Pair<Int, Int> {
        if (contentW <= 0 || contentH <= 0 || screenW <= 0 || screenH <= 0) return screenW to screenH
        val scale = minOf(screenW.toDouble() / contentW, screenH.toDouble() / contentH)
        return (contentW * scale).roundToInt() to (contentH * scale).roundToInt()
    }
}
