package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationGroupsTest {
    private val active = listOf(
        NotificationRef("sum", "chat", isSummary = true),
        NotificationRef("a", "chat", isSummary = false),
        NotificationRef("b", "chat", isSummary = false),
        NotificationRef("news", "news", isSummary = true),
        NotificationRef("alone", "mail", isSummary = false),
    )

    @Test
    fun summaryStays_whileItsGroupHasSomethingLeft() {
        assertEquals(setOf("a"), NotificationGroups.withEmptySummaries(setOf("a"), active))
    }

    @Test
    fun summaryGoes_withTheLastOfItsGroup() {
        assertEquals(setOf("a", "b", "sum"), NotificationGroups.withEmptySummaries(setOf("a", "b"), active))
    }

    @Test
    fun loneSummary_isOnlyClearedOnPurpose() {
        assertEquals(setOf("alone"), NotificationGroups.withEmptySummaries(setOf("alone"), active))
        assertEquals(setOf("news"), NotificationGroups.withEmptySummaries(setOf("news"), active))
    }

    @Test
    fun clearedSummary_isSpared_ifItsGroupGotSomethingNew() {
        val withNews = active + NotificationRef("fresh", "news", isSummary = false)
        assertEquals(setOf("alone"), NotificationGroups.withEmptySummaries(setOf("news", "alone"), withNews))
    }
}
