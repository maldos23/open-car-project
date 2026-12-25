package org.opencarproject.launcher.core.pure

/**
 * Decides when the car reaches ultra speed. It fires once per run: hovering around the threshold,
 * or the speed restarting from 0 for a moment (returning to the launcher, a GPS gap), must not
 * replay the takeoff. It arms again after staying clearly below the threshold for a while.
 */
class TakeoffTrigger {

    private var armed = true
    private var slowSinceMs: Long? = null

    /** Call on every speed change; true when the takeoff must play. */
    fun update(kmh: Float, thresholdKmh: Int, nowMs: Long): Boolean {
        val slowSince = slowSinceMs
        if (slowSince != null && nowMs - slowSince >= REARM_MS) armed = true
        if (kmh < thresholdKmh - REARM_MARGIN_KMH) {
            if (slowSince == null) slowSinceMs = nowMs
            return false
        }
        slowSinceMs = null
        if (kmh < thresholdKmh || !armed) return false
        armed = false
        return true
    }

    companion object {
        const val REARM_MARGIN_KMH = 10
        const val REARM_MS = 15_000L
    }
}
