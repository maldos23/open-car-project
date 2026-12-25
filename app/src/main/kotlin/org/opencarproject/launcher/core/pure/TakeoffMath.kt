package org.opencarproject.launcher.core.pure

/**
 * Stages of the full-screen takeoff, from the overall progress 0..1: the engines ignite and the
 * screen shakes, it shoots up out of view, only hyperspace is left, and it rises back into place.
 */
object TakeoffMath {

    const val IGNITION_END = 0.28f
    const val LIFT_END = 0.5f
    const val LANDING_START = 0.7f

    /** How far the screen travels, in screen heights: past 1 so it is fully out of view. */
    const val TRAVEL = 1.3f

    private const val AWAY_SCALE = 0.9f
    private const val SPACE_FADE = 0.1f

    /** Vertical position in screen heights: 0 in place, negative above, positive below. */
    fun offset(progress: Float): Float {
        if (progress < LANDING_START) {
            val lift = stage(progress, IGNITION_END, LIFT_END)
            return -TRAVEL * lift * lift * lift
        }
        val left = 1f - stage(progress, LANDING_START, 1f)
        return TRAVEL * left * left * left
    }

    /** The screen shrinks a little while it is away. */
    fun scale(progress: Float): Float {
        val away = if (progress < LANDING_START) stage(progress, IGNITION_END, LIFT_END) else 1f - stage(progress, LANDING_START, 1f)
        return 1f - (1f - AWAY_SCALE) * away
    }

    /** Shaking 0..1: builds up on ignition and fades as the screen leaves. */
    fun shake(progress: Float): Float =
        stage(progress, 0f, IGNITION_END) * (1f - stage(progress, IGNITION_END, LIFT_END))

    /** Engine fire 0..1: on from ignition until the screen is gone. */
    fun thrust(progress: Float): Float = if (progress >= LIFT_END) 0f else stage(progress, 0f, IGNITION_END)

    /** Opacity of the space behind the screen. */
    fun space(progress: Float): Float =
        stage(progress, IGNITION_END, IGNITION_END + SPACE_FADE) * (1f - stage(progress, 1f - SPACE_FADE, 1f))

    /** Distance flown 0..1; it speeds up and slows down smoothly. */
    fun distance(progress: Float): Float {
        val t = stage(progress, IGNITION_END, 1f)
        return t * t * (3f - 2f * t)
    }

    /** Speed 0..1 (the slope of [distance]): how much the stars stretch. */
    fun warp(progress: Float): Float {
        val t = stage(progress, IGNITION_END, 1f)
        return 4f * t * (1f - t)
    }

    private fun stage(progress: Float, from: Float, to: Float): Float = ((progress - from) / (to - from)).coerceIn(0f, 1f)
}
