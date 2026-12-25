package org.opencarproject.launcher.core.pure

/** What clearing notifications needs to know about each one. */
data class NotificationRef(val key: String, val group: String, val isSummary: Boolean)

/** Rules for clearing notifications that apps post in groups. */
object NotificationGroups {

    /**
     * [cleared] plus the summaries left with nothing to summarize. Without this, clearing the last
     * notification of a group would make its hidden summary show up as a new one. The other way
     * round, a cleared summary whose group got something new is left out: Android cancels a summary
     * together with its whole group, unread notifications included.
     */
    fun withEmptySummaries(cleared: Set<String>, active: List<NotificationRef>): Set<String> {
        val children = active.filterNot { it.isSummary }.groupBy { it.group }
        val (emptied, inUse) = active.filter { it.isSummary && it.group in children }
            .partition { summary -> children.getValue(summary.group).all { it.key in cleared } }
        return cleared - inUse.map { it.key }.toSet() + emptied.map { it.key }
    }
}
