package org.opencarproject.launcher.core.pure

/** Which app is in front, from the system's usage events. */
object ForegroundApp {

    /** `UsageEvents.Event.ACTIVITY_RESUMED` (formerly `MOVE_TO_FOREGROUND`). */
    const val RESUMED = 1

    /** Package of the last activity resumed in [events] (type to package, oldest first), else [current]. */
    fun latest(events: Sequence<Pair<Int, String>>, current: String?): String? =
        events.lastOrNull { it.first == RESUMED }?.second ?: current
}
