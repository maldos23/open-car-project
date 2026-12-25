package org.opencarproject.launcher.core.pure

/**
 * Room for the island, centered at the top between the top bar's side elements (weather, speed
 * scene, edit buttons) so it never covers them.
 */
object IslandGap {

    /**
     * Widest width centered on [center] that clears every side element by [margin] on each side.
     * [sides] are the elements' horizontal (left, right) bounds; empty ones (hidden) and ones
     * straddling the center (centered weather, which already shares the middle) are ignored.
     * `null` when nothing limits it.
     */
    fun width(center: Float, sides: Collection<Pair<Float, Float>>, margin: Float): Float? =
        sides
            .filter { (left, right) -> right > left && (right <= center || left >= center) }
            .minOfOrNull { (left, right) -> if (right <= center) center - right else left - center }
            ?.let { (2 * (it - margin)).coerceAtLeast(0f) }

    /**
     * Where the island goes: centered as in [width], unless the [speedometer] is in the middle.
     * It must stay readable, so the island moves to the widest free stretch of the [bar] beside it
     * or, when none reaches [minWidth], below the bar.
     */
    fun spot(
        bar: Pair<Float, Float>,
        sides: Collection<Pair<Float, Float>>,
        speedometer: Pair<Float, Float>?,
        minWidth: Float,
        margin: Float,
    ): IslandSpot {
        val center = (bar.first + bar.second) / 2
        val inTheMiddle = speedometer != null && speedometer.first < center && speedometer.second > center
        if (!inTheMiddle) return IslandSpot(maxWidth = width(center, sides, margin))

        var best = bar.first to bar.first
        var from = bar.first
        fun consider(to: Float) {
            // Near ties go right, so a speedometer that changes width doesn't flip the island's side.
            if (to - from >= best.second - best.first - margin) best = from to to
        }
        for ((left, right) in sides.filter { it.second > it.first }.sortedBy { it.first }) {
            consider(left - margin)
            from = maxOf(from, right + margin)
        }
        consider(bar.second)
        val room = best.second - best.first
        return if (room >= minWidth) IslandSpot(offset = (best.first + best.second) / 2 - center, maxWidth = room) else IslandSpot(below = true)
    }
}

/**
 * Place of the island: [offset] from the center of the top bar, widest size (`null`: no limit) and
 * whether it goes [below] the bar instead of on it.
 */
data class IslandSpot(val offset: Float = 0f, val maxWidth: Float? = null, val below: Boolean = false)
