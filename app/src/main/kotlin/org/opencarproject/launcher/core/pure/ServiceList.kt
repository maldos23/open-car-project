package org.opencarproject.launcher.core.pure

/** The system's colon-separated list of enabled accessibility services. */
object ServiceList {

    private val COMPONENT = Regex("[A-Za-z0-9_.$]+/[A-Za-z0-9_.$]+")

    /**
     * [current] plus [component], keeping the ones already on. The result goes into a root shell
     * command, so anything that doesn't look like a component is dropped.
     */
    fun add(current: String?, component: String): String =
        (current.orEmpty().split(':') + component).filter(COMPONENT::matches).distinct().joinToString(":")
}
